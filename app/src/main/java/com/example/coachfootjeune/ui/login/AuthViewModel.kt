package com.example.coachfootjeune.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Coach
import com.example.coachfootjeune.domain.repository.AuthRepository
import com.example.coachfootjeune.domain.repository.ErreurAuth
import com.example.coachfootjeune.domain.repository.ResultatAuth
import com.example.coachfootjeune.domain.validation.ValidationAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AuthUiState(
    val coachConnecte: Coach? = null,
    val erreur: String? = null,
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AuthUiState> = combine(repository.coachConnecte, erreur) { coach, message ->
        AuthUiState(coachConnecte = coach, erreur = message)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        AuthUiState(coachConnecte = repository.coachConnecte.value),
    )

    fun connexion(email: String, motDePasse: String) {
        traiter(repository.connexion(email, motDePasse))
    }

    fun inscription(nom: String, email: String, motDePasse: String) {
        traiter(repository.inscription(nom, email, motDePasse))
    }

    fun emailDejaUtilise(email: String): Boolean = repository.emailDejaUtilise(email)

    fun deconnexion() {
        erreur.value = null
        repository.deconnexion()
    }

    fun effacerErreur() {
        erreur.value = null
    }

    private fun traiter(resultat: ResultatAuth) {
        erreur.value = when (resultat) {
            is ResultatAuth.Succes -> null
            is ResultatAuth.Echec -> resultat.erreur.message()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val repository = (this[APPLICATION_KEY] as CoachFootApplication).container.authRepository
                AuthViewModel(repository)
            }
        }
    }
}

fun ErreurAuth.message(): String = when (this) {
    ErreurAuth.CHAMPS_INCOMPLETS -> "Tous les champs sont obligatoires"
    ErreurAuth.EMAIL_INVALIDE -> "L'adresse e-mail n'est pas valide"
    ErreurAuth.MOT_DE_PASSE_TROP_FAIBLE ->
        "Le mot de passe doit contenir au moins ${ValidationAuth.LONGUEUR_MIN_MOT_DE_PASSE} caractères, " +
            "dont une majuscule, une minuscule, un chiffre et un caractère spécial"
    ErreurAuth.EMAIL_DEJA_UTILISE -> "Un compte existe déjà avec cet e-mail"
    ErreurAuth.IDENTIFIANTS_INCORRECTS -> "E-mail ou mot de passe incorrect"
}
