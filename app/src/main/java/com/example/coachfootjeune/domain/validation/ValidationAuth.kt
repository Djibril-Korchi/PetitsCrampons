package com.example.coachfootjeune.domain.validation

/** Règles de saisie partagées par les écrans et le repository (pas de dépendance Android). */
object ValidationAuth {
    const val LONGUEUR_MIN_MOT_DE_PASSE = 6

    private val regexEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun normaliserEmail(email: String): String = email.trim().lowercase()

    fun emailValide(email: String): Boolean = regexEmail.matches(email.trim())

    fun motDePasseValide(motDePasse: String): Boolean = motDePasse.length >= LONGUEUR_MIN_MOT_DE_PASSE
}
