package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.model.Coach
import com.example.coachfootjeune.domain.repository.AuthRepository
import com.example.coachfootjeune.domain.repository.ErreurAuth
import com.example.coachfootjeune.domain.repository.ResultatAuth
import com.example.coachfootjeune.domain.validation.ValidationAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Comptes gardés en mémoire le temps de vie de l'application (comme InMemoryPlayerRepository). */
class InMemoryAuthRepository : AuthRepository {

    /**
     * RGPD : le mot de passe n'est jamais conservé en clair. On garde seulement un sel aléatoire propre
     * au compte et l'empreinte PBKDF2 (fonction lente, recommandée par la CNIL) qui en découle.
     */
    private class Compte(val coach: Coach, val sel: ByteArray, val empreinteMotDePasse: ByteArray)

    private val comptes = mutableMapOf<String, Compte>()

    init {
        comptes[EMAIL_DEMO] = nouveauCompte(Coach(email = EMAIL_DEMO, nom = NOM_DEMO), MOT_DE_PASSE_DEMO)
    }

    private val _coachConnecte = MutableStateFlow<Coach?>(null)
    override val coachConnecte: StateFlow<Coach?> = _coachConnecte.asStateFlow()

    override fun connexion(email: String, motDePasse: String): ResultatAuth {
        if (email.isBlank() || motDePasse.isEmpty()) return ResultatAuth.Echec(ErreurAuth.CHAMPS_INCOMPLETS)

        val compte = comptes[ValidationAuth.normaliserEmail(email)]
        // Même message que le compte existe ou non : on ne révèle pas quels e-mails sont inscrits.
        if (compte == null || !MessageDigest.isEqual(compte.empreinteMotDePasse, empreinte(motDePasse, compte.sel))) {
            return ResultatAuth.Echec(ErreurAuth.IDENTIFIANTS_INCORRECTS)
        }
        _coachConnecte.value = compte.coach
        return ResultatAuth.Succes(compte.coach)
    }

    override fun inscription(nom: String, email: String, motDePasse: String): ResultatAuth {
        val nomPropre = nom.trim()
        val emailPropre = ValidationAuth.normaliserEmail(email)
        val erreur = when {
            nomPropre.isEmpty() || emailPropre.isEmpty() || motDePasse.isEmpty() -> ErreurAuth.CHAMPS_INCOMPLETS
            !ValidationAuth.emailValide(emailPropre) -> ErreurAuth.EMAIL_INVALIDE
            emailDejaUtilise(emailPropre) -> ErreurAuth.EMAIL_DEJA_UTILISE
            !ValidationAuth.motDePasseValide(motDePasse) -> ErreurAuth.MOT_DE_PASSE_TROP_FAIBLE
            else -> null
        }
        if (erreur != null) return ResultatAuth.Echec(erreur)

        val coach = Coach(email = emailPropre, nom = nomPropre)
        comptes[emailPropre] = nouveauCompte(coach, motDePasse)
        _coachConnecte.value = coach
        return ResultatAuth.Succes(coach)
    }

    override fun emailDejaUtilise(email: String): Boolean = ValidationAuth.normaliserEmail(email) in comptes

    override fun deconnexion() {
        _coachConnecte.value = null
    }

    private fun nouveauCompte(coach: Coach, motDePasse: String): Compte {
        val sel = ByteArray(TAILLE_SEL).also { aleatoire.nextBytes(it) }
        return Compte(coach, sel, empreinte(motDePasse, sel))
    }

    private fun empreinte(motDePasse: String, sel: ByteArray): ByteArray {
        val spec = PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, TAILLE_EMPREINTE_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        const val EMAIL_DEMO = "coach@petitcrampon.fr"
        const val MOT_DE_PASSE_DEMO = "Crampon2026!"
        private const val NOM_DEMO = "Coach démo"

        private const val TAILLE_SEL = 16
        private const val ITERATIONS = 120_000
        private const val TAILLE_EMPREINTE_BITS = 256
        private val aleatoire = SecureRandom()
    }
}
