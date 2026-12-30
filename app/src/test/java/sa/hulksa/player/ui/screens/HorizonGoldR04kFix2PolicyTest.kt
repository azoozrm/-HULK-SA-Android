package sa.hulksa.player.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04kFix2PolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")
    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun homeChannelTitleUsesRowMeasuredMetricsAndFontScaleInsteadOfFixedFourLines() {
        val components = source("app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        val live = section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val home = section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        assertTrue(components.contains("data class V6ChannelRowTitleLayout("))
        assertTrue(components.contains("val maxLines: Int,"))
        assertTrue(components.contains("val slotHeight: Dp,"))
        assertTrue(live.contains("channelTitleLayout: V6ChannelRowTitleLayout? = null"))
        assertTrue(live.contains("maxLines = maxTitleLines"))
        assertTrue(live.contains("overflow = if (layout != null) TextOverflow.Clip else TextOverflow.Ellipsis"))
        assertFalse(live.contains("maxLines = 4"))
        assertFalse(live.contains("titleSlotHeight"))
        assertFalse(live.contains("Alignment.BottomCenter"))
        assertTrue(live.contains("clearAndSetSemantics { contentDescription = visibleName }"))
        assertTrue(live.contains("channelRowMotionEnabled"))
        assertTrue(live.contains("fun triggerTouchPulse()"))
        assertTrue(live.contains("if (!channelRowPresentation || !channelRowMotionEnabled) return"))
        assertTrue(live.contains("channelPulseNode.startPulse()"))
        assertTrue(live.contains("channelPulseNode.stopPulse()"))
        assertTrue(live.contains("else if (gainedFocus && channelRowMotionEnabled)"))
        assertTrue(live.contains("override fun doFrame(frameTimeNanos: Long)"))
        assertTrue(live.contains("Choreographer.getInstance().postFrameCallback(this)"))
        assertTrue(live.contains("ChannelLivePulseNode"))
        assertTrue(live.contains("invalidateDraw()"))
        assertTrue(live.contains("channelPulseNode.startPulse()"))
        assertTrue(live.contains("channelPulseNode.stopPulse()"))
        assertTrue(live.contains("fun setPulse(value: Float)"))
        assertTrue(live.contains("withTransform({"))
        assertFalse(live.contains("livePulseTrigger"))
        assertFalse(live.contains("rememberCoroutineScope()"))
        assertFalse(live.contains("Animatable"))
        assertTrue(live.contains("v6ChannelRowMotionEnabled(context)"))
        assertTrue(live.contains("R.drawable.v6_ic_broadcast"))
        assertTrue(live.contains("Color(0xFFFF4E55)"))
        assertTrue(home.contains("val channelTitleLayout: V6ChannelRowTitleLayout? = if (channelRowPresentation)"))
        assertTrue(home.contains("val textMeasurer = rememberTextMeasurer()"))
        assertTrue(home.contains("constraints = Constraints(maxWidth = innerWidthPx)"))
        assertTrue(home.contains("maxLines = Int.MAX_VALUE"))
        assertTrue(home.contains("measured.lineCount"))
        assertTrue(home.contains("val presentation = v6HomeChannelCardPresentation(item.name)"))
        assertTrue(home.contains("val liveLabelMeasured = textMeasurer.measure("))
        assertTrue(home.contains("val qualityMeasured = textMeasurer.measure("))
        assertTrue(home.contains("val singleLineWidthPx = iconHeightPx + iconGapPx +"))
        assertTrue(home.contains("slotHeightPx = maxTitleHeightPx + gapPx + maxFooterHeightPx"))
        assertTrue(home.contains("footerSingleLine = footerSingleLine,"))
        assertTrue(home.contains("slotHeight = with(density) { slotHeightPx.toDp() }"))
        assertTrue(home.contains("remember(\n            content,\n            liveCardWidth,\n            density.fontScale,\n            density.density,\n            titleStyle,\n            liveLabelStyle,\n            textMeasurer,\n        )"))
        assertFalse(home.contains("titleSlotHeight"))
        assertTrue(home.contains("channelTitleLayout = channelTitleLayout,"))
        assertTrue(home.contains("channelRowPresentation = channelRowPresentation,"))
    }

    @Test
    fun homeRowRevealSkipsOnlyWhenMeasuredRowAlreadySafelyVisible() {
        // Pure reveal-needed math for the TV Home row correction contract.
        assertTrue(homeTvRowRevealNeeded(null, null, 0, 720, 11))
        assertTrue(homeTvRowRevealNeeded(100, 100, 0, 720, 11))
        assertFalse(homeTvRowRevealNeeded(100, 450, 0, 720, 11))
        assertFalse(homeTvRowRevealNeeded(11, 709, 0, 720, 11))
        assertTrue(homeTvRowRevealNeeded(5, 450, 0, 720, 11))
        assertTrue(homeTvRowRevealNeeded(100, 715, 0, 720, 11))
        assertTrue(homeTvRowRevealNeeded(500, 740, 0, 720, 11))
        val shell = section(
            source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"),
            "val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->",
            "val homeBottomPadDp = if (isTv)",
        )
        assertTrue(shell.contains("val info = listState.layoutInfo"))
        assertTrue(shell.contains("val row = info.visibleItemsInfo.firstOrNull { it.key == rowKey }"))
        assertTrue(shell.contains("if (homeTvRowRevealNeeded("))
        assertTrue(shell.contains("rowTop = row?.offset,"))
        assertTrue(shell.contains("rowBottom = row?.let { it.offset + it.size },"))
        assertTrue(shell.contains("viewportStart = info.viewportStartOffset,"))
        assertTrue(shell.contains("viewportEnd = info.viewportEndOffset,"))
        assertTrue(shell.contains("marginPx = homeTvRowRevealMarginPx,"))
        assertTrue(shell.contains("homeTvRowRevealSerial += 1L"))
        assertTrue(shell.contains("homeTvRowRevealRequest = HomeTvRowRevealRequest("))
        assertTrue(shell.contains("homeFocusOwnershipRevision,"))
        assertFalse(source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt").contains("homeTvRowRevealLastRowKey"))
        val helper = source("app/src/main/java/sa/hulksa/player/ui/screens/HomeHistoryRemoval.kt")
        assertTrue(helper.contains("internal fun homeTvRowRevealNeeded("))
        assertTrue(helper.contains("return homeTvRowRevealCorrection("))
        val fullShell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        assertTrue(fullShell.contains("var homeFocusedRowKey by remember { mutableStateOf<String?>(null) }"))
        assertTrue(fullShell.contains("val currentHomeFocusedRowKey by rememberUpdatedState(homeFocusedRowKey)"))
        assertTrue(fullShell.contains("val expectedItemCount = (rowIndexByKey.values.maxOrNull() ?: 0) + 1"))
        assertTrue(fullShell.contains("snapshotFlow { listState.layoutInfo.totalItemsCount >= expectedItemCount }.first { it }"))
        assertTrue(fullShell.contains("if (rowItem == null || rowItem.size <= 0)"))
        assertTrue(fullShell.contains("listState.scrollToItem(targetIndex)"))
    }

    @Test
    fun featuredRankingIsBoundedExactlyAndDifferentiallyTested() {
        val smart = source("app/src/main/java/sa/hulksa/player/ui/screens/SmartHomeRecommendationEngine.kt")
        assertTrue(smart.contains("private class FeaturedCandidateCollector("))
        assertTrue(smart.contains("fun retainedEntries(): List<RankedFeatured>"))
        assertTrue(smart.contains("fun topRanked(type: ContentType, max: Int = 4)"))
        assertTrue(smart.contains("val rankedFallback = ("))
        assertTrue(smart.contains("freshFeatured.topRanked(ContentType.MOVIE)"))
        assertTrue(smart.contains("freshFeatured.topRanked(ContentType.SERIES)"))
        assertTrue(smart.contains("val limit = minOf(featuredLimit, freshFeatured.count)"))
        assertTrue(smart.contains("val bestIndex = if (bestUnderIndex >= 0) bestUnderIndex else bestAnyIndex"))
        assertFalse(smart.contains("insertBounded(categoryEntries, entry, max = 2"))
        assertFalse(smart.contains("val rankedFeatured = cinemaFeaturedPool.sortedWith("))
        val parity = source("app/src/test/java/sa/hulksa/player/ui/screens/SmartHomeRecommendationParityTest.kt")
        for (needle in listOf(
            "solReducedCounterexampleMatchesBuild78Ordering",
            "smallCatalogsAndSparseCategoriesMatchBuild78",
            "categoryExhaustionFallbackMatchesBuild78",
            "sharedCategoryIdsAcrossContentTypesMatchBuild78",
            "tiesAndLexicographicKeyOrderingMatchBuild78",
            "watchedFallbackMatchesBuild78",
            "largeCatalogMatchesBuild78Exactly",
            "legacyBuildSmartHomeRecommendations(",
            "listOf(\"MOVIE:1\", \"MOVIE:6\", \"MOVIE:2\", \"MOVIE:7\", \"MOVIE:3\", \"MOVIE:8\", \"MOVIE:4\", \"MOVIE:9\")",
        )) {
            assertTrue("parity test missing $needle", parity.contains(needle))
        }
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
        assertTrue(contract.contains("r04k-fix2 corrections (recorded 2026-12-28"))
        assertTrue(contract.contains("r04k-fix2 owner correction (recorded 2026-12-28)"))
    }
}
