package com.example.coachfootjeune.data.network

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
}
