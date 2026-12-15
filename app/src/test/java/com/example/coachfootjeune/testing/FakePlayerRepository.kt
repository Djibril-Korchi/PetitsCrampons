package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class FakePlayerRepository(joueurs: List<Player> = emptyList()) : PlayerRepository {

    private val _joueurs = MutableStateFlow(joueurs)
    override val joueurs: StateFlow<List<Player>> = _joueurs

    override fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean) {
        _joueurs.update {
            it + Player(
                id = "p-${it.size + 1}",
                prenom = prenom,
                numeroMaillot = numeroMaillot,
                postePrefere = postePrefere,
                estGardien = estGardien,
            )
        }
    }

    override fun changerPresence(joueurId: String, present: Boolean) {
        _joueurs.update { joueurs -> joueurs.map { if (it.id == joueurId) it.copy(estPresent = present) else it } }
    }

    override fun archiverJoueur(joueurId: String) {
        _joueurs.update { joueurs -> joueurs.map { if (it.id == joueurId) it.copy(estArchive = true) else it } }
    }

    override fun modifierJoueur(joueur: Player) {
        _joueurs.update { joueurs -> joueurs.map { if (it.id == joueur.id) joueur else it } }
    }
}
