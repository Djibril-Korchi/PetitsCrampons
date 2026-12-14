package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.testing.joueursTest
import com.example.coachfootjeune.testing.matchVoisins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildTimelineTest {

    private fun event(id: String, minute: Int, type: EventType, equipe: Equipe? = Equipe.NOUS, joueurId: String? = null) =
        MatchEvent(id = id, matchId = matchVoisins.id, minute = minute, type = type, equipe = equipe, joueurId = joueurId)

    @Test
    fun `buildTimeline_goals_computesRunningScore`() {
        val match = matchVoisins.copy(
            evenements = listOf(
                event("e1", 3, EventType.BUT),
                event("e2", 9, EventType.FAUTE),
                event("e3", 18, EventType.BUT_ADVERSE, Equipe.ADVERSAIRE),
                event("e4", 27, EventType.BUT),
            ),
        )

        val timeline = buildTimeline(match, emptyList())

        assertEquals(listOf(1, null, 1, 2), timeline.map { it.scoreEquipe })
        assertEquals(listOf(0, null, 1, 1), timeline.map { it.scoreAdversaire })
    }

    @Test
    fun `buildTimeline_unsortedEvents_sortsByMinute`() {
        val match = matchVoisins.copy(
            evenements = listOf(event("e2", 20, EventType.BUT), event("e1", 5, EventType.BUT_ADVERSE, Equipe.ADVERSAIRE)),
        )

        val timeline = buildTimeline(match, emptyList())

        assertEquals(listOf("e1", "e2"), timeline.map { it.eventId })
        assertEquals(1 to 1, timeline.last().scoreEquipe to timeline.last().scoreAdversaire)
    }

    @Test
    fun `buildTimeline_knownPlayers_resolvesNamesIncludingArchived`() {
        val timeline = buildTimeline(matchVoisins, joueursTest)

        assertEquals("Léo", timeline[0].joueurNom)
        assertEquals("Hugo", timeline[1].joueurNom)
    }

    @Test
    fun `buildTimeline_unknownOrMissingPlayer_hasNoName`() {
        val match = matchVoisins.copy(
            evenements = listOf(event("e1", 3, EventType.BUT, joueurId = "p-99"), event("e2", 4, EventType.FAUTE)),
        )

        val timeline = buildTimeline(match, joueursTest)

        assertNull(timeline[0].joueurNom)
        assertNull(timeline[1].joueurNom)
    }

    @Test
    fun `buildTimeline_mapsTypeTeamAndComment`() {
        val timeline = buildTimeline(matchVoisins, emptyList())

        val faute = timeline[1]
        assertEquals(EventType.FAUTE, faute.type)
        assertFalse(faute.adverse)
        assertEquals("Tacle en retard", faute.commentaire)
        val finPeriode = timeline[2]
        assertFalse(finPeriode.adverse)
        assertNull(finPeriode.scoreEquipe)
    }

    @Test
    fun `buildTimeline_opponentEvent_isAdverse`() {
        val match = matchVoisins.copy(evenements = listOf(event("e1", 25, EventType.FAUTE, Equipe.ADVERSAIRE)))

        assertTrue(buildTimeline(match, emptyList()).single().adverse)
    }

    @Test
    fun `buildTimeline_noEvents_returnsEmpty`() {
        assertTrue(buildTimeline(matchVoisins.copy(evenements = emptyList()), joueursTest).isEmpty())
    }

    @Test
    fun `buildTimeline_annotatedEvent_keepsPinAndNote`() {
        val match = matchVoisins.copy(
            evenements = listOf(event("e1", 3, EventType.FAUTE).copy(estEpingle = true, noteCoach = "À revoir")),
        )

        val item = buildTimeline(match, emptyList()).single()

        assertTrue(item.estEpingle)
        assertEquals("À revoir", item.noteCoach)
    }
}
