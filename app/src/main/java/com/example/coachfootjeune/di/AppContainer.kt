package com.example.coachfootjeune.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import com.example.coachfootjeune.data.local.AppDatabase
import com.example.coachfootjeune.data.local.MIGRATION_1_2
import com.example.coachfootjeune.data.network.JsonMatchRemoteDataSource
import com.example.coachfootjeune.data.repository.InMemoryPlayerRepository
import com.example.coachfootjeune.data.repository.OfflineFirstMatchRepository
import com.example.coachfootjeune.data.sync.MatchSyncScheduler
import com.example.coachfootjeune.data.sync.MatchSyncWorkerFactory
import com.example.coachfootjeune.domain.repository.MatchRepository
import com.example.coachfootjeune.domain.repository.PlayerRepository
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class AppContainer(
    context: Context,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_1_2)
            .build()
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

    val playerRepository: PlayerRepository by lazy { InMemoryPlayerRepository() }

    val workerFactory: WorkerFactory = MatchSyncWorkerFactory { RefreshMatchesUseCase(matchRepository) }

    val matchSyncScheduler: MatchSyncScheduler = MatchSyncScheduler { WorkManager.getInstance(appContext) }

    private companion object {
        const val DATABASE_NAME = "coach_foot.db"
        const val MATCHES_ASSET = "matchs.json"
    }
}
