package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.repository.ParametresRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemoryParametresRepository : ParametresRepository {

    private val _parametres = MutableStateFlow(Parametres())
    override val parametres: StateFlow<Parametres> = _parametres.asStateFlow()

    override fun enregistrer(parametres: Parametres) {
        _parametres.value = parametres
    }
}
