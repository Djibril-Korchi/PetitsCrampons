package com.example.coachfootjeune.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException
import java.time.Instant

class DataStoreSyncStateStore(private val dataStore: DataStore<Preferences>) : SyncStateStore {

    override suspend fun lastSyncAt(): Instant? =
        dataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .first()[LAST_SYNC_AT]
            ?.let(Instant::ofEpochMilli)

    override suspend fun setLastSyncAt(instant: Instant) {
        dataStore.edit { it[LAST_SYNC_AT] = instant.toEpochMilli() }
    }

    private companion object {
        val LAST_SYNC_AT = longPreferencesKey("last_sync_at")
    }
}
