package com.example.coachfootjeune.domain.validation

/** Règles de saisie des paramètres de l'équipe (pas de dépendance Android). */
object ValidationParametres {
    const val PERIODES_MIN = 1
    const val PERIODES_MAX = 4
    const val MINUTES_MIN = 1
    const val MINUTES_MAX = 45

    val periodesPossibles: IntRange = PERIODES_MIN..PERIODES_MAX

    fun nomValide(nom: String): Boolean = nom.isNotBlank()

    /** Le rappel de changement doit tomber pendant le match : strictement inférieur à sa durée totale. */
    fun rotationValide(intervalleRotationMinutes: Int, dureeMatchMinutes: Int): Boolean =
        intervalleRotationMinutes < dureeMatchMinutes

    /** Renvoie le nombre de minutes saisi s'il est valide, sinon null. */
    fun minutes(saisie: String): Int? = saisie.trim().toIntOrNull()?.takeIf { it in MINUTES_MIN..MINUTES_MAX }
}
