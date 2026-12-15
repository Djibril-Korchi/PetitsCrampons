package com.example.coachfootjeune.data.local.match

import androidx.room.Embedded
import androidx.room.Relation
import com.example.coachfootjeune.data.local.event.EventWithAnnotation

data class MatchWithEvents(
    @Embedded val match: MatchEntity,
    @Relation(parentColumn = "id", entityColumn = "matchId", entity = MatchEventEntity::class)
    val events: List<EventWithAnnotation>,
)
