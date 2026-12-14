package com.example.coachfootjeune.domain.model

data class MatchEvent(
    val id: String,
    val matchId: String,
    val minute: Int,
    val type: EventType,
    val equipe: Equipe? = null,
    val joueurId: String? = null,
    val commentaire: String? = null,
    val estEpingle: Boolean = false,
    val noteCoach: String? = null,
)
