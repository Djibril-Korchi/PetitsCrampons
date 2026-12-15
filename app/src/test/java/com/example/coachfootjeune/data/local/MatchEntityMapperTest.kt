package com.example.coachfootjeune.data.local

import com.example.coachfootjeune.data.local.event.EventAnnotationEntity
import com.example.coachfootjeune.data.local.event.EventWithAnnotation
import com.example.coachfootjeune.data.local.match.MatchWithEvents
import com.example.coachfootjeune.data.local.match.toDomain
import com.example.coachfootjeune.data.local.match.toEntity
import com.example.coachfootjeune.testing.matchVoisins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
            events = matchVoisins.evenements.reversed().map { EventWithAnnotation(it.toEntity()) },
        )

        assertEquals(matchVoisins, row.toDomain())
    }

    @Test
    fun `toDomain_withAnnotation_mapsPinAndNote`() {
        val event = matchVoisins.evenements.first()
        val row = MatchWithEvents(
            match = matchVoisins.toEntity(),
            events = listOf(
                EventWithAnnotation(
                    event.toEntity(),
                    EventAnnotationEntity(event.id, true, "Bien joué")
                )
            ),
        )

        val mapped = row.toDomain().evenements.single()

        assertTrue(mapped.estEpingle)
        assertEquals("Bien joué", mapped.noteCoach)
    }

    @Test
    fun `eventToDomain_noAnnotation_isNotPinnedWithoutNote`() {
        val mapped = matchVoisins.evenements.first().toEntity().toDomain()

        assertFalse(mapped.estEpingle)
        assertNull(mapped.noteCoach)
    }
}
