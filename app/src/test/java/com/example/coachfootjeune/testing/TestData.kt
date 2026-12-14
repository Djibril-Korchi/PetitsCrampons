package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import java.time.LocalDate

val matchVoisins = Match(
    id = "m-2026-10-31",
    date = LocalDate.of(2026, 10, 31),
    adversaire = "FC Voisins",
    format = MatchFormat.A_CINQ,
    scoreEquipe = 2,
    scoreAdversaire = 1,
    evenements = listOf(
        MatchEvent("evt-1", "m-2026-10-31", 3, EventType.BUT, Equipe.NOUS, "p-7"),
        MatchEvent("evt-2", "m-2026-10-31", 12, EventType.FAUTE, Equipe.NOUS, "p-12", "Tacle en retard"),
        MatchEvent("evt-3", "m-2026-10-31", 20, EventType.FIN_PERIODE),
    ),
)

val matchPlaine = Match(
    id = "m-2026-10-24",
    date = LocalDate.of(2026, 10, 24),
    adversaire = "AS Plaine",
)

val joueursTest = listOf(
    Player(id = "p-7", prenom = "Léo", numeroMaillot = 7),
    Player(id = "p-12", prenom = "Hugo", numeroMaillot = 14, estArchive = true),
)
