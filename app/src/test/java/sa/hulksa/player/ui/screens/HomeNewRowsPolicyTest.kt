package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.data.LocalEpisodeNotification
import sa.hulksa.player.data.LocalNotificationItem
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry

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
        assertEquals(2, result.first().episodeCount)
        assertEquals(1, result.last().episodeCount)
        assertEquals(2, result.size)
    }

    @Test
    fun `highest season and episode wins inside the same detected batch`() {
        // Same detection timestamp: the footer must be the highest episode, not the first event.
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(seriesId = 10, season = 2, episode = 7, createdAt = 900L),
            event(seriesId = 10, season = 2, episode = 9, createdAt = 900L),
            event(seriesId = 10, season = 2, episode = 8, createdAt = 900L),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(10),
                activeAccountId = "account",
                activeProfileId = "profile",
                seriesCatalog = series,
            ),
            subscribedSeriesIds = setOf(10),
            enabled = true,
        )

        assertEquals(1, result.size)
        assertEquals(9, result.first().event.episodeNumber)
        assertEquals(3, result.first().episodeCount)
        assertEquals("الموسم 2 • الحلقة 9", homeNewEpisodeLabel(result.first().event))
    }

    @Test
    fun `duplicate episode identity never inflates the count`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val sameStableKey = event(seriesId = 10, season = 1, episode = 5, createdAt = 500L)
        val sameNumberDifferentKey = event(
            seriesId = 10,
            season = 1,
            episode = 5,
            createdAt = 400L,
            episodeStableKey = "id:5005",
        )
        val notifications = listOf(sameStableKey, sameStableKey, sameNumberDifferentKey)
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = resolveHomeNewEpisodeSeriesTargets(
                notifications = notifications,
                subscribedSeriesIds = setOf(10),
                activeAccountId = "account",
                activeProfileId = "profile",
                seriesCatalog = series,
            ),
            subscribedSeriesIds = setOf(10),
            enabled = true,
        )

        assertEquals(1, result.size)
        assertEquals(1, result.first().episodeCount)
        assertNull(homeNewEpisodeCountLabel(result.first().episodeCount))
    }

    @Test
    fun `pending count badge is numeric with the full Arabic phrase and absent for one`() {
        assertNull(homeNewEpisodeArtworkBadge(0))
        assertNull(homeNewEpisodeArtworkBadge(1))

        homeNewEpisodeArtworkBadge(2)?.let { badge ->
            assertEquals("2", badge.text)
            assertEquals("حلقتان جديدتان", badge.contentDescription)
        } ?: throw AssertionError("two pending episodes must show a badge")

        homeNewEpisodeArtworkBadge(3)?.let { badge ->
            assertEquals("3", badge.text)
            assertEquals("3 حلقات جديدة", badge.contentDescription)
        } ?: throw AssertionError("three pending episodes must show a badge")

        homeNewEpisodeArtworkBadge(11)?.let { badge ->
            assertEquals("11", badge.text)
            assertEquals("11 حلقة جديدة", badge.contentDescription)
        } ?: throw AssertionError("eleven pending episodes must show a badge")
    }

    @Test
    fun `read notifications leave the row and reduce the exact count`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(seriesId = 10, season = 1, episode = 9, createdAt = 900L),
            event(seriesId = 10, season = 1, episode = 8, createdAt = 800L, read = true),
            event(seriesId = 10, season = 1, episode = 7, createdAt = 700L),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
        )

        assertEquals(1, result.size)
        assertEquals(9, result.first().event.episodeNumber)
        assertEquals(2, result.first().episodeCount)
        assertEquals("حلقتان جديدتان", homeNewEpisodeCountLabel(result.first().episodeCount))

        val allRead = notifications.map { markRead(it) }
        assertTrue(
            homeNewEpisodeItems(
                notifications = allRead,
                seriesById = completeTargets(series, allRead, setOf(10)),
                subscribedSeriesIds = setOf(10),
                enabled = true,
            ).isEmpty(),
        )
    }

    @Test
    fun `completed viewing removes only that episode using the existing completion policy`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(seriesId = 10, season = 1, episode = 9, episodeId = 9009, createdAt = 900L),
            event(seriesId = 10, season = 1, episode = 8, episodeId = 9008, createdAt = 800L),
            event(seriesId = 10, season = 1, episode = 7, episodeId = 9007, createdAt = 700L),
        )
        // Episode 8 watched to the authoritative 92% boundary, episode 7 only partially.
        val history = listOf(
            historyEntry(seriesId = 10, episodeId = 9008, season = 1, episode = 8, ratio = 0.92),
            historyEntry(seriesId = 10, episodeId = 9007, season = 1, episode = 7, ratio = 0.40),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
            history = history,
        )

        assertEquals(1, result.size)
        assertEquals(9, result.first().event.episodeNumber)
        assertEquals(2, result.first().episodeCount)

        // Episode 9 also completes: only the partially watched episode 7 remains eligible.
        val fullyWatched = history + historyEntry(
            seriesId = 10,
            episodeId = 9009,
            season = 1,
            episode = 9,
            ratio = 1.0,
        )
        val afterEpisodeNine = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
            history = fullyWatched,
        )
        assertEquals(1, afterEpisodeNine.size)
        assertEquals(7, afterEpisodeNine.single().event.episodeNumber)
        assertEquals(1, afterEpisodeNine.single().episodeCount)

        // Reading the last remaining notification removes the card; history is untouched.
        val remainingRead = notifications.map { item ->
            if (item.notification.episodeNumber == 7) markRead(item) else item
        }
        assertTrue(
            homeNewEpisodeItems(
                notifications = remainingRead,
                seriesById = completeTargets(series, remainingRead, setOf(10)),
                subscribedSeriesIds = setOf(10),
                enabled = true,
                history = fullyWatched,
            ).isEmpty(),
        )
        assertEquals(3, notifications.size)
    }

    @Test
    fun `opening details or zero progress is not completion and entry without series identity is ignored`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(seriesId = 10, season = 1, episode = 5, episodeId = 5005),
        )
        val zeroProgress = listOf(
            historyEntry(seriesId = 10, episodeId = 5005, season = 1, episode = 5, ratio = 0.0),
            historyEntry(
                seriesId = null,
                episodeId = 5005,
                season = 0,
                episode = 0,
                ratio = 1.0,
            ),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
            history = zeroProgress,
        )

        assertEquals(1, result.size)
        assertEquals(1, result.first().episodeCount)
    }

    @Test
    fun `read duplicate suppresses the logical episode even when another copy is unread`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val readCopy = event(seriesId = 10, season = 1, episode = 5, createdAt = 900L, read = true)
        val unreadCopy = event(
            seriesId = 10,
            season = 1,
            episode = 5,
            createdAt = 800L,
            episodeId = 5005,
            episodeStableKey = "id:5005",
        )
        val notifications = listOf(readCopy, unreadCopy)

        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = completeTargets(series, notifications, setOf(10)),
                subscribedSeriesIds = setOf(10),
                enabled = true,
            ).isEmpty(),
        )
    }

    @Test
    fun `different provider episode ids with the same season and episode count once`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(
            event(
                seriesId = 10,
                season = 1,
                episode = 5,
                createdAt = 900L,
                episodeId = 100,
                episodeStableKey = "id:100",
            ),
            event(
                seriesId = 10,
                season = 1,
                episode = 5,
                createdAt = 800L,
                episodeId = 200,
                episodeStableKey = "id:200",
            ),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
        )

        assertEquals(1, result.size)
        assertEquals(1, result.single().episodeCount)
        assertEquals("الموسم 1 • الحلقة 5", homeNewEpisodeLabel(result.single().event))
    }

    @Test
    fun `completed playback suppresses an unread equivalent event by provider id`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val unreadCompletedCopy = event(
            seriesId = 10,
            season = 1,
            episode = 5,
            createdAt = 900L,
            episodeId = 5005,
            episodeStableKey = "id:5005",
        )
        val unreadEquivalent = event(
            seriesId = 10,
            season = 1,
            episode = 5,
            createdAt = 800L,
            episodeId = 7777,
            episodeStableKey = "id:7777",
        )
        val notifications = listOf(unreadCompletedCopy, unreadEquivalent)
        // Completion is proven by the provider episode id only; the season/episode numbers of the
        // stored playback entry are absent, so the equivalent event alone could not be matched.
        val history = listOf(
            historyEntry(seriesId = 10, episodeId = 5005, season = 0, episode = 0, ratio = 1.0),
        )

        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                seriesById = completeTargets(series, notifications, setOf(10)),
                subscribedSeriesIds = setOf(10),
                enabled = true,
                history = history,
            ).isEmpty(),
        )
    }

    @Test
    fun `same episode number in different seasons and series stays independent`() {
        val series = listOf(
            content(10, ContentType.SERIES, "Series 10"),
            content(11, ContentType.SERIES, "Series 11"),
        )
        val notifications = listOf(
            event(seriesId = 10, season = 2, episode = 5, createdAt = 900L),
            event(seriesId = 10, season = 1, episode = 5, createdAt = 800L),
            event(seriesId = 11, season = 1, episode = 5, createdAt = 700L),
        )
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10, 11)),
            subscribedSeriesIds = setOf(10, 11),
            enabled = true,
        )

        assertEquals(listOf(10, 11), result.map { it.series.id })
        assertEquals(2, result.first().episodeCount)
        assertEquals("الموسم 2 • الحلقة 5", homeNewEpisodeLabel(result.first().event))
        assertEquals(1, result.last().episodeCount)
        assertEquals("الموسم 1 • الحلقة 5", homeNewEpisodeLabel(result.last().event))
    }

    @Test
    fun `episode lifecycle decrements the count then returns after a genuinely new detection`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val detected = listOf(
            event(seriesId = 10, season = 1, episode = 9, episodeId = 9009, createdAt = 900L),
            event(seriesId = 10, season = 1, episode = 8, episodeId = 9008, createdAt = 800L),
            event(seriesId = 10, season = 1, episode = 7, episodeId = 9007, createdAt = 700L),
        )

        fun row(
            notifications: List<LocalNotificationItem.Episode>,
            history: List<HistoryEntry> = emptyList(),
        ): List<HomeNewEpisodeItem> = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(series, notifications, setOf(10)),
            subscribedSeriesIds = setOf(10),
            enabled = true,
            history = history,
        )

        val initial = row(detected)
        assertEquals(3, initial.single().episodeCount)
        assertEquals("3 حلقات جديدة", homeNewEpisodeCountLabel(initial.single().episodeCount))

        // Episode 7 notification becomes read.
        val afterRead = row(detected.map { if (it.notification.episodeNumber == 7) markRead(it) else it })
        assertEquals(2, afterRead.single().episodeCount)
        assertEquals(9, afterRead.single().event.episodeNumber)
        assertEquals("حلقتان جديدتان", homeNewEpisodeCountLabel(afterRead.single().episodeCount))

        // Episode 8 completes.
        val afterCompletion = row(
            detected.map { if (it.notification.episodeNumber == 7) markRead(it) else it },
            history = listOf(
                historyEntry(seriesId = 10, episodeId = 9008, season = 1, episode = 8, ratio = 0.95),
            ),
        )
        assertEquals(1, afterCompletion.single().episodeCount)
        assertEquals(9, afterCompletion.single().event.episodeNumber)
        assertNull(homeNewEpisodeCountLabel(afterCompletion.single().episodeCount))

        // Episode 9 is read: the row disappears.
        assertTrue(
            row(
                detected.map { if (it.notification.episodeNumber != 8) markRead(it) else it },
                history = listOf(
                    historyEntry(
                        seriesId = 10,
                        episodeId = 9008,
                        season = 1,
                        episode = 8,
                        ratio = 0.95,
                    ),
                ),
            ).isEmpty(),
        )

        // A genuinely new episode is detected later: the card returns with a count of one.
        val newDetection = detected.map { if (it.notification.episodeNumber != 8) markRead(it) else it } +
            event(seriesId = 10, season = 1, episode = 10, episodeId = 9010, createdAt = 1_000L)
        val reappeared = row(
            newDetection,
            history = listOf(
                historyEntry(seriesId = 10, episodeId = 9008, season = 1, episode = 8, ratio = 0.95),
            ),
        )
        assertEquals(1, reappeared.size)
        assertEquals(10, reappeared.single().event.episodeNumber)
        assertEquals(1, reappeared.single().episodeCount)
    }

    @Test
    fun `the series cap applies after eligibility and counting`() {
        val catalog = (1..25).map { id -> content(id, ContentType.SERIES, "Series $id") }
        val notifications = (1..25).flatMap { id ->
            listOf(
                event(seriesId = id, season = 1, episode = 2, createdAt = 2_000L - id),
                event(seriesId = id, season = 1, episode = 1, createdAt = 1_000L - id),
            )
        }
        val result = homeNewEpisodeItems(
            notifications = notifications,
            seriesById = completeTargets(catalog, notifications, (1..25).toSet()),
            subscribedSeriesIds = (1..25).toSet(),
            enabled = true,
        )

        assertEquals(HOME_NEW_EPISODES_LIMIT, result.size)
        assertEquals((1..20).toList(), result.map { it.series.id })
        assertTrue(result.all { it.episodeCount == 2 })
        assertEquals("حلقتان جديدتان", homeNewEpisodeCountLabel(2))
    }

    @Test
    fun `approved Arabic multiple episode labels`() {
        assertNull(homeNewEpisodeCountLabel(1))
        assertEquals("حلقتان جديدتان", homeNewEpisodeCountLabel(2))
        assertEquals("3 حلقات جديدة", homeNewEpisodeCountLabel(3))
        assertEquals("10 حلقات جديدة", homeNewEpisodeCountLabel(10))
        assertEquals("11 حلقة جديدة", homeNewEpisodeCountLabel(11))
        assertEquals("25 حلقة جديدة", homeNewEpisodeCountLabel(25))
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

    private fun completeTargets(
        catalog: List<ContentItem>,
        notifications: List<LocalNotificationItem>,
        subscribedSeriesIds: Set<Int>,
    ): Map<Int, ContentItem> = resolveHomeNewEpisodeSeriesTargets(
        notifications = notifications,
        subscribedSeriesIds = subscribedSeriesIds,
        activeAccountId = "account",
        activeProfileId = "profile",
        seriesCatalog = catalog,
    )

    private fun markRead(item: LocalNotificationItem.Episode): LocalNotificationItem.Episode =
        LocalNotificationItem.Episode(item.notification.copy(read = true))

    private fun historyEntry(
        seriesId: Int?,
        episodeId: Int,
        season: Int,
        episode: Int,
        ratio: Double,
    ): HistoryEntry {
        val durationMs = 1_800_000L
        return HistoryEntry(
            key = "SERIES:$episodeId",
            title = "Series $seriesId",
            posterUrl = null,
            streamKind = "series",
            streamId = episodeId,
            extension = "mp4",
            isLive = false,
            positionMs = (durationMs * ratio).toLong(),
            durationMs = durationMs,
            updatedAtEpochMs = 1L,
            season = season.takeIf { it > 0 },
            episodeNumber = episode.takeIf { it > 0 },
            parentContentId = seriesId,
        )
    }

    private fun event(
        seriesId: Int,
        season: Int = 1,
        episode: Int = 1,
        createdAt: Long = 1L,
        accountId: String? = "account",
        profileId: String = "profile",
        seriesName: String = "Series $seriesId",
        posterUrl: String? = null,
        episodeId: Int? = null,
        read: Boolean = false,
        episodeStableKey: String = "season:$season:episode:$episode",
    ): LocalNotificationItem.Episode = LocalNotificationItem.Episode(
        LocalEpisodeNotification(
            id = "episode:$seriesId:$season:$episode:$createdAt",
            accountId = accountId.orEmpty(),
            profileId = profileId,
            seriesId = seriesId,
            episodeStableKey = episodeStableKey,
            episodeId = episodeId,
            seasonNumber = season,
            episodeNumber = episode,
            seriesName = seriesName,
            posterUrl = posterUrl,
            categoryId = "category",
            createdAtEpochMs = createdAt,
            read = read,
            popupShown = false,
            batchId = "batch",
        ),
    )
}
