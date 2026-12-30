package sa.hulksa.player.ui.adaptive

import android.view.InputDevice
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import kotlin.math.abs
import kotlin.math.roundToInt

enum class HulkDeviceClass {
    MOBILE,
    TABLET,
    TELEVISION,
}

enum class HulkWindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

enum class HulkInputMode {
    TOUCH,
    REMOTE,
    KEYBOARD,
}

enum class HulkNavigationType {
    TOP_BAR,
    RAIL,
}

@Immutable
data class AdaptiveUiState(
    val deviceClass: HulkDeviceClass,
    val windowWidthClass: HulkWindowWidthClass,
    val navigationType: HulkNavigationType,
    val inputMode: HulkInputMode,
    val screenWidthDp: Int,
    val screenHeightDp: Int,
) {
    val isTelevision: Boolean get() = deviceClass == HulkDeviceClass.TELEVISION

    val showFocusHighlights: Boolean
        get() = shouldShowFocusHighlights(deviceClass, inputMode)

    val tvPremiumPolicy: TvPremiumWindowPolicy
        get() = tvPremiumWindowPolicy(screenWidthDp, screenHeightDp)
}

/**
 * Shared Android TV / Google TV presentation policy for v2.0.
 *
 * The policy is based on the current Compose window, not the physical panel resolution. This is
 * important for TV boxes whose density reporting can vary between 720p, 1080p and 4K displays.
 * Screens can adopt these tokens progressively without changing mobile or tablet behavior.
 */
@Immutable
data class TvPremiumWindowPolicy(
    val horizontalSafeInsetDp: Float,
    val verticalSafeInsetDp: Float,
    val contentWidthFraction: Float,
    val railCollapsedWidthDp: Float,
    val railExpandedWidthDp: Float,
    val railLogoSizeDp: Float,
    val railItemHeightDp: Float,
    val railIconSizeDp: Float,
    val railLabelSizeSp: Float,
    val railOuterHorizontalPaddingDp: Float,
    val railItemHorizontalPaddingDp: Float,
    val railIconLabelGapDp: Float,
    val railLogoItemGapDp: Float,
    val railItemGapDp: Float,
    val railTopPaddingDp: Float,
    val railBottomPaddingDp: Float,
    val railCornerRadiusDp: Float,
    val focusBorderWidthDp: Float,
    val focusScale: Float,
)

fun tvPremiumWindowPolicy(
    screenWidthDp: Int,
    screenHeightDp: Int,
): TvPremiumWindowPolicy {
    val width = screenWidthDp.coerceAtLeast(1).toFloat()
    val height = screenHeightDp.coerceAtLeast(1).toFloat()
    val shortSide = minOf(width, height)

    // Compact TV canvases need extra protection from overscan. Larger canvases keep a stable
    // living-room margin while allowing the content to use most of the available width.
    val widthPressure = ((1280f - width) / 320f).coerceIn(0f, 1f)
    val heightPressure = ((720f - height) / 180f).coerceIn(0f, 1f)
    val compactPressure = maxOf(widthPressure, heightPressure)

    val compactTv = width <= 960f || height <= 540f
    val standardTv = !compactTv && (width <= 1280f || height <= 720f)

    // P02 rail presentation: one quiet 72dp collapsed rail for every TV window with a bounded
    // label-overlay expansion between 208dp and 224dp. The expanded surface stays an overlay and
    // never remeasures the page.
    val railCollapsedWidth = 72f
    val railExpandedWidth = (width * .17f).coerceIn(208f, 224f)
    val railLogoSize = (shortSide / 10f).coerceIn(54f, 78f)
    val railItemHeight = (height / 14.5f).coerceIn(46f, 56f)
    val railIconSize = (height / 30f).coerceIn(23f, 28f)
    val railLabelSize = (height / 50f).coerceIn(14f, 17f)
    val railOuterHorizontalPadding = (railCollapsedWidth * .11f).coerceIn(9f, 12f)
    val railItemHorizontalPadding = (railExpandedWidth * .064f).coerceIn(12f, 15f)
    val railIconLabelGap = (railExpandedWidth * .052f).coerceIn(10f, 13f)
    val railLogoItemGap = (height / 72f).coerceIn(9f, 15f)
    val railItemGap = (height / 300f).coerceIn(2f, 4f)
    val railTopPadding = (height / 28f).coerceIn(20f, 30f)
    val railBottomPadding = (height / 36f).coerceIn(16f, 24f)
    val railCornerRadius = (railItemHeight * .25f).coerceIn(11f, 14f)

    return TvPremiumWindowPolicy(
        horizontalSafeInsetDp = 8f + (10f * compactPressure),
        verticalSafeInsetDp = 8f + (8f * compactPressure),
        contentWidthFraction = when {
            compactTv -> 0.96f
            standardTv -> 0.95f
            else -> 0.94f
        },
        railCollapsedWidthDp = railCollapsedWidth,
        railExpandedWidthDp = railExpandedWidth,
        railLogoSizeDp = railLogoSize,
        railItemHeightDp = railItemHeight,
        railIconSizeDp = railIconSize,
        railLabelSizeSp = railLabelSize,
        railOuterHorizontalPaddingDp = railOuterHorizontalPadding,
        railItemHorizontalPaddingDp = railItemHorizontalPadding,
        railIconLabelGapDp = railIconLabelGap,
        railLogoItemGapDp = railLogoItemGap,
        railItemGapDp = railItemGap,
        railTopPaddingDp = railTopPadding,
        railBottomPaddingDp = railBottomPadding,
        railCornerRadiusDp = railCornerRadius,
        focusBorderWidthDp = 2f,
        focusScale = when {
            compactTv -> 1.02f
            standardTv -> 1.025f
            else -> 1.03f
        },
    )
}

@Stable
class AdaptiveInputController internal constructor(
    initialMode: HulkInputMode,
    private val isTelevisionDevice: Boolean = false,
) {
    var mode by mutableStateOf(initialMode)
        private set

    fun recordTouchInput() {
        if (mode != HulkInputMode.TOUCH) mode = HulkInputMode.TOUCH
    }

    fun recordKeyInput(source: Int) {
        val nextMode = classifyInputSource(source)
        if (mode != nextMode) mode = nextMode
    }

    fun recordKeyInput(source: Int, keyCode: Int) {
        val nextMode = classifyInputEvent(
            source = source,
            keyCode = keyCode,
            isTelevisionDevice = isTelevisionDevice,
        )
        if (mode != nextMode) mode = nextMode
    }
}

val LocalAdaptiveUi = staticCompositionLocalOf {
    AdaptiveUiState(
        deviceClass = HulkDeviceClass.MOBILE,
        windowWidthClass = HulkWindowWidthClass.COMPACT,
        navigationType = HulkNavigationType.TOP_BAR,
        inputMode = HulkInputMode.TOUCH,
        screenWidthDp = 360,
        screenHeightDp = 640,
    )
}

@Composable
fun rememberAdaptiveUiState(
    isTelevisionDevice: Boolean,
): Pair<AdaptiveUiState, AdaptiveInputController> {
    val windowSize = LocalWindowInfo.current.containerDpSize
    val widthDp = windowSize.width.value.roundToInt().coerceAtLeast(1)
    val heightDp = windowSize.height.value.roundToInt().coerceAtLeast(1)
    val smallestWidthDp = minOf(widthDp, heightDp)
    val deviceClass = classifyDeviceClass(
        isTelevisionDevice = isTelevisionDevice,
        smallestWidthDp = smallestWidthDp,
        widthDp = widthDp,
    )
    val windowWidthClass = classifyWindowWidth(widthDp)
    val controller = remember(isTelevisionDevice) {
        AdaptiveInputController(
            initialMode = if (isTelevisionDevice) HulkInputMode.REMOTE else HulkInputMode.TOUCH,
            isTelevisionDevice = isTelevisionDevice,
        )
    }
    val state = AdaptiveUiState(
        deviceClass = deviceClass,
        windowWidthClass = windowWidthClass,
        navigationType = selectNavigationType(deviceClass, windowWidthClass),
        inputMode = controller.mode,
        screenWidthDp = widthDp,
        screenHeightDp = heightDp,
    )
    return state to controller
}

fun Modifier.trackAdaptiveInput(controller: AdaptiveInputController): Modifier =
    pointerInput(controller) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial)
                controller.recordTouchInput()
            }
        }
    }.onPreviewKeyEvent { event ->
        controller.recordKeyInput(
            source = event.nativeKeyEvent.source,
            keyCode = event.nativeKeyEvent.keyCode,
        )
        false
    }

fun classifyInputSource(source: Int): HulkInputMode {
    val isRemote =
        source and InputDevice.SOURCE_DPAD == InputDevice.SOURCE_DPAD ||
            source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
    return if (isRemote) HulkInputMode.REMOTE else HulkInputMode.KEYBOARD
}

/**
 * Some Android TV remotes report DPAD keys with SOURCE_KEYBOARD. On a television we still treat
 * those navigation key codes as REMOTE so downstream TV surfaces do not flip interaction models
 * while the user is moving through the rail. Non-TV devices keep normal keyboard semantics.
 */
fun classifyInputEvent(
    source: Int,
    keyCode: Int,
    isTelevisionDevice: Boolean,
): HulkInputMode {
    val sourceMode = classifyInputSource(source)
    if (sourceMode == HulkInputMode.REMOTE) return HulkInputMode.REMOTE

    return if (isTelevisionDevice && isTvNavigationKey(keyCode)) {
        HulkInputMode.REMOTE
    } else {
        sourceMode
    }
}

private fun isTvNavigationKey(keyCode: Int): Boolean = when (keyCode) {
    AndroidKeyEvent.KEYCODE_DPAD_UP,
    AndroidKeyEvent.KEYCODE_DPAD_DOWN,
    AndroidKeyEvent.KEYCODE_DPAD_LEFT,
    AndroidKeyEvent.KEYCODE_DPAD_RIGHT,
    AndroidKeyEvent.KEYCODE_DPAD_CENTER,
    AndroidKeyEvent.KEYCODE_PAGE_UP,
    AndroidKeyEvent.KEYCODE_PAGE_DOWN,
    -> true
    else -> false
}

fun classifyWindowWidth(widthDp: Int): HulkWindowWidthClass = when {
    widthDp < 600 -> HulkWindowWidthClass.COMPACT
    widthDp < 840 -> HulkWindowWidthClass.MEDIUM
    else -> HulkWindowWidthClass.EXPANDED
}

fun classifyDeviceClass(
    isTelevisionDevice: Boolean,
    smallestWidthDp: Int,
    widthDp: Int,
): HulkDeviceClass = when {
    isTelevisionDevice -> HulkDeviceClass.TELEVISION
    smallestWidthDp >= 600 -> HulkDeviceClass.TABLET
    else -> HulkDeviceClass.MOBILE
}

fun selectNavigationType(
    deviceClass: HulkDeviceClass,
    windowWidthClass: HulkWindowWidthClass,
): HulkNavigationType = when {
    deviceClass == HulkDeviceClass.TELEVISION -> HulkNavigationType.RAIL
    deviceClass == HulkDeviceClass.TABLET && windowWidthClass == HulkWindowWidthClass.EXPANDED -> HulkNavigationType.RAIL
    else -> HulkNavigationType.TOP_BAR
}

fun shouldShowFocusHighlights(
    deviceClass: HulkDeviceClass,
    inputMode: HulkInputMode,
): Boolean = deviceClass == HulkDeviceClass.TELEVISION || inputMode != HulkInputMode.TOUCH


// ---------------------------------------------------------------------------
// Horizon Gold V6 additive adaptive contract (P01). Legacy classifications above
// remain unchanged for unported callers; V6 migrated surfaces read these helpers.
// ---------------------------------------------------------------------------

enum class V6WindowBucket {
    COMPACT_SMALL,
    COMPACT,
    COMPACT_WIDE,
    COMPACT_LARGE,
    MEDIUM_SMALL,
    MEDIUM,
    EXPANDED,
    WIDE,
    SHORT,
    TV,
}

fun v6DesignUnitDp(
    widthDp: Float,
    heightDp: Float,
    isTelevision: Boolean,
    compactTouch: Boolean = true,
): Float {
    val w = widthDp.coerceAtLeast(1f)
    val h = heightDp.coerceAtLeast(1f)
    return when {
        isTelevision -> (minOf(w / 90f, h / 47f)).coerceIn(11f, 46f)
        compactTouch -> (minOf(w, h) / 26f).coerceIn(12.9f, 15.2f)
        else -> (w / 73f).coerceIn(13.3f, 17f)
    }
}

fun v6WindowBucket(widthDp: Float, heightDp: Float, isTelevision: Boolean = false): V6WindowBucket {
    val w = widthDp.coerceAtLeast(1f)
    val h = heightDp.coerceAtLeast(1f)
    return when {
        isTelevision -> V6WindowBucket.TV
        h < 500f && w < 1000f -> V6WindowBucket.SHORT
        w < 320f -> V6WindowBucket.COMPACT_SMALL
        w < 360f -> V6WindowBucket.COMPACT
        w < 376f -> V6WindowBucket.COMPACT
        w < 460f -> V6WindowBucket.COMPACT_WIDE
        w < 600f -> V6WindowBucket.COMPACT_LARGE
        w < 720f -> V6WindowBucket.MEDIUM_SMALL
        w < 840f -> V6WindowBucket.MEDIUM
        w < 1060f -> V6WindowBucket.EXPANDED
        else -> V6WindowBucket.WIDE
    }
}

/** V6 editorial content cap for ordinary touch surfaces (video fills full window separately). */
fun v6EditorialWidthCapDp(widthDp: Float): Float =
    if (widthDp > 1440f) 1440f else widthDp

fun v6GridColumnCount(
    widthDp: Float,
    bucket: V6WindowBucket,
    fontScale: Float,
    hasCategoryPane: Boolean,
    categoryPaneDp: Float = 0f,
    openFold: Boolean = false,
    physicalPaneWidthDp: Float? = null,
): Int {
    val w = physicalPaneWidthDp ?: (widthDp - if (hasCategoryPane) categoryPaneDp else 0f)
    val largeFont = fontScale >= 1.5f
    return when (bucket) {
        V6WindowBucket.TV -> when {
            fontScale >= 2.0f -> 4
            fontScale >= 1.5f -> 5
            else -> 6
        }.coerceAtLeast(1)
        V6WindowBucket.COMPACT_SMALL -> 1
        V6WindowBucket.COMPACT -> {
            // 320–359 dp: two posters normally, one at F >= 200%; 360–375 dp keeps two.
            if (widthDp < 360f && fontScale >= 2.0f) 1 else 2
        }
        V6WindowBucket.COMPACT_WIDE -> 2
        V6WindowBucket.COMPACT_LARGE -> if (fontScale >= 1.5f) 2 else 3
        V6WindowBucket.MEDIUM_SMALL, V6WindowBucket.MEDIUM -> {
            val cell = if (largeFont) 175f else 135f
            val c = if (w >= 720f) 196f else 0f
            ((w - 40f - c) / cell).toInt().coerceIn(2, 7)
        }
        V6WindowBucket.EXPANDED, V6WindowBucket.WIDE -> {
            if (openFold) {
                val cell = if (largeFont) 175f else 135f
                ((w - 12f) / cell).toInt().coerceIn(1, 4)
            } else if (w < 600f) {
                val cell = if (largeFont) 175f else 135f
                ((w - 24f) / cell).toInt().coerceIn(2, 6)
            } else {
                val cell = if (largeFont) 175f else 135f
                ((w - 40f - 196f) / cell).toInt().coerceIn(2, 7)
            }
        }
        V6WindowBucket.SHORT -> {
            val cell = if (largeFont) 175f else 135f
            ((w - 24f) / cell).toInt().coerceIn(2, 6)
        }
    }
}

/** Actual-pane catalog grid columns for the V6 real screen (including Book left/right panes). */
fun v6CatalogGridColumnCount(
    paneWidthDp: Float,
    paneHeightDp: Float,
    fontScale: Float,
    isTelevision: Boolean,
    bookOrUnusualPane: Boolean = false,
): Int {
    if (isTelevision && !bookOrUnusualPane) {
        return when {
            fontScale >= 2.0f -> 4
            fontScale >= 1.5f -> 5
            else -> 6
        }
    }
    val w = paneWidthDp.coerceAtLeast(1f)
    val bucket = if (bookOrUnusualPane && w >= 720f) {
        V6WindowBucket.MEDIUM
    } else {
        v6WindowBucket(w, paneHeightDp.coerceAtLeast(1f), isTelevision = false)
    }
    return if (bucket == V6WindowBucket.EXPANDED || bucket == V6WindowBucket.WIDE) {
        v6GridColumnCount(w, bucket, fontScale, hasCategoryPane = false, openFold = bookOrUnusualPane)
    } else {
        v6GridColumnCount(w, bucket, fontScale, hasCategoryPane = false)
    }
}

/**
 * Columns for the active Movies/Series ContentGrid.
 *
 * Continuous windows classify against the V6 safe viewport W/H (so a header reducing the
 * measured grid height below 500dp cannot turn P320 x 568 at 200% into the SHORT bucket), while
 * cell fit is clamped against the measured grid constraints. Fold/Book/Tabletop panes keep
 * their measured actual-pane behavior.
 */
/**
 * Adaptive TV Movies/Series catalog column count derived from the accepted Home poster-card
 * width and the *measured* catalog grid width after the category pane, gaps and focus safety.
 * The natural column count and its immediate neighbors are compared by resulting cell width so
 * catalog cards stay closest to the accepted Home sizing instead of forcing six small columns.
 * Narrow/residual widths decrement safely and never go below the supplied minimum cell width.
 */
fun v6TvCatalogColumnCountForPreferredCardWidth(
    usableGridWidthDp: Float,
    spacingDp: Float,
    preferredCardWidthDp: Float,
    minCellWidthDp: Float = 100f,
): Int {
    val width = usableGridWidthDp.coerceAtLeast(1f)
    val spacing = spacingDp.coerceAtLeast(0f)
    val minimum = minCellWidthDp.coerceAtLeast(1f)
    val preferred = preferredCardWidthDp
        .takeIf { it.isFinite() && it > 0f }
        ?.coerceAtLeast(minimum)
        ?: minimum
    val maxFit = (((width + spacing) / (minimum + spacing)).toInt()).coerceAtLeast(1)
    val base = (((width + spacing) / (preferred + spacing)).toInt()).coerceIn(1, maxFit)
    fun cellWidth(columns: Int): Float =
        ((width - spacing * (columns - 1)) / columns).coerceAtLeast(0f)
    val candidates = ((base - 1)..(base + 1)).filter { it in 1..maxFit }
    return candidates.minWithOrNull(
        compareBy<Int> { abs(cellWidth(it) - preferred) }.thenBy { it },
    ) ?: base
}

fun v6ContentGridColumns(
    viewportWidthDp: Float,
    viewportHeightDp: Float,
    gridWidthDp: Float,
    gridHeightDp: Float,
    fontScale: Float,
    isTelevision: Boolean,
    paneConstrained: Boolean,
    horizontalPaddingDp: Float = 5f,
    horizontalSpacingDp: Float = 9f,
    minCellWidthDp: Float = 105f,
    preferredCardWidthDp: Float? = null,
): Int {
    if (paneConstrained) {
        return v6CatalogGridColumnCount(
            paneWidthDp = gridWidthDp,
            paneHeightDp = gridHeightDp,
            fontScale = fontScale,
            isTelevision = isTelevision,
            bookOrUnusualPane = true,
        )
    }
    val safeWidth = viewportWidthDp.coerceAtLeast(1f)
    val safeHeight = viewportHeightDp.coerceAtLeast(1f)
    val gridWidth = gridWidthDp.coerceAtLeast(1f)
    if (isTelevision) {
        val usableGridWidth = (gridWidth - horizontalPaddingDp * 2f).coerceAtLeast(1f)
        if (preferredCardWidthDp != null) {
            return v6TvCatalogColumnCountForPreferredCardWidth(
                usableGridWidthDp = usableGridWidth,
                spacingDp = horizontalSpacingDp,
                preferredCardWidthDp = preferredCardWidthDp,
                minCellWidthDp = minCellWidthDp,
            )
        }
        return v6TvPosterColumnCount(
            usableGridWidthDp = usableGridWidth,
            fontScale = fontScale,
            spacingDp = horizontalSpacingDp,
            minCellWidthDp = minCellWidthDp,
        )
    }
    val shortWindow = safeHeight < 500f && safeWidth < 1000f
    val fitCell = when {
        shortWindow || safeWidth < 600f -> if (fontScale >= 1.5f) 163f else 131f
        else -> if (fontScale >= 1.5f) 175f else 135f
    }
    val fitColumns = (
        (gridWidth - if (safeWidth < 600f) 24f else 40f).coerceAtLeast(1f) /
            fitCell.coerceAtLeast(1f)
        ).toInt().coerceAtLeast(1)
    val bucket = v6WindowBucket(safeWidth, safeHeight, isTelevision)
    val desired = when {
        shortWindow -> (
            ((safeWidth - 24f) / (if (fontScale >= 1.5f) 163f else 131f)).toInt()
            ).coerceIn(2, 6)
        safeWidth < 600f -> when {
            fontScale >= 2.0f && safeWidth < 360f -> 1
            safeWidth >= 460f && fontScale <= 1.25f -> 3
            else -> 2
        }
        else -> v6GridColumnCount(
            widthDp = safeWidth,
            bucket = bucket,
            fontScale = fontScale,
            hasCategoryPane = false,
            physicalPaneWidthDp = safeWidth,
        ).coerceIn(2, 7)
    }
    val availableCellWidth = (gridWidth - horizontalPaddingDp * 2f).coerceAtLeast(1f)
    val measuredFit = if (safeWidth < 600f) {
        (availableCellWidth / minCellWidthDp.coerceAtLeast(1f))
            .toInt().coerceAtLeast(1)
    } else if (shortWindow) {
        fitColumns
    } else {
        // Residual width after the persistent category pane must still be able to carry the
        // bucket's column count at the poster minimum, not at the pre-pane nominal cell.
        (availableCellWidth / minCellWidthDp.coerceAtLeast(1f))
            .toInt().coerceAtLeast(1)
    }
    return minOf(desired.coerceAtLeast(1), measuredFit.coerceAtLeast(1))
}

/**
 * V6 TV poster columns. Normal-scale TV targets six complete cards; a seventh column is allowed
 * only when the measured safe grid width can carry it at the comfortable complete-card width.
 * Enlarged text ceilings remain five at 150% and four at 200%, and every ceiling can decrement
 * when the actual measured grid cannot fit the cells.
 */
fun v6TvPosterColumnCount(
    usableGridWidthDp: Float,
    fontScale: Float,
    spacingDp: Float = 14f,
    minCellWidthDp: Float = 100f,
): Int {
    val width = usableGridWidthDp.coerceAtLeast(1f)
    val spacing = spacingDp.coerceAtLeast(0f)
    fun fit(cell: Float): Int = (
        (width + spacing) / (cell.coerceAtLeast(1f) + spacing)
        ).toInt().coerceAtLeast(1)
    return when {
        fontScale >= 2.0f -> minOf(4, fit(maxOf(minCellWidthDp, 135f)))
        fontScale >= 1.5f -> minOf(5, fit(maxOf(minCellWidthDp, 120f)))
        else -> {
            val sixFit = fit(minCellWidthDp)
            val sevenFit = fit(maxOf(minCellWidthDp, 128f))
            when {
                sevenFit >= 7 -> 7
                sixFit >= 6 -> 6
                else -> sixFit.coerceAtMost(6)
            }
        }
    }
}

enum class V6CategoryPaneMode { PERSISTENT, DRAWER }

/** V6 category-pane visibility rule on the real catalog screen. */
fun v6CategoryPaneMode(
    widthDp: Float,
    heightDp: Float,
    fontScale: Float,
    isTelevision: Boolean,
    hasBookSplit: Boolean = false,
): V6CategoryPaneMode = when {
    hasBookSplit -> V6CategoryPaneMode.PERSISTENT
    isTelevision -> V6CategoryPaneMode.PERSISTENT
    heightDp < 500f && widthDp < 1000f -> V6CategoryPaneMode.DRAWER
    widthDp < 600f -> V6CategoryPaneMode.DRAWER
    widthDp < 720f && fontScale >= 1.5f -> V6CategoryPaneMode.DRAWER
    else -> V6CategoryPaneMode.PERSISTENT
}

enum class V6HeaderUtilityPolicy { INLINE_ALL, SEARCH_AND_OVERFLOW }

/** Header overflow decision: keep Search + menu trigger when all utilities do not fit. */
fun v6HeaderUtilityPolicy(
    availableWidthDp: Float,
    primaryWidthsDp: List<Float>,
    utilityWidthsDp: List<Float>,
    markWidthDp: Float,
    gapDp: Float,
): V6HeaderUtilityPolicy {
    val count = primaryWidthsDp.size + utilityWidthsDp.size + 1
    val total = primaryWidthsDp.sum() + utilityWidthsDp.sum() + markWidthDp + gapDp * (count - 1).coerceAtLeast(0)
    return if (total <= availableWidthDp) V6HeaderUtilityPolicy.INLINE_ALL
    else V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW
}

data class V6HeaderFit(
    val policy: V6HeaderUtilityPolicy,
    val tabsFitComplete: Boolean,
)

/**
 * Measured shell-header fit from actual tab label widths, the real mark width and the real
 * touch-target widths/gaps of the inline utility group. INLINE_ALL is kept only when every tab
 * and every utility fits completely; otherwise secondary utilities collapse into the existing
 * overflow menu so the complete tabs stay visible. [V6HeaderFit.tabsFitComplete] is false when
 * even the collapsed header cannot fit all tabs and the tab row must scroll.
 */
fun v6HeaderUtilityPolicy(
    availableWidthDp: Float,
    markWidthDp: Float,
    brandGapDp: Float,
    tabWidthsDp: List<Float>,
    tabGapDp: Float,
    inlineUtilityWidthsDp: List<Float>,
    overflowUtilityWidthsDp: List<Float>,
    utilityGapDp: Float,
): V6HeaderFit {
    fun groupWidth(widths: List<Float>, gap: Float): Float =
        if (widths.isEmpty()) 0f else widths.sum() + gap * (widths.size - 1)
    val tabsPrefix = markWidthDp +
        (if (tabWidthsDp.isEmpty()) 0f else brandGapDp + groupWidth(tabWidthsDp, tabGapDp))
    val inlineTotal = tabsPrefix + groupWidth(inlineUtilityWidthsDp, utilityGapDp)
    if (inlineTotal <= availableWidthDp) {
        return V6HeaderFit(V6HeaderUtilityPolicy.INLINE_ALL, tabsFitComplete = true)
    }
    val collapsedTotal = tabsPrefix + groupWidth(overflowUtilityWidthsDp, utilityGapDp)
    return V6HeaderFit(
        policy = V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW,
        tabsFitComplete = collapsedTotal <= availableWidthDp,
    )
}

/**
 * Minimal horizontal scroll offset that keeps [targetIndex] completely inside [viewportPx] in
 * start-distance coordinates (first tab at 0, measured tab widths plus gaps). Used by the shell
 * header when genuine tab scrolling is required and by pure JVM regressions.
 */
fun v6TabRevealScrollTargetPx(
    tabWidthsPx: List<Float>,
    tabGapPx: Float,
    viewportPx: Float,
    currentScrollPx: Float,
    maxScrollPx: Int,
    targetIndex: Int,
): Int {
    val currentInt = currentScrollPx.roundToInt().coerceIn(0, maxOf(0, maxScrollPx))
    if (targetIndex !in tabWidthsPx.indices || viewportPx <= 0f || maxScrollPx <= 0) return currentInt
    var startPx = 0f
    for (index in 0 until targetIndex) {
        startPx += tabWidthsPx[index] + tabGapPx
    }
    val endPx = startPx + tabWidthsPx[targetIndex]
    val desiredPx = when {
        startPx < currentScrollPx -> startPx
        endPx > currentScrollPx + viewportPx -> endPx - viewportPx
        else -> currentScrollPx
    }
    return desiredPx.roundToInt().coerceIn(0, maxScrollPx)
}

/**
 * Compact/short window classification for the design unit. Short landscape handsets use the
 * compact touch unit even when their width crosses 600 dp; tablets and foldables use the
 * larger-touch formula.
 */
fun v6CompactTouchWindow(widthDp: Float, heightDp: Float): Boolean =
    widthDp < 600f || (heightDp < 500f && widthDp < 1000f)

@Immutable
data class V6PaneRect(
    val leftDp: Float,
    val topDp: Float,
    val rightDp: Float,
    val bottomDp: Float,
) {
    val widthDp: Float get() = (rightDp - leftDp).coerceAtLeast(0f)
    val heightDp: Float get() = (bottomDp - topDp).coerceAtLeast(0f)
    val areaDp: Float get() = widthDp * heightDp
}

enum class V6ScreenPaneMode { CONTINUOUS, BOOK_SPLIT, TABLETOP_STACK, SINGLE_LARGEST }

@Immutable
data class V6ScreenPanePlan(
    val mode: V6ScreenPaneMode,
    val primary: V6PaneRect,
    val secondary: V6PaneRect? = null,
    val fallbackReason: String? = null,
)

/**
 * Resolves actual local safe pane bounds for Home / Movies / Series from real separating/occluding
 * feature bounds, translated into the screen root's window coordinates and clipped to its bounds.
 * No feature or non-separating metadata returns the safe continuous viewport. Unequal panes are
 * measured independently; if a split pane cannot support the content minimum, the largest actual
 * safe pane becomes the single fallback pane instead of crossing the hinge.
 */
/**
 * Pure local pane resolver in physical pixels. [rootBoundsPx] uses the same window pixel
 * coordinates as [paneBoundsPx] (Compose boundsInWindow); output rectangles are dp relative to
 * the screen root. Continuous fallback uses the root's own bounds when available.
 */
fun v6LocalPanePlan(
    paneBoundsPx: List<Rect>,
    rootBoundsPx: Rect,
    density: Float,
    posture: V6WindowPosture,
    hasSeparatingFeature: Boolean,
    fallbackWidthDp: Float,
    fallbackHeightDp: Float,
    minPrimaryWidthDp: Float = 220f,
    minSecondaryWidthDp: Float = 200f,
    minPrimaryHeightDp: Float = 200f,
    minSecondaryHeightDp: Float = 96f,
): V6ScreenPanePlan {
    val d = density.coerceAtLeast(0.1f)
    val rootWidthDp = if (rootBoundsPx.width > 1f) rootBoundsPx.width / d else fallbackWidthDp.coerceAtLeast(1f)
    val rootHeightDp = if (rootBoundsPx.height > 1f) rootBoundsPx.height / d else fallbackHeightDp.coerceAtLeast(1f)
    val continuous = V6PaneRect(0f, 0f, rootWidthDp, rootHeightDp)
    if (!hasSeparatingFeature || posture == V6WindowPosture.CONTINUOUS || posture == V6WindowPosture.FLAT || paneBoundsPx.isEmpty()) {
        return V6ScreenPanePlan(V6ScreenPaneMode.CONTINUOUS, continuous, null, "continuous_safe_viewport")
    }
    val rootWindow = if (rootBoundsPx.width > 1f && rootBoundsPx.height > 1f) {
        rootBoundsPx
    } else {
        Rect(0f, 0f, fallbackWidthDp * d, fallbackHeightDp * d)
    }
    val rootLocalDp = Rect(0f, 0f, rootWindow.width / d, rootWindow.height / d)
    val localPanes = paneBoundsPx.mapNotNull { pane ->
        val leftPx = maxOf(pane.left, rootWindow.left) - rootWindow.left
        val topPx = maxOf(pane.top, rootWindow.top) - rootWindow.top
        val rightPx = minOf(pane.right, rootWindow.right) - rootWindow.left
        val bottomPx = minOf(pane.bottom, rootWindow.bottom) - rootWindow.top
        if (rightPx <= leftPx + 1f || bottomPx <= topPx + 1f) return@mapNotNull null
        V6PaneRect(
            leftDp = (leftPx / d).coerceIn(0f, rootLocalDp.right),
            topDp = (topPx / d).coerceIn(0f, rootLocalDp.bottom),
            rightDp = (rightPx / d).coerceIn(0f, rootLocalDp.right),
            bottomDp = (bottomPx / d).coerceIn(0f, rootLocalDp.bottom),
        )
    }.filter { it.widthDp >= 1f && it.heightDp >= 1f }
    if (localPanes.isEmpty()) {
        return V6ScreenPanePlan(V6ScreenPaneMode.CONTINUOUS, continuous, null, "panes_clipped_to_root")
    }
    if (localPanes.size == 1) {
        // Clipping to the screen root can leave one usable safe pane; retain its actual bounds
        // instead of discarding it and falling back to the full continuous viewport.
        return V6ScreenPanePlan(
            V6ScreenPaneMode.SINGLE_LARGEST,
            localPanes.first(),
            null,
            "single_safe_pane_retained",
        )
    }
    val vertical = posture == V6WindowPosture.HALF_OPENED_VERTICAL || posture == V6WindowPosture.OCCLUDED
    val sortedByStart = localPanes.sortedBy { if (vertical) it.leftDp else it.topDp }
    val first = sortedByStart.first()
    val last = sortedByStart.last()
    if (vertical) {
        val right = last // physical right; RTL start is right for book categories/feature
        val left = first
        if (right.widthDp >= minPrimaryWidthDp && left.widthDp >= minSecondaryWidthDp) {
            return V6ScreenPanePlan(V6ScreenPaneMode.BOOK_SPLIT, right, left, null)
        }
        val largest = localPanes.maxByOrNull { it.areaDp } ?: continuous
        return V6ScreenPanePlan(V6ScreenPaneMode.SINGLE_LARGEST, largest, null, "unequal_pane_below_minimum")
    }
    val lower = last
    val upper = first
    if (lower.heightDp >= minPrimaryHeightDp && upper.heightDp >= minSecondaryHeightDp) {
        return V6ScreenPanePlan(V6ScreenPaneMode.TABLETOP_STACK, lower, upper, null)
    }
    val largest = localPanes.maxByOrNull { it.areaDp } ?: continuous
    return V6ScreenPanePlan(V6ScreenPaneMode.SINGLE_LARGEST, largest, null, "tabletop_pane_below_minimum")
}

@Immutable
data class V6SafeInsets(
    val leftDp: Float,
    val topDp: Float,
    val rightDp: Float,
    val bottomDp: Float,
    val imeBottomDp: Float,
) {
    val effectiveBottomDp: Float get() = maxOf(bottomDp, imeBottomDp)
}

/** Union IME bottom with system bottom inset by taking the larger value, never adding twice. */
fun v6UnionInsets(
    leftDp: Float,
    topDp: Float,
    rightDp: Float,
    bottomDp: Float,
    imeBottomDp: Float,
): V6SafeInsets = V6SafeInsets(
    leftDp = leftDp.coerceAtLeast(0f),
    topDp = topDp.coerceAtLeast(0f),
    rightDp = rightDp.coerceAtLeast(0f),
    bottomDp = bottomDp.coerceAtLeast(0f),
    imeBottomDp = imeBottomDp.coerceAtLeast(0f),
)

@Immutable
data class V6AdaptiveMetrics(
    val widthDp: Float,
    val heightDp: Float,
    val usableWidthDp: Float,
    val usableHeightDp: Float,
    val unitDp: Float,
    val bucket: V6WindowBucket,
    val insets: V6SafeInsets,
    val fontScale: Float,
    val isTelevision: Boolean,
    val posture: V6WindowPosture = V6WindowPosture.CONTINUOUS,
    val hasFeatureData: Boolean = false,
    val hasSeparatingFeature: Boolean = false,
    val paneBoundsPx: List<Rect> = emptyList(),
) {
    val unit: Dp get() = unitDp.dp
    val editorialWidthCapDp: Float get() = v6EditorialWidthCapDp(usableWidthDp)
}

val LocalV6AdaptiveMetrics = staticCompositionLocalOf {
    V6AdaptiveMetrics(
        widthDp = 360f,
        heightDp = 640f,
        usableWidthDp = 360f,
        usableHeightDp = 640f,
        unitDp = 13.3f,
        bucket = V6WindowBucket.COMPACT_WIDE,
        insets = V6SafeInsets(0f, 0f, 0f, 0f, 0f),
        fontScale = 1f,
        isTelevision = false,
    )
}

@Composable
fun rememberV6AdaptiveMetrics(
    isTelevisionDevice: Boolean,
    compactTouch: Boolean? = null,
): V6AdaptiveMetrics {
    val windowSize = LocalWindowInfo.current.containerDpSize
    val density = LocalDensity.current
    val safe = WindowInsets.safeDrawing
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val insets = v6UnionInsets(
        leftDp = with(density) { safe.getLeft(this, LayoutDirection.Ltr).toDp().value },
        topDp = with(density) { safe.getTop(this).toDp().value },
        rightDp = with(density) { safe.getRight(this, LayoutDirection.Ltr).toDp().value },
        bottomDp = with(density) { safe.getBottom(this).toDp().value },
        imeBottomDp = if (imeVisible) with(density) { WindowInsets.ime.getBottom(this).toDp().value } else 0f,
    )
    val width = windowSize.width.value.coerceAtLeast(1f)
    val height = windowSize.height.value.coerceAtLeast(1f)
    val posture = rememberWindowPostureState()
    val usableW = (width - insets.leftDp - insets.rightDp).coerceAtLeast(1f)
    val usableH = (height - insets.topDp - insets.effectiveBottomDp).coerceAtLeast(1f)
    val compact = compactTouch ?: v6CompactTouchWindow(usableW, usableH)
    val unit = v6DesignUnitDp(usableW, usableH, isTelevisionDevice, compact)
    return V6AdaptiveMetrics(
        widthDp = width,
        heightDp = height,
        usableWidthDp = usableW,
        usableHeightDp = usableH,
        unitDp = unit,
        bucket = v6WindowBucket(usableW, usableH, isTelevisionDevice),
        insets = insets,
        fontScale = density.fontScale,
        isTelevision = isTelevisionDevice,
        posture = posture.posture,
        hasFeatureData = posture.hasFeatureData,
        hasSeparatingFeature = posture.features.any { it.separatingOrOccluding },
        paneBoundsPx = posture.panesPx,
    )
}
