package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.data.network.dto.MatchDto
import com.example.coachfootjeune.data.network.dto.MatchEventDto
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.domain.model.MatchFormat
import java.time.LocalDate
import java.time.format.DateTimeParseException

fun MatchDto.toDomainOrNull(): Match? {
    val validId = id?.takeIf { it.isNotBlank() } ?: return null
    val validDate = date?.toLocalDateOrNull() ?: return null
    val validOpponent = opponent?.takeIf { it.isNotBlank() } ?: return null
    val validFormat = MatchFormat.entries.firstOrNull { it.joueursParEquipe == playersPerTeam } ?: MatchFormat.A_HUIT
    return Match(
        id = validId,
        date = validDate,
        adversaire = validOpponent,
        format = validFormat,
        scoreEquipe = teamScore?.takeIf { it >= 0 } ?: 0,
        scoreAdversaire = opponentScore?.takeIf { it >= 0 } ?: 0,
        evenements = events.orEmpty()
            .mapNotNull { it.toDomainOrNull(validId) }
            .distinctBy { it.id }
            .sortedBy { it.minute },
    )
}

fun MatchEventDto.toDomainOrNull(parentMatchId: String): MatchEvent? {
    val validId = id?.takeIf { it.isNotBlank() } ?: return null
    if (matchId != null && matchId != parentMatchId) return null
    val validMinute = minute?.takeIf { it >= 0 } ?: return null
    val validType = type?.toEventTypeOrNull() ?: return null
    return MatchEvent(
        id = validId,
        matchId = parentMatchId,
        minute = validMinute,
        type = validType,
        equipe = team?.toEquipeOrNull(),
        joueurId = playerId?.takeIf { it.isNotBlank() },
        commentaire = comment?.takeIf { it.isNotBlank() },
    )
}

private fun String.toLocalDateOrNull(): LocalDate? = try {
    LocalDate.parse(this)
} catch (_: DateTimeParseException) {
    null
}

private fun String.toEventTypeOrNull(): EventType? = when (this) {
    "GOAL" -> EventType.BUT
    "OPPONENT_GOAL" -> EventType.BUT_ADVERSE
    "FOUL" -> EventType.FAUTE
    "SUBSTITUTION" -> EventType.CHANGEMENT
    "INJURY" -> EventType.BLESSURE
    "PERIOD_START" -> EventType.DEBUT_PERIODE
    "PERIOD_END" -> EventType.FIN_PERIODE
    else -> null
}

private fun String.toEquipeOrNull(): Equipe? = when (this) {
    "HOME" -> Equipe.NOUS
    "AWAY" -> Equipe.ADVERSAIRE
    else -> null
}
