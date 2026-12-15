package com.example.coachfootjeune.data.local.match

import com.example.coachfootjeune.data.local.event.EventAnnotationEntity
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.domain.model.MatchFormat
import java.time.LocalDate

fun Match.toEntity(): MatchEntity = MatchEntity(
    id = id,
    date = date.toString(),
    adversaire = adversaire,
    format = format.name,
    scoreEquipe = scoreEquipe,
    scoreAdversaire = scoreAdversaire,
)

fun MatchEvent.toEntity(): MatchEventEntity = MatchEventEntity(
    id = id,
    matchId = matchId,
    minute = minute,
    type = type.name,
    equipe = equipe?.name,
    joueurId = joueurId,
    commentaire = commentaire,
)

fun MatchWithEvents.toDomain(): Match = Match(
    id = match.id,
    date = LocalDate.parse(match.date),
    adversaire = match.adversaire,
    format = MatchFormat.valueOf(match.format),
    scoreEquipe = match.scoreEquipe,
    scoreAdversaire = match.scoreAdversaire,
    evenements = events.map { it.event.toDomain(it.annotation) }.sortedWith(compareBy({ it.minute }, { it.id })),
)

fun MatchEventEntity.toDomain(annotation: EventAnnotationEntity? = null): MatchEvent = MatchEvent(
    id = id,
    matchId = matchId,
    minute = minute,
    type = EventType.valueOf(type),
    equipe = equipe?.let { Equipe.valueOf(it) },
    joueurId = joueurId,
    commentaire = commentaire,
    estEpingle = annotation?.estEpingle ?: false,
    noteCoach = annotation?.note,
)
