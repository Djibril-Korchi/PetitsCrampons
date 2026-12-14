package com.example.coachfootjeune.ui.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class PlayerUiState(
    val joueurs: List<Player> = emptyList(),
) {
    val joueursActifs: List<Player>
        get() = joueurs.filter { !it.estArchive }

    val joueursPresents: List<Player>
        get() = joueursActifs.filter { it.estPresent }

    val gardiens: List<Player>
        get() = joueursActifs.filter { it.estGardien }

    val joueursArchives: List<Player>
        get() = joueurs.filter { it.estArchive }
}

class PlayerViewModel(private val repository: PlayerRepository) : ViewModel() {

    val uiState: StateFlow<PlayerUiState> = repository.joueurs
        .map { joueurs -> PlayerUiState(joueurs = joueurs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlayerUiState())

    fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean) {
        repository.ajouterJoueur(prenom, numeroMaillot, postePrefere, estGardien)
    }

    fun changerPresence(joueurId: String, present: Boolean) {
        repository.changerPresence(joueurId, present)
    }

    fun archiverJoueur(joueurId: String) {
        repository.archiverJoueur(joueurId)
    }

    fun modifierJoueur(joueur: Player) {
        repository.modifierJoueur(joueur)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val repository = (this[APPLICATION_KEY] as CoachFootApplication).container.playerRepository
                PlayerViewModel(repository)
            }
        }
    }
}
