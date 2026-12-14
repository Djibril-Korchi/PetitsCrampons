package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveMatchUseCaseTest {

    private val repository = FakeMatchRepository().apply { setStoredMatches(listOf(matchVoisins)) }

    @Test
    fun `invoke_existingId_emitsMatch`() = runTest {
        assertEquals(matchVoisins, ObserveMatchUseCase(repository)(matchVoisins.id).first())
    }

    @Test
    fun `invoke_unknownId_emitsNull`() = runTest {
        assertNull(ObserveMatchUseCase(repository)("m-inconnu").first())
    }
}
