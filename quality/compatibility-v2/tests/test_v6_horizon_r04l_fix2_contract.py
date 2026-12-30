from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
POLICY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04lFix2PolicyTest.kt"


class V6HorizonR04lFix2ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_search_and_done_actions_share_exact_submission_and_immediate_query_capture(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        for needle in (
            "val submitSearch: () -> Unit = {",
            "onSearch = { submitSearch() },",
            "onDone = { submitSearch() },",
            "keyboardController?.hide()",
            "onSearchDone()",
            "KeyboardOptions(imeAction = ImeAction.Search)",
            "(backSequenceConsumed || searchEditing)",
            "KeyEventType.KeyDown -> {",
            "KeyEventType.KeyUp -> {",
            "event.key == Key.Enter || event.key == Key.DirectionCenter",
            "searchFieldHadFocus && searchEditing && windowInfo.isWindowFocused",
        ):
            self.assertIn(needle, header)
        self.assertNotIn("WindowInsets.isImeVisible", header)
        self.assertNotIn("hadImeVisible", header)
        self.assertNotIn("delay(", header)
        self.assertNotIn("while (", header)

        poster = self.section(shell, "internal fun PosterCatalogScreen(", "internal fun resolveLivePreview(")
        for needle in (
            "var latestSearchQuery by remember(destination) { mutableStateOf(state.searchQuery) }",
            "if (latestSearchQuery != state.searchQuery) latestSearchQuery = state.searchQuery",
            "latestSearchQuery = query",
            "if (query != state.searchQuery) pendingSearchDoneFocusRequest = null",
            "if (!isTv || tvCatalogSearchEditing)",
            "if (latestSearchQuery == modelInput.query)",
            "input = modelInput",
            "query = latestSearchQuery",
            "pendingSearchDoneFocusRequest = CatalogSearchDoneRequest(",
            "requestId = nextSearchDoneFocusRequestId",
            "onSearch = onCatalogSearchQueryChange",
            "searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L",
            "searchDoneFocusKey = activeSearchDoneFocusKey",
        ):
            self.assertIn(needle, poster)
        self.assertNotIn("delay(", poster)
        self.assertNotIn("WindowInsets.isImeVisible", poster)

        history = self.section(shell, "private fun BoxedHistoryGrid(", "private fun DiagnosticsCenter(")
        for needle in (
            "searchDoneFocusKey: String = \"\"",
            "if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect",
            "val expectedKey = searchDoneFocusKey.ifBlank { firstEntry?.key.orEmpty() }",
            "entries.firstOrNull()?.key == expectedKey",
            "onSearchDoneFocusApplied(requestId)",
        ):
            self.assertIn(needle, history)
        self.assertNotIn("delay(", history)

    def test_contract_records_r04l_fix2_search_and_continue_watching_correction(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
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
        ):
            self.assertIn(" ".join(needle.split()), contract, needle)
        self.assertTrue(POLICY.is_file())
        policy = self.read(POLICY)
        self.assertIn("searchAndDoneImeActionsShareExactSubmissionAndImmediateQueryOwnership", policy)
        self.assertIn("r04lFix2ContractRecordsSearchDoneAndContinueWatchingEvidence", policy)


if __name__ == "__main__":
    unittest.main()
