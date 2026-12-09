package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchViewModelTest {

    private fun createViewModel(format: MatchFormat = MatchFormat.A_CINQ) =
        MatchViewModel(joueurs = joueursMatchExemple, adversaire = "FC Voisins", format = format)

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

        viewModel.choisirButeur(7)

        assertEquals(7L, viewModel.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_lastGoalIsOpponent_ignored`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()
        viewModel.ajouterButAdversaire()

        viewModel.choisirButeur(7)

        assertTrue(viewModel.uiState.value.buts.all { it.buteurId == null })
    }

    @Test
    fun `choisirButeur_playerOnBench_ignored`() {
        val viewModel = createViewModel()
        viewModel.ajouterButNous()

        viewModel.choisirButeur(9)

        assertNull(viewModel.uiState.value.buts.single().buteurId)
    }

    @Test
    fun `choisirButeur_noGoal_ignored`() {
        val viewModel = createViewModel()

        viewModel.choisirButeur(7)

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
}
