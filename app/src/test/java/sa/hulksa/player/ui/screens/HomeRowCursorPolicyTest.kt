package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeRowCursorPolicyTest {
    @Test
    fun `home row cursor starts content rows after the hero block`() {
        assertEquals(1, homeRowCursorStart(isTv = true))
        assertEquals(1, homeRowCursorStart(isTv = false))
    }

    @Test
    fun `phone indices follow hero messages error management then content`() {
        val indices = homeSectionRowIndices(
            isTv = false,
            hasMessages = true,
            hasNotice = true,
            hasContentManageAction = true,
            contentKeys = listOf("continue", "favorite-live", "downloads"),
        )

        assertEquals(1, indices["home-messages"])
        assertEquals(2, indices["error-notice"])
        assertEquals(3, indices["home-section-manage"])
        assertEquals(4, indices["continue"])
        assertEquals(5, indices["favorite-live"])
        assertEquals(6, indices["downloads"])
    }

    @Test
    fun `phone indices skip absent messages and error before management and content`() {
        val indices = homeSectionRowIndices(
            isTv = false,
            hasMessages = false,
            hasNotice = false,
            hasContentManageAction = true,
            contentKeys = listOf("continue", "favorite-live"),
        )

        assertEquals(setOf("home-section-manage", "continue", "favorite-live"), indices.keys)
        assertEquals(1, indices["home-section-manage"])
        assertEquals(2, indices["continue"])
        assertEquals(3, indices["favorite-live"])
    }

    @Test
    fun `tv content starts at one with no content management row`() {
        val indices = homeSectionRowIndices(
            isTv = true,
            hasMessages = true,
            hasNotice = false,
            hasContentManageAction = false,
            contentKeys = listOf("continue", "favorite-live"),
        )

        assertEquals(1, indices["home-messages"])
        assertEquals(2, indices["continue"])
        assertEquals(3, indices["favorite-live"])
        assertEquals(false, indices.containsKey("home-section-manage"))
    }

    @Test
    fun `content still starts at one when every optional surface is absent`() {
        val indices = homeSectionRowIndices(
            isTv = false,
            hasMessages = false,
            hasNotice = false,
            hasContentManageAction = false,
            contentKeys = listOf("continue"),
        )

        assertEquals(mapOf("continue" to 1), indices)
    }
}
