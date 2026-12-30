package sa.hulksa.player.ui.screens

import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.key.KeyEventType
import kotlinx.coroutines.flow.first
import sa.hulksa.player.ui.components.V6_FOCUS_INNER_KEYLINE
import sa.hulksa.player.ui.components.v6FocusEdgeWidthDp
import sa.hulksa.player.ui.theme.v6DisplayTitle

/**
 * The one stable-key rule for a removed Home item/row. The next surviving logical key wins;
 * when none follows, the nearest surviving preceding key wins.
 */
internal fun removalFocusTarget(
    previousKeys: List<String>,
    remainingKeys: List<String>,
    removedKey: String,
): String? {
    if (remainingKeys.isEmpty()) return null
    val removedIndex = previousKeys.indexOf(removedKey)
    if (removedIndex < 0) return null
    val remaining = remainingKeys.toSet()
    previousKeys
        .drop(removedIndex + 1)
        .firstOrNull { it in remaining }
        ?.let { return it }
    return previousKeys
        .take(removedIndex)
        .lastOrNull { it in remaining }
}

/**
 * One durable Home removal transaction. The controller survives card/row disposal long enough
 * to deliver the result and expose the stable focus target for the updated row model.
 */
internal class HomeHistoryRemovalController(
    private val removeHistory: (String, (Boolean) -> Unit) -> Unit,
    private val onSuccessfulRemoval: (wasLastCard: Boolean) -> Unit,
    private val canPublishSuccess: () -> Boolean = { true },
    private val onSuccessNotice: (String) -> Unit = {},
) {
    var pendingKey by mutableStateOf<String?>(null)
        private set
    var capturedTitle by mutableStateOf("")
        private set
    var previousKeys by mutableStateOf<List<String>>(emptyList())
        private set
    var succeeded by mutableStateOf(false)
        private set

    private var resultConsumed = false

    fun begin(key: String, keys: List<String>, displayTitle: String = key): Boolean {
        if (pendingKey != null) return false
        pendingKey = key
        previousKeys = keys
        capturedTitle = displayTitle
        succeeded = false
        resultConsumed = false
        removeHistory(key) { success ->
            if (resultConsumed) return@removeHistory
            resultConsumed = true
            if (success) {
                succeeded = true
                if (canPublishSuccess()) onSuccessNotice(capturedTitle)
                onSuccessfulRemoval(keys.size == 1)
            } else {
                pendingKey = null
                previousKeys = emptyList()
                capturedTitle = ""
            }
        }
        return true
    }

    /** The next/previous surviving stable key, only after a confirmed successful removal. */
    fun focusTarget(remainingKeys: List<String>): String? {
        if (!succeeded) return null
        val removedKey = pendingKey ?: return null
        return removalFocusTarget(previousKeys, remainingKeys, removedKey)
    }

    fun finish() {
        pendingKey = null
        previousKeys = emptyList()
        capturedTitle = ""
        succeeded = false
        resultConsumed = false
    }
}

/**
 * Shell-scoped select-gesture guard. It survives disposal of the card and of the whole Continue
 * Watching row. A completed removing gesture consumes its KeyUp at the shell boundary; the next
 * fresh press is not time-locked.
 */
internal class HomeRemovalInputGuard {
    var active: Boolean = false
        private set

    fun begin() {
        active = true
    }

    fun onSelectKey(type: KeyEventType): Boolean {
        if (!active) return false
        if (type == KeyEventType.KeyUp) active = false
        return true
    }
}

internal fun homeRemovalNotice(displayTitle: String): String =
    "تمت ازالة «${v6DisplayTitle(displayTitle)}» من متابعة المشاهدة"

internal fun recentRemovalNotice(displayTitle: String): String =
    "تمت ازالة «${v6DisplayTitle(displayTitle)}» من متابعة المشاهدة"

/**
 * Arms the shell select guard before a Movies/Series Recent removal reaches the authoritative
 * mutation. The guard survives disposal of the card, grid and last item; the controller keeps the
 * captured stable key and its pre-removal order. This is the same transaction shape used by Home.
 */
internal fun beginRecentHistoryRemoval(
    remote: Boolean,
    controller: HomeHistoryRemovalController,
    capturedKey: String,
    capturedKeys: List<String>,
    capturedTitle: String,
    onRemoteRemovalStarted: () -> Unit,
): Boolean {
    if (controller.pendingKey != null) return false
    if (remote) onRemoteRemovalStarted()
    return controller.begin(capturedKey, capturedKeys, capturedTitle)
}

/**
 * Focus ownership for one settled Movies/Series Recent removal. The captured surviving stable key
 * remains owned while scroll observation and ordinary navigation restoration settle. A real user
 * move to a different card releases the lock; the removal itself never clears the key implicitly.
 */
internal class RecentRemovalFocusLock {
    var ownedKey by mutableStateOf<String?>(null)
        private set

    fun own(key: String) {
        ownedKey = key
    }

    fun clear() {
        ownedKey = null
    }

    fun onFocused(key: String) {
        if (ownedKey != null && ownedKey != key) ownedKey = null
    }

    fun yieldsScrollObservation(): Boolean = ownedKey != null
}

/** A single pending handoff of focus after the Continue Watching row empties. */
internal data class HomeEmptyRowFocusRequest(val id: Long)

/**
 * Resolves the remembered Home card against the current row data. A surviving stable key wins
 * even after reorder; a genuinely removed key falls back to the nearest remembered position only
 * after the Home model has settled. During first-frame loading the caller passes
 * [allowIndexFallback] = false so a partial catalog cannot focus the wrong card before the exact
 * target is known.
 */
internal fun resolveHomeRowRestoreIndex(
    remembered: NavigationPosition,
    rowKey: String,
    itemKeys: List<String>,
    allowIndexFallback: Boolean,
): Int? {
    if (remembered.rowKey != rowKey || itemKeys.isEmpty()) return null
    val keyIndex = itemKeys.indexOf(remembered.itemKey)
    if (keyIndex >= 0) return keyIndex
    if (!allowIndexFallback) return null
    return remembered.itemIndex.coerceIn(0, itemKeys.lastIndex)
}

/**
 * True when the Home vertical feed is not at its absolute top position (item 0, offset 0).
 * A feed with no items is left untouched, so an absent hero/placeholder can never be scrolled
 * into an invalid state.
 */
internal fun homeFeedNeedsTopReset(
    firstVisibleItemIndex: Int,
    firstVisibleItemScrollOffset: Int,
): Boolean = firstVisibleItemIndex != 0 || firstVisibleItemScrollOffset != 0

/**
 * Coordinated upper-focus reveal for the Home LazyColumn. When D-pad focus returns from lower
 * Home content into the hero or the persistent Home header, the actual Home LazyListState is
 * snapped to item 0 / offset 0 without animation. The ownership check before and after the call
 * lets a deliberate move back into lower content cancel the handoff, and the caller keys the
 * effect by focus generation so repeated hero-action focus changes at the top are no-ops.
 */
internal suspend fun restoreHomeFeedTopOnUpperFocus(
    listState: LazyListState,
    isStillOwned: () -> Boolean,
): Boolean {
    if (!isStillOwned()) return false
    if (listState.layoutInfo.totalItemsCount <= 0) return false
    if (!homeFeedNeedsTopReset(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)) {
        return false
    }
    listState.scrollToItem(0, 0)
    return isStillOwned() &&
        listState.firstVisibleItemIndex == 0 &&
        listState.firstVisibleItemScrollOffset == 0
}

/**
 * Reveals the Home hero at the top of the vertical list, waits until the item is actually placed,
 * verifies ownership was not taken over by a deliberate user move, then requests focus. This is
 * the deterministic fallback for a vanished remembered row, including when the hero starts offscreen.
 */
internal suspend fun revealAndFocusHomeHero(
    listState: LazyListState,
    isFocusOwnershipLost: () -> Boolean,
    requestFocus: () -> Boolean,
): Boolean {
    if (isFocusOwnershipLost()) return false
    listState.scrollToItem(0)
    snapshotFlow {
        listState.layoutInfo.visibleItemsInfo.any { it.key == "hero" }
    }.first { it }
    withFrameNanos { }
    if (isFocusOwnershipLost()) return false
    return requestFocus()
}

/**
 * Reveals a remembered card inside one Home row, waits for its actual placement, rechecks that
 * restoration still owns focus, then requests it. A deliberate user move updates navigation
 * memory and cancels this handoff instead of being overwritten.
 */
internal suspend fun focusHomeRowCard(
    listState: LazyListState,
    targetIndex: Int,
    targetKey: String,
    isFocusOwnershipLost: () -> Boolean,
    requestFocus: () -> Boolean,
): Boolean {
    if (isFocusOwnershipLost()) return false
    if (listState.layoutInfo.visibleItemsInfo.none {
            it.key == targetKey || it.index == targetIndex
        }
    ) {
        listState.scrollToItem(targetIndex)
    }
    snapshotFlow {
        listState.layoutInfo.visibleItemsInfo.any {
            it.key == targetKey || it.index == targetIndex
        }
    }.first { it }
    withFrameNanos { }
    if (isFocusOwnershipLost()) return false
    return requestFocus()
}

/** Live ownership check for one Home restoration handoff. */
internal fun homeFocusOwnershipLost(
    expected: NavigationPosition,
    current: NavigationPosition,
    railFocusBaseline: Long,
    currentRailFocusRevision: Long,
): Boolean = current != expected || currentRailFocusRevision != railFocusBaseline

/**
 * One-shot logical return intent for Home's notification bell. It survives the notification
 * center round-trip because it lives above Home composition, but it is consumed only by an actual
 * Home focus event (the requested bell or a deliberate move elsewhere).
 */
internal class HomeNotificationReturnOwner {
    private var pending = false

    fun request() {
        pending = true
    }

    fun cancel() {
        pending = false
    }

    fun isPending(): Boolean = pending
}

/** One Home focus region; header chrome and hero actions share the upper region. */
internal enum class HomeFocusRegion {
    NONE,
    HEADER,
    HERO,
    LOWER,
    ;

    val isUpper: Boolean get() = this == HEADER || this == HERO
}

/**
 * Minimal-reveal distance shared by Home's scoped focus relocation. It returns zero whenever the
 * focused child is already fully visible inside the optional overscan margin, so leanback's
 * pivot-to-30% policy cannot move the Home hero or a full-width row on child-to-child focus.
 * Offscreen/edge-clipped children still receive the exact reveal distance; a target larger than
 * the safe viewport is left stationary instead of oscillating.
 */
internal fun homeMinimalBringIntoViewDistance(
    offset: Float,
    size: Float,
    containerSize: Float,
    marginPx: Float = 0f,
): Float {
    if (!offset.isFinite() || !size.isFinite() || !containerSize.isFinite() || containerSize <= 0f) {
        return 0f
    }
    val safeSize = size.coerceAtLeast(0f)
    val safeMargin = marginPx.coerceIn(0f, containerSize / 2f)
    val viewportStart = safeMargin
    val viewportEnd = containerSize - safeMargin
    val start = offset
    val end = offset + safeSize
    return when {
        start >= viewportStart && end <= viewportEnd -> 0f
        start < viewportStart && end > viewportEnd -> 0f
        start < viewportStart -> start - viewportStart
        else -> end - viewportEnd
    }
}

/**
 * Home horizontal shelf edge padding: the transferred section gutter plus the existing 5dp
 * internal row breathing room, applied symmetrically from the physical viewport edges.
 */
internal fun homeRowContentPaddingDp(horizontalGutterDp: Float): Float =
    horizontalGutterDp.coerceAtLeast(0f) + 5f

/** Minimum breathing room added outside the measured TV focus edge/keyline for lower Home rows. */
internal const val HOME_TV_ROW_REVEAL_MIN_BREATHING_DP = 6f

/**
 * Measured safe vertical clearance for a focused TV Home row. It is derived from the actual
 * inset pale focus edge plus dark keyline (drawn inside the card bounds) and a bounded, design-unit
 * scaled breathing gap; never a device-specific magic offset.
 */
internal fun homeTvRowRevealMarginDp(unitDp: Float, density: Float): Float {
    val focusBandDp = v6FocusEdgeWidthDp(
        unitDp = unitDp.coerceAtLeast(1f),
        density = density.coerceAtLeast(0.1f),
        isTelevision = true,
    ).value + V6_FOCUS_INNER_KEYLINE.value
    val breathingDp = (unitDp.coerceAtLeast(1f) * 0.45f)
        .coerceIn(HOME_TV_ROW_REVEAL_MIN_BREATHING_DP, 12f)
    return focusBandDp + breathingDp
}

/**
 * Exact minimal vertical correction for one measured TV Home row item that includes both its
 * heading and complete focused card bounds. Returns zero whenever the complete row already sits
 * inside the safe viewport band, so already-safe content remains stationary. When the row is
 * taller than the safe band the heading/top edge wins so the focused row's own heading stays
 * visible instead of scrolling it away.
 */
internal fun homeTvRowRevealCorrection(
    rowTop: Int,
    rowBottom: Int,
    viewportStart: Int,
    viewportEnd: Int,
    marginPx: Int,
): Int {
    if (rowBottom <= rowTop || viewportEnd <= viewportStart) return 0
    val window = viewportEnd - viewportStart
    val safeMargin = marginPx.coerceAtLeast(0).coerceAtMost(window / 2)
    val revealStart = viewportStart + safeMargin
    val revealEnd = viewportEnd - safeMargin
    return when {
        rowTop < revealStart -> rowTop - revealStart
        rowBottom > revealEnd -> rowBottom - revealEnd
        else -> 0
    }
}

/**
 * True when the focused TV Home row is not yet attached or its measured row bounds would need a
 * reveal correction. A row already safely inside the reveal window returns false so horizontal
 * focus moves inside that row never rearm the row-reveal transaction/recomposition, while a
 * not-yet-visible or still-offscreen row (including a second focus event during entry) still
 * requests the accepted reveal.
 */
internal fun homeTvRowRevealNeeded(
    rowTop: Int?,
    rowBottom: Int?,
    viewportStart: Int,
    viewportEnd: Int,
    marginPx: Int,
): Boolean {
    if (rowTop == null || rowBottom == null || rowBottom <= rowTop) return true
    return homeTvRowRevealCorrection(
        rowTop = rowTop,
        rowBottom = rowBottom,
        viewportStart = viewportStart,
        viewportEnd = viewportEnd,
        marginPx = marginPx,
    ) != 0
}

/** End-of-list padding that keeps the final TV row heading/card fully inside the safe viewport. */
internal fun homeTvEndOfListClearanceDp(
    unitDp: Float,
    safeBottomInsetDp: Float,
    revealMarginDp: Float,
): Float = maxOf(
    unitDp.coerceAtLeast(0f) * 3f,
    safeBottomInsetDp.coerceAtLeast(0f),
    revealMarginDp.coerceAtLeast(0f) + HOME_TV_ROW_REVEAL_MIN_BREATHING_DP,
)

/** Home vertical-feed scope: never pivot-scroll an already-visible hero/action child. */
internal object HomeFeedBringIntoViewSpec : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        homeMinimalBringIntoViewDistance(offset, size, containerSize)
}

/** Home horizontal-row scope: reveal the focused card with the measured safe overscan margin. */
internal class HomeRowBringIntoViewSpec(
    private val marginPx: Float,
) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
        homeMinimalBringIntoViewDistance(offset, size, containerSize, marginPx)
}

/**
 * One Home entry/return focus intent plus the real focus-region events that can cancel it.
 *
 * Only a fresh Home composition with a remembered non-blank row arms the entry intent. Catalog
 * or model publication, metadata arrival, loading changes and hero rotation are not entry events
 * and therefore never re-arm it. A successful handoff consumes it. A real header/rail focus
 * cancels it. A real content focus retires it once actual focus has landed on a concrete control,
 * even when that control shares the remembered hero/item position (for example Favorite versus a
 * pending primary action). While the user is on chrome, row restoration is also blocked even if
 * the entry intent was already consumed, so a later model publication cannot pull focus back into
 * the page.
 *
 * [initialEntryIntent] lets the notification-return path keep ordinary content/hero restoration
 * disarmed while the bell owns the return. [onFocusEvent] lets that scoped owner cancel its
 * pending return when a real focus event lands anywhere else.
 */
internal class HomeFocusRestoreOwner(
    remembered: NavigationPosition,
    initialEntryIntent: Boolean = remembered.rowKey.isNotBlank(),
    private val onFocusEvent: (() -> Unit)? = null,
    private val onContentRegionFocused: ((Boolean) -> Unit)? = null,
    private val onContentPositionFocused: ((NavigationPosition?) -> Unit)? = null,
) {
    private val expected = remembered
    private var entryIntent = initialEntryIntent
    private var competingRestoreSuppressed = !initialEntryIntent
    private var chromeFocused = false
    private var contentFocusOutsideNavigation = false
    private var focusRegion = HomeFocusRegion.NONE

    fun onHeaderFocused() {
        onFocusEvent?.invoke()
        competingRestoreSuppressed = false
        chromeFocused = true
        entryIntent = false
        // Header child-to-child focus moves remain in the same upper region and never re-fire
        // upper-region entry ownership.
        focusRegion = HomeFocusRegion.HEADER
    }

    fun onRailFocused() {
        onFocusEvent?.invoke()
        competingRestoreSuppressed = false
        chromeFocused = true
        entryIntent = false
        focusRegion = HomeFocusRegion.HEADER
    }

    fun onContentFocused(position: NavigationPosition?) {
        onFocusEvent?.invoke()
        onContentPositionFocused?.invoke(position)
        competingRestoreSuppressed = false
        chromeFocused = false
        contentFocusOutsideNavigation = position == null
        // Actual focus has landed on a concrete content control. Retire the pending entry intent
        // even when the position equals the remembered target: primary and Favorite share the
        // same hero position, so position equality alone cannot distinguish the sibling control.
        entryIntent = false
        val region = if (position?.rowKey == "hero") HomeFocusRegion.HERO else HomeFocusRegion.LOWER
        if (region != focusRegion) {
            focusRegion = region
            onContentRegionFocused?.invoke(region.isUpper)
        }
    }

    /** Entry/return restoration: hero fallback and the first row handoff. */
    fun canRestoreEntry(
        current: NavigationPosition,
        railFocusBaseline: Long,
        currentRailFocusRevision: Long,
    ): Boolean = entryIntent &&
        !competingRestoreSuppressed &&
        !chromeFocused &&
        !contentFocusOutsideNavigation &&
        !homeFocusOwnershipLost(
            expected = expected,
            current = current,
            railFocusBaseline = railFocusBaseline,
            currentRailFocusRevision = currentRailFocusRevision,
        )

    /**
     * Row-level restoration/reveal. A consumed entry intent does not block ordinary in-page
     * content updates, but chrome or a non-navigation content control does.
     */
    fun canRestoreRow(
        remembered: NavigationPosition,
        current: NavigationPosition,
        railFocusBaseline: Long,
        currentRailFocusRevision: Long,
    ): Boolean = remembered.rowKey.isNotBlank() &&
        !competingRestoreSuppressed &&
        !chromeFocused &&
        !contentFocusOutsideNavigation &&
        !homeFocusOwnershipLost(
            expected = remembered,
            current = current,
            railFocusBaseline = railFocusBaseline,
            currentRailFocusRevision = currentRailFocusRevision,
        )

    fun onRestored() {
        entryIntent = false
    }
}

/**
 * One Home restoration focus request. Only an actual true result consumes the owner's entry
 * intent. A non-throwing false or a thrown request is not a successful handoff and must leave the
 * intent available for a later legitimate attempt.
 */
internal fun requestHomeRestoreFocus(
    requestFocus: () -> Boolean,
    onRestored: () -> Unit,
): Boolean {
    val focused = runCatching { requestFocus() }.getOrDefault(false)
    if (focused) onRestored()
    return focused
}

/** True when a row's first logical card is outside the row's current composed viewport. */
internal fun homeRowFirstCardNeedsReveal(visibleIndices: Iterable<Int>): Boolean =
    0 !in visibleIndices

/**
 * Actual row-level first-card handoff action. It reveals a horizontally scrolled-away first
 * card, waits for real composition, requests focus, and then waits for the card's own focus
 * callback before reporting success.
 */
internal suspend fun focusHomeRowFirstCard(
    firstCardVisible: () -> Boolean,
    revealFirstCard: suspend () -> Unit,
    awaitFirstCard: suspend () -> Unit,
    requestFocus: () -> Boolean,
    awaitFocused: suspend () -> Unit,
): Boolean {
    if (!firstCardVisible()) revealFirstCard()
    awaitFirstCard()
    if (!requestFocus()) return false
    awaitFocused()
    return true
}

/**
 * One real Home row's focus owner. Rows attach a suspending first-card focus action; the
 * parent handoff cannot complete until that action has revealed/awaited the actual card and
 * verified focus.
 */
internal class HomeRowFocusTarget {
    private var focusFirstCardAction: (suspend () -> Boolean)? = null

    fun attach(action: suspend () -> Boolean) {
        focusFirstCardAction = action
    }

    fun detach() {
        focusFirstCardAction = null
    }

    suspend fun focusFirstCard(): Boolean = focusFirstCardAction?.invoke() ?: false
}

/**
 * Production empty-row handoff: vertical row availability, then the row's real first-card
 * focus action, otherwise the Home navigation entry. It returns true only after the chosen
 * target reports verified focus.
 */
internal class HomeEmptyRowFocusHandoff(
    private val ensureRowAvailable: suspend (rowKey: String) -> Boolean,
    private val focusRowFirstCard: suspend (rowKey: String) -> Boolean,
    private val focusHomeEntry: suspend () -> Boolean,
) {
    suspend fun run(targetRow: String?): Boolean {
        if (targetRow == null) return focusHomeEntry()
        if (!ensureRowAvailable(targetRow)) return false
        return focusRowFirstCard(targetRow)
    }
}
