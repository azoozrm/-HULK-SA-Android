package sa.hulksa.player.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StableMobileBottomNavigationTest {
    @Test
    fun everyNormalCompactPhoneWidthKeepsOneRowWithAllFourVisibleDestinations() {
        listOf(320, 360, 393).forEach { width ->
            assertEquals(1, stableMobileNavigationRows(width, downloadsEnabled = true))
            assertEquals(1, stableMobileNavigationRows(width, downloadsEnabled = false))
        }
    }

    @Test
    fun genuinelyConstrainedWidthFallsBackToTwoRowsInsteadOfLosingControls() {
        // Four visible destinations need 4 * 48dp plus the 8dp horizontal bar padding.
        assertEquals(1, stableMobileNavigationRows(280, downloadsEnabled = true))
        assertEquals(1, stableMobileNavigationRows(200, downloadsEnabled = false))
        assertEquals(2, stableMobileNavigationRows(199, downloadsEnabled = true))
        assertEquals(2, stableMobileNavigationRows(198, downloadsEnabled = false))
        assertEquals(2, stableMobileNavigationRows(180, downloadsEnabled = false))
    }

    @Test
    fun reservedHeightUsesTheMeasuredItemHeightAndKeepsTheMinimumBaseline() {
        val minimum = stableMobileNavigationItemHeightDp(
            iconSizeDp = 24.dp,
            labelHeightDp = 14.25.dp,
        )
        assertEquals(56f, minimum.value, 0.001f)
        assertEquals(68f, stableMobileNavigationReservedHeightDp(minimum, rows = 1).value, 0.001f)
        assertEquals(124f, stableMobileNavigationReservedHeightDp(minimum, rows = 2).value, 0.001f)

        val wrappedAt150 = stableMobileNavigationItemHeightDp(
            iconSizeDp = 24.dp,
            labelHeightDp = 42.75.dp,
        )
        assertEquals(73.75f, wrappedAt150.value, 0.001f)
        assertTrue(wrappedAt150 > minimum)
        assertEquals(
            85.75f,
            stableMobileNavigationReservedHeightDp(wrappedAt150, rows = 1).value,
            0.001f,
        )
        assertEquals(
            159.5f,
            stableMobileNavigationReservedHeightDp(wrappedAt150, rows = 2).value,
            0.001f,
        )
    }

    @Test
    fun entryCountFollowsTheRealDownloadsAvailabilityGate() {
        assertEquals(6, stableMobileEntryCount(downloadsEnabled = true))
        assertEquals(5, stableMobileEntryCount(downloadsEnabled = false))
    }
}
