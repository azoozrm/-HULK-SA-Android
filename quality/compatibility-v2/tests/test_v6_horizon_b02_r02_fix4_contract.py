from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
THEME = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/theme/HulkTheme.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonB02Fix4ContractTest(unittest.TestCase):
    """B02 R02-FIX4 Sol review corrections: display context, preview artwork, empty copy, focus."""

    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    def test_shared_contract_records_fix4_bounded_corrections(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r02-fix4 amendment — Sol independent review corrections (2027-01-02)",
            "preserving frozen FIX3",
            "neo4k-horizon-gold-v6-b02-r02-fix3-c8afc2683f9ab3af",
            "c8afc2683f9ab3af94c169a8560dfd58ec8cc520af882fd8e3d4d4961b652b14",
            "HD/4K SPORTS |AR",
            "HD amz UK: TNT SPORTS 3 AR: 4K",
            "اضغط مطولا على OK لحفظ القناة في المفضلة",
            "FocusRequester is not initialized",
            "reports/2026/neo4k-horizon-gold-v6-b02/rounds/r02-fix4/",
        ):
            self.assertIn(needle, contract)

    def test_display_context_corrections_preserve_natural_words_quality_emoji_and_content(self) -> None:
        theme = self.read(THEME)
        self.assertIn('private val V6_NATURAL_WORD_TAGS = setOf("BE", "DE", "EN", "ES", "IN", "WIT")', theme)
        leading_start = theme.index("private fun v6StripLeadingMetadata(")
        leading_end = theme.index("private fun v6TrailingEmojiSuffixStart(", leading_start)
        leading = theme[leading_start:leading_end]
        self.assertIn("compoundQuality", leading)
        self.assertIn("V6_TRAILING_QUALITY_EXCLUSIONS", leading)
        trailing_start = leading_end
        trailing_end = theme.index("private fun v6InternalTagCaseAllowed(", trailing_start)
        trailing = theme[trailing_start:trailing_end]
        self.assertIn("v6TrailingEmojiSuffixStart(input)", trailing)
        self.assertIn("token != upper", trailing)
        self.assertIn("V6_NATURAL_WORD_TAGS", trailing)
        embedded_start = trailing_end
        embedded_end = theme.index("private fun v6CollapseWhitespace(", embedded_start)
        embedded = theme[embedded_start:embedded_end]
        self.assertIn("else if (i < start)", embedded)
        self.assertIn("out.append(input, i, start)", embedded)
        self.assertIn("upper !in V6_NATURAL_WORD_TAGS", embedded)

    def test_tv_live_preview_artwork_order_row_logo_and_empty_copy_are_scoped(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertIn("internal fun liveTvPreviewArtworkCandidates(", shell)
        self.assertIn("itemBackdrop = item.backdropUrl", shell)
        self.assertIn("itemPoster = item.posterUrl", shell)
        preview_start = shell.index("@Composable\nprivate fun LiveTvPreviewPane(")
        logo_start = shell.index("@Composable\nprivate fun LiveTvChannelLogo(", preview_start)
        preview = shell[preview_start:logo_start]
        self.assertIn("liveTvPreviewArtworkCandidates(item)", preview)
        self.assertIn("key(item.id, activeArtworkUrl)", preview)
        self.assertIn("ContentScale.Fit", preview)
        self.assertIn("v6-live-tv-preview-image", preview)
        self.assertIn("v6-live-tv-artwork-fallback", preview)
        self.assertNotIn("focusRequester(", preview)
        logo_end = shell.index("@Composable\nprivate fun LiveTvWaveIndicator(", logo_start)
        logo = shell[logo_start:logo_end]
        self.assertIn("val url = item.posterUrl", logo)
        self.assertNotIn("backdropUrl", logo)
        self.assertIn("if (isTv) {", shell)
        self.assertIn('"اضغط مطولا على OK لحفظ القناة في المفضلة"', shell)
        self.assertIn('"اضغط على القلب في اي قناة لحفظها هنا"', shell)
        self.assertIn("supportingText = if (isTv) null else liveEmptyCopy?.supportingText", shell)

    def test_focus_handoff_waits_for_exact_row_layout_before_requesting_focus(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertIn("private suspend fun awaitLiveTvChannelRowLayout(", shell)
        helper_start = shell.index("private suspend fun awaitLiveTvChannelRowLayout(")
        helper_end = shell.index("private class DownloadFocusHandle", helper_start)
        helper = shell[helper_start:helper_end]
        self.assertIn("layout.totalItemsCount == exact.size", helper)
        self.assertIn("it.index == targetIndex && it.key == target.id && it.size > 0", helper)
        self.assertIn("awaitLiveTvChannelRowLayout(listState, exact, targetIndex)", shell)
        self.assertIn("awaitLiveTvChannelRowLayout(listState, exact, decision.index)", shell)
        live_start = shell.index("private fun LiveCatalogScreen(")
        live_end = shell.index("private fun LivePreviewStage(", live_start)
        live = shell[live_start:live_end]
        self.assertIn("channelRequester.requestFocus()", live)
        self.assertNotIn("FocusRequester is not initialized", live)


if __name__ == "__main__":
    unittest.main()
