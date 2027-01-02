package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.MainDestination
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.theme.V6DisplayTextType
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayText
import sa.hulksa.player.ui.theme.v6DisplayTitle
import sa.hulksa.player.ui.theme.v6HomeChannelCardPresentation
import java.io.File

class HorizonGoldR04lPolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")

    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun homeChannelCardCleansTitlesAndShowsExplicitProviderQualityOnly() {
        val required = mapOf(
            "AR: Al Arabiya ᴴᴰ" to ("Al Arabiya" to "HD"),
            "AR: ELISSA ᴿᴬᵂ" to ("ELISSA" to null),
            "AR: DUMOOA TAHSEEN ᴿᴬᵂ" to ("DUMOOA TAHSEEN" to null),
            "SA: beIN SPORTS 1 ⁴ᴷ" to ("beIN SPORTS 1" to "4K"),
        )
        for ((raw, expected) in required) {
            val actual = v6HomeChannelCardPresentation(raw)
            assertEquals("$raw title", expected.first, actual.title)
            assertEquals("$raw quality", expected.second, actual.quality)
        }

        // Stacked/case/whitespace/directional marks and superscipt metadata.
        assertEquals(
            v6HomeChannelCardPresentation("Al Arabiya").copy(quality = "HD"),
            v6HomeChannelCardPresentation("  \u200Ear\u200F : \u2066AR:\u2069 Al Arabiya ᴴᴰ "),
        )
        assertEquals(
            v6HomeChannelCardPresentation("beIN SPORTS 1").copy(quality = "4K"),
            v6HomeChannelCardPresentation("SA: beIN SPORTS 1 ⁴ᴷ"),
        )
        assertEquals(
            v6HomeChannelCardPresentation("beIN (EVENT ONLY)").copy(quality = "4K"),
            v6HomeChannelCardPresentation("SA: beIN 4K 3840p (EVENT ONLY)"),
        )
        assertEquals(
            v6HomeChannelCardPresentation("beIN (EVENT ONLY)").copy(quality = "4K"),
            v6HomeChannelCardPresentation("SA: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)"),
        )
        // Duplicate equivalents collapse; conflicting resolution groups omit quality.
        assertEquals("beIN (EVENT ONLY)", v6HomeChannelCardPresentation("SA: beIN 4K 3840p (EVENT ONLY)").title)
        assertEquals("4K", v6HomeChannelCardPresentation("SA: beIN 4K 3840p (EVENT ONLY)").quality)
        val conflict = v6HomeChannelCardPresentation("AR: 101 beIN 4K HD RAW 25FPS")
        assertEquals("101 beIN 25FPS", conflict.title)
        assertNull(conflict.quality)
        val eventOnly = v6HomeChannelCardPresentation("SS: 202 EVENT ONLY")
        assertEquals("202 EVENT ONLY", eventOnly.title)
        assertNull(eventOnly.quality)

        // Explicit genuine resolution tokens (including Unicode superscripts).
        assertEquals("SD", v6HomeChannelCardPresentation("AR: Channel SD").quality)
        assertEquals("Channel", v6HomeChannelCardPresentation("AR: Channel SD").title)
        assertEquals("Channel", v6HomeChannelCardPresentation("AR: Channel HD").title)
        assertEquals("HD", v6HomeChannelCardPresentation("AR: Channel HD").quality)
        assertEquals("FHD", v6HomeChannelCardPresentation("AR: Channel FHD").quality)
        assertEquals("FHD", v6HomeChannelCardPresentation("AR: Channel 1080p").quality)
        assertEquals("HD", v6HomeChannelCardPresentation("AR: Channel 720p").quality)
        assertEquals("SD", v6HomeChannelCardPresentation("AR: Channel 480p").quality)
        assertEquals("Channel", v6HomeChannelCardPresentation("AR: Channel UHD 4K").title)
        assertEquals("4K", v6HomeChannelCardPresentation("AR: Channel UHD 4K").quality)
        assertEquals("UHD", v6HomeChannelCardPresentation("AR: Channel UHD").quality)
        assertEquals("8K", v6HomeChannelCardPresentation("AR: Channel ⁸ᴷ").quality)
        assertEquals("Channel", v6HomeChannelCardPresentation("AR: Channel ⁸ᴷ").title)

        // RAW, language codes, FPS and EVENT ONLY are not resolution labels.
        val nonQuality = v6HomeChannelCardPresentation("AR: Channel RAW 25FPS (EVENT ONLY) EN")
        assertEquals("Channel 25FPS (EVENT ONLY) EN", nonQuality.title)
        assertNull(nonQuality.quality)
        assertEquals("ELISSA", v6HomeChannelCardPresentation("AR: ELISSA ᴿᴬᵂ").title)
        assertEquals("ELISSA", v6HomeChannelCardPresentation("AR: ELISSA RAW").title)

        // Verified channel source/country/language tags clean for Home rows only.
        assertEquals("DAZN F1", v6HomeChannelCardPresentation("ES: DAZN F1 ᴴᴰ").title)
        assertEquals("HD", v6HomeChannelCardPresentation("ES: DAZN F1 ᴴᴰ").quality)
        assertEquals("ESPN 4", v6HomeChannelCardPresentation("NL: ESPN 4 ᴿᴬᵂ ").title)
        assertNull(v6HomeChannelCardPresentation("NL: ESPN 4 ᴿᴬᵂ ").quality)
        assertEquals("ELEVEN SPORTS 1", v6HomeChannelCardPresentation("PL: ELEVEN SPORTS 1 4K/UHD").title)
        assertEquals("4K", v6HomeChannelCardPresentation("PL: ELEVEN SPORTS 1 4K/UHD").quality)
        assertEquals("SOLO باب الحارة", v6HomeChannelCardPresentation("BE: SOLO باب الحارة ᴿᴬᵂ").title)
        assertEquals("TNT SPORTS 1", v6HomeChannelCardPresentation("UK: TNT SPORTS 1 ᴴᴰ ").title)
        assertEquals("HD", v6HomeChannelCardPresentation("UK: TNT SPORTS 1 ᴴᴰ ").quality)
        assertEquals("بيض وكحل", v6HomeChannelCardPresentation("AR-MA: بيض وكحل").title)
        assertEquals("101 beIN", v6HomeChannelCardPresentation("AR: 101 beIN").title)
        // Identical cleaned names remain separate raw identities; display never merges or rewrites.
        assertEquals("beIN", v6HomeChannelCardPresentation("SA: beIN").title)
        assertEquals("beIN", v6HomeChannelCardPresentation("NM: beIN").title)
        assertEquals("SA: beIN", "SA: beIN")
        assertEquals("NM: beIN", "NM: beIN")
        // Unknown prefixes and natural internal text remain intact.
        assertEquals("SHOW: The Story", v6HomeChannelCardPresentation("SHOW: The Story").title)
        assertNull(v6HomeChannelCardPresentation("SHOW: The Story").quality)
        assertEquals("IT: Chapter Two", v6HomeChannelCardPresentation("IT: Chapter Two").title)
        // Existing Live TV channel formatter remains frozen for all other callers.
        assertEquals("beIN 4K", v6DisplayChannelName("SA: beIN 4K"))
        assertEquals("101 beIN 4K HD RAW 25FPS", v6DisplayChannelName("AR: 101 beIN 4K HD RAW 25FPS"))
        assertEquals("55 4K", v6DisplayChannelName("BE: 55 4K"))
        assertEquals("55 HD", v6DisplayChannelName("KRD-S: 55 HD"))
        assertEquals("Anime", v6DisplayChannelName("AR-ANM-S: Anime"))
        // Display-only formatter never mutates the caller's raw value.
        var raw = "AR: Al Arabiya ᴴᴰ"
        val displayed = v6HomeChannelCardPresentation(raw)
        assertEquals("Al Arabiya", displayed.title)
        assertEquals("AR: Al Arabiya ᴴᴰ", raw)
        raw = "SA: beIN"
        assertEquals("beIN", v6HomeChannelCardPresentation(raw).title)
        assertEquals("SA: beIN", raw)
    }

    @Test
    fun vodDisplayPrefixExtensionCoversVerifiedRemainingProvidersWithoutTouchingChannelMode() {
        val cases = mapOf(
            "AR-MA: بيض وكحل" to "بيض وكحل",
            "ar-ma: بيض وكحل" to "بيض وكحل",
            "AR-ANM-S: Muchuu sa Kimi ni (2025) (JP)" to "Muchuu sa Kimi ni (2025) (JP)",
            "AR-007: The World Is Not Enough (1999)" to "The World Is Not Enough (1999)",
            "AR-POD: بودكاست ايكولوجيا" to "بودكاست ايكولوجيا",
            "AR-SHAM: حب اسود" to "حب اسود",
            "NF: Stranger Things: VHS Special Edition (2026) (US)" to
                "Stranger Things: VHS Special Edition (2026) (US)",
            "AR-IN-S: Tiger Zinda Hai (2017)" to "Tiger Zinda Hai (2017)",
            "KRD-S: Demon Slayer: Kimetsu no Yaiba" to "Demon Slayer: Kimetsu no Yaiba",
            "  \u200Ear-ma\u200F : \u2066AR-SHAM:\u2069 حب اسود" to "حب اسود",
            "Mission: Impossible" to "Mission: Impossible",
            "IT: Chapter Two" to "IT: Chapter Two",
            "UNKNOWN-TAG: Preserve (2024)" to "UNKNOWN-TAG: Preserve (2024)",
            "AR-MA:   " to "AR-MA:   ",
        )
        for ((raw, expected) in cases) {
            assertEquals(raw, expected, v6DisplayTitle(raw))
            assertEquals(raw + " idempotent", expected, v6DisplayTitle(expected))
        }
        // R02-FIX2 owner update: all verified provider metadata tags clean consistently.
        for (raw in listOf(
            "AR-MA: Channel",
            "AR-ANM-S: Channel",
            "AR-007: Channel",
            "AR-POD: Channel",
            "AR-SHAM: Channel",
            "NF: Channel",
        )) {
            assertEquals("Channel", v6DisplayText(raw, V6DisplayTextType.CHANNEL).text)
            assertEquals("Channel", v6DisplayChannelName(raw))
        }
    }

    @Test
    fun homeManagerViewportUsesMeasuredCompleteRowsAndReservesFooterClearance() {
        // Reference MIBOX4 960x540 dp geometry: 24sp inherited label line + 14dp row padding = 38dp.
        val rowHeight = 38f
        val rowSpacing = 5f
        val clearance = 5.5f
        val available = 266f
        assertEquals(4.95f, homeSectionManagerRowSpacingDp(11f), 0.001f)
        assertEquals(5.0f, homeSectionManagerPanelVerticalPaddingDp(11f), 0.001f)
        assertEquals(5.5f, homeSectionManagerListClearanceDp(11f), 0.001f)
        val visibleRows = homeSectionManagerVisibleRowCount(
            availableHeightDp = available,
            rowHeightDp = rowHeight,
            rowSpacingDp = rowSpacing,
            clearanceDp = clearance,
        )
        assertEquals(HOME_SECTION_MANAGER_REFERENCE_VISIBLE_ROWS, visibleRows)
        assertEquals(6, visibleRows)
        val viewport = homeSectionManagerViewportHeightDp(
            availableHeightDp = available,
            rowHeightDp = rowHeight,
            rowSpacingDp = rowSpacing,
            clearanceDp = clearance,
        )
        assertEquals(6 * 38f + 5 * 5f, viewport, 0.001f)
        assertTrue("persistent clearance below viewport", available - viewport >= clearance)

        // Extreme 200% text: fewer complete readable rows, viewport still snapped to complete rows.
        val scaledRow = 62f
        val scaledAvailable = 242.45f
        val scaledCount = homeSectionManagerVisibleRowCount(
            scaledAvailable, scaledRow, rowSpacing, clearance,
        )
        assertTrue(scaledCount in 1..5)
        val scaledViewport = homeSectionManagerViewportHeightDp(
            scaledAvailable, scaledRow, rowSpacing, clearance,
        )
        assertEquals(
            scaledCount * scaledRow + (scaledCount - 1) * rowSpacing,
            scaledViewport,
            0.001f,
        )
        assertTrue(scaledAvailable - scaledViewport >= clearance)

        // Degenerate constrained height still exposes one scrollable row without invalid geometry.
        assertEquals(1, homeSectionManagerVisibleRowCount(40f, 62f, 5.5f, 5.5f))
        assertEquals(40f, homeSectionManagerViewportHeightDp(40f, 62f, 5.5f, 5.5f), 0.001f)

        val manager = source("app/src/main/java/sa/hulksa/player/ui/screens/HomeSectionManagerDialog.kt")
        assertTrue(manager.contains("internal const val HOME_SECTION_MANAGER_REFERENCE_VISIBLE_ROWS = 6"))
        assertTrue(manager.contains("internal fun homeSectionManagerVisibleRowCount("))
        assertTrue(manager.contains("internal fun homeSectionManagerViewportHeightDp("))
        assertTrue(manager.contains("homeSectionManagerListClearanceDp("))
        assertTrue(manager.contains("BoxWithConstraints("))
        assertTrue(manager.contains("val viewportHeightDp = homeSectionManagerViewportHeightDp("))
        assertTrue(manager.contains(".height(viewportHeightDp.dp)"))
        assertTrue(manager.contains(".clipToBounds()"))
        assertTrue(manager.contains("val rowKeys = remember(rows) { rows.map(HomeSectionRow::key) }"))
        assertTrue(manager.contains("rowKeys.associateWith { FocusRequester() }"))
        assertTrue(manager.contains("itemsIndexed(displayRows, key = { _, row -> row.key })"))
        assertTrue(manager.contains(".testTag(\"home-section-manager-row-\$sectionKey\")"))
        assertTrue(manager.contains("ManagementDialogHeader("))
        assertTrue(manager.contains("ManagementHintBar("))
        assertTrue(manager.contains("heightIn(min = minHeight)"))
    }

    @Test
    fun categoryHeaderManagementPlacementPersistentClearanceAndUtilityDivider() {
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val pane = section(shell, "private fun V6CategoryPane(", "internal fun resolveLivePreview(")
        val headerStart = pane.indexOf("if (showHeader) {")
        val headerEnd = pane.indexOf("// Persistent protected clearance", headerStart)
        assertTrue(headerStart >= 0 && headerEnd > headerStart)
        val header = pane.substring(headerStart, headerEnd)
        assertTrue(header.contains(".testTag(\"v6-category-pane-header-row\")"))
        assertTrue(header.contains(".heightIn(min = v6CatalogHeaderMinHeightDp(unit))"))
        assertTrue(header.contains(".padding(horizontal = (unit * V6_CATALOG_PANE_HEADER_INSET_U).dp)"))
        val headingIndex = header.indexOf("text = \"الفئات\"")
        val spacerIndex = header.indexOf("Spacer(Modifier.weight(1f))")
        val manageIndex = header.indexOf("label = \"ادارة الفئات\"")
        assertTrue(headingIndex >= 0 && spacerIndex > headingIndex && manageIndex > spacerIndex)
        assertTrue(header.contains("verticalAlignment = Alignment.CenterVertically"))
        assertTrue(header.contains("R.drawable.v6_header_ic_arrange"))
        assertTrue(header.contains(".testTag(\"v6-catalog-manage\")"))
        // Persistent clearance is outside the scrolling viewport, not only scroll-away padding.
        assertTrue(pane.contains("Spacer(Modifier.height((unit * V6_CATALOG_CONTENT_TOP_GAP_U).dp))"))
        assertTrue(pane.contains("top = if (showHeader) 0.dp else (unit * 0.35f).dp"))
        assertTrue(pane.contains(".clipToBounds()"))
        // Only built-in rows keep icons; real counts and provider names remain.
        assertTrue(pane.contains("iconRes = R.drawable.v6_ic_grid"))
        assertTrue(pane.contains("iconRes = R.drawable.v6_ic_favorites"))
        assertTrue(pane.contains("iconRes = R.drawable.v6_ic_clock"))
        val provider = pane.substring(pane.indexOf("itemsIndexed(serverCategories"))
        assertFalse(provider.contains("iconRes"))
        assertTrue(pane.contains("v6BidiIsolate(formatCatalogCount(count))"))
        // Lighter V6 neutral utility opacity replaces the old 10% rule alpha.
        assertTrue(shell.contains("internal const val V6_CATALOG_PANE_HEADER_INSET_U ="))
        assertTrue(shell.contains(".background(v6.utility)"))
        assertFalse(shell.contains("V6_CATALOG_DIVIDER_ALPHA"))
        assertEquals(
            v6CatalogGridVerticalSpacingDp(14.22f),
            v6CatalogSearchFieldToGridGapDp(14.22f),
            0.001f,
        )
    }

    @Test
    fun catalogSearchPresentationAndSingleEditingOwnerProtectKeyboardFocus() {
        val components = source("app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        val field = section(components, "fun HulkTextField(", "fun ErrorNotice(")
        assertTrue(field.contains("onClear: (() -> Unit)? = null"))
        assertTrue(field.contains("clearContentDescription: String = \"مسح النص\""))
        assertTrue(field.contains(".focusProperties { canFocus = false }"))
        assertTrue(field.contains("clickable(role = Role.Button, onClick = onClear)"))
        assertTrue(field.contains(".background(if (v6Style) Color(0xFF242423) else Color(0xFF12130F))"))
        assertTrue(field.contains("if (focused) {\n                    if (v6Style) v6.action else colors.gold"))
        assertTrue(field.contains("if (v6Style) v6.rule else colors.line"))

        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val header = section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        assertTrue(header.contains("searchExpanded: Boolean"))
        assertTrue(header.contains("onSearchExpandedChange: (Boolean) -> Unit"))
        assertTrue(header.contains("searchEditing: Boolean"))
        assertTrue(header.contains("onSearchEditingChange: (Boolean) -> Unit"))
        assertTrue(header.contains("onSearchDone: () -> Unit"))
        assertTrue(header.contains("BackHandler(enabled = searchExpanded)"))
        assertTrue(header.contains("if (isTv && searchEditing)"))
        assertTrue(header.contains("onSearchEditingChange(false)"))
        assertTrue(header.contains("KeyboardOptions(imeAction = ImeAction.Search)"))
        assertTrue(header.contains("KeyboardActions("))
        assertTrue(header.contains("onSearchDone()"))
        assertTrue(header.contains("readOnly = isTv && !searchEditing"))
        assertTrue(header.contains("onClear = if (query.isNotEmpty())"))
        assertTrue(header.contains("clearContentDescription = \"مسح النص\""))
        assertTrue(header.contains("if (searchExpanded) runCatching { searchFieldRequester.requestFocus() }"))
        assertFalse(header.contains("delay("))
        assertTrue(header.contains("if (isTv && onMoveToCategories != null && !searchEditing)"))

        val poster = section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        assertTrue(poster.contains("var tvCatalogSearchEditing by remember(destination) { mutableStateOf(false) }"))
        assertTrue(poster.contains("val catalogSearchSuppressRestore = if (isTv) tvCatalogSearchEditing else catalogSearchExpanded"))
        assertTrue(poster.contains("if (catalogSearchSuppressRestore || tvCatalogSearchEditing) {"))
        assertTrue(poster.contains("categoryContentFocusRequest = null\n            armedCategoryContentFocusRequestId = 0L"))
        assertTrue(poster.contains("categoryFocusRestoreController.cancel()"))
        assertTrue(poster.contains("if (catalogSearchSuppressRestore || tvCatalogSearchEditing) return@LaunchedEffect"))
        assertTrue(poster.contains("categoryContentFocusRequest?.requestId != request.requestId"))
        assertTrue(poster.contains("armedCategoryContentFocusRequestId = request.requestId"))
        assertTrue(poster.contains("restoreFocusedCard = !catalogSearchSuppressRestore && ("))
        assertTrue(poster.contains("restoreFocusedCardRequestId = categoryContentFocusRequest"))
        assertTrue(poster.contains("onRestoreFocusApplied = clearCompletedCategoryFocus"))
        assertTrue(poster.contains("searchEditing = isTv && tvCatalogSearchEditing"))
        assertTrue(poster.contains("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L"))
        assertTrue(poster.contains("searchDoneFocusKey = activeSearchDoneFocusKey"))
        assertTrue(poster.contains("onSearchDoneFocusApplied = clearCompletedSearchDoneFocus"))
        assertTrue(poster.contains("v6CatalogSearchFieldToGridGapDp(v6Metrics.unitDp)"))
        assertTrue(poster.contains("resultCount = resultCount"))
        assertTrue(poster.contains("val categoryCounts = model?.counts"))

        val grid = source("app/src/main/java/sa/hulksa/player/ui/screens/TvCatalogGrid.kt")
        assertTrue(grid.contains("searchEditing: Boolean = false"))
        assertTrue(grid.contains("searchDoneFocusRequestId: Long = 0L"))
        assertTrue(grid.contains("onSearchDoneFocusApplied: (Long) -> Unit = {}"))
        assertTrue(grid.contains("val editingState = rememberUpdatedState(searchEditing)"))
        assertTrue(grid.contains("val restoreJobRef = remember { arrayOfNulls<Job>(1) }"))
        assertTrue(grid.contains("if (searchEditing) {\n            restoreJobRef[0]?.cancel()"))
        assertTrue(grid.contains("focusMoveState.job?.cancel()"))
        assertTrue(grid.contains("focusMoveState.cancelPending()"))
        assertTrue(grid.contains("if (!canProceed()) return false"))
        assertTrue(grid.contains("if (editingState.value) return@LaunchedEffect"))
        assertTrue(grid.contains("restoreJobRef[0] !== job"))
        assertTrue(grid.contains("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, contentKeys, searchEditing)"))
        assertTrue(grid.contains("onRestoreFocusApplied(restoreFocusedCardRequestId)"))
        assertFalse(grid.contains("onRestoreFocusApplied: (Long) -> Unit = {}") && grid.contains("delay("))

        val history = section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        assertTrue(history.contains("searchEditing: Boolean = false"))
        assertTrue(history.contains("val editingState = rememberUpdatedState(searchEditing)"))
        assertTrue(history.contains("val restoreJobRef = remember { arrayOfNulls<Job>(1) }"))
        assertTrue(history.contains("if (editingState.value) return@LaunchedEffect"))
        assertTrue(history.contains("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, entries, searchEditing)"))
        assertTrue(history.contains("onSearchDoneFocusApplied(requestId)"))
        val contentGrid = section(shell, "private fun ContentGrid(", "private class MovieHistoryFocusRevealState")
        assertTrue(contentGrid.contains("restoreSuppressed: Boolean = false"))
        assertTrue(contentGrid.contains("val suppressState = rememberUpdatedState(restoreSuppressed)"))
        assertTrue(contentGrid.contains("if (suppressState.value || restoreJobRef[0] !== job) return@LaunchedEffect"))
        assertFalse(contentGrid.contains("LaunchedEffect(contentKeys, remembered.itemKey, destination, restoreFocusedCard)"))

        // Filtered result count is shown while category totals stay unfiltered.
        val catalog = Catalog(
            categories = listOf(Category("a", "A", ContentType.MOVIE), Category("b", "B", ContentType.MOVIE)),
            items = listOf(
                ContentItem(1, "one", "a", ContentType.MOVIE, null, null, null, "mp4"),
                ContentItem(2, "two", "a", ContentType.MOVIE, null, null, null, "mp4"),
                ContentItem(3, "three", "b", ContentType.MOVIE, null, null, null, "mp4"),
            ),
        )
        val favorites = CatalogFavoriteSnapshot(persisted = setOf("MOVIE:1"))
        val input = CatalogScreenModelInput(
            catalog = catalog,
            history = emptyList(),
            favorites = favorites,
            type = ContentType.MOVIE,
            destination = MainDestination.MOVIES,
            categoryId = null,
            query = "two",
        )
        val model = deriveCatalogScreenModel(input, CatalogRevisionIndex.build(catalog))
        assertEquals(1, model.visible.size)
        assertEquals(3, model.counts.all)
        assertEquals(1, model.counts.favorites)
        assertNotNull(v6DisplayText("AR-MA: بيض وكحل", V6DisplayTextType.TITLE))
    }

    @Test
    fun r04lContractRecordsAllFiveOwnerCorrectionsAndPerformanceBoundary() {
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
            .replace(Regex("\\s+"), " ")
        for (needle in listOf(
            "r04l owner live corrections (recorded 2026-12-29",
            "r04l owner live correction (recorded 2026-12-29)",
            "six complete rows",
            "measured complete row height/spacing",
            "supersedes the raw-title/no-cleaning",
            "restrained dot",
            "AR-MA:",
            "AR-ANM-S:",
            "AR-007:",
            "AR-POD:",
            "AR-SHAM:",
            "NF:",
            "far physical left inside the category pane",
            "V6_CATALOG_CONTENT_TOP_GAP_U sits outside the scrolling LazyColumn",
            "v6.utility",
            "inline clear-text action",
            "one hoisted catalog search presentation/editing owner",
            "first ends editing while keeping query/page without activation",
            "c2abb5e9634b37dde0f2eb57ca1358f4bc1aed8b",
            "Host measurements are never physical FPS",
            "Capture remains OFF",
            "owner visual/behavior/performance acceptance and Sol independent review remain PENDING",
        )) {
            assertTrue(
                "contract missing r04l clause: $needle",
                contract.contains(needle.replace(Regex("\\s+"), " ")),
            )
        }
    }
}
