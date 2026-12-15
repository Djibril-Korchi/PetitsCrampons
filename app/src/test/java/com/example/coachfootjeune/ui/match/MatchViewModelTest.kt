package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.usecase.InsertMatchUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var maintenant = 0L

    private fun createViewModel(format: MatchFormat = MatchFormat.A_CINQ) =
        MatchViewModel(
            joueurs = joueursMatchExemple,
            adversaire = "FC Voisins",
            format = format,
            horloge = { maintenant },
            insertMatch = InsertMatchUseCase(FakeMatchRepository())
        )

    private fun tick() {
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(MatchViewModel.INTERVALLE_RAFRAICHISSEMENT_MS)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
    }

    private fun avancer(ms: Long) {
        maintenant += ms
        tick()
    }

    @Test
    fun `demarrer_paused_startsChrono`() {
        val viewModel = createViewModel()

        viewModel.demarrer()

        assertFalse(viewModel.uiState.value.enPause)
    }

    @Test
    fun `tick_running_updatesElapsedTimeFromClock`() {
        val viewModel = createViewModel()
        viewModel.demarrer()

        avancer(3_000)

        assertEquals(3_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `tick_clockJumpsAhead_elapsedFollowsClockNotTickCount`() {
        val viewModel = createViewModel()
        viewModel.demarrer()

        avancer(90_000)

        assertEquals(90_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `demarrer_alreadyRunning_doesNotResetStartTime`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 5_000

        viewModel.demarrer()
        avancer(5_000)

        assertEquals(10_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `mettreEnPause_running_freezesElapsedTime`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 4_000

        viewModel.mettreEnPause()
        avancer(6_000)

        assertTrue(viewModel.uiState.value.enPause)
        assertEquals(4_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `mettreEnPause_notStarted_keepsZero`() {
        val viewModel = createViewModel()

        viewModel.mettreEnPause()

        assertTrue(viewModel.uiState.value.enPause)
        assertEquals(0L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `demarrer_afterPause_resumesFromFrozenTime`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 4_000
        viewModel.mettreEnPause()
        maintenant = 10_000

        viewModel.demarrer()
        avancer(3_000)

        assertFalse(viewModel.uiState.value.enPause)
        assertEquals(7_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `tick_periodDurationReached_stopsAtDurationAndPauses`() {
        val viewModel = createViewModel()
        viewModel.demarrer()

        avancer(11 * 60_000L)

        val state = viewModel.uiState.value
        assertEquals(state.dureePeriodeMs, state.tempsEcouleMs)
        assertTrue(state.enPause)
        assertTrue(state.periodeTerminee)
        assertFalse(state.matchTermine)
    }

    @Test
    fun `demarrer_periodFinished_ignored`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(10 * 60_000L)

        viewModel.demarrer()

        assertTrue(viewModel.uiState.value.enPause)
    }

    @Test
    fun `periodeSuivante_running_resetsTimeAndPauses`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5_000)

        viewModel.periodeSuivante()
        avancer(4_000)

        val state = viewModel.uiState.value
        assertEquals(2, state.periode)
        assertEquals(0L, state.tempsEcouleMs)
        assertTrue(state.enPause)
    }

    @Test
    fun `periodeSuivante_lastPeriod_ignored`() {
        val viewModel = createViewModel()
        viewModel.periodeSuivante()

        viewModel.periodeSuivante()

        assertEquals(2, viewModel.uiState.value.periode)
    }

    @Test
    fun `matchTermine_lastPeriodFinished_true`() {
        val viewModel = createViewModel()
        viewModel.periodeSuivante()
        viewModel.demarrer()

        avancer(10 * 60_000L)

        assertTrue(viewModel.uiState.value.matchTermine)
    }

    @Test
    fun `ajouterBut_afterTwoMinutesThirty_recordsThirdMinute`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 150_000

        viewModel.ajouterButNous()

        assertEquals(3, viewModel.uiState.value.buts.single().minute)
    }

    @Test
    fun `ajouterBut_secondPeriod_recordsMinuteSinceKickOff`() {
        val viewModel = createViewModel()
        viewModel.periodeSuivante()
        viewModel.demarrer()
        maintenant = 210_000

        viewModel.ajouterButAdversaire()

        assertEquals(14, viewModel.uiState.value.buts.single().minute)
    }

    @Test
    fun `init_aCinq_splitsPlayersBetweenFieldAndBench`() {
        val state = createViewModel().uiState.value

        assertEquals(listOf("Yanis", "Lina", "Adam", "Léo", "Inès"), state.terrain.map { it.prenom })
        assertEquals(listOf("Sami", "Tom", "Jade", "Ilyès"), state.banc.map { it.prenom })
        assertEquals("FC Voisins", state.adversaire)
    }

    @Test
    fun `init_aHuit_putsEightPlayersOnField`() {
        val state = createViewModel(MatchFormat.A_HUIT).uiState.value

        assertEquals(8, state.terrain.size)
        assertEquals(1, state.banc.size)
    }

    @Test
    fun `init_defaultValues_matchStartsPausedWithNoScore`() {
        val state = createViewModel().uiState.value

        assertTrue(state.enPause)
        assertEquals(0, state.scoreNous)
        assertEquals(0, state.scoreAdversaire)
        assertEquals(1, state.periode)
        assertEquals(2, state.nombrePeriodes)
        assertEquals(10 * 60_000L, state.dureePeriodeMs)
        assertEquals(5 * 60_000L, state.intervalleRotationMs)
    }

    @Test
    fun `ajouterButNous_incrementsOurScoreWithoutScorer`() {
        val viewModel = createViewModel()

        viewModel.ajouterButNous()

        val state = viewModel.uiState.value
        assertEquals(1, state.scoreNous)
        assertEquals(0, state.scoreAdversaire)
        assertEquals(Equipe.NOUS, state.buts.single().equipe)
        assertNull(state.buts.single().buteurId)
    }

    @Test
    fun `ajouterButAdversaire_incrementsOpponentScore`() {
        val viewModel = createViewModel()

        viewModel.ajouterButAdversaire()

        assertEquals(0, viewModel.uiState.value.scoreNous)
        assertEquals(1, viewModel.uiState.value.scoreAdversaire)
    }

    @Test
    fun `ajouterBut_matchNotStarted_recordsFirstMinute`() {
        val viewModel = createViewModel()

        viewModel.ajouterButNous()

        assertEquals(1, viewModel.uiState.value.buts.single().minute)
    }

    @Test
    fun `choisirButeur_lastGoalIsOurs_setsScorer`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()

        viewModel.choisirButeur("p-7")

        assertEquals("p-7", viewModel.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_lastGoalIsOpponent_ignored`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()
        viewModel.ajouterButAdversaire()

        viewModel.choisirButeur("p-7")

        assertTrue(viewModel.uiState.value.buts.all { it.buteurId == null })
    }

    @Test
    fun `choisirButeur_playerOnBench_ignored`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()

        viewModel.choisirButeur("p-10")

        assertNull(viewModel.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_noGoal_ignored`() {
        val viewModel = createViewModel()

        viewModel.choisirButeur("p-7")

        assertTrue(viewModel.uiState.value.buts.isEmpty())
    }

    @Test
    fun `annulerDernierBut_removesOnlyLastGoal`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()
        viewModel.ajouterButAdversaire()

        viewModel.annulerDernierBut()

        val state = viewModel.uiState.value
        assertEquals(1, state.scoreNous)
        assertEquals(0, state.scoreAdversaire)
    }

    @Test
    fun `annulerDernierBut_noGoal_keepsScoreAtZero`() {
        val viewModel = createViewModel()

        viewModel.annulerDernierBut()

        assertEquals(0, viewModel.uiState.value.scoreNous)
        assertEquals(0, viewModel.uiState.value.scoreAdversaire)
    }

    @Test
    fun `tick_running_decrementsRotationCountdown`() {
        val viewModel = createViewModel()
        viewModel.demarrer()

        avancer(60_000)

        assertEquals(4 * 60_000L, viewModel.uiState.value.rotationRestanteMs)
        assertFalse(viewModel.uiState.value.alerteRotation)
    }

    @Test
    fun `tick_paused_rotationCountdownFrozen`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(60_000)
        viewModel.mettreEnPause()

        avancer(120_000)

        assertEquals(4 * 60_000L, viewModel.uiState.value.rotationRestanteMs)
    }

    @Test
    fun `tick_rotationIntervalReached_raisesAlertAndSignal`() {
        val viewModel = createViewModel()
        viewModel.demarrer()

        avancer(5 * 60_000L)

        val state = viewModel.uiState.value
        assertTrue(state.alerteRotation)
        assertTrue(state.signalRotationEnAttente)
        assertEquals(0L, state.rotationRestanteMs)
        assertFalse(state.enPause)
    }

    @Test
    fun `signalRotationDeclenche_alertRaised_consumesSignalKeepsAlert`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L)

        viewModel.signalRotationDeclenche()

        assertFalse(viewModel.uiState.value.signalRotationEnAttente)
        assertTrue(viewModel.uiState.value.alerteRotation)
    }

    @Test
    fun `tick_alertNotClosed_signalNotRaisedAgain`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L)
        viewModel.signalRotationDeclenche()

        avancer(30_000)

        assertFalse(viewModel.uiState.value.signalRotationEnAttente)
        assertTrue(viewModel.uiState.value.alerteRotation)
    }

    @Test
    fun `fermerAlerteRotation_restartsCountdownFromNow`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L + 20_000L)

        viewModel.fermerAlerteRotation()
        avancer(60_000)

        val state = viewModel.uiState.value
        assertFalse(state.alerteRotation)
        assertEquals(4 * 60_000L, state.rotationRestanteMs)
    }

    @Test
    fun `fermerAlerteRotation_noAlert_ignored`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(60_000)

        viewModel.fermerAlerteRotation()
        avancer(60_000)

        assertEquals(3 * 60_000L, viewModel.uiState.value.rotationRestanteMs)
    }

    @Test
    fun `tick_rotationDueAtPeriodEnd_noAlert`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L)
        viewModel.fermerAlerteRotation()

        avancer(5 * 60_000L)

        val state = viewModel.uiState.value
        assertTrue(state.periodeTerminee)
        assertFalse(state.alerteRotation)
        assertFalse(state.signalRotationEnAttente)
    }

    @Test
    fun `periodeSuivante_resetsRotationCountdownAndAlert`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L)

        viewModel.periodeSuivante()

        val state = viewModel.uiState.value
        assertFalse(state.alerteRotation)
        assertFalse(state.signalRotationEnAttente)
        assertEquals(state.intervalleRotationMs, state.rotationRestanteMs)
    }

    @Test
    fun `reglerIntervalleRotation_validMinutes_updatesIntervalFromNow`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(60_000)

        viewModel.reglerIntervalleRotation(3)
        avancer(60_000)

        val state = viewModel.uiState.value
        assertEquals(3 * 60_000L, state.intervalleRotationMs)
        assertEquals(2 * 60_000L, state.rotationRestanteMs)
    }

    @Test
    fun `reglerIntervalleRotation_zero_ignored`() {
        val viewModel = createViewModel()

        viewModel.reglerIntervalleRotation(0)

        assertEquals(5 * 60_000L, viewModel.uiState.value.intervalleRotationMs)
    }

    @Test
    fun `selectionnerSortant_playerOnField_selectsPlayer`() {
        val viewModel = createViewModel()

        viewModel.selectionnerSortant("p-7")

        assertEquals("Léo", viewModel.uiState.value.joueurSortant?.prenom)
    }

    @Test
    fun `selectionnerSortant_playerOnBench_ignored`() {
        val viewModel = createViewModel()

        viewModel.selectionnerSortant("p-10")

        assertNull(viewModel.uiState.value.joueurSortantId)
    }

    @Test
    fun `annulerSelection_clearsSelectedPlayer`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")

        viewModel.annulerSelection()

        assertNull(viewModel.uiState.value.joueurSortant)
        assertTrue(viewModel.uiState.value.changements.isEmpty())
    }

    @Test
    fun `faireEntrer_afterSelection_swapsPlayersInPlace`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")

        viewModel.faireEntrer("p-10")

        val state = viewModel.uiState.value
        assertEquals(listOf("Yanis", "Lina", "Adam", "Sami", "Inès"), state.terrain.map { it.prenom })
        assertEquals(listOf("Léo", "Tom", "Jade", "Ilyès"), state.banc.map { it.prenom })
        assertNull(state.joueurSortantId)
    }

    @Test
    fun `faireEntrer_afterSelection_recordsSubstitution`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 4 * 60_000L + 30_000L
        viewModel.selectionnerSortant("p-7")

        viewModel.faireEntrer("p-10")

        val changement = viewModel.uiState.value.changements.single()
        assertEquals("Léo", changement.sortant.prenom)
        assertEquals("Sami", changement.entrant.prenom)
        assertEquals(5, changement.minute)
        assertEquals(1, changement.numeroMatch)
    }

    @Test
    fun `faireEntrer_noSelection_ignored`() {
        val viewModel = createViewModel()

        viewModel.faireEntrer("p-10")

        val state = viewModel.uiState.value
        assertTrue(state.changements.isEmpty())
        assertTrue(state.banc.any { it.id == "p-10" })
    }

    @Test
    fun `faireEntrer_playerNotOnBench_ignored`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")

        viewModel.faireEntrer("p-8")

        val state = viewModel.uiState.value
        assertTrue(state.changements.isEmpty())
        assertEquals("p-7", state.joueurSortantId)
    }

    @Test
    fun `faireEntrer_playerComesBack_canReenterLater`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")
        viewModel.faireEntrer("p-10")
        viewModel.selectionnerSortant("p-10")

        viewModel.faireEntrer("p-7")

        val state = viewModel.uiState.value
        assertTrue(state.terrain.any { it.id == "p-7" })
        assertTrue(state.banc.any { it.id == "p-10" })
        assertEquals(2, state.changements.size)
    }

    @Test
    fun `choisirButeur_substitutedPlayer_allowed`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")
        viewModel.faireEntrer("p-10")
        viewModel.ajouterButNous()

        viewModel.choisirButeur("p-10")

        assertEquals("p-10", viewModel.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `terminerMatch_running_stopsChronoAndShowsMatchSummary`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 90_000
        viewModel.ajouterButNous()
        viewModel.selectionnerSortant("p-7")
        viewModel.faireEntrer("p-10")

        viewModel.terminerMatch()
        avancer(60_000)

        val state = viewModel.uiState.value
        assertEquals(EcranMatch.BILAN_MATCH, state.ecran)
        assertTrue(state.enPause)
        assertEquals(90_000L, state.tempsEcouleMs)
        val resultat = state.resultats.single()
        assertEquals(1, resultat.numeroMatch)
        assertEquals("FC Voisins", resultat.adversaire)
        assertEquals(1, resultat.scoreNous)
        assertEquals(1, resultat.changements.size)
    }

    @Test
    fun `terminerMatch_rotationAlertActive_clearsAlert`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        avancer(5 * 60_000L)

        viewModel.terminerMatch()

        assertFalse(viewModel.uiState.value.alerteRotation)
        assertFalse(viewModel.uiState.value.signalRotationEnAttente)
    }

    @Test
    fun `terminerMatch_alreadyInSummary_ignored`() {
        val viewModel = createViewModel()
        viewModel.terminerMatch()

        viewModel.terminerMatch()

        assertEquals(1, viewModel.uiState.value.resultats.size)
    }

    @Test
    fun `matchSuivant_fromSummary_startsFreshMatchKeepingLineUp`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        viewModel.periodeSuivante()
        viewModel.selectionnerSortant("p-7")
        viewModel.faireEntrer("p-10")
        viewModel.ajouterButAdversaire()
        viewModel.terminerMatch()
        val terrainAvant = viewModel.uiState.value.terrain

        viewModel.matchSuivant("  AS Plaine ")

        val state = viewModel.uiState.value
        assertEquals(EcranMatch.EN_COURS, state.ecran)
        assertEquals(2, state.numeroMatch)
        assertEquals("AS Plaine", state.adversaire)
        assertEquals(1, state.periode)
        assertEquals(0L, state.tempsEcouleMs)
        assertTrue(state.enPause)
        assertTrue(state.buts.isEmpty())
        assertTrue(state.changements.isEmpty())
        assertEquals(terrainAvant, state.terrain)
        assertEquals(state.intervalleRotationMs, state.rotationRestanteMs)
        assertEquals(1, state.resultats.size)
    }

    @Test
    fun `matchSuivant_newMatch_chronoStartsFromZero`() {
        val viewModel = createViewModel()
        viewModel.demarrer()
        maintenant = 120_000
        viewModel.terminerMatch()
        viewModel.matchSuivant("AS Plaine")

        viewModel.demarrer()
        avancer(30_000)

        assertEquals(30_000L, viewModel.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `matchSuivant_duringMatch_ignored`() {
        val viewModel = createViewModel()

        viewModel.matchSuivant("AS Plaine")

        assertEquals(1, viewModel.uiState.value.numeroMatch)
        assertEquals("FC Voisins", viewModel.uiState.value.adversaire)
    }

    @Test
    fun `terminerPlateau_fromSummary_showsTournamentSummary`() {
        val viewModel = createViewModel()
        viewModel.terminerMatch()
        viewModel.matchSuivant("AS Plaine")
        viewModel.terminerMatch()

        viewModel.terminerPlateau()

        val state = viewModel.uiState.value
        assertEquals(EcranMatch.BILAN_PLATEAU, state.ecran)
        assertEquals(listOf("FC Voisins", "AS Plaine"), state.resultats.map { it.adversaire })
    }

    @Test
    fun `terminerPlateau_duringMatch_ignored`() {
        val viewModel = createViewModel()

        viewModel.terminerPlateau()

        assertEquals(EcranMatch.EN_COURS, viewModel.uiState.value.ecran)
    }

    @Test
    fun `nouveauPlateau_fromTournamentSummary_resetsResultsKeepsPlayers`() {
        val viewModel = createViewModel()
        viewModel.selectionnerSortant("p-7")
        viewModel.faireEntrer("p-10")
        viewModel.terminerMatch()
        viewModel.terminerPlateau()
        val terrainAvant = viewModel.uiState.value.terrain

        viewModel.nouveauPlateau()

        val state = viewModel.uiState.value
        assertEquals(EcranMatch.EN_COURS, state.ecran)
        assertEquals(1, state.numeroMatch)
        assertTrue(state.resultats.isEmpty())
        assertEquals(terrainAvant, state.terrain)
    }

    @Test
    fun `nouveauPlateau_notInTournamentSummary_ignored`() {
        val viewModel = createViewModel()
        viewModel.terminerMatch()

        viewModel.nouveauPlateau()

        assertEquals(EcranMatch.BILAN_MATCH, viewModel.uiState.value.ecran)
        assertEquals(1, viewModel.uiState.value.resultats.size)
    }
}
