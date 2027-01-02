from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
FIX1_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04jFix1PolicyTest.kt"
R04J_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04jPolicyTest.kt"
R04J_CONTRACT = REPO_ROOT / "quality/compatibility-v2/tests/test_v6_horizon_r04j_contract.py"


class V6HorizonR04jFix1ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_compact_category_trigger_is_restored_in_shared_catalog_header(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        # Regression: r04j removed the interactive trigger; the shared header must render it
        # from the existing call-site state for both Movies and Series drawer layouts.
        for needle in (
            "onOpenCategories != null",
            "if (onOpenCategories != null)",
            "onOpenCategories: (() -> Unit)?",
            "categoriesOpen: Boolean",
            "categoriesRequester: FocusRequester? = null",
            "R.drawable.v6_ic_list",
            "contentDescription = resultsLabel",
            "stateDescription = if (categoriesOpen) \"مفتوحة\" else \"مغلقة\"",
            "clickable(role = Role.Button, onClick = onOpenCategories)",
            "focusRequester(categoriesRequester)",
            "v6FocusEdge(pickShape, pickShowFocused, unit, adaptiveUi.isTelevision)",
            "testTag(\"v6-catalog-category-trigger\")",
            "resultsLabel",
        ):
            self.assertIn(needle, header)
        # Accepted touch target and visual shape from HEAD, with r04j typography preserved.
        self.assertIn("val triggerMinHeightDp = (unit * 3.1f).coerceIn(48f, 60f)", header)
        self.assertIn("heightIn(min = triggerMinHeightDp.dp)", header)
        self.assertIn("isTv -> 17.sp", header)
        self.assertIn("else -> MOBILE_SECTION_TITLE_SIZE", header)
        self.assertIn("isTv -> 13.sp", header)
        self.assertIn("else -> MOBILE_SECTION_COUNT_SIZE", header)
        self.assertIn("val countText = v6BidiIsolate(\"${formatCatalogCount(resultCount)} $countUnit\")", header)
        self.assertIn("unit * 0.85f", header)
        self.assertNotIn("27.sp", header)
        self.assertNotIn("Spacer(Modifier.weight(1f))", header)

        # Both Movies and Series use PosterCatalogScreen; only persistent category layouts opt out.
        self.assertIn("internal fun PosterCatalogScreen(", shell)
        self.assertIn(
            "onOpenCategories = if (!persistentCategoryPane) {\n"
            "                    { compactCategoryDrawerOpen = !compactCategoryDrawerOpen }\n"
            "                } else {\n"
            "                    null\n"
            "                }",
            shell,
        )
        # Drawer close and system Back still restore exact trigger focus; persistent browsers
        # and the Live manager remain unchanged.
        self.assertIn("BackHandler(enabled = compactCategoryDrawerOpen) {\n        compactCategoryDrawerOpen = false\n        runCatching { categoriesTriggerRequester.requestFocus() }", shell)
        self.assertIn("compactCategoryDrawerOpen = false\n            runCatching { categoriesTriggerRequester.requestFocus() }", shell)
        self.assertIn("centeredTvPanel = isTv", shell)
        self.assertIn("private fun V6CategoryPane(", shell)
        self.assertIn("private fun LiveCategoryManagerRow(", shell)

    def test_trigger_chrome_is_measured_and_reserved_in_every_header_layout_mode(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        # Pure measured helpers used by both layout selection and actual trigger rendering.
        self.assertIn("internal fun v6CatalogCategoryTriggerChromeWidthDp(unitDp: Float): Float", shell)
        self.assertIn("internal fun v6CatalogHeadingMeasuredWidthDp(", shell)
        self.assertIn("v6CatalogCategoryTriggerChromeWidthDp(unitDp)", shell)
        self.assertIn("v6CatalogHeadingMeasuredWidthDp(\n                headingRawOneLineWidthDp,\n                hasCategoryTrigger,\n                unit,\n            )", header)
        self.assertIn("v6CatalogHeadingMeasuredWidthDp(\n                headingRawMinWordWidthDp,\n                hasCategoryTrigger,\n                unit,\n            )", header)
        self.assertIn("v6CatalogTitleLayout(", header)
        self.assertIn("V6CatalogTitleLayout.STACKED_TOOLS_BELOW", header)
        self.assertIn("V6CatalogTitleLayout.INLINE", header)
        for mode in (
            "V6CatalogTitleLayout.INLINE",
            "V6CatalogTitleLayout.COUNT_SECOND_LINE",
            "V6CatalogTitleLayout.WRAP_TITLE_WITH_COUNT_BELOW",
            "V6CatalogTitleLayout.STACKED_TOOLS_BELOW",
        ):
            self.assertIn(mode, shell)
        # Trigger chrome uses the accepted icon/gap/padding values and is part of the measured
        # heading block in both stacked and non-stacked layouts.
        self.assertIn("fun CategoryHeading(modifier: Modifier = Modifier, expand: Boolean = false)", header)
        self.assertGreaterEqual(header.count("CategoryHeading("), 3)
        self.assertIn("triggerIconSizeDp", header)
        self.assertIn("triggerIconGapDp", header)
        self.assertIn("triggerPaddingHDp", header)
        self.assertIn("triggerMinHeightDp", header)
        # The trigger is rendered only when the callback exists (persistent panes keep plain heading).
        self.assertIn("if (onOpenCategories != null)", header)
        self.assertNotIn("Spacer(Modifier.weight(1f))", header)

    def test_true_state_interaction_regressions_and_evidence_contract_are_recorded(self) -> None:
        policy = self.read(FIX1_TEST)
        for needle in (
            "compactCategoryTriggerReservesMeasuredChromeInEveryHeaderLayoutMode",
            "catalogTitleLayoutMovesCountOrToolsInsteadOfClippingWithTrigger",
            "bareAlefUiCopyHasNoHamzaOrDiacritics",
            "v6CatalogCategoryTriggerChromeWidthDp",
            "v6CatalogHeadingMeasuredWidthDp",
            "V6CatalogTitleLayout.STACKED_TOOLS_BELOW",
        ):
            self.assertIn(needle, policy)
        # Preserve the original r04j contract suite and accepted policy tests.
        self.assertTrue(R04J_CONTRACT.is_file())
        self.assertTrue(R04J_TEST.is_file())
        # The shared contract records the correction addendum (append-only previous records intact).
        contract = self.read(CONTRACT)
        self.assertIn("r04j-fix1 owner correction (recorded 2026-12-26)", contract)
        for prior in (
            "r04j owner visual-correction round (recorded 2026-12-26",
            "r04i owner correction (recorded 2026-12-26)",
            "r04h owner physical-review corrections (recorded 2026-12-26",
        ):
            self.assertIn(prior, contract)


if __name__ == "__main__":
    unittest.main()
