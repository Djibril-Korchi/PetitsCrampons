package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.model.Dispositif
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchSessionTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var maintenant = 0L

    private val stockage = FakeMatchStockage()

    private fun createSession(format: MatchFormat = MatchFormat.A_CINQ) =
        MatchSession(
            scope = CoroutineScope(mainDispatcherRule.dispatcher),
            joueurs = joueursMatchExemple,
            adversaire = "FC Voisins",
            format = format,
            horloge = { maintenant },
            stockage = stockage,
        )

    private fun executerEnAttente() = mainDispatcherRule.dispatcher.scheduler.runCurrent()

    private fun tick() {
        mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(MatchSession.INTERVALLE_RAFRAICHISSEMENT_MS)
        mainDispatcherRule.dispatcher.scheduler.runCurrent()
    }

    private fun avancer(ms: Long) {
        maintenant += ms
        tick()
    }

    @Test
    fun `demarrer_paused_startsChrono`() {
        val session = createSession()

        session.demarrer()

        assertFalse(session.uiState.value.enPause)
    }

    @Test
    fun `tick_running_updatesElapsedTimeFromClock`() {
        val session = createSession()
        session.demarrer()

        avancer(3_000)

        assertEquals(3_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `tick_clockJumpsAhead_elapsedFollowsClockNotTickCount`() {
        val session = createSession()
        session.demarrer()

        avancer(90_000)

        assertEquals(90_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `demarrer_alreadyRunning_doesNotResetStartTime`() {
        val session = createSession()
        session.demarrer()
        maintenant = 5_000

        session.demarrer()
        avancer(5_000)

        assertEquals(10_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `mettreEnPause_running_freezesElapsedTime`() {
        val session = createSession()
        session.demarrer()
        maintenant = 4_000

        session.mettreEnPause()
        avancer(6_000)

        assertTrue(session.uiState.value.enPause)
        assertEquals(4_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `mettreEnPause_notStarted_keepsZero`() {
        val session = createSession()

        session.mettreEnPause()

        assertTrue(session.uiState.value.enPause)
        assertEquals(0L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `demarrer_afterPause_resumesFromFrozenTime`() {
        val session = createSession()
        session.demarrer()
        maintenant = 4_000
        session.mettreEnPause()
        maintenant = 10_000

        session.demarrer()
        avancer(3_000)

        assertFalse(session.uiState.value.enPause)
        assertEquals(7_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `tick_periodDurationReached_stopsAtDurationAndPauses`() {
        val session = createSession()
        session.demarrer()

        avancer(11 * 60_000L)

        val state = session.uiState.value
        assertEquals(state.dureePeriodeMs, state.tempsEcouleMs)
        assertTrue(state.enPause)
        assertTrue(state.periodeTerminee)
        assertFalse(state.matchTermine)
    }

    @Test
    fun `demarrer_periodFinished_ignored`() {
        val session = createSession()
        session.demarrer()
        avancer(10 * 60_000L)

        session.demarrer()

        assertTrue(session.uiState.value.enPause)
    }

    @Test
    fun `periodeSuivante_running_resetsTimeAndPauses`() {
        val session = createSession()
        session.demarrer()
        avancer(5_000)

        session.periodeSuivante()
        avancer(4_000)

        val state = session.uiState.value
        assertEquals(2, state.periode)
        assertEquals(0L, state.tempsEcouleMs)
        assertTrue(state.enPause)
    }

    @Test
    fun `periodeSuivante_lastPeriod_ignored`() {
        val session = createSession()
        session.periodeSuivante()

        session.periodeSuivante()

        assertEquals(2, session.uiState.value.periode)
    }

    @Test
    fun `matchTermine_lastPeriodFinished_true`() {
        val session = createSession()
        session.periodeSuivante()
        session.demarrer()

        avancer(10 * 60_000L)

        assertTrue(session.uiState.value.matchTermine)
    }

    @Test
    fun `ajouterBut_afterTwoMinutesThirty_recordsThirdMinute`() {
        val session = createSession()
        session.demarrer()
        maintenant = 150_000

        session.ajouterButNous()

        assertEquals(3, session.uiState.value.buts.single().minute)
    }

    @Test
    fun `ajouterBut_secondPeriod_recordsMinuteSinceKickOff`() {
        val session = createSession()
        session.periodeSuivante()
        session.demarrer()
        maintenant = 210_000

        session.ajouterButAdversaire()

        assertEquals(14, session.uiState.value.buts.single().minute)
    }

    @Test
    fun `init_aCinq_splitsPlayersBetweenFieldAndBench`() {
        val state = createSession().uiState.value

        assertEquals(listOf("Yanis", "Lina", "Adam", "Léo", "Inès"), state.terrain.map { it.prenom })
        assertEquals(listOf("Sami", "Tom", "Jade", "Ilyès"), state.banc.map { it.prenom })
        assertEquals("FC Voisins", state.adversaire)
    }

    @Test
    fun `init_aHuit_putsEightPlayersOnField`() {
        val state = createSession(MatchFormat.A_HUIT).uiState.value

        assertEquals(8, state.terrain.size)
        assertEquals(1, state.banc.size)
    }

    @Test
    fun `init_defaultValues_matchStartsPausedWithNoScore`() {
        val state = createSession().uiState.value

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
        val session = createSession()

        session.ajouterButNous()

        val state = session.uiState.value
        assertEquals(1, state.scoreNous)
        assertEquals(0, state.scoreAdversaire)
        assertEquals(Equipe.NOUS, state.buts.single().equipe)
        assertNull(state.buts.single().buteurId)
    }

    @Test
    fun `ajouterButAdversaire_incrementsOpponentScore`() {
        val session = createSession()

        session.ajouterButAdversaire()

        assertEquals(0, session.uiState.value.scoreNous)
        assertEquals(1, session.uiState.value.scoreAdversaire)
    }

    @Test
    fun `ajouterBut_matchNotStarted_recordsFirstMinute`() {
        val session = createSession()

        session.ajouterButNous()

        assertEquals(1, session.uiState.value.buts.single().minute)
    }

    @Test
    fun `choisirButeur_lastGoalIsOurs_setsScorer`() {
        val session = createSession()
        session.ajouterButNous()

        session.choisirButeur("p-7")

        assertEquals("p-7", session.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_lastGoalIsOpponent_ignored`() {
        val session = createSession()
        session.ajouterButNous()
        session.ajouterButAdversaire()

        session.choisirButeur("p-7")

        assertTrue(session.uiState.value.buts.all { it.buteurId == null })
    }

    @Test
    fun `choisirButeur_playerOnBench_ignored`() {
        val session = createSession()
        session.ajouterButNous()

        session.choisirButeur("p-10")

        assertNull(session.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_noGoal_ignored`() {
        val session = createSession()

        session.choisirButeur("p-7")

        assertTrue(session.uiState.value.buts.isEmpty())
    }

    @Test
    fun `annulerDernierBut_removesOnlyLastGoal`() {
        val session = createSession()
        session.ajouterButNous()
        session.ajouterButAdversaire()

        session.annulerDernierBut()

        val state = session.uiState.value
        assertEquals(1, state.scoreNous)
        assertEquals(0, state.scoreAdversaire)
    }

    @Test
    fun `annulerDernierBut_noGoal_keepsScoreAtZero`() {
        val session = createSession()

        session.annulerDernierBut()

        assertEquals(0, session.uiState.value.scoreNous)
        assertEquals(0, session.uiState.value.scoreAdversaire)
    }

    @Test
    fun `tick_running_decrementsRotationCountdown`() {
        val session = createSession()
        session.demarrer()

        avancer(60_000)

        assertEquals(4 * 60_000L, session.uiState.value.rotationRestanteMs)
        assertFalse(session.uiState.value.alerteRotation)
    }

    @Test
    fun `tick_paused_rotationCountdownFrozen`() {
        val session = createSession()
        session.demarrer()
        avancer(60_000)
        session.mettreEnPause()

        avancer(120_000)

        assertEquals(4 * 60_000L, session.uiState.value.rotationRestanteMs)
    }

    @Test
    fun `tick_rotationIntervalReached_raisesAlertAndSignal`() {
        val session = createSession()
        session.demarrer()

        avancer(5 * 60_000L)

        val state = session.uiState.value
        assertTrue(state.alerteRotation)
        assertTrue(state.signalRotationEnAttente)
        assertEquals(0L, state.rotationRestanteMs)
        assertFalse(state.enPause)
    }

    @Test
    fun `signalRotationDeclenche_alertRaised_consumesSignalKeepsAlert`() {
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L)

        session.signalRotationDeclenche()

        assertFalse(session.uiState.value.signalRotationEnAttente)
        assertTrue(session.uiState.value.alerteRotation)
    }

    @Test
    fun `tick_alertNotClosed_signalNotRaisedAgain`() {
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L)
        session.signalRotationDeclenche()

        avancer(30_000)

        assertFalse(session.uiState.value.signalRotationEnAttente)
        assertTrue(session.uiState.value.alerteRotation)
    }

    @Test
    fun `fermerAlerteRotation_restartsCountdownFromNow`() {
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L + 20_000L)

        session.fermerAlerteRotation()
        avancer(60_000)

        val state = session.uiState.value
        assertFalse(state.alerteRotation)
        assertEquals(4 * 60_000L, state.rotationRestanteMs)
    }

    @Test
    fun `fermerAlerteRotation_noAlert_ignored`() {
        val session = createSession()
        session.demarrer()
        avancer(60_000)

        session.fermerAlerteRotation()
        avancer(60_000)

        assertEquals(3 * 60_000L, session.uiState.value.rotationRestanteMs)
    }

    @Test
    fun `tick_rotationDueAtPeriodEnd_noAlert`() {
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L)
        session.fermerAlerteRotation()

        avancer(5 * 60_000L)

        val state = session.uiState.value
        assertTrue(state.periodeTerminee)
        assertFalse(state.alerteRotation)
        assertFalse(state.signalRotationEnAttente)
    }

    @Test
    fun `periodeSuivante_resetsRotationCountdownAndAlert`() {
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L)

        session.periodeSuivante()

        val state = session.uiState.value
        assertFalse(state.alerteRotation)
        assertFalse(state.signalRotationEnAttente)
        assertEquals(state.intervalleRotationMs, state.rotationRestanteMs)
    }

    @Test
    fun `reglerIntervalleRotation_validMinutes_updatesIntervalFromNow`() {
        val session = createSession()
        session.demarrer()
        avancer(60_000)

        session.reglerIntervalleRotation(3)
        avancer(60_000)

        val state = session.uiState.value
        assertEquals(3 * 60_000L, state.intervalleRotationMs)
        assertEquals(2 * 60_000L, state.rotationRestanteMs)
    }

    @Test
    fun `reglerIntervalleRotation_zero_ignored`() {
        val session = createSession()

        session.reglerIntervalleRotation(0)

        assertEquals(5 * 60_000L, session.uiState.value.intervalleRotationMs)
    }

    @Test
    fun `selectionnerSortant_playerOnField_selectsPlayer`() {
        val session = createSession()

        session.selectionnerSortant("p-7")

        assertEquals("Léo", session.uiState.value.joueurSortant?.prenom)
    }

    @Test
    fun `selectionnerSortant_playerOnBench_ignored`() {
        val session = createSession()

        session.selectionnerSortant("p-10")

        assertNull(session.uiState.value.joueurSortantId)
    }

    @Test
    fun `annulerSelection_clearsSelectedPlayer`() {
        val session = createSession()
        session.selectionnerSortant("p-7")

        session.annulerSelection()

        assertNull(session.uiState.value.joueurSortant)
        assertTrue(session.uiState.value.changements.isEmpty())
    }

    @Test
    fun `faireEntrer_afterSelection_swapsPlayersInPlace`() {
        val session = createSession()
        session.selectionnerSortant("p-7")

        session.faireEntrer("p-10")

        val state = session.uiState.value
        assertEquals(listOf("Yanis", "Lina", "Adam", "Sami", "Inès"), state.terrain.map { it.prenom })
        assertEquals(listOf("Léo", "Tom", "Jade", "Ilyès"), state.banc.map { it.prenom })
        assertNull(state.joueurSortantId)
    }

    @Test
    fun `faireEntrer_afterSelection_recordsSubstitution`() {
        val session = createSession()
        session.demarrer()
        maintenant = 4 * 60_000L + 30_000L
        session.selectionnerSortant("p-7")

        session.faireEntrer("p-10")

        val changement = session.uiState.value.changements.single()
        assertEquals("Léo", changement.sortant.prenom)
        assertEquals("Sami", changement.entrant.prenom)
        assertEquals(5, changement.minute)
        assertEquals(1, changement.numeroMatch)
    }

    @Test
    fun `faireEntrer_noSelection_ignored`() {
        val session = createSession()

        session.faireEntrer("p-10")

        val state = session.uiState.value
        assertTrue(state.changements.isEmpty())
        assertTrue(state.banc.any { it.id == "p-10" })
    }

    @Test
    fun `faireEntrer_playerNotOnBench_ignored`() {
        val session = createSession()
        session.selectionnerSortant("p-7")

        session.faireEntrer("p-8")

        val state = session.uiState.value
        assertTrue(state.changements.isEmpty())
        assertEquals("p-7", state.joueurSortantId)
    }

    @Test
    fun `faireEntrer_playerComesBack_canReenterLater`() {
        val session = createSession()
        session.selectionnerSortant("p-7")
        session.faireEntrer("p-10")
        session.selectionnerSortant("p-10")

        session.faireEntrer("p-7")

        val state = session.uiState.value
        assertTrue(state.terrain.any { it.id == "p-7" })
        assertTrue(state.banc.any { it.id == "p-10" })
        assertEquals(2, state.changements.size)
    }

    @Test
    fun `choisirButeur_substitutedPlayer_allowed`() {
        val session = createSession()
        session.selectionnerSortant("p-7")
        session.faireEntrer("p-10")
        session.ajouterButNous()

        session.choisirButeur("p-10")

        assertEquals("p-10", session.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `terminerMatch_running_stopsChronoAndShowsMatchSummary`() {
        val session = createSession()
        session.demarrer()
        maintenant = 90_000
        session.ajouterButNous()
        session.selectionnerSortant("p-7")
        session.faireEntrer("p-10")

        session.terminerMatch()
        avancer(60_000)

        val state = session.uiState.value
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
        val session = createSession()
        session.demarrer()
        avancer(5 * 60_000L)

        session.terminerMatch()

        assertFalse(session.uiState.value.alerteRotation)
        assertFalse(session.uiState.value.signalRotationEnAttente)
    }

    @Test
    fun `terminerMatch_alreadyInSummary_ignored`() {
        val session = createSession()
        session.terminerMatch()

        session.terminerMatch()

        assertEquals(1, session.uiState.value.resultats.size)
    }

    @Test
    fun `matchSuivant_fromSummary_startsFreshMatchKeepingLineUp`() {
        val session = createSession()
        session.demarrer()
        session.periodeSuivante()
        session.selectionnerSortant("p-7")
        session.faireEntrer("p-10")
        session.ajouterButAdversaire()
        session.terminerMatch()
        val terrainAvant = session.uiState.value.terrain

        session.matchSuivant("  AS Plaine ")

        val state = session.uiState.value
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
        val session = createSession()
        session.demarrer()
        maintenant = 120_000
        session.terminerMatch()
        session.matchSuivant("AS Plaine")

        session.demarrer()
        avancer(30_000)

        assertEquals(30_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `matchSuivant_duringMatch_ignored`() {
        val session = createSession()

        session.matchSuivant("AS Plaine")

        assertEquals(1, session.uiState.value.numeroMatch)
        assertEquals("FC Voisins", session.uiState.value.adversaire)
    }

    @Test
    fun `terminerPlateau_fromSummary_showsTournamentSummary`() {
        val session = createSession()
        session.terminerMatch()
        session.matchSuivant("AS Plaine")
        session.terminerMatch()

        session.terminerPlateau()

        val state = session.uiState.value
        assertEquals(EcranMatch.BILAN_PLATEAU, state.ecran)
        assertEquals(listOf("FC Voisins", "AS Plaine"), state.resultats.map { it.adversaire })
    }

    @Test
    fun `terminerPlateau_duringMatch_ignored`() {
        val session = createSession()

        session.terminerPlateau()

        assertEquals(EcranMatch.EN_COURS, session.uiState.value.ecran)
    }

    @Test
    fun `nouveauPlateau_fromTournamentSummary_resetsResultsKeepsPlayers`() {
        val session = createSession()
        session.selectionnerSortant("p-7")
        session.faireEntrer("p-10")
        session.terminerMatch()
        session.terminerPlateau()
        val terrainAvant = session.uiState.value.terrain

        session.nouveauPlateau()

        val state = session.uiState.value
        assertEquals(EcranMatch.EN_COURS, state.ecran)
        assertEquals(1, state.numeroMatch)
        assertTrue(state.resultats.isEmpty())
        assertEquals(terrainAvant, state.terrain)
    }

    @Test
    fun `nouveauPlateau_notInTournamentSummary_ignored`() {
        val session = createSession()
        session.terminerMatch()

        session.nouveauPlateau()

        assertEquals(EcranMatch.BILAN_MATCH, session.uiState.value.ecran)
        assertEquals(1, session.uiState.value.resultats.size)
    }

    @Test
    fun `init_noSave_keepsInitialState`() {
        val session = createSession()

        executerEnAttente()

        assertEquals(1, session.uiState.value.numeroMatch)
        assertEquals("FC Voisins", session.uiState.value.adversaire)
        assertEquals(0, stockage.enregistrements)
    }

    @Test
    fun `action_savesStateToStorage`() {
        val session = createSession()
        executerEnAttente()

        session.ajouterButNous()
        executerEnAttente()

        assertEquals(1, stockage.sauvegarde?.buts?.size)
    }

    @Test
    fun `demarrer_savesStartTime`() {
        val session = createSession()
        executerEnAttente()
        maintenant = 1_000

        session.demarrer()
        executerEnAttente()

        assertEquals(1_000L, stockage.sauvegarde?.debutCourantMs)
    }

    @Test
    fun `tick_periodEnds_savesPausedState`() {
        val session = createSession()
        executerEnAttente()
        session.demarrer()

        avancer(10 * 60_000L)

        assertNull(stockage.sauvegarde?.debutCourantMs)
        assertEquals(10 * 60_000L, stockage.sauvegarde?.tempsCumuleMs)
    }

    @Test
    fun `init_pausedSave_restoresMatchPaused`() {
        val precedente = createSession()
        executerEnAttente()
        precedente.ajouterButNous()
        precedente.selectionnerSortant("p-7")
        precedente.faireEntrer("p-10")
        precedente.demarrer()
        maintenant = 90_000
        precedente.mettreEnPause()
        executerEnAttente()

        maintenant = 500_000
        val session = createSession()
        executerEnAttente()

        val state = session.uiState.value
        assertTrue(state.enPause)
        assertEquals(90_000L, state.tempsEcouleMs)
        assertEquals(1, state.scoreNous)
        assertTrue(state.terrain.any { it.id == "p-10" })
        assertEquals(1, state.changements.size)
    }

    @Test
    fun `init_runningSave_resumesAndCountsTimeWhileClosed`() {
        val precedente = createSession()
        executerEnAttente()
        precedente.demarrer()
        maintenant = 60_000
        executerEnAttente()

        maintenant = 150_000
        val session = createSession()
        executerEnAttente()

        val state = session.uiState.value
        assertFalse(state.enPause)
        assertEquals(150_000L, state.tempsEcouleMs)
        avancer(10_000)
        assertEquals(160_000L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `init_runningSavePeriodEndedWhileClosed_restoresPausedAtDuration`() {
        val precedente = createSession()
        executerEnAttente()
        precedente.demarrer()
        executerEnAttente()

        maintenant = 15 * 60_000L
        val session = createSession()
        executerEnAttente()

        val state = session.uiState.value
        assertTrue(state.enPause)
        assertTrue(state.periodeTerminee)
    }

    @Test
    fun `init_runningSaveRotationDueWhileClosed_raisesAlert`() {
        val precedente = createSession()
        executerEnAttente()
        precedente.demarrer()
        executerEnAttente()

        maintenant = 6 * 60_000L
        val session = createSession()
        executerEnAttente()

        assertTrue(session.uiState.value.alerteRotation)
        assertTrue(session.uiState.value.signalRotationEnAttente)
    }

    @Test
    fun `init_clockBeforeSavedStart_restoresPausedWithoutRunningTime`() {
        maintenant = 100_000
        val precedente = createSession()
        executerEnAttente()
        precedente.demarrer()
        executerEnAttente()

        maintenant = 5_000
        val session = createSession()
        executerEnAttente()

        assertTrue(session.uiState.value.enPause)
        assertEquals(0L, session.uiState.value.tempsEcouleMs)
    }

    @Test
    fun `init_actionBeforeLoadFinished_saveNotRestored`() {
        stockage.sauvegarde = MatchUiState(adversaire = "Ancien", numeroMatch = 3)
            .versSauvegarde(tempsCumuleMs = 0L, debutCourantMs = null, prochaineRotationMs = 300_000L)
        val session = createSession()

        session.ajouterButAdversaire()
        executerEnAttente()

        assertEquals("FC Voisins", session.uiState.value.adversaire)
        assertEquals(1, session.uiState.value.scoreAdversaire)
        assertEquals("FC Voisins", stockage.sauvegarde?.adversaire)
    }

    @Test
    fun `enregistrer_storageFails_sessionKeepsWorking`() {
        val session = createSession()
        executerEnAttente()
        stockage.shouldFail = true

        session.ajouterButNous()
        executerEnAttente()

        assertEquals(1, session.uiState.value.scoreNous)
    }

    private fun idsTerrain(session: MatchSession) = session.uiState.value.terrain.map { it.id }

    private fun idsBanc(session: MatchSession) = session.uiState.value.banc.map { it.id }

    @Test
    fun `preparer_notStarted_appliesParametres`() {
        val session = createSession()

        session.preparer(
            joueursMatchExemple,
            null,
            Parametres(nombrePeriodes = 3, dureePeriodeMinutes = 8, intervalleRotationMinutes = 4),
        )

        val state = session.uiState.value
        assertEquals(3, state.nombrePeriodes)
        assertEquals(480_000L, state.dureePeriodeMs)
        assertEquals(240_000L, state.intervalleRotationMs)
        assertEquals(240_000L, state.rotationRestanteMs)
    }

    @Test
    fun `preparer_notStarted_rotationFollowsNewInterval`() {
        val session = createSession()
        session.preparer(joueursMatchExemple, null, Parametres(intervalleRotationMinutes = 4))
        session.demarrer()

        avancer(240_000)

        assertTrue(session.uiState.value.alerteRotation)
    }

    @Test
    fun `preparer_withComposition_putsStartersOnFieldInOrder`() {
        val session = createSession()
        val composition = Composition(emplacements = listOf("p-9", "p-5", "p-2", "p-10", "p-8"))

        session.preparer(joueursMatchExemple, composition, Parametres())

        assertEquals(listOf("p-9", "p-5", "p-2", "p-10", "p-8"), idsTerrain(session))
        assertEquals(listOf("p-1", "p-3", "p-4", "p-7"), idsBanc(session))
    }

    @Test
    fun `preparer_incompleteComposition_fillsFieldWithAvailablePlayers`() {
        val session = createSession()
        val composition = Composition(emplacements = listOf("p-9", null, null, null, null))

        session.preparer(joueursMatchExemple, composition, Parametres())

        assertEquals(listOf("p-9", "p-1", "p-3", "p-4", "p-7"), idsTerrain(session))
    }

    @Test
    fun `preparer_absentOrArchivedPlayers_excluded`() {
        val session = createSession()
        val joueurs = joueursMatchExemple.map {
            when (it.id) {
                "p-3" -> it.copy(estPresent = false)
                "p-4" -> it.copy(estArchive = true)
                else -> it
            }
        }

        session.preparer(joueurs, null, Parametres())

        val tous = idsTerrain(session) + idsBanc(session)
        assertEquals(7, tous.size)
        assertFalse("p-3" in tous)
        assertFalse("p-4" in tous)
    }

    @Test
    fun `preparer_compositionWithUnavailablePlayer_skipsHim`() {
        val session = createSession()
        val joueurs = joueursMatchExemple.map { if (it.id == "p-9") it.copy(estPresent = false) else it }
        val composition = Composition(emplacements = listOf("p-9", "p-5", null, null, null))

        session.preparer(joueurs, composition, Parametres())

        assertEquals(listOf("p-5", "p-1", "p-3", "p-4", "p-7"), idsTerrain(session))
    }

    @Test
    fun `preparer_noComposition_usesDefaultFormatFromParametres`() {
        val session = createSession()

        session.preparer(joueursMatchExemple, null, Parametres(formatParDefaut = MatchFormat.A_HUIT))

        assertEquals(MatchFormat.A_HUIT, session.uiState.value.format)
        assertEquals(8, session.uiState.value.terrain.size)
        assertEquals(listOf("p-9"), idsBanc(session))
    }

    @Test
    fun `preparer_compositionFormat_overridesParametres`() {
        val session = createSession()
        val composition = Composition(dispositif = Dispositif.parDefaut(MatchFormat.A_HUIT))

        session.preparer(joueursMatchExemple, composition, Parametres(formatParDefaut = MatchFormat.A_CINQ))

        assertEquals(MatchFormat.A_HUIT, session.uiState.value.format)
        assertEquals(8, session.uiState.value.terrain.size)
    }

    @Test
    fun `preparer_started_ignored`() {
        val session = createSession()
        session.demarrer()
        val terrainAvant = idsTerrain(session)

        session.preparer(joueursMatchExemple.reversed(), null, Parametres(nombrePeriodes = 4))

        assertEquals(terrainAvant, idsTerrain(session))
        assertEquals(2, session.uiState.value.nombrePeriodes)
    }

    @Test
    fun `preparer_afterGoal_ignored`() {
        val session = createSession()
        session.ajouterButAdversaire()

        session.preparer(joueursMatchExemple, null, Parametres(nombrePeriodes = 4))

        assertEquals(2, session.uiState.value.nombrePeriodes)
    }

    @Test
    fun `changerAdversaire_notStarted_updatesOpponent`() {
        val session = createSession()

        session.changerAdversaire("AS Plaine")

        assertEquals("AS Plaine", session.uiState.value.adversaire)
    }

    @Test
    fun `changerAdversaire_notStarted_saves`() {
        val session = createSession()
        executerEnAttente()

        session.changerAdversaire("AS Plaine")
        executerEnAttente()

        assertEquals("AS Plaine", stockage.sauvegarde?.adversaire)
    }

    @Test
    fun `changerAdversaire_started_ignored`() {
        val session = createSession()
        session.demarrer()

        session.changerAdversaire("AS Plaine")

        assertEquals("FC Voisins", session.uiState.value.adversaire)
    }

    @Test
    fun `changerAdversaire_onBilan_ignored`() {
        val session = createSession()
        session.terminerMatch()

        session.changerAdversaire("AS Plaine")

        assertEquals("FC Voisins", session.uiState.value.adversaire)
    }
}
