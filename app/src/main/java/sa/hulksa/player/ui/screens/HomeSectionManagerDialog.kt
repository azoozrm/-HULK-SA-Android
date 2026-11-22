package sa.hulksa.player.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.withTimeoutOrNull
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.theme.LocalHulkColors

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
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val commitOrder by rememberUpdatedState(onCommitOrder)
    val committedKeys = remember(rows) { normalizeHomeSectionOrder(rows.map(HomeSectionRow::key)) }
    val orderDraft = remember { HomeSectionOrderDraft(committedKeys) }
    var movingKey by remember { mutableStateOf<String?>(null) }
    var remoteMoving by remember { mutableStateOf(false) }
    var dragActive by remember { mutableStateOf(false) }
    var backSequenceConsumed by remember { mutableStateOf(false) }
    var dragPointerY by remember { mutableFloatStateOf(Float.NaN) }
    var listWindowBounds by remember { mutableStateOf<Rect?>(null) }
    val displayKeys = orderDraft.displayKeys
    val rowsByKey = remember(rows) { rows.associateBy(HomeSectionRow::key) }
    val displayRows = remember(displayKeys, rowsByKey) {
        displayKeys.mapNotNull(rowsByKey::get)
    }
    val rowFocusRequesters = remember(rows) {
        rows.associate { it.key to FocusRequester() }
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
        orderDraft.cancel()
        finishMove()
    }

    fun commitMove() {
        val committed = orderDraft.commit() ?: return
        finishMove()
        commitOrder(committed)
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
    // A remote move keeps the moved row attached, revealed and focused after each step.
    LaunchedEffect(displayKeys, movingKey, remoteMoving) {
        val key = movingKey ?: return@LaunchedEffect
        if (!remoteMoving) return@LaunchedEffect
        val index = displayKeys.indexOf(key)
        if (index < 0) return@LaunchedEffect
        if (listState.layoutInfo.visibleItemsInfo.none { it.index == index }) {
            listState.scrollToItem(index)
            withFrameNanos { }
            runCatching { rowFocusRequesters[key]?.requestFocus() }
        }
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { initialFocusRequester.requestFocus() }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val dialogWidth = if (adaptiveUi.isTelevision) {
                (maxWidth * 0.42f).coerceIn(340.dp, 520.dp)
            } else {
                (maxWidth * 0.92f).coerceIn(280.dp, 520.dp)
            }
            val dialogHeight = (maxHeight * 0.86f).coerceAtLeast(200.dp)
            val shape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .width(dialogWidth)
                    .heightIn(max = dialogHeight)
                    .clip(shape)
                    .background(colors.surface)
                    .border(1.dp, colors.line, shape)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .onPreviewKeyEvent { event ->
                        // While moving, consume the complete BACK sequence: the first press cancels
                        // the draft, keeps the manager open and its release can never close it.
                        val isBack =
                            event.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_BACK
                        if (isBack && (movingKey != null || backSequenceConsumed)) {
                            if (event.type == KeyEventType.KeyDown) {
                                if (movingKey != null) cancelMove()
                                backSequenceConsumed = true
                            } else if (event.type == KeyEventType.KeyUp) {
                                backSequenceConsumed = false
                            }
                            true
                        } else {
                            false
                        }
                    },
            ) {
                Text(
                    "ترتيب اقسام الرئيسية",
                    color = colors.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "الترتيب والاخفاء يطبقان على الرئيسية فقط",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(4.dp))
                if (adaptiveUi.isTelevision) {
                    Text(
                        "لترتيب الاقسام اضغط مطولا OK ، حرك بالسهمين لاعلى ولاسفل ، ثم اضغط OK للحفظ",
                        color = colors.textMuted,
                        fontSize = 9.sp,
                    )
                    Text(
                        "للالغاء اضغط BACK",
                        color = colors.textMuted,
                        fontSize = 9.sp,
                    )
                } else {
                    Text(
                        "لترتيب الاقسام اضغط مطولا على القسم ، اسحبه الى مكانه ، ثم افلته للحفظ",
                        color = colors.textMuted,
                        fontSize = 9.sp,
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .onGloballyPositioned { listWindowBounds = it.boundsInWindow() },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(displayRows, key = HomeSectionRow::key) { row ->
                        HomeSectionManagerRow(
                            sectionKey = row.key,
                            label = row.label,
                            hidden = row.hidden,
                            moving = movingKey == row.key,
                            onToggle = { if (movingKey == null) onToggle(row.key) },
                            onEnterMove = {
                                if (movingKey == null) {
                                    orderDraft.start()
                                    movingKey = row.key
                                    remoteMoving = true
                                }
                            },
                            onMoveUp = {
                                val index = orderDraft.displayKeys.indexOf(row.key)
                                if (index > 0) orderDraft.move(row.key, index - 1)
                            },
                            onMoveDown = {
                                val index = orderDraft.displayKeys.indexOf(row.key)
                                if (index in 0 until orderDraft.displayKeys.lastIndex) {
                                    orderDraft.move(row.key, index + 1)
                                }
                            },
                            onCommitMove = { commitMove() },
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
                Spacer(Modifier.height(10.dp))
                FocusButton(
                    "تم",
                    onClick = { if (movingKey == null) onDismiss() },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .then(
                            if (displayRows.isEmpty()) Modifier.focusRequester(initialFocusRequester)
                            else Modifier,
                        ),
                    compact = true,
                    scaleOnFocus = false,
                )
            }
        }
    }
}

@Composable
private fun HomeSectionManagerRow(
    sectionKey: String,
    label: String,
    hidden: Boolean,
    moving: Boolean,
    onToggle: () -> Unit,
    onEnterMove: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onCommitMove: () -> Unit,
    onDragStart: (Float) -> Unit,
    onDragMove: (Float) -> Unit,
    onDrop: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    var longPressConsumed by remember(sectionKey) { mutableStateOf(false) }
    val rowTopWindow = remember { mutableFloatStateOf(0f) }
    val currentOnToggle by rememberUpdatedState(onToggle)
    val currentOnEnterMove by rememberUpdatedState(onEnterMove)
    val currentOnMoveUp by rememberUpdatedState(onMoveUp)
    val currentOnMoveDown by rememberUpdatedState(onMoveDown)
    val currentOnCommitMove by rememberUpdatedState(onCommitMove)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    moving -> colors.gold.copy(alpha = .20f)
                    hidden -> Color(0xFF10110D)
                    else -> Color(0xFF181914)
                },
            )
            .border(
                width = if (showFocused) 2.dp else 1.dp,
                color = when {
                    showFocused -> colors.goldBright
                    moving -> colors.gold.copy(alpha = .45f)
                    else -> Color.White.copy(alpha = .07f)
                },
                shape = shape,
            )
            .then(
                if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
            )
            .onGloballyPositioned { coordinates ->
                rowTopWindow.floatValue = coordinates.boundsInWindow().top
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { event ->
                val selectKey = event.key == Key.Enter || event.key == Key.DirectionCenter
                when {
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
                        event.key == Key.DirectionUp -> {
                            if (event.type == KeyEventType.KeyUp) currentOnMoveUp()
                            true
                        }
                        event.key == Key.DirectionDown -> {
                            if (event.type == KeyEventType.KeyUp) currentOnMoveDown()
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
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label,
            color = if (hidden) colors.textMuted else colors.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = Int.MAX_VALUE,
            overflow = TextOverflow.Clip,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = if (hidden) "مخفية" else "ظاهرة",
            tint = if (hidden) colors.textMuted else colors.goldBright,
            modifier = Modifier.size(18.dp),
        )
        Icon(
            imageVector = Icons.Rounded.DragHandle,
            contentDescription = "اسحب للترتيب",
            tint = if (moving) colors.goldBright else colors.textMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}
