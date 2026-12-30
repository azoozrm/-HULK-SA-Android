package sa.hulksa.player.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import sa.hulksa.player.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.HorizonGoldV6Surfaces
import sa.hulksa.player.ui.theme.NeoNeutralSurfaces

/** Bounded frames used to reveal and refocus the moving row after one remote step. */
private const val MOVING_ROW_REVEAL_ATTEMPTS = 3

/** Reference TV Home manager shows six complete rows when the measured geometry allows. */
internal const val HOME_SECTION_MANAGER_REFERENCE_VISIBLE_ROWS = 6

internal fun homeSectionManagerPanelVerticalPaddingDp(unitDp: Float): Float =
    ((unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f) * 0.45f).coerceIn(5f, 14f)

internal fun homeSectionManagerRowVerticalPaddingDp(unitDp: Float): Float =
    ((unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f) * 0.62f).coerceIn(7f, 14f)

internal fun homeSectionManagerRowSpacingDp(unitDp: Float): Float =
    ((unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f) * 0.45f).coerceIn(4f, 10f)

/** Persistent clearance kept between the measured list viewport and the fixed hint footer. */
internal fun homeSectionManagerListClearanceDp(unitDp: Float): Float =
    ((unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f) * 0.5f).coerceIn(5f, 10f)

/**
 * Number of complete rows that fit inside the real list area using the measured complete row
 * height and spacing, always reserving [clearanceDp] before the footer divider. Always returns at
 * least one row so extreme text scales keep a readable, scrollable viewport.
 */
internal fun homeSectionManagerVisibleRowCount(
    availableHeightDp: Float,
    rowHeightDp: Float,
    rowSpacingDp: Float,
    clearanceDp: Float,
): Int {
    if (
        !availableHeightDp.isFinite() || !rowHeightDp.isFinite() || !rowSpacingDp.isFinite() ||
        !clearanceDp.isFinite() || availableHeightDp <= 0f || rowHeightDp <= 0f
    ) {
        return 1
    }
    val spacing = rowSpacingDp.coerceAtLeast(0f)
    val usable = availableHeightDp - clearanceDp.coerceAtLeast(0f)
    if (usable <= 0f) return 1
    return (((usable + spacing) / (rowHeightDp + spacing)).toInt()).coerceAtLeast(1)
}

/** Exact viewport height for the complete row count selected by [homeSectionManagerVisibleRowCount]. */
internal fun homeSectionManagerViewportHeightDp(
    availableHeightDp: Float,
    rowHeightDp: Float,
    rowSpacingDp: Float,
    clearanceDp: Float,
): Float {
    if (
        !availableHeightDp.isFinite() || !rowHeightDp.isFinite() || !rowSpacingDp.isFinite() ||
        !clearanceDp.isFinite() || availableHeightDp <= 0f || rowHeightDp <= 0f
    ) {
        return availableHeightDp.coerceAtLeast(1f)
    }
    val spacing = rowSpacingDp.coerceAtLeast(0f)
    val rows = homeSectionManagerVisibleRowCount(
        availableHeightDp = availableHeightDp,
        rowHeightDp = rowHeightDp,
        rowSpacingDp = spacing,
        clearanceDp = clearanceDp,
    )
    val exact = rows * rowHeightDp + (rows - 1) * spacing
    return exact.coerceAtMost(availableHeightDp.coerceAtLeast(1f))
}

/**
 * TV-only Home section manager panel geometry. The previous TV panel used 31 U width and the full
 * remaining safe height (`maxHeight.coerceAtLeast(200.dp)`), which covered almost the whole TV
 * viewport. The adaptive panel now uses a measured viewport fraction bounded by the existing
 * design-unit tokens (always smaller than 31 U) and reserves top/bottom space matching the real
 * TV shell header height plus a small breathing gap, so the panel stays vertically balanced below
 * the header while long rows scroll inside its LazyColumn.
 */
internal fun homeSectionManagerTvPanelWidthDp(
    usableWidthDp: Float,
    unitDp: Float,
): Float {
    val width = usableWidthDp.takeIf { it.isFinite() && it > 0f } ?: 1f
    val unit = unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f
    return (width * 0.28f).coerceIn(unit * 18f, unit * 26f)
}

internal fun homeSectionManagerTvVerticalMarginDp(
    unitDp: Float,
    screenWidthDp: Int,
    screenHeightDp: Int,
    usableWidthDp: Float,
    usableHeightDp: Float,
    fontScale: Float = 1f,
): Float {
    val unit = unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f
    val scale = fontScale.takeIf { it.isFinite() && it > 0f } ?: 1f
    val headerSpec = sa.hulksa.player.ui.adaptive.astraHeaderSpec(
        usableWidthDp = usableWidthDp,
        usableHeightDp = usableHeightDp,
        isTelevision = true,
        hasFeatureData = false,
    )
    val safeVertical = tvPageSafeInsets(screenWidthDp, screenHeightDp).verticalDp
    val headerVerticalPadding = sa.hulksa.player.ui.adaptive.astraAppliedInset(
        ((headerSpec.heightU - headerSpec.markSizeU).coerceAtLeast(0.4f) * 0.5f * unit),
        safeVertical,
    )
    val markPlusPaddingDp = headerSpec.markSizeU * unit + headerVerticalPadding * 2f
    // Enlarged system fonts grow the header tab text beyond the 4.9 U mark on compact TV windows
    // (only the 9dp compact button padding + measured line box matters); keep the measured header
    // clearance truthful so the manager never overlaps the rendered shell header at 125-200%.
    val railLabelSizeSp = sa.hulksa.player.ui.adaptive.tvPremiumWindowPolicy(
        screenWidthDp = screenWidthDp,
        screenHeightDp = screenHeightDp,
    ).railLabelSizeSp
    val tabContentHeightDp = railLabelSizeSp * scale * 1.65f + 18f
    val fontScaledHeaderDp = maxOf(headerSpec.markSizeU * unit, tabContentHeightDp) +
        headerVerticalPadding * 2f
    val headerHeightDp = maxOf(markPlusPaddingDp, fontScaledHeaderDp)
    val baseMarginDp = (unit * 0.65f).coerceIn(8f, 18f)
    return maxOf(baseMarginDp, headerHeightDp + unit * 0.5f)
}

/**
 * Home-only ordering and hide/show manager.
 *
 * It deliberately mirrors the accepted Live Category Manager composition and interaction policy
 * while keeping an independent Home state owner and independent Home row identities.
 */
@Composable
internal fun HomeSectionManagerDialog(
    rows: List<HomeSectionRow>,
    onToggle: (String) -> Unit,
    onCommitOrder: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    // Width is reserved for BOTH hint modes before layout so entering reorder mode never changes
    // the centered panel dimensions; the wider complete strip stays on one horizontal line.
    val normalHintItems = remember { managementHintItems(isTv = true, moving = false, reorderEnabled = true) }
    val reorderHintItems = remember { managementHintItems(isTv = true, moving = true, reorderEnabled = true) }
    val measuredHintWidthDp = maxOf(
        rememberRemoteHintStripRequiredWidthDp(normalHintItems),
        rememberRemoteHintStripRequiredWidthDp(reorderHintItems),
    )
    val panelHorizontalPaddingDp = managementDialogHorizontalPaddingDp(
        unitDp = v6Metrics.unitDp,
        isTelevision = adaptiveUi.isTelevision,
    )
    val commitOrder by rememberUpdatedState(onCommitOrder)
    val committedKeys = remember(rows) { normalizeHomeSectionOrder(rows.map(HomeSectionRow::key)) }
    val orderDraft = remember { HomeSectionOrderDraft(committedKeys) }
    var movingKey by remember { mutableStateOf<String?>(null) }
    var remoteMoving by remember { mutableStateOf(false) }
    var dragActive by remember { mutableStateOf(false) }
    var backSequenceConsumed by remember { mutableStateOf(false) }
    var dragPointerY by remember { mutableFloatStateOf(Float.NaN) }
    var listWindowBounds by remember { mutableStateOf<Rect?>(null) }
    var focusedRowKey by remember { mutableStateOf<String?>(null) }
    var focusRestoreKey by remember { mutableStateOf<String?>(null) }
    val displayKeys = orderDraft.displayKeys
    val movingIndex = movingKey?.let { displayKeys.indexOf(it) } ?: -1
    val rowsByKey = remember(rows) { rows.associateBy(HomeSectionRow::key) }
    val displayRows = remember(displayKeys, rowsByKey) {
        displayKeys.mapNotNull(rowsByKey::get)
    }
    val rowKeys = remember(rows) { rows.map(HomeSectionRow::key) }
    val rowFocusRequesters = remember(rowKeys) {
        rowKeys.associateWith { FocusRequester() }
    }
    val listState = rememberLazyListState()
    val initialFocusRequester = remember { FocusRequester() }

    fun finishMove() {
        movingKey = null
        remoteMoving = false
        dragActive = false
        dragPointerY = Float.NaN
    }

    fun cancelMove() {
        val restoredKey = movingKey
        orderDraft.cancel()
        finishMove()
        // The committed order snaps back: bring the row the customer was moving back into view.
        if (restoredKey != null) focusRestoreKey = restoredKey
    }

    fun commitMove() {
        val committed = orderDraft.commit() ?: return
        finishMove()
        commitOrder(committed)
    }

    fun moveMovingRow(delta: Int) {
        val key = movingKey ?: return
        val keys = orderDraft.displayKeys
        val index = keys.indexOf(key)
        if (index < 0) return
        val target = index + delta
        if (target in keys.indices) orderDraft.move(key, target)
    }

    /**
     * Makes one stable row completely visible inside the list viewport and keeps focus on it.
     * The target is resolved by key, and a row that is laid out but clipped by either edge is
     * scrolled by the exact deficit instead of being left attached at the boundary. Each bounded
     * attempt re-measures the real layout, so a frame that still shows the previous order cannot
     * leave the row half-hidden, and focus is re-requested whenever it does not own the row.
     */
    suspend fun revealAndFocusRow(key: String) {
        repeat(MOVING_ROW_REVEAL_ATTEMPTS) {
            val index = orderDraft.displayKeys.indexOf(key)
            if (index < 0) return
            // Wait one real frame so the reordered draft has reached the LazyColumn layout, then
            // require the item at its NEW index before measuring/scrolling/focusing.
            withFrameNanos { }
            val targetIndex = orderDraft.displayKeys.indexOf(key)
            if (targetIndex < 0) return
            if (listState.layoutInfo.visibleItemsInfo.none { it.key == key && it.index == targetIndex }) {
                listState.scrollToItem(targetIndex)
                snapshotFlow {
                    val current = orderDraft.displayKeys.indexOf(key)
                    current >= 0 &&
                        listState.layoutInfo.visibleItemsInfo.any {
                            it.key == key && it.index == current
                        }
                }.first { it }
            }
            val delta = listState.movingRowRevealDelta(key)
            when {
                delta == null -> {
                    listState.scrollToItem(targetIndex)
                    snapshotFlow {
                        val current = orderDraft.displayKeys.indexOf(key)
                        current >= 0 &&
                            listState.layoutInfo.visibleItemsInfo.any {
                                it.key == key && it.index == current
                            }
                    }.first { it }
                }
                delta != 0 -> {
                    listState.scrollBy(delta.toFloat())
                    withFrameNanos { }
                }
            }
            withFrameNanos { }
            if (orderDraft.displayKeys.indexOf(key) < 0) return
            // Idempotent when the row already owns focus; recovers a row whose focus was dropped
            // while its item was clipped by the viewport.
            runCatching { rowFocusRequesters[key]?.requestFocus() }
            withFrameNanos { }
            if (
                listState.movingRowRevealDelta(key) == 0 &&
                focusedRowKey == key
            ) {
                return
            }
        }
    }

    val applyDragPointer: (Float) -> Unit = { pointerY ->
        dragPointerY = pointerY
        val currentMoving = movingKey
        val listRect = listWindowBounds
        if (currentMoving != null && listRect != null) {
            val laidOutRows = listState.layoutInfo.visibleItemsInfo.mapNotNull { item ->
                val key = item.key as? String ?: return@mapNotNull null
                LiveCategoryRowGeometry(key = key, offset = item.offset, size = item.size)
            }
            val hovered = liveCategoryDragTargetKey(laidOutRows, pointerY, listRect.top)
            if (hovered != null && hovered != currentMoving) {
                val targetIndex = orderDraft.displayKeys.indexOf(hovered)
                if (targetIndex >= 0) orderDraft.move(currentMoving, targetIndex)
            }
        }
    }
    // A changed committed model (refresh/scope reset) invalidates an obsolete draft; disposal too.
    LaunchedEffect(committedKeys) {
        orderDraft.reset(committedKeys)
        finishMove()
    }
    DisposableEffect(Unit) {
        onDispose {
            orderDraft.cancel()
            finishMove()
        }
    }
    // Phone drag edge auto-scroll: one bounded step per frame while the finger holds near an edge.
    LaunchedEffect(dragActive) {
        if (!dragActive) return@LaunchedEffect
        val edge = with(density) { 30.dp.toPx() }
        val step = with(density) { 8.dp.toPx() }
        while (dragActive) {
            val bounds = listWindowBounds
            val delta = when {
                bounds == null || !dragPointerY.isFinite() -> 0f
                dragPointerY < bounds.top + edge -> -step
                dragPointerY > bounds.bottom - edge -> step
                else -> 0f
            }
            if (delta != 0f) {
                listState.scrollBy(delta)
                applyDragPointer(dragPointerY)
            }
            withFrameNanos { }
        }
    }
    // A remote move keeps the moved row fully revealed and focused after each step.
    LaunchedEffect(displayKeys, movingKey, remoteMoving) {
        val key = movingKey ?: return@LaunchedEffect
        if (!remoteMoving) return@LaunchedEffect
        revealAndFocusRow(key)
    }
    // Cancelling the draft restores the committed order; reveal the row that was being moved.
    LaunchedEffect(focusRestoreKey, displayKeys) {
        val key = focusRestoreKey ?: return@LaunchedEffect
        revealAndFocusRow(key)
        focusRestoreKey = null
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { initialFocusRequester.requestFocus() }
    }
    val family = sa.hulksa.player.ui.adaptive.astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, adaptiveUi.isTelevision, v6Metrics.hasFeatureData,
    )
    val tvFamily = family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.TV
    val baseOuterMarginDp = managementDialogOuterMarginDp(v6Metrics.unitDp)
    val outerVerticalMarginDp = if (tvFamily) {
        homeSectionManagerTvVerticalMarginDp(
            unitDp = v6Metrics.unitDp,
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
            usableWidthDp = v6Metrics.usableWidthDp,
            usableHeightDp = v6Metrics.usableHeightDp,
            fontScale = v6Metrics.fontScale,
        )
    } else {
        baseOuterMarginDp
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(
                    horizontal = baseOuterMarginDp.dp,
                    vertical = outerVerticalMarginDp.dp,
                ),
            contentAlignment = if (tvFamily) Alignment.Center else AbsoluteAlignment.CenterRight,
        ) {
            val preferredWidth = (v6Metrics.unitDp * 31f).dp
            val sharedTvWidth = managementDialogTvWidthDp(
                usableWidthDp = v6Metrics.usableWidthDp,
                unitDp = v6Metrics.unitDp,
                availableSafeWidthDp = maxWidth.value,
                measuredHintStripWidthDp = measuredHintWidthDp,
                panelHorizontalPaddingDp = panelHorizontalPaddingDp,
            ).dp
            val dialogWidth = when {
                family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.PHONE -> maxWidth
                tvFamily -> minOf(maxWidth, sharedTvWidth)
                else -> minOf(maxWidth, preferredWidth)
            }
            val dialogHeight = maxHeight.coerceAtLeast(200.dp)
            val panelModifier = Modifier
                .width(dialogWidth)
                .height(dialogHeight)
            val shape = RoundedCornerShape((v6Metrics.unitDp * 1.85f).coerceIn(18f, 30f).dp)
            Column(
                modifier = panelModifier
                    .testTag("home-section-manager-panel")
                    .clip(shape)
                    // V6 sheet surface supersedes the legacy NeoNeutralSurfaces.modal paint.
                    .background(v6.sheet)
                    .border(1.dp, v6.rule, shape)
                    .padding(
                        horizontal = panelHorizontalPaddingDp.dp,
                        vertical = homeSectionManagerPanelVerticalPaddingDp(v6Metrics.unitDp).dp,
                    )
                    .onPreviewKeyEvent { event ->
                        // While moving, consume the complete BACK sequence: the first press cancels
                        // the draft, keeps the manager open and its release can never close it.
                        val isBack =
                            event.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_BACK
                        val movingNow = movingKey != null && remoteMoving
                        when {
                            isBack && (movingKey != null || backSequenceConsumed) -> {
                                if (event.type == KeyEventType.KeyDown) {
                                    if (movingKey != null) cancelMove()
                                    backSequenceConsumed = true
                                } else if (event.type == KeyEventType.KeyUp) {
                                    backSequenceConsumed = false
                                }
                                true
                            }
                            // One owner for remote movement: the draft row is moved here, so a
                            // transient focus loss can never strand or double-handle a direction.
                            movingNow && event.key == Key.DirectionUp -> {
                                if (event.type == KeyEventType.KeyUp) moveMovingRow(-1)
                                true
                            }
                            movingNow && event.key == Key.DirectionDown -> {
                                if (event.type == KeyEventType.KeyUp) moveMovingRow(1)
                                true
                            }
                            else -> false
                        }
                    },
            ) {
                ManagementDialogHeader(
                    title = "ادارة الرئيسية",
                    closeDescription = if (movingKey != null) "الغاء الترتيب" else "اغلاق",
                    onClose = {
                        if (movingKey != null) cancelMove() else onDismiss()
                    },
                    closeFocusRequester = if (displayRows.isEmpty()) initialFocusRequester else null,
                )
                if (displayRows.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("لا توجد اقسام", color = colors.textMuted, fontSize = 12.sp)
                    }
                } else {
                    CompositionLocalProvider(LocalBringIntoViewSpec provides HomeFeedBringIntoViewSpec) {
                    BoxWithConstraints(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                            .testTag("home-section-manager-list-area"),
                    ) {
                        val unit = v6Metrics.unitDp
                        val rowVerticalPaddingDp = homeSectionManagerRowVerticalPaddingDp(unit)
                        val rowSpacingDp = homeSectionManagerRowSpacingDp(unit)
                        val listClearanceDp = homeSectionManagerListClearanceDp(unit)
                        val rowHorizontalPaddingDp = (unit * 0.9f).coerceIn(12f, 20f)
                        val contentGapDp = (unit * 0.68f).coerceIn(8f, 14f)
                        val gripSizeDp = (unit * 1.25f).coerceIn(16f, 22f)
                        val eyeSizeDp = (unit * 1.35f).coerceIn(18f, 26f)
                        val textMeasurer = rememberTextMeasurer()
                        val baseTextStyle = LocalTextStyle.current
                        val labelStyle = baseTextStyle.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
                        )
                        val positionStyle = baseTextStyle.copy(
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        val rowHeightDp = remember(
                            displayRows,
                            maxWidth,
                            unit,
                            density.fontScale,
                            density.density,
                            labelStyle,
                            positionStyle,
                            textMeasurer,
                        ) {
                            val availableWidthPx = with(density) { maxWidth.roundToPx() }.coerceAtLeast(1)
                            val rowPaddingPx = with(density) { rowHorizontalPaddingDp.dp.roundToPx() }
                            val gapPx = with(density) { contentGapDp.dp.roundToPx() }
                            val gripPx = with(density) { gripSizeDp.dp.roundToPx() }
                            val eyePx = with(density) { eyeSizeDp.dp.roundToPx() }
                            val positionMeasured = textMeasurer.measure(
                                text = AnnotatedString("00"),
                                style = positionStyle,
                                maxLines = 1,
                                softWrap = false,
                            )
                            val labelMaxWidthPx = (
                                availableWidthPx - rowPaddingPx * 2 - gripPx -
                                    positionMeasured.size.width - eyePx - gapPx * 3
                                ).coerceAtLeast(1)
                            var maxContentHeightPx = maxOf(
                                gripPx,
                                eyePx,
                                positionMeasured.size.height,
                            )
                            for (row in displayRows) {
                                val measured = textMeasurer.measure(
                                    text = AnnotatedString(v6BidiIsolate(row.label)),
                                    style = labelStyle,
                                    maxLines = Int.MAX_VALUE,
                                    softWrap = true,
                                    constraints = Constraints(maxWidth = labelMaxWidthPx),
                                )
                                if (measured.size.height > maxContentHeightPx) {
                                    maxContentHeightPx = measured.size.height
                                }
                            }
                            val verticalPaddingPx = with(density) {
                                rowVerticalPaddingDp.dp.roundToPx()
                            }
                            with(density) {
                                (maxContentHeightPx + verticalPaddingPx * 2).toDp().value
                            }
                        }
                        // Compose rounds dp geometry to physical pixels; measure the viewport with
                        // the same rounded row/spacing/clearance values the layout actually uses so
                        // the last complete row can never be clipped by a sub-pixel remainder.
                        val rowHeightPx = with(density) { rowHeightDp.dp.roundToPx() }
                        val rowSpacingPx = with(density) { rowSpacingDp.dp.roundToPx() }
                        val clearancePx = with(density) { listClearanceDp.dp.roundToPx() }
                        val rowHeightEffectiveDp = with(density) { rowHeightPx.toDp().value }
                        val rowSpacingEffectiveDp = with(density) { rowSpacingPx.toDp().value }
                        val clearanceEffectiveDp = with(density) { clearancePx.toDp().value }
                        val availableHeightDp = maxHeight.value
                        val viewportHeightDp = homeSectionManagerViewportHeightDp(
                            availableHeightDp = availableHeightDp,
                            rowHeightDp = rowHeightEffectiveDp,
                            rowSpacingDp = rowSpacingEffectiveDp,
                            clearanceDp = clearanceEffectiveDp,
                        )
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(viewportHeightDp.dp)
                                .clipToBounds()
                                .testTag("home-section-manager-list")
                                .onGloballyPositioned { listWindowBounds = it.boundsInWindow() },
                            verticalArrangement = Arrangement.spacedBy(rowSpacingEffectiveDp.dp),
                        ) {
                            itemsIndexed(displayRows, key = { _, row -> row.key }) { index, row ->
                                HomeSectionManagerRow(
                                    sectionKey = row.key,
                                    positionLabel = (index + 1).toString().padStart(2, '0'),
                                    label = row.label,
                                    hidden = row.hidden,
                                    moving = movingKey == row.key,
                                    canMoveUp = movingKey == row.key && movingIndex > 0,
                                    canMoveDown = movingKey == row.key &&
                                        movingIndex in 0 until displayKeys.lastIndex,
                                    minHeight = rowHeightEffectiveDp.dp,
                                    rowHorizontalPaddingDp = rowHorizontalPaddingDp,
                                    contentGapDp = contentGapDp,
                                    rowVerticalPaddingDp = rowVerticalPaddingDp,
                                    onToggle = { if (movingKey == null) onToggle(row.key) },
                                    onEnterMove = {
                                        if (movingKey == null) {
                                            orderDraft.start()
                                            movingKey = row.key
                                            remoteMoving = true
                                        }
                                    },
                                    onCommitMove = { commitMove() },
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedRowKey = row.key
                                        } else if (focusedRowKey == row.key) {
                                            focusedRowKey = null
                                        }
                                    },
                                    onDragStart = { pointerY ->
                                        if (movingKey == null) {
                                            dragPointerY = pointerY
                                            orderDraft.start()
                                            movingKey = row.key
                                            remoteMoving = false
                                            dragActive = true
                                        }
                                    },
                                    onDragMove = applyDragPointer,
                                    onDrop = { commitMove() },
                                    onDragCancel = { cancelMove() },
                                    modifier = if (row.key == displayRows.firstOrNull()?.key) {
                                        Modifier.focusRequester(initialFocusRequester)
                                    } else {
                                        Modifier
                                    },
                                    focusRequester = rowFocusRequesters[row.key],
                                )
                            }
                        }
                    }
                    }
                }
                ManagementHintBar(
                    isTv = adaptiveUi.isTelevision,
                    moving = movingKey != null,
                    reorderEnabled = true,
                )
            }
        }
    }
}

@Composable
private fun HomeSectionManagerRow(
    sectionKey: String,
    positionLabel: String,
    label: String,
    hidden: Boolean,
    moving: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onToggle: () -> Unit,
    onEnterMove: () -> Unit,
    onCommitMove: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onDragStart: (Float) -> Unit,
    onDragMove: (Float) -> Unit,
    onDrop: () -> Unit,
    onDragCancel: () -> Unit,
    minHeight: Dp,
    rowHorizontalPaddingDp: Float,
    contentGapDp: Float,
    rowVerticalPaddingDp: Float,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    var longPressConsumed by remember(sectionKey) { mutableStateOf(false) }
    val rowTopWindow = remember { mutableFloatStateOf(0f) }
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnEnterMove by rememberUpdatedState(onEnterMove)
    val currentOnCommitMove by rememberUpdatedState(onCommitMove)
    val currentOnFocusChange by rememberUpdatedState(onFocusChange)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape((v6Metrics.unitDp * 0.8f).coerceIn(10f, 16f).dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home-section-manager-row-$sectionKey")
            .clip(shape)
            .background(if (moving) v6.selectedFocusFill else v6.raised)
            .v6FocusEdge(
                shape = shape,
                visible = showFocused,
                unitDp = v6Metrics.unitDp,
                isTelevision = adaptiveUi.isTelevision,
            )
            .border(
                width = if (showFocused) 0.dp else if (moving) 1.dp else 0.dp,
                color = when {
                    showFocused -> Color.Transparent
                    moving -> v6.action.copy(alpha = .62f)
                    else -> Color.Transparent
                },
                shape = shape,
            )
            .drawWithContent {
                drawContent()
                if (moving) {
                    val triangle = 5.dp.toPx()
                    val centerX = size.width / 2f
                    if (canMoveUp) {
                        drawPath(
                            Path().apply {
                                moveTo(centerX, 0f)
                                lineTo(centerX - triangle, triangle)
                                lineTo(centerX + triangle, triangle)
                                close()
                            },
                            v6.action,
                        )
                    }
                    if (canMoveDown) {
                        drawPath(
                            Path().apply {
                                moveTo(centerX, size.height)
                                lineTo(centerX - triangle, size.height - triangle)
                                lineTo(centerX + triangle, size.height - triangle)
                                close()
                            },
                            v6.action,
                        )
                    }
                }
            }
            .then(
                if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
            )
            .onGloballyPositioned { coordinates ->
                rowTopWindow.floatValue = coordinates.boundsInWindow().top
            }
            .onFocusChanged {
                focused = it.isFocused
                currentOnFocusChange(it.isFocused)
            }
            .focusable()
            .onPreviewKeyEvent { event ->
                val selectKey = event.key == Key.Enter || event.key == Key.DirectionCenter
                when {
                    // Direction keys are owned by the dialog while a draft is moving; the row only
                    // keeps the accepted commit gesture for its own move release.
                    moving -> when {
                        selectKey -> {
                            if (event.type == KeyEventType.KeyUp) {
                                if (longPressConsumed) {
                                    longPressConsumed = false
                                } else {
                                    currentOnCommitMove()
                                }
                            }
                            true
                        }
                        else -> false
                    }
                    selectKey && event.type == KeyEventType.KeyDown -> {
                        if (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) {
                            if (!longPressConsumed) {
                                longPressConsumed = true
                                currentOnEnterMove()
                            }
                        }
                        true
                    }
                    selectKey && event.type == KeyEventType.KeyUp -> {
                        if (!longPressConsumed) currentOnToggle()
                        longPressConsumed = false
                        true
                    }
                    else -> false
                }
            }
            .pointerInput(sectionKey) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // A real unconsumed quick release toggles once; a consumed/cancelled change
                    // never toggles, starts a drag or commits. Slop movement stays with scrolling.
                    var lastPosition = down.position
                    val resolvedEarly = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        var early = false
                        while (!early) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            when (
                                liveCategoryPreLongPressDecision(
                                    hasChange = change != null,
                                    pressed = change?.pressed ?: false,
                                    consumed = change?.isConsumed ?: false,
                                    movedBeyondSlop = change != null &&
                                        (change.position - down.position).getDistance() >
                                        viewConfiguration.touchSlop,
                                )
                            ) {
                                LiveCategoryGestureDecision.TOGGLE -> {
                                    currentOnToggle()
                                    early = true
                                }
                                LiveCategoryGestureDecision.CANCEL -> early = true
                                else -> if (change != null) lastPosition = change.position
                            }
                        }
                        true
                    }
                    if (resolvedEarly != null) return@awaitEachGesture
                    currentOnDragStart(rowTopWindow.floatValue + lastPosition.y)
                    var dropped = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            when (
                                liveCategoryDragDecision(
                                    hasChange = change != null,
                                    pressed = change?.pressed ?: false,
                                    consumed = change?.isConsumed ?: false,
                                )
                            ) {
                                LiveCategoryGestureDecision.DROP -> {
                                    currentOnDrop()
                                    dropped = true
                                    change?.consume()
                                    break
                                }
                                LiveCategoryGestureDecision.CANCEL -> break
                                else -> {
                                    currentOnDragMove(
                                        rowTopWindow.floatValue + (change?.position?.y ?: 0f),
                                    )
                                    change?.consume()
                                }
                            }
                        }
                    } finally {
                        if (!dropped) currentOnDragCancel()
                    }
                }
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                stateDescription = if (hidden) "مخفية" else "ظاهرة"
                if (!moving) {
                    onClick(label = if (hidden) "اظهار القسم" else "اخفاء القسم") {
                        currentOnToggle()
                        true
                    }
                }
            }
            .heightIn(min = minHeight)
            .padding(
                horizontal = rowHorizontalPaddingDp.dp,
                vertical = rowVerticalPaddingDp.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(contentGapDp.dp),
    ) {
        // V6 row anatomy: drag grip physical RIGHT, position number, flexible full label, eye LEFT.
        Icon(
            painter = painterResource(R.drawable.v6_ic_grip),
            contentDescription = "اسحب للترتيب",
            tint = if (moving) v6.action else v6.hint,
            modifier = Modifier.size((v6Metrics.unitDp * 1.25f).coerceIn(16f, 22f).dp),
        )
        Text(
            text = positionLabel,
            color = v6.hint,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        Text(
            text = v6BidiIsolate(label),
            color = if (hidden) v6.hint else v6.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = Int.MAX_VALUE,
            overflow = TextOverflow.Clip,
            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = painterResource(if (hidden) R.drawable.v6_ic_hide else R.drawable.v6_ic_view),
            contentDescription = if (hidden) "مخفية" else "ظاهرة",
            tint = if (hidden) v6.hint else v6.action,
            modifier = Modifier.size((v6Metrics.unitDp * 1.35f).coerceIn(18f, 26f).dp),
        )
    }
}

/** Current clipped delta for one row by stable key; null when it is not laid out at all. */
private fun LazyListState.movingRowRevealDelta(key: String): Int? {
    val layout = layoutInfo
    val visibleRows = layout.visibleItemsInfo.mapNotNull { item ->
        val itemKey = item.key as? String ?: return@mapNotNull null
        HomeSectionRowViewportItem(key = itemKey, offset = item.offset, size = item.size)
    }
    return homeSectionRevealScrollDelta(
        visibleRows = visibleRows,
        sectionKey = key,
        viewportStart = layout.viewportStartOffset,
        viewportEnd = layout.viewportEndOffset,
    )
}
