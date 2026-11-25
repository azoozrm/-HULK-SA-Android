from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SCREENS = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens"
HOME_MANAGER = SCREENS / "HomeSectionManagerDialog.kt"
MAIN_SHELL = SCREENS / "MainShellScreen.kt"
CHROME = SCREENS / "ManagementDialogChrome.kt"


class UnifiedManagementDialogsContractTest(unittest.TestCase):
    def test_home_manager_uses_the_unified_chrome_and_no_footer_button(self) -> None:
        home = HOME_MANAGER.read_text(encoding="utf-8")
        self.assertIn('title = "ادارة الرئيسية"', home)
        self.assertIn('scope = "الرئيسية فقط"', home)
        self.assertIn("ManagementDialogHeader(", home)
        self.assertIn("ManagementHintBar(", home)
        self.assertIn("homeSectionIcon(row.key)", home)
        self.assertIn("if (movingKey != null) cancelMove() else onDismiss()", home)
        self.assertNotIn('"تم"', home)
        self.assertNotIn("لترتيب الاقسام", home)
        self.assertNotIn("FocusButton(", home)
        self.assertIn(".height(dialogHeight)", home)
        self.assertIn(".weight(1f)", home)

    def test_category_manager_uses_the_unified_chrome_for_all_callers(self) -> None:
        shell = MAIN_SHELL.read_text(encoding="utf-8")
        start = shell.index("private fun CategoryManagerDialog(")
        manager = shell[start : shell.index("private fun LiveCategoryManagerRow(", start)]
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)
        self.assertIn("if (movingId != null) cancelMove() else onDismiss()", manager)
        self.assertNotIn('"تم"', manager)
        self.assertNotIn("لترتيب الفئات", manager)
        self.assertIn('scopeText = if (seriesCategoryManagement) "المسلسلات" else "الافلام"', shell)
        self.assertIn('scopeText = "البث المباشر"', shell)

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
        self.assertIn("AbsoluteAlignment.CenterLeft", chrome)
        self.assertIn('ManagementHint("OK", "اظهار / اخفاء", true)', chrome)
        self.assertIn('ManagementHint("OK مطول", "ترتيب", true)', chrome)
        self.assertIn('ManagementHint("BACK", "حفظ وخروج", false)', chrome)
        self.assertIn('ManagementHint("OK", "حفظ", true)', chrome)
        self.assertIn('ManagementHint("↑ ↓", "تحريك", false)', chrome)
        self.assertIn('ManagementHint("BACK", "الغاء", false)', chrome)
        self.assertIn("NeoNeutralSurfaces.modal", HOME_MANAGER.read_text(encoding="utf-8"))
        self.assertIn("NeoNeutralSurfaces.control", chrome)
        # R02 physical order and readable adaptive hint typography.
        self.assertIn(
            "CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr)",
            chrome,
        )
        self.assertIn("FlowRow(", chrome)
        self.assertIn('testTag("management-header-icon")', chrome)
        self.assertIn("fontSize = 10.sp", chrome)
        self.assertIn("fontSize = 9.sp", chrome)
        self.assertNotIn("fontSize = 8.sp", chrome)


if __name__ == "__main__":
    unittest.main()
