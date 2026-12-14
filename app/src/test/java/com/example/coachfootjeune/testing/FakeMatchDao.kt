package com.example.coachfootjeune.testing

import com.example.coachfootjeune.data.local.EventAnnotationEntity
import com.example.coachfootjeune.data.local.EventWithAnnotation
import com.example.coachfootjeune.data.local.MatchDao
import com.example.coachfootjeune.data.local.MatchEntity
import com.example.coachfootjeune.data.local.MatchEventEntity
import com.example.coachfootjeune.data.local.MatchWithEvents
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class FakeMatchDao : MatchDao {
    val matches = MutableStateFlow<Map<String, MatchEntity>>(emptyMap())
    val events = MutableStateFlow<Map<String, MatchEventEntity>>(emptyMap())
    val annotations = MutableStateFlow<Map<String, EventAnnotationEntity>>(emptyMap())

    override fun observeMatchesWithEvents(): Flow<List<MatchWithEvents>> =
        combine(matches, events, annotations) { matchRows, eventRows, annotationRows ->
            matchRows.values.sortedByDescending { it.date }.map { match ->
                MatchWithEvents(
                    match = match,
                    events = eventRows.values
                        .filter { it.matchId == match.id }
                        .map { EventWithAnnotation(it, annotationRows[it.id]) },
                )
            }
        }

    override fun observeMatchWithEvents(matchId: String): Flow<MatchWithEvents?> =
        observeMatchesWithEvents().map { rows -> rows.firstOrNull { it.match.id == matchId } }

    override suspend fun upsertMatches(matches: List<MatchEntity>) {
        this.matches.value = this.matches.value + matches.associateBy { it.id }
    }

    override suspend fun upsertEvents(events: List<MatchEventEntity>) {
        this.events.value = this.events.value + events.associateBy { it.id }
    }

    override suspend fun getAnnotation(eventId: String): EventAnnotationEntity? = annotations.value[eventId]

    override suspend fun upsertAnnotation(annotation: EventAnnotationEntity) {
        annotations.value = annotations.value + (annotation.eventId to annotation)
    }
}
