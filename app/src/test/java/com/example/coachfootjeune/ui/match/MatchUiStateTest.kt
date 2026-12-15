package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.MatchFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MatchUiStateTest {

    private val leo = joueursMatchExemple[3]
    private val tom = joueursMatchExemple[6]

    private val etatJoue = MatchUiState(
        adversaire = "AS Plaine",
        format = MatchFormat.A_HUIT,
        buts = listOf(
            But(Equipe.NOUS, 7, "p-7"),
            But(Equipe.ADVERSAIRE, 2),
            But(Equipe.NOUS, 9),
        ),
        changements = listOf(Changement(sortant = leo, entrant = tom, minute = 5, numeroMatch = 1)),
    )

    @Test
    fun `pasCommence_initialState_true`() {
        assertTrue(MatchUiState().pasCommence)
    }

    @Test
    fun `pasCommence_running_false`() {
        assertFalse(MatchUiState(enPause = false).pasCommence)
    }

    @Test
    fun `pasCommence_timeElapsed_false`() {
        assertFalse(MatchUiState(tempsEcouleMs = 1_000L).pasCommence)
    }

    @Test
    fun `pasCommence_secondPeriod_false`() {
        assertFalse(MatchUiState(periode = 2).pasCommence)
    }

    @Test
    fun `pasCommence_withGoal_false`() {
        assertFalse(MatchUiState(buts = listOf(But(Equipe.ADVERSAIRE, 1))).pasCommence)
    }

    @Test
    fun `pasCommence_withSubstitution_false`() {
        assertFalse(MatchUiState(changements = listOf(Changement(leo, tom, 1, 1))).pasCommence)
    }

    @Test
    fun `pasCommence_onBilan_false`() {
        assertFalse(MatchUiState(ecran = EcranMatch.BILAN_MATCH).pasCommence)
    }

    @Test
    fun `toMatchEvents_sortsEventsByMinute`() {
        val evenements = etatJoue.toMatchEvents("m1")

        assertEquals(listOf(2, 5, 7, 9), evenements.map { it.minute })
    }

    @Test
    fun `toMatchEvents_mapsGoals`() {
        val evenements = etatJoue.toMatchEvents("m1")

        val butNous = evenements.first { it.minute == 7 }
        assertEquals(EventType.BUT, butNous.type)
        assertEquals(Equipe.NOUS, butNous.equipe)
        assertEquals("p-7", butNous.joueurId)
        val butAdverse = evenements.first { it.minute == 2 }
        assertEquals(EventType.BUT_ADVERSE, butAdverse.type)
        assertEquals(Equipe.ADVERSAIRE, butAdverse.equipe)
        assertNull(butAdverse.joueurId)
    }

    @Test
    fun `toMatchEvents_mapsSubstitution`() {
        val changement = etatJoue.toMatchEvents("m1").first { it.type == EventType.CHANGEMENT }

        assertEquals(5, changement.minute)
        assertEquals(Equipe.NOUS, changement.equipe)
        assertEquals(tom.id, changement.joueurId)
        assertEquals(leo.id, changement.commentaire)
    }

    @Test
    fun `toMatchEvents_uniqueIdsLinkedToMatch`() {
        val evenements = etatJoue.toMatchEvents("m1")

        assertEquals(evenements.size, evenements.map { it.id }.toSet().size)
        assertTrue(evenements.all { it.matchId == "m1" })
    }

    @Test
    fun `toMatchEvents_noEvents_empty`() {
        assertTrue(MatchUiState().toMatchEvents("m1").isEmpty())
    }

    @Test
    fun `toMatch_copiesScoreOpponentAndFormat`() {
        val match = etatJoue.toMatch()

        assertEquals("AS Plaine", match.adversaire)
        assertEquals(2, match.scoreEquipe)
        assertEquals(1, match.scoreAdversaire)
        assertEquals(MatchFormat.A_HUIT, match.format)
        assertEquals(LocalDate.now(), match.date)
    }

    @Test
    fun `toMatch_eventsLinkedToMatchId`() {
        val match = etatJoue.toMatch()

        assertEquals(4, match.evenements.size)
        assertTrue(match.evenements.all { it.matchId == match.id })
    }

    @Test
    fun `toMatch_calledTwice_differentIds`() {
        assertNotEquals(etatJoue.toMatch().id, etatJoue.toMatch().id)
    }
}
