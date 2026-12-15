package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.usecase.InsertMatchUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var maintenant = 0L

    private val session = MatchSession(
        scope = CoroutineScope(mainDispatcherRule.dispatcher),
        joueurs = joueursMatchExemple,
        adversaire = "FC Voisins",
        horloge = { maintenant },
    )

    private val repository = FakeMatchRepository()

    private val viewModel = MatchViewModel(
        session = session,
        insertMatch = InsertMatchUseCase(repository),
    )

    private fun executerEnAttente() = mainDispatcherRule.dispatcher.scheduler.runCurrent()

    private fun matchsEnregistres() = runBlocking { repository.matches.first() }

    @Test
    fun `uiState_exposesSessionState`() {
        assertSame(session.uiState, viewModel.uiState)
    }

    @Test
    fun `isStart_notStarted_false`() {
        assertFalse(viewModel.isStart())
    }

    @Test
    fun `isStart_running_true`() {
        viewModel.demarrer()

        assertTrue(viewModel.isStart())
    }

    @Test
    fun `isStart_paused_false`() {
        viewModel.demarrer()

        viewModel.mettreEnPause()

        assertFalse(viewModel.isStart())
    }

    @Test
    fun `demarrer_forwardsToSession`() {
        viewModel.demarrer()

        assertFalse(session.uiState.value.enPause)
    }

    @Test
    fun `mettreEnPause_forwardsToSession`() {
        viewModel.demarrer()
        maintenant = 2_000

        viewModel.mettreEnPause()

        assertTrue(session.uiState.value.enPause)
        assertEquals(2_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `periodeSuivante_forwardsToSession`() {
        viewModel.periodeSuivante()

        assertEquals(2, session.uiState.value.periode)
    }

    @Test
    fun `fermerAlerteRotation_forwardsToSession`() {
        viewModel.demarrer()
        maintenant = 5 * 60_000L
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(MatchSession.INTERVALLE_RAFRAICHISSEMENT_MS)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()

        viewModel.fermerAlerteRotation()

        assertFalse(session.uiState.value.alerteRotation)
    }

    @Test
    fun `reglerIntervalleRotation_forwardsToSession`() {
        viewModel.reglerIntervalleRotation(3)

        assertEquals(3 * 60_000L, session.uiState.value.intervalleRotationMs)
    }

    @Test
    fun `ajouterButNous_forwardsToSession`() {
        viewModel.ajouterButNous()

        assertEquals(1, session.uiState.value.scoreNous)
    }

    @Test
    fun `ajouterButAdversaire_forwardsToSession`() {
        viewModel.ajouterButAdversaire()

        assertEquals(1, session.uiState.value.scoreAdversaire)
    }

    @Test
    fun `choisirButeur_forwardsToSession`() {
        viewModel.ajouterButNous()

        viewModel.choisirButeur("p-7")

        assertEquals("p-7", session.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `annulerDernierBut_forwardsToSession`() {
        viewModel.ajouterButNous()

        viewModel.annulerDernierBut()

        assertTrue(session.uiState.value.buts.isEmpty())
    }

    @Test
    fun `selectionnerSortant_forwardsToSession`() {
        viewModel.selectionnerSortant("p-7")

        assertEquals("p-7", session.uiState.value.joueurSortantId)
    }

    @Test
    fun `annulerSelection_forwardsToSession`() {
        viewModel.selectionnerSortant("p-7")

        viewModel.annulerSelection()

        assertNull(session.uiState.value.joueurSortantId)
    }

    @Test
    fun `faireEntrer_forwardsToSession`() {
        viewModel.selectionnerSortant("p-7")

        viewModel.faireEntrer("p-10")

        assertEquals(1, session.uiState.value.changements.size)
    }

    @Test
    fun `terminerMatch_forwardsToSession`() {
        viewModel.terminerMatch()

        assertEquals(EcranMatch.BILAN_MATCH, session.uiState.value.ecran)
    }

    @Test
    fun `matchSuivant_forwardsToSession`() {
        viewModel.terminerMatch()

        viewModel.matchSuivant("AS Plaine")

        assertEquals(2, session.uiState.value.numeroMatch)
    }

    @Test
    fun `terminerPlateau_forwardsToSession`() {
        viewModel.terminerMatch()

        viewModel.terminerPlateau()

        assertEquals(EcranMatch.BILAN_PLATEAU, session.uiState.value.ecran)
    }

    @Test
    fun `nouveauPlateau_forwardsToSession`() {
        viewModel.ajouterButNous()
        viewModel.terminerMatch()
        viewModel.terminerPlateau()

        viewModel.nouveauPlateau()

        assertTrue(session.uiState.value.resultats.isEmpty())
        assertTrue(session.uiState.value.buts.none { it.equipe == Equipe.NOUS })
    }

    @Test
    fun `changerAdversaire_forwardsToSession`() {
        viewModel.changerAdversaire("AS Plaine")

        assertEquals("AS Plaine", session.uiState.value.adversaire)
    }

    @Test
    fun `terminerMatch_savesMatchInRepository`() {
        viewModel.ajouterButNous()

        viewModel.terminerMatch()
        executerEnAttente()

        val matchs = matchsEnregistres()
        assertEquals(1, matchs.size)
        assertEquals("FC Voisins", matchs.single().adversaire)
        assertEquals(1, matchs.single().scoreEquipe)
    }

    @Test
    fun `terminerMatch_alreadyOnBilan_savesOnce`() {
        viewModel.terminerMatch()
        viewModel.terminerMatch()
        executerEnAttente()

        assertEquals(1, matchsEnregistres().size)
    }

    @Test
    fun `terminerMatch_saveFails_setsSaveError`() {
        repository.writeError = IOException("disque plein")

        viewModel.terminerMatch()
        executerEnAttente()

        assertTrue(viewModel.saveError.value)
    }

    @Test
    fun `terminerMatch_saveSucceeds_noSaveError`() {
        viewModel.terminerMatch()
        executerEnAttente()

        assertFalse(viewModel.saveError.value)
    }

    @Test
    fun `onSaveErrorShown_resetsSaveError`() {
        repository.writeError = IOException("disque plein")
        viewModel.terminerMatch()
        executerEnAttente()

        viewModel.onSaveErrorShown()

        assertFalse(viewModel.saveError.value)
    }

    @Test
    fun `init_withFlows_preparesSession`() {
        val joueurs = MutableStateFlow<List<Player>>(joueursMatchExemple)
        val composition = MutableStateFlow<Composition?>(Composition(emplacements = listOf("p-9", "p-5", "p-2", "p-10", "p-8")))
        val parametres = MutableStateFlow(Parametres(nombrePeriodes = 3))
        MatchViewModel(session, InsertMatchUseCase(repository), joueurs, composition, parametres)

        executerEnAttente()

        assertEquals(listOf("p-9", "p-5", "p-2", "p-10", "p-8"), session.uiState.value.terrain.map { it.id })
        assertEquals(3, session.uiState.value.nombrePeriodes)
    }

    @Test
    fun `init_flowsChangeBeforeStart_updatesSession`() {
        val parametres = MutableStateFlow(Parametres(nombrePeriodes = 3))
        MatchViewModel(
            session,
            InsertMatchUseCase(repository),
            MutableStateFlow(joueursMatchExemple),
            MutableStateFlow<Composition?>(null),
            parametres,
        )
        executerEnAttente()

        parametres.value = Parametres(nombrePeriodes = 4)
        executerEnAttente()

        assertEquals(4, session.uiState.value.nombrePeriodes)
    }
}
