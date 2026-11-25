package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.data.AccountProfileStateBackend
import sa.hulksa.player.data.AccountProfileStateCore
import sa.hulksa.player.data.AccountProfileStateScope

class HomeSectionCustomizationTest {
    @Test
    fun `default order preserves the accepted Home rows`() {
        assertEquals(
            listOf(
                "continue",
                "favorite-live",
                "favorite-vod",
                "new-episodes",
                "recent-movies",
                "recent-series",
                "because-watched",
                "recommended",
                "popular-live",
                "top-movies",
                "top-series",
                "downloads",
            ),
            HOME_DEFAULT_SECTION_ORDER,
        )
        assertEquals(
            listOf(
                "متابعة المشاهدة",
                "قنواتك المفضلة",
                "المفضلة",
                "حلقات جديدة لك",
                "احدث اضافات NEO 4K — افلام",
                "احدث اضافات NEO 4K — مسلسلات",
                "لانك شاهدت",
                "مقترح لك",
                "قنوات مقترحة لك",
                "الاعلى تقييما — افلام",
                "الاعلى تقييما — مسلسلات",
                "التنزيلات الجارية",
            ),
            HOME_SECTION_DEFINITIONS.map(HomeSectionDefinition::label),
        )
    }

    @Test
    fun `saved order that matches a previous default is preserved, not reset`() {
        val previousDefault = listOf(
            "continue",
            "favorite-live",
            "favorite-vod",
            "new-episodes",
            "downloads",
            "because-watched",
            "recommended",
            "recent-movies",
            "recent-series",
            "top-movies",
            "top-series",
            "popular-live",
        )

        assertEquals(previousDefault, normalizeHomeSectionOrder(previousDefault))
    }

    @Test
    fun `saved order with missing keys keeps its relative order and appends in default order`() {
        val saved = listOf("popular-live", "continue", "top-series")

        val normalized = normalizeHomeSectionOrder(saved)

        assertEquals(saved, normalized.take(saved.size))
        assertEquals(
            HOME_DEFAULT_SECTION_ORDER.filterNot { it in saved },
            normalized.drop(saved.size),
        )
    }

    @Test
    fun `hidden preferences keep their committed order under the approved default`() {
        val customization = HomeSectionCustomization(
            order = HOME_DEFAULT_SECTION_ORDER,
            hidden = setOf("recommended", "downloads"),
        )

        val rows = homeSectionRows(customization, HOME_DEFAULT_SECTION_ORDER.toSet())

        assertEquals(HOME_DEFAULT_SECTION_ORDER, rows.map(HomeSectionRow::key))
        assertEquals(setOf("recommended", "downloads"), rows.filter { it.hidden }.map { it.key }.toSet())
        assertTrue(rows.filter { it.hidden }.none { it.visible })
    }

    @Test
    fun `committed order wins and unknown or duplicate keys cannot create rows`() {
        val normalized = normalizeHomeSectionOrder(
            listOf("top-series", "unknown-key", "continue", "top-series"),
        )

        assertEquals(listOf("top-series", "continue"), normalized.take(2))
        assertEquals(HOME_DEFAULT_SECTION_ORDER.toSet(), normalized.toSet())
        assertEquals(HOME_DEFAULT_SECTION_ORDER.size, normalized.size)
        assertEquals(
            HOME_DEFAULT_SECTION_ORDER.filterNot { it == "top-series" || it == "continue" },
            normalized.drop(2),
        )
    }

    @Test
    fun `future rows append after the committed order without resetting it`() {
        val normalized = normalizeHomeSectionOrder(listOf("popular-live", "continue"))

        assertEquals(listOf("popular-live", "continue"), normalized.take(2))
        assertEquals(HOME_DEFAULT_SECTION_ORDER.size, normalized.size)
    }

    @Test
    fun `existing saved order keeps its rows and appends the new sections`() {
        val saved = listOf(
            "continue",
            "favorite-live",
            "downloads",
            "because-watched",
            "recommended",
            "recent-movies",
            "recent-series",
            "top-movies",
            "top-series",
            "popular-live",
        )

        val normalized = normalizeHomeSectionOrder(saved)

        assertEquals(saved, normalized.take(saved.size))
        assertEquals(listOf("favorite-vod", "new-episodes"), normalized.drop(saved.size))
    }

    @Test
    fun `unknown hidden keys are ignored deterministically`() {
        assertEquals(
            setOf("continue", "recommended"),
            normalizeHiddenHomeSectionKeys(setOf("continue", "future-row", "recommended")),
        )
        assertEquals(emptySet<String>(), normalizeHiddenHomeSectionKeys(emptySet()))
    }

    @Test
    fun `reorder changes only presentation order`() {
        val customization = HomeSectionCustomization(
            order = listOf("popular-live", "continue") + HOME_DEFAULT_SECTION_ORDER,
            hidden = emptySet(),
        )
        val rows = homeSectionRows(
            customization = customization,
            availableKeys = HOME_DEFAULT_SECTION_ORDER.toSet(),
        )

        assertEquals("popular-live", rows.first().key)
        assertEquals("continue", rows[1].key)
        assertEquals(HOME_DEFAULT_SECTION_ORDER.size, rows.size)
        assertTrue(rows.all { it.visible })
    }

    @Test
    fun `hidden section keeps its position and content availability stays independent`() {
        val customization = HomeSectionCustomization(
            order = listOf("continue", "favorite-live", "downloads") + HOME_DEFAULT_SECTION_ORDER,
            hidden = setOf("favorite-live"),
        )
        val rows = homeSectionRows(
            customization = customization,
            availableKeys = setOf("continue", "favorite-live"),
        )

        val favorite = rows.first { it.key == "favorite-live" }
        assertEquals(1, rows.indexOf(favorite))
        assertTrue(favorite.hidden)
        assertTrue(favorite.hasContent)
        assertFalse(favorite.visible)
        assertFalse(rows.first { it.key == "downloads" }.visible)
        assertTrue(rows.first { it.key == "continue" }.visible)
    }

    @Test
    fun `empty content creates no blank row but the manager still lists every section`() {
        val rows = homeSectionRows(
            customization = HomeSectionCustomization(),
            availableKeys = emptySet(),
        )

        assertEquals(HOME_DEFAULT_SECTION_ORDER.size, rows.size)
        assertTrue(rows.none { it.visible })
        assertTrue(rows.all { !it.hasContent })
        assertEquals(HOME_DEFAULT_SECTION_ORDER, rows.map(HomeSectionRow::key))
    }

    @Test
    fun `all sections hidden still leave the complete manager model usable`() {
        val rows = homeSectionRows(
            customization = HomeSectionCustomization(hidden = HOME_DEFAULT_SECTION_ORDER.toSet()),
            availableKeys = HOME_DEFAULT_SECTION_ORDER.toSet(),
        )

        assertEquals(HOME_DEFAULT_SECTION_ORDER.size, rows.size)
        assertTrue(rows.all { it.hidden })
        assertTrue(rows.none { it.visible })
        assertTrue(homeSectionCustomizationVisibleOrder(HomeSectionCustomization(
            hidden = HOME_DEFAULT_SECTION_ORDER.toSet(),
        )).isEmpty())
    }

    @Test
    fun `visible committed order omits hidden sections and keeps their slots`() {
        val order = listOf("recommended", "continue", "downloads") + HOME_DEFAULT_SECTION_ORDER
        val visible = homeSectionCustomizationVisibleOrder(
            HomeSectionCustomization(order = order, hidden = setOf("recommended")),
        )

        assertEquals("continue", visible.first())
        assertEquals("downloads", visible[1])
        assertEquals(HOME_DEFAULT_SECTION_ORDER.size - 1, visible.size)
        assertFalse("recommended" in visible)
    }

    @Test
    fun `move does not wrap at either boundary`() {
        assertEquals(
            listOf("a", "b", "c"),
            moveHomeSectionKey(listOf("a", "b", "c"), "a", -1),
        )
        assertEquals(
            listOf("a", "b", "c"),
            moveHomeSectionKey(listOf("a", "b", "c"), "c", 3),
        )
        assertEquals(
            listOf("b", "a", "c"),
            moveHomeSectionKey(listOf("a", "b", "c"), "a", 1),
        )
        assertEquals(
            listOf("a", "b", "c"),
            moveHomeSectionKey(listOf("a", "b", "c"), "missing", 0),
        )
    }

    @Test
    fun `draft commits once and cancellation restores the committed order`() {
        val draft = HomeSectionOrderDraft(listOf("a", "b", "c"))
        draft.start()
        draft.move("c", 0)
        assertEquals(listOf("c", "a", "b"), draft.displayKeys)

        assertEquals(listOf("c", "a", "b"), draft.commit())
        assertFalse(draft.isMoving)
        assertEquals(listOf("c", "a", "b"), draft.committedKeys)

        draft.start()
        draft.move("c", 2)
        draft.cancel()
        assertFalse(draft.isMoving)
        assertEquals(listOf("c", "a", "b"), draft.displayKeys)
        assertNull(draft.commit())
    }

    @Test
    fun `interrupted draft never mutates the committed order`() {
        val draft = HomeSectionOrderDraft(HOME_DEFAULT_SECTION_ORDER)
        draft.move("continue", 3)
        draft.cancel()

        assertEquals(HOME_DEFAULT_SECTION_ORDER, draft.committedKeys)
    }

    @Test
    fun `moving row is revealed by stable key against complete viewport bounds`() {
        // Row laid out above the viewport: scroll back by exactly the clipped top.
        assertEquals(
            -58,
            homeSectionRevealScrollDelta(
                visibleRows = listOf(HomeSectionRowViewportItem("downloads", offset = -58, size = 96)),
                sectionKey = "downloads",
                viewportStart = 0,
                viewportEnd = 640,
            ),
        )
        // Row partially below the viewport: scroll forward by exactly the clipped bottom.
        assertEquals(
            40,
            homeSectionRevealScrollDelta(
                visibleRows = listOf(HomeSectionRowViewportItem("downloads", offset = 600, size = 96)),
                sectionKey = "downloads",
                viewportStart = 0,
                viewportEnd = 656,
            ),
        )
        // Fully visible: no scroll. Exactly at the edge is still fully visible.
        assertEquals(
            0,
            homeSectionRevealScrollDelta(
                visibleRows = listOf(HomeSectionRowViewportItem("downloads", offset = 0, size = 96)),
                sectionKey = "downloads",
                viewportStart = 0,
                viewportEnd = 640,
            ),
        )
        assertEquals(
            0,
            homeSectionRevealScrollDelta(
                visibleRows = listOf(HomeSectionRowViewportItem("downloads", offset = 544, size = 96)),
                sectionKey = "downloads",
                viewportStart = 0,
                viewportEnd = 640,
            ),
        )
        // Not laid out: the caller scrolls to the item index by stable identity.
        assertNull(
            homeSectionRevealScrollDelta(
                visibleRows = listOf(HomeSectionRowViewportItem("continue", offset = 0, size = 96)),
                sectionKey = "downloads",
                viewportStart = 0,
                viewportEnd = 640,
            ),
        )
    }

    @Test
    fun `rapid successive and reversed moves stay exact and never skip a position`() {
        val draft = HomeSectionOrderDraft(listOf("a", "b", "c", "d", "e"))
        draft.start()
        repeat(4) { draft.move("e", draft.displayKeys.indexOf("e") - 1) }
        assertEquals(listOf("e", "a", "b", "c", "d"), draft.displayKeys)
        // Upper boundary holds without wrapping or dropping the row.
        repeat(3) { draft.move("e", draft.displayKeys.indexOf("e") - 1) }
        assertEquals(listOf("e", "a", "b", "c", "d"), draft.displayKeys)
        // Immediate reversal works from the boundary one step at a time.
        draft.move("e", 1)
        assertEquals(listOf("a", "e", "b", "c", "d"), draft.displayKeys)
        draft.move("e", 0)
        assertEquals(listOf("e", "a", "b", "c", "d"), draft.displayKeys)
        // Lower boundary holds too.
        repeat(6) { draft.move("e", draft.displayKeys.indexOf("e") + 1) }
        assertEquals(listOf("a", "b", "c", "d", "e"), draft.displayKeys)
    }

    @Test
    fun `commit still happens exactly once after a boundary move`() {
        val draft = HomeSectionOrderDraft(listOf("a", "b", "c"))
        draft.start()
        draft.move("c", 1)
        draft.move("c", 0)
        assertEquals(listOf("c", "a", "b"), draft.commit())
        assertNull(draft.commit())
        assertFalse(draft.isMoving)
    }

    @Test
    fun `continue removal fallback follows the customized visible order`() {
        val previous = listOf("popular-live", "continue", "favorite-live", "downloads")
        val remaining = listOf("popular-live", "favorite-live", "downloads")

        assertEquals(
            "favorite-live",
            removalFocusTarget(previous, remaining, "continue"),
        )
        assertEquals(
            "downloads",
            removalFocusTarget(
                listOf("popular-live", "favorite-live", "continue", "downloads"),
                remaining,
                "continue",
            ),
        )
    }

    @Test
    fun `home customization is isolated per account and active profile`() {
        val state = StateHarness(accountId = ACCOUNT_A, profileId = PROFILE_ONE)
        val custom = HomeSectionCustomization(
            order = normalizeHomeSectionOrder(
                listOf("popular-live", "continue") + HOME_DEFAULT_SECTION_ORDER,
            ),
            hidden = setOf("recommended"),
        )
        state.save(custom)

        assertEquals(custom, state.load())

        state.profileId = PROFILE_TWO
        assertEquals(HomeSectionCustomization(), state.load())

        state.accountId = ACCOUNT_B
        assertEquals(HomeSectionCustomization(), state.load())

        state.accountId = ACCOUNT_A
        state.profileId = PROFILE_ONE
        assertEquals(custom, state.load())

        state.accountId = null
        assertEquals(HomeSectionCustomization(), state.load())
        state.save(custom)
        state.accountId = ACCOUNT_B
        assertEquals(HomeSectionCustomization(), state.load())
    }

    @Test
    fun `profile deletion removes only that profile customization`() {
        val state = StateHarness(accountId = ACCOUNT_A, profileId = PROFILE_ONE)
        val custom = HomeSectionCustomization(hidden = setOf("downloads"))
        state.save(custom)
        state.profileId = PROFILE_TWO
        state.save(HomeSectionCustomization(hidden = setOf("top-series")))

        state.removeProfile(ACCOUNT_A, PROFILE_ONE)

        state.profileId = PROFILE_ONE
        assertEquals(HomeSectionCustomization(), state.load())
        state.profileId = PROFILE_TWO
        assertEquals(
            HomeSectionCustomization(hidden = setOf("top-series")),
            state.load(),
        )
    }

    @Test
    fun `stale manager callbacks are rejected before state changes`() {
        val scope = AccountProfileStateScope(ACCOUNT_A, PROFILE_ONE)

        assertTrue(canApplyHomeSectionCustomization(true, scope, scope))
        assertFalse(canApplyHomeSectionCustomization(false, scope, scope))
        assertFalse(canApplyHomeSectionCustomization(true, null, scope))
        assertFalse(canApplyHomeSectionCustomization(true, scope, null))
        assertFalse(
            canApplyHomeSectionCustomization(
                true,
                scope,
                AccountProfileStateScope(ACCOUNT_A, PROFILE_TWO),
            ),
        )
        assertFalse(
            canApplyHomeSectionCustomization(
                true,
                scope,
                AccountProfileStateScope(ACCOUNT_B, PROFILE_ONE),
            ),
        )
    }

    private class StateHarness(
        var accountId: String?,
        var profileId: String?,
    ) {
        private val backend = FakeStateBackend()
        private val core = AccountProfileStateCore(
            activeAccountId = { accountId },
            activeProfileId = { profileId },
            backend = backend,
        )

        fun save(customization: HomeSectionCustomization) {
            core.write(
                ORDER_KEY,
                encodeHomeSectionKeys(normalizeHomeSectionOrder(customization.order)),
            )
            core.write(
                HIDDEN_KEY,
                encodeHomeSectionKeys(normalizeHiddenHomeSectionKeys(customization.hidden).sorted()),
            )
        }

        fun load(): HomeSectionCustomization = HomeSectionCustomization(
            order = normalizeHomeSectionOrder(
                decodeHomeSectionKeys(core.read(ORDER_KEY)),
            ),
            hidden = normalizeHiddenHomeSectionKeys(
                decodeHomeSectionKeys(core.read(HIDDEN_KEY)).toSet(),
            ),
        )

        fun removeProfile(accountId: String, profileId: String) {
            core.remove(accountId, profileId, ORDER_KEY, HIDDEN_KEY)
        }
    }

    private class FakeStateBackend : AccountProfileStateBackend {
        private val scoped = mutableMapOf<String, MutableMap<String, String>>()
        private var legacyHandled = false

        override fun read(accountId: String, key: String): String? = scoped[accountId]?.get(key)

        override fun write(accountId: String, key: String, value: String) {
            scoped.getOrPut(accountId) { mutableMapOf() }[key] = value
        }

        override fun remove(accountId: String, key: String) {
            scoped[accountId]?.remove(key)
        }

        override fun isLegacyHandled(): Boolean = legacyHandled

        override fun hasLegacyState(): Boolean = false

        override fun copyLegacyState(accountId: String): Boolean = false

        override fun clearLegacyState(): Boolean = true

        override fun markLegacyHandled(): Boolean {
            legacyHandled = true
            return true
        }
    }

    private companion object {
        const val ACCOUNT_A = "account-a"
        const val ACCOUNT_B = "account-b"
        const val PROFILE_ONE = "profile-1"
        const val PROFILE_TWO = "profile-2"
        const val ORDER_KEY = "order_keys"
        const val HIDDEN_KEY = "hidden_keys"
    }
}
