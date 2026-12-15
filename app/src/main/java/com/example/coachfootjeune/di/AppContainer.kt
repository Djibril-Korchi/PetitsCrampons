package com.example.coachfootjeune.di

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.work.WorkManager
import androidx.work.WorkerFactory
import com.example.coachfootjeune.BuildConfig
import com.example.coachfootjeune.data.local.AppDatabase
import com.example.coachfootjeune.data.local.DataStoreSyncStateStore
import com.example.coachfootjeune.data.local.MIGRATION_1_2
import com.example.coachfootjeune.data.local.SyncStateStore
import com.example.coachfootjeune.data.network.JsonMatchRemoteDataSource
import com.example.coachfootjeune.data.repository.InMemoryAuthRepository
import com.example.coachfootjeune.data.repository.InMemoryCompositionRepository
import com.example.coachfootjeune.data.repository.InMemoryParametresRepository
import com.example.coachfootjeune.data.network.MatchApiClient
import com.example.coachfootjeune.data.network.MatchRemoteDataSource
import com.example.coachfootjeune.data.network.RetrofitMatchRemoteDataSource
import com.example.coachfootjeune.data.repository.InMemoryPlayerRepository
import com.example.coachfootjeune.data.repository.OfflineFirstMatchRepository
import com.example.coachfootjeune.data.sync.MatchSyncScheduler
import com.example.coachfootjeune.data.sync.MatchSyncWorkerFactory
import com.example.coachfootjeune.domain.repository.AuthRepository
import com.example.coachfootjeune.domain.repository.CompositionRepository
import com.example.coachfootjeune.domain.repository.MatchRepository
import com.example.coachfootjeune.domain.repository.ParametresRepository
import com.example.coachfootjeune.domain.repository.PlayerRepository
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
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext = context.applicationContext

    private val applicationScope: CoroutineScope = MainScope()

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, DATABASE_NAME)
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    private val syncStateStore: SyncStateStore by lazy {
        DataStoreSyncStateStore(
            PreferenceDataStoreFactory.create(produceFile = { appContext.preferencesDataStoreFile(SYNC_DATASTORE_NAME) }),
        )
    }

    private val matchRemoteDataSource: MatchRemoteDataSource by lazy {
        if (AppConfig.DEBUG) {
            JsonMatchRemoteDataSource(
                readJson = { appContext.assets.open(MATCHES_ASSET).bufferedReader().use { it.readText() } },
                ioDispatcher = ioDispatcher,
            )
        } else {
            RetrofitMatchRemoteDataSource(
                MatchApiClient.createMatchApiService(BuildConfig.API_BASE_URL, enableLogging = BuildConfig.DEBUG),
            )
        }
    }

    val matchRepository: MatchRepository by lazy {
        OfflineFirstMatchRepository(
            dao = database.matchDao(),
            remote = matchRemoteDataSource,
            syncState = syncStateStore,
        )
    }

    val playerRepository: PlayerRepository by lazy { InMemoryPlayerRepository() }

    val authRepository: AuthRepository by lazy { InMemoryAuthRepository() }

    val compositionRepository: CompositionRepository by lazy { InMemoryCompositionRepository() }

    val parametresRepository: ParametresRepository by lazy { InMemoryParametresRepository() }

    val workerFactory: WorkerFactory = MatchSyncWorkerFactory { RefreshMatchesUseCase(matchRepository) }

    val matchSession: MatchSession by lazy {
        MatchSession(
            scope = applicationScope,
            adversaire = "",
            stockage = FichierMatchStockage(File(appContext.filesDir, MATCH_FILE)),
            ioContext = ioDispatcher,
        )
    }

    val matchSyncScheduler: MatchSyncScheduler = MatchSyncScheduler { WorkManager.getInstance(appContext) }

    private companion object {
        const val DATABASE_NAME = "coach_foot.db"
        const val MATCHES_ASSET = "matchs.json"
        const val MATCH_FILE = "match_en_cours.json"
        const val SYNC_DATASTORE_NAME = "sync_state"
    }
}
