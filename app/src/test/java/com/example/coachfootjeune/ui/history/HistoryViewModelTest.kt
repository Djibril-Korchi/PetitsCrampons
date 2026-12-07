package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.usecase.ObserveMatchesUseCase
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import com.example.coachfootjeune.testing.matchPlaine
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
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeMatchRepository(listOf(matchVoisins, matchPlaine))

    private fun createViewModel() =
        HistoryViewModel(ObserveMatchesUseCase(repository), RefreshMatchesUseCase(repository))

    @Test
    fun `uiState_initial_isLoading`() {
        assertTrue(createViewModel().uiState.value.loading)
    }

    @Test
    fun `init_refreshSucceeds_exposesMatches`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf(matchVoisins, matchPlaine), state.matches)
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun `init_refreshFails_setsLoadError`() = runTest {
        repository.shouldFail = true
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(HistoryError.CHARGEMENT, state.error)
        assertFalse(state.loading)
        assertTrue(state.matches.isEmpty())
    }

    @Test
    fun `refresh_afterFailure_clearsErrorAndLoadsMatches`() = runTest {
        repository.shouldFail = true
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        repository.shouldFail = false
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.error)
        assertEquals(2, state.matches.size)
        assertEquals(2, repository.refreshCount)
    }
}
