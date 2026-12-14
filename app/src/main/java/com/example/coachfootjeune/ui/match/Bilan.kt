package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Player

data class ButeurBilan(
    val joueur: Player,
    val buts: Int,
)

fun List<ResultatMatch>.buteurs(joueurs: List<Player>): List<ButeurBilan> {
    val parId = joueurs.associateBy { it.id }
    return flatMap { it.buts }
        .filter { it.equipe == Equipe.NOUS }
        .mapNotNull { it.buteurId }
        .groupingBy { it }
        .eachCount()
        .mapNotNull { (id, buts) -> parId[id]?.let { ButeurBilan(it, buts) } }
        .sortedByDescending { it.buts }
}

fun List<ResultatMatch>.changements(): List<Changement> = flatMap { it.changements }
