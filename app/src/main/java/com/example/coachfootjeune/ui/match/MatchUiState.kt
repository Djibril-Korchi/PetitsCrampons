package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player

data class But(
    val equipe: Equipe,
    val minute: Int,
    val buteurId: Long? = null,
)

data class Changement(
    val sortant: Player,
    val entrant: Player,
    val minute: Int,
    val numeroMatch: Int,
)

data class MatchUiState(
    val adversaire: String = "",
    val format: MatchFormat = MatchFormat.A_CINQ,
    val numeroMatch: Int = 1,
    val periode: Int = 1,
    val nombrePeriodes: Int = 2,
    val dureePeriodeMs: Long = 10 * 60_000L,
    val tempsEcouleMs: Long = 0L,
    val enPause: Boolean = true,
    val intervalleRotationMs: Long = 5 * 60_000L,
    val rotationRestanteMs: Long = 5 * 60_000L,
    val alerteRotation: Boolean = false,
    val signalRotationEnAttente: Boolean = false,
    val terrain: List<Player> = emptyList(),
    val banc: List<Player> = emptyList(),
    val buts: List<But> = emptyList(),
    val joueurSortantId: Long? = null,
    val changements: List<Changement> = emptyList(),
) {
    val joueurSortant: Player?
        get() = terrain.firstOrNull { it.id == joueurSortantId }

    val scoreNous: Int
        get() = buts.count { it.equipe == Equipe.NOUS }

    val scoreAdversaire: Int
        get() = buts.count { it.equipe == Equipe.ADVERSAIRE }

    val periodeTerminee: Boolean
        get() = tempsEcouleMs >= dureePeriodeMs

    val matchTermine: Boolean
        get() = periode >= nombrePeriodes && periodeTerminee
}
