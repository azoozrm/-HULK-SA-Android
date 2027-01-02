from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
UI = SRC / "ui"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonB02R01Fix1ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    def test_contract_records_r01_fix1_amendment(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r01-fix1 correction amendment (2026-12-30)",
            "Frozen content cards (owner clarification)",
            "C11 password eye control",
            "canonical eligible membership",
            "physical-right channels / physical-left preview",
            "temporary IME-visible editing effect was removed",
            "V6 in-composition modal overlay",
            "4-line caps were removed",
            "profile deletion confirmation is a true in-composition modal",
            "traceability anchors now resolve to actual functions",
        ):
            self.assertIn(needle, contract)

    def test_login_centered_and_password_eye_preserve_contract(self) -> None:
        login = self.read(UI / "screens/LoginScreen.kt")
        self.assertIn("contentAlignment = Alignment.Center", login)
        self.assertIn("login-password-eye", login)
        self.assertIn("اظهار كلمة المرور", login)
        self.assertIn("اخفاء كلمة المرور", login)
        self.assertIn("LoginPasswordVisibilityAction(", login)
        self.assertIn("PasswordVisualTransformation", login)

    def test_live_counts_empty_and_adaptive_layout_markers(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        self.assertIn("internal fun v6LiveCategoryCounts(", shell)
        self.assertIn("recentChannelIds", shell)
        self.assertIn("virtualChannelIds", shell)
        self.assertIn("internal fun liveEmptyNotice(", shell)
        self.assertIn("v6-live-category-pane", shell)
        self.assertIn("v6-live-channels-pane", shell)
        self.assertIn("v6-live-preview-pane", shell)
        self.assertIn("v6-live-book-right", shell)
        self.assertIn("v6-live-book-left", shell)
        self.assertIn("liveWideThreeColumn", shell)
        self.assertIn("liveTwoPane", shell)
        self.assertIn("FavoritesEmptyCatalogState(", shell)
        self.assertIn("liveCanonicalCatalog", shell)
        # Owner r01-fix1 correction: Live category management uses the same centered panel as
        # Movies/Series category management (centeredTvPanel = isTv on both manager call sites).
        self.assertGreaterEqual(shell.count("centeredTvPanel = isTv"), 2)

    def test_search_keyboard_and_focus_fixes_present(self) -> None:
        search = self.read(UI / "ProfileSmartSearchLayer.kt")
        self.assertIn("backSequenceConsumed", search)
        self.assertIn("submitGuard", search)
        self.assertIn("KeyboardActions(", search)
        self.assertIn("onSearch =", search)
        self.assertIn("onDone =", search)
        self.assertIn("latestQuery", search)
        self.assertNotIn("railSearchRequester", search)
        self.assertNotIn("railReturnRequester", search)
        self.assertNotIn("useRail", search)

    def test_voice_production_overlay_and_platform_boundary(self) -> None:
        voice = self.read(UI / "VoiceSearchFoundation.kt")
        self.assertIn("internal sealed interface VoiceSearchUiState", voice)
        self.assertIn("internal interface VoiceSearchPlatform", voice)
        self.assertIn("VoiceSearchUiState.Listening", voice)
        self.assertIn("VoiceSearchUiState.Error", voice)
        self.assertIn("VoiceSearchAppLayer(", voice)
        self.assertIn("onCancelVoiceSearch", voice)
        self.assertIn("focusGroup()", voice)
        main = self.read(SRC / "MainActivity.kt")
        tv = self.read(SRC / "TvMainActivity.kt")
        self.assertIn("voiceState", main)
        self.assertIn("onCancelVoiceSearch", main)
        self.assertIn("voiceState", tv)
        self.assertIn("onCancelVoiceSearch", tv)

    def test_details_titles_unclamped_and_profile_modal_focus_guard(self) -> None:
        details = self.read(UI / "screens/DetailsProTvPolishScreens.kt")
        self.assertNotIn("maxLines = 4", details)
        management = self.read(UI / "screens/AdaptiveProfileManagementScreen.kt")
        self.assertIn("deleteRequesters", management)
        self.assertIn("pendingDeleteProfile", management)
        self.assertIn("وصلت إلى الحد الأقصى لعدد الملفات الشخصية", management)
        self.assertIn("BackHandler", management)
        self.assertIn("focusGroup()", management)

    def test_card_freeze_restored_in_affected_implementations(self) -> None:
        comps = self.read(UI / "components/HulkComponents.kt")
        for function in ("ChannelListItem", "MoviesCatalogBoxedCard", "SeriesCatalogBoxedCard", "BoxedHistoryCard", "LiveChannelHomeCard"):
            start = comps.index("fun " + function + "(")
            block = comps[start : comps.find("\n}\n", start) + 3]
            self.assertNotIn("v6Style", block, function)
        series_ui = self.read(UI / "screens/SeriesApprovedUi.kt")
        start = series_ui.index("internal fun EpisodeBoxedCard(")
        block = series_ui[start : series_ui.index("\n}\n", start) + 3]
        self.assertNotIn("v6FocusEdge", block)
        self.assertNotIn("v6Style", block)
        browser = self.read(UI / "screens/LiveChannelBrowser.kt")
        start = browser.index("fun BrowserChannelRow(")
        block = browser[start : browser.index("\n    }\n", start) + 7]
        self.assertNotIn("v6FocusEdge", block)
        self.assertNotIn("v6.selectedFocusFill", block)


if __name__ == "__main__":
    unittest.main()
