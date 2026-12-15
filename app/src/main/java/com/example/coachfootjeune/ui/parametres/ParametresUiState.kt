package com.example.coachfootjeune.ui.parametres

import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.validation.ValidationParametres

enum class ErreurChamp { NOM_VIDE, MINUTES_HORS_LIMITES }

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

    val erreurIntervalleRotation: ErreurChamp?
        get() = erreurMinutes(intervalleRotation)

    val estValide: Boolean
        get() = erreurNom == null && erreurDureePeriode == null && erreurIntervalleRotation == null

    /** Les paramètres saisis, ou null si un champ est invalide. */
    fun versParametres(): Parametres? {
        val duree = ValidationParametres.minutes(dureePeriode) ?: return null
        val rotation = ValidationParametres.minutes(intervalleRotation) ?: return null
        if (!ValidationParametres.nomValide(nomEquipe)) return null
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
