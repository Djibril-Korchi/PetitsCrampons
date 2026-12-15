package com.example.coachfootjeune.ui.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.usecase.InsertMatchUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

class MatchViewModel(
    private val session: MatchSession,
    private val insertMatch: InsertMatchUseCase,
    joueursFlow: Flow<List<Player>> = emptyFlow(),
    compositionFlow: Flow<Composition?> = emptyFlow(),
    parametresFlow: Flow<Parametres> = emptyFlow(),
) : ViewModel() {
    init {
        viewModelScope.launch {
            combine(
                joueursFlow,
                compositionFlow,
                parametresFlow
            ) { joueurs, composition, parametres ->
                session.preparer(joueurs, composition, parametres)
            }.collect()
        }
    }
    val uiState: StateFlow<MatchUiState> = session.uiState

    private val _saveError = MutableStateFlow(false)
    val saveError: StateFlow<Boolean> = _saveError.asStateFlow()

    fun onSaveErrorShown() {
        _saveError.value = false
    }

    fun isStart(): Boolean = !session.uiState.value.enPause

    fun demarrer() = session.demarrer()

    fun mettreEnPause() = session.mettreEnPause()

    fun periodeSuivante() = session.periodeSuivante()

    fun fermerAlerteRotation() = session.fermerAlerteRotation()

    fun reglerIntervalleRotation(minutes: Int) = session.reglerIntervalleRotation(minutes)

    fun ajouterButNous() = session.ajouterButNous()

    fun ajouterButAdversaire() = session.ajouterButAdversaire()

    fun choisirButeur(joueurId: String) = session.choisirButeur(joueurId)

    fun changerAdversaire(adversaire: String) = session.changerAdversaire(adversaire)

    fun annulerDernierBut() = session.annulerDernierBut()

    fun selectionnerSortant(joueurId: String) = session.selectionnerSortant(joueurId)

    fun annulerSelection() = session.annulerSelection()

    fun faireEntrer(entrantId: String) = session.faireEntrer(entrantId)

    fun terminerMatch() {
        if (uiState.value.ecran != EcranMatch.EN_COURS) return
        session.terminerMatch()
        val match = uiState.value.toMatch()
        save { insertMatch(match) }
    }

    fun matchSuivant(adversaire: String) = session.matchSuivant(adversaire)

    fun terminerPlateau() = session.terminerPlateau()

    fun nouveauPlateau() = session.nouveauPlateau()

    private fun save(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _saveError.value = true
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CoachFootApplication).container
                MatchViewModel(
                    session = container.matchSession,
                    insertMatch = InsertMatchUseCase(container.matchRepository),
                    joueursFlow = container.playerRepository.joueurs,
                    compositionFlow = container.compositionRepository.compositionValidee,
                    parametresFlow = container.parametresRepository.parametres,
                )
            }
        }
    }
}
