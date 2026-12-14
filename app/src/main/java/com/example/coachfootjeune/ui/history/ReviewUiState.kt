package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.Match

enum class ReviewError { CHARGEMENT, INTROUVABLE, ENREGISTREMENT }

data class ReviewUiState(
    val match: Match? = null,
    val items: List<TimelineItem> = emptyList(),
    val seulementEpingles: Boolean = false,
    val nombreEpingles: Int = 0,
    val loading: Boolean = false,
    val error: ReviewError? = null,
)
