package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.data.local.event.EventAnnotationEntity
import com.example.coachfootjeune.testing.FakeMatchDao
import com.example.coachfootjeune.testing.FakeMatchRemoteDataSource
import com.example.coachfootjeune.testing.FakeSyncStateStore
import com.example.coachfootjeune.testing.matchPlaine
import com.example.coachfootjeune.testing.matchVoisins
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class OfflineFirstMatchRepositoryTest {

    private val dao = FakeMatchDao()
    private val remote = FakeMatchRemoteDataSource(listOf(matchPlaine, matchVoisins))
    private val syncState = FakeSyncStateStore()
    private val now = Instant.parse("2026-12-14T10:00:00Z")
    private val repository = OfflineFirstMatchRepository(dao, remote, syncState, Clock.fixed(now, ZoneOffset.UTC))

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

    @Test
    fun `refresh_remoteMatches_writtenInSingleTransaction`() = runTest {
        repository.refresh()

        assertEquals(1, dao.refreshTransactionCount)
        assertEquals(0, dao.writesOutsideTransaction)
    }

    @Test
    fun `refresh_remoteFails_noTransactionStarted`() = runTest {
        remote.shouldFail = true

        runCatching { repository.refresh() }

        assertEquals(0, dao.refreshTransactionCount)
        assertTrue(dao.matches.value.isEmpty())
    }

    @Test
    fun `setEventPinned_noAnnotation_createsPinWithoutNote`() = runTest {
        repository.setEventPinned("evt-2", true)

        assertEquals(EventAnnotationEntity("evt-2", estEpingle = true, note = null), dao.annotations.value["evt-2"])
    }

    @Test
    fun `setEventNote_noAnnotation_createsNoteWithoutPin`() = runTest {
        repository.setEventNote("evt-2", "À revoir")

        assertEquals(EventAnnotationEntity("evt-2", estEpingle = false, note = "À revoir"), dao.annotations.value["evt-2"])
    }

    @Test
    fun `setEventPinned_noteWrittenMeanwhile_keepsNote`() = runTest {
        dao.annotations.value = mapOf("evt-2" to EventAnnotationEntity("evt-2", note = "Écrite ailleurs"))

        repository.setEventPinned("evt-2", true)

        assertEquals(EventAnnotationEntity("evt-2", estEpingle = true, note = "Écrite ailleurs"), dao.annotations.value["evt-2"])
    }

    @Test
    fun `setEventNote_pinWrittenMeanwhile_keepsPin`() = runTest {
        dao.annotations.value = mapOf("evt-2" to EventAnnotationEntity("evt-2", estEpingle = true))

        repository.setEventNote("evt-2", "À revoir")

        assertEquals(EventAnnotationEntity("evt-2", estEpingle = true, note = "À revoir"), dao.annotations.value["evt-2"])
    }

    @Test
    fun `setEventPinned_false_unpinsAndKeepsNote`() = runTest {
        repository.setEventPinned("evt-2", true)
        repository.setEventNote("evt-2", "À revoir")

        repository.setEventPinned("evt-2", false)

        val annotation = dao.annotations.value.getValue("evt-2")
        assertFalse(annotation.estEpingle)
        assertEquals("À revoir", annotation.note)
    }

    @Test
    fun `refresh_firstSync_fetchesAllEventsWithoutSince`() = runTest {
        repository.refresh()

        assertEquals(listOf(matchPlaine.id to null, matchVoisins.id to null), remote.fetchMatchCalls)
    }

    @Test
    fun `refresh_success_savesSyncStartTime`() = runTest {
        repository.refresh()

        assertEquals(now, syncState.lastSyncAt)
    }

    @Test
    fun `refresh_remoteFails_keepsPreviousSyncTime`() = runTest {
        val previous = Instant.parse("2026-12-13T08:00:00Z")
        syncState.lastSyncAt = previous
        remote.shouldFail = true

        runCatching { repository.refresh() }

        assertEquals(previous, syncState.lastSyncAt)
    }

    @Test
    fun `refresh_knownMatch_passesLastSyncAsSince`() = runTest {
        repository.refresh()
        remote.fetchMatchCalls.clear()

        repository.refresh()

        assertEquals(listOf(matchPlaine.id to now, matchVoisins.id to now), remote.fetchMatchCalls)
    }

    @Test
    fun `refresh_newMatchAfterSync_fetchesItWithoutSince`() = runTest {
        remote.matches = listOf(matchPlaine)
        repository.refresh()
        remote.matches = listOf(matchPlaine, matchVoisins)
        remote.fetchMatchCalls.clear()

        repository.refresh()

        assertEquals(listOf(matchPlaine.id to now, matchVoisins.id to null), remote.fetchMatchCalls)
    }

    @Test
    fun `refresh_matchDetailsInvalid_storesMatchHeader`() = runTest {
        remote.missingDetails = setOf(matchVoisins.id)

        repository.refresh()

        val stored = repository.observeMatch(matchVoisins.id).first()!!
        assertEquals(matchVoisins.adversaire, stored.adversaire)
        assertTrue(stored.evenements.isEmpty())
    }
}
