package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Composition
import kotlinx.coroutines.flow.StateFlow

interface CompositionRepository {
    /** Dernière composition validée par le coach, null tant qu'aucune ne l'a été. */
    val compositionValidee: StateFlow<Composition?>
    fun enregistrer(composition: Composition)
}
