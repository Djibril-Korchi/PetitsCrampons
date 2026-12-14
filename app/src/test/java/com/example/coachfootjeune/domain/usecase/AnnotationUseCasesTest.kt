package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.testing.FakeMatchRepository
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetEventPinnedUseCaseTest {

    private val repository = FakeMatchRepository().apply { setStoredMatches(listOf(matchVoisins)) }

    private suspend fun event() = repository.observeMatch(matchVoisins.id).first()!!.evenements.single { it.id == "evt-2" }

    @Test
    fun `invoke_true_pinsEvent`() = runTest {
        SetEventPinnedUseCase(repository)("evt-2", true)

        assertTrue(event().estEpingle)
    }

    @Test
    fun `invoke_false_unpinsEvent`() = runTest {
        SetEventPinnedUseCase(repository)("evt-2", true)

        SetEventPinnedUseCase(repository)("evt-2", false)

        assertFalse(event().estEpingle)
    }
}

class SetEventNoteUseCaseTest {

    private val repository = FakeMatchRepository().apply { setStoredMatches(listOf(matchVoisins)) }
    private val useCase = SetEventNoteUseCase(repository)

    private suspend fun note() =
        repository.observeMatch(matchVoisins.id).first()!!.evenements.single { it.id == "evt-2" }.noteCoach

    @Test
    fun `invoke_text_trimsAndSaves`() = runTest {
        useCase("evt-2", "  Rester debout  ")

        assertEquals("Rester debout", note())
    }

    @Test
    fun `invoke_blankOrNull_clearsNote`() = runTest {
        useCase("evt-2", "Note")
        useCase("evt-2", "   ")
        assertNull(note())

        useCase("evt-2", "Note")
        useCase("evt-2", null)
        assertNull(note())
    }

    @Test
    fun `invoke_tooLong_truncatesToMaxLength`() = runTest {
        useCase("evt-2", "a".repeat(SetEventNoteUseCase.NOTE_MAX_LENGTH + 20))

        assertEquals(SetEventNoteUseCase.NOTE_MAX_LENGTH, note()?.length)
    }
}
