package com.example.coachfootjeune.data.network

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JsonMatchRemoteDataSourceTest {

    @Test
    fun `fetchMatches_validJson_returnsParsedMatches`() = runTest {
        val dataSource = JsonMatchRemoteDataSource(
            readJson = { """[{"id":"m-1","date":"2026-10-31","opponent":"FC Voisins"}]""" },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        assertEquals(listOf("m-1"), dataSource.fetchMatches().map { it.id })
    }

    @Test(expected = IllegalStateException::class)
    fun `fetchMatches_readerFails_propagatesError`() = runTest {
        val dataSource = JsonMatchRemoteDataSource(
            readJson = { throw IllegalStateException("missing file") },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        dataSource.fetchMatches()
    }

    @Test
    fun `fetchMatch_knownId_returnsMatch`() = runTest {
        val dataSource = JsonMatchRemoteDataSource(
            readJson = { TWO_MATCHES },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        assertEquals("FC Voisins", dataSource.fetchMatch("m-1", since = null)?.adversaire)
    }

    @Test
    fun `fetchMatch_unknownId_returnsNull`() = runTest {
        val dataSource = JsonMatchRemoteDataSource(
            readJson = { TWO_MATCHES },
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        assertNull(dataSource.fetchMatch("m-inconnu", since = null))
    }

    private companion object {
        const val TWO_MATCHES = """[
            {"id":"m-1","date":"2026-10-31","opponent":"FC Voisins"},
            {"id":"m-2","date":"2026-10-24","opponent":"AS Plaine"}
        ]"""
    }
}
