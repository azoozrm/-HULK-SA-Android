from __future__ import annotations

import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[3]
HULK_APP = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/HulkApp.kt"
BOTTOM_NAV = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/StableMobileBottomNavigation.kt"
MAIN_SHELL = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/screens/MainShellScreen.kt"
SMART_SEARCH = REPO_ROOT / "app/src/main/java/sa/hulksa/player/ui/ProfileSmartSearchLayer.kt"

OUTER_OWNER_GUARD = re.compile(
    r"state\.screen == HulkScreen\.MAIN\s*&&\s*!isTv\s*&&\s*"
    r"adaptiveUi\.navigationType != HulkNavigationType\.RAIL",
)
RESERVED_CLEARANCE = re.compile(
    r"\.height\(\s*stableMobileNavigationReservedHeight\(\s*"
    r"windowWidthDp = adaptiveUi\.screenWidthDp,\s*"
    r"downloadsEnabled = [\w.]+,?\s*\),\s*\)",
)


class SingleMobileNavigationOwnerContractTest(unittest.TestCase):
    @staticmethod
    def read(path: Path) -> str:
        return path.read_text(encoding="utf-8")

    def test_outer_stable_mobile_bar_is_the_only_composed_mobile_owner(self) -> None:
        app = self.read(HULK_APP)

        self.assertEqual(1, app.count("StableMobileBottomNavigation("))
        self.assertRegex(app, OUTER_OWNER_GUARD)

    def test_main_shell_composes_no_competing_mobile_navigation_owner(self) -> None:
        shell = self.read(MAIN_SHELL)

        self.assertNotIn("MobileNavigation(", shell)
        self.assertNotIn("private fun MobileNavigation(", shell)
        self.assertNotIn("mobileNavigationPosition", shell)
        self.assertIn("CinematicNavigationRail(", shell)
        self.assertIn("onSelect = selectTvDestination", shell)

    def test_search_composes_no_competing_smart_search_navigation_owner(self) -> None:
        search = self.read(SMART_SEARCH)

        self.assertNotIn("SmartSearchBottomNavigation", search)
        # Astra V6: global Search uses the shared persistent shell header on every family;
        # the legacy TV rail function may remain defined for unported callers but is not composed.
        self.assertIn("HorizonV6ShellHeader(", search)
        self.assertNotIn("SmartSearchRail(\n                    isTv", search)

    def test_bottom_clearance_is_reserved_without_a_second_navigation_control(self) -> None:
        nav = self.read(BOTTOM_NAV)
        shell = self.read(MAIN_SHELL)
        search = self.read(SMART_SEARCH)

        self.assertIn(
            "internal fun stableMobileNavigationReservedHeight(\n" \
            "    windowWidthDp: Int,\n" \
            "    downloadsEnabled: Boolean,\n" \
            "): Dp {",
            nav,
        )
        self.assertIn("internal fun stableMobileNavigationItemHeightDp(", nav)
        self.assertIn("internal fun stableMobileNavigationReservedHeightDp(", nav)
        self.assertIn("rememberStableMobileNavigationItemHeight(slotWidthDp)", nav)
        self.assertIn("measureStableMobileNavigationItemHeightDp(", nav)
        self.assertIn("MOBILE_BOTTOM_NAVIGATION_VERTICAL_PADDING * 2", nav)
        self.assertIn(".height(itemHeightDp)", nav)
        self.assertIn("vertical = MOBILE_BOTTOM_NAVIGATION_VERTICAL_PADDING", nav)
        self.assertIn("stableMobileEntries.take(MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS)", nav)
        self.assertRegex(shell, RESERVED_CLEARANCE)
        self.assertRegex(search, RESERVED_CLEARANCE)
        # Exactly one reserved clearance per path; other semantic uses (for example lifting a
        # transient in-app notice above the bar in the app host) are not a second navigation owner.
        self.assertEqual(1, shell.count("stableMobileNavigationReservedHeight("))
        self.assertEqual(1, search.count("stableMobileNavigationReservedHeight("))

    def test_ime_visibility_contract_remains_intentional_on_both_paths(self) -> None:
        nav = self.read(BOTTOM_NAV)
        search = self.read(SMART_SEARCH)

        self.assertIn("if (WindowInsets.isImeVisible) return", nav)
        self.assertIn("val imeVisible = !isTv && WindowInsets.isImeVisible", search)
        self.assertIn(".imePadding()", search)
        self.assertRegex(search, r"if \(!imeVisible\) \{\s*Spacer\(")

    def test_tv_and_expanded_rail_ownership_is_untouched(self) -> None:
        shell = self.read(MAIN_SHELL)
        search = self.read(SMART_SEARCH)

        # Horizon Gold V6 keeps the same TV/expanded ownership through the persistent header.
        header = shell.index("HorizonV6ShellHeader(")
        shell_spacer = shell.index("stableMobileNavigationReservedHeight(")
        self.assertLess(header, shell_spacer)
        self.assertIn("if (useNavigationRail) {", shell)
        self.assertIn("initialAllFocusRequester = tvCatalogAllFocusRequesters[state.destination]", shell)
        self.assertIn(".focusRequester(currentTvContentFocusRequester)", shell)

        search_header = search.index("HorizonV6ShellHeader(")
        search_spacer = search.index("stableMobileNavigationReservedHeight(")
        self.assertLess(search_header, search_spacer)
        self.assertNotIn("if (useRail) {", search)


if __name__ == "__main__":
    unittest.main()
