package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeMatchRepository(
    private val remoteMatches: List<Match> = emptyList(),
) : MatchRepository {
    private val stored = MutableStateFlow<List<Match>>(emptyList())
    var shouldFail = false
    var refreshCount = 0
        private set

    override val matches: Flow<List<Match>> = stored

    override suspend fun refresh() {
        refreshCount++
        if (shouldFail) throw IllegalStateException("refresh failed")
        stored.value = remoteMatches
    }
}
