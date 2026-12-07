package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow

class ObserveMatchesUseCase(private val repository: MatchRepository) {
    operator fun invoke(): Flow<List<Match>> = repository.matches
}
