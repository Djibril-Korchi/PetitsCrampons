package com.example.coachfootjeune.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `event_annotations` " +
                "(`eventId` TEXT NOT NULL, `estEpingle` INTEGER NOT NULL, `note` TEXT, PRIMARY KEY(`eventId`))",
        )
    }
}
