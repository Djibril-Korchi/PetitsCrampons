package com.example.coachfootjeune.data.sync

import androidx.work.BackoffPolicy
import androidx.work.NetworkType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class MatchSyncSchedulerTest {

    private val request = MatchSyncScheduler.buildMatchSyncRequest()

    @Test
    fun `buildMatchSyncRequest_runsEveryFifteenMinutes`() {
        assertEquals(TimeUnit.MINUTES.toMillis(15), request.workSpec.intervalDuration)
    }

    @Test
    fun `buildMatchSyncRequest_requiresConnectedNetwork`() {
        assertEquals(NetworkType.CONNECTED, request.workSpec.constraints.requiredNetworkType)
    }

    @Test
    fun `buildMatchSyncRequest_usesExponentialBackoff`() {
        assertEquals(BackoffPolicy.EXPONENTIAL, request.workSpec.backoffPolicy)
        assertEquals(TimeUnit.MINUTES.toMillis(1), request.workSpec.backoffDelayDuration)
    }

    @Test
    fun `buildMatchSyncRequest_targetsMatchSyncWorker`() {
        assertEquals(MatchSyncWorker::class.java.name, request.workSpec.workerClassName)
    }
}
