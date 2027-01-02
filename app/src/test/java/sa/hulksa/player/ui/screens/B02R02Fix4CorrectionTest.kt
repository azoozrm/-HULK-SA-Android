package sa.hulksa.player.ui.screens

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayTitle

/**
 * B02 R02-FIX4 bounded correction policies: contextual display cleanup, TV Live preview artwork
 * selection, TV Favorites empty copy and the attached-row focus handoff owner.
 */
class B02R02Fix4CorrectionTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")

    private fun channel(
        id: Int = 1,
        poster: String? = null,
        backdrop: String? = null,
    ) = ContentItem(
        id = id,
        name = "⚽ BEIN SPORTS 8K |AR",
        categoryId = "sports",
        type = ContentType.LIVE,
        posterUrl = poster,
        rating = null,
        year = null,
        containerExtension = "m3u8",
        backdropUrl = backdrop,
    )

    @Test
    fun tvLivePreviewUsesBackdropThenContainedPosterThenFallbackInputs() {
        assertEquals(
            listOf("https://example.test/wide.jpg", "https://example.test/logo.png"),
            liveTvPreviewArtworkCandidates(
                channel(poster = "https://example.test/logo.png", backdrop = "https://example.test/wide.jpg"),
            ),
        )
        assertEquals(
            listOf("https://example.test/wide.jpg"),
            liveTvPreviewArtworkCandidates(channel(poster = null, backdrop = "https://example.test/wide.jpg")),
        )
        assertEquals(
            listOf("https://example.test/logo.png"),
            liveTvPreviewArtworkCandidates(channel(poster = "https://example.test/logo.png", backdrop = null)),
        )
        assertEquals(
            listOf("https://example.test/same.png"),
            liveTvPreviewArtworkCandidates(
                channel(poster = " https://example.test/same.png ", backdrop = "https://example.test/same.png"),
            ),
        )
        assertTrue(liveTvPreviewArtworkCandidates(channel(poster = "  ", backdrop = "")).isEmpty())
        assertTrue(liveTvPreviewArtworkCandidates(channel(poster = null, backdrop = null)).isEmpty())
    }

    @Test
    fun tvFavoritesEmptyCopyIsAccurateAndTouchCopyRemainsUnchanged() {
        val catalog = Catalog(emptyList(), listOf(channel()))
        val tv = liveEmptyNotice(catalog, FAVORITES_CATEGORY_ID, "", isTv = true)
        assertEquals("لا توجد قنوات في المفضلة", tv.title)
        assertEquals("اضغط مطولا على OK لحفظ القناة في المفضلة", tv.supportingText)
        val touch = liveEmptyNotice(catalog, FAVORITES_CATEGORY_ID, "", isTv = false)
        assertEquals("لا توجد قنوات في المفضلة", touch.title)
        assertEquals("اضغط على القلب في اي قناة لحفظها هنا", touch.supportingText)
        val defaultSignature = liveEmptyNotice(catalog, FAVORITES_CATEGORY_ID, "")
        assertEquals(touch, defaultSignature)
    }

    @Test
    fun previewSelectionAndEmptyCopyWiringStayScopedToTvLive() {
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val previewStart = shell.indexOf("@Composable\nprivate fun LiveTvPreviewPane(")
        val logoStart = shell.indexOf("@Composable\nprivate fun LiveTvChannelLogo(", previewStart)
        assertTrue(previewStart > 0 && logoStart > previewStart)
        val preview = shell.substring(previewStart, logoStart)
        assertTrue(shell.contains("internal fun liveTvPreviewArtworkCandidates("))
        assertTrue(preview.contains("liveTvPreviewArtworkCandidates(item)"))
        assertTrue(preview.contains("key(item.id, activeArtworkUrl)"))
        assertTrue(preview.contains("ContentScale.Fit"))
        assertTrue(preview.contains("v6-live-tv-preview-image"))
        assertTrue(preview.contains("v6-live-tv-artwork-fallback"))
        assertTrue(preview.contains("failedArtworkUrls"))
        assertFalse(preview.contains("focusRequester("))
        assertFalse(preview.contains(".focusable("))
        assertFalse(preview.contains("combinedClickable("))
        val logoEnd = shell.indexOf("@Composable\nprivate fun LiveTvWaveIndicator(", logoStart)
        val logo = shell.substring(logoStart, logoEnd)
        assertTrue("row logo still uses item.posterUrl", logo.contains("val url = item.posterUrl"))
        assertFalse("row logo does not take the large preview backdrop", logo.contains("backdropUrl"))
        assertTrue(
            "TV empty preview omits the shared instruction",
            shell.contains("supportingText = if (isTv) null else liveEmptyCopy?.supportingText"),
        )
        assertTrue(shell.contains("liveEmptyNotice(catalog, state.selectedCategoryId, state.searchQuery, isTv)"))
        // Focus handoff waits on the exact laid-out row before requesting list focus.
        assertTrue(shell.contains("private suspend fun awaitLiveTvChannelRowLayout("))
        assertTrue(shell.contains("awaitLiveTvChannelRowLayout(listState, exact, targetIndex)"))
        assertTrue(shell.contains("awaitLiveTvChannelRowLayout(listState, exact, decision.index)"))
    }

    @Test
    fun displayRequiredExamplesKeepResultAcrossTitleAndChannelEntryPoints() {
        assertEquals("Let It Be", v6DisplayTitle("Let It Be |AR"))
        assertEquals("All In", v6DisplayChannelName("All In |AR"))
        assertEquals(
            "ALL IN: THE FIGHT FOR DEMOCRACY",
            v6DisplayTitle("ALL IN: THE FIGHT FOR DEMOCRACY"),
        )
        assertEquals("HD/4K SPORTS", v6DisplayTitle("HD/4K SPORTS |AR"))
        assertEquals("BEIN SPORTS 8K ⚽", v6DisplayChannelName("BEIN SPORTS 8K |AR ⚽"))
        assertEquals("HD amz TNT SPORTS 3 4K", v6DisplayTitle("HD amz UK: TNT SPORTS 3 AR: 4K"))
        assertNull(liveTvPreviewArtworkCandidates(channel(poster = null, backdrop = null)).firstOrNull())
    }
}
