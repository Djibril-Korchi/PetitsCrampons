package com.example.coachfootjeune.data.network

import com.example.coachfootjeune.domain.model.EventType
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MatchJsonParserTest {

    @Test
    fun `parse_validJsonWithUnknownKeys_returnsMatches`() {
        val json = """
            [{"id":"m-1","date":"2026-10-31","opponent":"FC Voisins","extra":true,
              "events":[{"id":"evt-1","matchId":"m-1","minute":3,"type":"GOAL","team":"HOME","playerId":"p-7"}]}]
        """.trimIndent()

        val matches = MatchJsonParser.parse(json)

        assertEquals(1, matches.size)
        assertEquals(EventType.BUT, matches.single().evenements.single().type)
    }

    @Test
    fun `parse_invalidMatch_isDropped`() {
        val json = """[{"id":"m-1","date":"2026-10-31","opponent":"A"},{"id":null,"date":"2026-10-24","opponent":"B"}]"""

        assertEquals(listOf("m-1"), MatchJsonParser.parse(json).map { it.id })
    }

    @Test
    fun `parse_emptyArray_returnsEmptyList`() {
        assertTrue(MatchJsonParser.parse("[]").isEmpty())
    }

    @Test(expected = SerializationException::class)
    fun `parse_malformedJson_throws`() {
        MatchJsonParser.parse("{not json")
    }

    @Test
    fun `parse_sampleAsset_matchesSpecification`() {
        val matches = MatchJsonParser.parse(File("src/main/assets/matchs.json").readText())

        assertEquals(4, matches.size)
        assertEquals(listOf(14, 9, 17, 15), matches.map { it.evenements.size })
        matches.forEach { match ->
            assertEquals(match.scoreEquipe, match.evenements.count { it.type == EventType.BUT })
            assertEquals(match.scoreAdversaire, match.evenements.count { it.type == EventType.BUT_ADVERSE })
            assertTrue(match.evenements.all { it.matchId == match.id })
        }
        val specExample = matches.flatMap { it.evenements }.single { it.id == "evt-0412" }
        assertEquals("m-2026-10-31", specExample.matchId)
        assertEquals(12, specExample.minute)
        assertEquals(EventType.FAUTE, specExample.type)
        assertEquals("p-12", specExample.joueurId)
    }
}
