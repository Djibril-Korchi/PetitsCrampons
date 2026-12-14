package com.example.coachfootjeune.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.example.coachfootjeune.data.network.RemoteServerException
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import kotlinx.coroutines.CancellationException
import java.io.IOException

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
    when (error) {
        is CancellationException -> throw error
        is IOException -> ListenableWorker.Result.retry()
        is RemoteServerException ->
            if (error.isServerError) ListenableWorker.Result.retry() else ListenableWorker.Result.failure()
        else -> ListenableWorker.Result.failure()
    }
}
