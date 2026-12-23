package sa.hulksa.player.ui.theme

import androidx.compose.ui.graphics.Color

/** Owner-adopted V5 opaque neutral roles. Legacy HulkColors/Material defaults stay unchanged. */
internal object NeoNeutralSurfaces {
    val card = Color(0xFF151719)
    val modal = Color(0xFF17191C)
    val control = Color(0xFF202225)
    val stroke = Color(0xFF383A3D)
}

/**
 * Horizon Gold V6 semantic surface mapping (P01). Kept additive so V5/unported callers keep
 * their accepted neutral roles until their own phase opts in.
 */
internal object HorizonGoldV6Surfaces {
    val canvas = Color(0xFF0E0E0E)
    val underlay = Color(0xFF0B0B0B)
    val sheet = Color(0xFF1D1D1C)
    val raised = Color(0xFF222220)
    val end = Color(0xFF1B1B1A)
    val toast = Color(0xFF242423)
    val rule = Color(0x17FFFFFF)
    val utility = Color(0x0EFFFFFF)
    val action = Color(0xFFE6C352)
    val onAction = Color(0xFF161307)
    val remote = Color(0xFFFFF0A8)
    val innerKeyline = Color(0xBA130F09)
    val text = Color(0xFFFAF5E7)
    val label = Color(0xFFDFDACE)
    val secondary = Color(0xFFC0BAAE)
    val hint = Color(0xFFA09D92)
    val negative = Color(0xFFFF837E)
    val tint = Color(0x19E6C352)
    val focusFill = Color(0x0DFFFFFF)
    val selectedFocusFill = Color(0x2BE6C352)
    val categoryFocus = Color(0xFF252525)
    val video = Color(0xFF050505)
}
