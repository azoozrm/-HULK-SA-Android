from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
POLICY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04lPolicyTest.kt"


class V6HorizonR04lContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_five_corrections_and_narrow_supersession_are_recorded(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r04l owner live corrections (recorded 2026-12-29",
            "r04l owner live correction (recorded 2026-12-29)",
            "six complete rows",
            "measured complete row height/spacing",
            "supersedes the raw-title/no-cleaning and no-quality requirements of r04k-fix1/r04k-fix2/r04k-fix3 for these two Home rows only",
            "standalone RAW/ᴿᴬᵂ markers",
            "restrained dot",
            "far physical left inside the category pane",
            "V6_CATALOG_CONTENT_TOP_GAP_U sits outside the scrolling LazyColumn",
            "AR-MA:",
            "AR-ANM-S:",
            "AR-007:",
            "AR-POD:",
            "AR-SHAM:",
            "NF:",
            "v6.utility",
            "inline clear-text action",
            "one hoisted catalog search presentation/editing owner",
            "first ends editing while keeping query/page without activation",
            "c2abb5e9634b37dde0f2eb57ca1358f4bc1aed8b",
            "Host measurements are never physical FPS",
            "Capture remains OFF",
        ):
            self.assertIn(" ".join(needle.split()), contract, needle)
        self.assertTrue(POLICY.is_file())
        policy = self.read(POLICY)
        for needle in (
            "homeChannelCardCleansTitlesAndShowsExplicitProviderQualityOnly",
            "vodDisplayPrefixExtensionCoversVerifiedRemainingProvidersWithoutTouchingChannelMode",
            "homeManagerViewportUsesMeasuredCompleteRowsAndReservesFooterClearance",
            "categoryHeaderManagementPlacementPersistentClearanceAndUtilityDivider",
            "catalogSearchPresentationAndSingleEditingOwnerProtectKeyboardFocus",
            "r04lContractRecordsAllFiveOwnerCorrectionsAndPerformanceBoundary",
        ):
            self.assertIn(needle, policy)

    def test_home_manager_measured_viewport_and_clearance_source(self) -> None:
        manager = self.read(HOME_MANAGER)
        self.assertIn("HOME_SECTION_MANAGER_REFERENCE_VISIBLE_ROWS = 6", manager)
        self.assertIn("homeSectionManagerVisibleRowCount(", manager)
        self.assertIn("homeSectionManagerViewportHeightDp(", manager)
        self.assertIn("homeSectionManagerListClearanceDp(", manager)
        self.assertIn("BoxWithConstraints(", manager)
        self.assertIn(".height(viewportHeightDp.dp)", manager)
        self.assertIn(".clipToBounds()", manager)
        self.assertIn("itemsIndexed(displayRows, key = { _, row -> row.key })", manager)
        self.assertIn("rowKeys.associateWith { FocusRequester() }", manager)
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)

    def test_home_channel_card_clean_quality_presentation_and_frozen_live_tv(self) -> None:
        components = self.read(COMPONENTS)
        theme = self.read(THEME)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("v6HomeChannelCardPresentation(name)", live)
        self.assertIn("val homeQuality = if (channelRowPresentation) homePresentation?.quality else null", live)
        self.assertIn("home-channel-quality", live)
        self.assertIn('text = "·"', live)
        self.assertIn(".border(1.dp, v6.utility, wellShape)", live)
        self.assertIn("ContentScale.Fit", live)
        self.assertIn("AbsoluteAlignment.TopRight", live)
        self.assertIn("Color(0xFFFF4E55)", live)
        self.assertNotIn("home-channel-source-badge", live)
        self.assertNotIn("sourceTags.lastOrNull()", live)
        self.assertIn("data class V6ChannelRowTitleLayout(", components)
        self.assertIn("footerSingleLine: Boolean = true", components)
        shell = self.read(MAIN_SHELL)
        home = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertIn("val presentation = v6HomeChannelCardPresentation(item.name)", home)
        self.assertIn("val singleLineWidthPx = iconHeightPx + iconGapPx +", home)
        self.assertIn("slotHeightPx = maxTitleHeightPx + gapPx + maxFooterHeightPx", home)
        self.assertIn("footerSingleLine = footerSingleLine,", home)
        self.assertIn("private const val V6_HOME_CHANNEL_LEADING_PROVIDER_TAG_PATTERN", theme)
        # Frozen channel grammar stays byte-identical; extended title tags live only in title/home.
        channel_pattern = self.section(
            theme,
            "// Frozen channel-prefix grammar",
            "private val V6_LEADING_PROVIDER_TAG = Regex(",
        )
        for frozen_out in ("AR-IN-S", "KRD-S", "AR-MA", "AR-ANM-S", "AR-007", "AR-POD", "AR-SHAM", "NF"):
            self.assertNotIn(frozen_out, channel_pattern)
        title_pattern = self.section(
            theme,
            "private const val V6_TITLE_LEADING_PROVIDER_TAG_PATTERN",
            "private val V6_TITLE_LEADING_PROVIDER_TAG = Regex(",
        )
        for tag in ("AR-MA", "AR-ANM-S", "AR-007", "AR-POD", "AR-SHAM", "NF", "AR-IN-S", "KRD-S"):
            self.assertIn(tag, title_pattern)

    def test_category_header_persistent_clearance_divider_and_search_presentation(self) -> None:
        shell = self.read(MAIN_SHELL)
        pane = self.section(shell, "private fun V6CategoryPane(", "internal fun resolveLivePreview(")
        header_start = pane.index("if (showHeader) {")
        header = pane[header_start : pane.index("// Persistent protected clearance", header_start)]
        heading = header.index('text = "الفئات"')
        spacer = header.index("Spacer(Modifier.weight(1f))")
        manage = header.index('label = "ادارة الفئات"')
        self.assertLess(heading, spacer)
        self.assertLess(spacer, manage)
        self.assertIn("V6_CATALOG_PANE_HEADER_INSET_U", header)
        self.assertIn("Spacer(Modifier.height((unit * V6_CATALOG_CONTENT_TOP_GAP_U).dp))", pane)
        self.assertIn("top = if (showHeader) 0.dp else (unit * 0.35f).dp", pane)
        self.assertIn(".clipToBounds()", pane)
        self.assertIn(".background(v6.utility)", shell)
        self.assertNotIn("V6_CATALOG_DIVIDER_ALPHA", shell)
        self.assertIn("internal fun v6CatalogSearchFieldToGridGapDp(unitDp: Float): Float =", shell)
        self.assertIn("v6CatalogGridVerticalSpacingDp(unitDp)", shell)
        header_fn = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        self.assertIn("onClear = if (query.isNotEmpty())", header_fn)
        self.assertIn('clearContentDescription = "مسح النص"', header_fn)
        self.assertIn("v6Style = true", header_fn)
        self.assertIn("KeyboardOptions(imeAction = ImeAction.Search)", header_fn)
        self.assertIn("BackHandler(enabled = searchExpanded)", header_fn)
        self.assertIn("if (isTv && searchEditing)", header_fn)
        self.assertNotIn("delay(", header_fn)
        field = self.section(self.read(COMPONENTS), "fun HulkTextField(", "fun ErrorNotice(")
        self.assertIn("onClear: (() -> Unit)? = null", field)
        self.assertIn("focusProperties { canFocus = false }", field)
        self.assertIn('clearContentDescription: String = "مسح النص"', field)
        self.assertIn("Color(0xFF242423)", field)
        self.assertIn("if (focused) {", field)
        self.assertIn("v6.action", field)
        self.assertIn("v6.rule", field)

    def test_tv_search_editing_ownership_revalidation_and_job_cancellation(self) -> None:
        shell = self.read(MAIN_SHELL)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        self.assertIn("var tvCatalogSearchEditing by remember(destination) { mutableStateOf(false) }", poster)
        self.assertIn("val catalogSearchSuppressRestore = if (isTv) tvCatalogSearchEditing else catalogSearchExpanded", poster)
        self.assertIn("if (catalogSearchSuppressRestore || tvCatalogSearchEditing) return@LaunchedEffect", poster)
        self.assertIn("categoryContentFocusRequest = null", poster)
        self.assertIn("armedCategoryContentFocusRequestId = 0L", poster)
        self.assertIn("categoryFocusRestoreController.cancel()", poster)
        self.assertIn("categoryContentFocusRequest?.requestId != request.requestId", poster)
        self.assertIn("restoreFocusedCardRequestId = categoryContentFocusRequest", poster)
        self.assertIn("onRestoreFocusApplied = clearCompletedCategoryFocus", poster)
        self.assertIn("searchEditing = isTv && tvCatalogSearchEditing", poster)
        self.assertIn("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L", poster)
        self.assertIn("searchDoneFocusKey = activeSearchDoneFocusKey", poster)
        self.assertIn("onSearchDoneFocusApplied = clearCompletedSearchDoneFocus", poster)
        grid = self.read(TV_GRID)
        self.assertIn("searchEditing: Boolean = false", grid)
        self.assertIn("searchDoneFocusRequestId: Long = 0L", grid)
        self.assertIn("searchDoneFocusKey: String = """, grid)
        self.assertIn("val editingState = rememberUpdatedState(searchEditing)", grid)
        self.assertIn("val restoreJobRef = remember { arrayOfNulls<Job>(1) }", grid)
        self.assertIn("restoreJobRef[0]?.cancel()", grid)
        self.assertIn("focusMoveState.job?.cancel()", grid)
        self.assertIn("focusMoveState.cancelPending()", grid)
        self.assertIn("canProceed: () -> Boolean = { true }", grid)
        self.assertIn("if (!canProceed()) return false", grid)
        self.assertIn("if (editingState.value) return@LaunchedEffect", grid)
        self.assertIn("restoreJobRef[0] !== job", grid)
        self.assertIn("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, contentKeys, searchEditing)", grid)
        history = self.section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        self.assertIn("searchEditing: Boolean = false", history)
        self.assertIn("if (editingState.value) return@LaunchedEffect", history)
        self.assertIn("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, entries, searchEditing)", history)
        self.assertIn("onSearchDoneFocusApplied(requestId)", history)
        content = self.section(shell, "private fun ContentGrid(", "private class MovieHistoryFocusRevealState")
        self.assertIn("restoreSuppressed: Boolean = false", content)
        self.assertIn("if (suppressState.value || restoreJobRef[0] !== job) return@LaunchedEffect", content)
        self.assertNotIn("delay(180)", poster)
        self.assertNotIn("while (", self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane("))


if __name__ == "__main__":
    unittest.main()
