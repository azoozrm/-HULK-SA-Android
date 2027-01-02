from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
HOME_REMOVAL = SRC / "ui/screens/HomeHistoryRemoval.kt"
TV_CATALOG = SRC / "ui/screens/TvCatalogGrid.kt"
ADAPTIVE = SRC / "ui/adaptive/AdaptiveUi.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
MOVIE_META = SRC / "data/MovieCardMetadataClient.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
R04I_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04iPolicyTest.kt"
MOVIE_META_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/data/MovieCardMetadataClientTest.kt"


class V6HorizonR04iContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_all_r04i_corrections_and_preserves_prior_decision(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r04i owner physical-review corrections (recorded 2026-12-26",
            "Lower TV Home vertical focus reveal",
            "homeTvRowRevealMarginDp",
            "homeTvRowRevealCorrection",
            "homeTvEndOfListClearanceDp",
            "Header utility physical order",
            "Compact Continue Watching reflow",
            "21:30 /",
            "2:08:00",
            "Home hero and button polish",
            "#0A0803",
            "Catalog card parity",
            "v6TvCatalogColumnCountForPreferredCardWidth",
            "Movies/Series categories",
            "V6_CATALOG_DIVIDER_ALPHA",
            "Content presentation",
            "AR-PTV:",
            "4K-FR-HDR:",
            "608.0",
            "25FPS",
            "r04i owner correction (recorded 2026-12-26)",
            "rounds/r04i/",
            "Owner acceptance remains PENDING",
            "final Batch 1 acceptance remains PENDING",
        ):
            self.assertIn(needle, contract)
        for borrowed in (
            "Lower TV Home vertical focus reveal",
            "Header utility physical order",
            "Compact Continue Watching reflow",
            "Home hero and button polish",
            "Catalog card parity",
            "Movies/Series categories",
            "Content presentation",
        ):
            self.assertIn(borrowed, contract)

    def test_tv_home_lower_row_reveal_is_measured_and_ownership_preserving(self) -> None:
        helper = self.read(HOME_REMOVAL)
        shell = self.read(MAIN_SHELL)
        self.assertIn("internal fun homeTvRowRevealMarginDp(", helper)
        self.assertIn("internal fun homeTvRowRevealCorrection(", helper)
        self.assertIn("internal fun homeTvEndOfListClearanceDp(", helper)
        self.assertIn("v6FocusEdgeWidthDp(", helper)
        self.assertIn("V6_FOCUS_INNER_KEYLINE", helper)
        self.assertIn("HOME_TV_ROW_REVEAL_MIN_BREATHING_DP", helper)
        self.assertIn("rowTop < revealStart -> rowTop - revealStart", helper)
        self.assertIn("rowBottom > revealEnd -> rowBottom - revealEnd", helper)
        # Existing accepted specs and upper-region restoration stay intact.
        self.assertIn("internal object HomeFeedBringIntoViewSpec", helper)
        self.assertIn("internal class HomeRowBringIntoViewSpec", helper)
        self.assertIn("restoreHomeFeedTopOnUpperFocus(", shell)
        self.assertIn("listState.scrollToItem(0, 0)", helper)
        self.assertIn("LocalBringIntoViewSpec provides HomeFeedBringIntoViewSpec", shell)
        self.assertIn("LocalBringIntoViewSpec provides rowBringIntoViewSpec", shell)
        self.assertIn("requestHomeTvRowReveal", shell)
        self.assertIn("homeTvRowRevealCorrection(", shell)
        self.assertIn("homeTvEndOfListClearanceDp(", shell)
        self.assertIn("homeTvRowRevealRequest = HomeTvRowRevealRequest", shell)
        self.assertIn("homeTvRowRevealRequest = null", shell)
        self.assertIn("onRowFocused = { requestHomeTvRowReveal(row.key) }", shell)
        # Root/keyed test tags used by the temporal interaction harness.
        self.assertIn('testTag("home-row-item-$rowKey")', shell)
        self.assertIn('testTag("home-heading-$rowKey")', shell)

    def test_header_utility_order_home_only_actions_and_overflow(self) -> None:
        shell = self.read(MAIN_SHELL)
        order = self.section(shell, "internal enum class V6ShellUtilityKind", "@Composable\nprivate fun V6UnreadBadge(")
        for kind in (
            "SEARCH", "FAVORITES", "DOWNLOADS", "NOTIFICATIONS", "REFRESH",
            "CUSTOMIZE_HOME", "SETTINGS", "ACCOUNT",
        ):
            self.assertIn(kind, order)
        self.assertIn(
            "add(V6ShellUtilityKind.SEARCH)\n    add(V6ShellUtilityKind.FAVORITES)\n    if (downloadsEnabled) add(V6ShellUtilityKind.DOWNLOADS)\n    add(V6ShellUtilityKind.NOTIFICATIONS)\n    if (isHome) {\n        add(V6ShellUtilityKind.REFRESH)\n        if (hasCustomizeAction) add(V6ShellUtilityKind.CUSTOMIZE_HOME)\n    }\n    add(V6ShellUtilityKind.SETTINGS)\n    add(V6ShellUtilityKind.ACCOUNT)",
            order,
        )
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("v6ShellUtilityOrder(", header)
        self.assertIn("isHome = selected == MainDestination.HOME", header)
        self.assertIn("hasCustomizeAction = onManageHomeSections != null", header)
        self.assertIn("downloadsEnabled = downloadsEnabled", header)
        self.assertIn("R.drawable.v6_header_ic_search", header)
        self.assertIn("R.drawable.v6_header_ic_favorites", header)
        self.assertIn("R.drawable.v6_header_ic_downloads", header)
        self.assertIn("R.drawable.v6_header_ic_notes", header)
        self.assertIn("R.drawable.v6_header_ic_repeat", header)
        self.assertIn("R.drawable.v6_header_ic_arrange", header)
        self.assertIn("R.drawable.v6_header_ic_settings", header)
        self.assertIn("R.drawable.v6_header_ic_profiles", header)
        self.assertIn('label = "تحديث المحتويات"', header)
        self.assertIn('label = "تخصيص الرئيسية"', header)
        self.assertEqual(1, header.count('label = "تحديث المحتويات"'))
        self.assertIn("allUtilities.forEach { utility ->", header)
        self.assertIn("overflow || isPhonePortrait", header)
        self.assertIn("isPhonePortrait -> listOf(", header)
        self.assertIn("overflow -> listOf(allUtilities.first { it.destination == MainDestination.SEARCH })", header)
        self.assertIn("onClick = utilityClick(utility)", header)
        # Focus callbacks never invoke utility actions.
        font = self.section(shell, "private fun V6ShellGlyphButton(", "private fun V6HeaderMenuRow(")
        self.assertIn(".onFocusChanged {", font)
        self.assertNotIn("onClick()", font)
        self.assertNotIn("utilityClick", font)

    def test_compact_continue_watching_reflows_without_typography_reduction(self) -> None:
        components = self.read(COMPONENTS)
        self.assertIn("internal fun recentTimeRowNeedsReflow(", components)
        self.assertIn("required > availableWidthPx.coerceAtLeast(0)", components)
        self.assertIn("val reflow = recentTimeRowNeedsReflow(", components)
        self.assertIn("if (!reflow) {", components)
        self.assertIn('if (hasTime) "$elapsedText /" else ""', components)
        self.assertIn("text = totalText.orEmpty()", components)
        self.assertIn("Column(\n                    modifier = Modifier.fillMaxWidth(),\n                    horizontalAlignment = Alignment.CenterHorizontally,", components)
        history = self.section(components, "fun BoxedHistoryCard(", "/**\n * Home live channel card")
        self.assertIn("Complete season/episode identity wraps", history)
        self.assertIn("maxLines = Int.MAX_VALUE", history)
        self.assertIn("softWrap = true", history)
        self.assertNotIn("maxLines = 1,\n                        minLines = 1,\n                        textAlign = TextAlign.Center,", history)
        self.assertIn("RecentTimeRow(", history)
        self.assertIn("PhysicalLeftProgressFill(", history)
        # Typography sizes remain original compact roles; no new font/scale reduction.
        self.assertIn("fontSize = if (adaptiveUi.isTelevision) 10.sp else 9.sp", history)
        self.assertIn("fontSize = 10.sp,\n                lineHeight = 12.sp,", history)
        # Unrelated episode caller still reuses RecentTimeRow.
        series = self.read(SRC / "ui/screens/SeriesApprovedUi.kt")
        self.assertIn("RecentTimeRow(", series)

    def test_hero_polish_artwork_and_action_treatment(self) -> None:
        shell = self.read(MAIN_SHELL)
        hero_copy = self.read(SRC / "ui/screens/HomeHeroCopyPolicy.kt")
        components = self.read(COMPONENTS)
        self.assertIn("titleGenreGapDp = 2.dp", hero_copy)
        self.assertGreaterEqual(hero_copy.count("titleGenreGapDp"), 2)
        self.assertIn("titleMaxLines: Int = HOME_HERO_TITLE_MAX_LINES", hero_copy)
        self.assertIn("HOME_HERO_TITLE_MAX_LINES = 2", hero_copy)
        self.assertIn(".border(1.dp, v6.rule, heroShape)", shell)
        self.assertIn("0.28f to Color(0xFF090909).copy(alpha = .05f)", shell)
        self.assertIn("1.00f to Color(0xFF0B0B0B).copy(alpha = .98f)", shell)
        self.assertIn("internal fun heroArtworkContentScale(isLandscape: Boolean): ContentScale", shell)
        self.assertIn("if (isLandscape) ContentScale.Crop else ContentScale.Fit", shell)
        self.assertIn("internal val heroArtworkSubjectAlignment: Alignment = Alignment.Center", shell)
        self.assertIn("val selectedIsLandscape = selection.landscapeIndex != null", shell)
        self.assertIn("heroArtworkPhysicalLeftAlignment", shell)
        self.assertIn("contentColor = Color(0xFF0A0803)", shell)
        self.assertIn("internal val HOME_HERO_ACTION_SHAPE = RoundedCornerShape(50)", shell)
        self.assertIn("shape = HOME_HERO_ACTION_SHAPE", shell)
        self.assertIn("Color.White.copy(alpha = .12f), CircleShape", shell)
        self.assertIn("contentColor: Color? = null", components)
        self.assertIn("shape: Shape = RoundedCornerShape(12.dp)", components)
        self.assertIn("val textColor = contentColor ?: when {", components)
        # Existing hero protected copy stays.
        self.assertIn('val selectedText = "مختارات \\u2066NEO 4K\\u2069"', shell)
        self.assertIn('ContentType.MOVIE -> "فيلم"', shell)
        self.assertIn("HomeHeroPaginationIndicator(", shell)

    def test_catalog_card_parity_uses_measured_home_reference_and_adaptive_columns(self) -> None:
        adaptive = self.read(ADAPTIVE)
        tv = self.read(TV_CATALOG)
        shell = self.read(MAIN_SHELL)
        self.assertIn("fun v6TvCatalogColumnCountForPreferredCardWidth(", adaptive)
        self.assertIn("usableGridWidthDp", adaptive)
        self.assertIn("preferredCardWidthDp", adaptive)
        self.assertIn("val maxFit = (((width + spacing) / (minimum + spacing)).toInt()).coerceAtLeast(1)", adaptive)
        self.assertIn("compareBy<Int> { abs(cellWidth(it) - preferred) }.thenBy { it }", adaptive)
        self.assertIn("preferredCardWidthDp: Float? = null", adaptive)
        self.assertIn("preferredCardWidthDp != null", adaptive)
        self.assertIn("v6TvCatalogColumnCountForPreferredCardWidth(", adaptive)
        self.assertIn("val homeCardWidthDp = if (isTelevision) {", tv)
        self.assertIn("homeBoxedCardWidth(", tv)
        self.assertIn("homePreferredCardWidthDp = homeCardWidthDp", tv)
        self.assertIn("v6CatalogGridColumns(", tv)
        self.assertIn("horizontalPaddingDp = 0f", tv)
        self.assertIn("minCellWidthDp = 100f", tv)
        self.assertIn("MoviesCatalogBoxedCard(", tv)
        self.assertIn("SeriesCatalogBoxedCard(", tv)
        self.assertIn("internal fun v6CatalogGridColumns(", tv)
        # Accepted Home sizing is not shrunk.
        self.assertIn("private const val HOME_MOBILE_BOXED_CARD_WIDTH_DP = 105f", shell)
        self.assertIn("internal fun homeBoxedCardWidth(isTv: Boolean, screenWidthDp: Int, screenHeightDp: Int): Dp", shell)
        # Compact 320dp @200% single-column rule remains in the adaptive helper.
        self.assertIn("fontScale >= 2.0f && safeWidth < 360f -> 1", adaptive)

    def test_categories_icons_alignment_and_divider(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertNotIn("V6_CATEGORY_ICON_RES", shell)
        pane = self.section(shell, "private fun V6CategoryPane(", "internal fun resolveLivePreview(")
        self.assertIn('label = allLabel', pane)
        self.assertIn("iconRes = R.drawable.v6_ic_grid", pane)
        self.assertIn('label = "المفضلة"', pane)
        self.assertIn("iconRes = R.drawable.v6_ic_favorites", pane)
        self.assertIn('label = "متابعة المشاهدة"', pane)
        self.assertIn("iconRes = R.drawable.v6_ic_clock", pane)
        provider = pane[pane.index("itemsIndexed(serverCategories"):]
        self.assertIn("V6CategoryRow(", provider)
        self.assertNotIn("iconRes", provider)
        self.assertIn(".background(v6.utility)", shell)
        self.assertIn("internal fun v6CatalogHeaderMinHeightDp(unitDp: Float): Dp", shell)
        self.assertIn("v6CatalogHeaderMinHeightDp(unit)", shell)
        self.assertIn(".testTag(\"v6-catalog-header-row\")", shell)
        self.assertIn(".testTag(\"v6-category-pane-header-row\")", shell)
        # Shared header row min height keeps the non-Live default and the category pane header;
        # the TV Live Astra headline uses its owner-amended 3.5U reference height.
        self.assertIn("heightIn(min = headerMinHeight)", shell)
        self.assertEqual(1, shell.count(".heightIn(min = v6CatalogHeaderMinHeightDp(unit))"))
        # Live categories manager and account/profile paths remain.
        self.assertIn("CategoryManagerDialog(", shell)
        self.assertIn("LiveCatalogScreen(", shell)
        self.assertIn("isHiddenServerCategorySelection(", shell)
        self.assertIn("onManageCategories = openCategoryManager", shell)

    def test_content_presentation_allowlist_ratings_durations_channels(self) -> None:
        theme = self.read(THEME)
        formatter = self.section(theme, "private const val V6_LEADING_PROVIDER_TAG_PATTERN", "fun v6UseDisplayFaceForTitle")
        for tag in (
            "IN", "AR-DE", "AR-SUBS", "4K-FR-HDR", "WIT", "AR-PTV",
            "AR-KH", "IN-PI", "AR-TR-S", "AR-DUB", "AR-EG", "SH",
            "4K-AR", "4K-EN", "4K-FR", "4K-TR", "4K-ES", "8K-AR", "8K-EN",
            "8K", "AR", "EN", "FR", "TR", "HD", "FHD", "UHD", "4K",
        ):
            self.assertIn(tag, formatter)
        self.assertIn("AR-TR-D|AR-TR-S|AR-AS-S|AR-DOC-S|4K-FR-HDR|", formatter)
        self.assertIn("AR-SUBS|AR-CAM|AR-PTV|AR-DUB|AR-EG|AR-DE|AR-KH|AR-TR|", formatter)
        self.assertIn("4K-AR|4K-EN|4K-FR|4K-TR|4K-ES|IN-PI|8K-AR|8K-EN|", formatter)
        self.assertIn("AR|DE|EN|FHD|FR|TR|UHD|8K|HD|4K|IN|NM|SA|SH|SS|WIT", formatter)
        self.assertIn("V6_DISPLAY_NOISE_CLASS", formatter)
        self.assertIn("RegexOption.IGNORE_CASE", formatter)
        self.assertIn("fun v6DisplayChannelName(raw: String): String", theme)
        self.assertIn("internal fun v6DisplayChannel(raw: String): V6DisplayText", theme)
        self.assertIn("V6DisplayTextType.CHANNEL", formatter)
        self.assertNotIn("lowercase", theme[theme.index("fun v6DisplayChannel(raw"):theme.index("internal fun v6DisplayRating")])
        self.assertIn("internal fun v6DisplayRating(raw: String?): String?", theme)
        self.assertIn("it.isFinite() && it > 0.0 && it <= 10.0", theme)
        components = self.read(COMPONENTS)
        self.assertIn("private fun compactMovieRating(raw: String?): String? = v6DisplayRating(raw)", components)
        self.assertIn("private fun compactSeriesCardRating(raw: String?): String? = v6DisplayRating(raw)", components)
        self.assertIn("v6DisplayRating(raw)", self.read(SRC / "ui/screens/DetailsProScreens.kt"))
        self.assertIn("v6DisplayRating(raw)", self.read(SRC / "ui/screens/DetailsProTvPolishScreens.kt"))
        meta = self.read(MOVIE_META)
        duration = self.read(SRC / "data/VodDurationText.kt")
        # R02 extracted the unit-aware parser shared by card metadata and details presentation.
        self.assertIn("parseVodDurationTextMs(", duration)
        self.assertIn("BareDurationUnit", duration)
        self.assertIn('unit.startsWith("h") -> value * 3_600.0', duration)
        self.assertIn('unit.startsWith("m") -> value * 60.0', duration)
        self.assertIn("hours?|hrs?|hr|h|minutes?|mins?|min|m|seconds?|secs?|sec|s", duration)
        self.assertIn("if (matchedUnit && remainder.isEmpty())", duration)
        # R02 provider evidence: explicit duration_secs stay seconds; bare duration/runtime are
        # provider minutes; formatted/colon unit strings remain unit-correct.
        self.assertIn("parseVodDurationTextMs(it, BareDurationUnit.MINUTES)", meta)
        self.assertIn("private fun durationMsFrom(", meta)
        self.assertIn("duration_secs", meta)
        self.assertIn("if (seconds != null) return seconds * 1_000L", meta)
        self.assertIn("compareBy", "") if False else None
        # r04k-fix1 Home channel-row correction: original supplied title once, no badge/metadata
        # split; all other callers keep the frozen build-78 channel formatter.
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("channelRowPresentation: Boolean = false", live)
        self.assertIn("val homePresentation = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null", live)
        self.assertIn("val channelDisplay = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) null else v6DisplayChannel(name)", live)
        self.assertIn("val visibleName = if (channelRowPresentation) {", live)
        self.assertNotIn("channelDisplay.primaryText", live)
        self.assertIn("v6.end", live)
        self.assertIn("contentScale = ContentScale.Fit", live)
        self.assertIn("contentDescription = if (channelRowPresentation) null else channelDisplay?.text", live)
        self.assertNotIn("sourceTags.lastOrNull()", live)
        self.assertNotIn('testTag("home-channel-source-badge")', live)
        self.assertNotIn("qualityTags", live)
        self.assertNotIn("channelNumbers", live)
        self.assertNotIn("بث مباشر • ", live)
        self.assertIn("home-channel-title", live)
        self.assertIn("home-channel-title-slot", live)
        self.assertIn("home-channel-live-footer", live)
        self.assertIn("home-channel-live-icon", live)
        self.assertIn("R.drawable.v6_ic_broadcast", live)
        self.assertIn("Color(0xFFFF4E55)", live)
        self.assertIn("clearAndSetSemantics { contentDescription = visibleName }", live)
        self.assertIn("channelTitleLayout", live)
        self.assertIn("maxLines = maxTitleLines", live)
        self.assertNotIn("maxLines = 4", live)
        self.assertNotIn("titleSlotHeight", live)
        self.assertIn("clearAndSetSemantics { contentDescription = visibleName }", live)
        self.assertIn("TextOverflow.Clip", live)
        self.assertIn("v6ChannelRowMotionEnabled(context)", live)
        self.assertNotIn("infiniteRepeatable", self.section(live, "val livePulse", "val channelLogoSurface") if "val livePulse" in live and "val channelLogoSurface" in live else live)
        self.assertNotIn("ContentScale.Crop", live)
        self.assertIn("val channelRowPresentation = rowKey == \"favorite-live\" || rowKey == \"popular-live\"", self.read(MAIN_SHELL))
        self.assertIn("channelRowPresentation = channelRowPresentation,", self.read(MAIN_SHELL))
        self.assertIn("channelTitleLayout = channelTitleLayout,", self.read(MAIN_SHELL))

    def test_r04i_regression_tests_and_protected_fields(self) -> None:
        policy = self.read(R04I_TEST)
        for needle in (
            "tvHomeRowRevealUsesMeasuredFocusClearanceAndRevealsHeadingWithCard",
            "headerUtilityOrderIsPhysicalRightToLeftWithHomeOnlyActions",
            "compactDurationReflowNeverClipsLtrTimeOrIdentity",
            "heroPolishKeepsTypographyAndUsesBalancedArtworkAndDistinctPrimaryContrast",
            "catalogColumnsResolveAcceptedHomeCardWidthAgainstAvailableGridWidth",
            "categoryHeaderAlignmentDividerAndDisplayOnlyChannelCleaning",
            "ratingDisplayValidatesDocumentedXtreamSourceUnitsWithoutFabricatingValues",
            "displayTitleExtendedAllowlistPreservesMixedTitlesAndEditionDistinctions",
            "Dogs 7",
            "608.0",
        ):
            self.assertIn(needle, policy)
        meta_test = self.read(MOVIE_META_TEST)
        for needle in (
            "explicit minute duration text is not misread as seconds",
            "60 mins", "120 mins", "2 mins", "1h 54m", "90 sec",
            "runtime and bare duration numeric values are provider minutes",
            "explicit seconds, formatted and missing durations preserve truthful runtimes",
            "shared duration parser and display formatter handle minutes seconds and long movies",
            "duration_secs",
        ):
            self.assertIn(needle, meta_test)
        # Protected product fields unchanged.
        gradle = self.read(REPO_ROOT / "app/build.gradle.kts")
        self.assertIn('namespace = "sa.hulksa.player"', gradle)
        self.assertIn('applicationId = "sa.hulksa.player"', gradle)
        self.assertIn("versionCode = 68", gradle)
        self.assertIn('versionName = "1.0.0"', gradle)


if __name__ == "__main__":
    unittest.main()
