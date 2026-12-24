from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SCREENS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens"
HOME_MANAGER = SCREENS / "HomeSectionManagerDialog.kt"
LIVE_BROWSER = SCREENS / "LiveChannelBrowser.kt"
STRIP = SCREENS / "RemoteHintStrip.kt"
MAIN_SHELL = SCREENS / "MainShellScreen.kt"
CHROME = SCREENS / "ManagementDialogChrome.kt"


class UnifiedManagementDialogsContractTest(unittest.TestCase):
    def test_home_manager_uses_the_unified_chrome_and_no_footer_button(self) -> None:
        home = HOME_MANAGER.read_text(encoding="utf-8")
        self.assertIn('title = "ادارة الرئيسية"', home)
        # R03: the Home manager has no scope subtitle and must not reserve an empty slot for one.
        self.assertNotIn("الرئيسية فقط", home)
        self.assertNotIn("scope =", home)
        self.assertNotIn("scopeText", home)
        self.assertIn("ManagementDialogHeader(", home)
        self.assertIn("ManagementHintBar(", home)
        self.assertIn("positionLabel = (index + 1).toString().padStart(2, '0')", home)
        self.assertIn("R.drawable.v6_ic_grip", home)
        self.assertIn("R.drawable.v6_ic_view", home)
        self.assertIn("if (movingKey != null) cancelMove() else onDismiss()", home)
        self.assertNotIn('"تم"', home)
        self.assertNotIn("لترتيب الاقسام", home)
        self.assertNotIn("FocusButton(", home)
        self.assertIn(".height(dialogHeight)", home)
        self.assertIn(".weight(1f)", home)

    def test_category_manager_uses_the_unified_chrome_for_all_callers(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        start = shell.index("internal fun CategoryManagerDialog(")
        manager = shell[start : shell.index("private fun LiveCategoryManagerRow(", start)]
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)
        self.assertIn("if (movingId != null) cancelMove() else onDismiss()", manager)
        self.assertNotIn('"تم"', manager)
        self.assertNotIn("لترتيب الفئات", manager)
        # R03: the category managers no longer show a section-name subtitle either.
        self.assertNotIn("scopeText", shell)
        self.assertNotIn('scope = "البث المباشر"', shell)

    def test_shared_strip_is_used_by_the_dialogs_and_the_live_browser(self) -> None:
        strip = STRIP.read_text(encoding="utf-8")
        chrome = CHROME.read_text(encoding="utf-8")
        browser = LIVE_BROWSER.read_text(encoding="utf-8")
        self.assertIn("internal fun RemoteHintStrip(", strip)
        self.assertIn("private fun RemoteKeycap(", strip)
        self.assertIn("ManagementHintBar(", chrome)
        self.assertIn("RemoteHintStrip(", chrome)
        # R04: the Live channel browser footer reuses the same strip, not its own instruction row.
        self.assertIn("RemoteHintStrip(", browser)
        self.assertIn('RemoteHintItem("BACK", "اغلاق")', browser)
        for retired in ("fun InstructionToken(", "fun InstructionDivider(", "fun SelectInstructionGroup(",
                        "fun FavoriteInstructionGroup(", "fun CloseInstructionGroup(", "RemoteBackKey("):
            self.assertNotIn(retired, browser)

    def test_hints_use_outlined_keycaps_and_no_back_arrow(self) -> None:
        strip = STRIP.read_text(encoding="utf-8")
        browser = LIVE_BROWSER.read_text(encoding="utf-8")
        # R05: OK and BACK are outlined keycaps. The arrow treatment is superseded and must be gone.
        self.assertNotIn("ArrowBack", strip)
        self.assertNotIn("RemoteBackKey", strip)
        self.assertIn("private fun RemoteKeycap(", strip)
        self.assertIn('testTag("management-hint-keycap")', strip)
        self.assertIn("RoundedCornerShape(5.dp)", strip)
        self.assertIn(".border(1.dp, NeoNeutralSurfaces.stroke, shape)", strip)
        # A keycap is a passive indicator, never a button.
        keycap = strip[strip.index("private fun RemoteKeycap("):]
        self.assertNotIn("clickable", keycap)
        self.assertNotIn("focusable", keycap)
        # The colon sits between the keycap/qualifier and the Arabic label.
        self.assertIn('text = ":"', strip)
        # Browser content and order per the owner packet.
        self.assertIn('RemoteHintItem("OK", "اختيار القناة")', browser)
        self.assertIn('RemoteHintItem("OK", "اضافة او ازالة من المفضلة", qualifier = "مطولا")', browser)
        self.assertIn('RemoteHintItem("BACK", "اغلاق")', browser)
        self.assertLess(
            browser.index('RemoteHintItem("OK", "اختيار القناة")'),
            browser.index('RemoteHintItem("BACK", "اغلاق")'),
        )

    def test_home_icon_mapping_is_by_stable_key_with_exact_rounded_vectors(self) -> None:
        chrome = CHROME.read_text(encoding="utf-8")
        expected = {
            "continue": "Icons.Rounded.PlayArrow",
            "favorite-live": "Icons.Rounded.LiveTv",
            "favorite-vod": "Icons.Rounded.Favorite",
            "new-episodes": "Icons.Rounded.Tv",
            "recent-movies": "Icons.Rounded.Movie",
            "recent-series": "Icons.Rounded.Tv",
            "because-watched": "Icons.Rounded.Schedule",
            "recommended": "Icons.Rounded.VideoLibrary",
            "popular-live": "Icons.Rounded.LiveTv",
            "top-movies": "Icons.Rounded.Star",
            "top-series": "Icons.Rounded.Star",
            "downloads": "Icons.Rounded.Download",
        }
        for key, icon in expected.items():
            self.assertIn(f'"{key}" -> {icon}', chrome)

    def test_header_close_is_physical_left_and_hints_cover_both_modes(self) -> None:
        chrome = CHROME.read_text(encoding="utf-8")
        home_manager = HOME_MANAGER.read_text(encoding="utf-8")
        # Astra V6: title on the physical right, circular close on the physical left.
        self.assertIn("ManagementCloseButton(", chrome)
        self.assertIn("R.drawable.v6_ic_close", chrome)
        self.assertIn("textAlign = androidx.compose.ui.text.style.TextAlign.Right", chrome)
        self.assertIn("ManagementHint(\"OK\", \"إخفاء أو إظهار\")", chrome)
        self.assertIn('ManagementHint("OK", "ترتيب", qualifier = "مطولا")', chrome)
        self.assertIn('ManagementHint("BACK", "خروج")', chrome)
        self.assertIn('ManagementHint("OK", "حفظ")', chrome)
        self.assertIn('ManagementHint("↑ ↓", "تحريك")', chrome)
        self.assertIn('ManagementHint("BACK", "الغاء")', chrome)
        self.assertIn(".background(v6.sheet)", home_manager)
        self.assertIn(".background(v6.raised)", chrome)
        self.assertIn('testTag("management-dialog-header")', chrome)
        # R03/Astra: no scope/subtitle line in any window; measured V6 header padding.
        self.assertNotIn("scope: String?", chrome)
        self.assertNotIn("scope =", chrome)
        self.assertIn("(unit * 0.85f).coerceIn(8f, 18f).dp", chrome)
        self.assertIn("لمسة للإخفاء أو الإظهار", chrome)
        strip = STRIP.read_text(encoding="utf-8")
        self.assertIn('groupTestTag: String = "management-hint-group"', strip)
        self.assertIn('barTestTag: String = "management-hint-bar"', strip)
        # R03: one integrated strip like the Live channel browser footer.
        # R04 final: the row/stack choice comes from the measured content, not a fixed breakpoint.
        self.assertIn("SubcomposeLayout(", strip)
        self.assertIn("rowWidth <= availableWidth", strip)
        self.assertNotIn("wrapBreakpoint", strip)
        self.assertIn("RemoteHintDivider()", strip)
        self.assertIn("private fun RemoteKeycap(caption: String)", strip)
        self.assertIn("fontSize = 10.sp", strip)
        self.assertIn("lineHeight = 14.sp", strip)
        self.assertNotIn("FlowRow(", strip)
        self.assertNotIn("fontSize = 8.sp", chrome)
        self.assertNotIn("fontSize = 9.sp", chrome)


if __name__ == "__main__":
    unittest.main()
