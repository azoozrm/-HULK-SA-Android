package sa.hulksa.player.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04kFix1PolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")
    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun homeChannelRowsUseRawTitleOnceLiveRedFooterAndNoBadge() {
        val components = source("app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        val live = section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        assertTrue(live.contains("val homePresentation = remember(name, channelRowPresentation) {"))
        assertTrue(live.contains("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null"))
        assertTrue(live.contains("if (channelRowPresentation) null else v6DisplayChannel(name)"))
        assertFalse(live.contains("channelDisplay.primaryText"))
        assertFalse(live.contains("home-channel-source-badge"))
        assertFalse(live.contains("sourceTags.lastOrNull()"))
        assertFalse(live.contains("secondaryInfo"))
        assertFalse(live.contains("qualityTags"))
        assertFalse(live.contains("channelNumbers"))
        assertFalse(live.contains("بث مباشر • "))
        assertTrue(live.contains("clearAndSetSemantics { contentDescription = visibleName }"))
        assertTrue(live.contains("channelTitleLayout"))
        assertTrue(live.contains("maxLines = maxTitleLines"))
        assertFalse(live.contains("maxLines = 4"))
        assertFalse(live.contains("titleSlotHeight"))
        assertTrue(live.contains("TextOverflow.Clip"))
        assertTrue(live.contains("softWrap = true"))
        assertTrue(live.contains("R.drawable.v6_ic_broadcast"))
        assertTrue(live.contains("Color(0xFFFF4E55)"))
        assertTrue(live.contains("LayoutDirection.Rtl"))
        assertTrue(live.contains("val channelPulseNode = remember { ChannelLivePulseNode() }"))
        assertTrue(live.contains("channelPulseNode.startPulse()"))
        assertTrue(live.contains("channelPulseNode.stopPulse()"))
        assertTrue(live.contains("fun setPulse(value: Float)"))
        assertTrue(live.contains("invalidateDraw()"))
        assertTrue(live.contains("fun triggerTouchPulse()"))
        assertTrue(live.contains("if (!channelRowPresentation || !channelRowMotionEnabled) return"))
        assertTrue(live.contains("channelPulseNode.startPulse()"))
        assertTrue(live.contains("channelPulseNode.stopPulse()"))
        assertTrue(live.contains("else if (gainedFocus && channelRowMotionEnabled)"))
        assertTrue(live.contains("if (elapsedMs < 400f)"))
        assertTrue(live.contains("(elapsedMs / 180f).coerceIn(0f, 1f)"))
        assertTrue(live.contains("FastOutSlowInEasing.transform("))
        assertTrue(live.contains("((elapsedMs - 180f) / 220f).coerceIn(0f, 1f)"))
        assertTrue(live.contains("override fun doFrame(frameTimeNanos: Long)"))
        assertTrue(live.contains("Choreographer.getInstance().postFrameCallback(this)"))
        assertFalse(live.contains("livePulseTrigger"))
        assertFalse(section(components, "internal fun v6ChannelRowMotionEnabled(", "internal class RemoteSelectGestureLatch").contains("infiniteRepeatable"))
        assertTrue(components.contains("v6ChannelRowMotionEnabled(context)"))
        // Formatter parity for all other callers stays frozen build-78.
        val theme = source("app/src/main/java/sa/hulksa/player/ui/theme/HulkTheme.kt")
        val channelPattern = section(theme, "// Frozen channel-prefix grammar", "private val V6_LEADING_PROVIDER_TAG = Regex(")
        assertFalse(channelPattern.contains("AR-IN-S"))
        assertFalse(channelPattern.contains("KRD-S"))
        assertTrue(theme.contains("fun v6DisplayChannelName(raw: String): String"))
        // Home call sites keep the supplied raw string and the two-row opt-in.
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        assertTrue(shell.contains("name = item.name,"))
        assertTrue(shell.contains("val channelRowPresentation = rowKey == \"favorite-live\" || rowKey == \"popular-live\""))
        assertTrue(shell.contains("channelRowPresentation = channelRowPresentation,"))
        assertTrue(shell.contains("channelTitleLayout = channelTitleLayout,"))
        // Narrow override recorded in both shared-UI sections.
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
        assertTrue(contract.contains("r04k-fix1 Home channel-card correction (recorded 2026-12-28"))
        assertTrue(contract.contains("r04k-fix1 owner correction (recorded 2026-12-28)"))
        assertTrue(contract.contains("«بث مباشر» with a small `v6_ic_broadcast` physically right"))
        assertTrue(contract.contains("`SA: beIN` and `NM: beIN` remain distinguishable"))
        assertTrue(contract.contains("r04k-fix2 corrections (recorded 2026-12-28"))
        assertTrue(contract.contains("r04k-fix2 owner correction (recorded 2026-12-28)"))
        assertTrue(contract.contains("fixed four-line title slot"))
        assertTrue(contract.contains("exact build-78 recommendation identity and ordering"))
        assertTrue(shell.contains("homeTvRowRevealNeeded("))
        assertTrue(shell.contains("Constraints(maxWidth = innerWidthPx)"))
        assertFalse(shell.contains("titleSlotHeight = (titleLineHeight.value * 4f).dp"))
    }

    @Test
    fun tvCatalogFocusRequestersAreSnapshotObservableAndFailedRequestsNeverComplete() {
        val grid = source("app/src/main/java/sa/hulksa/player/ui/screens/TvCatalogGrid.kt")
        assertTrue(grid.contains("private val active = mutableStateMapOf<String, FocusRequester>()"))
        assertFalse(grid.contains("private val active = HashMap<String, FocusRequester>()"))
        assertTrue(grid.contains("suspend fun requestAttachedFocus("))
        assertTrue(grid.contains("canProceed: () -> Boolean = { true }"))
        assertTrue(grid.contains("val focused = runCatching { requester.requestFocus() }.getOrDefault(false)"))
        assertTrue(grid.contains("if (focused) return true"))
        assertTrue(grid.contains("withFrameNanos { }"))
        assertTrue(grid.contains("focusMoveState.abandon(nextIndex)"))
        assertFalse(grid.contains("focusIndex(\n                                    index = nextIndex,\n                                    columnCount = columnCount,\n                                    ensureFullyVisible = true,\n                                )\n                                focusMoveState.complete(nextIndex)"))
        assertTrue(grid.contains("gridState.scrollBy((rowDelta * step).toFloat())"))
        val smart = source("app/src/main/java/sa/hulksa/player/ui/screens/SmartHomeRecommendationEngine.kt")
        assertFalse(smart.contains("val rankedFeatured = cinemaFeaturedPool.sortedWith("))
        assertTrue(smart.contains("private class FeaturedCandidateCollector("))
        assertTrue(smart.contains("fun retainedEntries(): List<RankedFeatured>"))
        assertTrue(smart.contains("featuredDiversifyBaseCompare"))
        assertTrue(smart.contains("val rankedFallback = ("))
        assertFalse(smart.contains("val featuredCategoryCandidates = freshFeaturedState.topByCategory.values"))
        assertFalse(smart.contains("insertBounded(categoryEntries, entry, max = 2"))
    }
}
