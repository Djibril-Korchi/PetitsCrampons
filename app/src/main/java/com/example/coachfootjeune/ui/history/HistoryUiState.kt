package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.Match

enum class HistoryError { CHARGEMENT }

data class HistoryUiState(
    val matches: List<Match> = emptyList(),
    val loading: Boolean = false,
    val error: HistoryError? = null,
)
