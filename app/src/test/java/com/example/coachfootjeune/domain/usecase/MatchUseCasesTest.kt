package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveMatchesUseCaseTest {

    @Test
    fun `invoke_afterRefresh_emitsRepositoryMatches`() = runTest {
        val repository = FakeMatchRepository(listOf(matchVoisins))
        repository.refresh()

        assertEquals(listOf(matchVoisins), ObserveMatchesUseCase(repository)().first())
    }
}

class RefreshMatchesUseCaseTest {

    @Test
    fun `invoke_callsRepositoryRefresh`() = runTest {
        val repository = FakeMatchRepository()

        RefreshMatchesUseCase(repository)()

        assertEquals(1, repository.refreshCount)
    }
}
