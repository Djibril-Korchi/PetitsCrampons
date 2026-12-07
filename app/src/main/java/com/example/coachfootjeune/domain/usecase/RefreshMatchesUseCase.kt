package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.repository.MatchRepository

class RefreshMatchesUseCase(private val repository: MatchRepository) {
    suspend operator fun invoke() = repository.refresh()
}
