package sa.hulksa.player.ui.adaptive

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowMetricsCalculator
import kotlin.math.max

/**
 * Isolated androidx.window adapter (D-03).
 *
 * All policy arithmetic below is pure and JVM-testable. The Compose collector is the only
 * place that touches WindowInfoTracker; if feature data is missing, denied or fails to load the
 * caller receives a continuous safe viewport and never guesses a hinge from a device model.
 */
@Immutable
data class V6DisplayFeature(
    val leftPx: Int,
    val topPx: Int,
    val rightPx: Int,
    val bottomPx: Int,
    val verticalHinge: Boolean,
    val separatingOrOccluding: Boolean,
)

@Immutable
enum class V6WindowPosture {
    CONTINUOUS,
    FLAT,
    HALF_OPENED_VERTICAL,
    HALF_OPENED_HORIZONTAL,
    OCCLUDED,
}

@Immutable
data class V6WindowPostureState(
    val posture: V6WindowPosture = V6WindowPosture.CONTINUOUS,
    val hasFeatureData: Boolean = false,
    val features: List<V6DisplayFeature> = emptyList(),
    val panesPx: List<Rect> = emptyList(),
    val windowBoundsPx: Rect = Rect.Zero,
)

val LocalWindowPostureState = staticCompositionLocalOf { V6WindowPostureState() }

/**
 * Normalizes platform folding features that are already reported in window-local coordinates.
 *
 * WindowMetrics bounds may have a nonzero screen origin (for example in multi-window or
 * split-screen). FoldingFeature bounds are window-local, so that origin is intentionally NOT
 * subtracted here; only clamping to the window's own width/height is applied.
 */
fun v6WindowLocalFoldFeatures(
    features: List<V6DisplayFeature>,
    windowBoundsPx: Rect,
): List<V6DisplayFeature> {
    val width = maxOf(1, windowBoundsPx.width.toInt())
    val height = maxOf(1, windowBoundsPx.height.toInt())
    return features.mapNotNull { feature ->
        val outside = feature.rightPx < 0 ||
            feature.leftPx > width ||
            feature.bottomPx < 0 ||
            feature.topPx > height
        if (outside) return@mapNotNull null
        val clamped = feature.copy(
            leftPx = feature.leftPx.coerceIn(0, width),
            rightPx = feature.rightPx.coerceIn(0, width),
            topPx = feature.topPx.coerceIn(0, height),
            bottomPx = feature.bottomPx.coerceIn(0, height),
        )
        val valid = if (clamped.verticalHinge) {
            clamped.bottomPx > clamped.topPx && clamped.rightPx >= clamped.leftPx
        } else {
            clamped.rightPx > clamped.leftPx && clamped.bottomPx >= clamped.topPx
        }
        clamped.takeIf { valid }
    }
}

/** Physical panes after removing actual separating/occluding feature bounds + clearance. */
fun v6UsablePanes(
    windowWidthPx: Int,
    windowHeightPx: Int,
    features: List<V6DisplayFeature>,
    clearancePx: Float,
): List<Rect> {
    val width = windowWidthPx.coerceAtLeast(1)
    val height = windowHeightPx.coerceAtLeast(1)
    val full = Rect(0f, 0f, width.toFloat(), height.toFloat())
    val blocking = features.filter { feature ->
        if (!feature.separatingOrOccluding) return@filter false
        // A separating folding line may have zero width (vertical hinge) or zero height
        // (horizontal hinge). It still removes a 12 dp clearance band on both sides.
        val intersectsWindow = feature.rightPx >= 0 &&
            feature.leftPx <= width &&
            feature.bottomPx >= 0 &&
            feature.topPx <= height
        if (!intersectsWindow) return@filter false
        if (feature.verticalHinge) {
            feature.bottomPx > feature.topPx && feature.rightPx >= feature.leftPx
        } else {
            feature.rightPx > feature.leftPx && feature.bottomPx >= feature.topPx
        }
    }
    if (blocking.isEmpty()) return listOf(full)

    var panes = listOf(full)
    for (feature in blocking) {
        val clearance = clearancePx.coerceAtLeast(0f)
        val cutLeft = (feature.leftPx - clearance).coerceAtLeast(0f)
        val cutTop = (feature.topPx - clearance).coerceAtLeast(0f)
        val cutRight = (feature.rightPx + clearance).coerceAtMost(width.toFloat())
        val cutBottom = (feature.bottomPx + clearance).coerceAtMost(height.toFloat())
        val next = ArrayList<Rect>(panes.size + 1)
        for (pane in panes) {
            if (cutRight <= pane.left || cutLeft >= pane.right || cutBottom <= pane.top || cutTop >= pane.bottom) {
                next += pane
                continue
            }
            if (feature.verticalHinge) {
                if (cutLeft > pane.left) next += Rect(pane.left, pane.top, cutLeft, pane.bottom)
                if (cutRight < pane.right) next += Rect(cutRight, pane.top, pane.right, pane.bottom)
            } else {
                if (cutTop > pane.top) next += Rect(pane.left, pane.top, pane.right, cutTop)
                if (cutBottom < pane.bottom) next += Rect(pane.left, cutBottom, pane.right, pane.bottom)
            }
        }
        panes = next.ifEmpty { listOf(full) }
    }
    return panes.filter { it.width >= 1f && it.height >= 1f }.ifEmpty { listOf(full) }
}

fun v6LargestSafePane(panes: List<Rect>): Rect? =
    panes.maxByOrNull { it.width * it.height }

fun v6PostureFromFeatures(features: List<V6DisplayFeature>): V6WindowPosture {
    if (features.isEmpty()) return V6WindowPosture.CONTINUOUS
    val blocking = features.filter { it.separatingOrOccluding }
    if (blocking.isEmpty()) return V6WindowPosture.FLAT
    return when {
        blocking.any { !it.verticalHinge } -> V6WindowPosture.HALF_OPENED_HORIZONTAL
        else -> V6WindowPosture.HALF_OPENED_VERTICAL
    }
}

/** Maps platform FoldingFeature metadata into the pure adapter model. */
fun v6DisplayFeatureFromFoldingFeature(feature: FoldingFeature): V6DisplayFeature {
    val bounds = feature.bounds
    val separating = feature.isSeparating || feature.occlusionType == FoldingFeature.OcclusionType.FULL
    return V6DisplayFeature(
        leftPx = bounds.left,
        topPx = bounds.top,
        rightPx = bounds.right,
        bottomPx = bounds.bottom,
        verticalHinge = feature.orientation == FoldingFeature.Orientation.VERTICAL,
        separatingOrOccluding = separating,
    )
}

private fun Context.findActivityOrNull(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

/**
 * Collects real window layout features for the current Activity. If the activity/window
 * dependency is unavailable or throws, state stays at the safe continuous viewport. The 12 dp
 * clearance is applied in physical pixels using the current density.
 */
@Composable
fun rememberWindowPostureState(): V6WindowPostureState {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivityOrNull() }
    val density = LocalDensity.current
    val windowDpSize = LocalWindowInfo.current.containerDpSize
    val clearancePx = with(density) { 12.dp.toPx() }
    var state by remember(activity) { mutableStateOf(V6WindowPostureState()) }
    LaunchedEffect(activity, clearancePx, windowDpSize) {
        val host = activity ?: return@LaunchedEffect
        val tracker = runCatching { WindowInfoTracker.getOrCreate(host) }.getOrNull()
        if (tracker == null) {
            // No window dependency data: publish the safe continuous viewport.
            val widthPx = with(density) { windowDpSize.width.toPx() }.toInt().coerceAtLeast(1)
            val heightPx = with(density) { windowDpSize.height.toPx() }.toInt().coerceAtLeast(1)
            val full = Rect(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
            state = V6WindowPostureState(
                posture = V6WindowPosture.CONTINUOUS,
                hasFeatureData = false,
                features = emptyList(),
                panesPx = listOf(full),
                windowBoundsPx = full,
            )
            return@LaunchedEffect
        }
        runCatching {
            tracker.windowLayoutInfo(host).collect { info ->
                // Recompute current window bounds on every emission and resize manifestation.
                val metrics = runCatching {
                    WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(host).bounds
                }.getOrNull()
                val width = (metrics?.width()
                    ?: with(density) { windowDpSize.width.toPx() }.toInt()).coerceAtLeast(1)
                val height = (metrics?.height()
                    ?: with(density) { windowDpSize.height.toPx() }.toInt()).coerceAtLeast(1)
                val windowBoundsForFeatures = if (metrics != null) {
                    Rect(
                        metrics.left.toFloat(),
                        metrics.top.toFloat(),
                        metrics.right.toFloat(),
                        metrics.bottom.toFloat(),
                    )
                } else {
                    Rect(0f, 0f, width.toFloat(), height.toFloat())
                }
                val features = v6WindowLocalFoldFeatures(
                    features = info.displayFeatures
                        .filterIsInstance<FoldingFeature>()
                        .map(::v6DisplayFeatureFromFoldingFeature),
                    windowBoundsPx = windowBoundsForFeatures,
                )
                val panes = v6UsablePanes(width, height, features, clearancePx)
                state = V6WindowPostureState(
                    posture = v6PostureFromFeatures(features),
                    hasFeatureData = features.isNotEmpty(),
                    features = features,
                    panesPx = panes,
                    windowBoundsPx = Rect(0f, 0f, width.toFloat(), height.toFloat()),
                )
            }
        }.onFailure {
            val widthPx = with(density) { windowDpSize.width.toPx() }.toInt().coerceAtLeast(1)
            val heightPx = with(density) { windowDpSize.height.toPx() }.toInt().coerceAtLeast(1)
            val full = Rect(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
            state = V6WindowPostureState(
                posture = V6WindowPosture.CONTINUOUS,
                hasFeatureData = false,
                features = emptyList(),
                panesPx = listOf(full),
                windowBoundsPx = full,
            )
        }
    }
    return state
}

// Kept internal-visible for future screen adaptation; no screen infers posture from device model.
internal fun V6WindowPostureState.safePanesDp(density: Float): List<Rect> =
    panesPx.map { pane ->
        Rect(pane.left / density, pane.top / density, pane.right / density, pane.bottom / density)
    }

internal fun v6MaxTouchGapDp(unit: Dp): Dp = unit * 0.5f
