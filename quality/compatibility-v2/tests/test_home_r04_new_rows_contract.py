from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
HOME_SECTIONS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/HomeSectionCustomization.kt"
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
COMPONENTS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/components/HulkComponents.kt"


class HomeR04NewRowsContractTest(unittest.TestCase):
    def test_saved_vod_and_new_episode_sections_are_registered_in_order(self) -> None:
        source = HOME_SECTIONS.read_text(encoding="utf-8")
        self.assertIn('HomeSectionDefinition("favorite-vod", "المفضلة")', source)
        self.assertIn('HomeSectionDefinition("new-episodes", "حلقات جديدة لك")', source)

        start = source.index("internal val HOME_SECTION_DEFINITIONS = listOf(")
        block = source[start : source.index("internal val HOME_DEFAULT_SECTION_ORDER", start)]
        self.assertLess(block.index('"favorite-live"'), block.index('"favorite-vod"'))
        self.assertLess(block.index('"favorite-vod"'), block.index('"new-episodes"'))
        self.assertLess(block.index('"new-episodes"'), block.index('"downloads"'))

    def test_saved_row_reuses_existing_favorites_projection_and_excludes_live(self) -> None:
        source = HOME_SECTIONS.read_text(encoding="utf-8")
        shell = MAIN_SHELL.read_text(encoding="utf-8")

        self.assertIn("it.type == ContentType.MOVIE || it.type == ContentType.SERIES", source)
        self.assertIn("FavoriteCatalogProjectionInput(state.catalogs, state.favorites)", shell)
        self.assertIn("homeSavedFavoriteItems(favoriteProjectionState.orEmpty())", shell)
        self.assertIn('"favorite-vod" -> HomeBoxedSection(', shell)
        self.assertIn('"favorite-live" -> HomeBoxedSection(', shell)

    def test_new_episodes_reuse_existing_local_notification_ownership(self) -> None:
        source = HOME_SECTIONS.read_text(encoding="utf-8")
        shell = MAIN_SHELL.read_text(encoding="utf-8")

        self.assertIn("notifications: List<LocalNotificationItem>", source)
        self.assertIn("subscribedSeriesIds: Set<Int>", source)
        self.assertIn("state.localNotifications", shell)
        self.assertIn("state.notificationSubscribedSeriesIds", shell)
        self.assertIn("state.operations.features.episodeNotificationsEnabled", shell)
        self.assertIn("homeNewEpisodeItems(", shell)
        self.assertIn('"new-episodes" -> HomeBoxedSection(', shell)
        self.assertIn("HomeNewEpisodeMetadata", shell)

    def test_new_episode_cards_reuse_the_single_series_metadata_slot(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        components = COMPONENTS.read_text(encoding="utf-8")

        # R10 supersedes the appended two-line footer and its reserved blank count line.
        self.assertNotIn("HomeNewEpisodeFooter", shell)
        self.assertNotIn("footerAction = itemFooter", shell)
        # Episode information replaces the accepted single metadata line; the pending count is a
        # passive artwork badge, so both cards measure identically.
        self.assertIn("footerMetadata = metadata", shell)
        self.assertIn("itemMetadata = { series ->", shell)
        self.assertIn("itemBadge = { series ->", shell)
        self.assertIn("homeNewEpisodeArtworkBadge(item.episodeCount)", shell)
        self.assertIn("artworkBadge = itemBadge?.invoke(item)", shell)
        self.assertIn("footerMetadata: (@Composable () -> Unit)? = null", components)
        self.assertIn("artworkBadge: BoxedCardArtworkBadge? = null", components)
        # The shared card draws the badge inside the square artwork on the physical TOP LEFT
        # corner, opposite the existing saved-heart badge, with the full phrase for accessibility.
        self.assertIn("AbsoluteAlignment.TopLeft", components)
        self.assertIn("clearAndSetSemantics { contentDescription = badge.contentDescription }", components)

    def test_new_episode_badge_mapping_is_accessible_and_absent_for_one(self) -> None:
        source = HOME_SECTIONS.read_text(encoding="utf-8")
        self.assertIn("internal fun homeNewEpisodeArtworkBadge(count: Int)", source)
        self.assertIn("BoxedCardArtworkBadge(text = count.toString(), contentDescription = description)", source)

    def test_new_episode_badge_uses_notification_counter_appearance(self) -> None:
        components = COMPONENTS.read_text(encoding="utf-8")
        start = components.index("artworkBadge?.let { badge ->")
        block = components[start : components.index("Column(", start)]

        # Owner r04f amendment: original pre-V6 card badge geometry and notification-counter paint.
        self.assertIn(".size(24.dp)", block)
        self.assertIn(".padding(7.dp)", block)
        self.assertIn(".background(colors.goldBright)", block)
        self.assertIn(".border(1.dp, colors.background, CircleShape)", block)
        self.assertIn("color = Color.Black", block)
        self.assertIn("fontWeight = FontWeight.Black", block)
        self.assertIn("lineHeight = 14.sp", block)
        self.assertNotIn("Color.Black.copy(alpha = .78f)", block)
        self.assertNotIn("Color.White.copy(alpha = .16f)", block)

    def test_manager_model_keeps_empty_and_hidden_rows_available(self) -> None:
        source = HOME_SECTIONS.read_text(encoding="utf-8")
        shell = MAIN_SHELL.read_text(encoding="utf-8")

        self.assertIn("homeSectionRows(homeSectionCustomization, availableHomeContentKeys)", shell)
        self.assertIn("visibleHomeSectionRows.forEach", shell)
        self.assertIn("hasContent = hasContent", source)
        self.assertIn("visible = hasContent && key !in hiddenKeys", source)


if __name__ == "__main__":
    unittest.main()
