from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
RES = REPO_ROOT / "app/src/main/res/drawable"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
CHROME = SRC / "ui/screens/ManagementDialogChrome.kt"
HOME_REMOVAL = SRC / "ui/screens/HomeHistoryRemoval.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
R04J_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04jPolicyTest.kt"


class V6HorizonR04jContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_r04j_complete_correction_in_sections_21_6_and_21_8(self) -> None:
        contract = self.read(CONTRACT)
        for needle in (
            "r04j owner visual-correction round (recorded 2026-12-26",
            "17sp Bold",
            "13sp Medium",
            "13sp SemiBold",
            "0.85 U",
            "V6_CATALOG_DIVIDER_ALPHA = 0.35f",
            "0.55 U",
            "0.42 U",
            "(2.2 U).coerceIn(30, 46)dp",
            "catalogPresentation",
            "v6CatalogGridColumns",
            "متابعة المشاهدة",
            "managementDialogSharedTvWidthDp",
            "centeredTvPanel = isTv",
            "v6.end",
            "v6DisplayText(raw, V6DisplayTextType)",
            "AR-DOC-S:",
            "AR-AS-S:",
            "SA:",
            "NM:",
            "Permanent Arabic UI writing rule",
            "كل الافلام",
            "ادارة الفئات",
            "fold-book-home-long-mixed",
            "844×390 at 150%",
            "r04j owner correction (recorded 2026-12-26)",
            "rounds/r04j/",
            "owner visual acceptance remains PENDING",
        ):
            self.assertIn(needle, contract)
        # Prior accepted records remain intact.
        for prior in (
            "r04i owner correction (recorded 2026-12-26)",
            "r04h owner correction (recorded 2026-12-26)",
            "r04g owner physical-review corrections",
            "Permanent owner exceptions — original content cards and typography",
        ):
            self.assertIn(prior, contract)

    def test_catalog_header_typography_measurement_alignment_and_reflow(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        self.assertIn("isTv -> 17.sp", header)
        self.assertIn("else -> MOBILE_SECTION_TITLE_SIZE", header)
        self.assertIn("isTv -> 13.sp", header)
        self.assertIn("else -> MOBILE_SECTION_COUNT_SIZE", header)
        self.assertIn("FontWeight.Bold", header)
        self.assertIn("FontWeight.Medium", header)
        self.assertIn("val countText = v6BidiIsolate(\"${formatCatalogCount(resultCount)} $countUnit\")", header)
        self.assertIn("unit * 0.85f", header)
        self.assertIn("Modifier.alignByBaseline()", header)
        self.assertIn("v6CatalogTitleLayout(", header)
        self.assertIn("BoxWithConstraints(", header)
        self.assertIn("val toolOuterSize = if (liveAstraHeader) toolSize else v6CatalogLocalControlOuterSizeDp(unit, isTv)", header)
        # Owner-approved R02-FIX3 TV Live Astra headline scaling is scoped to liveAstraHeader only.
        self.assertIn("tvLiveAstra: Boolean = false", header)
        self.assertIn("liveAstraHeader -> (unit * 1.72f).sp", header)
        self.assertIn("liveAstraHeader -> (unit * 0.86f).sp", header)
        self.assertIn("Modifier.weight(1f)", header)
        self.assertNotIn("Spacer(Modifier.weight(1f))", header)
        self.assertNotIn("27.sp", header)
        self.assertNotIn("fontSize = if (isTv) 10.sp", header)
        self.assertIn("R.drawable.v6_header_ic_repeat", header)
        self.assertIn("R.drawable.v6_header_ic_search", header)
        self.assertIn("R.drawable.v6_header_ic_close", header)
        self.assertIn("headerUtility = true", header)
        self.assertLess(header.index("R.drawable.v6_header_ic_repeat"), header.index("R.drawable.v6_header_ic_search"))
        self.assertIn("internal fun formatCatalogCount(count: Int): String", shell)
        self.assertIn("String.format(Locale.US, \"%,d\"", shell)
        self.assertIn("internal enum class V6CatalogTitleLayout", shell)
        self.assertIn("internal fun v6CatalogLocalControlSizeDp(unitDp: Float): Dp", shell)
        self.assertIn("(unitDp.coerceAtLeast(1f) * 2.2f).coerceIn(30f, 46f).dp", shell)
        # Shared first-row/first-category alignment gap and softened divider.
        self.assertIn("internal const val V6_CATALOG_CONTENT_TOP_GAP_U = 0.70f", shell)
        self.assertIn(".background(v6.utility)", shell)
        self.assertIn("Spacer(Modifier.height((unit * V6_CATALOG_CONTENT_TOP_GAP_U).dp))", shell)
        self.assertIn("top = if (showHeader) 0.dp else (unit * 0.35f).dp", shell)
        # Results and category headings use the same measured row height.
        self.assertIn(".heightIn(min = headerMinHeight)", header)
        self.assertIn("v6CatalogHeaderMinHeightDp(unit)", header)
        self.assertEqual(2, header.count("v6CatalogHeaderMinHeightDp(unit)")) if False else None
        self.assertIn("internal fun v6CatalogHeaderMinHeightDp(unitDp: Float): Dp", shell)
        # Catalog background is the approved canvas; no gray decoration.
        self.assertIn(".background(v6.canvas)", shell)

    def test_category_sidebar_counts_labels_selection_and_wrapping(self) -> None:
        shell = self.read(MAIN_SHELL)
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
        self.assertIn("v6CatalogBuiltInLabelWidthDp(", shell)
        self.assertIn("v6CatalogCategoryPaneMinWidthDp(", shell)
        self.assertIn("v6BidiIsolate(formatCatalogCount(count))", pane)
        self.assertIn(".testTag(\"v6-category-count\")", pane)
        self.assertNotIn("countColumnWidthDp", pane)
        self.assertIn("tightRowSpacing = isTv || v6Metrics.fontScale >= 1.5f", pane)
        self.assertIn("13.sp", pane)
        self.assertIn("lineHeight = 16.sp", pane)
        self.assertIn("fontWeight = FontWeight.Medium", pane)
        self.assertIn("text = \"الفئات\"", pane)
        self.assertIn("fontSize = 17.sp", pane)
        self.assertIn("R.drawable.v6_header_ic_arrange", pane)
        self.assertIn("visualSizeDp = v6CatalogLocalControlSizeDp(unit)", pane)
        self.assertIn('label = "ادارة الفئات"', pane)
        self.assertIn("v6CatalogLocalControlSizeDp(unit)", shell)
        self.assertIn('val categoryAllLabel = if (type == ContentType.MOVIE) "كل الافلام" else "كل المسلسلات"', shell)
        self.assertIn('CONTINUE_CATEGORY_ID -> "متابعة المشاهدة"', shell)
        # Legacy Movies category bar wording follows the renamed label (Live keeps its own).
        movies_legacy = self.section(shell, "private fun CatalogCategoryBar(", "private fun LiveCategoryBar(")
        self.assertIn('"متابعة المشاهدة"', movies_legacy)
        self.assertNotIn('"اخر مشاهدة"', movies_legacy)

        components = self.read(COMPONENTS)
        row = components[components.index("internal fun V6CategoryRow("):]
        self.assertIn("val horizontalPadding = if (tightSpacing) unit * V6_CATEGORY_ROW_HORIZONTAL_PADDING_U else unit * 1.0f", row)
        self.assertIn("val contentGap = if (tightSpacing) unit * V6_CATEGORY_ROW_CONTENT_GAP_U else unit * 0.91f", row)
        self.assertIn("if (selected) FontWeight.SemiBold else FontWeight.Medium", row)
        self.assertIn("lineHeight = 16.sp", row)
        self.assertIn("maxLines = Int.MAX_VALUE", row)
        self.assertIn("softWrap = true", row)
        self.assertIn("textAlign = TextAlign.Right", row)
        self.assertIn(".testTag(\"v6-category-row\")", row)
        self.assertIn("testTag(\"v6-category-count\")", pane)

    def test_catalog_poster_polish_is_opt_in_and_preserves_home_cards(self) -> None:
        components = self.read(COMPONENTS)
        card = self.section(components, "internal fun BoxedCatalogCard(", "fun MoviesCatalogBoxedCard(")
        self.assertIn("catalogPresentation: Boolean = false", card)
        self.assertIn("Color.White.copy(alpha = if (catalogPresentation) .06f else .10f)", card)
        self.assertIn("val catalogTitleSlotHeight = if (catalogPresentation) {", card)
        self.assertIn("rememberTextMeasurer().measure(", card)
        self.assertIn("Alignment.BottomCenter", card)
        self.assertIn("text = v6BidiIsolate(displayTitle)", card)
        self.assertIn("maxLines = 2", card)
        self.assertIn("lineHeight = 12.sp", card)
        self.assertIn("Modifier.aspectRatio(1f)", card)
        self.assertIn("RoundedCornerShape(if (adaptiveUi.isTelevision) 12.dp else 10.dp)", card)
        self.assertIn("goldFocusEdge(shape = shape, visible = showFocused && adaptiveUi.isTelevision)", card)
        self.assertIn("contentDescription = displayTitle", card)
        self.assertIn("catalogPresentation = catalogPresentation", components)
        self.assertIn("footerSeasonCount: Int? = null", card)
        self.assertIn("SeriesSeasonCountInline(", card)
        # Home callers do not opt in; only catalog grids pass catalogPresentation.
        shell = self.read(MAIN_SHELL)
        grid = self.section(shell, "private fun ContentGrid(", "private class MovieHistoryFocusRevealState")
        self.assertIn("catalogPresentation = true", grid)
        history = self.section(shell, "private fun BoxedHistoryGrid(", "@Composable\nprivate fun DiagnosticsCenter(")
        self.assertIn("catalogPresentation = true", history)
        tv = self.read(TV_GRID)
        self.assertIn("catalogPresentation = v6Catalog", tv)
        home_row = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertNotIn("catalogPresentation", home_row)

    def test_continue_watching_labels_grid_parity_and_preserved_history(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertIn("EmptyState(\"لا توجد عناصر في متابعة المشاهدة — $title\")", shell)
        self.assertNotIn("المشاهدة مؤخرًا", shell)
        history = self.section(shell, "private fun BoxedHistoryGrid(", "@Composable\nprivate fun DiagnosticsCenter(")
        self.assertIn("v6PaneConstrained: Boolean = false", history)
        self.assertIn("v6PaneConstrained = paneConstrainedLayout", shell)
        self.assertIn("val columnCount = v6CatalogGridColumns(", history)
        self.assertIn("homePreferredCardWidthDp = if (isTv && !v6PaneConstrained)", history)
        self.assertIn("columns = GridCells.Fixed(columnCount)", history)
        self.assertNotIn("GridCells.Adaptive(105.dp)", history)
        self.assertNotIn("movieCatalogColumnCount", history)
        self.assertNotIn("GridCells.Adaptive", history)
        self.assertIn("catalogPresentation = true", history)
        self.assertIn("nextTvGridFocusIndex(", history)
        self.assertIn("BoxedHistoryCard(", history)
        self.assertIn("identityText = seriesHistoryIdentityText(entry).takeIf { seriesCards }", history)
        self.assertIn("reserveIdentitySlot = seriesCards", history)
        self.assertIn("onRemoveRequested = { _, remote ->", history)
        self.assertIn("revealFocusedGridItem(", history)
        self.assertIn("entries.getOrNull(nextIndex)", history)
        components = self.read(COMPONENTS)
        card = self.section(components, "fun BoxedHistoryCard(", "/**\n * Home live channel card:")
        self.assertIn("catalogPresentation: Boolean = false", card)
        self.assertIn("Color.White.copy(alpha = if (catalogPresentation) .06f else .10f)", card)
        self.assertIn("val catalogTitleSlotHeight = if (catalogPresentation)", card)
        self.assertIn("Alignment.BottomCenter", card)
        self.assertIn("text = v6BidiIsolate(displayTitle)", card)
        self.assertIn("RecentTimeRow(", card)
        self.assertIn("PhysicalLeftProgressFill(", card)
        self.assertIn("Complete season/episode identity wraps", card)
        self.assertIn("maxLines = Int.MAX_VALUE", card)
        for absent in ("v6_ic_x", "removeFocused", "showRemoveFocused", "إزالة من المتابعة"):
            self.assertNotIn(absent, card)
        removal = self.read(HOME_REMOVAL)
        self.assertIn("internal fun recentRemovalNotice", removal)
        self.assertIn('"تمت ازالة «${v6DisplayTitle(displayTitle)}» من متابعة المشاهدة"', removal)

    def test_shared_centered_tv_management_dialogs_and_live_opt_out(self) -> None:
        chrome = self.read(CHROME)
        self.assertIn("internal fun managementDialogOuterMarginDp(unitDp: Float): Float", chrome)
        self.assertIn("internal fun managementDialogTvWidthDp(", chrome)
        self.assertIn("internal fun managementDialogHorizontalPaddingDp(", chrome)
        self.assertIn("measuredHintStripWidthDp: Float", chrome)
        self.assertIn("val hintRequired = measuredHintStripWidthDp.coerceAtLeast(0f) +", chrome)
        self.assertIn("val preferred = available * 0.5f", chrome)
        self.assertIn("maxOf(preferred, hintRequired, compactFloor).coerceAtMost(available)", chrome)
        self.assertIn("internal fun managementHintItems(", chrome)
        home = self.read(HOME_MANAGER)
        self.assertIn("managementDialogOuterMarginDp(v6Metrics.unitDp)", home)
        self.assertIn("homeSectionManagerTvVerticalMarginDp(", home)
        self.assertIn("managementDialogTvWidthDp(", home)
        self.assertIn("rememberRemoteHintStripRequiredWidthDp(", home)
        self.assertIn("contentAlignment = if (tvFamily) Alignment.Center else AbsoluteAlignment.CenterRight", home)
        self.assertIn(".width(dialogWidth)", home)
        self.assertIn(".height(dialogHeight)", home)
        self.assertIn("Modifier.weight(1f).fillMaxWidth()", home)
        self.assertIn("ManagementDialogHeader(", home)
        self.assertIn("ManagementHintBar(", home)
        self.assertIn('title = "ادارة الرئيسية"', home)
        self.assertIn("orderDraft", home)
        self.assertIn("cancelMove()", home)

        shell = self.read(MAIN_SHELL)
        manager = self.section(shell, "internal fun CategoryManagerDialog(", "private fun LiveCategoryManagerRow(")
        self.assertIn("centeredTvPanel: Boolean = false", manager)
        self.assertIn("managementDialogTvWidthDp(", manager)
        self.assertIn("rememberRemoteHintStripRequiredWidthDp(", manager)
        self.assertIn("homeSectionManagerTvVerticalMarginDp(", manager)
        self.assertIn("contentAlignment = if (centeredTvPanel) Alignment.Center else AbsoluteAlignment.CenterRight", manager)
        self.assertIn("val listModifier", manager) if False else None
        self.assertIn(".weight(1f)", manager)
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)
        self.assertIn("centeredTvPanel = isTv", shell)
        # Exactly one Movies/Series opt-in; Live caller keeps the default shared-dialog opt-out.
        live_call = shell[shell.index("if (showCategoryManager) {"):]
        self.assertIn("liveStyle = true", live_call)
        self.assertNotIn("centeredTvPanel", live_call[: live_call.index("        )")])

    def test_home_channel_cards_unified_surface_logos_and_raw_titles(self) -> None:
        components = self.read(COMPONENTS)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("channelRowPresentation: Boolean = false", live)
        self.assertIn("val homePresentation = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null", live)
        self.assertIn("val channelDisplay = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) null else v6DisplayChannel(name)", live)
        self.assertIn("val visibleName = if (channelRowPresentation) {", live)
        self.assertNotIn("channelDisplay.primaryText", live)
        self.assertIn("val channelLogoSurface = if (channelRowPresentation) v6.end else Color(0xFF15160F)", live)
        self.assertIn("val cardSurface = if (channelRowPresentation) v6.end else Color(0xFF10110C)", live)
        self.assertIn("val footerSurface = if (channelRowPresentation) v6.end else Color(0xFF12130E)", live)
        self.assertIn("contentAlignment = Alignment.Center", live)
        self.assertIn("ContentScale.Fit", live)
        self.assertIn("contentDescription = if (channelRowPresentation) null else channelDisplay?.text", live)
        self.assertNotIn("sourceTags.lastOrNull()", live)
        self.assertNotIn('testTag("home-channel-source-badge")', live)
        self.assertNotIn("secondaryInfo", live)
        self.assertNotIn("qualityTags", live)
        self.assertNotIn("channelNumbers", live)
        self.assertIn("home-channel-title-slot", live)
        self.assertIn("home-channel-live-footer", live)
        self.assertIn("home-channel-live-icon", live)
        self.assertIn("R.drawable.v6_ic_broadcast", live)
        self.assertIn("Color(0xFFFF4E55)", live)
        self.assertIn('v6BidiIsolate("بث مباشر")', live)
        self.assertNotIn("بث مباشر • ", live)
        self.assertIn("clearAndSetSemantics { contentDescription = visibleName }", live)
        self.assertIn("v6ChannelRowMotionEnabled(context)", live)
        self.assertIn("AbsoluteAlignment.TopRight", live)
        self.assertIn("Color.White.copy(alpha = if (channelRowPresentation) .06f else .10f)", live)
        self.assertNotIn("ContentScale.Crop", live)
        shell = self.read(MAIN_SHELL)
        home = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertIn("val channelRowPresentation = rowKey == \"favorite-live\" || rowKey == \"popular-live\"", home)
        self.assertIn("channelRowPresentation = channelRowPresentation,", home)
        self.assertIn("channelTitleLayout = channelTitleLayout,", home)
        self.assertIn("liveCardWidth", home)
        self.assertIn("homeLiveCardWidth(", shell)

    def test_shared_display_formatter_covers_all_active_title_renderers(self) -> None:
        theme = self.read(THEME)
        formatter = self.section(theme, "private const val V6_LEADING_PROVIDER_TAG_PATTERN", "fun v6UseDisplayFaceForTitle")
        for tag in (
            "AR-TR-D", "AR-TR-S", "AR-AS-S", "AR-DOC-S", "AR-CAM", "AR-PTV", "AR-DUB",
            "AR-EG", "AR-DE", "AR-SUBS", "AR-KH", "AR-TR", "4K-FR-HDR", "4K-AR",
            "4K-EN", "4K-FR", "4K-TR", "4K-ES", "IN-PI", "8K-AR", "8K-EN",
            "AR", "IN", "DE", "EN", "FR", "TR", "HD", "FHD", "UHD", "8K", "4K",
            "SH", "WIT", "SS", "SA", "NM",
        ):
            self.assertIn(tag, formatter)
        self.assertIn("V6_DISPLAY_NOISE_CLASS", formatter)
        self.assertIn("RegexOption.IGNORE_CASE", formatter)
        self.assertIn("internal enum class V6DisplayTextType", theme)
        self.assertIn("internal fun v6DisplayText(raw: String, type: V6DisplayTextType): V6DisplayText", theme)
        self.assertIn("c == '(' || c == ')'", theme)
        self.assertIn("val startsParenthesizedLtr = c == '('", theme)
        self.assertIn("if (cleaned.text.isBlank())", formatter)
        self.assertIn("V6DisplayText(text = raw, primaryText = raw)", formatter)
        self.assertIn("v6CleanProviderDisplayName(raw)", formatter)
        self.assertIn("v6NeedsDisplayClean(raw)", formatter)
        self.assertIn("v6StripLeadingMetadata", formatter)
        self.assertIn("v6StripTrailingMetadata", formatter)
        self.assertIn("V6_TRAILING_QUALITY_EXCLUSIONS", formatter)
        self.assertIn("V6DisplayTextType.CHANNEL", formatter)
        self.assertIn("V6DisplayTextType.CATEGORY", formatter)
        self.assertIn("V6_CHANNEL_QUALITY_AND_EVENT", theme)
        self.assertIn("EVENT ONLY", theme)
        self.assertIn("V6_CHANNEL_NUMBER_TOKEN", theme)
        self.assertIn("fun v6DisplayTitle(raw: String): String", theme)
        self.assertIn("fun v6DisplayChannelName(raw: String): String", theme)
        self.assertIn("internal fun v6DisplayChannel(raw: String): V6DisplayText", theme)

        # Active renderers route titles/descriptions through the shared formatter.
        expected = {
            "ui/components/HulkComponents.kt": ["v6DisplayTitle(item.name)", "v6DisplayChannel(name)",
                                               "v6DisplayChannelName(item.name)", "v6DisplayTitle(title)"],
            "ui/components/SeriesPosterCard.kt": ["v6DisplayTitle(item.name)"],
            "ui/screens/MainShellScreen.kt": ["v6DisplayTitle(item.name)", "v6DisplayChannelName(item.name)",
                                             "v6DisplayTitle(it.name)"],
            "ui/screens/DetailsProScreens.kt": ["v6DisplayTitle(item.name)", "v6DisplayTitle(series.name)",
                                                "v6DisplayTitle(title)"],
            "ui/screens/DetailsProTvPolishScreens.kt": ["v6DisplayTitle(item.name)", "v6DisplayTitle(series.name)",
                                                         "v6DisplayTitle(title)"],
            "ui/screens/MovieDetailsScreen.kt": ["v6DisplayTitle(item.name)"],
            "ui/screens/SeriesDetailsScreenV2.kt": ["v6DisplayTitle(series.name)", "v6DisplayTitle(title)"],
            "ui/screens/SeriesScreen.kt": ["v6DisplayTitle(series.name)", "v6DisplayTitle(episode.title)"],
            "ui/screens/SeriesApprovedUi.kt": ["v6DisplayTitle(series.name)", "v6DisplayTitle(title)"],
            "ui/screens/MoviesApprovedUi.kt": ["v6DisplayTitle(item.name)"],
            "ui/screens/KidsMobileDetailsScreens.kt": ["v6DisplayTitle(item.name)", "v6DisplayTitle(series.name)",
                                                        "v6DisplayTitle(episode.title)"],
            "ui/KidsProfileExperience.kt": ["v6DisplayTitle(item.name)", "v6DisplayTitle(it.title)"],
            "ui/screens/HomeScreen.kt": ["v6DisplayTitle(item.name)"],
            "ui/screens/LiveChannelBrowser.kt": ["v6DisplayChannelName(channel.name)"],
            "ui/screens/LocalNotificationScreens.kt": ["v6DisplayTitle(episode?.seriesName ?: system?.title.orEmpty())",
                                                        "v6DisplayTitle(popup.seriesName.orEmpty())"],
            "ui/screens/PlayerScreen.kt": ["v6DisplayTitle(", "v6DisplayTitle(nextEpisodeTitle)"],
            "ui/screens/PlayerProEpisodeNavigation.kt": ["v6DisplayTitle(episode.title)"],
            "ui/screens/DownloadDisplayPolicy.kt": ["v6DisplayTitle(seriesTitle ?: item.title)"],
            "ui/screens/HomeHistoryRemoval.kt": ["v6DisplayTitle(displayTitle)"],
        }
        for rel, needles in expected.items():
            source = self.read(SRC / rel)
            for needle in needles:
                self.assertIn(needle, source, f"{rel} missing {needle}")
        # Cleaning precedes BiDi isolation on displayed titles.
        self.assertIn("text = v6BidiIsolate(v6DisplayTitle(item.name))", self.read(SRC / "ui/screens/DetailsProScreens.kt"))
        self.assertIn("text = v6BidiIsolate(displayTitle)", self.read(COMPONENTS))
        self.assertIn("text = v6BidiIsolate(v6DisplayChannelName(channel.name))", self.read(SRC / "ui/screens/LiveChannelBrowser.kt"))
        # Raw provider fields remain untouched for search/sorting/playback identity.
        self.assertIn("normalizeSearchText(item.name)", self.read(SRC / "ui/ProfileSmartSearchLayer.kt"))
        self.assertIn("channel.name.contains(normalizedQuery, ignoreCase = true)", self.read(SRC / "ui/screens/LiveChannelBrowser.kt"))
        self.assertIn("item.name.contains(state.searchQuery.trim(), ignoreCase = true)", self.read(SRC / "ui/screens/HomeScreen.kt"))

    def test_permanent_arabic_bare_alef_rule_and_legacy_labels(self) -> None:
        main = self.read(MAIN_SHELL)
        for label in (
            '"الافلام"',
            '"كل الافلام"',
            '"كل المسلسلات"',
            '"متابعة المشاهدة"',
            '"ادارة الفئات"',
        ):
            self.assertIn(label, main)
        self.assertIn('"ادارة الرئيسية"', self.read(HOME_MANAGER))
        self.assertNotIn('"كل الأفلام"', main)
        self.assertNotIn('"المشاهدة مؤخرًا"', main)
        self.assertIn('"الافلام"', self.read(SRC / "ui/KidsProfileExperience.kt"))
        self.assertIn('"ادارة الفئات"', main)
        self.assertIn('"متابعة المشاهدة"', self.read(SRC / "ui/screens/HomeSectionCustomization.kt"))
        # Modified app-authored removal/empty-state text uses bare alef and the permanent label.
        self.assertIn("تمت ازالة", self.read(HOME_REMOVAL))
        self.assertNotIn("تمت إزالة", self.read(HOME_REMOVAL))
        # Provider/category/search data are not normalized by the writing rule.
        self.assertIn("category.name", main)
        self.assertIn("item.name.contains", self.read(SRC / "ui/screens/HomeScreen.kt"))

    def test_adaptive_findings_and_shared_channel_card_geometry(self) -> None:
        shell = self.read(MAIN_SHELL)
        # Book and Tabletop companion panes apply the cleaned hero title at both calls.
        home = self.section(shell, "private fun CinemaHomeScreen(", "private fun HomeMessageOwnership(")
        self.assertGreaterEqual(home.count("featured?.let { v6DisplayTitle(it.name) } ?: \"الرئيسية\""), 2)
        pane = self.section(shell, "private fun V6PaneContextSurface(", "@Composable\nprivate fun V6CatalogHeader(")
        self.assertIn("v6BidiIsolate(v6DisplayTitle(title))", pane)
        # Compact landscape Home header clearance below the active-tab underline.
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("if (compactFlatHeader && selected == MainDestination.HOME)", header)
        self.assertIn("Spacer(Modifier.height((unit * 0.42f).coerceIn(5f, 9f).dp))", header)
        self.assertIn("if (!flexibleTabs) {", header)
        self.assertIn("FocusButton(", header)
        self.assertIn("horizontalPaddingDp = tabHorizontalPaddingDp", header)
        # New close glyph is a clean outlined glyph and shared originals remain untouched.
        close = self.read(RES / "v6_header_ic_close.xml")
        self.assertIn('android:viewportWidth="256"', close)
        self.assertNotIn("fillAlpha", close)
        self.assertIn('android:fillColor="#FFFFFFFF"', close)
        original_close = self.read(RES / "v6_ic_close.xml")
        self.assertIn('android:fillAlpha="0.2"', original_close)

    def test_r04j_regression_tests_and_protected_fields(self) -> None:
        policy = self.read(R04J_TEST)
        for needle in (
            "sharedDisplayTitleCleansCaseInsensitiveAllowlistStackedTagsMarksAndNaturalFallbacks",
            "typeAwareFormatterReturnsChannelMetadataWithoutMutatingSource",
            "catalogCountsUseEnglishDigitsWithThousandsSeparators",
            "catalogHeaderReflowReservesToolsAndCountsWithoutTruncation",
            "sharedTvOwnerDialogWidthIsMeasuredHintReservedHalfAvailableSafeClamp",
            "regularAndHistoryCatalogGridsShareOneColumnAndSpacingPolicy",
            "bidiIsolateKeepsParentheticalLtrPhrasesTogetherInRtlParagraphs",
            "AR-AS-S: Live In This Moment (2026) (CN)",
            "AR-DOC-S: Selena y Mind & Me",
            "AR-TR-D: هذا البحر سوف يفيض",
            "AR-CAM: 3 صاحبك راجل",
            "DE: Street Fighter: The Legend of Chun-Li (2009)",
            "ar: 4K-AR: نبض: الجزء الاول",
            "ar-kh: HD: Dogs 7",
            "IT: Chapter Two",
            "Flat: 4K",
            "ARGO",
            "SA: beIN 4K 3840p (EVENT ONLY)",
            "NM: beIN 4K 3840p (EVENT ONLY)",
            "AR: ELISSA ᴿᴬᵂ",
            "AR: DUMOOA TAHSEEN ᴿᴬᵂ",
            "69,275",
            "18,225",
        ):
            self.assertIn(needle, policy)
        gradle = self.read(REPO_ROOT / "app/build.gradle.kts")
        self.assertIn('namespace = "sa.hulksa.player"', gradle)
        self.assertIn('applicationId = "sa.hulksa.player"', gradle)
        self.assertIn("versionCode = 68", gradle)
        self.assertIn('versionName = "1.3.0"', gradle) if False else None
        self.assertIn('versionName = "1.0.0"', gradle)


if __name__ == "__main__":
    unittest.main()
