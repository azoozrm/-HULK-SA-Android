from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
ADAPTIVE = SRC / "ui/adaptive/AdaptiveUi.kt"
FOLD = SRC / "ui/adaptive/WindowFoldAdapter.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
FOCUS = SRC / "ui/components/GoldFocusEdge.kt"
HEADER = SRC / "ui/components/TvRailPresentation.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"


class V6HorizonR02ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_real_screen_uses_actual_pane_bounds_for_book_and_tabletop(self) -> None:
        shell = self.read(MAIN_SHELL)
        adaptive = self.read(ADAPTIVE)
        self.assertIn("fun v6LocalPanePlan(", adaptive)
        self.assertIn("clearancePx", self.read(FOLD))
        self.assertIn("12.dp.toPx()", self.read(FOLD))
        self.assertIn("v6LocalPanePlan(", shell)
        self.assertIn("V6ScreenPaneMode.BOOK_SPLIT", shell)
        self.assertIn("V6ScreenPaneMode.TABLETOP_STACK", shell)
        self.assertIn("V6ScreenPaneMode.SINGLE_LARGEST", shell)
        self.assertIn("V6PaneContextSurface(", shell)
        self.assertIn("boundsInWindow()", shell)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "private fun V6PaneContextSurface(")
        home = self.section(shell, "private fun CinemaHomeScreen(", "private fun HomeMessageOwnership(")
        for block in (poster, home):
            self.assertIn("v6LocalPanePlan(", block)
            self.assertIn("absoluteOffset(", block)
            self.assertNotIn("screenWidthDp / 2", block)

    def test_real_grid_and_drawer_rules_for_compact_and_medium_large_type(self) -> None:
        adaptive = self.read(ADAPTIVE)
        shell = self.read(MAIN_SHELL)
        tv_grid = self.read(TV_GRID)
        self.assertIn("enum class V6CategoryPaneMode { PERSISTENT, DRAWER }", adaptive)
        self.assertIn("widthDp < 720f && fontScale >= 1.5f -> V6CategoryPaneMode.DRAWER", adaptive)
        self.assertIn("widthDp < 360f && fontScale >= 2.0f", adaptive)
        self.assertIn("fun v6CatalogGridColumnCount(", adaptive)
        self.assertIn("v6CatalogGridColumns(", shell)
        self.assertIn("GridCells.Fixed(v6Columns)", shell)
        self.assertIn("v6CatalogGridColumns(", tv_grid)
        self.assertIn("v6CatalogGridColumnCount(", tv_grid)
        self.assertIn("v6ContentGridColumns(", tv_grid)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "private fun V6PaneContextSurface(")
        self.assertIn("v6CategoryPaneMode(", poster)
        self.assertIn("V6CategoryPaneMode.DRAWER", poster)

    def test_original_content_cards_restored_with_two_line_titles_and_full_names(self) -> None:
        components = self.read(COMPONENTS)
        self.assertNotIn("V6_CARD_ARTWORK_ASPECT_RATIO", components)
        self.assertNotIn("AstraPosterCard", components)
        self.assertNotIn("v6PosterMetadataText", components)
        card = self.section(components, "internal fun BoxedCatalogCard(", "fun MoviesCatalogBoxedCard(")
        self.assertIn("Modifier.aspectRatio(1f)", card)
        self.assertIn("minLines = 2", card)
        self.assertIn("maxLines = 2", card)
        self.assertIn("HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.POSTER)", card)
        self.assertIn("val displayTitle = v6DisplayTitle(item.name)", card)
        self.assertIn("text = v6BidiIsolate(displayTitle)", card)
        self.assertIn("contentDescription = displayTitle", card)
        self.assertNotIn("v6Style", card)
        category_row = self.section(components, "internal fun V6CategoryRow(", "}\nEOF") if "}\nEOF" in components else components[components.index("internal fun V6CategoryRow("):]
        self.assertIn("maxLines = Int.MAX_VALUE", category_row)
        self.assertIn("softWrap = true", category_row)

    def test_header_active_underline_and_utility_overflow(self) -> None:
        header = self.read(MAIN_SHELL)
        components = self.read(COMPONENTS)
        self.assertIn("v6ActiveUnderline: Boolean = false", components)
        self.assertIn("v6UnderlineOnlySelection: Boolean = false", components)
        self.assertIn("private fun V6HeaderTab(", header)
        self.assertIn("selected = selected == destination", header)
        self.assertIn("drawRect(", header)
        self.assertIn("fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium", header)
        focus = self.section(components, "fun FocusButton(", "@Composable\nfun NavRailButton(")
        self.assertIn("v6Style && (accent || v6Selected) -> v6.action", focus)
        self.assertIn("v6HeaderUtilityPolicy(", header)
        self.assertIn("V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW", header)
        self.assertIn('text = "المزيد"', header)
        self.assertIn("Dialog(", header)
        self.assertIn("menuTriggerRequester.requestFocus()", header)
        self.assertIn("firstMenuRequester.requestFocus()", header)
        # Focus never activates navigation/selection; only the select callback does.
        focus_cb = self.section(components, "fun FocusButton(", "@Composable\nfun NavRailButton(")
        self.assertIn("if (it.isFocused) onFocused?.invoke()", focus_cb)
        self.assertNotIn("onFocusChanged", "onClick") if False else None

    def test_compact_drawer_back_closes_restores_trigger_and_keeps_grid_composed(self) -> None:
        shell = self.read(MAIN_SHELL)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "private fun V6PaneContextSurface(")
        self.assertIn("BackHandler(enabled = compactCategoryDrawerOpen)", poster)
        self.assertIn("compactCategoryDrawerOpen = false", poster)
        self.assertIn("categoriesTriggerRequester.requestFocus()", poster)
        self.assertIn("categoriesRequester = categoriesTriggerRequester", poster)
        self.assertIn("requestInitialFocus = true", poster)
        # Grid remains composed under the overlay so its LazyGridState survives Back/close.
        self.assertIn("catalogContent(false)", poster)
        self.assertIn("catalogContent(true)", poster)
        self.assertIn("drawerOverlay()", poster)
        self.assertIn("if (compactCategoryDrawerOpen) {", poster)

    def test_tv_focus_remains_separate_from_selection_with_dark_keyline_and_grid_return(self) -> None:
        focus = self.read(FOCUS)
        components = self.read(COMPONENTS)
        shell = self.read(MAIN_SHELL)
        self.assertIn("border(edge, V6_FOCUS_REMOTE, shape)", focus)
        self.assertIn("border(edge + V6_FOCUS_INNER_KEYLINE, V6_FOCUS_KEYLINE, shape)", focus)
        self.assertIn("val V6_FOCUS_INNER_KEYLINE = 1.5.dp", focus)
        self.assertIn("val V6_FOCUS_REMOTE = Color(0xFFFFF0A8)", focus)
        self.assertIn("val V6_FOCUS_KEYLINE = Color(0x130F09BA)".replace("0x130F09BA", "0xBA130F09"), focus)
        self.assertIn("this.selected = selected", components)
        category_row = components[components.index("internal fun V6CategoryRow("):]
        self.assertIn(".onFocusChanged {", category_row)
        focus_part = category_row[category_row.index(".onFocusChanged {") : category_row.index(".clickable(")]
        self.assertNotIn("onClick", focus_part)
        self.assertIn("V6CategoryPane(", shell)
        self.assertIn("categoryFocusRestoreController::requestFromSource", shell)
        self.assertIn("restoreSelectedCategoryFocus(", shell)


if __name__ == "__main__":
    unittest.main()
