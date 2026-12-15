package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository

class InsertMatchUseCase(private val repository: MatchRepository) {
    suspend operator fun invoke(match: Match) = repository.insertMatch(match)
}