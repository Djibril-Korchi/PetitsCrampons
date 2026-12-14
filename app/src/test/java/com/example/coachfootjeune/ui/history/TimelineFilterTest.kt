package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.EventType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineFilterTest {

    private val items = listOf(
        TimelineItem("e1", 3, EventType.BUT, adverse = false, joueurId = "p-7", joueurNom = "Léo", scoreEquipe = 1, scoreAdversaire = 0),
        TimelineItem("e2", 9, EventType.FAUTE, adverse = false, joueurId = "p-4", joueurNom = "Adam"),
        TimelineItem("e3", 18, EventType.BUT_ADVERSE, adverse = true, scoreEquipe = 1, scoreAdversaire = 1),
        TimelineItem("e4", 20, EventType.FIN_PERIODE, adverse = false),
        TimelineItem("e5", 21, EventType.CHANGEMENT, adverse = false, joueurId = "p-10", joueurNom = "Sami"),
        TimelineItem("e6", 24, EventType.BLESSURE, adverse = false, joueurId = "p-7", joueurNom = "Léo"),
        TimelineItem("e7", 25, EventType.FAUTE, adverse = false, joueurId = "p-99"),
    )

    private fun ids(filtreType: FiltreType, joueurId: String? = null) =
        filterTimeline(items, filtreType, joueurId).map { it.eventId }

    @Test
    fun `filterTimeline_tout_keepsEverything`() {
        assertEquals(items.map { it.eventId }, ids(FiltreType.TOUT))
    }

    @Test
    fun `filterTimeline_buts_keepsOurAndOpponentGoals`() {
        assertEquals(listOf("e1", "e3"), ids(FiltreType.BUTS))
    }

    @Test
    fun `filterTimeline_eachType_keepsMatchingEvents`() {
        assertEquals(listOf("e2", "e7"), ids(FiltreType.FAUTES))
        assertEquals(listOf("e5"), ids(FiltreType.CHANGEMENTS))
        assertEquals(listOf("e6"), ids(FiltreType.BLESSURES))
    }

    @Test
    fun `filterTimeline_player_keepsOnlyPlayerEvents`() {
        assertEquals(listOf("e1", "e6"), ids(FiltreType.TOUT, "p-7"))
    }

    @Test
    fun `filterTimeline_typeAndPlayer_combinesBoth`() {
        assertEquals(listOf("e1"), ids(FiltreType.BUTS, "p-7"))
        assertTrue(ids(FiltreType.FAUTES, "p-7").isEmpty())
    }

    @Test
    fun `filterTimeline_goalFilter_keepsRunningScore`() {
        val opponentGoal = filterTimeline(items, FiltreType.BUTS, null).last()

        assertEquals(1 to 1, opponentGoal.scoreEquipe to opponentGoal.scoreAdversaire)
    }

    @Test
    fun `filtreType_accepte_periodEventsOnlyInTout`() {
        assertTrue(FiltreType.TOUT.accepte(EventType.DEBUT_PERIODE))
        FiltreType.entries.filter { it != FiltreType.TOUT }.forEach {
            assertFalse(it.accepte(EventType.FIN_PERIODE))
        }
    }

    @Test
    fun `joueursFiltrables_returnsDistinctNamedPlayersSortedByName`() {
        assertEquals(
            listOf(JoueurFiltrable("p-4", "Adam"), JoueurFiltrable("p-7", "Léo"), JoueurFiltrable("p-10", "Sami")),
            joueursFiltrables(items),
        )
    }

    @Test
    fun `joueursFiltrables_noPlayers_returnsEmpty`() {
        assertTrue(joueursFiltrables(items.filter { it.joueurNom == null }).isEmpty())
    }
}
