package sa.hulksa.player.ui.screens

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.BringIntoViewSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.MainDestination
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

class LiveTvViewportRestorationPolicyTest {
    private fun channel(id: Int) = ContentItem(
        id = id,
        name = "Channel $id",
        categoryId = "sport",
        type = ContentType.LIVE,
        posterUrl = null,
        backdropUrl = null,
        rating = null,
        year = null,
        containerExtension = "m3u8",
        addedAtEpochSeconds = 1L,
        nowPlaying = null,
    )

    private val exact = listOf(channel(100), channel(101), channel(102), channel(109))

    @Test
    fun `viewport context separates profile category and search and layout separates geometry`() {
        val base = liveTvViewportContextKey("account-a", "profile-1", "sport", "")
        assertEquals(base, liveTvViewportContextKey("account-a", "profile-1", "sport", ""))
        assertTrue(base != liveTvViewportContextKey("account-b", "profile-1", "sport", ""))
        assertTrue(base != liveTvViewportContextKey("account-a", "profile-2", "sport", ""))
        assertTrue(base != liveTvViewportContextKey("account-a", "profile-1", "news", ""))
        assertTrue(base != liveTvViewportContextKey("account-a", "profile-1", "sport", "query"))

        val layout = liveTvViewportLayoutKey(384, 389, 1f)
        assertEquals("384x389@1.0", layout)
        assertTrue(layout != liveTvViewportLayoutKey(512, 546, 1f))
        assertTrue(layout != liveTvViewportLayoutKey(384, 389, 1.5f))
        assertEquals("", liveTvViewportLayoutKey(0, 389, 1f))
        assertEquals("", liveTvViewportLayoutKey(384, 0, 1f))
    }

    @Test
    fun `exact viewport restore requires matching context layout membership and saved index key pair`() {
        val remembered = NavigationPosition(
            itemKey = "LIVE:109",
            itemIndex = 3,
            viewportItemIndex = 1,
            viewportItemScrollOffset = 24,
            viewportItemKey = "LIVE:101",
            viewportContextKey = liveTvViewportContextKey("a", "p", "sport", ""),
            viewportLayoutKey = liveTvViewportLayoutKey(384, 389, 1f),
        )
        val context = liveTvViewportContextKey("a", "p", "sport", "")
        val layout = liveTvViewportLayoutKey(384, 389, 1f)
        assertEquals(
            LiveTvViewportRestore(index = 1, scrollOffset = 24, key = "LIVE:101"),
            resolveLiveTvViewportRestore(remembered, exact, context, layout),
        )

        // Category, profile/context or layout change invalidates the snapshot.
        assertNull(resolveLiveTvViewportRestore(remembered, exact, liveTvViewportContextKey("a", "p", "news", ""), layout))
        assertNull(resolveLiveTvViewportRestore(remembered, exact, liveTvViewportContextKey("b", "p", "sport", ""), layout))
        assertNull(resolveLiveTvViewportRestore(remembered, exact, context, liveTvViewportLayoutKey(512, 546, 1f)))
        assertNull(resolveLiveTvViewportRestore(remembered, exact, context, liveTvViewportLayoutKey(384, 389, 1.5f)))

        // List membership change: first-visible key moved/missing or focused item unavailable.
        val moved = listOf(channel(99), channel(100), channel(101), channel(102), channel(109))
        assertNull(resolveLiveTvViewportRestore(remembered, moved, context, layout))
        val removedViewportKey = listOf(channel(100), channel(102), channel(109))
        assertNull(resolveLiveTvViewportRestore(remembered, removedViewportKey, context, layout))
        val removedFocused = listOf(channel(100), channel(101), channel(102))
        assertNull(resolveLiveTvViewportRestore(remembered, removedFocused, context, layout))

        // Missing snapshot or context/layout fields cannot restore.
        assertNull(resolveLiveTvViewportRestore(NavigationPosition(itemKey = "LIVE:109", itemIndex = 3), exact, context, layout))
        assertNull(
            resolveLiveTvViewportRestore(
                remembered.copy(viewportLayoutKey = ""),
                exact,
                context,
                layout,
            ),
        )
    }

    @Test
    fun `remembered focus index uses stable key and has deterministic clamped fallback`() {
        assertEquals(3, resolveLiveTvRememberedFocusIndex(exact, "LIVE:109", 0))
        assertEquals(1, resolveLiveTvRememberedFocusIndex(exact, "LIVE:101", 3))
        // Unavailable saved key falls back to the clamped remembered position, never a stale key.
        assertEquals(2, resolveLiveTvRememberedFocusIndex(exact.take(3), "LIVE:109", 2))
        assertEquals(2, resolveLiveTvRememberedFocusIndex(exact.take(3), "LIVE:109", 99))
        assertEquals(0, resolveLiveTvRememberedFocusIndex(exact.take(3), "LIVE:109", -5))
        assertEquals(0, resolveLiveTvRememberedFocusIndex(emptyList(), "LIVE:109", 4))
    }

    @Test
    fun `navigation memory saves viewport separately from focused identity and clears only viewport`() {
        val store = NavigationMemoryStore()
        store.save(MainDestination.LIVE, itemKey = "LIVE:109", itemIndex = 3)
        val snapshot = LiveTvViewportSnapshot(
            viewportItemKey = "LIVE:101",
            viewportItemIndex = 1,
            viewportItemScrollOffset = 24,
            viewportContextKey = liveTvViewportContextKey("a", "p", "sport", ""),
            viewportLayoutKey = liveTvViewportLayoutKey(384, 389, 1f),
        )
        store.saveLiveViewport(MainDestination.LIVE, snapshot)

        val saved = store.position(MainDestination.LIVE)
        assertEquals("LIVE:109", saved.itemKey)
        assertEquals(3, saved.itemIndex)
        assertEquals("LIVE:101", saved.viewportItemKey)
        assertEquals(1, saved.viewportItemIndex)
        assertEquals(24, saved.viewportItemScrollOffset)

        store.clearLiveViewport(MainDestination.LIVE)
        val cleared = store.position(MainDestination.LIVE)
        assertEquals("LIVE:109", cleared.itemKey)
        assertEquals(3, cleared.itemIndex)
        assertEquals("", cleared.viewportItemKey)
        assertEquals(-1, cleared.viewportItemIndex)
        assertEquals(0, cleared.viewportItemScrollOffset)

        // An ordinary focused-identity save resets optional viewport fields; existing callers
        // retain identical default behavior.
        store.saveLiveViewport(MainDestination.LIVE, snapshot)
        store.save(MainDestination.LIVE, itemKey = "LIVE:102", itemIndex = 2)
        val focusedOnly = store.position(MainDestination.LIVE)
        assertEquals("LIVE:102", focusedOnly.itemKey)
        assertEquals(2, focusedOnly.itemIndex)
        assertEquals("", focusedOnly.viewportItemKey)
        assertEquals(-1, focusedOnly.viewportItemIndex)
    }

    @Test
    fun `viewport snapshot rejects missing list or invalid layout without side effects`() {
        val state = LazyListState()
        assertNull(
            liveTvViewportSnapshot(
                listState = state,
                exact = null,
                contextKey = "ctx",
                layoutKey = "384x389@1.0",
            ),
        )
        assertNull(
            liveTvViewportSnapshot(
                listState = state,
                exact = emptyList(),
                contextKey = "ctx",
                layoutKey = "384x389@1.0",
            ),
        )
        assertNull(
            liveTvViewportSnapshot(
                listState = state,
                exact = exact,
                contextKey = "ctx",
                layoutKey = "",
            ),
        )
        assertFalse(liveTvFirstVisibleMatches(state, 1, 24, exact.size))
    }

    @Test
    fun `restoration bring into view spec delegates normally and suppresses only while locked`() {
        val delegate = object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = 42f
        }
        val lock = LiveTvViewportRestoreLock()
        val spec = LiveTvRestorationBringIntoViewSpec(delegate, lock)
        assertEquals(42f, spec.calculateScrollDistance(1f, 2f, 3f), 0.001f)
        lock.suppressBringIntoView = true
        assertEquals(0f, spec.calculateScrollDistance(1f, 2f, 3f), 0.001f)
        lock.suppressBringIntoView = false
        assertEquals(42f, spec.calculateScrollDistance(1f, 2f, 3f), 0.001f)

        assertNotNull(liveTvViewportLayoutKey(1, 1, 1f))
    }
    @Test
    fun `live owner hint items are exact and ordered playback then favorite state`() {
        assertEquals(emptyList<RemoteHintItem>(), liveTvHintItems(null, false))
        val notFavorite = liveTvHintItems(channel(109), false)
        assertEquals(2, notFavorite.size)
        assertEquals("OK", notFavorite[0].key)
        assertEquals("تشغيل القناة", notFavorite[0].label)
        assertEquals(null, notFavorite[0].qualifier)
        assertEquals("OK", notFavorite[1].key)
        assertEquals("اضافة الى المفضلة", notFavorite[1].label)
        assertEquals("مطولا", notFavorite[1].qualifier)

        val favorite = liveTvHintItems(channel(109), true)
        assertEquals(2, favorite.size)
        assertEquals("OK", favorite[0].key)
        assertEquals("تشغيل القناة", favorite[0].label)
        assertEquals("OK", favorite[1].key)
        assertEquals("ازالة من المفضلة", favorite[1].label)
        assertEquals("مطولا", favorite[1].qualifier)
        // Owner strings contain no Arabic hamzas/diacritics/tanween.
        for (item in favorite + notFavorite) {
            assertFalse(item.label.any { it in "أإآؤئءًٌٍَُِّْ" })
        }
    }

    @Test
    fun `live hint slot reserves one row or adaptive stacked height without changing shared defaults`() {
        assertEquals(0f, liveTvHintSlotHeightDp(0, 100f, 400f, 14f), 0.001f)
        assertEquals(16f, liveTvHintSlotHeightDp(2, 250f, 400f, 14f), 0.001f)
        assertEquals(36f, liveTvHintSlotHeightDp(2, 450f, 400f, 14f), 0.001f)
        assertEquals(16f, liveTvHintSlotHeightDp(2, 250f, 0f, 14f), 0.001f)
        assertEquals(56f, liveTvHintSlotHeightDp(3, 450f, 400f, 14f), 0.001f)
    }

}
