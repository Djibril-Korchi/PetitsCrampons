package com.example.coachfootjeune.domain.usecase

import com.example.coachfootjeune.domain.repository.MatchRepository

class SetEventNoteUseCase(private val repository: MatchRepository) {
    suspend operator fun invoke(eventId: String, note: String?) {
        val validNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(NOTE_MAX_LENGTH)
        repository.setEventNote(eventId, validNote)
    }

    companion object {
        const val NOTE_MAX_LENGTH = 500
    }
}
