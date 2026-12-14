package com.example.coachfootjeune.data.sync

import androidx.work.ListenableWorker
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchSyncWorkerTest {

    @Test
    fun `syncMatches_refreshSucceeds_returnsSuccessAndStoresMatches`() = runTest {
        val repository = FakeMatchRepository(listOf(matchVoisins))

        val result = syncMatches(RefreshMatchesUseCase(repository))

        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals(listOf(matchVoisins), repository.matches.first())
    }

    @Test
    fun `syncMatches_refreshFails_returnsRetry`() = runTest {
        val repository = FakeMatchRepository().apply { shouldFail = true }

        val result = syncMatches(RefreshMatchesUseCase(repository))

        assertEquals(ListenableWorker.Result.retry(), result)
        assertEquals(1, repository.refreshCount)
    }

    @Test(expected = CancellationException::class)
    fun `syncMatches_cancelled_rethrowsCancellation`() = runTest {
        val repository = object : MatchRepository {
            override val matches = emptyFlow<List<Match>>()
            override fun observeMatch(matchId: String) = emptyFlow<Match?>()
            override suspend fun setEventPinned(eventId: String, pinned: Boolean) = Unit
            override suspend fun setEventNote(eventId: String, note: String?) = Unit
            override suspend fun refresh() = throw CancellationException("cancelled")
        }

        syncMatches(RefreshMatchesUseCase(repository))
    }
}
