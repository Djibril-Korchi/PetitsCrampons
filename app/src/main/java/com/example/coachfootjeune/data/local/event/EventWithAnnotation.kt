package com.example.coachfootjeune.data.local.event

import androidx.room.Embedded
import androidx.room.Relation
import com.example.coachfootjeune.data.local.match.MatchEventEntity

data class EventWithAnnotation(
    @Embedded val event: MatchEventEntity,
    @Relation(parentColumn = "id", entityColumn = "eventId")
    val annotation: EventAnnotationEntity? = null,
)
