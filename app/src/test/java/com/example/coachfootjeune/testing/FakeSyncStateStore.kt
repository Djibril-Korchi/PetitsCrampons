package com.example.coachfootjeune.testing

import com.example.coachfootjeune.data.local.SyncStateStore
import java.time.Instant

class FakeSyncStateStore(var lastSyncAt: Instant? = null) : SyncStateStore {
    override suspend fun lastSyncAt(): Instant? = lastSyncAt

    override suspend fun setLastSyncAt(instant: Instant) {
        lastSyncAt = instant
    }
}
