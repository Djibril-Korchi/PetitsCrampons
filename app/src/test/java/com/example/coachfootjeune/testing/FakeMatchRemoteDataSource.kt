package com.example.coachfootjeune.testing

import com.example.coachfootjeune.data.network.MatchRemoteDataSource
import com.example.coachfootjeune.domain.model.Match
import java.time.Instant

class FakeMatchRemoteDataSource(var matches: List<Match> = emptyList()) : MatchRemoteDataSource {
    var shouldFail = false
    var missingDetails: Set<String> = emptySet()
    val fetchMatchCalls = mutableListOf<Pair<String, Instant?>>()

    override suspend fun fetchMatches(): List<Match> {
        if (shouldFail) throw IllegalStateException("network down")
        return matches.map { it.copy(evenements = emptyList()) }
    }

    override suspend fun fetchMatch(matchId: String, since: Instant?): Match? {
        fetchMatchCalls += matchId to since
        if (shouldFail) throw IllegalStateException("network down")
        if (matchId in missingDetails) return null
        return matches.firstOrNull { it.id == matchId }
    }
}
