package com.example.coachfootjeune.ui.match

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.coachfootjeune.CoachFootApplication
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.domain.usecase.InsertMatchUseCase
import com.example.coachfootjeune.domain.usecase.SetEventPinnedUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class MatchViewModel(
    joueurs: List<Player> = joueursMatchExemple,
    adversaire: String = ADVERSAIRE_EXEMPLE,
    format: MatchFormat = MatchFormat.A_CINQ,
    private val horloge: () -> Long = SystemClock::elapsedRealtime,
    private val insertMatch: InsertMatchUseCase,
    ) : ViewModel() {
    private val _saveError = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(
        MatchUiState(
            adversaire = adversaire,
            format = format,
            terrain = joueurs.take(format.joueursParEquipe),
            banc = joueurs.drop(format.joueursParEquipe),
        )
    )
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    private var tempsCumuleMs = 0L
    private var isStart = false
    private var prochaineRotationMs = _uiState.value.intervalleRotationMs
    private var debutCourantMs: Long? = null
    private var ticker: Job? = null

    fun isStart(): Boolean {
        return isStart
    }

    fun demarrer() {
        val state = _uiState.value
        if (!state.enPause || state.periodeTerminee) return
        isStart = true
        debutCourantMs = horloge()
        _uiState.update { it.copy(enPause = false) }
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (true) {
                delay(INTERVALLE_RAFRAICHISSEMENT_MS)
                rafraichirTemps()
            }
        }
    }

    fun mettreEnPause() {
        if (_uiState.value.enPause) return
        isStart = false
        figerTemps(tempsEcouleActuel())
    }

    fun periodeSuivante() {
        if (_uiState.value.periode >= _uiState.value.nombrePeriodes) return
        arreterChrono()
        tempsCumuleMs = 0L
        prochaineRotationMs = _uiState.value.intervalleRotationMs
        _uiState.update {
            it.copy(
                periode = it.periode + 1,
                tempsEcouleMs = 0L,
                enPause = true,
                rotationRestanteMs = it.intervalleRotationMs,
                alerteRotation = false,
                signalRotationEnAttente = false,
            )
        }
    }

    fun fermerAlerteRotation() {
        if (!_uiState.value.alerteRotation) return
        prochaineRotationMs = tempsEcouleActuel() + _uiState.value.intervalleRotationMs
        _uiState.update {
            it.copy(alerteRotation = false, signalRotationEnAttente = false, rotationRestanteMs = it.intervalleRotationMs)
        }
    }

    fun signalRotationDeclenche() {
        _uiState.update { it.copy(signalRotationEnAttente = false) }
    }

    fun reglerIntervalleRotation(minutes: Int) {
        if (minutes < 1) return
        val intervalle = minutes * MINUTE_MS
        prochaineRotationMs = tempsEcouleActuel() + intervalle
        _uiState.update {
            it.copy(
                intervalleRotationMs = intervalle,
                rotationRestanteMs = intervalle,
                alerteRotation = false,
                signalRotationEnAttente = false,
            )
        }
    }

    fun ajouterButNous() = ajouterBut(Equipe.NOUS)

    fun ajouterButAdversaire() = ajouterBut(Equipe.ADVERSAIRE)

    fun choisirButeur(joueurId: String) {
        _uiState.update { state ->
            val dernier = state.buts.lastOrNull()
            if (dernier?.equipe != Equipe.NOUS || state.terrain.none { it.id == joueurId }) {
                state
            } else {
                state.copy(buts = state.buts.dropLast(1) + dernier.copy(buteurId = joueurId))
            }
        }
    }

    fun selectionnerSortant(joueurId: String) {
        _uiState.update { state ->
            if (state.terrain.any { it.id == joueurId }) state.copy(joueurSortantId = joueurId) else state
        }
    }

    fun annulerSelection() {
        _uiState.update { it.copy(joueurSortantId = null) }
    }

    fun faireEntrer(entrantId: String) {
        val minute = minuteCourante()
        _uiState.update { state ->
            val sortant = state.joueurSortant
            val entrant = state.banc.firstOrNull { it.id == entrantId }
            if (sortant == null || entrant == null) {
                state
            } else {
                state.copy(
                    terrain = state.terrain.map { if (it.id == sortant.id) entrant else it },
                    banc = state.banc.map { if (it.id == entrant.id) sortant else it },
                    joueurSortantId = null,
                    changements = state.changements + Changement(
                        sortant = sortant,
                        entrant = entrant,
                        minute = minute,
                        numeroMatch = state.numeroMatch
                    )
                )
            }
        }
    }

    fun terminerMatch() {
        if (_uiState.value.ecran != EcranMatch.EN_COURS) return
        val temps = tempsEcouleActuel()
        arreterChrono()
        tempsCumuleMs = temps
        _uiState.update {
            it.copy(
                tempsEcouleMs = temps,
                enPause = true,
                alerteRotation = false,
                signalRotationEnAttente = false,
                joueurSortantId = null,
                ecran = EcranMatch.BILAN_MATCH,
                resultats = it.resultats + ResultatMatch(
                    numeroMatch = it.numeroMatch,
                    adversaire = it.adversaire,
                    buts = it.buts,
                    changements = it.changements,
                ),
            )
        }

        val resultat = _uiState.value
        save { insertMatch(resultat.toMatch()) }
    }

    fun matchSuivant(adversaire: String) {
        if (_uiState.value.ecran != EcranMatch.BILAN_MATCH) return
        tempsCumuleMs = 0L
        prochaineRotationMs = _uiState.value.intervalleRotationMs
        _uiState.update {
            it.copy(
                adversaire = adversaire.trim(),
                numeroMatch = it.numeroMatch + 1,
                periode = 1,
                tempsEcouleMs = 0L,
                enPause = true,
                rotationRestanteMs = it.intervalleRotationMs,
                buts = emptyList(),
                changements = emptyList(),
                ecran = EcranMatch.EN_COURS,
            )
        }
    }

    fun terminerPlateau() {
        _uiState.update { if (it.ecran == EcranMatch.BILAN_MATCH) it.copy(ecran = EcranMatch.BILAN_PLATEAU) else it }
    }

    fun nouveauPlateau() {
        if (_uiState.value.ecran != EcranMatch.BILAN_PLATEAU) return
        tempsCumuleMs = 0L
        prochaineRotationMs = _uiState.value.intervalleRotationMs
        _uiState.update {
            MatchUiState(
                format = it.format,
                nombrePeriodes = it.nombrePeriodes,
                dureePeriodeMs = it.dureePeriodeMs,
                intervalleRotationMs = it.intervalleRotationMs,
                rotationRestanteMs = it.intervalleRotationMs,
                terrain = it.terrain,
                banc = it.banc,
            )
        }
    }

    fun annulerDernierBut() {
        _uiState.update { it.copy(buts = it.buts.dropLast(1)) }
    }

    private fun ajouterBut(equipe: Equipe) {
        val minute = minuteCourante()
        _uiState.update { it.copy(buts = it.buts + But(equipe = equipe, minute = minute)) }
    }

    private fun rafraichirTemps() {
        val temps = tempsEcouleActuel()
        if (temps >= _uiState.value.dureePeriodeMs) {
            figerTemps(temps)
        } else {
            _uiState.update { avecTemps(it, temps) }
        }
    }

    private fun figerTemps(temps: Long) {
        arreterChrono()
        tempsCumuleMs = temps
        _uiState.update { avecTemps(it, temps).copy(enPause = true) }
    }

    private fun avecTemps(state: MatchUiState, temps: Long): MatchUiState {
        if (state.alerteRotation) return state.copy(tempsEcouleMs = temps)
        val restant = prochaineRotationMs - temps
        return when {
            restant > 0 -> state.copy(tempsEcouleMs = temps, rotationRestanteMs = restant)
            temps >= state.dureePeriodeMs -> state.copy(tempsEcouleMs = temps, rotationRestanteMs = 0L)
            else -> state.copy(
                tempsEcouleMs = temps,
                rotationRestanteMs = 0L,
                alerteRotation = true,
                signalRotationEnAttente = true,
            )
        }
    }

    private fun arreterChrono() {
        ticker?.cancel()
        ticker = null
        debutCourantMs = null
    }

    private fun tempsEcouleActuel(): Long {
        val enCours = debutCourantMs?.let { horloge() - it } ?: 0L
        return (tempsCumuleMs + enCours).coerceAtMost(_uiState.value.dureePeriodeMs)
    }

    private fun minuteCourante(): Int {
        val state = _uiState.value
        val tempsTotalMs = (state.periode - 1) * state.dureePeriodeMs + tempsEcouleActuel()
        return ((tempsTotalMs - 1).coerceAtLeast(0L) / MINUTE_MS).toInt() + 1
    }

    private fun save(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _saveError.value = true
            }
        }
    }

    companion object {
        const val ADVERSAIRE_EXEMPLE = "FC Voisins"
        const val INTERVALLE_RAFRAICHISSEMENT_MS = 250L
        private const val MINUTE_MS = 60_000L

        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CoachFootApplication).container

                MatchViewModel(
                    insertMatch = InsertMatchUseCase(container.matchRepository)
                )
            }
        }
    }
}

val joueursMatchExemple = listOf(
    Player(id = "p-1", prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = "p-3", prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-4", prenom = "Adam", numeroMaillot = 5, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-7", prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU),
    Player(id = "p-8", prenom = "Inès", numeroMaillot = 10, postePrefere = Poste.MILIEU),
    Player(id = "p-10", prenom = "Sami", numeroMaillot = 9, postePrefere = Poste.ATTAQUANT),
    Player(id = "p-2", prenom = "Tom", numeroMaillot = 16, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = "p-5", prenom = "Jade", numeroMaillot = 4, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-9", prenom = "Ilyès", numeroMaillot = 8, postePrefere = Poste.MILIEU),
)
