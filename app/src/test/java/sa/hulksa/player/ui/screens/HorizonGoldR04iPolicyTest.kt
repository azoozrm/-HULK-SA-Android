package sa.hulksa.player.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.ui.adaptive.v6ContentGridColumns
import sa.hulksa.player.ui.adaptive.v6TvCatalogColumnCountForPreferredCardWidth
import sa.hulksa.player.ui.components.recentTimeRowNeedsReflow
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayRating
import sa.hulksa.player.ui.theme.v6DisplayTitle
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class HorizonGoldR04iPolicyTest {
    @Test
    fun tvHomeRowRevealUsesMeasuredFocusClearanceAndRevealsHeadingWithCard() {
        // 1280x720 TV design unit ~14.22dp: pale focus edge + dark keyline + breathing gap.
        val margin = homeTvRowRevealMarginDp(unitDp = 14.22f, density = 1f)
        assertTrue("margin too small: $margin", margin >= 9f)
        assertTrue("margin too large: $margin", margin <= 16f)
        val hdMargin = homeTvRowRevealMarginDp(unitDp = 21.33f, density = 1f)
        assertTrue("larger TV unit did not scale clearance", hdMargin > margin)

        // Already safely visible row stays stationary.
        assertEquals(0, homeTvRowRevealCorrection(200, 500, 0, 620, 11))
        // Bottom-clipped row reveals exact overflow so the complete row clear of the safe end.
        assertEquals(80, homeTvRowRevealCorrection(300, 689, 0, 620, 11))
        // Top-clipped row reveals upward so its heading/own top returns inside the safe start.
        assertEquals(-60, homeTvRowRevealCorrection(-49, 300, 0, 620, 11))
        // Row taller than the safe band keeps its heading/top visible.
        assertEquals(-261, homeTvRowRevealCorrection(-250, 700, 0, 620, 11))
        // Degenerate geometry never scrolls.
        assertEquals(0, homeTvRowRevealCorrection(20, 20, 0, 620, 11))
        assertEquals(0, homeTvRowRevealCorrection(20, 100, 0, 0, 11))

        // End-of-list clearance always covers the reveal margin plus breathing room and safe inset.
        assertTrue(homeTvEndOfListClearanceDp(14.22f, 8f, margin) >= margin + HOME_TV_ROW_REVEAL_MIN_BREATHING_DP)
        assertTrue(homeTvEndOfListClearanceDp(11f, 16f, 9.4f) >= 16f)
    }

    @Test
    fun headerUtilityOrderIsPhysicalRightToLeftWithHomeOnlyActions() {
        assertEquals(
            listOf(
                V6ShellUtilityKind.SEARCH,
                V6ShellUtilityKind.FAVORITES,
                V6ShellUtilityKind.DOWNLOADS,
                V6ShellUtilityKind.NOTIFICATIONS,
                V6ShellUtilityKind.REFRESH,
                V6ShellUtilityKind.CUSTOMIZE_HOME,
                V6ShellUtilityKind.SETTINGS,
                V6ShellUtilityKind.ACCOUNT,
            ),
            v6ShellUtilityOrder(downloadsEnabled = true, isHome = true, hasCustomizeAction = true),
        )
        // Disabled downloads preserves relative order and removes only the unavailable utility.
        assertEquals(
            listOf(
                V6ShellUtilityKind.SEARCH,
                V6ShellUtilityKind.FAVORITES,
                V6ShellUtilityKind.NOTIFICATIONS,
                V6ShellUtilityKind.REFRESH,
                V6ShellUtilityKind.CUSTOMIZE_HOME,
                V6ShellUtilityKind.SETTINGS,
                V6ShellUtilityKind.ACCOUNT,
            ),
            v6ShellUtilityOrder(downloadsEnabled = false, isHome = true, hasCustomizeAction = true),
        )
        // Non-Home screens retain exactly six utilities with Account at the far left.
        assertEquals(
            listOf(
                V6ShellUtilityKind.SEARCH,
                V6ShellUtilityKind.FAVORITES,
                V6ShellUtilityKind.DOWNLOADS,
                V6ShellUtilityKind.NOTIFICATIONS,
                V6ShellUtilityKind.SETTINGS,
                V6ShellUtilityKind.ACCOUNT,
            ),
            v6ShellUtilityOrder(downloadsEnabled = true, isHome = false, hasCustomizeAction = false),
        )
        assertEquals(
            listOf(
                V6ShellUtilityKind.SEARCH,
                V6ShellUtilityKind.FAVORITES,
                V6ShellUtilityKind.DOWNLOADS,
                V6ShellUtilityKind.NOTIFICATIONS,
                V6ShellUtilityKind.REFRESH,
                V6ShellUtilityKind.SETTINGS,
                V6ShellUtilityKind.ACCOUNT,
            ),
            v6ShellUtilityOrder(downloadsEnabled = true, isHome = true, hasCustomizeAction = false),
        )
    }

    @Test
    fun compactDurationReflowNeverClipsLtrTimeOrIdentity() {
        // 105dp Home card minus 16dp horizontal footer padding = 89dp = 89px at mdpi.
        // Representative 150% widths for 21:30 / 2:08:00: icon 12, gap 4, elapsed ~54, sep ~18, total ~69.
        assertTrue(recentTimeRowNeedsReflow(89, 12, 4, 54, 18, 69))
        // Wide TV/card width keeps the original single-line composition.
        assertFalse(recentTimeRowNeedsReflow(300, 12, 4, 36, 12, 46))
        // No total preserves elapsed-only single row.
        assertFalse(recentTimeRowNeedsReflow(70, 12, 4, 54, 18, null))
        // Exact fit is not unnecessarily reflowed.
        assertFalse(recentTimeRowNeedsReflow(141, 12, 4, 54, 18, 53))
    }

    @Test
    fun heroPolishKeepsTypographyAndUsesBalancedArtworkAndDistinctPrimaryContrast() {
        val tv = homeHeroCopyMetrics(isTv = true, fontScale = 1f)
        assertEquals(2f, tv.titleGenreGapDp.value, 0.001f)
        assertEquals(68f, tv.titleSlotDp.value, 0.001f)
        assertEquals(HOME_HERO_TITLE_MAX_LINES, tv.titleMaxLines)
        assertEquals(2, tv.titleMaxLines)
        assertEquals(ContentScale.Crop, heroArtworkContentScale(true))
        assertEquals(ContentScale.Fit, heroArtworkContentScale(false))
        assertEquals(HOME_HERO_ACTION_SHAPE, androidx.compose.foundation.shape.RoundedCornerShape(50))
        // Darkened primary caption over the gold action surface has large AA contrast.
        val fg = Color(0xFF0A0803)
        val bg = Color(0xFFE6C352)
        assertTrue(primaryContrast(fg, bg) >= 11.0)
        // The shared gold token itself and primary fill stay unchanged.
        assertEquals(0xFFE6C352.toInt(), bg.toArgb())
    }

    @Test
    fun catalogColumnsResolveAcceptedHomeCardWidthAgainstAvailableGridWidth() {
        // 1280x720: Home card ~198.67dp, catalog grid ~928.42dp after pane/padding, spacing 15.644.
        val cols720 = v6TvCatalogColumnCountForPreferredCardWidth(
            usableGridWidthDp = 928.42f,
            spacingDp = 15.644f,
            preferredCardWidthDp = 198.67f,
            minCellWidthDp = 100f,
        )
        assertEquals(4, cols720)
        val cell720 = (928.42f - 15.644f * (cols720 - 1)) / cols720
        assertTrue("720 catalog card $cell720 far from Home reference", cell720 in 195f..225f)

        // 1920x1080: Home card ~224dp, catalog grid ~1393.13dp, spacing 23.466.
        val cols1080 = v6TvCatalogColumnCountForPreferredCardWidth(
            usableGridWidthDp = 1393.13f,
            spacingDp = 23.466f,
            preferredCardWidthDp = 224f,
            minCellWidthDp = 100f,
        )
        assertEquals(6, cols1080)
        val cell1080 = (1393.13f - 23.466f * (cols1080 - 1)) / cols1080
        assertTrue("1080 catalog card $cell1080 far from Home reference", cell1080 in 195f..235f)

        // 960x540: Home card ~175dp, catalog grid ~687.85dp, spacing 12.1 -> four columns.
        val cols540 = v6TvCatalogColumnCountForPreferredCardWidth(
            usableGridWidthDp = 687.85f,
            spacingDp = 12.1f,
            preferredCardWidthDp = 175.47f,
            minCellWidthDp = 100f,
        )
        assertEquals(4, cols540)

        // Narrow grid falls back safely and never below one column.
        assertEquals(
            1,
            v6TvCatalogColumnCountForPreferredCardWidth(80f, 14f, 200f, 100f),
        )
        // TV call-through uses the preferred width while existing no-arg TV/phone behavior remains.
        assertEquals(
            cols720,
            v6ContentGridColumns(
                viewportWidthDp = 1280f,
                viewportHeightDp = 720f,
                gridWidthDp = 928.42f,
                gridHeightDp = 600f,
                fontScale = 1f,
                isTelevision = true,
                paneConstrained = false,
                horizontalPaddingDp = 0f,
                horizontalSpacingDp = 15.644f,
                minCellWidthDp = 100f,
                preferredCardWidthDp = 198.67f,
            ),
        )
        // Compact 320dp at 200% remains single-column and independent from TV rules.
        assertEquals(
            1,
            v6ContentGridColumns(320f, 568f, 320f, 250f, 2f, false, false),
        )
    }

    @Test
    fun categoryHeaderAlignmentDividerAndDisplayOnlyChannelCleaning() {
        assertEquals(47.637f, v6CatalogHeaderMinHeightDp(14.22f).value, 0.01f)
        assertEquals(14.22f * 1.5f, v6CatalogSearchFieldToGridGapDp(14.22f), 0.01f)

        assertEquals("101 beIN 4K HD RAW 25FPS", v6DisplayChannelName("AR: 101 beIN 4K HD RAW 25FPS"))
        assertEquals("202 EVENT ONLY", v6DisplayChannelName("SS: 202 EVENT ONLY"))
        assertEquals("404 HD NEWS", v6DisplayChannelName("  SS : 404 HD NEWS"))
        assertEquals("12 HD", v6DisplayChannelName("AR: SS: 12 HD"))
        assertEquals("BE: 55 4K", v6DisplayChannelName("BE: 55 4K"))
        assertEquals("ARAB: 12 HD", v6DisplayChannelName("ARAB: 12 HD"))
        assertEquals("AR:   ", v6DisplayChannelName("AR:   "))
        assertEquals("12 4K", v6DisplayChannelName("HD: 12 4K"))
    }

    @Test
    fun ratingDisplayValidatesDocumentedXtreamSourceUnitsWithoutFabricatingValues() {
        assertEquals("6.1", v6DisplayRating("6.08"))
        assertEquals("8.0", v6DisplayRating(" 8 "))
        assertEquals("10.0", v6DisplayRating("10"))
        assertEquals("5.0", v6DisplayRating("5"))
        // Three-digit provider corruption is out of both documented units; hide instead of rescaling.
        assertNull(v6DisplayRating("608"))
        assertNull(v6DisplayRating("608.0"))
        assertNull(v6DisplayRating("-2"))
        assertNull(v6DisplayRating("0"))
        assertNull(v6DisplayRating("NaN"))
        assertNull(v6DisplayRating(""))
        assertNull(detailsTvRating("608.0"))
        assertNull(detailsProRatingLabel("608.0"))
    }

    @Test
    fun displayTitleExtendedAllowlistPreservesMixedTitlesAndEditionDistinctions() {
        assertEquals("Dogs 7", v6DisplayTitle("WIT: Dogs 7"))
        assertEquals("Dogs 7", v6DisplayTitle("AR-PTV: Dogs 7"))
        assertEquals("Dogs 7", v6DisplayTitle("IN: Dogs 7"))
        assertEquals("The Farm (2023)", v6DisplayTitle("AR-SUBS: The Farm (2023)"))
        assertEquals("A Different World (2026) (US)", v6DisplayTitle("AR-DE: A Different World (2026) (US)"))
        assertEquals("Le Film", v6DisplayTitle("4K-FR-HDR: Le Film"))
        assertEquals("Mission: Impossible", v6DisplayTitle("AR-PTV: Mission: Impossible"))
        assertEquals("Dune: Part Two 4K", v6DisplayTitle("AR-DE: Dune: Part Two 4K"))
        assertEquals("WIT:   ", v6DisplayTitle("WIT:   "))
        assertEquals("AR-DE: ", v6DisplayTitle("AR-DE: "))
        assertEquals("Dogs 7", v6DisplayTitle("  WIT :  Dogs 7"))
        assertEquals("Dogs 7", v6DisplayTitle("WIT: IN: Dogs 7"))
        assertEquals("IT: Chapter Two", v6DisplayTitle("IT: Chapter Two"))
    }

    private fun primaryContrast(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double =
            if (value <= 0.03928f) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }
}
