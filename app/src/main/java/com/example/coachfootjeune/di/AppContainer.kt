package com.example.coachfootjeune.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import com.example.coachfootjeune.data.local.AppDatabase
import com.example.coachfootjeune.data.network.JsonMatchRemoteDataSource
import com.example.coachfootjeune.data.repository.OfflineFirstMatchRepository
import com.example.coachfootjeune.data.sync.MatchSyncScheduler
import com.example.coachfootjeune.data.sync.MatchSyncWorkerFactory
import com.example.coachfootjeune.domain.repository.MatchRepository
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import com.example.coachfootjeune.ui.match.FichierMatchStockage
import com.example.coachfootjeune.ui.match.MatchSession
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import java.io.File

class AppContainer(
    context: Context,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext

    private val applicationScope: CoroutineScope = MainScope()

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, DATABASE_NAME).build()
    }

    val matchRepository: MatchRepository by lazy {
        OfflineFirstMatchRepository(
            dao = database.matchDao(),
            remote = JsonMatchRemoteDataSource(
                readJson = { appContext.assets.open(MATCHES_ASSET).bufferedReader().use { it.readText() } },
                ioDispatcher = ioDispatcher,
            ),
        )
    }

    val workerFactory: WorkerFactory = MatchSyncWorkerFactory { RefreshMatchesUseCase(matchRepository) }

    val matchSession: MatchSession by lazy {
        MatchSession(
            scope = applicationScope,
            stockage = FichierMatchStockage(File(appContext.filesDir, MATCH_FILE)),
            ioContext = ioDispatcher,
        )
    }

    val matchSyncScheduler: MatchSyncScheduler = MatchSyncScheduler { WorkManager.getInstance(appContext) }

    private companion object {
        const val DATABASE_NAME = "coach_foot.db"
        const val MATCHES_ASSET = "matchs.json"
        const val MATCH_FILE = "match_en_cours.json"
    }
}
