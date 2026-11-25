package sa.hulksa.player.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class NeoNeutralSurfacesTest {
    @Test
    fun `v5 neutral roles keep the owner-adopted exact colors`() {
        assertEquals(Color(0xFF151719), NeoNeutralSurfaces.card)
        assertEquals(Color(0xFF17191C), NeoNeutralSurfaces.modal)
        assertEquals(Color(0xFF202225), NeoNeutralSurfaces.control)
        assertEquals(Color(0xFF383A3D), NeoNeutralSurfaces.stroke)
    }
}
