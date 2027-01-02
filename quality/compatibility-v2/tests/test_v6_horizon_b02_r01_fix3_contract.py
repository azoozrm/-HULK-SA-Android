from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
UI = SRC / "ui"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonB02R01Fix3ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_fix2_live_category_label_and_contract_preserved(self) -> None:
        contract = self.read(CONTRACT)
        self.assertIn("r01-fix2 correction amendment (2026-12-31)", contract)
        shell = self.read(UI / "screens/MainShellScreen.kt")
        state = self.read(UI / "screens/LiveTvProMainState.kt")
        self.assertIn('label = "متابعة المشاهدة"', shell)
        self.assertIn('name = "متابعة المشاهدة"', state)
        self.assertNotIn('"اخر مشاهدة"', shell)
        self.assertNotIn('name = "اخر مشاهدة"', state)
        wrapper = self.section(shell, "private fun LiveV6CategoryPane(", "/** Distinct truthful Live empty-state copy")
        self.assertIn('allLabel = "كل القنوات"', wrapper)
        self.assertIn("recentCategoryId = LIVE_TV_PRO_MAIN_RECENT_CATEGORY", wrapper)

    def test_live_drawer_constrained_to_actual_safe_interactive_pane(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        live = self.section(shell, "private fun LiveCatalogScreen(", "private fun LivePreviewStage(")
        self.assertIn("val drawerSafePane: V6PaneRect? = when (livePanePlan.mode)", live)
        for mode in ("V6ScreenPaneMode.BOOK_SPLIT", "V6ScreenPaneMode.TABLETOP_STACK", "V6ScreenPaneMode.SINGLE_LARGEST"):
            self.assertIn(mode, live)
        self.assertIn('testTag("v6-live-category-drawer-pane")', live)
        self.assertIn("absoluteOffset(safeLeft.dp, drawerSafePane.topDp.dp)", live)
        self.assertIn("val sheetWidth = if (catalogFamily == AstraDeviceFamily.PHONE)", live)
        # Full-window scrim remains a sibling outside the constrained interactive pane; the
        # drawer overlay pins its children to absolute top-left so RTL does not shift the pane.
        self.assertIn(
            "Box(\n            modifier = Modifier.fillMaxSize(),\n            contentAlignment = AbsoluteAlignment.TopLeft,\n        ) {",
            live,
        )
        self.assertIn("detectTapGestures { closeDrawer() }", live)
        # No hardcoded hinge/pane pixel or dp dimensions in the Live drawer constraint path.
        drawer_tail = live[live.index("val drawerSafePane: V6PaneRect?"):]
        self.assertIsNone(re.search(r"\b(378|402|500|524)\b", drawer_tail))

    def test_live_category_manager_opt_in_fold_safe_pane_only(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        manager = self.section(shell, "internal fun CategoryManagerDialog(", "private fun LiveCategoryManagerRow(")
        self.assertIn("centeredTvPanel: Boolean = false", manager)
        self.assertIn("foldSafePane: Boolean = false", manager)
        self.assertIn('testTag("category-manager-fold-pane")', manager)
        self.assertIn("v6LocalPanePlan(", manager)
        self.assertIn("?.takeIf { it.mode != V6ScreenPaneMode.CONTINUOUS }", manager)
        calls = [m.start() for m in re.finditer(r"CategoryManagerDialog\(", shell)]
        # Ignore the function declaration; three callsites exist (Movies, Series, Live).
        call_blocks = []
        for start in calls:
            if "internal fun CategoryManagerDialog(" in shell[max(0, start - 40):start + 40]:
                continue
            end = shell.find(")", start)
            # Find the matching closing paren of the call.
            depth = 0
            pos = start + len("CategoryManagerDialog(") - 1
            while pos < len(shell):
                ch = shell[pos]
                if ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
                    if depth == 0:
                        break
                pos += 1
            call_blocks.append(shell[start : pos + 1])
        self.assertEqual(2, len(call_blocks), "expected shared Catalog and Live CategoryManagerDialog callsites")
        opt_indices = [i for i, b in enumerate(call_blocks) if "foldSafePane =" in b]
        self.assertEqual(1, len(opt_indices), "only Live opts into fold-safe manager pane")
        opt_in = call_blocks[opt_indices[0]]
        self.assertIn("liveStyle = true", opt_in)
        self.assertIn("centeredTvPanel = isTv", opt_in)
        for i, block in enumerate(call_blocks):
            if i == opt_indices[0]:
                continue
            self.assertNotIn("foldSafePane", block)

    def test_live_category_pane_width_measurement_not_keyed_on_whole_counts_map(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        live = self.section(shell, "private fun LiveCatalogScreen(", "private fun LivePreviewStage(")
        start = live.index("val measuredLiveCategoryPaneMinWidthDp = remember(")
        block = live[start : start + 500]
        self.assertIn("liveCategoryAllCount", block)
        self.assertIn("liveCategoryFavoritesCount", block)
        self.assertIn("liveCategoryRecentCount", block)
        self.assertNotIn("liveCategoryCounts,", block)


if __name__ == "__main__":
    unittest.main()
