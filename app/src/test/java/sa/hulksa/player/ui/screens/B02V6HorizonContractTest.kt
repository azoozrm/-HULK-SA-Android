package sa.hulksa.player.ui.screens

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.MainDestination
import sa.hulksa.player.data.VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.ProfileKind
import sa.hulksa.player.model.UserProfile
import sa.hulksa.player.ui.theme.HulkV6Colors
import sa.hulksa.player.ui.theme.asLegacySurfacePalette

class B02V6HorizonContractTest {
    private fun item(id: Int, type: ContentType, categoryId: String, name: String) = ContentItem(
        id = id,
        name = name,
        categoryId = categoryId,
        type = type,
        posterUrl = null,
        rating = null,
        year = null,
        containerExtension = null,
    )

    @Test
    fun v6SurfacePaletteMapsLegacyPropertyNamesToApprovedTokens() {
        val v6 = HulkV6Colors()
        val mapped = v6.asLegacySurfacePalette()
        assertEquals(Color(0xFFE6C352), mapped.gold)
        assertEquals(Color(0xFFFFF0A8), mapped.goldBright)
        assertEquals(Color(0xFF0E0E0E), mapped.background)
        assertEquals(Color(0xFF1D1D1C), mapped.surface)
        assertEquals(Color(0xFF222220), mapped.surfaceRaised)
        assertEquals(Color(0xFFFAF5E7), mapped.text)
        assertEquals(Color(0xFFC0BAAE), mapped.textMuted)
        assertEquals(Color(0x17FFFFFF), mapped.line)
        assertEquals(Color(0xFFFF837E), mapped.danger)
        // Original legacy defaults remain untouched for unported callers.
        val legacy = sa.hulksa.player.ui.theme.HulkColors()
        assertEquals(Color(0xFF030402), legacy.background)
        assertEquals(Color(0xFFFFF9EB), legacy.text)
    }

    @Test
    fun liveCategoryCountsPreserveFullProviderNamesAndStableIds() {
        val categories = listOf(
            Category("hd", "قنوات عربية HD", ContentType.LIVE),
            Category("4k", "قنوات عربية 4K", ContentType.LIVE),
            Category("sport", "قنوات رياضية", ContentType.LIVE),
        )
        val catalog = Catalog(
            categories = categories,
            items = listOf(
                item(1, ContentType.LIVE, "hd", "قناة HD"),
                item(2, ContentType.LIVE, "4k", "قناة 4K"),
                item(3, ContentType.LIVE, "sport", "قناة رياضية"),
                item(4, ContentType.LIVE, "hd", "قناة اخرى HD"),
            ),
        )
        val counts = v6LiveCategoryCounts(
            catalog = catalog,
            favorites = CatalogFavoriteSnapshot(setOf("LIVE:1", "LIVE:3")),
            serverCategories = categories,
        )
        assertEquals(4, counts[null])
        assertEquals(2, counts[FAVORITES_CATEGORY_ID])
        assertEquals(2, counts["hd"])
        assertEquals(1, counts["4k"])
        assertEquals(1, counts["sport"])
        assertEquals(0, counts[LIVE_TV_PRO_MAIN_RECENT_CATEGORY])
        assertEquals(listOf("قنوات عربية HD", "قنوات عربية 4K", "قنوات رياضية"), categories.map { it.name })
    }

    @Test
    fun livePreviewIsolationPreservesCurrentAndSuppressesStaleIdentity() {
        val a = item(1, ContentType.LIVE, "l0", "A")
        val b = item(2, ContentType.LIVE, "l0", "B")
        val c = item(3, ContentType.LIVE, "l0", "C")
        val visible = listOf(a, b, c)
        assertEquals(b, resolveLivePreview(b, visible, "LIVE:1", 0))
        assertEquals(c, resolveLivePreview(null, visible, "LIVE:3", 2))
        assertEquals(a, resolveLivePreview(null, visible, "LIVE:99", 0))
        assertEquals(a, resolveLivePreview(null, visible, "", 99))
        assertNull(resolveLivePreview(null, emptyList(), "LIVE:1", 0))
    }

    @Test
    fun profileDeletionPolicyProtectsPrimaryAndLastProfile() {
        val primary = UserProfile(id = "p0", displayName = "Primary", avatarKey = "ember", createdAtEpochMs = 1L, isPrimary = true)
        val secondary = UserProfile(id = "p1", displayName = "Sara", avatarKey = "sage", createdAtEpochMs = 2L, isPrimary = false)
        assertFalse(canDeleteProfile(primary, 3))
        assertFalse(canDeleteProfile(secondary, 1))
        assertTrue(canDeleteProfile(secondary, 2))
        assertEquals(ProfileKind.STANDARD, secondary.kind)
    }

    @Test
    fun detailsReadingPaneUsesApprovedLandscapeFractions() {
        assertEquals(0.54f, V6_DETAILS_ARTWORK_FRACTION, 0.0001f)
        assertEquals(0.49f, V6_DETAILS_READING_FRACTION, 0.0001f)
    }

    @Test
    fun favoritesFilteringKeepsCanonicalIdentityAndRemovalFocusOrder() {
        val movie = item(1, ContentType.MOVIE, "m0", "Film")
        val series = item(2, ContentType.SERIES, "s0", "Show")
        val live = item(3, ContentType.LIVE, "l0", "Channel")
        val all = listOf(movie, series, live)
        assertEquals(listOf(movie), filterFavoritesByType(all, FavoritesTypeFilter.MOVIES))
        assertEquals(listOf(series), filterFavoritesByType(all, FavoritesTypeFilter.SERIES))
        assertEquals(listOf(live), filterFavoritesByType(all, FavoritesTypeFilter.CHANNELS))
        assertEquals(all, filterFavoritesByType(all, FavoritesTypeFilter.ALL))
        // Removing the only/last item yields no focus target; otherwise successor, then previous.
        assertNull(favoritesRemovalFocusIndex(0, 0))
        assertEquals(0, favoritesRemovalFocusIndex(0, 2))
        assertEquals(1, favoritesRemovalFocusIndex(2, 2))
    }

    @Test
    fun profilePickerPhoneColumnPolicyKeepsTwoColumnsOnlyWhenBothFit() {
        assertEquals(2, profilePickerPhoneColumnCount(usableWidthDp = 390f, gapDp = 8f))
        assertEquals(1, profilePickerPhoneColumnCount(usableWidthDp = 260f, gapDp = 8f))
    }
    @Test
    fun liveCategoryCountsStayCanonicalAcrossSelectionFavoritesHistoryAndProfiles() {
        val categories = listOf(
            Category("hd", "قنوات عربية HD", ContentType.LIVE),
            Category("4k", "قنوات عربية 4K", ContentType.LIVE),
            Category(VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID, "رياضية اجنبية", ContentType.LIVE),
        )
        val items = (1..12).map { id ->
            val category = when {
                id <= 4 -> "hd"
                id <= 6 -> "4k"
                else -> "other"
            }
            item(id, ContentType.LIVE, category, "قناة $id")
        }
        val canonical = Catalog(categories = categories, items = items)
        val snapshot = CatalogFavoriteSnapshot(setOf("LIVE:3", "LIVE:5", "LIVE:6"))
        // Repeated selection switching / temporary Recent decoration must not move canonical
        // membership: Recent=1 and the affected 4K category=2 in every selection state.
        val selections = listOf<String?>(
            null,
            "4k",
            "hd",
            FAVORITES_CATEGORY_ID,
            LIVE_TV_PRO_MAIN_RECENT_CATEGORY,
            null,
            LIVE_TV_PRO_MAIN_RECENT_CATEGORY,
        )
        selections.forEach { selected ->
            val decorated = liveTvProDecoratedCatalog(
                liveCatalog = canonical,
                selectedCategoryId = selected,
                recentChannelIds = listOf(5),
            )
            val counts = v6LiveCategoryCounts(
                catalog = canonical,
                favorites = snapshot,
                serverCategories = categories,
                recentChannelIds = listOf(5),
                virtualChannelIds = listOf(2, 7, 12),
            )
            assertEquals(12, counts[null])
            assertEquals(3, counts[FAVORITES_CATEGORY_ID])
            assertEquals(1, counts[LIVE_TV_PRO_MAIN_RECENT_CATEGORY])
            assertEquals(2, counts["4k"])
            assertEquals(4, counts["hd"])
            assertEquals(3, counts[VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID])
            // Repeated decoration at most changes presentation, never the canonical counts input.
            assertTrue(decorated.categories.any { it.id == LIVE_TV_PRO_MAIN_RECENT_CATEGORY })
        }
        // Favorites membership updates without altering materialized category/recent counts.
        val favorited = v6LiveCategoryCounts(
            catalog = canonical,
            favorites = CatalogFavoriteSnapshot(setOf("LIVE:1", "LIVE:2", "LIVE:5", "LIVE:11")),
            serverCategories = categories,
            recentChannelIds = listOf(5),
            virtualChannelIds = listOf(2, 7, 12),
        )
        assertEquals(4, favorited[FAVORITES_CATEGORY_ID])
        assertEquals(2, favorited["4k"])
        assertEquals(1, favorited[LIVE_TV_PRO_MAIN_RECENT_CATEGORY])
        // Profile-specific recent history lists stay isolated and count only canonical eligible IDs.
        val profileA = v6LiveCategoryCounts(
            catalog = canonical,
            favorites = snapshot,
            serverCategories = categories,
            recentChannelIds = listOf(5),
        )
        val profileB = v6LiveCategoryCounts(
            catalog = canonical,
            favorites = snapshot,
            serverCategories = categories,
            recentChannelIds = listOf(40, 41),
        )
        assertEquals(1, profileA[LIVE_TV_PRO_MAIN_RECENT_CATEGORY])
        assertEquals(0, profileB[LIVE_TV_PRO_MAIN_RECENT_CATEGORY])
        assertEquals(2, profileB["4k"])
    }

    @Test
    fun liveEmptyNoticeDistinguishesProviderFavoritesRecentSearchCategoryAndFailure() {
        val categories = listOf(Category("4k", "قنوات عربية 4K", ContentType.LIVE))
        val emptyCatalog = Catalog(categories, emptyList())
        assertEquals(
            "لا توجد قنوات متاحة",
            liveEmptyNotice(emptyCatalog, null, "").title,
        )
        val catalog = Catalog(categories, listOf(item(1, ContentType.LIVE, "4k", "A")))
        assertTrue(liveEmptyNotice(catalog, FAVORITES_CATEGORY_ID, "").title.contains("المفضلة"))
        assertTrue(liveEmptyNotice(catalog, LIVE_TV_PRO_MAIN_RECENT_CATEGORY, "").title.contains("متابعة المشاهدة"))
        assertEquals("لا توجد قنوات مطابقة", liveEmptyNotice(catalog, null, "شلالات").title)
        assertTrue(liveEmptyNotice(catalog, "missing", "").title.contains("هذه الفئة"))
        assertEquals("لا توجد قنوات متاحة", liveEmptyNotice(null, null, "").title)
    }

}
