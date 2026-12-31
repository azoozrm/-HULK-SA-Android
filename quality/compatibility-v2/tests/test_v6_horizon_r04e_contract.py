from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
ADAPTIVE_UI = SRC / "ui/adaptive/AdaptiveUi.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
ADAPTIVE_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/adaptive/V6AdaptiveUiTest.kt"


class V6HorizonR04eContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_measured_header_fit_uses_real_widths_and_gaps(self) -> None:
        adaptive = self.read(ADAPTIVE_UI)
        fit = self.section(adaptive, "data class V6HeaderFit(", "fun v6TabRevealScrollTargetPx(")
        self.assertIn("val policy: V6HeaderUtilityPolicy", fit)
        self.assertIn("val tabsFitComplete: Boolean", fit)
        self.assertIn("fun groupWidth(widths: List<Float>, gap: Float)", fit)
        self.assertIn("brandGapDp + groupWidth(tabWidthsDp, tabGapDp)", fit)
        self.assertIn("inlineTotal <= availableWidthDp", fit)
        self.assertIn("V6HeaderUtilityPolicy.INLINE_ALL, tabsFitComplete = true", fit)
        self.assertIn("collapsedTotal <= availableWidthDp", fit)
        self.assertIn("V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW", fit)
        reveal = self.section(adaptive, "fun v6TabRevealScrollTargetPx(", "fun v6CompactTouchWindow(")
        self.assertIn("startPx += tabWidthsPx[index] + tabGapPx", reveal)
        self.assertIn("endPx > currentScrollPx + viewportPx -> endPx - viewportPx", reveal)
        self.assertIn("desiredPx.roundToInt().coerceIn(0, maxScrollPx)", reveal)

        test = self.read(ADAPTIVE_TEST)
        self.assertIn("r04eMeasuredHeaderFitCollapsesSecondaryUtilitiesBeforeClippingTabs", test)
        self.assertIn("phoneFlatFit(1f)", test)
        self.assertIn("phoneFlatFit(1.25f)", test)
        self.assertIn("phoneFlatFit(1.5f)", test)
        self.assertIn("phoneFlatFit(2f)", test)
        self.assertIn("assertFalse(\"tablet 200% needs genuine tab scrolling\", tablet200.tabsFitComplete)", test)
        self.assertIn("r04eTabRevealScrollTargetUsesMeasuredWidthsAndKeepsSelectedTabComplete", test)

    def test_header_collapses_secondary_utilities_before_clipping_tabs(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("val utilityButtonWidthDp = maxOf(visualCircleDp.value, utilityTouchMinDp)", header)
        self.assertIn("List(allUtilities.size) { utilityButtonWidthDp }", header)
        self.assertIn("List(2) { utilityButtonWidthDp }", header)
        self.assertIn("val fit = v6HeaderUtilityPolicy(", header)
        self.assertIn("availableWidthDp = headerAvailableWidthDp", header)
        self.assertIn("val headerAvailableWidthDp = (v6Metrics.widthDp - horizontalPadding.value * 2f).coerceAtLeast(1f)", header)
        self.assertIn("tabWidthsDp = primaryWidths", header)
        self.assertIn("brandGapDp = brandGap.value", header)
        self.assertIn("tabGapDp = tabGap.value", header)
        self.assertIn("(slimRow || fit.policy == V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW)", header)
        # Actual measured/layout tab widths feed the fit and scroll decisions.
        self.assertIn("val actualTabWidthsPx = remember { mutableStateMapOf<MainDestination, Int>() }", header)
        self.assertIn("val measuredPx = actualTabWidthsPx[destination]", header)
        self.assertIn(".onSizeChanged { size ->", header)
        self.assertIn("actualTabWidthsPx[destination] = size.width", header)
        self.assertIn("fontSize = tabFontSp.sp", header)
        self.assertIn("AnnotatedString(v6BidiIsolate(label))", header)
        # Collapsed overflow keeps the existing Search + menu trigger and full overflow menu.
        self.assertIn("overflow -> listOf(allUtilities.first { it.destination == MainDestination.SEARCH })", header)
        self.assertIn("if (isPhonePortrait || overflow) {", header)
        self.assertIn("if (overflow || isPhonePortrait) {", header)
        self.assertIn("onRefresh", header)
        self.assertIn("onSwitchProfile", header)
        self.assertIn("onOpenNotifications", header)
        # No label reduction/ellipsis or clipping was introduced for complete tabs.
        self.assertIn("val tabFontSp = if (adaptiveUi.navigationType == HulkNavigationType.RAIL)", header)
        self.assertIn("adaptiveUi.tvPremiumPolicy.railLabelSizeSp", header)
        self.assertIn("horizontalPaddingDp = tabHorizontalPaddingDp", header)
        # Enlarged overflow sheet stays fully reachable by scrolling its action list.
        self.assertIn(".verticalScroll(rememberScrollState())", header)
        self.assertIn('.testTag("v6-shell-overflow-menu")', header)

    def test_selected_and_focused_tabs_become_fully_visible_when_scrolling(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("var focusedTab by remember { mutableStateOf<MainDestination?>(null) }", header)
        self.assertIn("val flexibleTabs = astraHeaderFlexibleTabs(family = family, lite = lite) ||", header)
        self.assertIn("(showTabs && !fit.tabsFitComplete)", header)
        self.assertIn("val focusedOrSelectedTab = focusedTab ?: selected", header)
        self.assertIn("LaunchedEffect(", header)
        self.assertIn("focusedOrSelectedTab,", header)
        self.assertIn("tabScrollState.maxValue,", header)
        self.assertIn("v6TabRevealScrollTargetPx(", header)
        self.assertIn("tabScrollState.scrollTo(desiredInt)", header)
        self.assertIn(".onFocusChanged { focusState ->", header)
        self.assertIn("focusedTab = destination", header)
        self.assertIn("focusedTab = null", header)
        self.assertIn(".horizontalScroll(tabScrollState)", header)
        self.assertIn("Modifier.weight(1f)", header)

    def test_contract_records_r04e_measured_header_correction(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        self.assertIn("r04e pre-sign correction (recorded 2026-12-24)", contract)
        self.assertIn("measured available header width", contract)
        self.assertIn("844x390 at 150%", contract)
        self.assertIn("secondary utilities collapse into the existing overflow menu", contract)
        self.assertIn("overflow sheet scrolls vertically", contract)
        self.assertIn("tablet 800x1280 at 200%", contract)
        self.assertIn("selected or focused tab is kept fully visible", contract)
        self.assertIn("rounds/r04e/", contract)
        # Earlier accepted markers stay intact.
        self.assertIn("r04d pre-sign corrections (recorded 2026-12-24)", contract)
        self.assertIn("r04c pre-sign corrections (recorded 2026-12-24)", contract)


if __name__ == "__main__":
    unittest.main()
