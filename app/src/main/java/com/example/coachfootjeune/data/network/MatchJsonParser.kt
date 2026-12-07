package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.data.network.dto.MatchDto
import com.example.coachfootjeune.domain.model.Match
import kotlinx.serialization.json.Json

object MatchJsonParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(content: String): List<Match> =
        json.decodeFromString<List<MatchDto>>(content).mapNotNull { it.toDomainOrNull() }
}
