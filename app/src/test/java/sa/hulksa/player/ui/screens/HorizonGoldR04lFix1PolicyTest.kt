package sa.hulksa.player.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04lFix1PolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")

    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun searchImeFocusSubmissionAndPhysicalBackOwnershipAreExplicit() {
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val header = section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        // IME visibility alone is never an editing-end signal.
        assertFalse(header.contains("hadImeVisible"))
        assertFalse(header.contains("WindowInsets.isImeVisible"))
        assertTrue(header.contains("var searchFieldHadFocus by remember"))
        assertTrue(header.contains("searchFieldHadFocus && searchEditing && windowInfo.isWindowFocused"))
        assertTrue(header.contains("searchFieldHadFocus = false"))
        assertTrue(header.contains("onSearchEditingChange(false)"))
        assertTrue(header.contains("keyboardController?.hide()"))
        assertTrue(header.contains("KeyboardOptions(imeAction = ImeAction.Search)"))
        assertTrue(header.contains("KeyboardActions("))
        assertTrue(header.contains("onSearchDone()"))
        assertTrue(header.contains("if (isTv && searchEditing)"))
        assertTrue(header.contains("else if (!searchExpanded)"))
        assertFalse(header.contains("delay("))
        assertFalse(header.contains("while ("))
        // Physical BACK KeyDown/KeyUp share one gesture ownership even after editing flips false.
        assertTrue(header.contains("(backSequenceConsumed || searchEditing)"))
        assertTrue(header.contains("when (event.type)"))
        assertTrue(header.contains("KeyEventType.KeyDown -> {"))
        assertTrue(header.contains("if (!backSequenceConsumed) {"))
        assertTrue(header.contains("backSequenceConsumed = true"))
        assertTrue(header.contains("onSearchEditingChange(false)"))
        assertTrue(header.contains("KeyEventType.KeyUp -> {"))
        assertTrue(header.contains("backSequenceConsumed = false"))
        assertTrue(header.contains("event.key == Key.Enter || event.key == Key.DirectionCenter"))

        val poster = section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        assertTrue(poster.contains("private data class CatalogSearchDoneRequest(") ||
            shell.contains("private data class CatalogSearchDoneRequest("))
        assertTrue(shell.contains("private data class CatalogSearchDoneRequest(\n    val requestId: Long,\n    val input: CatalogScreenModelInput,\n)"))
        assertTrue(poster.contains("var pendingSearchDoneFocusRequest by remember(destination)"))
        assertTrue(poster.contains("onCatalogSearchQueryChange: (String) -> Unit = { query ->"))
        assertTrue(poster.contains("if (query != state.searchQuery) pendingSearchDoneFocusRequest = null"))
        assertTrue(poster.contains("input = modelInput"))
        assertTrue(poster.contains("pendingSearchDoneFocusRequest = null"))
        assertTrue(poster.contains("val exactSearchModel = keyedModel?.takeIf { it.input == modelInput }"))
        assertTrue(poster.contains("request.input == modelInput && exactSearchModel?.input == request.input"))
        assertTrue(poster.contains("if (request.input != modelInput)"))
        assertTrue(poster.contains("if (exact.input != request.input) return@LaunchedEffect"))
        assertTrue(poster.contains("if (count == 0 && pendingSearchDoneFocusRequest?.requestId == request.requestId)"))
        assertTrue(poster.contains("val activeSearchDoneFocusKey = activeSearchDoneRequest?.let { request ->"))
        assertTrue(poster.contains("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L"))
        assertTrue(poster.contains("searchDoneFocusKey = activeSearchDoneFocusKey"))
        assertTrue(poster.contains("onSearch = onCatalogSearchQueryChange"))
        assertTrue(poster.contains("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L"))
        assertTrue(poster.contains("categoryContentFocusRequest = null"))
        assertTrue(poster.contains("categoryFocusRestoreController.cancel()"))

        val grid = source("app/src/main/java/sa/hulksa/player/ui/screens/TvCatalogGrid.kt")
        assertTrue(grid.contains("searchDoneFocusKey: String = \"\""))
        assertTrue(grid.contains("if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect"))
        assertTrue(grid.contains("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, contentKeys, searchEditing)"))
        assertTrue(grid.contains("val expectedKey = searchDoneFocusKey.ifBlank { firstKey.orEmpty() }"))
        assertTrue(grid.contains("firstKey == null || expectedKey.isEmpty() || firstKey != expectedKey || expectedKey !in contentKeyIndex"))
        assertTrue(grid.contains("contentKeys.firstOrNull() == expectedKey"))
        assertTrue(grid.contains("!editingState.value && contentKeys.firstOrNull() == expectedKey"))
        assertTrue(grid.contains("onSearchDoneFocusApplied(requestId)"))
        assertFalse(grid.contains("delay("))

        val history = section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        assertTrue(history.contains("searchDoneFocusKey: String = \"\""))
        assertTrue(history.contains("if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect"))
        assertTrue(history.contains("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, entries, searchEditing)"))
        assertTrue(history.contains("val expectedKey = searchDoneFocusKey.ifBlank { firstEntry?.key.orEmpty() }"))
        assertTrue(history.contains("entries.firstOrNull()?.key == expectedKey"))
        assertTrue(history.contains("entries.none { it.key == expectedKey }"))
        assertTrue(history.contains("onSearchDoneFocusApplied(requestId)"))
        assertFalse(history.contains("delay("))
    }

    @Test
    fun r04lFix1ContractRecordsSearchOwnershipAndGeometryCorrection() {
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
            .replace(Regex("\\s+"), " ")
        for (needle in listOf(
            "r04l-fix1 bounded Sol independent-review correction (recorded 2026-12-30",
            "IME visibility dropping after being visible does not by itself end editing",
            "temporary IME/window transitions are distinguished from intentional BACK/Done/close dismissal and genuine in-window focus transfer",
            "exact current query, category, destination and model input identity",
            "focus moves to the first attached matching result only after that exact projection is available",
            "physical Back KeyDown that ends editing owns its matching KeyUp",
            "five full 40px rows plus a clipped 25px sixth row",
            "six full 38px rows",
            "original r04l measurements remain preserved",
            "Host assertions remain separate from physical IME qualification",
            "capture remains OFF",
        )) {
            assertTrue(
                "contract missing r04l-fix1 clause: $needle",
                contract.contains(needle.replace(Regex("\\s+"), " ")),
            )
        }
    }
}
