package com.example.coachfootjeune

import android.app.Application
import androidx.work.Configuration
import com.example.coachfootjeune.di.AppContainer

class CoachFootApplication : Application(), Configuration.Provider {
    val container: AppContainer by lazy { AppContainer(this) }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(container.workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        container.matchSyncScheduler.schedulePeriodicSync()
    }
}
