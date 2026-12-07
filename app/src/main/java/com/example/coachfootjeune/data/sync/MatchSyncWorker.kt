package com.example.coachfootjeune.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import kotlinx.coroutines.CancellationException

class MatchSyncWorker(
    appContext: Context,
    params: WorkerParameters,
    private val refreshMatches: RefreshMatchesUseCase,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = syncMatches(refreshMatches)
}

suspend fun syncMatches(refreshMatches: RefreshMatchesUseCase): ListenableWorker.Result = try {
    refreshMatches()
    ListenableWorker.Result.success()
} catch (error: Exception) {
    if (error is CancellationException) throw error
    ListenableWorker.Result.retry()
}
