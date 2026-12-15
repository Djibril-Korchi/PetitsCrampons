package com.example.coachfootjeune.domain.validation

/**
 * Règles de critère d'un mot de passe, alignées sur la recommandation CNIL (RGPD) :
 * au moins 12 caractères mêlant majuscules, minuscules, chiffres et caractères spéciaux.
 */
enum class RegleMotDePasse(val libelle: String, private val test: (String) -> Boolean) {
    LONGUEUR("Au moins ${ValidationAuth.LONGUEUR_MIN_MOT_DE_PASSE} caractères", { it.length >= ValidationAuth.LONGUEUR_MIN_MOT_DE_PASSE }),
    MINUSCULE("Une lettre minuscule", { mdp -> mdp.any { it.isLowerCase() } }),
    MAJUSCULE("Une lettre majuscule", { mdp -> mdp.any { it.isUpperCase() } }),
    CHIFFRE("Un chiffre", { mdp -> mdp.any { it.isDigit() } }),
    SPECIAL("Un caractère spécial (!, ?, #, @…)", { mdp -> mdp.any { !it.isLetterOrDigit() && !it.isWhitespace() } }),
    ;

    fun estRespectee(motDePasse: String): Boolean = test(motDePasse)
}

/** Règles de saisie partagées par les écrans et le repository (pas de dépendance Android). */
object ValidationAuth {
    const val LONGUEUR_MIN_MOT_DE_PASSE = 12

    private val regexEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun normaliserEmail(email: String): String = email.trim().lowercase()

    fun emailValide(email: String): Boolean = regexEmail.matches(email.trim())

    /** Les règles que le mot de passe ne respecte pas encore (vide si le mot de passe est valide). */
    fun reglesNonRespectees(motDePasse: String): List<RegleMotDePasse> =
        RegleMotDePasse.entries.filterNot { it.estRespectee(motDePasse) }

    fun motDePasseValide(motDePasse: String): Boolean = reglesNonRespectees(motDePasse).isEmpty()
}
