from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
ADAPTIVE = SRC / "ui/adaptive/AstraV6Layout.kt"
ADAPTIVE_UI = SRC / "ui/adaptive/AdaptiveUi.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
ROUND04_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/AstraV6Round04ContractTest.kt"


class V6HorizonR04dContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_phone_flat_hero_uses_accepted_content_driven_floor(self) -> None:
        adaptive = self.read(ADAPTIVE)
        phone_flat = self.section(adaptive, "AstraDeviceFamily.PHONE_FLAT -> {", "AstraDeviceFamily.TABLET -> {")
        self.assertIn("heightDp = 15.5f * u", phone_flat)
        self.assertNotIn("width / 1.85f", phone_flat)
        self.assertNotIn("17.5f * u", phone_flat)
        self.assertIn("effectiveHeroHeightDp grows this floor", phone_flat)
        self.assertIn("titleU = when {", phone_flat)
        self.assertIn("displayFace", phone_flat)
        self.assertIn("maxLines = if (!displayFace || largeType) 2 else 1", phone_flat)

    def test_compact_touch_window_unit_and_header_helpers(self) -> None:
        adaptive_ui = self.read(ADAPTIVE_UI)
        self.assertIn("fun v6CompactTouchWindow(widthDp: Float, heightDp: Float): Boolean =", adaptive_ui)
        self.assertIn("widthDp < 600f || (heightDp < 500f && widthDp < 1000f)", adaptive_ui)
        self.assertIn("compactTouch: Boolean? = null", adaptive_ui)
        self.assertIn("val compact = compactTouch ?: v6CompactTouchWindow(usableW, usableH)", adaptive_ui)

        adaptive = self.read(ADAPTIVE)
        self.assertIn("internal fun astraHeaderLite(", adaptive)
        self.assertIn("internal fun astraHeaderSlimRow(", adaptive)
        self.assertIn("internal fun astraHeaderFlexibleTabs(", adaptive)
        self.assertIn("AstraDeviceFamily.PHONE_FLAT -> usableWidthDp < 810f", adaptive)
        self.assertIn("AstraDeviceFamily.PHONE -> false", adaptive)
        self.assertIn("lite && family != AstraDeviceFamily.PHONE", adaptive)

    def test_shell_header_restores_inline_utilities_and_preserves_overflow(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "internal fun HorizonV6ShellHeader(", "private fun V6ShellGlyphButton(") \
            if "private fun V6ShellGlyphButton(" in shell[shell.index("internal fun HorizonV6ShellHeader("):] \
            else shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("astraHeaderLite(", header)
        self.assertIn("astraHeaderSlimRow(", header)
        self.assertIn("astraHeaderFlexibleTabs(", header)
        self.assertIn("val utilityTouchMinDp = if (spec.touchMinimumPx) 48f else 40f", header)
        self.assertIn("val utilityButtonWidthDp = maxOf(visualCircleDp.value, utilityTouchMinDp)", header)
        self.assertIn("val fit = v6HeaderUtilityPolicy(", header)
        self.assertIn("inlineUtilityWidthsDp = inlineUtilityWidths", header)
        self.assertIn("overflowUtilityWidthsDp = overflowUtilityWidths", header)
        self.assertIn("val overflow = !isPhonePortrait &&", header)
        self.assertIn("(slimRow || fit.policy == V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW)", header)
        self.assertIn("!fit.tabsFitComplete", header)
        self.assertIn("actualTabWidthsPx", header)
        self.assertIn("v6TabRevealScrollTargetPx(", header)
        self.assertIn(".onSizeChanged { size ->", header)
        self.assertIn("tabScrollState.scrollTo(desiredInt)", header)
        self.assertIn("Modifier.weight(1f)", header)
        self.assertIn(".horizontalScroll(tabScrollState)", header)
        self.assertIn("if (!flexibleTabs) {", header)
        self.assertIn("val compactFlatHeader = family == AstraDeviceFamily.PHONE_FLAT", header)
        self.assertIn("horizontalPaddingDp = tabHorizontalPaddingDp", header)
        components = self.read(REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt")
        self.assertIn("horizontalPaddingDp: Dp? = null", components)
        self.assertIn("horizontal = horizontalPaddingDp ?: if (compact) 12.dp else 21.dp", components)
        self.assertIn("if (isPhonePortrait || overflow) {", header)
        self.assertIn("TvFittedBrandMark(Modifier.size(markSize))", header)
        self.assertIn('contentDescription = "NEO 4K"', self.read(REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/components/TvRailBrandLogo.kt"))
        self.assertIn('text = "المزيد"', header)
        self.assertIn("onSwitchProfile", header)
        self.assertIn("onOpenNotifications", header)
        self.assertIn("onRefresh", header)
        self.assertIn("v6ShellUtilityOrder(", header)
        self.assertIn("downloadsEnabled = downloadsEnabled", header)

    def test_contract_records_r04d_corrections_and_evidence(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        self.assertIn("r04d pre-sign corrections (recorded 2026-12-24)", contract)
        self.assertIn("content-driven hero floor `15.5 U`", contract)
        self.assertIn("compact landscape at `>= 810 dp`", contract)
        self.assertIn("flexible/scrollable tab row", contract)
        self.assertIn("Compact/short windows (`W < 600` or `H < 500 && W < 1000`)", contract)
        self.assertIn("rounds/r04d/", contract)
        # Earlier accepted markers stay intact.
        self.assertIn("r04c pre-sign corrections (recorded 2026-12-24)", contract)
        self.assertIn("r04b visual correction records", contract)

    def test_round04_test_covers_r04d_geometry_and_header_policy(self) -> None:
        test = self.read(ROUND04_TEST)
        self.assertIn("r04dPhoneFlatHeroUsesAcceptedContentDrivenFloorAndInitialViewportBudget", test)
        self.assertIn("r04dHeaderUtilityPresentationMatchesAstraAcrossFamilies", test)
        self.assertIn("v6CompactTouchWindow", test)
        self.assertIn("astraHeaderSlimRow", test)
        self.assertIn("astraHeaderFlexibleTabs", test)


if __name__ == "__main__":
    unittest.main()
