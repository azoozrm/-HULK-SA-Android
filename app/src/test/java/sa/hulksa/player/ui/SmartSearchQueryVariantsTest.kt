package sa.hulksa.player.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartSearchQueryVariantsTest {
    @Test
    fun `arabic request expands to the genre synonyms behind the original query`() {
        val variants = smartSearchQueryVariants("ابي فلم اكشن مصري")
        assertEquals("ابي فلم اكشن مصري", variants.first())
        assertTrue(variants.contains("اكشن"))
        assertTrue(variants.contains("action"))
        assertTrue(variants.size <= 4)
    }

    @Test
    fun `plain title query is not expanded`() {
        assertEquals(listOf("squid game"), smartSearchQueryVariants("Squid Game"))
    }

    @Test
    fun `bare shelf request stays a single variant`() {
        assertEquals(listOf("قنوات"), smartSearchQueryVariants("قنوات"))
    }

    @Test
    fun `short or blank queries produce no variants`() {
        assertTrue(smartSearchQueryVariants("").isEmpty())
        assertTrue(smartSearchQueryVariants("a").isEmpty())
    }
}
