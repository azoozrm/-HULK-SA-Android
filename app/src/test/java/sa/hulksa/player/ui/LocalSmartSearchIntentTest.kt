package sa.hulksa.player.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.model.ContentType

class LocalSmartSearchIntentTest {
    @Test
    fun `arabic movie request keeps the movie shelf and the action genre`() {
        val intent = requireNotNull(parseLocalSearchIntent("ابي فلم اكشن مصري"))
        assertEquals(setOf(ContentType.MOVIE), intent.types)
        assertTrue(intent.keywords.any { it == "اكشن" })
        assertTrue(intent.keywords.any { it.startsWith("action") })
    }

    @Test
    fun `type word alone still narrows the shelf`() {
        val intent = requireNotNull(parseLocalSearchIntent("قنوات"))
        assertEquals(setOf(ContentType.LIVE), intent.types)
        assertTrue(intent.keywords.isEmpty())
    }

    @Test
    fun `genre word without a type word still activates the local intent`() {
        val intent = requireNotNull(parseLocalSearchIntent("كوميدي"))
        assertTrue(intent.types.isEmpty())
        assertTrue(intent.keywords.any { it == "comedy" || it == "كوميديا" })
    }

    @Test
    fun `plain title queries keep the accepted search untouched`() {
        assertNull(parseLocalSearchIntent("Squid Game"))
        assertNull(parseLocalSearchIntent("ملاكمة"))
        assertNull(parseLocalSearchIntent(""))
    }

    @Test
    fun `request filler words are not searched as titles`() {
        val intent = requireNotNull(parseLocalSearchIntent("ابغى اشوف مسلسلات تركية"))
        assertEquals(setOf(ContentType.SERIES), intent.types)
        assertTrue(intent.keywords.none { it == "ابغى" || it == "اشوف" })
        assertTrue(intent.keywords.any { it == "turkish" || it == "تركي" })
    }
}
