package com.example.coachfootjeune.ui.match

import androidx.lifecycle.ViewModel
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MatchViewModel(
    joueurs: List<Player> = joueursMatchExemple,
    adversaire: String = ADVERSAIRE_EXEMPLE,
    format: MatchFormat = MatchFormat.A_CINQ,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MatchUiState(
            adversaire = adversaire,
            format = format,
            terrain = joueurs.take(format.joueursParEquipe),
            banc = joueurs.drop(format.joueursParEquipe),
        ),
    )
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    fun ajouterButNous() = ajouterBut(Equipe.NOUS)

    fun ajouterButAdversaire() = ajouterBut(Equipe.ADVERSAIRE)

    fun choisirButeur(joueurId: Long) {
        _uiState.update { state ->
            val dernier = state.buts.lastOrNull()
            if (dernier?.equipe != Equipe.NOUS || state.terrain.none { it.id == joueurId }) {
                state
            } else {
                state.copy(buts = state.buts.dropLast(1) + dernier.copy(buteurId = joueurId))
            }
        }
    }

    fun annulerDernierBut() {
        _uiState.update { it.copy(buts = it.buts.dropLast(1)) }
    }

    private fun ajouterBut(equipe: Equipe) {
        _uiState.update { state ->
            state.copy(buts = state.buts + But(equipe = equipe, minute = minuteCourante(state)))
        }
    }

    private fun minuteCourante(state: MatchUiState): Int = (state.tempsEcouleMs / 60_000L).toInt() + 1

    companion object {
        const val ADVERSAIRE_EXEMPLE = "FC Voisins"
    }
}

val joueursMatchExemple = listOf(
    Player(id = 1, prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = 3, prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
    Player(id = 5, prenom = "Adam", numeroMaillot = 5, postePrefere = Poste.DEFENSEUR),
    Player(id = 7, prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU),
    Player(id = 10, prenom = "Inès", numeroMaillot = 10, postePrefere = Poste.MILIEU),
    Player(id = 9, prenom = "Sami", numeroMaillot = 9, postePrefere = Poste.ATTAQUANT),
    Player(id = 12, prenom = "Tom", numeroMaillot = 12, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = 4, prenom = "Jade", numeroMaillot = 4, postePrefere = Poste.DEFENSEUR),
    Player(id = 6, prenom = "Ilyès", numeroMaillot = 6, postePrefere = Poste.MILIEU),
)
