package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.usecase.InsertMatchUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    private val viewModel = MatchViewModel(
        session = session,
        insertMatch = InsertMatchUseCase(FakeMatchRepository()),
    )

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
}
