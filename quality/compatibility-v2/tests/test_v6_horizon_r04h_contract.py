from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
RES = REPO_ROOT / "app/src/main/res/drawable"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
HOME_REMOVAL = SRC / "ui/screens/HomeHistoryRemoval.kt"
NOTIFICATIONS = SRC / "ui/screens/LocalNotificationScreens.kt"
HOME_MANAGER = SRC / "ui/screens/HomeSectionManagerDialog.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
R04H_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04hPolicyTest.kt"
FOCUS_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HomeFocusRestoreOwnerTest.kt"


class V6HorizonR04hContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_all_five_r04h_corrections_and_preserves_r04g(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r04h owner physical-review corrections (recorded 2026-12-26",
            "Notification badge visual refinement",
            "#DC2626", "#FFFFFF", "1.5dp separating cutout",
            "Eliminate TV hero vertical bounce",
            "HomeFocusRegion",
            "HomeFeedBringIntoViewSpec",
            "Full-width Home horizontal rows",
            "homeRowContentPaddingDp(gutter) = gutter + 5dp",
            "Compact TV Home Section Manager",
            "preferredWidth = (v6Metrics.unitDp * 31f).dp",
            "dialogHeight = maxHeight.coerceAtLeast(200.dp)",
            "usableWidthDp * 0.28f",
            "weight(1f, fill = false).wrapContentHeight()",
            "Unified outlined header icon system",
            "v6_header_ic_",
            "fillAlpha=\"0.2\"",
            "r04h owner correction (recorded 2026-12-26)",
            "rounds/r04h/",
            "Owner acceptance remains PENDING",
        ):
            self.assertIn(needle, contract)
        # All eight accepted r04g decisions remain recorded unchanged.
        for needle in (
            "TV hero scroll-back clipping", "Hero pagination indicator",
            "Numeric notification badge", "Home actions in the shell header",
            "Continue Watching original cards", "Home row navigation arrows",
            "Continue Watching tune icon", "Display-only title cleaning expansion",
        ):
            self.assertIn(needle, contract)

    def test_notification_badge_palette_cutout_and_metrics(self) -> None:
        notif = self.read(NOTIFICATIONS)
        self.assertIn("internal val V6_HEADER_BADGE_BACKGROUND: Color = Color(0xFFDC2626)", notif)
        self.assertIn("internal val V6_HEADER_BADGE_TEXT: Color = Color(0xFFFFFFFF)", notif)
        self.assertIn("internal const val V6_HEADER_BADGE_SEPARATOR_DP: Float = 1.5f", notif)
        self.assertIn("val innerHeight = (height - separator * 2f)", notif)
        self.assertIn("val innerWidth = maxOf(innerHeight, textWidth + 6f)", notif)
        self.assertIn("val width = (innerWidth + separator * 2f).coerceAtMost(maxWidth)", notif)
        self.assertNotIn("minOf(44f, maxWidth)", notif)
        shell = self.read(MAIN_SHELL)
        badge = self.section(shell, "private fun V6UnreadBadge(", "private fun V6ShellGlyphButton(")
        self.assertNotIn("0xFFFF676E", badge)
        self.assertNotIn("0xFF1B0A0B", badge)
        self.assertIn("V6_HEADER_BADGE_BACKGROUND", badge)
        self.assertIn("V6_HEADER_BADGE_TEXT", badge)
        self.assertIn(".padding(badge.separatorDp.dp)", badge)
        self.assertIn(".background(surroundingColor)", badge)
        self.assertIn("FontWeight.Bold", badge)
        self.assertIn("surroundingColor = v6.underlay", shell)
        self.assertIn("surroundingColor = v6.sheet", shell)
        self.assertIn(".align(AbsoluteAlignment.TopRight)", shell)
        self.assertIn('testTag("v6-unread-badge")', shell)

    def test_region_entry_focus_ownership_and_scoped_bring_into_view(self) -> None:
        helper = self.read(HOME_REMOVAL)
        shell = self.read(MAIN_SHELL)
        self.assertIn("internal enum class HomeFocusRegion", helper)
        self.assertIn("HEADER", helper)
        self.assertIn("HERO", helper)
        self.assertIn("LOWER", helper)
        self.assertIn("if (region != focusRegion)", helper)
        self.assertIn("onContentRegionFocused?.invoke(region.isUpper)", helper)
        self.assertIn("internal fun homeMinimalBringIntoViewDistance(", helper)
        self.assertIn("internal object HomeFeedBringIntoViewSpec", helper)
        self.assertIn("internal class HomeRowBringIntoViewSpec", helper)
        self.assertIn("start < viewportStart && end > viewportEnd -> 0f", helper)
        self.assertIn("internal fun homeRowContentPaddingDp(horizontalGutterDp: Float)", helper)
        self.assertIn("horizontalGutterDp.coerceAtLeast(0f) + 5f", helper)
        shell_region = self.section(
            shell,
            "val markHomeFeedUpperFocused: () -> Unit = {",
            "// Truthful Home error classification",
        )
        self.assertIn("if (!homeFeedUpperFocusOwned)", shell_region)
        self.assertIn("homeFeedUpperFocusRevision += 1L", shell_region)
        self.assertIn("markHomeFeedUpperFocused()", shell_region)
        self.assertIn("homeFeedUpperFocusOwned = false", shell_region)
        self.assertIn("restoreHomeFeedTopOnUpperFocus(", shell)
        self.assertIn("listState.scrollToItem(0, 0)", helper)
        self.assertIn("LocalBringIntoViewSpec provides HomeFeedBringIntoViewSpec", shell)
        self.assertIn("LocalBringIntoViewSpec provides rowBringIntoViewSpec", shell)
        # Header focus callback fires once per entry, not for each header child focus move.
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertNotIn(".onFocusChanged { if (it.hasFocus) onHeaderFocused() }", header)
        self.assertIn("headerRegionFocused", header)
        self.assertIn("var headerRegionFocused by remember", header)

    def test_full_width_rows_transfer_gutter_and_preserve_card_dimensions(self) -> None:
        shell = self.read(MAIN_SHELL)
        feed = self.section(shell, "val homeFeed: @Composable (Boolean, Modifier) -> Unit", "fun applyHomeSectionCustomization")
        self.assertIn("contentPadding = PaddingValues(\n            top = homeTopPadDp.dp,\n            bottom = homeBottomPadDp.dp,\n        )", feed)
        self.assertNotIn("start = homeHorizontalPadDp.dp", feed)
        self.assertIn("padding(horizontal = homeHorizontalGutterDp)", feed)
        for section_name in (
            "private fun HomeBoxedSection(",
            "private fun HomeContinueWatchingSection(",
            "private fun ActiveDownloadsSection(",
        ):
            block = self.section(
                shell,
                section_name,
                "private const val HOME_FAVORITE_LIVE_LIMIT" if "Watching" in section_name else (
                    "private fun downloadKnownProgress" if "Downloads" in section_name else
                    "/**\n * Continue Watching keeps"
                ),
            )
            self.assertIn("horizontalGutterDp: Dp", block)
            self.assertIn("homeRowContentPaddingDp(horizontalGutterDp.value).dp", block)
            self.assertIn(".fillMaxWidth()", block)
            self.assertIn("HomeRowBringIntoViewSpec", block)
            self.assertIn(".padding(horizontal = horizontalGutterDp)", block)
        self.assertIn("internal fun homeBoxedCardWidth(isTv: Boolean, screenWidthDp: Int, screenHeightDp: Int): Dp", shell)
        self.assertIn("const val HOME_MOBILE_BOXED_CARD_WIDTH_DP = 105f", shell)
        self.assertIn("private const val HOME_MOBILE_LIVE_CARD_WIDTH_DP = 160f", shell)

    def test_tv_home_manager_compact_geometry_preserves_other_dialogs(self) -> None:
        manager = self.read(HOME_MANAGER)
        self.assertIn("internal fun homeSectionManagerTvPanelWidthDp(", manager)
        self.assertIn("(width * 0.28f).coerceIn(unit * 18f, unit * 26f)", manager)
        self.assertIn("internal fun homeSectionManagerTvVerticalMarginDp(", manager)
        self.assertIn("headerSpec.markSizeU * unit + headerVerticalPadding * 2f", manager)
        self.assertIn("headerHeightDp + unit * 0.5f", manager)
        self.assertIn("Modifier.weight(1f).fillMaxWidth()", manager)
        self.assertIn(".height(dialogHeight)", manager)
        self.assertIn("preferredWidth = (v6Metrics.unitDp * 31f).dp", manager)
        self.assertIn("homeSectionManagerTvPanelWidthDp(", manager)
        self.assertIn("sharedTvWidth = managementDialogSharedTvWidthDp(", manager)
        self.assertIn("contentAlignment = if (tvFamily) Alignment.Center else AbsoluteAlignment.CenterRight", manager)
        self.assertIn("safeDrawingPadding()", manager)
        self.assertIn("ManagementDialogHeader(", manager)
        self.assertIn("ManagementHintBar(", manager)

    def test_header_specific_outlined_icons_are_clean_and_originals_untouched(self) -> None:
        names = ["search", "favorites", "downloads", "notes", "settings", "profiles", "arrange", "repeat"]
        for name in names:
            header_vector = self.read(RES / f"v6_header_ic_{name}.xml")
            paths = re.findall(r"<path\b[^>]*/>", header_vector)
            self.assertGreaterEqual(len(paths), 1, name)
            self.assertNotIn("fillAlpha", header_vector, name)
            self.assertIn('android:viewportWidth="256"', header_vector)
            self.assertIn('android:fillColor="#FFFFFFFF"', header_vector)
            self.assertGreaterEqual(len(paths), 1)
            # Shared resources stay intact for unrelated surfaces.
            original = self.read(RES / f"v6_ic_{name}.xml")
            self.assertIn("<vector", original)
        for name in ["favorites", "downloads", "notes", "settings", "profiles", "arrange", "repeat"]:
            self.assertIn('android:fillAlpha="0.2"', self.read(RES / f"v6_ic_{name}.xml"))
        shell = self.read(MAIN_SHELL)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        for name in names:
            self.assertIn(f"R.drawable.v6_header_ic_{name}", header)
        self.assertIn("headerUtility: Boolean = false", shell)
        self.assertIn("headerUtility = true", header)
        self.assertIn("headerUtility -> Color.White.copy(alpha = .035f)", shell)
        self.assertIn("headerUtility && selected -> v6.action.copy(alpha = .38f)", shell)
        # r04j local catalog controls also use the matching clean outlined header glyphs.
        self.assertIn("R.drawable.v6_header_ic_repeat", shell)
        self.assertIn("R.drawable.v6_header_ic_search", shell)
        self.assertIn("R.drawable.v6_header_ic_close", shell)

    def test_regression_tests_cover_all_five_corrections(self) -> None:
        policy = self.read(R04H_TEST)
        for needle in (
            "notificationBadgeUsesApprovedPaletteAndReservedSeparatorWithoutClippingDigits",
            "homeFeedMinimalRevealLeavesVisibleHeroActionStationaryButStillRevealsOffscreenTargets",
            "fullWidthHomeRowsTransferGutterIntoRowPaddingAndRespectSafeRevealMargin",
            "compactTvHomeSectionManagerReducesWidthAndKeepsBalancedHeaderClearMargins",
            "eightHeaderSpecificOutlinedDrawablesExist",
        ):
            self.assertIn(needle, policy)
        focus = self.read(FOCUS_TEST)
        self.assertIn("repeated hero action focus within the upper region does not re-fire top restoration", focus)
        self.assertIn("header child focus stays in upper region and leaving header to lower content re-arms entry", focus)


if __name__ == "__main__":
    unittest.main()
