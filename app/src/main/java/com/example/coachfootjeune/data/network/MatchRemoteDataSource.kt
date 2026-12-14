package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.Match
import java.time.Instant

interface MatchRemoteDataSource {
    suspend fun fetchMatches(): List<Match>
    suspend fun fetchMatch(matchId: String, since: Instant?): Match?
}
