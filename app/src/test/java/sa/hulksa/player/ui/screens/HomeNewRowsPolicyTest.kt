package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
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
            event(seriesId = 99, season = 1, episode = 1, createdAt = 50L),
        )

        val result = homeNewEpisodeItems(
            notifications = notifications,
            series = series,
            subscribedSeriesIds = setOf(10, 11),
            enabled = true,
        )

        assertEquals(listOf(10, 11), result.map { it.series.id })
        assertEquals(8, result.first().event.episodeNumber)
        assertEquals(2, result.first().event.seasonNumber)
        assertEquals(2, result.size)
    }

    @Test
    fun `disabled notifications or missing eligibility omit the new-episode row`() {
        val series = listOf(content(10, ContentType.SERIES, "Series 10"))
        val notifications = listOf(event(seriesId = 10, season = 1, episode = 1))

        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                series = series,
                subscribedSeriesIds = setOf(10),
                enabled = false,
            ).isEmpty(),
        )
        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                series = series,
                subscribedSeriesIds = emptySet(),
                enabled = true,
            ).isEmpty(),
        )
        assertTrue(
            homeNewEpisodeItems(
                notifications = notifications,
                series = emptyList(),
                subscribedSeriesIds = setOf(10),
                enabled = true,
            ).isEmpty(),
        )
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
        season: Int,
        episode: Int,
        createdAt: Long = 1L,
    ): LocalNotificationItem.Episode = LocalNotificationItem.Episode(
        LocalEpisodeNotification(
            id = "episode:$seriesId:$season:$episode:$createdAt",
            accountId = "account",
            profileId = "profile",
            seriesId = seriesId,
            episodeStableKey = "season:$season:episode:$episode",
            episodeId = null,
            seasonNumber = season,
            episodeNumber = episode,
            seriesName = "Series $seriesId",
            posterUrl = null,
            categoryId = "category",
            createdAtEpochMs = createdAt,
            read = false,
            popupShown = false,
            batchId = "batch",
        ),
    )
}
