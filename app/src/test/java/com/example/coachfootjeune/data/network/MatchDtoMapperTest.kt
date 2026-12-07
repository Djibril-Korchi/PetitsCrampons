package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.data.network.dto.MatchDto
import com.example.coachfootjeune.data.network.dto.MatchEventDto
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.MatchFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class MatchDtoMapperTest {

    private val validEvent = MatchEventDto(
        id = "evt-0412",
        matchId = "m-1",
        minute = 12,
        type = "FOUL",
        team = "HOME",
        playerId = "p-12",
        comment = "Tacle en retard",
    )

    private val validMatch = MatchDto(
        id = "m-1",
        date = "2026-10-31",
        opponent = "FC Voisins",
        playersPerTeam = 5,
        teamScore = 2,
        opponentScore = 1,
        events = listOf(validEvent),
    )

    @Test
    fun `matchToDomainOrNull_validDto_mapsAllFields`() {
        val match = validMatch.toDomainOrNull()!!

        assertEquals("m-1", match.id)
        assertEquals(LocalDate.of(2026, 10, 31), match.date)
        assertEquals("FC Voisins", match.adversaire)
        assertEquals(MatchFormat.A_CINQ, match.format)
        assertEquals(2, match.scoreEquipe)
        assertEquals(1, match.scoreAdversaire)
        assertEquals(1, match.evenements.size)
    }

    @Test
    fun `matchToDomainOrNull_nullId_returnsNull`() {
        assertNull(validMatch.copy(id = null).toDomainOrNull())
    }

    @Test
    fun `matchToDomainOrNull_blankId_returnsNull`() {
        assertNull(validMatch.copy(id = " ").toDomainOrNull())
    }

    @Test
    fun `matchToDomainOrNull_invalidDate_returnsNull`() {
        assertNull(validMatch.copy(date = "31/10/2026").toDomainOrNull())
    }

    @Test
    fun `matchToDomainOrNull_blankOpponent_returnsNull`() {
        assertNull(validMatch.copy(opponent = "").toDomainOrNull())
    }

    @Test
    fun `matchToDomainOrNull_missingOptionalFields_usesDefaults`() {
        val match = validMatch.copy(playersPerTeam = null, teamScore = null, opponentScore = -1, events = null)
            .toDomainOrNull()!!

        assertEquals(MatchFormat.A_HUIT, match.format)
        assertEquals(0, match.scoreEquipe)
        assertEquals(0, match.scoreAdversaire)
        assertEquals(emptyList<Any>(), match.evenements)
    }

    @Test
    fun `matchToDomainOrNull_invalidAndDuplicateEvents_keepsValidSortedUnique`() {
        val events = listOf(
            validEvent.copy(id = "evt-b", minute = 30),
            validEvent.copy(id = "evt-a", minute = 5),
            validEvent.copy(id = "evt-a", minute = 6),
            validEvent.copy(id = "evt-c", type = "UNKNOWN"),
        )

        val match = validMatch.copy(events = events).toDomainOrNull()!!

        assertEquals(listOf("evt-a", "evt-b"), match.evenements.map { it.id })
    }

    @Test
    fun `eventToDomainOrNull_validDto_mapsAllFields`() {
        val event = validEvent.toDomainOrNull("m-1")!!

        assertEquals("evt-0412", event.id)
        assertEquals("m-1", event.matchId)
        assertEquals(12, event.minute)
        assertEquals(EventType.FAUTE, event.type)
        assertEquals(Equipe.NOUS, event.equipe)
        assertEquals("p-12", event.joueurId)
        assertEquals("Tacle en retard", event.commentaire)
    }

    @Test
    fun `eventToDomainOrNull_eachApiType_mapsToEventType`() {
        val expected = mapOf(
            "GOAL" to EventType.BUT,
            "OPPONENT_GOAL" to EventType.BUT_ADVERSE,
            "FOUL" to EventType.FAUTE,
            "SUBSTITUTION" to EventType.CHANGEMENT,
            "INJURY" to EventType.BLESSURE,
            "PERIOD_START" to EventType.DEBUT_PERIODE,
            "PERIOD_END" to EventType.FIN_PERIODE,
        )

        expected.forEach { (apiType, type) ->
            assertEquals(type, validEvent.copy(type = apiType).toDomainOrNull("m-1")?.type)
        }
    }

    @Test
    fun `eventToDomainOrNull_awayTeam_mapsToAdversaire`() {
        assertEquals(Equipe.ADVERSAIRE, validEvent.copy(team = "AWAY").toDomainOrNull("m-1")?.equipe)
    }

    @Test
    fun `eventToDomainOrNull_missingOptionalFields_keepsNulls`() {
        val event = validEvent.copy(matchId = null, team = null, playerId = " ", comment = "").toDomainOrNull("m-1")!!

        assertEquals("m-1", event.matchId)
        assertNull(event.equipe)
        assertNull(event.joueurId)
        assertNull(event.commentaire)
    }

    @Test
    fun `eventToDomainOrNull_nullId_returnsNull`() {
        assertNull(validEvent.copy(id = null).toDomainOrNull("m-1"))
    }

    @Test
    fun `eventToDomainOrNull_otherMatchId_returnsNull`() {
        assertNull(validEvent.toDomainOrNull("m-2"))
    }

    @Test
    fun `eventToDomainOrNull_negativeOrNullMinute_returnsNull`() {
        assertNull(validEvent.copy(minute = -1).toDomainOrNull("m-1"))
        assertNull(validEvent.copy(minute = null).toDomainOrNull("m-1"))
    }

    @Test
    fun `eventToDomainOrNull_unknownOrNullType_returnsNull`() {
        assertNull(validEvent.copy(type = "PENALTY").toDomainOrNull("m-1"))
        assertNull(validEvent.copy(type = null).toDomainOrNull("m-1"))
    }
}
