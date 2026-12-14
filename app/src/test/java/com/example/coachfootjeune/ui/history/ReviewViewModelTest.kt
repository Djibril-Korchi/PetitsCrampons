package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.usecase.ObserveMatchUseCase
import com.example.coachfootjeune.domain.usecase.ObservePlayersUseCase
import com.example.coachfootjeune.domain.usecase.SetEventNoteUseCase
import com.example.coachfootjeune.domain.usecase.SetEventPinnedUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.FakePlayerRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import com.example.coachfootjeune.testing.joueursTest
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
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
class ReviewViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val matchRepository = FakeMatchRepository().apply { setStoredMatches(listOf(matchVoisins)) }

    private fun TestScope.createViewModel(matchId: String = matchVoisins.id): ReviewViewModel {
        val viewModel = ReviewViewModel(
            matchId = matchId,
            observeMatch = ObserveMatchUseCase(matchRepository),
            observePlayers = ObservePlayersUseCase(FakePlayerRepository(joueursTest)),
            setEventPinned = SetEventPinnedUseCase(matchRepository),
            setEventNote = SetEventNoteUseCase(matchRepository),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `uiState_existingMatch_exposesAllEventsWithNames`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(matchVoisins, state.match)
        assertEquals(listOf("evt-1", "evt-2", "evt-3"), state.items.map { it.eventId })
        assertEquals("Léo", state.items.first().joueurNom)
        assertEquals(0, state.nombreEpingles)
        assertNull(state.error)
    }

    @Test
    fun `uiState_unknownMatch_setsIntrouvable`() = runTest {
        val viewModel = createViewModel(matchId = "m-inconnu")
        advanceUntilIdle()

        assertEquals(ReviewError.INTROUVABLE, viewModel.uiState.value.error)
    }

    @Test
    fun `uiState_repositoryError_setsChargement`() = runTest {
        matchRepository.observeError = IllegalStateException("db")
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(ReviewError.CHARGEMENT, viewModel.uiState.value.error)
    }

    @Test
    fun `setPinned_true_pinsEventAndCountsIt`() = runTest {
        val viewModel = createViewModel()

        viewModel.setPinned("evt-2", true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.items.single { it.eventId == "evt-2" }.estEpingle)
        assertEquals(1, state.nombreEpingles)
    }

    @Test
    fun `setSeulementEpingles_true_keepsOnlyPinnedEvents`() = runTest {
        val viewModel = createViewModel()
        viewModel.setPinned("evt-3", true)
        advanceUntilIdle()

        viewModel.setSeulementEpingles(true)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.seulementEpingles)
        assertEquals(listOf("evt-3"), state.items.map { it.eventId })
    }

    @Test
    fun `setSeulementEpingles_noPinned_returnsEmptyItems`() = runTest {
        val viewModel = createViewModel()

        viewModel.setSeulementEpingles(true)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.items.isEmpty())
        assertEquals(matchVoisins.id, viewModel.uiState.value.match?.id)
    }

    @Test
    fun `saveNote_text_savesTrimmedNote`() = runTest {
        val viewModel = createViewModel()

        viewModel.saveNote("evt-1", "  Belle frappe ")
        advanceUntilIdle()

        assertEquals("Belle frappe", viewModel.uiState.value.items.first().noteCoach)
    }

    @Test
    fun `setPinned_writeFails_setsEnregistrementThenClearsOnShown`() = runTest {
        matchRepository.writeError = IllegalStateException("disk")
        val viewModel = createViewModel()

        viewModel.setPinned("evt-1", true)
        advanceUntilIdle()
        assertEquals(ReviewError.ENREGISTREMENT, viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.items.first().estEpingle)

        viewModel.onErrorShown()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.error)
    }
}
