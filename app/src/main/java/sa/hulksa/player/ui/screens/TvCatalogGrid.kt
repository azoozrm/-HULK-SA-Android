package sa.hulksa.player.ui.screens

import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sa.hulksa.player.MainDestination
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.adaptive.HulkWindowWidthClass
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.adaptive.v6CatalogGridColumnCount
import sa.hulksa.player.ui.adaptive.v6ContentGridColumns
import sa.hulksa.player.ui.adaptive.astraFamily
import sa.hulksa.player.ui.adaptive.AstraDeviceFamily
import sa.hulksa.player.ui.adaptive.astraContentPaddingU
import sa.hulksa.player.ui.adaptive.tvPremiumWindowPolicy
import sa.hulksa.player.ui.components.LiveChannelHomeCard
import sa.hulksa.player.ui.components.MoviesCatalogBoxedCard
import sa.hulksa.player.ui.components.SeriesCatalogBoxedCard

// Legibility floor for the Movie-only compact fallback on unusually short usable windows.
internal const val MOVIE_COMPACT_ARTWORK_MIN_HEIGHT_DP = 96

// Favorites compact-phone grid: the accepted mobile catalog expressions (full-bleed section with
// its own content padding) capped at the accepted two-column Model 01 composition.
internal val FAVORITES_MOBILE_HORIZONTAL_PADDING = 5.dp
internal val FAVORITES_MOBILE_HORIZONTAL_SPACING = 9.dp
internal val FAVORITES_MOBILE_VERTICAL_SPACING = 10.dp
internal val FAVORITES_MOBILE_BOTTOM_PADDING = 28.dp
internal val FAVORITES_MOBILE_MIN_CELL_WIDTH = 105.dp

internal data class TvCatalogMetrics(
    val minCellWidthDp: Float,
    val horizontalSpacingDp: Float,
    val verticalSpacingDp: Float,
    val horizontalContentPaddingDp: Float,
    val endContentPaddingDp: Float,
    val bottomContentPaddingDp: Float,
    val focusViewportInsetDp: Float,
    val focusSafeBottomInsetDp: Float,
)

/**
 * Movie-only minimum cell width for the owner-observed wide TV five-column composition.
 *
 * Wider cells intentionally yield fewer, shorter cards on wide windows while narrower windows
 * fall back toward the existing adaptive cell so five columns are never forced on phones,
 * tablets, split windows or small TVs.
 */
internal fun movieCatalogMinCellWidthDp(screenWidthDp: Int): Float {
    val width = screenWidthDp.coerceAtLeast(1)
    return when {
        width >= 1500 -> 205f
        width >= 1100 -> 190f
        width >= 900 -> 170f
        width >= 720 -> 150f
        width >= 480 -> 132f
        else -> 120f
    }
}

/**
 * R02 Favorites compact TV column policy: the compact 960x540 window uses four balanced larger
 * poster columns instead of five narrow cards, while wider displays adapt upward normally.
 */
internal fun favoritesTvMinCellWidthDp(screenWidthDp: Int): Float {
    val width = screenWidthDp.coerceAtLeast(1)
    return when {
        width <= 960 -> 200f
        width <= 1366 -> 225f
        width <= 1600 -> 205f
        else -> 195f
    }
}

/** Shared TV outer margin for Favorites/Search aligned with Home and catalog safe bounds. */
internal fun tvSectionOuterMarginDp(screenWidthDp: Int, screenHeightDp: Int): Float {
    val width = screenWidthDp.coerceAtLeast(1).toFloat()
    val height = screenHeightDp.coerceAtLeast(1).toFloat()
    val unit = maxOf(11f, minOf(width / 90f, height / 47f, 46f))
    return maxOf(
        unit * 3.25f,
        tvPageSafeInsets(screenWidthDp, screenHeightDp).horizontalDp,
    )
}

/**
 * One column policy shared by the actual LazyVerticalGrid layout and the D-pad column arithmetic.
 */
internal fun movieCatalogColumnCount(
    availableWidthDp: Float,
    spacingDp: Float,
    minCellWidthDp: Float,
): Int {
    if (availableWidthDp <= 0f || minCellWidthDp <= 0f || spacingDp < 0f) return 1
    return (((availableWidthDp + spacingDp) / (minCellWidthDp + spacingDp)).toInt()).coerceAtLeast(1)
}

internal fun tvCatalogMetrics(
    screenWidthDp: Int,
    screenHeightDp: Int,
    boxedCards: Boolean = false,
): TvCatalogMetrics {
    val width = screenWidthDp.coerceAtLeast(1)
    val height = screenHeightDp.coerceAtLeast(1)
    val policy = tvPremiumWindowPolicy(width, height)
    val compact = width <= 960 || height <= 540
    val large = width >= 1600 && height >= 900

    val densityScale = when {
        compact -> .94f
        large -> 1.10f
        else -> 1f
    }

    return TvCatalogMetrics(
        minCellWidthDp = if (boxedCards) {
            movieCatalogMinCellWidthDp(width)
        } else {
            (132f * densityScale).coerceIn(124f, 146f)
        },
        horizontalSpacingDp = (14f * densityScale).coerceIn(12f, 16f),
        verticalSpacingDp = (15f * densityScale).coerceIn(13f, 17f),
        horizontalContentPaddingDp = when {
            compact -> 12f
            large -> 12f
            else -> 10f
        },
        // Movie-only: the physical LEFT end (RTL) uses the real TV safe inset so the focused
        // card border is not cropped by overscan. Other catalogs keep the historical 6dp.
        endContentPaddingDp = if (boxedCards) policy.horizontalSafeInsetDp else 6f,
        bottomContentPaddingDp = maxOf(44f, policy.verticalSafeInsetDp + 30f),
        focusViewportInsetDp = when {
            compact -> 9f
            large -> 12f
            else -> 10f
        },
        // Movie-only: the settled focused-card reveal also protects the physical bottom safe
        // area so the footer and its in-bounds focus edge are never cropped by TV overscan.
        // Other catalogs keep the historical viewport bounds.
        focusSafeBottomInsetDp = if (boxedCards) policy.verticalSafeInsetDp else 0f,
    )
}

// Symmetric horizontal spacing plus a top-only inset is used by the TV
// catalog headers so controls stay inside the content viewport without
// reintroducing the large side gutters removed from the catalog body.
internal fun Modifier.padding(horizontal: Dp, top: Dp): Modifier =
    padding(start = horizontal, top = top, end = horizontal, bottom = 0.dp)

internal enum class TvCatalogFocusPath {
    DIRECT,
    SCROLL_ASSISTED,
    INVALID,
}

/**
 * Direct vs assisted decision using the same usable-viewport math as the reveal, so a target that
 * is already inside the final safe bounds takes focus without any scroll. [extraMargin] is the
 * Movie focus margin; Series passes zero to keep its historical single-inset behavior.
 */
internal fun tvCatalogFocusPath(
    targetIndex: Int,
    itemCount: Int,
    itemTop: Int?,
    itemBottom: Int?,
    viewportStart: Int,
    viewportEnd: Int,
    extraMargin: Int = 0,
): TvCatalogFocusPath {
    if (targetIndex !in 0 until itemCount) return TvCatalogFocusPath.INVALID
    if (itemTop == null || itemBottom == null || itemBottom <= itemTop) {
        return TvCatalogFocusPath.SCROLL_ASSISTED
    }
    val correction = focusedCardScrollCorrection(
        itemTop = itemTop,
        itemBottom = itemBottom,
        usableStart = viewportStart,
        usableEnd = viewportEnd,
        marginPx = extraMargin.coerceAtLeast(0),
    )
    return if (correction == 0) {
        TvCatalogFocusPath.DIRECT
    } else {
        TvCatalogFocusPath.SCROLL_ASSISTED
    }
}

/**
 * Single authoritative full-visibility math for a focused card and its in-bounds focus edge.
 *
 * The margin is kept when the card and both margins fit inside the usable window (which already
 * excludes the physical safe area); otherwise the margin falls back to zero so a card that
 * exactly fits is still fully revealed instead of being scrolled to a clipped half position.
 */
internal fun focusedCardScrollCorrection(
    itemTop: Int,
    itemBottom: Int,
    usableStart: Int,
    usableEnd: Int,
    marginPx: Int,
): Int {
    val itemHeight = itemBottom - itemTop
    val window = usableEnd - usableStart
    val safeMargin = if (itemHeight + 2 * marginPx <= window) marginPx else 0
    val revealStart = usableStart + safeMargin
    val revealEnd = usableEnd - safeMargin
    return when {
        itemBottom > revealEnd -> itemBottom - revealEnd
        itemTop < revealStart -> itemTop - revealStart
        else -> 0
    }
}

/**
 * One-pass authoritative reveal of a focused grid item. Reads the real settled item rectangle and
 * applies a single correction inside the usable viewport (safe area plus focus inset already
 * excluded). Used after focus actually moved and for restoration, never as a polling loop.
 */
internal suspend fun revealFocusedGridItem(
    gridState: LazyGridState,
    index: Int,
    focusInsetPx: Int,
    safeBottomInsetPx: Int,
    extraMarginPx: Int = 0,
) {
    val layoutInfo = gridState.layoutInfo
    val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val correction = focusedCardScrollCorrection(
        itemTop = itemInfo.offset.y,
        itemBottom = itemInfo.offset.y + itemInfo.size.height,
        usableStart = layoutInfo.viewportStartOffset + focusInsetPx,
        usableEnd = layoutInfo.viewportEndOffset - safeBottomInsetPx - focusInsetPx,
        marginPx = extraMarginPx,
    )
    if (correction != 0) {
        gridState.scrollBy(correction.toFloat())
    }
}

/**
 * Constraint-aware compact fallback for Movie cards on unusually short usable windows.
 *
 * Returns the artwork height that keeps the complete card (footer included) inside the usable
 * window, or null when the accepted square geometry already fits. Never enlarges the accepted
 * normal-TV geometry and never returns less than the legibility floor.
 */
internal fun movieCompactArtworkHeightPx(
    cellWidthPx: Int,
    footerHeightPx: Int,
    usableHeightPx: Int,
    minArtworkHeightPx: Int,
): Int? {
    if (cellWidthPx <= 0 || footerHeightPx <= 0 || usableHeightPx <= 0) return null
    if (cellWidthPx + footerHeightPx <= usableHeightPx) return null
    return (usableHeightPx - footerHeightPx).coerceAtLeast(minArtworkHeightPx).takeIf { it < cellWidthPx }
}

/**
 * No-op framework relocation spec for the Movies TV grid: the D-pad transaction below is the sole
 * vertical scroll owner, so focus grants can never move the viewport on their own (the Downloads
 * grid uses the same narrowly scoped override).
 */
internal fun moviesNoBringIntoViewSpec(): BringIntoViewSpec = object : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float = 0f
}

internal class TvCatalogFocusMoveState {
    var job: Job? = null
    private var pendingTargetIndex: Int? = null

    fun baseIndex(currentIndex: Int): Int = pendingTargetIndex ?: currentIndex

    fun begin(targetIndex: Int) {
        pendingTargetIndex = targetIndex
    }

    fun complete(targetIndex: Int) {
        if (pendingTargetIndex == targetIndex) pendingTargetIndex = null
    }

    /** Clears a queued target after a focus request proved unable to land; never reports success. */
    fun abandon(targetIndex: Int) {
        if (pendingTargetIndex == targetIndex) pendingTargetIndex = null
    }

    fun pendingTargetIndex(): Int? = pendingTargetIndex

    fun cancelPending() {
        pendingTargetIndex = null
    }
}

/**
 * Bounded focus-requester ownership for the TV catalog grid: requesters exist only for currently
 * composed cards (registration/release tied to item composition), never one per catalog key.
 */
internal class TvCatalogFocusRequesters {
    // Snapshot-observable so requestAttachedFocus's snapshotFlow re-evaluates when an item's
    // DisposableEffect registers/releases its requester; a plain HashMap could miss the first
    // layout emission and leave a focus request waiting forever.
    private val active = mutableStateMapOf<String, FocusRequester>()

    fun active(key: String): FocusRequester? = active[key]

    fun register(key: String, requester: FocusRequester) {
        active[key] = requester
    }

    fun release(key: String, requester: FocusRequester) {
        if (active[key] === requester) active.remove(key)
    }
}

/** Shared V6 catalog grid spacing roles used by Movies/Series and Continue Watching. */
internal fun v6CatalogGridHorizontalSpacingDp(family: AstraDeviceFamily, unitDp: Float): Float =
    when (family) {
        AstraDeviceFamily.PHONE, AstraDeviceFamily.PHONE_FLAT -> unitDp * 0.85f
        AstraDeviceFamily.FOLD -> unitDp * 1.0f
        AstraDeviceFamily.TABLET -> unitDp * 1.3f
        AstraDeviceFamily.TV -> unitDp * 1.1f
    }

internal fun v6CatalogGridVerticalSpacingDp(unitDp: Float): Float = unitDp * 1.5f

/** One authoritative V6 catalog column calculation shared by the regular and history grids. */
internal fun v6CatalogGridColumns(
    viewportWidthDp: Float,
    viewportHeightDp: Float,
    gridWidthDp: Float,
    gridHeightDp: Float,
    fontScale: Float,
    isTelevision: Boolean,
    paneConstrained: Boolean,
    horizontalSpacingDp: Float,
    homePreferredCardWidthDp: Float?,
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
    return v6ContentGridColumns(
        viewportWidthDp = viewportWidthDp,
        viewportHeightDp = viewportHeightDp,
        gridWidthDp = gridWidthDp,
        gridHeightDp = gridHeightDp,
        fontScale = fontScale,
        isTelevision = isTelevision,
        paneConstrained = false,
        horizontalPaddingDp = 0f,
        horizontalSpacingDp = horizontalSpacingDp,
        minCellWidthDp = 100f,
        preferredCardWidthDp = if (isTelevision) homePreferredCardWidthDp else null,
    )
}

@Composable
internal fun TvCatalogGrid(
    content: List<ContentItem>,
    contentKeys: List<String>,
    contentKeyIndex: Map<String, Int>,
    destination: MainDestination,
    navigationMemory: NavigationMemoryStore,
    isFavorite: (ContentItem) -> Boolean,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    restoreFocusedCard: Boolean,
    restoreFocusedCardRequestId: Long = 0L,
    onRestoreFocusApplied: (Long) -> Unit = {},
    searchEditing: Boolean = false,
    searchDoneFocusRequestId: Long = 0L,
    searchDoneFocusKey: String = "",
    onSearchDoneFocusApplied: (Long) -> Unit = {},
    onMoveToCategories: (() -> Boolean)? = null,
    memoryRowKey: String = "",
    onFavoritesRemovalStarted: () -> Unit = {},
    v6PaneConstrained: Boolean = false,
) {
    require(
        destination == MainDestination.MOVIES ||
            destination == MainDestination.SERIES ||
            destination == MainDestination.FAVORITES,
    )
    require(contentKeys.size == content.size)

    val adaptiveUi = LocalAdaptiveUi.current
    val isTelevision = adaptiveUi.isTelevision
    val boxedCards = destination == MainDestination.MOVIES ||
        destination == MainDestination.SERIES ||
        destination == MainDestination.FAVORITES
    val metrics = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp, boxedCards) {
        tvCatalogMetrics(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
            boxedCards = boxedCards,
        )
    }
    val minCellWidth = metrics.minCellWidthDp.dp
    val horizontalSpacing = metrics.horizontalSpacingDp.dp
    val verticalSpacing = metrics.verticalSpacingDp.dp
    val horizontalContentPadding = metrics.horizontalContentPaddingDp.dp
    val focusSafeEndPadding = metrics.endContentPaddingDp.dp
    val bottomContentPadding = metrics.bottomContentPaddingDp.dp
    val focusViewportInset = metrics.focusViewportInsetDp.dp
    val focusSafeBottomInset = metrics.focusSafeBottomInsetDp.dp
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val v6Catalog = destination == MainDestination.MOVIES || destination == MainDestination.SERIES
    val v6Family = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTelevision, v6Metrics.hasFeatureData,
    )
    val v6VerticalSpacing = v6CatalogGridVerticalSpacingDp(v6Metrics.unitDp).dp
    val v6HorizontalSpacing = v6CatalogGridHorizontalSpacingDp(v6Family, v6Metrics.unitDp).dp
    val gridHorizontalSpacing = if (v6Catalog) v6HorizontalSpacing else horizontalSpacing
    val gridVerticalSpacing = if (v6Catalog) v6VerticalSpacing else verticalSpacing
    val favoritesTvMarginDp = if (destination == MainDestination.FAVORITES && isTelevision) {
        tvSectionOuterMarginDp(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    } else {
        0f
    }
    val gridStartPadding = when {
        v6Catalog -> 0.dp
        destination == MainDestination.FAVORITES && isTelevision -> favoritesTvMarginDp.dp
        else -> horizontalContentPadding
    }
    val gridEndPadding = when {
        v6Catalog -> 0.dp
        destination == MainDestination.FAVORITES && isTelevision -> favoritesTvMarginDp.dp
        else -> focusSafeEndPadding
    }
    val gridBottomPadding = if (v6Catalog) {
        (v6Metrics.unitDp * 1.65f).dp
    } else bottomContentPadding

    val remembered = navigationMemory.position(destination)
    val rememberedKeyIndex = contentKeyIndex[remembered.itemKey] ?: -1
    val targetIndex = (if (rememberedKeyIndex >= 0) rememberedKeyIndex else remembered.itemIndex)
        .coerceIn(0, content.lastIndex.coerceAtLeast(0))
    val targetKey = contentKeys.getOrNull(targetIndex)
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = targetIndex)
    val gridSaveFocusRequester = remember { FocusRequester() }
    val focusRequesters = remember(destination) { TvCatalogFocusRequesters() }
    val focusScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val focusViewportInsetPx = with(density) { focusViewportInset.roundToPx() }
    val focusSafeBottomInsetPx = with(density) { focusSafeBottomInset.roundToPx() }
    val gridFocusInsetPx = if (v6Catalog) 0 else focusViewportInsetPx
    val gridFocusSafeBottomPx = if (v6Catalog) 0 else focusSafeBottomInsetPx
    val focusMoveState = remember(contentKeys, destination) { TvCatalogFocusMoveState() }
    // The Movies TV D-pad transaction is the sole vertical scroll owner: framework BringIntoView
    // relocation must not move the viewport after focus (Downloads uses the same pattern).
    val inheritedBringIntoViewSpec = LocalBringIntoViewSpec.current
    val moviesBringIntoViewSpec = remember { moviesNoBringIntoViewSpec() }
    val gridBringIntoViewSpec = if (boxedCards) moviesBringIntoViewSpec else inheritedBringIntoViewSpec
    // Plain ownership refs: focus changes must not recompose the grid (or any per-key list).
    // focusedIndex resets with each key set; focusedKey survives list updates for removal handoff.
    val focusedIndexRef = remember(contentKeys) { intArrayOf(-1) }
    val focusedKeyRef = remember(destination) { arrayOfNulls<String>(1) }
    val editingState = rememberUpdatedState(searchEditing)
    val restoreJobRef = remember { arrayOfNulls<Job>(1) }
    var lastHandledSearchDoneRequestId by remember(destination) { mutableLongStateOf(0L) }
    // Favorites removal focus ownership: the last focused card key and the previous key/row
    // state identify the removal. The shell owns the physical select gesture, so this grid can
    // be disposed and replaced without losing the hold. Other destinations keep their behavior.
    val previousContentKeys = remember(destination) { mutableStateOf(contentKeys) }
    val previousContentRowKey = remember(destination) { mutableStateOf(memoryRowKey) }
    DisposableEffect(focusMoveState) {
        onDispose { focusMoveState.job?.cancel() }
    }
    DisposableEffect(Unit) {
        onDispose { restoreJobRef[0]?.cancel() }
    }
    // Entering TV search editing cancels every queued/restoration focus owner; result updates are
    // then pure query input until the explicit Search/Done action requests a fresh handoff.
    LaunchedEffect(searchEditing) {
        if (searchEditing) {
            restoreJobRef[0]?.cancel()
            restoreJobRef[0] = null
            focusMoveState.job?.cancel()
            focusMoveState.job = null
            focusMoveState.cancelPending()
        }
    }

    /** Null when the item is not attached; otherwise the unified-usable-bounds correction. */
    fun currentIndexCorrection(index: Int): Int? {
        val layoutInfo = gridState.layoutInfo
        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
        return focusedCardScrollCorrection(
            itemTop = targetInfo.offset.y,
            itemBottom = targetInfo.offset.y + targetInfo.size.height,
            usableStart = layoutInfo.viewportStartOffset + gridFocusInsetPx,
            usableEnd = layoutInfo.viewportEndOffset - gridFocusSafeBottomPx - gridFocusInsetPx,
            marginPx = if (boxedCards) gridFocusInsetPx else 0,
        )
    }

    suspend fun ensureIndexFullyVisible(index: Int) {
        revealFocusedGridItem(
            gridState = gridState,
            index = index,
            focusInsetPx = gridFocusInsetPx,
            safeBottomInsetPx = gridFocusSafeBottomPx,
            // Movies add the extra focus margin; Series keeps its historical single-inset bound.
            extraMarginPx = if (boxedCards) gridFocusInsetPx else 0,
        )
    }

    suspend fun requestAttachedFocus(
        targetKey: String,
        canProceed: () -> Boolean = { true },
    ): Boolean {
        repeat(3) {
            if (!canProceed()) return false
            val requester = focusRequesters.active(targetKey) ?: run {
                // Real layout/attachment signal only: wait until the target card is composed and
                // visible in the grid before requesting focus (never a timer or pre-attached request).
                snapshotFlow {
                    canProceed() &&
                        gridState.layoutInfo.visibleItemsInfo.any { it.key == targetKey } &&
                        focusRequesters.active(targetKey) != null
                }.first { it }
                focusRequesters.active(targetKey)
            } ?: return@repeat
            if (!canProceed()) return false
            val focused = runCatching { requester.requestFocus() }.getOrDefault(false)
            if (focused) return true
            // A request against a just-composed/off-frame item can fail before placement settles;
            // retry on the next real frame a bounded number of times and report real failure.
            withFrameNanos { }
        }
        return false
    }

    suspend fun focusIndex(
        index: Int,
        columnCount: Int,
        ensureFullyVisible: Boolean,
    ): Boolean {
        if (editingState.value) return false
        val targetKey = contentKeys.getOrNull(index) ?: return false
        // Offscreen targets first get a bounded one-row reveal (nothing can be focused yet); the
        // attachment below comes from real layout, never from a timer. Once attached, apply the
        // one measured correction and grant focus immediately without waiting for an animation.
        if (currentIndexCorrection(index) == null) {
            val visible = gridState.layoutInfo.visibleItemsInfo
            if (visible.isNotEmpty()) {
                val rowHeight = visible.first().size.height
                val step = rowHeight + with(density) { verticalSpacing.roundToPx() }
                val firstRow = visible.minOf { it.index } / columnCount
                val lastRow = visible.maxOf { it.index } / columnCount
                val targetRow = index / columnCount
                val rowDelta = when {
                    targetRow > lastRow -> targetRow - lastRow
                    targetRow < firstRow -> -(firstRow - targetRow)
                    else -> 0
                }
                if (rowDelta != 0) {
                    // Synchronous bounded reveal for queued/held targets (not a timer/animation):
                    // moves directly to the needed row band so requestAttachedFocus cannot wait
                    // forever on a target that the old two-row animation cap never reached.
                    gridState.scrollBy((rowDelta * step).toFloat())
                }
            }
        }
        if (ensureFullyVisible) {
            currentIndexCorrection(index)?.let { correction ->
                if (correction != 0) gridState.scrollBy(correction.toFloat())
            }
        }
        return requestAttachedFocus(targetKey) { !editingState.value }
    }

    LaunchedEffect(
        contentKeys,
        remembered.itemKey,
        destination,
        restoreFocusedCard,
        memoryRowKey,
        restoreFocusedCardRequestId,
        searchDoneFocusRequestId,
    ) {
        val job = coroutineContext[Job]
        restoreJobRef[0] = job
        if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect
        val previousKeys = previousContentKeys.value
        previousContentKeys.value = contentKeys
        val previousRowKey = previousContentRowKey.value
        previousContentRowKey.value = memoryRowKey
        val transition = favoritesGridFocusTransition(
            destination = destination,
            previousKeys = previousKeys,
            currentKeys = contentKeys,
            previousRowKey = previousRowKey,
            currentRowKey = memoryRowKey,
            focusedKey = focusedKeyRef[0],
        )
        if (transition == FavoritesGridFocusTransition.REMOVAL) {
            // Single Favorites removal owner: the release guard was armed by the card long-press
            // before the toggle, so this path only moves focus/scroll. The next surviving stable
            // key wins, then the previous item; an emptied projection stays with the page-level
            // fallback that returns focus to the reachable type filter.
            val removedKey = focusedKeyRef[0] ?: return@LaunchedEffect
            val removedIndex = previousKeys.indexOf(removedKey)
            val nextIndex = favoritesRemovalFocusIndex(removedIndex, contentKeys.size)
                ?: return@LaunchedEffect
            val nextKey = contentKeys[nextIndex]
            // Real attachment from layout, not a frame: focus is granted only once the replacement
            // card is actually composed.
            snapshotFlow {
                !editingState.value &&
                    gridState.layoutInfo.visibleItemsInfo.any { it.key == nextKey }
            }.first { it }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            // The viewport is preserved when the replacement already sits inside the usable bounds.
            currentIndexCorrection(nextIndex)?.let { correction ->
                if (correction != 0 && !editingState.value) {
                    gridState.scrollBy(correction.toFloat())
                }
            }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            requestAttachedFocus(nextKey) { !editingState.value && restoreJobRef[0] === job }
            return@LaunchedEffect
        }
        if (
            restoreFocusedCard && !editingState.value && content.isNotEmpty() && targetKey != null
        ) {
            // Accepted entry/return restoration only. After an ordinary focus change the saved
            // memory updates and restarts this effect; the grid already owns that transaction, so
            // restoring the same item again would scroll it a second time (the reported shake).
            if (focusedIndexRef[0] == targetIndex) {
                if (restoreFocusedCardRequestId != 0L) {
                    onRestoreFocusApplied(restoreFocusedCardRequestId)
                }
                return@LaunchedEffect
            }
            gridState.scrollToItem(targetIndex)
            snapshotFlow {
                !editingState.value &&
                    gridState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
            }.first { it }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            ensureIndexFullyVisible(targetIndex)
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            val focused = requestAttachedFocus(targetKey) {
                !editingState.value && restoreJobRef[0] === job
            }
            if (focused) {
                focusedIndexRef[0] = targetIndex
                focusedKeyRef[0] = targetKey
                navigationMemory.save(destination, targetKey, targetIndex, rowKey = memoryRowKey)
                if (restoreFocusedCardRequestId != 0L) {
                    onRestoreFocusApplied(restoreFocusedCardRequestId)
                }
            }
        }
    }

    LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, contentKeys, searchEditing) {
        val requestId = searchDoneFocusRequestId
        if (requestId == 0L || requestId == lastHandledSearchDoneRequestId) {
            return@LaunchedEffect
        }
        if (searchEditing) return@LaunchedEffect
        val firstKey = contentKeys.firstOrNull()
        val expectedKey = searchDoneFocusKey.ifBlank { firstKey.orEmpty() }
        if (firstKey == null || expectedKey.isEmpty() || firstKey != expectedKey || expectedKey !in contentKeyIndex) {
            lastHandledSearchDoneRequestId = requestId
            onSearchDoneFocusApplied(requestId)
            return@LaunchedEffect
        }
        gridState.scrollToItem(0)
        snapshotFlow {
            !editingState.value && contentKeys.firstOrNull() == expectedKey &&
                gridState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
        }.first { it }
        if (editingState.value || contentKeys.firstOrNull() != expectedKey) return@LaunchedEffect
        withFrameNanos { }
        if (editingState.value || contentKeys.firstOrNull() != expectedKey) return@LaunchedEffect
        val focused = requestAttachedFocus(expectedKey) {
            !editingState.value && contentKeys.firstOrNull() == expectedKey
        }
        lastHandledSearchDoneRequestId = requestId
        if (focused && !editingState.value && contentKeys.firstOrNull() == expectedKey) {
            focusedIndexRef[0] = 0
            focusedKeyRef[0] = expectedKey
            navigationMemory.save(destination, expectedKey, 0, rowKey = memoryRowKey)
        }
        onSearchDoneFocusApplied(requestId)
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableGridWidth = (
            maxWidth - gridStartPadding - gridEndPadding
        ).coerceAtLeast(minCellWidth)
        val v6ColumnCount = if (!v6Catalog) 0 else {
            val homeCardWidthDp = if (isTelevision) {
                homeBoxedCardWidth(
                    isTv = true,
                    screenWidthDp = adaptiveUi.screenWidthDp,
                    screenHeightDp = adaptiveUi.screenHeightDp,
                ).value
            } else {
                null
            }
            v6CatalogGridColumns(
                viewportWidthDp = v6Metrics.usableWidthDp,
                viewportHeightDp = v6Metrics.usableHeightDp,
                gridWidthDp = maxWidth.value,
                gridHeightDp = maxHeight.value,
                fontScale = v6Metrics.fontScale,
                isTelevision = isTelevision,
                paneConstrained = v6PaneConstrained,
                horizontalSpacingDp = v6HorizontalSpacing.value,
                homePreferredCardWidthDp = homeCardWidthDp,
            )
        }
        val columnCount = when {
            v6Catalog -> v6ColumnCount
            !isTelevision -> {
                // Compact phone Favorites: two accepted card columns when both fit, otherwise
                // one. Tablets/foldables and landscape windows use the accepted catalog sizing.
                val availableMobileWidth = (
                    maxWidth - FAVORITES_MOBILE_HORIZONTAL_PADDING * 2
                ).coerceAtLeast(1.dp)
                val compactWidth = adaptiveUi.windowWidthClass == HulkWindowWidthClass.COMPACT
                val minCellDp = if (compactWidth) {
                    FAVORITES_MOBILE_MIN_CELL_WIDTH.value
                } else {
                    movieCatalogMinCellWidthDp(adaptiveUi.screenWidthDp)
                }
                val rawColumns = movieCatalogColumnCount(
                    availableWidthDp = availableMobileWidth.value,
                    spacingDp = FAVORITES_MOBILE_HORIZONTAL_SPACING.value,
                    minCellWidthDp = minCellDp,
                )
                if (compactWidth) rawColumns.coerceAtMost(2) else rawColumns
            }
            boxedCards -> movieCatalogColumnCount(
                availableWidthDp = availableGridWidth.value,
                spacingDp = horizontalSpacing.value,
                minCellWidthDp = if (destination == MainDestination.FAVORITES) {
                    favoritesTvMinCellWidthDp(adaptiveUi.screenWidthDp)
                } else {
                    minCellWidth.value
                },
            )
            else -> (((availableGridWidth + horizontalSpacing).value) /
                (minCellWidth + horizontalSpacing).value)
                .toInt()
                .coerceAtLeast(1)
        }
        // Movie-only compact fallback: measure the real footer, then cap only when the accepted
        // square card cannot fit the usable grid window. Normal TVs keep the accepted geometry.
        val cellWidth = ((availableGridWidth - gridHorizontalSpacing * (columnCount - 1)) / columnCount)
            .coerceAtLeast(1.dp)
        val usableGridHeightPx = with(density) {
            (maxHeight - gridBottomPadding - (if (v6Catalog) 0.dp else horizontalContentPadding + focusSafeBottomInset))
                .coerceAtLeast(1.dp).roundToPx()
        }
        var boxedFooterHeightPx by remember(contentKeys) { mutableIntStateOf(0) }
        val compactArtworkHeightPx = if (isTelevision && boxedCards && boxedFooterHeightPx > 0) {
            movieCompactArtworkHeightPx(
                cellWidthPx = with(density) { cellWidth.roundToPx() },
                footerHeightPx = boxedFooterHeightPx,
                usableHeightPx = usableGridHeightPx,
                minArtworkHeightPx = with(density) { MOVIE_COMPACT_ARTWORK_MIN_HEIGHT_DP.dp.roundToPx() },
            )
        } else {
            null
        }
        // Header growth/shrink changes the real viewport; re-evaluate the focused card's bounds
        // from actual layout without resetting identity or jumping to the first item. This is the
        // only viewport-change movement owner; ordinary focus changes never run it.
        LaunchedEffect(usableGridHeightPx) {
            if (editingState.value) return@LaunchedEffect
            val index = focusedIndexRef[0]
            if (index >= 0) {
                withFrameNanos { }
                if (!editingState.value) ensureIndexFullyVisible(index)
            }
        }

        CompositionLocalProvider(LocalBringIntoViewSpec provides gridBringIntoViewSpec) {
        LazyVerticalGrid(
            state = gridState,
            columns = if (isTelevision) {
                if (boxedCards) GridCells.Fixed(columnCount) else GridCells.Adaptive(minCellWidth)
            } else {
                GridCells.Fixed(columnCount)
            },
            horizontalArrangement = Arrangement.spacedBy(
                if (isTelevision) gridHorizontalSpacing else FAVORITES_MOBILE_HORIZONTAL_SPACING,
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (isTelevision) gridVerticalSpacing else FAVORITES_MOBILE_VERTICAL_SPACING,
            ),
            contentPadding = if (isTelevision) {
                PaddingValues(
                    start = gridStartPadding,
                    top = when {
                        v6Catalog -> 0.dp
                        destination == MainDestination.FAVORITES -> 2.dp
                        else -> gridStartPadding
                    },
                    end = gridEndPadding,
                    bottom = gridBottomPadding,
                )
            } else {
                PaddingValues(
                    start = FAVORITES_MOBILE_HORIZONTAL_PADDING,
                    top = 5.dp,
                    end = FAVORITES_MOBILE_HORIZONTAL_PADDING,
                    bottom = FAVORITES_MOBILE_BOTTOM_PADDING,
                )
            },
            modifier = Modifier.fillMaxSize().saveFocusedChildOnExit(gridSaveFocusRequester),
        ) {
            itemsIndexed(content, key = { index, _ -> contentKeys[index] }) { index, item ->
                val key = contentKeys[index]
                val itemRequester = remember(key) { FocusRequester() }
                DisposableEffect(key) {
                    focusRequesters.register(key, itemRequester)
                    onDispose { focusRequesters.release(key, itemRequester) }
                }
                val cardModifier = Modifier
                    .fillMaxWidth()
                    .then(if (v6Catalog) Modifier.testTag("v6-catalog-card") else Modifier)
                    .focusRequester(itemRequester)
                    .onPreviewKeyEvent { event ->
                        val move = when (event.key) {
                            Key.DirectionLeft -> TvGridFocusMove.LEFT
                            Key.DirectionRight -> TvGridFocusMove.RIGHT
                            Key.DirectionUp -> TvGridFocusMove.UP
                            Key.DirectionDown -> TvGridFocusMove.DOWN
                            else -> null
                        } ?: return@onPreviewKeyEvent false

                        if (event.type == KeyEventType.KeyUp) {
                            return@onPreviewKeyEvent true
                        }
                        if (event.type != KeyEventType.KeyDown) {
                            return@onPreviewKeyEvent false
                        }

                        val baseIndex = focusMoveState.baseIndex(index)
                        val nextIndex = nextTvGridFocusIndex(
                            currentIndex = baseIndex,
                            itemCount = content.size,
                            columnCount = columnCount,
                            move = move,
                        )

                        if (nextIndex == null) {
                            if (move == TvGridFocusMove.UP && onMoveToCategories != null) {
                                return@onPreviewKeyEvent onMoveToCategories()
                            }
                            // RTL catalog policy:
                            // - Physical RIGHT from the row's right-most card is allowed to
                            //   escape to the navigation rail.
                            // - Physical LEFT from the row's left-most card is consumed so
                            //   Compose cannot spatially fall back to an unrelated control.
                            return@onPreviewKeyEvent move == TvGridFocusMove.LEFT
                        }

                        val nextKey = contentKeys.getOrNull(nextIndex)
                            ?: return@onPreviewKeyEvent false
                        val requester = focusRequesters.active(nextKey)
                        val layoutInfo = gridState.layoutInfo
                        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == nextIndex }
                        val focusPath = tvCatalogFocusPath(
                            targetIndex = nextIndex,
                            itemCount = content.size,
                            itemTop = targetInfo?.offset?.y,
                            itemBottom = targetInfo?.let { it.offset.y + it.size.height },
                            viewportStart = layoutInfo.viewportStartOffset + gridFocusInsetPx,
                            viewportEnd = layoutInfo.viewportEndOffset -
                                gridFocusSafeBottomPx - gridFocusInsetPx,
                            extraMargin = if (boxedCards) gridFocusInsetPx else 0,
                        )
                        if (focusPath == TvCatalogFocusPath.INVALID) {
                            return@onPreviewKeyEvent false
                        }

                        focusMoveState.begin(nextIndex)
                        navigationMemory.save(
                            destination,
                            contentKeys[nextIndex],
                            nextIndex,
                            rowKey = memoryRowKey,
                        )

                        focusMoveState.job?.cancel()
                        focusMoveState.job = null
                        val focusedDirectly = if (focusPath == TvCatalogFocusPath.DIRECT && requester != null) {
                            runCatching { requester.requestFocus() }.getOrDefault(false)
                        } else {
                            false
                        }
                        if (focusedDirectly) {
                            focusMoveState.complete(nextIndex)
                        } else {
                            focusMoveState.job = focusScope.launch {
                                val landed = focusIndex(
                                    index = nextIndex,
                                    columnCount = columnCount,
                                    ensureFullyVisible = true,
                                )
                                if (landed) {
                                    focusMoveState.complete(nextIndex)
                                } else {
                                    // Never silently report a failed request as completion; clear
                                    // only the queued target so the next key uses the actual focus.
                                    focusMoveState.abandon(nextIndex)
                                }
                            }
                        }
                        true
                    }
                val onFocusedCard = {
                    focusMoveState.complete(index)
                    focusedIndexRef[0] = index
                    focusedKeyRef[0] = key
                    navigationMemory.save(destination, key, index, rowKey = memoryRowKey)
                }
                val onCardLongClick = {
                    // Arm the shell-scoped Favorites gesture guard BEFORE the toggle. It survives
                    // this card/grid disposal and consumes the rest of the same physical hold.
                    beginFavoritesRemovalLongPress(
                        enabled = destination == MainDestination.FAVORITES && isTelevision,
                        beginGuard = onFavoritesRemovalStarted,
                        toggleFavorite = { onToggleFavorite(item) },
                    )
                    Unit
                }

                val seriesCard = if (destination == MainDestination.FAVORITES) {
                    item.type == ContentType.SERIES
                } else {
                    destination == MainDestination.SERIES
                }
                if (destination == MainDestination.FAVORITES && item.type == ContentType.LIVE) {
                    LiveChannelHomeCard(
                        name = item.name,
                        artworkUrl = item.posterUrl,
                        isFavorite = isFavorite(item),
                        onClick = { onOpen(item) },
                        modifier = cardModifier,
                        onLongClick = onCardLongClick,
                        onFocused = onFocusedCard,
                        boxedCatalogGeometry = true,
                        artworkHeightDp = compactArtworkHeightPx?.let { heightPx ->
                            with(density) { heightPx.toDp() }
                        },
                        onFooterHeightMeasured = { boxedFooterHeightPx = it },
                    )
                } else if (seriesCard) {
                    SeriesCatalogBoxedCard(
                        item = item,
                        isFavorite = isFavorite(item),
                        onClick = { onOpen(item) },
                        modifier = cardModifier,
                        onLongClick = onCardLongClick,
                        onFocused = onFocusedCard,
                        artworkHeightDp = compactArtworkHeightPx?.let { heightPx ->
                            with(density) { heightPx.toDp() }
                        },
                        onFooterHeightMeasured = { boxedFooterHeightPx = it },
                        catalogPresentation = v6Catalog,
                    )
                } else {
                    MoviesCatalogBoxedCard(
                        item = item,
                        isFavorite = isFavorite(item),
                        onClick = { onOpen(item) },
                        modifier = cardModifier,
                        onLongClick = onCardLongClick,
                        onFocused = onFocusedCard,
                        artworkHeightDp = compactArtworkHeightPx?.let { heightPx ->
                            with(density) { heightPx.toDp() }
                        },
                        onFooterHeightMeasured = { boxedFooterHeightPx = it },
                        catalogPresentation = v6Catalog,
                    )
                }
            }
        }
        }
    }
}
