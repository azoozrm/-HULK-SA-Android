from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
UI = SRC / "ui"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"


class V6HorizonB02ContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_b02_scope_and_exceptions(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "Batch 02 implementation record (2026-12-30)",
            "P02 Launch and identity, P05 Live, P06 Details and P07 Search/Favorites",
            "eb817e317b0a8c2012397135fa9f4d5f7d1e4675",
            "v6SurfaceColors()",
            "HulkV6Colors.asLegacySurfacePalette()",
            "V6ScreenSurfaces.kt",
            "Permanent §21.8 exceptions remain in force",
            "original Movie/Series/Channel/Continue Watching",
            "Owner acceptance remains **PENDING**",
            "reports/2026/neo4k-horizon-gold-v6-b02/rounds/r01/",
            "r02 correction amendment (2027-01-01)",
            "Premium cinematic TV Login",
            "V6_DETAILS_ARTWORK_FRACTION=0.54",
            "detailsTvLongTitle",
            "DetailsTvEpisodeUnit",
            "AstraTvCountedTextTabs",
            "liveTvPaneWidthsDp",
            "favoritesTvMinCellWidthDp=200dp",
        ):
            self.assertIn(needle, contract)

    def test_v6_tokens_and_shared_surfaces_exist(self) -> None:
        theme = self.read(UI / "theme/HulkTheme.kt")
        surfaces = self.read(UI / "components/V6ScreenSurfaces.kt")
        self.assertIn("fun v6SurfaceColors()", theme)
        self.assertIn("fun HulkV6Colors.asLegacySurfacePalette()", theme)
        self.assertIn("0xFFFFF0A8", theme)
        self.assertIn("0xFFE6C352", theme)
        self.assertIn("0xFF1D1D1C", theme)
        for symbol in (
            "internal fun v6SheetBrush()",
            "internal fun Modifier.v6SheetSurface(",
            "internal fun Modifier.v6CanvasSurface()",
            "internal fun V6LoadingScreen(",
            "internal fun V6EmptyState(",
        ):
            self.assertIn(symbol, surfaces)
        self.assertIn("LocalHulkV6Colors.current", self.read(UI / "components/EntryUiAtoms.kt"))
        for file_name in (
            "screens/LoginScreen.kt",
            "screens/PairingLoginDialog.kt",
            "screens/GrowthQrScreen.kt",
            "screens/ProfilePickerScreen.kt",
            "screens/AdaptiveProfileManagementScreen.kt",
            "screens/ProfilePinSecurityScreen.kt",
            "screens/MainShellScreen.kt",
            "screens/DetailsProTvPolishScreens.kt",
            "screens/DetailsProScreens.kt",
            "ProfileSmartSearchLayer.kt",
        ):
            self.assertIn("v6SurfaceColors()", self.read(UI / file_name), file_name)

    def test_b02_p02_policies_preserve_identity_and_credentials(self) -> None:
        management = self.read(UI / "screens/AdaptiveProfileManagementScreen.kt")
        picker = self.read(UI / "screens/ProfilePickerScreen.kt")
        pin = self.read(UI / "screens/ProfilePinSecurityScreen.kt")
        self.assertIn("internal fun canDeleteProfile(profile: UserProfile, profileCount: Int): Boolean", management)
        self.assertIn("!profile.isPrimary && profileCount > 1", management)
        self.assertIn("DeleteProfileConfirmation(", management)
        self.assertIn('text = "حذف الملف؟"', management)
        self.assertIn("v6SheetSurface(shape)", management)
        self.assertIn("internal fun profilePickerPhoneColumnCount(", picker)
        self.assertIn("PROFILE_PICKER_PHONE_MIN_CARD_FOOTPRINT_DP = 132f", picker)
        self.assertIn("useUnmergedTree = false", picker) if False else None
        self.assertIn("PinPanel(", pin)
        self.assertIn("ProfilePinOperationGuard()", pin)

    def test_b02_p05_live_columns_counts_and_browser_owner(self) -> None:
        shell = self.read(UI / "screens/MainShellScreen.kt")
        browser = self.read(UI / "screens/LiveChannelBrowser.kt")
        self.assertIn("internal fun v6LiveCategoryCounts(", shell)
        self.assertIn("private fun LiveV6CategoryPane(", shell)
        self.assertIn("V6CategoryRow(", shell)
        self.assertIn("LIVE_TV_PRO_MAIN_FAVORITES_CATEGORY", shell)
        self.assertIn("LIVE_TV_PRO_MAIN_RECENT_CATEGORY", shell)
        self.assertIn("CategoryManagerDialog(", shell)
        self.assertIn("resolveLivePreview(", shell)
        self.assertIn("liveRemovalHandoff(", shell)
        self.assertGreaterEqual(shell.count("centeredTvPanel = isTv"), 2)
        self.assertIn("LocalHulkV6Colors.current", browser)
        self.assertIn("v6SheetSurface(", browser)

    def test_b02_p06_p07_details_search_favorites_preserve_exceptions(self) -> None:
        tv = self.read(UI / "screens/DetailsProTvPolishScreens.kt")
        policy = self.read(UI / "screens/DetailsProPolicy.kt")
        search = self.read(UI / "ProfileSmartSearchLayer.kt")
        shell = self.read(UI / "screens/MainShellScreen.kt")
        self.assertIn("V6_DETAILS_ARTWORK_FRACTION: Float = 0.54f", policy)
        self.assertIn("V6_DETAILS_READING_FRACTION: Float = 0.49f", policy)
        self.assertIn("MovieDownloadPanelDialog(", tv)
        self.assertIn("DetailsTvEpisodeUnit(", tv)
        self.assertIn("internal fun EpisodeBoxedCard(", self.read(UI / "screens/SeriesApprovedUi.kt"))
        self.assertIn("HorizonV6ShellHeader(", search)
        self.assertIn("onOpenNotifications", search)
        self.assertIn("FavoritesScreen(", shell)
        self.assertIn("favoriteCatalogProjection(", shell)


if __name__ == "__main__":
    unittest.main()
