package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Match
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
    var refreshCount = 0
        private set

    override val matches: Flow<List<Match>> = stored

    var observeError: Throwable? = null

    override fun observeMatch(matchId: String): Flow<Match?> {
        val error = observeError
        if (error != null) return flow { throw error }
        return stored.map { matches -> matches.firstOrNull { it.id == matchId } }
    }

    fun setStoredMatches(matches: List<Match>) {
        stored.value = matches
    }

    override suspend fun refresh() {
        refreshCount++
        if (shouldFail) throw IllegalStateException("refresh failed")
        stored.value = remoteMatches
    }
}
