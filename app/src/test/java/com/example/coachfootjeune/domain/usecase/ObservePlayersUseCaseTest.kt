package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.testing.FakePlayerRepository
import com.example.coachfootjeune.testing.joueursTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservePlayersUseCaseTest {

    @Test
    fun `invoke_emitsAllPlayersIncludingArchived`() = runTest {
        val players = ObservePlayersUseCase(FakePlayerRepository(joueursTest))().first()

        assertEquals(joueursTest, players)
    }
}
