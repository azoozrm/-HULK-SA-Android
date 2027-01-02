from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"


class LiveTvOwnerAstraPresentationContractTest(unittest.TestCase):
    """R02-FIX3 owner Live TV amendment: main TV Live is an Astra three-column catalogue.

    Supersedes the previous TV Live 24/36/40 geometry, preview action buttons and old
    play/favorite requester wiring only for the main TV Live catalogue. Phone/tablet/foldable
    Live paths and the frozen shared ChannelListItem remain unchanged.
    """

    @staticmethod
    def source() -> str:
        return MAIN_SHELL.read_text(encoding="utf-8")

    @classmethod
    def section(cls, start: str, end: str) -> str:
        text = cls.source()
        start_index = text.index(start)
        return text[start_index : text.index(end, start_index)]

    def live_catalog(self) -> str:
        return self.section(
            "private fun LiveCatalogScreen(",
            "private fun LiveTvPreviewPane(",
        )

    def live_tv_preview(self) -> str:
        return self.section(
            "@Composable\nprivate fun LiveTvPreviewPane(",
            "@Composable\nprivate fun LiveTvChannelLogo(",
        )

    def live_tv_row(self) -> str:
        return self.section(
            "@Composable\nprivate fun LiveTvChannelRow(",
            "@Composable\nprivate fun LivePreviewStage(",
        )

    def test_tv_live_uses_owner_astra_three_column_geometry(self) -> None:
        catalog = self.live_catalog()
        row = self.section(
            "if (showPersistentCategoryPane && catalog != null) {",
            "liveTwoPane -> Row(",
        )
        self.assertIn("liveTvAstraGeometryDp(", row)
        self.assertIn("categoryWidthDp", row)
        self.assertIn("LIVE_TV_ASTRA_CATEGORY_PADDING_U", row)
        self.assertIn("LIVE_TV_ASTRA_CHANNELS_WEIGHT", row)
        self.assertIn("LIVE_TV_ASTRA_PREVIEW_WEIGHT", row)
        self.assertIn("LIVE_TV_ASTRA_AIR_PADDING_U", row)
        self.assertIn("LIVE_TV_ASTRA_AIR_GAP_U", row)
        self.assertIn("start = catalogHorizontalPadDp.dp", row)
        self.assertIn("end = catalogHorizontalPadDp.dp", row)
        self.assertIn("LIVE_TV_ASTRA_TOP_PADDING_U", row)
        self.assertIn("LIVE_TV_ASTRA_BOTTOM_PADDING_U", row)
        self.assertIn("v6-live-category-pane", row)
        self.assertIn("LiveChannelsPane(", row)
        self.assertIn("LivePreviewPane(", row)
        self.assertIn("Accepted non-TV wide three-column layout preserved unchanged.", row)
        self.assertNotIn("liveTvPaneWidthsDp", catalog)
        self.assertNotIn("24%", catalog)
        self.assertNotIn("36%", catalog)
        self.assertNotIn("40%", catalog)
        # CATEGORY: 17U, gap 2.35U, air padding .5U, channels:preview 1:1.65, preview radius 1.6U.
        self.assertIn("LIVE_TV_ASTRA_CATEGORY_WIDTH_U = 17f", self.source())
        self.assertIn("LIVE_TV_ASTRA_OUTER_GAP_U = 2.35f", self.source())
        self.assertIn("LIVE_TV_ASTRA_AIR_GAP_U = 2.1f", self.source())
        self.assertIn("LIVE_TV_ASTRA_AIR_PADDING_U = 0.5f", self.source())
        self.assertIn("LIVE_TV_ASTRA_PREVIEW_WEIGHT = 1.65f", self.source())
        self.assertIn("LIVE_TV_ASTRA_PREVIEW_RADIUS_U = 1.6f", self.source())
        self.assertIn("LIVE_TV_ASTRA_ROW_MIN_HEIGHT_U = 4.2f", self.source())

    def test_tv_preview_is_image_only_non_focusable_with_physical_top_right_badge(self) -> None:
        preview = self.live_tv_preview()
        self.assertIn("aspectRatio(16f / 9f)", preview)
        self.assertIn("RoundedCornerShape((unit * LIVE_TV_ASTRA_PREVIEW_RADIUS_U).dp)", preview)
        self.assertIn("ContentScale.Fit", preview)
        self.assertIn("v6-live-tv-preview-image", preview)
        self.assertIn("v6-live-tv-artwork-fallback", preview)
        self.assertIn("Color(0xFFBE2436)", preview)
        self.assertIn("R.drawable.v6_ic_livecircle", preview)
        self.assertIn('text = "مباشر"', preview)
        self.assertNotIn('"بث مباشر"', preview)
        self.assertIn("AbsoluteAlignment.TopRight", preview)
        self.assertIn("absolutePadding(", preview)
        self.assertIn('contentDescription = "معاينة قناة $displayName"', preview)
        for forbidden in (
            "FocusButton(",
            ".clickable(",
            ".focusable(",
            "focusRequester(",
            "combinedClickable(",
            "AsyncImage(model = item.posterUrl,\n                        contentDescription = v6DisplayChannelName",
            "تشغيل القناة",
            "مشاهدة",
            "المفضلة",
            "PlayArrow",
            "floatPlay",
            "lastChannel",
            "last-channel",
        ):
            self.assertNotIn(forbidden, preview)
        # Preview branch replaces the old focusable LiveStage for TV only.
        catalog = self.live_catalog()
        preview_pane = self.section("fun LivePreviewPane(", "@Composable\n    fun LiveCatalogBody(")
        self.assertIn("else if (isTv)", preview_pane)
        self.assertIn("LiveTvPreviewPane(", preview_pane)
        self.assertIn("LivePreviewStage(", preview_pane)
        self.assertIn("LiveTvChannelRow(", catalog)
        self.assertIn("LivePreviewStage(", catalog)

    def test_tv_channel_row_is_lightweight_owner_astra_anatomy_and_remote_contract(self) -> None:
        row = self.live_tv_row()
        self.assertIn("liveTvChannelPositionLabel(index)", row)
        self.assertIn("LiveTvChannelLogo(", row)
        self.assertIn("v6DisplayChannelName(item.name)", row)
        self.assertIn("LiveTvWaveIndicator(", row)
        self.assertIn("if (playing)", row)
        self.assertIn("R.drawable.v6_ic_wave", self.section("private fun LiveTvWaveIndicator(", "private fun LiveTvChannelRow("))
        self.assertIn("Icons.Rounded.Favorite", row)
        self.assertIn("Icons.Outlined.FavoriteBorder", row)
        self.assertIn('contentDescription = if (isFavorite) {', row)
        self.assertIn("combinedClickable(", row)
        self.assertIn("onClick = onClick", row)
        self.assertIn("onLongClick = onLongClick", row)
        self.assertIn("RemoteSelectGestureLatch", row)
        self.assertIn("isRemoteSelectKeyCode()", row)
        self.assertIn("remoteSelectLatch.onKeyDown(", row)
        self.assertIn("if (!remoteSelectLatch.onKeyUp()) onClick()", row)
        self.assertIn("v6FocusEdge(", row)
        self.assertIn("v6-live-tv-row-${item.id}", row)
        self.assertIn("v6-live-tv-wave", row)
        self.assertIn("v6-live-tv-favorite-${item.id}", row)
        self.assertNotIn("ChannelListItem(", row)
        self.assertNotIn("FocusButton(", row)
        self.assertNotIn("playRequester", row)
        self.assertNotIn("favoriteRequester", row)
        self.assertNotIn("v6-card", row)
        # Lightweight subtle separators, not a heavy per-row card box.
        self.assertIn("Alignment.BottomCenter", row)
        self.assertIn("v6.rule", row)

    def test_playback_waveform_is_actual_session_only_and_draw_only(self) -> None:
        source = self.source()
        ownership = self.section(
            "internal fun liveTvActivePlayingChannelId(",
            "internal fun liveTvChannelPositionLabel(",
        )
        self.assertIn("state.playback?.takeIf { it.isLive && it.streamKind == \"live\" }?.streamId", ownership)
        self.assertNotIn("previewState", ownership)
        self.assertNotIn("favorites", ownership)
        self.assertNotIn("history", ownership)
        wave = self.section("private fun LiveTvWaveIndicator(", "private fun LiveTvChannelRow(")
        self.assertIn("rememberInfiniteTransition(", wave)
        self.assertIn("drawWithContent {", wave)
        self.assertIn("phase.value", wave)
        self.assertIn("v6-live-tv-wave", self.source())
        catalog = self.live_catalog()
        self.assertIn("val activeLivePlaybackChannelId = liveTvActivePlayingChannelId(state)", catalog)
        self.assertIn("playing = activeLivePlaybackChannelId == channel.id", catalog)
        self.assertNotIn("planning", wave)

    def test_obsolete_tv_preview_requesters_and_actions_removed_but_non_tv_preserved(self) -> None:
        catalog = self.live_catalog()
        tv_row_call = self.section("if (isTv) {\n                        LiveTvChannelRow(", "} else {\n                        ChannelListItem(")
        self.assertIn("modifier = Modifier.restoreFocus(restore, channelRequester)", tv_row_call)
        self.assertNotIn("focusProperties", tv_row_call)
        self.assertNotIn("playRequester", tv_row_call)
        self.assertNotIn("favoriteRequester", tv_row_call)
        # Phone/tablet/foldable non-TV path still delegates to the existing shared stage/rows.
        self.assertIn("ChannelListItem(", catalog)
        self.assertIn("LiveStage(", self.source())
        mobile = catalog[catalog.index("liveTwoPane -> Row("):]
        self.assertIn("LiveChannelsPane(", mobile)
        self.assertIn("LivePreviewPane(", mobile)
        self.assertIn("if (showTouchPreview)", catalog)
        self.assertIn("ChannelListItem(", catalog[catalog.index("if (showTouchPreview)"):])
        self.assertIn("onOpen(channel)", catalog)
        self.assertIn("onLongClick = rowOnLongClick", catalog)
        self.assertIn("onRemoteLongClick = rowOnRemoteLongClick", catalog)
        self.assertIn("LiveFavoriteMutationOrigin.ROW", catalog)


if __name__ == "__main__":
    unittest.main()
