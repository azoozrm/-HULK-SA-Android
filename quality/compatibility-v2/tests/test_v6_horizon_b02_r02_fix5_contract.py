from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
UNIT = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/LiveTvViewportRestorationPolicyTest.kt"


class V6HorizonB02Fix5ContractTest(unittest.TestCase):
    """B02 R02-FIX5 bounded TV Live exact viewport restoration correction."""

    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @classmethod
    def live(cls) -> str:
        source = cls.read(MAIN_SHELL)
        start = source.index("private fun LiveCatalogScreen(")
        return source[start : source.index("private fun LivePreviewStage(", start)]

    def test_contract_records_fix5_amendment_preserving_fix4_and_limits(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r02-fix5 amendment — TV Live exact viewport restoration (2027-01-02)",
            "neo4k-horizon-gold-v6-b02-r02-fix4-c96697f362d30a27",
            "c96697f362d30a2742c9e6b851ae615dfde3c2960f61df7ec85d89f905c77956",
            "captures the actual `LazyListState` first-visible stable key/index",
            "arbitrary delays, hardcoded indices, permanent scroll locks",
            "P2 remains verified on FIX4 by reused hash; G2 remains UNKNOWN",
            "reports/2026/neo4k-horizon-gold-v6-b02/rounds/r02-fix5/",
            "Owner amendment LIVE-01 — centered preview group (2027-01-02)",
            "Owner amendment LIVE-02 — TV Live remote hints (2027-01-02)",
            "RemoteHintItem(\"OK\", \"تشغيل القناة\")",
            "RemoteHintItem(\"OK\", \"اضافة الى المفضلة\"",
            "RemoteHintItem(\"OK\", \"ازالة من المفضلة\"",
            "no animation, clickable",
        ):
            self.assertIn(needle, contract)

    def test_navigation_memory_keeps_focus_identity_separate_from_viewport_snapshot(self) -> None:
        shell = self.read(MAIN_SHELL)
        for needle in (
            "val viewportItemKey: String = \"\"",
            "val viewportContextKey: String = \"\"",
            "val viewportLayoutKey: String = \"\"",
            "internal data class LiveTvViewportSnapshot(",
            "internal fun saveLiveViewport(",
            "internal fun clearLiveViewport(",
            "val current = position(destination)",
            "positions[destination] = current.copy(",
            "internal fun resolveLiveTvViewportRestore(",
            "internal fun resolveLiveTvRememberedFocusIndex(",
        ):
            self.assertIn(needle, shell)
        save_start = shell.index("internal fun saveLiveViewport(")
        save_end = shell.index("internal fun clearLiveViewport(", save_start)
        save = shell[save_start:save_end]
        self.assertIn("viewportItemKey = snapshot.viewportItemKey", save)
        self.assertNotIn("itemKey =", save)
        self.assertNotIn("itemIndex =", save)

    def test_tv_live_captures_at_departure_only_and_restores_after_layout_ready(self) -> None:
        live = self.live()
        self.assertIn("val captureLiveTvViewport: () -> Unit = {", live)
        self.assertIn("val latestCaptureLiveTvViewport by rememberUpdatedState(captureLiveTvViewport)", live)
        self.assertIn("DisposableEffect(isTv, listState, navigationMemory, liveProfileScope)", live)
        self.assertIn("onDispose {\n            if (isTv) latestCaptureLiveTvViewport()", live)
        self.assertIn("navigationMemory.saveLiveViewport(MainDestination.LIVE, snapshot)", live)
        self.assertIn("captureLiveTvViewport()\n                                onOpen(channel)", live)
        # The only continuous LazyListState index collector stays phone-only; TV never writes per
        # frame viewport state into navigation memory.
        self.assertIn("LaunchedEffect(listState, visible, isTv) {", live)
        self.assertIn("if (isTv) return@LaunchedEffect", live)
        self.assertEqual(1, live.count("listState.firstVisibleItemIndex"))
        self.assertNotIn("snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->\n            if (isTv)", live)

        for needle in (
            "if (isTv && decision.requestId == null)",
            "layout.totalItemsCount == exact.size &&",
            "layout.viewportSize.width > 0 &&",
            "liveTvViewportLayoutKey(",
            "resolveLiveTvViewportRestore(",
            "liveTvViewportRestoreLock.suppressBringIntoView = true",
            "listState.scrollToItem(restore.index, restore.scrollOffset)",
            "awaitLiveTvFirstVisibleLayout(listState, exact, restore.index, restore.scrollOffset)",
            "awaitLiveTvChannelRowLayout(listState, exact, decision.index)",
            "channelRequester.requestFocus()",
            "liveTvFirstVisibleMatches(",
            "liveFocusOwner.completeFocus(attemptToken, decision.requestId, focused)",
            "finally {\n                        liveTvViewportRestoreLock.suppressBringIntoView = false",
            "navigationMemory.clearLiveViewport(MainDestination.LIVE)",
            "resolveLiveTvRememberedFocusIndex(exact, remembered.itemKey, remembered.itemIndex)",
        ):
            self.assertIn(needle, live)

        self.assertIn("internal class LiveTvRestorationBringIntoViewSpec(", shell := self.read(MAIN_SHELL))
        self.assertIn("LocalBringIntoViewSpec provides if (isTv) liveTvBringIntoViewSpec else inheritedBringIntoViewSpec", live)
        # Bounded pre-focus token checks remain after each suspension, and no arbitrary delay.
        self.assertGreaterEqual(live.count("if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect"), 8)
        self.assertNotIn("delay(", live)
        self.assertNotIn("Thread.sleep", live)

    def test_fix4_protected_live_behavior_and_helpers_remain_intact(self) -> None:
        shell = self.read(MAIN_SHELL)
        live = self.live()
        for needle in (
            "internal fun liveTvPreviewArtworkCandidates(",
            "key(item.id, activeArtworkUrl)",
            "v6-live-tv-artwork-fallback",
            "اضغط مطولا على OK لحفظ القناة في المفضلة",
            "supportingText = if (isTv) null else liveEmptyCopy?.supportingText",
            "private suspend fun awaitLiveTvChannelRowLayout(",
            "val liveFocusOwner = remember { LiveFocusRequestOwner() }",
            "liveFocusOwner.cancelForUserDeparture()",
            "liveFocusOwner.completeFocus(attemptToken, decision.requestId, focused)",
            "private fun LiveTvChannelRow(",
            "private fun LiveTvWaveIndicator(",
            "onUserFocus = liveFocusOwner::cancelForUserDeparture",
        ):
            self.assertIn(needle, shell)
        self.assertIn("LiveTvPreviewPane(", live)
        self.assertIn("RemoteSelectGestureLatch", shell)
        self.assertIn("onRemoteLongClick = rowOnRemoteLongClick", live)
        self.assertIn("onClick = {\n                                captureLiveTvViewport()\n                                onOpen(channel)\n                            }", live)
        unit = self.read(UNIT)
        for needle in (
            "exact viewport restore requires matching context layout membership and saved index key pair",
            "remembered focus index uses stable key and has deterministic clamped fallback",
            "navigation memory saves viewport separately from focused identity and clears only viewport",
            "restoration bring into view spec delegates normally and suppresses only while locked",
        ):
            self.assertIn(needle, unit)

    def test_live_owner_preview_centering_and_hint_strip_are_bounded_and_passive(self) -> None:
        shell = self.read(MAIN_SHELL)
        preview_start = shell.index("@Composable\nprivate fun LiveTvPreviewPane(")
        preview_end = shell.index("@Composable\nprivate fun LiveTvChannelLogo(", preview_start)
        preview = shell[preview_start:preview_end]
        slot_start = shell.index("@Composable\nprivate fun LiveTvHintSlot(")
        slot = shell[slot_start:preview_start]
        for needle in (
            "Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center)",
            "Column(",
            "verticalArrangement = Arrangement.spacedBy(",
            "LIVE_TV_ASTRA_PREVIEW_HINT_GAP_U",
            "LiveTvHintSlot(",
            "liveTvPreviewArtworkCandidates(item)",
            "ContentScale.Fit",
            "v6-live-tv-preview-image",
            "v6-live-tv-artwork-fallback",
            "v6-live-tv-live-badge",
        ):
            self.assertIn(needle, preview)
        for needle in (
            "RemoteHintStrip(",
            "barTestTag = \"v6-live-tv-hint-strip\"",
            "groupTestTag = \"v6-live-tv-hint-group\"",
            "v6-live-tv-hint-slot-reserved",
            "rememberRemoteHintStripRequiredWidthDp(reservedItems)",
        ):
            self.assertIn(needle, slot)
        self.assertNotIn("focusRequester(", slot)
        self.assertNotIn("clickable", slot)
        self.assertNotIn("onClick", slot)
        # Preview/artwork compatibility preserved; hints are outside the artwork node and passive.
        self.assertNotIn("focusRequester(", preview)
        self.assertNotIn("clickable", preview)
        self.assertNotIn("combinedClickable", preview)
        self.assertNotIn("animate", preview.lower())
        self.assertNotIn("onClick", preview)
        hint_start = shell.index("internal fun liveTvHintItems(")
        hint_end = shell.index("internal fun liveTvHintSlotHeightDp(", hint_start)
        hints = shell[hint_start:hint_end]
        for needle in (
            'RemoteHintItem("OK", "تشغيل القناة")',
            'RemoteHintItem("OK", "اضافة الى المفضلة", qualifier = "مطولا")',
            'RemoteHintItem("OK", "ازالة من المفضلة", qualifier = "مطولا")',
        ):
            self.assertIn(needle, hints)
        self.assertNotIn("clickable", hints)
        self.assertNotIn("focusRequester", hints)
        self.assertNotIn("onClick", hints)
        # Artwork node stays image-only; hint strip is a sibling below it.
        artwork_start = preview.index(".testTag(\"v6-live-tv-preview\")")
        artwork_end = preview.index("LiveTvHintSlot(", artwork_start)
        artwork = preview[artwork_start:artwork_end]
        self.assertIn("v6-live-tv-preview-image", artwork)
        self.assertIn("v6-live-tv-artwork-fallback", artwork)
        self.assertIn("v6-live-tv-live-badge", artwork)
        self.assertNotIn("تشغيل القناة", artwork)
        self.assertNotIn("RemoteHintStrip", artwork)
        # Focused channel state follows actual focus/blur and authoritative membership.
        live = self.live()
        for needle in (
            "var liveTvFocusedChannelId by remember { mutableStateOf<Int?>(null) }",
            "liveTvFocusedChannelId = channel.id",
            "onBlur = {",
            "if (liveTvFocusedChannelId == channel.id) {",
            "liveTvFocusedChannelId = null",
            "val liveTvFocusedFavorite = liveTvFocusedChannel?.let(favorites::contains) == true",
            "val liveTvHintStripItems = remember(",
            "val liveTvReservedHintItems = remember(",
            "hintItems = liveTvHintStripItems",
            "reservedHintItems = liveTvReservedHintItems",
        ):
            self.assertIn(needle, live)
        self.assertIn("if (focusedChannel == null) {\n    emptyList()", hints)

    def test_live_owner_hint_policy_unit_tests_present(self) -> None:
        unit = self.read(UNIT)
        for needle in (
            "live owner hint items are exact and ordered playback then favorite state",
            "live hint slot reserves one row or adaptive stacked height without changing shared defaults",
        ):
            self.assertIn(needle, unit)

    def test_f2d_unreachable_saved_viewport_accepts_natural_clamp_and_releases_lock(self) -> None:
        shell = self.read(MAIN_SHELL)
        helper_start = shell.index("private suspend fun awaitLiveTvFirstVisibleLayout(")
        helper_end = shell.index("private data class TvContentFocusHandoffRequest(", helper_start)
        helper = shell[helper_start:helper_end]
        # Layout-aware completion: wait for the post-scroll layout, then report exact vs natural clamp.
        self.assertIn("): Boolean {", helper)
        self.assertIn("layout.totalItemsCount == exact.size &&", helper)
        self.assertIn("layout.viewportSize.width > 0 &&", helper)
        self.assertIn("layout.viewportSize.height > 0 &&", helper)
        self.assertIn("layout.visibleItemsInfo.isNotEmpty()", helper)
        self.assertIn(
            "return liveTvFirstVisibleMatches(listState, expectedIndex, expectedOffset, exact.size) &&",
            helper,
        )
        self.assertIn(
            "layout.visibleItemsInfo.any { it.index == expectedIndex && it.key == expectedKey }",
            helper,
        )
        self.assertNotIn("firstVisibleItemScrollOffset == expectedOffset", helper)
        # Both restoration attempts are layout-aware; a clamped viewport keeps focus restoration
        # bounded, releases suppression in finally, and drops only the stale exact snapshot.
        live = self.live()
        for needle in (
            "var exactViewportRestored = false",
            "var exactViewport = awaitLiveTvFirstVisibleLayout(listState, exact, restore.index, restore.scrollOffset)",
            "if (exactViewport && !liveTvFirstVisibleMatches(",
            "exactViewport = awaitLiveTvFirstVisibleLayout(listState, exact, restore.index, restore.scrollOffset)",
            "val targetStillAttached = listState.layoutInfo.visibleItemsInfo.any {",
            "if (exactViewport || targetStillAttached) {",
            "exactViewportRestored = exactViewport",
            "if (!exactViewportRestored) {",
            "navigationMemory.clearLiveViewport(MainDestination.LIVE)",
            "finally {\n                        liveTvViewportRestoreLock.suppressBringIntoView = false",
        ):
            self.assertIn(needle, live)
        restore_start = live.index("if (restore != null) {")
        restore_end = live.index("} else if (remembered.viewportItemKey.isNotBlank()) {", restore_start)
        restore = live[restore_start:restore_end]
        self.assertEqual(2, restore.count("awaitLiveTvFirstVisibleLayout("))
        self.assertEqual(2, restore.count("listState.scrollToItem(restore.index, restore.scrollOffset)"))
        self.assertNotIn("delay(", restore)
        self.assertNotIn("Thread.sleep", restore)


if __name__ == "__main__":
    unittest.main()
