package com.example.coachfootjeune.data.local

import com.example.coachfootjeune.testing.matchVoisins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatchEntityMapperTest {

    @Test
    fun `matchToEntity_storesIsoDateAndEnumName`() {
        val entity = matchVoisins.toEntity()

        assertEquals("2026-10-31", entity.date)
        assertEquals("A_CINQ", entity.format)
        assertEquals("FC Voisins", entity.adversaire)
    }

    @Test
    fun `eventToEntity_nullTeam_storesNull`() {
        val entity = matchVoisins.evenements.last().toEntity()

        assertEquals("FIN_PERIODE", entity.type)
        assertNull(entity.equipe)
    }

    @Test
    fun `toDomain_roundTrip_returnsOriginalMatch`() {
        val row = MatchWithEvents(
            match = matchVoisins.toEntity(),
            events = matchVoisins.evenements.reversed().map { it.toEntity() },
        )

        assertEquals(matchVoisins, row.toDomain())
    }
}
