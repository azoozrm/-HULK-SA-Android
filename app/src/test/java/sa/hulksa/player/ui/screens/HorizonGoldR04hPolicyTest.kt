package sa.hulksa.player.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.R
import sa.hulksa.player.ui.adaptive.v6DesignUnitDp

class HorizonGoldR04hPolicyTest {
    @Test
    fun notificationBadgeUsesApprovedPaletteAndReservedSeparatorWithoutClippingDigits() {
        assertEquals(0xFFDC2626.toInt(), V6_HEADER_BADGE_BACKGROUND.toArgb())
        assertEquals(0xFFFFFFFF.toInt(), V6_HEADER_BADGE_TEXT.toArgb())
        assertEquals(1.5f, V6_HEADER_BADGE_SEPARATOR_DP, 0f)
        assertNull(v6HeaderBadgeMetrics(0, 15f, 1f, 48f))

        val expectedLabels = mapOf(
            1 to "1",
            2 to "2",
            9 to "9",
            10 to "10",
            99 to "99",
            100 to "100",
            999 to "999",
            1000 to "999+",
        )
        val units = listOf(14.22f, 15.32f, 21.33f)
        val scales = listOf(1f, 1.25f, 1.5f, 2f)
        for (unit in units) {
            val container = maxOf(unit * 2.95f, 48f)
            for (scale in scales) {
                for ((count, label) in expectedLabels) {
                    val badge = v6HeaderBadgeMetrics(count, unit, scale, container)
                    assertNotNull("missing badge for count=$count unit=$unit scale=$scale", badge)
                    badge!!
                    assertEquals(label, badge.label)
                    assertEquals(1.5f, badge.separatorDp, 0f)
                    assertTrue("width exceeds container: $badge/$container", badge.widthDp <= container + 0.001f)
                    assertTrue("height exceeds container: $badge/$container", badge.heightDp <= container + 0.001f)
                    val innerWidth = badge.widthDp - badge.separatorDp * 2f
                    val innerHeight = badge.heightDp - badge.separatorDp * 2f
                    val renderedTextHeight = badge.fontSizeSp * scale
                    val renderedTextWidth = label.fold(0f) { total, character ->
                        total + if (character.isDigit()) 0.56f else 0.64f
                    } * badge.fontSizeSp * scale
                    assertTrue(
                        "separator consumes text height: $badge scale=$scale inner=$innerHeight text=$renderedTextHeight",
                        innerHeight >= renderedTextHeight - 0.001f,
                    )
                    assertTrue(
                        "separator clips digits: $badge scale=$scale innerWidth=$innerWidth text=$renderedTextWidth",
                        innerWidth >= renderedTextWidth - 0.001f,
                    )
                }
            }
        }
        val two = v6HeaderBadgeMetrics(2, 15.32f, 1f, 48f)!!
        val hundred = v6HeaderBadgeMetrics(100, 15.32f, 1f, 48f)!!
        assertTrue("multi-digit badge did not grow: $two vs $hundred", hundred.widthDp > two.widthDp)
    }

    @Test
    fun homeFeedMinimalRevealLeavesVisibleHeroActionStationaryButStillRevealsOffscreenTargets() {
        // Hero action bounds within the TV feed viewport at top: leanback pivot would scroll this,
        // while the scoped Home spec must return zero so horizontal action navigation cannot move
        // the LazyColumn.
        assertEquals(
            0f,
            homeMinimalBringIntoViewDistance(offset = 215f, size = 46f, containerSize = 454f),
            0f,
        )
        assertEquals(
            0f,
            HomeFeedBringIntoViewSpec.calculateScrollDistance(215f, 46f, 454f),
            0f,
        )
        // Ordinary reveal still works for partially/off-screen content.
        assertEquals(
            52f,
            HomeFeedBringIntoViewSpec.calculateScrollDistance(460f, 46f, 454f),
            0.001f,
        )
        assertEquals(
            -20f,
            HomeFeedBringIntoViewSpec.calculateScrollDistance(-20f, 40f, 400f),
            0.001f,
        )
        assertEquals(
            0f,
            HomeFeedBringIntoViewSpec.calculateScrollDistance(-10f, 500f, 400f),
            0.001f,
        )
        assertEquals(
            0f,
            HomeFeedBringIntoViewSpec.calculateScrollDistance(Float.NaN, 20f, 400f),
            0.001f,
        )
    }

    @Test
    fun fullWidthHomeRowsTransferGutterIntoRowPaddingAndRespectSafeRevealMargin() {
        assertEquals(51.2f, homeRowContentPaddingDp(46.2f), 0.001f)
        assertEquals(5f, homeRowContentPaddingDp(-10f), 0.001f)
        val spec = HomeRowBringIntoViewSpec(marginPx = 35f)
        // First card at gutter+5 is already inside the safe overscan band; last card too.
        assertEquals(0f, spec.calculateScrollDistance(40f, 200f, 960f), 0.001f)
        assertEquals(0f, spec.calculateScrollDistance(720f, 200f, 960f), 0.001f)
        // Edge-approaching cards receive exact minimal reveal with the safe margin.
        assertEquals(35f, spec.calculateScrollDistance(760f, 200f, 960f), 0.001f)
        assertEquals(-15f, spec.calculateScrollDistance(20f, 200f, 960f), 0.001f)
        // Original accepted card dimensions are untouched.
        assertEquals(105f, homeBoxedCardWidth(false, 390, 844).value, 0.001f)
        assertEquals(160f, homeLiveCardWidth(false, 390, 844).value, 0.001f)
        assertTrue(homeBoxedCardWidth(true, 1280, 720).value > 0f)
    }

    @Test
    fun compactTvHomeSectionManagerReducesWidthAndKeepsBalancedHeaderClearMargins() {
        for ((width, height) in listOf(960 to 540, 1280 to 720, 1920 to 1080)) {
            val unit = v6DesignUnitDp(
                widthDp = width.toFloat(),
                heightDp = height.toFloat(),
                isTelevision = true,
                compactTouch = false,
            )
            val oldWidth = unit * 31f
            val newWidth = homeSectionManagerTvPanelWidthDp(width.toFloat(), unit)
            assertTrue("TV panel width was not reduced at ${width}x$height: $newWidth >= $oldWidth", newWidth < oldWidth)
            assertTrue(newWidth >= unit * 18f - 0.001f)
            assertTrue(newWidth <= unit * 26f + 0.001f)
            val margin = homeSectionManagerTvVerticalMarginDp(
                unitDp = unit,
                screenWidthDp = width,
                screenHeightDp = height,
                usableWidthDp = width.toFloat(),
                usableHeightDp = height.toFloat(),
            )
            val safeVertical = tvPageSafeInsets(width, height).verticalDp
            assertTrue("TV vertical margin not visible: $margin", margin > safeVertical)
            val availableHeight = height - margin * 2f
            assertTrue("TV panel lost usable height at ${width}x$height: $availableHeight", availableHeight > 200f)
            assertTrue("TV panel max height exceeds viewport: $availableHeight", availableHeight < height)
            val margin200 = homeSectionManagerTvVerticalMarginDp(
                unitDp = unit,
                screenWidthDp = width,
                screenHeightDp = height,
                usableWidthDp = width.toFloat(),
                usableHeightDp = height.toFloat(),
                fontScale = 2f,
            )
            assertTrue("enlarged-text TV margin did not cover rendered header at ${width}x$height: $margin200 <= $margin", margin200 >= margin)
            if (width <= 960 || height <= 540) {
                assertTrue("compact TV 200% margin did not grow for header text: $margin200 <= $margin", margin200 > margin)
            }
            assertTrue("200% TV panel lost usable height at ${width}x$height", height - margin200 * 2f > 200f)
        }
    }

    @Test
    fun eightHeaderSpecificOutlinedDrawablesExist() {
        val ids = listOf(
            R.drawable.v6_header_ic_search,
            R.drawable.v6_header_ic_favorites,
            R.drawable.v6_header_ic_downloads,
            R.drawable.v6_header_ic_notes,
            R.drawable.v6_header_ic_settings,
            R.drawable.v6_header_ic_profiles,
            R.drawable.v6_header_ic_arrange,
            R.drawable.v6_header_ic_repeat,
        )
        assertTrue(ids.all { it != 0 })
        assertEquals(ids.size, ids.toSet().size)
        // Existing shared drawables remain available for unrelated catalog/hero surfaces.
        assertTrue(R.drawable.v6_ic_search != 0 && R.drawable.v6_ic_favorites != 0)
        assertTrue(abs(R.drawable.v6_header_ic_repeat - R.drawable.v6_ic_repeat) > 0)
    }
}
