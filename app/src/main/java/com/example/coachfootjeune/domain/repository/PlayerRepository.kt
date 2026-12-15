package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import kotlinx.coroutines.flow.StateFlow

interface PlayerRepository {
    val joueurs: StateFlow<List<Player>>
    fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean)
    fun changerPresence(joueurId: String, present: Boolean)
    fun archiverJoueur(joueurId: String)
    fun modifierJoueur(joueur: Player)
}
