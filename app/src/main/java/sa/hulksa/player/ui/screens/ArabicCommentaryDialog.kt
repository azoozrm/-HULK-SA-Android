package sa.hulksa.player.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.window.DialogProperties
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.components.EntryNotice
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.components.HulkTextField
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.theme.LocalHulkColors

private enum class CommentaryPage { CONTROL, CHANNELS, SOURCES }

// One studio panel for every page: the window must never resize between source, sync and channel
// views. TV gets more room; phones stay within the safe drawing area.
private val CommentaryPanelWidthTv = 900.dp
private val CommentaryPanelWidthPhone = 620.dp
// The studio is a compact overlay: on a 1080p TV at 320 dpi the old 460 dp panel covered ~85% of
// the screen. 300 dp keeps the picture visible while the content scrolls when needed.
private val CommentaryPanelHeightTv = 300.dp
private val CommentaryPanelHeightPhone = 360.dp

@Composable
internal fun ArabicCommentaryDialog(
    projection: List<ArabicCommentaryFeed>?,
    pictureLoading: Boolean,
    state: ArabicCommentaryState,
    onSelectChannel: (ArabicCommentaryFeed) -> Unit,
    onSelectSource: (ArabicCommentaryCatalogSource) -> Unit,
    onStepSelected: (Long) -> Unit,
    onAdjust: (ArabicCommentarySymptom) -> Unit,
    onReset: () -> Unit,
    onReturnToOriginal: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalHulkColors.current
    val television = LocalAdaptiveUi.current.isTelevision
    var page by remember { mutableStateOf(CommentaryPage.CONTROL) }
    var returnFrom by remember { mutableStateOf<CommentaryPage?>(null) }
    val visiblePage = if (state.sessionAvailable) page else CommentaryPage.CONTROL
    var focusPending by remember(visiblePage, state.sessionAvailable) { mutableStateOf(true) }
    var closeFocusable by remember(visiblePage) { mutableStateOf(false) }
    LaunchedEffect(visiblePage) {
        repeat(12) { withFrameNanos { } }
        closeFocusable = true
    }
    val focusPlaced = {
        focusPending = false
        closeFocusable = true
        returnFrom = null
    }

    fun goBack() {
        if (visiblePage == CommentaryPage.CONTROL) {
            onDismiss()
        } else {
            returnFrom = visiblePage
            page = CommentaryPage.CONTROL
        }
    }

    Dialog(
        onDismissRequest = ::goBack,
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0.28f) }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(horizontal = if (television) 24.dp else 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val shape = RoundedCornerShape(16.dp)
                val panelWidth = if (television) CommentaryPanelWidthTv else CommentaryPanelWidthPhone
                val panelHeight = if (television) CommentaryPanelHeightTv else CommentaryPanelHeightPhone
                Column(
                    modifier = Modifier
                        .widthIn(max = panelWidth)
                        .fillMaxWidth()
                        .height(minOf(panelHeight, maxHeight))
                        .onPreviewKeyEvent { event ->
                            val key = event.nativeKeyEvent
                            when (key.keyCode) {
                                AndroidKeyEvent.KEYCODE_ESCAPE -> {
                                    if (event.type == KeyEventType.KeyDown && key.repeatCount == 0) goBack()
                                    true
                                }
                                AndroidKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                                AndroidKeyEvent.KEYCODE_MEDIA_PLAY,
                                AndroidKeyEvent.KEYCODE_MEDIA_PAUSE,
                                AndroidKeyEvent.KEYCODE_MEDIA_NEXT,
                                AndroidKeyEvent.KEYCODE_MEDIA_PREVIOUS,
                                AndroidKeyEvent.KEYCODE_MEDIA_REWIND,
                                AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
                                AndroidKeyEvent.KEYCODE_MEDIA_STOP,
                                AndroidKeyEvent.KEYCODE_CHANNEL_UP,
                                AndroidKeyEvent.KEYCODE_CHANNEL_DOWN,
                                -> true
                                else -> false
                            }
                        }
                        .clip(shape)
                        .background(colors.surfaceRaised)
                        .border(1.dp, colors.gold.copy(alpha = .48f), shape)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .focusGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            Modifier
                                .width(3.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(colors.gold),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "استوديو التعليق العربي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.goldBright,
                            )
                            CommentaryStatus(state, pictureLoading, compact = true)
                        }
                        FocusButton(
                            text = "اغلاق",
                            onClick = onDismiss,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .focusProperties { canFocus = closeFocusable },
                            primary = false,
                            compact = true,
                            outlined = true,
                            scaleOnFocus = false,
                        )
                    }
                    CommentaryDivider()

                    when (visiblePage) {
                        CommentaryPage.CONTROL -> {
                            val feed = state.feed
                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                CommentarySectionLabel("مصدر التعليق")
                                CommentaryShortcuts(
                                    projection = projection,
                                    activeFeed = feed?.key.takeIf { state.commentaryAudible },
                                    focusOriginal = focusPending && returnFrom == null,
                                    focusAll = focusPending && returnFrom == CommentaryPage.CHANNELS,
                                    onFocusPlaced = focusPlaced,
                                    onOriginal = onReturnToOriginal,
                                    onSelect = onSelectChannel,
                                    onAll = { page = CommentaryPage.CHANNELS },
                                )
                                CommentaryDivider()
                                CommentarySectionLabel("المزامنة")
                                CommentarySyncControls(
                                    state = state,
                                    onStepSelected = onStepSelected,
                                    onAdjust = onAdjust,
                                    onReset = onReset,
                                    onRetry = onRetry,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CommentaryFooterButton(
                                    "تغيير المصدر", { page = CommentaryPage.SOURCES },
                                    Modifier.weight(1f).commentaryEntryFocus(
                                        focusPending && returnFrom == CommentaryPage.SOURCES, focusPlaced,
                                    ),
                                )
                            }
                        }
                        CommentaryPage.CHANNELS -> {
                            CommentaryChannelPicker(
                                projection = projection,
                                state = state,
                                focusPending = focusPending,
                                onFocusPlaced = focusPlaced,
                                modifier = Modifier.weight(1f),
                                onSelect = { feed ->
                                    returnFrom = CommentaryPage.CHANNELS
                                    page = CommentaryPage.CONTROL
                                    onSelectChannel(feed)
                                },
                            )
                        }
                        CommentaryPage.SOURCES -> {
                            if (state.feed == null) CommentarySecondaryText("اختر قناة التعليق اولا")
                            state.feed?.let { feed ->
                                CommentarySourcePicker(
                                    feed = feed,
                                    selected = state.source,
                                    focusPending = focusPending,
                                    onFocusPlaced = focusPlaced,
                                    modifier = Modifier.weight(1f),
                                    onSelect = { source ->
                                        returnFrom = CommentaryPage.SOURCES
                                        page = CommentaryPage.CONTROL
                                        onSelectSource(source)
                                    },
                                )
                            }
                        }
                    }

                    if (visiblePage != CommentaryPage.CONTROL) {
                        CommentaryDivider()
                        CommentaryFooterButton(
                            text = "رجوع للتحكم",
                            onClick = ::goBack,
                            modifier = Modifier.fillMaxWidth().commentaryEntryFocus(
                                focusPending && visiblePage == CommentaryPage.SOURCES && state.feed == null,
                                focusPlaced,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentaryShortcuts(
    projection: List<ArabicCommentaryFeed>?,
    activeFeed: ArabicCommentaryFeedKey?,
    focusOriginal: Boolean,
    focusAll: Boolean,
    onFocusPlaced: () -> Unit,
    onOriginal: () -> Unit,
    onSelect: (ArabicCommentaryFeed) -> Unit,
    onAll: () -> Unit,
) {
    val shortcuts = remember(projection) { (1..4).associateWith { projection?.shortcut(it) } }
    val positions = (0..5).filter { it == 0 || it == 5 || projection == null || shortcuts[it] != null }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val slots = (maxWidth / 112.dp).toInt().coerceIn(1, 6)
        val width = (maxWidth - 4.dp * (slots - 1)) / slots
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            positions.chunked(slots).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (position in group) {
                        val cell = Modifier.width(width)
                        val feed = shortcuts[position]
                        when {
                            position == 0 -> CommentaryRow(
                                "الصوت الاصلي", onOriginal, cell.commentaryEntryFocus(focusOriginal, onFocusPlaced),
                                selectedOption = activeFeed == null,
                            )
                            position == 5 -> CommentaryRow(
                                "كل القنوات", onAll, cell.commentaryEntryFocus(focusAll, onFocusPlaced),
                                openChild = true,
                            )
                            feed != null -> CommentaryRow(
                                "beIN $position", { if (activeFeed != feed.key) onSelect(feed) },
                                cell, selectedOption = activeFeed == feed.key, numeric = true,
                            )
                            else -> Box(cell.heightIn(min = 48.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentarySyncControls(
    state: ArabicCommentaryState,
    onStepSelected: (Long) -> Unit,
    onAdjust: (ArabicCommentarySymptom) -> Unit,
    onReset: () -> Unit,
    onRetry: () -> Unit,
) {
    val colors = LocalHulkColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!state.sessionAvailable) {
            EntryNotice(message = "انتهت جلسة الحساب", compact = true)
            return@Column
        }

        if (state.feed == null) CommentarySecondaryText("اختر قناة التعليق اولا")
        if (state.phase == ArabicCommentaryPhase.ACTIVE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = delayNumber.replace(
                        arabicCommentaryDelaySummary(
                            delays = state.alignment.delays,
                            pictureRetained = state.alignment.needsReadjustment,
                        ),
                    ) { match -> "\u2066${match.value}\u2069" },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.goldBright,
                    maxLines = 1,
                )
                for (step in listOf(ARABIC_COMMENTARY_FINE_STEP_MS, ARABIC_COMMENTARY_COARSE_STEP_MS)) {
                    CommentaryRow(
                        title = arabicCommentaryStepLabel(step),
                        selectedOption = state.stepMs == step,
                        numeric = true,
                        modifier = Modifier.width(64.dp).heightIn(min = 36.dp),
                        onClick = { onStepSelected(step) },
                    )
                }
                CommentaryRow(
                    title = "تصفير",
                    icon = Icons.Rounded.Replay,
                    modifier = Modifier.width(86.dp).heightIn(min = 36.dp),
                    onClick = onReset,
                )
            }
            if (state.alignment.needsReadjustment) {
                CommentarySecondaryText("اعد ضبط التزامن عند الحاجة")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CommentaryRow(
                    title = "التعليق يسبق الصورة",
                    icon = Icons.Rounded.RecordVoiceOver,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                    onClick = { onAdjust(ArabicCommentarySymptom.COMMENTARY_EARLY) },
                )
                CommentaryRow(
                    title = "التعليق متاخر عن الصورة",
                    icon = Icons.Rounded.LiveTv,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                    onClick = { onAdjust(ArabicCommentarySymptom.COMMENTARY_LATE) },
                )
            }
        } else {
            if (state.alignment.hasPictureAdjustment) CommentaryAlignmentStatus(state.alignment)
            if (state.canRetry && (state.phase == ArabicCommentaryPhase.ERROR ||
                    state.phase == ArabicCommentaryPhase.INTERRUPTED)
            ) {
                CommentaryRow(
                    title = "اعادة المحاولة",
                    icon = Icons.Rounded.Refresh,
                    onClick = onRetry,
                )
            }
        }
    }
}

@Composable
private fun CommentarySectionLabel(text: String) {
    val colors = LocalHulkColors.current
    Text(
        text = text,
        color = colors.gold,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    )
}

@Composable
private fun CommentaryStatus(state: ArabicCommentaryState, pictureLoading: Boolean, compact: Boolean = false) {
    val colors = LocalHulkColors.current
    val status = when {
        !state.sessionAvailable -> "انتهت جلسة الحساب"
        state.phase == ArabicCommentaryPhase.ERROR -> null
        pictureLoading -> "جاري تحميل الصورة"
        state.phase == ArabicCommentaryPhase.INTERRUPTED -> if (compact) "التعليق متوقف" else state.message ?: "التعليق متوقف"
        state.phase == ArabicCommentaryPhase.PREPARING && state.recovering -> "جاري تجربة مصدر بديل"
        state.phase == ArabicCommentaryPhase.PREPARING -> "جاري تجهيز التعليق"
        state.adjusting -> "جاري ضبط التزامن"
        state.buffering -> "جاري استئناف التعليق"
        state.commentaryAudible && state.outputMuted -> "التعليق مفعل · الصوت مكتوم"
        state.commentaryAudible -> "التعليق مفعل"
        state.phase == ArabicCommentaryPhase.ACTIVE -> "التعليق جاهز"
        else -> "الصوت الاصلي"
    }
    if (status != null) {
        Row(
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (pictureLoading || state.phase == ArabicCommentaryPhase.PREPARING || state.buffering || state.adjusting) {
                LoadingRing(Modifier.size(16.dp))
            }
            Text(listOfNotNull(state.feed?.key?.label, status).joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = colors.goldBright)
        }
    }
    state.error?.let { EntryNotice(message = it, compact = true) }
    if (!compact && state.phase != ArabicCommentaryPhase.INTERRUPTED) {
        state.message?.let { CommentarySecondaryText(it) }
    }
}

@Composable
private fun CommentaryChannelPicker(
    projection: List<ArabicCommentaryFeed>?,
    state: ArabicCommentaryState,
    focusPending: Boolean,
    onFocusPlaced: () -> Unit,
    modifier: Modifier,
    onSelect: (ArabicCommentaryFeed) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val feeds = remember(projection, query) {
        val search = arabicCommentarySearchWords(query)
        projection.orEmpty().filter { it.matches(search) }
    }
    val focus = arabicCommentaryFocusTarget(
        sessionAvailable = true,
        pickerVisible = true,
        channelsAvailable = feeds.isNotEmpty(),
        phase = state.phase,
        deliberatePickerEntry = query.isEmpty(),
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HulkTextField(
            value = query,
            onValueChange = {
                query = it
                onFocusPlaced()
            },
            label = "بحث عن قناة",
            modifier = Modifier.fillMaxWidth().commentaryEntryFocus(
                focusPending && projection != null && focus == ArabicCommentaryFocusTarget.SEARCH,
                onFocusPlaced,
            ),
            leadingIcon = Icons.Rounded.Search,
        )
        if (state.feed == null && state.alignment.hasPictureAdjustment) {
            CommentaryAlignmentStatus(state.alignment)
        }
        when {
            projection == null -> CommentarySecondaryText("جاري تجهيز القنوات")
            feeds.isEmpty() -> CommentarySecondaryText(
                if (query.isBlank()) "لا توجد قنوات beIN SPORTS عربية" else "لا توجد قناة مطابقة",
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).focusGroup(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(feeds, key = { it.key.rowKey }) { feed ->
                    CommentaryRow(
                        title = feed.key.label,
                        icon = Icons.Rounded.LiveTv,
                        selectedOption = feed.key == state.feed?.key,
                        modifier = Modifier.commentaryEntryFocus(
                            focusPending && focus == ArabicCommentaryFocusTarget.FIRST_CHANNEL &&
                                feed.key == feeds.first().key,
                            onFocusPlaced,
                        ),
                        onClick = { onSelect(feed) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentarySourcePicker(
    feed: ArabicCommentaryFeed,
    selected: ArabicCommentaryCatalogSource?,
    focusPending: Boolean,
    onFocusPlaced: () -> Unit,
    modifier: Modifier,
    onSelect: (ArabicCommentaryCatalogSource) -> Unit,
) {
    val colors = LocalHulkColors.current
    val initialIndex = remember(feed.key) { feed.sources.indexOfFirst { it.key == selected?.key }.coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(feed.key.label, style = MaterialTheme.typography.titleSmall, color = colors.text)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f).focusGroup(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(feed.sources, key = { it.key }) { source ->
                CommentaryRow(
                    title = source.item.name,
                    subtitle = source.categoryName,
                    selectedOption = source.key == selected?.key,
                    modifier = Modifier.commentaryEntryFocus(
                        focusPending && source.key == feed.sources[initialIndex].key,
                        onFocusPlaced,
                    ),
                    onClick = { onSelect(source) },
                )
            }
        }
    }
}

@Composable
private fun CommentaryRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    openChild: Boolean = false,
    selectedOption: Boolean? = null,
    numeric: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocus = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape(11.dp)
    val selectable = selectedOption != null
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (adaptiveUi.isTelevision) 44.dp else 48.dp)
            .clip(shape)
            .background(
                when {
                    showFocus -> colors.gold.copy(alpha = .14f)
                    selectedOption == true -> colors.gold.copy(alpha = .16f)
                    else -> Color.Transparent
                },
            )
            .then(if (showFocus) Modifier.border(1.5.dp, colors.gold, shape) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (selectable) Modifier.semantics { selected = selectedOption == true } else Modifier)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        val glyphColor = if (showFocus) colors.goldBright else colors.gold
        if (icon != null && (openChild || selectable)) {
            Icon(icon, contentDescription = null, tint = glyphColor, modifier = Modifier.size(19.dp))
        }
        Column(Modifier.weight(1f)) {
            val textStyle = MaterialTheme.typography.bodyMedium
            Text(
                text = title,
                color = colors.text,
                style = if (numeric) textStyle.copy(textDirection = TextDirection.Ltr) else textStyle,
                fontWeight = FontWeight.SemiBold,
            )
            subtitle?.let { CommentarySecondaryText(it) }
        }
        when {
            openChild -> Icon(Icons.Rounded.ChevronLeft, null, Modifier.size(18.dp), tint = colors.textMuted)
            selectable -> Box(Modifier.size(18.dp)) {
                if (selectedOption == true) Icon(Icons.Rounded.Check, null, tint = glyphColor)
            }
            icon != null -> Icon(icon, contentDescription = null, tint = glyphColor, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun Modifier.commentaryEntryFocus(request: Boolean, onPlaced: () -> Unit): Modifier {
    val requester = remember { FocusRequester() }
    var attached by remember { mutableStateOf(false) }
    LaunchedEffect(request, attached) {
        if (!request || !attached) return@LaunchedEffect
        repeat(30) {
            if (requester.requestFocus()) {
                onPlaced()
                return@LaunchedEffect
            }
            withFrameNanos { }
        }
    }
    return focusRequester(requester).onGloballyPositioned { attached = it.isAttached }
}

@Composable
private fun CommentaryFooterButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FocusButton(
        text = text,
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        primary = false,
        outlined = true,
        compact = true,
        scaleOnFocus = false,
        textMaxLines = Int.MAX_VALUE,
    )
}

private val delayNumber = Regex("[0-9]+(?:\\.[0-9]+)?")

@Composable
private fun CommentaryAlignmentStatus(alignment: ArabicCommentaryAlignment) {
    val summary = arabicCommentaryDelaySummary(
        delays = alignment.delays,
        pictureRetained = alignment.needsReadjustment,
    )
    if (alignment.delays.hasDelay || !alignment.pictureHoldIncomplete) {
        Text(
            text = delayNumber.replace(summary) { match -> "\u2066${match.value}\u2069" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = LocalHulkColors.current.goldBright,
        )
    }
    if (alignment.pictureHoldIncomplete) {
        CommentarySecondaryText("قد يبقى جزء من تأخير الصورة بعد قطع الضبط")
    }
    if (alignment.needsReadjustment) {
        CommentarySecondaryText("اعد ضبط التزامن عند الحاجة")
    }
}

@Composable
private fun CommentarySecondaryText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = LocalHulkColors.current.textMuted)
}

@Composable
private fun CommentaryDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalHulkColors.current.line))
}
