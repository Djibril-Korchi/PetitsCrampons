package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.repository.CompositionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryCompositionRepository : CompositionRepository {

    private val _compositionValidee = MutableStateFlow<Composition?>(null)
    override val compositionValidee: StateFlow<Composition?> = _compositionValidee.asStateFlow()

    override fun enregistrer(composition: Composition) {
        _compositionValidee.value = composition
    }
}
