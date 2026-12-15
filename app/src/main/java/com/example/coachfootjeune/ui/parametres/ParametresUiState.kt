package com.example.coachfootjeune.ui.parametres

import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.validation.ValidationParametres

enum class ErreurChamp { NOM_VIDE, MINUTES_HORS_LIMITES, ROTATION_TROP_LONGUE }

/** Formulaire des paramètres : les champs texte gardent la saisie brute, les erreurs en sont déduites. */
data class ParametresUiState(
    val nomEquipe: String = "",
    val categorie: Categorie = Categorie.U9,
    val formatParDefaut: MatchFormat = MatchFormat.A_CINQ,
    val nombrePeriodes: Int = 2,
    val dureePeriode: String = "",
    val intervalleRotation: String = "",
    val enregistre: Boolean = false,
) {
    val erreurNom: ErreurChamp?
        get() = if (ValidationParametres.nomValide(nomEquipe)) null else ErreurChamp.NOM_VIDE

    val erreurDureePeriode: ErreurChamp?
        get() = erreurMinutes(dureePeriode)

    /** Durée totale du match (toutes périodes), ou null si la durée d'une période est invalide. */
    val dureeMatchMinutes: Int?
        get() = ValidationParametres.minutes(dureePeriode)?.let { it * nombrePeriodes }

    val erreurIntervalleRotation: ErreurChamp?
        get() {
            erreurMinutes(intervalleRotation)?.let { return it }
            val rotation = ValidationParametres.minutes(intervalleRotation) ?: return null
            val dureeMatch = dureeMatchMinutes ?: return null
            return if (ValidationParametres.rotationValide(rotation, dureeMatch)) null else ErreurChamp.ROTATION_TROP_LONGUE
        }

    val estValide: Boolean
        get() = erreurNom == null && erreurDureePeriode == null && erreurIntervalleRotation == null

    /** Les paramètres saisis, ou null si un champ est invalide. */
    fun versParametres(): Parametres? {
        val duree = ValidationParametres.minutes(dureePeriode) ?: return null
        val rotation = ValidationParametres.minutes(intervalleRotation) ?: return null
        if (!ValidationParametres.nomValide(nomEquipe)) return null
        if (!ValidationParametres.rotationValide(rotation, duree * nombrePeriodes)) return null
        return Parametres(
            nomEquipe = nomEquipe.trim(),
            categorie = categorie,
            formatParDefaut = formatParDefaut,
            nombrePeriodes = nombrePeriodes,
            dureePeriodeMinutes = duree,
            intervalleRotationMinutes = rotation,
        )
    }

    private fun erreurMinutes(saisie: String): ErreurChamp? =
        if (ValidationParametres.minutes(saisie) == null) ErreurChamp.MINUTES_HORS_LIMITES else null

    companion object {
        fun depuis(parametres: Parametres) = ParametresUiState(
            nomEquipe = parametres.nomEquipe,
            categorie = parametres.categorie,
            formatParDefaut = parametres.formatParDefaut,
            nombrePeriodes = parametres.nombrePeriodes,
            dureePeriode = parametres.dureePeriodeMinutes.toString(),
            intervalleRotation = parametres.intervalleRotationMinutes.toString(),
        )
    }
}
