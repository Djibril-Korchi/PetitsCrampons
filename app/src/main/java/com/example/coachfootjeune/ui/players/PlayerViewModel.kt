package com.example.coachfootjeune.ui.players

import androidx.lifecycle.ViewModel
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

class PlayerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState(joueurs = joueursExemple))
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean) {
        val prenomTrim = prenom.trim()
        if (prenomTrim.isEmpty()) return
        _uiState.update { state ->
            val nouvelId = (state.joueurs.maxOfOrNull { it.id } ?: 0) + 1
            val joueur = Player(
                id = nouvelId,
                prenom = prenomTrim,
                numeroMaillot = numeroMaillot,
                postePrefere = postePrefere,
                estGardien = estGardien,
            )
            state.copy(joueurs = state.joueurs + joueur)
        }
    }

    fun changerPresence(joueurId: Long, present: Boolean) {
        modifierParId(joueurId) { it.copy(estPresent = present) }
    }

    fun archiverJoueur(joueurId: Long) {
        modifierParId(joueurId) { it.copy(estArchive = true) }
    }

    fun modifierJoueur(joueur: Player) {
        modifierParId(joueur.id) { joueur }
    }

    private fun modifierParId(joueurId: Long, transformation: (Player) -> Player) {
        _uiState.update { state ->
            state.copy(joueurs = state.joueurs.map { if (it.id == joueurId) transformation(it) else it })
        }
    }
}

val joueursExemple = listOf(
    Player(id = 1, prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = 2, prenom = "Tom", numeroMaillot = 16, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = 3, prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
    Player(id = 4, prenom = "Adam", numeroMaillot = 5, postePrefere = Poste.DEFENSEUR),
    Player(id = 5, prenom = "Jade", numeroMaillot = 4, postePrefere = Poste.DEFENSEUR),
    Player(id = 6, prenom = "Noah", numeroMaillot = 2, postePrefere = Poste.DEFENSEUR, estPresent = false),
    Player(id = 7, prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU),
    Player(id = 8, prenom = "Inès", numeroMaillot = 10, postePrefere = Poste.MILIEU),
    Player(id = 9, prenom = "Ilyès", numeroMaillot = 8, postePrefere = Poste.MILIEU),
    Player(id = 10, prenom = "Sami", numeroMaillot = 9, postePrefere = Poste.ATTAQUANT),
    Player(id = 11, prenom = "Maël", numeroMaillot = 11, postePrefere = Poste.ATTAQUANT, estPresent = false),

    Player(id = 12, prenom = "Hugo", numeroMaillot = 14, postePrefere = Poste.ATTAQUANT, estArchive = true),
)
