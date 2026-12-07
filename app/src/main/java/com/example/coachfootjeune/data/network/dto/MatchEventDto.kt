package com.example.coachfootjeune.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class MatchEventDto(
    val id: String? = null,
    val matchId: String? = null,
    val minute: Int? = null,
    val type: String? = null,
    val team: String? = null,
    val playerId: String? = null,
    val comment: String? = null,
)
