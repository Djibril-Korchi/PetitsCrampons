package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryPlayerRepository : PlayerRepository {

    private val _joueurs = MutableStateFlow(joueursExemple)
    override val joueurs: StateFlow<List<Player>> = _joueurs.asStateFlow()

    override fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean) {
        val prenomTrim = prenom.trim()
        if (prenomTrim.isEmpty() || numeroMaillot < 1) return
        _joueurs.update { joueurs ->
            val dernierNumero = joueurs.maxOfOrNull { it.id.removePrefix(PREFIXE_ID).toIntOrNull() ?: 0 } ?: 0
            val joueur = Player(
                id = "$PREFIXE_ID${dernierNumero + 1}",
                prenom = prenomTrim,
                numeroMaillot = numeroMaillot,
                postePrefere = postePrefere,
                estGardien = estGardien,
            )
            joueurs + joueur
        }
    }

    override fun changerPresence(joueurId: String, present: Boolean) {
        modifierParId(joueurId) { it.copy(estPresent = present) }
    }

    override fun archiverJoueur(joueurId: String) {
        modifierParId(joueurId) { it.copy(estArchive = true) }
    }

    override fun modifierJoueur(joueur: Player) {
        modifierParId(joueur.id) { joueur }
    }

    private fun modifierParId(joueurId: String, transformation: (Player) -> Player) {
        _joueurs.update { joueurs ->
            joueurs.map { if (it.id == joueurId) transformation(it) else it }
        }
    }

    private companion object {
        const val PREFIXE_ID = "p-"

        val joueursExemple = listOf(
            Player(id = "p-1", prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
            Player(id = "p-2", prenom = "Tom", numeroMaillot = 16, postePrefere = Poste.GARDIEN, estGardien = true),
            Player(id = "p-3", prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
            Player(id = "p-4", prenom = "Adam", numeroMaillot = 5, postePrefere = Poste.DEFENSEUR),
            Player(id = "p-5", prenom = "Jade", numeroMaillot = 4, postePrefere = Poste.DEFENSEUR),
            Player(id = "p-6", prenom = "Noah", numeroMaillot = 2, postePrefere = Poste.DEFENSEUR, estPresent = false),
            Player(id = "p-7", prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU),
            Player(id = "p-8", prenom = "Inès", numeroMaillot = 10, postePrefere = Poste.MILIEU),
            Player(id = "p-9", prenom = "Ilyès", numeroMaillot = 8, postePrefere = Poste.MILIEU),
            Player(id = "p-10", prenom = "Sami", numeroMaillot = 9, postePrefere = Poste.ATTAQUANT),
            Player(id = "p-11", prenom = "Maël", numeroMaillot = 11, postePrefere = Poste.ATTAQUANT, estPresent = false),
            Player(id = "p-12", prenom = "Hugo", numeroMaillot = 14, postePrefere = Poste.ATTAQUANT, estArchive = true),
        )
    }
}
