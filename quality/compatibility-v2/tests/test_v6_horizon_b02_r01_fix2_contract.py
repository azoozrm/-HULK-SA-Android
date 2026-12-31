from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
UI = SRC / "ui"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonB02R01Fix2ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    def test_contract_records_r01_fix2_amendment(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r01-fix2 correction amendment (2026-12-31)",
            "V6CategoryPane",
            "متابعة المشاهدة",
            "AbsoluteAlignment.TopLeft",
            "v6LocalPanePlan",
            "NavigationPosition",
            "viewport index/offset",
            "held D-pad measurement records expected and actual stable channel IDs",
            "not claimed as a speedup",
        ):
            self.assertIn(needle, contract)

    def test_live_category_uses_shared_pane_and_owner_recent_label(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        self.assertNotIn("v6_ic_tv", shell)
        wrapper_start = shell.index("private fun LiveV6CategoryPane(")
        wrapper_end = shell.index("/** Distinct truthful Live empty-state copy", wrapper_start)
        wrapper = shell[wrapper_start:wrapper_end]
        self.assertIn("allLabel = \"كل القنوات\"", wrapper)
        self.assertIn("recentCategoryId = LIVE_TV_PRO_MAIN_RECENT_CATEGORY", wrapper)
        self.assertIn("countTag = \"v6-live-category-count\"", wrapper)
        self.assertIn("manageTag = \"v6-live-category-manage\"", wrapper)
        self.assertNotIn("iconRes", wrapper)
        self.assertIn("background(v6.utility)", shell)
        self.assertIn(".padding(end = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", shell)
        self.assertIn(".padding(start = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", shell)
        self.assertIn("listOf(\"كل القنوات\", \"المفضلة\", \"متابعة المشاهدة\")", shell)
        self.assertIn('label = "متابعة المشاهدة"', shell)
        self.assertNotIn("\"اخر مشاهدة\"", shell)
        state = self.read(UI / "screens/LiveTvProMainState.kt")
        self.assertIn('name = "متابعة المشاهدة"', state)
        self.assertNotIn('name = "اخر مشاهدة"', state)

    def test_live_fold_and_details_safe_pane_corrections(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        self.assertIn("contentAlignment = AbsoluteAlignment.TopLeft", shell)
        self.assertIn('testTag("v6-live-tabletop-context")', shell)
        self.assertIn('testTag("v6-live-interactive-pane")', shell)
        self.assertIn('testTag("v6-live-book-right")', shell)
        self.assertIn('testTag("v6-live-book-left")', shell)
        details = self.read(UI / "screens/DetailsProScreens.kt")
        self.assertIn("v6LocalPanePlan(", details)
        self.assertIn('testTag("v6-details-fold-context")', details)
        self.assertIn('testTag("v6-details-interactive-pane")', details)
        self.assertIn("V6DetailsFoldContextSurface(", details)
        # Both Movie and Series touch/fold Owners resolve actual pane plans.
        self.assertGreaterEqual(details.count("val detailsPanePlan = v6LocalPanePlan("), 1)
        self.assertIn("val seriesPanePlan = v6LocalPanePlan(", details)
        actions = self.read(UI / "screens/MoviesApprovedUi.kt")
        self.assertIn("focusedActionPosition", actions)
        self.assertIn("restoreActionPosition", actions)

    def test_search_viewport_and_series_return_focus_owners(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        self.assertIn("val viewportItemIndex: Int = -1", shell)
        self.assertIn("val viewportItemScrollOffset: Int = 0", shell)
        search = self.read(UI / "ProfileSmartSearchLayer.kt")
        self.assertIn("rememberedViewportIndex", search)
        self.assertIn("rememberedViewportOffset", search)
        self.assertIn("exactViewportRestore", search)
        self.assertIn("initialFirstVisibleItemScrollOffset =", search)
        series = self.read(UI / "screens/DetailsProTvPolishScreens.kt")
        self.assertIn("returnEpisodeId", series)
        self.assertIn("returnEpisodeFocusPending", series)
        self.assertIn("returnEpisodeFocusPending = false", series)


if __name__ == "__main__":
    unittest.main()
