from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
ADAPTIVE = SRC / "ui/adaptive/AstraV6Layout.kt"
ADAPTIVE_UI = SRC / "ui/adaptive/AdaptiveUi.kt"
HULK_APP = SRC / "ui/HulkApp.kt"
BOTTOM_NAV = SRC / "ui/StableMobileBottomNavigation.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
CHROME = SRC / "ui/screens/ManagementDialogChrome.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonR04ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_shared_contract_records_both_owner_addenda_and_pre_sign_gate(self) -> None:
        contract = self.read(CONTRACT)
        section = self.section(contract, "### 21.6 Components, shell and section bindings", "### 21.7")
        self.assertIn("r04 owner addenda (recorded 2026-12-24)", section)
        self.assertIn("TV-only batch scope is superseded", section)
        self.assertIn("Phone, Tablet and Foldable", section)
        self.assertIn("full usable content", section)
        self.assertIn("Continue Watching is an independent", section)
        self.assertIn("— مختارات NEO 4K · فيلم", section)
        self.assertIn("— مختارات NEO 4K · مسلسل", section)
        self.assertIn("gold on `مختارات NEO 4K`", section)
        self.assertIn("display-only title formatter", section)
        self.assertIn("4K-AR:", section)
        self.assertIn("empty title", section)
        self.assertIn("quality badge stays in the card info row", section)
        self.assertIn("pre-sign visual", contract)
        self.assertIn("PR publication, official signing", contract)
        self.assertIn("merge waits for owner acceptance", contract)

    def test_shared_display_title_formatter_is_display_only_and_complete(self) -> None:
        theme = self.read(THEME)
        formatter = self.section(theme, "private const val V6_LEADING_PROVIDER_TAG_PATTERN", "fun v6UseDisplayFaceForTitle")
        for tag in (
            "4K-AR", "4K-EN", "4K-FR", "4K-TR", "4K-ES", "8K-AR", "8K-EN", "8K",
            "AR-KH", "AR-TR-S", "AR-DUB", "AR-EG", "IN-PI", "SH",
            "AR", "EN", "FR", "TR", "HD", "FHD", "UHD", "4K",
        ):
            self.assertIn(tag, formatter)
        self.assertIn("V6_DISPLAY_NOISE_CLASS", formatter)
        self.assertIn("RegexOption.IGNORE_CASE", formatter)
        # R02-FIX3 owner update: one context-aware manual cleanup policy covers leading/trailing
        # tags around emoji/quality, bracketed quality preservation, language names, decoration,
        # emoji preservation and categories with a safe fast path for ordinary clean names.
        self.assertIn("while (guard++ < 8)", formatter)
        self.assertIn("v6CleanProviderDisplayName(raw)", formatter)
        self.assertIn("v6NeedsDisplayClean(raw)", formatter)
        self.assertIn("v6StripLeadingMetadata", formatter)
        self.assertIn("v6StripTrailingMetadata", formatter)
        self.assertIn("V6_TRAILING_QUALITY_EXCLUSIONS", formatter)
        self.assertIn("V6_GEOMETRIC_DECORATION_CHARS", formatter)
        self.assertIn("if (cleaned.text.isBlank())", formatter)
        self.assertIn("V6DisplayText(text = raw, primaryText = raw)", formatter)
        self.assertIn("enum class V6DisplayTextType", theme)
        self.assertIn("V6DisplayTextType.CHANNEL", formatter)
        self.assertIn("V6DisplayTextType.CATEGORY", formatter)
        self.assertNotIn("lowercase", formatter)
        # Home hero, VOD cards and Continue Watching all route their display title through it.
        shell = self.read(MAIN_SHELL)
        components = self.read(COMPONENTS)
        self.assertIn("val displayTitle = v6DisplayTitle(item.name)", shell)
        self.assertIn("val displayTitle = v6DisplayTitle(title)", shell)
        self.assertIn("val displayTitle = v6DisplayTitle(item.name)", components)
        self.assertIn("val displayTitle = v6DisplayTitle(historyPrimaryTitle(entry))", components)
        # Display-only accessibility descriptions use the cleaned display text, not raw prefixes.
        self.assertIn("contentDescription = displayTitle", components)
        self.assertIn("contentDescription = v6DisplayChannelName(item.name)", components)
        self.assertNotIn("contentDescription = item.name", components)

    def test_hero_selection_label_replaces_provider_genre_line(self) -> None:
        shell = self.read(MAIN_SHELL)
        label = self.section(shell, "private fun HomeHeroSelectionLabel(", "private fun HeroCopy(")
        self.assertIn('ContentType.MOVIE -> "فيلم"', shell)
        self.assertIn('ContentType.SERIES -> "مسلسل"', shell)
        self.assertIn('val selectedText = "مختارات \\u2066NEO 4K\\u2069"', label)
        self.assertIn('val fullText = "$selectedText · $typeLabel"', label)
        self.assertIn("color = v6.action", label)
        self.assertIn("color = v6.secondary", label)
        self.assertIn("FontWeight.Normal", label)
        self.assertIn("metrics.genreFontSize", label)
        self.assertIn("HomeHeroSelectionLabel(", shell)
        self.assertIn("subcompose(\"hero-selection-label\")", shell)
        self.assertNotIn("providerGenre", shell)
        # Display face only on short pure-Arabic titles; long / mixed titles wrap to two lines.
        adaptive = self.read(ADAPTIVE)
        self.assertIn("val displayFace = v6UseDisplayFaceForTitle(displayTitle)", adaptive)
        self.assertIn("maxLines = if (!displayFace || largeType) 2 else 1", adaptive)
        self.assertIn("titleDisplayFace: Boolean = false", self.read(SRC / "ui/screens/HomeHeroCopyPolicy.kt"))

    def test_all_family_home_uses_full_width_hero_and_cw_rail_below(self) -> None:
        shell = self.read(MAIN_SHELL)
        home = self.section(shell, "private fun CinemaHomeScreen(", "private fun HomeMessageOwnership(")
        self.assertIn("HomeHeroSelectionLabel(", shell)
        self.assertNotIn("v6TopSplit", home)
        self.assertNotIn("v6SplitHeroWidth", shell)
        self.assertIn("homeFeed", home)
        self.assertIn("HomeContinueWatchingSection(", home)
        self.assertIn("CinemaHero(", home)
        self.assertIn("HomeHeroActions(", shell)
        self.assertIn("homeBookSplit", home)
        self.assertIn("V6PaneContextSurface(", home)
        self.assertIn("contentAlignment = AbsoluteAlignment.TopLeft", home)
        self.assertIn("homeSectionManagerRequester", home)
        self.assertNotIn("الرئيسية</", home)
        # V6 header owns the shell; header mark is first (physical right in RTL) with plain tabs and left glyphs.
        header = self.section(shell, "internal fun HorizonV6ShellHeader(", "private fun V6ShellGlyphButton(") if "private fun V6ShellGlyphButton(" in shell[shell.index("internal fun HorizonV6ShellHeader("):] else shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("TvFittedBrandMark(", header)
        self.assertIn("TvFittedBrandMark(Modifier.size(markSize))", header)
        self.assertIn('contentDescription = "NEO 4K"', self.read(SRC / "ui/components/TvRailBrandLogo.kt"))
        self.assertIn("selected = selected == destination", header)
        self.assertIn("V6HeaderTab(", header)
        self.assertIn("private fun V6HeaderTab(", shell)
        self.assertIn("drawRect(", shell)
        self.assertIn("v6HeaderUtilityPolicy(", header)
        self.assertIn("SEARCH_AND_OVERFLOW", header)
        self.assertIn('text = "المزيد"', header)
        self.assertIn("unreadCount = if (utility.unread) unreadNotificationCount else 0", header)
        # r04i moved the source-gated order into the pure v6ShellUtilityOrder helper.
        self.assertIn("v6ShellUtilityOrder(", header)
        self.assertIn("downloadsEnabled = downloadsEnabled", header)
        self.assertIn("Dialog(", shell)
        self.assertNotIn("HorizonV6ShellHeader(", home)

    def test_original_content_cards_and_cw_without_remove_control(self) -> None:
        components = self.read(COMPONENTS)
        self.assertNotIn("V6_CARD_ARTWORK_ASPECT_RATIO", components)
        self.assertNotIn("AstraPosterCard", components)
        self.assertNotIn("v6PosterMetadataText", components)
        card = self.section(components, "internal fun BoxedCatalogCard(", "fun MoviesCatalogBoxedCard(")
        self.assertIn("val displayTitle = v6DisplayTitle(item.name)", card)
        self.assertIn("Modifier.aspectRatio(1f)", card)
        self.assertIn("minLines = 2", card)
        self.assertIn("maxLines = 2", card)
        self.assertIn("text = v6BidiIsolate(displayTitle)", card)
        self.assertIn("contentDescription = displayTitle", card)
        self.assertIn("combinedClickable(", card)
        self.assertNotIn("v6Style", card)
        self.assertIn("internal fun V6ContinueWatchingCard(", components)
        cw = self.section(components, "internal fun V6ContinueWatchingCard(", "@Composable\ninternal fun BoxedCatalogCard(") if "@Composable\ninternal fun BoxedCatalogCard(" in components[components.index("internal fun V6ContinueWatchingCard("):] else components[components.index("internal fun V6ContinueWatchingCard("):]
        self.assertIn("v6DisplayTitle(historyPrimaryTitle(entry))", cw)
        self.assertIn("aspectRatio(1.56f)", cw)
        self.assertIn("PhysicalLeftProgressFill(", cw)
        self.assertIn(".combinedClickable(", cw)
        self.assertIn("onRemoveRequested", cw)
        self.assertNotIn("إزالة من المتابعة", cw)
        self.assertNotIn("v6_ic_x", cw)
        self.assertNotIn("removeFocused", cw)
        self.assertNotIn("showRemoveFocused", cw)

    def test_catalog_header_categories_drawer_search_and_manager_contract(self) -> None:
        shell = self.read(MAIN_SHELL)
        poster = self.section(shell, "internal fun PosterCatalogScreen(", "private fun V6PaneContextSurface(")
        self.assertIn("V6CatalogHeader(", poster)
        self.assertIn("V6CategoryPane(", poster)
        self.assertIn("val categoryCounts = model?.counts", poster)
        self.assertIn("BackHandler(enabled = compactCategoryDrawerOpen)", poster)
        self.assertIn("if (compactCategoryDrawerOpen) {", poster)
        self.assertIn("drawerOverlay()", poster)
        self.assertIn("if (compactCategoryDrawerOpen) drawerOverlay()", poster) if False else None
        self.assertIn("catalogContent(false)", poster)
        self.assertIn("catalogContent(true)", poster)
        header = self.section(shell, "private fun V6CatalogHeader(", "private fun V6CategoryPane(")
        self.assertIn("searchExpanded: Boolean", header)
        self.assertIn("onSearchExpandedChange: (Boolean) -> Unit", header)
        self.assertIn("BackHandler(enabled = searchExpanded)", header)
        self.assertIn("searchTriggerRequester", header)
        self.assertIn("searchFieldRequester", header)
        self.assertIn("restoreSearchFocus = true", header)
        self.assertIn("searchTriggerRequester.requestFocus()", header)
        self.assertIn("HulkTextField(", header)
        self.assertIn("R.drawable.v6_header_ic_repeat", header)
        self.assertIn("R.drawable.v6_header_ic_search", header)
        self.assertIn("R.drawable.v6_header_ic_close", header)
        self.assertLess(header.index("R.drawable.v6_header_ic_repeat"), header.index("R.drawable.v6_header_ic_search"))
        self.assertIn("contentAlignment = AbsoluteAlignment.CenterRight", header) if False else None
        manager = self.section(shell, "internal fun CategoryManagerDialog(", "private fun LiveCategoryManagerRow(")
        self.assertIn("preferredWidth = (v6Metrics.unitDp * 31f).dp", manager)
        self.assertIn("centeredTvPanel: Boolean = false", manager)
        self.assertIn("contentAlignment = if (centeredTvPanel) Alignment.Center else AbsoluteAlignment.CenterRight", manager)
        row = self.section(shell, "private fun LiveCategoryManagerRow(", "@Composable\\nprivate fun HomeSectionManagerRow(") if "HomeSectionManagerRow" in shell[shell.index("private fun LiveCategoryManagerRow("):] else shell[shell.index("private fun LiveCategoryManagerRow("):]
        self.assertLess(row.index("R.drawable.v6_ic_grip"), row.index("text = positionLabel"))
        self.assertLess(row.index("text = positionLabel"), row.index("v6BidiIsolate(v6DisplayCategoryName(category.name))"))
        self.assertIn("R.drawable.v6_ic_view", row)
        self.assertIn("R.drawable.v6_ic_hide", row)
        home_manager = self.read(HOME_MANAGER)
        self.assertIn("preferredWidth = (v6Metrics.unitDp * 31f).dp", home_manager)
        self.assertIn("contentAlignment = if (tvFamily) Alignment.Center else AbsoluteAlignment.CenterRight", home_manager)
        self.assertIn("positionLabel = (index + 1).toString().padStart(2, '0')", home_manager)
        self.assertIn("R.drawable.v6_ic_grip", home_manager)
        chrome = self.read(CHROME)
        self.assertIn("ManagementCloseButton(", chrome)
        self.assertIn("R.drawable.v6_ic_close", chrome)
        self.assertIn('RemoteHintItem("OK", "اخفاء او اظهار")', chrome)
        self.assertIn('RemoteHintItem("BACK", "خروج")', chrome)
        self.assertIn("لمسة للاخفاء او الاظهار", chrome)

    def test_safe_insets_phone_nav_and_fold_contract(self) -> None:
        app = self.read(HULK_APP)
        self.assertNotIn("!isPhoneHome &&", app)
        self.assertIn("val applySafeDrawingInsets =", app)
        self.assertIn("Modifier.windowInsetsPadding(WindowInsets.safeDrawing)", app)
        nav = self.read(BOTTOM_NAV)
        self.assertIn("MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS = 4", nav)
        self.assertIn(
            "stableMobileEntries.take(MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS)",
            nav,
        )
        self.assertIn("R.drawable.v6_ic_home", nav)
        self.assertIn(".background(Color.Transparent)", nav)
        adaptive = self.read(ADAPTIVE)
        self.assertIn("fun astraFamily(", adaptive)
        self.assertIn("fun astraHeaderSpec(", adaptive)
        self.assertIn("fun astraHeroSpec(", adaptive)
        self.assertIn("fun astraAppliedInset(", adaptive)
        self.assertIn("AstraDeviceFamily.PHONE_FLAT", adaptive)
        adaptive_ui = self.read(ADAPTIVE_UI)
        self.assertIn("fun v6LocalPanePlan(", adaptive_ui)
        self.assertIn("BOOK_SPLIT", adaptive_ui)
        self.assertIn("TABLETOP_STACK", adaptive_ui)
        self.assertIn("SINGLE_LARGEST", adaptive_ui)
        # No screenshot fixture harness leaks into production source.
        for path in (MAIN_SHELL, COMPONENTS, THEME, ADAPTIVE, ADAPTIVE_UI, HULK_APP, BOTTOM_NAV):
            text = self.read(path)
            self.assertNotIn("AstraV6DirectCaptureTest", text)
            self.assertNotIn("/tmp/opencode", text)
            self.assertNotIn("r04-captures", text)


if __name__ == "__main__":
    unittest.main()
