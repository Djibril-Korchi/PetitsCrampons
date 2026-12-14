package com.example.coachfootjeune.data.local

import com.example.coachfootjeune.testing.FakePreferencesDataStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException
import java.time.Instant

class DataStoreSyncStateStoreTest {

    private val dataStore = FakePreferencesDataStore()
    private val store = DataStoreSyncStateStore(dataStore)

    @Test
    fun `lastSyncAt_neverSynced_returnsNull`() = runTest {
        assertNull(store.lastSyncAt())
    }

    @Test
    fun `setLastSyncAt_thenRead_returnsSavedInstant`() = runTest {
        val instant = Instant.parse("2026-12-14T10:00:00Z")

        store.setLastSyncAt(instant)

        assertEquals(instant, store.lastSyncAt())
    }

    @Test
    fun `setLastSyncAt_calledTwice_keepsLatest`() = runTest {
        store.setLastSyncAt(Instant.parse("2026-12-13T08:00:00Z"))
        store.setLastSyncAt(Instant.parse("2026-12-14T10:00:00Z"))

        assertEquals(Instant.parse("2026-12-14T10:00:00Z"), store.lastSyncAt())
    }

    @Test
    fun `lastSyncAt_readFails_returnsNull`() = runTest {
        store.setLastSyncAt(Instant.parse("2026-12-14T10:00:00Z"))
        dataStore.readError = IOException("corrupted")

        assertNull(store.lastSyncAt())
    }

    @Test(expected = IllegalStateException::class)
    fun `lastSyncAt_unexpectedError_propagates`() = runTest {
        dataStore.readError = IllegalStateException("bug")

        store.lastSyncAt()
    }
}
