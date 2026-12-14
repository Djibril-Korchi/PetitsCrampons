package com.example.coachfootjeune.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class MatchWithEvents(
    @Embedded val match: MatchEntity,
    @Relation(parentColumn = "id", entityColumn = "matchId", entity = MatchEventEntity::class)
    val events: List<EventWithAnnotation>,
)
