package com.example.coachfootjeune.testing

import com.example.coachfootjeune.data.local.event.EventAnnotationEntity
import com.example.coachfootjeune.data.local.event.EventWithAnnotation
import com.example.coachfootjeune.data.local.match.MatchDao
import com.example.coachfootjeune.data.local.match.MatchEntity
import com.example.coachfootjeune.data.local.match.MatchEventEntity
import com.example.coachfootjeune.data.local.match.MatchWithEvents
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeMatchDao : MatchDao {
    val matches = MutableStateFlow<Map<String, MatchEntity>>(emptyMap())
    val events = MutableStateFlow<Map<String, MatchEventEntity>>(emptyMap())
    val annotations = MutableStateFlow<Map<String, EventAnnotationEntity>>(emptyMap())

    var refreshTransactionCount = 0
        private set
    var writesOutsideTransaction = 0
        private set
    private var inTransaction = false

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

    override suspend fun getMatchIds(): List<String> = matches.value.keys.toList()

    override suspend fun insertMatch(
        id: String,
        date: String,
        adversaire: String,
        format: String,
        scoreEquipe: Int,
        scoreAdversaire: Int,
    ) {
        if (id in matches.value) return
        matches.value = matches.value + (id to MatchEntity(id, date, adversaire, format, scoreEquipe, scoreAdversaire))
    }

    override suspend fun upsertMatches(matches: List<MatchEntity>) {
        if (!inTransaction) writesOutsideTransaction++
        this.matches.value = this.matches.value + matches.associateBy { it.id }
    }

    override suspend fun upsertEvents(events: List<MatchEventEntity>) {
        if (!inTransaction) writesOutsideTransaction++
        this.events.value = this.events.value + events.associateBy { it.id }
    }

    override suspend fun upsertMatchesWithEvents(matches: List<MatchEntity>, events: List<MatchEventEntity>) {
        refreshTransactionCount++
        inTransaction = true
        try {
            super.upsertMatchesWithEvents(matches, events)
        } finally {
            inTransaction = false
        }
    }

    override suspend fun insertAnnotationIfAbsent(eventId: String) {
        annotations.update { current ->
            if (eventId in current) current else current + (eventId to EventAnnotationEntity(eventId))
        }
    }

    override suspend fun updateAnnotationPinned(eventId: String, pinned: Boolean) {
        updateAnnotation(eventId) { it.copy(estEpingle = pinned) }
    }

    override suspend fun updateAnnotationNote(eventId: String, note: String?) {
        updateAnnotation(eventId) { it.copy(note = note) }
    }

    private fun updateAnnotation(eventId: String, transformation: (EventAnnotationEntity) -> EventAnnotationEntity) {
        annotations.update { current ->
            val existing = current[eventId] ?: return@update current
            current + (eventId to transformation(existing))
        }
    }
}
