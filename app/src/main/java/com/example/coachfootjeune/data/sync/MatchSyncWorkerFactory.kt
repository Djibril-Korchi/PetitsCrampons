package com.example.coachfootjeune.data.sync

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase

class MatchSyncWorkerFactory(
    private val refreshMatches: () -> RefreshMatchesUseCase,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        MatchSyncWorker::class.java.name -> MatchSyncWorker(appContext, workerParameters, refreshMatches())
        else -> null
    }
}
