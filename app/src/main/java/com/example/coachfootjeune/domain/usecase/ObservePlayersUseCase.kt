package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow

class ObservePlayersUseCase(private val repository: PlayerRepository) {
    operator fun invoke(): Flow<List<Player>> = repository.joueurs
}
