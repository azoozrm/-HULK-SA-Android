package sa.hulksa.player.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sa.hulksa.player.data.HomeHeroMetadataStore
import sa.hulksa.player.data.SeriesCardMetadataStore
import sa.hulksa.player.hulkPerfLog
import sa.hulksa.player.model.ContentDetails
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.Episode
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.model.OfflineDownload
import sa.hulksa.player.model.OfflineStatus
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.components.BrandBadge
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.CompactPosterCard
import sa.hulksa.player.ui.components.ErrorNotice
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.components.movieRecentElapsedText
import sa.hulksa.player.ui.components.movieRecentTotalText
import sa.hulksa.player.ui.components.OrderedNumberWordInline
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.components.MoviesCatalogBoxedCard
import sa.hulksa.player.ui.components.SeriesCatalogBoxedCard
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6SurfaceColors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6DisplayTitle
import java.util.Locale
import kotlin.math.roundToInt

private const val DETAILS_TV_POLISH_FOCUS_DELAY_MS = 110L

private data class DetailsTvPolishMetrics(
    val horizontalPaddingDp: Int,
    val heroHeightDp: Int,
    val posterWidthDp: Int,
    val titleSizeSp: Int,
    val safeHeaderDp: Int,
    val relatedWidthDp: Int,
    val episodeColumns: Int,
)

private data class DetailsTvMovieTechnical(
    val quality: String? = null,
    val durationMs: Long? = null,
)

private data class DetailsTvLazyFocusRequest(
    val sourceItemKey: String,
    val targetItemKey: String,
    val targetRequester: FocusRequester,
    val token: Int = 0,
)

/**
 * One Series season/row focus handoff in the polished TV route. The target is identified by its
 * page slot and structural row offset, and its absolute page index is resolved from the current
 * layout when the handoff executes, so an error notice insertion/removal or a removed row can never
 * focus the wrong item. The token ties the request to the direction/selection generation that
 * created it; a newer command invalidates it before it can focus.
 */
private data class DetailsTvSeasonFocusRequest(
    val targetSeasonIndex: Int?,
    val targetItemKey: String,
    val targetSlot: SeriesLazyTargetSlot,
    val targetRowIndex: Int,
    val targetRequester: FocusRequester,
    val token: Int,
)

private fun detailsTvPolishMetrics(widthDp: Int, heightDp: Int): DetailsTvPolishMetrics {
    val width = widthDp.coerceAtLeast(1)
    val height = heightDp.coerceAtLeast(1)
    return DetailsTvPolishMetrics(
        horizontalPaddingDp = (width / 34f).roundToInt().coerceIn(24, 46),
        heroHeightDp = (height * .64f).roundToInt().coerceIn(390, 570),
        posterWidthDp = (width * .16f).roundToInt().coerceIn(150, 210),
        titleSizeSp = when {
            width >= 1500 -> 40
            width >= 1100 -> 36
            else -> 31
        },
        safeHeaderDp = (height * .115f).roundToInt().coerceIn(70, 92),
        relatedWidthDp = (width * .14f).roundToInt().coerceIn(126, 168),
        episodeColumns = when {
            width >= 1600 -> 5
            width >= 1120 -> 4
            else -> 3
        },
    )
}

@Composable
fun MovieDetailsProPolishedScreen(
    item: ContentItem,
    details: ContentDetails?,
    isLoading: Boolean,
    errorMessage: String?,
    isTv: Boolean,
    isFavorite: Boolean,
    download: OfflineDownload?,
    historyEntry: HistoryEntry?,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    if (!isTv) {
        MovieDetailsProScreen(
            item = item,
            details = details,
            isLoading = isLoading,
            errorMessage = errorMessage,
            isTv = false,
            isFavorite = isFavorite,
            download = download,
            historyEntry = historyEntry,
            relatedItems = relatedItems,
            isRelatedFavorite = isRelatedFavorite,
            onBack = onBack,
            onPlay = onPlay,
            onDownload = onDownload,
            onCancelDownload = onCancelDownload,
            onToggleFavorite = onToggleFavorite,
            onToggleRelatedFavorite = onToggleRelatedFavorite,
            onOpenRelated = onOpenRelated,
            onRetryDetails = onRetryDetails,
        )
        return
    }

    MovieDetailsProTvPolished(
        item = item,
        details = details,
        isLoading = isLoading,
        errorMessage = errorMessage,
        isFavorite = isFavorite,
        download = download,
        historyEntry = historyEntry,
        relatedItems = relatedItems,
        isRelatedFavorite = isRelatedFavorite,
        onBack = onBack,
        onPlay = onPlay,
        onDownload = onDownload,
        onCancelDownload = onCancelDownload,
        onToggleFavorite = onToggleFavorite,
        onToggleRelatedFavorite = onToggleRelatedFavorite,
        onOpenRelated = onOpenRelated,
        onRetryDetails = onRetryDetails,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieDetailsProTvPolished(
    item: ContentItem,
    details: ContentDetails?,
    isLoading: Boolean,
    errorMessage: String?,
    isFavorite: Boolean,
    download: OfflineDownload?,
    historyEntry: HistoryEntry?,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val adaptive = LocalAdaptiveUi.current
    val context = LocalContext.current
    val movieMetadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val movieMetadataOwner = movieMetadataStore.currentOwner()
    val metrics = detailsTvPolishMetrics(adaptive.screenWidthDp, adaptive.screenHeightDp)
    val backdrop = details?.backdropUrl ?: item.backdropUrl ?: item.posterUrl
    val technical = remember(item.id, movieMetadataOwner) {
        val cached = movieMetadataStore.cached(movieMetadataOwner, ContentType.MOVIE, item.id)
        DetailsTvMovieTechnical(cached.quality, cached.durationMs)
    }
    val progress = movieResumeProgress(
        positionMs = historyEntry?.positionMs ?: 0L,
        durationMs = historyEntry?.durationMs ?: 0L,
    )
    val movieHeroHeightDp = movieCompactHeroHeightDp(adaptive.screenHeightDp)
    val detailsErrorRetryRequester = remember(item.id) { FocusRequester() }
    var detailsErrorRetryFocused by remember(item.id) { mutableStateOf(false) }
    val detailsNetworkUsable by rememberUsableNetworkState()
    val detailsOffline = errorMessage != null && !detailsNetworkUsable
    val detailsErrorCopy = moviesDetailsErrorCopy(
        offline = detailsOffline,
        serverMessage = errorMessage,
    )
    val playRequester = remember(item.id) { FocusRequester() }
    var watchActionPlaced by remember(item.id) { mutableStateOf(false) }
    var initialFocusPending by remember(item.id) { mutableStateOf(true) }
    LaunchedEffect(item.id) {
        hulkPerfLog { "detailsScreen type=MOVIE id=${item.id} composed" }
    }
    val favoriteRequester = remember(item.id) { FocusRequester() }
    val downloadRequester = remember(item.id) { FocusRequester() }
    val backRequester = remember(item.id) { FocusRequester() }
    val relatedKeys = relatedItems.map { "${it.type}:${it.id}" }
    val relatedRequesters = remember(relatedKeys) { List(relatedItems.size) { FocusRequester() } }
    val tabRequesters = remember(item.id) { MovieDetailsTab.entries.associateWith { FocusRequester() } }
    var selectedTab by rememberSaveable(item.id) { mutableStateOf(MovieDetailsTab.STORY) }
    var heroReturnRequester by remember(item.id) { mutableStateOf(playRequester) }
    val pageListState = rememberLazyListState()
    val pageScrollScope = rememberCoroutineScope()
    var pageScrollJob by remember(item.id) { mutableStateOf<Job?>(null) }
    var tabRevealTarget by remember(item.id) { mutableStateOf<MovieDetailsTab?>(null) }
    var tabRevealRequestId by remember(item.id) { mutableIntStateOf(0) }
    val selectTab: (MovieDetailsTab) -> Unit = { tab ->
        initialFocusPending = false
        selectedTab = tab
        if (tab == MovieDetailsTab.INFORMATION || tab == MovieDetailsTab.RELATED) {
            tabRevealTarget = tab
            tabRevealRequestId += 1
        }
    }
    // One parent reveal owner: after an explicit selection has been laid out, scroll the parent
    // page so the tab row and the complete selected section are visible when they fit. Obsolete
    // rapid selections cancel the previous animation; metadata refresh never re-triggers it.
    LaunchedEffect(tabRevealRequestId) {
        val target = tabRevealTarget ?: return@LaunchedEffect
        if (target != selectedTab) return@LaunchedEffect
        withFrameNanos { }
        val layout = pageListState.layoutInfo
        val sectionKey = movieDetailsSectionItemKey(target, tvPolished = true)
        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
        if (
            movieDetailsSectionNeedsReveal(
                sectionPresent = section != null,
                sectionTop = section?.offset ?: 0,
                sectionBottom = section?.let { it.offset + it.size } ?: 0,
                viewportStart = layout.viewportStartOffset,
                viewportEnd = layout.viewportEndOffset,
            )
        ) {
            // One cancellable scroll owner for both the selection reveal and the read scroll, so
            // a manual D-pad step always takes precedence over an in-flight reveal animation.
            pageScrollJob?.cancel()
            pageScrollJob = pageScrollScope.launch {
                pageListState.animateScrollToItem(
                    movieDetailsTabsItemIndex(hasError = errorMessage != null),
                )
            }
        }
    }
    LaunchedEffect(errorMessage) {
        if (errorMessage == null && detailsErrorRetryFocused) {
            // Notice removal while its Retry is focused restores the selected tab.
            withFrameNanos { }
            runCatching { tabRequesters.getValue(selectedTab).requestFocus() }
        }
    }
    // Usable D-pad reading path for overflowing Story/Information panels: the selected tab keeps
    // focus and steps the parent page, so long content stays reachable without field-by-field
    // focus stops or a second vertical scroller. Related keeps its existing card route.
    val handleSelectedTabScrollKey: (KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            val layout = pageListState.layoutInfo
            val viewportHeight = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val step = (viewportHeight * 3 / 4).coerceAtLeast(1)
            when (event.key) {
                Key.DirectionDown -> {
                    if (selectedTab == MovieDetailsTab.RELATED) {
                        false
                    } else {
                        val sectionKey = movieDetailsSectionItemKey(selectedTab, tvPolished = true)
                        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
                        if (
                            movieDetailsPanelNeedsMoreScroll(
                                sectionPresent = section != null,
                                sectionBottom = section?.let { it.offset + it.size } ?: 0,
                                viewportEnd = layout.viewportEndOffset,
                            )
                        ) {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                pageListState.scrollBy(step.toFloat())
                            }
                            true
                        } else {
                            false
                        }
                    }
                }
                Key.DirectionUp -> {
                    if (
                        errorMessage == null &&
                        movieDetailsTabUpHandsOffToWatchAction(selectedTab)
                    ) {
                        // One reveal/focus transition: the two informational tabs hand the first
                        // UP to the primary watch action. The existing parent scroll owner reveals
                        // the hero item first, obsolete reveal work is cancelled and focus is
                        // requested only once the watch target is laid out.
                        pageScrollJob?.cancel()
                        pageScrollJob = pageScrollScope.launch {
                            if (pageListState.layoutInfo.visibleItemsInfo.none { it.index == 0 }) {
                                pageListState.scrollToItem(0)
                                snapshotFlow {
                                    pageListState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
                                }.first { it }
                                withFrameNanos { }
                            }
                            runCatching { playRequester.requestFocus() }
                        }
                        true
                    } else {
                        val atPageTop = pageListState.firstVisibleItemIndex == 0 &&
                            pageListState.firstVisibleItemScrollOffset == 0
                        if (atPageTop) {
                            false
                        } else {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                pageListState.scrollBy(-step.toFloat())
                            }
                            true
                        }
                    }
                }
                else -> false
            }
        }
    }

    var showDownloadPanel by remember(item.id) { mutableStateOf(false) }
    var restoreDownloadFocus by remember(item.id) { mutableStateOf(false) }
    val closeDownloadPanel: () -> Unit = {
        showDownloadPanel = false
        restoreDownloadFocus = true
    }
    // Stale panel content (job removed or completed) dismisses without leaving an orphan window.
    LaunchedEffect(download?.downloadId, download?.status, item.id) {
        if (showDownloadPanel && (download == null || download.status == OfflineStatus.COMPLETED)) {
            showDownloadPanel = false
            restoreDownloadFocus = true
        }
    }
    // Panel dismissal/actions return focus to the same permanent download control; if the control
    // became disabled (completed), fall back to the adjacent favorite action instead of losing it.
    LaunchedEffect(showDownloadPanel) {
        if (!showDownloadPanel && restoreDownloadFocus) {
            withFrameNanos { }
            val restored = runCatching { downloadRequester.requestFocus() }.getOrDefault(false)
            if (!restored) {
                runCatching { favoriteRequester.requestFocus() }
            }
            restoreDownloadFocus = false
        }
    }

    LaunchedEffect(initialFocusPending, watchActionPlaced, item.id, errorMessage) {
        val action = detailsInitialFocusAction(
            isSeries = false,
            targetEpisodePresent = false,
            playActionAttached = watchActionPlaced,
            currentEpisodePresent = true,
            initialFocusPending = initialFocusPending,
            errorPresent = errorMessage != null,
        )
        if (action != DetailsInitialFocusAction.REQUEST_PLAY) {
            // A blocking error owns the screen. Once the owner moves to its Retry/other action,
            // a later error clear must not re-grant the primary action over that deliberate focus.
            if (errorMessage != null) initialFocusPending = false
            return@LaunchedEffect
        }
        withFrameNanos { }
        if (!initialFocusPending) return@LaunchedEffect
        val granted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
        var finalGranted = granted
        if (!granted) {
            withFrameNanos { }
            if (initialFocusPending) {
                finalGranted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
            }
        }
        hulkPerfLog { "detailsInitialFocus type=MOVIE id=${item.id} granted=$finalGranted" }
        initialFocusPending = false
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        // Approved V6 detail landscape: artwork retains the physical LEFT 54% pane under a
        // matte fade; the reading, action and tab column occupies the physical RIGHT 49% pane.
        Box(
            Modifier
                .align(AbsoluteAlignment.CenterLeft)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_ARTWORK_FRACTION)
                .background(LocalHulkV6Colors.current.underlay),
        ) {
            if (!backdrop.isNullOrBlank()) {
                AsyncImage(
                    model = backdrop,
                    contentDescription = v6DisplayTitle(item.name),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                BrandLogo(
                    Modifier
                        .align(Alignment.Center)
                        .size(190.dp)
                        .graphicsLayer { alpha = .20f },
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Transparent,
                                colors.background.copy(alpha = .55f),
                                colors.background,
                            ),
                        ),
                    ),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = .28f),
                                Color.Transparent,
                                colors.background.copy(alpha = .82f),
                            ),
                        ),
                    ),
            )
        }
        LazyColumn(
            state = pageListState,
            modifier = Modifier
                .align(AbsoluteAlignment.CenterRight)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_READING_FRACTION)
                .background(colors.background),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
        item(key = "movie_tv_polished_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FocusButton(
                        text = "رجوع",
                        onClick = onBack,
                        primary = false,
                        outlined = true,
                        compact = true,
                        v6Style = true,
                        onFocused = { initialFocusPending = false },
                        modifier = Modifier
                            .focusRequester(backRequester)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = playRequester
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            },
                    )
                    Spacer(Modifier.weight(1f))
                    BrandBadge(Modifier.size(42.dp), light = true)
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .width(26.dp)
                            .height(2.dp)
                            .background(colors.gold),
                    )
                    Text(
                        text = "فيلم",
                        color = colors.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    (details?.genre ?: item.genre)?.trim()?.takeIf(String::isNotBlank)?.let { genre ->
                        Text(
                            text = "/",
                            color = colors.gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = v6BidiIsolate(genre),
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = v6BidiIsolate(v6DisplayTitle(item.name)),
                    color = colors.text,
                    fontSize = metrics.titleSizeSp.sp,
                    lineHeight = (metrics.titleSizeSp + 5).sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Right,
                    softWrap = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
                MovieDetailsHeroMetadataRow(
                    item = item,
                    genre = details?.genre ?: item.genre,
                    durationLabel = detailsTvDuration(
                        technical.durationMs ?: detailsTvParseDurationMs(details?.duration),
                    ),
                    qualityLabel = technical.quality,
                    ratingLabel = detailsTvRating(item.rating),
                    isTv = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                if (progress != null && historyEntry != null) {
                    Spacer(Modifier.height(10.dp))
                    MovieInlineResumeStrip(
                        positionMs = historyEntry.positionMs,
                        durationMs = historyEntry.durationMs,
                        progress = progress,
                        isTv = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                MovieDetailsActionsBar(
                    isTv = true,
                    rowFraction = 1f,
                    minimumActionHeightDp = movieActionHeightDp(isTv = true, compactHeight = false),
                    resumePositionMs = if (progress != null && historyEntry != null) {
                        historyEntry.positionMs
                    } else {
                        null
                    },
                    isFavorite = isFavorite,
                    download = download,
                    playRequester = playRequester,
                    favoriteRequester = favoriteRequester,
                    downloadRequester = downloadRequester,
                    upRequester = backRequester,
                    tabsDownRequester = if (errorMessage != null) {
                        detailsErrorRetryRequester
                    } else {
                        tabRequesters.getValue(MovieDetailsTab.STORY)
                    },
                    onActionFocused = {
                        heroReturnRequester = it
                        if (initialFocusPending && it != playRequester) {
                            initialFocusPending = false
                        }
                    },
                    onWatchActionPlaced = {
                        watchActionPlaced = true
                        hulkPerfLog { "detailsWatchPlaced type=MOVIE id=${item.id}" }
                    },
                    onPlay = onPlay,
                    onToggleFavorite = onToggleFavorite,
                    onDownload = onDownload,
                    onOpenDownloadPanel = { showDownloadPanel = true },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                if (isLoading) {
                    LoadingRing(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        label = "جاري تجهيز التفاصيل…",
                    )
                }
            }
        }

        if (errorMessage != null) {
            item(key = "movie_tv_polished_error") {
                MoviesErrorNotice(
                    title = detailsErrorCopy.title,
                    body = detailsErrorCopy.body,
                    onRetry = onRetryDetails,
                    isTv = true,
                    networkFailure = detailsOffline,
                    retryRequester = detailsErrorRetryRequester,
                    onRetryFocusChanged = { detailsErrorRetryFocused = it },
                    onRetryUp = {
                        runCatching { heroReturnRequester.requestFocus() }.getOrDefault(false)
                    },
                    onRetryDown = {
                        runCatching { tabRequesters.getValue(selectedTab).requestFocus() }.getOrDefault(false)
                    },
                    modifier = Modifier.padding(
                        horizontal = metrics.horizontalPaddingDp.dp,
                        vertical = 10.dp,
                    ),
                )
            }
        }

        item(key = "movie_tv_polished_tabs") {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = .08f)),
                )
                MovieDetailsTabRow(
                    selected = selectedTab,
                    onSelect = selectTab,
                    requesters = tabRequesters,
                    upTarget = if (errorMessage != null) detailsErrorRetryRequester else heroReturnRequester,
                    downTargets = mapOf(MovieDetailsTab.RELATED to relatedRequesters.firstOrNull()),
                    isTv = true,
                    modifier = Modifier.padding(vertical = 5.dp),
                    onSelectedTabScrollKey = handleSelectedTabScrollKey,
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = .08f)),
                )
            }
        }

        when (selectedTab) {
            MovieDetailsTab.STORY -> item(key = "movie_tv_polished_story") {
                MovieDetailsStoryContent(
                    plot = details?.plot ?: item.plot,
                    isTv = true,
                    horizontalPaddingDp = 8,
                )
            }
            MovieDetailsTab.INFORMATION -> item(key = "movie_tv_polished_information") {
                MovieDetailsInfoGrid(
                    item = item,
                    details = details,
                    durationLabel = detailsTvDuration(
                        technical.durationMs ?: detailsTvParseDurationMs(details?.duration),
                    ),
                    qualityLabel = technical.quality,
                    ratingLabel = detailsTvRating(item.rating),
                    releaseYearLabel = details?.releaseDate,
                    horizontalPaddingDp = 8,
                    isTv = true,
                )
            }
            MovieDetailsTab.RELATED -> item(key = "movie_tv_polished_related_tab") {
                if (relatedItems.isEmpty()) {
                    MovieDetailsEmptyTabMessage("لا توجد افلام مشابهة متاحة", isTv = true)
                } else {
                    DetailsTvRelatedMovies(
                        title = "",
                        showTitle = false,
                        items = relatedItems,
                        widthDp = metrics.relatedWidthDp,
                        horizontalPaddingDp = metrics.horizontalPaddingDp,
                        requesters = relatedRequesters,
                        upRequester = tabRequesters.getValue(MovieDetailsTab.RELATED),
                        isFavorite = isRelatedFavorite,
                        onToggleFavorite = onToggleRelatedFavorite,
                        onOpen = onOpenRelated,
                    )
                }
            }
        }
        }
    }

    if (showDownloadPanel && download != null && download.status != OfflineStatus.COMPLETED) {
        MovieDownloadPanelDialog(
            download = download,
            isTv = true,
            onPauseResumeRetry = {
                onDownload()
                closeDownloadPanel()
            },
            onCancel = {
                onCancelDownload()
                closeDownloadPanel()
            },
            onDismiss = closeDownloadPanel,
        )
    }
}

@Composable
fun SeriesDetailsProPolishedScreen(
    series: ContentItem,
    details: ContentDetails?,
    episodes: List<Episode>,
    isLoading: Boolean,
    detailsFetchInFlight: Boolean,
    errorMessage: String?,
    isTv: Boolean,
    isFavorite: Boolean,
    notificationsEnabled: Boolean,
    notificationToggleAvailable: Boolean,
    targetEpisodeId: Int?,
    targetSeason: Int?,
    targetEpisodeNumber: Int?,
    downloads: List<OfflineDownload>,
    history: List<HistoryEntry>,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onDownload: (Episode) -> Unit,
    onCancelDownload: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    if (!isTv) {
        SeriesDetailsProScreen(
            series = series,
            details = details,
            episodes = episodes,
            isLoading = isLoading,
            errorMessage = errorMessage,
            isTv = false,
            isFavorite = isFavorite,
            notificationsEnabled = notificationsEnabled,
            notificationToggleAvailable = notificationToggleAvailable,
            targetEpisodeId = targetEpisodeId,
            targetSeason = targetSeason,
            targetEpisodeNumber = targetEpisodeNumber,
            downloads = downloads,
            history = history,
            relatedItems = relatedItems,
            isRelatedFavorite = isRelatedFavorite,
            onBack = onBack,
            onPlay = onPlay,
            onDownload = onDownload,
            onCancelDownload = onCancelDownload,
            onToggleFavorite = onToggleFavorite,
            onToggleNotifications = onToggleNotifications,
            onToggleRelatedFavorite = onToggleRelatedFavorite,
            onOpenRelated = onOpenRelated,
            onRetryDetails = onRetryDetails,
        )
        return
    }

    SeriesDetailsProTvPolished(
        series = series,
        details = details,
        episodes = episodes,
        isLoading = isLoading,
        detailsFetchInFlight = detailsFetchInFlight,
        errorMessage = errorMessage,
        isFavorite = isFavorite,
        notificationsEnabled = notificationsEnabled,
        notificationToggleAvailable = notificationToggleAvailable,
        targetEpisodeId = targetEpisodeId,
        targetSeason = targetSeason,
        targetEpisodeNumber = targetEpisodeNumber,
        downloads = downloads,
        history = history,
        relatedItems = relatedItems,
        isRelatedFavorite = isRelatedFavorite,
        onBack = onBack,
        onPlay = onPlay,
        onDownload = onDownload,
        onCancelDownload = onCancelDownload,
        onToggleFavorite = onToggleFavorite,
        onToggleNotifications = onToggleNotifications,
        onToggleRelatedFavorite = onToggleRelatedFavorite,
        onOpenRelated = onOpenRelated,
        onRetryDetails = onRetryDetails,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeriesDetailsProTvPolished(
    series: ContentItem,
    details: ContentDetails?,
    episodes: List<Episode>,
    isLoading: Boolean,
    detailsFetchInFlight: Boolean,
    errorMessage: String?,
    isFavorite: Boolean,
    notificationsEnabled: Boolean,
    notificationToggleAvailable: Boolean,
    targetEpisodeId: Int?,
    targetSeason: Int?,
    targetEpisodeNumber: Int?,
    downloads: List<OfflineDownload>,
    history: List<HistoryEntry>,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onDownload: (Episode) -> Unit,
    onCancelDownload: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val adaptive = LocalAdaptiveUi.current
    val context = LocalContext.current
    val metrics = detailsTvPolishMetrics(adaptive.screenWidthDp, adaptive.screenHeightDp)
    val metadataStore = remember(context) { SeriesCardMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    var technical by remember(series.id, metadataOwner) {
        mutableStateOf(metadataStore.cached(metadataOwner, series.id))
    }
    LaunchedEffect(
        series.id,
        metadataOwner,
        metadataStore,
        detailsFetchInFlight,
        errorMessage,
    ) {
        // Do not race seriesBundle with a second get_series_info request. The immediate shell sets
        // isLoading=false, so defer on the raw remote-details flag; metadata may enrich the header
        // afterwards from cache/network.
        if (detailsFetchInFlight || errorMessage != null) return@LaunchedEffect
        val owner = metadataOwner ?: return@LaunchedEffect
        val loaded = metadataStore.metadata(owner, series.id)
        metadataStore.publishIfCurrent(owner) { technical = loaded }
    }

    val ordered = remember(episodes) {
        episodes.sortedWith(compareBy(Episode::season, Episode::episodeNumber, Episode::id))
    }
    val seasons = remember(ordered) { ordered.map(Episode::season).filter { it > 0 }.distinct() }
    val historyByKey = remember(history) { history.associateBy(HistoryEntry::key) }
    val resumePair = remember(ordered, historyByKey) {
        ordered.mapNotNull { episode ->
            val entry = historyByKey["SERIES:${episode.id}"] ?: return@mapNotNull null
            val progress = entry.detailsTvWatchProgress() ?: return@mapNotNull null
            Triple(episode, entry, progress)
        }.maxByOrNull { it.second.updatedAtEpochMs }
    }
    val targetEpisode = remember(ordered, targetEpisodeId, targetSeason, targetEpisodeNumber) {
        if (targetEpisodeId != null) {
            ordered.firstOrNull { it.id == targetEpisodeId }
        } else {
            ordered.firstOrNull {
                targetSeason != null &&
                    targetEpisodeNumber != null &&
                    it.season == targetSeason &&
                    it.episodeNumber == targetEpisodeNumber
            }
        }
    }
    var selectedSeason by rememberSaveable(series.id, targetEpisodeId, targetSeason, targetEpisodeNumber) {
        mutableIntStateOf(
            targetEpisode?.season
                ?: targetSeason?.takeIf { it in seasons }
                ?: resumePair?.first?.season
                ?: seasons.firstOrNull()
                ?: 0,
        )
    }
    LaunchedEffect(targetEpisode?.id, targetSeason, seasons, resumePair?.first?.id) {
        selectedSeason = targetEpisode?.season
            ?: targetSeason?.takeIf { it in seasons }
            ?: resumePair?.first?.season
            ?: selectedSeason.takeIf { it in seasons }
            ?: seasons.firstOrNull()
            ?: 0
    }
    val visibleEpisodes = remember(ordered, selectedSeason) {
        if (selectedSeason == 0) ordered else ordered.filter { it.season == selectedSeason }
    }
    val completedCount = remember(ordered, historyByKey) {
        ordered.count { historyByKey["SERIES:${it.id}"]?.detailsTvCompleted() == true }
    }
    val currentEpisode = targetEpisode ?: resumePair?.first ?: ordered.firstOrNull()
    val backdrop = details?.backdropUrl ?: series.backdropUrl ?: series.posterUrl

    val backRequester = remember(series.id) { FocusRequester() }
    val playRequester = remember(series.id) { FocusRequester() }
    var watchActionPlaced by remember(series.id) { mutableStateOf(false) }
    var initialFocusPending by rememberSaveable(series.id) { mutableStateOf(true) }
    var downloadPanelEpisodeId by remember(series.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(series.id) {
        hulkPerfLog { "detailsScreen type=SERIES id=${series.id} composed" }
    }
    val favoriteRequester = remember(series.id) { FocusRequester() }
    val notificationRequester = remember(series.id) { FocusRequester() }
    val detailsErrorRetryRequester = remember(series.id) { FocusRequester() }
    var detailsErrorRetryFocused by remember(series.id) { mutableStateOf(false) }
    val focusRestoration = remember(series.id) { SeriesFocusRestorationOwner() }
    val detailsNetworkUsable by rememberUsableNetworkState()
    val detailsOffline = errorMessage != null && !detailsNetworkUsable
    val detailsErrorCopy = moviesDetailsErrorCopy(
        offline = detailsOffline,
        serverMessage = errorMessage,
        mediaLabel = "المسلسل",
    )
    var heroReturnRequester by remember(series.id) { mutableStateOf(playRequester) }
    val seasonRequesters = remember(series.id, seasons) { List(seasons.size) { FocusRequester() } }
    val episodeKeys = visibleEpisodes.map(Episode::id)
    val episodeCardRequesters = remember(series.id, selectedSeason, episodeKeys) {
        List(visibleEpisodes.size) { FocusRequester() }
    }
    val episodeActionRequesters = remember(series.id, selectedSeason, episodeKeys) {
        List(visibleEpisodes.size) { FocusRequester() }
    }
    val relatedKeys = relatedItems.map { "${it.type}:${it.id}" }
    val relatedRequesters = remember(series.id, relatedKeys) { List(relatedItems.size) { FocusRequester() } }
    val firstEpisodeRequester = episodeCardRequesters.firstOrNull()
    val tabRequesters = remember(series.id) {
        SeriesDetailsTab.entries.associateWith { FocusRequester() }
    }
    var selectedTab by rememberSaveable(series.id) {
        mutableStateOf(
            if (targetEpisode != null) SeriesDetailsTab.EPISODES else SeriesDetailsTab.STORY,
        )
    }
    // Hero actions hand DOWN to the selected details tab; the Episodes tab itself hands DOWN to
    // its season selector/episode grid.
    val heroDownTarget = tabRequesters.getValue(selectedTab)
    val listState = rememberLazyListState()
    val pageScrollScope = rememberCoroutineScope()
    var pageScrollJob by remember(series.id) { mutableStateOf<Job?>(null) }
    var tabRevealTarget by remember(series.id) { mutableStateOf<SeriesDetailsTab?>(null) }
    var tabRevealRequestId by remember(series.id) { mutableIntStateOf(0) }
    val selectTab: (SeriesDetailsTab) -> Unit = { tab ->
        initialFocusPending = false
        selectedTab = tab
        focusRestoration.invalidate()
        if (seriesDetailsTabSelectionNeedsReveal(tab)) {
            tabRevealTarget = tab
            tabRevealRequestId += 1
        }
    }
    var pendingLazyFocus by remember(series.id, selectedSeason) {
        mutableStateOf<DetailsTvLazyFocusRequest?>(null)
    }
    val seasonListState = rememberLazyListState()
    val seriesTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
    val currentErrorMessage by rememberUpdatedState(errorMessage)
    val selectedSeasonFocusIndex = seriesSelectedSeasonFocusIndex(selectedSeason, seasons)
    val selectedSeasonRequester = selectedSeasonFocusIndex?.let(seasonRequesters::getOrNull)
    val lazyFocusOwner = remember(series.id) { SeriesFocusRestorationOwner() }
    var pendingSeasonFocus by remember(series.id) {
        mutableStateOf<DetailsTvSeasonFocusRequest?>(null)
    }
    val lastEpisodeFocusBySeason = remember(series.id) { mutableMapOf<Int, Int>() }
    // Exact playback-return owner: survives the controlled player round-trip via the existing
    // series SaveableStateProvider; restored focus is consumed once and never steals later input.
    var returnEpisodeId by rememberSaveable(series.id) { mutableIntStateOf(-1) }
    var returnEpisodeFocusPending by rememberSaveable(series.id) { mutableStateOf(false) }

    fun cancelPendingLazyTransfer() {
        lazyFocusOwner.invalidate()
        pendingLazyFocus = null
        pendingSeasonFocus = null
    }

    fun beginLazyTransfer(request: DetailsTvLazyFocusRequest) {
        pendingSeasonFocus = null
        pendingLazyFocus = request.copy(token = lazyFocusOwner.begin())
    }

    fun beginSeasonFocusHandoff(): Boolean {
        val index = seriesSelectedSeasonFocusIndex(selectedSeason, seasons)
        val requester = index?.let(seasonRequesters::getOrNull)
        if (index == null || requester == null) {
            cancelPendingLazyTransfer()
            return false
        }
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = index,
            targetItemKey = "series_tv_polished_header",
            targetSlot = SeriesLazyTargetSlot.EPISODES_HEADER,
            targetRowIndex = 0,
            targetRequester = requester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun beginEpisodesTabHandoff() {
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_tabs",
            targetSlot = SeriesLazyTargetSlot.TABS,
            targetRowIndex = 0,
            targetRequester = tabRequesters.getValue(SeriesDetailsTab.EPISODES),
            token = lazyFocusOwner.begin(),
        )
    }

    fun beginEpisodeFocusHandoff(episodeIndex: Int): Boolean {
        if (episodeIndex !in visibleEpisodes.indices) {
            cancelPendingLazyTransfer()
            return false
        }
        val requester = episodeCardRequesters.getOrNull(episodeIndex)
        if (requester == null) {
            cancelPendingLazyTransfer()
            return false
        }
        val rowIndex = episodeIndex / metrics.episodeColumns
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_episode_row_${selectedSeason}_$rowIndex",
            targetSlot = SeriesLazyTargetSlot.EPISODE_ROW,
            targetRowIndex = rowIndex,
            targetRequester = requester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun beginEpisodesDownHandoff(): Boolean {
        if (beginSeasonFocusHandoff()) return true
        if (beginEpisodeFocusHandoff(0)) return true
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_hero",
            targetSlot = SeriesLazyTargetSlot.HERO,
            targetRowIndex = 0,
            targetRequester = playRequester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun seasonDownEpisodeIndex(): Int? =
        seriesSeasonDownEpisodeIndex(episodeKeys, lastEpisodeFocusBySeason[selectedSeason])

    LaunchedEffect(pendingLazyFocus, listState) {
        val request = pendingLazyFocus ?: return@LaunchedEffect
        try {
            val granted = seriesLazyRevealFocus(
                isCurrent = { lazyFocusOwner.isCurrent(request.token) },
                reveal = reveal@{
                    if (listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }) {
                        true
                    } else {
                        val sourceIndex = listState.layoutInfo.visibleItemsInfo
                            .firstOrNull { it.key == request.sourceItemKey }
                            ?.index
                        if (
                            sourceIndex == null ||
                            sourceIndex + 1 >= listState.layoutInfo.totalItemsCount
                        ) {
                            false
                        } else {
                            listState.scrollToItem(sourceIndex + 1)
                            val revealed = snapshotFlow {
                                !lazyFocusOwner.isCurrent(request.token) ||
                                    listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                            }.first { it }
                            revealed &&
                                lazyFocusOwner.isCurrent(request.token) &&
                                listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                        }
                    }
                },
                requestFocus = { request.targetRequester.requestFocus() },
                onTargetMissing = {
                    if (lazyFocusOwner.isCurrent(request.token)) cancelPendingLazyTransfer()
                },
            )
            if (granted == false && lazyFocusOwner.isCurrent(request.token)) {
                withFrameNanos { }
                if (lazyFocusOwner.isCurrent(request.token)) {
                    val grantedAfterFrame = runCatching { request.targetRequester.requestFocus() }
                        .getOrDefault(false)
                    if (!grantedAfterFrame) cancelPendingLazyTransfer()
                }
            }
        } finally {
            if (pendingLazyFocus == request) pendingLazyFocus = null
        }
    }

    // A focused Retry whose notice disappears restores one attached surviving target through the
    // same route owners: the selected tab when it is still attached, otherwise the primary watch
    // action. The request carries a generation token: a new error, a tab selection, a new user
    // key, Retry regaining focus or leaving the route invalidates it, so the restore job can never
    // focus a stale target after the error state or ownership changed.
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            focusRestoration.invalidate()
            return@LaunchedEffect
        }
        if (!detailsErrorRetryFocused) return@LaunchedEffect
        detailsErrorRetryFocused = false
        val token = focusRestoration.begin()
        pageScrollJob?.cancel()
        pageScrollJob = pageScrollScope.launch {
            seriesDetailsRestoreFocus(
                isCurrent = { focusRestoration.isCurrent(token) },
                reveal = {
                    val tabsIndex = seriesDetailsTabsItemIndex(hasError = false)
                    if (listState.layoutInfo.visibleItemsInfo.none { it.key == "series_tv_polished_tabs" }) {
                        listState.scrollToItem(tabsIndex)
                        snapshotFlow {
                            listState.layoutInfo.visibleItemsInfo.any { it.key == "series_tv_polished_tabs" }
                        }.first { it }
                        withFrameNanos { }
                    }
                },
                requests = listOf(
                    { tabRequesters.getValue(selectedTab).requestFocus() },
                    { playRequester.requestFocus() },
                    { heroReturnRequester.requestFocus() },
                ),
            )
        }
    }

    LaunchedEffect(
        initialFocusPending,
        watchActionPlaced,
        currentEpisode?.id,
        targetEpisode?.id,
        errorMessage,
        series.id,
    ) {
        val action = detailsInitialFocusAction(
            isSeries = true,
            targetEpisodePresent = targetEpisode != null,
            playActionAttached = watchActionPlaced,
            currentEpisodePresent = currentEpisode != null,
            initialFocusPending = initialFocusPending,
            errorPresent = errorMessage != null,
        )
        if (action != DetailsInitialFocusAction.REQUEST_PLAY) {
            if (targetEpisode != null || errorMessage != null) initialFocusPending = false
            return@LaunchedEffect
        }
        withFrameNanos { }
        if (!initialFocusPending) return@LaunchedEffect
        val granted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
        var finalGranted = granted
        if (!granted) {
            withFrameNanos { }
            if (initialFocusPending) {
                finalGranted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
            }
        }
        hulkPerfLog { "detailsInitialFocus type=SERIES id=${series.id} granted=$finalGranted" }
        initialFocusPending = false
    }
    LaunchedEffect(targetEpisode?.id) {
        if (targetEpisode != null && selectedTab != SeriesDetailsTab.EPISODES) {
            selectedTab = SeriesDetailsTab.EPISODES
        }
    }

    LaunchedEffect(targetEpisode?.id, selectedSeason, visibleEpisodes, metrics.episodeColumns, selectedTab) {
        if (selectedTab != SeriesDetailsTab.EPISODES) return@LaunchedEffect
        val targetIndex = visibleEpisodes.indexOfFirst { it.id == targetEpisode?.id }
        if (targetIndex >= 0) {
            val targetTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
            listState.scrollToItem(targetTabsIndex + 2 + targetIndex / metrics.episodeColumns)
            delay(DETAILS_TV_POLISH_FOCUS_DELAY_MS)
            episodeCardRequesters.getOrNull(targetIndex)?.let { requester ->
                runCatching { requester.requestFocus() }
            }
        }
    }

    // Returning from controlled playback restores the exact activated episode card, even when the
    // series was opened normally without a deep-link target. Tab, season and scroll are already
    // preserved by SaveableStateProvider; this effect only grants the exact card focus once.
    LaunchedEffect(
        returnEpisodeFocusPending,
        returnEpisodeId,
        selectedTab,
        selectedSeason,
        visibleEpisodes,
        metrics.episodeColumns,
        errorMessage,
    ) {
        if (!returnEpisodeFocusPending) return@LaunchedEffect
        val episode = ordered.firstOrNull { it.id == returnEpisodeId }
        if (episode == null) {
            returnEpisodeFocusPending = false
            return@LaunchedEffect
        }
        if (selectedTab != SeriesDetailsTab.EPISODES) {
            selectedTab = SeriesDetailsTab.EPISODES
            return@LaunchedEffect
        }
        if (selectedSeason != episode.season) {
            selectedSeason = episode.season
            return@LaunchedEffect
        }
        val targetIndex = visibleEpisodes.indexOfFirst { it.id == episode.id }
        if (targetIndex < 0) return@LaunchedEffect
        val targetRowIndex = targetIndex / metrics.episodeColumns
        val rowKey = "series_tv_polished_episode_row_${selectedSeason}_$targetRowIndex"
        withFrameNanos { }
        if (listState.layoutInfo.visibleItemsInfo.none { it.key == rowKey }) {
            val targetTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
            listState.scrollToItem(targetTabsIndex + 2 + targetRowIndex)
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.any { it.key == rowKey }
            }.first { it }
        }
        val requester = episodeCardRequesters.getOrNull(targetIndex)
        if (requester == null) {
            returnEpisodeFocusPending = false
            return@LaunchedEffect
        }
        var granted = false
        repeat(3) { attempt ->
            if (!granted) {
                delay(if (attempt == 0) DETAILS_TV_POLISH_FOCUS_DELAY_MS else 32L)
                granted = runCatching { requester.requestFocus() }.getOrDefault(false)
            }
        }
        if (granted) returnEpisodeFocusPending = false
    }

    LaunchedEffect(pendingSeasonFocus, listState, seasonListState) {
        val request = pendingSeasonFocus ?: return@LaunchedEffect
        try {
            val granted = seriesLazyRevealFocus(
                isCurrent = { lazyFocusOwner.isCurrent(request.token) },
                reveal = reveal@{
                    val targetIndex = seriesLazyTargetIndex(
                        slot = request.targetSlot,
                        tabsIndex = seriesDetailsTabsItemIndex(currentErrorMessage != null),
                        rowIndex = request.targetRowIndex,
                        totalItemsCount = listState.layoutInfo.totalItemsCount,
                    ) ?: return@reveal false
                    if (listState.layoutInfo.visibleItemsInfo.none { it.key == request.targetItemKey }) {
                        listState.scrollToItem(targetIndex)
                        val revealed = snapshotFlow {
                            !lazyFocusOwner.isCurrent(request.token) ||
                                listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                        }.first { it }
                        if (!revealed || !lazyFocusOwner.isCurrent(request.token)) return@reveal false
                        if (listState.layoutInfo.visibleItemsInfo.none { it.key == request.targetItemKey }) {
                            return@reveal false
                        }
                    }
                    request.targetSeasonIndex?.let { seasonIndex ->
                        if (seasonListState.layoutInfo.visibleItemsInfo.none { it.index == seasonIndex }) {
                            seasonListState.scrollToItem(seasonIndex)
                            val seasonRevealed = snapshotFlow {
                                !lazyFocusOwner.isCurrent(request.token) ||
                                    seasonListState.layoutInfo.visibleItemsInfo.any { it.index == seasonIndex }
                            }.first { it }
                            if (!seasonRevealed || !lazyFocusOwner.isCurrent(request.token)) return@reveal false
                            if (seasonListState.layoutInfo.visibleItemsInfo.none { it.index == seasonIndex }) {
                                return@reveal false
                            }
                        }
                    }
                    true
                },
                requestFocus = { request.targetRequester.requestFocus() },
                onTargetMissing = {
                    if (lazyFocusOwner.isCurrent(request.token)) cancelPendingLazyTransfer()
                },
            )
            if (granted == false && lazyFocusOwner.isCurrent(request.token)) {
                withFrameNanos { }
                if (lazyFocusOwner.isCurrent(request.token)) {
                    val grantedAfterFrame = runCatching { request.targetRequester.requestFocus() }
                        .getOrDefault(false)
                    if (!grantedAfterFrame) cancelPendingLazyTransfer()
                }
            }
        } finally {
            if (pendingSeasonFocus == request) pendingSeasonFocus = null
        }
    }

    LaunchedEffect(series.id, seasons, episodeKeys, errorMessage, metrics.episodeColumns) {
        cancelPendingLazyTransfer()
    }
    LaunchedEffect(series.id, selectedTab, selectedSeason) {
        cancelPendingLazyTransfer()
        if (selectedTab == SeriesDetailsTab.EPISODES) {
            seriesSelectedSeasonFocusIndex(selectedSeason, seasons)?.let { index ->
                seasonListState.scrollToItem(index)
            }
        }
    }

    // One parent reveal owner for an explicit tab selection; obsolete rapid selections cancel the
    // previous animation and metadata refresh never re-triggers it.
    LaunchedEffect(tabRevealRequestId) {
        val target = tabRevealTarget ?: return@LaunchedEffect
        if (target != selectedTab) return@LaunchedEffect
        withFrameNanos { }
        val layout = listState.layoutInfo
        val sectionKey = seriesDetailsSectionItemKey(target, tvPolished = true)
        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
        val needsReveal = section == null ||
            section.offset < layout.viewportStartOffset ||
            section.offset + section.size > layout.viewportEndOffset
        if (needsReveal) {
            pageScrollJob?.cancel()
            pageScrollJob = pageScrollScope.launch {
                listState.animateScrollToItem(seriesTabsIndex)
            }
        }
    }
    // The selected tab owns the parent read-scroll for the Story and Information panels. The first
    // UP from the two informational tabs hands off to the primary watch action in one
    // reveal/focus transition.
    val handleSelectedTabScrollKey: (KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            // A newer user key invalidates any pending restore/handoff before it can focus.
            focusRestoration.invalidate()
            cancelPendingLazyTransfer()
            val layout = listState.layoutInfo
            val viewportHeight = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val step = (viewportHeight * 3 / 4).coerceAtLeast(1)
            when (event.key) {
                Key.DirectionDown -> when (selectedTab) {
                    SeriesDetailsTab.EPISODES -> beginEpisodesDownHandoff()
                    SeriesDetailsTab.RELATED -> false
                    else -> {
                        val sectionKey = seriesDetailsSectionItemKey(selectedTab, tvPolished = true)
                        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
                        val needsMoreScroll = section == null ||
                            section.offset + section.size > layout.viewportEndOffset
                        if (needsMoreScroll) {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                listState.scrollBy(step.toFloat())
                            }
                            true
                        } else {
                            false
                        }
                    }
                }
                Key.DirectionUp -> {
                    if (errorMessage == null && seriesDetailsTabUpHandsOffToWatchAction(selectedTab)) {
                        val token = focusRestoration.begin()
                        pageScrollJob?.cancel()
                        pageScrollJob = pageScrollScope.launch {
                            seriesDetailsRestoreFocus(
                                isCurrent = { focusRestoration.isCurrent(token) },
                                reveal = {
                                    if (listState.layoutInfo.visibleItemsInfo.none { it.index == 0 }) {
                                        listState.scrollToItem(0)
                                        snapshotFlow {
                                            listState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
                                        }.first { it }
                                        withFrameNanos { }
                                    }
                                },
                                requests = listOf(
                                    { playRequester.requestFocus() },
                                    { backRequester.requestFocus() },
                                ),
                            )
                        }
                        true
                    } else {
                        val atPageTop = listState.firstVisibleItemIndex == 0 &&
                            listState.firstVisibleItemScrollOffset == 0
                        if (atPageTop) {
                            false
                        } else {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                listState.scrollBy(-step.toFloat())
                            }
                            true
                        }
                    }
                }
                else -> false
            }
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Box(
            Modifier
                .align(AbsoluteAlignment.CenterLeft)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_ARTWORK_FRACTION)
                .background(LocalHulkV6Colors.current.underlay),
        ) {
            if (!backdrop.isNullOrBlank()) {
                AsyncImage(
                    model = backdrop,
                    contentDescription = v6DisplayTitle(series.name),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                BrandLogo(
                    Modifier
                        .align(Alignment.Center)
                        .size(190.dp)
                        .graphicsLayer { alpha = .20f },
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Transparent,
                                colors.background.copy(alpha = .55f),
                                colors.background,
                            ),
                        ),
                    ),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = .28f),
                                Color.Transparent,
                                colors.background.copy(alpha = .82f),
                            ),
                        ),
                    ),
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .align(AbsoluteAlignment.CenterRight)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_READING_FRACTION)
                .background(colors.background),
            contentPadding = PaddingValues(bottom = 30.dp),
        ) {
        item(key = "series_tv_polished_hero") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FocusButton(
                        text = "رجوع",
                        onClick = onBack,
                        primary = false,
                        outlined = true,
                        compact = true,
                        v6Style = true,
                        onFocused = { initialFocusPending = false },
                        modifier = Modifier
                            .focusRequester(backRequester)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = playRequester
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            },
                    )
                    Spacer(Modifier.weight(1f))
                    BrandBadge(Modifier.size(42.dp), light = true)
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .width(26.dp)
                            .height(2.dp)
                            .background(colors.gold),
                    )
                    Text(
                        text = "مسلسل",
                        color = colors.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    (details?.genre ?: series.genre)?.trim()?.takeIf(String::isNotBlank)?.let { genre ->
                        Text(
                            text = "/",
                            color = colors.gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = v6BidiIsolate(genre),
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = v6BidiIsolate(v6DisplayTitle(series.name)),
                    color = colors.text,
                    fontSize = metrics.titleSizeSp.sp,
                    lineHeight = (metrics.titleSizeSp + 5).sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Right,
                    softWrap = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
                SeriesDetailsHeroMetadataRow(
                    series = series,
                    genre = details?.genre ?: series.genre,
                    qualityLabel = technical.quality,
                    ratingLabel = detailsTvRating(series.rating),
                    episodeCount = ordered.size,
                    seasonCount = technical.seasonCount ?: seasons.size,
                    isTv = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                if (resumePair != null) {
                    Spacer(Modifier.height(10.dp))
                    MovieInlineResumeStrip(
                        positionMs = resumePair.second.positionMs,
                        durationMs = resumePair.second.durationMs,
                        progress = resumePair.third,
                        isTv = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                SeriesDetailsActionsBar(
                    isTv = true,
                    rowFraction = 1f,
                    minimumActionHeightDp = movieActionHeightDp(isTv = true, compactHeight = false),
                    resumePositionMs = resumePair?.second?.positionMs,
                    isFavorite = isFavorite,
                    notificationsEnabled = notificationsEnabled,
                    notificationToggleAvailable = notificationToggleAvailable,
                    playRequester = playRequester,
                    favoriteRequester = favoriteRequester,
                    notificationRequester = notificationRequester,
                    upRequester = backRequester,
                    tabsDownRequester = heroDownTarget,
                    onActionFocused = {
                        heroReturnRequester = it
                        seriesDetailsNoteNewFocusOwner(focusRestoration)
                        if (initialFocusPending && it != playRequester) {
                            initialFocusPending = false
                        }
                    },
                    onWatchActionPlaced = {
                        watchActionPlaced = true
                        hulkPerfLog { "detailsWatchPlaced type=SERIES id=${series.id}" }
                    },
                    onPlay = { currentEpisode?.let(onPlay) },
                    onToggleFavorite = onToggleFavorite,
                    onToggleNotifications = onToggleNotifications,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                if (isLoading) {
                    LoadingRing(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        label = "جاري تجهيز تفاصيل المسلسل…",
                    )
                }
            }
        }
        if (errorMessage != null) {
            item(key = "series_tv_polished_error") {
                MoviesErrorNotice(
                    title = detailsErrorCopy.title,
                    body = detailsErrorCopy.body,
                    onRetry = onRetryDetails,
                    isTv = true,
                    networkFailure = detailsOffline,
                    retryRequester = detailsErrorRetryRequester,
                    onRetryFocusChanged = { focused ->
                        detailsErrorRetryFocused = focused
                        if (focused) focusRestoration.invalidate()
                    },
                    onRetryUp = {
                        runCatching { heroReturnRequester.requestFocus() }.getOrDefault(false)
                    },
                    onRetryDown = {
                        runCatching { tabRequesters.getValue(selectedTab).requestFocus() }
                            .getOrDefault(false)
                    },
                    modifier = Modifier.padding(
                        horizontal = metrics.horizontalPaddingDp.dp,
                        vertical = 10.dp,
                    ),
                )
            }
        }

        item(key = "series_tv_polished_tabs") {
            Column(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = .08f)),
                )
                SeriesDetailsTabRow(
                    selected = selectedTab,
                    onSelect = selectTab,
                    requesters = tabRequesters,
                    upTarget = if (errorMessage != null) detailsErrorRetryRequester else heroReturnRequester,
                    downTargets = mapOf(
                        SeriesDetailsTab.EPISODES to (selectedSeasonRequester ?: firstEpisodeRequester ?: playRequester),
                        SeriesDetailsTab.RELATED to relatedRequesters.firstOrNull(),
                    ),
                    isTv = true,
                    modifier = Modifier.padding(vertical = 5.dp),
                    onSelectedTabScrollKey = handleSelectedTabScrollKey,
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = .08f)),
                )
            }
        }

        when (selectedTab) {
            SeriesDetailsTab.STORY -> item(key = "series_tv_polished_story") {
                MovieDetailsStoryContent(
                    plot = details?.plot ?: series.plot,
                    isTv = true,
                    horizontalPaddingDp = 8,
                    emptyMessage = "لا يوجد وصف متاح لهذا المسلسل",
                )
            }

            SeriesDetailsTab.INFORMATION -> item(key = "series_tv_polished_info") {
                SeriesDetailsInfoGrid(
                    series = series,
                    details = details,
                    seasonCount = technical.seasonCount ?: seasons.size,
                    episodeCount = ordered.size,
                    qualityLabel = technical.quality,
                    ratingLabel = detailsTvRating(series.rating),
                    horizontalPaddingDp = 8,
                    isTv = true,
                )
            }

            SeriesDetailsTab.RELATED -> item(key = "series_tv_polished_related") {
                if (relatedItems.isEmpty()) {
                    MovieDetailsEmptyTabMessage("لا توجد مسلسلات مشابهة متاحة", isTv = true)
                } else {
                    DetailsTvRelatedSeries(
                        title = "",
                        showTitle = false,
                        items = relatedItems,
                        widthDp = metrics.relatedWidthDp,
                        horizontalPaddingDp = metrics.horizontalPaddingDp,
                        requesters = relatedRequesters,
                        upRequester = tabRequesters.getValue(SeriesDetailsTab.RELATED),
                        isFavorite = isRelatedFavorite,
                        onToggleFavorite = onToggleRelatedFavorite,
                        onOpen = onOpenRelated,
                    )
                }
            }

            SeriesDetailsTab.EPISODES -> {
                item(key = "series_tv_polished_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = metrics.horizontalPaddingDp.dp,
                                end = metrics.horizontalPaddingDp.dp,
                                top = 10.dp,
                                bottom = 6.dp,
                            ),
                    ) {
                        Text("الحلقات", color = colors.text, fontSize = 23.sp, fontWeight = FontWeight.Black)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            if (completedCount > 0) {
                                OrderedNumberWordInline(
                                    count = completedCount,
                                    word = "مكتملة",
                                    fontSizeSp = 10,
                                    lineHeightSp = 12,
                                    textColor = colors.textMuted,
                                )
                                Text("من", color = colors.textMuted, fontSize = 10.sp)
                            }
                            OrderedNumberWordInline(
                                count = ordered.size,
                                word = "حلقة",
                                fontSizeSp = 10,
                                lineHeightSp = 12,
                                textColor = colors.textMuted,
                            )
                        }
                        if (seasons.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                state = seasonListState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(seasons, key = { _, season -> season }) { index, season ->
                                    val requester = seasonRequesters[index]
                                    FocusButton(
            v6Style = true,
                                        text = "الموسم $season",
                                        onClick = { selectedSeason = season },
                                        primary = selectedSeason == season,
                                        outlined = selectedSeason != season,
                                        compact = true,
                                        // Stable in-bounds focus: the frame covers the entire season
                                        // button and cannot be clipped by the LazyRow viewport.
                                        scaleOnFocus = false,
                                        modifier = Modifier
                                            .focusRequester(requester)
                                            .focusProperties {
                                                up = FocusRequester.Cancel
                                                down = FocusRequester.Cancel
                                                right = if (index > 0) seasonRequesters[index - 1] else FocusRequester.Cancel
                                                left = if (index < seasonRequesters.lastIndex) seasonRequesters[index + 1] else FocusRequester.Cancel
                                            }
                                            .onPreviewKeyEvent { event ->
                                                when {
                                                    event.type != KeyEventType.KeyDown -> false
                                                    event.key == Key.DirectionUp -> {
                                                        beginEpisodesTabHandoff()
                                                        true
                                                    }
                                                    event.key == Key.DirectionDown -> {
                                                        val target = seasonDownEpisodeIndex()
                                                        if (target == null) {
                                                            cancelPendingLazyTransfer()
                                                            false
                                                        } else {
                                                            beginEpisodeFocusHandoff(target)
                                                        }
                                                    }
                                                    else -> {
                                                        cancelPendingLazyTransfer()
                                                        false
                                                    }
                                                }
                                            },
                                    )
                                }
                            }
                        }
                    }
                }

                if (visibleEpisodes.isEmpty()) {
                    item(key = "series_tv_polished_episodes_empty") {
                        MovieDetailsEmptyTabMessage("لا توجد حلقات متاحة", isTv = true)
                    }
                }

                val rows = visibleEpisodes.chunked(metrics.episodeColumns)
                rows.forEachIndexed { rowIndex, rowEpisodes ->
                    val sourceRowKey = "series_tv_polished_episode_row_${selectedSeason}_$rowIndex"
                    item(key = sourceRowKey) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = metrics.horizontalPaddingDp.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowEpisodes.forEachIndexed { columnIndex, episode ->
                                val absoluteIndex = rowIndex * metrics.episodeColumns + columnIndex
                                val cardRequester = episodeCardRequesters[absoluteIndex]
                                val actionRequester = episodeActionRequesters[absoluteIndex]
                                val download = downloads.firstOrNull { it.historyKey == "SERIES:${episode.id}" }
                                val historyEntry = historyByKey["SERIES:${episode.id}"]
                                val rightCard = if (columnIndex > 0) episodeCardRequesters.getOrNull(absoluteIndex - 1) else null
                                val leftCard = if (columnIndex < rowEpisodes.lastIndex) episodeCardRequesters.getOrNull(absoluteIndex + 1) else null
                                val rightAction = if (columnIndex > 0) episodeActionRequesters.getOrNull(absoluteIndex - 1) else null
                                val leftAction = if (columnIndex < rowEpisodes.lastIndex) episodeActionRequesters.getOrNull(absoluteIndex + 1) else null
                                val upCard = if (rowIndex > 0) {
                                    episodeCardRequesters.getOrNull(absoluteIndex - metrics.episodeColumns)
                                        ?: selectedSeasonRequester
                                        ?: playRequester
                                } else {
                                    selectedSeasonRequester ?: playRequester
                                }
                                val onCardMoveUp: (() -> Boolean)? = if (rowIndex > 0) {
                                    seriesEpisodeUpTargetIndex(absoluteIndex, metrics.episodeColumns)
                                        ?.let { targetIndex -> { beginEpisodeFocusHandoff(targetIndex) } }
                                } else {
                                    { beginSeasonFocusHandoff() }
                                }
                                val nextRow = rows.getOrNull(rowIndex + 1)
                                val nextRowCard = nextRow?.let { nextEpisodes ->
                                    val nextColumn = columnIndex.coerceAtMost(nextEpisodes.lastIndex)
                                    episodeCardRequesters.getOrNull((rowIndex + 1) * metrics.episodeColumns + nextColumn)
                                }
                                val downTarget = nextRowCard
                                val lazyDownItemKey = if (nextRowCard != null) {
                                    "series_tv_polished_episode_row_${selectedSeason}_${rowIndex + 1}"
                                } else {
                                    null
                                }
                                val lazyDownRequest = if (downTarget != null && lazyDownItemKey != null) {
                                    DetailsTvLazyFocusRequest(
                                        sourceItemKey = sourceRowKey,
                                        targetItemKey = lazyDownItemKey,
                                        targetRequester = downTarget,
                                    )
                                } else {
                                    null
                                }
                                val moveDown: (() -> Unit)? = lazyDownRequest?.let { request ->
                                    { beginLazyTransfer(request) }
                                }
                                DetailsTvEpisodeUnit(
                                    episode = episode,
                                    highlighted = targetEpisode?.id == episode.id,
                                    fallbackArtwork = backdrop,
                                    historyEntry = historyEntry,
                                    download = download,
                                    modifier = Modifier.weight(1f),
                                    cardRequester = cardRequester,
                                    actionRequester = actionRequester,
                                    leftCard = leftCard,
                                    rightCard = rightCard,
                                    leftAction = leftAction,
                                    rightAction = rightAction,
                                    upCard = upCard,
                                    downCard = null,
                                    onMoveDown = moveDown,
                                    onCardMoveUp = onCardMoveUp,
                                    onCardFocusChanged = { focused ->
                                        if (focused) lastEpisodeFocusBySeason[episode.season] = episode.id
                                    },
                                    onCancelPendingMove = { cancelPendingLazyTransfer() },
                                    onPlay = {
                                        returnEpisodeId = episode.id
                                        returnEpisodeFocusPending = true
                                        onPlay(episode)
                                    },
                                    onDownload = {
                                        if (download != null) {
                                            downloadPanelEpisodeId = episode.id
                                        } else {
                                            onDownload(episode)
                                        }
                                    },
                                    onCancelDownload = { onCancelDownload(episode) },
                                )
                            }
                            repeat(metrics.episodeColumns - rowEpisodes.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
    }
    val panelEpisode = downloadPanelEpisodeId?.let { id -> ordered.firstOrNull { it.id == id } }
    val panelDownload = panelEpisode?.let { ep ->
        downloads.firstOrNull { it.historyKey == "SERIES:${ep.id}" }
    }
    if (panelEpisode != null && panelDownload != null && panelDownload.status != OfflineStatus.COMPLETED) {
        MovieDownloadPanelDialog(
            download = panelDownload,
            isTv = true,
            onPauseResumeRetry = {
                onDownload(panelEpisode)
                downloadPanelEpisodeId = null
            },
            onCancel = {
                onCancelDownload(panelEpisode)
                downloadPanelEpisodeId = null
            },
            onDismiss = { downloadPanelEpisodeId = null },
        )
    }
}

@Composable
private fun DetailsTvEpisodeUnit(
    episode: Episode,
    highlighted: Boolean,
    fallbackArtwork: String?,
    historyEntry: HistoryEntry?,
    download: OfflineDownload?,
    modifier: Modifier,
    cardRequester: FocusRequester,
    actionRequester: FocusRequester,
    leftCard: FocusRequester?,
    rightCard: FocusRequester?,
    leftAction: FocusRequester?,
    rightAction: FocusRequester?,
    upCard: FocusRequester,
    downCard: FocusRequester?,
    onMoveDown: (() -> Unit)?,
    onCardMoveUp: (() -> Boolean)?,
    onCardFocusChanged: (Boolean) -> Unit,
    onCancelPendingMove: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
) {
    val progress = historyEntry?.detailsTvWatchProgress()
    val completed = historyEntry?.detailsTvCompleted() == true
    val cancelRequester = remember(episode.id, download?.downloadId) { FocusRequester() }
    val actionEnabled = download?.status != OfflineStatus.COMPLETED
    val cardDownTarget = if (actionEnabled) actionRequester else cancelRequester
    val cancelCaption = download?.let {
        if (it.status == OfflineStatus.COMPLETED) "حذف" else "الغاء"
    }
    EpisodeBoxedCard(
        episodeId = episode.id,
        identityLabel = "S${episode.season} · E${episode.episodeNumber}",
        title = "الحلقة ${episode.episodeNumber}",
        subtitle = detailsTvUsefulEpisodeTitle(episode),
        statusLabel = when {
            completed -> "تمت المشاهدة"
            progress != null && historyEntry != null -> "اكمل المشاهدة"
            else -> null
        },
        statusElapsedText = if (!completed && progress != null && historyEntry != null) {
            movieRecentElapsedText(historyEntry.positionMs)
        } else {
            null
        },
        statusTotalText = if (!completed && progress != null && historyEntry != null) {
            movieRecentTotalText(historyEntry.durationMs)
        } else {
            null
        },
        durationLabel = detailsTvEpisodeDuration(episode.duration),
        progress = progress,
        completed = completed,
        artworkUrl = episode.posterUrl?.takeIf(String::isNotBlank) ?: fallbackArtwork,
        download = download,
        downloadCaption = episodeDownloadControlCaption(download),
        downloadEnabled = actionEnabled,
        cancelCaption = cancelCaption,
        isTv = true,
        highlighted = highlighted,
        cardRequester = cardRequester,
        actionRequester = actionRequester,
        cardLinks = EpisodeFocusLinks(
            up = upCard,
            down = cardDownTarget,
            left = leftCard,
            right = rightCard,
        ),
        actionLinks = EpisodeFocusLinks(
            up = cardRequester,
            down = downCard,
            left = leftAction,
            right = rightAction,
        ),
        cancelRequester = if (cancelCaption != null) cancelRequester else null,
        cancelLinks = EpisodeFocusLinks(
            down = downCard,
            left = leftAction,
            right = rightAction,
        ),
        onMoveDown = onMoveDown,
        onMoveUp = onCardMoveUp,
        onCardFocusChanged = onCardFocusChanged,
        onCancelPendingMove = onCancelPendingMove,
        onPlay = onPlay,
        onDownload = onDownload,
        onCancelDownload = onCancelDownload,
        modifier = modifier,
    )
}


@Composable
private fun DetailsTvInfoItem(label: String, value: String, modifier: Modifier) {
    val colors = v6SurfaceColors()
    Column(modifier) {
        Text(label, color = colors.goldBright, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(1.dp))
        Text(
            value,
            color = colors.textMuted,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            maxLines = if (label == "البطولة") 2 else 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DetailsTvRelatedMovies(
    title: String,
    items: List<ContentItem>,
    widthDp: Int,
    horizontalPaddingDp: Int,
    requesters: List<FocusRequester>,
    upRequester: FocusRequester,
    isFavorite: (ContentItem) -> Boolean,
    onToggleFavorite: (ContentItem) -> Unit,
    onOpen: (ContentItem) -> Unit,
    showTitle: Boolean = true,
) {
    val colors = v6SurfaceColors()
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = if (showTitle) 10.dp else 6.dp, bottom = 18.dp),
    ) {
        if (showTitle) {
            Text(
                title,
                color = colors.text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = horizontalPaddingDp.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPaddingDp.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(items, key = { _, item -> "${item.type}:${item.id}" }) { index, item ->
                MoviesCatalogBoxedCard(
                    item = item,
                    isFavorite = isFavorite(item),
                    onClick = { onOpen(item) },
                    onLongClick = { onToggleFavorite(item) },
                    modifier = Modifier
                        .width(widthDp.dp)
                        .focusRequester(requesters[index])
                        .focusProperties {
                            up = upRequester
                            down = FocusRequester.Cancel
                            right = if (index > 0) requesters[index - 1] else FocusRequester.Cancel
                            left = if (index < requesters.lastIndex) requesters[index + 1] else FocusRequester.Cancel
                        },
                )
            }
        }
    }
}

@Composable
private fun DetailsTvRelatedSeries(
    title: String,
    items: List<ContentItem>,
    widthDp: Int,
    horizontalPaddingDp: Int,
    requesters: List<FocusRequester>,
    upRequester: FocusRequester,
    isFavorite: (ContentItem) -> Boolean,
    onToggleFavorite: (ContentItem) -> Unit,
    onOpen: (ContentItem) -> Unit,
    showTitle: Boolean = true,
) {
    val colors = v6SurfaceColors()
    Column(Modifier.fillMaxWidth().padding(top = if (showTitle) 12.dp else 6.dp, bottom = 18.dp)) {
        if (showTitle) {
            Text(
                title,
                color = colors.text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = horizontalPaddingDp.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPaddingDp.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(items, key = { _, item -> "${item.type}:${item.id}" }) { index, item ->
                SeriesCatalogBoxedCard(
                    item = item,
                    isFavorite = isFavorite(item),
                    onClick = { onOpen(item) },
                    onLongClick = { onToggleFavorite(item) },
                    modifier = Modifier
                        .width(widthDp.dp)
                        .focusRequester(requesters[index])
                        .focusProperties {
                            up = upRequester
                            down = FocusRequester.Cancel
                            right = if (index > 0) requesters[index - 1] else FocusRequester.Cancel
                            left = if (index < requesters.lastIndex) requesters[index + 1] else FocusRequester.Cancel
                        },
                )
            }
        }
    }
}

@Composable
private fun DetailsTvHeroScrim() {
    val colors = v6SurfaceColors()
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                0f to Color.Black.copy(alpha = .22f),
                .38f to Color.Black.copy(alpha = .18f),
                .72f to Color.Black.copy(alpha = .60f),
                1f to colors.background,
            ),
        ),
    )
    Box(
        Modifier.fillMaxSize().background(
            Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    Color.Black.copy(alpha = .28f),
                    colors.background.copy(alpha = .93f),
                ),
            ),
        ),
    )
}


@Composable

private fun detailsTvHasInformation(details: ContentDetails?): Boolean =
    !details?.releaseDate.isNullOrBlank() || !details?.director.isNullOrBlank() || !details?.cast.isNullOrBlank()

private fun HistoryEntry.detailsTvWatchProgress(): Float? {
    if (positionMs <= 0L || durationMs <= 0L) return null
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f).takeIf { it < .95f }
}

private fun HistoryEntry.detailsTvCompleted(): Boolean =
    durationMs > 0L && positionMs.toDouble() / durationMs.toDouble() >= .95

internal fun detailsTvRating(raw: String?): String? =
    sa.hulksa.player.ui.theme.v6DisplayRating(raw)

private fun detailsTvParseDurationMs(raw: String?): Long? {
    val clean = raw?.trim()?.takeIf(String::isNotBlank) ?: return null
    val parts = clean.split(':').map(String::trim)
    val seconds = when (parts.size) {
        3 -> {
            val h = parts[0].toLongOrNull() ?: return null
            val m = parts[1].toLongOrNull() ?: return null
            val s = parts[2].substringBefore('.').toLongOrNull() ?: return null
            h * 3600L + m * 60L + s
        }
        2 -> {
            val m = parts[0].toLongOrNull() ?: return null
            val s = parts[1].substringBefore('.').toLongOrNull() ?: return null
            m * 60L + s
        }
        else -> return null
    }
    return seconds.takeIf { it > 0L }?.times(1000L)
}

internal fun detailsTvDuration(durationMs: Long?): String? {
    val total = durationMs?.takeIf { it > 0L }?.div(60_000L) ?: return null
    val hours = total / 60L
    val minutes = total % 60L
    return when {
        hours > 0L && minutes > 0L -> String.format(Locale.US, "%dh %02dm", hours, minutes)
        hours > 0L -> String.format(Locale.US, "%dh", hours)
        total > 0L -> String.format(Locale.US, "%dm", total)
        else -> null
    }
}

private fun detailsTvEpisodeDuration(raw: String?): String? =
    detailsTvDuration(detailsTvParseDurationMs(raw)) ?: raw?.trim()?.takeIf(String::isNotBlank)

private fun detailsTvUsefulEpisodeTitle(episode: Episode): String? {
    val title = episode.title.trim().takeIf(String::isNotBlank) ?: return null
    val normalized = title.lowercase(Locale.ROOT)
    val generic = listOf(
        "الحلقة ${episode.episodeNumber}",
        "episode ${episode.episodeNumber}",
        "ep ${episode.episodeNumber}",
    ).any { normalized == it.lowercase(Locale.ROOT) }
    return v6DisplayTitle(title).takeUnless { generic }
}

private fun detailsTvMovieDownloadLabel(download: OfflineDownload?): String = when (download?.status) {
    OfflineStatus.COMPLETED -> "✓ تم التحميل"
    OfflineStatus.QUEUED,
    OfflineStatus.CHECKING,
    OfflineStatus.DOWNLOADING,
    -> "⏸ تحميل ${(download.progress * 100).toInt().coerceIn(0, 100)}%"
    OfflineStatus.PAUSED,
    OfflineStatus.WAITING_SCHEDULE,
    OfflineStatus.WAITING_NETWORK,
    OfflineStatus.WAITING_STORAGE,
    -> "▶ استئناف التحميل"
    OfflineStatus.FAILED -> "↻ اعادة التحميل"
    null -> "↓ تحميل الفيلم"
}


private fun detailsTvFormatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
