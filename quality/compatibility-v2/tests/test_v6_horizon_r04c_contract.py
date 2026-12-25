from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
HOME_FACTS = SRC / "ui/screens/HomeHeroFacts.kt"
HOME_POLICY = SRC / "ui/screens/HomeHeroCopyPolicy.kt"
BOTTOM_NAV = SRC / "ui/StableMobileBottomNavigation.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
HOME_BOUNDS_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HomeHeroFactBoundsPolicyTest.kt"
NAV_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/StableMobileBottomNavigationTest.kt"
ROUND04_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/AstraV6Round04ContractTest.kt"


class V6HorizonR04cContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_phone_fact_rows_center_measured_groups_without_positive_shift(self) -> None:
        policy = self.read(HOME_POLICY)
        helper = self.section(policy, "internal fun homeHeroFactRowRects(", "private fun isHomeHero")
        self.assertIn("centerHorizontal: Boolean = false", helper)
        self.assertIn("if (centerHorizontal) (parent - required) / 2 else 0", helper)
        self.assertIn("val rowRight = if (centerHorizontal) rowLeft + required else parent", helper)
        self.assertIn("if (required > parent) return null", helper)

        facts = self.read(HOME_FACTS)
        rows = self.section(facts, "private fun HomeHeroFactRows(", "@Composable\\nprivate fun HomeHeroFactEntryContent") if "@Composable\\nprivate fun HomeHeroFactEntryContent" in facts[facts.index("private fun HomeHeroFactRows("):] else facts[facts.index("private fun HomeHeroFactRows("):]
        self.assertIn("centerHorizontal = centerHorizontal", rows)
        self.assertNotIn("rowLeftOffset", rows)
        self.assertIn("rect.leftPx,", rows)

        bounds_test = self.read(HOME_BOUNDS_TEST)
        self.assertIn("r04c centered phone fact rows stay complete and inside the hero at 100 and 150 percent", bounds_test)
        self.assertIn("listOf(1f, 1.5f)", bounds_test)
        self.assertIn("centerHorizontal = true", bounds_test)

    def test_phone_dock_and_reserved_space_use_measured_icon_and_wrapped_label(self) -> None:
        nav = self.read(BOTTOM_NAV)
        self.assertIn("MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS = 4", nav)
        self.assertIn("stableMobileEntries.take(MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS)", nav)
        for label in ('"الرئيسية"', '"البث المباشر"', '"الافلام"', '"المسلسلات"'):
            self.assertIn(label, nav)
        self.assertIn("rememberTextMeasurer()", nav)
        self.assertIn("internal fun stableMobileNavigationItemHeightDp(", nav)
        self.assertIn("internal fun stableMobileNavigationReservedHeightDp(", nav)
        self.assertIn("measureStableMobileNavigationItemHeightDp(", nav)
        self.assertIn("internal fun stableMobileNavigationReservedHeight(", nav)
        self.assertIn("rememberStableMobileNavigationItemHeight(slotWidthDp)", nav)
        self.assertIn("maxLines = 2", nav)
        self.assertIn(".height(itemHeightDp)", nav)
        # Owner r04f amendment: original pre-V6 phone dock typography (8sp/8sp, Plex).
        self.assertIn("val fontSizeSp = stableMobileNavigationFontSizeSp(unitDp)", nav)
        self.assertIn("private fun stableMobileNavigationFontSizeSp(unitDp: Float): TextUnit = 8.sp", nav)
        self.assertIn("private fun stableMobileNavigationLineHeightSp(unitDp: Float): TextUnit = 8.sp", nav)
        self.assertIn("(unitDp * 1.6f).coerceIn(20f, 28f).dp", nav)

        nav_test = self.read(NAV_TEST)
        self.assertIn("wrappedAt150", nav_test)
        self.assertIn("stableMobileNavigationReservedHeightDp(wrappedAt150", nav_test)

    def test_tv_continue_watching_reserves_focus_clearance_in_both_states(self) -> None:
        components = self.read(COMPONENTS)
        card = self.section(components, "internal fun V6ContinueWatchingCard(", "@Composable\\ninternal fun BoxedCatalogCard(") if "@Composable\\ninternal fun BoxedCatalogCard(" in components[components.index("internal fun V6ContinueWatchingCard("):] else components[components.index("internal fun V6ContinueWatchingCard("):]
        self.assertIn("val density = LocalDensity.current", card)
        self.assertIn("val cardCornerRadiusDp = (unit * 1.0f).coerceIn(10f, 20f)", card)
        self.assertIn("val tvFocusInsetDp = v6CardTvFooterFocusInsetDp(", card)
        self.assertIn("cornerRadiusDp = cardCornerRadiusDp", card)
        self.assertIn(".padding(tvFocusInsetDp)", card)
        # Preserve the Continue Watching elements and canonical identity.
        self.assertIn(".aspectRatio(1.56f)", card)
        self.assertIn("PhysicalLeftProgressFill(", card)
        self.assertIn('.combinedClickable(', card)
        self.assertNotIn('contentDescription = "إزالة من المتابعة"', card)
        self.assertNotIn("removeFocused", card)
        self.assertIn("val displayTitle = v6DisplayTitle(historyPrimaryTitle(entry))", card)
        inset_block = card[card.index("val tvFocusInsetDp ="):card.index("val displayTitle =")]
        self.assertNotIn("showFocused", inset_block)
        self.assertNotIn("focused", inset_block)

        round04 = self.read(ROUND04_TEST)
        self.assertIn("r04cTvContinueWatchingFocusInsetKeepsEtaInsideAt150Percent", round04)

    def test_contract_records_r04c_pre_sign_corrections_and_evidence(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        self.assertIn("r04c pre-sign corrections (recorded 2026-12-24)", contract)
        self.assertIn("centered inside the full-width hero at 100% and 150% font scale", contract)
        self.assertIn("`البث المباشر` stays fully visible at 150%", contract)
        self.assertIn("`تبقى 42 د` inside the focus edge at 150%", contract)
        self.assertIn("actual V6 device, posture and font scale", contract)
        self.assertIn("asserts Book and Tabletop render modes before capture", contract)
        self.assertIn("existing P390R landscape cases", contract)
        self.assertIn("owner's latest Home layout where it supersedes the frozen HTML", contract)
        self.assertIn("rounds/r04c/", contract)


if __name__ == "__main__":
    unittest.main()
