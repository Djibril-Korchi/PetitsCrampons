package com.example.coachfootjeune.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class MatchDto(
    val id: String? = null,
    val date: String? = null,
    val opponent: String? = null,
    val playersPerTeam: Int? = null,
    val teamScore: Int? = null,
    val opponentScore: Int? = null,
    val events: List<MatchEventDto>? = null,
)
