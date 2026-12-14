package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.Player

enum class MatchDetailError { CHARGEMENT, INTROUVABLE }

data class TimelineItem(
    val eventId: String,
    val minute: Int,
    val type: EventType,
    val adverse: Boolean,
    val joueurId: String? = null,
    val joueurNom: String? = null,
    val commentaire: String? = null,
    val scoreEquipe: Int? = null,
    val scoreAdversaire: Int? = null,
    val estEpingle: Boolean = false,
    val noteCoach: String? = null,
)

data class MatchDetailUiState(
    val match: Match? = null,
    val timeline: List<TimelineItem> = emptyList(),
    val filtreType: FiltreType = FiltreType.TOUT,
    val filtreJoueurId: String? = null,
    val joueursFiltrables: List<JoueurFiltrable> = emptyList(),
    val loading: Boolean = false,
    val error: MatchDetailError? = null,
)

fun buildTimeline(match: Match, joueurs: List<Player>): List<TimelineItem> {
    val prenoms = joueurs.associate { it.id to it.prenom }
    var scoreEquipe = 0
    var scoreAdversaire = 0
    return match.evenements.sortedBy { it.minute }.map { event ->
        val estBut = when (event.type) {
            EventType.BUT -> { scoreEquipe++; true }
            EventType.BUT_ADVERSE -> { scoreAdversaire++; true }
            else -> false
        }
        TimelineItem(
            eventId = event.id,
            minute = event.minute,
            type = event.type,
            adverse = event.equipe == Equipe.ADVERSAIRE,
            joueurId = event.joueurId,
            joueurNom = event.joueurId?.let { prenoms[it] },
            commentaire = event.commentaire,
            scoreEquipe = scoreEquipe.takeIf { estBut },
            scoreAdversaire = scoreAdversaire.takeIf { estBut },
            estEpingle = event.estEpingle,
            noteCoach = event.noteCoach,
        )
    }
}
