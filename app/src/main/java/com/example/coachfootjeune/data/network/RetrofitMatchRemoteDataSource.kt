package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.Match
import retrofit2.HttpException
import java.time.Instant

class RetrofitMatchRemoteDataSource(private val api: MatchApiService) : MatchRemoteDataSource {

    override suspend fun fetchMatches(): List<Match> =
        callApi { api.getMatches() }.mapNotNull { it.toDomainOrNull() }

    override suspend fun fetchMatch(matchId: String, since: Instant?): Match? =
        callApi { api.getMatchEvents(matchId, since?.toString()) }
            .toDomainOrNull()
            ?.takeIf { it.id == matchId }

    private suspend fun <T> callApi(block: suspend () -> T): T = try {
        block()
    } catch (error: HttpException) {
        throw RemoteServerException(error.code())
    }
}
