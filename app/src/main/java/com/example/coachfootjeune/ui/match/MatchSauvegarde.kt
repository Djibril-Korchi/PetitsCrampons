package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import kotlinx.serialization.Serializable

@Serializable
data class JoueurSauvegarde(
    val id: String,
    val prenom: String,
    val numeroMaillot: Int,
    val postePrefere: Poste? = null,
    val estGardien: Boolean = false,
    val estPresent: Boolean = true,
    val estArchive: Boolean = false,
)

@Serializable
data class ButSauvegarde(
    val equipe: Equipe,
    val minute: Int,
    val buteurId: String? = null,
)

@Serializable
data class ChangementSauvegarde(
    val sortant: JoueurSauvegarde,
    val entrant: JoueurSauvegarde,
    val minute: Int,
    val numeroMatch: Int,
)

@Serializable
data class ResultatSauvegarde(
    val numeroMatch: Int,
    val adversaire: String,
    val buts: List<ButSauvegarde>,
    val changements: List<ChangementSauvegarde>,
)

@Serializable
data class SauvegardeMatch(
    val adversaire: String,
    val format: MatchFormat,
    val numeroMatch: Int,
    val periode: Int,
    val nombrePeriodes: Int,
    val dureePeriodeMs: Long,
    val intervalleRotationMs: Long,
    val alerteRotation: Boolean,
    val terrain: List<JoueurSauvegarde>,
    val banc: List<JoueurSauvegarde>,
    val buts: List<ButSauvegarde>,
    val changements: List<ChangementSauvegarde>,
    val ecran: EcranMatch,
    val resultats: List<ResultatSauvegarde>,
    val tempsCumuleMs: Long,
    val debutCourantMs: Long?,
    val prochaineRotationMs: Long,
)

fun MatchUiState.versSauvegarde(
    tempsCumuleMs: Long,
    debutCourantMs: Long?,
    prochaineRotationMs: Long,
): SauvegardeMatch = SauvegardeMatch(
    adversaire = adversaire,
    format = format,
    numeroMatch = numeroMatch,
    periode = periode,
    nombrePeriodes = nombrePeriodes,
    dureePeriodeMs = dureePeriodeMs,
    intervalleRotationMs = intervalleRotationMs,
    alerteRotation = alerteRotation,
    terrain = terrain.map { it.versSauvegarde() },
    banc = banc.map { it.versSauvegarde() },
    buts = buts.map { it.versSauvegarde() },
    changements = changements.map { it.versSauvegarde() },
    ecran = ecran,
    resultats = resultats.map { it.versSauvegarde() },
    tempsCumuleMs = tempsCumuleMs,
    debutCourantMs = debutCourantMs,
    prochaineRotationMs = prochaineRotationMs,
)

fun SauvegardeMatch.versUiState(): MatchUiState = MatchUiState(
    adversaire = adversaire,
    format = format,
    numeroMatch = numeroMatch,
    periode = periode,
    nombrePeriodes = nombrePeriodes,
    dureePeriodeMs = dureePeriodeMs,
    tempsEcouleMs = tempsCumuleMs,
    enPause = true,
    intervalleRotationMs = intervalleRotationMs,
    rotationRestanteMs = (prochaineRotationMs - tempsCumuleMs).coerceAtLeast(0L),
    alerteRotation = alerteRotation,
    terrain = terrain.map { it.versJoueur() },
    banc = banc.map { it.versJoueur() },
    buts = buts.map { it.versBut() },
    changements = changements.map { it.versChangement() },
    ecran = ecran,
    resultats = resultats.map { it.versResultat() },
)

private fun Player.versSauvegarde() = JoueurSauvegarde(
    id = id,
    prenom = prenom,
    numeroMaillot = numeroMaillot,
    postePrefere = postePrefere,
    estGardien = estGardien,
    estPresent = estPresent,
    estArchive = estArchive,
)

private fun JoueurSauvegarde.versJoueur() = Player(
    id = id,
    prenom = prenom,
    numeroMaillot = numeroMaillot,
    postePrefere = postePrefere,
    estGardien = estGardien,
    estPresent = estPresent,
    estArchive = estArchive,
)

private fun But.versSauvegarde() = ButSauvegarde(equipe = equipe, minute = minute, buteurId = buteurId)

private fun ButSauvegarde.versBut() = But(equipe = equipe, minute = minute, buteurId = buteurId)

private fun Changement.versSauvegarde() = ChangementSauvegarde(
    sortant = sortant.versSauvegarde(),
    entrant = entrant.versSauvegarde(),
    minute = minute,
    numeroMatch = numeroMatch,
)

private fun ChangementSauvegarde.versChangement() = Changement(
    sortant = sortant.versJoueur(),
    entrant = entrant.versJoueur(),
    minute = minute,
    numeroMatch = numeroMatch,
)

private fun ResultatMatch.versSauvegarde() = ResultatSauvegarde(
    numeroMatch = numeroMatch,
    adversaire = adversaire,
    buts = buts.map { it.versSauvegarde() },
    changements = changements.map { it.versSauvegarde() },
)

private fun ResultatSauvegarde.versResultat() = ResultatMatch(
    numeroMatch = numeroMatch,
    adversaire = adversaire,
    buts = buts.map { it.versBut() },
    changements = changements.map { it.versChangement() },
)
