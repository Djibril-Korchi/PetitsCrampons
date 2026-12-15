package com.example.coachfootjeune.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.coachfootjeune.data.local.event.EventAnnotationEntity
import com.example.coachfootjeune.data.local.match.MatchDao
import com.example.coachfootjeune.data.local.match.MatchEntity
import com.example.coachfootjeune.data.local.match.MatchEventEntity

@Database(
    entities = [MatchEntity::class, MatchEventEntity::class, EventAnnotationEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
}
