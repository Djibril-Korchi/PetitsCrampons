package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.Match

interface MatchRemoteDataSource {
    suspend fun fetchMatches(): List<Match>
}
