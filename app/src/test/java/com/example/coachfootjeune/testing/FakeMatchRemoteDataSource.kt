package com.example.coachfootjeune.testing

import com.example.coachfootjeune.data.network.MatchRemoteDataSource
import com.example.coachfootjeune.domain.model.Match

class FakeMatchRemoteDataSource(var matches: List<Match> = emptyList()) : MatchRemoteDataSource {
    var shouldFail = false

    override suspend fun fetchMatches(): List<Match> {
        if (shouldFail) throw IllegalStateException("network down")
        return matches
    }
}
