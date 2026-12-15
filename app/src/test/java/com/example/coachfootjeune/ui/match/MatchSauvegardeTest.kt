package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.MatchFormat
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchSauvegardeTest {

    private val etat = MatchUiState(
        adversaire = "AS Plaine",
        format = MatchFormat.A_CINQ,
        numeroMatch = 2,
        periode = 2,
        tempsEcouleMs = 999L,
        enPause = false,
        alerteRotation = true,
        signalRotationEnAttente = true,
        terrain = joueursMatchExemple.take(5),
        banc = joueursMatchExemple.drop(5),
        buts = listOf(But(Equipe.NOUS, 3, "p-7"), But(Equipe.ADVERSAIRE, 8)),
        joueurSortantId = "p-7",
        changements = listOf(Changement(joueursMatchExemple[3], joueursMatchExemple[5], 5, 2)),
        resultats = listOf(
            ResultatMatch(1, "FC Voisins", listOf(But(Equipe.NOUS, 2, "p-8")), emptyList()),
        ),
    )

    @Test
    fun `versSauvegarde_keepsChronoInternals`() {
        val sauvegarde = etat.versSauvegarde(tempsCumuleMs = 120_000L, debutCourantMs = 50L, prochaineRotationMs = 300_000L)

        assertEquals(120_000L, sauvegarde.tempsCumuleMs)
        assertEquals(50L, sauvegarde.debutCourantMs)
        assertEquals(300_000L, sauvegarde.prochaineRotationMs)
    }

    @Test
    fun `versUiState_roundTrip_restoresMatchDataPaused`() {
        val restaure = etat.versSauvegarde(120_000L, 50L, 300_000L).versUiState()

        assertEquals(etat.adversaire, restaure.adversaire)
        assertEquals(etat.numeroMatch, restaure.numeroMatch)
        assertEquals(etat.periode, restaure.periode)
        assertEquals(etat.terrain, restaure.terrain)
        assertEquals(etat.banc, restaure.banc)
        assertEquals(etat.buts, restaure.buts)
        assertEquals(etat.changements, restaure.changements)
        assertEquals(etat.resultats, restaure.resultats)
        assertTrue(restaure.alerteRotation)
        assertTrue(restaure.enPause)
        assertEquals(120_000L, restaure.tempsEcouleMs)
        assertEquals(180_000L, restaure.rotationRestanteMs)
    }

    @Test
    fun `versUiState_transientFields_notRestored`() {
        val restaure = etat.versSauvegarde(0L, null, 300_000L).versUiState()

        assertFalse(restaure.signalRotationEnAttente)
        assertNull(restaure.joueurSortantId)
    }

    @Test
    fun `versUiState_rotationOverdue_remainingIsZero`() {
        val restaure = etat.versSauvegarde(400_000L, null, 300_000L).versUiState()

        assertEquals(0L, restaure.rotationRestanteMs)
    }

    @Test
    fun `json_roundTrip_keepsAllFields`() {
        val sauvegarde = etat.versSauvegarde(120_000L, 50L, 300_000L)

        val texte = Json.encodeToString(SauvegardeMatch.serializer(), sauvegarde)

        assertEquals(sauvegarde, Json.decodeFromString(SauvegardeMatch.serializer(), texte))
    }
}
