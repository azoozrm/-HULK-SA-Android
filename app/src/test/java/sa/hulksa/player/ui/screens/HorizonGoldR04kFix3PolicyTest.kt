package sa.hulksa.player.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04kFix3PolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")
    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun homeRowRevealAndDeferredModelRevealRevalidateFocusOwnershipAfterEverySuspension() {
        val helper = source("app/src/main/java/sa/hulksa/player/ui/screens/HomeHistoryRemoval.kt")
        val owner = section(helper, "internal class HomeFocusRestoreOwner(", "internal fun requestHomeRestoreFocus(")
        assertTrue(owner.contains("private val onContentPositionFocused: ((NavigationPosition?) -> Unit)? = null,"))
        assertTrue(owner.contains("onContentPositionFocused?.invoke(position)"))

        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        assertTrue(shell.contains("var homeFocusOwnershipRevision by remember { mutableLongStateOf(0L) }"))
        assertTrue(shell.contains("val revokeHomeRowFocusOwnership: () -> Unit = {"))
        assertTrue(shell.contains("onContentPositionFocused = { position ->"))
        assertTrue(shell.contains("homeFocusedRowKey = rowKey"))
        assertTrue(shell.contains("homeTvRowRevealRequest = null"))
        assertTrue(shell.contains("homeFocusOwnershipRevision += 1L"))
        assertTrue(shell.contains("onHeaderFocused = {\n                            homeRestoreOwner.onHeaderFocused()\n                            revokeHomeRowFocusOwnership()\n                        },"))
        assertTrue(shell.contains("val ownerRevision: Long,"))

        val request = section(
            shell,
            "val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->",
            "val homeBottomPadDp = if (isTv)",
        )
        assertTrue(request.contains("HomeTvRowRevealRequest(\n                    homeTvRowRevealSerial,\n                    rowKey,\n                    homeFocusOwnershipRevision,"))

        val reveal = section(
            shell,
            "LaunchedEffect(homeTvRowRevealRequest, isTv, listState) {",
            "// Home model/favorite projection publication can add rows above the focused lower row.",
        )
        assertTrue(reveal.contains("fun stillOwnsReveal(): Boolean ="))
        assertTrue(reveal.contains("homeTvRowRevealRequest?.id == request.id"))
        assertTrue(reveal.contains("homeFocusedRowKey == request.rowKey"))
        assertTrue(reveal.contains("homeFocusOwnershipRevision == request.ownerRevision"))
        assertTrue(reveal.contains("if (!stillOwnsReveal()) return@LaunchedEffect"))
        assertTrue(reveal.contains("if (correction != 0 && stillOwnsReveal())"))
        assertFalse(reveal.contains("if (correction != 0 && homeTvRowRevealRequest?.id == request.id)"))

        val deferred = section(
            shell,
            "val currentHomeFocusedRowKey by rememberUpdatedState(homeFocusedRowKey)",
            "val homeFeed: @Composable (Boolean, Modifier) -> Unit",
        )
        assertTrue(deferred.contains("val ownerRevision = homeFocusOwnershipRevision"))
        assertTrue(deferred.contains("fun stillOwnsRow(): Boolean ="))
        assertTrue(deferred.contains("homeFocusedRowKey == rowKey && homeFocusOwnershipRevision == ownerRevision"))
        assertTrue(deferred.contains("if (!stillOwnsRow()) return@LaunchedEffect"))
        assertTrue(deferred.contains("if (!stillOwnsRow()) return@LaunchedEffect\n            listState.scrollToItem(targetIndex)"))
        assertTrue(deferred.contains("if (correction != 0 && stillOwnsRow()) listState.scrollBy(correction.toFloat())"))
        assertTrue(deferred.contains("val expectedItemCount = (rowIndexByKey.values.maxOrNull() ?: 0) + 1"))
    }

    @Test
    fun r04kFix3ContractRecordsPerformanceFocusVisualAndFreezeCorrections() {
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
            .replace(Regex("\\s+"), " ")
        for (needle in listOf(
            "r04k-fix3 Sol-review corrections (recorded 2026-12-29",
            "r04k-fix3 owner correction (recorded 2026-12-29)",
            "first correct focused item",
            "stable focused key and bounds",
            "Both the strict 1.25x classification and the existing sub-frame",
            "never treated as physical frame-budget evidence",
            "exact stable key and row",
            "favorite projection replacement",
            "removed items with valid fallback",
            "obsolete suspended work cannot scroll",
            "complete bottom edge",
            "physically-right broadcast icon",
            "200% title-fit and visual coverage",
            "natural scrolling with consecutive captures",
            "attributable source freeze",
            "no records are backdated",
            "draw-only invalidation through its attached draw node",
            "without per-frame snapshot state writes",
        )) {
            assertTrue("contract missing r04k-fix3 clause: $needle", contract.contains(needle.replace(Regex("\\s+"), " ")))
        }
    }

    @Test
    fun approvedChannelDesignAndNoBadgePoliciesRemainIntactWithHomeQualityPresentation() {
        val components = source("app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        val live = section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        assertTrue(live.contains("val homePresentation = remember(name, channelRowPresentation) {"))
        assertTrue(live.contains("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null"))
        assertTrue(live.contains("if (channelRowPresentation) null else v6DisplayChannel(name)"))
        assertTrue(live.contains("val homeQuality = if (channelRowPresentation) homePresentation?.quality else null"))
        assertFalse(live.contains("home-channel-source-badge"))
        assertFalse(live.contains("sourceTags.lastOrNull()"))
        assertFalse(live.contains("secondaryInfo"))
        assertFalse(live.contains("qualityTags"))
        assertFalse(live.contains("channelNumbers"))
        assertTrue(live.contains("R.drawable.v6_ic_broadcast"))
        assertTrue(live.contains("Color(0xFFFF4E55)"))
        assertTrue(live.contains("ContentScale.Fit"))
        assertTrue(live.contains("channelTitleLayout: V6ChannelRowTitleLayout? = null"))
        assertTrue(live.contains("fun triggerTouchPulse()"))
        assertTrue(live.contains("val channelPulseNode = remember { ChannelLivePulseNode() }"))
        assertTrue(live.contains("channelPulseNode.startPulse()"))
        assertTrue(live.contains("channelPulseNode.stopPulse()"))
        assertTrue(live.contains("fun setPulse(value: Float)"))
        assertTrue(live.contains("invalidateDraw()"))
        assertTrue(live.contains("withTransform({ scale(scale, scale) })"))
        assertFalse(live.contains("var livePulse by remember"))
    }
}
