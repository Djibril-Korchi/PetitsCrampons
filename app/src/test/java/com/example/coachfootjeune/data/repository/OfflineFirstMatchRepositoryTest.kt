package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.testing.FakeMatchDao
import com.example.coachfootjeune.testing.FakeMatchRemoteDataSource
import com.example.coachfootjeune.testing.matchPlaine
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFirstMatchRepositoryTest {

    private val dao = FakeMatchDao()
    private val remote = FakeMatchRemoteDataSource(listOf(matchPlaine, matchVoisins))
    private val repository = OfflineFirstMatchRepository(dao, remote)

    @Test
    fun `matches_beforeRefresh_isEmpty`() = runTest {
        assertTrue(repository.matches.first().isEmpty())
    }

    @Test
    fun `refresh_remoteMatches_storedAndSortedByDateDesc`() = runTest {
        repository.refresh()

        assertEquals(listOf(matchVoisins, matchPlaine), repository.matches.first())
    }

    @Test
    fun `observeMatch_existingId_returnsMatchWithEvents`() = runTest {
        repository.refresh()

        assertEquals(matchVoisins, repository.observeMatch(matchVoisins.id).first())
    }

    @Test
    fun `observeMatch_unknownId_returnsNull`() = runTest {
        repository.refresh()

        assertNull(repository.observeMatch("m-inconnu").first())
    }

    @Test
    fun `setEventPinned_thenNote_keepsBothOnEvent`() = runTest {
        repository.refresh()

        repository.setEventPinned("evt-2", true)
        repository.setEventNote("evt-2", "À revoir")

        val event = repository.observeMatch(matchVoisins.id).first()!!.evenements.single { it.id == "evt-2" }
        assertTrue(event.estEpingle)
        assertEquals("À revoir", event.noteCoach)
    }

    @Test
    fun `setEventNote_null_keepsPin`() = runTest {
        repository.refresh()
        repository.setEventPinned("evt-2", true)
        repository.setEventNote("evt-2", "À revoir")

        repository.setEventNote("evt-2", null)

        val event = repository.observeMatch(matchVoisins.id).first()!!.evenements.single { it.id == "evt-2" }
        assertTrue(event.estEpingle)
        assertNull(event.noteCoach)
    }

    @Test
    fun `refresh_afterAnnotation_keepsPinAndNote`() = runTest {
        repository.refresh()
        repository.setEventPinned("evt-2", true)
        repository.setEventNote("evt-2", "À revoir")

        repository.refresh()

        val event = repository.observeMatch(matchVoisins.id).first()!!.evenements.single { it.id == "evt-2" }
        assertTrue(event.estEpingle)
        assertEquals("À revoir", event.noteCoach)
    }

    @Test
    fun `refresh_calledTwice_noDuplicateEvents`() = runTest {
        repository.refresh()
        repository.refresh()

        assertEquals(2, dao.matches.value.size)
        assertEquals(matchVoisins.evenements.size, dao.events.value.size)
    }

    @Test
    fun `refresh_remoteFails_throwsAndKeepsLocalData`() = runTest {
        repository.refresh()
        remote.shouldFail = true

        val result = runCatching { repository.refresh() }

        assertTrue(result.isFailure)
        assertEquals(2, repository.matches.first().size)
    }
}
