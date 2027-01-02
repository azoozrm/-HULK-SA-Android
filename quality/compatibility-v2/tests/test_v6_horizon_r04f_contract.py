from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
BOTTOM_NAV = SRC / "ui/StableMobileBottomNavigation.kt"
MOBILE_TOP = SRC / "ui/MobileMainTopActions.kt"
CHROME = SRC / "ui/screens/ManagementDialogChrome.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
TV_GRID = SRC / "ui/screens/TvCatalogGrid.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonR04fContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_two_permanent_owner_exceptions_for_all_batches(self) -> None:
        contract = self.read(CONTRACT)
        section = self.section(contract, "### 21.8 Permanent owner exceptions", "Status:")
        self.assertIn("two permanent visual exceptions", section)
        self.assertIn("apply\nto B01 and every remaining Horizon Gold V6 batch, including future Live work", section)
        self.assertIn("without silently replacing them with V6 alternatives", section)
        self.assertIn("148fc98f988817968b0ca35d8e16b2ce32bcb782", section)
        self.assertIn("movie poster cards, series poster cards and live channel cards", section)
        self.assertIn("Home shelves,\n   Movies/Series catalogs, Favorites, Search, Recent", section)
        self.assertIn("display-only server-prefix title cleaning", section)
        self.assertIn("AstraPosterCard", section)
        compact = " ".join(section.split())
        self.assertIn("original IBM Plex Sans Arabic font family", compact)
        self.assertIn("Manrope/Alexandria/Aref Ruqaa display fonts are not", section)
        self.assertIn("no new fonts or arbitrary type resizing", section)
        self.assertIn("Continue Watching", section)
        self.assertIn("r04f", contract)

    def test_continue_watching_has_no_visible_remove_control_or_reserved_focus_target(self) -> None:
        components = self.read(COMPONENTS)
        cw = self.section(components, "internal fun V6ContinueWatchingCard(", "@Composable\ninternal fun BoxedCatalogCard(")
        self.assertNotIn("إزالة من المتابعة", cw)
        self.assertNotIn("v6_ic_x", cw)
        self.assertNotIn("removeFocused", cw)
        self.assertNotIn("showRemoveFocused", cw)
        # Long-press removal and the V6 resume design stay intact.
        self.assertIn("onRemoveRequested", cw)
        self.assertIn("combinedClickable(", cw)
        self.assertIn("requestRemoval(", cw)
        self.assertIn("aspectRatio(1.56f)", cw)
        self.assertIn("PhysicalLeftProgressFill(", cw)
        self.assertIn("v6DisplayTitle(historyPrimaryTitle(entry))", cw)
        shell = self.read(MAIN_SHELL)
        home = self.section(shell, "private fun CinemaHomeScreen(", "private fun HomeMessageOwnership(")
        self.assertIn("HomeContinueWatchingSection(", home)
        cw_section = self.section(
            shell,
            "private fun HomeContinueWatchingSection(",
            "private const val HOME_FAVORITE_LIVE_LIMIT",
        )
        # r04g supersedes the V6 Continue Watching card with the original pre-V6 BoxedHistoryCard.
        self.assertIn("BoxedHistoryCard(", cw_section)
        self.assertNotIn("V6ContinueWatchingCard(", shell)
        self.assertIn("removalController.begin(", shell)
        self.assertIn("HomeContinueWatchingSection(\n            title = \"متابعة المشاهدة\"", shell)

    def test_header_divider_removed_while_underline_focus_and_dimensions_remain(self) -> None:
        shell = self.read(MAIN_SHELL)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertNotIn("Box(Modifier.fillMaxWidth().height(1.dp).background(v6.rule))", header)
        self.assertNotIn("height(1.dp).background(v6.rule)", header)
        self.assertIn("selected = selected == destination", header)
        self.assertIn("V6HeaderTab(", header)
        self.assertIn("private fun V6HeaderTab(", shell)
        self.assertIn("drawRect(", shell)
        self.assertIn("v6FocusEdge(", self.read(COMPONENTS))
        self.assertIn(".heightIn(min = (spec.heightU * unit).dp)", header)
        self.assertIn("TvFittedBrandMark(Modifier.size(markSize))", header)
        self.assertIn("R.drawable.v6_header_ic_search", header)

    def test_original_typography_restored_without_v6_font_application(self) -> None:
        theme = self.read(THEME)
        self.assertNotIn("R.font.manrope", theme)
        self.assertNotIn("R.font.alexandria", theme)
        self.assertNotIn("R.font.aref_ruqaa", theme)
        self.assertNotIn("LocalHulkV6Fonts", theme)
        for path in (
            MAIN_SHELL, COMPONENTS, BOTTOM_NAV, MOBILE_TOP, CHROME, HOME_MANAGER, TV_GRID
        ):
            text = self.read(path)
            self.assertNotIn("LocalHulkV6Fonts", text)
            self.assertNotIn("HulkV6FontFamilies", text)
            self.assertNotIn("fonts?.alexandria", text)
            self.assertNotIn("fonts?.manrope", text)
            self.assertNotIn("fonts.arefRuqaa", text)
        shell = self.read(MAIN_SHELL)
        hero = self.section(shell, "private fun CinemaHero(", "private const val HERO_WIDE_COPY_WIDTH_FRACTION")
        self.assertIn("titleFontSizeSp = 28f", hero)
        self.assertIn("titleLineHeightSp = 34f", hero)
        self.assertIn("titleDisplayFace = false", hero)
        self.assertIn("titleMaxLines = HOME_HERO_TITLE_MAX_LINES", hero)
        self.assertIn("fontSize = if (isTv) 20.sp else 17.sp", shell)
        label = self.section(shell, "private fun HomeHeroSelectionLabel(", "/** Hero copy layout")
        self.assertIn("fontSize = metrics.genreFontSize", label)
        self.assertIn("lineHeight = metrics.genreLineHeight", label)
        self.assertIn("FontWeight.Normal", label)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("adaptiveUi.tvPremiumPolicy.railLabelSizeSp", header)
        self.assertIn("    8f", header)
        nav = self.read(BOTTOM_NAV)
        self.assertIn("stableMobileNavigationFontSizeSp(unitDp: Float): TextUnit = 8.sp", nav)
        self.assertIn("stableMobileNavigationLineHeightSp(unitDp: Float): TextUnit = 8.sp", nav)
        self.assertIn("FontWeight.SemiBold", nav)
        self.assertIn("FontWeight.Medium", nav)
        self.assertIn("fontSize = 17.sp", self.read(CHROME))
        self.assertIn("fontSize = 13.sp", self.read(COMPONENTS))
        # Owner-approved R02-FIX3 TV Live Astra presentation is the only unit-scaled typography
        # scope; every other shell surface keeps the restored fixed-sp typography.
        tv_live_astra = self.section(
            shell,
            "@Composable\nprivate fun LiveTvPreviewPane(",
            "@Composable\nprivate fun LivePreviewStage(",
        )
        shell_outside_tv_live_astra = shell.replace(tv_live_astra, "")
        self.assertNotIn("fontSize = (unit", shell_outside_tv_live_astra)
        self.assertNotIn("fontSize = (v6Metrics.unitDp", shell)

    def test_original_movie_series_and_live_cards_restored_everywhere(self) -> None:
        components = self.read(COMPONENTS)
        self.assertNotIn("AstraPosterCard", components)
        self.assertNotIn("v6PosterMetadataText", components)
        self.assertNotIn("V6_CARD_ARTWORK_ASPECT_RATIO", components)
        self.assertNotIn("V6_CARD_TITLE_LINE_HEIGHT_RATIO", components)
        card = self.section(components, "internal fun BoxedCatalogCard(", "fun MoviesCatalogBoxedCard(")
        self.assertIn("Modifier.aspectRatio(1f)", card)
        self.assertIn("RoundedCornerShape(if (adaptiveUi.isTelevision) 12.dp else 10.dp)", card)
        self.assertIn("Color(0xFF10110C)", card)
        self.assertIn(".background(Color(0xFF12130E))", card)
        self.assertIn(".padding(horizontal = 8.dp, vertical = 7.dp)", card)
        self.assertIn(".goldFocusEdge(shape = shape, visible = showFocused && adaptiveUi.isTelevision)", card)
        self.assertIn("animateFloatAsState(if (showFocused) 1.035f else 1f", card)
        self.assertIn("text = v6BidiIsolate(displayTitle)", card)
        self.assertIn("maxLines = 2", card)
        self.assertIn("minLines = 2", card)
        self.assertIn("contentDescription = displayTitle", card)
        self.assertNotIn("v6Style", card)
        movies = self.section(components, "fun MoviesCatalogBoxedCard(", "fun SeriesCatalogBoxedCard(")
        self.assertNotIn("v6Style", movies)
        self.assertNotIn("quality = verifiedMovieMetadata.quality", movies)
        series = self.section(components, "fun SeriesCatalogBoxedCard(", "private fun compactSeriesCardRating")
        self.assertNotIn("v6Style", series)
        self.assertNotIn("quality = metadata.quality", series)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("Modifier.aspectRatio(16f / 9f)", live)
        self.assertIn("boxedCatalogGeometry", live)
        shell = self.read(MAIN_SHELL)
        grid = self.section(shell, "private fun ContentGrid(", "private class MovieHistoryFocusRevealState")
        self.assertNotIn("v6Style = destination", grid)
        self.assertIn("MoviesCatalogBoxedCard(", grid)
        self.assertIn("SeriesCatalogBoxedCard(", grid)
        home_row = self.section(shell, "private fun HomeBoxedSection(", "/**\n * Continue Watching keeps")
        self.assertNotIn("v6Style = true", home_row)
        self.assertIn("homeBoxedCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)", home_row)
        self.assertIn("homeLiveCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)", home_row)
        self.assertIn("start = homeRowContentPaddingDp(horizontalGutterDp.value).dp", home_row)
        self.assertIn("top = 7.dp", home_row)
        self.assertIn("bottom = 7.dp", home_row)
        self.assertIn("Arrangement.spacedBy(if (isTv) 14.dp else 10.dp)", home_row)
        tv = self.read(TV_GRID)
        self.assertNotIn("v6Style = destination", tv)
        self.assertIn("MoviesCatalogBoxedCard(", tv)
        self.assertIn("SeriesCatalogBoxedCard(", tv)
        self.assertIn("LiveChannelHomeCard(", tv)

    def test_v6_protected_components_remain(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertIn("HomeHeroSelectionLabel(", shell)
        self.assertIn("CinemaHero(", shell)
        self.assertIn("V6CategoryPane(", shell)
        self.assertIn("V6CategoryRow(", self.read(COMPONENTS))
        self.assertIn("V6PaneContextSurface(", shell)
        self.assertIn("HorizonV6ShellHeader(", shell)
        self.assertIn("CategoryManagerDialog(", shell)
        self.assertIn("ManagementDialogHeader(", self.read(CHROME))
        self.assertIn("HomeSectionManagerDialog(", shell)


if __name__ == "__main__":
    unittest.main()
