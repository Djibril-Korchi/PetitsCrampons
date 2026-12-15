package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeMatchRepository(
    private val remoteMatches: List<Match> = emptyList(),
) : MatchRepository {
    private val stored = MutableStateFlow<List<Match>>(emptyList())
    var shouldFail = false
    var refreshFailure: Exception = IllegalStateException("refresh failed")
    var refreshCount = 0
        private set

    override val matches: Flow<List<Match>> = stored

    var observeError: Throwable? = null

    override fun observeMatch(matchId: String): Flow<Match?> {
        val error = observeError
        if (error != null) return flow { throw error }
        return stored.map { matches -> matches.firstOrNull { it.id == matchId } }
    }

    override suspend fun insertMatch(match: Match) {
        writeError?.let { throw it }
        stored.value = stored.value.filterNot { it.id == match.id } + match
    }

    fun setStoredMatches(matches: List<Match>) {
        stored.value = matches
    }

    var writeError: Throwable? = null

    override suspend fun setEventPinned(eventId: String, pinned: Boolean) {
        updateEvent(eventId) { it.copy(estEpingle = pinned) }
    }

    override suspend fun setEventNote(eventId: String, note: String?) {
        updateEvent(eventId) { it.copy(noteCoach = note) }
    }

    private fun updateEvent(eventId: String, transformation: (MatchEvent) -> MatchEvent) {
        writeError?.let { throw it }
        stored.value = stored.value.map { match ->
            match.copy(evenements = match.evenements.map { if (it.id == eventId) transformation(it) else it })
        }
    }

    override suspend fun refresh() {
        refreshCount++
        if (shouldFail) throw refreshFailure
        stored.value = remoteMatches
    }
}
