from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
CHROME = SRC / "ui/screens/ManagementDialogChrome.kt"
STRIP = SRC / "ui/screens/RemoteHintStrip.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"
MODELS = SRC / "ui/screens/CatalogScreenEntryModels.kt"
SMART_HOME = SRC / "ui/screens/SmartHomeRecommendationEngine.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
R04K_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04kPolicyTest.kt"
FIX1_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04jFix1PolicyTest.kt"
R04J_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04jPolicyTest.kt"


class V6HorizonR04kContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_tv_management_dialogs_use_measured_shared_width_and_horizontal_hints(self) -> None:
        chrome = self.read(CHROME)
        strip = self.read(STRIP)
        home = self.read(HOME_MANAGER)
        shell = self.read(MAIN_SHELL)

        self.assertIn("internal fun managementDialogHorizontalPaddingDp(", chrome)
        self.assertIn("internal fun managementDialogTvWidthDp(", chrome)
        self.assertIn("measuredHintStripWidthDp: Float", chrome)
        self.assertIn("available * 0.5f", chrome)
        self.assertIn("hintRequired", chrome)
        self.assertIn("homeSectionManagerTvPanelWidthDp(usableWidthDp, unit)", chrome)
        self.assertNotIn("val midpoint =", chrome)
        self.assertNotIn("managementDialogSharedTvWidthDp", chrome)
        self.assertIn("internal fun managementHintItems(", chrome)
        for item in (
            'RemoteHintItem("OK", "اخفاء او اظهار")',
            'RemoteHintItem("OK", "ترتيب", qualifier = "مطولا")',
            'RemoteHintItem("BACK", "خروج")',
            'RemoteHintItem("OK", "حفظ")',
            'RemoteHintItem("↑ ↓", "تحريك")',
            'RemoteHintItem("BACK", "الغاء")',
        ):
            self.assertIn(item, chrome, item)
        self.assertNotIn("إخفاء أو إظهار", chrome)
        self.assertIn("لمسة للاخفاء او الاظهار", chrome)
        self.assertIn("internal fun remoteHintStripRequiredWidthDp(", strip)
        self.assertIn("internal fun rememberRemoteHintStripRequiredWidthDp(", strip)
        self.assertIn("REMOTE_HINT_SEPARATOR_WIDTH_DP", strip)
        self.assertIn("REMOTE_HINT_KEYCAP_HORIZONTAL_PADDING_DP", strip)
        self.assertIn("Row(\n            modifier = Modifier.testTag(groupTestTag),\n            verticalAlignment = Alignment.CenterVertically,\n            horizontalArrangement = Arrangement.spacedBy(REMOTE_HINT_ITEM_GAP_DP.dp),", strip)

        self.assertIn("rememberRemoteHintStripRequiredWidthDp(", home)
        self.assertIn("managementDialogTvWidthDp(", home)
        self.assertIn("normalHintItems", home)
        self.assertIn("reorderHintItems", home)
        self.assertIn("homeSectionManagerTvVerticalMarginDp(", home)
        self.assertIn("ManagementDialogHeader(", home)
        self.assertIn("ManagementHintBar(", home)
        self.assertIn("title = \"ادارة الرئيسية\"", home)
        self.assertIn("Modifier.weight(1f).fillMaxWidth()", home)

        manager = self.section(shell, "internal fun CategoryManagerDialog(", "private fun LiveCategoryManagerRow(")
        self.assertIn("centeredTvPanel: Boolean = false", manager)
        self.assertIn("rememberRemoteHintStripRequiredWidthDp(", manager)
        self.assertIn("managementDialogTvWidthDp(", manager)
        self.assertIn("normalHintItems", manager)
        self.assertIn("reorderHintItems", manager)
        self.assertIn("homeSectionManagerTvVerticalMarginDp(", manager)
        self.assertIn("contentAlignment = if (centeredTvPanel) Alignment.Center else AbsoluteAlignment.CenterRight", manager)
        self.assertIn(".weight(1f)", manager)
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)
        self.assertIn("centeredTvPanel = isTv", shell)
        live_call = shell[shell.index("if (showCategoryManager) {"):]
        self.assertIn("liveStyle = true", live_call)
        self.assertNotIn("centeredTvPanel", live_call[: live_call.index("        )")])

    def test_home_channel_cards_visual_polish_and_frozen_channel_metadata(self) -> None:
        components = self.read(COMPONENTS)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("channelRowPresentation: Boolean = false", live)
        self.assertIn("val homePresentation = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null", live)
        self.assertIn("val channelDisplay = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) null else v6DisplayChannel(name)", live)
        self.assertIn("val visibleName = if (channelRowPresentation) {", live)
        self.assertNotIn("channelDisplay.primaryText", live)
        self.assertIn("val cardSurface = if (channelRowPresentation) v6.end else Color(0xFF10110C)", live)
        self.assertIn("val footerSurface = if (channelRowPresentation) v6.end else Color(0xFF12130E)", live)
        self.assertIn("val wellShape = RoundedCornerShape(if (adaptiveUi.isTelevision) 10.dp else 9.dp)", live)
        self.assertIn(".padding(9.dp)", live)
        self.assertIn(".background(v6.underlay.copy(alpha = 0.55f))", live)
        self.assertIn(".testTag(\"home-channel-logo-well\")", live)
        self.assertIn(".padding(8.dp)", live)
        self.assertIn(".testTag(\"home-channel-logo-artwork\")", live)
        self.assertIn("contentScale = ContentScale.Fit", live)
        self.assertIn("alignment = Alignment.Center", live)
        self.assertIn("contentDescription = if (channelRowPresentation) null else channelDisplay?.text", live)
        self.assertNotIn("sourceTags.lastOrNull()", live)
        self.assertNotIn("home-channel-source-badge", live)
        self.assertNotIn("secondaryInfo", live)
        self.assertNotIn("qualityTags", live)
        self.assertNotIn("channelNumbers", live)
        self.assertNotIn("بث مباشر • ", live)
        self.assertIn("AbsoluteAlignment.TopRight", live)
        self.assertIn("Color.White.copy(alpha = if (channelRowPresentation) .06f else .10f)", live)
        self.assertIn("home-channel-title-slot", live)
        self.assertIn("home-channel-title", live)
        self.assertIn("home-channel-live-footer", live)
        self.assertIn("home-channel-live-icon", live)
        self.assertIn("R.drawable.v6_ic_broadcast", live)
        self.assertIn("Color(0xFFFF4E55)", live)
        self.assertIn("v6BidiIsolate(visibleName)", live)
        self.assertIn('v6BidiIsolate("بث مباشر")', live)
        self.assertIn("clearAndSetSemantics { contentDescription = visibleName }", live)
        self.assertIn("channelTitleLayout", live)
        self.assertIn("maxLines = maxTitleLines", live)
        self.assertNotIn("maxLines = 4", live)
        self.assertNotIn("titleSlotHeight", live)
        self.assertIn("TextOverflow.Clip", live)
        self.assertIn("v6ChannelRowMotionEnabled(context)", live)
        self.assertIn("val channelPulseNode = remember { ChannelLivePulseNode() }", live)
        self.assertIn("channelPulseNode.startPulse()", live)
        self.assertIn("channelPulseNode.stopPulse()", live)
        self.assertIn("fun setPulse(value: Float)", live)
        self.assertIn("invalidateDraw()", live)
        self.assertIn("if (elapsedMs < 400f)", live)
        self.assertIn("(elapsedMs / 180f).coerceIn(0f, 1f)", live)
        self.assertIn("FastOutSlowInEasing.transform(", live)
        self.assertIn("((elapsedMs - 180f) / 220f).coerceIn(0f, 1f)", live)
        self.assertIn("if (!channelRowPresentation || !channelRowMotionEnabled) return", live)
        self.assertIn("channelPulseNode.startPulse()", live)
        self.assertIn("channelPulseNode.stopPulse()", live)
        self.assertIn("else if (gainedFocus && channelRowMotionEnabled)", live)
        self.assertNotIn("infiniteRepeatable", self.section(components, "internal fun v6ChannelRowMotionEnabled(", "internal class RemoteSelectGestureLatch"))
        self.assertNotIn("ContentScale.Crop", live)
        shell = self.read(MAIN_SHELL)
        home = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertIn("val channelRowPresentation = rowKey == \"favorite-live\" || rowKey == \"popular-live\"", home)
        self.assertIn("channelRowPresentation = channelRowPresentation,", home)
        self.assertIn("channelTitleLayout = channelTitleLayout,", home)
        self.assertIn("name = item.name", home)

        theme = self.read(THEME)
        # Channel grammar stays frozen; AR-IN-S/KRD-S exist only in the title grammar.
        channel_pattern = self.section(
            theme,
            "// Frozen channel-prefix grammar",
            "private val V6_LEADING_PROVIDER_TAG = Regex(",
        )
        self.assertNotIn("AR-IN-S", channel_pattern)
        self.assertNotIn("KRD-S", channel_pattern)
        title_pattern = self.section(
            theme,
            "private const val V6_TITLE_LEADING_PROVIDER_TAG_PATTERN",
            "private val V6_TITLE_LEADING_PROVIDER_TAG = Regex(",
        )
        self.assertIn("AR-IN-S|KRD-S|", title_pattern)
        for tag in ("AR-TR-D", "AR-SUBS", "4K-FR-HDR", "IN", "SA", "NM", "SS", "WIT", "4K", "HD", "FHD"):
            self.assertIn(tag, title_pattern)
        formatter = self.section(theme, "internal fun v6DisplayText(raw: String, type: V6DisplayTextType)", "fun v6DisplayTitle(raw: String): String")
        self.assertIn("val cleaned = v6CleanProviderDisplayName(raw)", formatter)
        self.assertIn("if (cleaned.text.isBlank())", formatter)
        self.assertIn("V6DisplayText(text = raw, primaryText = raw)", formatter)
        self.assertIn("V6DisplayTextType.CHANNEL", formatter)
        self.assertIn("V6DisplayTextType.CATEGORY", theme)
        self.assertIn("V6_LEADING_METADATA_TAGS", theme)
        self.assertIn("V6_TRAILING_METADATA_TAGS", theme)
        self.assertIn("v6NeedsDisplayClean(raw)", theme)
        self.assertIn("v6StripLeadingMetadata", theme)
        self.assertIn("v6StripTrailingMetadata", theme)

    def test_catalog_category_panes_reclaim_space_measure_counts_and_preserve_geometry(self) -> None:
        shell = self.read(MAIN_SHELL)
        components = self.read(COMPONENTS)
        pane = self.section(shell, "private fun V6CategoryPane(", "internal fun resolveLivePreview(")
        self.assertIn("internal const val V6_CATALOG_PANE_GAP_U = 0.55f", shell)
        self.assertIn("internal const val V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U = 0.25f", shell)
        self.assertIn("internal const val V6_CATALOG_LEGACY_COLUMN_START_GAP_U = 1.15f", shell)
        self.assertIn("internal fun v6CatalogTvCategoryPaneWidthDp(", shell)
        self.assertIn("internal fun v6CatalogCategoryPaneMinWidthDp(", shell)
        self.assertIn("internal fun v6CatalogBuiltInLabelWidthDp(", shell)
        self.assertIn("(if (isTv) catalogSafeHorizontalDp else catalogHorizontalPadDp).dp", shell)
        self.assertIn(".background(v6.utility)", shell)
        self.assertIn("v6CatalogTvCategoryPaneWidthDp(", shell)
        self.assertIn("v6CatalogCategoryPaneMinWidthDp(", shell)
        self.assertIn("fontWeight = FontWeight.SemiBold", shell)
        self.assertIn("normalWidthDp = measureDp(isolated, labelMedium)", shell)
        self.assertIn("selectedWidthDp = measureDp(isolated, labelSelected)", shell)
        self.assertIn("v6CatalogBuiltInLabelWidthDp(", shell)
        self.assertIn("val builtInLabels = listOf(categoryAllLabel, \"المفضلة\", \"متابعة المشاهدة\")", shell)
        self.assertNotIn("countColumnWidthDp", shell)
        self.assertNotIn("countColumnWidth =", shell)
        self.assertIn("val textMeasurer = rememberTextMeasurer()\n    val paneTextStyle = LocalTextStyle.current", shell)
        self.assertIn(".padding(end = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", shell)
        self.assertIn(".padding(start = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", shell)
        self.assertIn("fontSize = 17.sp", pane)
        self.assertIn("13.sp", pane)
        self.assertIn("lineHeight = 16.sp", pane)
        self.assertIn("fontWeight = FontWeight.Medium", pane)
        self.assertIn("v6BidiIsolate(formatCatalogCount(count))", pane)
        self.assertIn("modifier = Modifier.testTag(\"v6-category-count\")", pane)
        self.assertIn("tightRowSpacing = isTv || v6Metrics.fontScale >= 1.5f", pane)
        provider = pane[pane.index("itemsIndexed(serverCategories"):]
        self.assertNotIn("iconRes", provider)
        self.assertIn('label = "متابعة المشاهدة"', pane)
        self.assertIn("label = allLabel", pane)

        row = self.section(components, "internal fun V6CategoryRow(", "@Composable\nprivate fun RecentTimeRow") if "@Composable\nprivate fun RecentTimeRow" in components else components[components.index("internal fun V6CategoryRow("):]
        self.assertIn("internal const val V6_CATEGORY_ROW_HORIZONTAL_PADDING_U = 0.45f", components)
        self.assertIn("internal const val V6_CATEGORY_ROW_CONTENT_GAP_U = 0.36f", components)
        self.assertIn("unit * V6_CATEGORY_ROW_HORIZONTAL_PADDING_U", row)
        self.assertIn("unit * V6_CATEGORY_ROW_CONTENT_GAP_U", row)
        self.assertIn("maxLines = Int.MAX_VALUE", row)
        self.assertIn("softWrap = true", row)
        self.assertIn("textAlign = TextAlign.Right", row)
        self.assertIn("if (selected) FontWeight.SemiBold else FontWeight.Medium", row)
        self.assertIn("if (trailing != null) {", row)
        self.assertNotIn("countColumnWidth", row)
        self.assertIn(".testTag(\"v6-category-row\")", row)
        self.assertIn("TextAlign.Right", row)

    def test_navigation_performance_fixes_are_bounded_and_measured(self) -> None:
        grid = self.read(TV_GRID)
        models = self.read(MODELS)
        smart = self.read(SMART_HOME)
        shell = self.read(MAIN_SHELL)
        self.assertIn("internal class TvCatalogFocusRequesters", grid)
        self.assertIn("fun active(key: String): FocusRequester?", grid)
        self.assertIn("fun register(key: String, requester: FocusRequester)", grid)
        self.assertIn("fun release(key: String, requester: FocusRequester)", grid)
        self.assertIn("val focusRequesters = remember(destination) { TvCatalogFocusRequesters() }", grid)
        self.assertNotIn("List(contentKeys.size) { FocusRequester() }", grid)
        self.assertNotIn("focusRequesters[index]", grid)
        self.assertNotIn("focusRequesters.getOrNull", grid)
        self.assertIn("focusedIndexRef = remember(contentKeys) { intArrayOf(-1) }", grid)
        self.assertIn("focusedKeyRef = remember(destination) { arrayOfNulls<String>(1) }", grid)
        self.assertIn("suspend fun requestAttachedFocus(", grid)
        self.assertIn("canProceed: () -> Boolean = { true }", grid)
        self.assertIn("DisposableEffect(key) {\n                    focusRequesters.register(key, itemRequester)", grid)
        self.assertIn("focusRequesters.release(key, itemRequester)", grid)
        self.assertIn("val onFocusedCard = {\n                    focusMoveState.complete(index)\n                    focusedIndexRef[0] = index\n                    focusedKeyRef[0] = key", grid)

        self.assertIn("val counts: CatalogCategoryCounts", models)
        self.assertIn("val categoryItemCounts: Map<String, Int>", models)
        self.assertIn("internal fun countCatalogFavorites(", models)
        self.assertIn("val visible = if (input.query.isBlank())", models)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "private fun V6PaneContextSurface(")
        self.assertNotIn("deriveCatalogCategoryCounts(", poster)
        self.assertIn("val categoryCounts = model?.counts", poster)
        self.assertIn("val favoriteSnapshot = remember(state.favorites) {", shell)
        self.assertNotIn("homeTvRowRevealLastRowKey", shell)
        self.assertIn("val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->", shell)
        self.assertIn("homeTvRowRevealRequest = HomeTvRowRevealRequest(", shell)
        self.assertIn("homeFocusOwnershipRevision,", shell)
        self.assertIn("homeKeyCache = java.util.IdentityHashMap<ContentItem, String>", smart)
        self.assertIn("fun ContentItem.homeKey(): String", smart)
        self.assertIn("java.util.IdentityHashMap<ContentItem, Int>", smart)
        self.assertIn("keyOf = { it.homeKey() }", smart)
        self.assertIn("remaining.removeAt(bestIndex)", smart)
        self.assertIn("movies.asSequence() + series.asSequence()", smart)
        self.assertIn("private class FeaturedCandidateCollector(", smart)
        self.assertIn("fun retainedEntries(): List<RankedFeatured>", smart)
        self.assertIn("val rankedFallback = (", smart)
        self.assertIn("featuredDiversifyBaseCompare", smart)
        self.assertNotIn("val featuredCategoryCandidates = freshFeaturedState.topByCategory.values", smart)
        self.assertNotIn("insertBounded(categoryEntries, entry, max = 2", smart)
        shell = self.read(MAIN_SHELL)
        self.assertIn("internal fun homeTvRowRevealNeeded(", self.read(REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeHistoryRemoval.kt"))
        self.assertIn("if (homeTvRowRevealNeeded(", shell)
        self.assertIn("val row = info.visibleItemsInfo.firstOrNull { it.key == rowKey }", shell)

    def test_r04k_contract_regression_and_prior_guards_are_preserved(self) -> None:
        contract = self.read(CONTRACT)
        self.assertIn("r04k owner-approved corrections (recorded 2026-12-27", contract)
        for prior in (
            "r04j owner visual-correction round (recorded 2026-12-26",
            "r04j-fix1 owner correction (recorded 2026-12-26",
            "r04i owner correction (recorded 2026-12-26)",
            "r04h owner physical-review corrections (recorded 2026-12-26",
            "r04g owner physical-review corrections (recorded 2026-12-25",
        ):
            self.assertIn(prior, contract)
        for needle in (
            "managementDialogsReserveMeasuredWiderHintStripAndStableReorderWidth",
            "categoryPaneReclaimsRightPaddingAndInternalGapsWithoutChangingGridGeometry",
            "typeAwareDisplayPrefixAddsMovieSeriesCasesWithoutChangingChannelOutput",
            "catalogCountsDeriveWithIndexAndMatchFullScanIncludingOptimisticFavorites",
            "AR-IN-S: Tiger Zinda Hai (2017)",
            "KRD-S: Demon Slayer: Kimetsu no Yaiba",
            "IT: Chapter Two",
            "Mission: Impossible",
            "Tiger Zinda Hai (2017)",
            "Demon Slayer: Kimetsu no Yaiba",
            "اخفاء او اظهار",
        ):
            self.assertIn(needle, self.read(R04K_TEST))
        self.assertTrue(FIX1_TEST.is_file())
        self.assertTrue(R04J_TEST.is_file())
        self.assertTrue((REPO_ROOT / "quality/compatibility-v2/tests/test_v6_horizon_r04j_fix1_contract.py").is_file())


if __name__ == "__main__":
    unittest.main()
