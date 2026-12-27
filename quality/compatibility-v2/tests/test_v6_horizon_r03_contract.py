from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
FOLD = SRC / "ui/adaptive/WindowFoldAdapter.kt"
ADAPTIVE = SRC / "ui/adaptive/AdaptiveUi.kt"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"


class V6HorizonR03ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_window_local_folding_bounds_do_not_subtract_nonzero_window_origin(self) -> None:
        fold = self.read(FOLD)
        self.assertIn("fun v6WindowLocalFoldFeatures(", fold)
        self.assertIn("FoldingFeature bounds are window-local", fold)
        self.assertIn("windowBoundsPx = windowBoundsForFeatures", fold)
        self.assertNotIn("mapped.leftPx - originX", fold)
        self.assertNotIn("mapped.topPx - originY", fold)
        self.assertNotIn("originX", fold)
        self.assertNotIn("originY", fold)

    def test_zero_width_or_height_separating_line_fold_removes_twelve_dp_each_side(self) -> None:
        fold = self.read(FOLD)
        usable = self.section(fold, "fun v6UsablePanes(", "fun v6LargestSafePane(")
        self.assertIn("feature.rightPx >= feature.leftPx", usable)
        self.assertIn("feature.bottomPx >= feature.topPx", usable)
        self.assertNotIn("it.rightPx > it.leftPx &&", usable)
        self.assertIn("clearancePx", usable)
        self.assertIn("12.dp.toPx()", fold)

    def test_single_usable_safe_pane_is_retained_after_clipping(self) -> None:
        adaptive = self.read(ADAPTIVE)
        plan = self.section(adaptive, "fun v6LocalPanePlan(", "data class V6SafeInsets")
        self.assertNotIn("paneBoundsPx.size < 2", plan)
        self.assertIn("localPanes.size == 1", plan)
        self.assertIn("single_safe_pane_retained", plan)
        self.assertIn("V6ScreenPaneMode.SINGLE_LARGEST", plan)

    def test_content_grid_classifies_continuous_safe_viewport_and_uses_measured_cell_fit(self) -> None:
        adaptive = self.read(ADAPTIVE)
        shell = self.read(MAIN_SHELL)
        helper = self.section(adaptive, "fun v6ContentGridColumns(", "enum class V6CategoryPaneMode")
        self.assertIn("viewportWidthDp", helper)
        self.assertIn("viewportHeightDp", helper)
        self.assertIn("gridWidthDp", helper)
        self.assertIn("gridHeightDp", helper)
        self.assertIn("paneConstrained", helper)
        self.assertIn("v6WindowBucket(safeWidth, safeHeight, isTelevision)", helper)
        self.assertIn("availableCellWidth", helper)
        self.assertIn("fitColumns", helper)
        grid = self.section(shell, "private fun ContentGrid(", "private class MovieHistoryFocusRevealState")
        self.assertIn("v6CatalogGridColumns(", grid)
        self.assertIn("viewportWidthDp = v6Metrics.usableWidthDp", grid)
        self.assertIn("viewportHeightDp = v6Metrics.usableHeightDp", grid)
        self.assertIn("gridWidthDp = maxWidth.value", grid)
        self.assertIn("gridHeightDp = maxHeight.value", grid)
        self.assertIn("paneConstrained = v6PaneConstrained", grid)
        self.assertIn("v6CatalogGridColumnCount(", self.read(TV_GRID))  # TV/fold path remains preserved
        self.assertIn("v6ContentGridColumns(", self.read(TV_GRID))


if __name__ == "__main__":
    unittest.main()
