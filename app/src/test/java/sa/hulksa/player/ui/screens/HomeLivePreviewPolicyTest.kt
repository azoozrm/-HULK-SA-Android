package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

class HomeLivePreviewPolicyTest {
    private fun item(id: Int, name: String, type: ContentType = ContentType.LIVE): ContentItem =
        ContentItem(
            id = id,
            name = name,
            categoryId = "sports",
            type = type,
            posterUrl = null,
            rating = null,
            year = null,
            containerExtension = "m3u8",
        )

    @Test
    fun `television always previews and metered phones never do`() {
        assertTrue(homeLivePreviewAllowed(isTv = true, metered = true))
        assertFalse(homeLivePreviewAllowed(isTv = false, metered = true))
        assertTrue(homeLivePreviewAllowed(isTv = false, metered = false))
    }

    @Test
    fun `wall keeps live channels only and collapses duplicate ids`() {
        val channels = homeLivePreviewChannels(
            listOf(
                item(1, "beIN 1"),
                item(2, "فيلم", ContentType.MOVIE),
                item(1, "beIN 1 نسخة"),
                item(3, " "),
                item(4, "SSC 1"),
            ),
        )
        assertEquals(listOf(1, 4), channels.map { it.id })
    }

    @Test
    fun `wall is bounded so one focus never builds an unbounded row`() {
        val channels = (1..40).map { item(it, "قناة $it") }
        assertEquals(12, homeLivePreviewChannels(channels).size)
        assertEquals(3, homeLivePreviewChannels(channels, limit = 3).size)
    }
}
