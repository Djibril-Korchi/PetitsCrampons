package com.example.coachfootjeune.ui.match

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchFormattersTest {

    @Test
    fun `formaterChrono_zero_returnsDoubleZero`() {
        assertEquals("00:00", formaterChrono(0L))
    }

    @Test
    fun `formaterChrono_partialSecond_roundsDown`() {
        assertEquals("07:42", formaterChrono(462_999L))
    }

    @Test
    fun `formaterChrono_negative_returnsZero`() {
        assertEquals("00:00", formaterChrono(-5_000L))
    }

    @Test
    fun `formaterCompteARebours_partialSecond_roundsUp`() {
        assertEquals("0:18", formaterCompteARebours(17_001L))
    }

    @Test
    fun `formaterCompteARebours_fiveMinutes_returnsFiveZero`() {
        assertEquals("5:00", formaterCompteARebours(300_000L))
    }

    @Test
    fun `formaterCompteARebours_zero_returnsZero`() {
        assertEquals("0:00", formaterCompteARebours(0L))
    }
}
