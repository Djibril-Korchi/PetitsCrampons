package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow

class ObserveMatchUseCase(private val repository: MatchRepository) {
    operator fun invoke(matchId: String): Flow<Match?> = repository.observeMatch(matchId)
}
