package sa.hulksa.player.ui.screens

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HorizonGoldR04lFix2PolicyTest {
    private fun source(path: String): String =
        listOf(File(path), File("../$path")).firstOrNull { it.isFile }?.readText()
            ?: error("missing source $path")

    private fun section(source: String, start: String, end: String): String =
        source.substring(source.indexOf(start), source.indexOf(end, source.indexOf(start)))

    @Test
    fun searchAndDoneImeActionsShareExactSubmissionAndImmediateQueryOwnership() {
        val shell = source("app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt")
        val header = section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        assertTrue(header.contains("val submitSearch: () -> Unit = {"))
        assertTrue(header.contains("onSearch = { submitSearch() },"))
        assertTrue(header.contains("onDone = { submitSearch() },"))
        assertTrue(header.contains("keyboardController?.hide()"))
        assertTrue(header.contains("onSearchDone()"))
        assertTrue(header.contains("KeyboardOptions(imeAction = ImeAction.Search)"))
        assertTrue(header.contains("(backSequenceConsumed || searchEditing)"))
        assertTrue(header.contains("KeyEventType.KeyDown -> {"))
        assertTrue(header.contains("KeyEventType.KeyUp -> {"))
        assertTrue(header.contains("event.key == Key.Enter || event.key == Key.DirectionCenter"))
        assertTrue(header.contains("searchFieldHadFocus && searchEditing && windowInfo.isWindowFocused"))
        assertFalse(header.contains("WindowInsets.isImeVisible"))
        assertFalse(header.contains("hadImeVisible"))
        assertFalse(header.contains("delay("))
        assertFalse(header.contains("while ("))

        val poster = section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        assertTrue(poster.contains("var latestSearchQuery by remember(destination) { mutableStateOf(state.searchQuery) }"))
        assertTrue(poster.contains("if (latestSearchQuery != state.searchQuery) latestSearchQuery = state.searchQuery"))
        assertTrue(poster.contains("latestSearchQuery = query"))
        assertTrue(poster.contains("if (query != state.searchQuery) pendingSearchDoneFocusRequest = null"))
        assertTrue(poster.contains("if (!isTv || tvCatalogSearchEditing)"))
        assertTrue(poster.contains("if (latestSearchQuery == modelInput.query)"))
        assertTrue(poster.contains("input = modelInput"))
        assertTrue(poster.contains("query = latestSearchQuery"))
        assertTrue(poster.contains("pendingSearchDoneFocusRequest = CatalogSearchDoneRequest("))
        assertTrue(poster.contains("requestId = nextSearchDoneFocusRequestId"))
        assertTrue(poster.contains("onSearch = onCatalogSearchQueryChange"))
        assertTrue(poster.contains("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L"))
        assertTrue(poster.contains("searchDoneFocusKey = activeSearchDoneFocusKey"))
        assertFalse(poster.contains("delay("))
        assertFalse(poster.contains("WindowInsets.isImeVisible"))

        val history = section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        assertTrue(history.contains("searchDoneFocusKey: String = \"\""))
        assertTrue(history.contains("if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect"))
        assertTrue(history.contains("val expectedKey = searchDoneFocusKey.ifBlank { firstEntry?.key.orEmpty() }"))
        assertTrue(history.contains("entries.firstOrNull()?.key == expectedKey"))
        assertTrue(history.contains("onSearchDoneFocusApplied(requestId)"))
        assertFalse(history.contains("delay("))
    }

    @Test
    fun r04lFix2ContractRecordsSearchDoneAndContinueWatchingEvidence() {
        val contract = source("docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md")
            .replace(Regex("\\s+"), " ")
        for (needle in listOf(
            "r04l-fix2 bounded Sol independent-review correction (recorded 2026-12-30",
            "binds both the explicit IME Search action (`KeyboardActions.onSearch`) and the explicit IME Done action (`KeyboardActions.onDone`) to the same existing exact-submission behavior",
            "Submission synchronously captures the current final query even when the IME action follows the final character before recomposition or projection completion",
            "guards duplicate submission",
            "actual `v6-history-card` focus rather than `v6-catalog-card`",
            "uses a query whose expected history result differs from the previously displayed first history item",
            "proves no stale history focus while the projection is suspended and exact attached history-key focus after release with no activation for both Movies and Series",
            "production Continue Watching focus behavior requires no change",
            "r04l-fix2 amendment in §21.6",
            "Host assertions remain separate from physical IME qualification",
            "capture remains OFF",
        )) {
            assertTrue(
                "contract missing r04l-fix2 clause: $needle",
                contract.contains(needle.replace(Regex("\\s+"), " ")),
            )
        }
    }
}
