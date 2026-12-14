package com.example.coachfootjeune.domain.repository

import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    val joueurs: Flow<List<Player>>
    fun ajouterJoueur(prenom: String, numeroMaillot: Int, postePrefere: Poste?, estGardien: Boolean)
    fun changerPresence(joueurId: String, present: Boolean)
    fun archiverJoueur(joueurId: String)
    fun modifierJoueur(joueur: Player)
}
