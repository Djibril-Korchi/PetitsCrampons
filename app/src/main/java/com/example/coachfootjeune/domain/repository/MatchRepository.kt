package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Match
import kotlinx.coroutines.flow.Flow

interface MatchRepository {
    val matches: Flow<List<Match>>
    fun observeMatch(matchId: String): Flow<Match?>
    suspend fun refresh()
    suspend fun setEventPinned(eventId: String, pinned: Boolean)
    suspend fun setEventNote(eventId: String, note: String?)
    suspend fun insertMatch(match: Match)
}
