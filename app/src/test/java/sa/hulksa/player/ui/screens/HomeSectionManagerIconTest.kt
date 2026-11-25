package sa.hulksa.player.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import org.junit.Assert.assertEquals
import org.junit.Test

/** The Home manager icon mapping is keyed by the stable registry key, never by row index/label. */
class HomeSectionManagerIconTest {
    @Test
    fun `all twelve registered home sections map to the approved rounded icons`() {
        val expected = mapOf(
            "continue" to Icons.Rounded.PlayArrow,
            "favorite-live" to Icons.Rounded.LiveTv,
            "favorite-vod" to Icons.Rounded.Favorite,
            "new-episodes" to Icons.Rounded.Tv,
            "recent-movies" to Icons.Rounded.Movie,
            "recent-series" to Icons.Rounded.Tv,
            "because-watched" to Icons.Rounded.Schedule,
            "recommended" to Icons.Rounded.VideoLibrary,
            "popular-live" to Icons.Rounded.LiveTv,
            "top-movies" to Icons.Rounded.Star,
            "top-series" to Icons.Rounded.Star,
            "downloads" to Icons.Rounded.Download,
        )

        assertEquals(HOME_DEFAULT_SECTION_ORDER.toSet(), expected.keys)
        expected.forEach { (key, icon) ->
            assertEquals("icon for $key", icon, homeSectionIcon(key))
        }
    }

    @Test
    fun `an unknown key falls back to the management glyph`() {
        assertEquals(Icons.Rounded.Tune, homeSectionIcon("not-a-home-section"))
    }
}
