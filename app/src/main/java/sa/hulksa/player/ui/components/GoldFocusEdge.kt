package sa.hulksa.player.ui.components

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import sa.hulksa.player.ui.theme.HorizonGoldV6Surfaces
import sa.hulksa.player.ui.theme.LocalHulkColors
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Owner-approved focused treatment for gold-filled interactive controls (legacy V5 defaults).
 *
 * Draws the focus edge fully inside the control's existing bounds:
 * a 2dp light-gold outer stroke plus an immediately adjacent dark separator.
 * Uses the control's own shape so pills and circles keep their radius.
 */
@Composable
fun Modifier.goldFocusEdge(shape: Shape, visible: Boolean): Modifier {
    if (!visible) return this
    val colors = LocalHulkColors.current
    // Compose draws each border over its inner content, so the 2dp light-gold
    // stroke must wrap the 3dp separator band to stay on the outside.
    return border(2.dp, colors.goldBright, shape)
        .border(3.dp, colors.surface, shape)
}

/** V6 inner dark separator token width (COMPONENTS.md / tokens.json dividerInsideDp). */
val V6_FOCUS_INNER_KEYLINE = 1.5.dp
val V6_FOCUS_REMOTE = Color(0xFFFFF0A8)
val V6_FOCUS_KEYLINE = Color(0xBA130F09)

/**
 * V6 pale focus edge width snapped to physical pixels: `max(3px, round(0.195 * U * density))`,
 * with at least 2 dp on Android TV. Pure arithmetic for JVM density tests.
 */
fun v6FocusEdgeWidthPx(
    unitDp: Float,
    density: Float,
    isTelevision: Boolean,
): Int {
    val raw = (0.195f * unitDp * density).roundToInt()
    val minimumPx = if (isTelevision) ceil(2f * density).toInt() else 3
    return maxOf(3, minimumPx, raw)
}

fun v6FocusEdgeWidthDp(unitDp: Float, density: Float, isTelevision: Boolean): Dp =
    (v6FocusEdgeWidthPx(unitDp, density, isTelevision) / density).dp

/**
 * V6 opt-in inset focus edge: pale #FFF0A8 outer edge then dark #130F09BA inner keyline at
 * exactly 1.5 dp, both drawn inside the control's existing bounds. It never grows layout or
 * shifts neighbours and keeps the control's own shape. Legacy [goldFocusEdge] is unchanged.
 */
@Composable
fun Modifier.v6FocusEdge(
    shape: Shape,
    visible: Boolean,
    unitDp: Float,
    isTelevision: Boolean = false,
): Modifier {
    if (!visible) return this
    val density = LocalDensity.current.density
    val edge = v6FocusEdgeWidthDp(unitDp = unitDp, density = density, isTelevision = isTelevision)
    // The outer pale border is drawn last (over the inner dark border), leaving the outer edge
    // pale and the immediately inward 1.5 dp band dark even over solid gold.
    return border(edge, V6_FOCUS_REMOTE, shape)
        .border(edge + V6_FOCUS_INNER_KEYLINE, V6_FOCUS_KEYLINE, shape)
}

/** Focus/pressed fill roles for V6 interactive controls (focus is distinct from selection). */
fun v6FocusFillColor(selected: Boolean, category: Boolean = false): Color = when {
    selected -> HorizonGoldV6Surfaces.selectedFocusFill
    category -> HorizonGoldV6Surfaces.categoryFocus
    else -> HorizonGoldV6Surfaces.focusFill
}
