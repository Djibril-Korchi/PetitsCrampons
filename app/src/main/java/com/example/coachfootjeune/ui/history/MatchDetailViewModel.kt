package com.example.coachfootjeune.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.usecase.ObserveMatchUseCase
import com.example.coachfootjeune.domain.usecase.ObservePlayersUseCase
import com.example.coachfootjeune.navigation.Destinations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MatchDetailViewModel(
    matchId: String,
    observeMatch: ObserveMatchUseCase,
    observePlayers: ObservePlayersUseCase,
) : ViewModel() {

    private data class Filtres(val type: FiltreType = FiltreType.TOUT, val joueurId: String? = null)

    private val _filtres = MutableStateFlow(Filtres())

    val uiState: StateFlow<MatchDetailUiState> = combine(
        observeMatch(matchId),
        observePlayers(),
        _filtres,
    ) { match, joueurs, filtres ->
        if (match == null) {
            MatchDetailUiState(error = MatchDetailError.INTROUVABLE)
        } else {
            val timeline = buildTimeline(match, joueurs)
            MatchDetailUiState(
                match = match,
                timeline = filterTimeline(timeline, filtres.type, filtres.joueurId),
                filtreType = filtres.type,
                filtreJoueurId = filtres.joueurId,
                joueursFiltrables = joueursFiltrables(timeline),
            )
        }
    }
        .catch { emit(MatchDetailUiState(error = MatchDetailError.CHARGEMENT)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchDetailUiState(loading = true))

    fun selectFiltreType(type: FiltreType) {
        _filtres.update { it.copy(type = type) }
    }

    fun selectFiltreJoueur(joueurId: String?) {
        _filtres.update { it.copy(joueurId = joueurId) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CoachFootApplication).container
                MatchDetailViewModel(
                    matchId = checkNotNull(createSavedStateHandle().get<String>(Destinations.ARG_MATCH_ID)),
                    observeMatch = ObserveMatchUseCase(container.matchRepository),
                    observePlayers = ObservePlayersUseCase(container.playerRepository),
                )
            }
        }
    }
}
