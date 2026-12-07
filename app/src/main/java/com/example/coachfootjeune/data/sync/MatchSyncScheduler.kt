package com.example.coachfootjeune.data.sync

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MatchSyncScheduler(private val workManager: () -> WorkManager) {

    fun schedulePeriodicSync() {
        workManager().enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            buildMatchSyncRequest(),
        )
    }

    companion object {
        const val UNIQUE_WORK_NAME = "match_sync"
        const val SYNC_INTERVAL_MINUTES = 15L
        const val BACKOFF_DELAY_MINUTES = 1L

        fun buildMatchSyncRequest(): PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<MatchSyncWorker>(SYNC_INTERVAL_MINUTES, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_DELAY_MINUTES, TimeUnit.MINUTES)
                .build()
    }
}
