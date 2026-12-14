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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MatchDetailViewModel(
    matchId: String,
    observeMatch: ObserveMatchUseCase,
    observePlayers: ObservePlayersUseCase,
) : ViewModel() {

    val uiState: StateFlow<MatchDetailUiState> = combine(observeMatch(matchId), observePlayers()) { match, joueurs ->
        if (match == null) {
            MatchDetailUiState(error = MatchDetailError.INTROUVABLE)
        } else {
            MatchDetailUiState(match = match, timeline = buildTimeline(match, joueurs))
        }
    }
        .catch { emit(MatchDetailUiState(error = MatchDetailError.CHARGEMENT)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MatchDetailUiState(loading = true))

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
