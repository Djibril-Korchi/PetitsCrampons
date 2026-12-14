package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.repository.MatchRepository

class SetEventPinnedUseCase(private val repository: MatchRepository) {
    suspend operator fun invoke(eventId: String, pinned: Boolean) = repository.setEventPinned(eventId, pinned)
}
