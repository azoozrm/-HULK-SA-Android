from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
CATALOG_GRID = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/TvCatalogGrid.kt"
DERIVED_MODELS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/CatalogScreenEntryModels.kt"
PROFILE_AWARE_APP = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/ProfileAwareHulkApp.kt"


class CatalogScreenEntryPerformanceContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        start_index = source.index(start)
        return source[start_index : source.index(end, start_index)]

    def test_poster_catalog_uses_profile_owned_derived_model(self) -> None:
        source = self.read(MAIN_SHELL)
        poster = self.section(
            source,
            "internal fun PosterCatalogScreen(",
            "private fun LiveCatalogScreen(",
        )

        self.assertIn("CatalogScreenModelInput(", poster)
        self.assertIn("rememberCatalogModelForPresentation", poster)
        self.assertNotIn("produceState(", poster)
        self.assertNotIn("remember(catalog) { newest(", poster)
        self.assertNotIn("ordered.filter", poster)

        handoff = self.section(
            source,
            "private fun rememberCatalogModelForPresentation(",
            "private fun Modifier.restoreFocus(",
        )
        self.assertIn("navigationMemory.lastGoodCatalogModel", handoff)
        self.assertIn("navigationMemory.catalogModel(input)", handoff)
        self.assertIn("remember(navigationMemory, input.destination)", handoff)

        content_grid = self.section(
            source,
            "private fun ContentGrid(",
            "private fun BoxedHistoryGrid(",
        )
        self.assertIn("preparedContentKeys", content_grid)
        self.assertIn("contentKeyIndex[remembered.itemKey]", content_grid)
        self.assertNotIn("LaunchedEffect(content.map", content_grid)

    def test_home_recommendations_are_not_built_in_composition(self) -> None:
        source = self.read(MAIN_SHELL)
        shell = self.section(
            source,
            "fun MainShellScreen(",
            "private fun CinematicNavigationRail(",
        )
        handoff = self.section(
            source,
            "private fun rememberHomeModelForPresentation(",
            "private fun rememberCatalogModelForPresentation(",
        )
        home = self.section(
            source,
            "private fun CinemaHomeScreen(",
            "private fun HomeMessageOwnership(",
        )

        self.assertIn("HomeContentModelInput(", shell)
        self.assertIn("rememberHomeModelForPresentation(", shell)
        self.assertIn("navigationMemory.lastGoodHomeModel()", handoff)
        self.assertIn("stableHomePresentationInput(", handoff)
        self.assertIn("navigationMemory.homeModel(presentationInput)", handoff)
        self.assertIn("remember(navigationMemory)", handoff)
        self.assertNotIn("produceState(", source)
        self.assertNotIn("HomeContentModelInput(", home)
        self.assertNotIn("LoadingRing(", home)
        self.assertNotIn("buildSmartHomeRecommendations(", home)
        self.assertNotIn("navigationMemory.homeContent(state)", home)

    def test_first_home_model_uses_current_input_profile_owned_presentation(self) -> None:
        shell_source = self.read(MAIN_SHELL)
        derived_source = self.read(DERIVED_MODELS)
        handoff = self.section(
            shell_source,
            "private fun rememberHomeModelForPresentation(",
            "private fun rememberCatalogModelForPresentation(",
        )
        initial = self.section(
            derived_source,
            "internal fun initialHomePresentation(",
            "internal fun deriveCatalogScreenModel(",
        )
        store = derived_source[derived_source.index("internal class CatalogScreenEntryModelStore(") :]

        self.assertLess(
            handoff.index("navigationMemory.cachedHomeModel(input)"),
            handoff.index("navigationMemory.lastGoodHomeModel()"),
        )
        self.assertIn("latestHomeInput = input", store)
        self.assertIn("val input = latestHomeInput ?: return@synchronized homeModel", store)
        self.assertIn("homeModel\n            ?.takeIf { it.input == input }", store)
        self.assertIn("homePresentationFallback", store)
        self.assertIn("model = initialHomePresentation(", store)
        self.assertIn("input = input,", store)
        self.assertIn("continueWatching = retainableHomeContinueWatching(homeModel, input),", store)
        self.assertIn("internal fun retainableHomeContinueWatching(", derived_source)
        self.assertNotIn("homeModel ?: latestHomeInput?.let", store)
        self.assertNotIn("buildSmartHomeRecommendations(", initial)
        self.assertNotIn("newest(", initial)
        self.assertNotIn(".filter", initial)
        self.assertNotIn(".sorted", initial)
        self.assertNotIn(".groupBy", initial)

    def test_home_hero_can_use_current_catalog_before_exact_model(self) -> None:
        source = self.read(MAIN_SHELL)
        home = self.section(
            source,
            "private fun CinemaHomeScreen(",
            "private fun HomeMessageOwnership(",
        )
        derived_source = self.read(DERIVED_MODELS)
        initial = self.section(
            derived_source,
            "internal fun initialHomePresentation(",
            "internal fun deriveCatalogScreenModel(",
        )

        self.assertIn("movies = input.movieCatalog?.items.orEmpty()", initial)
        self.assertIn("series = input.seriesCatalog?.items.orEmpty()", initial)
        self.assertIn("featuredCandidates = emptyList()", initial)
        self.assertIn('internal fun homeHeroIdentity(item: ContentItem): String = "${item.type}:${item.id}"', source)
        self.assertIn("internal fun resolvePresentedHomeHero(", source)
        self.assertIn("internal fun nextHomeHeroIdentity(", source)
        self.assertIn("var featuredIdentity by remember(navigationMemory) { mutableStateOf<String?>(null) }", home)
        self.assertIn("resolvePresentedHomeHero(", home)
        self.assertIn("currentHeroIdentity = featuredIdentity", home)
        self.assertIn("val resolvedFeaturedIdentity = featured?.let(::homeHeroIdentity)", home)
        self.assertNotIn("remember(featuredCandidates) { mutableStateOf(0) }", home)
        self.assertNotIn("featuredCandidates.getOrNull(featuredIndex)", home)

    def test_home_handoff_keeps_defensive_gate_off_normal_path_without_workarounds(self) -> None:
        source = self.read(MAIN_SHELL)
        shell = self.section(
            source,
            "fun MainShellScreen(",
            "private fun CinematicNavigationRail(",
        )
        handoff = self.section(
            source,
            "private fun rememberHomeModelForPresentation(",
            "private fun rememberCatalogModelForPresentation(",
        )
        gate = "if (state.destination == MainDestination.HOME && homeModel == null)"

        self.assertIn(gate, shell)
        self.assertLess(shell.index("rememberHomeModelForPresentation("), shell.index(gate))
        self.assertLess(
            handoff.index("navigationMemory.cachedHomeModel(input)"),
            handoff.index("navigationMemory.lastGoodHomeModel()"),
        )
        self.assertIn("return presented", handoff)
        self.assertNotIn("refresh(", handoff)
        self.assertNotIn("delay(", handoff)
        self.assertNotIn("while (", handoff)

    def test_profile_switch_keeps_navigation_home_models_profile_owned(self) -> None:
        source = self.read(PROFILE_AWARE_APP)

        self.assertIn("mutableMapOf<String, NavigationMemoryStore>()", source)
        self.assertIn("navigationMemoryByProfile.getOrPut(activeProfileId) { NavigationMemoryStore() }", source)
        self.assertIn("navigationMemoryByProfile.remove(profileId)", source)
        self.assertIn("navigationMemoryByProfile.clear()", source)

    def test_last_good_models_remain_profile_store_owned(self) -> None:
        source = self.read(DERIVED_MODELS)

        self.assertIn("fun lastGoodHome()", source)
        self.assertIn("fun lastGoodCatalog(destination: MainDestination)", source)
        self.assertIn("private var homeModel: KeyedHomeContentModel?", source)
        self.assertIn("private var homePresentationFallback: KeyedHomeContentModel?", source)
        self.assertIn("private val catalogModels = EnumMap", source)

    def test_catalog_category_bar_does_not_build_unused_artwork_index(self) -> None:
        source = self.read(MAIN_SHELL)
        category_bar = self.section(
            source,
            "private fun CatalogCategoryBar(",
            "private fun LiveCategoryBar(",
        )

        self.assertNotIn("artworkByCategory", category_bar)
        self.assertNotIn("groupBy(ContentItem::categoryId)", category_bar)

    def test_tv_grid_consumes_precomputed_keys_without_focus_map(self) -> None:
        source = self.read(CATALOG_GRID)

        self.assertIn("contentKeys: List<String>", source)
        self.assertIn("contentKeyIndex[remembered.itemKey]", source)
        self.assertIn("internal class TvCatalogFocusRequesters", source)
        self.assertNotIn("List(contentKeys.size) { FocusRequester() }", source)
        self.assertNotIn("content.map {", source)
        self.assertNotIn("contentKeys.indexOf(", source)
        self.assertNotIn("contentKeys.associateWith", source)

    def test_heavy_models_are_built_on_worker_dispatcher_and_stale_results_are_guarded(self) -> None:
        source = self.read(DERIVED_MODELS)
        store = source[source.index("internal class CatalogScreenEntryModelStore(") :]

        self.assertIn("Dispatchers.Default", source)
        self.assertGreaterEqual(source.count("withContext(dispatcher)"), 2)
        self.assertIn("withContext(dispatcher) { homeBuilder(input) }", store)
        self.assertIn("if (latestHomeInput == input)", store)
        self.assertIn("deriveCatalogScreenModel", source)
        self.assertIn("deriveHomeContentModel", source)
        self.assertIn("buildSmartHomeRecommendations(", source)


if __name__ == "__main__":
    unittest.main()
