package com.example.coachfootjeune.data.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteServerExceptionTest {

    @Test
    fun `isServerError_code500_returnsTrue`() {
        assertTrue(RemoteServerException(500).isServerError)
    }

    @Test
    fun `isServerError_code599_returnsTrue`() {
        assertTrue(RemoteServerException(599).isServerError)
    }

    @Test
    fun `isServerError_code499_returnsFalse`() {
        assertFalse(RemoteServerException(499).isServerError)
    }

    @Test
    fun `isServerError_code600_returnsFalse`() {
        assertFalse(RemoteServerException(600).isServerError)
    }
}
