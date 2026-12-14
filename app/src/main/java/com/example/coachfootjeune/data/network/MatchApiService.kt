package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.data.network.dto.MatchDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MatchApiService {
    @GET("matches")
    suspend fun getMatches(): List<MatchDto>

    @GET("matches/{id}/events")
    suspend fun getMatchEvents(@Path("id") matchId: String, @Query("since") since: String?): MatchDto
}
