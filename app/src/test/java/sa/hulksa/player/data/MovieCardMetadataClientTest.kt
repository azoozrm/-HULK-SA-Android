package sa.hulksa.player.data

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import sa.hulksa.player.model.AccountInfo
import sa.hulksa.player.model.AuthenticatedSession
import sa.hulksa.player.model.Credentials
import sa.hulksa.player.model.PortalConfig

/**
 * The bounded card-metadata request already returns presentation artwork from the same
 * get_vod_info payload used for the quality/duration footer. These tests prove the provider
 * candidate is carried through the production client and normalized exactly like Details.
 */
class MovieCardMetadataClientTest {
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        runCatching { server.shutdown() }
    }

    @Test
    fun `movie presentation artwork rides the bounded get vod info request`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"info":{"plot":"حبكة","genre":"دراما","backdrop_path":"images/back.jpg"},"movie_data":{"duration_secs":5400}}""",
                ),
        )

        val result = MovieCardMetadataClient().fetch(session(), movieId = 42)

        assertTrue(result.succeeded)
        assertEquals("حبكة", result.plot)
        assertEquals("دراما", result.genre)
        assertEquals(5_400_000L, result.durationMs)
        assertEquals(server.url("/images/back.jpg").toString(), result.artworkUrl)

        val request = server.takeRequest()
        assertTrue(request.path.orEmpty().contains("action=get_vod_info"))
        assertTrue(request.path.orEmpty().contains("vod_id=42"))
    }

    @Test
    fun `movie image is used when backdrop path is absent`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"info":{},"movie_data":{"movie_image":"https://cdn.test/p.jpg"}}"""),
        )

        val result = MovieCardMetadataClient().fetch(session(), movieId = 7)

        assertTrue(result.succeeded)
        assertEquals("https://cdn.test/p.jpg", result.artworkUrl)
    }

    @Test
    fun `first backdrop candidate is normalized and later candidates are ignored`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """{"info":{"backdrop_path":["images/first.jpg","images/second.jpg"]}}""",
                ),
        )

        val result = MovieCardMetadataClient().fetch(session(), movieId = 8)

        assertTrue(result.succeeded)
        assertEquals(server.url("/images/first.jpg").toString(), result.artworkUrl)
    }

    @Test
    fun `invalid provider payload never invents artwork`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""{"info":{"plot":" ","backdrop_path":"null","movie_image":""}}"""),
        )

        val result = MovieCardMetadataClient().fetch(session(), movieId = 9)

        assertTrue(result.succeeded)
        assertNull(result.plot)
        assertNull(result.artworkUrl)
    }

    @Test
    fun `failed request keeps the honest no artwork result`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500).setBody("error"))

        val result = MovieCardMetadataClient().fetch(session(), movieId = 10)

        assertFalse(result.succeeded)
        assertNull(result.artworkUrl)
    }

    @Test
    fun `explicit minute duration text is not misread as seconds`() = runBlocking {
        val cases = listOf(
            "60 mins" to 3_600_000L,
            "120 mins" to 7_200_000L,
            "2 mins" to 120_000L,
            "1h 54m" to 6_840_000L,
            "90 sec" to 90_000L,
        )
        for ((raw, expectedMs) in cases) {
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """{"info":{"duration":"$raw"},"movie_data":{}}""",
                ),
            )
            val result = MovieCardMetadataClient().fetch(session(), movieId = 42)
            assertTrue("$raw succeeded", result.succeeded)
            assertEquals("duration '$raw' in source units", expectedMs, result.durationMs)
            server.takeRequest()
        }
    }

    @Test
    fun `runtime and bare duration numeric values are provider minutes`() = runBlocking {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"info":{"runtime":"95"},"movie_data":{}}""",
            ),
        )
        val runtime = MovieCardMetadataClient().fetch(session(), movieId = 42)
        assertEquals(5_700_000L, runtime.durationMs)
        server.takeRequest()

        // Owner-observed feature film payload: bare `duration` is a minute count, so `133`
        // must render 2h 13m rather than the previous 2m seconds assumption.
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"info":{"duration":"133"},"movie_data":{}}""",
            ),
        )
        val bareMovieDuration = MovieCardMetadataClient().fetch(session(), movieId = 43)
        assertEquals(7_980_000L, bareMovieDuration.durationMs)
        server.takeRequest()
        Unit
    }

    @Test
    fun `explicit seconds, formatted and missing durations preserve truthful runtimes`() = runBlocking {
        val cases = listOf(
            // explicit seconds fields keep seconds semantics, including legitimate short content
            """{"info":{},"movie_data":{"duration_secs":120}}""" to 120_000L,
            """{"info":{"duration_seconds":"90"},"movie_data":{}}""" to 90_000L,
            """{"info":{"duration_sec":"45"},"movie_data":{}}""" to 45_000L,
            // formatted colon and explicit unit text remain unit-correct
            """{"info":{"duration":"00:02:00"},"movie_data":{}}""" to 120_000L,
            """{"info":{"duration":"01:54:00"},"movie_data":{}}""" to 6_840_000L,
            """{"info":{"duration":"2h 13m"},"movie_data":{}}""" to 7_980_000L,
            """{"info":{"duration":"2h 0m"},"movie_data":{}}""" to 7_200_000L,
            """{"info":{"duration":"120 mins"},"movie_data":{}}""" to 7_200_000L,
            """{"info":{"duration":"1h 54m"},"movie_data":{}}""" to 6_840_000L,
            """{"info":{"duration":"90 sec"},"movie_data":{}}""" to 90_000L,
            // bare minutes for long movies
            """{"info":{"duration":"215"},"movie_data":{}}""" to 12_900_000L,
            // missing / malformed / non-positive durations stay absent
            """{"info":{},"movie_data":{}}""" to null,
            """{"info":{"duration":""},"movie_data":{}}""" to null,
            """{"info":{"duration":"unknown"},"movie_data":{}}""" to null,
            """{"info":{"duration":"0"},"movie_data":{}}""" to null,
        )
        for ((json, expectedMs) in cases) {
            server.enqueue(MockResponse().setResponseCode(200).setBody(json))
            val result = MovieCardMetadataClient().fetch(session(), movieId = 42)
            assertTrue("$json succeeded", result.succeeded)
            assertEquals("$json duration", expectedMs, result.durationMs)
            server.takeRequest()
        }
    }

    @Test
    fun `shared duration parser and display formatter handle minutes seconds and long movies`() {
        assertEquals(7_980_000L, parseVodDurationTextMs("133", BareDurationUnit.MINUTES))
        assertEquals(120_000L, parseVodDurationTextMs("120", BareDurationUnit.SECONDS))
        assertEquals(120_000L, parseVodDurationTextMs("2 mins", BareDurationUnit.MINUTES))
        assertEquals(90_000L, parseVodDurationTextMs("90 sec", BareDurationUnit.MINUTES))
        assertEquals(6_840_000L, parseVodDurationTextMs("01:54:00", BareDurationUnit.MINUTES))
        assertEquals(12_600_000L, parseVodDurationTextMs("03:30:00", BareDurationUnit.MINUTES))
        assertNull(parseVodDurationTextMs("45", BareDurationUnit.NONE))
        assertNull(parseVodDurationTextMs(null, BareDurationUnit.MINUTES))
        assertNull(parseVodDurationTextMs(" ", BareDurationUnit.MINUTES))
        assertEquals("2m", formatVodDurationMinutes(120_000L))
        assertEquals("45m", formatVodDurationMinutes(2_700_000L))
        assertEquals("2h 13m", formatVodDurationMinutes(7_980_000L))
        assertEquals("3h 30m", formatVodDurationMinutes(12_600_000L))
        assertEquals("2h", formatVodDurationMinutes(7_200_000L))
        assertNull(formatVodDurationMinutes(0L))
        assertNull(formatVodDurationMinutes(null))
    }

    private fun session(): AuthenticatedSession = AuthenticatedSession(
        portal = PortalConfig(server.url("/").toString(), PortalConfig.Source.ACCESS_CODE),
        credentials = Credentials("CODE", "user", "pass"),
        account = AccountInfo("user", "Active", null, 1, 1, false),
    )
}
