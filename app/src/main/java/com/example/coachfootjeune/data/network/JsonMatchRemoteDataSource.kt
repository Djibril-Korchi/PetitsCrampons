package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.Match
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.Instant

class JsonMatchRemoteDataSource(
    private val readJson: () -> String,
    private val ioDispatcher: CoroutineDispatcher,
) : MatchRemoteDataSource {
    override suspend fun fetchMatches(): List<Match> = withContext(ioDispatcher) {
        MatchJsonParser.parse(readJson())
    }

    override suspend fun fetchMatch(matchId: String, since: Instant?): Match? =
        fetchMatches().firstOrNull { it.id == matchId }
}
