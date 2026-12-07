package com.example.coachfootjeune.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.usecase.ObserveMatchesUseCase
import com.example.coachfootjeune.domain.usecase.RefreshMatchesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    observeMatches: ObserveMatchesUseCase,
    private val refreshMatches: RefreshMatchesUseCase,
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<HistoryError?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        observeMatches().catch {
            _error.value = HistoryError.CHARGEMENT
            emit(emptyList())
        },
        _loading,
        _error,
    ) { matches, loading, error ->
        HistoryUiState(matches = matches, loading = loading, error = error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState(loading = true))

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                refreshMatches()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _error.value = HistoryError.CHARGEMENT
            } finally {
                _loading.value = false
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val repository = (this[APPLICATION_KEY] as CoachFootApplication).container.matchRepository
                HistoryViewModel(ObserveMatchesUseCase(repository), RefreshMatchesUseCase(repository))
            }
        }
    }
}
