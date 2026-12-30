from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
POLICY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04lFix1PolicyTest.kt"


class V6HorizonR04lFix1ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_r04l_fix1_search_and_geometry_correction(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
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
        ):
            self.assertIn(" ".join(needle.split()), contract, needle)
        self.assertIn("r04l-fix1 amendment in §21.6", contract)
        self.assertTrue(POLICY.is_file())
        policy = self.read(POLICY)
        self.assertIn("searchImeFocusSubmissionAndPhysicalBackOwnershipAreExplicit", policy)
        self.assertIn("r04lFix1ContractRecordsSearchOwnershipAndGeometryCorrection", policy)

    def test_header_distinguishes_ime_window_and_focus_transfer(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        self.assertNotIn("hadImeVisible", header)
        self.assertNotIn("WindowInsets.isImeVisible", header)
        self.assertIn("var searchFieldHadFocus by remember { mutableStateOf(false) }", header)
        self.assertIn("searchFieldHadFocus && searchEditing && windowInfo.isWindowFocused", header)
        self.assertIn("onSearchEditingChange(false)", header)
        self.assertIn("keyboardController?.hide()", header)
        self.assertIn("KeyboardOptions(imeAction = ImeAction.Search)", header)
        self.assertIn("onSearchDone()", header)
        self.assertNotIn("delay(", header)
        self.assertIn("(backSequenceConsumed || searchEditing)", header)
        self.assertIn("KeyEventType.KeyDown -> {", header)
        self.assertIn("KeyEventType.KeyUp -> {", header)
        self.assertIn("backSequenceConsumed = true", header)
        self.assertIn("backSequenceConsumed = false", header)

    def test_submission_binds_exact_input_and_cancels_obsolete_requests(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertIn(
            "private data class CatalogSearchDoneRequest(\n    val requestId: Long,\n    val input: CatalogScreenModelInput,\n)",
            shell,
        )
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        self.assertIn("var pendingSearchDoneFocusRequest by remember(destination)", poster)
        self.assertIn("input = modelInput", poster)
        self.assertIn("val exactSearchModel = keyedModel?.takeIf { it.input == modelInput }", poster)
        self.assertIn("request.input == modelInput && exactSearchModel?.input == request.input", poster)
        self.assertIn("if (request.input != modelInput)", poster)
        self.assertIn("if (exact.input != request.input) return@LaunchedEffect", poster)
        self.assertIn("if (count == 0 && pendingSearchDoneFocusRequest?.requestId == request.requestId)", poster)
        self.assertIn("val activeSearchDoneFocusKey = activeSearchDoneRequest?.let { request ->", poster)
        self.assertIn("searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L", poster)
        self.assertIn("searchDoneFocusKey = activeSearchDoneFocusKey", poster)
        self.assertIn("onSearch = onCatalogSearchQueryChange", poster)
        self.assertIn("if (query != state.searchQuery) pendingSearchDoneFocusRequest = null", poster)
        self.assertIn("pendingSearchDoneFocusRequest = null", poster)

    def test_grid_and_history_require_expected_first_key_and_yield_restore(self) -> None:
        shell = self.read(MAIN_SHELL)
        grid = self.read(TV_GRID)
        self.assertIn("searchDoneFocusKey: String = \"\"", grid)
        self.assertIn("if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect", grid)
        self.assertIn("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, contentKeys, searchEditing)", grid)
        self.assertIn("val expectedKey = searchDoneFocusKey.ifBlank { firstKey.orEmpty() }", grid)
        self.assertIn("expectedKey !in contentKeyIndex", grid)
        self.assertIn("!editingState.value && contentKeys.firstOrNull() == expectedKey", grid)
        self.assertIn("onSearchDoneFocusApplied(requestId)", grid)
        history = self.section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        self.assertIn("searchDoneFocusKey: String = \"\"", history)
        self.assertIn("if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect", history)
        self.assertIn("LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, entries, searchEditing)", history)
        self.assertIn("val expectedKey = searchDoneFocusKey.ifBlank { firstEntry?.key.orEmpty() }", history)
        self.assertIn("entries.firstOrNull()?.key == expectedKey", history)
        self.assertIn("entries.none { it.key == expectedKey }", history)
        self.assertIn("onSearchDoneFocusApplied(requestId)", history)
        self.assertNotIn("delay(", grid)
        self.assertNotIn("delay(", history)


if __name__ == "__main__":
    unittest.main()
