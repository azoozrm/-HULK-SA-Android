package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.data.LocalEpisodeNotification
import sa.hulksa.player.data.LocalNotificationItem
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

class HomeNewRowsPolicyTest {
    @Test
    fun `saved favorites keep only movies and series in their established order`() {
        val items = listOf(
            content(1, ContentType.MOVIE, "Movie 1"),
            content(2, ContentType.SERIES, "Series 2"),
            content(3, ContentType.LIVE, "Channel 3"),
            content(1, ContentType.MOVIE, "Movie 1 duplicate"),
            content(4, ContentType.MOVIE, "Movie 4"),
        )

        assertEquals(
            listOf("Movie 1", "Series 2", "Movie 4"),
            homeSavedFavoriteItems(items).map(ContentItem::name),
        )
        assertTrue(homeSavedFavoriteItems(emptyList()).isEmpty())
        assertEquals(
            listOf("Movie 1", "Series 2"),
            homeSavedFavoriteItems(items, limit = 2).map(ContentItem::name),
        )
    }

    @Test
    fun `new episodes use the latest confirmed event per subscribed series`() {
        val series = listOf(
            content(10, ContentType.SERIES, "Series 10"),
            content(11, ContentType.SERIES, "Series 11"),
            content(12, ContentType.SERIES, "Series 12"),
        )
        val notifications = listOf(
            event(seriesId = 10, season = 2, episode = 8, createdAt = 400L),
            event(seriesId = 10, season = 2, episode = 7, createdAt = 300L),
            event(seriesId = 11, season = 1, episode = 1, createdAt = 250L),
            event(seriesId = 12, season = 1, episode = 1, createdAt = 100L),
        )
        val targets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = setOf(10, 11),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = series,
        )

        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = targets,
            subscribedSeriesIds = setOf(10, 11),
            enabled = true,
        )

        assertEquals(listOf(10, 11), result.map { it.series.id })
        assertEquals(8, result.first().event.episodeNumber)
        assertEquals(2, result.first().event.seasonNumber)
        assertEquals(2, result.size)
    }

    @Test
    fun `notified series outside the compact home catalog still resolves from the complete catalog`() {
        // The compact Home presentation only kept series 10. Series 500 has a genuine new-episode
        // event and exists in the complete profile catalog, so the row must still show it.
        val completeCatalog = listOf(
            content(10, ContentType.SERIES, "Series 10"),
            content(500, ContentType.SERIES, "Series 500"),
        )
        val notifications = listOf(
            event(seriesId = 500, season = 3, episode = 4, createdAt = 900L),
            event(seriesId = 10, season = 1, episode = 2, createdAt = 800L),
        )

        val targets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = setOf(10, 500),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = completeCatalog,
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = targets,
            subscribedSeriesIds = setOf(10, 500),
            enabled = true,
        )

        assertEquals(listOf(500, 10), result.map { it.series.id })
        assertEquals("Series 500", result.first().series.name)
        assertEquals("الموسم 3 • الحلقة 4", homeNewEpisodeLabel(result.first().event))
    }

    @Test
    fun `profile isolation excludes another account or profile event`() {
        val catalog = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(seriesId = 10, accountId = "other-account", profileId = "profile"),
            event(seriesId = 10, accountId = "account", profileId = "other-profile"),
            event(seriesId = 10, accountId = null, profileId = "profile"),
        )

        assertTrue(
            resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(10),
                activeAccountId = "account",
                activeProfileId = "profile",
                seriesCatalog = catalog,
            ).isEmpty(),
        )
        assertTrue(
            resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(10),
                activeAccountId = null,
                activeProfileId = "profile",
                seriesCatalog = catalog,
            ).isEmpty(),
        )
    }

    @Test
    fun `missing series is omitted once the complete catalog is loaded`() {
        val notifications = listOf(event(seriesId = 404, season = 1, episode = 1))

        assertTrue(
            resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(404),
                activeAccountId = "account",
                activeProfileId = "profile",
                seriesCatalog = listOf(content(10, ContentType.SERIES, "Series 10")),
            ).isEmpty(),
        )
        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = emptyMap(),
                subscribedSeriesIds = setOf(404),
                enabled = true,
            ).isEmpty(),
        )
    }

    @Test
    fun `loading state uses the stored notification target until the catalog is available`() {
        val notifications = listOf(
            event(
                seriesId = 77,
                season = 2,
                episode = 5,
                seriesName = "Series 77",
                posterUrl = "https://example.invalid/77.jpg",
            ),
        )

        val loadingTargets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = setOf(77),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = null,
        )
        assertEquals("Series 77", loadingTargets.getValue(77).name)
        assertEquals("https://example.invalid/77.jpg", loadingTargets.getValue(77).posterUrl)

        val cachedTargets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = setOf(77),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = listOf(content(77, ContentType.SERIES, "Series 77 from catalog")),
        )
        assertEquals("Series 77 from catalog", cachedTargets.getValue(77).name)
        assertNull(cachedTargets.getValue(77).posterUrl)
    }

    @Test
    fun `empty stored target name is not presented as a card`() {
        val notifications = listOf(
            event(seriesId = 88, season = 1, episode = 1, seriesName = "   "),
        )

        assertTrue(
            resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(88),
                activeAccountId = "account",
                activeProfileId = "profile",
                seriesCatalog = null,
            ).isEmpty(),
        )
    }

    @Test
    fun `disabled notifications or missing eligibility omit the new-episode row`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(event(seriesId = 10, season = 1, episode = 1))
        val targets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = setOf(10),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = series,
        )

        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = targets,
                subscribedSeriesIds = setOf(10),
                enabled = false,
            ).isEmpty(),
        )
        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = targets,
                subscribedSeriesIds = emptySet(),
                enabled = true,
            ).isEmpty(),
        )
        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = emptyMap(),
                subscribedSeriesIds = setOf(10),
                enabled = true,
            ).isEmpty(),
        )
    }

    @Test
    fun `new episode row is bounded to twenty distinct series`() {
        val catalog = (1..30).map { id -> content(id, ContentType.SERIES, "Series $id") }
        val notifications = (1..30).map { id ->
            event(seriesId = id, season = 1, episode = id, createdAt = 1_000L - id)
        }
        val targets = resolveHomeNewEpisodeSeriesTargets(
            notifications = notifications,
            subscribedSeriesIds = (1..30).toSet(),
            activeAccountId = "account",
            activeProfileId = "profile",
            seriesCatalog = catalog,
        )

        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = targets,
            subscribedSeriesIds = (1..30).toSet(),
            enabled = true,
        )

        assertEquals(HOME_NEW_EPISODES_LIMIT, result.size)
        assertEquals((1..20).toList(), result.map { it.series.id })
    }

    @Test
    fun `new episode label keeps the detected season and episode`() {
        assertEquals(
            "الموسم 2 • الحلقة 8",
            homeNewEpisodeLabel(event(seriesId = 10, season = 2, episode = 8).notification),
        )
        assertEquals(
            "حلقة جديدة",
            homeNewEpisodeLabel(event(seriesId = 10, season = 0, episode = 0).notification),
        )
    }

    private fun content(id: Int, type: ContentType, name: String): ContentItem = ContentItem(
        id = id,
        name = name,
        categoryId = "category",
        type = type,
        posterUrl = null,
        rating = null,
        year = null,
        containerExtension = null,
    )

    private fun event(
        seriesId: Int,
        season: Int = 1,
        episode: Int = 1,
        createdAt: Long = 1L,
        accountId: String? = "account",
        profileId: String = "profile",
        seriesName: String = "Series $seriesId",
        posterUrl: String? = null,
    ): LocalNotificationItem.Episode = LocalNotificationItem.Episode(
        LocalEpisodeNotification(
            id = "episode:$seriesId:$season:$episode:$createdAt",
            accountId = accountId.orEmpty(),
            profileId = profileId,
            seriesId = seriesId,
            episodeStableKey = "season:$season:episode:$episode",
            episodeId = null,
            seasonNumber = season,
            episodeNumber = episode,
            seriesName = seriesName,
            posterUrl = posterUrl,
            categoryId = "category",
            createdAtEpochMs = createdAt,
            read = false,
            popupShown = false,
            batchId = "batch",
        ),
    )
}
