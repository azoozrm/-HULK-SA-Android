package sa.hulksa.player.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

class LiveSports4kCategoryTest {
    private fun live(id: Int, name: String) = ContentItem(
        id = id,
        name = name,
        categoryId = "spo",
        type = ContentType.LIVE,
        posterUrl = null,
        rating = null,
        year = null,
        containerExtension = null,
    )

    private fun catalog(vararg items: ContentItem) = Catalog(
        items = items.toList(),
        categories = emptyList(),
    )

    @Test
    fun onlyMeasuredChannelsJoinTheCategory() {
        val verified = "NM: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)"
        val catalog = catalog(
            live(1, verified),
            // Same «4K 3840p» wording, measured at 544p: must stay out.
            live(2, "SA: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)"),
            live(3, "AR: MBC 2"),
        )
        val resolved = resolveLiveSports4kCategory(catalog, listOf(verified))
        assertEquals(listOf(1), resolved?.channelIds)
        assertEquals(VIRTUAL_SPORTS_4K_CATEGORY_NAME, resolved?.category?.name)
    }

    @Test
    fun folderPrefixDoesNotChangeTheMeasuredIdentity() {
        val catalog = catalog(live(7, "8K: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)"))
        val resolved = resolveLiveSports4kCategory(
            catalog,
            listOf("beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)"),
        )
        assertEquals(listOf(7), resolved?.channelIds)
    }

    @Test
    fun missingVerifiedChannelHidesTheCategoryInsteadOfInventingMembers() {
        val catalog = catalog(live(1, "AR: MBC 2"), live(2, "8K: THMANYAH 1 HD"))
        assertNull(resolveLiveSports4kCategory(catalog, listOf("NM: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)")))
    }
}
