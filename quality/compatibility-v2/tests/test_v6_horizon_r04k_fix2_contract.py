from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui"
COMPONENTS = SRC / "components/HulkComponents.kt"
SHELL = SRC / "screens/MainShellScreen.kt"
HELPER = SRC / "screens/HomeHistoryRemoval.kt"
SMART = SRC / "screens/SmartHomeRecommendationEngine.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
PARITY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/SmartHomeRecommendationParityTest.kt"
POLICY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04kFix2PolicyTest.kt"


class V6HorizonR04kFix2ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_channel_title_constraints_are_row_measured_not_fixed_four_lines(self) -> None:
        components = self.read(COMPONENTS)
        shell = self.read(SHELL)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        home = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertIn("data class V6ChannelRowTitleLayout(", components)
        self.assertIn("channelTitleLayout: V6ChannelRowTitleLayout? = null", live)
        self.assertIn("maxLines = maxTitleLines", live)
        self.assertIn("TextOverflow.Clip", live)
        self.assertNotIn("maxLines = 4", live)
        self.assertNotIn("titleSlotHeight", live)
        self.assertNotIn("Alignment.BottomCenter", live)
        self.assertIn("clearAndSetSemantics { contentDescription = visibleName }", live)
        self.assertIn("fun triggerTouchPulse()", live)
        self.assertIn("if (!channelRowPresentation || !channelRowMotionEnabled) return", live)
        self.assertIn("channelPulseNode.startPulse()", live)
        self.assertIn("channelPulseNode.stopPulse()", live)
        self.assertIn("else if (gainedFocus && channelRowMotionEnabled)", live)
        self.assertIn("override fun doFrame(frameTimeNanos: Long)", live)
        self.assertIn("Choreographer.getInstance().postFrameCallback(this)", live)
        self.assertIn("ChannelLivePulseNode", live)
        self.assertIn("invalidateDraw()", live)
        self.assertIn("channelPulseNode.startPulse()", live)
        self.assertIn("channelPulseNode.stopPulse()", live)
        self.assertIn("fun setPulse(value: Float)", live)
        self.assertIn("withTransform({", live)
        self.assertNotIn("livePulseTrigger", live)
        self.assertNotIn("rememberCoroutineScope()", live)
        self.assertNotIn("Animatable", live)
        self.assertIn("if (elapsedMs < 400f)", live)
        self.assertIn("(elapsedMs / 180f).coerceIn(0f, 1f)", live)
        self.assertIn("FastOutSlowInEasing.transform(", live)
        self.assertIn("((elapsedMs - 180f) / 220f).coerceIn(0f, 1f)", live)
        self.assertIn("v6ChannelRowMotionEnabled(context)", live)
        self.assertNotIn("infiniteRepeatable", live)
        self.assertIn("val titleStyle = LocalTextStyle.current.copy(", home)
        self.assertIn("val liveLabelStyle = LocalTextStyle.current.copy(", home)
        self.assertIn("val innerWidthPx = with(density) { (liveCardWidth - 16.dp).roundToPx() }", home)
        self.assertIn("constraints = Constraints(maxWidth = innerWidthPx)", home)
        self.assertIn("maxLines = Int.MAX_VALUE", home)
        self.assertIn("if (measured.lineCount > maxLines) maxLines = measured.lineCount", home)
        self.assertIn("if (measured.size.height > maxTitleHeightPx) maxTitleHeightPx = measured.size.height", home)
        self.assertIn("val presentation = v6HomeChannelCardPresentation(item.name)", home)
        self.assertIn("slotHeightPx = maxTitleHeightPx + gapPx + maxFooterHeightPx", home)
        self.assertIn("footerSingleLine = footerSingleLine,", home)
        self.assertIn("slotHeight = with(density) { slotHeightPx.toDp() }", home)
        self.assertIn("density.fontScale", home)
        self.assertIn("channelTitleLayout = channelTitleLayout,", home)
        self.assertIn("channelRowPresentation = channelRowPresentation,", home)
        self.assertNotIn("titleSlotHeight", home)

    def test_row_reveal_and_pulse_avoid_focus_churn_without_dropping_required_reveal(self) -> None:
        shell = self.read(SHELL)
        helper = self.read(HELPER)
        self.assertIn("internal fun homeTvRowRevealNeeded(", helper)
        self.assertIn("return homeTvRowRevealCorrection(", helper)
        request = self.section(
            shell,
            "val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->",
            "val homeBottomPadDp = if (isTv)",
        )
        self.assertIn("val row = info.visibleItemsInfo.firstOrNull { it.key == rowKey }", request)
        self.assertIn("if (homeTvRowRevealNeeded(", request)
        self.assertIn("homeTvRowRevealRequest = HomeTvRowRevealRequest(", request)
        self.assertIn("homeFocusOwnershipRevision,", request)
        self.assertNotIn("homeTvRowRevealLastRowKey", shell)
        # Unconditional LaunchedEffect-triggered recomposition pulse is removed.
        self.assertNotIn("LaunchedEffect(livePulseTrigger", self.read(COMPONENTS))
        # Asynchronous Home model replacement keeps the focused lower row attached/revealed.
        self.assertIn("var homeFocusedRowKey by remember { mutableStateOf<String?>(null) }", shell)
        self.assertIn("val currentHomeFocusedRowKey by rememberUpdatedState(homeFocusedRowKey)", shell)
        self.assertIn("val expectedItemCount = (rowIndexByKey.values.maxOrNull() ?: 0) + 1", shell)
        self.assertIn("snapshotFlow { listState.layoutInfo.totalItemsCount >= expectedItemCount }.first { it }", shell)
        self.assertIn("listState.scrollToItem(targetIndex)", shell)

    def test_featured_ranking_exact_parity_implementation_and_tests(self) -> None:
        smart = self.read(SMART)
        self.assertIn("private class FeaturedCandidateCollector(", smart)
        self.assertIn("fun retainedEntries(): List<RankedFeatured>", smart)
        self.assertIn("val rankedFallback = (", smart)
        self.assertIn("freshFeatured.topRanked(ContentType.MOVIE)", smart)
        self.assertIn("freshFeatured.topRanked(ContentType.SERIES)", smart)
        self.assertIn("val bestIndex = if (bestUnderIndex >= 0) bestUnderIndex else bestAnyIndex", smart)
        self.assertNotIn("val rankedFeatured = cinemaFeaturedPool.sortedWith(", smart)
        self.assertNotIn("insertBounded(categoryEntries, entry, max = 2", smart)
        parity = self.read(PARITY)
        for needle in (
            "solReducedCounterexampleMatchesBuild78Ordering",
            "smallCatalogsAndSparseCategoriesMatchBuild78",
            "categoryExhaustionFallbackMatchesBuild78",
            "sharedCategoryIdsAcrossContentTypesMatchBuild78",
            "tiesAndLexicographicKeyOrderingMatchBuild78",
            "watchedFallbackMatchesBuild78",
            "largeCatalogMatchesBuild78Exactly",
            "legacyBuildSmartHomeRecommendations(",
        ):
            self.assertIn(needle, parity)
        self.assertTrue(POLICY.is_file())
        contract = self.read(CONTRACT)
        self.assertIn("r04k-fix2 corrections (recorded 2026-12-28", contract)
        self.assertIn("r04k-fix2 owner correction (recorded 2026-12-28)", contract)
        self.assertIn("fixed four-line title slot", contract)
        self.assertIn("exact build-78 recommendation identity and ordering", contract)

    def test_prior_round_contract_records_preserved_and_new_policy_present(self) -> None:
        policy = self.read(POLICY)
        for needle in (
            "homeChannelTitleUsesRowMeasuredMetricsAndFontScaleInsteadOfFixedFourLines",
            "homeRowRevealSkipsOnlyWhenMeasuredRowAlreadySafelyVisible",
            "featuredRankingIsBoundedExactlyAndDifferentiallyTested",
            "homeTvRowRevealNeeded(",
            "slotHeightPx = maxTitleHeightPx + gapPx + maxFooterHeightPx",
        ):
            self.assertIn(needle, policy)


if __name__ == "__main__":
    unittest.main()
