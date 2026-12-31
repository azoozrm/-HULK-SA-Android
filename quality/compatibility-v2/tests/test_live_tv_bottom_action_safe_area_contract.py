from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"


class LiveTvBottomActionSafeAreaContractTest(unittest.TestCase):
    @staticmethod
    def live_catalog() -> str:
        text = MAIN_SHELL.read_text(encoding="utf-8")
        start = text.index("private fun LiveCatalogScreen(")
        end = text.index("@Composable\nprivate fun LivePreviewStage(", start)
        return text[start:end]

    @staticmethod
    def live_stage() -> str:
        text = MAIN_SHELL.read_text(encoding="utf-8")
        start = text.index("private fun LiveStage(")
        end = text.index("internal enum class FavoritesTypeFilter(", start)
        return text[start:end]

    @staticmethod
    def tv_row(catalog: str) -> str:
        # R01-FIX2 aligns the persistent Live category pane with the accepted Movies/Series
        # catalog safe/design gutter expressions and both-side divider gap.
        start = catalog.index("if (showPersistentCategoryPane && catalog != null) {")
        end = catalog.index("liveTwoPane -> Row(", start)
        return catalog[start:end]

    def test_live_tv_pane_insets_inherit_the_screen_safe_clearance(self) -> None:
        row = self.tv_row(self.live_catalog())
        self.assertIn("start = (if (isTv) catalogSafeHorizontalDp else catalogHorizontalPadDp).dp", row)
        self.assertIn("end = catalogHorizontalPadDp.dp", row)
        self.assertIn("top = catalogTopPadDp.dp", row)
        self.assertIn("bottom = catalogBottomPadDp.dp", row)
        self.assertIn(".padding(end = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", row)
        self.assertIn(".width(1.dp)", row)
        self.assertIn(".padding(start = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp)", row)
        self.assertNotIn("horizontal = 8.dp", row)
        self.assertNotIn("TCL", row)

    def test_live_stage_actions_inherit_horizontal_clearance_and_keep_bottom_inset(self) -> None:
        block = self.live_stage()
        # Horizontal clearance for the actions is inherited from the TV content Row plus the
        # metadata column inset; the stage must not re-add the old horizontal action padding.
        self.assertEqual(1, block.count("padding(horizontal = 4.dp)"))
        self.assertNotIn("horizontal = TV_PAGE_GUTTER", block)
        self.assertIn("bottom = TV_LIVE_ACTION_INSET", block)
        self.assertNotIn("TCL", block)

    def test_live_bottom_buttons_remain_siblings_with_focus_graph_unchanged(self) -> None:
        block = self.live_stage()
        actions_start = block.index(".padding(bottom = TV_LIVE_ACTION_INSET)")
        actions = block[actions_start:]
        self.assertEqual(actions.count("FocusButton("), 2)
        self.assertIn("horizontalArrangement = Arrangement.spacedBy(12.dp)", actions)
        self.assertRegex(
            actions,
            re.compile(
                r'FocusButton\(\s*"تشغيل القناة".*?'
                r'left = favoriteRequester; right = channelRequester.*?'
                r'FocusButton\(\s*"المفضلة".*?'
                r'left = channelRequester; right = playRequester',
                re.DOTALL,
            ),
        )

    def test_live_tv_channel_list_returns_focus_to_the_play_action(self) -> None:
        catalog = self.live_catalog()
        channels_start = catalog.index("fun LiveChannelsPane(")
        channels_end = catalog.index("fun LivePreviewPane(", channels_start)
        channels = catalog[channels_start:channels_end]
        self.assertRegex(
            channels,
            re.compile(r"ChannelListItem\(.*?left\s*=\s*playRequester", re.DOTALL),
        )

    def test_live_preview_stage_remains_tv_only_and_mobile_list_path_is_unchanged(self) -> None:
        catalog = self.live_catalog()
        tv_branch = catalog.index("if (showPersistentCategoryPane && catalog != null) {")
        channels = catalog.index("LiveChannelsPane(", tv_branch)
        preview = catalog.index("LivePreviewPane(", channels)
        mobile_branch = catalog.index("catalog != null -> {", preview)
        self.assertLess(tv_branch, channels)
        self.assertLess(channels, preview)
        self.assertLess(preview, mobile_branch)
        mobile = catalog[mobile_branch:]
        self.assertIn("if (showTouchPreview)", mobile)
        self.assertIn("LazyColumn(", mobile)


if __name__ == "__main__":
    unittest.main()
