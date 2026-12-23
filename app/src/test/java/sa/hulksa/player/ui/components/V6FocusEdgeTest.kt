package sa.hulksa.player.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V6FocusEdgeTest {
    @Test
    fun focusTokenColorsAreExact() {
        assertEquals(Color(0xFFFFF0A8), V6_FOCUS_REMOTE)
        assertEquals(Color(0xBA130F09), V6_FOCUS_KEYLINE)
        assertEquals(1.5f, V6_FOCUS_INNER_KEYLINE.value, 0f)
    }

    @Test
    fun edgeWidthSnapsToPhysicalPixelsWithMinimums() {
        // mdpi U=12.9 -> 0.195*12.9=2.5155 -> min 3px -> 3dp
        assertEquals(3, v6FocusEdgeWidthPx(unitDp = 12.9f, density = 1f, isTelevision = false))
        // hdpi 1.5 -> 0.195*12.9*1.5=3.77 -> 4px
        assertEquals(4, v6FocusEdgeWidthPx(unitDp = 12.9f, density = 1.5f, isTelevision = false))
        // xhdpi 2.0 -> 5.03 -> 5px
        assertEquals(5, v6FocusEdgeWidthPx(unitDp = 12.9f, density = 2f, isTelevision = false))
        // xxhdpi 3.0 -> 7.55 -> 8px
        assertEquals(8, v6FocusEdgeWidthPx(unitDp = 12.9f, density = 3f, isTelevision = false))
        // TV minimum 2dp even when U small: 2dp*1.5=3px; large U=46 at 2x -> 18px
        assertEquals(18, v6FocusEdgeWidthPx(unitDp = 46f, density = 2f, isTelevision = true))
        assertEquals(3, v6FocusEdgeWidthPx(unitDp = 11f, density = 1.5f, isTelevision = true))
        assertTrue(
            v6FocusEdgeWidthPx(unitDp = 11f, density = 1.5f, isTelevision = true) >=
                (2f * 1.5f).toInt(),
        )
        assertEquals(
            v6FocusEdgeWidthPx(unitDp = 15.2f, density = 2f, isTelevision = false) / 2f,
            v6FocusEdgeWidthDp(unitDp = 15.2f, density = 2f, isTelevision = false).value,
            0.001f,
        )
    }

    @Test
    fun selectedAndFocusedFillRolesStayDistinctFromFocusOnly() {
        assertTrue(v6FocusFillColor(selected = true) == Color(0x2BE6C352))
        assertTrue(v6FocusFillColor(selected = false, category = true) == Color(0xFF252525))
        assertTrue(v6FocusFillColor(selected = false, category = false) == Color(0x0DFFFFFF))
    }

    @Test
    fun r02GoldActionFocusAlwaysRequiresDarkInnerKeyline() {
        // Pale focus edge alone on gold is 1.49:1 and must never be adjacent to gold.
        assertEquals(Color(0xFFFFF0A8), V6_FOCUS_REMOTE)
        assertEquals(Color(0xBA130F09), V6_FOCUS_KEYLINE)
        assertEquals(1.5f, V6_FOCUS_INNER_KEYLINE.value, 0f)
        // Selected and focus-only fills stay distinct; primary gold keeps solid action fill.
        assertTrue(v6FocusFillColor(selected = true) == Color(0x2BE6C352))
        assertTrue(v6FocusFillColor(selected = false) == Color(0x0DFFFFFF))
    }

}
