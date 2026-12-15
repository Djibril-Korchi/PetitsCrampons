package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Parametres
import kotlinx.coroutines.flow.StateFlow

interface ParametresRepository {
    val parametres: StateFlow<Parametres>
    fun enregistrer(parametres: Parametres)
}
