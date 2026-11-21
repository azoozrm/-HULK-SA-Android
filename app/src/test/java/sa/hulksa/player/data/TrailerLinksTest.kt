package sa.hulksa.player.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrailerLinksTest {
    @Test
    fun `bare youtube id becomes a watch link`() {
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            normalizeTrailerUrl("dQw4w9WgXcQ"),
        )
    }

    @Test
    fun `watch link is preserved`() {
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=12",
            normalizeTrailerUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=12"),
        )
    }

    @Test
    fun `short and embed links become watch links`() {
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            normalizeTrailerUrl("https://youtu.be/dQw4w9WgXcQ?si=abc"),
        )
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            normalizeTrailerUrl("https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=1"),
        )
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            normalizeTrailerUrl("https://www.youtube.com/shorts/dQw4w9WgXcQ"),
        )
    }

    @Test
    fun `non youtube https link is kept as supplied`() {
        assertEquals(
            "https://cdn.example.com/trailer.mp4",
            normalizeTrailerUrl("https://cdn.example.com/trailer.mp4"),
        )
    }

    @Test
    fun `blank and null-ish values produce no action`() {
        assertNull(normalizeTrailerUrl(null))
        assertNull(normalizeTrailerUrl(""))
        assertNull(normalizeTrailerUrl("   "))
        assertNull(normalizeTrailerUrl("null"))
        assertNull(normalizeTrailerUrl("[]"))
        assertNull(normalizeTrailerUrl("trailer.mp4"))
    }
}
