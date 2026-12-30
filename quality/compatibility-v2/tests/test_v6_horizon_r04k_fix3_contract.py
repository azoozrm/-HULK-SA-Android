from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui"
COMPONENTS = SRC / "components/HulkComponents.kt"
SHELL = SRC / "screens/MainShellScreen.kt"
HELPER = SRC / "screens/HomeHistoryRemoval.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
POLICY = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04kFix3PolicyTest.kt"


class V6HorizonR04kFix3ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_home_reveal_effects_revalidate_focus_ownership_after_suspension(self) -> None:
        helper = self.read(HELPER)
        owner = self.section(helper, "internal class HomeFocusRestoreOwner(", "internal fun requestHomeRestoreFocus(")
        self.assertIn("private val onContentPositionFocused: ((NavigationPosition?) -> Unit)? = null,", owner)
        self.assertIn("onContentPositionFocused?.invoke(position)", owner)

        shell = self.read(SHELL)
        self.assertIn("var homeFocusOwnershipRevision by remember { mutableLongStateOf(0L) }", shell)
        self.assertIn("val revokeHomeRowFocusOwnership: () -> Unit = {", shell)
        self.assertIn("onContentPositionFocused = { position ->", shell)
        self.assertIn("val ownerRevision: Long,", shell)
        request = self.section(
            shell,
            "val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->",
            "val homeBottomPadDp = if (isTv)",
        )
        self.assertIn("homeFocusOwnershipRevision,", request)
        self.assertNotIn("HomeTvRowRevealRequest(homeTvRowRevealSerial, rowKey)", request)
        reveal = self.section(
            shell,
            "LaunchedEffect(homeTvRowRevealRequest, isTv, listState) {",
            "// Home model/favorite projection publication can add rows above the focused lower row.",
        )
        self.assertIn("fun stillOwnsReveal(): Boolean =", reveal)
        self.assertIn("homeTvRowRevealRequest?.id == request.id", reveal)
        self.assertIn("homeFocusedRowKey == request.rowKey", reveal)
        self.assertIn("homeFocusOwnershipRevision == request.ownerRevision", reveal)
        self.assertIn("if (!stillOwnsReveal()) return@LaunchedEffect", reveal)
        self.assertIn("if (correction != 0 && stillOwnsReveal())", reveal)
        deferred = self.section(
            shell,
            "val currentHomeFocusedRowKey by rememberUpdatedState(homeFocusedRowKey)",
            "val homeFeed: @Composable (Boolean, Modifier) -> Unit",
        )
        self.assertIn("val ownerRevision = homeFocusOwnershipRevision", deferred)
        self.assertIn("fun stillOwnsRow(): Boolean =", deferred)
        self.assertIn("homeFocusedRowKey == rowKey && homeFocusOwnershipRevision == ownerRevision", deferred)
        self.assertIn("if (correction != 0 && stillOwnsRow()) listState.scrollBy(correction.toFloat())", deferred)
        self.assertIn("if (!stillOwnsRow()) return@LaunchedEffect\n            listState.scrollToItem(targetIndex)", deferred)

    def test_r04k_fix3_design_and_policy_records_present(self) -> None:
        contract = self.read(CONTRACT)
        contract_norm = ' '.join(contract.split())
        for needle in (
            "r04k-fix3 Sol-review corrections (recorded 2026-12-29",
            "r04k-fix3 owner correction (recorded 2026-12-29)",
            "first correct focused item",
            "stable focused key and bounds",
            "Both the strict 1.25x classification and the existing sub-frame",
            "never treated as physical frame-budget evidence",
            "exact stable key and row",
            "favorite projection replacement",
            "removed items with valid fallback",
            "obsolete suspended work cannot scroll",
            "complete bottom edge",
            "physically-right broadcast icon",
            "200% title-fit and visual coverage",
            "natural scrolling with consecutive captures",
            "attributable source freeze",
            "no records are backdated",
            "draw-only invalidation through its attached draw node",
            "without per-frame snapshot state writes",
        ):
            self.assertIn(' '.join(needle.split()), contract_norm)
        self.assertTrue(POLICY.is_file())
        policy = self.read(POLICY)
        for needle in (
            "homeRowRevealAndDeferredModelRevealRevalidateFocusOwnershipAfterEverySuspension",
            "r04kFix3ContractRecordsPerformanceFocusVisualAndFreezeCorrections",
            "approvedChannelDesignAndNoBadgePoliciesRemainIntactWithHomeQualityPresentation",
            "stillOwnsReveal()",
            "stillOwnsRow()",
        ):
            self.assertIn(needle, policy)

    def test_channel_design_keeps_no_badge_and_r04l_home_quality_presentation(self) -> None:
        components = self.read(COMPONENTS)
        live = self.section(components, "fun LiveChannelHomeCard(", "internal class RemoteSelectGestureLatch")
        self.assertIn("val homePresentation = remember(name, channelRowPresentation) {", live)
        self.assertIn("if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null", live)
        self.assertIn("if (channelRowPresentation) null else v6DisplayChannel(name)", live)
        self.assertIn("val homeQuality = if (channelRowPresentation) homePresentation?.quality else null", live)
        for banned in (
            "home-channel-source-badge",
            "sourceTags.lastOrNull()",
            "secondaryInfo",
            "qualityTags",
            "channelNumbers",
        ):
            self.assertNotIn(banned, live)
        self.assertIn("R.drawable.v6_ic_broadcast", live)
        self.assertIn("Color(0xFFFF4E55)", live)
        self.assertIn("ContentScale.Fit", live)
        self.assertIn("channelTitleLayout: V6ChannelRowTitleLayout? = null", live)
        self.assertIn("val channelPulseNode = remember { ChannelLivePulseNode() }", live)
        self.assertIn("channelPulseNode.startPulse()", live)
        self.assertIn("channelPulseNode.stopPulse()", live)
        self.assertIn("fun setPulse(value: Float)", live)
        self.assertIn("invalidateDraw()", live)
        self.assertNotIn("var livePulse by remember", live)


if __name__ == "__main__":
    unittest.main()
