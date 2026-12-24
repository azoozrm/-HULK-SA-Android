from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
TASKS_DIR = REPO_ROOT / "quality/compatibility-v2/tests"


class V6HorizonR04bContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_label_title_facts_actions_order_and_tv_footer_clearance(self) -> None:
        contract = self.read(CONTRACT)
        section = self.section(contract, "### 21.6 Components, shell and section bindings", "### 21.7")
        self.assertIn("visual order label, title, facts, then actions", section)
        self.assertIn("measured editorial label stays above the hero title", section)
        self.assertIn("hero remains full safe width", section)
        self.assertIn("Continue Watching stays its own row below it", section)
        self.assertIn("C05 footer title, metadata and quality badge are inset", section)
        self.assertIn("both physical", section)
        self.assertIn("lower corners", section)
        self.assertIn("normal and focused states", section)
        self.assertIn("69:100 artwork", section)
        self.assertIn("two-line title contract", section)
        self.assertIn("r04b visual correction", contract)
        self.assertIn("rounds/r04b/", contract)

    def test_hero_copy_placement_always_puts_measured_label_above_title(self) -> None:
        shell = self.read(MAIN_SHELL)
        placement = self.section(shell, "internal fun resolveHeroCopyPlacement(", "/** Non-phone hero artwork")
        self.assertNotIn("val genreTop = titleTop", placement)
        self.assertIn("val genreTop = height - band", placement)
        self.assertIn("val titleTop = genreTop + genreSlotPx", placement)
        self.assertIn("val factsTop = titleTop + titleSlotPx", placement)
        # The overflow fallback also anchors the label before the title.
        fallback = placement[placement.rindex("?: HeroCopyPlacement("):]
        self.assertIn("genreTopPx = 0", fallback)
        self.assertIn("titleTopPx = genreSlotPx + minimalSpacing.titleGenreGapPx", fallback)
        self.assertIn("factsTopPx = genreSlotPx + minimalSpacing.titleGenreGapPx", fallback)
        # Renderer places the measured label at the label slot and the title at the title slot.
        renderer = self.section(shell, "private fun HeroCopy(", "/**\n * Physical-left alignment for hero artwork")
        self.assertLess(
            renderer.index("labelPlaceable.place("),
            renderer.index("titlePlaceable.place("),
        )
        self.assertIn("y = placement.genreTopPx", renderer)
        self.assertIn("y = maxOf(placement.titleTopPx", renderer)

    def test_editorial_labels_colors_isolate_hero_width_and_continue_row_remain(self) -> None:
        shell = self.read(MAIN_SHELL)
        label = self.section(shell, "private fun HomeHeroSelectionLabel(", "private fun HeroCopy(")
        self.assertIn('ContentType.MOVIE -> "فيلم"', shell)
        self.assertIn('ContentType.SERIES -> "مسلسل"', shell)
        self.assertIn('val selectedText = "مختارات \\u2066NEO 4K\\u2069"', label)
        self.assertIn('val fullText = "$selectedText · $typeLabel"', label)
        self.assertIn("color = v6.action", label)
        self.assertIn("color = v6.secondary", label)
        self.assertIn("FontWeight.SemiBold", label)
        home = self.section(shell, "private fun CinemaHomeScreen(", "private fun HomeMessageOwnership(")
        self.assertIn("homeFeed", home)
        self.assertIn("HomeContinueWatchingSection(", home)
        self.assertIn("CinemaHero(", home)
        self.assertNotIn("v6SplitHeroWidth", shell)

    def test_tv_c05_footer_insets_title_metadata_quality_badge_inside_focus_band(self) -> None:
        components = self.read(COMPONENTS)
        helper = self.section(
            components,
            "internal fun v6CardTvFooterFocusInsetDp(",
            "/**\n * Ordered real artwork candidates",
        )
        self.assertIn("if (!isTelevision) return 0f", helper)
        self.assertIn("v6FocusEdgeWidthDp(", helper)
        self.assertIn("V6_FOCUS_INNER_KEYLINE.value", helper)
        self.assertIn("cornerRadiusDp", helper)
        self.assertIn("sqrt(2f)", helper)
        self.assertIn("return maxOf(focusBandDp, cornerClearanceDp)", helper)
        card = self.section(components, "private fun AstraPosterCard(", "internal fun V6ContinueWatchingCard(")
        self.assertIn("val tvFooterInsetDp = v6CardTvFooterFocusInsetDp(", card)
        self.assertIn("start = tvFooterInsetDp", card)
        self.assertIn("end = tvFooterInsetDp", card)
        self.assertIn("bottom = footerBottomPadding", card)
        self.assertIn("maxOf((unit * 0.09f).dp, tvFooterInsetDp)", card)
        # Focus state never changes footer padding/geometry.
        footer = card[card.index("Column(\n            modifier = Modifier"):]
        padding_block = footer[: footer.index(") {\n            Text(")]
        self.assertNotIn("showFocused", padding_block)
        self.assertNotIn("focused", padding_block)
        # Preserve the 69:100 artwork, two-line title and single clean quality badge.
        self.assertIn("Modifier.aspectRatio(V6_CARD_ARTWORK_ASPECT_RATIO)", card)
        self.assertIn("maxLines = 2", card)
        self.assertIn("minLines = 2", card)
        self.assertIn("val displayTitle = v6DisplayTitle(item.name)", card)
        self.assertIn("val cleanQuality = quality?.trim()?.takeIf(String::isNotBlank)", card)
        self.assertIn("Preserve one clean quality badge in the info row", card)
        self.assertIn("V6_CARD_ARTWORK_ASPECT_RATIO = 69f / 100f", components)

    def test_focused_regression_checks_exist_for_hero_order_and_tv_footer(self) -> None:
        hero_test = self.read(
            REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HomeHeroCopyLayoutPolicyTest.kt",
        )
        self.assertIn("r04b every placement fallback keeps label title facts actions order", hero_test)
        card_test = self.read(
            REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/AstraV6Round04ContractTest.kt",
        )
        self.assertIn("r04bMeasuredHeroOrderIsLabelTitleFactsActionsAcrossFamiliesTitlesScalesAndFoldPostures", card_test)
        self.assertIn("r04bTvC05FooterClearanceCoversMeasuredFocusStrokeKeylineAndLowerCorners", card_test)
        for marker in ("Fold book", "Fold tabletop", "Phone flat P390R", "1.25f", "2f"):
            self.assertIn(marker, card_test)


if __name__ == "__main__":
    unittest.main()
