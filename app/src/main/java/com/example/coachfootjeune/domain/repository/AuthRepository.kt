package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Coach
import kotlinx.coroutines.flow.StateFlow

enum class ErreurAuth {
    CHAMPS_INCOMPLETS,
    EMAIL_INVALIDE,
    MOT_DE_PASSE_TROP_FAIBLE,
    EMAIL_DEJA_UTILISE,
    IDENTIFIANTS_INCORRECTS,
}

sealed interface ResultatAuth {
    data class Succes(val coach: Coach) : ResultatAuth
    data class Echec(val erreur: ErreurAuth) : ResultatAuth
}

interface AuthRepository {
    val coachConnecte: StateFlow<Coach?>
    fun connexion(email: String, motDePasse: String): ResultatAuth
    fun inscription(nom: String, email: String, motDePasse: String): ResultatAuth

    /** Vrai si un compte existe déjà avec cet e-mail (comparaison insensible à la casse et aux espaces). */
    fun emailDejaUtilise(email: String): Boolean
    fun deconnexion()
}
