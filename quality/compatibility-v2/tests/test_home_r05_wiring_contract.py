from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
HULK_APP = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/HulkApp.kt"
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
HOME_HISTORY = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeHistoryRemoval.kt"
MOBILE_ACTIONS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/MobileMainTopActions.kt"
HOME_FACTS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeHeroFacts.kt"
HOME_HERO_POLICY = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeHeroCopyPolicy.kt"
HOME_SECTIONS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeSectionCustomization.kt"


class HomeR05WiringContractTest(unittest.TestCase):
    @classmethod
    def section(cls, path: Path, start: str, end: str) -> str:
        text = path.read_text(encoding="utf-8")
        begin = text.index(start)
        return text[begin : text.index(end, begin)]

    def test_notification_opening_does_not_overwrite_home_content_memory(self) -> None:
        opener = self.section(HULK_APP, "val openNotificationCenter:", "BackHandler(")
        self.assertIn("homeNotificationReturnOwner.request()", opener)
        self.assertNotIn(
            'navigationMemory.save(MainDestination.HOME, "", 0, "hero", 0)',
            opener,
        )

    def test_notification_return_owner_is_scoped_and_cancels_on_focus(self) -> None:
        source = HOME_HISTORY.read_text(encoding="utf-8")
        self.assertIn("internal class HomeNotificationReturnOwner", source)
        self.assertIn("initialEntryIntent: Boolean", source)
        self.assertIn("onFocusEvent: (() -> Unit)?", source)
        self.assertIn("onFocusEvent?.invoke()", source)
        self.assertIn("competingRestoreSuppressed = !initialEntryIntent", source)
        self.assertIn("!competingRestoreSuppressed", source)
        self.assertIn(
            "val homeNotificationReturnOwner = remember(navigationMemory, state.account)",
            HULK_APP.read_text(encoding="utf-8"),
        )

    def test_bell_requester_drives_both_header_hosts(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        self.assertIn("homeNotificationBellRequester.requestFocus()", shell)
        self.assertIn("val homeNotificationBellModifier = Modifier", shell)
        self.assertIn(".focusRequester(homeNotificationBellRequester)", shell)
        self.assertIn(".onPlaced { homeNotificationBellPlacementRevision += 1 }", shell)
        # Astra V6 keeps one persistent header host plus the shared mobile/compact host.
        self.assertEqual(2, shell.count("notificationBellModifier = homeNotificationBellModifier"))
        self.assertIn("notificationBellModifier: Modifier = Modifier", MOBILE_ACTIONS.read_text(encoding="utf-8"))
        self.assertIn("modifier = notificationBellModifier", MOBILE_ACTIONS.read_text(encoding="utf-8"))

    def test_section_alignment_is_heading_text_only(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        self.assertIn("fun homeSectionHeadingRightInsetDp", shell)
        self.assertIn(
            "modifier = modifier.absolutePadding(right = homeSectionHeadingRightInsetDp(isTv))",
            shell,
        )
        self.assertIn('HomeSectionHeadingText("التنزيلات الجارية", isTv)', shell)
        # Astra V6 Home rows use the shared V6 rail heading while Downloads keeps its heading.
        self.assertIn("private fun HomeRailHeader(", shell)
        self.assertIn("HomeRailHeader(", shell)
        # The single last-channel card is replaced by the customer's Live favorites row, now
        # rendered through the one effective ordered/visible Home section model.
        self.assertNotIn('HomeSectionHeadingText("اخر قناة شاهدتها", isTv)', shell)
        self.assertIn(
            'HomeSectionDefinition("favorite-live", "قنواتك المفضلة")',
            HOME_SECTIONS.read_text(encoding="utf-8"),
        )
        self.assertIn("visibleHomeSectionRows.forEach { row ->", shell)
        self.assertIn('"favorite-live" -> HomeBoxedSection(', shell)
        self.assertIn("internal fun HomeSectionPadding(isTv: Boolean, content: @Composable () -> Unit)", shell)
        self.assertIn("HomeSectionPadding(isTv)", shell)

    def test_title_style_preserves_font_and_exact_two_line_slot(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        policy = (REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeHeroCopyPolicy.kt").read_text(encoding="utf-8")
        self.assertIn("homeHeroTitleTextStyle(LocalTextStyle.current, metrics, displayTitle)", shell)
        self.assertIn("internal fun homeHeroTitleTextStyle(", policy)
        self.assertIn("title: String,", policy)
        self.assertIn("homeHeroTitleDirection(title, base.textDirection)", policy)
        self.assertIn("homeHeroTitleIsPureStrongLtr(title)", policy)
        self.assertIn("Character.getDirectionality(codePoint)", policy)
        self.assertIn("TextDirection.Content", policy)
        self.assertIn("platformStyle = PlatformTextStyle(includeFontPadding = false)", policy)
        self.assertIn("fontSize = metrics.titleFontSize", policy)
        self.assertIn("lineHeight = metrics.titleLineHeight", policy)
        self.assertIn("fontWeight = FontWeight.SemiBold", policy)

    def test_genre_and_facts_share_the_home_header_visible_right_edge(self) -> None:
        # R19 supersedes only the old TV 27dp hero anchor and the genre/facts-only common inset:
        # every hero presentation group is wired to the Home header axis, and the accepted title
        # width budget stays separate so title wrapping cannot change with the alignment.
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        facts = HOME_FACTS.read_text(encoding="utf-8")
        policy = HOME_HERO_POLICY.read_text(encoding="utf-8")

        self.assertIn("internal fun homeHeroCopyHorizontalPaddingDp(isTv: Boolean): Dp", shell)
        self.assertIn("if (isTv) {\n        HOME_HEADER_TV_HORIZONTAL_PADDING_DP.dp", shell)
        self.assertIn(".padding(horizontal = homeHeroCopyHorizontalPaddingDp(isTv))", shell)
        self.assertIn("internal fun homeHeroCopyWidthBudgetDp(isTv: Boolean): Dp", shell)
        self.assertIn("private const val HOME_HERO_TV_COPY_WIDTH_BUDGET_DP = 27", shell)
        self.assertIn("homeHeroCopyWidthBudgetDp(isTv) * 2f", shell)
        self.assertNotIn("(if (isTv) 27.dp else 18.dp) * 2f", shell)
        self.assertNotIn(".padding(horizontal = if (isTv) 27.dp else 18.dp)", shell)

        self.assertIn("internal fun homeHeroMetadataEdgeCompensationDp(", policy)
        self.assertIn(
            "if (metrics.isTv) metrics.factsGroupHorizontalPaddingDp else 0.dp",
            policy,
        )
        # Genre keeps the measured width budget but places its visible labels on the anchor.
        self.assertIn(
            "val contentWidth = (width - genreRightInsetPx).coerceAtLeast(0)",
            facts,
        )
        self.assertIn("availableWidthPx = contentWidth", facts)
        self.assertIn("val anchorShiftPx = with(density) { homeHeroMetadataEdgeCompensationDp(metrics).roundToPx() }", facts)
        self.assertIn("var x = width - genreRightInsetPx + anchorShiftPx", facts)
        # Facts keep their rows/gaps; R20 bounds the leading group instead of shifting it outside.
        self.assertIn("homeHeroFactRowRects(", facts)
        self.assertIn("parentWidthPx = presentation.widthPx", facts)
        self.assertIn("omitLeadingEdgeGutter = true", facts)
        self.assertIn("val compensatesLeadingEdge = homeHeroMetadataEdgeCompensationDp(metrics) > 0.dp", facts)
        self.assertIn(
            "left = metrics.factsGroupHorizontalPaddingDp,\n            right = 0.dp,",
            facts,
        )
        self.assertNotIn("val groupLeft = if (order == 0)", facts)
        self.assertIn("internal fun homeHeroFactRowRects(", policy)
        self.assertIn("if (required > parent) return null", policy)

    def test_home_hero_has_no_synopsis_but_details_story_remains(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        for removed in (
            "heroPlot",
            "hero-plot",
            "heroMetadata.plot",
            "item.plot",
            "plotLines",
            "plotTopPx",
            "hasPlot",
        ):
            self.assertNotIn(removed, shell)
        details = (REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/DetailsProScreens.kt").read_text(
            encoding="utf-8"
        )
        self.assertIn("plot = details?.plot ?: item.plot", details)
        self.assertIn("plot = details?.plot ?: series.plot", details)


if __name__ == "__main__":
    unittest.main()
