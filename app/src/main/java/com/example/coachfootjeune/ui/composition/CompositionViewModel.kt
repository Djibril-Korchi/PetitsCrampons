package com.example.coachfootjeune.ui.composition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.model.Dispositif
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.repository.CompositionRepository
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CompositionViewModel(
    playerRepository: PlayerRepository,
    private val compositionRepository: CompositionRepository,
) : ViewModel() {

    // Composition en cours d'édition : elle n'est enregistrée dans le repository qu'à la validation.
    private val _brouillon = MutableStateFlow(compositionRepository.compositionValidee.value ?: Composition())
    private val _selection = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CompositionUiState> = combine(
        playerRepository.joueurs,
        _brouillon,
        _selection,
        compositionRepository.compositionValidee,
    ) { joueurs, brouillon, selection, validee ->
        val disponibles = joueurs.filter(::estDisponible)
        val parId = disponibles.associateBy { it.id }
        CompositionUiState(
            dispositif = brouillon.dispositif,
            emplacements = brouillon.emplacements.mapIndexed { index, id -> EmplacementUi(index, id?.let(parId::get)) },
            banc = disponibles.filter { it.id !in brouillon.titulaires },
            joueurSelectionneId = selection?.takeIf { it in parId },
            estValidee = brouillon == validee,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CompositionUiState())

    init {
        // Un joueur devenu absent ou archivé quitte le terrain.
        viewModelScope.launch {
            playerRepository.joueurs.collect { joueurs ->
                val disponibles = joueurs.filter(::estDisponible).map { it.id }.toSet()
                _brouillon.update { it.limiterA(disponibles) }
                _selection.update { it?.takeIf { id -> id in disponibles } }
            }
        }
    }

    fun changerFormat(format: MatchFormat) {
        _brouillon.update { it.avecFormat(format) }
        _selection.value = null
    }

    fun changerDispositif(dispositif: Dispositif) {
        _brouillon.update { it.avecDispositif(dispositif) }
        _selection.value = null
    }

    fun placer(joueurId: String, index: Int) {
        _brouillon.update { it.placer(joueurId, index) }
        _selection.value = null
    }

    fun retirer(joueurId: String) {
        _brouillon.update { it.retirer(joueurId) }
        _selection.value = null
    }

    /** Clic sur un joueur du banc : le sélectionne, ou le fait entrer à la place du titulaire sélectionné. */
    fun cliquerJoueurBanc(joueurId: String) {
        val selection = _selection.value
        val indexSelection = selection?.let { _brouillon.value.indexDe(it) } ?: -1
        when {
            selection == joueurId -> _selection.value = null
            indexSelection >= 0 -> placer(joueurId, indexSelection)
            else -> _selection.value = joueurId
        }
    }

    /** Clic sur un emplacement : y place le joueur sélectionné, sinon sélectionne son occupant. */
    fun cliquerEmplacement(index: Int) {
        val selection = _selection.value
        val occupant = _brouillon.value.emplacements.getOrNull(index)
        when {
            selection != null && selection != occupant -> placer(selection, index)
            selection != null -> _selection.value = null
            else -> _selection.value = occupant
        }
    }

    /** Clic sur le banc : le titulaire sélectionné y retourne. */
    fun cliquerBanc() {
        val selection = _selection.value ?: return
        if (_brouillon.value.indexDe(selection) >= 0) retirer(selection) else _selection.value = null
    }

    fun valider() {
        compositionRepository.enregistrer(_brouillon.value)
        _selection.value = null
    }

    private fun estDisponible(joueur: Player) = joueur.estPresent && !joueur.estArchive

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CoachFootApplication).container
                CompositionViewModel(container.playerRepository, container.compositionRepository)
            }
        }
    }
}
