package sa.hulksa.player.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.StatFs
import android.util.Log
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.absoluteOffset
import sa.hulksa.player.ui.adaptive.V6HeaderUtilityPolicy
import sa.hulksa.player.ui.adaptive.V6CategoryPaneMode
import sa.hulksa.player.ui.adaptive.V6PaneRect
import sa.hulksa.player.ui.adaptive.V6ScreenPaneMode
import sa.hulksa.player.ui.adaptive.v6CategoryPaneMode
import sa.hulksa.player.ui.adaptive.v6ContentGridColumns
import sa.hulksa.player.ui.adaptive.v6LocalPanePlan
import sa.hulksa.player.ui.adaptive.AstraDeviceFamily
import sa.hulksa.player.ui.adaptive.astraAppliedInset
import sa.hulksa.player.ui.adaptive.astraContentPaddingU
import sa.hulksa.player.ui.adaptive.astraContinueRailVisibleCards
import sa.hulksa.player.ui.adaptive.astraFamily
import sa.hulksa.player.ui.adaptive.astraHeaderFlexibleTabs
import sa.hulksa.player.ui.adaptive.astraHeaderLite
import sa.hulksa.player.ui.adaptive.astraHeaderSlimRow
import sa.hulksa.player.ui.adaptive.astraHeaderSpec
import sa.hulksa.player.ui.adaptive.astraHeroSpec
import sa.hulksa.player.ui.adaptive.astraRailHeadingGapU
import sa.hulksa.player.ui.adaptive.astraSectionSpacingU
import sa.hulksa.player.ui.adaptive.v6CatalogGridColumnCount
import sa.hulksa.player.ui.adaptive.v6TvPosterColumnCount
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import sa.hulksa.player.BuildConfig
import sa.hulksa.player.CatalogFailure
import sa.hulksa.player.HulkUiState
import sa.hulksa.player.MainDestination
import sa.hulksa.player.data.AccountProfileStateScope
import sa.hulksa.player.data.DownloadActionIntent
import sa.hulksa.player.data.FavoriteMutationOutcome
import sa.hulksa.player.data.FavoriteMutationStatus
import sa.hulksa.player.data.GrowthAction
import sa.hulksa.player.data.HomeHeroMetadataStore
import sa.hulksa.player.R
import sa.hulksa.player.hulkPerfLog
import sa.hulksa.player.homePlaceholderMode
import sa.hulksa.player.homePresentationTransitionPending
import sa.hulksa.player.HomePlaceholderMode
import sa.hulksa.player.data.HomeHeroTechnicalMetadata
import sa.hulksa.player.data.LocalEpisodeNotification
import sa.hulksa.player.data.OperationsAnnouncement
import sa.hulksa.player.data.OperationsAnnouncementSeverity
import sa.hulksa.player.data.OperationsDownloadStatus
import sa.hulksa.player.data.OperationsDownloadUiState
import sa.hulksa.player.data.OperationsUpdateConfig
import sa.hulksa.player.data.OperationsUpdateDecision
import sa.hulksa.player.data.GrowthDestination
import sa.hulksa.player.data.RenewalBannerContent
import sa.hulksa.player.data.evaluateRenewalBanner
import sa.hulksa.player.data.link
import sa.hulksa.player.data.resolveGrowthAction
import sa.hulksa.player.model.CapabilityFinding
import sa.hulksa.player.model.CapabilityStatus
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.data.VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID
import sa.hulksa.player.data.providerContentIdentity
import sa.hulksa.player.data.providerStableIdentity
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.DiagnosticIssue
import sa.hulksa.player.model.DiagnosticSeverity
import sa.hulksa.player.model.DiagnosticsState
import sa.hulksa.player.model.DownloadScheduleMode
import sa.hulksa.player.model.DownloadSettings
import sa.hulksa.player.model.FeatureRecommendation
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.model.OfflineDownload
import sa.hulksa.player.model.OfflineStatus
import sa.hulksa.player.model.ServerDiagnosticsReport
import sa.hulksa.player.ui.HomeMessagePresentationState
import sa.hulksa.player.ui.LocalProfileSwitchRequester
import sa.hulksa.player.ui.MobileInlineTopActions
import sa.hulksa.player.ui.mobileInlineTopActionsFitSingleRow
import sa.hulksa.player.ui.stableMobileNavigationReservedHeight
import sa.hulksa.player.ui.adaptive.HulkNavigationType
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.adaptive.v6HeaderUtilityPolicy
import sa.hulksa.player.ui.adaptive.v6TabRevealScrollTargetPx
import sa.hulksa.player.ui.adaptive.v6EditorialWidthCapDp
import sa.hulksa.player.ui.adaptive.v6GridColumnCount
import sa.hulksa.player.ui.adaptive.v6WindowBucket
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.BrandBadge
import sa.hulksa.player.ui.components.TvFittedBrandMark
import sa.hulksa.player.ui.components.rememberV6HeaderVector
import sa.hulksa.player.ui.components.TvRailBrandTile
import sa.hulksa.player.ui.components.TvRailDestinationItem
import sa.hulksa.player.ui.components.TvRailSurface
import sa.hulksa.player.ui.components.ChannelLogo
import sa.hulksa.player.ui.components.ChannelListItem
import sa.hulksa.player.ui.components.RemoteSelectGestureLatch
import sa.hulksa.player.ui.components.v6ChannelRowMotionEnabled
import sa.hulksa.player.ui.components.V6EmptyState
import sa.hulksa.player.ui.components.UniversalPosterCard
import sa.hulksa.player.ui.components.MoviesCatalogBoxedCard
import sa.hulksa.player.ui.components.SeriesCatalogBoxedCard
import sa.hulksa.player.ui.components.BoxedCardArtworkBadge
import sa.hulksa.player.ui.components.BoxedHistoryCard
import sa.hulksa.player.ui.components.seriesHistoryIdentityText
import sa.hulksa.player.ui.components.historyPrimaryTitle
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.components.V6CategoryRow
import sa.hulksa.player.ui.components.V6_CATEGORY_ROW_CONTENT_GAP_U
import sa.hulksa.player.ui.components.V6_CATEGORY_ROW_HORIZONTAL_PADDING_U
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.components.v6FocusEdgeWidthDp
import sa.hulksa.player.ui.components.v6FocusFillColor
import sa.hulksa.player.ui.components.v6SheetSurface
import sa.hulksa.player.ui.components.goldFocusEdge
import sa.hulksa.player.ui.components.HulkTextField
import sa.hulksa.player.ui.components.LiveChannelHomeCard
import sa.hulksa.player.ui.components.V6ChannelRowTitleLayout
import sa.hulksa.player.ui.components.HOME_CHANNEL_FOOTER_WRAP_GAP_DP
import sa.hulksa.player.ui.components.HOME_CHANNEL_LIVE_ICON_GAP_DP
import sa.hulksa.player.ui.components.HOME_CHANNEL_QUALITY_GAP_DP
import sa.hulksa.player.ui.components.HOME_CHANNEL_TITLE_FOOTER_GAP_DP
import sa.hulksa.player.ui.components.homeChannelLiveFontSizeSp
import sa.hulksa.player.ui.components.homeChannelLiveIconDp
import sa.hulksa.player.ui.components.homeChannelLiveLineHeightSp
import sa.hulksa.player.ui.components.homeChannelTitleFontSizeSp
import sa.hulksa.player.ui.components.homeChannelTitleLineHeightSp
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayTitle
import sa.hulksa.player.ui.theme.v6HomeChannelCardPresentation
import sa.hulksa.player.ui.theme.NeoNeutralSurfaces
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.foundation.layout.navigationBarsPadding
import sa.hulksa.player.ui.theme.v6DisplayCategoryName

internal const val FAVORITES_CATEGORY_ID = "__hulk_favorites__"
internal const val CONTINUE_CATEGORY_ID = "__hulk_continue__"
internal const val TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP = 14f
internal val TV_PAGE_GUTTER = 8.dp
private val TV_LIVE_ACTION_INSET = 8.dp

/** Keeps the resting chip position unchanged while extending only the scroll viewport. */
internal data class CategorySidebarUnderlapPolicy(
    val viewportExtraDp: Float,
    val startContentPaddingDp: Float,
)

internal fun categorySidebarUnderlapPolicy(
    isTv: Boolean,
    railExpandedWidthDp: Float,
    baseContentPaddingDp: Float,
    parentHorizontalInsetDp: Float = TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP,
): CategorySidebarUnderlapPolicy {
    val safeBasePadding = baseContentPaddingDp.coerceAtLeast(0f)
    val viewportExtra = if (isTv) {
        railExpandedWidthDp.coerceAtLeast(0f) + parentHorizontalInsetDp.coerceAtLeast(0f)
    } else {
        0f
    }
    return CategorySidebarUnderlapPolicy(
        viewportExtraDp = viewportExtra,
        startContentPaddingDp = safeBasePadding + viewportExtra,
    )
}

@Composable
internal fun rememberCategorySidebarUnderlap(
    isTv: Boolean,
    baseContentPadding: Dp,
): CategorySidebarUnderlapPolicy {
    val adaptiveUi = LocalAdaptiveUi.current
    return remember(
        isTv,
        baseContentPadding,
        adaptiveUi.screenWidthDp,
        adaptiveUi.screenHeightDp,
    ) {
        categorySidebarUnderlapPolicy(
            isTv = isTv,
            railExpandedWidthDp = tvRailMetrics(
                screenWidthDp = adaptiveUi.screenWidthDp,
                screenHeightDp = adaptiveUi.screenHeightDp,
            ).expandedWidthDp,
            baseContentPaddingDp = baseContentPadding.value,
        )
    }
}

/**
 * Measures the LazyRow through the sidebar-side inset while reporting its original width upstream.
 * The rail remains responsible for visually occluding chips that scroll into this extra viewport.
 */
internal fun Modifier.extendCategoryViewportTowardStart(extraWidth: Dp): Modifier {
    if (extraWidth <= 0.dp) return this
    return layout { measurable, constraints ->
        val extraWidthPx = extraWidth.roundToPx().coerceAtLeast(0)
        if (extraWidthPx == 0 || !constraints.hasBoundedWidth) {
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.placeRelative(0, 0)
            }
        } else {
            val placeable = measurable.measure(
                constraints.copy(
                    minWidth = constraints.minWidth + extraWidthPx,
                    maxWidth = constraints.maxWidth + extraWidthPx,
                ),
            )
            val reportedWidth = (placeable.width - extraWidthPx)
                .coerceIn(constraints.minWidth, constraints.maxWidth)
            layout(reportedWidth, placeable.height) {
                placeable.placeRelative(-extraWidthPx, 0)
            }
        }
    }
}

internal data class CategoryContentFocusRequest(
    val categoryId: String?,
    val requestId: Long,
    val focusFirstItem: Boolean,
)

private data class CatalogSearchDoneRequest(
    val requestId: Long,
    val input: CatalogScreenModelInput,
)

internal data class CategoryFocusTarget(
    val categoryId: String?,
    val index: Int,
    val requester: FocusRequester,
)

internal data class CategoryFocusRestoreRequest(
    val categoryId: String?,
    val requestId: Long,
    val scrollCompleted: Boolean = false,
    val targetPlaced: Boolean = false,
)

internal class CategoryFocusRestoreController {
    var job: Job? = null
    var resolveTarget: (() -> CategoryFocusTarget?)? = null
    var restore: ((() -> Unit) -> Boolean)? = null
    var pendingRequest by mutableStateOf<CategoryFocusRestoreRequest?>(null)
        private set
    var focusedCategoryId by mutableStateOf<String?>(null)
        private set
    // The exact chip that owned focus when the bar was left. It stays eligible only for the
    // same-section return; ordinary entry still restores the selected category. The boolean is
    // required because the "All" category's legitimate id is null.
    var retainedOriginCategoryId by mutableStateOf<String?>(null)
        private set
    var hasRetainedOrigin by mutableStateOf(false)
        private set

    private var lastFocusedCategoryId: String? = null
    private var ordinaryExitPending = false
    private var nextRequestId = 0L
    private val placedTargets = mutableSetOf<String?>()
    private var suppressBringIntoViewFor: Pair<Long, String?>? = null
    private var focusDispatchActive = false
    private var focusDispatchCategoryId: String? = null

    fun requestFromSource(): Boolean = restore?.invoke({}) == true

    fun onTargetFocusChanged(categoryId: String?, isFocused: Boolean) {
        if (isFocused) {
            focusedCategoryId = categoryId
            lastFocusedCategoryId = categoryId
        } else if (focusedCategoryId == categoryId) {
            focusedCategoryId = null
        }
    }

    fun retainLastFocusedOrigin() {
        retainedOriginCategoryId = lastFocusedCategoryId
        hasRetainedOrigin = true
    }

    fun clearRetainedOrigin() {
        retainedOriginCategoryId = null
        hasRetainedOrigin = false
    }

    /** Marks an explicit non-rail destination such as the notice Retry control. */
    fun requestOrdinaryFocus(request: () -> Boolean): Boolean {
        ordinaryExitPending = true
        val requested = runCatching(request).getOrDefault(false)
        if (!requested) ordinaryExitPending = false
        return requested
    }

    fun consumeOrdinaryExit(): Boolean {
        val pending = ordinaryExitPending
        ordinaryExitPending = false
        return pending
    }

    fun hasPendingTarget(categoryId: String?): Boolean =
        pendingRequest?.let { it.categoryId == categoryId } == true

    fun begin(categoryId: String?): CategoryFocusRestoreRequest {
        nextRequestId += 1L
        return CategoryFocusRestoreRequest(
            categoryId = categoryId,
            requestId = nextRequestId,
            targetPlaced = categoryId in placedTargets,
        ).also { pendingRequest = it }
    }

    fun markTargetPlaced(categoryId: String?) {
        placedTargets += categoryId
        val request = pendingRequest ?: return
        if (request.categoryId == categoryId && !request.targetPlaced) {
            pendingRequest = request.copy(targetPlaced = true)
        }
    }

    fun markTargetDetached(categoryId: String?) {
        placedTargets -= categoryId
        if (focusedCategoryId == categoryId) focusedCategoryId = null
        val request = pendingRequest ?: return
        if (request.categoryId == categoryId && request.targetPlaced) {
            pendingRequest = request.copy(targetPlaced = false)
        }
    }

    fun markScrollCompleted(requestId: Long) {
        val request = pendingRequest
        if (request?.requestId == requestId && !request.scrollCompleted) {
            pendingRequest = request.copy(scrollCompleted = true)
        }
    }

    fun readyRequestId(categoryId: String?): Long? = pendingRequest
        ?.takeIf { it.categoryId == categoryId && it.scrollCompleted && it.targetPlaced }
        ?.requestId

    fun isDispatchingFocusTo(categoryId: String?): Boolean =
        focusDispatchActive && focusDispatchCategoryId == categoryId

    fun beginFocusDispatch(categoryId: String?) {
        focusDispatchActive = true
        focusDispatchCategoryId = categoryId
    }

    fun endFocusDispatch() {
        focusDispatchActive = false
        focusDispatchCategoryId = null
    }

    fun armBringIntoViewSuppression(requestId: Long, categoryId: String?) {
        suppressBringIntoViewFor = requestId to categoryId
    }

    fun consumeBringIntoViewSuppression(categoryId: String?): Boolean {
        val armed = suppressBringIntoViewFor ?: return false
        if (armed.second != categoryId) return false
        suppressBringIntoViewFor = null
        return true
    }

    fun clearBringIntoViewSuppression(requestId: Long) {
        if (suppressBringIntoViewFor?.first == requestId) suppressBringIntoViewFor = null
    }

    fun complete(requestId: Long) {
        if (pendingRequest?.requestId == requestId) pendingRequest = null
    }

    fun cancel() {
        job?.cancel()
        job = null
        pendingRequest = null
        suppressBringIntoViewFor = null
        endFocusDispatch()
    }
}

/**
 * One effective category-group exit callback. The saved child and the origin decision must run
 * together; separate Compose focusProperties nodes would let property precedence shadow one.
 */
internal fun applyCategoryGroupExit(
    saveFocusedChild: () -> Unit,
    ordinaryExit: Boolean,
    clearRetainedOrigin: () -> Unit,
    retainLastFocusedOrigin: () -> Unit,
) {
    saveFocusedChild()
    if (ordinaryExit) clearRetainedOrigin() else retainLastFocusedOrigin()
}

internal fun canCategoryChipReceiveFocus(
    isTv: Boolean,
    categoryBarHasFocus: Boolean,
    restorePending: Boolean,
    selectedId: String?,
    chipId: String?,
    retainedOriginId: String? = null,
    retainedOriginActive: Boolean = false,
): Boolean = !isTv ||
    selectedId == chipId ||
    (
        !restorePending &&
            (
                (retainedOriginActive && retainedOriginId == chipId) ||
                    categoryBarHasFocus
                )
        )

@Composable
internal fun Modifier.categoryFocusTarget(
    isTv: Boolean,
    categoryId: String?,
    requester: FocusRequester,
    controller: CategoryFocusRestoreController,
): Modifier {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val readyRequestId = controller.readyRequestId(categoryId)

    DisposableEffect(controller, categoryId) {
        onDispose { controller.markTargetDetached(categoryId) }
    }
    LaunchedEffect(isTv, categoryId, requester, readyRequestId) {
        if (!isTv || readyRequestId == null) return@LaunchedEffect
        val target = controller.resolveTarget?.invoke() ?: return@LaunchedEffect
        if (target.categoryId != categoryId || target.requester !== requester) return@LaunchedEffect

        controller.armBringIntoViewSuppression(readyRequestId, categoryId)
        controller.beginFocusDispatch(categoryId)
        val focused = try {
            runCatching { requester.requestFocus() }.getOrDefault(false)
        } finally {
            controller.endFocusDispatch()
        }
        if (!focused) controller.clearBringIntoViewSuppression(readyRequestId)
        controller.complete(readyRequestId)
    }

    return focusRequester(requester).then(
        if (isTv) {
            Modifier
                .bringIntoViewRequester(bringIntoViewRequester)
                .onGloballyPositioned { controller.markTargetPlaced(categoryId) }
                .onFocusChanged { focusState ->
                    controller.onTargetFocusChanged(categoryId, focusState.isFocused)
                    if (focusState.isFocused && !controller.consumeBringIntoViewSuppression(categoryId)) {
                        scope.launch { bringIntoViewRequester.bringIntoView() }
                    }
                }
        } else {
            Modifier
        },
    )
}

@Composable
private fun Modifier.categoryChipFocus(
    isTv: Boolean,
    categoryId: String?,
    selectedId: String?,
    categoryBarHasFocus: Boolean,
    requester: FocusRequester,
    controller: CategoryFocusRestoreController,
    allowInitialEntry: Boolean = false,
    categoryBarHasFocusProvider: (() -> Boolean)? = null,
): Modifier {
    val retainedOriginId = controller.retainedOriginCategoryId
    val retainedOriginActive = controller.hasRetainedOrigin
    return categoryFocusTarget(isTv, categoryId, requester, controller)
        .focusProperties {
            canFocus = allowInitialEntry || canCategoryChipReceiveFocus(
                isTv = isTv,
                categoryBarHasFocus = categoryBarHasFocusProvider?.invoke() ?: categoryBarHasFocus,
                restorePending = controller.pendingRequest != null,
                selectedId = selectedId,
                chipId = categoryId,
                retainedOriginId = retainedOriginId,
                retainedOriginActive = retainedOriginActive,
            )
        }
        .onFocusChanged { focusState ->
            // Once a chip owns focus again, the retained exact-origin allowance has served its
            // purpose. Ordinary entry restores the selected category through onEnter.
            if (focusState.isFocused) controller.clearRetainedOrigin()
        }
}

internal fun restoreSelectedCategoryFocus(
    listState: LazyListState,
    scope: CoroutineScope,
    controller: CategoryFocusRestoreController,
    cancelDefaultEntry: () -> Unit,
): Boolean {
    fun resolveTarget(): CategoryFocusTarget? = controller.resolveTarget?.invoke()
    fun isVisible(index: Int): Boolean =
        listState.layoutInfo.visibleItemsInfo.any { it.index == index }

    val directTarget = resolveTarget() ?: return false
    if (controller.isDispatchingFocusTo(directTarget.categoryId)) return true
    if (controller.hasPendingTarget(directTarget.categoryId)) {
        cancelDefaultEntry()
        return true
    }

    controller.cancel()
    if (isVisible(directTarget.index)) {
        controller.beginFocusDispatch(directTarget.categoryId)
        val focused = try {
            runCatching { directTarget.requester.requestFocus() }.getOrDefault(false)
        } finally {
            controller.endFocusDispatch()
        }
        if (focused) return true
    }

    val request = controller.begin(directTarget.categoryId)
    cancelDefaultEntry()
    if (isVisible(directTarget.index)) {
        controller.markScrollCompleted(request.requestId)
        return true
    }

    controller.job = scope.launch {
        val target = resolveTarget()
        if (target == null || target.categoryId != request.categoryId) {
            controller.complete(request.requestId)
            return@launch
        }

        listState.scrollToItem(target.index)
        val resolvedAfterScroll = resolveTarget()
        if (resolvedAfterScroll != null && resolvedAfterScroll.categoryId == request.categoryId) {
            controller.markScrollCompleted(request.requestId)
        } else {
            controller.complete(request.requestId)
        }
    }
    return true
}

private fun launchGrowthUrl(context: android.content.Context, url: String): Boolean = runCatching {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    true
}.getOrDefault(false)

internal data class TvPageSafeInsets(
    val horizontalDp: Float,
    val verticalDp: Float,
)

internal fun tvPageSafeInsets(
    screenWidthDp: Int,
    screenHeightDp: Int,
): TvPageSafeInsets {
    val width = screenWidthDp.coerceAtLeast(1).toFloat()
    val height = screenHeightDp.coerceAtLeast(1).toFloat()
    val widthPressure = ((1280f - width) / 320f).coerceIn(0f, 1f)
    val heightPressure = ((720f - height) / 180f).coerceIn(0f, 1f)
    val compactPressure = maxOf(widthPressure, heightPressure)

    return TvPageSafeInsets(
        horizontalDp = 8f + (10f * compactPressure),
        verticalDp = 8f + (8f * compactPressure),
    )
}

private fun AndroidKeyEvent.isRemoteSelectKeyCode(): Boolean =
    keyCode == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_ENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_SPACE

@Composable
private fun Modifier.adaptiveTvPageSafePadding(
    isTv: Boolean,
    mobileHorizontal: Dp,
    mobileVertical: Dp = mobileHorizontal,
): Modifier {
    val adaptiveUi = LocalAdaptiveUi.current
    val safeInsets = tvPageSafeInsets(
        screenWidthDp = adaptiveUi.screenWidthDp,
        screenHeightDp = adaptiveUi.screenHeightDp,
    )
    return padding(
        horizontal = if (isTv) safeInsets.horizontalDp.dp else mobileHorizontal,
        vertical = if (isTv) safeInsets.verticalDp.dp else mobileVertical,
    )
}

internal fun tvRailLogoSizeDp(screenWidthDp: Int): Float =
    (screenWidthDp.coerceAtLeast(1) / 32f).coerceIn(28f, 60f)

data class NavigationPosition(
    val rowKey: String = "",
    val rowIndex: Int = 0,
    val itemKey: String = "",
    val itemIndex: Int = 0,
    /** Saved first-visible viewport index (Search grids / TV Live list); -1 when unused. */
    val viewportItemIndex: Int = -1,
    /** Saved first-visible pixel offset paired with [viewportItemIndex]. */
    val viewportItemScrollOffset: Int = 0,
    /** Saved stable key of the first-visible item for an exact viewport snapshot; empty when unused. */
    val viewportItemKey: String = "",
    /** Saved profile/category/query context paired with the exact viewport snapshot. */
    val viewportContextKey: String = "",
    /** Saved layout signature (viewport size/font scale) paired with the exact viewport snapshot. */
    val viewportLayoutKey: String = "",
)

/** Exact TV Live first-visible viewport snapshot; focused item identity stays in itemKey/itemIndex. */
internal data class LiveTvViewportSnapshot(
    val viewportItemKey: String,
    val viewportItemIndex: Int,
    val viewportItemScrollOffset: Int,
    val viewportContextKey: String,
    val viewportLayoutKey: String,
)

internal data class LiveTvViewportRestore(
    val index: Int,
    val scrollOffset: Int,
    val key: String,
)

/** One bounded restoration transaction flag; never held outside exact viewport restoration. */
internal class LiveTvViewportRestoreLock {
    @Volatile
    var suppressBringIntoView: Boolean = false
}

/**
 * TV Live restoration wrapper: delegates the existing focus bring-into-view behavior normally,
 * and suppresses only the bounded exact-viewport restoration window so a focus grant cannot
 * pivot-scroll the restored viewport.
 */
internal class LiveTvRestorationBringIntoViewSpec(
    private val delegate: BringIntoViewSpec,
    private val lock: LiveTvViewportRestoreLock,
) : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float,
    ): Float = if (lock.suppressBringIntoView) {
        0f
    } else {
        delegate.calculateScrollDistance(offset, size, containerSize)
    }
}

internal fun liveTvViewportContextKey(
    accountId: String?,
    profileId: String?,
    categoryId: String?,
    searchQuery: String,
): String = "${accountId.orEmpty()}:${profileId.orEmpty()}|${categoryId.orEmpty()}|$searchQuery"

internal fun liveTvViewportLayoutKey(
    widthPx: Int,
    heightPx: Int,
    fontScale: Float,
): String = if (widthPx <= 0 || heightPx <= 0) "" else "${widthPx}x${heightPx}@$fontScale"

internal fun liveTvViewportSnapshot(
    listState: LazyListState,
    exact: List<ContentItem>?,
    contextKey: String,
    layoutKey: String,
): LiveTvViewportSnapshot? {
    val items = exact ?: return null
    if (items.isEmpty() || contextKey.isBlank() || layoutKey.isBlank()) return null
    val layout = listState.layoutInfo
    if (layout.totalItemsCount != items.size) return null
    val index = listState.firstVisibleItemIndex
    if (index !in items.indices) return null
    if (layout.visibleItemsInfo.none { it.index == index && it.key == items[index].id }) return null
    return LiveTvViewportSnapshot(
        viewportItemKey = liveChannelKey(items[index]),
        viewportItemIndex = index,
        viewportItemScrollOffset = listState.firstVisibleItemScrollOffset.coerceAtLeast(0),
        viewportContextKey = contextKey,
        viewportLayoutKey = layoutKey,
    )
}

internal fun resolveLiveTvViewportRestore(
    remembered: NavigationPosition,
    exact: List<ContentItem>,
    contextKey: String,
    layoutKey: String,
): LiveTvViewportRestore? {
    if (remembered.viewportItemKey.isBlank() || contextKey.isBlank() || layoutKey.isBlank()) return null
    if (remembered.viewportContextKey != contextKey || remembered.viewportLayoutKey != layoutKey) return null
    val index = remembered.viewportItemIndex
    if (index !in exact.indices) return null
    if (liveChannelKey(exact[index]) != remembered.viewportItemKey) return null
    if (remembered.itemKey.isNotBlank() && exact.none { liveChannelKey(it) == remembered.itemKey }) {
        return null
    }
    return LiveTvViewportRestore(
        index = index,
        scrollOffset = remembered.viewportItemScrollOffset.coerceAtLeast(0),
        key = remembered.viewportItemKey,
    )
}

internal fun resolveLiveTvRememberedFocusIndex(
    exact: List<ContentItem>,
    rememberedItemKey: String,
    rememberedIndex: Int,
): Int {
    if (exact.isEmpty()) return 0
    if (rememberedItemKey.isNotBlank()) {
        val keyed = exact.indexOfFirst { liveChannelKey(it) == rememberedItemKey }
        if (keyed >= 0) return keyed
    }
    return rememberedIndex.coerceIn(0, exact.lastIndex)
}

internal fun liveTvFirstVisibleMatches(
    listState: LazyListState,
    expectedIndex: Int,
    expectedOffset: Int,
    expectedCount: Int,
): Boolean {
    val layout = listState.layoutInfo
    return layout.totalItemsCount == expectedCount &&
        listState.firstVisibleItemIndex == expectedIndex &&
        listState.firstVisibleItemScrollOffset == expectedOffset
}

/**
 * Waits for the post-scroll TV Live layout, then reports whether the saved exact first-visible
 * position was reached. A shortened list may naturally clamp `scrollToItem` (same index with a
 * smaller offset, or index 0 / offset 0 when the whole list fits); returning false lets the
 * bounded restoration accept that valid clamped layout instead of waiting indefinitely while
 * bring-into-view suppression is still held.
 */
private suspend fun awaitLiveTvFirstVisibleLayout(
    listState: LazyListState,
    exact: List<ContentItem>,
    expectedIndex: Int,
    expectedOffset: Int,
): Boolean {
    val expectedKey = exact.getOrNull(expectedIndex)?.id ?: return false
    snapshotFlow {
        val layout = listState.layoutInfo
        layout.totalItemsCount == exact.size &&
            layout.viewportSize.width > 0 &&
            layout.viewportSize.height > 0 &&
            layout.visibleItemsInfo.isNotEmpty()
    }.first { it }
    val layout = listState.layoutInfo
    return liveTvFirstVisibleMatches(listState, expectedIndex, expectedOffset, exact.size) &&
        layout.visibleItemsInfo.any { it.index == expectedIndex && it.key == expectedKey }
}

private data class TvContentFocusHandoffRequest(
    val destination: MainDestination,
    val requestId: Long,
)

private data class HomeTvRowRevealRequest(
    val id: Long,
    val rowKey: String,
    val ownerRevision: Long,
)

internal data class HomeContentSnapshot(
    val movies: List<ContentItem>,
    val series: List<ContentItem>,
    val live: List<ContentItem>,
    val continueWatching: List<HistoryEntry>,
    val lastLive: HistoryEntry?,
    val becauseYouWatched: List<ContentItem>,
    val suggested: List<ContentItem>,
    val personalizedLive: List<ContentItem>,
    val popularMovies: List<ContentItem>,
    val popularSeries: List<ContentItem>,
    val featuredCandidates: List<ContentItem>,
)

internal fun homeHeroIdentity(item: ContentItem): String = "${item.type}:${item.id}"

internal fun HomeContentSnapshot.hasHomeHeroSource(): Boolean =
    featuredCandidates.isNotEmpty() || movies.isNotEmpty() || series.isNotEmpty()

internal fun resolvePresentedHomeHero(
    currentHeroIdentity: String?,
    featuredCandidates: List<ContentItem>,
    movies: List<ContentItem>,
    series: List<ContentItem>,
): ContentItem? {
    if (currentHeroIdentity != null) {
        featuredCandidates.firstOrNull { homeHeroIdentity(it) == currentHeroIdentity }?.let { return it }
        movies.firstOrNull { homeHeroIdentity(it) == currentHeroIdentity }?.let { return it }
        series.firstOrNull { homeHeroIdentity(it) == currentHeroIdentity }?.let { return it }
    }
    return featuredCandidates.firstOrNull()
        ?: movies.firstOrNull()
        ?: series.firstOrNull()
}

internal fun nextHomeHeroIdentity(
    currentHeroIdentity: String?,
    featuredCandidates: List<ContentItem>,
): String? {
    if (featuredCandidates.isEmpty()) return currentHeroIdentity
    val currentIndex = featuredCandidates.indexOfFirst {
        homeHeroIdentity(it) == currentHeroIdentity
    }
    if (currentIndex < 0) return homeHeroIdentity(featuredCandidates.first())
    if (featuredCandidates.size == 1) return currentHeroIdentity
    return homeHeroIdentity(featuredCandidates[(currentIndex + 1) % featuredCandidates.size])
}

class NavigationMemoryStore {
    private val positions = mutableMapOf<MainDestination, NavigationPosition>()
    private val screenEntryModels = CatalogScreenEntryModelStore(
        indexedCatalogBuilder = ::deriveCatalogScreenModel,
    )

    fun position(destination: MainDestination): NavigationPosition =
        positions[destination] ?: NavigationPosition()

    fun save(
        destination: MainDestination,
        itemKey: String,
        itemIndex: Int,
        rowKey: String = "",
        rowIndex: Int = 0,
        viewportItemIndex: Int = -1,
        viewportItemScrollOffset: Int = 0,
        viewportItemKey: String = "",
        viewportContextKey: String = "",
        viewportLayoutKey: String = "",
    ) {
        positions[destination] = NavigationPosition(
            rowKey,
            rowIndex,
            itemKey,
            itemIndex,
            viewportItemIndex,
            viewportItemScrollOffset,
            viewportItemKey,
            viewportContextKey,
            viewportLayoutKey,
        )
    }

    /** Saves only the TV Live first-visible viewport snapshot; focused itemKey/itemIndex stay intact. */
    internal fun saveLiveViewport(
        destination: MainDestination,
        snapshot: LiveTvViewportSnapshot,
    ) {
        val current = position(destination)
        positions[destination] = current.copy(
            viewportItemIndex = snapshot.viewportItemIndex,
            viewportItemScrollOffset = snapshot.viewportItemScrollOffset,
            viewportItemKey = snapshot.viewportItemKey,
            viewportContextKey = snapshot.viewportContextKey,
            viewportLayoutKey = snapshot.viewportLayoutKey,
        )
    }

    /** Invalidates only an incompatible/stale viewport snapshot; focused identity remains preserved. */
    internal fun clearLiveViewport(destination: MainDestination) {
        val current = position(destination)
        if (current.viewportItemKey.isBlank() && current.viewportItemIndex == -1 &&
            current.viewportItemScrollOffset == 0 && current.viewportContextKey.isBlank() &&
            current.viewportLayoutKey.isBlank()
        ) {
            return
        }
        positions[destination] = current.copy(
            viewportItemIndex = -1,
            viewportItemScrollOffset = 0,
            viewportItemKey = "",
            viewportContextKey = "",
            viewportLayoutKey = "",
        )
    }

    internal fun cachedCatalogModel(input: CatalogScreenModelInput): KeyedCatalogScreenModel? =
        screenEntryModels.cachedCatalog(input)

    internal fun lastGoodCatalogModel(destination: MainDestination): KeyedCatalogScreenModel? =
        screenEntryModels.lastGoodCatalog(destination)

    internal suspend fun catalogModel(input: CatalogScreenModelInput): KeyedCatalogScreenModel =
        screenEntryModels.catalog(input)

    internal fun cachedHomeModel(input: HomeContentModelInput): KeyedHomeContentModel? =
        screenEntryModels.cachedHome(input)

    internal fun lastGoodHomeModel(): KeyedHomeContentModel? =
        screenEntryModels.lastGoodHome()

    internal suspend fun homeModel(input: HomeContentModelInput): KeyedHomeContentModel =
        screenEntryModels.home(input)

    internal fun cachedFavoriteProjection(input: FavoriteCatalogProjectionInput): List<ContentItem>? =
        screenEntryModels.cachedFavoriteProjection(input)

    internal fun lastGoodFavoriteProjection(
        catalogs: Map<ContentType, Catalog>,
    ): List<ContentItem>? = screenEntryModels.lastGoodFavoriteProjection(catalogs)

    internal suspend fun favoriteProjection(
        input: FavoriteCatalogProjectionInput,
    ): List<ContentItem> = screenEntryModels.favoriteProjection(input)

    internal fun cachedLiveProjection(
        input: LiveCatalogProjectionInput,
    ): LiveCatalogProjectionResult? = screenEntryModels.cachedLiveProjection(input)

    internal fun lastGoodLiveProjection(catalog: Catalog?): List<ContentItem>? =
        screenEntryModels.lastGoodLiveProjection(catalog)

    internal suspend fun liveProjection(
        input: LiveCatalogProjectionInput,
    ): LiveCatalogProjectionResult = screenEntryModels.liveProjection(input)

    /** Drops derived catalog payloads for an inactive profile; navigation positions remain. */
    internal fun releaseDerivedModels() {
        screenEntryModels.clear()
    }
}

@Composable
private fun rememberHomeModelForPresentation(
    navigationMemory: NavigationMemoryStore,
    input: HomeContentModelInput,
): KeyedHomeContentModel? {
    var presented by remember(navigationMemory) {
        mutableStateOf(
            navigationMemory.cachedHomeModel(input)
                ?: navigationMemory.lastGoodHomeModel(),
        )
    }
    var acceptedInput by remember(navigationMemory) { mutableStateOf(input) }
    val presentationInput = stableHomePresentationInput(acceptedInput, input)
    LaunchedEffect(input) {
        if (!homePresentationSourcesEqual(acceptedInput, input)) {
            acceptedInput = input
        }
    }
    LaunchedEffect(navigationMemory, presentationInput) {
        navigationMemory.cachedHomeModel(presentationInput)?.let { exact ->
            presented = exact
            return@LaunchedEffect
        }
        if (presented?.model?.hasHomeHeroSource() != true) {
            navigationMemory.lastGoodHomeModel()?.let { lastGood ->
                presented = lastGood
            }
        }
        val exact = navigationMemory.homeModel(presentationInput)
        if (exact.input == presentationInput) presented = exact
    }
    return presented
}

@Composable
private fun rememberCatalogModelForPresentation(
    navigationMemory: NavigationMemoryStore,
    input: CatalogScreenModelInput,
): KeyedCatalogScreenModel? {
    var presented by remember(navigationMemory, input.destination) {
        mutableStateOf(
            navigationMemory.cachedCatalogModel(input)
                ?: navigationMemory.lastGoodCatalogModel(input.destination),
        )
    }
    LaunchedEffect(navigationMemory, input) {
        navigationMemory.cachedCatalogModel(input)?.let { exact ->
            presented = exact
            return@LaunchedEffect
        }
        navigationMemory.lastGoodCatalogModel(input.destination)?.let { lastGood ->
            presented = lastGood
        }
        val exact = navigationMemory.catalogModel(input)
        if (exact.input == input) presented = exact
    }
    return presented
}

private fun Modifier.restoreFocus(enabled: Boolean, requester: FocusRequester): Modifier =
    then(if (enabled) Modifier.focusRequester(requester) else Modifier)

/**
 * Wait for the TV Live LazyColumn to lay out the exact post-update list with the surviving target
 * row attached before requesting focus. This uses the measured layout signal, never a timer, so a
 * stale pre-removal/pre-category row can neither satisfy the wait nor receive the request.
 */
private suspend fun awaitLiveTvChannelRowLayout(
    listState: LazyListState,
    exact: List<ContentItem>,
    targetIndex: Int,
) {
    val target = exact.getOrNull(targetIndex) ?: return
    snapshotFlow {
        val layout = listState.layoutInfo
        layout.totalItemsCount == exact.size &&
            layout.visibleItemsInfo.any {
                it.index == targetIndex && it.key == target.id && it.size > 0
            }
    }.first { it }
}

private class DownloadFocusHandle(val requester: FocusRequester = FocusRequester()) {
    var isPlaced: Boolean = false
        private set

    fun onPlaced() {
        isPlaced = true
    }

    fun onDisposed() {
        isPlaced = false
    }
}

private data class DownloadToolbarFocusRequesters(
    val wifi: FocusRequester = FocusRequester(),
    val schedule: FocusRequester = FocusRequester(),
    val concurrent: FocusRequester = FocusRequester(),
)

private data class DownloadToolbarFocusHandles(
    val wifi: DownloadFocusHandle,
    val schedule: DownloadFocusHandle,
    val concurrent: DownloadFocusHandle,
)

private data class DownloadCardFocusRequesters(
    val primary: DownloadFocusHandle = DownloadFocusHandle(),
    val priority: DownloadFocusHandle = DownloadFocusHandle(),
    val cancel: DownloadFocusHandle = DownloadFocusHandle(),
)

private sealed interface DownloadTvFocusTarget {
    data class Toolbar(val slot: DownloadFocusSlot) : DownloadTvFocusTarget
    data class CardAction(val downloadId: Long, val slot: DownloadFocusSlot) : DownloadTvFocusTarget
}

private data class DownloadTvFocusGraph(
    val downloadIds: List<Long>,
    val columns: Int,
) {
    init {
        require(columns > 0)
    }

    val indexById: Map<Long, Int> = downloadIds.withIndex().associate { (index, id) -> id to index }
}

private class DownloadFocusMoveTransaction {
    var job: Job? = null

    val isActive: Boolean
        get() = job?.isActive == true
}

private class DownloadFocusHistory(var graph: DownloadTvFocusGraph)

private fun keyToDownloadFocusMove(key: Key): DownloadFocusMove? = when (key) {
    Key.DirectionLeft -> DownloadFocusMove.LEFT
    Key.DirectionRight -> DownloadFocusMove.RIGHT
    Key.DirectionUp -> DownloadFocusMove.UP
    Key.DirectionDown -> DownloadFocusMove.DOWN
    else -> null
}

private fun downloadCardTargetAt(
    graph: DownloadTvFocusGraph,
    index: Int,
    slot: DownloadFocusSlot,
): DownloadTvFocusTarget? = graph.downloadIds.getOrNull(index)?.let { downloadId ->
    DownloadTvFocusTarget.CardAction(downloadId, slot)
}

private fun downloadVerticalCardTarget(
    graph: DownloadTvFocusGraph,
    currentIndex: Int,
    rowDelta: Int,
    slot: DownloadFocusSlot,
): DownloadTvFocusTarget? {
    val targetRow = currentIndex / graph.columns + rowDelta
    if (targetRow < 0) return null
    val targetRowStart = targetRow * graph.columns
    if (targetRowStart >= graph.downloadIds.size) return null
    val targetRowEnd = minOf(targetRowStart + graph.columns, graph.downloadIds.size)
    val requestedColumn = currentIndex % graph.columns
    val targetIndex = minOf(targetRowStart + requestedColumn, targetRowEnd - 1)
    return downloadCardTargetAt(graph, targetIndex, slot)
}

private fun downloadToolbarTargetBelow(
    graph: DownloadTvFocusGraph,
    slot: DownloadFocusSlot,
): DownloadTvFocusTarget? {
    val firstRowCount = minOf(graph.columns, graph.downloadIds.size)
    if (firstRowCount == 0) return null
    val column = when (slot) {
        DownloadFocusSlot.WIFI -> 0
        DownloadFocusSlot.SCHEDULE -> (firstRowCount - 1) / 2
        DownloadFocusSlot.CONCURRENT -> firstRowCount - 1
        else -> return null
    }
    val actionSlot = when (slot) {
        DownloadFocusSlot.WIFI -> DownloadFocusSlot.PRIMARY
        DownloadFocusSlot.SCHEDULE -> DownloadFocusSlot.PRIORITY
        DownloadFocusSlot.CONCURRENT -> DownloadFocusSlot.CANCEL
        else -> return null
    }
    return downloadCardTargetAt(graph, column, actionSlot)
}

private fun downloadToolbarTargetAbove(
    graph: DownloadTvFocusGraph,
    cardIndex: Int,
    cardSlot: DownloadFocusSlot,
): DownloadTvFocusTarget {
    val column = cardIndex % graph.columns
    val actionOffset = when (cardSlot) {
        DownloadFocusSlot.PRIMARY -> .17f
        DownloadFocusSlot.PRIORITY -> .50f
        DownloadFocusSlot.CANCEL -> .83f
        else -> .50f
    }
    val horizontalPositionFromRight = (column + actionOffset) / graph.columns
    val toolbarSlot = when {
        horizontalPositionFromRight < 1f / 3f -> DownloadFocusSlot.WIFI
        horizontalPositionFromRight < 2f / 3f -> DownloadFocusSlot.SCHEDULE
        else -> DownloadFocusSlot.CONCURRENT
    }
    return DownloadTvFocusTarget.Toolbar(toolbarSlot)
}

private fun nextDownloadTvFocus(
    graph: DownloadTvFocusGraph,
    current: DownloadTvFocusTarget,
    move: DownloadFocusMove,
): DownloadTvFocusTarget? {
    return when (current) {
        is DownloadTvFocusTarget.Toolbar -> when (move) {
            DownloadFocusMove.LEFT -> when (current.slot) {
                DownloadFocusSlot.WIFI -> DownloadTvFocusTarget.Toolbar(DownloadFocusSlot.SCHEDULE)
                DownloadFocusSlot.SCHEDULE -> DownloadTvFocusTarget.Toolbar(DownloadFocusSlot.CONCURRENT)
                else -> null
            }
            DownloadFocusMove.RIGHT -> when (current.slot) {
                DownloadFocusSlot.CONCURRENT -> DownloadTvFocusTarget.Toolbar(DownloadFocusSlot.SCHEDULE)
                DownloadFocusSlot.SCHEDULE -> DownloadTvFocusTarget.Toolbar(DownloadFocusSlot.WIFI)
                else -> null
            }
            DownloadFocusMove.DOWN -> downloadToolbarTargetBelow(graph, current.slot)
            DownloadFocusMove.UP -> null
        }
        is DownloadTvFocusTarget.CardAction -> {
            val index = graph.indexById[current.downloadId] ?: return null
            // Grid indices increase leftward in RTL; remote arrow meaning stays physical.
            val column = index % graph.columns
            val row = index / graph.columns
            when (move) {
                DownloadFocusMove.LEFT -> when (current.slot) {
                    DownloadFocusSlot.PRIMARY -> current.copy(slot = DownloadFocusSlot.PRIORITY)
                    DownloadFocusSlot.PRIORITY -> current.copy(slot = DownloadFocusSlot.CANCEL)
                    DownloadFocusSlot.CANCEL -> {
                        val targetIndex = index + 1
                        if (column + 1 < graph.columns && targetIndex / graph.columns == row) {
                            downloadCardTargetAt(graph, targetIndex, DownloadFocusSlot.PRIMARY)
                        } else {
                            null
                        }
                    }
                    else -> null
                }
                DownloadFocusMove.RIGHT -> when (current.slot) {
                    DownloadFocusSlot.CANCEL -> current.copy(slot = DownloadFocusSlot.PRIORITY)
                    DownloadFocusSlot.PRIORITY -> current.copy(slot = DownloadFocusSlot.PRIMARY)
                    DownloadFocusSlot.PRIMARY -> {
                        if (column > 0) {
                            downloadCardTargetAt(graph, index - 1, DownloadFocusSlot.CANCEL)
                        } else {
                            null
                        }
                    }
                    else -> null
                }
                DownloadFocusMove.UP -> {
                    if (row > 0) {
                        downloadVerticalCardTarget(graph, index, -1, current.slot)
                    } else {
                        downloadToolbarTargetAbove(graph, index, current.slot)
                    }
                }
                DownloadFocusMove.DOWN -> downloadVerticalCardTarget(
                    graph = graph,
                    currentIndex = index,
                    rowDelta = 1,
                    slot = current.slot,
                )
            }
        }
    }
}

private fun downloadFocusFallback(
    current: DownloadTvFocusTarget,
    previousGraph: DownloadTvFocusGraph,
    currentGraph: DownloadTvFocusGraph,
): DownloadTvFocusTarget = when (current) {
    is DownloadTvFocusTarget.Toolbar -> current
    is DownloadTvFocusTarget.CardAction -> {
        if (current.downloadId in currentGraph.indexById) {
            current
        } else {
            val previousIndex = previousGraph.indexById[current.downloadId] ?: 0
            val replacementId = currentGraph.downloadIds.getOrNull(
                previousIndex.coerceIn(0, currentGraph.downloadIds.lastIndex.coerceAtLeast(0)),
            )
            if (replacementId != null) {
                DownloadTvFocusTarget.CardAction(replacementId, current.slot)
            } else {
                DownloadTvFocusTarget.Toolbar(
                    when (current.slot) {
                        DownloadFocusSlot.PRIMARY -> DownloadFocusSlot.WIFI
                        DownloadFocusSlot.PRIORITY -> DownloadFocusSlot.SCHEDULE
                        DownloadFocusSlot.CANCEL -> DownloadFocusSlot.CONCURRENT
                        else -> DownloadFocusSlot.WIFI
                    },
                )
            }
        }
    }
}

@Composable
private fun TrackDownloadFocusHandle(handle: DownloadFocusHandle, isTv: Boolean) {
    if (isTv) {
        DisposableEffect(handle) {
            onDispose { handle.onDisposed() }
        }
    }
}

private fun Modifier.applyDownloadTvFocusNode(
    isTv: Boolean,
    handle: DownloadFocusHandle,
    attachRequester: Boolean = true,
    onDirection: (DownloadFocusMove) -> Boolean,
): Modifier = if (!isTv) {
    this
} else {
    then(if (attachRequester) Modifier.focusRequester(handle.requester) else Modifier)
        .focusProperties {
            up = FocusRequester.Cancel
            down = FocusRequester.Cancel
            left = FocusRequester.Cancel
            right = FocusRequester.Cancel
        }
        .onPreviewKeyEvent { event ->
            val move = keyToDownloadFocusMove(event.key) ?: return@onPreviewKeyEvent false
            event.type == KeyEventType.KeyDown && onDirection(move)
        }
        .onGloballyPositioned { handle.onPlaced() }
}

@Composable
internal fun MainShellScreen(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    isFavorite: (ContentItem) -> Boolean,
    onSelectDestination: (MainDestination) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSearch: (String) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onOpenHistory: (HistoryEntry) -> Unit,
    onRemoveHistoryEntry: (String, (Boolean) -> Unit) -> Unit,
    onToggleFavoriteWithResult: (ContentItem, (FavoriteMutationOutcome) -> Unit) -> Unit,
    onRefresh: () -> Unit,
    onRetryCatalog: (ContentType) -> Unit = {},
    onOpenNotifications: () -> Unit,
    homeNotificationReturnOwner: HomeNotificationReturnOwner,
    onClearHistory: () -> Unit,
    onPlayDownload: (OfflineDownload) -> Unit,
    onDeleteDownload: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onToggleWifiOnly: () -> Unit,
    onToggleDownloadSchedule: () -> Unit,
    onCycleConcurrentDownloads: () -> Unit,
    onToggleEpisodeNotificationMaster: () -> Unit,
    onCycleDownloadPriority: (OfflineDownload) -> Unit,
    onRefreshAccount: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onLogout: () -> Unit,
    homeMessagePresentation: HomeMessagePresentationState,
    onOpenAnnouncementDetail: (OperationsAnnouncement) -> Unit,
    onOpenUpdateDetail: () -> Unit,
    onActionNotice: (String, ImageVector) -> Unit,
    mobileHomeFocusRequester: FocusRequester? = null,
    v6MetricsOverride: sa.hulksa.player.ui.adaptive.V6AdaptiveMetrics? = null,
    liveCanonicalCatalog: Catalog? = null,
    liveRecentChannelIds: List<Int> = emptyList(),
) {
    val colors = LocalHulkColors.current
    val context = LocalContext.current
    val adaptiveUi = LocalAdaptiveUi.current
    val measuredV6Metrics = sa.hulksa.player.ui.adaptive.rememberV6AdaptiveMetrics(
        isTelevisionDevice = adaptiveUi.isTelevision,
    )
    val v6Metrics = v6MetricsOverride ?: measuredV6Metrics
    val requestProfileSwitch = sa.hulksa.player.ui.LocalProfileSwitchRequester.current
    val useNavigationRail = adaptiveUi.navigationType == HulkNavigationType.RAIL
    val tvContentFocusRequesters = remember {
        destinations.associate { entry -> entry.destination to FocusRequester() }
    }
    val tvCatalogAllFocusRequesters = remember {
        mapOf(
            MainDestination.LIVE to FocusRequester(),
            MainDestination.MOVIES to FocusRequester(),
            MainDestination.SERIES to FocusRequester(),
        )
    }
    // Shell-owned entry target for Settings: SettingsProScreen attaches it to the selected section
    // row only, so the first focus request never lands on an unrelated detail action.
    val tvSettingsEntryFocusRequester = remember { FocusRequester() }
    var tvContentFocusRequestId by remember { mutableLongStateOf(0L) }
    var tvRailFocusRevision by remember { mutableLongStateOf(0L) }
    // One shell-owned notification target for both the header bell and Home notification return.
    val homeNotificationBellRequester = remember { FocusRequester() }
    var homeNotificationBellPlacementRevision by remember { mutableIntStateOf(0) }
    val homeNotificationBellModifier = Modifier
        .focusRequester(homeNotificationBellRequester)
        .onPlaced { homeNotificationBellPlacementRevision += 1 }
    // Home customization now lives in the persistent shell header utility group. The requester is
    // shared between the header trigger and the Home dialog owner so closing the dialog restores
    // focus to the real header control.
    val homeSectionManagerRequester = remember { FocusRequester() }
    var homeSectionManagerRequestId by remember { mutableLongStateOf(0L) }
    val requestOpenHomeSectionManager: () -> Unit = {
        if (state.destination == MainDestination.HOME) {
            homeSectionManagerRequestId += 1L
        }
    }
    val homeNotificationReturnPending = homeNotificationReturnOwner.isPending()
    LaunchedEffect(
        state.destination,
        homeNotificationReturnPending,
        homeNotificationBellPlacementRevision,
        homeNotificationBellRequester,
    ) {
        if (state.destination != MainDestination.HOME) return@LaunchedEffect
        if (!homeNotificationReturnPending) return@LaunchedEffect
        if (homeNotificationBellPlacementRevision <= 0) return@LaunchedEffect
        if (!homeNotificationReturnOwner.isPending()) return@LaunchedEffect
        runCatching { homeNotificationBellRequester.requestFocus() }
    }
    var pendingTvContentFocusHandoff by remember {
        mutableStateOf<TvContentFocusHandoffRequest?>(null)
    }
    val rememberedContentOwnsTvHandoff: (MainDestination) -> Boolean = { destination ->
        val type = when (destination) {
            MainDestination.MOVIES -> ContentType.MOVIE
            MainDestination.SERIES -> ContentType.SERIES
            else -> null
        }
        val rememberedKey = navigationMemory.position(destination).itemKey
        when {
            destination == MainDestination.HOME ->
                // Home owns both its surviving-card restoration and its deterministic fallback.
                // A generic content-group request would race that owner and land on another card.
                navigationMemory.position(MainDestination.HOME).rowKey.isNotBlank()
            type != null ->
                state.searchQuery.isBlank() &&
                    rememberedKey.isNotBlank() &&
                    state.catalogs[type]?.items?.any { "${it.type}:${it.id}" == rememberedKey } == true
            else -> false
        }
    }
    // The content group and Home's lazy boundaries saved the exact focus path that existed before
    // the rail took focus. A plain group requestFocus() lands on the group's top-left control (the
    // Home "jump upward" defect), so a dismissal explicitly restores that saved path and keeps its
    // real row/scroll position.
    val restoreTvContentFocus: () -> Boolean = {
        runCatching {
            tvContentFocusRequesters.getValue(state.destination).restoreFocusedChild()
        }.getOrDefault(false)
    }
    val selectTvDestination: (MainDestination) -> Unit = { destination ->
        when (tvRailSelectionIntent(state.destination, destination)) {
            TvRailSelectionIntent.CHANGE_DESTINATION -> {
                onSelectDestination(destination)
                val contentRestoreOwnsTvHandoff = rememberedContentOwnsTvHandoff(destination)
                tvContentFocusRequestId += 1L
                pendingTvContentFocusHandoff = if (contentRestoreOwnsTvHandoff) {
                    null
                } else {
                    TvContentFocusHandoffRequest(
                        destination = destination,
                        requestId = tvContentFocusRequestId,
                    )
                }
            }

            TvRailSelectionIntent.RETURN_TO_CONTENT -> {
                // Activating the selected destination only dismisses the rail. The saved content
                // child is restored exactly; the entry handoff is only the vanished-origin
                // fallback, so one owner moves focus.
                pendingTvContentFocusHandoff = null
                returnTvRailFocusToContent(
                    restoreContentFocus = restoreTvContentFocus,
                    armEntryHandoff = {
                        tvContentFocusRequestId += 1L
                        pendingTvContentFocusHandoff = TvContentFocusHandoffRequest(
                            destination = destination,
                            requestId = tvContentFocusRequestId,
                        )
                    },
                )
            }
        }
    }
    val homeModelInput = if (state.destination == MainDestination.HOME) {
        HomeContentModelInput(
            movieCatalog = state.catalogs[ContentType.MOVIE],
            seriesCatalog = state.catalogs[ContentType.SERIES],
            liveCatalog = state.catalogs[ContentType.LIVE],
            history = state.history,
            favorites = state.favorites,
        )
    } else {
        null
    }
    val homeModel = homeModelInput?.let { input ->
        rememberHomeModelForPresentation(
            navigationMemory = navigationMemory,
            input = input,
        )
    }
    if (state.destination == MainDestination.HOME && homeModel == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(colors.background),
            contentAlignment = Alignment.Center,
        ) {
            LoadingRing()
        }
        return
    }
    val homeContent = homeModel?.model
    val homeModelIsCurrent = homeModel != null && homeModel.input == homeModelInput
    // A previously exact model may still be presented while the current input is derived. It is
    // useful for visual continuity but must never complete restoration for the newer input.
    val homeModelSettled = homeModelIsCurrent && homeModel?.isFirstFrameFallback != true
    val downloadsEnabled = state.operations.features.downloadsEnabled
    val navigationEntries = remember(downloadsEnabled) {
        destinations.filterNot { entry ->
            !downloadsEnabled && entry.destination == MainDestination.DOWNLOADS
        }
    }
    val favoriteSnapshot = remember(state.favorites) {
        CatalogFavoriteSnapshot(persisted = state.favorites)
    }
    val resolvedIsFavorite: (ContentItem) -> Boolean = isFavorite
    var growthQrDestination by remember { mutableStateOf<GrowthDestination?>(null) }
    // The shell-level scoped action notice is owned above this screen (single notice owner);
    // real Home action results are posted to it instead of the previous unstyled Toasts.
    val openGrowthDestination: (GrowthDestination) -> Unit = { destination ->
        when (resolveGrowthAction(state.operations.growth, destination, isTv)) {
            GrowthAction.OPEN_QR -> growthQrDestination = destination
            GrowthAction.OPEN_URL -> {
                val url = state.operations.growth.link(destination).url.orEmpty()
                if (!launchGrowthUrl(context, url)) {
                    onActionNotice("تعذر فتح الرابط على هذا الجهاز", Icons.Outlined.ErrorOutline)
                }
            }
            GrowthAction.NO_ACTION -> Unit
        }
    }
    LaunchedEffect(growthQrDestination, state.operations.growth, isTv) {
        val destination = growthQrDestination ?: return@LaunchedEffect
        if (resolveGrowthAction(state.operations.growth, destination, isTv) != GrowthAction.OPEN_QR) {
            growthQrDestination = null
        }
    }
    val toggleFavoriteWithFeedbackAndResult:
        (ContentItem, (FavoriteMutationOutcome) -> Unit) -> Unit = { pressedItem, onResult ->
            onToggleFavoriteWithResult(pressedItem) { outcome ->
                onResult(outcome)
                favoriteMutationFeedback(outcome, pressedItem.name)?.let { feedback ->
                    onActionNotice(
                        feedback.message,
                        favoriteFeedbackIcon(feedback.glyph),
                    )
                }
            }
        }
    val toggleFavoriteWithFeedback: (ContentItem) -> Unit = { pressedItem ->
        toggleFavoriteWithFeedbackAndResult(pressedItem) { }
    }
    val tvRailFocusRequesters = remember(navigationEntries) {
        navigationEntries.associate { entry -> entry.destination to FocusRequester() }
    }
    val currentTvContentFocusRequester = tvContentFocusRequesters.getValue(state.destination)
    val currentTvDestinationFocusRequester = tvCatalogAllFocusRequesters[state.destination]
        ?: if (state.destination == MainDestination.SETTINGS) {
            tvSettingsEntryFocusRequester
        } else {
            currentTvContentFocusRequester
        }
    val homeRemovalInputGuard = remember { HomeRemovalInputGuard() }
    val favoritesRemovalInputGuard = remember { FavoritesRemovalInputGuard() }
    val recentRemovalInputGuard = remember { HomeRemovalInputGuard() }
    val currentTvCatalogInitialFocusPending =
        pendingTvContentFocusHandoff?.destination == state.destination &&
            state.destination in tvCatalogAllFocusRequesters
    LaunchedEffect(
        useNavigationRail,
        state.destination,
        pendingTvContentFocusHandoff?.requestId,
    ) {
        val handoff = pendingTvContentFocusHandoff ?: return@LaunchedEffect
        if (!useNavigationRail || handoff.destination != state.destination) {
            return@LaunchedEffect
        }

        // Wait for the selected destination's focus group to join the applied focus tree.
        withFrameNanos { }
        if (pendingTvContentFocusHandoff?.requestId != handoff.requestId) {
            return@LaunchedEffect
        }
        val handedOff = runCatching {
            currentTvDestinationFocusRequester.requestFocus()
        }.getOrDefault(false)
        if (handedOff && pendingTvContentFocusHandoff?.requestId == handoff.requestId) {
            pendingTvContentFocusHandoff = null
        }
    }
    CompositionLocalProvider(LocalV6AdaptiveMetrics provides v6Metrics) {
    TvRemovalInputBoundary(
        enabled = isTv,
        homeGuard = homeRemovalInputGuard,
        favoritesGuard = favoritesRemovalInputGuard,
        recentGuard = recentRemovalInputGuard,
    ) {
        Box(Modifier.fillMaxSize().background(LocalHulkV6Colors.current.canvas)) {
        if (useNavigationRail) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    HorizonV6ShellHeader(
                        selected = state.destination,
                        downloadsEnabled = downloadsEnabled,
                        unreadNotificationCount = state.unreadNotificationCount,
                        onSelect = selectTvDestination,
                        onSwitchProfile = requestProfileSwitch,
                        onOpenNotifications = onOpenNotifications,
                        onRefresh = onRefresh,
                        onManageHomeSections = requestOpenHomeSectionManager,
                        homeManageSectionsRequester = homeSectionManagerRequester,
                        destinationFocusRequesters = tvRailFocusRequesters,
                        onHeaderFocused = { tvRailFocusRevision += 1L },
                        notificationBellModifier = homeNotificationBellModifier,
                    )
                    Box(
                        Modifier.weight(1f).fillMaxWidth()
                            .focusRequester(currentTvContentFocusRequester)
                            .focusRestorer()
                            .focusGroup(),
                    ) {
                    DestinationContent(
                        state = state,
                        isTv = isTv,
                        navigationMemory = navigationMemory,
                        homeContent = homeContent,
                        homeModelIsCurrent = homeModelIsCurrent,
                        homeModelSettled = homeModelSettled,
                        railFocusRevision = tvRailFocusRevision,
                        favoriteSnapshot = favoriteSnapshot,
                        isFavorite = resolvedIsFavorite,
                        onSelectCategory = onSelectCategory,
                        onSearch = onSearch,
                        onOpen = onOpen,
                        onOpenHistory = onOpenHistory,
                        onRemoveHistoryEntry = onRemoveHistoryEntry,
                        onToggleFavorite = toggleFavoriteWithFeedback,
                        onToggleFavoriteWithResult = toggleFavoriteWithFeedbackAndResult,
                        onFavoritesRemovalStarted = favoritesRemovalInputGuard::begin,
                        onRecentRemovalStarted = recentRemovalInputGuard::begin,
                        onRefresh = onRefresh,
                        onRetryCatalog = onRetryCatalog,
                        onOpenNotifications = onOpenNotifications,
                        homeNotificationReturnOwner = homeNotificationReturnOwner,
                        onGrowthAction = openGrowthDestination,
                        onSelectDestination = onSelectDestination,
                        onClearHistory = onClearHistory,
                        onPlayDownload = onPlayDownload,
                        onDeleteDownload = onDeleteDownload,
                        onDownloadPrimaryAction = onDownloadPrimaryAction,
                        onToggleWifiOnly = onToggleWifiOnly,
                        onToggleDownloadSchedule = onToggleDownloadSchedule,
                        onCycleConcurrentDownloads = onCycleConcurrentDownloads,
                        onToggleEpisodeNotificationMaster = onToggleEpisodeNotificationMaster,
                        onCycleDownloadPriority = onCycleDownloadPriority,
                        onRefreshAccount = onRefreshAccount,
                        onRunDiagnostics = onRunDiagnostics,
                        onLogout = onLogout,
                        homeMessagePresentation = homeMessagePresentation,
                        onOpenAnnouncementDetail = onOpenAnnouncementDetail,
                        onOpenUpdateDetail = onOpenUpdateDetail,
                        onActionNotice = onActionNotice,
                        homeEntryFocusRequester = tvRailFocusRequesters[MainDestination.HOME],
                        homeRemovalInputGuard = homeRemovalInputGuard,
                        homeSectionManagerRequester = homeSectionManagerRequester,
                        homeSectionManagerRequestId = homeSectionManagerRequestId,
                        initialAllFocusRequester = tvCatalogAllFocusRequesters[state.destination],
                        initialAllFocusPending = currentTvCatalogInitialFocusPending,
                        downloadsExitFocusRequester = tvRailFocusRequesters[MainDestination.DOWNLOADS],
                        tvSettingsEntryFocusRequester = tvSettingsEntryFocusRequester,
                        liveCanonicalCatalog = liveCanonicalCatalog,
                        liveRecentChannelIds = liveRecentChannelIds,
                    )
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().background(LocalHulkV6Colors.current.canvas)) {
                HorizonV6ShellHeader(
                    selected = state.destination,
                    downloadsEnabled = downloadsEnabled,
                    unreadNotificationCount = state.unreadNotificationCount,
                    onSelect = onSelectDestination,
                    onSwitchProfile = requestProfileSwitch,
                    onOpenNotifications = onOpenNotifications,
                    onRefresh = onRefresh,
                    onManageHomeSections = requestOpenHomeSectionManager,
                    homeManageSectionsRequester = homeSectionManagerRequester,
                    destinationFocusRequesters = emptyMap(),
                    onHeaderFocused = {
                        if (state.destination == MainDestination.HOME) tvRailFocusRevision += 1L
                    },
                    notificationBellModifier = homeNotificationBellModifier,
                )
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    DestinationContent(
                        state = state,
                        isTv = false,
                        navigationMemory = navigationMemory,
                        homeContent = homeContent,
                        homeModelIsCurrent = homeModelIsCurrent,
                        homeModelSettled = homeModelSettled,
                        railFocusRevision = tvRailFocusRevision,
                        favoriteSnapshot = favoriteSnapshot,
                        isFavorite = resolvedIsFavorite,
                        onSelectCategory = onSelectCategory,
                        onSearch = onSearch,
                        onOpen = onOpen,
                        onOpenHistory = onOpenHistory,
                        onRemoveHistoryEntry = onRemoveHistoryEntry,
                        onToggleFavorite = toggleFavoriteWithFeedback,
                        onToggleFavoriteWithResult = toggleFavoriteWithFeedbackAndResult,
                        onFavoritesRemovalStarted = favoritesRemovalInputGuard::begin,
                        onRecentRemovalStarted = recentRemovalInputGuard::begin,
                        onRefresh = onRefresh,
                        onRetryCatalog = onRetryCatalog,
                        onOpenNotifications = onOpenNotifications,
                        homeNotificationReturnOwner = homeNotificationReturnOwner,
                        onGrowthAction = openGrowthDestination,
                        onSelectDestination = onSelectDestination,
                        onClearHistory = onClearHistory,
                        onPlayDownload = onPlayDownload,
                        onDeleteDownload = onDeleteDownload,
                        onDownloadPrimaryAction = onDownloadPrimaryAction,
                        onToggleWifiOnly = onToggleWifiOnly,
                        onToggleDownloadSchedule = onToggleDownloadSchedule,
                        onCycleConcurrentDownloads = onCycleConcurrentDownloads,
                        onToggleEpisodeNotificationMaster = onToggleEpisodeNotificationMaster,
                        onCycleDownloadPriority = onCycleDownloadPriority,
                        onRefreshAccount = onRefreshAccount,
                        onRunDiagnostics = onRunDiagnostics,
                        onLogout = onLogout,
                        homeMessagePresentation = homeMessagePresentation,
                        onOpenAnnouncementDetail = onOpenAnnouncementDetail,
                        onOpenUpdateDetail = onOpenUpdateDetail,
                        onActionNotice = onActionNotice,
                        homeEntryFocusRequester = mobileHomeFocusRequester,
                        homeRemovalInputGuard = homeRemovalInputGuard,
                        homeSectionManagerRequester = homeSectionManagerRequester,
                        homeSectionManagerRequestId = homeSectionManagerRequestId,
                        liveCanonicalCatalog = liveCanonicalCatalog,
                        liveRecentChannelIds = liveRecentChannelIds,
                    )
                }
                if (
                    adaptiveUi.deviceClass == sa.hulksa.player.ui.adaptive.HulkDeviceClass.MOBILE &&
                    adaptiveUi.screenHeightDp > adaptiveUi.screenWidthDp
                ) {
                    Spacer(
                        Modifier
                            .navigationBarsPadding()
                            .height(
                                stableMobileNavigationReservedHeight(
                                    windowWidthDp = adaptiveUi.screenWidthDp,
                                    downloadsEnabled = downloadsEnabled,
                                ),
                            ),
                    )
                }
            }
        }
        growthQrDestination?.let { destination ->
            val link = state.operations.growth.link(destination)
            if (resolveGrowthAction(state.operations.growth, destination, isTv) == GrowthAction.OPEN_QR) {
                GrowthQrDialog(
                    destination = destination,
                    link = link,
                    onDismiss = { growthQrDestination = null },
                )
            }
        }
        }
    }
    }
}

/**
 * Shell-level owner for removal select gestures. Home and Favorites each keep their own guard,
 * but one boundary consumes the physical hold before replacement rows/cards/filters can receive it.
 */
@Composable
private fun TvRemovalInputBoundary(
    enabled: Boolean,
    homeGuard: HomeRemovalInputGuard,
    favoritesGuard: FavoritesRemovalInputGuard,
    recentGuard: HomeRemovalInputGuard,
    content: @Composable () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (!enabled || !event.nativeKeyEvent.isRemoteSelectKeyCode()) {
                    false
                } else {
                    val homeConsumed = homeGuard.onSelectKey(event.type)
                    val favoritesConsumed = favoritesGuard.onSelectKey(event.type)
                    val recentConsumed = recentGuard.onSelectKey(event.type)
                    homeConsumed || favoritesConsumed || recentConsumed
                }
            },
    ) {
        content()
    }
}

/**
 * Scoped action feedback with its semantic glyph, shared by Home actions and download feedback.
 * The single host lives above the destination layer so every screen renders the same notice.
 */
internal data class HomeActionNotice(
    val message: String,
    val icon: ImageVector,
)

/** Compact dark/gold notice family used for real action feedback. */
@Composable
internal fun ScopedHomeActionNotice(
    notice: HomeActionNotice,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .widthIn(max = if (isTv) 560.dp else 340.dp)
            .clip(shape)
            .background(Color(0xF211120D))
            .border(1.dp, colors.gold.copy(alpha = .45f), shape)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = notice.message,
            color = colors.text,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = notice.icon,
            contentDescription = null,
            tint = colors.gold,
            modifier = Modifier.size(17.dp),
        )
    }
}

/**
 * Physical rail dismissal. The content direction returns to the content group's saved child
 * exactly; only a real successful restore is consumed. A vanished saved child leaves the key to
 * the framework's ordinary search, which keeps the existing empty/surviving-content geometry.
 */
private fun Modifier.railContentReturn(
    direction: Key,
    onReturnToContent: () -> Boolean,
): Modifier = onPreviewKeyEvent { event ->
    event.type == KeyEventType.KeyDown &&
        event.key == direction &&
        onReturnToContent()
}

@Composable
private fun CinematicNavigationRail(
    entries: List<DestinationEntry>,
    selected: MainDestination,
    onSelect: (MainDestination) -> Unit,
    onSwitchProfile: () -> Unit,
    onReturnToContent: () -> Boolean,
    destinationFocusRequesters: Map<MainDestination, FocusRequester>,
    onRailFocused: () -> Unit,
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val layoutDirection = LocalLayoutDirection.current
    val contentDirection = tvRailContentReturnDirection(layoutDirection)
    val contentReturnModifier = Modifier.railContentReturn(contentDirection, onReturnToContent)
    var railHasFocus by remember { mutableStateOf(false) }
    val expanded = railHasFocus
    val metrics = tvRailMetrics(
        screenWidthDp = adaptiveUi.screenWidthDp,
        screenHeightDp = adaptiveUi.screenHeightDp,
    )
    val primaryEntries = entries.filterNot { it.destination == MainDestination.SETTINGS }
    val profileRequester = remember { FocusRequester() }
    val settingsRequester = destinationFocusRequesters.getValue(MainDestination.SETTINGS)
    val selectedRequester = destinationFocusRequesters.getValue(selected)

    TvRailSurface(
        metrics = metrics,
        expanded = expanded,
        overlayExpansion = adaptiveUi.isTelevision,
        onRailFocusChanged = { focused ->
            if (focused && !railHasFocus) onRailFocused()
            railHasFocus = focused
        },
        onRailEnter = { selectedRequester.requestFocus() },
    ) {
        TvRailBrandTile(Modifier.size(metrics.logoSizeDp.dp))
        Spacer(Modifier.height(metrics.logoItemGapDp.dp))
        primaryEntries.forEachIndexed { index, entry ->
            val requester = destinationFocusRequesters.getValue(entry.destination)
            val previousRequester = primaryEntries.getOrNull(index - 1)
                ?.let { destinationFocusRequesters.getValue(it.destination) }
            val nextRequester = primaryEntries.getOrNull(index + 1)
                ?.let { destinationFocusRequesters.getValue(it.destination) }
                ?: profileRequester
            TvRailDestinationItem(
                icon = entry.icon,
                label = entry.label,
                selected = selected == entry.destination,
                expanded = expanded,
                metrics = metrics,
                onClick = { onSelect(entry.destination) },
                modifier = Modifier
                    .then(contentReturnModifier)
                    .focusRequester(requester)
                    .focusProperties {
                        previousRequester?.let { up = it }
                        down = nextRequester
                    },
            )
            Spacer(Modifier.height(metrics.itemGapDp.dp))
        }
        TvRailDestinationItem(
            icon = Icons.Rounded.Person,
            label = "تغيير المستخدم",
            selected = false,
            expanded = expanded,
            metrics = metrics,
            onClick = onSwitchProfile,
            modifier = Modifier
                .then(contentReturnModifier)
                .focusRequester(profileRequester)
                .focusProperties {
                    primaryEntries.lastOrNull()?.let {
                        up = destinationFocusRequesters.getValue(it.destination)
                    }
                    down = settingsRequester
                },
        )
        Spacer(Modifier.height(metrics.itemGapDp.dp))
        Spacer(Modifier.weight(1f))
        entries.first { it.destination == MainDestination.SETTINGS }.let { entry ->
            TvRailDestinationItem(
                icon = entry.icon,
                label = entry.label,
                selected = selected == entry.destination,
                expanded = expanded,
                metrics = metrics,
                onClick = { onSelect(entry.destination) },
                modifier = Modifier
                    .then(contentReturnModifier)
                    .focusRequester(settingsRequester)
                    .focusProperties { up = profileRequester },
            )
        }
        Spacer(Modifier.height((metrics.itemGapDp * 2f).dp))
    }
}

@Composable
private fun DestinationContent(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    homeContent: HomeContentSnapshot?,
    homeModelIsCurrent: Boolean,
    homeModelSettled: Boolean,
    railFocusRevision: Long,
    favoriteSnapshot: CatalogFavoriteSnapshot,
    isFavorite: (ContentItem) -> Boolean,
    onSelectCategory: (String?) -> Unit,
    onSearch: (String) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onOpenHistory: (HistoryEntry) -> Unit,
    onRemoveHistoryEntry: (String, (Boolean) -> Unit) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onToggleFavoriteWithResult: (ContentItem, (FavoriteMutationOutcome) -> Unit) -> Unit,
    onFavoritesRemovalStarted: () -> Unit,
    onRecentRemovalStarted: () -> Unit,
    onRefresh: () -> Unit,
    onRetryCatalog: (ContentType) -> Unit,
    onOpenNotifications: () -> Unit,
    homeNotificationReturnOwner: HomeNotificationReturnOwner,
    onGrowthAction: (GrowthDestination) -> Unit,
    onSelectDestination: (MainDestination) -> Unit,
    onClearHistory: () -> Unit,
    onPlayDownload: (OfflineDownload) -> Unit,
    onDeleteDownload: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onToggleWifiOnly: () -> Unit,
    onToggleDownloadSchedule: () -> Unit,
    onCycleConcurrentDownloads: () -> Unit,
    onToggleEpisodeNotificationMaster: () -> Unit,
    onCycleDownloadPriority: (OfflineDownload) -> Unit,
    onRefreshAccount: () -> Unit,
    onRunDiagnostics: () -> Unit,
    onLogout: () -> Unit,
    homeMessagePresentation: HomeMessagePresentationState,
    onOpenAnnouncementDetail: (OperationsAnnouncement) -> Unit,
    onOpenUpdateDetail: () -> Unit,
    onActionNotice: (String, ImageVector) -> Unit,
    homeEntryFocusRequester: FocusRequester? = null,
    homeRemovalInputGuard: HomeRemovalInputGuard? = null,
    homeSectionManagerRequester: FocusRequester? = null,
    homeSectionManagerRequestId: Long = 0L,
    initialAllFocusRequester: FocusRequester? = null,
    initialAllFocusPending: Boolean = false,
    downloadsExitFocusRequester: FocusRequester? = null,
    tvSettingsEntryFocusRequester: FocusRequester? = null,
    liveCanonicalCatalog: Catalog? = null,
    liveRecentChannelIds: List<Int> = emptyList(),
) {
    val ownedSettingsEntryFocusRequester = remember { FocusRequester() }
    val settingsEntryFocusRequester =
        tvSettingsEntryFocusRequester ?: ownedSettingsEntryFocusRequester
    when (state.destination) {
        MainDestination.HOME -> CinemaHomeScreen(
            state = state,
            isTv = isTv,
            navigationMemory = navigationMemory,
            homeContent = requireNotNull(homeContent),
            homeModelIsCurrent = homeModelIsCurrent,
            homeModelSettled = homeModelSettled,
            railFocusRevision = railFocusRevision,
            favorites = favoriteSnapshot,
            onOpen = onOpen,
            onOpenHistory = onOpenHistory,
            onRemoveHistoryEntry = onRemoveHistoryEntry,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onRetryCatalog = onRetryCatalog,
            onOpenNotifications = onOpenNotifications,
            homeNotificationReturnOwner = homeNotificationReturnOwner,
            onGrowthAction = onGrowthAction,
            onOpenDownloads = { onSelectDestination(MainDestination.DOWNLOADS) },
            onSelectDestination = onSelectDestination,
            homeMessagePresentation = homeMessagePresentation,
            onOpenAnnouncementDetail = onOpenAnnouncementDetail,
            onOpenUpdateDetail = onOpenUpdateDetail,
            onActionNotice = onActionNotice,
            homeEntryFocusRequester = homeEntryFocusRequester,
            homeRemovalInputGuard = homeRemovalInputGuard,
            homeSectionManagerRequesterOverride = homeSectionManagerRequester,
            homeSectionManagerRequestId = homeSectionManagerRequestId,
        )
        MainDestination.LIVE -> LiveCatalogScreen(
            state = state,
            isTv = isTv,
            navigationMemory = navigationMemory,
            favorites = favoriteSnapshot,
            canonicalCatalog = liveCanonicalCatalog,
            recentChannelIds = liveRecentChannelIds,
            onSelectCategory = onSelectCategory,
            onSearch = onSearch,
            onOpen = onOpen,
            onToggleFavorite = onToggleFavorite,
            onToggleFavoriteWithResult = onToggleFavoriteWithResult,
            onFavoritesRemovalStarted = onFavoritesRemovalStarted,
            onRefresh = onRefresh,
            initialAllFocusRequester = initialAllFocusRequester,
            initialAllFocusPending = initialAllFocusPending,
        )
        MainDestination.MOVIES -> PosterCatalogScreen(
            title = "الافلام",
            type = ContentType.MOVIE,
            destination = MainDestination.MOVIES,
            state = state,
            isTv = isTv,
            navigationMemory = navigationMemory,
            favoriteSnapshot = favoriteSnapshot,
            isFavorite = isFavorite,
            onSelectCategory = onSelectCategory,
            onSearch = onSearch,
            onOpen = onOpen,
            onOpenHistory = onOpenHistory,
            onRemoveHistoryEntry = onRemoveHistoryEntry,
            onRecentRemovalStarted = onRecentRemovalStarted,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onActionNotice = onActionNotice,
            initialAllFocusRequester = initialAllFocusRequester,
            initialAllFocusPending = initialAllFocusPending,
        )
        MainDestination.SERIES -> PosterCatalogScreen(
            title = "المسلسلات",
            type = ContentType.SERIES,
            destination = MainDestination.SERIES,
            state = state,
            isTv = isTv,
            navigationMemory = navigationMemory,
            favoriteSnapshot = favoriteSnapshot,
            isFavorite = isFavorite,
            onSelectCategory = onSelectCategory,
            onSearch = onSearch,
            onOpen = onOpen,
            onOpenHistory = onOpenHistory,
            onRemoveHistoryEntry = onRemoveHistoryEntry,
            onRecentRemovalStarted = onRecentRemovalStarted,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onActionNotice = onActionNotice,
            initialAllFocusRequester = initialAllFocusRequester,
            initialAllFocusPending = initialAllFocusPending,
        )
        MainDestination.FAVORITES -> FavoritesScreen(
            state = state,
            isTv = isTv,
            navigationMemory = navigationMemory,
            isFavorite = isFavorite,
            onOpen = onOpen,
            onToggleFavorite = onToggleFavorite,
            onFavoritesRemovalStarted = onFavoritesRemovalStarted,
            onRefresh = onRefresh,
            onRetryCatalog = onRetryCatalog,
        )
        MainDestination.SEARCH -> UnifiedSearchScreen(state, isTv, navigationMemory, isFavorite, onSearch, onOpen, onToggleFavorite)
        MainDestination.DOWNLOADS -> DownloadsScreen(
            downloads = state.downloads,
            settings = state.downloadSettings,
            isTv = isTv,
            navigationMemory = navigationMemory,
            onPlay = onPlayDownload,
            onDelete = onDeleteDownload,
            onDownloadPrimaryAction = onDownloadPrimaryAction,
            onToggleWifiOnly = onToggleWifiOnly,
            onToggleSchedule = onToggleDownloadSchedule,
            onCycleConcurrent = onCycleConcurrentDownloads,
            onCyclePriority = onCycleDownloadPriority,
            exitFocusRequester = downloadsExitFocusRequester,
        )
        MainDestination.SETTINGS -> SettingsProScreen(
            state = state,
            isTv = isTv,
            onRefreshAccount = onRefreshAccount,
            onRefreshLibrary = {
                onSelectDestination(MainDestination.HOME)
                onRefresh()
            },
            onClearHistory = onClearHistory,
            onOpenDownloads = { onSelectDestination(MainDestination.DOWNLOADS) },
            downloadsEnabled = state.operations.features.downloadsEnabled,
            tvEntryFocusRequester = settingsEntryFocusRequester,
            onToggleWifiOnly = onToggleWifiOnly,
            onToggleDownloadSchedule = onToggleDownloadSchedule,
            onCycleConcurrentDownloads = onCycleConcurrentDownloads,
            notificationMasterEnabled = state.episodeNotificationsEnabled,
            episodeNotificationsAvailable = state.operations.features.episodeNotificationsEnabled,
            onToggleEpisodeNotificationMaster = onToggleEpisodeNotificationMaster,
            onGrowthAction = onGrowthAction,
            onLogout = onLogout,
            onNotice = onActionNotice,
        )
    }
}

@Composable
private fun CinemaHomeScreen(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    homeContent: HomeContentSnapshot,
    homeModelIsCurrent: Boolean,
    homeModelSettled: Boolean,
    railFocusRevision: Long,
    favorites: CatalogFavoriteSnapshot,
    onOpen: (ContentItem) -> Unit,
    onOpenHistory: (HistoryEntry) -> Unit,
    onRemoveHistoryEntry: (String, (Boolean) -> Unit) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onRefresh: () -> Unit,
    onRetryCatalog: (ContentType) -> Unit,
    onOpenNotifications: () -> Unit,
    homeNotificationReturnOwner: HomeNotificationReturnOwner,
    onGrowthAction: (GrowthDestination) -> Unit,
    onOpenDownloads: () -> Unit,
    onSelectDestination: (MainDestination) -> Unit,
    homeMessagePresentation: HomeMessagePresentationState,
    onOpenAnnouncementDetail: (OperationsAnnouncement) -> Unit,
    onOpenUpdateDetail: () -> Unit,
    onActionNotice: (String, ImageVector) -> Unit,
    homeEntryFocusRequester: FocusRequester?,
    homeRemovalInputGuard: HomeRemovalInputGuard?,
    homeSectionManagerRequesterOverride: FocusRequester? = null,
    homeSectionManagerRequestId: Long = 0L,
) {
    val movies = homeContent.movies
    val series = homeContent.series
    val live = homeContent.live
    val continueWatching = homeContent.continueWatching
    val smartRecommendationsEnabled = state.operations.features.smartRecommendationsEnabled
    val becauseYouWatched = if (smartRecommendationsEnabled) homeContent.becauseYouWatched else emptyList()
    val suggested = if (smartRecommendationsEnabled) homeContent.suggested else emptyList()
    val personalizedLive = homeContent.personalizedLive
    // The customer's own Live favorites own the row that used to show one last channel.
    val favoriteLive = remember(homeContent.live, favorites) {
        homeContent.live
            .asSequence()
            .filter { favorites.contains(it) }
            .take(HOME_FAVORITE_LIVE_LIMIT)
            .toList()
    }
    val suggestedLive = remember(personalizedLive, favoriteLive, smartRecommendationsEnabled) {
        if (!smartRecommendationsEnabled) return@remember emptyList()
        val favoriteIds = favoriteLive.mapTo(hashSetOf()) { it.id }
        personalizedLive
            .asSequence()
            .filterNot { it.id in favoriteIds }
            .take(20)
            .toList()
    }
    val popularMovies = homeContent.popularMovies
    val popularSeries = homeContent.popularSeries
    val featuredCandidates = homeContent.featuredCandidates
    val activeDownloads = remember(state.downloads, state.operations.features.downloadsEnabled) {
        if (!state.operations.features.downloadsEnabled) return@remember emptyList()
        state.downloads.filter {
            it.status == OfflineStatus.DOWNLOADING || it.status == OfflineStatus.QUEUED ||
                it.status == OfflineStatus.CHECKING || it.status == OfflineStatus.PAUSED ||
                it.status == OfflineStatus.WAITING_NETWORK || it.status == OfflineStatus.WAITING_SCHEDULE ||
                it.status == OfflineStatus.WAITING_STORAGE
        }.take(4)
    }
    val context = LocalContext.current
    val homeAdaptiveUi = LocalAdaptiveUi.current
    // Compact phones keep the accepted five-action header; the management icon lives at the
    // start of the content area there. TV and rail/tablet layouts have room for it in the header.
    // Astra V6: Home management lives in the Continue Watching section header and in the
    // outside-art footer toolbar, so compact layouts no longer add a separate floating action.
    val showContentManageAction = false
    // One committed Home customization owner per account/profile. The manager interaction scope is
    // captured when it opens so a later profile switch/logout cannot redirect an in-flight write.
    val homeStateScope = context.homeSectionStateScope()
    var homeSectionCustomization by remember(homeStateScope) {
        mutableStateOf(context.homeSectionCustomization())
    }
    var showHomeSectionManager by remember { mutableStateOf(false) }
    var homeSectionManagerScope by remember { mutableStateOf<AccountProfileStateScope?>(null) }
    var restoreHomeSectionManagerFocus by remember { mutableStateOf(false) }
    val ownedHomeSectionManagerRequester = remember { FocusRequester() }
    val homeSectionManagerRequester =
        homeSectionManagerRequesterOverride ?: ownedHomeSectionManagerRequester
    val homeSectionManagerSessionActive = remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        onDispose { homeSectionManagerSessionActive.value = false }
    }
    // An account/profile switch or logout invalidates an open manager session before any stale
    // draft or visibility toggle can reach persistence.
    LaunchedEffect(homeStateScope) {
        if (showHomeSectionManager) {
            showHomeSectionManager = false
            homeSectionManagerScope = null
        }
    }
    val openHomeSectionManager: () -> Unit = {
        val scope = context.homeSectionStateScope()
        if (scope != null && homeSectionManagerSessionActive.value) {
            homeSectionManagerScope = scope
            restoreHomeSectionManagerFocus = true
            showHomeSectionManager = true
        }
    }
    // The persistent shell header owns the visible customization trigger; consume each explicit
    // open request once so returning to Home later never reopens the dialog.
    var handledHomeSectionManagerRequestId by remember {
        mutableLongStateOf(homeSectionManagerRequestId)
    }
    LaunchedEffect(homeSectionManagerRequestId) {
        if (homeSectionManagerRequestId > handledHomeSectionManagerRequestId) {
            handledHomeSectionManagerRequestId = homeSectionManagerRequestId
            openHomeSectionManager()
        }
    }
    var pendingContinueRowFocus by remember { mutableStateOf<HomeEmptyRowFocusRequest?>(null) }
    var nextContinueRowFocusRequestId by remember { mutableLongStateOf(0L) }
    val homeRemovalSessionActive = remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        onDispose { homeRemovalSessionActive.value = false }
    }
    val removeHistoryRef = rememberUpdatedState(onRemoveHistoryEntry)
    val actionNoticeRef = rememberUpdatedState(onActionNotice)
    val homeRowFocusRequesters = remember { mutableMapOf<String, FocusRequester>() }
    val homeRowFocusTargets = remember { mutableMapOf<String, HomeRowFocusTarget>() }
    LaunchedEffect(navigationMemory) { pendingContinueRowFocus = null }
    val removalController = remember {
        HomeHistoryRemovalController(
            removeHistory = { key, result -> removeHistoryRef.value(key, result) },
            onSuccessfulRemoval = { wasLastCard ->
                if (wasLastCard) {
                    nextContinueRowFocusRequestId += 1L
                    pendingContinueRowFocus = HomeEmptyRowFocusRequest(nextContinueRowFocusRequestId)
                }
            },
            canPublishSuccess = { homeRemovalSessionActive.value },
            onSuccessNotice = { title ->
                actionNoticeRef.value(
                    homeRemovalNotice(title),
                    Icons.Rounded.DeleteOutline,
                )
            },
        )
    }
    fun rowFocusRequester(rowKey: String): FocusRequester =
        homeRowFocusRequesters.getOrPut(rowKey) { FocusRequester() }
    fun rowFocusTarget(rowKey: String): HomeRowFocusTarget =
        homeRowFocusTargets.getOrPut(rowKey) { HomeRowFocusTarget() }
    var featuredIdentity by remember(navigationMemory) { mutableStateOf<String?>(null) }
    val featured = remember(featuredIdentity, featuredCandidates, movies, series) {
        resolvePresentedHomeHero(
            currentHeroIdentity = featuredIdentity,
            featuredCandidates = featuredCandidates,
            movies = movies,
            series = series,
        )
    }
    val resolvedFeaturedIdentity = featured?.let(::homeHeroIdentity)
    LaunchedEffect(resolvedFeaturedIdentity) {
        if (resolvedFeaturedIdentity != featuredIdentity) {
            featuredIdentity = resolvedFeaturedIdentity
        }
    }
    LaunchedEffect(featuredCandidates) {
        while (featuredCandidates.size > 1) {
            delay(9_000L)
            featuredIdentity = nextHomeHeroIdentity(
                currentHeroIdentity = featuredIdentity,
                featuredCandidates = featuredCandidates,
            )
        }
    }
    val homeMovies = remember(movies, featured) {
        movies.asSequence()
            .filterNot { it.type == featured?.type && it.id == featured.id }
            .take(28)
            .toList()
    }
    val homeSeries = remember(series, featured) {
        series.asSequence()
            .filterNot { it.type == featured?.type && it.id == featured.id }
            .take(28)
            .toList()
    }
    // Saved VOD favorites reuse the existing per-profile Favorites projection. The Live favorites
    // row stays separate; this row keeps only movies and series and never scans catalogs on focus.
    val favoriteProjectionInput = remember(state.catalogs, state.favorites) {
        FavoriteCatalogProjectionInput(state.catalogs, state.favorites)
    }
    val cachedFavoriteProjection = remember(favoriteProjectionInput) {
        navigationMemory.cachedFavoriteProjection(favoriteProjectionInput)
    }
    val favoriteProjectionState by produceState<List<ContentItem>?>(
        initialValue = cachedFavoriteProjection
            ?: navigationMemory.lastGoodFavoriteProjection(state.catalogs),
        key1 = favoriteProjectionInput,
    ) {
        value = navigationMemory.favoriteProjection(favoriteProjectionInput)
    }
    val savedFavoriteItems = remember(favoriteProjectionState, state.favorites) {
        homeSavedFavoriteItems(favoriteProjectionState.orEmpty())
            .filter { item -> "${item.type.name}:${item.id}" in state.favorites }
    }
    // New episodes come only from the existing local notification pipeline; no catalog-date
    // inference and no second polling engine.
    val newEpisodeNotificationsEnabled = state.operations.features.episodeNotificationsEnabled &&
        state.episodeNotificationsEnabled
    val newEpisodeItems = remember(
        state.localNotifications,
        state.homeNewEpisodeSeries,
        state.notificationSubscribedSeriesIds,
        newEpisodeNotificationsEnabled,
        state.history,
    ) {
        homeNewEpisodeItems(
            notifications = state.localNotifications,
            seriesById = state.homeNewEpisodeSeries,
            subscribedSeriesIds = state.notificationSubscribedSeriesIds,
            enabled = newEpisodeNotificationsEnabled,
            history = state.history,
        )
    }
    val newEpisodeSeries = remember(newEpisodeItems) { newEpisodeItems.map { it.series } }
    val newEpisodeBySeriesId = remember(newEpisodeItems) {
        newEpisodeItems.associateBy { it.series.id }
    }
    // One effective Home row model drives rendering, row indices, LazyColumn keys and focus
    // restoration. Hiding a row never removes its content, and an empty source creates no row.
    val availableHomeContentKeys = remember(
        continueWatching,
        favoriteLive,
        savedFavoriteItems,
        newEpisodeSeries,
        activeDownloads,
        becauseYouWatched,
        suggested,
        homeMovies,
        homeSeries,
        popularMovies,
        popularSeries,
        suggestedLive,
    ) {
        buildSet {
            if (continueWatching.isNotEmpty()) add("continue")
            if (favoriteLive.isNotEmpty()) add("favorite-live")
            if (savedFavoriteItems.isNotEmpty()) add("favorite-vod")
            if (newEpisodeSeries.isNotEmpty()) add("new-episodes")
            if (activeDownloads.isNotEmpty()) add("downloads")
            if (becauseYouWatched.isNotEmpty()) add("because-watched")
            if (suggested.isNotEmpty()) add("recommended")
            if (homeMovies.isNotEmpty()) add("recent-movies")
            if (homeSeries.isNotEmpty()) add("recent-series")
            if (popularMovies.isNotEmpty()) add("top-movies")
            if (popularSeries.isNotEmpty()) add("top-series")
            if (suggestedLive.isNotEmpty()) add("popular-live")
        }
    }
    val homeSectionRowModel = remember(homeSectionCustomization, availableHomeContentKeys) {
        homeSectionRows(homeSectionCustomization, availableHomeContentKeys)
    }
    val visibleHomeSectionRows = remember(homeSectionRowModel) {
        homeSectionRowModel.filter { it.visible }
    }
    // Committed visible order before content availability; Continue Watching removal uses it so
    // the row that just emptied still has its real previous logical position.
    val homeCustomizationVisibleOrder = remember(homeSectionCustomization) {
        homeSectionCustomizationVisibleOrder(homeSectionCustomization)
    }
    // When the last saved favorite or new-episode row disappears while its card owned focus, move
    // focus to the always-present management trigger instead of leaving it on a detached target.
    var savedFavoriteRowHadContent by remember { mutableIntStateOf(savedFavoriteItems.size) }
    var newEpisodeRowHadContent by remember { mutableIntStateOf(newEpisodeSeries.size) }
    LaunchedEffect(savedFavoriteItems, newEpisodeSeries, showHomeSectionManager, homeModelIsCurrent) {
        if (!showHomeSectionManager && homeModelIsCurrent) {
            val rememberedRow = navigationMemory.position(MainDestination.HOME).rowKey
            if (
                savedFavoriteRowHadContent > 0 &&
                savedFavoriteItems.isEmpty() &&
                rememberedRow == "favorite-vod"
            ) {
                runCatching { homeSectionManagerRequester.requestFocus() }
            }
            if (
                newEpisodeRowHadContent > 0 &&
                newEpisodeSeries.isEmpty() &&
                rememberedRow == "new-episodes"
            ) {
                runCatching { homeSectionManagerRequester.requestFocus() }
            }
        }
        savedFavoriteRowHadContent = savedFavoriteItems.size
        newEpisodeRowHadContent = newEpisodeSeries.size
    }
    val homeHeroSourceAvailable =
        state.catalogs[ContentType.MOVIE]?.items?.isNotEmpty() == true ||
            state.catalogs[ContentType.SERIES]?.items?.isNotEmpty() == true
    val presentationTransitionPending = homePresentationTransitionPending(
        hasUsableHomeHeroSource = homeHeroSourceAvailable,
        presentedHasHero = homeContent.hasHomeHeroSource(),
        homeModelSettled = homeModelSettled,
    )
    val loading = state.isHomePreparationPending ||
        presentationTransitionPending ||
        ContentType.MOVIE in state.loadingTypes ||
        ContentType.SERIES in state.loadingTypes
    val homeV6Metrics = LocalV6AdaptiveMetrics.current
    val homeDensity = LocalDensity.current
    var homeRootBoundsInWindow by remember { mutableStateOf(Rect.Zero) }
    val homePanePlan = v6LocalPanePlan(
        paneBoundsPx = homeV6Metrics.paneBoundsPx,
        rootBoundsPx = homeRootBoundsInWindow,
        density = homeDensity.density,
        posture = homeV6Metrics.posture,
        hasSeparatingFeature = homeV6Metrics.hasSeparatingFeature,
        fallbackWidthDp = homeV6Metrics.usableWidthDp,
        fallbackHeightDp = homeV6Metrics.usableHeightDp,
        minPrimaryWidthDp = 240f,
        minSecondaryWidthDp = 220f,
    )
    val homeBookSplit = homePanePlan.mode == V6ScreenPaneMode.BOOK_SPLIT
    val homeTabletopStack = homePanePlan.mode == V6ScreenPaneMode.TABLETOP_STACK
    val homeSingleLargestPane = homePanePlan.mode == V6ScreenPaneMode.SINGLE_LARGEST
    val homePaneConstrained = homeBookSplit || homeTabletopStack || homeSingleLargestPane
    // One Home entry/return intent for this composition. It is armed only from the remembered
    // position, never from catalog/model publication or hero rotation.
    val remembered = navigationMemory.position(MainDestination.HOME)
    // Upper-focus transaction for the Home vertical feed: focus returning from lower Home content
    // into a hero action or the persistent Home header snaps the actual LazyListState to 0/0.
    // Lower-content focus immediately revokes ownership so a later effect cannot pull the feed.
    var homeFeedUpperFocusOwned by remember { mutableStateOf(false) }
    var homeFeedUpperFocusRevision by remember { mutableLongStateOf(0L) }
    // Lower-row TV focus reveal ownership. One real focus event in a lower Home row records the
    // authoritative row key; the measured reveal below reveals that row's own heading, heading
    // gap and complete card bounds with the measured focus/safe clearance.
    var homeTvRowRevealSerial by remember { mutableLongStateOf(0L) }
    var homeTvRowRevealRequest by remember { mutableStateOf<HomeTvRowRevealRequest?>(null) }
    var homeFocusedRowKey by remember { mutableStateOf<String?>(null) }
    // Focus ownership revision invalidates suspended row-reveal work as soon as real focus moves
    // outside the row that armed it (another row, hero, header, rail, messages or downloads).
    var homeFocusOwnershipRevision by remember { mutableLongStateOf(0L) }
    val revokeHomeRowFocusOwnership: () -> Unit = {
        homeTvRowRevealRequest = null
        if (homeFocusedRowKey != null) homeFocusedRowKey = null
        homeFocusOwnershipRevision += 1L
    }
    // Region-entry ownership: only the transition into the upper region requests one top
    // restoration. Child-to-child hero/header focus moves never re-arm or repeat the reset.
    val markHomeFeedUpperFocused: () -> Unit = {
        revokeHomeRowFocusOwnership()
        if (!homeFeedUpperFocusOwned) {
            homeFeedUpperFocusOwned = true
            homeFeedUpperFocusRevision += 1L
        }
    }
    val homeRestoreOwner = remember(navigationMemory) {
        HomeFocusRestoreOwner(
            remembered = remembered,
            initialEntryIntent = remembered.rowKey.isNotBlank() &&
                !homeNotificationReturnOwner.isPending(),
            onFocusEvent = homeNotificationReturnOwner::cancel,
            onContentRegionFocused = { isUpperContent ->
                if (isUpperContent) {
                    markHomeFeedUpperFocused()
                } else {
                    homeFeedUpperFocusOwned = false
                }
            },
            onContentPositionFocused = { position ->
                val rowKey = position?.rowKey?.takeIf {
                    it.isNotBlank() && it != "hero" && it != "home-messages"
                }
                if (rowKey == null) {
                    if (homeFocusedRowKey != null || homeTvRowRevealRequest != null) {
                        revokeHomeRowFocusOwnership()
                    }
                } else if (homeFocusedRowKey != rowKey) {
                    homeFocusedRowKey = rowKey
                    homeTvRowRevealRequest = null
                    homeFocusOwnershipRevision += 1L
                }
            },
        )
    }
    // Truthful Home error classification reuses the accepted Movies connectivity owner: only a
    // confirmed offline state gets the WifiOff wording; other failures keep the real message.
    val homeNetworkUsable by rememberUsableNetworkState()
    val homeErrorCopy = state.errorMessage?.let { message ->
        moviesCatalogErrorCopy(offline = !homeNetworkUsable, serverMessage = message)
    }
    val homeScopedFailureCopy = scopedCatalogFailureCopy(state.catalogFailures)
    val homeNoticeCopy = when {
        homeErrorCopy != null && homeScopedFailureCopy != null ->
            homeErrorCopy.copy(body = homeScopedFailureCopy.body)
        homeErrorCopy != null -> homeErrorCopy
        else -> homeScopedFailureCopy
    }
    val retryableHomeFailures = retryableCatalogFailureTypes(state.catalogFailures)
    val homeNoticeRetryable = if (state.catalogFailures.isNotEmpty()) {
        retryableHomeFailures.isNotEmpty()
    } else {
        state.errorRetryable
    }

    // One Home message zone owns the non-blocking renewal, announcement and optional-update
    // presentation. GrowthPolicy, the eligible Operations announcement and the current OPTIONAL
    // update decision remain the only policy owners; the zone only renders their real output.
    val renewalBanner = evaluateRenewalBanner(
        growth = state.operations.growth,
        expiresAtEpochSeconds = state.account?.expiresAtEpochSeconds,
    )
    val announcementMessage = state.operations.announcementPopup
    val optionalUpdate = state.operations.update.takeIf {
        state.operations.updateDecision == OperationsUpdateDecision.OPTIONAL
    }
    val hasHomeMessages = renewalBanner != null ||
        announcementMessage != null ||
        optionalUpdate != null
    HomeMessageOwnership(
        presentation = homeMessagePresentation,
        announcement = announcementMessage,
        optionalUpdate = optionalUpdate,
        persistentAnnouncement = state.operations.persistentAnnouncement,
    )

    val rowIndexByKey = homeSectionRowIndices(
        isTv = isTv,
        hasMessages = hasHomeMessages,
        hasNotice = homeNoticeCopy != null,
        hasContentManageAction = showContentManageAction,
        contentKeys = visibleHomeSectionRows.map(HomeSectionRow::key),
    )
    val messageRow = rowIndexByKey["home-messages"] ?: -1
    val initialRow = rowIndexByKey[remembered.rowKey] ?: 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialRow)
    LaunchedEffect(homeFeedUpperFocusRevision, homeFeedUpperFocusOwned) {
        val revision = homeFeedUpperFocusRevision
        if (!homeFeedUpperFocusOwned || revision == 0L) return@LaunchedEffect
        restoreHomeFeedTopOnUpperFocus(
            listState = listState,
            isStillOwned = {
                homeFeedUpperFocusOwned && homeFeedUpperFocusRevision == revision
            },
        )
    }
    val availableHomeContentRows = remember(visibleHomeSectionRows) {
        visibleHomeSectionRows.mapTo(linkedSetOf()) { it.key }
    }
    LaunchedEffect(pendingContinueRowFocus?.id, navigationMemory, continueWatching.isEmpty(), availableHomeContentRows) {
        val request = pendingContinueRowFocus ?: return@LaunchedEffect
        if (continueWatching.isNotEmpty()) return@LaunchedEffect
        val targetRow = removalFocusTarget(
            previousKeys = homeCustomizationVisibleOrder,
            remainingKeys = availableHomeContentRows.toList(),
            removedKey = "continue",
        )
        val handoff = HomeEmptyRowFocusHandoff(
            ensureRowAvailable = { rowKey ->
                val targetIndex = rowIndexByKey[rowKey]
                if (targetIndex == null) {
                    false
                } else {
                    if (listState.layoutInfo.visibleItemsInfo.none { it.key == rowKey }) {
                        listState.scrollToItem(targetIndex)
                    }
                    snapshotFlow {
                        listState.layoutInfo.visibleItemsInfo.any { it.key == rowKey }
                    }.first { it }
                    true
                }
            },
            focusRowFirstCard = { rowKey ->
                homeRowFocusTargets[rowKey]?.focusFirstCard() ?: false
            },
            focusHomeEntry = { homeEntryFocusRequester?.requestFocus() ?: false },
        )
        if (handoff.run(targetRow) && pendingContinueRowFocus?.id == request.id) {
            pendingContinueRowFocus = null
        }
    }
    val homeHeroFocusRequester = remember { FocusRequester() }
    val homeColumnSaveFocusRequester = remember { FocusRequester() }
    // Shared by both hero-absent retry surfaces so a refresh start cannot drop focus to the rail.
    val homeRefreshFocusState = remember { HomeRefreshFocusState() }
    val requestHomeRefresh = {
        homeRestoreOwner.onHeaderFocused()
        if (featured == null) homeRefreshFocusState.requested = true
        onRefresh()
    }
    val homeRetryAction: () -> Unit = if (state.catalogFailures.isNotEmpty()) {
        { retryableHomeFailures.forEach(onRetryCatalog) }
    } else {
        requestHomeRefresh
    }
    // One Home restoration owner for the remembered row. It waits for the exact model when Home
    // is still staging, brings the remembered row into the vertical viewport, and uses the hero
    // only as the deterministic fallback when the entire row has disappeared. Card-level effects
    // own the stable item key inside a surviving row. The entry intent is consumed by the actual
    // focus handoff, so later model publication cannot re-run it.
    var homeReturnRestoreHandled by remember(navigationMemory) { mutableStateOf(false) }
    val currentRailFocusRevision by rememberUpdatedState(railFocusRevision)
    val homeReturnRailBaseline = remember(navigationMemory) { railFocusRevision }
    LaunchedEffect(railFocusRevision) {
        if (railFocusRevision != homeReturnRailBaseline) {
            homeRestoreOwner.onRailFocused()
            markHomeFeedUpperFocused()
        }
    }
    LaunchedEffect(homeModelIsCurrent, homeModelSettled, remembered.rowKey, remembered.itemKey, homeContent) {
        if (homeReturnRestoreHandled) return@LaunchedEffect
        if (remembered.rowKey.isBlank()) {
            // First entry: leave the normal shell entry focus untouched, and never let a later
            // in-place row change (for example Continue Watching removal) re-arm restoration.
            homeReturnRestoreHandled = true
            homeRestoreOwner.onRestored()
            return@LaunchedEffect
        }
        if (!homeModelIsCurrent || !homeModelSettled) return@LaunchedEffect

        fun restoreNoLongerOwned(): Boolean =
            !homeRestoreOwner.canRestoreRow(
                remembered = remembered,
                current = navigationMemory.position(MainDestination.HOME),
                railFocusBaseline = homeReturnRailBaseline,
                currentRailFocusRevision = currentRailFocusRevision,
            )

        val restoreLazyKey = remembered.rowKey
        val row = rowIndexByKey[restoreLazyKey]
        if (row != null && row >= 0) {
            if (restoreNoLongerOwned()) {
                homeReturnRestoreHandled = true
                homeRestoreOwner.onRestored()
                return@LaunchedEffect
            }
            if (listState.layoutInfo.visibleItemsInfo.none { it.key == restoreLazyKey }) {
                listState.scrollToItem(row)
            }
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.any { it.key == restoreLazyKey }
            }.first { it }
            if (restoreNoLongerOwned()) {
                homeReturnRestoreHandled = true
                homeRestoreOwner.onRestored()
                return@LaunchedEffect
            }
            homeReturnRestoreHandled = true
            // This row has no card-level restoration owner of its own.
            if (remembered.rowKey == "downloads") {
                homeRestoreOwner.onRestored()
            }
        } else {
            // A vanished row falls back to the hero. Reveal and place the hero first; requesting
            // focus on an offscreen/unattached fallback is not a valid restoration.
            fun restoreEntryNoLongerOwned(): Boolean =
                !homeRestoreOwner.canRestoreEntry(
                    current = navigationMemory.position(MainDestination.HOME),
                    railFocusBaseline = homeReturnRailBaseline,
                    currentRailFocusRevision = currentRailFocusRevision,
                )
            if (restoreEntryNoLongerOwned()) {
                homeReturnRestoreHandled = true
                homeRestoreOwner.onRestored()
                return@LaunchedEffect
            }
            val focused = revealAndFocusHomeHero(
                listState = listState,
                isFocusOwnershipLost = ::restoreEntryNoLongerOwned,
                requestFocus = { runCatching { homeHeroFocusRequester.requestFocus() }.getOrDefault(false) },
            )
            if (focused) {
                homeReturnRestoreHandled = true
                homeRestoreOwner.onRestored()
            } else if (restoreEntryNoLongerOwned()) {
                homeReturnRestoreHandled = true
                homeRestoreOwner.onRestored()
            }
        }
    }

    val homeHeroContent: @Composable (Dp?) -> Unit = { heightOverride ->
        Box(Modifier.fillMaxWidth()) {
                if (featured != null) {
                    LaunchedEffect(homeModelIsCurrent, remembered.rowKey) {
                        if (!homeModelIsCurrent || remembered.rowKey != "hero") return@LaunchedEffect
                        fun restoreNoLongerOwned(): Boolean =
                            !homeRestoreOwner.canRestoreEntry(
                                current = navigationMemory.position(MainDestination.HOME),
                                railFocusBaseline = homeReturnRailBaseline,
                                currentRailFocusRevision = currentRailFocusRevision,
                            )
                        if (restoreNoLongerOwned()) {
                            homeRestoreOwner.onRestored()
                            return@LaunchedEffect
                        }
                        withFrameNanos { }
                        if (restoreNoLongerOwned()) {
                            homeRestoreOwner.onRestored()
                            return@LaunchedEffect
                        }
                        requestHomeRestoreFocus(
                            requestFocus = { homeHeroFocusRequester.requestFocus() },
                            onRestored = homeRestoreOwner::onRestored,
                        )
                    }
                    val featuredIndex = featuredCandidates
                        .indexOfFirst { homeHeroIdentity(it) == homeHeroIdentity(featured) }
                        .coerceAtLeast(0)
                    CinemaHero(
                        item = featured,
                        isTv = isTv,
                        isFavorite = favorites.contains(featured),
                        onOpen = { onOpen(featured) },
                        onToggleFavorite = { onToggleFavorite(featured) },
                        onRefresh = onRefresh,
                        isLoading = loading,
                        unreadNotificationCount = state.unreadNotificationCount,
                        onOpenNotifications = onOpenNotifications,
                        topActions = {},
                        notificationBellModifier = Modifier,
                        watchModifier = Modifier.focusRequester(homeHeroFocusRequester),
                        heightOverride = heightOverride,
                        onHeaderFocused = {
                            homeRestoreOwner.onHeaderFocused()
                            revokeHomeRowFocusOwnership()
                        },
                        onFocused = {
                            navigationMemory.save(
                                MainDestination.HOME,
                                "${featured.type}:${featured.id}",
                                0,
                                "hero",
                                0,
                            )
                            homeRestoreOwner.onContentFocused(
                                navigationMemory.position(MainDestination.HOME),
                            )
                        },
                        heroCount = featuredCandidates.size.coerceAtLeast(1),
                        heroIndex = featuredIndex,
                    )
                } else {
                    HomePlaceholder(
                        loading = loading,
                        onRefresh = homeRetryAction,
                        isTv = isTv,
                        unreadNotificationCount = state.unreadNotificationCount,
                        onOpenNotifications = onOpenNotifications,
                        onHeaderFocused = {
                            homeRestoreOwner.onHeaderFocused()
                            revokeHomeRowFocusOwnership()
                        },
                        errorTitle = homeErrorCopy?.title,
                        errorBody = homeErrorCopy?.body,
                        networkFailure = !homeNetworkUsable,
                        showRetry = homeNoticeRetryable,
                        refreshModifier = Modifier.focusRequester(homeHeroFocusRequester),
                        refreshFocusRequester = homeHeroFocusRequester,
                        topActions = {},
                        notificationBellModifier = Modifier,
                    )
                    HomeRefreshFocusAnchor(
                        state = homeRefreshFocusState,
                        isTv = isTv,
                        loading = loading,
                        restoreRequester = homeHeroFocusRequester,
                    )
                }
        }
    }
    val continueSection: @Composable (Int) -> Unit = { continueRowIndex ->
        HomeContinueWatchingSection(
            title = "متابعة المشاهدة",
            rowKey = "continue",
            rowIndex = continueRowIndex,
            entries = continueWatching,
            isTv = isTv,
            navigationMemory = navigationMemory,
            onOpen = onOpenHistory,
            homeModelIsCurrent = homeModelIsCurrent,
            railFocusRevision = railFocusRevision,
            homeReturnRailBaseline = homeReturnRailBaseline,
            homeRestoreOwner = homeRestoreOwner,
            removalController = removalController,
            onRemoteRemovalStarted = { homeRemovalInputGuard?.begin() },
        )
    }
    val homeFamily = astraFamily(
        usableWidthDp = homeV6Metrics.usableWidthDp,
        usableHeightDp = homeV6Metrics.usableHeightDp,
        isTelevision = isTv,
        hasFeatureData = homeV6Metrics.hasFeatureData,
    )
    val homeDesignPadDp = homeV6Metrics.unitDp * astraContentPaddingU(homeFamily)
    val homeSafeHorizontalDp = if (isTv) {
        tvPageSafeInsets(
            screenWidthDp = homeAdaptiveUi.screenWidthDp,
            screenHeightDp = homeAdaptiveUi.screenHeightDp,
        ).horizontalDp
    } else {
        maxOf(homeV6Metrics.insets.leftDp, homeV6Metrics.insets.rightDp)
    }
    val homeSafeVerticalDp = if (isTv) {
        tvPageSafeInsets(
            screenWidthDp = homeAdaptiveUi.screenWidthDp,
            screenHeightDp = homeAdaptiveUi.screenHeightDp,
        ).verticalDp
    } else {
        homeV6Metrics.insets.effectiveBottomDp
    }
    val homeHorizontalPadDp = astraAppliedInset(homeDesignPadDp, homeSafeHorizontalDp)
    val homeTopPadDp = homeV6Metrics.unitDp * 0.4f
    val homeHorizontalGutterDp = homeHorizontalPadDp.dp
    val homeTvRowRevealMarginDpValue = if (isTv) {
        homeTvRowRevealMarginDp(homeV6Metrics.unitDp, homeDensity.density)
    } else {
        0f
    }
    val homeTvRowRevealMarginPx = with(homeDensity) {
        homeTvRowRevealMarginDpValue.dp.roundToPx()
    }
    val requestHomeTvRowReveal: (String) -> Unit = { rowKey ->
        if (isTv) {
            if (homeFocusedRowKey != rowKey) {
                homeFocusedRowKey = rowKey
                homeTvRowRevealRequest = null
                homeFocusOwnershipRevision += 1L
            }
            val info = listState.layoutInfo
            val row = info.visibleItemsInfo.firstOrNull { it.key == rowKey }
            if (homeTvRowRevealNeeded(
                    rowTop = row?.offset,
                    rowBottom = row?.let { it.offset + it.size },
                    viewportStart = info.viewportStartOffset,
                    viewportEnd = info.viewportEndOffset,
                    marginPx = homeTvRowRevealMarginPx,
                )
            ) {
                homeTvRowRevealSerial += 1L
                homeTvRowRevealRequest = HomeTvRowRevealRequest(
                    homeTvRowRevealSerial,
                    rowKey,
                    homeFocusOwnershipRevision,
                )
            }
        }
    }
    val homeBottomPadDp = if (isTv) {
        homeTvEndOfListClearanceDp(
            unitDp = homeV6Metrics.unitDp,
            safeBottomInsetDp = homeSafeVerticalDp,
            revealMarginDp = homeTvRowRevealMarginDpValue,
        )
    } else {
        astraAppliedInset(homeV6Metrics.unitDp * 3f, homeSafeVerticalDp)
    }
    LaunchedEffect(homeTvRowRevealRequest, isTv, listState) {
        val request = homeTvRowRevealRequest ?: return@LaunchedEffect
        if (!isTv) return@LaunchedEffect
        fun stillOwnsReveal(): Boolean =
            homeTvRowRevealRequest?.id == request.id &&
                homeFocusedRowKey == request.rowKey &&
                homeFocusOwnershipRevision == request.ownerRevision
        if (!stillOwnsReveal()) return@LaunchedEffect
        // The focused card is already attached; wait one real layout frame so the framework's
        // own card-rect reveal and the row measurement settle before applying the row correction.
        withFrameNanos { }
        if (!stillOwnsReveal()) return@LaunchedEffect
        val layoutInfo = listState.layoutInfo
        val rowItem = layoutInfo.visibleItemsInfo.firstOrNull { it.key == request.rowKey }
            ?: return@LaunchedEffect
        val correction = homeTvRowRevealCorrection(
            rowTop = rowItem.offset,
            rowBottom = rowItem.offset + rowItem.size,
            viewportStart = layoutInfo.viewportStartOffset,
            viewportEnd = layoutInfo.viewportEndOffset,
            marginPx = homeTvRowRevealMarginPx,
        )
        if (correction != 0 && stillOwnsReveal()) {
            listState.scrollBy(correction.toFloat())
        }
    }
    // Home model/favorite projection publication can add rows above the focused lower row. Keep
    // that focused row attached and inside the measured reveal window instead of leaving focus on
    // an unplaced (zero-bounds) row after the asynchronous model replacement. Every suspension is
    // revalidated against real focus ownership so obsolete work cannot scroll back after the user
    // has moved to another row, the hero, header or another control.
    val currentHomeFocusedRowKey by rememberUpdatedState(homeFocusedRowKey)
    LaunchedEffect(isTv, homeModelIsCurrent, homeModelSettled, visibleHomeSectionRows) {
        if (!isTv || !homeModelIsCurrent) return@LaunchedEffect
        val rowKey = currentHomeFocusedRowKey ?: return@LaunchedEffect
        val ownerRevision = homeFocusOwnershipRevision
        fun stillOwnsRow(): Boolean =
            homeFocusedRowKey == rowKey && homeFocusOwnershipRevision == ownerRevision
        val targetIndex = rowIndexByKey[rowKey] ?: return@LaunchedEffect
        val expectedItemCount = (rowIndexByKey.values.maxOrNull() ?: 0) + 1
        // Wait for the updated row list to be laid out (a real layout signal, not a timer).
        snapshotFlow { listState.layoutInfo.totalItemsCount >= expectedItemCount }.first { it }
        if (!stillOwnsRow()) return@LaunchedEffect
        withFrameNanos { }
        if (!stillOwnsRow()) return@LaunchedEffect
        var rowItem = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == rowKey }
        if (rowItem == null || rowItem.size <= 0) {
            if (!stillOwnsRow()) return@LaunchedEffect
            listState.scrollToItem(targetIndex)
            if (!stillOwnsRow()) return@LaunchedEffect
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.any { it.key == rowKey && it.size > 0 }
            }.first { it }
            if (!stillOwnsRow()) return@LaunchedEffect
        }
        val info = listState.layoutInfo
        val settledItem = info.visibleItemsInfo.firstOrNull { it.key == rowKey } ?: return@LaunchedEffect
        val correction = homeTvRowRevealCorrection(
            rowTop = settledItem.offset,
            rowBottom = settledItem.offset + settledItem.size,
            viewportStart = info.viewportStartOffset,
            viewportEnd = info.viewportEndOffset,
            marginPx = homeTvRowRevealMarginPx,
        )
        if (correction != 0 && stillOwnsRow()) listState.scrollBy(correction.toFloat())
    }
    val homeFeed: @Composable (Boolean, Modifier) -> Unit = { hideHero, feedModifier ->
    CompositionLocalProvider(LocalBringIntoViewSpec provides HomeFeedBringIntoViewSpec) {
    LazyColumn(
        state = listState,
        modifier = feedModifier.saveFocusedChildOnExit(homeColumnSaveFocusRequester)
            .testTag("home-feed"),
        // The feed itself is full pane width: vertical scrolling stays at the physical edges while
        // each non-row surface owns its measured gutter and each horizontal shelf transfers that
        // gutter into its LazyRow content padding.
        contentPadding = PaddingValues(
            top = homeTopPadDp.dp,
            bottom = homeBottomPadDp.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(
            (homeV6Metrics.unitDp * astraSectionSpacingU(homeFamily)).dp,
        ),
    ) {
        item(key = "hero") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = homeHorizontalGutterDp),
            ) {
                if (hideHero) {
                    Spacer(Modifier.height(0.dp))
                } else {
                    homeHeroContent(null)
                }
            }
        }
        if (hasHomeMessages) {
            item(key = "home-messages") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = homeHorizontalGutterDp),
                ) {
                    HomeSectionPadding(isTv) {
                        HomeMessagesZone(
                            renewal = renewalBanner,
                            announcement = announcementMessage,
                            optionalUpdate = optionalUpdate,
                            download = state.operations.download,
                            isTv = isTv,
                            rowIndex = messageRow,
                            remembered = remembered,
                            navigationMemory = navigationMemory,
                            homeModelIsCurrent = homeModelIsCurrent,
                            railFocusRevision = railFocusRevision,
                            homeReturnRailBaseline = homeReturnRailBaseline,
                            homeRestoreOwner = homeRestoreOwner,
                            onRenewal = { onGrowthAction(GrowthDestination.RENEWAL) },
                            onOpenAnnouncementDetail = onOpenAnnouncementDetail,
                            onOpenUpdateDetail = onOpenUpdateDetail,
                        )
                    }
                }
            }
        }
        if (homeNoticeCopy != null) {
            item(key = "error-notice") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = homeHorizontalGutterDp),
                ) {
                    HomeSectionPadding(isTv) {
                        MoviesErrorNotice(
                            title = homeNoticeCopy.title,
                            body = homeNoticeCopy.body,
                            onRetry = homeRetryAction,
                            isTv = isTv,
                            networkFailure = !homeNetworkUsable,
                            showRetry = homeNoticeRetryable,
                            modifier = Modifier.padding(
                                horizontal = if (isTv) 0.dp else 14.dp,
                                vertical = if (isTv) 4.dp else 6.dp,
                            ),
                        )
                    }
                }
            }
        }
        // If compact management ever becomes active again, it must use the same header-owned
        // requester instead of introducing a second customization trigger. The published V6
        // layout keeps this disabled (showContentManageAction = false).
        if (showContentManageAction) {
            item(key = "home-section-manage") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = homeHorizontalGutterDp),
                ) {
                    HomeSectionPadding(isTv) {
                        Box(Modifier.fillMaxWidth()) {
                            Box(Modifier.align(Alignment.CenterStart)) {
                                RoundAction(
                                    icon = Icons.Rounded.Tune,
                                    description = "تخصيص الرئيسية",
                                    onClick = openHomeSectionManager,
                                    compact = true,
                                    requester = homeSectionManagerRequester,
                                    onFocused = { homeRestoreOwner.onContentFocused(null) },
                                )
                            }
                        }
                    }
                }
            }
        }
        visibleHomeSectionRows.forEach { row ->
            val index = rowIndexByKey.getValue(row.key)
            item(key = row.key) {
                HomeSectionPadding(isTv) {
                    when (row.key) {
                        "continue" -> HomeContinueWatchingSection(
                            title = row.label,
                            rowKey = row.key,
                            rowIndex = index,
                            entries = continueWatching,
                            isTv = isTv,
                            navigationMemory = navigationMemory,
                            onOpen = onOpenHistory,
                            homeModelIsCurrent = homeModelIsCurrent,
                            railFocusRevision = railFocusRevision,
                            homeReturnRailBaseline = homeReturnRailBaseline,
                            homeRestoreOwner = homeRestoreOwner,
                            removalController = removalController,
                            onRemoteRemovalStarted = { homeRemovalInputGuard?.begin() },
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "favorite-live" -> HomeBoxedSection(
                            row.label, row.key, index, favoriteLive, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "favorite-vod" -> HomeBoxedSection(
                            row.label, row.key, index, savedFavoriteItems, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "new-episodes" -> HomeBoxedSection(
                            row.label, row.key, index, newEpisodeSeries, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            itemMetadata = { series ->
                                newEpisodeBySeriesId[series.id]?.let { item ->
                                    HomeNewEpisodeMetadata(homeNewEpisodeLabel(item.event))
                                }
                            },
                            itemBadge = { series ->
                                newEpisodeBySeriesId[series.id]?.let { item ->
                                    homeNewEpisodeArtworkBadge(item.episodeCount)
                                }
                            },
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "downloads" -> ActiveDownloadsSection(
                            activeDownloads, isTv, onOpenDownloads,
                            rowFocusRequester(row.key), rowFocusTarget(row.key),
                            onContentFocused = {
                                homeRestoreOwner.onContentFocused(null)
                                requestHomeTvRowReveal(row.key)
                            },
                            horizontalGutterDp = homeHorizontalGutterDp,
                        )
                        "because-watched" -> HomeBoxedSection(
                            row.label, row.key, index, becauseYouWatched, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "recommended" -> HomeBoxedSection(
                            row.label, row.key, index, suggested, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "recent-movies" -> HomeBoxedSection(
                            row.label, row.key, index, homeMovies, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "recent-series" -> HomeBoxedSection(
                            row.label, row.key, index, homeSeries, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "top-movies" -> HomeBoxedSection(
                            row.label, row.key, index, popularMovies, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "top-series" -> HomeBoxedSection(
                            row.label, row.key, index, popularSeries, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                        "popular-live" -> HomeBoxedSection(
                            row.label, row.key, index, suggestedLive, isTv, navigationMemory,
                            favorites, onOpen, onToggleFavorite, homeModelIsCurrent,
                            homeModelSettled, railFocusRevision, homeReturnRailBaseline,
                            homeRestoreOwner, rowFocusRequester(row.key), rowFocusTarget(row.key),
                            horizontalGutterDp = homeHorizontalGutterDp,
                            onRowFocused = { requestHomeTvRowReveal(row.key) },
                        )
                    }
                }
            }
        }
    }
    }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalHulkV6Colors.current.canvas)
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                if (bounds != homeRootBoundsInWindow) homeRootBoundsInWindow = bounds
            },
        contentAlignment = AbsoluteAlignment.TopLeft,
    ) {
        when {
            homeBookSplit -> {
                val right = homePanePlan.primary
                val left = homePanePlan.secondary ?: homePanePlan.primary
                Box(
                    Modifier
                        .absoluteOffset(left.leftDp.dp, left.topDp.dp)
                        .size(left.widthDp.dp, left.heightDp.dp),
                ) {
                    V6PaneContextSurface(
                        title = featured?.let { v6DisplayTitle(it.name) } ?: "الرئيسية",
                        isTv = isTv,
                    )
                }
                Box(
                    Modifier
                        .absoluteOffset(right.leftDp.dp, right.topDp.dp)
                        .size(right.widthDp.dp, right.heightDp.dp),
                ) {
                    homeFeed(false, Modifier.fillMaxSize())
                }
            }
            homeTabletopStack -> {
                val lower = homePanePlan.primary
                homePanePlan.secondary?.let { upper ->
                    Box(
                        Modifier
                            .absoluteOffset(upper.leftDp.dp, upper.topDp.dp)
                            .size(upper.widthDp.dp, upper.heightDp.dp),
                    ) {
                        V6PaneContextSurface(
                            title = featured?.let { v6DisplayTitle(it.name) } ?: "الرئيسية",
                            isTv = isTv,
                        )
                    }
                }
                Box(
                    Modifier
                        .absoluteOffset(lower.leftDp.dp, lower.topDp.dp)
                        .size(lower.widthDp.dp, lower.heightDp.dp),
                ) {
                    homeFeed(false, Modifier.fillMaxSize())
                }
            }
            homeSingleLargestPane -> {
                val pane = homePanePlan.primary
                Box(
                    Modifier
                        .absoluteOffset(pane.leftDp.dp, pane.topDp.dp)
                        .size(pane.widthDp.dp, pane.heightDp.dp),
                ) {
                    homeFeed(false, Modifier.fillMaxSize())
                }
            }
            else -> homeFeed(false, Modifier.fillMaxSize())
        }
    }
    fun applyHomeSectionCustomization(updated: HomeSectionCustomization) {
        val scope = homeSectionManagerScope ?: return
        val currentScope = context.homeSectionStateScope()
        if (!canApplyHomeSectionCustomization(
                hasActiveManagerSession = homeSectionManagerSessionActive.value,
                capturedScope = scope,
                currentScope = currentScope,
            )
        ) {
            return
        }
        homeSectionCustomization = updated
        context.saveHomeSectionCustomization(scope, updated)
    }
    if (showHomeSectionManager) {
        HomeSectionManagerDialog(
            rows = homeSectionRowModel,
            onToggle = { key ->
                val hidden = if (key in homeSectionCustomization.hidden) {
                    homeSectionCustomization.hidden - key
                } else {
                    homeSectionCustomization.hidden + key
                }
                applyHomeSectionCustomization(homeSectionCustomization.copy(hidden = hidden))
            },
            onCommitOrder = { order ->
                applyHomeSectionCustomization(homeSectionCustomization.copy(order = order))
            },
            onDismiss = {
                showHomeSectionManager = false
                homeSectionManagerScope = null
                restoreHomeSectionManagerFocus = true
            },
        )
    }
    LaunchedEffect(showHomeSectionManager) {
        if (!showHomeSectionManager && restoreHomeSectionManagerFocus) {
            withFrameNanos { }
            val restored = runCatching {
                homeSectionManagerRequester.requestFocus()
            }.getOrDefault(false)
            if (!restored) {
                runCatching { homeEntryFocusRequester?.requestFocus() }
            }
            restoreHomeSectionManagerFocus = false
        }
    }
}

/**
 * Publishes the exact non-blocking messages the active Home zone presents, so overlapping
 * automatic presentation can be suppressed for the same identity only. Runs as a post-apply side
 * effect (no composition-time state write) and clears ownership when Home leaves composition.
 */
@Composable
private fun HomeMessageOwnership(
    presentation: HomeMessagePresentationState,
    announcement: OperationsAnnouncement?,
    optionalUpdate: OperationsUpdateConfig?,
    persistentAnnouncement: OperationsAnnouncement?,
) {
    val ownedPersistentAnnouncementId = persistentAnnouncement
        ?.id
        ?.takeIf { it == announcement?.id }
    SideEffect {
        presentation.publish(
            announcementId = announcement?.id,
            optionalUpdateVersionCode = optionalUpdate?.latestVersionCode,
            persistentAnnouncementId = ownedPersistentAnnouncementId,
        )
    }
    DisposableEffect(presentation) {
        onDispose { presentation.clear() }
    }
}

private data class HomeMessageCardData(
    val itemKey: String,
    val icon: ImageVector,
    val accent: Color,
    val title: String,
    val body: String,
    val cta: String,
    val onClick: () -> Unit,
)

/**
 * One Home message zone directly under the hero. TV shows the eligible cards in one row, physical
 * right-to-left renewal / announcement / optional update; phone stacks that exact order. The zone
 * collapses to nothing when no message is eligible, so there is no empty reserved block and no
 * duplicate renewal banner. Cards reuse the accepted renewal-banner anatomy and focus treatment.
 */
@Composable
internal fun HomeMessagesZone(
    renewal: RenewalBannerContent?,
    announcement: OperationsAnnouncement?,
    optionalUpdate: OperationsUpdateConfig?,
    download: OperationsDownloadUiState,
    isTv: Boolean,
    rowIndex: Int,
    remembered: NavigationPosition,
    navigationMemory: NavigationMemoryStore,
    homeModelIsCurrent: Boolean,
    railFocusRevision: Long,
    homeReturnRailBaseline: Long,
    homeRestoreOwner: HomeFocusRestoreOwner = HomeFocusRestoreOwner(remembered),
    onRenewal: () -> Unit,
    onOpenAnnouncementDetail: (OperationsAnnouncement) -> Unit,
    onOpenUpdateDetail: () -> Unit,
) {
    val colors = LocalHulkColors.current
    val items = buildList {
        renewal?.let { content ->
            add(
                HomeMessageCardData(
                    itemKey = "renewal",
                    icon = Icons.Rounded.Language,
                    accent = colors.goldBright,
                    title = content.title,
                    body = content.subtitle,
                    cta = "تجديد الاشتراك",
                    onClick = onRenewal,
                ),
            )
        }
        announcement?.let { message ->
            add(
                HomeMessageCardData(
                    itemKey = "announcement:${message.id}",
                    icon = homeAnnouncementIcon(message.severity),
                    accent = homeAnnouncementAccent(message.severity, colors),
                    title = message.title,
                    body = message.message,
                    cta = "عرض الرسالة",
                    onClick = { onOpenAnnouncementDetail(message) },
                ),
            )
        }
        optionalUpdate?.let { update ->
            add(
                HomeMessageCardData(
                    itemKey = "update:${update.latestVersionCode}",
                    icon = Icons.Rounded.SystemUpdate,
                    accent = colors.goldBright,
                    title = "يتوفر تحديث جديد",
                    body = homeUpdateCardBody(update, download),
                    cta = "عرض التحديث",
                    onClick = onOpenUpdateDetail,
                ),
            )
        }
    }
    if (items.isEmpty()) return

    val targetRequester = remember { FocusRequester() }
    val currentRailFocusRevision by rememberUpdatedState(railFocusRevision)
    val targetItemKey = remembered.itemKey
    val targetIndex = items.indexOfFirst { it.itemKey == targetItemKey }
    // When the exact message leaves the zone (for example an acknowledged announcement), the
    // nearest remaining card takes the restore instead of leaving focus unowned.
    val restoreIndex = when {
        remembered.rowKey != "home-messages" -> -1
        targetIndex >= 0 -> targetIndex
        else -> 0
    }
    LaunchedEffect(remembered.rowKey, targetItemKey, items.size, homeModelIsCurrent) {
        if (!homeModelIsCurrent || restoreIndex < 0) return@LaunchedEffect
        fun restoreNoLongerOwned(): Boolean =
            !homeRestoreOwner.canRestoreRow(
                remembered = remembered,
                current = navigationMemory.position(MainDestination.HOME),
                railFocusBaseline = homeReturnRailBaseline,
                currentRailFocusRevision = currentRailFocusRevision,
            )
        if (restoreNoLongerOwned()) return@LaunchedEffect
        withFrameNanos { }
        if (restoreNoLongerOwned()) return@LaunchedEffect
        requestHomeRestoreFocus(
            requestFocus = { targetRequester.requestFocus() },
            onRestored = homeRestoreOwner::onRestored,
        )
    }
    val cardModifier: (Int) -> Modifier = { index ->
        Modifier.restoreFocus(index == restoreIndex, targetRequester)
    }
    val focusSave: (Int) -> () -> Unit = { index ->
        {
            navigationMemory.save(
                MainDestination.HOME,
                items[index].itemKey,
                index,
                "home-messages",
                rowIndex,
            )
            homeRestoreOwner.onContentFocused(
                navigationMemory.position(MainDestination.HOME),
            )
        }
    }
    if (isTv) {
        // Physical-left TV overscan inset. absolutePadding is direction-independent, so the RTL
        // row keeps its existing right edge while the cards gain the adaptive left safe inset.
        val tvLeftInset = LocalAdaptiveUi.current.tvPremiumPolicy.horizontalSafeInsetDp.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .absolutePadding(left = tvLeftInset)
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items.forEachIndexed { index, item ->
                HomeMessageCard(
                    data = item,
                    isTv = true,
                    onClick = item.onClick,
                    modifier = cardModifier(index).weight(1f).fillMaxHeight(),
                    onFocused = focusSave(index),
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            items.forEachIndexed { index, item ->
                HomeMessageCard(
                    data = item,
                    isTv = false,
                    onClick = item.onClick,
                    modifier = cardModifier(index).fillMaxWidth(),
                    onFocused = focusSave(index),
                )
            }
        }
    }
}

@Composable
private fun HomeMessageCard(
    data: HomeMessageCardData,
    isTv: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {},
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape((v6Metrics.unitDp * 1.25f).coerceIn(12f, 20f).dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (isTv) 88.dp else 76.dp)
            .clip(shape)
            .background(
                if (focused) v6.raised else v6.toast,
            )
            .v6FocusEdge(
                shape = shape,
                visible = focused,
                unitDp = v6Metrics.unitDp,
                isTelevision = LocalAdaptiveUi.current.isTelevision,
            )
            .border(
                width = if (focused) 0.dp else 1.dp,
                color = if (focused) Color.Transparent else v6.rule,
                shape = shape,
            )
            .onFocusChanged { focusState ->
                focused = focusState.isFocused
                if (focusState.isFocused) onFocused()
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = if (isTv) 18.dp else 15.dp,
                vertical = if (isTv) 14.dp else 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = v6BidiIsolate(data.title),
                    color = v6.label,
                    fontSize = if (isTv) 18.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                // The icon is the last child, so in RTL it renders physically LEFT of the wording.
                Icon(
                    imageVector = data.icon,
                    contentDescription = null,
                    tint = data.accent,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = v6BidiIsolate(data.body),
                color = v6.secondary,
                fontSize = if (isTv) 13.sp else 12.sp,
                lineHeight = if (isTv) 18.sp else 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = v6BidiIsolate(data.cta),
            color = v6.action,
            fontSize = if (isTv) 12.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(v6.tint)
                .padding(horizontal = 11.dp, vertical = 7.dp),
        )
    }
}

private fun homeAnnouncementIcon(severity: OperationsAnnouncementSeverity): ImageVector =
    when (severity) {
        OperationsAnnouncementSeverity.INFO -> Icons.Rounded.Info
        OperationsAnnouncementSeverity.WARNING,
        OperationsAnnouncementSeverity.IMPORTANT,
        -> Icons.Rounded.Warning
    }

private fun homeAnnouncementAccent(
    severity: OperationsAnnouncementSeverity,
    colors: sa.hulksa.player.ui.theme.HulkColors,
): Color = when (severity) {
    // Severity stays inside the shared gold family; the wording carries the severity.
    OperationsAnnouncementSeverity.INFO -> colors.goldBright
    OperationsAnnouncementSeverity.WARNING,
    OperationsAnnouncementSeverity.IMPORTANT,
    -> colors.gold
}

/** Real optional-update state for the Home card; the complete actions stay in the existing detail. */
private fun homeUpdateCardBody(
    update: OperationsUpdateConfig,
    download: OperationsDownloadUiState,
): String = when (download.status) {
    OperationsDownloadStatus.DOWNLOADING ->
        download.progressPercent?.let { "جارٍ التنزيل $it%" } ?: "جارٍ التنزيل…"

    OperationsDownloadStatus.INSTALLER_OPENED -> "اكمل التثبيت من مثبت Android"
    OperationsDownloadStatus.UNKNOWN_SOURCES_BLOCKED -> "اسمح بالتثبيت من هذا المصدر ثم اعد المحاولة"
    OperationsDownloadStatus.FAILED -> download.message ?: "تعذر تنزيل التحديث"
    OperationsDownloadStatus.IDLE -> "الإصدار ${update.latestVersionName}"
}

@Composable
private fun ActiveDownloadsSection(
    downloads: List<OfflineDownload>,
    isTv: Boolean,
    onOpenDownloads: () -> Unit,
    firstItemFocusRequester: FocusRequester? = null,
    rowFocusTarget: HomeRowFocusTarget? = null,
    onContentFocused: () -> Unit = {},
    horizontalGutterDp: Dp = 0.dp,
) {
    val colors = LocalHulkColors.current
    val density = LocalDensity.current
    val rowBringIntoViewSpec = remember(horizontalGutterDp, density) {
        HomeRowBringIntoViewSpec(with(density) { horizontalGutterDp.toPx() })
    }
    val rowState = rememberLazyListState()
    val rowSaveFocusRequester = remember { FocusRequester() }
    var firstCardFocused by remember { mutableStateOf(false) }
    SideEffect {
        val target = rowFocusTarget ?: return@SideEffect
        val firstRequester = firstItemFocusRequester ?: return@SideEffect
        target.attach {
            focusHomeRowFirstCard(
                firstCardVisible = {
                    !homeRowFirstCardNeedsReveal(rowState.layoutInfo.visibleItemsInfo.map { it.index })
                },
                revealFirstCard = { rowState.scrollToItem(0) },
                awaitFirstCard = {
                    snapshotFlow { rowState.layoutInfo.visibleItemsInfo.any { it.index == 0 } }
                        .first { it }
                },
                requestFocus = { firstRequester.requestFocus() },
                awaitFocused = { snapshotFlow { firstCardFocused }.first { it } },
            )
        }
    }
    DisposableEffect(rowFocusTarget) {
        onDispose { rowFocusTarget?.detach() }
    }
    Column(Modifier.fillMaxWidth().testTag("home-row-item-downloads")) {
        Box(
            Modifier
                .fillMaxWidth()
                .testTag("home-heading-downloads")
                .padding(horizontal = horizontalGutterDp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Caption physically RIGHT with its simple glyph physically LEFT in RTL.
                HomeSectionHeadingText("التنزيلات الجارية", isTv)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Rounded.Download, contentDescription = null, tint = colors.goldBright, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        CompositionLocalProvider(LocalBringIntoViewSpec provides rowBringIntoViewSpec) {
        LazyRow(
            state = rowState,
            modifier = Modifier
                .fillMaxWidth()
                .saveFocusedChildOnExit(rowSaveFocusRequester),
            contentPadding = PaddingValues(
                start = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                end = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                top = 5.dp,
                bottom = 5.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(downloads, key = { _, item -> item.downloadId }) { index, item ->
                var focused by remember(item.downloadId) { mutableStateOf(false) }
                val shape = RoundedCornerShape(if (isTv) 15.dp else 14.dp)
                val identity = downloadDisplayIdentity(item)
                Column(
                    modifier = Modifier
                        .width(if (isTv) 270.dp else 300.dp)
                        .then(
                            if (index == 0 && firstItemFocusRequester != null) {
                                Modifier.focusRequester(firstItemFocusRequester)
                            } else {
                                Modifier
                            },
                        )
                        .clip(shape)
                        .background(if (focused) colors.gold.copy(alpha = .12f) else Color(0xFF15160F))
                        .border(
                            if (focused) 2.dp else 1.dp,
                            if (focused) colors.goldBright else colors.line.copy(alpha = .45f),
                            shape,
                        )
                        .onFocusChanged {
                            focused = it.isFocused
                            if (it.isFocused) {
                                firstCardFocused = index == 0
                                onContentFocused()
                            }
                        }
                        .clickable(role = Role.Button, onClick = onOpenDownloads)
                        .padding(13.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Canonical name once + independent metadata at physical RIGHT.
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = identity.title,
                                color = colors.text,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (identity.metadata.isNotEmpty()) {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = identity.metadata,
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(9.dp))
                        Box(
                            Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(colors.line.copy(alpha = .30f)),
                        )
                        Spacer(Modifier.width(9.dp))
                        // Real state glyph at physical LEFT with its truthful caption.
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                downloadHomeStateGlyph(item.status),
                                contentDescription = null,
                                tint = colors.goldBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = downloadTvRowStatusLabel(item.status),
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                maxLines = 1,
                            )
                        }
                    }
                    // A known real total shows the real track; unknown progress stays
                    // indeterminate with no invented percentage or empty fake track.
                    val knownProgress = downloadKnownProgress(item)
                    if (knownProgress != null) {
                        Spacer(Modifier.height(9.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color.White.copy(alpha = .12f)),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(knownProgress)
                                    .fillMaxHeight()
                                    .background(colors.goldBright),
                            )
                        }
                    }
                    val telemetry = downloadStatusLine(item)
                    if (
                        telemetry.isNotBlank() &&
                        (item.status == OfflineStatus.DOWNLOADING || item.status == OfflineStatus.PAUSED)
                    ) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "\u200E$telemetry",
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.line.copy(alpha = .30f)),
                    )
                    Spacer(Modifier.height(8.dp))
                    // Caption physically RIGHT, opening chevron physically LEFT; this is the
                    // affordance of the single whole-card action, not a nested control.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "فتح التنزيلات",
                            color = colors.goldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = null,
                            tint = colors.goldBright,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        }
    }
}

private fun downloadKnownProgress(item: OfflineDownload): Float? =
    if (item.totalBytes > 0L &&
        (item.status == OfflineStatus.DOWNLOADING || item.status == OfflineStatus.PAUSED)
    ) {
        item.progress.coerceIn(0f, 1f)
    } else {
        null
    }

/**
 * Truthful textual telemetry: the same known-total policy as the progress track. An unknown
 * total never produces an invented percentage; the real transfer rate stays when it is known.
 */
internal fun downloadStatusLine(item: OfflineDownload): String = when (item.status) {
    OfflineStatus.DOWNLOADING -> listOfNotNull(
        if (item.totalBytes > 0L) "${(item.progress * 100).toInt()}%" else null,
        if (item.bytesPerSecond > 0L) formatTransferRate(item.bytesPerSecond) else null,
    ).joinToString("  •  ")

    OfflineStatus.PAUSED -> if (item.totalBytes > 0L) "${(item.progress * 100).toInt()}%" else ""
    OfflineStatus.CHECKING -> ""
    OfflineStatus.WAITING_NETWORK -> ""
    OfflineStatus.WAITING_SCHEDULE -> ""
    OfflineStatus.WAITING_STORAGE -> ""
    else -> ""
}

private fun downloadHomeStateGlyph(status: OfflineStatus): ImageVector = when (status) {
    OfflineStatus.QUEUED,
    OfflineStatus.CHECKING,
    -> Icons.Rounded.Download

    OfflineStatus.DOWNLOADING -> Icons.Rounded.Downloading
    OfflineStatus.PAUSED -> Icons.Rounded.Pause
    OfflineStatus.WAITING_NETWORK -> Icons.Rounded.WifiOff
    OfflineStatus.WAITING_SCHEDULE -> Icons.Rounded.Schedule
    OfflineStatus.WAITING_STORAGE -> Icons.Rounded.Storage
    OfflineStatus.COMPLETED -> Icons.Rounded.Check
    OfflineStatus.FAILED -> Icons.Outlined.ErrorOutline
}

@Composable
internal fun HomeSectionPadding(isTv: Boolean, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth()) { content() }
}

/**
 * Home section-heading text inset derived from the accepted reference header. Only the heading
 * text moves; the shared section/row/card parent, gutters and LazyRow padding remain unchanged.
 */
internal fun homeSectionHeadingRightInsetDp(isTv: Boolean): Dp {
    val headerInset = if (isTv) {
        HOME_HEADER_TV_HORIZONTAL_PADDING_DP.dp
    } else {
        HERO_PHONE_HEADER_HORIZONTAL_PADDING_DP.dp
    }
    val sectionInset = if (isTv) TV_PAGE_GUTTER else 0.dp
    return headerInset - sectionInset
}

@Composable
private fun HomeRailHeader(
    title: String,
    isTv: Boolean,
    showClock: Boolean = false,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val unit = metrics.unitDp
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((unit * 0.35f).dp),
    ) {
        if (showClock) {
            Icon(
                painter = painterResource(R.drawable.v6_ic_clock),
                contentDescription = null,
                tint = v6.action,
                modifier = Modifier.size((unit * 1.35f).coerceIn(18f, 28f).dp),
            )
        }
        Text(
            text = v6BidiIsolate(title),
            color = v6.text,
            fontSize = if (isTv) 20.sp else 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun HomeSectionHeadingText(
    text: String,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    Text(
        text = v6BidiIsolate(text),
        color = v6.text,
        fontSize = if (isTv) 20.sp else 17.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier.absolutePadding(right = homeSectionHeadingRightInsetDp(isTv)),
    )
}

/** First list index that holds a Home content row: only the Hero/placeholder occupies index 0. */
internal fun homeRowCursorStart(isTv: Boolean): Int = 1

/**
 * Actual LazyColumn indices for the Home order:
 * Hero, eligible service messages, eligible error notice, compact-phone management icon, then the
 * visible customized content rows. The optional rows are counted from the same flags that render
 * them, so a message/error appearing can never leave stale content indices behind.
 */
internal fun homeSectionRowIndices(
    isTv: Boolean,
    hasMessages: Boolean,
    hasNotice: Boolean,
    hasContentManageAction: Boolean,
    contentKeys: List<String>,
): Map<String, Int> {
    var cursor = homeRowCursorStart(isTv)
    val indices = linkedMapOf<String, Int>()
    if (hasMessages) indices["home-messages"] = cursor++
    if (hasNotice) indices["error-notice"] = cursor++
    if (hasContentManageAction) indices["home-section-manage"] = cursor++
    contentKeys.forEach { key -> indices[key] = cursor++ }
    return indices
}

/** Original Home hero title/subtitle block, shared by every header variant. */
@Composable
private fun CinemaHeroTitle(modifier: Modifier = Modifier) {
    val v6 = LocalHulkV6Colors.current
    Column(modifier) {
        Text("الرئيسية", color = v6.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("توصيات ومحتوى جديد", color = v6.secondary, fontSize = 11.sp)
    }
}

/** Measured geometry and safe insets for the Hero pagination indicator. */
internal data class HeroPaginationMetrics(
    val dotSizeDp: Float,
    val pillWidthDp: Float,
    val pillHeightDp: Float,
    val gapDp: Float,
    val startInsetDp: Float,
    val endInsetDp: Float,
    val bottomInsetDp: Float,
    val backingHorizontalPaddingDp: Float,
    val backingVerticalPaddingDp: Float,
    val animationDurationMs: Int,
)

/**
 * Derives the indicator geometry once from the measured hero corner radius and design unit.
 * Non-phone layouts stay physically bottom-left and clear the rounded corner on both axes by the
 * full corner radius plus a visible gap. The phone-portrait layout keeps its accepted bottom-center
 * placement, clears the rounded corners horizontally, and stays inside the 24 dp action footer
 * band without overlapping the action row.
 */
internal fun heroPaginationMetrics(
    cornerRadiusDp: Float,
    isPhonePortrait: Boolean,
    unitDp: Float,
): HeroPaginationMetrics {
    val dotSize = (unitDp * 0.46f).coerceIn(5f, 8f)
    val pillHeight = (unitDp * 0.58f).coerceIn(6f, 9f)
    val pillWidth = (unitDp * 2.1f).coerceIn(18f, 32f)
    val gap = (unitDp * 0.34f).coerceIn(5f, 9f)
    val backingHorizontal = (unitDp * 0.28f).coerceIn(3f, 6f)
    val backingVertical = 2f
    val cornerClearance = cornerRadiusDp.coerceAtLeast(0f) +
        maxOf(4f, unitDp * 0.35f)
    val bottomInset = if (isPhonePortrait) {
        val totalHeight = pillHeight + backingVertical * 2f
        (24f - 2f - totalHeight).coerceIn(6f, 12f)
    } else {
        cornerClearance
    }
    return HeroPaginationMetrics(
        dotSizeDp = dotSize,
        pillWidthDp = pillWidth,
        pillHeightDp = pillHeight,
        gapDp = gap,
        startInsetDp = cornerClearance,
        endInsetDp = cornerClearance,
        bottomInsetDp = bottomInset,
        backingHorizontalPaddingDp = backingHorizontal,
        backingVerticalPaddingDp = backingVertical,
        animationDurationMs = 220,
    )
}

/**
 * Horizon Gold hero pagination: calm translucent inactive circles and one short animated gold
 * pill. The whole group is inset beyond the hero corner-clipping region, uses a fixed-height row
 * and complementary width/height/colour/alpha tweens so the group never jitters or changes its
 * total width during a single-slide transition. No continuous animation is present.
 */
@Composable
internal fun HomeHeroPaginationIndicator(
    heroCount: Int,
    heroIndex: Int,
    cornerRadiusDp: Float,
    isPhonePortrait: Boolean,
    unitDp: Float,
    modifier: Modifier = Modifier,
) {
    val count = heroCount.coerceIn(1, 10)
    if (count <= 1) return
    val v6 = LocalHulkV6Colors.current
    val metrics = remember(cornerRadiusDp, isPhonePortrait, unitDp) {
        heroPaginationMetrics(cornerRadiusDp, isPhonePortrait, unitDp)
    }
    val activeIndex = heroIndex.coerceIn(0, count - 1)
    val spec = tween<Dp>(
        durationMillis = metrics.animationDurationMs,
        easing = FastOutSlowInEasing,
    )
    val colorSpec = tween<Color>(
        durationMillis = metrics.animationDurationMs,
        easing = FastOutSlowInEasing,
    )
    val alphaSpec = tween<Float>(
        durationMillis = metrics.animationDurationMs,
        easing = FastOutSlowInEasing,
    )
    Box(
        modifier = modifier.padding(
            start = metrics.startInsetDp.dp,
            end = metrics.endInsetDp.dp,
            bottom = metrics.bottomInsetDp.dp,
        ),
        contentAlignment = if (isPhonePortrait) Alignment.BottomCenter else AbsoluteAlignment.BottomLeft,
    ) {
        Box(
            modifier = Modifier
                .testTag("home-hero-pagination")
                .clip(RoundedCornerShape(50))
                .background(Color(0x520B0B0B))
                .padding(
                    horizontal = metrics.backingHorizontalPaddingDp.dp,
                    vertical = metrics.backingVerticalPaddingDp.dp,
                ),
        ) {
            Row(
                modifier = Modifier.height(metrics.pillHeightDp.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(metrics.gapDp.dp),
            ) {
                repeat(count) { index ->
                    val active = index == activeIndex
                    val width by animateDpAsState(
                        targetValue = (if (active) metrics.pillWidthDp else metrics.dotSizeDp).dp,
                        animationSpec = spec,
                        label = "heroPaginationWidth$index",
                    )
                    val height by animateDpAsState(
                        targetValue = (if (active) metrics.pillHeightDp else metrics.dotSizeDp).dp,
                        animationSpec = spec,
                        label = "heroPaginationHeight$index",
                    )
                    val color by animateColorAsState(
                        targetValue = if (active) v6.action else v6.secondary,
                        animationSpec = colorSpec,
                        label = "heroPaginationColor$index",
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (active) 1f else 0.55f,
                        animationSpec = alphaSpec,
                        label = "heroPaginationAlpha$index",
                    )
                    Box(
                        Modifier
                            .testTag("home-hero-pagination-item-$index")
                            .width(width)
                            .height(height)
                            .clip(CircleShape)
                            .background(color.copy(alpha = alpha)),
                    )
                }
            }
        }
    }
}

@Composable
private fun CinemaHero(
    item: ContentItem,
    isTv: Boolean,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit,
    topActions: @Composable () -> Unit,
    notificationBellModifier: Modifier = Modifier,
    watchModifier: Modifier = Modifier,
    heightOverride: Dp? = null,
    onHeaderFocused: () -> Unit = {},
    onFocused: () -> Unit = {},
    heroCount: Int = 1,
    heroIndex: Int = 0,
) {
    val v6 = LocalHulkV6Colors.current
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val family = astraFamily(
        usableWidthDp = v6Metrics.usableWidthDp,
        usableHeightDp = v6Metrics.usableHeightDp,
        isTelevision = isTv,
        hasFeatureData = v6Metrics.hasFeatureData,
    )
    val displayTitle = v6DisplayTitle(item.name)
    val heroIdentity = "${item.type}:${item.id}"
    val metadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    var heroMetadata by remember(item.type, item.id, metadataOwner) {
        mutableStateOf(metadataStore.cached(metadataOwner, item))
    }
    LaunchedEffect(item.type, item.id, metadataOwner) {
        val owner = metadataOwner ?: return@LaunchedEffect
        val startedNs = System.nanoTime()
        hulkPerfLog { "homeHeroMetadataStart identity=$heroIdentity cached=${heroMetadata.quality != null}" }
        val loaded = metadataStore.metadata(owner, item, requirePresentation = true)
        hulkPerfLog {
            "homeHeroMetadata identity=$heroIdentity " +
                "ms=${(System.nanoTime() - startedNs) / 1_000_000} " +
                "artwork=${loaded.artworkUrl != null}"
        }
        metadataStore.publishIfCurrent(owner) { heroMetadata = loaded }
    }
    val artworkCandidates = remember(heroMetadata.artworkUrl, item.backdropUrl, item.posterUrl) {
        homeHeroArtworkCandidates(
            metadataArtwork = heroMetadata.artworkUrl,
            itemBackdrop = item.backdropUrl,
            itemPoster = item.posterUrl,
        )
    }
    val heroPlacementLogged = remember(heroIdentity) { booleanArrayOf(false) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val heroOuterWidthDp = maxWidth
        val foldBook = v6Metrics.posture == sa.hulksa.player.ui.adaptive.V6WindowPosture.HALF_OPENED_VERTICAL
        val heroSpec = astraHeroSpec(
            family = family,
            availableWidthDp = heroOuterWidthDp.value,
            availableHeightDp = v6Metrics.usableHeightDp,
            unitDp = v6Metrics.unitDp,
            fontScale = density.fontScale,
            displayTitle = displayTitle,
            foldBook = foldBook,
        )
        val heroCopyMetrics = homeHeroCopyMetrics(
            isTv = family == AstraDeviceFamily.TV,
            fontScale = density.fontScale,
            titleFontSizeSp = 28f,
            titleLineHeightSp = 34f,
            titleMaxLines = HOME_HERO_TITLE_MAX_LINES,
            titleDisplayFace = false,
            titleCenter = heroSpec.centerCopy,
            genreSlotLines = 2,
        )
        val actionHeight = maxOf(48.dp, with(density) { 13.sp.toDp() + 18.dp })
        val baseHeight = heightOverride ?: heroSpec.heightDp.dp
        val heroHeight = maxOf(
            baseHeight,
            effectiveHeroHeightDp(
                policyHeightDp = baseHeight,
                headerMinHeightDp = 0.dp,
                actionsHeightDp = actionHeight,
                metrics = heroCopyMetrics,
            ),
        )
        val heroCornerRadiusDp = (v6Metrics.unitDp * heroSpec.radiusU).coerceIn(14f, 34f)
        val heroShape = RoundedCornerShape(heroCornerRadiusDp.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .testTag("home-hero")
                .clip(heroShape)
                .background(v6.underlay)
                .border(1.dp, v6.rule, heroShape)
                .onPlaced {
                    if (!heroPlacementLogged[0]) {
                        heroPlacementLogged[0] = true
                        hulkPerfLog { "homeHeroPlaced identity=$heroIdentity" }
                    }
                },
        ) {
            HeroArtwork(
                candidates = artworkCandidates,
                identity = heroIdentity,
                contentDescription = displayTitle,
                phonePortrait = false,
                phoneWindowHeightDp = heroHeight,
                phoneWindowTopOffsetDp = 0.dp,
            )
            val horizontalScrim = family == AstraDeviceFamily.TV ||
                family == AstraDeviceFamily.TABLET ||
                family == AstraDeviceFamily.PHONE_FLAT
            if (horizontalScrim) {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(
                            0.00f to Color.Transparent,
                            0.28f to Color(0xFF090909).copy(alpha = .05f),
                            0.42f to Color(0xFF090909).copy(alpha = .18f),
                            0.52f to Color(0xFF0B0B0B).copy(alpha = .40f),
                            0.62f to Color(0xFF0B0B0B).copy(alpha = .66f),
                            0.74f to Color(0xFF0B0B0B).copy(alpha = .86f),
                            0.88f to Color(0xFF0B0B0B).copy(alpha = .95f),
                            1.00f to Color(0xFF0B0B0B).copy(alpha = .98f),
                        ),
                    ),
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color(0xFF090909).copy(alpha = .12f),
                            .48f to Color.Transparent,
                            1f to Color(0xFF090909).copy(alpha = .58f),
                        ),
                    ),
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color(0xFF090909).copy(alpha = .12f),
                            .34f to Color.Transparent,
                            .64f to Color(0xFF090909).copy(alpha = .66f),
                            .84f to Color(0xFF090909).copy(alpha = .93f),
                            1f to Color(0xFF090909).copy(alpha = .98f),
                        ),
                    ),
                )
            }
            val copyFraction = when (family) {
                AstraDeviceFamily.PHONE, AstraDeviceFamily.PHONE_FLAT -> 1f
                AstraDeviceFamily.TV, AstraDeviceFamily.TABLET, AstraDeviceFamily.FOLD -> .54f
            }
            HeroCopy(
                title = displayTitle,
                item = item,
                heroIdentity = heroIdentity,
                isTv = family == AstraDeviceFamily.TV,
                heroMetadata = heroMetadata,
                metrics = heroCopyMetrics,
                copyContentWidthPx = with(density) {
                    (heroOuterWidthDp * copyFraction -
                        homeHeroCopyWidthBudgetDp(isTv) * 2f)
                        .coerceAtLeast(0.dp)
                        .roundToPx()
                },
                isFavorite = isFavorite,
                onOpen = onOpen,
                onToggleFavorite = onToggleFavorite,
                watchModifier = watchModifier,
                onFocused = onFocused,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = homeHeroCopyHorizontalPaddingDp(isTv))
                    .testTag("home-hero-copy"),
            )
            HomeHeroPaginationIndicator(
                heroCount = heroCount,
                heroIndex = heroIndex,
                cornerRadiusDp = heroCornerRadiusDp,
                isPhonePortrait = family == AstraDeviceFamily.PHONE,
                unitDp = v6Metrics.unitDp,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private const val HERO_WIDE_COPY_WIDTH_FRACTION = .46f
internal const val HOME_HEADER_TV_HORIZONTAL_PADDING_DP = 26
private const val HERO_PHONE_HEADER_OFFSET_DP = 64
internal const val HERO_PHONE_HEADER_HORIZONTAL_PADDING_DP = 18

/**
 * R19: accepted title/copy measurement budget. It intentionally stays wider than the visible-right
 * anchor below, so correcting the alignment never changes the title's wrapping capacity.
 */
private const val HOME_HERO_TV_COPY_WIDTH_BUDGET_DP = 27

/**
 * R19 physical-right content axis for the Home hero copy groups. On TV it is exactly the accepted
 * Home header text edge (`HOME_HEADER_TV_HORIZONTAL_PADDING_DP`), which section-heading text already
 * shares through [homeSectionHeadingRightInsetDp]; phone keeps its existing compact anchor.
 */
internal fun homeHeroCopyHorizontalPaddingDp(isTv: Boolean): Dp =
    if (isTv) {
        HOME_HEADER_TV_HORIZONTAL_PADDING_DP.dp
    } else {
        HERO_PHONE_HEADER_HORIZONTAL_PADDING_DP.dp
    }

/**
 * Accepted title/copy measurement budget, deliberately separate from
 * [homeHeroCopyHorizontalPaddingDp]: the title keeps its wider TV wrapping budget while the visible
 * right edge moves onto the shared header axis.
 */
internal fun homeHeroCopyWidthBudgetDp(isTv: Boolean): Dp =
    if (isTv) {
        HOME_HERO_TV_COPY_WIDTH_BUDGET_DP.dp
    } else {
        HERO_PHONE_HEADER_HORIZONTAL_PADDING_DP.dp
    }

/**
 * Header height floor derived from the real header typography, the actual status-bar inset and
 * the top-action minimum. It is a deterministic viewport/font-scale value, never item-dependent.
 */
internal fun heroHeaderMinimumHeightDp(
    statusBarInsetDp: Dp,
    verticalPaddingDp: Dp,
    titleHeightDp: Dp,
    subtitleHeightDp: Dp,
    topActionsMinHeightDp: Dp,
): Dp = statusBarInsetDp + verticalPaddingDp * 2f +
    maxOf(titleHeightDp + subtitleHeightDp, topActionsMinHeightDp)

/**
 * Gap profile used by one copy-placement attempt. The title and genre have separate values so
 * the genre line always owns its own measured slot instead of flowing with technical facts.
 */
internal data class HeroCopySpacing(
    val topGapPx: Int,
    val titleGenreGapPx: Int,
    val genreFactsGapPx: Int,
    val factsActionsGapPx: Int,
    val bottomPaddingPx: Int,
)

internal enum class HeroCopyFallback {
    NONE,
    COMPACT,
    MINIMAL,
}

/**
 * Final, executable copy placement. The measured editorial label/genre slot, title and facts block
 * is bottom-anchored from the reserved band when it fits; when the measured facts exceed that band,
 * a compact and finally a minimal gap profile are used. Visual order is fixed in every placement
 * (normal, compact, minimal and the overflow fallback): label, title, facts, then actions. Home
 * renders no narrative synopsis and reserves no plot band; the returned rectangles are the ones
 * production places.
 */
internal data class HeroCopyPlacement(
    val titleTopPx: Int,
    val genreTopPx: Int,
    val factsTopPx: Int,
    val actionsTopPx: Int,
    val titleSlotPx: Int,
    val genreSlotPx: Int,
    val factsHeightPx: Int,
    val actionsHeightPx: Int,
    val spacing: HeroCopySpacing,
    val fallback: HeroCopyFallback,
    val fitsContent: Boolean,
) {
    val titleBottomPx: Int get() = titleTopPx + titleSlotPx
    val genreBottomPx: Int get() = genreTopPx + genreSlotPx
    val factsBottomPx: Int get() = factsTopPx + factsHeightPx
    val actionsBottomPx: Int get() = actionsTopPx + actionsHeightPx
}

internal fun resolveHeroCopyPlacement(
    availableHeightPx: Int,
    titleSlotPx: Int,
    genreSlotPx: Int,
    measuredFactsHeightPx: Int,
    actionsHeightPx: Int,
    normalSpacing: HeroCopySpacing,
    compactSpacing: HeroCopySpacing,
    minimalSpacing: HeroCopySpacing,
): HeroCopyPlacement {
    val height = availableHeightPx.coerceAtLeast(0)
    val factsHeight = measuredFactsHeightPx.coerceAtLeast(0)
    val actionsHeight = actionsHeightPx.coerceAtLeast(0)

    fun fixedBand(spacing: HeroCopySpacing, factsBandHeight: Int): Int =
        genreSlotPx + spacing.titleGenreGapPx + titleSlotPx + spacing.genreFactsGapPx +
            factsBandHeight + spacing.factsActionsGapPx + spacing.bottomPaddingPx + actionsHeight

    fun normalPlacement(): HeroCopyPlacement? {
        val band = fixedBand(normalSpacing, factsHeight)
        val genreTop = height - band
        if (genreTop < normalSpacing.topGapPx) return null
        val titleTop = genreTop + genreSlotPx + normalSpacing.titleGenreGapPx
        val factsTop = titleTop + titleSlotPx + normalSpacing.genreFactsGapPx
        val actionsTop = height - normalSpacing.bottomPaddingPx - actionsHeight
        if (actionsTop < 0) return null
        val factsBottom = factsTop + factsHeight
        if (factsBottom + normalSpacing.factsActionsGapPx > actionsTop) return null
        return HeroCopyPlacement(
            titleTopPx = titleTop,
            genreTopPx = genreTop,
            factsTopPx = factsTop,
            actionsTopPx = actionsTop,
            titleSlotPx = titleSlotPx,
            genreSlotPx = genreSlotPx,
            factsHeightPx = factsHeight,
            actionsHeightPx = actionsHeight,
            spacing = normalSpacing,
            fallback = HeroCopyFallback.NONE,
            fitsContent = true,
        )
    }

    fun fallbackPlacement(
        spacing: HeroCopySpacing,
        fallback: HeroCopyFallback,
    ): HeroCopyPlacement? {
        val band = fixedBand(spacing, factsHeight)
        val genreTop = height - band
        if (genreTop < spacing.topGapPx) return null
        val titleTop = genreTop + genreSlotPx + spacing.titleGenreGapPx
        val factsTop = titleTop + titleSlotPx + spacing.genreFactsGapPx
        val actionsTop = height - spacing.bottomPaddingPx - actionsHeight
        val factsBottom = factsTop + factsHeight
        if (factsBottom + spacing.factsActionsGapPx > actionsTop) return null
        return HeroCopyPlacement(
            titleTopPx = titleTop,
            genreTopPx = genreTop,
            factsTopPx = factsTop,
            actionsTopPx = actionsTop,
            titleSlotPx = titleSlotPx,
            genreSlotPx = genreSlotPx,
            factsHeightPx = factsHeight,
            actionsHeightPx = actionsHeight,
            spacing = spacing,
            fallback = fallback,
            fitsContent = true,
        )
    }

    return normalPlacement()
        ?: fallbackPlacement(compactSpacing, HeroCopyFallback.COMPACT)
        ?: fallbackPlacement(minimalSpacing, HeroCopyFallback.MINIMAL)
        ?: HeroCopyPlacement(
            genreTopPx = 0,
            titleTopPx = genreSlotPx + minimalSpacing.titleGenreGapPx,
            factsTopPx = genreSlotPx + minimalSpacing.titleGenreGapPx +
                titleSlotPx + minimalSpacing.genreFactsGapPx,
            actionsTopPx = (height - minimalSpacing.bottomPaddingPx - actionsHeight)
                .coerceAtLeast(0),
            titleSlotPx = titleSlotPx,
            genreSlotPx = genreSlotPx,
            factsHeightPx = factsHeight,
            actionsHeightPx = actionsHeight,
            spacing = minimalSpacing,
            fallback = HeroCopyFallback.MINIMAL,
            fitsContent = false,
        )
}

/** Non-phone hero artwork always uses the same full-bleed background window. */
internal fun heroArtworkLayoutMode(phonePortrait: Boolean): HeroArtworkLayoutMode =
    if (phonePortrait) HeroArtworkLayoutMode.PHONE_WINDOW else HeroArtworkLayoutMode.WIDE_BACKGROUND

internal enum class HeroArtworkLayoutMode {
    PHONE_WINDOW,
    WIDE_BACKGROUND,
}

/**
 * Home hero copy region. The full header/copy split is owned by the caller's Column, so this
 * layout only receives the space that is genuinely left below the measured header.
 *
 * Visual order in every layout fallback: measured editorial selection label, display title, facts,
 * then actions. Label: the gold/neutral measured selection line with its LTR-isolated brand run.
 * Title: 28sp semibold in a fixed two-line slot, bottom-aligned inside the slot. Facts: a
 * separate technical-facts block, normally one row on TV and at most two measured whole-group
 * rows. No narrative synopsis or plot band is rendered or reserved on Home; a compact and finally
 * a minimal gap profile consume the measured facts height. Actions: measured and anchored from
 * the bottom. Every slot and the hero height floor come from the same [HomeHeroCopyMetrics], never
 * from an individual item.
 */
/** V6 hero selection label: dash + gold "مختارات NEO 4K" + neutral content type. */
internal fun v6HeroSelectionTypeLabel(type: ContentType): String = when (type) {
    ContentType.MOVIE -> "فيلم"
    ContentType.SERIES -> "مسلسل"
    ContentType.LIVE -> "بث مباشر"
}

@Composable
private fun HomeHeroSelectionLabel(
    type: ContentType,
    metrics: HomeHeroCopyMetrics,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val typeLabel = v6HeroSelectionTypeLabel(type)
    val selectedText = "مختارات \u2066NEO 4K\u2069"
    val fullText = "$selectedText · $typeLabel"
    // Original pre-V6 genre-line typography role (12sp/18sp regular, inherited IBM Plex).
    val annotated = androidx.compose.ui.text.buildAnnotatedString {
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                color = v6.action,
                fontWeight = FontWeight.Normal,
            ),
        )
        append(selectedText)
        pop()
        append(" · ")
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                color = v6.secondary,
                fontWeight = FontWeight.Normal,
            ),
        )
        append(typeLabel)
        pop()
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (metrics.titleCenter) Arrangement.Center else Arrangement.Start,
    ) {
        Box(
            Modifier
                .width((unit * 1.6f).coerceIn(18f, 32f).dp)
                .height(2.dp)
                .background(v6.action, RoundedCornerShape(50)),
        )
        Spacer(Modifier.width((unit * 0.66f).coerceIn(7f, 14f).dp))
        Text(
            text = annotated,
            color = v6.secondary,
            fontSize = metrics.genreFontSize,
            lineHeight = metrics.genreLineHeight,
            fontWeight = FontWeight.Normal,
            textAlign = if (metrics.titleCenter) TextAlign.Center else TextAlign.Right,
            maxLines = 2,
            softWrap = true,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/** Hero copy layout: measured V6 selection label, display title, facts and actions. */
@Composable
private fun HeroCopy(
    title: String,
    item: ContentItem,
    heroIdentity: String,
    isTv: Boolean,
    heroMetadata: HomeHeroTechnicalMetadata,
    metrics: HomeHeroCopyMetrics,
    copyContentWidthPx: Int,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    watchModifier: Modifier,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heroActionsPlacedLogged = remember(heroIdentity) { booleanArrayOf(false) }
    val density = LocalDensity.current
    val displayTitle = v6DisplayTitle(title)
    val titleSlotPx = with(density) { metrics.titleSlotDp.roundToPx() }
    val titleGenreGapPx = with(density) { metrics.titleGenreGapDp.roundToPx() }
    val genreFactsGapPx = with(density) { metrics.genreFactsGapDp.roundToPx() }
    val factsActionsGapPx = with(density) { metrics.factsActionsGapDp.roundToPx() }
    val bottomPaddingPx = with(density) { metrics.bottomPaddingDp.roundToPx() }
    val topGapPx = with(density) { metrics.topGapDp.roundToPx() }
    val normalSpacing = HeroCopySpacing(
        topGapPx = topGapPx,
        titleGenreGapPx = titleGenreGapPx,
        genreFactsGapPx = genreFactsGapPx,
        factsActionsGapPx = factsActionsGapPx,
        bottomPaddingPx = bottomPaddingPx,
    )
    val compactSpacing = HeroCopySpacing(
        topGapPx = with(density) { 4.dp.roundToPx() },
        titleGenreGapPx = with(density) { 4.dp.roundToPx() },
        genreFactsGapPx = with(density) { 4.dp.roundToPx() },
        factsActionsGapPx = with(density) { 4.dp.roundToPx() },
        bottomPaddingPx = with(density) { 8.dp.roundToPx() },
    )
    val minimalSpacing = HeroCopySpacing(
        topGapPx = 0,
        titleGenreGapPx = with(density) { 2.dp.roundToPx() },
        genreFactsGapPx = with(density) { 2.dp.roundToPx() },
        factsActionsGapPx = with(density) { 4.dp.roundToPx() },
        bottomPaddingPx = 0,
    )
    val baseTitleStyle = homeHeroTitleTextStyle(LocalTextStyle.current, metrics, displayTitle)
    val titleStyle = baseTitleStyle.copy(
        textAlign = if (metrics.titleCenter) TextAlign.Center else TextAlign.Right,
    )
    val center = metrics.titleCenter

    SubcomposeLayout(modifier = modifier) { constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val copyWidth = copyContentWidthPx.coerceIn(0, width)

        val actionsPlaceable = subcompose("hero-actions") {
            HomeHeroActions(
                primaryCaption = if (item.type == ContentType.SERIES) "عرض الحلقات" else "شاهد الان",
                isFavorite = isFavorite,
                isTv = isTv,
                onOpen = onOpen,
                onToggleFavorite = onToggleFavorite,
                watchModifier = watchModifier,
                onFocused = onFocused,
                centerHorizontal = center,
                onPlaced = {
                    if (!heroActionsPlacedLogged[0]) {
                        heroActionsPlacedLogged[0] = true
                        hulkPerfLog { "homeHeroActionsPlaced identity=$heroIdentity" }
                    }
                },
            )
        }.first().measure(Constraints(maxWidth = copyWidth))

        val factsPlaceable = subcompose("hero-facts") {
            HomeHeroFacts(
                item = item,
                isTv = isTv,
                metadata = heroMetadata,
                metrics = metrics,
                heroIdentity = heroIdentity,
                preferredWidthPx = copyWidth,
                maxWidthPx = copyWidth,
                centerHorizontal = center,
            )
        }.firstOrNull()?.measure(Constraints(maxWidth = copyWidth))
        val factsHeight = factsPlaceable?.height ?: 0

        val labelPlaceable = subcompose("hero-selection-label") {
            HomeHeroSelectionLabel(
                type = item.type,
                metrics = metrics,
                modifier = Modifier.fillMaxWidth(),
            )
        }.first().measure(Constraints(maxWidth = copyWidth))
        val effectiveLabelSlotPx = labelPlaceable.height

        val placement = resolveHeroCopyPlacement(
            availableHeightPx = height,
            titleSlotPx = titleSlotPx,
            genreSlotPx = effectiveLabelSlotPx,
            measuredFactsHeightPx = factsHeight,
            actionsHeightPx = actionsPlaceable.height,
            normalSpacing = normalSpacing,
            compactSpacing = compactSpacing,
            minimalSpacing = minimalSpacing,
        )

        val titlePlaceable = subcompose("hero-title") {
            Text(
                text = v6BidiIsolate(displayTitle),
                color = LocalHulkV6Colors.current.text,
                style = titleStyle,
                maxLines = metrics.titleMaxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }.first().measure(Constraints(maxWidth = copyWidth))

        fun xFor(childWidth: Int): Int =
            if (center) ((width - childWidth) / 2).coerceAtLeast(0) else width - childWidth

        layout(width, height) {
            labelPlaceable.place(
                x = if (center) 0 else xFor(labelPlaceable.width),
                y = placement.genreTopPx,
            )
            titlePlaceable.place(
                x = if (center) 0 else xFor(titlePlaceable.width),
                y = maxOf(placement.titleTopPx, placement.titleTopPx + titleSlotPx - titlePlaceable.height),
            )
            factsPlaceable?.place(
                x = if (center) ((width - factsPlaceable.width) / 2).coerceAtLeast(0) else width - factsPlaceable.width,
                y = placement.factsTopPx,
            )
            actionsPlaceable.place(
                x = if (center) ((width - actionsPlaceable.width) / 2).coerceAtLeast(0) else width - actionsPlaceable.width,
                y = placement.actionsTopPx,
            )
        }
    }
}

/**
 * Physical-left alignment for hero artwork. Absolute (not start/end relative), so the app's RTL
 * layout never mirrors the artwork into the dark copy region. `AbsoluteAlignment.CenterLeft`
 * resolves to the physical left edge under both layout directions.
 */
internal val heroArtworkPhysicalLeftAlignment: Alignment = AbsoluteAlignment.CenterLeft

/**
 * Real hero artwork framing policy: landscape sources fill the frame with a balanced centered
 * subject alignment; a retained portrait/near-square fallback is shown complete with Fit so group
 * artwork faces are not cropped or stretched. Missing artwork keeps the brand fallback.
 */
internal fun heroArtworkContentScale(isLandscape: Boolean): ContentScale =
    if (isLandscape) ContentScale.Crop else ContentScale.Fit

internal val heroArtworkSubjectAlignment: Alignment = Alignment.Center

/**
 * Real artwork orientation rule: only a genuinely wide decoded source may fill the wide hero.
 * Provider backdrop fields or poster URLs alone never establish orientation.
 */
internal fun homeHeroArtworkIsLandscape(width: Float, height: Float): Boolean =
    width > 0f && height > 0f && width.isFinite() && height.isFinite() &&
        width / height >= 1.3f

/**
 * Ordered real artwork candidates for the hero: the owned metadata backdrop candidate first,
 * then the item backdrop/poster fields; blanks and duplicates are removed.
 */
internal fun homeHeroArtworkCandidates(
    metadataArtwork: String?,
    itemBackdrop: String?,
    itemPoster: String?,
): List<String> = listOfNotNull(metadataArtwork, itemBackdrop, itemPoster)
    .map(String::trim)
    .filter(String::isNotBlank)
    .distinct()

/**
 * Pure selection state for the hero artwork candidates. A successfully decoded landscape wins
 * immediately; the first successfully decoded portrait/near-square source is retained while the
 * later candidates are tried, and it is still rendered when every later candidate fails. The
 * brand mark is used only when no usable real image was obtained.
 */
internal data class HeroArtworkSelectionState(
    val candidateIndex: Int = 0,
    val retainedPortraitIndex: Int? = null,
    val landscapeIndex: Int? = null,
    val exhausted: Boolean = false,
) {
    val settled: Boolean get() = landscapeIndex != null || exhausted
    val displayIndex: Int? get() = landscapeIndex ?: retainedPortraitIndex
}

/** A successful decode at the current candidate index; stale/superseded callbacks are ignored. */
internal fun heroArtworkOnLoaded(
    state: HeroArtworkSelectionState,
    index: Int,
    isLandscape: Boolean,
    candidateCount: Int,
): HeroArtworkSelectionState {
    if (state.settled || index != state.candidateIndex) return state
    val isLast = index >= candidateCount - 1
    return when {
        isLandscape -> state.copy(landscapeIndex = index)
        state.retainedPortraitIndex == null -> state.copy(
            retainedPortraitIndex = index,
            candidateIndex = if (isLast) index else index + 1,
            exhausted = isLast,
        )
        isLast -> state.copy(exhausted = true)
        else -> state.copy(candidateIndex = index + 1)
    }
}

/** A failed decode at the current candidate index; the retained portrait survives the failure. */
internal fun heroArtworkOnFailed(
    state: HeroArtworkSelectionState,
    index: Int,
    candidateCount: Int,
): HeroArtworkSelectionState {
    if (state.settled || index != state.candidateIndex) return state
    return if (index >= candidateCount - 1) {
        state.copy(exhausted = true)
    } else {
        state.copy(candidateIndex = index + 1)
    }
}

/**
 * Model 1 artwork stage. Candidates are classified one at a time by their decoded dimensions:
 * a landscape source wins when one exists, while the first portrait/near-square source is
 * retained across later failures. On TV/wide windows every successful source, including the
 * retained portrait fallback, fills the same background bounds as an aspect-preserving
 * physical-left Crop; a portrait is never presented as a narrow contained poster. Nothing is
 * painted wide before the dimensions are known, each candidate is attempted at most once, and
 * the successfully decoded painter is reused for display (no second request and no separate
 * render failure path). On portrait phones every successful source renders into one uniform 16:9
 * artwork window instead.
 */
@Composable
private fun BoxScope.HeroArtwork(
    candidates: List<String>,
    identity: String,
    contentDescription: String,
    phonePortrait: Boolean,
    phoneWindowHeightDp: Dp,
    phoneWindowTopOffsetDp: Dp,
) {
    var selection by remember(candidates) { mutableStateOf(HeroArtworkSelectionState()) }
    val painters = remember(candidates) { mutableStateMapOf<Int, Painter>() }
    val artworkStartLogged = remember(identity, candidates) { booleanArrayOf(false) }
    val artworkDecoded = remember(identity, candidates) { mutableSetOf<Int>() }
    val artworkDisplayed = remember(identity, candidates) { booleanArrayOf(false) }
    LaunchedEffect(identity, candidates) {
        if (!artworkStartLogged[0]) {
            artworkStartLogged[0] = true
            hulkPerfLog { "homeHeroArtworkStart identity=$identity candidates=${candidates.size}" }
        }
    }

    val currentIndex = selection.candidateIndex
    val currentUrl = if (selection.settled) null else candidates.getOrNull(currentIndex)
    if (currentUrl != null) {
        // Hidden classification pass; only the decoded size is used from this load, and the
        // loaded painter is retained for the display branch so no second request is made.
        AsyncImage(
            model = currentUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            onSuccess = { state ->
                val size = state.painter.intrinsicSize
                val landscape = homeHeroArtworkIsLandscape(size.width, size.height)
                painters[currentIndex] = state.painter
                if (artworkDecoded.add(currentIndex)) {
                    hulkPerfLog {
                        "homeHeroArtworkDecoded identity=$identity index=$currentIndex " +
                            "landscape=$landscape width=${size.width} height=${size.height}"
                    }
                }
                selection = heroArtworkOnLoaded(
                    state = selection,
                    index = currentIndex,
                    isLandscape = landscape,
                    candidateCount = candidates.size,
                )
            },
            onError = {
                selection = heroArtworkOnFailed(
                    state = selection,
                    index = currentIndex,
                    candidateCount = candidates.size,
                )
            },
            modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0f },
        )
    }

    val painter = selection.displayIndex?.let(painters::get)
    val displayedIndex = selection.displayIndex
    LaunchedEffect(identity, displayedIndex, painter != null) {
        if (displayedIndex != null && painter != null && !artworkDisplayed[0]) {
            artworkDisplayed[0] = true
            hulkPerfLog { "homeHeroArtworkDisplayed identity=$identity index=$displayedIndex" }
        }
    }
    if (painter == null) {
        if (phonePortrait) {
            // Phone: the brand fallback stays inside the same reserved 16:9 window.
            Box(
                modifier = heroPhoneArtworkWindow(phoneWindowHeightDp, phoneWindowTopOffsetDp),
                contentAlignment = Alignment.Center,
            ) {
                BrandLogo(Modifier.size(120.dp).graphicsLayer { alpha = .40f })
            }
        } else {
            BrandLogo(
                Modifier
                    .align(heroArtworkPhysicalLeftAlignment)
                    .size(190.dp)
                    .graphicsLayer { alpha = .38f },
            )
        }
        return
    }

    val selectedIsLandscape = selection.landscapeIndex != null
    val artworkScale = heroArtworkContentScale(selectedIsLandscape)
    if (heroArtworkLayoutMode(phonePortrait) == HeroArtworkLayoutMode.PHONE_WINDOW) {
        // One uniform phone artwork window for every successful source: full Home-content width,
        // 16:9 height derived from the window width, aspect-preserving centered framing. Landscape
        // artwork fills/crops cleanly; a portrait fallback stays complete and undistorted.
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = artworkScale,
            alignment = heroArtworkSubjectAlignment,
            modifier = heroPhoneArtworkWindow(phoneWindowHeightDp, phoneWindowTopOffsetDp),
        )
        return
    }

    // TV/wide background: a suitable landscape source fills the frame with centered subject
    // alignment (no side-biased crop); a portrait-only fallback is shown complete on the physical
    // left with no face cropping or image distortion.
    Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = artworkScale,
        alignment = if (selectedIsLandscape) {
            heroArtworkSubjectAlignment
        } else {
            heroArtworkPhysicalLeftAlignment
        },
        modifier = Modifier.fillMaxSize(),
    )
}

/** Reserved phone artwork window: below the measured header/safe inset, full content width. */
private fun BoxScope.heroPhoneArtworkWindow(height: Dp, topOffsetDp: Dp): Modifier = Modifier
    .align(Alignment.TopCenter)
    .statusBarsPadding()
    .padding(top = topOffsetDp)
    .fillMaxWidth()
    .height(height)

/**
 * Home hero actions on the accepted compact Details atoms: 13sp bold caption, 17dp icon, 6dp
 * caption/icon gap, 12dp horizontal / 9dp vertical inner padding, shared 12dp shape and stable
 * geometry (`scaleOnFocus = false`), with the [movieActionHeightDp] floor (46dp TV/normal,
 * 42dp accepted compact-height non-TV). The gold primary action stays physical RIGHT with its
 * PlayArrow physically LEFT of the caption; the outlined gold-heart favorite is immediately to its
 * left. Both captions are measured at the current font scale; when the pair cannot fit side by
 * side the existing Details narrow-layout fallback stacks the full-caption controls instead of
 * ellipsizing or shrinking them.
 */
@Composable
private fun HomeHeroActions(
    primaryCaption: String,
    isFavorite: Boolean,
    isTv: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    watchModifier: Modifier,
    onFocused: () -> Unit,
    centerHorizontal: Boolean = false,
    onPlaced: (() -> Unit)? = null,
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val actionMinHeightDp = movieActionHeightDp(
        isTv = isTv,
        compactHeight = detailsProMetrics(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
            isTv = isTv,
        ).compactHeight,
    )
    val captionStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold)
    val iconPx = with(density) { 17.dp.roundToPx() }
    val horizontalPaddingPx = with(density) { 12.dp.roundToPx() }
    val iconGapPx = with(density) { 6.dp.roundToPx() }
    val bufferPx = with(density) { 6.dp.roundToPx() }
    fun requiredWidthPx(caption: String): Int = movieActionRequiredWidthPx(
        captionWidthPx = textMeasurer.measure(
            text = AnnotatedString(caption),
            style = captionStyle,
            maxLines = 1,
        ).size.width,
        iconSizePx = iconPx,
        horizontalPaddingPx = horizontalPaddingPx,
        gapPx = iconGapPx,
    ) + bufferPx
    val primaryRequiredPx = requiredWidthPx(primaryCaption)
    val circularSizeDp = (v6Metrics.unitDp * 3.38f).coerceIn(46f, 64f).dp
    val circularSizePx = with(density) { circularSizeDp.roundToPx() }
    val rowGapDp = 9.dp
    val rowGapPx = with(density) { rowGapDp.roundToPx() }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .onPlaced { onPlaced?.invoke() },
        contentAlignment = if (centerHorizontal) Alignment.TopCenter else AbsoluteAlignment.TopRight,
    ) {
        val availableWidthPx = with(density) { maxWidth.roundToPx() }
        val fitsRow = primaryRequiredPx + circularSizePx * 2 + rowGapPx * 2 <= availableWidthPx
        val favoriteLabel = if (isFavorite) "إزالة من المفضلة" else "إضافة إلى المفضلة"
        if (fitsRow) {
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(rowGapDp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeHeroPrimaryAction(
                    caption = primaryCaption,
                    minHeightDp = actionMinHeightDp,
                    onClick = onOpen,
                    onFocused = onFocused,
                    modifier = watchModifier.fillMaxHeight(),
                )
                HomeHeroCircularAction(
                    painterRes = if (isFavorite) R.drawable.v6_ic_heart else R.drawable.v6_ic_favorites,
                    description = favoriteLabel,
                    onClick = onToggleFavorite,
                    onFocused = onFocused,
                    tint = if (isFavorite) LocalHulkV6Colors.current.action else LocalHulkV6Colors.current.text,
                    sizeDp = circularSizeDp,
                    minHeightDp = actionMinHeightDp,
                )
                HomeHeroCircularAction(
                    painterRes = R.drawable.v6_ic_info,
                    description = "التفاصيل",
                    onClick = onOpen,
                    onFocused = onFocused,
                    tint = LocalHulkV6Colors.current.text,
                    sizeDp = circularSizeDp,
                    minHeightDp = actionMinHeightDp,
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(rowGapDp),
                horizontalAlignment = if (centerHorizontal) Alignment.CenterHorizontally else Alignment.End,
            ) {
                HomeHeroPrimaryAction(
                    caption = primaryCaption,
                    minHeightDp = actionMinHeightDp,
                    onClick = onOpen,
                    onFocused = onFocused,
                    modifier = watchModifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(rowGapDp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HomeHeroCircularAction(
                        painterRes = if (isFavorite) R.drawable.v6_ic_heart else R.drawable.v6_ic_favorites,
                        description = favoriteLabel,
                        onClick = onToggleFavorite,
                        onFocused = onFocused,
                        tint = if (isFavorite) LocalHulkV6Colors.current.action else LocalHulkV6Colors.current.text,
                        sizeDp = circularSizeDp,
                        minHeightDp = actionMinHeightDp,
                    )
                    HomeHeroCircularAction(
                        painterRes = R.drawable.v6_ic_info,
                        description = "التفاصيل",
                        onClick = onOpen,
                        onFocused = onFocused,
                        tint = LocalHulkV6Colors.current.text,
                        sizeDp = circularSizeDp,
                        minHeightDp = actionMinHeightDp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroCircularAction(
    painterRes: Int,
    description: String,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    tint: Color,
    sizeDp: Dp,
    minHeightDp: Int,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val diameter = maxOf(sizeDp, minHeightDp.dp)
    Box(
        modifier = Modifier
            .size(diameter)
            .clip(CircleShape)
            .background(Color(0xCA171717))
            .border(1.dp, Color.White.copy(alpha = .12f), CircleShape)
            .v6FocusEdge(
                shape = CircleShape,
                visible = showFocused,
                unitDp = v6Metrics.unitDp,
                isTelevision = adaptiveUi.isTelevision,
            )
            .semantics(mergeDescendants = true) { contentDescription = description }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(painterRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((diameter * 0.44f).coerceIn(18.dp, 28.dp)),
        )
    }
}

internal val HOME_HERO_ACTION_SHAPE = RoundedCornerShape(50)

@Composable
private fun HomeHeroPrimaryAction(
    caption: String,
    minHeightDp: Int,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusButton(
        text = caption,
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeightDp.dp),
        compact = true,
        scaleOnFocus = false,
        trailingIcon = Icons.Rounded.PlayArrow,
        textMaxLines = 1,
        onFocused = onFocused,
        contentColor = Color(0xFF0A0803),
        shape = HOME_HERO_ACTION_SHAPE,
        v6Style = true,
    )
}

@Composable
private fun HomeHeroFavoriteAction(
    caption: String,
    isFavorite: Boolean,
    minHeightDp: Int,
    minWidthDp: Dp,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    trailingIconTint: Color,
    modifier: Modifier = Modifier,
) {
    FocusButton(
        text = caption,
        onClick = onClick,
        modifier = modifier.heightIn(min = minHeightDp.dp).widthIn(min = minWidthDp),
        compact = true,
        primary = false,
        outlined = true,
        scaleOnFocus = false,
        trailingIcon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
        trailingIconTint = trailingIconTint,
        textMaxLines = 1,
        onFocused = onFocused,
        v6Style = true,
    )
}

internal enum class HomeRefreshFocusAction { NONE, HOLD_PLACEHOLDER, RESTORE_HOME }

/**
 * Refresh keeps focus inside Home across the loading transition instead of letting focus fall to
 * the TV rail. A user who intentionally moves focus elsewhere while loading is never pulled back.
 */
internal fun homeRefreshFocusAction(
    isTv: Boolean,
    loading: Boolean,
    refreshRequested: Boolean,
    refreshFocusHeld: Boolean,
    placeholderFocused: Boolean,
): HomeRefreshFocusAction = when {
    !isTv -> HomeRefreshFocusAction.NONE
    refreshRequested -> HomeRefreshFocusAction.HOLD_PLACEHOLDER
    refreshFocusHeld && !loading && placeholderFocused -> HomeRefreshFocusAction.RESTORE_HOME
    else -> HomeRefreshFocusAction.NONE
}

private class HomeRefreshFocusState {
    var requested by mutableStateOf(false)
    var held by mutableStateOf(false)
    var focused by mutableStateOf(false)
    val requester = FocusRequester()

    fun reset() {
        requested = false
        held = false
        focused = false
    }
}

/**
 * A real attached Home focus owner for the hero-absent refresh transition. It exists for the whole
 * placeholder item, so both the placeholder and the separate error-notice Retry can hand focus here
 * before their control disappears, and it is removed with the item once a hero returns.
 */
@Composable
private fun HomeRefreshFocusAnchor(
    state: HomeRefreshFocusState,
    isTv: Boolean,
    loading: Boolean,
    restoreRequester: FocusRequester?,
) {
    LaunchedEffect(isTv, loading, state.requested, state.held, state.focused) {
        when (
            homeRefreshFocusAction(
                isTv = isTv,
                loading = loading,
                refreshRequested = state.requested,
                refreshFocusHeld = state.held,
                placeholderFocused = state.focused,
            )
        ) {
            HomeRefreshFocusAction.HOLD_PLACEHOLDER -> {
                state.held = true
                state.requested = false
                withFrameNanos { }
                runCatching { state.requester.requestFocus() }
            }
            HomeRefreshFocusAction.RESTORE_HOME -> {
                withFrameNanos { }
                val restored = runCatching {
                    restoreRequester?.requestFocus() ?: false
                }.getOrDefault(false)
                if (restored || !state.focused) {
                    state.held = false
                    state.requested = false
                }
            }
            HomeRefreshFocusAction.NONE -> {
                if (!loading) {
                    state.held = false
                    state.requested = false
                }
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { state.reset() }
    }
    Box(
        Modifier
            .size(1.dp)
            .then(
                if (state.requested || state.held) {
                    Modifier.focusRequester(state.requester).focusable()
                } else {
                    Modifier
                },
            )
            .onFocusChanged { state.focused = it.isFocused },
    )
}

@Composable
private fun HomePlaceholder(
    loading: Boolean,
    onRefresh: () -> Unit,
    isTv: Boolean,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit,
    onHeaderFocused: () -> Unit = {},
    errorTitle: String? = null,
    errorBody: String? = null,
    networkFailure: Boolean = true,
    showRetry: Boolean = true,
    refreshModifier: Modifier = Modifier,
    refreshFocusRequester: FocusRequester? = null,
    topActions: @Composable () -> Unit,
    notificationBellModifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp)
            .background(v6.underlay)
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (
            homePlaceholderMode(
                hasError = errorTitle != null && errorBody != null,
                loading = loading,
            )
        ) {
            HomePlaceholderMode.ERROR -> MoviesOfflineEmptyState(
                onRetry = onRefresh,
                title = errorTitle.orEmpty(),
                body = errorBody.orEmpty(),
                networkFailure = networkFailure,
                showRetry = showRetry,
                retryRequester = refreshFocusRequester.takeIf { showRetry },
                modifier = Modifier.fillMaxWidth(),
            )

            HomePlaceholderMode.LOADING -> LoadingRing(label = "نجهز احدث الاضافات…")

            HomePlaceholderMode.EMPTY -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("سيظهر احدث المحتوى هنا", color = v6.secondary)
                Spacer(Modifier.height(12.dp))
                FocusButton("تحديث", onRefresh, modifier = refreshModifier, compact = true, v6Style = true)
            }
        }
    }
}

/**
 * Home "new episodes" cards keep the accepted series card's single metadata slot: episode
 * information replaces the normal rating/season summary there. Pending counts are a passive badge
 * over the artwork, so the outer card matches the reference series card exactly.
 */
@Composable
private fun HomeNewEpisodeMetadata(label: String) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    // Same accepted gold season/episode treatment as the Continue Watching card.
    Text(
        text = label,
        color = colors.gold,
        fontSize = if (adaptiveUi.isTelevision) 10.sp else 9.sp,
        lineHeight = if (adaptiveUi.isTelevision) 12.sp else 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        minLines = 1,
        textAlign = TextAlign.Center,
    )
}

/**
 * Home catalog row on the accepted boxed card family. Movies and Series keep their own truthful
 * footers; live entries use the contained-logo Home live card. Row key, item keys, order, caps,
 * favorite long-press and focus restoration semantics stay identical to the previous Home row.
 *
 * [itemMetadata] and [itemBadge] are opt-in decorations used only by `new-episodes`: metadata
 * replaces the series card's single metadata line and the badge is a passive artwork mark.
 */
private const val HOME_CHANNEL_MEASUREMENT_CACHE_LIMIT = 256

private data class V6HomeChannelTitleMeasurement(
    val lineCount: Int,
    val size: androidx.compose.ui.unit.IntSize,
    val footerHeightPx: Int,
    val footerSingleLine: Boolean,
)

@Composable
private fun HomeBoxedSection(
    title: String,
    rowKey: String,
    rowIndex: Int,
    content: List<ContentItem>,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    favorites: CatalogFavoriteSnapshot,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    homeModelIsCurrent: Boolean,
    homeModelSettled: Boolean,
    railFocusRevision: Long,
    homeReturnRailBaseline: Long,
    homeRestoreOwner: HomeFocusRestoreOwner,
    firstItemFocusRequester: FocusRequester? = null,
    rowFocusTarget: HomeRowFocusTarget? = null,
    itemMetadata: (@Composable (ContentItem) -> Unit)? = null,
    itemBadge: ((ContentItem) -> BoxedCardArtworkBadge?)? = null,
    horizontalGutterDp: Dp = 0.dp,
    onRowFocused: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val rowBringIntoViewSpec = remember(horizontalGutterDp, density) {
        HomeRowBringIntoViewSpec(with(density) { horizontalGutterDp.toPx() })
    }
    val family = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTv, v6Metrics.hasFeatureData,
    )
    // Restored pre-V6 original card sizing expressions for the three content card families.
    val boxedCardWidth = remember(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        homeBoxedCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    }
    val liveCardWidth = remember(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        homeLiveCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    }
    val channelRowPresentation = rowKey == "favorite-live" || rowKey == "popular-live"
    val channelTitleLayout: V6ChannelRowTitleLayout? = if (channelRowPresentation) {
        val textMeasurer = rememberTextMeasurer()
        val titleStyle = LocalTextStyle.current.copy(
            fontWeight = FontWeight.Bold,
            fontSize = homeChannelTitleFontSizeSp(isTv).sp,
            lineHeight = homeChannelTitleLineHeightSp(isTv).sp,
            textAlign = TextAlign.Center,
        )
        val liveLabelStyle = LocalTextStyle.current.copy(
            fontSize = homeChannelLiveFontSizeSp(isTv).sp,
            lineHeight = homeChannelLiveLineHeightSp(isTv).sp,
            fontWeight = FontWeight.Medium,
        )
        val innerWidthPx = with(density) { (liveCardWidth - 16.dp).roundToPx() }.coerceAtLeast(1)
        val measurementCache = remember(
            liveCardWidth,
            density.fontScale,
            density.density,
            titleStyle,
            liveLabelStyle,
            textMeasurer,
        ) {
            mutableMapOf<String, V6HomeChannelTitleMeasurement>()
        }
        remember(
            content,
            liveCardWidth,
            density.fontScale,
            density.density,
            titleStyle,
            liveLabelStyle,
            textMeasurer,
        ) {
            var maxLines = 1
            var maxTitleHeightPx = 0
            var maxFooterHeightPx = 0
            var footerSingleLine = true
            val iconHeightPx = with(density) { homeChannelLiveIconDp(isTv).dp.roundToPx() }
            val iconGapPx = with(density) { HOME_CHANNEL_LIVE_ICON_GAP_DP.dp.roundToPx() }
            val qualityGapPx = with(density) { HOME_CHANNEL_QUALITY_GAP_DP.dp.roundToPx() }
            val wrapGapPx = with(density) { HOME_CHANNEL_FOOTER_WRAP_GAP_DP.dp.roundToPx() }
            val liveLabelMeasured = textMeasurer.measure(
                text = AnnotatedString(v6BidiIsolate("بث مباشر")),
                style = liveLabelStyle,
                maxLines = 1,
                softWrap = false,
            )
            val dotMeasured = textMeasurer.measure(
                text = AnnotatedString("·"),
                style = liveLabelStyle,
                maxLines = 1,
                softWrap = false,
            )
            if (measurementCache.size > HOME_CHANNEL_MEASUREMENT_CACHE_LIMIT) {
                measurementCache.clear()
            }
            for (item in content) {
                if (item.type != ContentType.LIVE) continue
                val cacheKey = "${item.type.name}:${item.id}:${item.name}"
                val measurement = measurementCache.getOrPut(cacheKey) {
                    val presentation = v6HomeChannelCardPresentation(item.name)
                    val measured = textMeasurer.measure(
                        text = AnnotatedString(v6BidiIsolate(presentation.title)),
                        style = titleStyle,
                        maxLines = Int.MAX_VALUE,
                        softWrap = true,
                        constraints = Constraints(maxWidth = innerWidthPx),
                    )
                    val quality = presentation.quality
                    if (quality != null) {
                        val qualityMeasured = textMeasurer.measure(
                            text = AnnotatedString(v6BidiIsolate(quality)),
                            style = liveLabelStyle,
                            maxLines = 1,
                            softWrap = false,
                        )
                        val singleLineWidthPx = iconHeightPx + iconGapPx +
                            liveLabelMeasured.size.width + qualityGapPx + dotMeasured.size.width +
                            qualityGapPx + qualityMeasured.size.width
                        val singleLineHeightPx = maxOf(
                            iconHeightPx,
                            liveLabelMeasured.size.height,
                            dotMeasured.size.height,
                            qualityMeasured.size.height,
                        )
                        if (singleLineWidthPx <= innerWidthPx - 2) {
                            V6HomeChannelTitleMeasurement(
                                lineCount = measured.lineCount,
                                size = measured.size,
                                footerHeightPx = singleLineHeightPx,
                                footerSingleLine = true,
                            )
                        } else {
                            val stackedHeightPx = maxOf(iconHeightPx, liveLabelMeasured.size.height) +
                                wrapGapPx + qualityMeasured.size.height
                            V6HomeChannelTitleMeasurement(
                                lineCount = measured.lineCount,
                                size = measured.size,
                                footerHeightPx = stackedHeightPx,
                                footerSingleLine = false,
                            )
                        }
                    } else {
                        V6HomeChannelTitleMeasurement(
                            lineCount = measured.lineCount,
                            size = measured.size,
                            footerHeightPx = maxOf(iconHeightPx, liveLabelMeasured.size.height),
                            footerSingleLine = true,
                        )
                    }
                }
                val measured = measurement
                if (measured.lineCount > maxLines) maxLines = measured.lineCount
                if (measured.size.height > maxTitleHeightPx) maxTitleHeightPx = measured.size.height
                if (measurement.footerHeightPx > maxFooterHeightPx) maxFooterHeightPx = measurement.footerHeightPx
                if (!measurement.footerSingleLine) footerSingleLine = false
            }
            val gapPx = with(density) { HOME_CHANNEL_TITLE_FOOTER_GAP_DP.dp.roundToPx() }
            val slotHeightPx = maxTitleHeightPx + gapPx + maxFooterHeightPx
            V6ChannelRowTitleLayout(
                maxLines = maxLines.coerceAtLeast(1),
                slotHeight = with(density) { slotHeightPx.toDp() },
                footerSingleLine = footerSingleLine,
            )
        }
    } else {
        null
    }
    val remembered = navigationMemory.position(MainDestination.HOME)
    val currentRailFocusRevision by rememberUpdatedState(railFocusRevision)
    val itemKeys = remember(content) { content.map { "${it.type}:${it.id}" } }
    val restoredIndex = remember(
        remembered.rowKey,
        remembered.itemKey,
        remembered.itemIndex,
        itemKeys,
        homeModelSettled,
    ) {
        resolveHomeRowRestoreIndex(
            remembered = remembered,
            rowKey = rowKey,
            itemKeys = itemKeys,
            allowIndexFallback = homeModelSettled,
        )
    }
    val targetIndex = restoredIndex ?: 0
    val rowState = rememberLazyListState(initialFirstVisibleItemIndex = targetIndex)
    val targetRequester = remember { FocusRequester() }
    val rowSaveFocusRequester = remember { FocusRequester() }
    var firstCardFocused by remember { mutableStateOf(false) }
    var restoredTargetKey by remember { mutableStateOf<String?>(null) }
    SideEffect {
        val target = rowFocusTarget ?: return@SideEffect
        val firstRequester = firstItemFocusRequester ?: return@SideEffect
        target.attach {
            focusHomeRowFirstCard(
                firstCardVisible = {
                    !homeRowFirstCardNeedsReveal(rowState.layoutInfo.visibleItemsInfo.map { it.index })
                },
                revealFirstCard = { rowState.scrollToItem(0) },
                awaitFirstCard = {
                    snapshotFlow { rowState.layoutInfo.visibleItemsInfo.any { it.index == 0 } }
                        .first { it }
                },
                requestFocus = { firstRequester.requestFocus() },
                awaitFocused = { snapshotFlow { firstCardFocused }.first { it } },
            )
        }
    }
    DisposableEffect(rowFocusTarget) {
        onDispose { rowFocusTarget?.detach() }
    }
    LaunchedEffect(
        content,
        remembered.rowKey,
        remembered.itemKey,
        remembered.itemIndex,
        homeModelIsCurrent,
        homeModelSettled,
    ) {
        if (!homeModelIsCurrent) return@LaunchedEffect
        fun restoreNoLongerOwned(): Boolean =
            !homeRestoreOwner.canRestoreRow(
                remembered = remembered,
                current = navigationMemory.position(MainDestination.HOME),
                railFocusBaseline = homeReturnRailBaseline,
                currentRailFocusRevision = currentRailFocusRevision,
            )
        if (restoreNoLongerOwned()) return@LaunchedEffect
        val restoreIndex = resolveHomeRowRestoreIndex(
            remembered = remembered,
            rowKey = rowKey,
            itemKeys = itemKeys,
            allowIndexFallback = homeModelSettled,
        ) ?: return@LaunchedEffect
        val item = content.getOrNull(restoreIndex) ?: return@LaunchedEffect
        val itemKey = "${item.type}:${item.id}"
        if (restoredTargetKey == itemKey) return@LaunchedEffect
        val focused = focusHomeRowCard(
            listState = rowState,
            targetIndex = restoreIndex,
            targetKey = itemKey,
            isFocusOwnershipLost = ::restoreNoLongerOwned,
            requestFocus = {
                val restoreRequester = if (restoreIndex == 0) {
                    firstItemFocusRequester ?: targetRequester
                } else {
                    targetRequester
                }
                runCatching { restoreRequester.requestFocus() }.getOrDefault(false)
            },
        )
        if (focused) {
            restoredTargetKey = itemKey
            navigationMemory.save(MainDestination.HOME, itemKey, restoreIndex, rowKey, rowIndex)
            homeRestoreOwner.onRestored()
        }
    }
    Column(Modifier.fillMaxWidth().testTag("home-row-item-$rowKey")) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .testTag("home-heading-$rowKey")
                    .padding(horizontal = horizontalGutterDp),
            ) {
                HomeRailHeader(
                    title = title,
                    isTv = isTv,
                )
            }
            Spacer(Modifier.height((v6Metrics.unitDp * astraRailHeadingGapU(family)).dp))
            CompositionLocalProvider(LocalBringIntoViewSpec provides rowBringIntoViewSpec) {
            LazyRow(
                state = rowState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home-row-$rowKey")
                    .saveFocusedChildOnExit(rowSaveFocusRequester),
                contentPadding = PaddingValues(
                    start = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                    end = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                    top = 7.dp,
                    bottom = 7.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 10.dp),
            ) {
                itemsIndexed(content, key = { _, item -> "${item.type}:${item.id}" }) { index, item ->
                    val itemKey = "${item.type}:${item.id}"
                    val restore = index == restoredIndex
                    val itemModifier = if (index == 0 && firstItemFocusRequester != null) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier.restoreFocus(restore, targetRequester)
                    }
                    val saveFocus: () -> Unit = {
                        firstCardFocused = index == 0
                        navigationMemory.save(MainDestination.HOME, itemKey, index, rowKey, rowIndex)
                        homeRestoreOwner.onContentFocused(
                            navigationMemory.position(MainDestination.HOME),
                        )
                        onRowFocused?.invoke()
                    }
                    when (item.type) {
                        ContentType.MOVIE -> MoviesCatalogBoxedCard(
                            item = item,
                            isFavorite = favorites.contains(item),
                            onClick = { onOpen(item) },
                            modifier = itemModifier.width(boxedCardWidth),
                            onLongClick = { onToggleFavorite(item) },
                            onFocused = saveFocus,
                        )

                        ContentType.SERIES -> {
                            val metadata = itemMetadata?.let { content ->
                                @Composable { content(item) }
                            }
                            SeriesCatalogBoxedCard(
                                item = item,
                                isFavorite = favorites.contains(item),
                                onClick = { onOpen(item) },
                                modifier = itemModifier.width(boxedCardWidth),
                                onLongClick = { onToggleFavorite(item) },
                                onFocused = saveFocus,
                                footerMetadata = metadata,
                                artworkBadge = itemBadge?.invoke(item),
                            )
                        }

                        ContentType.LIVE -> LiveChannelHomeCard(
                            name = item.name,
                            artworkUrl = item.posterUrl,
                            isFavorite = favorites.contains(item),
                            onClick = { onOpen(item) },
                            modifier = itemModifier.width(liveCardWidth),
                            onLongClick = { onToggleFavorite(item) },
                            onFocused = saveFocus,
                            // Only the two owner-approved Home channel rows use the polished
                            // presentation; other Live callers keep their build-78 appearance.
                            channelRowPresentation = channelRowPresentation,
                            channelTitleLayout = channelTitleLayout,
                        )
                    }
                }
            }
            }
        }
}

/**
 * Continue Watching keeps the real HistoryEntry identity, saved time, played fraction, open
 * callback and long-press removal, presented with the V6 resume row. The Series season/episode
 * line uses the existing shared identity helper; the reserved slot keeps mixed movie/series cards
 * the same height.
 *
 * Remove/focus is one Home-owned transaction: the card only requests removal, the controller
 * survives row disposal, and focus is granted only after the updated model exposes the next
 * surviving stable key.
 */
@Composable
private fun HomeContinueWatchingSection(
    title: String,
    rowKey: String,
    rowIndex: Int,
    entries: List<HistoryEntry>,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    onOpen: (HistoryEntry) -> Unit,
    homeModelIsCurrent: Boolean,
    railFocusRevision: Long,
    homeReturnRailBaseline: Long,
    homeRestoreOwner: HomeFocusRestoreOwner,
    removalController: HomeHistoryRemovalController,
    onRemoteRemovalStarted: () -> Unit,
    horizontalGutterDp: Dp = 0.dp,
    onRowFocused: (() -> Unit)? = null,
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val rowBringIntoViewSpec = remember(horizontalGutterDp, density) {
        HomeRowBringIntoViewSpec(with(density) { horizontalGutterDp.toPx() })
    }
    val cardWidth = remember(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        homeBoxedCardWidth(isTv, adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    }
    val remembered = navigationMemory.position(MainDestination.HOME)
    val currentRailFocusRevision by rememberUpdatedState(railFocusRevision)
    val itemKeys = remember(entries) { entries.map { it.key } }
    val restoredIndex = remember(remembered.rowKey, remembered.itemKey, remembered.itemIndex, itemKeys) {
        resolveHomeRowRestoreIndex(
            remembered = remembered,
            rowKey = rowKey,
            itemKeys = itemKeys,
            allowIndexFallback = true,
        )
    }
    val targetIndex = restoredIndex ?: 0
    val rowState = rememberLazyListState(initialFirstVisibleItemIndex = targetIndex)
    val rowSaveFocusRequester = remember { FocusRequester() }
    val focusRequesters = remember(itemKeys) {
        entries.associate { it.key to FocusRequester() }
    }
    var restoredTargetKey by remember { mutableStateOf<String?>(null) }
    DisposableEffect(removalController) {
        onDispose { removalController.finish() }
    }
    LaunchedEffect(
        entries,
        remembered.rowKey,
        remembered.itemKey,
        remembered.itemIndex,
        homeModelIsCurrent,
    ) {
        if (!homeModelIsCurrent) return@LaunchedEffect
        // Removal owns focus from begin() through the surviving-card handoff.
        if (removalController.pendingKey != null || removalController.succeeded) {
            return@LaunchedEffect
        }
        fun restoreNoLongerOwned(): Boolean =
            !homeRestoreOwner.canRestoreRow(
                remembered = remembered,
                current = navigationMemory.position(MainDestination.HOME),
                railFocusBaseline = homeReturnRailBaseline,
                currentRailFocusRevision = currentRailFocusRevision,
            )
        if (restoreNoLongerOwned()) return@LaunchedEffect
        val restoreIndex = resolveHomeRowRestoreIndex(
            remembered = remembered,
            rowKey = rowKey,
            itemKeys = itemKeys,
            allowIndexFallback = true,
        ) ?: return@LaunchedEffect
        val entry = entries.getOrNull(restoreIndex) ?: return@LaunchedEffect
        if (restoredTargetKey == entry.key) return@LaunchedEffect
        val focused = focusHomeRowCard(
            listState = rowState,
            targetIndex = restoreIndex,
            targetKey = entry.key,
            isFocusOwnershipLost = ::restoreNoLongerOwned,
            requestFocus = {
                runCatching {
                    focusRequesters[entry.key]?.requestFocus() ?: false
                }.getOrDefault(false)
            },
        )
        if (focused) {
            restoredTargetKey = entry.key
            navigationMemory.save(MainDestination.HOME, entry.key, restoreIndex, rowKey, rowIndex)
            homeRestoreOwner.onRestored()
        }
    }
    LaunchedEffect(removalController.succeeded, removalController.pendingKey, entries) {
        if (!removalController.succeeded) return@LaunchedEffect
        val removedKey = removalController.pendingKey ?: return@LaunchedEffect
        // The old list is still presented until the owner-guarded Home model update lands.
        if (entries.any { it.key == removedKey }) return@LaunchedEffect
        val remainingKeys = entries.map { it.key }
        val targetKey = removalController.focusTarget(remainingKeys)
        val targetIndex = targetKey?.let { key -> entries.indexOfFirst { it.key == key } } ?: -1
        if (targetKey == null || targetIndex < 0) {
            removalController.finish()
            return@LaunchedEffect
        }
        if (rowState.layoutInfo.visibleItemsInfo.none { it.key == targetKey }) {
            rowState.scrollToItem(targetIndex)
        }
        snapshotFlow { rowState.layoutInfo.visibleItemsInfo.any { it.key == targetKey } }
            .first { it }
        rowState.layoutInfo.visibleItemsInfo
            .firstOrNull { it.key == targetKey }
            ?.let { targetInfo ->
                val correction = focusedCardScrollCorrection(
                    itemTop = targetInfo.offset,
                    itemBottom = targetInfo.offset + targetInfo.size,
                    usableStart = rowState.layoutInfo.viewportStartOffset,
                    usableEnd = rowState.layoutInfo.viewportEndOffset,
                    marginPx = 0,
                )
                if (correction != 0) rowState.scrollBy(correction.toFloat())
            }
        withFrameNanos { }
        runCatching { focusRequesters[targetKey]?.requestFocus() }
        navigationMemory.save(MainDestination.HOME, targetKey, targetIndex, rowKey, rowIndex)
        removalController.finish()
    }
    Column(Modifier.fillMaxWidth().testTag("home-row-item-$rowKey")) {
        Box(
            Modifier
                .fillMaxWidth()
                .testTag("home-heading-$rowKey")
                .padding(horizontal = horizontalGutterDp),
        ) {
            HomeRailHeader(
                title = title,
                isTv = isTv,
                showClock = true,
            )
        }
        Spacer(Modifier.height(10.dp))
        CompositionLocalProvider(LocalBringIntoViewSpec provides rowBringIntoViewSpec) {
        LazyRow(
            state = rowState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home-row-$rowKey")
                .saveFocusedChildOnExit(rowSaveFocusRequester),
            contentPadding = PaddingValues(
                start = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                end = homeRowContentPaddingDp(horizontalGutterDp.value).dp,
                top = 7.dp,
                bottom = 7.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(if (isTv) 14.dp else 10.dp),
        ) {
            itemsIndexed(entries, key = { _, entry -> entry.key }) { index, entry ->
                BoxedHistoryCard(
                    entry = entry,
                    onClick = { onOpen(entry) },
                    modifier = Modifier
                        .width(cardWidth)
                        .focusRequester(focusRequesters.getValue(entry.key)),
                    identityText = seriesHistoryIdentityText(entry),
                    reserveIdentitySlot = true,
                    onFocused = {
                        navigationMemory.save(MainDestination.HOME, entry.key, index, rowKey, rowIndex)
                        homeRestoreOwner.onContentFocused(
                            navigationMemory.position(MainDestination.HOME),
                        )
                        onRowFocused?.invoke()
                        Unit
                    },
                    onRemoveRequested = { _, remote ->
                        if (removalController.pendingKey == null) {
                            if (remote) onRemoteRemovalStarted()
                            removalController.begin(
                                entry.key,
                                entries.map { it.key },
                                historyPrimaryTitle(entry),
                            )
                        }
                    },
                )
            }
        }
        }
    }
}

private const val HOME_FAVORITE_LIVE_LIMIT = 40

private const val HOME_MOBILE_BOXED_CARD_WIDTH_DP = 105f
private const val HOME_MOBILE_LIVE_CARD_WIDTH_DP = 160f

/** Home card width follows the accepted catalog cell so Home rows share the catalog geometry. */
internal fun homeBoxedCardWidth(isTv: Boolean, screenWidthDp: Int, screenHeightDp: Int): Dp {
    if (!isTv) return HOME_MOBILE_BOXED_CARD_WIDTH_DP.dp
    val metrics = tvCatalogMetrics(screenWidthDp, screenHeightDp, boxedCards = true)
    val available = (screenWidthDp - metrics.horizontalContentPaddingDp - metrics.endContentPaddingDp)
        .coerceAtLeast(1f)
    val columns = movieCatalogColumnCount(available, metrics.horizontalSpacingDp, metrics.minCellWidthDp)
    val width = (available - metrics.horizontalSpacingDp * (columns - 1)) / columns
    return width.coerceAtLeast(1f).dp
}

/** Live channel cards keep a wider 16:9 area: the boxed catalog cell scaled for contained logos. */
internal fun homeLiveCardWidth(isTv: Boolean, screenWidthDp: Int, screenHeightDp: Int): Dp {
    if (!isTv) return HOME_MOBILE_LIVE_CARD_WIDTH_DP.dp
    return (homeBoxedCardWidth(true, screenWidthDp, screenHeightDp).value * 1.35f)
        .coerceIn(140f, 240f)
        .dp
}

@Composable
internal fun PosterCatalogScreen(
    title: String,
    type: ContentType,
    destination: MainDestination,
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    favoriteSnapshot: CatalogFavoriteSnapshot,
    isFavorite: (ContentItem) -> Boolean,
    onSelectCategory: (String?) -> Unit,
    onSearch: (String) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onOpenHistory: (HistoryEntry) -> Unit,
    onRemoveHistoryEntry: (String, (Boolean) -> Unit) -> Unit,
    onRecentRemovalStarted: () -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onRefresh: () -> Unit,
    onActionNotice: (String, ImageVector) -> Unit,
    initialAllFocusRequester: FocusRequester? = null,
    initialAllFocusPending: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val context = LocalContext.current
    val seriesCategoryManagement = destination == MainDestination.SERIES
    val categoryManagement = destination == MainDestination.MOVIES || seriesCategoryManagement
    val catalog = state.catalogs[type]
    // One committed order + hidden owner per account/profile for the selector and the manager,
    // namespaced per section so Series never reads or writes the Movie/Live state. The manager
    // interaction scope is captured when it opens so a later profile change cannot redirect an
    // in-flight write to a newer scope.
    val categoryStateScope = if (seriesCategoryManagement) {
        context.seriesCategoryStateScope()
    } else {
        context.movieCategoryStateScope()
    }
    var hiddenCategoryIds by remember(categoryStateScope, catalog) {
        mutableStateOf(
            when {
                !categoryManagement -> emptySet()
                seriesCategoryManagement -> context.seriesHiddenCategoryIds()
                else -> context.movieHiddenCategoryIds()
            },
        )
    }
    var committedOrderIds by remember(categoryStateScope, catalog) {
        mutableStateOf(
            when {
                !categoryManagement -> emptyList()
                seriesCategoryManagement -> context.seriesCommittedCategoryOrderIds()
                else -> context.movieCommittedCategoryOrderIds()
            },
        )
    }
    var managerScope by remember { mutableStateOf<AccountProfileStateScope?>(null) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var restoreManagerEntryFocus by remember { mutableStateOf(false) }
    val manageCategoriesRequester = remember { FocusRequester() }
    val toggleCategoryVisibility: (String) -> Unit = { categoryId ->
        if (categoryManagement) {
            val updated = if (categoryId in hiddenCategoryIds) {
                hiddenCategoryIds - categoryId
            } else {
                hiddenCategoryIds + categoryId
            }
            hiddenCategoryIds = updated
            if (seriesCategoryManagement) {
                context.saveSeriesHiddenCategoryIds(updated, managerScope)
            } else {
                context.saveMovieHiddenCategoryIds(updated, managerScope)
            }
        }
    }
    val serverCategories = remember(catalog?.categories, committedOrderIds, categoryManagement) {
        when {
            !categoryManagement -> emptyList()
            seriesCategoryManagement ->
                orderedSeriesServerCategories(catalog?.categories.orEmpty(), committedOrderIds)
            else -> orderedMovieServerCategories(catalog?.categories.orEmpty(), committedOrderIds)
        }
    }
    val visibleServerCategories = remember(serverCategories, hiddenCategoryIds) {
        serverCategories.filterNot { it.id in hiddenCategoryIds }
    }
    val categoryAllLabel = if (type == ContentType.MOVIE) "كل الافلام" else "كل المسلسلات"
    val selectedCategoryLabel = when (state.selectedCategoryId) {
        null -> categoryAllLabel
        FAVORITES_CATEGORY_ID -> "المفضلة"
        CONTINUE_CATEGORY_ID -> "متابعة المشاهدة"
        else -> serverCategories.firstOrNull { it.id == state.selectedCategoryId }
            ?.name?.let(::v6DisplayCategoryName) ?: title
    }
    LaunchedEffect(categoryStateScope, catalog) {
        if (categoryManagement) {
            if (seriesCategoryManagement) {
                context.adoptSeriesCommittedCategoryOrderOnce()
                committedOrderIds = context.seriesCommittedCategoryOrderIds()
            } else {
                context.adoptMovieCommittedCategoryOrderOnce()
                committedOrderIds = context.movieCommittedCategoryOrderIds()
            }
        }
    }
    // An account/profile switch invalidates an open manager session before any stale draft can act.
    LaunchedEffect(categoryStateScope) {
        if (showCategoryManager) {
            showCategoryManager = false
            managerScope = null
        }
    }
    val modelInput = CatalogScreenModelInput(
        catalog = catalog,
        history = state.history,
        favorites = favoriteSnapshot,
        type = type,
        destination = destination,
        categoryId = state.selectedCategoryId,
        query = state.searchQuery,
    )
    val keyedModel = rememberCatalogModelForPresentation(navigationMemory, modelInput)
    val model = keyedModel?.model
    // Counts are derived with the catalog model on the store dispatcher, never rescanned on the
    // UI thread during recomposition or category switching.
    val categoryCounts = model?.counts
    val visible = model?.visible.orEmpty()
    val continueWatching = model?.continueWatching.orEmpty()
    val showingContinue = state.selectedCategoryId == CONTINUE_CATEGORY_ID
    val resultCount = if (showingContinue) continueWatching.size else visible.size
    val catalogErrorMessage = state.catalogFailures[type]?.message ?: state.errorMessage
    val moviesNetworkUsable by rememberUsableNetworkState()
    val moviesError = categoryManagement && catalogErrorMessage != null
    val moviesOfflineError = moviesError && !moviesNetworkUsable
    val moviesErrorCopy = moviesCatalogErrorCopy(
        offline = moviesOfflineError,
        serverMessage = catalogErrorMessage,
    )
    val moviesOfflineEmpty = moviesError &&
        resultCount == 0 &&
        state.searchQuery.isBlank() &&
        type !in state.loadingTypes
    val noticeRetryRequester = remember { FocusRequester() }
    val refreshRequester = remember { FocusRequester() }
    var noticeRetryFocused by remember { mutableStateOf(false) }
    val noticeWasVisible = remember { mutableStateOf(false) }
    var nextCategoryContentFocusRequestId by remember(destination) { mutableLongStateOf(0L) }
    var categoryContentFocusRequest by remember(destination) { mutableStateOf<CategoryContentFocusRequest?>(null) }
    var armedCategoryContentFocusRequestId by remember(destination) { mutableLongStateOf(0L) }
    val categoryFocusRestoreController = remember(destination) { CategoryFocusRestoreController() }
    // One authoritative search presentation/editing owner for this catalog screen. On TV the
    // editing state owns the keyboard/query input; projection changes are typing, not navigation.
    var catalogSearchExpanded by remember(title, selectedCategoryLabel) {
        mutableStateOf(state.searchQuery.isNotBlank())
    }
    var tvCatalogSearchEditing by remember(destination) { mutableStateOf(false) }
    var latestSearchQuery by remember(destination) { mutableStateOf(state.searchQuery) }
    var nextSearchDoneFocusRequestId by remember(destination) { mutableLongStateOf(0L) }
    var pendingSearchDoneFocusRequest by remember(destination) {
        mutableStateOf<CatalogSearchDoneRequest?>(null)
    }
    SideEffect {
        if (latestSearchQuery != state.searchQuery) latestSearchQuery = state.searchQuery
    }
    val catalogSearchSuppressRestore = if (isTv) tvCatalogSearchEditing else catalogSearchExpanded
    val onCatalogSearchEditingChange: (Boolean) -> Unit = { editing ->
        if (isTv && editing) pendingSearchDoneFocusRequest = null
        tvCatalogSearchEditing = isTv && editing
    }
    val onCatalogSearchExpandedChange: (Boolean) -> Unit = { expanded ->
        catalogSearchExpanded = expanded
        pendingSearchDoneFocusRequest = null
        if (!expanded) {
            tvCatalogSearchEditing = false
        } else if (isTv) {
            tvCatalogSearchEditing = true
        }
    }
    val onCatalogSearchQueryChange: (String) -> Unit = { query ->
        latestSearchQuery = query
        if (query != state.searchQuery) pendingSearchDoneFocusRequest = null
        onSearch(query)
    }
    val finishCatalogSearchEditing: () -> Unit = {
        if (!isTv || tvCatalogSearchEditing) {
            tvCatalogSearchEditing = false
            if (isTv) {
                nextSearchDoneFocusRequestId += 1L
                if (latestSearchQuery == modelInput.query) {
                    pendingSearchDoneFocusRequest = CatalogSearchDoneRequest(
                        requestId = nextSearchDoneFocusRequestId,
                        input = modelInput,
                    )
                } else {
                    pendingSearchDoneFocusRequest = CatalogSearchDoneRequest(
                        requestId = nextSearchDoneFocusRequestId,
                        input = CatalogScreenModelInput(
                            catalog = modelInput.catalog,
                            history = modelInput.history,
                            favorites = modelInput.favorites,
                            type = modelInput.type,
                            destination = modelInput.destination,
                            categoryId = modelInput.categoryId,
                            query = latestSearchQuery,
                        ),
                    )
                }
            }
        }
    }
    val clearCompletedSearchDoneFocus: (Long) -> Unit = { requestId ->
        if (pendingSearchDoneFocusRequest?.requestId == requestId) {
            pendingSearchDoneFocusRequest = null
        }
    }
    val clearCompletedCategoryFocus: (Long) -> Unit = { requestId ->
        if (categoryContentFocusRequest?.requestId == requestId) {
            categoryContentFocusRequest = null
            armedCategoryContentFocusRequestId = 0L
        }
    }
    LaunchedEffect(catalogSearchSuppressRestore, tvCatalogSearchEditing, catalogSearchExpanded) {
        if (!catalogSearchExpanded) {
            tvCatalogSearchEditing = false
            pendingSearchDoneFocusRequest = null
        }
        if (catalogSearchSuppressRestore || tvCatalogSearchEditing) {
            // Editing/query ownership supersedes every pending automatic card/category focus
            // handoff and queued grid relocation. Explicit Search/Done may request a fresh handoff.
            categoryContentFocusRequest = null
            armedCategoryContentFocusRequestId = 0L
            categoryFocusRestoreController.cancel()
            pendingSearchDoneFocusRequest = null
        }
    }
    val exactSearchModel = keyedModel?.takeIf { it.input == modelInput }
    val pendingSearchDoneProjection = pendingSearchDoneFocusRequest?.takeIf { request ->
        isTv && !catalogSearchSuppressRestore && !tvCatalogSearchEditing &&
            request.input == modelInput && exactSearchModel?.input == request.input
    }
    val activeSearchDoneRequest = pendingSearchDoneProjection?.takeIf { request ->
        val exact = exactSearchModel?.takeIf { it.input == request.input }
        exact != null && (if (showingContinue) {
            exact.model.continueWatching.isNotEmpty()
        } else {
            exact.model.visible.isNotEmpty()
        })
    }
    val activeSearchDoneFocusKey = activeSearchDoneRequest?.let { request ->
        val exact = exactSearchModel?.takeIf { it.input == request.input } ?: return@let ""
        if (showingContinue) {
            exact.model.continueWatching.firstOrNull()?.key.orEmpty()
        } else {
            exact.model.contentKeys.firstOrNull().orEmpty()
        }
    }.orEmpty()
    LaunchedEffect(
        pendingSearchDoneFocusRequest,
        modelInput,
        exactSearchModel?.input,
        showingContinue,
        catalogSearchSuppressRestore,
        tvCatalogSearchEditing,
    ) {
        val request = pendingSearchDoneFocusRequest ?: return@LaunchedEffect
        if (catalogSearchSuppressRestore || tvCatalogSearchEditing) return@LaunchedEffect
        if (request.input != modelInput) {
            if (pendingSearchDoneFocusRequest?.requestId == request.requestId) {
                pendingSearchDoneFocusRequest = null
            }
            return@LaunchedEffect
        }
        val exact = exactSearchModel ?: return@LaunchedEffect
        if (exact.input != request.input) return@LaunchedEffect
        val count = if (showingContinue) {
            exact.model.continueWatching.size
        } else {
            exact.model.visible.size
        }
        if (count == 0 && pendingSearchDoneFocusRequest?.requestId == request.requestId) {
            pendingSearchDoneFocusRequest = null
        }
    }
    // Movies/Series Recent share the proven Home removal transaction: the screen owns the
    // captured key/order and survives grid disposal, while the shell owns the physical select
    // gesture guard. The success notice is posted only from the authoritative result callback.
    val onRemoveHistoryEntryRef = rememberUpdatedState(onRemoveHistoryEntry)
    val onActionNoticeRef = rememberUpdatedState(onActionNotice)
    val recentRemovalSessionActive = remember(destination) { mutableStateOf(true) }
    DisposableEffect(destination) {
        onDispose { recentRemovalSessionActive.value = false }
    }
    var pendingRecentEmptyFocus by remember(destination) { mutableStateOf<Long?>(null) }
    var nextRecentEmptyFocusRequestId by remember(destination) { mutableLongStateOf(0L) }
    var emptyRecentFocusRetry by remember(destination) { mutableIntStateOf(0) }
    val recentHistoryFocusRequesterCache =
        remember(destination) { mutableMapOf<String, FocusRequester>() }
    val recentHistoryFocusLock = remember(destination) { RecentRemovalFocusLock() }
    val recentRemovalController = remember(destination) {
        HomeHistoryRemovalController(
            removeHistory = { key, result -> onRemoveHistoryEntryRef.value(key, result) },
            onSuccessfulRemoval = { wasLastCard ->
                if (wasLastCard) {
                    emptyRecentFocusRetry = 0
                    nextRecentEmptyFocusRequestId += 1L
                    pendingRecentEmptyFocus = nextRecentEmptyFocusRequestId
                }
            },
            canPublishSuccess = { recentRemovalSessionActive.value },
            onSuccessNotice = { title ->
                onActionNoticeRef.value(
                    recentRemovalNotice(title),
                    Icons.Rounded.DeleteOutline,
                )
            },
        )
    }
    DisposableEffect(recentRemovalController) {
        onDispose { recentRemovalController.finish() }
    }
    LaunchedEffect(
        pendingRecentEmptyFocus,
        showingContinue,
        continueWatching.isEmpty(),
        state.selectedCategoryId,
        emptyRecentFocusRetry,
    ) {
        val requestId = pendingRecentEmptyFocus ?: return@LaunchedEffect
        if (!showingContinue || continueWatching.isNotEmpty()) return@LaunchedEffect
        withFrameNanos { }
        if (pendingRecentEmptyFocus != requestId) return@LaunchedEffect
        if (!isTv) {
            // Mobile has no TV category keyboard/focus owner. The authoritative empty presented
            // list is enough to close the removal transaction; clear the pending handoff before
            // a search-clear can reveal a later card.
            logRecentFocus("empty handoff mobile completion request=$requestId")
            categoryContentFocusRequest = null
            armedCategoryContentFocusRequestId = 0L
            pendingRecentEmptyFocus = null
            emptyRecentFocusRetry = 0
            recentHistoryFocusLock.clear()
            recentRemovalController.finish()
            return@LaunchedEffect
        }
        if (emptyRecentFocusRetry >= 3) {
            logRecentFocus("empty handoff failed request=$requestId retries=$emptyRecentFocusRetry")
            return@LaunchedEffect
        }
        // The selected Recent control remains in the existing category-focus owner after the
        // grid empties. Do not clear the transaction until that control reports actual focus.
        var focused = false
        for (attempt in 0 until 3) {
            categoryFocusRestoreController.requestFromSource()
            withFrameNanos { }
            if (categoryFocusRestoreController.focusedCategoryId == CONTINUE_CATEGORY_ID) {
                focused = true
                break
            }
        }
        if (focused) {
            logRecentFocus("empty handoff confirmed request=$requestId")
            categoryContentFocusRequest = null
            armedCategoryContentFocusRequestId = 0L
            pendingRecentEmptyFocus = null
            emptyRecentFocusRetry = 0
            recentHistoryFocusLock.clear()
            recentRemovalController.finish()
        } else {
            logRecentFocus(
                "empty handoff unconfirmed request=$requestId retry=$emptyRecentFocusRetry " +
                    "focusedCategory=${categoryFocusRestoreController.focusedCategoryId}",
            )
            if (emptyRecentFocusRetry < 3) emptyRecentFocusRetry += 1
        }
    }
    LaunchedEffect(moviesError, resultCount) {
        val visible = moviesError && resultCount > 0
        if (noticeWasVisible.value && !visible && noticeRetryFocused) {
            // Removal while Retry is focused restores an attached meaningful neighbor.
            withFrameNanos { }
            val restored = runCatching { refreshRequester.requestFocus() }.getOrDefault(false)
            if (!restored) categoryFocusRestoreController.requestFromSource()
        }
        noticeWasVisible.value = visible
    }
    val selectCategoryAndEnterContent: (String?) -> Unit = { categoryId ->
        pendingSearchDoneFocusRequest = null
        if (isTv) {
            nextCategoryContentFocusRequestId += 1L
            val categoryChanged = state.selectedCategoryId != categoryId
            armedCategoryContentFocusRequestId = 0L
            categoryContentFocusRequest = CategoryContentFocusRequest(
                categoryId = categoryId,
                requestId = nextCategoryContentFocusRequestId,
                focusFirstItem = categoryChanged,
            )
            if (categoryChanged) {
                navigationMemory.save(destination, itemKey = "", itemIndex = 0)
                onSelectCategory(categoryId)
            }
        } else {
            onSelectCategory(categoryId)
        }
    }
    val categoryContentFocusReady = categoryContentFocusRequest?.let { request ->
        request.categoryId == state.selectedCategoryId && keyedModel?.input == modelInput &&
            if (showingContinue) continueWatching.isNotEmpty() else visible.isNotEmpty()
    } == true
    LaunchedEffect(
        categoryContentFocusRequest,
        categoryContentFocusReady,
        keyedModel?.input,
        resultCount,
        state.loadingTypes,
        catalogSearchSuppressRestore,
    ) {
        val request = categoryContentFocusRequest ?: return@LaunchedEffect
        if (catalogSearchSuppressRestore || tvCatalogSearchEditing) return@LaunchedEffect
        val exactCategoryApplied = request.categoryId == state.selectedCategoryId && keyedModel?.input == modelInput
        if (categoryContentFocusReady && request.requestId != armedCategoryContentFocusRequestId) {
            withFrameNanos { }
            if (
                catalogSearchSuppressRestore ||
                tvCatalogSearchEditing ||
                categoryContentFocusRequest?.requestId != request.requestId
            ) {
                return@LaunchedEffect
            }
            armedCategoryContentFocusRequestId = request.requestId
        } else if (
            exactCategoryApplied &&
            resultCount == 0 &&
            type !in state.loadingTypes &&
            categoryContentFocusRequest?.requestId == request.requestId
        ) {
            categoryContentFocusRequest = null
            armedCategoryContentFocusRequestId = 0L
        }
    }
    LaunchedEffect(categoryManagement, hiddenCategoryIds, state.selectedCategoryId, catalog) {
        if (categoryManagement && isHiddenServerCategorySelection(state.selectedCategoryId, hiddenCategoryIds)) {
            navigationMemory.save(destination, itemKey = "", itemIndex = 0)
            onSelectCategory(null)
        }
    }
    LaunchedEffect(showCategoryManager) {
        if (!showCategoryManager && restoreManagerEntryFocus) {
            withFrameNanos { }
            runCatching { manageCategoriesRequester.requestFocus() }
            restoreManagerEntryFocus = false
        }
    }
    val adaptiveUi = LocalAdaptiveUi.current
    val tvSafeInsets = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
    }
    val useV6Catalog = true
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val catalogFamily = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTv, v6Metrics.hasFeatureData,
    )
    val catalogDesignPadDp = v6Metrics.unitDp * astraContentPaddingU(catalogFamily)
    val catalogSafeHorizontalDp = if (isTv) tvSafeInsets.horizontalDp else {
        maxOf(v6Metrics.insets.leftDp, v6Metrics.insets.rightDp)
    }
    val catalogSafeVerticalDp = if (isTv) tvSafeInsets.verticalDp else 0f
    val catalogHorizontalPadDp = astraAppliedInset(catalogDesignPadDp, catalogSafeHorizontalDp)
    val catalogTopPadDp = astraAppliedInset(v6Metrics.unitDp * 0.4f, catalogSafeVerticalDp)
    val catalogBottomPadDp = astraAppliedInset(v6Metrics.unitDp * 1.65f, catalogSafeVerticalDp)
    var catalogRootBoundsInWindow by remember { mutableStateOf(Rect.Zero) }
    val panePlan = v6LocalPanePlan(
        paneBoundsPx = v6Metrics.paneBoundsPx,
        rootBoundsPx = catalogRootBoundsInWindow,
        density = density.density,
        posture = v6Metrics.posture,
        hasSeparatingFeature = v6Metrics.hasSeparatingFeature,
        fallbackWidthDp = v6Metrics.usableWidthDp,
        fallbackHeightDp = v6Metrics.usableHeightDp,
    )
    val bookSplit = panePlan.mode == V6ScreenPaneMode.BOOK_SPLIT
    val tabletopStack = panePlan.mode == V6ScreenPaneMode.TABLETOP_STACK
    val singleLargestPane = panePlan.mode == V6ScreenPaneMode.SINGLE_LARGEST
    val paneConstrainedLayout = bookSplit || tabletopStack || singleLargestPane
    val categoryPaneMode = if (tabletopStack) {
        V6CategoryPaneMode.DRAWER
    } else {
        v6CategoryPaneMode(
            widthDp = v6Metrics.usableWidthDp,
            heightDp = v6Metrics.usableHeightDp,
            fontScale = v6Metrics.fontScale,
            isTelevision = isTv,
            hasBookSplit = bookSplit,
        )
    }
    val persistentCategoryPane = bookSplit ||
        (!tabletopStack && !singleLargestPane && categoryPaneMode == V6CategoryPaneMode.PERSISTENT)
    var compactCategoryDrawerOpen by remember(destination) { mutableStateOf(false) }
    val categoriesTriggerRequester = remember { FocusRequester() }
    val textMeasurer = rememberTextMeasurer()
    val paneTextStyle = LocalTextStyle.current
    // Reclaims the unnecessary physical-right page inset and internal pane gaps into the pane
    // itself (grid width/cards stay identical) and expands further only if measured built-in
    // labels/counts (both Medium and SemiBold weights) require more width.
    val measuredCategoryPaneMinWidthDp = remember(
        isTv,
        categoryAllLabel,
        categoryCounts,
        v6Metrics.unitDp,
        density,
        paneTextStyle,
        textMeasurer,
    ) {
        if (!isTv) {
            0f
        } else {
            val unit = v6Metrics.unitDp
            val labelMedium = paneTextStyle.copy(
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            val labelSelected = labelMedium.copy(fontWeight = FontWeight.SemiBold)
            val countStyle = labelMedium
            fun measureDp(text: String, style: androidx.compose.ui.text.TextStyle): Float = with(density) {
                textMeasurer.measure(
                    text = AnnotatedString(text),
                    style = style,
                    maxLines = 1,
                    softWrap = false,
                ).size.width.toDp().value
            }
            val builtInLabels = listOf(categoryAllLabel, "المفضلة", "متابعة المشاهدة")
            val builtInCounts = listOf(categoryCounts?.all, categoryCounts?.favorites, categoryCounts?.recent)
            val labelWidths = builtInLabels.map { label ->
                val isolated = v6BidiIsolate(label)
                v6CatalogBuiltInLabelWidthDp(
                    normalWidthDp = measureDp(isolated, labelMedium),
                    selectedWidthDp = measureDp(isolated, labelSelected),
                )
            }
            val countWidths = builtInCounts.map { count ->
                if (count == null) 0f else measureDp(v6BidiIsolate(formatCatalogCount(count)), countStyle)
            }
            val iconSizeDp = (unit * 1.55f).coerceIn(18f, 28f)
            val contentGapDp = unit * V6_CATALOG_PANE_ROW_CONTENT_GAP_U
            val rowPaddingDp = unit * V6_CATALOG_PANE_ROW_HORIZONTAL_PADDING_U
            val listPaddingDp = unit * V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U
            val paneEndGapDp = unit * V6_CATALOG_PANE_GAP_U
            v6CatalogCategoryPaneMinWidthDp(
                iconSizeDp = iconSizeDp,
                contentGapDp = contentGapDp,
                rowHorizontalPaddingDp = rowPaddingDp,
                listHorizontalPaddingDp = listPaddingDp,
                paneEndGapDp = paneEndGapDp,
                labelWidthsDp = labelWidths,
                countWidthsDp = countWidths,
            )
        }
    }
    val categoryPaneWidth = if (isTv) {
        maxOf(
            v6CatalogTvCategoryPaneWidthDp(
                screenWidthDp = adaptiveUi.screenWidthDp,
                screenHeightDp = adaptiveUi.screenHeightDp,
                unitDp = v6Metrics.unitDp,
            ),
            measuredCategoryPaneMinWidthDp,
        ).dp
    } else {
        (v6Metrics.unitDp * 15f).coerceAtLeast(150f).dp
    }
    LaunchedEffect(persistentCategoryPane) {
        if (persistentCategoryPane) compactCategoryDrawerOpen = false
    }
    BackHandler(enabled = compactCategoryDrawerOpen) {
        compactCategoryDrawerOpen = false
        runCatching { categoriesTriggerRequester.requestFocus() }
    }
    val headerIsTv = isTv && !paneConstrainedLayout
    val catalogContent: @Composable (Boolean) -> Unit = { paneConstrained ->
        Box(Modifier.fillMaxSize()) {
                    if (model == null && moviesOfflineEmpty) {
                MoviesOfflineEmptyState(
                    onRetry = onRefresh,
                    modifier = Modifier.align(Alignment.Center),
                    title = moviesErrorCopy.title,
                    body = moviesErrorCopy.body,
                    networkFailure = moviesOfflineError,
                    showRetry = state.catalogFailures[type]?.retryable ?: state.errorRetryable,
                )
            } else if (model == null) {
                LoadingRing(label = "جاري تجهيز $title…", modifier = Modifier.align(Alignment.Center))
            } else if (showingContinue && continueWatching.isNotEmpty()) {
                BoxedHistoryGrid(
                    destination = destination,
                    entries = continueWatching,
                    isTv = isTv,
                    navigationMemory = navigationMemory,
                    onOpen = onOpenHistory,
                    removalController = recentRemovalController,
                    focusRequesterCache = recentHistoryFocusRequesterCache,
                    focusLock = recentHistoryFocusLock,
                    onRemoteRemovalStarted = onRecentRemovalStarted,
                    onCategoryEntryFocusApplied = clearCompletedCategoryFocus,
                    focusFirstItemRequestId = categoryContentFocusRequest
                        ?.takeIf { categoryContentFocusReady && it.focusFirstItem }
                        ?.requestId
                        ?: 0L,
                    focusContentRequestId = categoryContentFocusRequest
                        ?.takeIf { categoryContentFocusReady }
                        ?.requestId
                        ?: 0L,
                    onMoveToCategories = categoryFocusRestoreController::requestFromSource,
                    seriesCards = destination == MainDestination.SERIES,
                    v6PaneConstrained = paneConstrainedLayout,
                    searchEditing = isTv && tvCatalogSearchEditing,
                    searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L,
                    searchDoneFocusKey = activeSearchDoneFocusKey,
                    onSearchDoneFocusApplied = clearCompletedSearchDoneFocus,
                )
            } else if (showingContinue) {
                if (moviesOfflineEmpty) {
                    MoviesOfflineEmptyState(
                    onRetry = onRefresh,
                    modifier = Modifier.align(Alignment.Center),
                    title = moviesErrorCopy.title,
                    body = moviesErrorCopy.body,
                    networkFailure = moviesOfflineError,
                    showRetry = state.catalogFailures[type]?.retryable ?: state.errorRetryable,
                )
                } else {
                    EmptyState("لا توجد عناصر في متابعة المشاهدة — $title")
                }
            } else if (catalog == null && type in state.loadingTypes) {
                LoadingRing(label = "جاري تحميل $title…", modifier = Modifier.align(Alignment.Center))
            } else if (visible.isEmpty()) {
                if (moviesOfflineEmpty) {
                    MoviesOfflineEmptyState(
                    onRetry = onRefresh,
                    modifier = Modifier.align(Alignment.Center),
                    title = moviesErrorCopy.title,
                    body = moviesErrorCopy.body,
                    networkFailure = moviesOfflineError,
                    showRetry = state.catalogFailures[type]?.retryable ?: state.errorRetryable,
                )
                } else {
                    EmptyState("لا توجد نتائج مطابقة")
                }
            } else if (isTv) {
                TvCatalogGrid(
                    content = visible,
                    contentKeys = model.contentKeys,
                    contentKeyIndex = model.contentKeyIndex,
                    destination = destination,
                    navigationMemory = navigationMemory,
                    isFavorite = isFavorite,
                    onOpen = onOpen,
                    onToggleFavorite = onToggleFavorite,
                    restoreFocusedCard = !catalogSearchSuppressRestore && (
                        categoryContentFocusRequest?.let { request ->
                            armedCategoryContentFocusRequestId == request.requestId
                        } ?: state.searchQuery.isBlank()
                    ),
                    restoreFocusedCardRequestId = categoryContentFocusRequest
                        ?.takeIf {
                            armedCategoryContentFocusRequestId == it.requestId &&
                                !catalogSearchSuppressRestore
                        }
                        ?.requestId
                        ?: 0L,
                    onRestoreFocusApplied = clearCompletedCategoryFocus,
                    searchEditing = isTv && tvCatalogSearchEditing,
                    searchDoneFocusRequestId = activeSearchDoneRequest?.requestId ?: 0L,
                    searchDoneFocusKey = activeSearchDoneFocusKey,
                    onSearchDoneFocusApplied = clearCompletedSearchDoneFocus,
                    onMoveToCategories = categoryFocusRestoreController::requestFromSource,
                    v6PaneConstrained = paneConstrained,
                )
            } else {
                ContentGrid(
                    visible, false, destination, navigationMemory, isFavorite, onOpen, onToggleFavorite,
                    restoreFocusedCard = state.searchQuery.isBlank(),
                    preparedContentKeys = model.contentKeys,
                    preparedContentKeyIndex = model.contentKeyIndex,
                    v6PaneConstrained = paneConstrained,
                    restoreSuppressed = catalogSearchSuppressRestore,
                )
            }
        }
    }
    val openCategoryManager: (() -> Unit)? = if (categoryManagement) {
        {
            managerScope = if (seriesCategoryManagement) {
                context.seriesCategoryStateScope()
            } else {
                context.movieCategoryStateScope()
            }
            restoreManagerEntryFocus = true
            showCategoryManager = true
        }
    } else null
    val headerBlock: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth()) {
            V6CatalogHeader(
                title = title,
                resultsLabel = selectedCategoryLabel,
                resultCount = resultCount,
                query = state.searchQuery,
                onSearch = onCatalogSearchQueryChange,
                searchExpanded = catalogSearchExpanded,
                onSearchExpandedChange = onCatalogSearchExpandedChange,
                searchEditing = tvCatalogSearchEditing,
                onSearchEditingChange = onCatalogSearchEditingChange,
                onSearchDone = finishCatalogSearchEditing,
                onRefresh = onRefresh,
                isTv = headerIsTv,
                refreshRequester = refreshRequester.takeIf { categoryManagement },
                countUnit = catalogCountUnit(type),
                onOpenCategories = if (!persistentCategoryPane) {
                    { compactCategoryDrawerOpen = !compactCategoryDrawerOpen }
                } else {
                    null
                },
                categoriesOpen = compactCategoryDrawerOpen,
                categoriesRequester = categoriesTriggerRequester,
                downOverrideRequester = noticeRetryRequester.takeIf { moviesError && resultCount > 0 },
                onMoveToCategories = categoryFocusRestoreController::requestFromSource,
            )
            if (moviesError && resultCount > 0) {
                Spacer(Modifier.height(10.dp))
                MoviesErrorNotice(
                    title = moviesErrorCopy.title,
                    body = moviesErrorCopy.body,
                    onRetry = onRefresh,
                    isTv = isTv,
                    networkFailure = moviesOfflineError,
                    showRetry = state.catalogFailures[type]?.retryable ?: state.errorRetryable,
                    retryRequester = noticeRetryRequester,
                    onRetryFocusChanged = { noticeRetryFocused = it },
                    onRetryUp = { runCatching { refreshRequester.requestFocus() }.getOrDefault(false) },
                    onRetryDown = { categoryFocusRestoreController.requestFromSource() },
                )
            }
            val headerContentGapDp = if (catalogSearchExpanded) {
                v6CatalogSearchFieldToGridGapDp(v6Metrics.unitDp)
            } else {
                v6Metrics.unitDp * V6_CATALOG_CONTENT_TOP_GAP_U
            }
            Spacer(Modifier.height(headerContentGapDp.dp))
        }
    }
    val categoryPane: @Composable (Modifier, (String?) -> Unit) -> Unit = { modifier, onSelect ->
        V6CategoryPane(
            serverCategories = visibleServerCategories,
            selectedId = state.selectedCategoryId,
            onSelect = onSelect,
            isTv = isTv,
            focusRestoreController = categoryFocusRestoreController,
            initialAllFocusRequester = initialAllFocusRequester,
            initialAllFocusPending = initialAllFocusPending,
            noticeRetryRequester = noticeRetryRequester.takeIf { moviesError && resultCount > 0 },
            modifier = modifier,
            allLabel = categoryAllLabel,
            counts = categoryCounts,
            showHeader = true,
            onManageCategories = openCategoryManager,
            manageCategoriesRequester = manageCategoriesRequester.takeIf { categoryManagement },
        )
    }
    val drawerOverlay: @Composable () -> Unit = {
        val unit = v6Metrics.unitDp
        val closeDrawer: () -> Unit = {
            compactCategoryDrawerOpen = false
            runCatching { categoriesTriggerRequester.requestFocus() }
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = AbsoluteAlignment.CenterRight,
        ) {
            // Sibling backdrop: physical taps outside the sheet dismiss it without making the sheet
            // subtree descendants of a merging clickable semantics node.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA8030303))
                    .pointerInput(Unit) { detectTapGestures { closeDrawer() } },
            )
            val sheetShape = RoundedCornerShape((unit * 1.85f).coerceIn(12f, 30f).dp)
            val preferredWidth = if (catalogFamily == AstraDeviceFamily.PHONE_FLAT) unit * 30f else unit * 27f
            val sheetWidth = if (catalogFamily == AstraDeviceFamily.PHONE) {
                (maxWidth - (unit * 0.65f * 2f).dp).coerceAtLeast(160.dp)
            } else {
                minOf(maxWidth - (unit * 0.65f * 2f).dp, preferredWidth.dp)
            }
            Column(
                modifier = Modifier
                    .padding((unit * 0.65f).dp)
                    .width(sheetWidth.coerceAtLeast(160.dp))
                    .fillMaxHeight()
                    .clip(sheetShape)
                    .background(v6.sheet)
                    .border(1.dp, v6.rule, sheetShape)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(
                        horizontal = (unit * 0.95f).coerceIn(12f, 22f).dp,
                        vertical = (unit * 0.85f).coerceIn(10f, 20f).dp,
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (unit * 3.3f).coerceIn(46f, 64f).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "اختيار الفئة",
                        color = v6.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (openCategoryManager != null) {
                        Spacer(Modifier.width((unit * 0.42f).coerceIn(4f, 10f).dp))
                        V6ShellGlyphButton(
                            painterRes = R.drawable.v6_header_ic_arrange,
                            label = "ادارة الفئات",
                            selected = false,
                            onClick = openCategoryManager,
                            modifier = Modifier.focusRequester(manageCategoriesRequester),
                            visualSizeDp = v6CatalogLocalControlSizeDp(unit),
                            touchMinimum = true,
                            isTelevision = isTv,
                            headerUtility = true,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    V6ShellGlyphButton(
                        painterRes = R.drawable.v6_header_ic_close,
                        label = "اغلاق",
                        selected = false,
                        onClick = closeDrawer,
                        visualSizeDp = v6CatalogLocalControlSizeDp(unit),
                        touchMinimum = true,
                        isTelevision = isTv,
                        headerUtility = true,
                    )
                }
                V6CategoryPane(
                    serverCategories = visibleServerCategories,
                    selectedId = state.selectedCategoryId,
                    onSelect = { categoryId ->
                        compactCategoryDrawerOpen = false
                        selectCategoryAndEnterContent(categoryId)
                    },
                    isTv = isTv,
                    focusRestoreController = categoryFocusRestoreController,
                    initialAllFocusRequester = initialAllFocusRequester,
                    initialAllFocusPending = initialAllFocusPending,
                    noticeRetryRequester = noticeRetryRequester.takeIf { moviesError && resultCount > 0 },
                    modifier = Modifier.fillMaxSize(),
                    requestInitialFocus = true,
                    allLabel = categoryAllLabel,
                    counts = categoryCounts,
                    showHeader = false,
                )
            }
        }
    }
    val rootModifier = Modifier
        .fillMaxSize()
        .background(v6.canvas)
        .onGloballyPositioned { coordinates ->
            val bounds = coordinates.boundsInWindow()
            if (bounds != catalogRootBoundsInWindow) catalogRootBoundsInWindow = bounds
        }
    Box(rootModifier, contentAlignment = AbsoluteAlignment.TopLeft) {
        when {
            bookSplit -> {
                val right = panePlan.primary
                val left = panePlan.secondary ?: panePlan.primary
                Box(
                    Modifier
                        .absoluteOffset(right.leftDp.dp, right.topDp.dp)
                        .size(right.widthDp.dp, right.heightDp.dp)
                        .padding((v6Metrics.unitDp * 0.35f).dp),
                ) {
                    categoryPane(Modifier.fillMaxSize()) { categoryId ->
                        selectCategoryAndEnterContent(categoryId)
                    }
                }
                Box(
                    Modifier
                        .absoluteOffset(left.leftDp.dp, left.topDp.dp)
                        .size(left.widthDp.dp, left.heightDp.dp)
                        .padding(horizontal = (v6Metrics.unitDp * 0.55f).dp),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        headerBlock()
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            catalogContent(true)
                        }
                    }
                }
            }
            tabletopStack || singleLargestPane -> {
                val lower = panePlan.primary
                if (tabletopStack) {
                    panePlan.secondary?.let { upper ->
                        Box(
                            Modifier
                                .absoluteOffset(upper.leftDp.dp, upper.topDp.dp)
                                .size(upper.widthDp.dp, upper.heightDp.dp),
                        ) {
                            V6PaneContextSurface(title = title, isTv = isTv)
                        }
                    }
                }
                Box(
                    Modifier
                        .absoluteOffset(lower.leftDp.dp, lower.topDp.dp)
                        .size(lower.widthDp.dp, lower.heightDp.dp),
                ) {
                    Column(Modifier.fillMaxSize().padding(horizontal = (v6Metrics.unitDp * 0.55f).dp)) {
                        headerBlock()
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            catalogContent(true)
                        }
                    }
                }
            }
            else -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(
                            // RTL start is the physical right: reclaim unnecessary design inset
                            // there to the genuine TV safe inset; keep the physical-left gutter.
                            start = (if (isTv) catalogSafeHorizontalDp else catalogHorizontalPadDp).dp,
                            end = catalogHorizontalPadDp.dp,
                            top = catalogTopPadDp.dp,
                            bottom = catalogBottomPadDp.dp,
                        ),
                ) {
                    if (persistentCategoryPane) {
                        Row(Modifier.weight(1f).fillMaxWidth()) {
                            Box(
                                Modifier
                                    .width(categoryPaneWidth)
                                    .fillMaxHeight()
                                    .padding(end = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp),
                            ) {
                                categoryPane(Modifier.fillMaxSize()) { categoryId ->
                                    selectCategoryAndEnterContent(categoryId)
                                }
                            }
                            Box(
                                Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(v6.utility),
                            )
                            Column(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(start = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp),
                            ) {
                                headerBlock()
                                Box(Modifier.weight(1f).fillMaxWidth()) {
                                    catalogContent(false)
                                }
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            headerBlock()
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                catalogContent(false)
                            }
                        }
                    }
                }
            }
        }
        if (compactCategoryDrawerOpen) {
            drawerOverlay()
        }
        if (categoryManagement && showCategoryManager) {
            CategoryManagerDialog(
                categories = serverCategories,
                hiddenIds = hiddenCategoryIds,
                onToggle = toggleCategoryVisibility,
                onDismiss = {
                    showCategoryManager = false
                    managerScope = null
                },
                title = "ادارة الفئات",
                emptyText = "لا توجد فئات",
                liveStyle = true,
                onCommitOrder = { ids ->
                    committedOrderIds = ids
                    if (seriesCategoryManagement) {
                        context.saveSeriesCommittedCategoryOrderIds(managerScope, ids)
                    } else {
                        context.saveMovieCommittedCategoryOrderIds(managerScope, ids)
                    }
                },
                centeredTvPanel = isTv,
            )
        }
    }
}

@Composable
private fun V6PaneContextSurface(title: String, isTv: Boolean) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(v6.underlay)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TvFittedBrandMark(
                Modifier.size((metrics.unitDp * 4.9f).coerceIn(36f, 72f).dp),
            )
            Text(
                text = v6BidiIsolate(v6DisplayTitle(title)),
                color = v6.label,
                fontSize = if (isTv) 20.sp else 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
            )
        }
    }
}

/** Shared measured row height so the results header and «الفئات» pane header align vertically. */
internal fun v6CatalogHeaderMinHeightDp(unitDp: Float): Dp =
    (unitDp.coerceAtLeast(1f) * 3.35f).coerceIn(40f, 64f).dp

/** Shared compact-catalog vertical gap between a header row and its first card/category row. */
internal const val V6_CATALOG_CONTENT_TOP_GAP_U = 0.70f

/** Shared visual dimension of the three local catalog controls (Search, Refresh, Management). */
internal fun v6CatalogLocalControlSizeDp(unitDp: Float): Dp =
    (unitDp.coerceAtLeast(1f) * 2.2f).coerceIn(30f, 46f).dp

/** Outer touch target reserved for one local catalog control before title allocation. */
internal fun v6CatalogLocalControlOuterSizeDp(unitDp: Float, isTv: Boolean): Dp {
    val visual = v6CatalogLocalControlSizeDp(unitDp)
    return maxOf(visual, if (isTv) 40.dp else 48.dp)
}

/** English-digit, thousands-separated catalog counts. */
internal fun formatCatalogCount(count: Int): String =
    String.format(Locale.US, "%,d", count.coerceAtLeast(0))

internal const val V6_CATALOG_TV_DESIGN_INSET_U = 3.25f
internal const val V6_CATALOG_TV_PANE_BASE_WIDTH_U = 17f
internal const val V6_CATALOG_PANE_GAP_U = 0.55f
internal const val V6_CATALOG_LEGACY_COLUMN_START_GAP_U = 1.15f
internal const val V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U = 0.25f
internal const val V6_CATALOG_PANE_ROW_HORIZONTAL_PADDING_U = V6_CATEGORY_ROW_HORIZONTAL_PADDING_U
internal const val V6_CATALOG_PANE_ROW_CONTENT_GAP_U = V6_CATEGORY_ROW_CONTENT_GAP_U
/** Category pane header content aligns with the row label / count column inner edge. */
internal const val V6_CATALOG_PANE_HEADER_INSET_U =
    V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U + V6_CATALOG_PANE_ROW_HORIZONTAL_PADDING_U
/** Expanded catalog search keeps the existing grid vertical spacing before the first row. */
internal fun v6CatalogSearchFieldToGridGapDp(unitDp: Float): Float =
    v6CatalogGridVerticalSpacingDp(unitDp)

/**
 * TV category-pane width that reclaims the physical-right design inset down to the genuine safe
 * inset and the wasted internal divider gaps, transferring that space into the pane itself so the
 * results grid/card geometry and four-column reference stay unchanged.
 */
internal fun v6CatalogTvCategoryPaneWidthDp(
    screenWidthDp: Int,
    screenHeightDp: Int,
    unitDp: Float,
): Float {
    val unit = unitDp.coerceAtLeast(1f)
    val safe = tvPageSafeInsets(screenWidthDp, screenHeightDp).horizontalDp
    val designInset = unit * V6_CATALOG_TV_DESIGN_INSET_U
    val reclaimedOuter = (designInset - safe).coerceAtLeast(0f)
    // Only the external column-start gap (legacy 1.15U -> 0.55U) changes the right-side
    // footprint; the pane's own end padding shrinks inside the pane and frees label space.
    val reclaimedColumnGap = (unit * (V6_CATALOG_LEGACY_COLUMN_START_GAP_U - V6_CATALOG_PANE_GAP_U))
        .coerceAtLeast(0f)
    return unit * V6_CATALOG_TV_PANE_BASE_WIDTH_U + reclaimedOuter + reclaimedColumnGap
}

/** Selected SemiBold and normal Medium built-in label widths both feed the measured slot. */
internal fun v6CatalogBuiltInLabelWidthDp(normalWidthDp: Float, selectedWidthDp: Float): Float =
    maxOf(normalWidthDp, selectedWidthDp).coerceAtLeast(0f)

/** Minimum pane width that fits the measured built-in row (label in both weights + actual count). */
internal fun v6CatalogCategoryPaneMinWidthDp(
    iconSizeDp: Float,
    contentGapDp: Float,
    rowHorizontalPaddingDp: Float,
    listHorizontalPaddingDp: Float,
    paneEndGapDp: Float,
    labelWidthsDp: List<Float>,
    countWidthsDp: List<Float>,
): Float {
    if (labelWidthsDp.isEmpty() || labelWidthsDp.size != countWidthsDp.size) return 0f
    val widestRow = labelWidthsDp.indices.maxOf { i ->
        iconSizeDp + contentGapDp + labelWidthsDp[i].coerceAtLeast(0f) +
            contentGapDp + countWidthsDp[i].coerceAtLeast(0f) +
            rowHorizontalPaddingDp * 2f
    }
    return paneEndGapDp + listHorizontalPaddingDp * 2f + widestRow
}

internal enum class V6CatalogTitleLayout {
    INLINE,
    COUNT_SECOND_LINE,
    WRAP_TITLE_WITH_COUNT_BELOW,
    STACKED_TOOLS_BELOW,
}

/**
 * Measured visual width reserved for the compact category trigger: accepted list glyph,
 * icon-to-label gap and horizontal text padding from the pre-r04j control.
 */
internal fun v6CatalogCategoryTriggerChromeWidthDp(unitDp: Float): Float {
    val unit = unitDp.coerceAtLeast(1f)
    val icon = (unit * 1.25f).coerceIn(16f, 24f)
    val gap = unit * 0.55f
    val horizontalPadding = (unit * 0.85f).coerceIn(12f, 20f)
    return icon + gap + horizontalPadding * 2f
}

/** Heading width fed to layout selection; includes measured trigger chrome when present. */
internal fun v6CatalogHeadingMeasuredWidthDp(
    textWidthDp: Float,
    hasCategoryTrigger: Boolean,
    unitDp: Float,
): Float = textWidthDp.coerceAtLeast(0f) +
    if (hasCategoryTrigger) v6CatalogCategoryTriggerChromeWidthDp(unitDp) else 0f

/** Pure measured layout choice shared by the header implementation and JVM regressions. */
internal fun v6CatalogTitleLayout(
    availableWidthDp: Float,
    toolsWidthDp: Float,
    toolsGapDp: Float,
    headingOneLineWidthDp: Float,
    countWidthDp: Float,
    countGapDp: Float,
    headingMinWordWidthDp: Float,
): V6CatalogTitleLayout {
    val titleArea = (availableWidthDp - toolsWidthDp - toolsGapDp).coerceAtLeast(0f)
    val tolerance = 0.5f
    val headingFitsOneLine = headingOneLineWidthDp <= titleArea + tolerance
    if (
        headingFitsOneLine &&
        headingOneLineWidthDp + countGapDp + countWidthDp <= titleArea + tolerance
    ) {
        return V6CatalogTitleLayout.INLINE
    }
    if (headingFitsOneLine) return V6CatalogTitleLayout.COUNT_SECOND_LINE
    if (headingMinWordWidthDp <= titleArea + tolerance) {
        return V6CatalogTitleLayout.WRAP_TITLE_WITH_COUNT_BELOW
    }
    return if (headingMinWordWidthDp <= availableWidthDp + tolerance) {
        V6CatalogTitleLayout.STACKED_TOOLS_BELOW
    } else {
        V6CatalogTitleLayout.WRAP_TITLE_WITH_COUNT_BELOW
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun V6CatalogHeader(
    title: String,
    resultsLabel: String,
    resultCount: Int,
    query: String,
    onSearch: (String) -> Unit,
    searchExpanded: Boolean,
    onSearchExpandedChange: (Boolean) -> Unit,
    searchEditing: Boolean,
    onSearchEditingChange: (Boolean) -> Unit,
    onSearchDone: () -> Unit,
    onRefresh: () -> Unit,
    isTv: Boolean,
    refreshRequester: FocusRequester?,
    countUnit: String,
    onOpenCategories: (() -> Unit)?,
    categoriesOpen: Boolean,
    categoriesRequester: FocusRequester? = null,
    downOverrideRequester: FocusRequester?,
    onMoveToCategories: (() -> Boolean)?,
    tvLiveAstra: Boolean = false,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val unit = metrics.unitDp
    val liveAstraHeader = tvLiveAstra && isTv
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val keyboardController = LocalSoftwareKeyboardController.current
    val windowInfo = LocalWindowInfo.current
    var restoreSearchFocus by remember { mutableStateOf(false) }
    var backSequenceConsumed by remember { mutableStateOf(false) }
    var searchFieldHadFocus by remember { mutableStateOf(false) }
    val searchTriggerRequester = remember { FocusRequester() }
    val searchFieldRequester = remember { FocusRequester() }
    var pickCategoryFocused by remember { mutableStateOf(false) }
    val pickShowFocused = pickCategoryFocused && adaptiveUi.showFocusHighlights
    val pickShape = RoundedCornerShape((unit * 1.0f).coerceIn(12f, 20f).dp)
    val headingFontSize = when {
        liveAstraHeader -> (unit * 1.72f).sp
        isTv -> 17.sp
        else -> MOBILE_SECTION_TITLE_SIZE
    }
    val countFontSize = when {
        liveAstraHeader -> (unit * 0.86f).sp
        isTv -> 13.sp
        else -> MOBILE_SECTION_COUNT_SIZE
    }
    val headingWeight = if (liveAstraHeader) FontWeight.SemiBold else FontWeight.Bold
    val countWeight = if (liveAstraHeader) FontWeight.Normal else FontWeight.Medium
    val headingStyle = LocalTextStyle.current.copy(
        fontSize = headingFontSize,
        fontWeight = headingWeight,
    )
    val countStyle = LocalTextStyle.current.copy(
        fontSize = countFontSize,
        fontWeight = countWeight,
    )
    val headingText = resultsLabel
    val countText = v6BidiIsolate("${formatCatalogCount(resultCount)} $countUnit")
    val toolSize = if (liveAstraHeader) (unit * 2.95f).dp else v6CatalogLocalControlSizeDp(unit)
    val toolOuterSize = if (liveAstraHeader) toolSize else v6CatalogLocalControlOuterSizeDp(unit, isTv)
    val toolGap = if (liveAstraHeader) (unit * 1.0f).dp else (unit * 0.42f).dp
    val titleToolsGap = (unit * 0.55f).coerceIn(4f, 12f).dp
    val countGap = (if (liveAstraHeader) unit * 1.0f else unit * 0.85f).dp
    val headerHorizontalPadding = if (liveAstraHeader) (unit * LIVE_TV_ASTRA_HEADER_PADDING_U).dp else 0.dp
    val headerMinHeight = if (liveAstraHeader) {
        (unit * LIVE_TV_ASTRA_HEADER_MIN_HEIGHT_U).dp
    } else {
        v6CatalogHeaderMinHeightDp(unit)
    }
    val hasCategoryTrigger = onOpenCategories != null
    val triggerIconSizeDp = (unit * 1.25f).coerceIn(16f, 24f)
    val triggerIconGapDp = unit * 0.55f
    val triggerPaddingHDp = (unit * 0.85f).coerceIn(12f, 20f)
    val triggerPaddingVDp = (unit * 0.5f).coerceIn(7f, 12f)
    val triggerMinHeightDp = (unit * 3.1f).coerceIn(48f, 60f)

    LaunchedEffect(searchExpanded) {
        if (searchExpanded) {
            withFrameNanos { }
            if (searchExpanded) runCatching { searchFieldRequester.requestFocus() }
        } else {
            backSequenceConsumed = false
            searchFieldHadFocus = false
            if (restoreSearchFocus) {
                restoreSearchFocus = false
                withFrameNanos { }
                if (!searchExpanded) runCatching { searchTriggerRequester.requestFocus() }
            }
        }
    }
    BackHandler(enabled = searchExpanded) {
        if (isTv && searchEditing) {
            // First Back ends editing only; query, field and results stay in place without
            // activating or dismissing the page.
            onSearchEditingChange(false)
            keyboardController?.hide()
        } else {
            onSearchExpandedChange(false)
            onSearchEditingChange(false)
            restoreSearchFocus = true
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (isTv && onMoveToCategories != null && !searchEditing) {
                    Modifier.onPreviewKeyEvent { event ->
                        val downPressed = event.type == KeyEventType.KeyDown &&
                            event.key == Key.DirectionDown
                        if (!downPressed) {
                            false
                        } else {
                            downOverrideRequester?.let { requester ->
                                runCatching { requester.requestFocus() }.getOrDefault(false)
                            } ?: onMoveToCategories()
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .then(if (liveAstraHeader) Modifier.padding(horizontal = headerHorizontalPadding) else Modifier),
        ) {
            val availableWidthDp = maxWidth.value.coerceAtLeast(0f)
            val headingRawOneLineWidthDp = with(density) {
                textMeasurer.measure(
                    text = AnnotatedString(headingText),
                    style = headingStyle,
                    maxLines = 1,
                    softWrap = false,
                ).size.width.toDp().value
            }
            val countWidthDp = with(density) {
                textMeasurer.measure(
                    text = AnnotatedString(countText),
                    style = countStyle,
                    maxLines = 1,
                    softWrap = false,
                ).size.width.toDp().value
            }
            val headingRawMinWordWidthDp = headingText
                .trim()
                .split(Regex("\\s+"))
                .filter(String::isNotEmpty)
                .maxOfOrNull { word ->
                    with(density) {
                        textMeasurer.measure(
                            text = AnnotatedString(word),
                            style = headingStyle,
                            maxLines = 1,
                            softWrap = false,
                        ).size.width.toDp().value
                    }
                } ?: headingRawOneLineWidthDp
            val headingOneLineWidthDp = v6CatalogHeadingMeasuredWidthDp(
                headingRawOneLineWidthDp,
                hasCategoryTrigger,
                unit,
            )
            val headingMinWordWidthDp = v6CatalogHeadingMeasuredWidthDp(
                headingRawMinWordWidthDp,
                hasCategoryTrigger,
                unit,
            )
            val toolsWidthDp = with(density) {
                (toolOuterSize * 2 + toolGap).toPx().toDp().value
            }
            val layoutMode = v6CatalogTitleLayout(
                availableWidthDp = availableWidthDp,
                toolsWidthDp = toolsWidthDp,
                toolsGapDp = titleToolsGap.value,
                headingOneLineWidthDp = headingOneLineWidthDp,
                countWidthDp = countWidthDp,
                countGapDp = countGap.value,
                headingMinWordWidthDp = headingMinWordWidthDp,
            )
            val inlineCountTopPaddingDp = if (
                hasCategoryTrigger && layoutMode == V6CatalogTitleLayout.INLINE
            ) {
                val headingMeasure = textMeasurer.measure(
                    text = AnnotatedString(headingText),
                    style = headingStyle,
                    maxLines = 1,
                    softWrap = false,
                )
                val countMeasure = textMeasurer.measure(
                    text = AnnotatedString(countText),
                    style = countStyle,
                    maxLines = 1,
                    softWrap = false,
                )
                val headingHeightDp = with(density) { headingMeasure.size.height.toDp().value }
                val headingBaselineDp = with(density) { headingMeasure.firstBaseline.toDp().value }
                val countBaselineDp = with(density) { countMeasure.firstBaseline.toDp().value }
                val triggerContentHeightDp = maxOf(
                    headingHeightDp,
                    (triggerMinHeightDp - triggerPaddingVDp * 2f).coerceAtLeast(0f),
                )
                val headingTopDp = triggerPaddingVDp +
                    (triggerContentHeightDp - headingHeightDp) / 2f
                (headingTopDp + headingBaselineDp - countBaselineDp).coerceAtLeast(0f)
            } else {
                0f
            }

            @Composable
            fun HeaderTools() {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(toolGap),
                ) {
                    // RTL row order: Refresh sits beside the title block, Search is far physical left.
                    V6ShellGlyphButton(
                        painterRes = R.drawable.v6_header_ic_repeat,
                        label = "تحديث المحتويات",
                        selected = false,
                        onClick = onRefresh,
                        modifier = (if (refreshRequester != null) {
                            Modifier.focusRequester(refreshRequester)
                        } else {
                            Modifier
                        }).testTag("v6-catalog-refresh"),
                        visualSizeDp = toolSize,
                        touchMinimum = !isTv,
                        isTelevision = adaptiveUi.isTelevision,
                        headerUtility = true,
                        outerSizeOverride = if (liveAstraHeader) toolSize else null,
                    )
                    V6ShellGlyphButton(
                        painterRes = if (searchExpanded) {
                            R.drawable.v6_header_ic_close
                        } else {
                            R.drawable.v6_header_ic_search
                        },
                        label = if (searchExpanded) "اغلاق البحث" else "بحث في هذا القسم",
                        selected = searchExpanded,
                        onClick = {
                            if (searchExpanded) {
                                keyboardController?.hide()
                                onSearchExpandedChange(false)
                                onSearchEditingChange(false)
                                restoreSearchFocus = true
                            } else {
                                onSearchExpandedChange(true)
                                if (isTv) onSearchEditingChange(true)
                            }
                        },
                        modifier = Modifier
                            .focusRequester(searchTriggerRequester)
                            .testTag("v6-catalog-search"),
                        visualSizeDp = toolSize,
                        touchMinimum = !isTv,
                        isTelevision = adaptiveUi.isTelevision,
                        headerUtility = true,
                        outerSizeOverride = if (liveAstraHeader) toolSize else null,
                    )
                }
            }

            @Composable
            fun CategoryHeading(modifier: Modifier = Modifier, expand: Boolean = false) {
                if (onOpenCategories != null) {
                    Row(
                        modifier = Modifier
                            .testTag("v6-catalog-category-trigger")
                            .clip(pickShape)
                            .background(v6.utility)
                            .v6FocusEdge(pickShape, pickShowFocused, unit, adaptiveUi.isTelevision)
                            .border(
                                width = if (pickShowFocused) 0.dp else 1.dp,
                                color = if (pickShowFocused) Color.Transparent else v6.rule,
                                shape = pickShape,
                            )
                            .then(
                                if (categoriesRequester != null) {
                                    Modifier.focusRequester(categoriesRequester)
                                } else Modifier,
                            )
                            .onFocusChanged { pickCategoryFocused = it.isFocused }
                            .clickable(role = Role.Button, onClick = onOpenCategories)
                            .semantics {
                                contentDescription = resultsLabel
                                stateDescription = if (categoriesOpen) "مفتوحة" else "مغلقة"
                            }
                            .heightIn(min = triggerMinHeightDp.dp)
                            .padding(
                                horizontal = triggerPaddingHDp.dp,
                                vertical = triggerPaddingVDp.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(triggerIconGapDp.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.v6_ic_list),
                            contentDescription = null,
                            tint = if (categoriesOpen) v6.action else v6.secondary,
                            modifier = Modifier.size(triggerIconSizeDp.dp),
                        )
                        Text(
                            text = v6BidiIsolate(headingText),
                            color = v6.text,
                            fontSize = headingFontSize,
                            fontWeight = headingWeight,
                            maxLines = Int.MAX_VALUE,
                            softWrap = true,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.testTag("v6-catalog-result-heading"),
                        )
                    }
                } else {
                    Text(
                        text = v6BidiIsolate(headingText),
                        color = v6.text,
                        fontSize = headingFontSize,
                        fontWeight = headingWeight,
                        maxLines = Int.MAX_VALUE,
                        softWrap = true,
                        textAlign = TextAlign.Start,
                        modifier = (if (expand) Modifier.fillMaxWidth() else modifier)
                            .testTag("v6-catalog-result-heading"),
                    )
                }
            }

            @Composable
            fun CountText(modifier: Modifier = Modifier) {
                Text(
                    text = countText,
                    color = v6.secondary,
                    fontSize = countFontSize,
                    fontWeight = countWeight,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Start,
                    modifier = modifier.testTag("v6-catalog-result-count"),
                )
            }

            if (layoutMode == V6CatalogTitleLayout.STACKED_TOOLS_BELOW) {
                Column(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("v6-catalog-header-row"),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        CategoryHeading(expand = !hasCategoryTrigger)
                        Spacer(Modifier.height((unit * 0.15f).dp))
                        CountText(Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height((unit * 0.35f).coerceIn(4f, 8f).dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        HeaderTools()
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("v6-catalog-header-row")
                        .heightIn(min = headerMinHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        if (layoutMode == V6CatalogTitleLayout.INLINE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = if (liveAstraHeader || !hasCategoryTrigger) {
                                    Alignment.CenterVertically
                                } else {
                                    Alignment.Top
                                },
                                horizontalArrangement = Arrangement.spacedBy(countGap),
                            ) {
                                if (liveAstraHeader) {
                                    CategoryHeading()
                                    CountText()
                                } else {
                                    CategoryHeading(modifier = Modifier.alignByBaseline())
                                    if (hasCategoryTrigger) {
                                        CountText(
                                            Modifier.padding(top = inlineCountTopPaddingDp.dp),
                                        )
                                    } else {
                                        CountText(Modifier.alignByBaseline())
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start,
                            ) {
                                CategoryHeading(expand = !hasCategoryTrigger)
                                Spacer(Modifier.height((unit * 0.15f).dp))
                                CountText(Modifier.fillMaxWidth())
                            }
                        }
                    }
                    Spacer(Modifier.width(titleToolsGap))
                    HeaderTools()
                }
            }
        }
        if (searchExpanded) {
            Spacer(Modifier.height((unit * 0.55f).dp))
            val tvFieldModifier = if (isTv) {
                Modifier
                    .fillMaxWidth()
                    .focusRequester(searchFieldRequester)
                    .testTag("v6-catalog-search-field")
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            searchFieldHadFocus = true
                            if (searchExpanded && !searchEditing) onSearchEditingChange(true)
                        } else if (
                            searchFieldHadFocus && searchEditing && windowInfo.isWindowFocused
                        ) {
                            // A real in-app focus transfer ends editing; temporary IME/window
                            // transitions keep the field's editing ownership.
                            searchFieldHadFocus = false
                            onSearchEditingChange(false)
                            keyboardController?.hide()
                        } else if (!searchExpanded) {
                            searchFieldHadFocus = false
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (
                            event.key == Key.Back && isTv &&
                            (backSequenceConsumed || searchEditing)
                        ) {
                            when (event.type) {
                                KeyEventType.KeyDown -> {
                                    if (!backSequenceConsumed) {
                                        backSequenceConsumed = true
                                        onSearchEditingChange(false)
                                        keyboardController?.hide()
                                    }
                                    true
                                }
                                KeyEventType.KeyUp -> {
                                    if (!backSequenceConsumed) {
                                        // Symmetric ownership when only the matching KeyUp is seen.
                                        onSearchEditingChange(false)
                                        keyboardController?.hide()
                                    }
                                    backSequenceConsumed = false
                                    true
                                }
                                else -> true
                            }
                        } else if (
                            event.type == KeyEventType.KeyDown && !searchEditing &&
                            (event.key == Key.Enter || event.key == Key.DirectionCenter)
                        ) {
                            onSearchEditingChange(true)
                            keyboardController?.show()
                            true
                        } else {
                            false
                        }
                    }
            } else {
                Modifier
                    .fillMaxWidth()
                    .focusRequester(searchFieldRequester)
                    .testTag("v6-catalog-search-field")
            }
            HulkTextField(
                value = query,
                onValueChange = onSearch,
                label = "بحث في $title…",
                modifier = tvFieldModifier,
                readOnly = isTv && !searchEditing,
                keyboardOptions = if (isTv) {
                    KeyboardOptions(imeAction = ImeAction.Search)
                } else {
                    KeyboardOptions.Default
                },
                keyboardActions = if (isTv) {
                    val submitSearch: () -> Unit = {
                        keyboardController?.hide()
                        onSearchDone()
                    }
                    KeyboardActions(
                        onSearch = { submitSearch() },
                        onDone = { submitSearch() },
                    )
                } else {
                    KeyboardActions.Default
                },
                leadingIcon = Icons.Rounded.Search,
                leadingIconTint = v6.action,
                v6Style = true,
                onClear = if (query.isNotEmpty()) {
                    { onSearch("") }
                } else {
                    null
                },
                clearContentDescription = "مسح النص",
            )
        }
    }
}

@Composable
private fun V6CategoryPane(
    serverCategories: List<Category>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    isTv: Boolean,
    focusRestoreController: CategoryFocusRestoreController,
    initialAllFocusRequester: FocusRequester?,
    initialAllFocusPending: Boolean,
    noticeRetryRequester: FocusRequester?,
    modifier: Modifier = Modifier,
    requestInitialFocus: Boolean = false,
    allLabel: String = "الكل",
    counts: CatalogCategoryCounts? = null,
    showHeader: Boolean = true,
    onManageCategories: (() -> Unit)? = null,
    manageCategoriesRequester: FocusRequester? = null,
    recentCategoryId: String = CONTINUE_CATEGORY_ID,
    showRecent: Boolean = true,
    countTag: String = "v6-category-count",
    manageTag: String = "v6-catalog-manage",
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val unit = v6Metrics.unitDp
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val paneSaveFocusRequester = remember { FocusRequester() }
    val paneScrollSaveFocusRequester = remember { FocusRequester() }
    val ownedAllFocusRequester = remember { FocusRequester() }
    val allFocusRequester = initialAllFocusRequester ?: ownedAllFocusRequester
    val favoritesFocusRequester = remember { FocusRequester() }
    val recentFocusRequester = remember { FocusRequester() }
    val stableCategoryIds = remember(serverCategories) { serverCategories.map(Category::id) }
    val categoryFocusRequesters = remember(stableCategoryIds) {
        stableCategoryIds.associateWith { FocusRequester() }
    }
    val orderedIds = remember(serverCategories) { serverCategories.map(Category::id) }
    var paneHasFocus by remember { mutableStateOf(false) }
    val leadingIds = remember(showRecent, recentCategoryId) {
        listOf<String?>(null, FAVORITES_CATEGORY_ID) +
            if (showRecent) listOf(recentCategoryId) else emptyList()
    }
    val hasProviderSeparator = serverCategories.isNotEmpty()
    fun lazyIndexForCategoryIndex(index: Int): Int =
        if (hasProviderSeparator && index >= leadingIds.size) index + 1 else index
    val tightRowSpacing = isTv || v6Metrics.fontScale >= 1.5f

    fun selectedFocusTarget(): CategoryFocusTarget? {
        val categoryIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        ) ?: return null
        val targetIndex = lazyIndexForCategoryIndex(categoryIndex)
        val requester = when (selectedId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            recentCategoryId -> recentFocusRequester
            else -> selectedId?.let(categoryFocusRequesters::get)
        } ?: return null
        return CategoryFocusTarget(selectedId, targetIndex, requester)
    }

    fun retainedOriginRequester(): FocusRequester? {
        if (!focusRestoreController.hasRetainedOrigin) return null
        return when (val origin = focusRestoreController.retainedOriginCategoryId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            recentCategoryId -> recentFocusRequester
            else -> categoryFocusRequesters[origin]
        }
    }
    focusRestoreController.resolveTarget = { selectedFocusTarget() }
    focusRestoreController.restore = { cancelDefaultEntry ->
        restoreSelectedCategoryFocus(
            listState = listState,
            scope = scope,
            controller = focusRestoreController,
            cancelDefaultEntry = cancelDefaultEntry,
        )
    }
    DisposableEffect(focusRestoreController) {
        onDispose {
            focusRestoreController.restore = null
            focusRestoreController.resolveTarget = null
            focusRestoreController.cancel()
        }
    }
    LaunchedEffect(selectedId) { focusRestoreController.clearRetainedOrigin() }
    LaunchedEffect(requestInitialFocus) {
        if (!requestInitialFocus) return@LaunchedEffect
        withFrameNanos { }
        val target = selectedFocusTarget()
        if (target != null) {
            runCatching { target.requester.requestFocus() }
        } else {
            runCatching { allFocusRequester.requestFocus() }
        }
    }
    LaunchedEffect(orderedIds, selectedId) {
        if (isTv) return@LaunchedEffect
        val categoryIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        )
        val targetIndex = categoryIndex?.let(::lazyIndexForCategoryIndex)
        if (targetIndex != null && targetIndex > 2) {
            listState.scrollToItem((targetIndex - 1).coerceAtLeast(0))
        }
    }

    @Composable
    fun CategoryCount(count: Int?, selected: Boolean) {
        if (count == null) return
        // Intrinsic actual-count width preserves each row's own label space; the trailing slot
        // still aligns all counts on the common physical-left edge via the RTL Row layout.
        Text(
            text = v6BidiIsolate(formatCatalogCount(count)),
            color = if (selected) v6.action else v6.secondary,
            fontSize = if (isTv) 13.sp else MOBILE_SECTION_COUNT_SIZE,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("v6-category-count").let { base ->
                if (countTag == "v6-category-count") base else Modifier.testTag(countTag)
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxHeight(),
    ) {
        if (showHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("v6-category-pane-header-row")
                    .heightIn(min = v6CatalogHeaderMinHeightDp(unit))
                    .padding(horizontal = (unit * V6_CATALOG_PANE_HEADER_INSET_U).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "الفئات",
                    color = v6.text,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("v6-category-heading"),
                )
                Spacer(Modifier.weight(1f))
                if (onManageCategories != null) {
                    V6ShellGlyphButton(
                        painterRes = R.drawable.v6_header_ic_arrange,
                        label = "ادارة الفئات",
                        selected = false,
                        onClick = onManageCategories,
                        modifier = (if (manageCategoriesRequester != null) {
                            Modifier.focusRequester(manageCategoriesRequester)
                        } else {
                            Modifier
                        }).then(
                            if (manageTag == "v6-catalog-manage") {
                                Modifier.testTag("v6-catalog-manage")
                            } else {
                                Modifier.testTag("v6-live-category-manage")
                            },
                        ),
                        visualSizeDp = v6CatalogLocalControlSizeDp(unit),
                        touchMinimum = !isTv,
                        isTelevision = adaptiveUi.isTelevision,
                        headerUtility = true,
                    )
                }
            }
            // Persistent protected clearance outside the scrolling LazyColumn viewport so rows and
            // focus frames can never enter the fixed header region after scrolling.
            Spacer(Modifier.height((unit * V6_CATALOG_CONTENT_TOP_GAP_U).dp))
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .testTag("v6-category-list")
                .focusRequester(paneSaveFocusRequester)
                .focusProperties {
                    onEnter = {
                        if (isTv) {
                            val retainedRequester = retainedOriginRequester()
                            val retainedFocused = retainedRequester != null &&
                                runCatching { retainedRequester.requestFocus() }.getOrDefault(false)
                            if (!retainedFocused) {
                                focusRestoreController.clearRetainedOrigin()
                                restoreSelectedCategoryFocus(
                                    listState = listState,
                                    scope = scope,
                                    controller = focusRestoreController,
                                    cancelDefaultEntry = { cancelFocusChange() },
                                )
                            }
                        }
                    }
                    onExit = {
                        val ordinaryExit = focusRestoreController.consumeOrdinaryExit() ||
                            requestedFocusDirection == FocusDirection.Up ||
                            requestedFocusDirection == FocusDirection.Down
                        applyCategoryGroupExit(
                            saveFocusedChild = { paneSaveFocusRequester.saveFocusedChild() },
                            ordinaryExit = ordinaryExit,
                            clearRetainedOrigin = focusRestoreController::clearRetainedOrigin,
                            retainLastFocusedOrigin = focusRestoreController::retainLastFocusedOrigin,
                        )
                    }
                }
                .focusGroup()
                .saveFocusedChildOnExit(paneScrollSaveFocusRequester)
                .onFocusChanged { focusState -> paneHasFocus = focusState.hasFocus }
                .then(
                    if (noticeRetryRequester != null) {
                        Modifier.onPreviewKeyEvent { event ->
                            event.type == KeyEventType.KeyDown &&
                                event.key == Key.DirectionUp &&
                                focusRestoreController.requestOrdinaryFocus({
                                    noticeRetryRequester.requestFocus()
                                })
                        }
                    } else Modifier,
                ),
            contentPadding = PaddingValues(
                start = (unit * V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U).dp,
                end = (unit * V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U).dp,
                top = if (showHeader) 0.dp else (unit * 0.35f).dp,
                bottom = (unit * 0.35f).dp,
            ),
            verticalArrangement = Arrangement.spacedBy((unit * 0.4f).dp),
        ) {
            item(key = "v6-cat-all") {
                V6CategoryRow(
                    label = allLabel,
                    selected = selectedId == null,
                    onClick = { onSelect(null) },
                    iconRes = R.drawable.v6_ic_grid,
                    isTv = isTv,
                    tightSpacing = tightRowSpacing,
                    onFocusChanged = { focusRestoreController.onTargetFocusChanged(null, it) },
                    trailing = { CategoryCount(counts?.all, selectedId == null) },
                    modifier = Modifier.categoryChipFocus(
                        isTv, null, selectedId, paneHasFocus,
                        allFocusRequester, focusRestoreController,
                        allowInitialEntry = initialAllFocusPending,
                        categoryBarHasFocusProvider = { paneHasFocus },
                    ),
                )
            }
            item(key = "v6-cat-favorites") {
                V6CategoryRow(
                    label = "المفضلة",
                    selected = selectedId == FAVORITES_CATEGORY_ID,
                    onClick = { onSelect(FAVORITES_CATEGORY_ID) },
                    iconRes = R.drawable.v6_ic_favorites,
                    isTv = isTv,
                    tightSpacing = tightRowSpacing,
                    onFocusChanged = { focusRestoreController.onTargetFocusChanged(FAVORITES_CATEGORY_ID, it) },
                    trailing = { CategoryCount(counts?.favorites, selectedId == FAVORITES_CATEGORY_ID) },
                    modifier = Modifier.categoryChipFocus(
                        isTv, FAVORITES_CATEGORY_ID, selectedId, paneHasFocus,
                        favoritesFocusRequester, focusRestoreController,
                        categoryBarHasFocusProvider = { paneHasFocus },
                    ),
                )
            }
            if (showRecent) {
                item(key = "v6-cat-recent") {
                    V6CategoryRow(
                        label = "متابعة المشاهدة",
                        selected = selectedId == recentCategoryId,
                        onClick = { onSelect(recentCategoryId) },
                        iconRes = R.drawable.v6_ic_clock,
                        isTv = isTv,
                        tightSpacing = tightRowSpacing,
                        onFocusChanged = { focusRestoreController.onTargetFocusChanged(recentCategoryId, it) },
                        trailing = { CategoryCount(counts?.recent, selectedId == recentCategoryId) },
                        modifier = Modifier.categoryChipFocus(
                            isTv, recentCategoryId, selectedId, paneHasFocus,
                            recentFocusRequester, focusRestoreController,
                            categoryBarHasFocusProvider = { paneHasFocus },
                        ),
                    )
                }
            }
            if (hasProviderSeparator) {
                item(key = "v6-cat-provider-separator") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("v6-cat-provider-separator")
                            .padding(vertical = (unit * .45f).dp),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(v6.rule),
                        )
                    }
                }
            }
            itemsIndexed(serverCategories, key = { _, category -> category.id }) { _, category ->
                V6CategoryRow(
                    label = category.name,
                    selected = selectedId == category.id,
                    onClick = { onSelect(category.id) },
                    isTv = isTv,
                    tightSpacing = tightRowSpacing,
                    onFocusChanged = { focusRestoreController.onTargetFocusChanged(category.id, it) },
                    trailing = {
                        // An existing category with zero items still renders an explicit 0 count;
                        // counts==null means the catalog model is not loaded yet.
                        CategoryCount(
                            counts?.let { it.byCategory[category.id] ?: 0 },
                            selectedId == category.id,
                        )
                    },
                    modifier = Modifier.categoryChipFocus(
                        isTv, category.id, selectedId, paneHasFocus,
                        categoryFocusRequesters.getValue(category.id), focusRestoreController,
                        categoryBarHasFocusProvider = { paneHasFocus },
                    ),
                )
            }
        }
    }
}

internal fun resolveLivePreview(
    current: ContentItem?,
    visible: List<ContentItem>,
    rememberedItemKey: String,
    rememberedIndex: Int,
): ContentItem? {
    if (current != null && current in visible) return current
    return visible.firstOrNull { "${it.type}:${it.id}" == rememberedItemKey }
        ?: visible.getOrNull(rememberedIndex)
        ?: visible.firstOrNull()
}

internal fun isLivePreviewSelected(
    preview: ContentItem?,
    channel: ContentItem,
): Boolean = preview?.id == channel.id

internal fun liveChannelKey(item: ContentItem): String = "${item.type}:${item.id}"

/** Which surface initiated the current Live favorite mutation. */
internal enum class LiveFavoriteMutationOrigin {
    ROW,
    PREVIEW,
}

/** One Live favorite mutation's ownership and the fallback row it expects after removal. */
internal data class LiveFavoriteMutationIntent(
    val id: Long,
    val origin: LiveFavoriteMutationOrigin,
    val removedKey: String,
    val fallbackKey: String?,
)

/**
 * Snapshot state for the current Live favorite mutation. A newer mutation replaces the active
 * intent, while a late result is ignored unless it owns the current intent id. A successful
 * APPLIED_REMOVED intent stays active until the committed membership change is observed.
 */
internal data class LiveFavoriteMutationState(
    val nextId: Long = 0L,
    val active: LiveFavoriteMutationIntent? = null,
) {
    fun begin(
        origin: LiveFavoriteMutationOrigin,
        removedKey: String,
        fallbackKey: String? = null,
    ): Pair<LiveFavoriteMutationState, LiveFavoriteMutationIntent> {
        val id = nextId + 1L
        val intent = LiveFavoriteMutationIntent(
            id = id,
            origin = origin,
            removedKey = removedKey,
            fallbackKey = fallbackKey,
        )
        return copy(nextId = id, active = intent) to intent
    }

    fun onOutcome(
        intentId: Long,
        status: FavoriteMutationStatus,
    ): LiveFavoriteMutationState {
        val current = active ?: return this
        if (current.id != intentId) return this
        return if (status == FavoriteMutationStatus.APPLIED_REMOVED) this else copy(active = null)
    }

    /** Clear observed or abandoned intent without ever reusing an older result id. */
    fun clear(): LiveFavoriteMutationState = copy(active = null)
}

/** A focused-row removal and the stable surviving row that must receive focus after it disappears. */
internal data class LiveRemovalHandoff(
    val removedKey: String,
    val fallbackKey: String?,
)

/**
 * Resolve the removal fallback from the pre-removal order: next surviving stable key first,
 * previous surviving key when the removed row was last, and null when no row survives.
 */
internal fun liveRemovalHandoff(
    visible: List<ContentItem>,
    removedKey: String,
): LiveRemovalHandoff? {
    val removedIndex = visible.indexOfFirst { liveChannelKey(it) == removedKey }
    if (removedIndex < 0) return null
    val remaining = visible.filterNot { liveChannelKey(it) == removedKey }
    val fallbackIndex = favoritesRemovalFocusIndex(removedIndex, remaining.size)
    return LiveRemovalHandoff(
        removedKey = removedKey,
        fallbackKey = fallbackIndex?.let { remaining.getOrNull(it)?.let(::liveChannelKey) },
    )
}

/**
 * Delta needed to reveal a removal fallback without aligning an already-visible row to the top.
 * Null means the row is not currently laid out; callers may then request one measured reveal.
 */
internal fun liveRemovalRevealDelta(
    itemStart: Int?,
    itemEnd: Int?,
    viewportStart: Int,
    viewportEnd: Int,
): Int? {
    if (itemStart == null || itemEnd == null) return null
    return when {
        itemStart < viewportStart -> itemStart - viewportStart
        itemEnd > viewportEnd -> itemEnd - viewportEnd
        else -> 0
    }
}

internal data class LiveCatalogErrorCopy(val title: String, val body: String)

internal fun retryableCatalogFailureTypes(
    failures: Map<ContentType, CatalogFailure>,
): Set<ContentType> = failures.filterValues(CatalogFailure::retryable).keys

internal fun catalogFailureLabel(type: ContentType): String = when (type) {
    ContentType.MOVIE -> "الافلام"
    ContentType.SERIES -> "المسلسلات"
    ContentType.LIVE -> "البث المباشر"
}

/**
 * One scoped Home notice for failed background catalogs while healthy content stays visible.
 * Genuine per-type messages are retained; no failure is silently converted to success.
 */
internal fun scopedCatalogFailureCopy(
    failures: Map<ContentType, CatalogFailure>,
): MoviesErrorCopy? {
    if (failures.isEmpty()) return null
    val body = failures.entries.joinToString(separator = "\n") { (type, failure) ->
        "${catalogFailureLabel(type)}: ${failure.message}"
    }
    return MoviesErrorCopy(
        title = "تعذر تحديث بعض المحتوى",
        body = body,
    )
}

/**
 * Live catalog error copy: validated connectivity selects the offline wording, otherwise a truthful
 * Live load failure keeps the real server message in the same accepted dark/gold/ivory notice.
 */
internal fun liveCatalogErrorCopy(offline: Boolean, serverMessage: String?): LiveCatalogErrorCopy =
    if (offline) {
        LiveCatalogErrorCopy(
            title = "لا يوجد اتصال بالانترنت",
            body = "تعذر تحديث القنوات ، تحقق من الاتصال وحاول مرة اخرى",
        )
    } else {
        LiveCatalogErrorCopy(
            title = "تعذر تحديث القنوات",
            body = serverMessage?.trim()?.takeIf { it.isNotEmpty() } ?: "حاول مرة اخرى",
        )
    }

/**
 * Pure V6 Live vertical category counts keyed by stable category id (null = All).
 *
 * Counts are derived from canonical deduplicated provider membership only; temporary decoration
 * for the Recent view (which moves a canonical channel copy into a synthetic category) must never
 * change any category's count. Virtual category membership and profile-scoped recent history are
 * inputs from their existing owners rather than inferred from presented item category ids.
 */
internal fun v6LiveCategoryCounts(
    catalog: Catalog?,
    favorites: CatalogFavoriteSnapshot,
    serverCategories: List<Category>,
    recentChannelIds: List<Int> = emptyList(),
    virtualChannelIds: List<Int> = emptyList(),
): Map<String?, Int> {
    val canonicalItems = catalog?.items.orEmpty()
        .distinctBy { it.providerStableIdentity() }
    val perCategory = canonicalItems.groupingBy { it.categoryId }.eachCount()
    val byStreamIdentity = canonicalItems.associateBy {
        providerContentIdentity(ContentType.LIVE, it.id)
    }
    val recentCount = recentChannelIds
        .asSequence()
        .mapNotNull { streamId ->
            byStreamIdentity[providerContentIdentity(ContentType.LIVE, streamId)]
        }
        .map { it.providerStableIdentity() }
        .distinct()
        .count()
    return buildMap {
        put(null, canonicalItems.size)
        put(FAVORITES_CATEGORY_ID, canonicalItems.count { favorites.contains(it) })
        put(LIVE_TV_PRO_MAIN_RECENT_CATEGORY, recentCount)
        serverCategories.forEach { category ->
            val count = if (category.id == VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID) {
                canonicalItems.count { it.id in virtualChannelIds }
            } else {
                perCategory[category.id] ?: 0
            }
            put(category.id, count)
        }
    }
}

@Composable
private fun LiveV6CategoryPane(
    allCategories: List<Category>,
    serverCategories: List<Category>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    isTv: Boolean,
    focusRestoreController: CategoryFocusRestoreController,
    initialAllFocusRequester: FocusRequester?,
    initialAllFocusPending: Boolean,
    noticeRetryRequester: FocusRequester?,
    onManageCategories: (() -> Unit)?,
    manageCategoriesRequester: FocusRequester?,
    counts: Map<String?, Int>,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    requestInitialFocus: Boolean = false,
) {
    val recentAvailable = allCategories.any { it.id == LIVE_TV_PRO_MAIN_RECENT_CATEGORY }
    val catalogCounts = remember(serverCategories, counts) {
        CatalogCategoryCounts(
            all = counts[null] ?: 0,
            favorites = counts[FAVORITES_CATEGORY_ID] ?: 0,
            recent = counts[LIVE_TV_PRO_MAIN_RECENT_CATEGORY] ?: 0,
            byCategory = serverCategories.associate { category ->
                category.id to (counts[category.id] ?: 0)
            },
        )
    }
    V6CategoryPane(
        serverCategories = serverCategories,
        selectedId = selectedId,
        onSelect = onSelect,
        isTv = isTv,
        focusRestoreController = focusRestoreController,
        initialAllFocusRequester = initialAllFocusRequester,
        initialAllFocusPending = initialAllFocusPending,
        noticeRetryRequester = noticeRetryRequester,
        modifier = modifier,
        requestInitialFocus = requestInitialFocus,
        allLabel = "كل القنوات",
        counts = catalogCounts,
        showHeader = showHeader,
        onManageCategories = onManageCategories,
        manageCategoriesRequester = manageCategoriesRequester,
        recentCategoryId = LIVE_TV_PRO_MAIN_RECENT_CATEGORY,
        showRecent = recentAvailable,
        countTag = "v6-live-category-count",
        manageTag = "v6-live-category-manage",
    )
}

/** Distinct truthful Live empty-state copy for provider, favorites, recent, search and category. */
internal data class LiveEmptyNotice(
    val title: String,
    val supportingText: String?,
)

internal fun liveEmptyNotice(
    catalog: Catalog?,
    selectedCategoryId: String?,
    query: String,
    isTv: Boolean = false,
): LiveEmptyNotice {
    val items = catalog?.items.orEmpty()
    val trimmedQuery = query.trim()
    return when {
        catalog == null -> LiveEmptyNotice("لا توجد قنوات متاحة", "تعذر تجهيز قائمة القنوات")
        items.isEmpty() -> LiveEmptyNotice(
            "لا توجد قنوات متاحة",
            "لم يتم اضافة قنوات من المزود بعد",
        )
        trimmedQuery.isNotEmpty() -> LiveEmptyNotice(
            "لا توجد قنوات مطابقة",
            "جرب اسما اخر او امسح البحث",
        )
        selectedCategoryId == FAVORITES_CATEGORY_ID -> LiveEmptyNotice(
            "لا توجد قنوات في المفضلة",
            if (isTv) {
                "اضغط مطولا على OK لحفظ القناة في المفضلة"
            } else {
                "اضغط على القلب في اي قناة لحفظها هنا"
            },
        )
        selectedCategoryId == LIVE_TV_PRO_MAIN_RECENT_CATEGORY -> LiveEmptyNotice(
            "لا توجد قنوات في متابعة المشاهدة",
            "ستظهر القنوات التي تشاهدها هنا",
        )
        selectedCategoryId == LIVE_TV_PRO_MAIN_CONTINUE_CATEGORY -> LiveEmptyNotice(
            "لا توجد قنوات في متابعة المشاهدة",
            "ستظهر القنوات التي شاهدتها هنا",
        )
        selectedCategoryId == VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID -> LiveEmptyNotice(
            "لا توجد قنوات رياضية اجنبية",
            "لم يتم العثور على قنوات مطابقة من المزود",
        )
        else -> LiveEmptyNotice(
            "لا توجد قنوات في هذه الفئة",
            "اختر فئة اخرى او كل القنوات",
        )
    }
}

internal const val LIVE_TV_ASTRA_CATEGORY_WIDTH_U = 17f
internal const val LIVE_TV_ASTRA_OUTER_GAP_U = 2.35f
internal const val LIVE_TV_ASTRA_CATEGORY_PADDING_U = 1.35f
internal const val LIVE_TV_ASTRA_AIR_GAP_U = 2.1f
internal const val LIVE_TV_ASTRA_AIR_PADDING_U = 0.5f
internal const val LIVE_TV_ASTRA_CHANNELS_WEIGHT = 1f
internal const val LIVE_TV_ASTRA_PREVIEW_WEIGHT = 1.65f
internal const val LIVE_TV_ASTRA_ROW_MIN_HEIGHT_U = 4.2f
internal const val LIVE_TV_ASTRA_PREVIEW_RADIUS_U = 1.6f
internal const val LIVE_TV_ASTRA_HEADER_MIN_HEIGHT_U = 3.5f
internal const val LIVE_TV_ASTRA_HEADER_MARGIN_U = 1.0f
internal const val LIVE_TV_ASTRA_HEADER_PADDING_U = 0.52f
internal const val LIVE_TV_ASTRA_TOP_PADDING_U = 0.4f
internal const val LIVE_TV_ASTRA_BOTTOM_PADDING_U = 1.65f

internal data class LiveTvAstraGeometry(
    val categoryWidthDp: Float,
    val gapDp: Float,
    val collectionWidthDp: Float,
    val channelsWidthDp: Float,
    val previewWidthDp: Float,
    val previewHeightDp: Float,
    val previewCornerRadiusDp: Float,
    val rowMinHeightDp: Float,
)

/**
 * Owner-approved TV Live Astra geometry (2027-01-01 amendment): physical-right category pane
 * 17U; outer gap 2.35U; collection air padding 0.5U; channels:preview weights 1:1.65 with 2.1U
 * gap; 16:9 preview. Resolved from the accepted Astra reference, expressed in the app's shared
 * design unit. Phone/tablet/foldable Live layouts are not routed through this geometry.
 */
internal fun liveTvAstraGeometryDp(
    contentWidthDp: Float,
    unitDp: Float,
): LiveTvAstraGeometry {
    val unit = unitDp.coerceAtLeast(1f)
    val content = contentWidthDp.coerceAtLeast(1f)
    val category = (unit * LIVE_TV_ASTRA_CATEGORY_WIDTH_U).coerceAtMost(content)
    val gap = (unit * LIVE_TV_ASTRA_OUTER_GAP_U)
        .coerceAtMost((content - category).coerceAtLeast(0f))
    val collection = (content - category - gap).coerceAtLeast(1f)
    val airWidth = (collection - unit * LIVE_TV_ASTRA_AIR_PADDING_U * 2f).coerceAtLeast(1f)
    val panesWidth = (airWidth - unit * LIVE_TV_ASTRA_AIR_GAP_U).coerceAtLeast(1f)
    val totalWeight = LIVE_TV_ASTRA_CHANNELS_WEIGHT + LIVE_TV_ASTRA_PREVIEW_WEIGHT
    val channels = panesWidth * (LIVE_TV_ASTRA_CHANNELS_WEIGHT / totalWeight)
    val preview = panesWidth * (LIVE_TV_ASTRA_PREVIEW_WEIGHT / totalWeight)
    return LiveTvAstraGeometry(
        categoryWidthDp = category,
        gapDp = gap,
        collectionWidthDp = collection,
        channelsWidthDp = channels,
        previewWidthDp = preview,
        previewHeightDp = preview * 9f / 16f,
        previewCornerRadiusDp = unit * LIVE_TV_ASTRA_PREVIEW_RADIUS_U,
        rowMinHeightDp = unit * LIVE_TV_ASTRA_ROW_MIN_HEIGHT_U,
    )
}

/**
 * The only actual playback-session identity allowed to light the TV Live waveform. Never inferred
 * from focus, preview selection, favorites, remembered channel, history or last-played state.
 */
internal fun liveTvActivePlayingChannelId(state: HulkUiState): Int? =
    state.playback?.takeIf { it.isLive && it.streamKind == "live" }?.streamId

internal fun liveTvChannelPositionLabel(index: Int): String =
    (index.coerceAtLeast(0) + 1).toString().padStart(2, '0')

@Composable
private fun LiveCatalogScreen(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    favorites: CatalogFavoriteSnapshot,
    canonicalCatalog: Catalog? = null,
    recentChannelIds: List<Int> = emptyList(),
    onSelectCategory: (String?) -> Unit,
    onSearch: (String) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onToggleFavoriteWithResult: (ContentItem, (FavoriteMutationOutcome) -> Unit) -> Unit,
    onFavoritesRemovalStarted: () -> Unit,
    onRefresh: () -> Unit,
    initialAllFocusRequester: FocusRequester? = null,
    initialAllFocusPending: Boolean = false,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val context = LocalContext.current
    val catalog = state.catalogs[ContentType.LIVE]
    val virtualChannelIds = remember(state.liveForeignSports) {
        state.liveForeignSports?.channelIds.orEmpty()
    }
    // The explicit snapshot is the observed favorite revision for both membership and hearts;
    // the opaque view-model callback is not a Compose state read in this subtree.
    val projectionInput = remember(
        catalog,
        state.selectedCategoryId,
        state.searchQuery,
        favorites.persisted,
        favorites.optimistic,
        virtualChannelIds,
    ) {
        LiveCatalogProjectionInput(
            catalog = catalog,
            categoryId = state.selectedCategoryId,
            query = state.searchQuery,
            favorites = favorites,
            virtualChannelIds = virtualChannelIds,
        )
    }
    val cachedProjection = remember(projectionInput) {
        navigationMemory.cachedLiveProjection(projectionInput)
    }
    val exactProjection by produceState<LiveCatalogProjectionResult?>(
        initialValue = cachedProjection,
        key1 = projectionInput,
    ) {
        value = navigationMemory.liveProjection(projectionInput)
    }
    val exactVisible = exactProjection?.exactItemsFor(projectionInput)
    // Display continuity may retain the previous same-catalog list, but focus/preview/request
    // completion below requires exactVisible for the current category/query/favorite input.
    val visible = exactVisible ?: navigationMemory.lastGoodLiveProjection(catalog).orEmpty()
    var showCategoryManager by remember { mutableStateOf(false) }
    var restoreManagerEntryFocus by remember { mutableStateOf(false) }
    var liveSearchExpanded by remember { mutableStateOf(false) }
    var liveSearchEditing by remember { mutableStateOf(false) }
    var showLiveCategoryDrawer by remember { mutableStateOf(false) }
    val liveCategoriesTriggerRequester = remember { FocusRequester() }
    // One shared committed order + hidden owner for the strip, the manager and the browser. The
    // manager interaction scope is captured when it opens so a later profile change cannot redirect
    // an in-flight write to a newer scope.
    val liveProfileScope = context.liveCategoryStateScope()
    var hiddenCategoryIds by remember(liveProfileScope, catalog) {
        mutableStateOf(context.liveHiddenCategoryIds())
    }
    var committedOrderIds by remember(liveProfileScope, catalog) {
        mutableStateOf(context.liveCommittedCategoryOrderIds())
    }
    var managerScope by remember { mutableStateOf<AccountProfileStateScope?>(null) }
    LaunchedEffect(liveProfileScope, catalog) {
        context.adoptLiveCommittedCategoryOrderOnce()
        committedOrderIds = context.liveCommittedCategoryOrderIds()
    }
    // An account/profile switch invalidates an open manager session before any stale draft can act.
    LaunchedEffect(liveProfileScope) {
        if (showCategoryManager) {
            showCategoryManager = false
            managerScope = null
        }
    }
    val serverCategories = remember(catalog?.categories, committedOrderIds) {
        orderedLiveServerCategories(catalog?.categories.orEmpty(), committedOrderIds)
    }
    val visibleServerCategories = remember(serverCategories, hiddenCategoryIds) {
        serverCategories.filterNot { it.id in hiddenCategoryIds }
    }
    val countCatalog = canonicalCatalog ?: catalog
    val countServerCategories = remember(countCatalog?.categories, committedOrderIds) {
        orderedLiveServerCategories(countCatalog?.categories.orEmpty(), committedOrderIds)
    }
    val adaptiveUi = LocalAdaptiveUi.current
    val tvSafeInsets = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
    }
    // Accepted Movies/Series catalog adaptive gutter expressions, reused for Live category pane
    // and compact drawer presentation so both surfaces share the same physical margins.
    val catalogFamily = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTv, v6Metrics.hasFeatureData,
    )
    val catalogDesignPadDp = v6Metrics.unitDp * astraContentPaddingU(catalogFamily)
    val catalogSafeHorizontalDp = if (isTv) tvSafeInsets.horizontalDp else {
        maxOf(v6Metrics.insets.leftDp, v6Metrics.insets.rightDp)
    }
    val catalogSafeVerticalDp = if (isTv) tvSafeInsets.verticalDp else 0f
    val catalogHorizontalPadDp = astraAppliedInset(catalogDesignPadDp, catalogSafeHorizontalDp)
    val catalogTopPadDp = astraAppliedInset(v6Metrics.unitDp * 0.4f, catalogSafeVerticalDp)
    val catalogBottomPadDp = astraAppliedInset(v6Metrics.unitDp * 1.65f, catalogSafeVerticalDp)
    val liveCategoryCounts = remember(
        countCatalog,
        favorites,
        countServerCategories,
        recentChannelIds,
        virtualChannelIds,
    ) {
        v6LiveCategoryCounts(
            catalog = countCatalog,
            favorites = favorites,
            serverCategories = countServerCategories,
            recentChannelIds = recentChannelIds,
            virtualChannelIds = virtualChannelIds,
        )
    }
    val liveDensityForPane = LocalDensity.current
    val liveTextMeasurer = rememberTextMeasurer()
    val livePaneTextStyle = LocalTextStyle.current
    val liveCategoryAllCount = liveCategoryCounts[null]
    val liveCategoryFavoritesCount = liveCategoryCounts[FAVORITES_CATEGORY_ID]
    val liveCategoryRecentCount = liveCategoryCounts[LIVE_TV_PRO_MAIN_RECENT_CATEGORY]
    val measuredLiveCategoryPaneMinWidthDp = remember(
        isTv,
        liveCategoryAllCount,
        liveCategoryFavoritesCount,
        liveCategoryRecentCount,
        v6Metrics.unitDp,
        liveDensityForPane,
        livePaneTextStyle,
        liveTextMeasurer,
        catalogFamily,
    ) {
        if (!isTv) {
            0f
        } else {
            val unit = v6Metrics.unitDp
            val labelMedium = livePaneTextStyle.copy(
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            val labelSelected = labelMedium.copy(fontWeight = FontWeight.SemiBold)
            val countStyle = labelMedium
            fun measureDp(text: String, style: androidx.compose.ui.text.TextStyle): Float = with(liveDensityForPane) {
                liveTextMeasurer.measure(
                    text = AnnotatedString(text),
                    style = style,
                    maxLines = 1,
                    softWrap = false,
                ).size.width.toDp().value
            }
            val builtInLabels = listOf("كل القنوات", "المفضلة", "متابعة المشاهدة")
            val builtInCounts = listOf(
                liveCategoryAllCount,
                liveCategoryFavoritesCount,
                liveCategoryRecentCount,
            )
            val labelWidths = builtInLabels.map { label ->
                val isolated = v6BidiIsolate(label)
                v6CatalogBuiltInLabelWidthDp(
                    normalWidthDp = measureDp(isolated, labelMedium),
                    selectedWidthDp = measureDp(isolated, labelSelected),
                )
            }
            val countWidths = builtInCounts.map { count ->
                if (count == null) 0f else measureDp(v6BidiIsolate(formatCatalogCount(count)), countStyle)
            }
            val iconSizeDp = (unit * 1.55f).coerceIn(18f, 28f)
            val contentGapDp = unit * V6_CATALOG_PANE_ROW_CONTENT_GAP_U
            val rowPaddingDp = unit * V6_CATALOG_PANE_ROW_HORIZONTAL_PADDING_U
            val listPaddingDp = unit * V6_CATALOG_PANE_LIST_HORIZONTAL_PADDING_U
            val paneEndGapDp = unit * V6_CATALOG_PANE_GAP_U
            v6CatalogCategoryPaneMinWidthDp(
                iconSizeDp = iconSizeDp,
                contentGapDp = contentGapDp,
                rowHorizontalPaddingDp = rowPaddingDp,
                listHorizontalPaddingDp = listPaddingDp,
                paneEndGapDp = paneEndGapDp,
                labelWidthsDp = labelWidths,
                countWidthsDp = countWidths,
            )
        }
    }
    val liveCategoryPaneWidth = if (isTv) {
        maxOf(
            v6CatalogTvCategoryPaneWidthDp(
                screenWidthDp = adaptiveUi.screenWidthDp,
                screenHeightDp = adaptiveUi.screenHeightDp,
                unitDp = v6Metrics.unitDp,
            ),
            measuredLiveCategoryPaneMinWidthDp,
        ).dp
    } else {
        (v6Metrics.unitDp * 15f).coerceAtLeast(150f).dp
    }
    val manageCategoriesRequester = remember { FocusRequester() }
    val toggleCategoryVisibility: (String) -> Unit = { categoryId ->
        val updated = if (categoryId in hiddenCategoryIds) {
            hiddenCategoryIds - categoryId
        } else {
            hiddenCategoryIds + categoryId
        }
        hiddenCategoryIds = updated
        context.saveLiveHiddenCategoryIds(updated, managerScope)
    }
    val remembered = navigationMemory.position(MainDestination.LIVE)
    val rememberedIndex = remembered.itemIndex.coerceIn(0, visible.lastIndex.coerceAtLeast(0))
    val liveTvViewportScopeKey = remember(
        liveProfileScope,
        state.selectedCategoryId,
        state.searchQuery,
    ) {
        liveTvViewportContextKey(
            accountId = liveProfileScope?.accountId,
            profileId = liveProfileScope?.profileId,
            categoryId = state.selectedCategoryId,
            searchQuery = state.searchQuery,
        )
    }
    val liveTvViewportRestoreLock = remember { LiveTvViewportRestoreLock() }
    val previewState = remember(catalog, state.selectedCategoryId) { mutableStateOf<ContentItem?>(null) }
    var liveTvFocusedChannelId by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(state.selectedCategoryId, state.searchQuery) {
        liveTvFocusedChannelId = null
    }
    val channelRequester = remember { FocusRequester() }
    val playRequester = remember { FocusRequester() }
    val favoriteRequester = remember { FocusRequester() }
    var liveFavoriteMutation by remember { mutableStateOf(LiveFavoriteMutationState()) }
    LaunchedEffect(state.selectedCategoryId, catalog) {
        liveFavoriteMutation = liveFavoriteMutation.clear()
    }
    fun beginLiveFavoriteRemoval(
        origin: LiveFavoriteMutationOrigin,
        channel: ContentItem,
        fallbackKey: String?,
    ) {
        val (nextState, intent) = liveFavoriteMutation.begin(
            origin = origin,
            removedKey = liveChannelKey(channel),
            fallbackKey = fallbackKey,
        )
        liveFavoriteMutation = nextState
        onToggleFavoriteWithResult(channel) { outcome ->
            liveFavoriteMutation = liveFavoriteMutation.onOutcome(intent.id, outcome.status)
        }
    }
    val categoryFocusRestoreController = remember { CategoryFocusRestoreController() }
    // Accepted Live catalog error classification: typed validated connectivity plus the real
    // server error, rendered by the shared MoviesErrorNotice family with the actual Live refresh
    // callback. Cached channels, category, item and scroll identity stay intact.
    val liveNetworkUsable by rememberUsableNetworkState()
    val liveFailure = state.catalogFailures[ContentType.LIVE]
    val liveErrorMessage = liveFailure?.message ?: state.errorMessage
    val liveError = liveErrorMessage != null
    val liveOfflineError = liveError && !liveNetworkUsable
    val liveErrorCopy = liveCatalogErrorCopy(offline = liveOfflineError, serverMessage = liveErrorMessage)
    val noticeRetryRequester = remember { FocusRequester() }
    val refreshRequester = remember { FocusRequester() }
    var noticeRetryFocused by remember { mutableStateOf(false) }
    val noticeWasVisible = remember { mutableStateOf(false) }
    LaunchedEffect(liveError, catalog) {
        val noticeVisible = liveError && catalog != null
        if (noticeWasVisible.value && !noticeVisible && noticeRetryFocused) {
            withFrameNanos { }
            val restored = runCatching { refreshRequester.requestFocus() }.getOrDefault(false)
            if (!restored) categoryFocusRestoreController.requestFromSource()
        }
        noticeWasVisible.value = noticeVisible
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = rememberedIndex)
    val liveListSaveFocusRequester = remember { FocusRequester() }
    val focusedChannelIndex = remember(visible) { intArrayOf(rememberedIndex) }
    val liveFocusOwner = remember { LiveFocusRequestOwner() }
    // TV Live saves the actual first-visible viewport only at departure (short OK open or
    // composition exit); it never writes viewport state per frame and never overwrites the
    // focused channel identity stored by row focus.
    val captureLiveTvViewport: () -> Unit = {
        if (isTv) {
            val exact = exactVisible
            if (exact != null && exact === visible) {
                val layout = listState.layoutInfo
                val layoutKey = liveTvViewportLayoutKey(
                    widthPx = layout.viewportSize.width,
                    heightPx = layout.viewportSize.height,
                    fontScale = liveDensityForPane.fontScale,
                )
                liveTvViewportSnapshot(
                    listState = listState,
                    exact = exact,
                    contextKey = liveTvViewportScopeKey,
                    layoutKey = layoutKey,
                )?.let { snapshot ->
                    if (navigationMemory.position(MainDestination.LIVE).itemKey.isNotBlank()) {
                        navigationMemory.saveLiveViewport(MainDestination.LIVE, snapshot)
                    }
                }
            }
        }
    }
    val latestCaptureLiveTvViewport by rememberUpdatedState(captureLiveTvViewport)
    DisposableEffect(isTv, listState, navigationMemory, liveProfileScope) {
        onDispose {
            if (isTv) latestCaptureLiveTvViewport()
        }
    }
    val selectCategoryAndEnterContent: (String?) -> Unit = { categoryId ->
        if (isTv) {
            val categoryChanged = state.selectedCategoryId != categoryId
            liveFocusOwner.requestCategory(
                categoryId = categoryId,
                focusFirstItem = categoryChanged,
                activatingChipFocused = categoryFocusRestoreController.focusedCategoryId == categoryId,
            )
            if (categoryChanged) {
                navigationMemory.save(MainDestination.LIVE, itemKey = "", itemIndex = 0)
                onSelectCategory(categoryId)
            }
        } else {
            onSelectCategory(categoryId)
        }
    }
    LaunchedEffect(categoryFocusRestoreController.focusedCategoryId, liveFocusOwner.categoryRequest) {
        liveFocusOwner.onCategoryFocusChanged(categoryFocusRestoreController.focusedCategoryId)
    }
    val showTouchPreview = !isTv && adaptiveUi.screenWidthDp >= 600
    LaunchedEffect(listState, visible, isTv) {
        if (isTv) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }.collect { index ->
            visible.getOrNull(index)?.let { navigationMemory.save(MainDestination.LIVE, "${it.type}:${it.id}", index) }
        }
    }
    // Keying this effect on remembered.itemKey made an ordinary favorite/notice recomposition
    // replay entry restoration after focus had saved a newer channel. Navigation memory is an
    // input, not a trigger: only entry composition, category/search transitions, a real content
    // change, or an explicit category handoff may restart this effect.
    val activeLiveFavoriteMutation = liveFavoriteMutation.active
    val rowRemovalHandoff = activeLiveFavoriteMutation
        ?.takeIf { it.origin == LiveFavoriteMutationOrigin.ROW }
    val rowRemovalApplied = rowRemovalHandoff != null &&
        visible.none { liveChannelKey(it) == rowRemovalHandoff.removedKey }
    val removalFallbackIndex = if (rowRemovalApplied) {
        rowRemovalHandoff?.fallbackKey
            ?.let { key -> visible.indexOfFirst { liveChannelKey(it) == key } }
            ?.takeIf { it >= 0 }
    } else {
        null
    }
    val liveFocusKey = if (rowRemovalApplied) {
        removalFallbackIndex?.let { liveChannelKey(visible[it]) }.orEmpty()
    } else if (isTv) {
        val rememberedKeyIndex = if (remembered.itemKey.isNotBlank()) {
            visible.indexOfFirst { liveChannelKey(it) == remembered.itemKey }
        } else {
            -1
        }
        if (rememberedKeyIndex >= 0) {
            remembered.itemKey
        } else {
            visible.getOrNull(
                resolveLiveTvRememberedFocusIndex(visible, remembered.itemKey, remembered.itemIndex),
            )?.let(::liveChannelKey).orEmpty()
        }
    } else {
        remembered.itemKey
    }
    LaunchedEffect(
        exactProjection,
        state.selectedCategoryId,
        state.searchQuery,
        liveFocusOwner.categoryRequest,
        liveFocusOwner.focusRestorationPending,
    ) {
        val exact = exactVisible ?: return@LaunchedEffect
        val exactRememberedIndex = remembered.itemIndex.coerceIn(
            0,
            exact.lastIndex.coerceAtLeast(0),
        )
        previewState.value = resolveLivePreview(
            current = previewState.value,
            visible = exact,
            rememberedItemKey = remembered.itemKey,
            rememberedIndex = exactRememberedIndex,
        )
        val handoff = activeLiveFavoriteMutation
        val handoffApplied = handoff != null &&
            exact.none { liveChannelKey(it) == handoff.removedKey }
        if (handoffApplied) {
            liveFocusOwner.cancelForUserDeparture()
            if (exact.isEmpty()) {
                navigationMemory.save(MainDestination.LIVE, itemKey = "", itemIndex = 0)
                liveFavoriteMutation = liveFavoriteMutation.clear()
                withFrameNanos { }
                categoryFocusRestoreController.requestFromSource()
                return@LaunchedEffect
            }
            // A preview-button removal must keep focus on that button. A row-held removal has
            // already claimed the shell gesture guard and is the only path that takes list focus.
            if (handoff?.origin == LiveFavoriteMutationOrigin.PREVIEW) {
                previewState.value?.let { fallback ->
                    val fallbackIndex = exact.indexOfFirst { it.id == fallback.id }
                    if (fallbackIndex >= 0) {
                        navigationMemory.save(
                            MainDestination.LIVE,
                            liveChannelKey(fallback),
                            fallbackIndex,
                        )
                    }
                }
                liveFavoriteMutation = liveFavoriteMutation.clear()
                return@LaunchedEffect
            }
            if (handoff?.origin == LiveFavoriteMutationOrigin.ROW) {
                val targetIndex = removalFallbackIndex ?: exactRememberedIndex
                if (targetIndex in exact.indices) {
                    val targetKey = liveChannelKey(exact[targetIndex])
                    navigationMemory.save(MainDestination.LIVE, targetKey, targetIndex)
                    if (isTv) {
                        // Wait for the post-removal list layout before reading offsets or
                        // requesting focus; the old row/layout must not satisfy the handoff.
                        snapshotFlow { listState.layoutInfo.totalItemsCount == exact.size }.first { it }
                    }
                    val layout = listState.layoutInfo
                    val targetInfo = layout.visibleItemsInfo.firstOrNull { it.index == targetIndex }
                    val revealDelta = liveRemovalRevealDelta(
                        itemStart = targetInfo?.offset,
                        itemEnd = targetInfo?.let { it.offset + it.size },
                        viewportStart = layout.viewportStartOffset,
                        viewportEnd = layout.viewportEndOffset,
                    )
                    if (targetInfo == null) {
                        listState.scrollToItem(targetIndex)
                        snapshotFlow {
                            listState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
                        }.first { it }
                    } else if (revealDelta != null && revealDelta != 0) {
                        listState.scrollBy(revealDelta.toFloat())
                    }
                    if (isTv) awaitLiveTvChannelRowLayout(listState, exact, targetIndex)
                    withFrameNanos { }
                    val focused = runCatching { channelRequester.requestFocus() }.getOrDefault(false)
                    liveFavoriteMutation = liveFavoriteMutation.clear()
                    if (!focused) categoryFocusRestoreController.requestFromSource()
                } else {
                    navigationMemory.save(MainDestination.LIVE, itemKey = "", itemIndex = 0)
                    liveFavoriteMutation = liveFavoriteMutation.clear()
                    withFrameNanos { }
                    categoryFocusRestoreController.requestFromSource()
                }
                return@LaunchedEffect
            }
        }
        // A pending preview removal keeps the button focus. A row intent that has not yet been
        // observed must not replay a list restoration from the disappearing key.
        if (handoff != null && !handoffApplied) {
            liveFocusOwner.cancelForUserDeparture()
            if (exact.isEmpty()) {
                navigationMemory.save(MainDestination.LIVE, itemKey = "", itemIndex = 0)
                liveFavoriteMutation = liveFavoriteMutation.clear()
                withFrameNanos { }
                categoryFocusRestoreController.requestFromSource()
            }
            return@LaunchedEffect
        }
        if (exact.isEmpty()) return@LaunchedEffect

        val rememberedFocusIndex = if (isTv) {
            resolveLiveTvRememberedFocusIndex(exact, remembered.itemKey, remembered.itemIndex)
        } else {
            remembered.itemIndex
        }
        val attemptToken = liveFocusOwner.attemptToken()
        val decision = decideLiveFocusDecision(
            exactAvailable = true,
            exactItemCount = exact.size,
            categoryRequest = liveFocusOwner.categoryRequest,
            selectedCategoryId = state.selectedCategoryId,
            searchQuery = state.searchQuery,
            rememberedItemKey = remembered.itemKey,
            rememberedIndex = rememberedFocusIndex,
            liveLoading = ContentType.LIVE in state.loadingTypes,
            restorationPending = liveFocusOwner.focusRestorationPending,
            categoryBarFocused = categoryFocusRestoreController.focusedCategoryId != null,
        )
        if (decision is LiveFocusDecision.Focus) {
            if (isTv && decision.requestId == null) {
                snapshotFlow {
                    val layout = listState.layoutInfo
                    layout.totalItemsCount == exact.size &&
                        layout.viewportSize.width > 0 &&
                        layout.viewportSize.height > 0
                }.first { it }
                if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                val layout = listState.layoutInfo
                val layoutKey = liveTvViewportLayoutKey(
                    widthPx = layout.viewportSize.width,
                    heightPx = layout.viewportSize.height,
                    fontScale = liveDensityForPane.fontScale,
                )
                val restore = resolveLiveTvViewportRestore(
                    remembered = remembered,
                    exact = exact,
                    contextKey = liveTvViewportScopeKey,
                    layoutKey = layoutKey,
                )
                if (restore != null) {
                    liveTvViewportRestoreLock.suppressBringIntoView = true
                    var restored = false
                    var exactViewportRestored = false
                    try {
                        listState.scrollToItem(restore.index, restore.scrollOffset)
                        var exactViewport = awaitLiveTvFirstVisibleLayout(listState, exact, restore.index, restore.scrollOffset)
                        if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                        val focusAttached = listState.layoutInfo.visibleItemsInfo.any {
                            it.index == decision.index &&
                                it.key == exact[decision.index].id &&
                                it.size > 0
                        }
                        if (focusAttached) {
                            awaitLiveTvChannelRowLayout(listState, exact, decision.index)
                            if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                            withFrameNanos { }
                            if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                            val focused = runCatching { channelRequester.requestFocus() }.getOrDefault(false)
                            withFrameNanos { }
                            if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                            if (exactViewport && !liveTvFirstVisibleMatches(
                                    listState,
                                    restore.index,
                                    restore.scrollOffset,
                                    exact.size,
                                )
                            ) {
                                listState.scrollToItem(restore.index, restore.scrollOffset)
                                exactViewport = awaitLiveTvFirstVisibleLayout(listState, exact, restore.index, restore.scrollOffset)
                                if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
                            }
                            val targetStillAttached = listState.layoutInfo.visibleItemsInfo.any {
                                it.index == decision.index &&
                                    it.key == exact[decision.index].id &&
                                    it.size > 0
                            }
                            if (exactViewport || targetStillAttached) {
                                liveFocusOwner.completeFocus(attemptToken, decision.requestId, focused)
                                restored = true
                                exactViewportRestored = exactViewport
                            }
                        }
                    } finally {
                        liveTvViewportRestoreLock.suppressBringIntoView = false
                    }
                    if (restored) {
                        if (!exactViewportRestored) {
                            navigationMemory.clearLiveViewport(MainDestination.LIVE)
                        }
                        return@LaunchedEffect
                    }
                    navigationMemory.clearLiveViewport(MainDestination.LIVE)
                } else if (remembered.viewportItemKey.isNotBlank()) {
                    navigationMemory.clearLiveViewport(MainDestination.LIVE)
                }
            }
            listState.scrollToItem(decision.index)
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.any { it.index == decision.index }
            }.first { it }
            if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
            if (isTv) {
                awaitLiveTvChannelRowLayout(listState, exact, decision.index)
                if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
            }
            withFrameNanos { }
            if (!liveFocusOwner.isCurrent(attemptToken)) return@LaunchedEffect
            val focused = runCatching { channelRequester.requestFocus() }.getOrDefault(false)
            liveFocusOwner.completeFocus(attemptToken, decision.requestId, focused)
        }
    }
    // Loading changes alone may complete an exact-empty category request, but this effect never
    // scrolls or requests channel focus.
    LaunchedEffect(
        exactProjection,
        state.selectedCategoryId,
        state.searchQuery,
        state.loadingTypes,
        liveFocusOwner.categoryRequest,
        liveFocusOwner.focusRestorationPending,
    ) {
        val exact = exactVisible ?: return@LaunchedEffect
        if (exact.isNotEmpty()) return@LaunchedEffect
        val decision = decideLiveFocusDecision(
            exactAvailable = true,
            exactItemCount = 0,
            categoryRequest = liveFocusOwner.categoryRequest,
            selectedCategoryId = state.selectedCategoryId,
            searchQuery = state.searchQuery,
            rememberedItemKey = remembered.itemKey,
            rememberedIndex = remembered.itemIndex,
            liveLoading = ContentType.LIVE in state.loadingTypes,
            restorationPending = liveFocusOwner.focusRestorationPending,
            categoryBarFocused = categoryFocusRestoreController.focusedCategoryId != null,
        )
        if (decision is LiveFocusDecision.CompleteRequest) {
            liveFocusOwner.completeEmptyRequest(decision.requestId)
        }
    }
    LaunchedEffect(state.selectedCategoryId, hiddenCategoryIds) {
        val selected = state.selectedCategoryId
        val hiddenSelected = selected != null &&
            selected != LIVE_TV_PRO_MAIN_FAVORITES_CATEGORY &&
            selected != LIVE_TV_PRO_MAIN_CONTINUE_CATEGORY &&
            selected != LIVE_TV_PRO_MAIN_RECENT_CATEGORY &&
            selected in hiddenCategoryIds
        if (hiddenSelected) {
            liveFocusOwner.cancelForUserDeparture()
            navigationMemory.save(MainDestination.LIVE, itemKey = "", itemIndex = 0)
            onSelectCategory(null)
        }
    }
    LaunchedEffect(showCategoryManager) {
        if (!showCategoryManager && restoreManagerEntryFocus) {
            withFrameNanos { }
            runCatching { manageCategoriesRequester.requestFocus() }
            restoreManagerEntryFocus = false
        }
    }

    BackHandler(enabled = showLiveCategoryDrawer) {
        showLiveCategoryDrawer = false
        runCatching { liveCategoriesTriggerRequester.requestFocus() }
    }
    val liveDensity = LocalDensity.current
    var liveRootBoundsInWindow by remember { mutableStateOf(Rect.Zero) }
    val livePanePlan = v6LocalPanePlan(
        paneBoundsPx = v6Metrics.paneBoundsPx,
        rootBoundsPx = liveRootBoundsInWindow,
        density = liveDensity.density,
        posture = v6Metrics.posture,
        hasSeparatingFeature = v6Metrics.hasSeparatingFeature,
        fallbackWidthDp = v6Metrics.usableWidthDp,
        fallbackHeightDp = v6Metrics.usableHeightDp,
        minPrimaryWidthDp = 240f,
        minSecondaryWidthDp = 200f,
    )
    val liveBookSplit = livePanePlan.mode == V6ScreenPaneMode.BOOK_SPLIT
    val liveTabletopStack = livePanePlan.mode == V6ScreenPaneMode.TABLETOP_STACK
    val liveSingleLargestPane = livePanePlan.mode == V6ScreenPaneMode.SINGLE_LARGEST
    val liveWideThreeColumn = !isTv && !liveBookSplit && !liveTabletopStack &&
        !liveSingleLargestPane &&
        v6Metrics.usableWidthDp >= 1060f &&
        v6Metrics.usableHeightDp >= 500f
    val showPersistentCategoryPane = isTv || liveWideThreeColumn
    val liveTwoPane = !isTv && !liveBookSplit && !liveTabletopStack &&
        !liveSingleLargestPane && !liveWideThreeColumn &&
        v6Metrics.usableWidthDp > v6Metrics.usableHeightDp &&
        v6Metrics.usableWidthDp >= 600f
    val liveEmptyCopy = remember(catalog, state.selectedCategoryId, state.searchQuery, isTv) {
        liveEmptyNotice(catalog, state.selectedCategoryId, state.searchQuery, isTv)
    }
    val liveTvHeadlineTitle = remember(state.selectedCategoryId, serverCategories, countServerCategories) {
        when (state.selectedCategoryId) {
            null -> "كل القنوات"
            FAVORITES_CATEGORY_ID -> "المفضلة"
            LIVE_TV_PRO_MAIN_RECENT_CATEGORY,
            LIVE_TV_PRO_MAIN_CONTINUE_CATEGORY -> "متابعة المشاهدة"
            else -> (
                serverCategories.firstOrNull { it.id == state.selectedCategoryId }
                    ?: countServerCategories.firstOrNull { it.id == state.selectedCategoryId }
                )?.name?.let(::v6DisplayCategoryName) ?: "كل القنوات"
        }
    }
    val activeLivePlaybackChannelId = liveTvActivePlayingChannelId(state)
    val exactPreviewState = remember(previewState, exactVisible) {
        derivedStateOf {
            val preview = previewState.value ?: return@derivedStateOf null
            exactVisible?.firstOrNull { liveChannelKey(it) == liveChannelKey(preview) }
        }
    }
    val liveTvFocusedChannel = if (isTv) {
        val focusedId = liveTvFocusedChannelId
        if (focusedId != null) exactVisible?.firstOrNull { it.id == focusedId } else null
    } else {
        null
    }
    val liveTvFocusedFavorite = liveTvFocusedChannel?.let(favorites::contains) == true
    val liveTvHintStripItems = remember(liveTvFocusedChannel?.id, liveTvFocusedFavorite, isTv) {
        if (isTv) liveTvHintItems(liveTvFocusedChannel, liveTvFocusedFavorite) else emptyList()
    }
    val liveTvPreviewForHints = exactPreviewState.value
    val liveTvPreviewHintFavorite = liveTvPreviewForHints?.let(favorites::contains) == true
    val liveTvReservedHintItems = remember(liveTvPreviewForHints?.id, liveTvPreviewHintFavorite) {
        liveTvHintItems(liveTvPreviewForHints, liveTvPreviewHintFavorite)
    }
    val liveListShape = RoundedCornerShape(
        (v6Metrics.unitDp * 1.25f).coerceIn(12f, 20f).dp,
    )
    val manageLiveCategories: () -> Unit = {
        liveFocusOwner.cancelForUserDeparture()
        managerScope = context.liveCategoryStateScope()
        restoreManagerEntryFocus = true
        showCategoryManager = true
    }
    val onPreviewToggleFavorite: (ContentItem) -> Unit = { channel ->
        if (
            isTv &&
            state.selectedCategoryId == FAVORITES_CATEGORY_ID &&
            favorites.contains(channel)
        ) {
            beginLiveFavoriteRemoval(
                origin = LiveFavoriteMutationOrigin.PREVIEW,
                channel = channel,
                fallbackKey = null,
            )
        } else {
            liveFavoriteMutation = liveFavoriteMutation.clear()
            onToggleFavorite(channel)
        }
    }
    // Any focus leaving the Live screen is a deliberate departure, including the navigation
    // rail. The first focus gain is required so initial composition on another surface cannot
    // consume entry restoration before it starts.
    var liveContentHadFocus by remember { mutableStateOf(false) }

    @Composable
    fun LiveHeaderBlock() {
        Box(
            Modifier.onFocusChanged {
                if (it.hasFocus) liveFocusOwner.cancelForUserDeparture()
            },
        ) {
            V6CatalogHeader(
                title = "البث المباشر",
                resultsLabel = if (isTv) liveTvHeadlineTitle else "البث المباشر",
                resultCount = visible.size,
                query = state.searchQuery,
                onSearch = onSearch,
                searchExpanded = liveSearchExpanded,
                onSearchExpandedChange = {
                    liveSearchExpanded = it
                    if (!it) liveSearchEditing = false
                },
                searchEditing = liveSearchEditing,
                onSearchEditingChange = { liveSearchEditing = it },
                onSearchDone = { liveSearchEditing = false },
                onRefresh = onRefresh,
                isTv = isTv,
                refreshRequester = refreshRequester,
                countUnit = "قناة",
                onOpenCategories = if (!isTv && !showPersistentCategoryPane) {
                    { showLiveCategoryDrawer = true }
                } else {
                    null
                },
                categoriesOpen = showLiveCategoryDrawer,
                categoriesRequester = liveCategoriesTriggerRequester,
                downOverrideRequester = noticeRetryRequester.takeIf { liveError && catalog != null },
                onMoveToCategories = if (isTv) {
                    categoryFocusRestoreController::requestFromSource
                } else {
                    null
                },
                tvLiveAstra = isTv,
            )
        }
        if (liveError && catalog != null) {
            Spacer(Modifier.height(9.dp))
            MoviesErrorNotice(
                title = liveErrorCopy.title,
                body = liveErrorCopy.body,
                onRetry = onRefresh,
                isTv = isTv,
                networkFailure = liveOfflineError,
                showRetry = liveFailure?.retryable ?: state.errorRetryable,
                retryRequester = noticeRetryRequester,
                onRetryFocusChanged = {
                    noticeRetryFocused = it
                    if (it) liveFocusOwner.cancelForUserDeparture()
                },
                onRetryUp = { runCatching { refreshRequester.requestFocus() }.getOrDefault(false) },
                onRetryDown = { categoryFocusRestoreController.requestFromSource() },
            )
        }
        Spacer(
            Modifier.height(
                if (isTv) {
                    (v6Metrics.unitDp * LIVE_TV_ASTRA_HEADER_MARGIN_U).dp
                } else {
                    10.dp
                },
            ),
        )
    }

    @Composable
    fun LiveChannelsPane(modifier: Modifier = Modifier) {
        @Composable
        fun ChannelList(
            listModifier: Modifier,
            rowSpacing: androidx.compose.ui.unit.Dp,
            listPadding: PaddingValues,
        ) {
            val inheritedBringIntoViewSpec = LocalBringIntoViewSpec.current
            val liveTvBringIntoViewSpec = remember(inheritedBringIntoViewSpec, liveTvViewportRestoreLock) {
                LiveTvRestorationBringIntoViewSpec(inheritedBringIntoViewSpec, liveTvViewportRestoreLock)
            }
            CompositionLocalProvider(
                LocalBringIntoViewSpec provides if (isTv) liveTvBringIntoViewSpec else inheritedBringIntoViewSpec,
            ) {
            LazyColumn(
                state = listState,
                modifier = listModifier
                    .saveFocusedChildOnExit(liveListSaveFocusRequester)
                    .onPreviewKeyEvent { event ->
                        event.type == KeyEventType.KeyDown &&
                            event.key == Key.DirectionUp &&
                            focusedChannelIndex[0] == 0 &&
                            categoryFocusRestoreController.requestFromSource()
                    },
                verticalArrangement = Arrangement.spacedBy(rowSpacing),
                contentPadding = listPadding,
            ) {
                itemsIndexed(visible, key = { _, channel -> channel.id }) { index, channel ->
                    val key = liveChannelKey(channel)
                    val restore = key == liveFocusKey ||
                        (liveFocusKey.isBlank() && index == rememberedIndex)
                    val selected by remember(previewState, channel.id) {
                        derivedStateOf { isLivePreviewSelected(previewState.value, channel) }
                    }
                    val liveFavoriteRemoval = isTv &&
                        state.selectedCategoryId == FAVORITES_CATEGORY_ID &&
                        favorites.contains(channel)
                    val rowOnLongClick: () -> Unit = {
                        liveFavoriteMutation = liveFavoriteMutation.clear()
                        onToggleFavorite(channel)
                    }
                    val rowOnRemoteLongClick: () -> Unit = {
                        if (liveFavoriteRemoval) {
                            val fallbackKey = liveRemovalHandoff(visible, key)
                                ?.fallbackKey
                            beginFavoritesRemovalLongPress(
                                enabled = true,
                                beginGuard = onFavoritesRemovalStarted,
                                toggleFavorite = {
                                    beginLiveFavoriteRemoval(
                                        origin = LiveFavoriteMutationOrigin.ROW,
                                        channel = channel,
                                        fallbackKey = fallbackKey,
                                    )
                                },
                            )
                        } else {
                            liveFavoriteMutation = liveFavoriteMutation.clear()
                            onToggleFavorite(channel)
                        }
                    }
                    if (isTv) {
                        LiveTvChannelRow(
                            index = index,
                            item = channel,
                            selected = selected,
                            isFavorite = favorites.contains(channel),
                            playing = activeLivePlaybackChannelId == channel.id,
                            onFocused = {
                                liveFocusOwner.cancelForUserDeparture()
                                focusedChannelIndex[0] = index
                                previewState.value = channel
                                liveTvFocusedChannelId = channel.id
                                navigationMemory.save(MainDestination.LIVE, key, index)
                            },
                            onBlur = {
                                if (liveTvFocusedChannelId == channel.id) {
                                    liveTvFocusedChannelId = null
                                }
                            },
                            onClick = {
                                captureLiveTvViewport()
                                onOpen(channel)
                            },
                            onLongClick = rowOnLongClick,
                            onRemoteLongClick = rowOnRemoteLongClick,
                            modifier = Modifier.restoreFocus(restore, channelRequester),
                        )
                    } else {
                        ChannelListItem(
                            item = channel,
                            selected = selected,
                            onFocused = {
                                liveFocusOwner.cancelForUserDeparture()
                                focusedChannelIndex[0] = index
                                previewState.value = channel
                                navigationMemory.save(MainDestination.LIVE, key, index)
                            },
                            onClick = { onOpen(channel) },
                            modifier = Modifier.restoreFocus(restore, channelRequester).focusProperties {
                                left = playRequester
                            },
                            isFavorite = favorites.contains(channel),
                            onLongClick = rowOnLongClick,
                            onRemoteLongClick = rowOnRemoteLongClick,
                        )
                    }
                }
            }
            }
        }
        Box(modifier.testTag("v6-live-channels-pane")) {
            when {
                visible.isEmpty() && exactVisible == null -> LoadingRing(
                    label = "جاري تجهيز القنوات…",
                    modifier = Modifier.align(Alignment.Center),
                )
                visible.isEmpty() -> {
                    val empty = liveEmptyCopy ?: LiveEmptyNotice("لا توجد قنوات متاحة", null)
                    val title = if (liveError) liveErrorCopy.title else empty.title
                    val supporting = if (liveError) liveErrorCopy.body else empty.supportingText
                    V6EmptyState(
                        text = title,
                        supportingText = supporting,
                        iconRes = R.drawable.v6_ic_live,
                    )
                }
                else -> Box(Modifier.fillMaxSize()) {
                    if (isTv) {
                        ChannelList(
                            listModifier = Modifier.fillMaxWidth().fillMaxHeight(),
                            rowSpacing = (v6Metrics.unitDp * 0.4f).dp,
                            listPadding = PaddingValues(0.dp),
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(liveListShape)
                                .background(v6.sheet.copy(alpha = .72f))
                                .border(1.dp, v6.rule, liveListShape)
                                .padding(8.dp),
                        ) {
                            ChannelList(
                                listModifier = Modifier.fillMaxSize(),
                                rowSpacing = 3.dp,
                                listPadding = PaddingValues(bottom = 24.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun LivePreviewPane(modifier: Modifier = Modifier) {
        Box(modifier.testTag("v6-live-preview-pane")) {
            if (catalog != null && visible.isEmpty() && exactVisible?.isEmpty() == true) {
                V6EmptyState(
                    text = "لا توجد قناة للمعاينة",
                    supportingText = if (isTv) null else liveEmptyCopy?.supportingText,
                    iconRes = R.drawable.v6_ic_live,
                )
            } else if (isTv) {
                // TV Live owner amendment: informational image-only preview plus passive hint slot,
                // no focus targets inside the artwork node.
                LiveTvPreviewPane(
                    previewState = exactPreviewState,
                    hintItems = liveTvHintStripItems,
                    reservedHintItems = liveTvReservedHintItems,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LivePreviewStage(
                    previewState = exactPreviewState,
                    favorites = favorites,
                    channelRequester = channelRequester,
                    playRequester = playRequester,
                    favoriteRequester = favoriteRequester,
                    onOpen = onOpen,
                    onToggleFavorite = onPreviewToggleFavorite,
                    onUserFocus = liveFocusOwner::cancelForUserDeparture,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    @Composable
    fun LiveCatalogBody(modifier: Modifier = Modifier) {
        if (showPersistentCategoryPane && catalog != null) {
            val paneGap = (v6Metrics.unitDp * V6_CATALOG_PANE_GAP_U).dp
            val livePersistentInner: @Composable () -> Unit = {
                if (isTv) {
                    // Owner-approved TV Live Astra amendment (2027-01-01): physical-right
                    // category pane 17U + gap 2.35U; centre lightweight channel list; physical-left
                    // image-only 16:9 preview. Conflicting 24/36/40 geometry is superseded here.
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val geometry = liveTvAstraGeometryDp(
                            contentWidthDp = maxWidth.value,
                            unitDp = v6Metrics.unitDp,
                        )
                        Row(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .width(geometry.categoryWidthDp.dp)
                                    .fillMaxHeight()
                                    .testTag("v6-live-category-pane"),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .padding(
                                            end = (v6Metrics.unitDp * LIVE_TV_ASTRA_CATEGORY_PADDING_U).dp,
                                        ),
                                ) {
                                    LiveV6CategoryPane(
                                        allCategories = catalog.categories,
                                        serverCategories = visibleServerCategories,
                                        selectedId = state.selectedCategoryId,
                                        onSelect = selectCategoryAndEnterContent,
                                        isTv = isTv,
                                        focusRestoreController = categoryFocusRestoreController,
                                        initialAllFocusRequester = initialAllFocusRequester,
                                        initialAllFocusPending = initialAllFocusPending,
                                        noticeRetryRequester = noticeRetryRequester.takeIf { liveError && catalog != null },
                                        onManageCategories = manageLiveCategories,
                                        manageCategoriesRequester = manageCategoriesRequester,
                                        counts = liveCategoryCounts,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    Modifier
                                        .align(AbsoluteAlignment.CenterLeft)
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(v6.rule),
                                )
                            }
                            Spacer(Modifier.width(geometry.gapDp.dp))
                            Column(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            ) {
                                LiveHeaderBlock()
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = (v6Metrics.unitDp * LIVE_TV_ASTRA_AIR_PADDING_U).dp,
                                        )
                                        .padding(
                                            top = (v6Metrics.unitDp * LIVE_TV_ASTRA_AIR_PADDING_U).dp,
                                        ),
                                    horizontalArrangement = Arrangement.spacedBy(
                                        (v6Metrics.unitDp * LIVE_TV_ASTRA_AIR_GAP_U).dp,
                                    ),
                                ) {
                                    // RTL Row: first child is physical RIGHT = centre channel
                                    // list; physical LEFT = image-only artwork preview.
                                    LiveChannelsPane(
                                        Modifier
                                            .weight(LIVE_TV_ASTRA_CHANNELS_WEIGHT)
                                            .fillMaxHeight(),
                                    )
                                    LivePreviewPane(
                                        Modifier
                                            .weight(LIVE_TV_ASTRA_PREVIEW_WEIGHT)
                                            .fillMaxHeight(),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Accepted non-TV wide three-column layout preserved unchanged.
                    Row(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .width(liveCategoryPaneWidth)
                                .fillMaxHeight()
                                .padding(end = paneGap)
                                .testTag("v6-live-category-pane"),
                        ) {
                            LiveV6CategoryPane(
                                allCategories = catalog.categories,
                                serverCategories = visibleServerCategories,
                                selectedId = state.selectedCategoryId,
                                onSelect = selectCategoryAndEnterContent,
                                isTv = isTv,
                                focusRestoreController = categoryFocusRestoreController,
                                initialAllFocusRequester = initialAllFocusRequester,
                                initialAllFocusPending = initialAllFocusPending,
                                noticeRetryRequester = noticeRetryRequester.takeIf { liveError && catalog != null },
                                onManageCategories = manageLiveCategories,
                                manageCategoriesRequester = manageCategoriesRequester,
                                counts = liveCategoryCounts,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(Modifier.width(1.dp).fillMaxHeight().background(v6.utility))
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(start = paneGap),
                        ) {
                            LiveHeaderBlock()
                            Row(
                                Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                LiveChannelsPane(
                                    Modifier.weight(1f).fillMaxHeight().padding(bottom = 12.dp),
                                )
                                LivePreviewPane(
                                    Modifier.weight(1.55f).fillMaxHeight().padding(bottom = 12.dp),
                                )
                            }
                        }
                    }
                }
            }
            Box(
                modifier
                    .fillMaxSize()
                    .padding(
                        start = catalogHorizontalPadDp.dp,
                        end = catalogHorizontalPadDp.dp,
                        top = if (isTv) {
                            (v6Metrics.unitDp * LIVE_TV_ASTRA_TOP_PADDING_U).dp
                        } else {
                            catalogTopPadDp.dp
                        },
                        bottom = if (isTv) {
                            (v6Metrics.unitDp * LIVE_TV_ASTRA_BOTTOM_PADDING_U).dp
                        } else {
                            catalogBottomPadDp.dp
                        },
                    ),
            ) {
                livePersistentInner()
            }
        } else {
            Column(modifier) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .then(
                            if (isTv) {
                                Modifier.padding(
                                    start = TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP.dp,
                                    top = tvSafeInsets.verticalDp.dp,
                                )
                            } else {
                                Modifier.padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING)
                            },
                        ),
                ) {
                    LiveHeaderBlock()
                }
                when {
                    catalog == null && ContentType.LIVE in state.loadingTypes -> LoadingRing(
                        label = "جاري تحميل القنوات…",
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 90.dp),
                    )
                    catalog == null && liveError -> MoviesOfflineEmptyState(
                        onRetry = onRefresh,
                        modifier = Modifier.padding(top = 40.dp),
                        title = liveErrorCopy.title,
                        body = liveErrorCopy.body,
                        networkFailure = liveOfflineError,
                        showRetry = liveFailure?.retryable ?: state.errorRetryable,
                    )
                    liveTwoPane -> Row(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // RTL Row: first child is physical RIGHT = channels; preview is physical LEFT.
                        LiveChannelsPane(
                            Modifier.weight(1f).fillMaxHeight().padding(bottom = 12.dp),
                        )
                        LivePreviewPane(
                            Modifier.weight(1.15f).fillMaxHeight().padding(bottom = 12.dp),
                        )
                    }
                    catalog != null -> {
                        if (visible.isEmpty()) {
                            val empty = liveEmptyCopy ?: LiveEmptyNotice("لا توجد قنوات متاحة", null)
                            V6EmptyState(
                                text = if (liveError) liveErrorCopy.title else empty.title,
                                supportingText = if (liveError) liveErrorCopy.body else empty.supportingText,
                                iconRes = R.drawable.v6_ic_live,
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.saveFocusedChildOnExit(liveListSaveFocusRequester),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                contentPadding = PaddingValues(bottom = 24.dp),
                            ) {
                                if (showTouchPreview) {
                                    item(key = "live_touch_preview") {
                                        val preview = exactPreviewState.value ?: exactVisible?.firstOrNull()
                                        if (preview != null) {
                                            LiveStage(
                                                item = preview,
                                                isFavorite = favorites.contains(preview),
                                                channelRequester = channelRequester,
                                                playRequester = playRequester,
                                                favoriteRequester = favoriteRequester,
                                                onWatch = { onOpen(preview) },
                                                onToggleFavorite = { onToggleFavorite(preview) },
                                                onUserFocus = liveFocusOwner::cancelForUserDeparture,
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                                itemsIndexed(visible, key = { _, channel -> channel.id }) { index, channel ->
                                    ChannelListItem(
                                        item = channel,
                                        selected = false,
                                        onFocused = {
                                            liveFocusOwner.cancelForUserDeparture()
                                            previewState.value = channel
                                            navigationMemory.save(MainDestination.LIVE, "${channel.type}:${channel.id}", index)
                                        },
                                        onClick = { onOpen(channel) },
                                        isFavorite = favorites.contains(channel),
                                        onLongClick = {
                                            liveFavoriteMutation = liveFavoriteMutation.clear()
                                            onToggleFavorite(channel)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                if (bounds != liveRootBoundsInWindow) liveRootBoundsInWindow = bounds
            }
            .onFocusChanged { focusState ->
                if (focusState.hasFocus) {
                    liveContentHadFocus = true
                } else if (liveContentHadFocus) {
                    liveContentHadFocus = false
                    liveFocusOwner.cancelForUserDeparture()
                }
            },
        contentAlignment = AbsoluteAlignment.TopLeft,
    ) {
        when {
            liveBookSplit && catalog != null -> {
                val right = livePanePlan.primary
                val left = livePanePlan.secondary ?: livePanePlan.primary
                Box(
                    Modifier
                        .absoluteOffset(right.leftDp.dp, right.topDp.dp)
                        .size(right.widthDp.dp, right.heightDp.dp)
                        .testTag("v6-live-book-right"),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = (v6Metrics.unitDp * 0.55f).dp),
                    ) {
                        LiveHeaderBlock()
                        when {
                            catalog == null && ContentType.LIVE in state.loadingTypes -> LoadingRing(
                                label = "جاري تحميل القنوات…",
                                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 90.dp),
                            )
                            catalog == null && liveError -> MoviesOfflineEmptyState(
                                onRetry = onRefresh,
                                modifier = Modifier.padding(top = 40.dp),
                                title = liveErrorCopy.title,
                                body = liveErrorCopy.body,
                                networkFailure = liveOfflineError,
                                showRetry = liveFailure?.retryable ?: state.errorRetryable,
                            )
                            else -> LiveChannelsPane(
                                Modifier.weight(1f).fillMaxWidth().padding(bottom = 12.dp),
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .absoluteOffset(left.leftDp.dp, left.topDp.dp)
                        .size(left.widthDp.dp, left.heightDp.dp)
                        .padding((v6Metrics.unitDp * 0.55f).dp)
                        .testTag("v6-live-book-left"),
                ) {
                    LivePreviewPane(Modifier.fillMaxSize())
                }
            }
            liveTabletopStack || liveSingleLargestPane -> {
                val lower = livePanePlan.primary
                if (liveTabletopStack) {
                    livePanePlan.secondary?.let { upper ->
                        Box(
                            Modifier
                                .absoluteOffset(upper.leftDp.dp, upper.topDp.dp)
                                .size(upper.widthDp.dp, upper.heightDp.dp)
                                .testTag("v6-live-tabletop-context"),
                        ) {
                            V6PaneContextSurface(
                                title = previewState.value?.let { v6DisplayChannelName(it.name) }
                                    ?: "البث المباشر",
                                isTv = isTv,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .absoluteOffset(lower.leftDp.dp, lower.topDp.dp)
                        .size(lower.widthDp.dp, lower.heightDp.dp)
                        .testTag("v6-live-interactive-pane"),
                ) {
                    LiveCatalogBody(Modifier.fillMaxSize())
                }
            }
            else -> LiveCatalogBody(Modifier.fillMaxSize())
        }
    }
    if (showLiveCategoryDrawer) {
        val unit = v6Metrics.unitDp
        val closeDrawer: () -> Unit = {
            showLiveCategoryDrawer = false
            runCatching { liveCategoriesTriggerRequester.requestFocus() }
        }
        val openDrawerManage: () -> Unit = {
            liveFocusOwner.cancelForUserDeparture()
            managerScope = context.liveCategoryStateScope()
            restoreManagerEntryFocus = true
            showCategoryManager = true
        }
        val drawerSafePane: V6PaneRect? = when (livePanePlan.mode) {
            V6ScreenPaneMode.BOOK_SPLIT,
            V6ScreenPaneMode.TABLETOP_STACK,
            V6ScreenPaneMode.SINGLE_LARGEST,
            -> livePanePlan.primary
            else -> null
        }
        val liveRootLeftDp = if (liveRootBoundsInWindow.width > 1f) {
            liveRootBoundsInWindow.left / liveDensity.density
        } else {
            0f
        }
        val drawerPaneModifier = if (drawerSafePane != null) {
            val safeLeft = maxOf(drawerSafePane.leftDp, v6Metrics.insets.leftDp - liveRootLeftDp)
            val safeRight = minOf(
                drawerSafePane.rightDp,
                v6Metrics.widthDp - v6Metrics.insets.rightDp - liveRootLeftDp,
            ).coerceAtLeast(safeLeft + 1f)
            Modifier
                .absoluteOffset(safeLeft.dp, drawerSafePane.topDp.dp)
                .size((safeRight - safeLeft).dp, drawerSafePane.heightDp.dp)
                .testTag("v6-live-category-drawer-pane")
        } else {
            Modifier.fillMaxSize()
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = AbsoluteAlignment.TopLeft,
        ) {
            // Full-window sibling backdrop: physical taps outside dismiss without merging semantics.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xA8030303))
                    .pointerInput(Unit) { detectTapGestures { closeDrawer() } },
            )
            BoxWithConstraints(
                modifier = drawerPaneModifier,
                contentAlignment = AbsoluteAlignment.CenterRight,
            ) {
                val sheetShape = RoundedCornerShape((unit * 1.85f).coerceIn(12f, 30f).dp)
                val preferredWidth = if (catalogFamily == AstraDeviceFamily.PHONE_FLAT) unit * 30f else unit * 27f
                // A constrained fold pane already excludes horizontal safe insets; continuous
                // layouts keep their accepted margin while respecting any non-zero horizontal inset.
                val leftPadDp = if (drawerSafePane != null) {
                    unit * 0.65f
                } else {
                    astraAppliedInset(unit * 0.65f, v6Metrics.insets.leftDp)
                }
                val rightPadDp = if (drawerSafePane != null) {
                    unit * 0.65f
                } else {
                    astraAppliedInset(unit * 0.65f, v6Metrics.insets.rightDp)
                }
                val availableWidth = (maxWidth - (leftPadDp + rightPadDp).dp).coerceAtLeast(160.dp)
                val sheetWidth = if (catalogFamily == AstraDeviceFamily.PHONE) {
                    availableWidth
                } else {
                    minOf(availableWidth, preferredWidth.dp)
                }
                Column(
                    modifier = Modifier
                        .absolutePadding(
                            left = leftPadDp.dp,
                            right = rightPadDp.dp,
                            top = (unit * 0.65f).dp,
                            bottom = (unit * 0.65f).dp,
                        )
                        .width(sheetWidth.coerceAtLeast(160.dp))
                        .fillMaxHeight()
                        .clip(sheetShape)
                        .background(v6.sheet)
                        .border(1.dp, v6.rule, sheetShape)
                        .pointerInput(Unit) { detectTapGestures { } }
                        .padding(
                            horizontal = (unit * 0.95f).coerceIn(12f, 22f).dp,
                            vertical = (unit * 0.85f).coerceIn(10f, 20f).dp,
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("v6-live-category-drawer-header")
                            .heightIn(min = (unit * 3.3f).coerceIn(46f, 64f).dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "اختيار الفئة",
                            color = v6.text,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width((unit * 0.42f).coerceIn(4f, 10f).dp))
                        V6ShellGlyphButton(
                            painterRes = R.drawable.v6_header_ic_arrange,
                            label = "ادارة الفئات",
                            selected = false,
                            onClick = openDrawerManage,
                            modifier = Modifier.focusRequester(manageCategoriesRequester),
                            visualSizeDp = v6CatalogLocalControlSizeDp(unit),
                            touchMinimum = true,
                            isTelevision = false,
                            headerUtility = true,
                        )
                        Spacer(Modifier.weight(1f))
                        V6ShellGlyphButton(
                            painterRes = R.drawable.v6_header_ic_close,
                            label = "اغلاق",
                            selected = false,
                            onClick = closeDrawer,
                            visualSizeDp = v6CatalogLocalControlSizeDp(unit),
                            touchMinimum = true,
                            isTelevision = false,
                            headerUtility = true,
                        )
                    }
                    LiveV6CategoryPane(
                        allCategories = catalog?.categories.orEmpty(),
                        serverCategories = visibleServerCategories,
                        selectedId = state.selectedCategoryId,
                        onSelect = { categoryId ->
                            showLiveCategoryDrawer = false
                            selectCategoryAndEnterContent(categoryId)
                        },
                        isTv = false,
                        focusRestoreController = categoryFocusRestoreController,
                        initialAllFocusRequester = initialAllFocusRequester,
                        initialAllFocusPending = initialAllFocusPending,
                        noticeRetryRequester = noticeRetryRequester.takeIf { liveError && catalog != null },
                        onManageCategories = openDrawerManage,
                        manageCategoriesRequester = manageCategoriesRequester,
                        counts = liveCategoryCounts,
                        modifier = Modifier.fillMaxSize(),
                        showHeader = false,
                        requestInitialFocus = true,
                    )
                }
            }
        }
    }
    if (showCategoryManager) {
        CategoryManagerDialog(
            categories = serverCategories,
            hiddenIds = hiddenCategoryIds,
            onToggle = toggleCategoryVisibility,
            onDismiss = {
                showCategoryManager = false
                managerScope = null
            },
            title = "ادارة الفئات",
            emptyText = "لا توجد فئات",
            liveStyle = true,
            onCommitOrder = { ids ->
                committedOrderIds = ids
                context.saveLiveCommittedCategoryOrderIds(managerScope, ids)
            },
            centeredTvPanel = isTv,
            foldSafePane = liveBookSplit || liveTabletopStack || liveSingleLargestPane,
        )
    }
}

/** Ordered real artwork for the TV Live preview: item backdrop first, then contained poster. */
internal fun liveTvPreviewArtworkCandidates(item: ContentItem): List<String> =
    homeHeroArtworkCandidates(
        metadataArtwork = null,
        itemBackdrop = item.backdropUrl,
        itemPoster = item.posterUrl,
    )

internal const val LIVE_TV_ASTRA_PREVIEW_HINT_GAP_U = 0.6f
private const val LIVE_TV_HINT_KEYCAP_VERTICAL_PADDING_DP = 2f
private const val LIVE_TV_HINT_STACK_GAP_DP = 4f

/**
 * Passive TV Live remote hints directly below the artwork (owner amendment 2027-01-02):
 * playback physically right, favorite action physically left; the favorite action is derived
 * from the actual focused channel and authoritative favorite membership.
 */
internal fun liveTvHintItems(
    focusedChannel: ContentItem?,
    isFavorite: Boolean,
): List<RemoteHintItem> = if (focusedChannel == null) {
    emptyList()
} else {
    listOf(
        RemoteHintItem("OK", "تشغيل القناة"),
        if (isFavorite) {
            RemoteHintItem("OK", "ازالة من المفضلة", qualifier = "مطولا")
        } else {
            RemoteHintItem("OK", "اضافة الى المفضلة", qualifier = "مطولا")
        },
    )
}

/**
 * Height reserved for the passive hint slot when hints are hidden on non-channel focus so the
 * centered artwork does not jump. Mirrors RemoteHintStrip's measured one-row vs adaptive stacked
 * height using the shared 10sp/14sp tokens and keycap padding; once rendered, the actual measured
 * height is reused for exact stability.
 */
internal fun liveTvHintSlotHeightDp(
    itemCount: Int,
    requiredWidthDp: Float,
    availableWidthDp: Float,
    lineHeightDp: Float,
): Float {
    if (itemCount <= 0) return 0f
    val oneRowHeightDp = lineHeightDp + LIVE_TV_HINT_KEYCAP_VERTICAL_PADDING_DP
    val fitsSingleRow = availableWidthDp <= 0f || requiredWidthDp <= availableWidthDp
    return if (fitsSingleRow) {
        oneRowHeightDp
    } else {
        oneRowHeightDp * itemCount + LIVE_TV_HINT_STACK_GAP_DP * (itemCount - 1)
    }
}

@Composable
private fun LiveTvHintSlot(
    items: List<RemoteHintItem>,
    reservedItems: List<RemoteHintItem>,
    lastMeasuredHeightPx: Int,
    onHeightMeasured: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    if (items.isNotEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .onSizeChanged { onHeightMeasured(it.height) },
        ) {
            RemoteHintStrip(
                items = items,
                barTestTag = "v6-live-tv-hint-strip",
                groupTestTag = "v6-live-tv-hint-group",
            )
        }
    } else if (reservedItems.isNotEmpty()) {
        val requiredWidthDp = rememberRemoteHintStripRequiredWidthDp(reservedItems)
        BoxWithConstraints(modifier.fillMaxWidth()) {
            val lineHeightDp = with(density) { REMOTE_HINT_LINE_HEIGHT_SP.sp.toDp().value }
            val fallbackHeightDp = liveTvHintSlotHeightDp(
                itemCount = reservedItems.size,
                requiredWidthDp = requiredWidthDp,
                availableWidthDp = maxWidth.value,
                lineHeightDp = lineHeightDp,
            )
            val reservedHeightDp = if (lastMeasuredHeightPx > 0) {
                with(density) { lastMeasuredHeightPx.toDp().value }
            } else {
                fallbackHeightDp
            }
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(reservedHeightDp.dp)
                    .testTag("v6-live-tv-hint-slot-reserved"),
            )
        }
    }
}

@Composable
private fun LiveTvPreviewPane(
    previewState: State<ContentItem?>,
    hintItems: List<RemoteHintItem>,
    reservedHintItems: List<RemoteHintItem>,
    modifier: Modifier = Modifier,
) {
    val item = previewState.value
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val v6 = LocalHulkV6Colors.current
    val shape = RoundedCornerShape((unit * LIVE_TV_ASTRA_PREVIEW_RADIUS_U).dp)
    var lastHintHeightPx by remember { mutableStateOf(0) }
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                (unit * LIVE_TV_ASTRA_PREVIEW_HINT_GAP_U).dp,
            ),
        ) {
        if (item == null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(shape)
                    .background(v6.underlay)
                    .testTag("v6-live-tv-preview-empty"),
            )
        } else {
            val displayName = remember(item.name) { v6DisplayChannelName(item.name) }
            val artworkCandidates = remember(item.id, item.backdropUrl, item.posterUrl) {
                liveTvPreviewArtworkCandidates(item)
            }
            var failedArtworkUrls by remember(item.id) {
                mutableStateOf<Set<String>>(emptySet())
            }
            LaunchedEffect(artworkCandidates) {
                failedArtworkUrls = failedArtworkUrls.intersect(artworkCandidates.toSet())
            }
            val activeArtworkUrl = artworkCandidates.firstOrNull { it !in failedArtworkUrls }
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(shape)
                    .background(v6.underlay)
                    .testTag("v6-live-tv-preview")
                    .semantics { contentDescription = "معاينة قناة $displayName" },
            ) {
                if (activeArtworkUrl != null) {
                    // Key the image request by channel + active URL so rapid channel changes
                    // dispose the previous request/painter and cannot paint stale artwork.
                    key(item.id, activeArtworkUrl) {
                        AsyncImage(
                            model = activeArtworkUrl,
                            contentDescription = null,
                            modifier = Modifier.matchParentSize().testTag("v6-live-tv-preview-image"),
                            contentScale = ContentScale.Fit,
                            onError = {
                                failedArtworkUrls = failedArtworkUrls + activeArtworkUrl
                            },
                        )
                    }
                } else {
                    Box(
                        Modifier.matchParentSize().testTag("v6-live-tv-artwork-fallback"),
                        contentAlignment = Alignment.Center,
                    ) {
                        LiveTvChannelLogo(
                            item = item,
                            modifier = Modifier.size((unit * 7.0f).dp),
                            forceFallback = true,
                        )
                    }
                }
                // Physical top-right red live badge; preview itself is informational/non-focusable.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .absolutePadding(
                            right = (unit * 1.15f).dp,
                            top = (unit * 1.15f).dp,
                        ),
                    contentAlignment = AbsoluteAlignment.TopRight,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFBE2436))
                            .testTag("v6-live-tv-live-badge")
                            .padding(
                                horizontal = (unit * 0.8f).dp,
                                vertical = (unit * 0.33f).dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((unit * 0.3f).dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.v6_ic_livecircle),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((unit * 0.92f).dp),
                        )
                        Text(
                            text = "مباشر",
                            color = Color.White,
                            fontSize = (unit * 0.82f).sp,
                            lineHeight = (unit * 0.82f * 1.45f).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
        LiveTvHintSlot(
            items = hintItems,
            reservedItems = reservedHintItems,
            lastMeasuredHeightPx = lastHintHeightPx,
            onHeightMeasured = { lastHintHeightPx = it },
            modifier = Modifier.fillMaxWidth(),
        )
        }
    }
}

@Composable
private fun LiveTvChannelLogo(
    item: ContentItem,
    modifier: Modifier = Modifier,
    forceFallback: Boolean = false,
) {
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val v6 = LocalHulkV6Colors.current
    var failed by remember(item.posterUrl) { mutableStateOf(false) }
    val shape = RoundedCornerShape((unit * 1.02f).dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF232322)),
        contentAlignment = Alignment.Center,
    ) {
        val url = item.posterUrl
        if (!forceFallback && !url.isNullOrBlank() && !failed) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().padding((unit * 0.22f).dp),
                contentScale = ContentScale.Fit,
                onError = { failed = true },
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.v6_ic_live),
                contentDescription = null,
                tint = v6.action.copy(alpha = .88f),
                modifier = Modifier.size((unit * 1.55f).dp),
            )
        }
    }
}

@Composable
private fun LiveTvWaveIndicator(
    animated: Boolean,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val iconModifier = if (animated) {
        val transition = rememberInfiniteTransition(label = "liveTvWave")
        val phase = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "liveTvWavePhase",
        )
        modifier.drawWithContent {
            // Read the animation state only in the draw phase: one tiny icon layer redraws,
            // never the row, list or whole catalogue.
            val scaleY = 0.86f + 0.14f * (0.5f + 0.5f * sin(phase.value))
            val content = this
            withTransform({ scale(1f, scaleY, center) }) {
                content.drawContent()
            }
        }
    } else {
        modifier
    }
    Icon(
        painter = painterResource(R.drawable.v6_ic_wave),
        contentDescription = null,
        tint = v6.action,
        modifier = iconModifier.semantics { contentDescription = "قناة قيد التشغيل" },
    )
}

@Composable
private fun LiveTvChannelRow(
    index: Int,
    item: ContentItem,
    selected: Boolean,
    isFavorite: Boolean,
    playing: Boolean,
    onFocused: () -> Unit,
    onBlur: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoteLongClick: (() -> Unit)? = onLongClick,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val context = LocalContext.current
    val unit = v6Metrics.unitDp
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val remoteSelectLatch = remember { RemoteSelectGestureLatch() }
    val displayName = remember(item.name) { v6DisplayChannelName(item.name) }
    val motionEnabled = remember(context) { v6ChannelRowMotionEnabled(context) }
    val shape = RoundedCornerShape((unit * 1.0f).dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = (unit * LIVE_TV_ASTRA_ROW_MIN_HEIGHT_U).dp)
            .testTag("v6-live-tv-row-${item.id}")
            .clip(shape)
            .background(
                when {
                    showFocused -> v6.selectedFocusFill
                    selected -> v6.tint
                    else -> Color.Transparent
                },
            )
            .then(
                when {
                    showFocused -> Modifier
                    selected -> Modifier.border(1.dp, v6.action.copy(alpha = .79f), shape)
                    else -> Modifier.border(1.dp, Color.Transparent, shape)
                },
            )
            .v6FocusEdge(
                shape = shape,
                visible = showFocused,
                unitDp = unit,
                isTelevision = adaptiveUi.isTelevision,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused() else onBlur()
            }
            .onPreviewKeyEvent { event ->
                val remoteLongClick = onRemoteLongClick ?: onLongClick
                if (!event.nativeKeyEvent.isRemoteSelectKeyCode()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        remoteSelectLatch.onKeyDown(
                            repeatCount = event.nativeKeyEvent.repeatCount,
                            isLongPress = event.nativeKeyEvent.isLongPress,
                        )
                    ) {
                        remoteLongClick()
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteSelectLatch.onKeyUp()) onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = (unit * 0.97f).dp,
                    end = (unit * 0.55f).dp,
                    top = (unit * 0.60f).dp,
                    bottom = (unit * 0.60f).dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((unit * 1.0f).dp),
        ) {
            Text(
                text = v6BidiIsolate(liveTvChannelPositionLabel(index)),
                color = if (selected) v6.action else v6.secondary,
                fontSize = (unit * 0.85f).sp,
                lineHeight = (unit * 0.85f * 1.45f).sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("v6-live-tv-row-number-${item.id}"),
            )
            LiveTvChannelLogo(
                item = item,
                modifier = Modifier
                    .size((unit * 2.82f).dp)
                    .testTag("v6-live-tv-row-logo-${item.id}"),
            )
            Text(
                text = v6BidiIsolate(displayName),
                color = if (selected) v6.action else v6.text,
                fontSize = (unit * 1.0f).sp,
                lineHeight = (unit * 1.45f).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = Int.MAX_VALUE,
                softWrap = true,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .weight(1f)
                    .testTag("v6-live-tv-row-name-${item.id}"),
            )
            if (playing) {
                LiveTvWaveIndicator(
                    animated = motionEnabled,
                    modifier = Modifier
                        .size((unit * 1.36f).dp)
                        .testTag("v6-live-tv-wave"),
                )
            }
            Box(
                modifier = Modifier
                    .size((unit * 2.95f).dp)
                    .testTag("v6-live-tv-favorite-${item.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Rounded.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = if (isFavorite) {
                        "إزالة من المفضلة"
                    } else {
                        "إضافة إلى المفضلة"
                    },
                    tint = when {
                        isFavorite -> v6.action
                        showFocused -> v6.remote
                        else -> v6.secondary
                    },
                    modifier = Modifier.size((unit * 1.4f).dp),
                )
            }
        }
        if (!selected) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = (unit * 0.4f).dp)
                    .height(1.dp)
                    .background(v6.rule),
            )
        }
    }
}

@Composable
private fun LivePreviewStage(
    previewState: State<ContentItem?>,
    favorites: CatalogFavoriteSnapshot,
    channelRequester: FocusRequester,
    playRequester: FocusRequester,
    favoriteRequester: FocusRequester,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onUserFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preview = previewState.value
    LiveStage(
        item = preview,
        isFavorite = preview?.let(favorites::contains) == true,
        channelRequester = channelRequester,
        playRequester = playRequester,
        favoriteRequester = favoriteRequester,
        onWatch = { previewState.value?.let(onOpen) },
        onToggleFavorite = { previewState.value?.let(onToggleFavorite) },
        onUserFocus = onUserFocus,
        modifier = modifier,
    )
}

@Composable
private fun LiveStage(
    item: ContentItem?,
    isFavorite: Boolean,
    channelRequester: FocusRequester,
    playRequester: FocusRequester,
    favoriteRequester: FocusRequester,
    onWatch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUserFocus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    Column(
        modifier = modifier.onFocusChanged { if (it.hasFocus) onUserFocus() },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f)
                .padding(end = TV_PAGE_GUTTER)
                .clip(RoundedCornerShape((LocalV6AdaptiveMetrics.current.unitDp * 1.4f).coerceIn(14f, 26f).dp))
                .background(v6.underlay)
                .border(1.dp, v6.rule, RoundedCornerShape((LocalV6AdaptiveMetrics.current.unitDp * 1.4f).coerceIn(14f, 26f).dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (item == null) {
                Text("اختر قناة", color = colors.textMuted, modifier = Modifier.align(Alignment.Center))
            } else {
                var artworkFailed by remember(item.id, item.posterUrl) { mutableStateOf(false) }
                if (!item.posterUrl.isNullOrBlank() && !artworkFailed) {
                    AsyncImage(
                        model = item.posterUrl,
                        contentDescription = v6DisplayChannelName(item.name),
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        contentScale = ContentScale.Fit,
                        onError = { artworkFailed = true },
                    )
                } else {
                    ChannelLogo(item, Modifier.size(120.dp))
                }
            }
        }
        if (item != null) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = v6BidiIsolate(v6DisplayChannelName(item.name)),
                    color = v6.text,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFD3262E)))
                    Text("بث مباشر", color = v6.secondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(8.dp))
                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = TV_LIVE_ACTION_INSET),
                ) {
                    val availableDp = maxWidth.value
                    val groupWidthDp = minOf(availableDp, 430f)
                    val actionGapDp = 10f
                    val playWidthDp = (groupWidthDp * .52f).coerceAtLeast(140f)
                    val favoriteWidthDp = (groupWidthDp * .40f).coerceAtLeast(112f)
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(actionGapDp.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FocusButton(
                            "تشغيل القناة", onWatch,
                            modifier = Modifier
                                .width(playWidthDp.dp)
                                .height(40.dp)
                                .focusRequester(playRequester)
                                .focusProperties {
                                    left = favoriteRequester; right = channelRequester
                                },
                            compact = true,
                            v6Style = true,
                            verticalPaddingDp = 6.dp,
                            trailingIcon = Icons.Rounded.PlayArrow,
                        )
                        FocusButton(
                            "المفضلة", onToggleFavorite,
                            modifier = Modifier
                                .width(favoriteWidthDp.dp)
                                .height(40.dp)
                                .focusRequester(favoriteRequester)
                                .focusProperties {
                                    left = channelRequester; right = playRequester
                                },
                            primary = false,
                            outlined = true,
                            compact = true,
                            v6Style = true,
                            verticalPaddingDp = 6.dp,
                            trailingIcon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            trailingIconTint = if (isFavorite) colors.gold else null,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Owner-selected Favorites Model 01 type filter. The stable memory key is the only persisted
 * identity; it is stored through the existing per-profile navigation owner (never a new store).
 */
internal enum class FavoritesTypeFilter(
    val memoryKey: String,
    val label: String,
    val contentType: ContentType?,
) {
    ALL("favorites:all", "الكل", null),
    MOVIES("favorites:movies", "افلام", ContentType.MOVIE),
    SERIES("favorites:series", "مسلسلات", ContentType.SERIES),
    CHANNELS("favorites:channels", "قنوات", ContentType.LIVE),
}

internal fun favoritesTypeFilterFromMemoryKey(key: String?): FavoritesTypeFilter =
    FavoritesTypeFilter.entries.firstOrNull { it.memoryKey == key } ?: FavoritesTypeFilter.ALL

/**
 * Current Favorites projection: real catalogs filtered by the observed favorite owner with stable
 * `type:id` identity and the existing catalog order preserved. Unresolved saved IDs are simply not
 * part of the projection; they are never deleted from storage.
 */
internal fun favoriteCatalogProjection(
    catalogs: Collection<Catalog>,
    isFavorite: (ContentItem) -> Boolean,
): List<ContentItem> = catalogs.asSequence()
    .flatMap { it.items.asSequence() }
    .filter(isFavorite)
    .distinctBy { "${it.type}:${it.id}" }
    .toList()

/** Model 01 type filter over the projection; the real order is never re-sorted. */
internal fun filterFavoritesByType(
    items: List<ContentItem>,
    filter: FavoritesTypeFilter,
): List<ContentItem> = filter.contentType
    ?.let { type -> items.filter { it.type == type } }
    ?: items

/** Mixed Favorites keeps the existing item wording; each real type keeps its own catalog unit. */
internal fun favoritesCountUnit(filter: FavoritesTypeFilter): String = when (filter) {
    FavoritesTypeFilter.ALL -> "عنصر"
    FavoritesTypeFilter.CHANNELS -> "قناة"
    FavoritesTypeFilter.MOVIES -> catalogCountUnit(ContentType.MOVIE)
    FavoritesTypeFilter.SERIES -> catalogCountUnit(ContentType.SERIES)
}

private fun favoritesTypeEmptyMessage(filter: FavoritesTypeFilter): String = when (filter) {
    FavoritesTypeFilter.ALL -> "لم تضف اي محتوى الى المفضلة بعد"
    FavoritesTypeFilter.MOVIES -> "لا توجد افلام في المفضلة"
    FavoritesTypeFilter.SERIES -> "لا توجد مسلسلات في المفضلة"
    FavoritesTypeFilter.CHANNELS -> "لا توجد قنوات في المفضلة"
}

private const val FAVORITES_TITLE = "المفضلة"
private const val FAVORITES_SUBTITLE = "كل ما حفظته في مكان واحد"

/** Astra counted text tabs with gold active underline for Favorites. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FavoritesTypeFilterBar(
    selected: FavoritesTypeFilter,
    counts: Map<FavoritesTypeFilter, Int>,
    onSelect: (FavoritesTypeFilter) -> Unit,
    isTv: Boolean,
    filterRequesters: Map<FavoritesTypeFilter, FocusRequester>,
) {
    val v6 = LocalHulkV6Colors.current
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val fontSize = if (isTv) (unit * 1f).sp else 13.sp
    val lineHeight = if (isTv) (unit * 1.6f).sp else 20.sp
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = (unit * .52f).dp),
        horizontalArrangement = Arrangement.spacedBy(
            if (isTv) (unit * 1.5f).dp else 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(if (isTv) (unit * .35f).dp else 4.dp),
    ) {
        FavoritesTypeFilter.entries.forEachIndexed { index, filter ->
            val isSelected = selected == filter
            var focused by remember(filter) { mutableStateOf(false) }
            val shape = RoundedCornerShape((unit * .65f).coerceIn(6f, 12f).dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (focused) v6.focusFill else Color.Transparent)
                    .v6FocusEdge(
                        shape = shape,
                        visible = focused,
                        unitDp = unit,
                        isTelevision = isTv,
                    )
                    .focusRequester(filterRequesters.getValue(filter))
                    .onFocusChanged { focused = it.isFocused }
                    .semantics {
                        this.selected = isSelected
                        contentDescription = "${filter.label} ${counts[filter] ?: 0}"
                    }
                    .clickable(role = Role.Tab, onClick = { onSelect(filter) })
                    .drawWithContent {
                        drawContent()
                        if (isSelected) {
                            val underline = 3.dp.toPx()
                            drawRect(
                                color = Color(0xFFE6C352),
                                topLeft = Offset(0f, size.height - underline),
                                size = Size(size.width, underline),
                            )
                        }
                    },
            ) {
                Text(
                    text = "${filter.label} ${counts[filter] ?: 0}",
                    color = if (isSelected) Color(0xFFE6C352) else Color(0xFFC0BAAE),
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(
                        start = (unit * .57f).coerceIn(5f, 12f).dp,
                        end = (unit * .57f).coerceIn(5f, 12f).dp,
                        top = (unit * .62f).dp,
                        bottom = (unit * .75f).dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun FavoritesEmptyState(message: String, isTv: Boolean = false) {
    if (isTv) {
        val unit = LocalV6AdaptiveMetrics.current.unitDp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = (unit * 6.5f).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = Color(0xFFE6C352),
                modifier = Modifier.size((unit * 2.36f).dp),
            )
            Spacer(Modifier.height((unit * .65f).dp))
            val favoriteEmptySp = unit * 1.27f
            Text(
                text = message,
                color = Color(0xFFFAF5E7),
                fontSize = favoriteEmptySp.sp,
                lineHeight = (favoriteEmptySp * 1.5f).sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        V6EmptyState(
            text = message,
            iconRes = R.drawable.v6_ic_favorites,
            supportingText = "اضغط على القلب في اي محتوى لحفظه هنا",
        )
    }
}

@Composable
private fun FavoritesEmptyCatalogState(onRefresh: () -> Unit) {
    val colors = v6SurfaceColors()
    val retryRequester = remember { FocusRequester() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp),
        ) {
            V6EmptyState(
                text = "لا يوجد محتوى متاح الآن",
                supportingText = "تعذر تحميل الكتالوج لعرض المفضلة",
                iconRes = R.drawable.v6_ic_favorites,
                modifier = Modifier.height(150.dp),
            )
            FocusButton(
                text = "تحديث المحتويات",
                onClick = onRefresh,
                primary = true,
                compact = true,
                v6Style = true,
                modifier = Modifier.focusRequester(retryRequester),
            )
        }
    }
}

@Composable
private fun FavoritesFilteredEmptyState(message: String) {
    val v6 = LocalHulkV6Colors.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            color = v6.secondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FavoritesScreen(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    isFavorite: (ContentItem) -> Boolean,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onFavoritesRemovalStarted: () -> Unit,
    onRefresh: () -> Unit,
    onRetryCatalog: (ContentType) -> Unit,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val tvSafeInsets = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
    }
    val favoritesTvMarginDp = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvSectionOuterMarginDp(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    }
    // The active filter and the grid location live in the existing per-account/profile navigation
    // owner; no new global preferences/cache owner is introduced for these selectors.
    val remembered = navigationMemory.position(MainDestination.FAVORITES)
    var activeFilter by remember(navigationMemory) {
        mutableStateOf(favoritesTypeFilterFromMemoryKey(remembered.rowKey))
    }
    val projectionInput = remember(state.catalogs, state.favorites) {
        FavoriteCatalogProjectionInput(state.catalogs, state.favorites)
    }
    val cachedProjection = remember(projectionInput) {
        navigationMemory.cachedFavoriteProjection(projectionInput)
    }
    val allContentState by produceState<List<ContentItem>?>(
        initialValue = cachedProjection ?: navigationMemory.lastGoodFavoriteProjection(state.catalogs),
        key1 = projectionInput,
    ) {
        value = navigationMemory.favoriteProjection(projectionInput)
    }
    val allContent = allContentState
    val favoritesReady = allContent != null
    val content = remember(allContent, activeFilter) {
        allContent
            ?.let { filterFavoritesByType(it, activeFilter) }
            ?.let { items -> orderMixedContentVodFirst(items) { it.type } }
            .orEmpty()
    }
    val filterCounts = remember(allContent) {
        val base = allContent.orEmpty()
        FavoritesTypeFilter.entries.associateWith { filter ->
            filterFavoritesByType(base, filter).size
        }
    }
    val contentKeys = remember(content) { content.map { "${it.type}:${it.id}" } }
    val contentKeyIndex = remember(contentKeys) { indexContentKeys(contentKeys) }
    val filterRequesters = remember(navigationMemory) {
        FavoritesTypeFilter.entries.associateWith { FocusRequester() }
    }
    val networkUsable by rememberUsableNetworkState()
    val errorMessage = state.catalogFailures.values.firstOrNull()?.message ?: state.errorMessage
    val offline = errorMessage != null && !networkUsable
    val retryableFavoritesFailures = retryableCatalogFailureTypes(state.catalogFailures)
    val favoritesRetryAction: () -> Unit = if (retryableFavoritesFailures.isNotEmpty()) {
        { retryableFavoritesFailures.forEach(onRetryCatalog) }
    } else {
        onRefresh
    }
    val favoritesRetryable = if (state.catalogFailures.isNotEmpty()) {
        retryableFavoritesFailures.isNotEmpty()
    } else {
        state.errorRetryable
    }
    val catalogsEmpty = state.catalogs.isEmpty() ||
        state.catalogs.values.all { it.items.isEmpty() }
    val resolving = state.loadingTypes.isNotEmpty()
    val errorCopy = if (offline) {
        MoviesErrorCopy(
            title = "لا يوجد اتصال بالانترنت",
            body = "تحقق من اتصالك وحاول مرة اخرى",
        )
    } else {
        MoviesErrorCopy(
            title = "تعذر تحميل المفضلة",
            body = "حاول مرة اخرى",
        )
    }
    // When the whole projection disappears (for example the last removal), the grid owns no
    // surviving card: focus returns to the always-attached type selector, which stays composed
    // through the content change (no readiness guess is needed for a control that never detaches).
    var previouslyHadContent by remember(navigationMemory) { mutableStateOf(content.isNotEmpty()) }
    LaunchedEffect(favoritesReady, content.isNotEmpty(), activeFilter) {
        if (!favoritesReady) return@LaunchedEffect
        val hasContent = content.isNotEmpty()
        if (previouslyHadContent && !hasContent) {
            withFrameNanos { }
            runCatching { filterRequesters.getValue(activeFilter).requestFocus() }
        }
        previouslyHadContent = hasContent
    }
    Column(
        Modifier
            .fillMaxSize()
            .then(
                if (isTv) {
                    Modifier
                } else {
                    Modifier.padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING)
                },
            ),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) {
                        Modifier.padding(
                            start = favoritesTvMarginDp.dp,
                            end = favoritesTvMarginDp.dp,
                            top = tvSafeInsets.verticalDp.dp + (v6Metrics.unitDp * .5f).dp,
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            val unit = v6Metrics.unitDp
            if (isTv) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = (unit * 3.5f).dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val favoriteTitleSp = unit * 1.72f
                        val favoriteCountSp = unit * .86f
                        Text(
                            FAVORITES_TITLE,
                            color = v6.text,
                            fontSize = favoriteTitleSp.sp,
                            lineHeight = (favoriteTitleSp * 1.5f).sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${content.size} ${favoritesCountUnit(activeFilter)}",
                            color = v6.secondary,
                            fontSize = favoriteCountSp.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.height((unit * 1.2f).dp))
            } else {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            FAVORITES_TITLE,
                            color = v6.text,
                            fontSize = MOBILE_SECTION_TITLE_SIZE,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${content.size} ${favoritesCountUnit(activeFilter)}",
                            color = v6.secondary,
                            fontSize = MOBILE_SECTION_COUNT_SIZE,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            FavoritesTypeFilterBar(
                selected = activeFilter,
                counts = filterCounts,
                onSelect = { filter ->
                    if (filter != activeFilter) {
                        activeFilter = filter
                        navigationMemory.save(
                            MainDestination.FAVORITES,
                            itemKey = "",
                            itemIndex = 0,
                            rowKey = filter.memoryKey,
                        )
                    }
                },
                isTv = isTv,
                filterRequesters = filterRequesters,
            )
            if (isTv) {
                Spacer(Modifier.height((unit * 1f).dp))
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                favoritesReady && content.isNotEmpty() -> Column(Modifier.fillMaxSize()) {
                    // Cached cards stay usable on a recoverable failure; one bounded notice only.
                    if (errorMessage != null) {
                        MoviesErrorNotice(
                            title = errorCopy.title,
                            body = errorCopy.body,
                            onRetry = favoritesRetryAction,
                            isTv = isTv,
                            networkFailure = offline,
                            showRetry = favoritesRetryable,
                        )
                    }
                    TvCatalogGrid(
                        content = content,
                        contentKeys = contentKeys,
                        contentKeyIndex = contentKeyIndex,
                        destination = MainDestination.FAVORITES,
                        navigationMemory = navigationMemory,
                        isFavorite = isFavorite,
                        onOpen = onOpen,
                        onToggleFavorite = onToggleFavorite,
                        restoreFocusedCard = true,
                        memoryRowKey = activeFilter.memoryKey,
                        onFavoritesRemovalStarted = onFavoritesRemovalStarted,
                    )
                }
                !favoritesReady || resolving -> LoadingRing(
                    label = "جاري تجهيز المفضلة",
                    modifier = Modifier.align(Alignment.Center),
                )
                errorMessage != null -> MoviesOfflineEmptyState(
                    onRetry = favoritesRetryAction,
                    modifier = Modifier.align(Alignment.Center),
                    title = if (offline) {
                        "لا يوجد اتصال بالانترنت ، تحقق من اتصالك وحاول مرة اخرى"
                    } else {
                        "تعذر تحميل المفضلة ، حاول مرة اخرى"
                    },
                    body = null,
                    networkFailure = offline,
                    showRetry = favoritesRetryable,
                )
                allContent?.isEmpty() == true && catalogsEmpty -> FavoritesEmptyCatalogState(
                    onRefresh = favoritesRetryAction,
                )
                allContent?.isEmpty() == true -> FavoritesEmptyState(
                    message = if (isTv) "لا توجد عناصر في المفضلة" else "لم تضف اي محتوى الى المفضلة بعد",
                    isTv = isTv,
                )
                else -> FavoritesFilteredEmptyState(favoritesTypeEmptyMessage(activeFilter))
            }
        }
    }
}

@Composable
private fun UnifiedSearchScreen(
    state: HulkUiState,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    isFavorite: (ContentItem) -> Boolean,
    onSearch: (String) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
) {
    val colors = LocalHulkColors.current
    val searchFieldRequester = remember { FocusRequester() }
    val firstResultRequester = remember { FocusRequester() }
    val results = remember(state.catalogs, state.searchQuery) {
        val query = state.searchQuery.trim()
        if (query.isBlank()) emptyList() else state.catalogs.values.flatMap { it.items }
            .filter { it.matchesSearch(query) }
            .distinctBy { "${it.type}:${it.id}" }
    }
    val adaptiveUi = LocalAdaptiveUi.current
    val tvSafeInsets = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
    }
    Column(
        Modifier
            .fillMaxSize()
            .then(if (isTv) Modifier else Modifier.padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING)),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) {
                        Modifier.padding(horizontal = 14.dp, top = tvSafeInsets.verticalDp.dp)
                    } else {
                        Modifier
                    },
                ),
        ) {
            PageTitle("البحث", "القنوات والافلام والمسلسلات", results.size, Icons.Rounded.Search, isTv)
            Spacer(Modifier.height(14.dp))
            TvSearchField(
                value = state.searchQuery,
                onValueChange = onSearch,
                isTv = isTv,
                hasResults = results.isNotEmpty(),
                fieldRequester = searchFieldRequester,
                firstResultRequester = firstResultRequester,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
        if (state.searchQuery.isBlank()) {
            EmptyState("ابدا بكتابة الاسم او السنة او النوع او وصف المحتوى")
        } else if (results.isEmpty()) {
            EmptyState("لا توجد نتائج مطابقة")
        } else {
            Text(
                "${results.size} نتيجة",
                color = colors.textMuted,
                fontSize = 11.sp,
                modifier = if (isTv) Modifier.padding(horizontal = 14.dp) else Modifier,
            )
            Spacer(Modifier.height(9.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                ContentGrid(
                    content = results,
                    isTv = isTv,
                    destination = MainDestination.SEARCH,
                    navigationMemory = navigationMemory,
                    isFavorite = isFavorite,
                    onOpen = onOpen,
                    onToggleFavorite = onToggleFavorite,
                    firstItemFocusRequester = if (isTv) firstResultRequester else null,
                    firstItemUpRequester = if (isTv) searchFieldRequester else null,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TvSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    isTv: Boolean,
    hasResults: Boolean,
    fieldRequester: FocusRequester,
    firstResultRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val imeVisible = WindowInsets.isImeVisible
    var tvSearchEditing by remember { mutableStateOf(false) }
    val moveToResults: () -> Boolean = {
        if (!isTv || !hasResults) {
            false
        } else {
            tvSearchEditing = false
            keyboardController?.hide()
            runCatching { firstResultRequester.requestFocus() }.isSuccess
        }
    }

    LaunchedEffect(isTv) {
        if (isTv) {
            delay(140L)
            runCatching { fieldRequester.requestFocus() }
        }
    }
    LaunchedEffect(isTv, tvSearchEditing) {
        if (isTv) {
            if (tvSearchEditing) keyboardController?.show() else keyboardController?.hide()
        }
    }

    val tvModifier = if (isTv) {
        Modifier
            .focusRequester(fieldRequester)
            .onFocusChanged { focusState ->
                if (!focusState.isFocused) {
                    tvSearchEditing = false
                    keyboardController?.hide()
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) {
                    false
                } else if (!tvSearchEditing && (event.key == Key.Enter || event.key == Key.DirectionCenter)) {
                    tvSearchEditing = true
                    true
                } else {
                    when (tvSearchFocusAction(true, event.type, event.key, hasResults, imeVisible)) {
                        TvSearchFocusAction.MOVE_TO_RESULTS -> moveToResults()
                        TvSearchFocusAction.DISMISS_KEYBOARD -> {
                            tvSearchEditing = false
                            keyboardController?.hide()
                            true
                        }
                        TvSearchFocusAction.NONE -> false
                    }
                }
            }
    } else {
        Modifier
    }

    HulkTextField(
        value = value,
        onValueChange = onValueChange,
        label = "ابحث بالاسم او السنة او النوع…",
        modifier = modifier.then(tvModifier),
        readOnly = isTv && !tvSearchEditing,
        keyboardOptions = if (isTv) {
            KeyboardOptions(imeAction = ImeAction.Search)
        } else {
            KeyboardOptions.Default
        },
        keyboardActions = if (isTv) {
            KeyboardActions(onSearch = { moveToResults() })
        } else {
            KeyboardActions.Default
        },
    )
}

internal fun downloadStorageObservationKey(
    downloads: List<OfflineDownload>,
): List<Pair<Long, Long>> = downloads.map { item ->
    item.downloadId to item.bytesDownloaded
}

internal suspend fun readAvailableDownloadStorageBytes(
    storageRootProvider: () -> java.io.File,
    statFsAvailableBytes: (String) -> Long = { path -> StatFs(path).availableBytes },
    usableSpaceBytes: (java.io.File) -> Long = { root -> root.usableSpace },
): Long? = withContext(Dispatchers.IO) {
    // Both reads failing means the real available space is unknown; it must stay unknown instead
    // of collapsing into a fabricated 0 MB.
    try {
        val storageRoot = storageRootProvider()
        try {
            statFsAvailableBytes(storageRoot.absolutePath).coerceAtLeast(0L)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            try {
                usableSpaceBytes(storageRoot).coerceAtLeast(0L)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadsScreen(
    downloads: List<OfflineDownload>,
    settings: DownloadSettings,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    onPlay: (OfflineDownload) -> Unit,
    onDelete: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onToggleWifiOnly: () -> Unit,
    onToggleSchedule: () -> Unit,
    onCycleConcurrent: () -> Unit,
    onCyclePriority: (OfflineDownload) -> Unit,
    exitFocusRequester: FocusRequester?,
) {
    val active = downloads.count {
        it.status == OfflineStatus.QUEUED ||
            it.status == OfflineStatus.CHECKING ||
            it.status == OfflineStatus.DOWNLOADING ||
            it.status == OfflineStatus.PAUSED ||
            it.status == OfflineStatus.WAITING_SCHEDULE ||
            it.status == OfflineStatus.WAITING_NETWORK ||
            it.status == OfflineStatus.WAITING_STORAGE
    }
    val downloadIds = remember(downloads) { downloads.map(OfflineDownload::downloadId) }
    val downloadIdSet = remember(downloadIds) { downloadIds.toSet() }
    val downloadIndexById = remember(downloadIds) {
        downloadIds.withIndex().associate { (index, id) -> id to index }
    }
    val remembered = navigationMemory.position(MainDestination.DOWNLOADS)
    val rememberedIndex = (
        remembered.itemKey.toLongOrNull()?.let(downloadIndexById::get) ?: remembered.itemIndex
    ).coerceIn(0, downloads.lastIndex.coerceAtLeast(0))
    val downloadsFocusScope = rememberCoroutineScope()
    val toolbarFocus = remember { DownloadToolbarFocusRequesters() }
    val toolbarFocusHandles = remember(toolbarFocus) {
        DownloadToolbarFocusHandles(
            wifi = DownloadFocusHandle(toolbarFocus.wifi),
            schedule = DownloadFocusHandle(toolbarFocus.schedule),
            concurrent = DownloadFocusHandle(toolbarFocus.concurrent),
        )
    }
    val cardFocusRegistry = remember { mutableMapOf<Long, DownloadCardFocusRequesters>() }
    downloads.forEach { item ->
        cardFocusRegistry.getOrPut(item.downloadId) { DownloadCardFocusRequesters() }
    }
    SideEffect {
        cardFocusRegistry.keys.retainAll(downloadIdSet)
    }

    TrackDownloadFocusHandle(toolbarFocusHandles.wifi, isTv)
    TrackDownloadFocusHandle(toolbarFocusHandles.schedule, isTv)
    TrackDownloadFocusHandle(toolbarFocusHandles.concurrent, isTv)

    val appContext = LocalContext.current.applicationContext
    val storageObservationKey = remember(downloads) {
        downloadStorageObservationKey(downloads)
    }
    var availableBytes by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(appContext, storageObservationKey) {
        availableBytes = readAvailableDownloadStorageBytes(
            storageRootProvider = {
                appContext.getExternalFilesDir(null) ?: appContext.filesDir
            },
        )
    }
    val adaptiveUi = LocalAdaptiveUi.current
    val tvSafeInsets = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
    }
    val initialDownloadId = downloadIds.getOrNull(rememberedIndex)
    val initialFocusHandle = initialDownloadId
        ?.let(cardFocusRegistry::get)
        ?.primary
        ?: toolbarFocusHandles.wifi

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .then(if (isTv) Modifier else Modifier.padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING))
            .then(
                if (isTv) {
                    Modifier
                        .focusRestorer(initialFocusHandle.requester)
                        .focusGroup()
                } else {
                    Modifier
                },
            ),
    ) {
        val compactHeight = maxHeight < if (isTv) 560.dp else 520.dp
        val horizontalInset = if (isTv) tvSafeInsets.horizontalDp.dp else 0.dp
        val verticalInset = if (isTv) tvSafeInsets.verticalDp.dp else 0.dp
        val availableContentWidth = (maxWidth - horizontalInset - horizontalInset).coerceAtLeast(1.dp)
        val gridGap = if (isTv) 14.dp else 10.dp
        // One full-width row per stable downloadId on every window; the grid stays single-column.
        val columnCount = 1
        val graph = remember(downloadIds, columnCount) {
            DownloadTvFocusGraph(downloadIds, columnCount)
        }
        val initialGridIndex = rememberedIndex - (rememberedIndex % graph.columns)
        val downloadsState = rememberLazyGridState(
            initialFirstVisibleItemIndex = initialGridIndex,
        )
        val downloadGridSaveFocusRequester = remember { FocusRequester() }
        val inheritedBringIntoViewSpec = LocalBringIntoViewSpec.current
        val downloadsBringIntoViewSpec = remember {
            // The Downloads D-pad transaction is the sole vertical scroll owner on TV.
            object : BringIntoViewSpec {
                override fun calculateScrollDistance(
                    offset: Float,
                    size: Float,
                    containerSize: Float,
                ): Float = 0f
            }
        }
        val gridBringIntoViewSpec = if (isTv) {
            downloadsBringIntoViewSpec
        } else {
            inheritedBringIntoViewSpec
        }
        // Measured once from the real captions at the current font scale so every TV row's
        // primary button keeps one identical width and complete captions.
        val actionCaptionStyle = LocalTextStyle.current.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer()
        val tvPrimaryActionWidth = remember(textMeasurer, density, actionCaptionStyle) {
            val widestCaptionPx = DownloadTvRowAction.entries.maxOf { action ->
                textMeasurer.measure(
                    text = AnnotatedString(downloadTvRowActionCaption(action)),
                    style = actionCaptionStyle,
                    maxLines = 1,
                ).size.width
            }
            with(density) {
                (
                    movieActionRequiredWidthPx(
                        captionWidthPx = widestCaptionPx,
                        iconSizePx = 17.dp.roundToPx(),
                        horizontalPaddingPx = 12.dp.roundToPx(),
                        gapPx = 6.dp.roundToPx(),
                    ) + 6.dp.roundToPx()
                    ).toDp()
            }
        }
        // The accepted wide row is used on TV and on a non-TV window only when its measured
        // columns actually fit; narrower windows get the portrait card.
        val useHorizontalDownloadRow = downloadListUsesHorizontalRow(
            isTv = isTv,
            availableWidthDp = availableContentWidth.value,
            primaryActionWidthDp = tvPrimaryActionWidth.value,
        )
        val focusTransaction = remember { DownloadFocusMoveTransaction() }
        val focusHistory = remember { DownloadFocusHistory(graph) }
        var focusedTarget by remember { mutableStateOf<DownloadTvFocusTarget?>(null) }

        fun focusHandleFor(target: DownloadTvFocusTarget): DownloadFocusHandle? = when (target) {
            is DownloadTvFocusTarget.Toolbar -> when (target.slot) {
                DownloadFocusSlot.WIFI -> toolbarFocusHandles.wifi
                DownloadFocusSlot.SCHEDULE -> toolbarFocusHandles.schedule
                DownloadFocusSlot.CONCURRENT -> toolbarFocusHandles.concurrent
                else -> null
            }
            is DownloadTvFocusTarget.CardAction -> {
                cardFocusRegistry[target.downloadId]?.let { requesters ->
                    when (target.slot) {
                        DownloadFocusSlot.PRIMARY -> requesters.primary
                        DownloadFocusSlot.PRIORITY -> requesters.priority
                        DownloadFocusSlot.CANCEL -> requesters.cancel
                        else -> null
                    }
                }
            }
        }

        fun requestAttachedFocus(target: DownloadTvFocusTarget): Boolean {
            val handle = focusHandleFor(target) ?: return false
            if (!handle.isPlaced) return false
            return runCatching { handle.requester.requestFocus() }.getOrDefault(false)
        }

        fun isCardFullyVisible(downloadId: Long): Boolean {
            val layoutInfo = downloadsState.layoutInfo
            val item = layoutInfo.visibleItemsInfo.firstOrNull { it.key == downloadId }
                ?: return false
            // Lazy viewport offsets may include content padding; the clipped screen bounds do not.
            val visibleTop = maxOf(0, layoutInfo.viewportStartOffset)
            val visibleBottom = minOf(
                layoutInfo.viewportSize.height,
                layoutInfo.viewportEndOffset,
            )
            return item.offset.y >= visibleTop &&
                item.offset.y + item.size.height <= visibleBottom
        }

        suspend fun requestFocusAfterTargetPlacement(
            target: DownloadTvFocusTarget,
            moveGraph: DownloadTvFocusGraph,
            composeOffscreenCard: Boolean,
        ): Boolean {
            val handle = focusHandleFor(target) ?: return false
            val cardTarget = target as? DownloadTvFocusTarget.CardAction
            if (composeOffscreenCard && cardTarget != null) {
                val cardIndex = moveGraph.indexById[cardTarget.downloadId] ?: return false
                // Snap the complete target row to the viewport instead of aligning one lane.
                val targetRowStart = cardIndex - (cardIndex % moveGraph.columns)
                downloadsState.scrollToItem(targetRowStart, scrollOffset = 0)
            }
            if (!handle.isPlaced) withFrameNanos { }
            if (!handle.isPlaced) return false
            if (cardTarget != null) {
                val targetStillExists = cardTarget.downloadId in moveGraph.indexById
                val targetIsVisible = isCardFullyVisible(cardTarget.downloadId)
                if (!targetStillExists || !targetIsVisible || !handle.isPlaced) return false
            }
            return runCatching { handle.requester.requestFocus() }.getOrDefault(false)
        }

        fun startFocusTransaction(
            target: DownloadTvFocusTarget,
            moveGraph: DownloadTvFocusGraph,
            composeOffscreenCard: Boolean,
            onSettled: ((Boolean) -> Unit)? = null,
        ): Boolean {
            if (focusTransaction.isActive || focusHandleFor(target) == null) {
                onSettled?.invoke(false)
                return false
            }
            lateinit var launchedJob: Job
            launchedJob = downloadsFocusScope.launch(start = CoroutineStart.LAZY) {
                var focusRequested = false
                try {
                    focusRequested = requestFocusAfterTargetPlacement(
                        target = target,
                        moveGraph = moveGraph,
                        composeOffscreenCard = composeOffscreenCard,
                    )
                } finally {
                    if (focusTransaction.job === launchedJob) {
                        focusTransaction.job = null
                    }
                    onSettled?.invoke(focusRequested)
                }
            }
            focusTransaction.job = launchedJob
            launchedJob.start()
            return true
        }

        fun requestFocusMove(
            target: DownloadTvFocusTarget,
            moveGraph: DownloadTvFocusGraph,
            onSettled: ((Boolean) -> Unit)? = null,
        ): Boolean {
            if (focusTransaction.isActive) {
                onSettled?.invoke(false)
                return false
            }
            val handle = focusHandleFor(target)
            if (handle == null) {
                onSettled?.invoke(false)
                return false
            }
            val targetCard = target as? DownloadTvFocusTarget.CardAction
            val targetCardVisible = targetCard == null || isCardFullyVisible(targetCard.downloadId)
            if (targetCardVisible && handle.isPlaced) {
                val focusRequested = requestAttachedFocus(target)
                onSettled?.invoke(focusRequested)
                return focusRequested
            }
            return startFocusTransaction(
                target = target,
                moveGraph = moveGraph,
                composeOffscreenCard = targetCard != null && !targetCardVisible,
                onSettled = onSettled,
            )
        }

        fun handleDirection(
            current: DownloadTvFocusTarget,
            move: DownloadFocusMove,
        ): Boolean {
            if (focusTransaction.isActive) return true
            val target = nextDownloadTvFocus(graph, current, move)
            if (target == null) {
                val exitsTowardSidebar = move == DownloadFocusMove.RIGHT && when (current) {
                    is DownloadTvFocusTarget.Toolbar -> current.slot == DownloadFocusSlot.WIFI
                    is DownloadTvFocusTarget.CardAction -> current.slot == DownloadFocusSlot.PRIMARY
                }
                if (exitsTowardSidebar && exitFocusRequester != null) {
                    runCatching { exitFocusRequester.requestFocus() }
                }
                return true
            }
            requestFocusMove(target, graph)
            return true
        }

        fun recordFocusedTarget(target: DownloadTvFocusTarget) {
            if (focusedTarget == target) return
            focusedTarget = target
            if (target is DownloadTvFocusTarget.CardAction) {
                graph.indexById[target.downloadId]?.let { index ->
                    navigationMemory.save(
                        MainDestination.DOWNLOADS,
                        target.downloadId.toString(),
                        index,
                    )
                }
            }
        }

        fun deleteWithFocusTransfer(item: OfflineDownload) {
            if (!isTv) {
                onDelete(item)
                return
            }
            val current = DownloadTvFocusTarget.CardAction(
                item.downloadId,
                DownloadFocusSlot.CANCEL,
            )
            val graphAfterDelete = DownloadTvFocusGraph(
                graph.downloadIds.filterNot { it == item.downloadId },
                graph.columns,
            )
            val fallback = downloadFocusFallback(current, graph, graphAfterDelete)
            requestFocusMove(fallback, graph) { onDelete(item) }
        }

        LaunchedEffect(graph) {
            val runningTransaction = focusTransaction.job?.takeIf { it.isActive }
            runningTransaction?.cancelAndJoin()
            if (focusTransaction.job === runningTransaction) {
                focusTransaction.job = null
            }
            val previousGraph = focusHistory.graph
            focusHistory.graph = graph
            focusedTarget?.let { current ->
                val fallback = downloadFocusFallback(current, previousGraph, graph)
                if (fallback != current) requestFocusMove(fallback, graph)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = horizontalInset,
                    end = horizontalInset,
                    top = verticalInset,
                    bottom = if (isTv) verticalInset else 6.dp,
                ),
        ) {
            DownloadsHeader(
                settings = settings,
                isTv = isTv,
                compactHeight = compactHeight,
                itemCount = downloads.size,
                activeCount = active,
                availableBytes = availableBytes,
                wifiFocusModifier = Modifier.focusRequester(toolbarFocus.wifi),
                scheduleFocusModifier = Modifier.focusRequester(toolbarFocus.schedule),
                concurrentFocusModifier = Modifier.focusRequester(toolbarFocus.concurrent),
                focusHandles = toolbarFocusHandles,
                onFocused = { slot ->
                    recordFocusedTarget(DownloadTvFocusTarget.Toolbar(slot))
                },
                onDirection = { slot, move ->
                    handleDirection(DownloadTvFocusTarget.Toolbar(slot), move)
                },
                onToggleWifiOnly = onToggleWifiOnly,
                onToggleSchedule = onToggleSchedule,
                onCycleConcurrent = onCycleConcurrent,
            )
            if (downloads.isEmpty()) {
                DownloadsEmptyState(
                    isTv = isTv,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = if (compactHeight) 8.dp else 12.dp),
                )
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = if (compactHeight) 8.dp else 12.dp)
                        // Keep lazy rows inside the grid viewport owned below the fixed header.
                        .clipToBounds(),
                ) {
                    CompositionLocalProvider(
                        LocalBringIntoViewSpec provides gridBringIntoViewSpec,
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(graph.columns),
                            state = downloadsState,
                            horizontalArrangement = Arrangement.spacedBy(gridGap),
                            verticalArrangement = Arrangement.spacedBy(gridGap),
                            contentPadding = PaddingValues(
                                start = if (isTv) 0.dp else 4.dp,
                                end = if (isTv) 0.dp else 4.dp,
                                bottom = if (isTv) 12.dp else 20.dp,
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .saveFocusedChildOnExit(downloadGridSaveFocusRequester),
                        ) {
                            itemsIndexed(downloads, key = { _, item -> item.downloadId }) { _, item ->
                                val requesters = checkNotNull(cardFocusRegistry[item.downloadId])
                                if (useHorizontalDownloadRow) {
                                    DownloadTvRow(
                                        item = item,
                                        isTv = isTv,
                                        primaryActionWidth = tvPrimaryActionWidth,
                                        focusRequesters = requesters,
                                        onFocused = { slot ->
                                            recordFocusedTarget(
                                                DownloadTvFocusTarget.CardAction(item.downloadId, slot),
                                            )
                                        },
                                        onDirection = { slot, move ->
                                            handleDirection(
                                                DownloadTvFocusTarget.CardAction(item.downloadId, slot),
                                                move,
                                            )
                                        },
                                        onPlay = onPlay,
                                        onDelete = ::deleteWithFocusTransfer,
                                        onDownloadPrimaryAction = onDownloadPrimaryAction,
                                        onCyclePriority = onCyclePriority,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                } else {
                                    DownloadCard(
                                        item = item,
                                        focusRequesters = requesters,
                                        onFocused = { slot ->
                                            recordFocusedTarget(
                                                DownloadTvFocusTarget.CardAction(item.downloadId, slot),
                                            )
                                        },
                                        onDirection = { slot, move ->
                                            handleDirection(
                                                DownloadTvFocusTarget.CardAction(item.downloadId, slot),
                                                move,
                                            )
                                        },
                                        onPlay = onPlay,
                                        onDelete = ::deleteWithFocusTransfer,
                                        onDownloadPrimaryAction = onDownloadPrimaryAction,
                                        onCyclePriority = onCyclePriority,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadsHeader(
    settings: DownloadSettings,
    isTv: Boolean,
    compactHeight: Boolean,
    itemCount: Int,
    activeCount: Int,
    availableBytes: Long?,
    wifiFocusModifier: Modifier,
    scheduleFocusModifier: Modifier,
    concurrentFocusModifier: Modifier,
    focusHandles: DownloadToolbarFocusHandles,
    onFocused: (DownloadFocusSlot) -> Unit,
    onDirection: (DownloadFocusSlot, DownloadFocusMove) -> Boolean,
    onToggleWifiOnly: () -> Unit,
    onToggleSchedule: () -> Unit,
    onCycleConcurrent: () -> Unit,
) {
    val colors = LocalHulkColors.current
    val toolbarSaveFocusRequester = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (isTv) TV_PAGE_GUTTER else 4.dp,
                vertical = if (compactHeight) 4.dp else 7.dp,
            ),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= if (isTv) 720.dp else 560.dp) {
                DownloadsTvHeaderTitle(
                    isTv = isTv,
                    itemCount = itemCount,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                DownloadsTvSummary(
                    itemCount = itemCount,
                    activeCount = activeCount,
                    availableBytes = availableBytes,
                    modifier = Modifier.align(Alignment.CenterEnd),
                )
            } else {
                Column {
                    DownloadsTvHeaderTitle(isTv = isTv, itemCount = itemCount)
                    Spacer(Modifier.height(if (compactHeight) 7.dp else 10.dp))
                    DownloadsTvSummary(
                        itemCount = itemCount,
                        activeCount = activeCount,
                        availableBytes = availableBytes,
                    )
                }
            }
        }
        Spacer(Modifier.height(if (compactHeight) 7.dp else 10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier
                .saveFocusedChildOnExit(toolbarSaveFocusRequester)
                .focusGroup(),
        ) {
            val controlWidth = 112.dp
            val controlHeight = if (isTv) 38.dp else 44.dp
            FocusButton(
                if (settings.wifiOnly) "WiFi فقط" else "كل الشبكات",
                onToggleWifiOnly,
                primary = settings.wifiOnly,
                compact = true,
                outlined = !settings.wifiOnly,
                scaleOnFocus = false,
                textSizeSp = 11,
                trailingIcon = if (settings.wifiOnly) Icons.Rounded.Check else Icons.Rounded.Language,
                trailingIconTint = if (settings.wifiOnly) null else colors.gold,
                onFocused = { onFocused(DownloadFocusSlot.WIFI) },
                modifier = wifiFocusModifier
                    .widthIn(min = controlWidth)
                    .heightIn(min = controlHeight)
                    .applyDownloadTvFocusNode(
                        isTv = isTv,
                        handle = focusHandles.wifi,
                        attachRequester = false,
                    ) { move ->
                        onDirection(DownloadFocusSlot.WIFI, move)
                    },
            )
            FocusButton(
                if (settings.scheduleMode == DownloadScheduleMode.NIGHT) "الجدولة 02:00" else "الجدولة الان",
                onToggleSchedule,
                primary = settings.scheduleMode == DownloadScheduleMode.NIGHT,
                compact = true,
                outlined = settings.scheduleMode != DownloadScheduleMode.NIGHT,
                scaleOnFocus = false,
                textSizeSp = 11,
                trailingIcon = Icons.Rounded.Schedule,
                trailingIconTint = if (settings.scheduleMode == DownloadScheduleMode.NIGHT) null else colors.gold,
                onFocused = { onFocused(DownloadFocusSlot.SCHEDULE) },
                modifier = scheduleFocusModifier
                    .widthIn(min = controlWidth)
                    .heightIn(min = controlHeight)
                    .applyDownloadTvFocusNode(
                        isTv = isTv,
                        handle = focusHandles.schedule,
                        attachRequester = false,
                    ) { move ->
                        onDirection(DownloadFocusSlot.SCHEDULE, move)
                    },
            )
            FocusButton(
                "متزامنة ${settings.concurrentDownloads}",
                onCycleConcurrent,
                primary = false,
                compact = true,
                outlined = true,
                scaleOnFocus = false,
                textSizeSp = 11,
                trailingIcon = Icons.Rounded.Tune,
                trailingIconTint = colors.gold,
                onFocused = { onFocused(DownloadFocusSlot.CONCURRENT) },
                modifier = concurrentFocusModifier
                    .widthIn(min = controlWidth)
                    .heightIn(min = controlHeight)
                    .applyDownloadTvFocusNode(
                        isTv = isTv,
                        handle = focusHandles.concurrent,
                        attachRequester = false,
                    ) { move ->
                        onDirection(DownloadFocusSlot.CONCURRENT, move)
                    },
            )
        }
        Spacer(Modifier.height(if (compactHeight) 7.dp else 10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.line.copy(alpha = .38f)),
        )
    }
}

@Composable
private fun DownloadsTvHeaderTitle(
    isTv: Boolean,
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    Column(modifier) {
        Text(
            "التنزيلات",
            color = colors.text,
            fontSize = if (isTv) 27.sp else MOBILE_SECTION_TITLE_SIZE,
            fontWeight = FontWeight.Bold,
        )
        Text(
            if (itemCount == 1) "1 عنصر" else "$itemCount عناصر",
            color = colors.textMuted,
            fontSize = if (isTv) 11.sp else MOBILE_SECTION_COUNT_SIZE,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DownloadsTvSummary(
    itemCount: Int,
    activeCount: Int,
    availableBytes: Long?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        DownloadsTvSummaryEntry(
            icon = Icons.Rounded.Downloading,
            value = "$activeCount",
            label = "نشط",
            iconColor = colors.goldBright,
            valueColor = colors.goldBright,
        )
        DownloadsTvSummaryDivider()
        DownloadsTvSummaryEntry(
            icon = Icons.Rounded.VideoLibrary,
            value = "$itemCount",
            label = if (itemCount == 1) "عنصر" else "عناصر",
            iconColor = colors.gold,
            valueColor = colors.text,
        )
        DownloadsTvSummaryDivider()
        if (availableBytes != null) {
            DownloadsTvSummaryEntry(
                icon = Icons.Rounded.Storage,
                value = formatBytes(availableBytes),
                label = "متبقي",
                iconColor = colors.gold,
                valueColor = colors.text,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    "المساحة غير متاحة",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Icon(
                    Icons.Rounded.Storage,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun DownloadsTvSummaryEntry(
    icon: ImageVector,
    value: String,
    label: String,
    iconColor: Color,
    valueColor: Color,
) {
    val colors = LocalHulkColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = valueColor, fontWeight = FontWeight.Bold)) {
                    append(value)
                }
                append(" ")
                withStyle(SpanStyle(color = colors.textMuted)) {
                    append(label)
                }
            },
            fontSize = 11.sp,
            maxLines = 1,
        )
        Icon(
            icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun DownloadsTvSummaryDivider() {
    val colors = LocalHulkColors.current
    Box(
        Modifier
            .width(1.dp)
            .height(16.dp)
            .background(colors.line.copy(alpha = .42f)),
    )
}

@Composable
private fun DownloadsEmptyState(
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(if (isTv) 60.dp else 54.dp)
                    .clip(CircleShape)
                    .background(colors.gold.copy(alpha = .10f))
                    .border(1.dp, colors.gold.copy(alpha = .28f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = null,
                    tint = colors.goldBright,
                    modifier = Modifier.size(if (isTv) 28.dp else 25.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "مكتبتك جاهزة للتنزيلات",
                color = colors.text,
                fontSize = if (isTv) 18.sp else 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                "ستظهر هنا الافلام والحلقات المحفوظة للمشاهدة بدون انترنت",
                color = colors.textMuted,
                fontSize = if (isTv) 12.sp else 11.sp,
                lineHeight = if (isTv) 18.sp else 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DownloadCard(
    item: OfflineDownload,
    focusRequesters: DownloadCardFocusRequesters,
    onFocused: (DownloadFocusSlot) -> Unit,
    onDirection: (DownloadFocusSlot, DownloadFocusMove) -> Boolean,
    onPlay: (OfflineDownload) -> Unit,
    onDelete: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onCyclePriority: (OfflineDownload) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    TrackDownloadFocusHandle(focusRequesters.primary, false)
    TrackDownloadFocusHandle(focusRequesters.priority, false)
    TrackDownloadFocusHandle(focusRequesters.cancel, false)
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface.copy(alpha = .92f))
            .border(1.dp, colors.line.copy(alpha = .34f), shape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        // Portrait row: compact artwork physically RIGHT with the identity alongside it.
        Row(verticalAlignment = Alignment.Top) {
            DownloadTvRowArtwork(item = item, width = 112.dp)
            Spacer(Modifier.width(10.dp))
            DownloadTvRowDetails(item = item, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        DownloadTvRowStatus(item = item, isTv = false, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        DownloadTvRowActions(
            item = item,
            isTv = false,
            primaryActionWidth = 0.dp,
            focusRequesters = focusRequesters,
            onFocused = onFocused,
            onDirection = onDirection,
            onPlay = onPlay,
            onDelete = onDelete,
            onDownloadPrimaryAction = onDownloadPrimaryAction,
            onCyclePriority = onCyclePriority,
            fillPrimaryWidth = true,
        )
    }
}

@Composable
private fun DownloadTvRow(
    item: OfflineDownload,
    isTv: Boolean,
    primaryActionWidth: Dp,
    focusRequesters: DownloadCardFocusRequesters,
    onFocused: (DownloadFocusSlot) -> Unit,
    onDirection: (DownloadFocusSlot, DownloadFocusMove) -> Boolean,
    onPlay: (OfflineDownload) -> Unit,
    onDelete: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onCyclePriority: (OfflineDownload) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    TrackDownloadFocusHandle(focusRequesters.primary, isTv)
    TrackDownloadFocusHandle(focusRequesters.priority, isTv)
    TrackDownloadFocusHandle(focusRequesters.cancel, isTv)
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface.copy(alpha = .92f))
            .border(1.dp, colors.line.copy(alpha = .34f), shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Physical RIGHT-to-LEFT: artwork, then identity, then telemetry, then actions.
        DownloadTvRowArtwork(item = item, width = 160.dp)
        Spacer(Modifier.width(12.dp))
        DownloadTvRowDetails(item = item, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier
                .width(1.dp)
                .height(56.dp)
                .background(colors.line.copy(alpha = .30f)),
        )
        Spacer(Modifier.width(12.dp))
        DownloadTvRowStatus(item = item, isTv = isTv, modifier = Modifier.width(228.dp))
        Spacer(Modifier.width(12.dp))
        DownloadTvRowActions(
            item = item,
            isTv = isTv,
            primaryActionWidth = primaryActionWidth,
            focusRequesters = focusRequesters,
            onFocused = onFocused,
            onDirection = onDirection,
            onPlay = onPlay,
            onDelete = onDelete,
            onDownloadPrimaryAction = onDownloadPrimaryAction,
            onCyclePriority = onCyclePriority,
        )
    }
}

@Composable
private fun DownloadTvRowArtwork(
    item: OfflineDownload,
    width: Dp,
) {
    val colors = LocalHulkColors.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .width(width)
            .aspectRatio(16f / 9f)
            .clip(shape)
            .background(colors.surfaceRaised),
        contentAlignment = Alignment.Center,
    ) {
        if (!item.posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = downloadDisplayIdentity(item).title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            BrandLogo(
                Modifier
                    .fillMaxHeight(.58f)
                    .aspectRatio(1f)
                    .graphicsLayer { alpha = .56f },
            )
        }
    }
}

@Composable
private fun DownloadTvRowDetails(
    item: OfflineDownload,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    val identity = downloadDisplayIdentity(item)
    Column(modifier) {
        Text(
            identity.title,
            color = colors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 40.dp),
        )
        if (identity.metadata.isNotEmpty()) {
            Text(
                identity.metadata,
                color = colors.textMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DownloadTvRowStatus(
    item: OfflineDownload,
    isTv: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    val telemetry = downloadTvRowTelemetry(
        item = item,
        formatBytes = ::formatBytes,
        scheduledLabel = ::formatScheduledTime,
    )
    val statusColor = if (item.status == OfflineStatus.FAILED) colors.danger else colors.text
    val statusTextSize = if (isTv) 12.sp else 13.sp
    val detailTextSize = if (isTv) 10.sp else 12.sp
    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                downloadTvRowStatusLabel(item.status),
                color = statusColor,
                fontSize = statusTextSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.status == OfflineStatus.WAITING_NETWORK) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = colors.gold,
                    modifier = Modifier.size(if (isTv) 15.dp else 17.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            telemetry.percent?.let { percent ->
                Text(
                    "\u200E$percent%",
                    color = colors.goldBright,
                    fontSize = statusTextSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
        if (telemetry.showTrack) {
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = .13f)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(item.progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(colors.gold),
                )
            }
        }
        telemetry.sizeLine?.let { sizeLine ->
            Spacer(Modifier.height(6.dp))
            Text(
                "\u200E$sizeLine",
                color = colors.textMuted,
                fontSize = detailTextSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        telemetry.detailLine?.let { detail ->
            Spacer(Modifier.height(4.dp))
            Text(
                detail,
                color = if (item.status == OfflineStatus.FAILED) colors.danger else colors.textMuted,
                fontSize = detailTextSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DownloadTvRowActions(
    item: OfflineDownload,
    isTv: Boolean,
    primaryActionWidth: Dp,
    focusRequesters: DownloadCardFocusRequesters,
    onFocused: (DownloadFocusSlot) -> Unit,
    onDirection: (DownloadFocusSlot, DownloadFocusMove) -> Boolean,
    onPlay: (OfflineDownload) -> Unit,
    onDelete: (OfflineDownload) -> Unit,
    onDownloadPrimaryAction: (OfflineDownload, DownloadActionIntent) -> Unit,
    onCyclePriority: (OfflineDownload) -> Unit,
    fillPrimaryWidth: Boolean = false,
) {
    val action = downloadTvRowAction(item.status)
    val actionHeight = if (isTv) 42.dp else 46.dp
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DownloadTvRowActionButton(
            label = downloadTvRowActionCaption(action),
            icon = when (action) {
                DownloadTvRowAction.PLAY,
                DownloadTvRowAction.RESUME,
                -> Icons.Rounded.PlayArrow
                DownloadTvRowAction.PAUSE -> Icons.Rounded.Pause
                DownloadTvRowAction.RETRY -> Icons.Rounded.Refresh
            },
            isTv = isTv,
            emphasized = true,
            onClick = {
                if (action == DownloadTvRowAction.PLAY) {
                    onPlay(item)
                } else {
                    downloadTvRowActionIntent(action)?.let { intent ->
                        onDownloadPrimaryAction(item, intent)
                    }
                }
            },
            onFocused = { onFocused(DownloadFocusSlot.PRIMARY) },
            modifier = (
                if (fillPrimaryWidth) {
                    Modifier.weight(1f)
                } else {
                    Modifier.width(primaryActionWidth)
                }
                ).height(actionHeight)
                .applyDownloadTvFocusNode(isTv = isTv, handle = focusRequesters.primary) { move ->
                    onDirection(DownloadFocusSlot.PRIMARY, move)
                },
        )
        DownloadTvRowActionButton(
            label = "الاولوية ${priorityLabel(item.priority)}",
            icon = Icons.Rounded.Tune,
            isTv = isTv,
            selected = item.priority != 0,
            onClick = { onCyclePriority(item) },
            onFocused = { onFocused(DownloadFocusSlot.PRIORITY) },
            modifier = Modifier
                .size(actionHeight)
                .applyDownloadTvFocusNode(isTv = isTv, handle = focusRequesters.priority) { move ->
                    onDirection(DownloadFocusSlot.PRIORITY, move)
                },
        )
        DownloadTvRowActionButton(
            label = if (item.status == OfflineStatus.COMPLETED) "حذف التنزيل" else "الغاء التنزيل",
            icon = Icons.Rounded.DeleteOutline,
            isTv = isTv,
            onClick = { onDelete(item) },
            onFocused = { onFocused(DownloadFocusSlot.CANCEL) },
            modifier = Modifier
                .size(actionHeight)
                .applyDownloadTvFocusNode(isTv = isTv, handle = focusRequesters.cancel) { move ->
                    onDirection(DownloadFocusSlot.CANCEL, move)
                },
        )
    }
}

@Composable
private fun DownloadTvRowActionButton(
    label: String,
    icon: ImageVector,
    isTv: Boolean,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    selected: Boolean = false,
) {
    val colors = LocalHulkColors.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    val background = when {
        emphasized -> colors.gold
        selected -> colors.gold.copy(alpha = .16f)
        else -> colors.surfaceRaised.copy(alpha = .92f)
    }
    val foreground = when {
        emphasized -> Color(0xFF100E04)
        selected -> colors.goldBright
        else -> colors.text
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .goldFocusEdge(shape = shape, visible = focused)
            .border(
                width = if (!emphasized && !focused) 1.dp else 0.dp,
                color = if (!emphasized) colors.line.copy(alpha = .48f) else Color.Transparent,
                shape = shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (emphasized) 12.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (emphasized) {
            // Caption physically RIGHT with its single glyph immediately LEFT at one 6dp gap.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = label,
                    color = foreground,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = foreground,
                    modifier = Modifier.size(if (isTv) 17.dp else 18.dp),
                )
            }
        } else {
            Icon(
                icon,
                contentDescription = label,
                tint = foreground,
                modifier = Modifier.size(if (isTv) 19.dp else 20.dp),
            )
        }
    }
}

private fun priorityLabel(priority: Int): String = when (priority) {
    1 -> "عالية"
    -1 -> "منخفضة"
    else -> "عادية"
}

private fun formatScheduledTime(epochMs: Long): String =
    SimpleDateFormat("EEE  HH:mm", Locale.forLanguageTag("ar-SA")).format(Date(epochMs))

private fun formatTransferRate(bytesPerSecond: Long): String {
    if (bytesPerSecond <= 0L) return "0 KB/ث"
    val kb = bytesPerSecond.toDouble() / 1024.0
    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.1f MB/ث", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.0f KB/ث", kb)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val megabytes = bytes.toDouble() / (1024.0 * 1024.0)
    return if (megabytes >= 1024.0) {
        String.format(Locale.US, "%.1f GB", megabytes / 1024.0)
    } else {
        String.format(Locale.US, "%.0f MB", megabytes)
    }
}

@Composable
private fun ContentGrid(
    content: List<ContentItem>,
    isTv: Boolean,
    destination: MainDestination,
    navigationMemory: NavigationMemoryStore,
    isFavorite: (ContentItem) -> Boolean,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    restoreFocusedCard: Boolean = true,
    firstItemFocusRequester: FocusRequester? = null,
    firstItemUpRequester: FocusRequester? = null,
    preparedContentKeys: List<String>? = null,
    preparedContentKeyIndex: Map<String, Int>? = null,
    v6PaneConstrained: Boolean = false,
    restoreSuppressed: Boolean = false,
) {
    val contentIdentity = preparedContentKeys ?: content
    val contentKeys = remember(contentIdentity) {
        preparedContentKeys ?: content.map { "${it.type}:${it.id}" }
    }
    require(contentKeys.size == content.size)
    val contentKeyIndex = remember(contentKeys, preparedContentKeyIndex) {
        preparedContentKeyIndex ?: indexContentKeys(contentKeys)
    }
    val remembered = navigationMemory.position(destination)
    val rememberedKeyIndex = contentKeyIndex[remembered.itemKey] ?: -1
    val targetIndex = if (destination == MainDestination.SEARCH) {
        0
    } else {
        (if (rememberedKeyIndex >= 0) rememberedKeyIndex else remembered.itemIndex)
            .coerceIn(0, content.lastIndex.coerceAtLeast(0))
    }
    val targetKey = contentKeys.getOrNull(targetIndex).orEmpty()
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = targetIndex)
    LaunchedEffect(gridState, content, destination) {
        snapshotFlow { gridState.firstVisibleItemIndex }.collect { index ->
            contentKeys.getOrNull(index)?.let { navigationMemory.save(destination, it, index) }
        }
    }
    val targetRequester = remember { FocusRequester() }
    val suppressState = rememberUpdatedState(restoreSuppressed)
    val restoreJobRef = remember { arrayOfNulls<Job>(1) }
    DisposableEffect(Unit) {
        onDispose { restoreJobRef[0]?.cancel() }
    }
    LaunchedEffect(restoreSuppressed) {
        if (restoreSuppressed) {
            restoreJobRef[0]?.cancel()
            restoreJobRef[0] = null
        }
    }
    LaunchedEffect(contentKeys, remembered.itemKey, destination) {
        val job = coroutineContext[Job]
        restoreJobRef[0] = job
        if (destination == MainDestination.SEARCH) {
            if (content.isNotEmpty()) gridState.scrollToItem(0)
            navigationMemory.save(destination, contentKeys.firstOrNull().orEmpty(), 0)
        } else if (restoreFocusedCard && !suppressState.value && content.isNotEmpty()) {
            if (destination == MainDestination.FAVORITES && targetKey.isNotBlank() && targetKey != remembered.itemKey) {
                navigationMemory.save(destination, targetKey, targetIndex)
            }
            gridState.scrollToItem(targetIndex)
            if (suppressState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            delay(90)
            if (suppressState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            runCatching { targetRequester.requestFocus() }
        }
    }
    val horizontalGridPadding = if (
        isTv && (destination == MainDestination.FAVORITES || destination == MainDestination.SEARCH)
    ) 12.dp else 5.dp
    BoxWithConstraints(Modifier.fillMaxSize()) {
      val v6CatalogGrid = destination == MainDestination.MOVIES || destination == MainDestination.SERIES
      val v6Metrics = LocalV6AdaptiveMetrics.current
      val v6Family = astraFamily(
          v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTv, v6Metrics.hasFeatureData,
      )
      val v6HorizontalSpacing = v6CatalogGridHorizontalSpacingDp(v6Family, v6Metrics.unitDp).dp
      val v6VerticalSpacing = v6CatalogGridVerticalSpacingDp(v6Metrics.unitDp).dp
      val v6Columns = if (v6CatalogGrid) {
          v6CatalogGridColumns(
              viewportWidthDp = v6Metrics.usableWidthDp,
              viewportHeightDp = v6Metrics.usableHeightDp,
              gridWidthDp = maxWidth.value,
              gridHeightDp = maxHeight.value,
              fontScale = v6Metrics.fontScale,
              isTelevision = isTv,
              paneConstrained = v6PaneConstrained,
              horizontalSpacingDp = v6HorizontalSpacing.value,
              homePreferredCardWidthDp = null,
          )
      } else 0
      LazyVerticalGrid(
        state = gridState,
        columns = if (v6CatalogGrid) GridCells.Fixed(v6Columns) else GridCells.Adaptive(if (isTv) 132.dp else 105.dp),
        horizontalArrangement = Arrangement.spacedBy(
            if (v6CatalogGrid) v6HorizontalSpacing else if (isTv) 14.dp else 9.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(
            if (v6CatalogGrid) v6VerticalSpacing else if (isTv) 15.dp else 10.dp,
        ),
        contentPadding = if (v6CatalogGrid) {
            PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = (v6Metrics.unitDp * 1.65f).dp,
            )
        } else {
            PaddingValues(
                start = horizontalGridPadding,
                top = 5.dp,
                end = horizontalGridPadding,
                bottom = 28.dp,
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(content, key = { index, _ -> contentKeys[index] }) { index, item ->
            val key = contentKeys[index]
            val restore = remembered.itemKey == key || index == targetIndex
            val cardModifier = Modifier
                .fillMaxWidth()
                .then(if (v6CatalogGrid) Modifier.testTag("v6-catalog-card") else Modifier)
                .then(
                    if (index == 0 && firstItemFocusRequester != null) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier.restoreFocus(restore, targetRequester)
                    },
                )
                .then(
                    if (index == 0 && firstItemUpRequester != null) {
                        Modifier.focusProperties { up = firstItemUpRequester }
                    } else {
                        Modifier
                    },
                )
            if (destination == MainDestination.MOVIES) {
                MoviesCatalogBoxedCard(
                    item = item,
                    isFavorite = isFavorite(item),
                    onClick = { onOpen(item) },
                    modifier = cardModifier,
                    onLongClick = { onToggleFavorite(item) },
                    onFocused = { navigationMemory.save(destination, key, index) },
                    catalogPresentation = true,
                )
            } else if (destination == MainDestination.SERIES) {
                SeriesCatalogBoxedCard(
                    item = item,
                    isFavorite = isFavorite(item),
                    onClick = { onOpen(item) },
                    modifier = cardModifier,
                    onLongClick = { onToggleFavorite(item) },
                    onFocused = { navigationMemory.save(destination, key, index) },
                    catalogPresentation = true,
                )
            } else {
                UniversalPosterCard(
                    item = item,
                    isFavorite = isFavorite(item),
                    onClick = { onOpen(item) },
                    modifier = cardModifier,
                    onLongClick = { onToggleFavorite(item) },
                    onFocused = { navigationMemory.save(destination, key, index) },
                )
            }
        }
    }
    }
}


private class MovieHistoryFocusRevealState {
    var job: Job? = null
}

private const val RECENT_FOCUS_LOG = "HulkRecentFocus"

private fun logRecentFocus(message: String) {
    if (BuildConfig.DEBUG) Log.i(RECENT_FOCUS_LOG, message)
}

/**
 * Boxed Recent grid for Movies and Series. Uses the adopted catalog slot policy (the same shared
 * column calculation and TV safe physical-left end padding, or the mobile adaptive slot) together
 * with [BoxedHistoryCard] so Recent matches normal catalog card geometry. Series cards additionally
 * show the real season/episode identity. History keys/order, resume callbacks, focus restoration
 * and long-press removal semantics are preserved.
 */
@Composable
private fun BoxedHistoryGrid(
    destination: MainDestination,
    entries: List<HistoryEntry>,
    isTv: Boolean,
    navigationMemory: NavigationMemoryStore,
    onOpen: (HistoryEntry) -> Unit,
    removalController: HomeHistoryRemovalController,
    focusRequesterCache: MutableMap<String, FocusRequester>,
    focusLock: RecentRemovalFocusLock,
    onRemoteRemovalStarted: () -> Unit,
    onCategoryEntryFocusApplied: (Long) -> Unit,
    focusFirstItemRequestId: Long = 0L,
    focusContentRequestId: Long = 0L,
    onMoveToCategories: (() -> Boolean)? = null,
    seriesCards: Boolean = false,
    v6PaneConstrained: Boolean = false,
    searchEditing: Boolean = false,
    searchDoneFocusRequestId: Long = 0L,
    searchDoneFocusKey: String = "",
    onSearchDoneFocusApplied: (Long) -> Unit = {},
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val v6Family = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, isTv, v6Metrics.hasFeatureData,
    )
    val v6GridHorizontalSpacingDp = v6CatalogGridHorizontalSpacingDp(v6Family, v6Metrics.unitDp)
    val v6GridVerticalSpacingDp = v6CatalogGridVerticalSpacingDp(v6Metrics.unitDp)
    val remembered = navigationMemory.position(destination)
    // The existing category handoff sets focusFirstItemRequestId and therefore targets
    // index == 0; the removal transaction below owns later stable-key focus.
    val targetIndex = if (focusFirstItemRequestId != 0L) {
        0
    } else {
        remembered.itemIndex.coerceIn(0, entries.lastIndex.coerceAtLeast(0))
    }
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = targetIndex)
    // A surviving card must keep the same FocusRequester object across list updates and across
    // grid recreation. The cache is owned by PosterCatalogScreen, which survives disposal.
    val focusRequesters = remember(entries.map { it.key }) {
        entries.associate { entry ->
            entry.key to focusRequesterCache.getOrPut(entry.key) { FocusRequester() }
        }
    }
    var focusedEntryIndex by remember(entries) { mutableStateOf(-1) }
    var focusedEntryKey by remember(entries) { mutableStateOf<String?>(null) }
    // The removal handoff lock is owned by PosterCatalogScreen and survives grid recreation.
    var removalFocusRetry by remember(destination) { mutableStateOf(0) }
    var restoreFocusRetry by remember(destination) { mutableStateOf(0) }
    var lastExplicitFocusContentRequestId by remember(destination) { mutableLongStateOf(0L) }
    var lastHandledSearchDoneRequestId by remember(destination) { mutableLongStateOf(0L) }
    val editingState = rememberUpdatedState(searchEditing)
    val restoreJobRef = remember { arrayOfNulls<Job>(1) }
    DisposableEffect(Unit) {
        onDispose { restoreJobRef[0]?.cancel() }
    }
    LaunchedEffect(searchEditing) {
        if (searchEditing) {
            restoreJobRef[0]?.cancel()
            restoreJobRef[0] = null
        }
    }
    LaunchedEffect(gridState, entries) {
        snapshotFlow { gridState.firstVisibleItemIndex }.collect { index ->
            if (
                focusLock.yieldsScrollObservation() ||
                removalController.pendingKey != null ||
                removalController.succeeded
            ) {
                return@collect
            }
            entries.getOrNull(index)?.let { navigationMemory.save(destination, it.key, index) }
        }
    }
    LaunchedEffect(focusFirstItemRequestId) {
        if (focusFirstItemRequestId != 0L) focusLock.clear()
    }
    LaunchedEffect(focusContentRequestId) {
        if (focusContentRequestId != 0L && focusContentRequestId != lastExplicitFocusContentRequestId) {
            lastExplicitFocusContentRequestId = focusContentRequestId
            focusLock.clear()
        }
    }
    LaunchedEffect(entries, focusFirstItemRequestId, focusContentRequestId) {
        removalFocusRetry = 0
        restoreFocusRetry = 0
    }
    LaunchedEffect(
        entries,
        remembered.itemKey,
        focusFirstItemRequestId,
        focusContentRequestId,
        removalController.pendingKey,
        removalController.succeeded,
        restoreFocusRetry,
        searchDoneFocusRequestId,
    ) {
        val job = coroutineContext[Job]
        restoreJobRef[0] = job
        if (editingState.value || searchDoneFocusRequestId != 0L) return@LaunchedEffect
        // A new explicit entry request supersedes completed removal ownership, including a
        // same-category re-entry where focusFirstItemRequestId is zero.
        if (focusContentRequestId != 0L && focusContentRequestId != lastExplicitFocusContentRequestId) {
            lastExplicitFocusContentRequestId = focusContentRequestId
            focusLock.clear()
        }
        // The removal transaction owns focus/scroll while it is pending or awaiting its one
        // post-update handoff. The owned key also survives finish() so the ordinary restore
        // cannot overwrite it with the stale category/first-item request.
        if (
            focusLock.ownedKey != null ||
            removalController.pendingKey != null ||
            removalController.succeeded
        ) {
            logRecentFocus(
                "restore skip lock=${focusLock.ownedKey} pending=${removalController.pendingKey} " +
                    "succeeded=${removalController.succeeded} first=$focusFirstItemRequestId content=$focusContentRequestId",
            )
            return@LaunchedEffect
        }
        val shouldRestore = focusContentRequestId != 0L || remembered.itemKey.isNotBlank()
        val targetEntry = entries.getOrNull(targetIndex)
        if (shouldRestore && targetEntry != null && !editingState.value) {
            logRecentFocus(
                "restore start first=$focusFirstItemRequestId content=$focusContentRequestId " +
                    "remembered=${remembered.itemKey} index=$targetIndex key=${targetEntry.key}",
            )
            gridState.scrollToItem(targetIndex)
            snapshotFlow {
                !editingState.value &&
                    gridState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
            }.first { it }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            withFrameNanos { }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            var focused = focusedEntryKey == targetEntry.key
            if (!focused) {
                for (attempt in 0 until 8) {
                    if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
                    withFrameNanos { }
                    if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
                    val requestResult = runCatching {
                        focusRequesters[targetEntry.key]?.requestFocus()
                    }.getOrDefault(false)
                    withFrameNanos { }
                    logRecentFocus(
                        "restore request key=${targetEntry.key} result=$requestResult " +
                            "observedKey=$focusedEntryKey observedIndex=$focusedEntryIndex index=$targetIndex",
                    )
                    if (focusedEntryKey == targetEntry.key) {
                        focused = true
                        break
                    }
                }
            }
            if (editingState.value || restoreJobRef[0] !== job) return@LaunchedEffect
            if (focused) {
                logRecentFocus(
                    "restore focused key=${targetEntry.key} first=$focusFirstItemRequestId content=$focusContentRequestId",
                )
                val appliedRequestId = focusContentRequestId.takeIf { it != 0L }
                    ?: focusFirstItemRequestId.takeIf { it != 0L }
                if (appliedRequestId != null) {
                    onCategoryEntryFocusApplied(appliedRequestId)
                }
            } else {
                logRecentFocus(
                    "restore failed key=${targetEntry.key} observedKey=$focusedEntryKey retry=$restoreFocusRetry",
                )
                if (restoreFocusRetry < 8) restoreFocusRetry += 1
            }
        }
    }
    LaunchedEffect(searchDoneFocusRequestId, searchDoneFocusKey, entries, searchEditing) {
        val requestId = searchDoneFocusRequestId
        if (requestId == 0L || requestId == lastHandledSearchDoneRequestId) {
            return@LaunchedEffect
        }
        if (searchEditing) return@LaunchedEffect
        val firstEntry = entries.firstOrNull()
        val expectedKey = searchDoneFocusKey.ifBlank { firstEntry?.key.orEmpty() }
        if (
            firstEntry == null || expectedKey.isEmpty() || firstEntry.key != expectedKey ||
            entries.none { it.key == expectedKey }
        ) {
            lastHandledSearchDoneRequestId = requestId
            onSearchDoneFocusApplied(requestId)
            return@LaunchedEffect
        }
        gridState.scrollToItem(0)
        snapshotFlow {
            !editingState.value && entries.firstOrNull()?.key == expectedKey &&
                gridState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
        }.first { it }
        if (editingState.value || entries.firstOrNull()?.key != expectedKey) return@LaunchedEffect
        withFrameNanos { }
        if (editingState.value || entries.firstOrNull()?.key != expectedKey) return@LaunchedEffect
        var focused = focusedEntryKey == expectedKey
        if (!focused) {
            for (attempt in 0 until 8) {
                if (editingState.value || entries.firstOrNull()?.key != expectedKey) {
                    return@LaunchedEffect
                }
                withFrameNanos { }
                if (editingState.value || entries.firstOrNull()?.key != expectedKey) {
                    return@LaunchedEffect
                }
                runCatching { focusRequesters[expectedKey]?.requestFocus() }
                withFrameNanos { }
                if (focusedEntryKey == expectedKey) {
                    focused = true
                    break
                }
            }
        }
        lastHandledSearchDoneRequestId = requestId
        if (focused && !editingState.value && entries.firstOrNull()?.key == expectedKey) {
            navigationMemory.save(destination, expectedKey, 0)
        }
        onSearchDoneFocusApplied(requestId)
    }
    val focusRevealScope = rememberCoroutineScope()
    val focusRevealState = remember { MovieHistoryFocusRevealState() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val focusInsetPx = 0
        val safeBottomInsetPx = 0
        val horizontalSpacing = v6GridHorizontalSpacingDp.dp
        val verticalSpacing = v6GridVerticalSpacingDp.dp
        val bottomContentPadding = (v6Metrics.unitDp * 1.65f).dp
        val columnCount = v6CatalogGridColumns(
            viewportWidthDp = v6Metrics.usableWidthDp,
            viewportHeightDp = v6Metrics.usableHeightDp,
            gridWidthDp = maxWidth.value,
            gridHeightDp = maxHeight.value,
            fontScale = v6Metrics.fontScale,
            isTelevision = isTv,
            paneConstrained = v6PaneConstrained,
            horizontalSpacingDp = v6GridHorizontalSpacingDp,
            homePreferredCardWidthDp = if (isTv && !v6PaneConstrained) {
                homeBoxedCardWidth(
                    isTv = true,
                    screenWidthDp = adaptiveUi.screenWidthDp,
                    screenHeightDp = adaptiveUi.screenHeightDp,
                ).value
            } else {
                null
            },
        )
        // Continue Watching shares the regular Movies/Series catalog cell geometry so a one- or
        // two-item history grid never enlarges individual cards.
        val cellWidth = ((maxWidth - horizontalSpacing * (columnCount - 1)) / columnCount)
            .coerceAtLeast(1.dp)
        val usableGridHeightPx = with(density) {
            (maxHeight - bottomContentPadding).coerceAtLeast(1.dp).roundToPx()
        }
        var boxedFooterHeightPx by remember(entries) { mutableStateOf(0) }
        val compactArtworkHeightPx = if (isTv && boxedFooterHeightPx > 0 && cellWidth > 0.dp) {
            movieCompactArtworkHeightPx(
                cellWidthPx = with(density) { cellWidth.roundToPx() },
                footerHeightPx = boxedFooterHeightPx,
                usableHeightPx = usableGridHeightPx,
                minArtworkHeightPx = with(density) { MOVIE_COMPACT_ARTWORK_MIN_HEIGHT_DP.dp.roundToPx() },
            )
        } else {
            null
        }
        // Re-evaluate the focused card's real bounds when the available viewport changes (header
        // notice appears/clears) without resetting identity or moving to the first item. The
        // focused index is read via rememberUpdatedState so focus moves do not duplicate the work.
        val latestFocusedEntryIndex by rememberUpdatedState(focusedEntryIndex)
        LaunchedEffect(
            maxHeight,
            removalController.pendingKey,
            removalController.succeeded,
            focusLock.ownedKey,
            searchEditing,
        ) {
            if (searchEditing) return@LaunchedEffect
            val index = latestFocusedEntryIndex
            if (
                isTv && index >= 0 && focusLock.ownedKey == null &&
                removalController.pendingKey == null && !removalController.succeeded
            ) {
                withFrameNanos { }
                if (!editingState.value) {
                    revealFocusedGridItem(
                        gridState = gridState,
                        index = index,
                        focusInsetPx = focusInsetPx,
                        safeBottomInsetPx = safeBottomInsetPx,
                        extraMarginPx = focusInsetPx,
                    )
                }
            }
        }
        LaunchedEffect(
            removalController.succeeded,
            removalController.pendingKey,
            entries,
            removalFocusRetry,
            searchEditing,
        ) {
            if (searchEditing) return@LaunchedEffect
            if (!removalController.succeeded) return@LaunchedEffect
            val removedKey = removalController.pendingKey ?: return@LaunchedEffect
            // The old list remains presented until the owner-guarded model update lands.
            if (entries.any { it.key == removedKey }) return@LaunchedEffect
            // A pending category-entry handoff is superseded by the removal target. Consume it
            // before finish() can restart the ordinary restoration effect.
            if (focusFirstItemRequestId != 0L) {
                onCategoryEntryFocusApplied(focusFirstItemRequestId)
            }
            val targetKey = removalController.focusTarget(entries.map { it.key })
            logRecentFocus(
                "removal update removed=$removedKey target=$targetKey keys=${entries.map { it.key }}",
            )
            if (targetKey == null) {
                // The last-card path is owned by the parent category handoff. Do not report a
                // completed focus handoff here; it must observe the category control's focus.
                logRecentFocus("removal target null; yielding to parent empty handoff")
                return@LaunchedEffect
            }
            val targetIndexAfterRemoval = entries.indexOfFirst { it.key == targetKey }
            if (targetIndexAfterRemoval < 0) {
                logRecentFocus("removal target missing from presented list key=$targetKey")
                return@LaunchedEffect
            }
            if (editingState.value) return@LaunchedEffect
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == targetIndexAfterRemoval }) {
                gridState.scrollToItem(targetIndexAfterRemoval)
            }
            snapshotFlow {
                !editingState.value &&
                    gridState.layoutInfo.visibleItemsInfo.any { it.index == targetIndexAfterRemoval }
            }.first { it }
            if (editingState.value) return@LaunchedEffect
            revealFocusedGridItem(
                gridState = gridState,
                index = targetIndexAfterRemoval,
                focusInsetPx = focusInsetPx,
                safeBottomInsetPx = safeBottomInsetPx,
                extraMarginPx = focusInsetPx,
            )
            withFrameNanos { }
            if (editingState.value) return@LaunchedEffect
            // Own the surviving key before requesting focus. The navigation observer and the
            // ordinary restore effect both yield until a real different card receives focus.
            focusLock.own(targetKey)
            var focused = focusedEntryKey == targetKey
            if (!focused) {
                for (attempt in 0 until 8) {
                    if (editingState.value) return@LaunchedEffect
                    withFrameNanos { }
                    if (editingState.value) return@LaunchedEffect
                    val requestResult = runCatching {
                        focusRequesters[targetKey]?.requestFocus()
                    }.getOrDefault(false)
                    withFrameNanos { }
                    logRecentFocus(
                        "removal request key=$targetKey result=$requestResult " +
                            "observedKey=$focusedEntryKey observedIndex=$focusedEntryIndex index=$targetIndexAfterRemoval",
                    )
                    if (focusedEntryKey == targetKey) {
                        focused = true
                        break
                    }
                }
            }
            if (!focused) {
                // Do not claim a completed handoff on a failed request. One bounded retry pass
                // through the layout/effect owner; the shell guard still releases on KeyUp.
                logRecentFocus(
                    "removal focus failed key=$targetKey retry=$removalFocusRetry observedKey=$focusedEntryKey",
                )
                if (removalFocusRetry < 8) removalFocusRetry += 1
                return@LaunchedEffect
            }
            logRecentFocus("removal focus confirmed key=$targetKey index=$targetIndexAfterRemoval")
            navigationMemory.save(destination, targetKey, targetIndexAfterRemoval)
            removalFocusRetry = 0
            removalController.finish()
        }
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columnCount),
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            contentPadding = PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = bottomContentPadding,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(entries, key = { _, entry -> entry.key }) { index, entry ->
                BoxedHistoryCard(
                    entry,
                    { onOpen(entry) },
                    Modifier
                        .fillMaxWidth()
                        .testTag("v6-history-card")
                        .onPreviewKeyEvent { event ->
                            val move = when (event.key) {
                                Key.DirectionLeft -> TvGridFocusMove.LEFT
                                Key.DirectionRight -> TvGridFocusMove.RIGHT
                                Key.DirectionUp -> TvGridFocusMove.UP
                                Key.DirectionDown -> TvGridFocusMove.DOWN
                                else -> return@onPreviewKeyEvent false
                            }
                            if (event.type != KeyEventType.KeyDown) {
                                return@onPreviewKeyEvent false
                            }
                            val nextIndex = nextTvGridFocusIndex(
                                currentIndex = index,
                                itemCount = entries.size,
                                columnCount = columnCount,
                                move = move,
                            )
                            if (nextIndex == null) {
                                if (
                                    move == TvGridFocusMove.UP &&
                                    index < columnCount &&
                                    onMoveToCategories != null
                                ) {
                                    return@onPreviewKeyEvent onMoveToCategories()
                                }
                                return@onPreviewKeyEvent move == TvGridFocusMove.LEFT
                            }
                            val nextEntry = entries.getOrNull(nextIndex)
                                ?: return@onPreviewKeyEvent false
                            val requester = focusRequesters[nextEntry.key]
                                ?: return@onPreviewKeyEvent false
                            if (searchEditing) return@onPreviewKeyEvent true
                            if (gridState.layoutInfo.visibleItemsInfo.any { it.index == nextIndex }) {
                                runCatching { requester.requestFocus() }
                            } else {
                                focusRevealScope.launch {
                                    gridState.scrollToItem(nextIndex)
                                    snapshotFlow {
                                        !editingState.value &&
                                            gridState.layoutInfo.visibleItemsInfo.any {
                                                it.index == nextIndex
                                            }
                                    }.first { it }
                                    withFrameNanos { }
                                    if (!editingState.value) {
                                        runCatching { requester.requestFocus() }
                                    }
                                }
                            }
                            true
                        },
                    identityText = seriesHistoryIdentityText(entry).takeIf { seriesCards },
                    reserveIdentitySlot = seriesCards,
                    catalogPresentation = true,
                    focusRequester = focusRequesters.getValue(entry.key),
                    onFocused = {
                        logRecentFocus(
                            "card focused key=${entry.key} index=$index lock=${focusLock.ownedKey} " +
                                "pending=${removalController.pendingKey} succeeded=${removalController.succeeded}",
                        )
                        focusedEntryIndex = index
                        focusedEntryKey = entry.key
                        // A real move to a different card ends the removal-owned focus lock.
                        focusLock.onFocused(entry.key)
                        // If the user moves away from the intended entry target while a handoff
                        // is still armed, the user's move wins and the handoff is consumed.
                        val pendingEntryRequestId = focusContentRequestId.takeIf { it != 0L }
                            ?: focusFirstItemRequestId.takeIf { it != 0L }
                        if (pendingEntryRequestId != null) {
                            val expectedKey = if (focusFirstItemRequestId != 0L) {
                                entries.firstOrNull()?.key
                            } else {
                                remembered.itemKey
                            }
                            if (entry.key != expectedKey) {
                                onCategoryEntryFocusApplied(pendingEntryRequestId)
                            }
                        }
                        navigationMemory.save(destination, entry.key, index)
                        if (isTv) {
                            // One bounded correction after focus settles, matching the catalog's
                            // single-owner movement instead of competing settling passes.
                            focusRevealState.job?.cancel()
                            focusRevealState.job = focusRevealScope.launch {
                                withFrameNanos { }
                                if (!editingState.value) {
                                    revealFocusedGridItem(
                                        gridState = gridState,
                                        index = index,
                                        focusInsetPx = focusInsetPx,
                                        safeBottomInsetPx = safeBottomInsetPx,
                                        extraMarginPx = focusInsetPx,
                                    )
                                }
                            }
                        }
                    },
                    artworkHeightDp = compactArtworkHeightPx?.let { heightPx ->
                        with(density) { heightPx.toDp() }
                    },
                    onFooterHeightMeasured = { boxedFooterHeightPx = it },
                    onFocusLost = {
                        if (focusedEntryKey == entry.key) focusedEntryKey = null
                        if (focusedEntryIndex == index) focusedEntryIndex = -1
                        logRecentFocus("card focus lost key=${entry.key} index=$index")
                    },
                    onRemoveRequested = { _, remote ->
                        beginRecentHistoryRemoval(
                            remote = remote,
                            controller = removalController,
                            capturedKey = entry.key,
                            capturedKeys = entries.map { it.key },
                            capturedTitle = historyPrimaryTitle(entry),
                            onRemoteRemovalStarted = onRemoteRemovalStarted,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun DiagnosticsCenter(
    state: DiagnosticsState,
    isTv: Boolean,
    onRun: () -> Unit,
    onShare: (ServerDiagnosticsReport) -> Unit,
    topRequester: FocusRequester,
) {
    val colors = LocalHulkColors.current
    val report = state.report
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF11120E))
            .border(1.dp, colors.gold.copy(alpha = .28f), RoundedCornerShape(20.dp))
            .padding(if (isTv) 20.dp else 15.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text("غرفة العمليات الهندسية V3", color = colors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "فحص حقيقي لقدرات السيرفر والشبكة والجهاز وبناء خريطة مميزات قابلة للتنفيذ",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                )
            }
            FocusButton(
                text = when {
                    state.isRunning -> "الفحص يعمل ${state.progress}%"
                    report != null -> "اعادة الفحص"
                    else -> "بدء الفحص الشامل"
                },
                onClick = onRun,
                enabled = !state.isRunning,
                compact = true,
                modifier = Modifier.focusRequester(topRequester),
            )
        }

        if (state.isRunning) {
            DiagnosticsProgress(state.progress, state.stage)
        }
        state.errorMessage?.let { message ->
            Text(message, color = Color(0xFFFF8A80), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        if (report == null && !state.isRunning) {
            Text(
                "الفحص يختبر واجهات Xtream وEPG وCatch-up وعينات HLS وTS ودعم استكمال التحميل وجودة البيانات وقدرات فك الترميز، بدون تشغيل المكتبة كاملة او كشف بيانات الدخول.",
                color = colors.textMuted,
                fontSize = 12.sp,
                lineHeight = 19.sp,
            )
        }

        report?.let { value ->
            DiagnosticsSummary(value, isTv)
            DiagnosticsSectionTitle("مصفوفة القدرات", "تصنيف هندسي يفصل API والبث والجهاز والشبكة بدون معاقبة HTTP او الاختبارات غير الحاسمة")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                value.capabilities.forEach { CapabilityFindingRow(it) }
            }

            DiagnosticsSectionTitle(
                "المشاكل والملاحظات",
                if (value.issues.isEmpty()) "لم يسجل الفحص مشاكل مؤثرة" else "${value.issues.size} ملاحظة تحتاج مراجعة",
            )
            if (value.issues.isEmpty()) {
                Text("كل الفحوصات الاساسية سليمة في هذه الجولة.", color = Color(0xFF8ED39A), fontSize = 12.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    value.issues.forEach { DiagnosticIssueRow(it) }
                }
            }

            DiagnosticsSectionTitle("خريطة تطوير المنصة", "مرتبة حسب الجاهزية والاثر المتوقع")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                value.recommendations.forEachIndexed { index, recommendation ->
                    FeatureRecommendationRow(index + 1, recommendation)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "اخر فحص: ${SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale("ar")).format(Date(value.generatedAtEpochMs))}",
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                )
                FocusButton("مشاركة التقرير الامن", { onShare(value) }, primary = false, compact = true)
            }
            Spacer(Modifier.height(if (isTv) 34.dp else 22.dp))
        }
    }
}

@Composable
private fun DiagnosticsProgress(progress: Int, stage: String) {
    val colors = LocalHulkColors.current
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stage, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("$progress%", color = colors.goldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = .08f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((progress.coerceIn(0, 100) / 100f).coerceAtLeast(.01f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colors.goldBright),
            )
        }
    }
}

@Composable
private fun DiagnosticsSummary(report: ServerDiagnosticsReport, isTv: Boolean) {
    val colors = LocalHulkColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            DiagnosticMetric("النتيجة", "${report.overallScore}/100", report.overallStatus, Modifier.weight(1f))
            DiagnosticMetric("متوسط API", "${report.averageApiLatencyMs} ms", report.portalHost, Modifier.weight(1f))
            DiagnosticMetric(
                "افضل عينة",
                String.format(Locale.US, "%.2f Mbps", report.bestSampleThroughputMbps),
                report.networkSummary,
                Modifier.weight(1f),
            )
            if (isTv) {
                DiagnosticMetric("المساحة", formatBytes(report.availableStorageBytes), report.deviceSummary, Modifier.weight(1f))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            DiagnosticMetric("القنوات", report.liveCount.toString(), "من السيرفر", Modifier.weight(1f))
            DiagnosticMetric("الافلام", report.movieCount.toString(), "من السيرفر", Modifier.weight(1f))
            DiagnosticMetric("المسلسلات", report.seriesCount.toString(), "من السيرفر", Modifier.weight(1f))
            DiagnosticMetric("الفئات", report.categoryCount.toString(), "اجمالي الفئات", Modifier.weight(1f))
        }
    }
}

@Composable
private fun DiagnosticMetric(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    val colors = LocalHulkColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF181914))
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(label, color = colors.textMuted, fontSize = 9.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detail, color = colors.textMuted, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DiagnosticsSectionTitle(title: String, subtitle: String) {
    val colors = LocalHulkColors.current
    Column {
        Text(title, color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = colors.textMuted, fontSize = 10.sp)
    }
}

@Composable
private fun CapabilityFindingRow(finding: CapabilityFinding) {
    val colors = LocalHulkColors.current
    val accent = when (finding.status) {
        CapabilityStatus.SUPPORTED -> Color(0xFF8ED39A)
        CapabilityStatus.PARTIAL -> colors.goldBright
        CapabilityStatus.UNSUPPORTED -> Color(0xFFFF8A80)
        CapabilityStatus.UNSTABLE -> Color(0xFFFFB266)
    }
    val statusText = when (finding.status) {
        CapabilityStatus.SUPPORTED -> "مدعومة"
        CapabilityStatus.PARTIAL -> "جزئية"
        CapabilityStatus.UNSUPPORTED -> "غير مدعومة"
        CapabilityStatus.UNSTABLE -> "غير مستقرة"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF181914))
            .focusable()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
        Column(Modifier.weight(1f)) {
            Text(finding.title, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(finding.details, color = colors.textMuted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(finding.evidence, color = accent.copy(alpha = .82f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(statusText, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DiagnosticIssueRow(issue: DiagnosticIssue) {
    val colors = LocalHulkColors.current
    val accent = when (issue.severity) {
        DiagnosticSeverity.INFO -> colors.goldBright
        DiagnosticSeverity.WARNING -> Color(0xFFFFB266)
        DiagnosticSeverity.CRITICAL -> Color(0xFFFF8A80)
    }
    val severity = when (issue.severity) {
        DiagnosticSeverity.INFO -> "معلومة"
        DiagnosticSeverity.WARNING -> "تحذير"
        DiagnosticSeverity.CRITICAL -> "مشكلة"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(accent.copy(alpha = .08f))
            .border(1.dp, accent.copy(alpha = .28f), RoundedCornerShape(13.dp))
            .focusable()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(issue.title, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(severity, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(issue.details, color = colors.textMuted, fontSize = 10.sp)
        Text("الاجراء: ${issue.action}", color = accent.copy(alpha = .9f), fontSize = 10.sp)
    }
}

@Composable
private fun FeatureRecommendationRow(index: Int, recommendation: FeatureRecommendation) {
    val colors = LocalHulkColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Color(0xFF181914))
            .focusable()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(colors.gold.copy(alpha = .18f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(index.toString(), color = colors.goldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(recommendation.title, color = colors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(recommendation.reason, color = colors.textMuted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Text(recommendation.readiness, color = colors.goldBright, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 2)
    }
}

private fun shareDiagnosticsReport(context: android.content.Context, report: ServerDiagnosticsReport) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تقرير تشخيص NEO 4K")
        putExtra(Intent.EXTRA_TEXT, diagnosticsReportText(report))
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "مشاركة تقرير التشخيص")) }
}

private fun diagnosticsReportText(report: ServerDiagnosticsReport): String = buildString {
    appendLine("تقرير فحص NEO 4K")
    appendLine("النتيجة: ${report.overallScore}/100 - ${report.overallStatus}")
    appendLine("السيرفر: ${report.portalScheme}://${report.portalHost}")
    appendLine("الشبكة: ${report.networkSummary}")
    appendLine("الجهاز: ${report.deviceSummary}")
    appendLine("متوسط API: ${report.averageApiLatencyMs} ms")
    appendLine("افضل عينة: ${String.format(Locale.US, "%.2f Mbps", report.bestSampleThroughputMbps)}")
    appendLine("المحتوى: ${report.liveCount} قناة، ${report.movieCount} فيلم، ${report.seriesCount} مسلسل")
    appendLine()
    appendLine("القدرات:")
    report.capabilities.forEach { finding ->
        appendLine("- ${finding.title}: ${finding.status.name} | ${finding.details} | ${finding.evidence}")
    }
    appendLine()
    appendLine("الملاحظات:")
    if (report.issues.isEmpty()) appendLine("- لا توجد مشاكل مؤثرة")
    report.issues.forEach { issue ->
        appendLine("- ${issue.title}: ${issue.details} | الاجراء: ${issue.action}")
    }
    appendLine()
    appendLine("خريطة التطوير:")
    report.recommendations.forEachIndexed { index, item ->
        appendLine("${index + 1}. ${item.title} - ${item.readiness}: ${item.reason}")
    }
    appendLine()
    appendLine("ملاحظة: التقرير لا يحتوي اسم المستخدم او كلمة المرور او روابط البث الخاصة.")
}

@Composable
private fun CatalogHeader(
    title: String,
    resultCount: Int,
    query: String,
    onSearch: (String) -> Unit,
    onRefresh: () -> Unit,
    isTv: Boolean,
    onMoveToCategories: (() -> Boolean)? = null,
    onManageCategories: (() -> Unit)? = null,
    manageCategoriesRequester: FocusRequester? = null,
    searchIcon: ImageVector? = null,
    countUnit: String = "عنصر",
    toolbarIconTint: Color? = null,
    refreshRequester: FocusRequester? = null,
    downOverrideRequester: FocusRequester? = null,
    onUserFocus: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (onUserFocus == null) {
                    Modifier
                } else {
                    Modifier.onFocusChanged { if (it.hasFocus) onUserFocus() }
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (isTv) TV_PAGE_GUTTER else 0.dp)
                .then(
                    if (isTv && onMoveToCategories != null) {
                        Modifier.onPreviewKeyEvent { event ->
                            val downPressed = event.type == KeyEventType.KeyDown &&
                                event.key == Key.DirectionDown
                            if (!downPressed) {
                                false
                            } else {
                                // A visible notice Retry is the first meaningful target below the
                                // toolbar; otherwise keep the accepted category jump.
                                downOverrideRequester?.let { requester ->
                                    runCatching { requester.requestFocus() }.getOrDefault(false)
                                } ?: onMoveToCategories()
                            }
                        }
                    } else {
                        Modifier
                    },
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isTv && onManageCategories != null) {
                Arrangement.Start
            } else {
                Arrangement.spacedBy(11.dp)
            },
        ) {
            Column(Modifier.width(if (isTv) 185.dp else 105.dp)) {
                Text(title, color = colors.text, fontSize = if (isTv) 27.sp else MOBILE_SECTION_TITLE_SIZE, fontWeight = FontWeight.Bold)
                Text("$resultCount $countUnit", color = colors.textMuted, fontSize = if (isTv) 10.sp else MOBILE_SECTION_COUNT_SIZE)
            }
            if (isTv && onManageCategories != null) {
                Spacer(Modifier.width(11.dp - TV_PAGE_GUTTER))
                HulkTextField(
                    query,
                    onSearch,
                    "ابحث في $title…",
                    Modifier.weight(1f).widthIn(max = 630.dp),
                    leadingIcon = searchIcon,
                    leadingIconTint = toolbarIconTint,
                )
                Spacer(Modifier.width(11.dp))
                ManageCategoriesButton(
                    onClick = onManageCategories,
                    requester = manageCategoriesRequester,
                    iconTint = toolbarIconTint,
                )
                Spacer(Modifier.width(11.dp))
                RoundAction(
                    Icons.Rounded.Refresh,
                    "تحديث",
                    onRefresh,
                    iconTint = toolbarIconTint,
                    requester = refreshRequester,
                )
                Spacer(Modifier.width(TV_PAGE_GUTTER))
            } else {
                HulkTextField(
                    query,
                    onSearch,
                    "ابحث في $title…",
                    Modifier.weight(1f).widthIn(max = 630.dp),
                    leadingIcon = searchIcon,
                    leadingIconTint = toolbarIconTint,
                )
                RoundAction(Icons.Rounded.Refresh, "تحديث", onRefresh, iconTint = toolbarIconTint)
            }
        }
        if (!isTv && onManageCategories != null) {
            Spacer(Modifier.height(8.dp))
            ManageCategoriesButton(
                onClick = onManageCategories,
                requester = manageCategoriesRequester,
                modifier = Modifier.align(Alignment.Start),
                iconTint = toolbarIconTint,
            )
        }
    }
}

@Composable
private fun ManageCategoriesButton(
    onClick: () -> Unit,
    requester: FocusRequester?,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
) {
    FocusButton(
        text = "ادارة الفئات",
        onClick = onClick,
        modifier = if (requester == null) modifier else modifier.focusRequester(requester),
        primary = false,
        compact = true,
        trailingIcon = Icons.Rounded.Tune,
        trailingIconTint = iconTint,
    )
}

@Composable
private fun CategoryBar(
    categories: List<Category>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    showFavorites: Boolean = false,
    showContinue: Boolean = false,
    showAll: Boolean = true,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 4.dp),
    ) {
        if (showAll) {
            item { FocusButton("الكل", { onSelect(null) }, primary = selectedId == null, compact = true) }
        }
        if (showFavorites) {
            item {
                FocusButton(
                    "★ المفضلة",
                    { onSelect(FAVORITES_CATEGORY_ID) },
                    primary = selectedId == FAVORITES_CATEGORY_ID,
                    compact = true,
                )
            }
        }
        if (showContinue) {
            item {
                FocusButton(
                    "▶ متابعة المشاهدة",
                    { onSelect(CONTINUE_CATEGORY_ID) },
                    primary = selectedId == CONTINUE_CATEGORY_ID,
                    compact = true,
                )
            }
        }
        items(categories, key = Category::id) { category ->
            FocusButton(v6DisplayCategoryName(category.name), { onSelect(category.id) }, primary = selectedId == category.id, compact = true)
        }
    }
}

internal data class LiveCategoryStripMetrics(
    val itemMinHeight: Dp = 36.dp,
    val iconSize: Dp = 24.dp,
    val textSizeSp: Int = 12,
    val horizontalPadding: Dp = 9.dp,
    val verticalPadding: Dp = 6.dp,
    val iconGap: Dp = 7.dp,
    val cornerRadius: Dp = 13.dp,
) {
    val compactHeightModifier: Modifier
        get() = Modifier.heightIn(min = itemMinHeight)

    companion object {
        val Default = LiveCategoryStripMetrics()
    }
}

@Composable
internal fun rememberLiveCategoryStripMetrics(): LiveCategoryStripMetrics {
    val adaptiveUi = LocalAdaptiveUi.current
    val shortSide = minOf(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp).toFloat()
    val minHeight = (shortSide * 0.067f).coerceIn(36f, 40f)
    return LiveCategoryStripMetrics(
        itemMinHeight = minHeight.dp,
        iconSize = 24.dp,
        textSizeSp = 12,
        horizontalPadding = 9.dp,
        verticalPadding = 6.dp,
        iconGap = 7.dp,
        cornerRadius = 13.dp,
    )
}

/**
 * Movies/Series category selector, adopting the accepted Live strip appearance.
 *
 * Selection only: All, Favorites and Recent are fixed semantic rows and the real server categories
 * follow in the single committed order shared with that section's manager. Long-press reorder no
 * longer exists on this surface; a held activation can never reorder or hide.
 */
@Composable
private fun CatalogCategoryBar(
    serverCategories: List<Category>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    isTv: Boolean,
    focusRestoreController: CategoryFocusRestoreController,
    initialAllFocusRequester: FocusRequester? = null,
    initialAllFocusPending: Boolean = false,
    noticeRetryRequester: FocusRequester? = null,
) {
    val colors = LocalHulkColors.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val barSaveFocusRequester = remember { FocusRequester() }
    val barScrollSaveFocusRequester = remember { FocusRequester() }
    val ownedAllFocusRequester = remember { FocusRequester() }
    val allFocusRequester = initialAllFocusRequester ?: ownedAllFocusRequester
    val favoritesFocusRequester = remember { FocusRequester() }
    val recentFocusRequester = remember { FocusRequester() }
    val stableCategoryIds = remember(serverCategories) { serverCategories.map(Category::id) }
    val categoryFocusRequesters = remember(stableCategoryIds) {
        stableCategoryIds.associateWith { FocusRequester() }
    }
    var categoryBarHasFocus by remember { mutableStateOf(false) }
    val orderedIds = remember(serverCategories) { serverCategories.map(Category::id) }
    val itemMetrics = rememberLiveCategoryStripMetrics()
    val leadingIds = remember { listOf<String?>(null, FAVORITES_CATEGORY_ID, CONTINUE_CATEGORY_ID) }
    val baseContentPadding = 8.dp
    val sidebarUnderlap = rememberCategorySidebarUnderlap(isTv, baseContentPadding)

    fun selectedFocusTarget(): CategoryFocusTarget? {
        val targetIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        ) ?: return null
        val requester = when (selectedId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            CONTINUE_CATEGORY_ID -> recentFocusRequester
            else -> selectedId?.let(categoryFocusRequesters::get)
        } ?: return null
        return CategoryFocusTarget(selectedId, targetIndex, requester)
    }

    fun retainedOriginRequester(): FocusRequester? {
        if (!focusRestoreController.hasRetainedOrigin) return null
        return when (val origin = focusRestoreController.retainedOriginCategoryId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            CONTINUE_CATEGORY_ID -> recentFocusRequester
            else -> categoryFocusRequesters[origin]
        }
    }
    focusRestoreController.resolveTarget = { selectedFocusTarget() }
    focusRestoreController.restore = { cancelDefaultEntry ->
        restoreSelectedCategoryFocus(
            listState = listState,
            scope = scope,
            controller = focusRestoreController,
            cancelDefaultEntry = cancelDefaultEntry,
        )
    }
    DisposableEffect(focusRestoreController) {
        onDispose {
            focusRestoreController.restore = null
            focusRestoreController.resolveTarget = null
            focusRestoreController.cancel()
        }
    }

    LaunchedEffect(isTv, selectedId, orderedIds) {
        if (isTv) return@LaunchedEffect
        val targetIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        )
        if (targetIndex != null) {
            val anchorIndex = (targetIndex - 1).coerceAtLeast(0)
            listState.scrollToItem(anchorIndex)
        }
    }
    LaunchedEffect(selectedId) { focusRestoreController.clearRetainedOrigin() }

    LazyRow(
        state = listState,
        modifier = Modifier
            // Keep saving and the origin callback in ONE effective group-target onExit. Splitting
            // them across two focusProperties nodes lets Compose's precedence shadow the origin
            // callback while retaining only the saver.
            .focusRequester(barSaveFocusRequester)
            .focusProperties {
                onEnter = {
                    if (isTv) {
                        val retainedRequester = retainedOriginRequester()
                        val retainedFocused = retainedRequester != null &&
                            runCatching { retainedRequester.requestFocus() }.getOrDefault(false)
                        if (!retainedFocused) {
                            // The same-section saved path owns this entry; only fall back to the
                            // selected category when the exact origin no longer exists.
                            focusRestoreController.clearRetainedOrigin()
                            restoreSelectedCategoryFocus(
                                listState = listState,
                                scope = scope,
                                controller = focusRestoreController,
                                cancelDefaultEntry = { cancelFocusChange() },
                            )
                        }
                    }
                }
                onExit = {
                    val ordinaryExit = focusRestoreController.consumeOrdinaryExit() ||
                        requestedFocusDirection == FocusDirection.Up ||
                        requestedFocusDirection == FocusDirection.Down
                    applyCategoryGroupExit(
                        saveFocusedChild = { barSaveFocusRequester.saveFocusedChild() },
                        ordinaryExit = ordinaryExit,
                        clearRetainedOrigin = focusRestoreController::clearRetainedOrigin,
                        retainLastFocusedOrigin = focusRestoreController::retainLastFocusedOrigin,
                    )
                }
            }
            .focusGroup()
            // The LazyRow's scrollable focus target is a second non-focusable boundary below the
            // explicit group. Save its direct chip as well, otherwise legacy restoration stops
            // here even when the group's own child was saved.
            .saveFocusedChildOnExit(barScrollSaveFocusRequester)
            .onFocusChanged { focusState -> categoryBarHasFocus = focusState.hasFocus }
            .then(
                // With a visible notice, UP from any category chip returns to its Retry; without
                // one the accepted spatial route is untouched.
                if (noticeRetryRequester != null) {
                    Modifier.onPreviewKeyEvent { event ->
                        event.type == KeyEventType.KeyDown &&
                            event.key == Key.DirectionUp &&
                            focusRestoreController.requestOrdinaryFocus {
                                noticeRetryRequester.requestFocus()
                            }
                    }
                } else {
                    Modifier
                },
            )
            .extendCategoryViewportTowardStart(sidebarUnderlap.viewportExtraDp.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(
            start = sidebarUnderlap.startContentPaddingDp.dp,
            top = 8.dp,
            end = baseContentPadding,
            bottom = 8.dp,
        ),
    ) {
        item {
            FocusButton(
                "الكل",
                { onSelect(null) },
                primary = selectedId == null,
                compact = true,
                scaleOnFocus = false,
                textSizeSp = itemMetrics.textSizeSp,
                textLineHeightSp = 15,
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, null, selectedId, categoryBarHasFocus,
                        allFocusRequester, focusRestoreController,
                        allowInitialEntry = initialAllFocusPending,
                    )
                    .then(itemMetrics.compactHeightModifier),
            )
        }
        item {
            FocusButton(
                "المفضلة",
                { onSelect(FAVORITES_CATEGORY_ID) },
                primary = selectedId == FAVORITES_CATEGORY_ID,
                compact = true,
                scaleOnFocus = false,
                textSizeSp = itemMetrics.textSizeSp,
                trailingIcon = Icons.Rounded.Favorite,
                trailingIconTint = if (selectedId == FAVORITES_CATEGORY_ID) Color.Black else colors.gold,
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, FAVORITES_CATEGORY_ID, selectedId, categoryBarHasFocus,
                        favoritesFocusRequester, focusRestoreController,
                    )
                    .then(itemMetrics.compactHeightModifier),
            )
        }
        item {
            FocusButton(
                "متابعة المشاهدة",
                { onSelect(CONTINUE_CATEGORY_ID) },
                primary = selectedId == CONTINUE_CATEGORY_ID,
                compact = true,
                scaleOnFocus = false,
                textSizeSp = itemMetrics.textSizeSp,
                trailingIcon = Icons.Outlined.Schedule,
                trailingIconTint = if (selectedId == CONTINUE_CATEGORY_ID) Color.Black else colors.gold,
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, CONTINUE_CATEGORY_ID, selectedId, categoryBarHasFocus,
                        recentFocusRequester, focusRestoreController,
                    )
                    .then(itemMetrics.compactHeightModifier),
            )
        }
        items(serverCategories, key = Category::id) { category ->
            LiveCategoryChip(
                category = category,
                selected = selectedId == category.id,
                isTv = isTv,
                onClick = { onSelect(category.id) },
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, category.id, selectedId, categoryBarHasFocus,
                        categoryFocusRequesters.getValue(category.id), focusRestoreController,
                    ),
                metrics = itemMetrics,
                framedBrandBadge = true,
            )
        }
    }
}

/**
 * Live category selector.
 *
 * Selection only: All, Favorites and Recent are fixed semantic rows and the real server categories
 * follow in the single committed order shared with the manager and the browser. Long-press reorder
 * no longer exists on this surface; a held activation can never reorder or repeatedly select.
 */
@Composable
private fun LiveCategoryBar(
    categories: List<Category>,
    serverCategories: List<Category>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    isTv: Boolean,
    focusRestoreController: CategoryFocusRestoreController,
    initialAllFocusRequester: FocusRequester? = null,
    initialAllFocusPending: Boolean = false,
    noticeRetryRequester: FocusRequester? = null,
) {
    val colors = LocalHulkColors.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val barSaveFocusRequester = remember { FocusRequester() }
    val barScrollSaveFocusRequester = remember { FocusRequester() }
    val ownedAllFocusRequester = remember { FocusRequester() }
    val allFocusRequester = initialAllFocusRequester ?: ownedAllFocusRequester
    val favoritesFocusRequester = remember { FocusRequester() }
    val recentFocusRequester = remember { FocusRequester() }
    val stableCategoryIds = remember(categories) { categories.map(Category::id) }
    val categoryFocusRequesters = remember(stableCategoryIds) {
        stableCategoryIds.associateWith { FocusRequester() }
    }
    var categoryBarHasFocus by remember { mutableStateOf(false) }
    val recentCategory = remember(categories) {
        categories.firstOrNull { it.id == LIVE_TV_PRO_MAIN_RECENT_CATEGORY }
    }
    val orderedIds = remember(serverCategories) { serverCategories.map(Category::id) }
    val itemMetrics = rememberLiveCategoryStripMetrics()
    val leadingIds = remember(recentCategory) {
        listOf<String?>(null, FAVORITES_CATEGORY_ID) + listOfNotNull(recentCategory?.id)
    }
    val baseContentPadding = 8.dp
    val sidebarUnderlap = rememberCategorySidebarUnderlap(isTv, baseContentPadding)

    fun selectedFocusTarget(): CategoryFocusTarget? {
        val targetIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        ) ?: return null
        val requester = when (selectedId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            LIVE_TV_PRO_MAIN_RECENT_CATEGORY -> recentFocusRequester
            else -> selectedId?.let(categoryFocusRequesters::get)
        } ?: return null
        return CategoryFocusTarget(selectedId, targetIndex, requester)
    }

    fun retainedOriginRequester(): FocusRequester? {
        if (!focusRestoreController.hasRetainedOrigin) return null
        return when (val origin = focusRestoreController.retainedOriginCategoryId) {
            null -> allFocusRequester
            FAVORITES_CATEGORY_ID -> favoritesFocusRequester
            LIVE_TV_PRO_MAIN_RECENT_CATEGORY -> recentFocusRequester
            else -> categoryFocusRequesters[origin]
        }
    }
    focusRestoreController.resolveTarget = { selectedFocusTarget() }
    focusRestoreController.restore = { cancelDefaultEntry ->
        restoreSelectedCategoryFocus(
            listState = listState,
            scope = scope,
            controller = focusRestoreController,
            cancelDefaultEntry = cancelDefaultEntry,
        )
    }
    DisposableEffect(focusRestoreController) {
        onDispose {
            focusRestoreController.restore = null
            focusRestoreController.resolveTarget = null
            focusRestoreController.cancel()
        }
    }

    LaunchedEffect(isTv, selectedId, orderedIds) {
        if (isTv) return@LaunchedEffect
        val targetIndex = selectedCategoryFocusIndex(
            selectedId = selectedId,
            leadingIds = leadingIds,
            orderedIds = orderedIds,
        )
        if (targetIndex != null) {
            val anchorIndex = (targetIndex - 1).coerceAtLeast(0)
            listState.scrollToItem(anchorIndex)
        }
    }
    LaunchedEffect(selectedId) { focusRestoreController.clearRetainedOrigin() }

    LazyRow(
        state = listState,
        modifier = Modifier
            // Keep saving and the origin callback in ONE effective group-target onExit. Splitting
            // them across two focusProperties nodes lets Compose's precedence shadow the origin
            // callback while retaining only the saver.
            .focusRequester(barSaveFocusRequester)
            .focusProperties {
                onEnter = {
                    if (isTv) {
                        val retainedRequester = retainedOriginRequester()
                        val retainedFocused = retainedRequester != null &&
                            runCatching { retainedRequester.requestFocus() }.getOrDefault(false)
                        if (!retainedFocused) {
                            // The same-section saved path owns this entry; only fall back to the
                            // selected category when the exact origin no longer exists.
                            focusRestoreController.clearRetainedOrigin()
                            restoreSelectedCategoryFocus(
                                listState = listState,
                                scope = scope,
                                controller = focusRestoreController,
                                cancelDefaultEntry = { cancelFocusChange() },
                            )
                        }
                    }
                }
                onExit = {
                    val ordinaryExit = focusRestoreController.consumeOrdinaryExit() ||
                        requestedFocusDirection == FocusDirection.Up ||
                        requestedFocusDirection == FocusDirection.Down
                    applyCategoryGroupExit(
                        saveFocusedChild = { barSaveFocusRequester.saveFocusedChild() },
                        ordinaryExit = ordinaryExit,
                        clearRetainedOrigin = focusRestoreController::clearRetainedOrigin,
                        retainLastFocusedOrigin = focusRestoreController::retainLastFocusedOrigin,
                    )
                }
            }
            .focusGroup()
            // The LazyRow's scrollable focus target is a second non-focusable boundary below the
            // explicit group. Save its direct chip as well, otherwise legacy restoration stops
            // here even when the group's own child was saved.
            .saveFocusedChildOnExit(barScrollSaveFocusRequester)
            .onFocusChanged { focusState -> categoryBarHasFocus = focusState.hasFocus }
            .then(
                // With a visible notice, UP from any category chip returns to its Retry; without
                // one the accepted Live spatial route is untouched.
                if (noticeRetryRequester != null) {
                    Modifier.onPreviewKeyEvent { event ->
                        event.type == KeyEventType.KeyDown &&
                            event.key == Key.DirectionUp &&
                            focusRestoreController.requestOrdinaryFocus {
                                noticeRetryRequester.requestFocus()
                            }
                    }
                } else {
                    Modifier
                },
            )
            .extendCategoryViewportTowardStart(sidebarUnderlap.viewportExtraDp.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = PaddingValues(
            start = sidebarUnderlap.startContentPaddingDp.dp,
            top = 8.dp,
            end = baseContentPadding,
            bottom = 8.dp,
        ),
    ) {
        item {
            FocusButton(
                "الكل",
                { onSelect(null) },
                primary = selectedId == null,
                compact = true,
                scaleOnFocus = false,
                textSizeSp = itemMetrics.textSizeSp,
                textLineHeightSp = 15,
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, null, selectedId, categoryBarHasFocus,
                        allFocusRequester, focusRestoreController,
                        allowInitialEntry = initialAllFocusPending,
                    )
                    .then(itemMetrics.compactHeightModifier),
            )
        }
        item {
            FocusButton(
                "المفضلة",
                { onSelect(FAVORITES_CATEGORY_ID) },
                primary = selectedId == FAVORITES_CATEGORY_ID,
                compact = true,
                scaleOnFocus = false,
                textSizeSp = itemMetrics.textSizeSp,
                trailingIcon = Icons.Rounded.Favorite,
                trailingIconTint = if (selectedId == FAVORITES_CATEGORY_ID) Color.Black else colors.gold,
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, FAVORITES_CATEGORY_ID, selectedId, categoryBarHasFocus,
                        favoritesFocusRequester, focusRestoreController,
                    )
                    .then(itemMetrics.compactHeightModifier),
            )
        }
        if (recentCategory != null) {
            item {
                FocusButton(
                    "متابعة المشاهدة",
                    { onSelect(recentCategory.id) },
                    primary = selectedId == recentCategory.id,
                    compact = true,
                    scaleOnFocus = false,
                    textSizeSp = itemMetrics.textSizeSp,
                    trailingIcon = Icons.Outlined.Schedule,
                    trailingIconTint = if (selectedId == recentCategory.id) Color.Black else colors.gold,
                    modifier = Modifier
                        .categoryChipFocus(
                            isTv, recentCategory.id, selectedId, categoryBarHasFocus,
                            recentFocusRequester, focusRestoreController,
                        )
                        .then(itemMetrics.compactHeightModifier),
                )
            }
        }
        items(serverCategories, key = Category::id) { category ->
            LiveCategoryChip(
                category = category,
                selected = selectedId == category.id,
                isTv = isTv,
                onClick = { onSelect(category.id) },
                modifier = Modifier
                    .categoryChipFocus(
                        isTv, category.id, selectedId, categoryBarHasFocus,
                        categoryFocusRequesters.getValue(category.id), focusRestoreController,
                    ),
                metrics = itemMetrics,
                framedBrandBadge = true,
            )
        }
    }
}

@Composable
private fun LiveCategoryChip(
    category: Category,
    selected: Boolean,
    isTv: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    metrics: LiveCategoryStripMetrics = LiveCategoryStripMetrics.Default,
    framedBrandBadge: Boolean = false,
    moving: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    // Series keeps its existing long-press reorder callbacks; the Live selector passes none, so
    // the complete Live-only reorder machinery stays inactive there.
    val reorderable = onLongClick != null && onMoveLeft != null && onMoveRight != null
    var focused by remember { mutableStateOf(false) }
    var remoteLongPressHandled by remember { mutableStateOf(false) }
    var selectPressed by remember { mutableStateOf(false) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(selectPressed, reorderable) {
        if (selectPressed && reorderable) {
            delay(650L)
            if (selectPressed && !remoteLongPressHandled) {
                remoteLongPressHandled = true
                onLongClick?.invoke()
            }
        }
    }
    val shape = RoundedCornerShape(metrics.cornerRadius)
    Row(
        modifier = modifier
            .then(metrics.compactHeightModifier)
            .clip(shape)
            .background(
                when {
                    selected -> colors.gold
                    moving -> colors.gold.copy(alpha = .30f)
                    else -> Color(0xFF181914)
                },
            )
            .goldFocusEdge(shape = shape, visible = focused)
            .border(
                if (focused || moving) 2.dp else 1.dp,
                if (focused || moving) colors.goldBright else colors.line.copy(alpha = .40f),
                shape,
            )
            .pointerInput(category.id, reorderable) {
                if (reorderable) {
                    detectTapGestures(
                        onTap = { onClick() },
                        onLongPress = onLongClick?.let { longPress -> { longPress() } },
                    )
                }
            }
            .pointerInput(category.id, moving, reorderable) {
                if (reorderable && moving) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onDragCancel = { dragAccumulator = 0f },
                        onDragEnd = {
                            when {
                                dragAccumulator >= 48f -> onMoveRight?.invoke()
                                dragAccumulator <= -48f -> onMoveLeft?.invoke()
                            }
                            dragAccumulator = 0f
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        dragAccumulator += dragAmount
                    }
                }
            }
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent { event ->
                if (!reorderable) return@onPreviewKeyEvent false
                val selectKey = event.key == Key.Enter || event.key == Key.DirectionCenter
                when {
                    selectKey && event.type == KeyEventType.KeyDown -> {
                        selectPressed = true
                        true
                    }
                    selectKey && event.type == KeyEventType.KeyUp -> {
                        selectPressed = false
                        if (!remoteLongPressHandled) onClick()
                        remoteLongPressHandled = false
                        true
                    }
                    moving && event.type == KeyEventType.KeyUp && event.key == Key.DirectionLeft -> {
                        onMoveLeft?.invoke(); true
                    }
                    moving && event.type == KeyEventType.KeyUp && event.key == Key.DirectionRight -> {
                        onMoveRight?.invoke(); true
                    }
                    moving && event.type == KeyEventType.KeyDown &&
                        (event.key == Key.DirectionLeft || event.key == Key.DirectionRight) -> true
                    else -> false
                }
            }
            .clickable(onClick = onClick, role = Role.Button)
            .padding(horizontal = metrics.horizontalPadding, vertical = metrics.verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(metrics.iconGap, Alignment.CenterHorizontally),
    ) {
        val badgeShape = RoundedCornerShape(if (framedBrandBadge) 7.dp else 10.dp)
        Box(
            modifier = Modifier
                .size(metrics.iconSize)
                .clip(badgeShape)
                .background(Color(0xFF10110D))
                .border(
                    1.dp,
                    if (framedBrandBadge) colors.gold.copy(alpha = .70f) else colors.line.copy(alpha = .35f),
                    badgeShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isTv) {
                TvFittedBrandMark(Modifier.fillMaxSize().padding(if (framedBrandBadge) 3.dp else 2.dp))
            } else {
                BrandLogo(Modifier.fillMaxSize().padding(if (framedBrandBadge) 3.dp else 2.dp))
            }
        }
        Text(
            text = if (moving) "↔ ${v6DisplayCategoryName(category.name)}" else v6DisplayCategoryName(category.name),
            color = if (selected) Color.Black else colors.text,
            fontSize = metrics.textSizeSp.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

/**
 * Centered bounded dark category manager.
 *
 * Movies keeps its existing visibility-only behavior. The Live variant additionally owns the only
 * server-category reorder surface: a fixed header/footer with a scrolling list, one TV focus target
 * per row, remote long-OK move mode with explicit commit/cancel and a continuous phone
 * long-press drag whose stable-id order commits only on drop.
 */
@Composable
internal fun CategoryManagerDialog(
    categories: List<Category>,
    hiddenIds: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String,
    emptyText: String,
    liveStyle: Boolean = false,
    onCommitOrder: ((List<String>) -> Unit)? = null,
    centeredTvPanel: Boolean = false,
    foldSafePane: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val reorderEnabled = onCommitOrder != null
    // Measured both hint modes before layout so the centered TV manager width stays stable when
    // entering/leaving reorder mode and reserves the wider complete strip.
    val normalHintItems = remember(reorderEnabled) {
        managementHintItems(isTv = true, moving = false, reorderEnabled = reorderEnabled)
    }
    val reorderHintItems = remember(reorderEnabled) {
        managementHintItems(isTv = true, moving = true, reorderEnabled = reorderEnabled)
    }
    val measuredHintWidthDp = maxOf(
        rememberRemoteHintStripRequiredWidthDp(normalHintItems),
        rememberRemoteHintStripRequiredWidthDp(reorderHintItems),
    )
    val captionHorizontalPaddingDp = managementDialogHorizontalPaddingDp(
        unitDp = v6Metrics.unitDp,
        isTelevision = adaptiveUi.isTelevision,
    )
    val commitOrder by rememberUpdatedState(onCommitOrder)
    val committedIds = remember(categories) { categories.map(Category::id) }
    val orderDraft = remember { LiveCategoryOrderDraft(committedIds) }
    var movingId by remember { mutableStateOf<String?>(null) }
    var remoteMoving by remember { mutableStateOf(false) }
    var dragActive by remember { mutableStateOf(false) }
    var backSequenceConsumed by remember { mutableStateOf(false) }
    // NaN until a drag gesture binds its real pointer coordinate; never inherited across gestures.
    var dragPointerY by remember { mutableFloatStateOf(Float.NaN) }
    var listWindowBounds by remember { mutableStateOf<Rect?>(null) }
    val displayIds = orderDraft.displayIds
    val movingIndex = movingId?.let { displayIds.indexOf(it) } ?: -1
    val displayCategories = remember(displayIds, categories) {
        val byId = categories.associateBy(Category::id)
        (displayIds.mapNotNull(byId::get) + categories.filterNot { it.id in displayIds })
            .distinctBy(Category::id)
    }
    val categoryFocusRequesters = remember(categories) {
        categories.associate { it.id to FocusRequester() }
    }
    val listState = rememberLazyListState()
    val initialFocusRequester = remember { FocusRequester() }

    fun finishMove() {
        movingId = null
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
        commitOrder?.invoke(committed)
    }
    val applyDragPointer: (Float) -> Unit = { pointerY ->
        dragPointerY = pointerY
        val currentMoving = movingId
        val listRect = listWindowBounds
        if (currentMoving != null && listRect != null) {
            // Hit-test only the currently laid-out rows so scrolling/recycling can never target a
            // disposed row's stale geometry.
            val rows = listState.layoutInfo.visibleItemsInfo.mapNotNull { item ->
                val key = item.key as? String ?: return@mapNotNull null
                LiveCategoryRowGeometry(key = key, offset = item.offset, size = item.size)
            }
            val hovered = liveCategoryDragTargetKey(rows, pointerY, listRect.top)
            if (hovered != null && hovered != currentMoving) {
                val targetIndex = orderDraft.displayIds.indexOf(hovered)
                if (targetIndex >= 0) orderDraft.move(currentMoving, targetIndex)
            }
        }
    }
    // An incompatible catalog/scope change cancels the obsolete draft; disposal cancels too.
    LaunchedEffect(committedIds) {
        orderDraft.reset(committedIds)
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
    // A remote move keeps the moved category attached, revealed and focused after each step.
    LaunchedEffect(displayIds, movingId, remoteMoving) {
        val id = movingId ?: return@LaunchedEffect
        if (!remoteMoving) return@LaunchedEffect
        val index = displayIds.indexOf(id)
        if (index < 0) return@LaunchedEffect
        if (listState.layoutInfo.visibleItemsInfo.none { it.index == index }) {
            listState.scrollToItem(index)
            withFrameNanos { }
            runCatching { categoryFocusRequesters[id]?.requestFocus() }
        }
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { initialFocusRequester.requestFocus() }
    }
    val baseOuterMarginDp = managementDialogOuterMarginDp(v6Metrics.unitDp)
    val outerVerticalMarginDp = if (centeredTvPanel) {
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
            modifier = Modifier.fillMaxSize(),
            contentAlignment = AbsoluteAlignment.TopLeft,
        ) {
            val windowWidthDp = maxWidth.value
            val windowHeightDp = maxHeight.value
            val foldPlan = if (foldSafePane) {
                v6LocalPanePlan(
                    paneBoundsPx = v6Metrics.paneBoundsPx,
                    rootBoundsPx = Rect(
                        0f,
                        0f,
                        with(density) { windowWidthDp.dp.toPx() },
                        with(density) { windowHeightDp.dp.toPx() },
                    ),
                    density = density.density,
                    posture = v6Metrics.posture,
                    hasSeparatingFeature = v6Metrics.hasSeparatingFeature,
                    fallbackWidthDp = windowWidthDp,
                    fallbackHeightDp = windowHeightDp,
                )
            } else {
                null
            }
            val constrainedPane = foldPlan
                ?.takeIf { it.mode != V6ScreenPaneMode.CONTINUOUS }
                ?.primary
            val paneModifier = if (constrainedPane != null) {
                val safeLeft = maxOf(constrainedPane.leftDp, v6Metrics.insets.leftDp)
                val safeRight = minOf(
                    constrainedPane.rightDp,
                    v6Metrics.widthDp - v6Metrics.insets.rightDp,
                ).coerceAtLeast(safeLeft + 1f)
                val safeTop = maxOf(constrainedPane.topDp, v6Metrics.insets.topDp)
                val safeBottom = minOf(
                    constrainedPane.bottomDp,
                    v6Metrics.heightDp - v6Metrics.insets.effectiveBottomDp,
                ).coerceAtLeast(safeTop + 1f)
                Modifier
                    .absoluteOffset(safeLeft.dp, safeTop.dp)
                    .size((safeRight - safeLeft).dp, (safeBottom - safeTop).dp)
                    .testTag("category-manager-fold-pane")
            } else {
                Modifier.fillMaxSize().safeDrawingPadding()
            }
            BoxWithConstraints(
                modifier = paneModifier.padding(
                    horizontal = baseOuterMarginDp.dp,
                    vertical = outerVerticalMarginDp.dp,
                ),
                contentAlignment = if (centeredTvPanel) Alignment.Center else AbsoluteAlignment.CenterRight,
            ) {
            val catalogFamily = astraFamily(
                v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, adaptiveUi.isTelevision, v6Metrics.hasFeatureData,
            )
            val preferredWidth = (v6Metrics.unitDp * 31f).dp
            val sharedTvWidth = managementDialogTvWidthDp(
                usableWidthDp = v6Metrics.usableWidthDp,
                unitDp = v6Metrics.unitDp,
                availableSafeWidthDp = maxWidth.value,
                measuredHintStripWidthDp = measuredHintWidthDp,
                panelHorizontalPaddingDp = captionHorizontalPaddingDp,
            ).dp
            val dialogWidth = when {
                centeredTvPanel -> minOf(maxWidth, sharedTvWidth)
                catalogFamily == AstraDeviceFamily.PHONE -> maxWidth
                else -> minOf(maxWidth, preferredWidth)
            }
            val dialogHeight = maxHeight.coerceAtLeast(200.dp)
            val shape = RoundedCornerShape((v6Metrics.unitDp * 1.85f).coerceIn(18f, 30f).dp)
            Column(
                modifier = Modifier
                    .testTag("category-manager-panel")
                    .width(dialogWidth)
                    .height(dialogHeight)
                    .clip(shape)
                    .background(v6.sheet)
                    .border(1.dp, v6.rule, shape)
                    .v6FocusEdge(
                        shape = shape,
                        visible = false,
                        unitDp = v6Metrics.unitDp,
                        isTelevision = adaptiveUi.isTelevision,
                    )
                    .padding(
                        horizontal = captionHorizontalPaddingDp.dp,
                        vertical = (v6Metrics.unitDp * 0.9f).coerceIn(10f, 20f).dp,
                    )
                    .onPreviewKeyEvent { event ->
                        // While moving, consume the complete BACK sequence: the first press cancels
                        // the draft, keeps the manager open and its release can never close it.
                        val isBack =
                            event.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_BACK
                        if (reorderEnabled && isBack && (movingId != null || backSequenceConsumed)) {
                            if (event.type == KeyEventType.KeyDown) {
                                if (movingId != null) cancelMove()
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
                ManagementDialogHeader(
                    title = title,
                    closeDescription = if (movingId != null) "الغاء الترتيب" else "اغلاق",
                    onClose = {
                        if (movingId != null) cancelMove() else onDismiss()
                    },
                    closeFocusRequester = if (categories.isEmpty()) initialFocusRequester else null,
                )
                if (categories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emptyText, color = colors.textMuted, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .onGloballyPositioned { listWindowBounds = it.boundsInWindow() },
                        verticalArrangement = Arrangement.spacedBy((v6Metrics.unitDp * 0.55f).coerceIn(5f, 10f).dp),
                    ) {
                        itemsIndexed(displayCategories, key = { _, category -> category.id }) { index, category ->
                            LiveCategoryManagerRow(
                                category = category,
                                positionLabel = (index + 1).toString().padStart(2, '0'),
                                hidden = category.id in hiddenIds,
                                moving = movingId == category.id,
                                canMoveUp = movingId == category.id && movingIndex > 0,
                                canMoveDown = movingId == category.id &&
                                    movingIndex in 0 until displayIds.lastIndex,
                                reorderEnabled = reorderEnabled,
                                onToggle = { if (movingId == null) onToggle(category.id) },
                                onEnterMove = {
                                    if (movingId == null) {
                                        orderDraft.start()
                                        movingId = category.id
                                        remoteMoving = true
                                    }
                                },
                                onMoveUp = {
                                    val index = orderDraft.displayIds.indexOf(category.id)
                                    if (index > 0) orderDraft.move(category.id, index - 1)
                                },
                                onMoveDown = {
                                    val index = orderDraft.displayIds.indexOf(category.id)
                                    if (index in 0 until orderDraft.displayIds.lastIndex) {
                                        orderDraft.move(category.id, index + 1)
                                    }
                                },
                                onCommitMove = { commitMove() },
                                onDragStart = { pointerY ->
                                    if (movingId == null) {
                                        dragPointerY = pointerY
                                        orderDraft.start()
                                        movingId = category.id
                                        remoteMoving = false
                                        dragActive = true
                                    }
                                },
                                onDragMove = applyDragPointer,
                                onDrop = { commitMove() },
                                onDragCancel = { cancelMove() },
                                modifier = if (category.id == displayCategories.first().id) {
                                    Modifier.focusRequester(initialFocusRequester)
                                } else {
                                    Modifier
                                },
                                focusRequester = categoryFocusRequesters[category.id],
                                liveStyle = liveStyle,
                                v6Style = true,
                            )
                        }
                    }
                }
                ManagementHintBar(
                    isTv = adaptiveUi.isTelevision,
                    moving = movingId != null,
                    reorderEnabled = reorderEnabled,
                )
            }
            }
        }
    }
}

@Composable
private fun LiveCategoryManagerRow(
    category: Category,
    positionLabel: String? = null,
    hidden: Boolean,
    moving: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    reorderEnabled: Boolean,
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
    liveStyle: Boolean = false,
    v6Style: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    var longPressConsumed by remember(category.id) { mutableStateOf(false) }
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
    // Focus is distinct from hidden/moving state and never toggles visibility; the pale edge stays
    // inside the row bounds with no scale or size jump.
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape((if (v6Style) v6Metrics.unitDp * 0.8f else 12f).coerceIn(10f, 16f).dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                when {
                    v6Style && moving -> v6.selectedFocusFill
                    v6Style -> v6.raised
                    moving -> NeoNeutralSurfaces.control
                    else -> NeoNeutralSurfaces.card
                },
            )
            .then(
                if (v6Style) {
                    Modifier.v6FocusEdge(
                        shape = shape,
                        visible = showFocused,
                        unitDp = v6Metrics.unitDp,
                        isTelevision = adaptiveUi.isTelevision,
                    )
                } else {
                    Modifier
                },
            )
            .border(
                width = if (v6Style) {
                    if (showFocused) 0.dp else if (moving) 1.dp else 0.dp
                } else if (showFocused || moving) 2.dp else 1.dp,
                color = when {
                    v6Style && showFocused -> Color.Transparent
                    v6Style && moving -> v6.action.copy(alpha = .62f)
                    v6Style -> Color.Transparent
                    showFocused -> colors.goldBright
                    moving -> colors.gold.copy(alpha = .62f)
                    else -> NeoNeutralSurfaces.stroke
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
                            if (v6Style) v6.action else colors.goldBright,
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
                            colors.goldBright,
                        )
                    }
                }
            }
            .then(
                if (reorderEnabled && focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier,
            )
            .onGloballyPositioned { coordinates ->
                // Only this row's own anchor coordinate is kept; hit-testing uses the list's
                // current laid-out rows, never a stored per-row bounds map.
                rowTopWindow.floatValue = coordinates.boundsInWindow().top
            }
            .onFocusChanged { focused = it.isFocused }
            .then(if (reorderEnabled) Modifier.focusable() else Modifier)
            .then(
                if (reorderEnabled) {
                    Modifier.onPreviewKeyEvent { event ->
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
                } else {
                    Modifier
                },
            )
            .then(
                if (reorderEnabled) {
                    Modifier.pointerInput(category.id) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            // A real unconsumed quick release toggles once; a consumed/cancelled
                            // change never toggles, starts a drag or commits. Slop movement stays
                            // with ordinary list scrolling.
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
                            // One continuous long-press drag owns the gesture; only an unconsumed
                            // release commits, and it is consumed so no tap toggle can follow. The
                            // drag starts from the real current pointer coordinate of this gesture.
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
                } else {
                    Modifier
                },
            )
            .then(
                if (reorderEnabled) {
                    // Accessible hide/show activation and state without a second pointer handler:
                    // touch stays owned by the custom gesture, TV by the preview key handler.
                    Modifier.semantics(mergeDescendants = true) {
                        role = Role.Button
                        stateDescription = if (hidden) "مخفية" else "ظاهرة"
                        if (!moving) {
                            onClick(label = if (hidden) "اظهار الفئة" else "اخفاء الفئة") {
                                currentOnToggle()
                                true
                            }
                        }
                    }
                } else {
                    Modifier.clickable(role = Role.Button, onClick = onToggle)
                },
            )
            .padding(
                horizontal = if (v6Style) (v6Metrics.unitDp * 0.9f).coerceIn(12f, 20f).dp else 12.dp,
                vertical = if (v6Style) (v6Metrics.unitDp * 0.62f).coerceIn(8f, 14f).dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            if (v6Style) (v6Metrics.unitDp * 0.68f).coerceIn(8f, 14f).dp else 10.dp,
        ),
    ) {
        if (v6Style) {
            // V6 row anatomy: drag grip physical RIGHT, position number, flexible full name, eye LEFT.
            if (reorderEnabled) {
                Icon(
                    painter = painterResource(R.drawable.v6_ic_grip),
                    contentDescription = "اسحب للترتيب",
                    tint = if (moving) v6.action else v6.hint,
                    modifier = Modifier.size((v6Metrics.unitDp * 1.25f).coerceIn(16f, 22f).dp),
                )
            }
            if (!positionLabel.isNullOrBlank()) {
                Text(
                    text = positionLabel,
                    color = v6.hint,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
            Text(
                text = v6BidiIsolate(v6DisplayCategoryName(category.name)),
                color = if (hidden) v6.hint else v6.text,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Right,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painter = painterResource(
                    if (hidden) R.drawable.v6_ic_hide else R.drawable.v6_ic_view,
                ),
                contentDescription = if (hidden) "مخفية" else "ظاهرة",
                tint = if (hidden) v6.hint else v6.action,
                modifier = Modifier.size((v6Metrics.unitDp * 1.35f).coerceIn(18f, 26f).dp),
            )
        } else {
            Text(
                text = v6DisplayCategoryName(category.name),
                color = if (hidden) colors.textMuted else colors.text,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = if (reorderEnabled) Int.MAX_VALUE else 1,
                overflow = if (reorderEnabled) TextOverflow.Clip else TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = if (hidden) "مخفية" else "ظاهرة",
                tint = when {
                    hidden -> colors.textMuted
                    liveStyle -> colors.gold
                    else -> colors.goldBright
                },
                modifier = Modifier.size(18.dp),
            )
            if (reorderEnabled) {
                Icon(
                    imageVector = Icons.Rounded.DragHandle,
                    contentDescription = "اسحب للترتيب",
                    tint = if (moving) colors.goldBright else colors.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun FavoriteHint(isTv: Boolean) {
    val colors = LocalHulkColors.current
    Text(
        text = if (isTv) "تلميح: اضغط مطولا زر OK لاضافة او ازالة العنصر من المفضلة" else "تلميح: اضغط مطولا على العنصر لاضافته او ازالته من المفضلة",
        color = colors.textMuted,
        fontSize = 9.sp,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Composable
private fun PageTitle(
    title: String,
    subtitle: String,
    count: Int,
    icon: ImageVector,
    isTv: Boolean = false,
) {
    val colors = LocalHulkColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isTv) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(colors.gold.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                Icon(icon, title, tint = colors.goldBright, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(11.dp))
        }
        Column {
            Text(title, color = colors.text, fontSize = if (isTv) 27.sp else MOBILE_SECTION_TITLE_SIZE, fontWeight = FontWeight.Bold)
            Text(
                text = if (isTv) {
                    if (count > 0) "$subtitle  •  $count" else subtitle
                } else {
                    "$count عنصر"
                },
                color = colors.textMuted,
                fontSize = if (isTv) 11.sp else MOBILE_SECTION_COUNT_SIZE,
            )
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    val colors = LocalHulkColors.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandLogo(Modifier.size(70.dp).graphicsLayer { alpha = .65f })
        Spacer(Modifier.height(10.dp))
        Text(message, color = colors.textMuted, fontSize = 13.sp)
    }
}

internal fun newest(content: List<ContentItem>): List<ContentItem> =
    content.sortedByDescending { it.addedAtEpochSeconds ?: 0L }

internal fun ContentItem.matchesSearch(rawQuery: String): Boolean =
    matchesSearchNormalized(rawQuery.trim())

/** Allocation-free matcher for callers that already trimmed the query. */
internal fun ContentItem.matchesSearchNormalized(query: String): Boolean {
    if (query.isEmpty()) return true
    return name.contains(query, ignoreCase = true) ||
        year?.contains(query, ignoreCase = true) == true ||
        genre?.contains(query, ignoreCase = true) == true ||
        plot?.contains(query, ignoreCase = true) == true ||
        nowPlaying?.contains(query, ignoreCase = true) == true
}

internal fun HistoryEntry.isResumable(): Boolean =
    !isLive && positionMs > 0L &&
        (durationMs <= 0L || positionMs.toDouble() / durationMs < .92)

internal fun categoryMatches(
    item: ContentItem,
    selectedId: String?,
    isFavorite: (ContentItem) -> Boolean,
): Boolean = when (selectedId) {
    null -> true
    FAVORITES_CATEGORY_ID -> isFavorite(item)
    CONTINUE_CATEGORY_ID -> false
    else -> item.categoryId == selectedId
}

/**
 * True when the authoritative selection points at a server category that the Movie-only manager
 * has just hidden. All/Favorites/Recent remain available, so the caller falls back to "الكل".
 */
internal fun isHiddenServerCategorySelection(
    selectedId: String?,
    hiddenIds: Set<String>,
): Boolean = selectedId != null &&
    selectedId != FAVORITES_CATEGORY_ID &&
    selectedId != CONTINUE_CATEGORY_ID &&
    selectedId in hiddenIds

/** Owner-approved catalog count unit: Movies counts films, every other catalog counts items. */
internal fun catalogCountUnit(type: ContentType): String = when (type) {
    ContentType.MOVIE -> "فلم"
    ContentType.SERIES -> "مسلسل"
    else -> "عنصر"
}

private data class DestinationEntry(val destination: MainDestination, val icon: ImageVector, val label: String)

private val destinations = listOf(
    DestinationEntry(MainDestination.HOME, Icons.Rounded.Home, "الرئيسية"),
    DestinationEntry(MainDestination.LIVE, Icons.Rounded.LiveTv, "البث المباشر"),
    DestinationEntry(MainDestination.MOVIES, Icons.Rounded.Movie, "الافلام"),
    DestinationEntry(MainDestination.SERIES, Icons.Rounded.Tv, "المسلسلات"),
    DestinationEntry(MainDestination.FAVORITES, Icons.Rounded.Favorite, "المفضلة"),
    DestinationEntry(MainDestination.SEARCH, Icons.Rounded.Search, "البحث"),
    DestinationEntry(MainDestination.DOWNLOADS, Icons.Rounded.Download, "التنزيلات"),
    DestinationEntry(MainDestination.SETTINGS, Icons.Rounded.Settings, "الاعدادات"),
)

/**
 * Horizon Gold V6 persistent shell header (P01 bridge).
 *
 * Replaces the old vertical rail for migrated main-shell layouts while preserving the exact
 * destination keys, callbacks, focus requesters and selection semantics. Arabic order is
 * physically right-anchored: primary destinations appear in reading order (Home rightmost),
 * with stable source-gated utilities and the fitted NEO 4K mark. The legacy rail composables
 * stay available for unported callers but are not duplicated alongside this header.
 */
private data class V6ShellUtility(
    val destination: MainDestination?,
    val painterRes: Int,
    val label: String,
    val unread: Boolean = false,
    val account: Boolean = false,
    val action: (() -> Unit)? = null,
    val requester: FocusRequester? = null,
)

/** Stable physical right→left utility order (also used verbatim by the overflow sheet). */
internal enum class V6ShellUtilityKind {
    SEARCH,
    FAVORITES,
    DOWNLOADS,
    NOTIFICATIONS,
    REFRESH,
    CUSTOMIZE_HOME,
    SETTINGS,
    ACCOUNT,
}

internal fun v6ShellUtilityOrder(
    downloadsEnabled: Boolean,
    isHome: Boolean,
    hasCustomizeAction: Boolean,
): List<V6ShellUtilityKind> = buildList {
    add(V6ShellUtilityKind.SEARCH)
    add(V6ShellUtilityKind.FAVORITES)
    if (downloadsEnabled) add(V6ShellUtilityKind.DOWNLOADS)
    add(V6ShellUtilityKind.NOTIFICATIONS)
    if (isHome) {
        add(V6ShellUtilityKind.REFRESH)
        if (hasCustomizeAction) add(V6ShellUtilityKind.CUSTOMIZE_HOME)
    }
    add(V6ShellUtilityKind.SETTINGS)
    add(V6ShellUtilityKind.ACCOUNT)
}

@Composable
private fun V6UnreadBadge(
    unreadCount: Int,
    modifier: Modifier = Modifier,
    maxContainerDp: Float = 48f,
    surroundingColor: Color = LocalHulkV6Colors.current.underlay,
) {
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val badge = v6HeaderBadgeMetrics(
        unreadCount = unreadCount,
        unitDp = v6Metrics.unitDp,
        fontScale = density.fontScale,
        maxContainerDp = maxContainerDp,
    ) ?: return
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .width(badge.widthDp.dp)
            .height(badge.heightDp.dp)
            .clip(shape)
            .background(surroundingColor),
        contentAlignment = Alignment.Center,
    ) {
        // The separator is the real header surface at 1.5dp; the red fill and the text live
        // inside it, with the size metrics reserving both the cutout and the digit area.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(badge.separatorDp.dp)
                .clip(shape)
                .background(V6_HEADER_BADGE_BACKGROUND),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = badge.label,
                color = V6_HEADER_BADGE_TEXT,
                fontSize = badge.fontSizeSp.sp,
                lineHeight = badge.fontSizeSp.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun V6HeaderTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textSizeSp: TextUnit,
    horizontalPaddingDp: Dp?,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val underlinePx = with(density) {
        (v6Metrics.unitDp * 0.18f).coerceAtLeast(2f).dp.toPx()
    }
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape(12.dp)
    val display = v6BidiIsolate(label)
    Text(
        text = display,
        color = if (selected) v6.action else v6.text,
        fontSize = textSizeSp,
        fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        modifier = modifier
            .clip(shape)
            .v6FocusEdge(
                shape = shape,
                visible = showFocused,
                unitDp = v6Metrics.unitDp,
                isTelevision = adaptiveUi.isTelevision,
            )
            .then(
                if (selected) {
                    Modifier.drawWithContent {
                        drawContent()
                        if (size.width > 0f) {
                            drawRect(
                                color = v6.action,
                                topLeft = Offset(0f, size.height - underlinePx),
                                size = Size(size.width, underlinePx),
                            )
                        }
                    }
                } else Modifier,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = display
                this.selected = selected
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = horizontalPaddingDp ?: 12.dp,
                vertical = 9.dp,
            ),
    )
}

@Composable
private fun V6ShellGlyphButton(
    painterRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    visualSizeDp: Dp,
    touchMinimum: Boolean,
    isTelevision: Boolean,
    unreadCount: Int = 0,
    headerUtility: Boolean = false,
    outerSizeOverride: Dp? = null,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val touchSize = outerSizeOverride
        ?: if (touchMinimum) maxOf(visualSizeDp, 48.dp) else maxOf(visualSizeDp, 40.dp)
    val interactiveModifier = Modifier
        .then(modifier)
        .onFocusChanged {
            focused = it.isFocused
        }
        .semantics(mergeDescendants = true) {
            contentDescription = label
            if (unreadCount > 0) stateDescription = "$unreadCount غير مقروء"
        }
        .clickable(role = Role.Button, onClick = onClick)
    val glyphContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(visualSizeDp)
                .clip(CircleShape)
                .background(
                    when {
                        showFocused && selected -> v6.selectedFocusFill
                        showFocused -> v6.focusFill
                        selected -> v6.tint
                        else -> v6.utility
                    },
                )
                .v6FocusEdge(
                    shape = CircleShape,
                    visible = showFocused,
                    unitDp = v6Metrics.unitDp,
                    isTelevision = isTelevision,
                )
                .border(
                    width = if (showFocused) 0.dp else 1.dp,
                    color = when {
                        showFocused -> Color.Transparent
                        headerUtility && selected -> v6.action.copy(alpha = .38f)
                        headerUtility -> Color.White.copy(alpha = .035f)
                        else -> v6.rule
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = rememberV6HeaderVector(painterRes),
                contentDescription = null,
                tint = if (selected) v6.action else v6.text,
                modifier = Modifier.size((visualSizeDp * 0.55f).coerceIn(16.dp, 34.dp)),
            )
        }
    }
    Box(
        modifier = Modifier
            .size(touchSize)
            .then(if (unreadCount > 0) Modifier else interactiveModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (unreadCount > 0) {
            // The clickable focus layer wraps only the visual circle; the badge stays a sibling
            // above it so its fill/digits/cutout remain exact when the bell is focused.
            Box(
                modifier = Modifier.fillMaxSize().then(interactiveModifier),
                contentAlignment = Alignment.Center,
            ) {
                glyphContent()
            }
            V6UnreadBadge(
                unreadCount = unreadCount,
                maxContainerDp = touchSize.value,
                surroundingColor = v6.underlay,
                modifier = Modifier
                    .align(AbsoluteAlignment.TopRight)
                    .testTag("v6-unread-badge"),
            )
        } else {
            glyphContent()
        }
    }
}

@Composable
private fun V6HeaderMenuRow(
    label: String,
    selected: Boolean,
    painterRes: Int?,
    icon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unreadCount: Int = 0,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape((v6Metrics.unitDp * 0.6f).coerceIn(8f, 14f).dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = (v6Metrics.unitDp * 3.45f).coerceIn(48f, 64f).dp)
            .clip(shape)
            .background(
                when {
                    showFocused && selected -> v6.selectedFocusFill
                    showFocused -> v6.categoryFocus
                    selected -> v6.tint
                    else -> Color.Transparent
                },
            )
            .v6FocusEdge(shape, showFocused, v6Metrics.unitDp, adaptiveUi.isTelevision)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = (v6Metrics.unitDp * 0.72f).dp, vertical = (v6Metrics.unitDp * 0.42f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((v6Metrics.unitDp * 0.65f).dp),
    ) {
        when {
            painterRes != null -> Icon(
                painter = painterResource(painterRes),
                contentDescription = null,
                tint = if (selected) v6.action else v6.secondary,
                modifier = Modifier.size((v6Metrics.unitDp * 1.4f).coerceIn(18f, 28f).dp),
            )
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) v6.action else v6.secondary,
                modifier = Modifier.size((v6Metrics.unitDp * 1.4f).coerceIn(18f, 28f).dp),
            )
        }
        Text(
            text = v6BidiIsolate(label),
            color = if (selected) v6.action else v6.text,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.weight(1f),
        )
        if (unreadCount > 0) {
            V6UnreadBadge(
                unreadCount = unreadCount,
                maxContainerDp = (v6Metrics.unitDp * 3.45f).coerceIn(48f, 64f),
                surroundingColor = v6.sheet,
            )
        }
        Icon(
            painter = painterResource(R.drawable.v6_ic_left),
            contentDescription = null,
            tint = v6.hint,
            modifier = Modifier.size((v6Metrics.unitDp * 1.0f).coerceIn(14f, 22f).dp),
        )
    }
}

private val V6_TAB_NATURAL_WIDTH_CACHE = java.util.concurrent.ConcurrentHashMap<String, Float>()

@Composable
internal fun HorizonV6ShellHeader(
    selected: MainDestination,
    downloadsEnabled: Boolean,
    unreadNotificationCount: Int,
    onSelect: (MainDestination) -> Unit,
    onSwitchProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onRefresh: () -> Unit,
    destinationFocusRequesters: Map<MainDestination, FocusRequester>,
    onHeaderFocused: () -> Unit,
    notificationBellModifier: Modifier = Modifier,
    onManageHomeSections: (() -> Unit)? = null,
    homeManageSectionsRequester: FocusRequester? = null,
    downFocusRequester: FocusRequester? = null,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val family = astraFamily(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, adaptiveUi.isTelevision, v6Metrics.hasFeatureData,
    )
    val spec = astraHeaderSpec(
        v6Metrics.usableWidthDp, v6Metrics.usableHeightDp, adaptiveUi.isTelevision, v6Metrics.hasFeatureData,
    )
    val unit = v6Metrics.unitDp
    val markSize = (spec.markSizeU * unit).dp
    val tvSafe = if (adaptiveUi.isTelevision) {
        tvPageSafeInsets(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    } else null
    val safeHorizontal = tvSafe?.horizontalDp ?: maxOf(v6Metrics.insets.leftDp, v6Metrics.insets.rightDp)
    val horizontalPadding = astraAppliedInset(spec.horizontalPaddingU * unit, safeHorizontal).dp
    val verticalDesign = ((spec.heightU - spec.markSizeU).coerceAtLeast(0.4f) * 0.5f * unit)
    // Astra reference header height is exactly heightU * U (6.6 rem = 72.6dp at 960x540); the prior
    // synthetic compact-safe vertical clamp inflated the header to 86dp and shifted every screen
    // below it. Keep horizontal safe clearance while preserving the measured header height.
    val verticalPadding = verticalDesign.dp
    // Restored pre-V6 navigation typography roles: TV/expanded rail label size, otherwise the
    // original touch bottom-navigation 8sp label size.
    val tabFontSp = if (adaptiveUi.navigationType == HulkNavigationType.RAIL) {
        adaptiveUi.tvPremiumPolicy.railLabelSizeSp
    } else {
        8f
    }
    val primary = listOf(
        MainDestination.HOME to "الرئيسية",
        MainDestination.LIVE to "البث المباشر",
        MainDestination.MOVIES to "الافلام",
        MainDestination.SERIES to "المسلسلات",
    )
    val allUtilities = v6ShellUtilityOrder(
        downloadsEnabled = downloadsEnabled,
        isHome = selected == MainDestination.HOME,
        hasCustomizeAction = onManageHomeSections != null,
    ).map { kind ->
        when (kind) {
            V6ShellUtilityKind.SEARCH ->
                V6ShellUtility(MainDestination.SEARCH, R.drawable.v6_header_ic_search, "بحث")
            V6ShellUtilityKind.FAVORITES ->
                V6ShellUtility(MainDestination.FAVORITES, R.drawable.v6_header_ic_favorites, "المفضلة")
            V6ShellUtilityKind.DOWNLOADS ->
                V6ShellUtility(MainDestination.DOWNLOADS, R.drawable.v6_header_ic_downloads, "التنزيلات")
            V6ShellUtilityKind.NOTIFICATIONS ->
                V6ShellUtility(null, R.drawable.v6_header_ic_notes, "تنبيهات", unread = true)
            V6ShellUtilityKind.REFRESH ->
                V6ShellUtility(
                    destination = null,
                    painterRes = R.drawable.v6_header_ic_repeat,
                    label = "تحديث المحتويات",
                    action = onRefresh,
                )
            V6ShellUtilityKind.CUSTOMIZE_HOME ->
                V6ShellUtility(
                    destination = null,
                    painterRes = R.drawable.v6_header_ic_arrange,
                    label = "تخصيص الرئيسية",
                    action = onManageHomeSections,
                    requester = homeManageSectionsRequester,
                )
            V6ShellUtilityKind.SETTINGS ->
                V6ShellUtility(MainDestination.SETTINGS, R.drawable.v6_header_ic_settings, "الاعدادات")
            V6ShellUtilityKind.ACCOUNT ->
                V6ShellUtility(null, R.drawable.v6_header_ic_profiles, "حساب", account = true)
        }
    }
    fun utilityClick(utility: V6ShellUtility): () -> Unit = {
        when {
            utility.action != null -> utility.action.invoke()
            utility.destination != null -> onSelect(utility.destination)
            utility.unread -> onOpenNotifications()
            utility.account -> onSwitchProfile()
        }
    }
    val menuTriggerRequester = remember { FocusRequester() }
    val firstMenuRequester = remember { FocusRequester() }
    var focusedTab by remember { mutableStateOf<MainDestination?>(null) }
    val actualTabWidthsPx = remember { mutableStateMapOf<MainDestination, Int>() }
    val tabScrollState = rememberScrollState()
    var tabsViewportWidthPx by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var menuWasOpen by remember { mutableStateOf(false) }
    var restoreTriggerOnMenuClose by remember { mutableStateOf(false) }
    val visualCircleDp = (spec.utilityCircleU * unit).dp
    val glyphGap = (spec.utilityGapU * unit).dp
    val compactFlatHeader = family == AstraDeviceFamily.PHONE_FLAT
    // Compact landscape header tabs follow the accepted Astra zero-padding button geometry
    // (the underline spans the label) and the lite 1 U tab gap so all four destinations remain
    // visible at 100% and 150%; other families keep their accepted tab metrics.
    val tabGap = if (compactFlatHeader) {
        unit.dp
    } else {
        (spec.tabGapU * unit - 24f).coerceAtLeast(4f).dp
    }
    val tabHorizontalPaddingDp = if (compactFlatHeader) 0.dp else null
    val tabExtraWidthDp = if (compactFlatHeader) 0f else 24f
    val brandGap = (spec.brandGapU * unit).dp
    val isPhonePortrait = family == AstraDeviceFamily.PHONE

    fun naturalTabWidth(label: String): Float {
        // Measure the exact rendered label style (including the integer-sp size used by
        // FocusButton and the bidi-isolated display string) so header fit uses actual widths.
        // The four primary labels and style inputs are stable; cache the deterministic width
        // across compositions/mounts to avoid reshaping the same Arabic labels repeatedly.
        val cacheKey = "$label|$tabFontSp|$tabExtraWidthDp|${density.density}|${density.fontScale}"
        return V6_TAB_NATURAL_WIDTH_CACHE.getOrPut(cacheKey) {
            val textPx = textMeasurer.measure(
                text = AnnotatedString(v6BidiIsolate(label)),
                style = TextStyle(
                    fontSize = tabFontSp.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            ).size.width
            with(density) { textPx.toDp().value } + tabExtraWidthDp
        }
    }

    var headerRegionFocused by remember { mutableStateOf(false) }
    val headerAvailableWidthDp = (v6Metrics.widthDp - horizontalPadding.value * 2f).coerceAtLeast(1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(v6.underlay)
            .onFocusChanged { focusState ->
                if (focusState.hasFocus) {
                    if (!headerRegionFocused) {
                        headerRegionFocused = true
                        onHeaderFocused()
                    }
                } else {
                    headerRegionFocused = false
                }
            },
    ) {
        val primaryWidths = if (spec.showTabs) {
            primary.map { (destination, label) ->
                val measuredPx = actualTabWidthsPx[destination]
                if (measuredPx != null) {
                    with(density) { measuredPx.toDp().value }
                } else {
                    naturalTabWidth(label)
                }
            }
        } else emptyList()
        val utilityTouchMinDp = if (spec.touchMinimumPx) 48f else 40f
        val utilityButtonWidthDp = maxOf(visualCircleDp.value, utilityTouchMinDp)
        val inlineUtilityWidths = if (isPhonePortrait) {
            emptyList()
        } else {
            List(allUtilities.size) { utilityButtonWidthDp }
        }
        // Collapsed headers keep Search + the overflow menu trigger inline.
        val overflowUtilityWidths = if (isPhonePortrait) {
            emptyList()
        } else {
            List(2) { utilityButtonWidthDp }
        }
        val lite = astraHeaderLite(
            usableWidthDp = v6Metrics.usableWidthDp,
            unitDp = unit,
            fontScale = v6Metrics.fontScale,
        )
        val slimRow = astraHeaderSlimRow(
            family = family,
            usableWidthDp = v6Metrics.usableWidthDp,
            lite = lite,
        )
        val showTabs = spec.showTabs
        val fit = v6HeaderUtilityPolicy(
            availableWidthDp = headerAvailableWidthDp,
            markWidthDp = markSize.value,
            brandGapDp = brandGap.value,
            tabWidthsDp = primaryWidths,
            tabGapDp = tabGap.value,
            inlineUtilityWidthsDp = inlineUtilityWidths,
            overflowUtilityWidthsDp = overflowUtilityWidths,
            utilityGapDp = glyphGap.value,
        )
        val flexibleTabs = astraHeaderFlexibleTabs(family = family, lite = lite) ||
            (showTabs && !fit.tabsFitComplete)
        // Measured fit keeps all utilities + profile inline only while every complete tab fits;
        // otherwise secondary utilities collapse into the existing overflow menu, and narrow/lite
        // windows keep their accepted Search + menu presentation.
        val overflow = !isPhonePortrait &&
            (slimRow || fit.policy == V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW)
        val focusedOrSelectedTab = focusedTab ?: selected
        val tabWidthsPx = if (showTabs) {
            primary.mapIndexed { index, (destination, _) ->
                actualTabWidthsPx[destination]?.toFloat()
                    ?: with(density) { primaryWidths[index].dp.toPx() }
            }
        } else {
            emptyList()
        }
        val tabGapPx = with(density) { tabGap.toPx() }
        // When genuine horizontal scrolling is unavoidable, keep the selected or focused tab
        // completely inside the measured tab viewport using the actual label widths.
        LaunchedEffect(
            showTabs,
            flexibleTabs,
            focusedOrSelectedTab,
            primaryWidths,
            tabGapPx,
            tabsViewportWidthPx,
            tabScrollState.maxValue,
        ) {
            if (!showTabs || !flexibleTabs) return@LaunchedEffect
            val targetIndex = primary.indexOfFirst { it.first == focusedOrSelectedTab }
            if (targetIndex < 0 || tabsViewportWidthPx <= 0 || tabScrollState.maxValue <= 0) {
                return@LaunchedEffect
            }
            val desiredInt = v6TabRevealScrollTargetPx(
                tabWidthsPx = tabWidthsPx,
                tabGapPx = tabGapPx,
                viewportPx = tabsViewportWidthPx.toFloat(),
                currentScrollPx = tabScrollState.value.toFloat(),
                maxScrollPx = tabScrollState.maxValue,
                targetIndex = targetIndex,
            )
            if (desiredInt != tabScrollState.value) {
                tabScrollState.scrollTo(desiredInt)
            }
        }
        val inlineUtilities: List<V6ShellUtility> = when {
            isPhonePortrait -> listOf(
                allUtilities.first { it.destination == MainDestination.SEARCH },
                allUtilities.first { it.unread },
            )
            overflow -> listOf(allUtilities.first { it.destination == MainDestination.SEARCH })
            else -> allUtilities
        }
        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("v6-shell-header")
                    .heightIn(min = (spec.heightU * unit).dp)
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvFittedBrandMark(Modifier.size(markSize))
                if (showTabs) {
                    Spacer(Modifier.width(brandGap))
                    Row(
                        modifier = if (flexibleTabs) {
                            Modifier.weight(1f)
                                .onSizeChanged { tabsViewportWidthPx = it.width }
                                .horizontalScroll(tabScrollState)
                                .testTag("v6-shell-header-tabs")
                        } else {
                            Modifier.testTag("v6-shell-header-tabs")
                        },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tabGap),
                    ) {
                        primary.forEach { (destination, label) ->
                            val requester = destinationFocusRequesters[destination]
                            var tabModifier = if (requester != null) {
                                Modifier.focusRequester(requester)
                            } else Modifier
                            if (flexibleTabs) {
                                tabModifier = tabModifier.onSizeChanged { size ->
                                    if (actualTabWidthsPx[destination] != size.width) {
                                        actualTabWidthsPx[destination] = size.width
                                    }
                                }
                            }
                            tabModifier = tabModifier
                                .then(
                                    if (downFocusRequester != null) {
                                        Modifier.focusProperties { down = downFocusRequester }
                                    } else Modifier,
                                )
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        focusedTab = destination
                                    } else if (focusedTab == destination) {
                                        focusedTab = null
                                    }
                                }
                            V6HeaderTab(
                                label = label,
                                selected = selected == destination,
                                onClick = { onSelect(destination) },
                                modifier = tabModifier,
                                textSizeSp = tabFontSp.sp,
                                horizontalPaddingDp = tabHorizontalPaddingDp,
                            )
                        }
                    }
                }
                if (!flexibleTabs) {
                    Spacer(Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.testTag("v6-shell-header-utilities"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(glyphGap),
                ) {
                    inlineUtilities.forEach { utility ->
                        val requester = utility.requester
                            ?: utility.destination?.let { destinationFocusRequesters[it] }
                        var modifier: Modifier = Modifier
                        if (requester != null) modifier = modifier.focusRequester(requester)
                        if (downFocusRequester != null) {
                            modifier = modifier.focusProperties { down = downFocusRequester }
                        }
                        if (utility.unread) modifier = modifier.then(notificationBellModifier)
                        V6ShellGlyphButton(
                            painterRes = utility.painterRes,
                            label = utility.label,
                            selected = utility.destination != null && selected == utility.destination,
                            onClick = utilityClick(utility),
                            modifier = modifier,
                            visualSizeDp = visualCircleDp,
                            touchMinimum = spec.touchMinimumPx,
                            isTelevision = adaptiveUi.isTelevision,
                            unreadCount = if (utility.unread) unreadNotificationCount else 0,
                            headerUtility = true,
                        )
                    }
                    if (isPhonePortrait || overflow) {
                        val homeManageInline = inlineUtilities.any { it.label == "تخصيص الرئيسية" }
                        var menuTriggerModifier = Modifier.focusRequester(menuTriggerRequester)
                        // When Home customization lives in the overflow sheet, the persistent
                        // More trigger is its header focus-return fallback after the dialog closes.
                        if (!homeManageInline && homeManageSectionsRequester != null) {
                            menuTriggerModifier = menuTriggerModifier
                                .focusRequester(homeManageSectionsRequester)
                        }
                        V6ShellGlyphButton(
                            painterRes = R.drawable.v6_ic_menu,
                            label = "المزيد",
                            selected = false,
                            onClick = {
                                restoreTriggerOnMenuClose = false
                                menuOpen = true
                            },
                            modifier = menuTriggerModifier,
                            visualSizeDp = visualCircleDp,
                            touchMinimum = spec.touchMinimumPx,
                            isTelevision = adaptiveUi.isTelevision,
                            headerUtility = true,
                        )
                    }
                }
            }
            if (compactFlatHeader && selected == MainDestination.HOME) {
                // Guaranteed clearance below the active-tab underline so a settled Home scroll can
                // never place a row heading (for example «متابعة المشاهدة») against the underline.
                Spacer(Modifier.height((unit * 0.42f).coerceIn(5f, 9f).dp))
            }
        }
        if (menuOpen) {
            Dialog(
                onDismissRequest = {
                    restoreTriggerOnMenuClose = true
                    menuOpen = false
                },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentAlignment = AbsoluteAlignment.CenterRight,
                ) {
                    val sheetShape = RoundedCornerShape((unit * 1.85f).coerceIn(18f, 30f).dp)
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = (unit * 27f).coerceIn(300f, 440f).dp)
                            .fillMaxWidth(0.94f)
                            .clip(sheetShape)
                            .background(v6.sheet)
                            .border(1.dp, v6.rule, sheetShape)
                            .padding(horizontal = (unit * 0.9f).dp, vertical = (unit * 0.8f).dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "المزيد",
                                color = v6.label,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.weight(1f))
                            FocusButton(
                                text = "اغلاق",
                                onClick = {
                                    restoreTriggerOnMenuClose = true
                                    menuOpen = false
                                },
                                compact = true,
                                scaleOnFocus = false,
                                v6Style = true,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .testTag("v6-shell-overflow-menu"),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            data class OverflowHeaderItem(
                                val label: String,
                                val selected: Boolean,
                                val painterRes: Int?,
                                val icon: ImageVector?,
                                val unreadCount: Int,
                                val action: () -> Unit,
                            )
                            val overflowItems = buildList {
                                if (!showTabs) {
                                    primary.forEach { (destination, label) ->
                                        val destinationIcon = when (destination) {
                                            MainDestination.HOME -> R.drawable.v6_ic_home
                                            MainDestination.LIVE -> R.drawable.v6_ic_live
                                            MainDestination.MOVIES -> R.drawable.v6_ic_movies
                                            MainDestination.SERIES -> R.drawable.v6_ic_series
                                            else -> null
                                        }
                                        add(
                                            OverflowHeaderItem(
                                                label = label,
                                                selected = selected == destination,
                                                painterRes = destinationIcon,
                                                icon = null,
                                                unreadCount = 0,
                                                action = { onSelect(destination) },
                                            ),
                                        )
                                    }
                                }
                                allUtilities.forEach { utility ->
                                    if (overflow || isPhonePortrait) {
                                        add(
                                            OverflowHeaderItem(
                                                label = utility.label,
                                                selected = utility.destination != null &&
                                                    selected == utility.destination,
                                                painterRes = utility.painterRes,
                                                icon = null,
                                                unreadCount = if (utility.unread) unreadNotificationCount else 0,
                                                action = utilityClick(utility),
                                            ),
                                        )
                                    }
                                }
                            }
                            overflowItems.forEachIndexed { index, item ->
                                V6HeaderMenuRow(
                                    label = item.label,
                                    selected = item.selected,
                                    painterRes = item.painterRes,
                                    icon = item.icon,
                                    unreadCount = item.unreadCount,
                                    onClick = {
                                        restoreTriggerOnMenuClose = false
                                        menuOpen = false
                                        item.action()
                                    },
                                    modifier = if (index == 0) {
                                        Modifier.focusRequester(firstMenuRequester)
                                    } else Modifier,
                                )
                            }
                        }
                    }
                }
            }
        }
        LaunchedEffect(menuOpen) {
            if (menuOpen) {
                menuWasOpen = true
                withFrameNanos { }
                if (menuOpen) runCatching { firstMenuRequester.requestFocus() }
            } else if (menuWasOpen) {
                menuWasOpen = false
                if (restoreTriggerOnMenuClose) {
                    restoreTriggerOnMenuClose = false
                    withFrameNanos { }
                    runCatching { menuTriggerRequester.requestFocus() }
                }
            }
        }
    }
}
