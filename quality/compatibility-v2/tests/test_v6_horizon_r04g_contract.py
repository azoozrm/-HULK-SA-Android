from __future__ import annotations

import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
SRC = REPO_ROOT / "app/src/main/java/sa/hulksa/player"
MAIN_SHELL = SRC / "ui/screens/MainShellScreen.kt"
COMPONENTS = SRC / "ui/components/HulkComponents.kt"
THEME = SRC / "ui/theme/HulkTheme.kt"
HOME_REMOVAL = SRC / "ui/screens/HomeHistoryRemoval.kt"
NOTIFICATIONS = SRC / "ui/screens/LocalNotificationScreens.kt"
CONTRACT = REPO_ROOT / "docs/design/shared-ui/HULK-SHARED-UI-DESIGN-CONTRACT.md"
ROUND04_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/AstraV6Round04ContractTest.kt"
R04G_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HorizonGoldR04gPolicyTest.kt"
FOCUS_TEST = REPO_ROOT / "app/src/test/java/sa/hulksa/player/ui/screens/HomeFocusRestoreOwnerTest.kt"


class V6HorizonR04gContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    @staticmethod
    def section(source: str, start: str, end: str) -> str:
        begin = source.index(start)
        return source[begin : source.index(end, begin)]

    def test_contract_records_all_eight_r04g_owner_decisions_and_supersession(self) -> None:
        contract = " ".join(self.read(CONTRACT).split())
        for needle in (
            "r04g owner physical-review corrections (recorded 2026-12-25",
            "TV hero scroll-back clipping",
            "scrollToItem(0, 0)",
            "Hero pagination indicator",
            "Numeric notification badge",
            "Home actions in the shell header",
            "Continue Watching original cards",
            "Home row navigation arrows",
            "Continue Watching tune icon",
            "Display-only title cleaning expansion",
            "AR-KH", "IN-PI", "AR-TR-S", "AR-DUB", "AR-EG", "SH", "4K-AR", "8K", "HD", "4K",
            "permanent original-card exception now includes four content card families",
            "supersedes the r04f sentence stating that the new V6 Continue Watching card design remains",
            "rounds/r04g/",
            "Owner acceptance remains PENDING",
        ):
            self.assertIn(needle, contract)

    def test_hero_scroll_back_restore_uses_actual_lazy_list_state_and_ownership(self) -> None:
        shell = self.read(MAIN_SHELL)
        helper = self.read(HOME_REMOVAL)
        self.assertIn("internal fun homeFeedNeedsTopReset(", helper)
        self.assertIn("internal suspend fun restoreHomeFeedTopOnUpperFocus(", helper)
        self.assertIn("listState.scrollToItem(0, 0)", helper)
        self.assertIn("layoutInfo.totalItemsCount <= 0", helper)
        self.assertIn("firstVisibleItemIndex == 0", helper)
        self.assertIn("firstVisibleItemScrollOffset == 0", helper)
        self.assertIn("onContentRegionFocused", helper)
        self.assertIn("HomeFocusRegion", helper)
        self.assertIn("onContentRegionFocused?.invoke(region.isUpper)", helper)
        self.assertIn("LaunchedEffect(homeFeedUpperFocusRevision, homeFeedUpperFocusOwned)", shell)
        self.assertIn("restoreHomeFeedTopOnUpperFocus(", shell)
        self.assertIn("markHomeFeedUpperFocused()", shell)
        self.assertIn("onContentRegionFocused = { isUpperContent ->", shell)

    def test_hero_pagination_is_refined_inset_animated_and_bounded(self) -> None:
        shell = self.read(MAIN_SHELL)
        pagination = self.section(
            shell,
            "/** Measured geometry and safe insets for the Hero pagination indicator. */",
            "@Composable\nprivate fun CinemaHero(",
        )
        self.assertIn("internal fun heroPaginationMetrics(", pagination)
        self.assertIn("internal fun HomeHeroPaginationIndicator(", pagination)
        self.assertIn('testTag("home-hero-pagination")', pagination)
        self.assertIn("cornerClearance", pagination)
        self.assertIn("start = metrics.startInsetDp.dp", pagination)
        self.assertIn("end = metrics.endInsetDp.dp", pagination)
        self.assertIn("bottom = metrics.bottomInsetDp.dp", pagination)
        self.assertIn("animateDpAsState(", pagination)
        self.assertIn("animateColorAsState(", pagination)
        self.assertIn("animateFloatAsState(", pagination)
        self.assertIn("tween<", pagination)
        self.assertNotIn("Color(0x90FFF8DD)", pagination)
        self.assertNotIn(".border(", pagination)
        self.assertIn("Alignment.BottomCenter", pagination)
        self.assertIn("AbsoluteAlignment.BottomLeft", pagination)
        self.assertIn("heroCount.coerceIn(1, 10)", pagination)
        # Calling code keeps the measured hero radius and no old inline dot row.
        hero = self.section(shell, "private fun CinemaHero(", "private const val HERO_WIDE_COPY_WIDTH_FRACTION")
        self.assertIn("heroCornerRadiusDp", hero)
        self.assertIn("HomeHeroPaginationIndicator(", hero)
        self.assertNotIn("v6Metrics.unitDp * 2.15f", hero)

    def test_numeric_notification_badge_uses_actual_count_outside_round_clip(self) -> None:
        shell = self.read(MAIN_SHELL)
        notif = self.read(NOTIFICATIONS)
        self.assertIn("internal fun v6HeaderBadgeMetrics(", notif)
        self.assertIn("notificationBadgeMetrics(unreadCount) ?: return null", notif)
        self.assertIn("if (unreadCount > 999) \"999+\"", notif)
        self.assertIn("maxContainerDp", notif)
        glyph = self.section(
            shell,
            "@Composable\nprivate fun V6UnreadBadge(",
            "@Composable\nprivate fun V6ShellGlyphButton(",
        )
        self.assertIn("v6HeaderBadgeMetrics(", glyph)
        self.assertIn("text = badge.label", glyph)
        self.assertIn("maxLines = 1", glyph)
        self.assertIn("softWrap = false", glyph)
        button = self.section(
            shell,
            "@Composable\nprivate fun V6ShellGlyphButton(",
            "@Composable\nprivate fun V6HeaderMenuRow(",
        )
        # The surface clips only itself; the badge is an unclipped sibling in the outer target.
        self.assertRegex(button, r"\.size\(visualSizeDp\)\s+\.clip\(CircleShape\)")
        self.assertIn("V6UnreadBadge(", button)
        self.assertIn(".align(AbsoluteAlignment.TopRight)", button)
        self.assertIn('testTag("v6-unread-badge")', button)
        self.assertIn('stateDescription = "$unreadCount غير مقروء"', button)
        self.assertNotIn("val dot = (v6Metrics.unitDp * 0.62f)", button)
        self.assertNotIn("Color(0xFFFF676E))\n                        .border(2.dp", button)

    def test_home_actions_move_into_header_with_single_refresh_and_focus_handoff(self) -> None:
        shell = self.read(MAIN_SHELL)
        self.assertNotIn('item(key = "home-toolbar")', shell)
        self.assertNotIn('text = "تخصيص الرئيسية"', shell)
        self.assertNotIn('FocusButton("تحديث المحتويات"', shell)
        header = shell[shell.index("internal fun HorizonV6ShellHeader("):]
        self.assertIn("isHome = selected == MainDestination.HOME", header)
        self.assertIn("v6ShellUtilityOrder(", header)
        self.assertIn("onManageHomeSections: (() -> Unit)? = null", header)
        self.assertIn("homeManageSectionsRequester: FocusRequester? = null", header)
        self.assertIn("R.drawable.v6_header_ic_arrange", header)
        self.assertIn('label = "تخصيص الرئيسية"', header)
        self.assertIn("R.drawable.v6_header_ic_repeat", header)
        self.assertIn('label = "تحديث المحتويات"', header)
        self.assertIn("action = onManageHomeSections", header)
        self.assertIn("action = onRefresh", header)
        # One and only one Home refresh command in the header; no unconditional duplicate.
        self.assertEqual(1, header.count('label = "تحديث المحتويات"'))
        self.assertNotIn("OverflowHeaderItem(\n                                        label = \"تحديث المحتويات\"", header)
        self.assertIn("requestOpenHomeSectionManager", shell)
        self.assertIn("homeSectionManagerRequester", shell)
        self.assertIn("homeSectionManagerRequestId", shell)
        self.assertIn("homeSectionManagerRequesterOverride", shell)
        self.assertIn("LaunchedEffect(homeSectionManagerRequestId)", shell)
        self.assertIn("homeSectionManagerRequester.requestFocus()", shell)
        self.assertIn("homeManageSectionsRequester = homeSectionManagerRequester", shell)

    def test_original_continue_watching_boxed_history_card_restored_without_remove_target(self) -> None:
        components = self.read(COMPONENTS)
        card = self.section(
            components,
            "fun BoxedHistoryCard(",
            "/**\n * Home live channel card:",
        )
        for needle in (
            "combinedClickable(",
            "onRemoveRequested: ((HistoryEntry, Boolean) -> Unit)? = null",
            "val displayTitle = v6DisplayTitle(title)",
            "text = v6BidiIsolate(displayTitle)",
            "Modifier.aspectRatio(1f)",
            ".padding(horizontal = 8.dp, vertical = 7.dp)",
            "RecentTimeRow(",
            "PhysicalLeftProgressFill(",
            "contentDescription = displayTitle",
        ):
            self.assertIn(needle, card)
        for absent in ("إزالة من المتابعة", "v6_ic_x", "removeFocused", "showRemoveFocused"):
            self.assertNotIn(absent, card)
        shell = self.read(MAIN_SHELL)
        cw = self.section(
            shell,
            "private fun HomeContinueWatchingSection(",
            "private const val HOME_FAVORITE_LIVE_LIMIT",
        )
        self.assertIn("homeBoxedCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)", cw)
        self.assertIn("BoxedHistoryCard(", cw)
        self.assertIn("start = homeRowContentPaddingDp(horizontalGutterDp.value).dp", cw)
        self.assertIn("top = 7.dp", cw)
        self.assertIn("bottom = 7.dp", cw)
        self.assertIn("Arrangement.spacedBy(if (isTv) 14.dp else 10.dp)", cw)
        self.assertNotIn("V6ContinueWatchingCard", cw)
        self.assertNotIn("showManage", cw)
        self.assertNotIn("v6_ic_arrange", cw)
        self.assertNotIn("onManageHomeSections", cw)

    def test_home_row_arrows_and_continue_watching_tune_are_removed(self) -> None:
        shell = self.read(MAIN_SHELL)
        heading = self.section(shell, "private fun HomeRailHeader(", "@Composable\nprivate fun HomeSectionHeadingText(")
        self.assertNotIn("showArrows", heading)
        self.assertNotIn("showManage", heading)
        self.assertNotIn("v6_ic_left", heading)
        self.assertNotIn("v6_ic_right", heading)
        self.assertNotIn("v6_ic_arrange", heading)
        self.assertNotIn('contentDescription = "السابق"', heading)
        self.assertNotIn('contentDescription = "التالي"', heading)
        self.assertIn("showClock: Boolean = false", heading)
        self.assertIn("R.drawable.v6_ic_clock", heading)
        self.assertNotIn("showArrows", shell)
        self.assertNotIn("showManage", shell)

    def test_expanded_provider_allowlist_is_explicit_and_display_only(self) -> None:
        theme = self.read(THEME)
        formatter = self.section(
            theme,
            "private const val V6_LEADING_PROVIDER_TAG_PATTERN",
            "fun v6UseDisplayFaceForTitle",
        )
        for tag in (
            "AR-KH", "IN-PI", "AR-TR-S", "AR-DUB", "AR-EG", "SH",
            "4K-AR", "AR", "8K", "HD", "4K",
            "4K-EN", "4K-FR", "4K-TR", "4K-ES", "8K-AR", "8K-EN",
            "EN", "FR", "TR", "FHD", "UHD",
        ):
            self.assertIn(tag, formatter)
        self.assertIn("V6_DISPLAY_NOISE_CLASS", formatter)
        self.assertIn("RegexOption.IGNORE_CASE", formatter)
        self.assertIn("while (guard++ < 8)", formatter)
        self.assertIn("v6CleanProviderDisplayName", formatter)
        self.assertIn("v6NeedsDisplayClean(raw)", formatter)
        self.assertIn("v6StripLeadingMetadata", formatter)
        self.assertIn("v6StripTrailingMetadata", formatter)
        self.assertIn("if (cleaned.text.isBlank())", formatter)
        self.assertIn("V6DisplayText(text = raw, primaryText = raw)", formatter)
        self.assertNotIn("[A-Z]+", formatter)
        self.assertNotIn("lowercase", formatter)
        self.assertIn('val displayTitle = v6DisplayTitle(historyPrimaryTitle(entry))', self.read(COMPONENTS))
        self.assertIn('val displayTitle = v6DisplayTitle(title)', self.read(COMPONENTS))

    def test_kotlin_policy_and_behavioral_tests_cover_r04g_matrix(self) -> None:
        policy = self.read(R04G_TEST)
        for needle in (
            "providerPrefixMatrixCoversRequiredAndPreviouslySupportedTags",
            '"AR-KH: آخر ضوء"',
            '"IN-PI: المدار"',
            '"AR-TR-S: خط فاصل"',
            '"AR-DUB: مسلسل: الجزء الثاني"',
            '"AR-EG: بيت بابا"',
            '"SH: سيدو"',
            '"4K-AR: الفيلم"',
            '"Mission: Impossible"',
            '"IT: Chapter Two"',
            '"UP: The Story"',
            '"Flat: 4K"',
            '"Dune: Part Two"',
            "heroPaginationClearsRoundedCornerRegionAndKeepsPhoneFooterGap",
            "headerBadgeShowsActualCountsAndAdaptsInsideOuterButtonBox",
            "headerBadgeGrowsWithFontScaleAndTvUnitWithoutLeavingTheOuterButton",
            "homeFeedTopResetPolicyRequiresAnActualPositionAndSafeEmptyGuard",
        ):
            self.assertIn(needle, policy)
        focus_test = self.read(FOCUS_TEST)
        self.assertIn("content region callback distinguishes hero actions from lower home content", focus_test)
        round04 = self.read(ROUND04_TEST)
        for needle in ('"AR-KH: آخر ضوء"', '"IN-PI: المدار"', '"AR-TR-S: خط فاصل"',
                       '"AR-DUB: مسلسل: الجزء الثاني"', '"AR-EG: بيت بابا"', '"SH: سيدو"',
                       '"IT: Chapter Two"', '"UP: The Story"', '"Dune: Part Two"'):
            self.assertIn(needle, round04)


if __name__ == "__main__":
    unittest.main()
