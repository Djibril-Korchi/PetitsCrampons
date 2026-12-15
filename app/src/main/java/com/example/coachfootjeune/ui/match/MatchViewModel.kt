package com.example.coachfootjeune.ui.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import kotlinx.coroutines.flow.StateFlow

class MatchViewModel(private val session: MatchSession) : ViewModel() {

    val uiState: StateFlow<MatchUiState> = session.uiState

    fun isStart(): Boolean = !session.uiState.value.enPause

    fun demarrer() = session.demarrer()

    fun mettreEnPause() = session.mettreEnPause()

    fun periodeSuivante() = session.periodeSuivante()

    fun fermerAlerteRotation() = session.fermerAlerteRotation()

    fun reglerIntervalleRotation(minutes: Int) = session.reglerIntervalleRotation(minutes)

    fun ajouterButNous() = session.ajouterButNous()

    fun ajouterButAdversaire() = session.ajouterButAdversaire()

    fun choisirButeur(joueurId: String) = session.choisirButeur(joueurId)

    fun annulerDernierBut() = session.annulerDernierBut()

    fun selectionnerSortant(joueurId: String) = session.selectionnerSortant(joueurId)

    fun annulerSelection() = session.annulerSelection()

    fun faireEntrer(entrantId: String) = session.faireEntrer(entrantId)

    fun terminerMatch() = session.terminerMatch()

    fun matchSuivant(adversaire: String) = session.matchSuivant(adversaire)

    fun terminerPlateau() = session.terminerPlateau()

    fun nouveauPlateau() = session.nouveauPlateau()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                MatchViewModel((this[APPLICATION_KEY] as CoachFootApplication).container.matchSession)
            }
        }
    }
}
