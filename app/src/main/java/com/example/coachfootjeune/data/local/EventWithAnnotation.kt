package com.example.coachfootjeune.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class EventWithAnnotation(
    @Embedded val event: MatchEventEntity,
    @Relation(parentColumn = "id", entityColumn = "eventId")
    val annotation: EventAnnotationEntity? = null,
)
