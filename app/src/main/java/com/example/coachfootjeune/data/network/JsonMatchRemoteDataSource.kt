package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.Match
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class JsonMatchRemoteDataSource(
    private val readJson: () -> String,
    private val ioDispatcher: CoroutineDispatcher,
) : MatchRemoteDataSource {
    override suspend fun fetchMatches(): List<Match> = withContext(ioDispatcher) {
        MatchJsonParser.parse(readJson())
    }
}
