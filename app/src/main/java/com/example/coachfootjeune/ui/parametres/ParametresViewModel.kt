package com.example.coachfootjeune.ui.parametres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.repository.ParametresRepository
import com.example.coachfootjeune.domain.validation.ValidationParametres
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ParametresViewModel(private val repository: ParametresRepository) : ViewModel() {

    // Le formulaire part des réglages enregistrés ; ils ne changent qu'au clic sur « Enregistrer ».
    private val _uiState = MutableStateFlow(ParametresUiState.depuis(repository.parametres.value))
    val uiState: StateFlow<ParametresUiState> = _uiState.asStateFlow()

    fun changerNomEquipe(nom: String) = modifier { it.copy(nomEquipe = nom) }

    fun changerCategorie(categorie: Categorie) = modifier { it.copy(categorie = categorie) }

    fun changerFormat(format: MatchFormat) = modifier { it.copy(formatParDefaut = format) }

    fun changerNombrePeriodes(nombre: Int) {
        if (nombre in ValidationParametres.periodesPossibles) modifier { it.copy(nombrePeriodes = nombre) }
    }

    fun changerDureePeriode(saisie: String) = modifier { it.copy(dureePeriode = saisie) }

    fun changerIntervalleRotation(saisie: String) = modifier { it.copy(intervalleRotation = saisie) }

    /** Enregistre si tous les champs sont valides ; sinon rien n'est enregistré et les erreurs restent affichées. */
    fun enregistrer() {
        val parametres = _uiState.value.versParametres() ?: return
        repository.enregistrer(parametres)
        _uiState.update { it.copy(enregistre = true) }
    }

    private fun modifier(transformation: (ParametresUiState) -> ParametresUiState) {
        _uiState.update { transformation(it).copy(enregistre = false) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val repository = (this[APPLICATION_KEY] as CoachFootApplication).container.parametresRepository
                ParametresViewModel(repository)
            }
        }
    }
}
