package com.example.coachfootjeune.testing

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakePlayerRepository(initial: List<Player> = emptyList()) : PlayerRepository {
    override val joueurs = MutableStateFlow(initial)

    override fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean) {
        joueurs.value = joueurs.value + Player(id = "p-${joueurs.value.size + 1}", prenom = prenom, numeroMaillot = numeroMaillot)
    }

    override fun changerPresence(joueurId: String, present: Boolean) = modifier(joueurId) { it.copy(estPresent = present) }

    override fun archiverJoueur(joueurId: String) = modifier(joueurId) { it.copy(estArchive = true) }

    override fun modifierJoueur(joueur: Player) = modifier(joueur.id) { joueur }

    private fun modifier(joueurId: String, transformation: (Player) -> Player) {
        joueurs.value = joueurs.value.map { if (it.id == joueurId) transformation(it) else it }
    }
}
