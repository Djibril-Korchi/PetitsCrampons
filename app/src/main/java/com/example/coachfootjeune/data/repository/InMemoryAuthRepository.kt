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

/** Comptes gardés en mémoire le temps de vie de l'application (comme InMemoryPlayerRepository). */
class InMemoryAuthRepository : AuthRepository {

    private data class Compte(val coach: Coach, val empreinteMotDePasse: String)

    private val comptes = mutableMapOf(
        EMAIL_DEMO to Compte(Coach(email = EMAIL_DEMO, nom = NOM_DEMO), empreinte(MOT_DE_PASSE_DEMO)),
    )

    private val _coachConnecte = MutableStateFlow<Coach?>(null)
    override val coachConnecte: StateFlow<Coach?> = _coachConnecte.asStateFlow()

    override fun connexion(email: String, motDePasse: String): ResultatAuth {
        if (email.isBlank() || motDePasse.isEmpty()) return ResultatAuth.Echec(ErreurAuth.CHAMPS_INCOMPLETS)

        val compte = comptes[ValidationAuth.normaliserEmail(email)]
        if (compte == null || compte.empreinteMotDePasse != empreinte(motDePasse)) {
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
            !ValidationAuth.motDePasseValide(motDePasse) -> ErreurAuth.MOT_DE_PASSE_TROP_COURT
            emailPropre in comptes -> ErreurAuth.EMAIL_DEJA_UTILISE
            else -> null
        }
        if (erreur != null) return ResultatAuth.Echec(erreur)

        val coach = Coach(email = emailPropre, nom = nomPropre)
        comptes[emailPropre] = Compte(coach, empreinte(motDePasse))
        _coachConnecte.value = coach
        return ResultatAuth.Succes(coach)
    }

    override fun deconnexion() {
        _coachConnecte.value = null
    }

    private fun empreinte(motDePasse: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(motDePasse.toByteArray())
            .joinToString("") { "%02x".format(it) }

    companion object {
        const val EMAIL_DEMO = "coach@petitcrampon.fr"
        const val MOT_DE_PASSE_DEMO = "crampon"
        private const val NOM_DEMO = "Coach démo"
    }
}
