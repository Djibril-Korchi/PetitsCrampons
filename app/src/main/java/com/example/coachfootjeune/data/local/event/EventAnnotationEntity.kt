package com.example.coachfootjeune.data.local.event

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "event_annotations")
data class EventAnnotationEntity(
    @PrimaryKey val eventId: String,
    val estEpingle: Boolean = false,
    val note: String? = null,
)
