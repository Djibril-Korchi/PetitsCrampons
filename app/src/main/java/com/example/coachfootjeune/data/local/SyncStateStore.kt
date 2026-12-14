package com.example.coachfootjeune.data.local

import java.time.Instant

interface SyncStateStore {
    suspend fun lastSyncAt(): Instant?
    suspend fun setLastSyncAt(instant: Instant)
}
