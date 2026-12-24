package sa.hulksa.player.ui.theme

import androidx.compose.ui.graphics.Color
import sa.hulksa.player.ui.components.V6_CARD_ARTWORK_ASPECT_RATIO
import sa.hulksa.player.ui.components.V6_CARD_METADATA_MIN_EM
import sa.hulksa.player.ui.components.V6_CARD_TITLE_LINE_HEIGHT_RATIO
import sa.hulksa.player.ui.components.V6_CARD_TITLE_MIN_BLOCK_EM
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V6HorizonGoldTest {
    @Test
    fun legacyV5DefaultsRemainUnchanged() {
        val legacy = HulkColors()
        assertEquals(Color(0xFFE6C352), legacy.gold)
        assertEquals(Color(0xFFFFF0A8), legacy.goldBright)
        assertEquals(Color(0xFF111108), legacy.surface)
        assertEquals(Color(0xFF1B1A0E), legacy.surfaceRaised)
    }

    @Test
    fun v6TokensMatchFrozenDesignContract() {
        val v6 = HulkV6Colors()
        assertEquals(Color(0xFF0E0E0E), v6.canvas)
        assertEquals(Color(0xFF0B0B0B), v6.underlay)
        assertEquals(Color(0xFF1D1D1C), v6.sheet)
        assertEquals(Color(0xFF222220), v6.raised)
        assertEquals(Color(0xFF1B1B1A), v6.end)
        assertEquals(Color(0xFFE6C352), v6.action)
        assertEquals(Color(0xFF161307), v6.onAction)
        assertEquals(Color(0xFFFFF0A8), v6.remote)
        assertEquals(Color(0xBA130F09), v6.innerKeyline)
        assertEquals(Color(0xFFFAF5E7), v6.text)
        assertEquals(Color(0xFFDFDACE), v6.label)
        assertEquals(Color(0xFFC0BAAE), v6.secondary)
        assertEquals(Color(0xFFA09D92), v6.hint)
        assertEquals(Color(0xFFFF837E), v6.negative)
        assertEquals(Color(0x17FFFFFF), v6.rule)
        assertEquals(Color(0x0DFFFFFF), v6.focusFill)
        assertEquals(Color(0x2BE6C352), v6.selectedFocusFill)
        assertEquals(Color(0xFF050505), v6.video)
        assertEquals(Color(0xFF242423), v6.toast)
    }

    @Test
    fun mixedArabicProviderNamesAndQualityTwinsKeepIsolatedRuns() {
        val raw = "فيلم 4K HD"
        val isolated = v6BidiIsolate(raw)
        // R04: a contiguous Latin/provider phrase stays one isolated LTR run so RTL paragraphs
        // never reverse its internal word order.
        assertEquals(1, isolated.count { it == '\u2066' })
        assertEquals(1, isolated.count { it == '\u2069' })
        assertTrue(isolated.contains("\u20664K HD\u2069"))
        assertTrue(isolated.contains("فيلم"))
        assertEquals(raw, isolated.replace("\u2066", "").replace("\u2069", ""))
    }

    @Test
    fun latinOnlyAndNumericRunsAreIsolatedWithoutReversingSource() {
        val raw = "S02 E10 2026"
        val isolated = v6BidiIsolate(raw)
        assertTrue(isolated.startsWith("\u2066"))
        assertTrue(isolated.endsWith("\u2069"))
        assertEquals(raw, isolated.replace("\u2066", "").replace("\u2069", ""))
    }

    @Test
    fun displayFaceOnlyForShortPureArabicTitles() {
        assertTrue(v6UseDisplayFaceForTitle("حرب النجوم"))
        assertFalse(v6UseDisplayFaceForTitle("فيلم 4K"))
        assertFalse(v6UseDisplayFaceForTitle("Movie"))
        assertFalse(v6UseDisplayFaceForTitle("عنوان عربي طويل جدا يتجاوز حد العرض المخصص للخط"))
    }

    @Test
    fun r02C05PosterArtworkSlotIs69By100() {
        assertEquals(0.69f, V6_CARD_ARTWORK_ASPECT_RATIO, 0.0001f)
        assertEquals(1.62f, V6_CARD_TITLE_LINE_HEIGHT_RATIO, 0.0001f)
        assertEquals(3.24f, V6_CARD_TITLE_MIN_BLOCK_EM, 0.0001f)
        assertEquals(1.59f, V6_CARD_METADATA_MIN_EM, 0.0001f)
    }

}
