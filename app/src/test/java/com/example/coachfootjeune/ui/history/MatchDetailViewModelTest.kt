package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.usecase.ObserveMatchUseCase
import com.example.coachfootjeune.domain.usecase.ObservePlayersUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.FakePlayerRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import com.example.coachfootjeune.testing.joueursTest
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val matchRepository = FakeMatchRepository().apply { setStoredMatches(listOf(matchVoisins)) }
    private val playerRepository = FakePlayerRepository(joueursTest)

    private fun createViewModel(matchId: String = matchVoisins.id) = MatchDetailViewModel(
        matchId = matchId,
        observeMatch = ObserveMatchUseCase(matchRepository),
        observePlayers = ObservePlayersUseCase(playerRepository),
    )

    @Test
    fun `uiState_initial_isLoading`() {
        assertTrue(createViewModel().uiState.value.loading)
    }

    @Test
    fun `uiState_existingMatch_exposesMatchAndTimelineWithNames`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(matchVoisins, state.match)
        assertEquals(matchVoisins.evenements.size, state.timeline.size)
        assertEquals("Léo", state.timeline.first().joueurNom)
        assertFalse(state.loading)
        assertNull(state.error)
    }

    @Test
    fun `uiState_unknownMatch_setsIntrouvable`() = runTest {
        val viewModel = createViewModel(matchId = "m-inconnu")
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(MatchDetailError.INTROUVABLE, viewModel.uiState.value.error)
        assertNull(viewModel.uiState.value.match)
    }

    @Test
    fun `uiState_repositoryError_setsChargement`() = runTest {
        matchRepository.observeError = IllegalStateException("db")
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        assertEquals(MatchDetailError.CHARGEMENT, viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `uiState_playerRenamed_updatesTimeline`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        playerRepository.modifierJoueur(Player(id = "p-7", prenom = "Léon", numeroMaillot = 7))
        advanceUntilIdle()

        assertEquals("Léon", viewModel.uiState.value.timeline.first().joueurNom)
    }

    @Test
    fun `uiState_default_hasNoFilterAndListsPlayers`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(FiltreType.TOUT, state.filtreType)
        assertNull(state.filtreJoueurId)
        assertEquals(listOf(JoueurFiltrable("p-12", "Hugo"), JoueurFiltrable("p-7", "Léo")), state.joueursFiltrables)
    }

    @Test
    fun `selectFiltreType_buts_keepsOnlyGoals`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.selectFiltreType(FiltreType.BUTS)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(FiltreType.BUTS, state.filtreType)
        assertEquals(listOf("evt-1"), state.timeline.map { it.eventId })
    }

    @Test
    fun `selectFiltreJoueur_player_keepsOnlyPlayerEventsAndKeepsPlayerList`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.selectFiltreJoueur("p-12")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("p-12", state.filtreJoueurId)
        assertEquals(listOf("evt-2"), state.timeline.map { it.eventId })
        assertEquals(2, state.joueursFiltrables.size)
    }

    @Test
    fun `selectFiltres_noMatchingEvent_returnsEmptyTimelineButKeepsMatch`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.selectFiltreType(FiltreType.BUTS)
        viewModel.selectFiltreJoueur("p-12")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.timeline.isEmpty())
        assertEquals(matchVoisins, state.match)
    }

    @Test
    fun `selectFiltreJoueur_null_resetsPlayerFilter`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        viewModel.selectFiltreJoueur("p-7")
        advanceUntilIdle()

        viewModel.selectFiltreJoueur(null)
        advanceUntilIdle()

        assertEquals(matchVoisins.evenements.size, viewModel.uiState.value.timeline.size)
    }
}
