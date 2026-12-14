package com.example.coachfootjeune.data.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.Instant

class RetrofitMatchRemoteDataSourceTest {

    private val server = MockWebServer()
    private lateinit var dataSource: RetrofitMatchRemoteDataSource

    @Before
    fun setUp() {
        server.start()
        dataSource = RetrofitMatchRemoteDataSource(
            MatchApiClient.createMatchApiService(server.url("/").toString(), enableLogging = false),
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `fetchMatches_validResponse_callsMatchesAndReturnsValidMatches`() = runTest {
        server.enqueue(jsonResponse("""[$MATCH_HEADER, {"id":"","date":"2026-10-24","opponent":"AS Plaine"}]"""))

        val matches = dataSource.fetchMatches()

        assertEquals(listOf("m-1"), matches.map { it.id })
        assertEquals("/matches", server.takeRequest().path)
    }

    @Test
    fun `fetchMatch_withSince_sendsIsoInstantQuery`() = runTest {
        server.enqueue(jsonResponse(MATCH_WITH_EVENTS))

        dataSource.fetchMatch("m-1", Instant.parse("2026-12-14T10:00:00Z"))

        val url = server.takeRequest().requestUrl!!
        assertEquals("/matches/m-1/events", url.encodedPath)
        assertEquals("2026-12-14T10:00:00Z", url.queryParameter("since"))
    }

    @Test
    fun `fetchMatch_withoutSince_omitsQuery`() = runTest {
        server.enqueue(jsonResponse(MATCH_WITH_EVENTS))

        dataSource.fetchMatch("m-1", since = null)

        assertNull(server.takeRequest().requestUrl!!.queryParameter("since"))
    }

    @Test
    fun `fetchMatch_validResponse_returnsMatchWithEvents`() = runTest {
        server.enqueue(jsonResponse(MATCH_WITH_EVENTS))

        val match = dataSource.fetchMatch("m-1", since = null)

        assertEquals(listOf("evt-0412"), match?.evenements?.map { it.id })
    }

    @Test
    fun `fetchMatch_otherMatchReturned_returnsNull`() = runTest {
        server.enqueue(jsonResponse(MATCH_WITH_EVENTS))

        assertNull(dataSource.fetchMatch("m-2", since = null))
    }

    @Test
    fun `fetchMatches_serverError_throwsRemoteServerException`() = runTest {
        server.enqueue(MockResponse().setResponseCode(503))

        val error = runCatching { dataSource.fetchMatches() }.exceptionOrNull()

        assertEquals(503, (error as RemoteServerException).code)
    }

    @Test
    fun `fetchMatch_notFound_throwsRemoteServerException`() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))

        val error = runCatching { dataSource.fetchMatch("m-1", since = null) }.exceptionOrNull()

        assertEquals(404, (error as RemoteServerException).code)
    }

    @Test(expected = SerializationException::class)
    fun `fetchMatches_malformedBody_throwsSerializationException`() = runTest {
        server.enqueue(jsonResponse("{not json"))

        dataSource.fetchMatches()
    }

    @Test(expected = IOException::class)
    fun `fetchMatches_connectionDropped_throwsIOException`() = runTest {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        dataSource.fetchMatches()
    }

    private fun jsonResponse(body: String) =
        MockResponse().setHeader("Content-Type", "application/json").setBody(body)

    private companion object {
        const val MATCH_HEADER = """{"id":"m-1","date":"2026-10-31","opponent":"FC Voisins"}"""
        const val MATCH_WITH_EVENTS = """{
            "id":"m-1","date":"2026-10-31","opponent":"FC Voisins","teamScore":0,"opponentScore":0,
            "events":[{"id":"evt-0412","matchId":"m-1","minute":12,"type":"FOUL","team":"HOME","playerId":"p-12"}]
        }"""
    }
}
