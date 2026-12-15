package com.example.coachfootjeune.domain.model

/** Réglages de l'équipe. Les valeurs par défaut sont celles de l'écran Match (MatchUiState). */
data class Parametres(
    val nomEquipe: String = "Mon équipe",
    val categorie: Categorie = Categorie.U9,
    val formatParDefaut: MatchFormat = MatchFormat.A_CINQ,
    val nombrePeriodes: Int = 2,
    val dureePeriodeMinutes: Int = 10,
    val intervalleRotationMinutes: Int = 5,
) {
    val dureePeriodeMs: Long
        get() = dureePeriodeMinutes * MS_PAR_MINUTE

    val intervalleRotationMs: Long
        get() = intervalleRotationMinutes * MS_PAR_MINUTE

    private companion object {
        const val MS_PAR_MINUTE = 60_000L
    }
}
