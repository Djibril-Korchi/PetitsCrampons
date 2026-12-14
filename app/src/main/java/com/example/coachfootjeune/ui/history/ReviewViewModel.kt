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
import com.example.coachfootjeune.domain.usecase.SetEventNoteUseCase
import com.example.coachfootjeune.domain.usecase.SetEventPinnedUseCase
import com.example.coachfootjeune.navigation.Destinations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReviewViewModel(
    matchId: String,
    observeMatch: ObserveMatchUseCase,
    observePlayers: ObservePlayersUseCase,
    private val setEventPinned: SetEventPinnedUseCase,
    private val setEventNote: SetEventNoteUseCase,
) : ViewModel() {

    private val _seulementEpingles = MutableStateFlow(false)
    private val _saveError = MutableStateFlow(false)

    val uiState: StateFlow<ReviewUiState> = combine(
        observeMatch(matchId),
        observePlayers(),
        _seulementEpingles,
        _saveError,
    ) { match, joueurs, seulementEpingles, saveError ->
        if (match == null) {
            ReviewUiState(error = ReviewError.INTROUVABLE)
        } else {
            val timeline = buildTimeline(match, joueurs)
            ReviewUiState(
                match = match,
                items = if (seulementEpingles) timeline.filter { it.estEpingle } else timeline,
                seulementEpingles = seulementEpingles,
                nombreEpingles = timeline.count { it.estEpingle },
                error = ReviewError.ENREGISTREMENT.takeIf { saveError },
            )
        }
    }
        .catch { emit(ReviewUiState(error = ReviewError.CHARGEMENT)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReviewUiState(loading = true))

    fun setSeulementEpingles(seulementEpingles: Boolean) {
        _seulementEpingles.value = seulementEpingles
    }

    fun setPinned(eventId: String, pinned: Boolean) = save { setEventPinned(eventId, pinned) }

    fun saveNote(eventId: String, note: String) = save { setEventNote(eventId, note) }

    fun onErrorShown() {
        _saveError.value = false
    }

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
                ReviewViewModel(
                    matchId = checkNotNull(createSavedStateHandle().get<String>(Destinations.ARG_MATCH_ID)),
                    observeMatch = ObserveMatchUseCase(container.matchRepository),
                    observePlayers = ObservePlayersUseCase(container.playerRepository),
                    setEventPinned = SetEventPinnedUseCase(container.matchRepository),
                    setEventNote = SetEventNoteUseCase(container.matchRepository),
                )
            }
        }
    }
}
