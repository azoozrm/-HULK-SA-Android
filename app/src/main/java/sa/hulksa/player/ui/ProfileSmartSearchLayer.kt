package sa.hulksa.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import sa.hulksa.player.HulkUiState
import sa.hulksa.player.MainDestination
import sa.hulksa.player.data.ProfileContentSearchHistoryEntry
import sa.hulksa.player.data.ProfileContentSearchHistoryStore
import sa.hulksa.player.data.ProfileStore
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.adaptive.HulkNavigationType
import sa.hulksa.player.ui.adaptive.HulkWindowWidthClass
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.components.HulkTextField
import sa.hulksa.player.ui.components.LiveChannelHomeCard
import sa.hulksa.player.ui.components.LoadingRing
import sa.hulksa.player.ui.components.MoviesCatalogBoxedCard
import sa.hulksa.player.ui.components.SeriesCatalogBoxedCard
import sa.hulksa.player.ui.components.TvRailDestinationItem
import sa.hulksa.player.ui.components.TvRailSurface
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.components.v6SheetSurface
import sa.hulksa.player.ui.screens.CatalogFavoriteSnapshot
import sa.hulksa.player.ui.screens.FAVORITES_MOBILE_BOTTOM_PADDING
import sa.hulksa.player.ui.screens.FAVORITES_MOBILE_HORIZONTAL_PADDING
import sa.hulksa.player.ui.screens.FAVORITES_MOBILE_HORIZONTAL_SPACING
import sa.hulksa.player.ui.screens.FAVORITES_MOBILE_MIN_CELL_WIDTH
import sa.hulksa.player.ui.screens.FAVORITES_MOBILE_VERTICAL_SPACING
import sa.hulksa.player.ui.screens.FavoritesSelectGuardDecision
import sa.hulksa.player.ui.screens.orderMixedContentVodFirst
import sa.hulksa.player.ui.screens.MOBILE_SECTION_COUNT_SIZE
import sa.hulksa.player.ui.screens.MOBILE_SECTION_HORIZONTAL_PADDING
import sa.hulksa.player.ui.screens.MOBILE_SECTION_TITLE_SIZE
import sa.hulksa.player.ui.screens.MOVIE_COMPACT_ARTWORK_MIN_HEIGHT_DP
import sa.hulksa.player.ui.screens.HorizonV6ShellHeader
import sa.hulksa.player.ui.screens.MoviesErrorNotice
import sa.hulksa.player.ui.screens.MoviesOfflineEmptyState
import sa.hulksa.player.ui.screens.NavigationMemoryStore
import sa.hulksa.player.ui.screens.TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP
import sa.hulksa.player.ui.screens.TV_PAGE_GUTTER
import sa.hulksa.player.ui.screens.TvCatalogFocusMoveState
import sa.hulksa.player.ui.screens.TvCatalogFocusPath
import sa.hulksa.player.ui.screens.TvGridFocusMove
import sa.hulksa.player.ui.screens.extendCategoryViewportTowardStart
import sa.hulksa.player.ui.screens.favoritesRemovalFocusIndex
import sa.hulksa.player.ui.screens.favoritesSelectGuardDecision
import sa.hulksa.player.ui.screens.focusedCardScrollCorrection
import sa.hulksa.player.ui.screens.homeHeaderActionTouchSizeDp
import sa.hulksa.player.ui.screens.movieCatalogColumnCount
import sa.hulksa.player.ui.screens.movieCatalogMinCellWidthDp
import sa.hulksa.player.ui.screens.movieCompactArtworkHeightPx
import sa.hulksa.player.ui.screens.moviesNoBringIntoViewSpec
import sa.hulksa.player.ui.screens.nextTvGridFocusIndex
import sa.hulksa.player.ui.screens.rememberCategorySidebarUnderlap
import sa.hulksa.player.ui.screens.rememberLiveCategoryStripMetrics
import sa.hulksa.player.ui.screens.rememberUsableNetworkState
import sa.hulksa.player.ui.screens.revealFocusedGridItem
import sa.hulksa.player.ui.screens.tvCatalogFocusPath
import sa.hulksa.player.ui.screens.tvCatalogMetrics
import sa.hulksa.player.ui.screens.tvPageSafeInsets
import sa.hulksa.player.ui.screens.tvRailMetrics
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6SurfaceColors
import sa.hulksa.player.ui.theme.v6DisplayTitle

private data class SmartSearchDestination(
    val destination: MainDestination,
    val icon: ImageVector,
    val label: String,
)

private enum class SmartSearchFilter(
    val contentType: ContentType?,
    val label: String,
) {
    ALL(null, "الكل"),
    MOVIES(ContentType.MOVIE, "افلام"),
    SERIES(ContentType.SERIES, "مسلسلات"),
    LIVE(ContentType.LIVE, "قنوات"),
    ;

    fun accepts(type: ContentType): Boolean = contentType == null || contentType == type
}

/**
 * Independent bounded projections for Search. ALL and each content type keep their own per-rank
 * and overall caps so one type can never consume another type's eligible result slots.
 */
internal data class SmartSearchProjectionResult(
    val all: List<ContentItem> = emptyList(),
    val movies: List<ContentItem> = emptyList(),
    val series: List<ContentItem> = emptyList(),
    val live: List<ContentItem> = emptyList(),
) {
    fun resultsFor(type: ContentType?): List<ContentItem> = when (type) {
        null -> all
        ContentType.MOVIE -> movies
        ContentType.SERIES -> series
        ContentType.LIVE -> live
    }

    fun countFor(type: ContentType?): Int = resultsFor(type).size
}

private data class SmartSearchSnapshot(
    val query: String = "",
    val projection: SmartSearchProjectionResult = SmartSearchProjectionResult(),
)

internal data class SmartSearchIndexEntry(
    val item: ContentItem,
    val normalizedName: String,
    val titleTokens: List<String>,
    val normalizedYear: String,
    val normalizedGenre: String,
    val titleHasArabic: Boolean,
    val titleHasLatin: Boolean,
    val phoneticWords: List<String>,
    val phoneticPhrase: String,
)

internal data class SmartSearchIndex(
    val entries: List<SmartSearchIndexEntry> = emptyList(),
)

private val smartSearchDestinations = listOf(
    SmartSearchDestination(MainDestination.HOME, Icons.Rounded.Home, "الرئيسية"),
    SmartSearchDestination(MainDestination.LIVE, Icons.Rounded.LiveTv, "البث المباشر"),
    SmartSearchDestination(MainDestination.MOVIES, Icons.Rounded.Movie, "الافلام"),
    SmartSearchDestination(MainDestination.SERIES, Icons.Rounded.Tv, "المسلسلات"),
    SmartSearchDestination(MainDestination.FAVORITES, Icons.Rounded.Favorite, "المفضلة"),
    SmartSearchDestination(MainDestination.SEARCH, Icons.Rounded.Search, "البحث"),
    SmartSearchDestination(MainDestination.DOWNLOADS, Icons.Rounded.Download, "التنزيلات"),
    SmartSearchDestination(MainDestination.SETTINGS, Icons.Rounded.Settings, "الاعدادات"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileSmartSearchLayer(
    state: HulkUiState,
    isTv: Boolean,
    favoriteKeys: Set<String>,
    navigationMemory: NavigationMemoryStore,
    initialFocusAcquired: Boolean,
    onInitialFocusAcquired: () -> Unit,
    onSelectDestination: (MainDestination) -> Unit,
    onSearch: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpen: (ContentItem) -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenNotifications: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val historyStore = remember(context) { ProfileContentSearchHistoryStore(context) }
    val profileStore = remember(context) { ProfileStore(context) }
    val activeProfileId = profileStore.activeProfileId()
    // One observed, authoritative profile favorite snapshot for the result hearts. A favorites-only
    // commit changes this snapshot identity, which is what invalidates the memoized lazy item
    // content; an opaque viewModel callback would leave the heart at its last composed value.
    val favoriteSnapshot = remember(favoriteKeys) {
        CatalogFavoriteSnapshot(persisted = favoriteKeys)
    }
    var historyRevision by remember(activeProfileId) { mutableIntStateOf(0) }
    // The existing per-profile navigation owner remembers the selected type filter, the focused
    // card and its location so details return restores the same surviving context.
    var selectedFilter by remember(activeProfileId, navigationMemory) {
        mutableStateOf(
            smartSearchFilterFromMemoryKey(navigationMemory.position(MainDestination.SEARCH).rowKey),
        )
    }
    val recentEntries = remember(activeProfileId, historyRevision) { historyStore.recent() }
    var lastSearchQuery by remember(activeProfileId, navigationMemory) {
        mutableStateOf(state.searchQuery)
    }
    LaunchedEffect(state.searchQuery, activeProfileId, navigationMemory) {
        if (state.searchQuery != lastSearchQuery) {
            lastSearchQuery = state.searchQuery
            navigationMemory.save(
                destination = MainDestination.SEARCH,
                itemKey = "",
                itemIndex = 0,
                rowKey = selectedFilter.name,
            )
        }
    }

    val searchIndex by produceState<SmartSearchIndex?>(
        initialValue = null,
        key1 = state.catalogs,
    ) {
        value = withContext(Dispatchers.Default) {
            buildSmartSearchIndex(state)
        }
    }

    val query = state.searchQuery.trim()
    var settledQuery by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        if (query.length < SMART_SEARCH_MIN_QUERY_LENGTH) {
            settledQuery = ""
        } else {
            delay(SEARCH_DEBOUNCE_MS)
            settledQuery = query
        }
    }
    val searchSnapshot by produceState(
        initialValue = SmartSearchSnapshot(),
        key1 = searchIndex,
        key2 = settledQuery,
    ) {
        val preparedIndex = searchIndex
        value = if (
            settledQuery.length < SMART_SEARCH_MIN_QUERY_LENGTH ||
            preparedIndex == null
        ) {
            SmartSearchSnapshot(query = settledQuery)
        } else {
            withContext(Dispatchers.Default) {
                SmartSearchSnapshot(
                    query = settledQuery,
                    projection = boundedSmartSearchProjections(preparedIndex, settledQuery),
                )
            }
        }
    }
    val searchSnapshotCurrent =
        query == settledQuery && searchSnapshot.query == settledQuery
    val results = if (searchSnapshotCurrent) {
        searchSnapshot.projection.resultsFor(selectedFilter.contentType)
    } else {
        emptyList()
    }
    val filterCounts = remember(searchSnapshotCurrent, searchSnapshot) {
        if (searchSnapshotCurrent) {
            SmartSearchFilter.entries.associateWith { filter ->
                searchSnapshot.projection.countFor(filter.contentType)
            }
        } else {
            emptyMap()
        }
    }
    val displayResults = remember(results) {
        orderMixedContentVodFirst(results) { it.type }
    }
    // Idle history is the complete active-profile history regardless of the previous results
    // filter; filter tabs are hidden while the query is blank, so no invisible filter may drop
    // history rows.
    val displayRecentEntries = remember(recentEntries) {
        orderMixedContentVodFirst(recentEntries) { it.contentType }
    }
    val searchPending = query.length >= SMART_SEARCH_MIN_QUERY_LENGTH &&
        (searchIndex == null ||
            settledQuery != query ||
            searchSnapshot.query != settledQuery)
    val relevantCatalogLoading = selectedFilter.contentType
        ?.let { it in state.loadingTypes }
        ?: state.loadingTypes.isNotEmpty()
    val loadingCatalogs = query.length >= SMART_SEARCH_MIN_QUERY_LENGTH &&
        relevantCatalogLoading && results.isEmpty()
    val imeVisible = !isTv && WindowInsets.isImeVisible

    val searchFieldRequester = remember { FocusRequester() }
    val headerFocusRequester = remember { FocusRequester() }
    val firstResultRequester = remember { FocusRequester() }
    val firstRecentRequester = remember { FocusRequester() }
    val filterRequesters = remember {
        SmartSearchFilter.entries.associateWith { FocusRequester() }
    }
    // Exact return target from the persistent V6 shell header (active search field, filter,
    // result, history row or microphone) replaces the retired Search-only rail refs.
    var contentReturnRequester by remember(activeProfileId) {
        mutableStateOf<FocusRequester?>(null)
    }

    LaunchedEffect(isTv, activeProfileId, initialFocusAcquired) {
        if (!isTv || initialFocusAcquired) return@LaunchedEffect
        repeat(TV_INITIAL_SEARCH_FOCUS_ATTEMPTS) { attempt ->
            delay(if (attempt == 0) TV_INITIAL_SEARCH_FOCUS_DELAY_MS else TV_INITIAL_SEARCH_FOCUS_RETRY_MS)
            if (!initialFocusAcquired) {
                runCatching { searchFieldRequester.requestFocus() }
            }
        }
    }

    val recordAndOpen: (ContentItem) -> Unit = { item ->
        historyStore.record(item)
        historyRevision++
        onOpen(item)
    }
    val openRecent: (ProfileContentSearchHistoryEntry) -> Unit = { entry ->
        val resolved = state.catalogs[entry.contentType]
            ?.items
            ?.firstOrNull { it.id == entry.contentId }
        if (resolved != null) {
            historyStore.record(resolved)
            historyRevision++
            onOpen(resolved)
        } else {
            onSearch(entry.title)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(v6.canvas),
    ) {
        // Astra V6 persistent shell: one shared header owns navigation and utilities on every
        // family; the old Search-only rail is retired from V6 presentation.
        HorizonV6ShellHeader(
            selected = MainDestination.SEARCH,
            downloadsEnabled = state.operations.features.downloadsEnabled,
            unreadNotificationCount = state.unreadNotificationCount,
            onSelect = onSelectDestination,
            onSwitchProfile = onSwitchProfile,
            onOpenNotifications = { onOpenNotifications?.invoke() },
            onRefresh = onRefresh,
            destinationFocusRequesters = mapOf(
                MainDestination.SEARCH to headerFocusRequester,
            ),
            onHeaderFocused = {},
            downFocusRequester = contentReturnRequester ?: searchFieldRequester,
        )
        SmartSearchContent(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(if (isTv) Modifier else Modifier.imePadding()),
            state = state,
            isTv = isTv,
            recentEntries = displayRecentEntries,
            results = displayResults,
            selectedFilter = selectedFilter,
            filterCounts = filterCounts,
            filterRequesters = filterRequesters,
            searchPending = searchPending,
            loadingCatalogs = loadingCatalogs,
            imeVisible = imeVisible,
            onRefresh = onRefresh,
            navigationMemory = navigationMemory,
            searchFieldRequester = searchFieldRequester,
            headerFocusRequester = headerFocusRequester,
            firstResultRequester = firstResultRequester,
            firstRecentRequester = firstRecentRequester,
            favorites = favoriteSnapshot,
            onSearch = onSearch,
            onSearchFieldFocusChanged = { focused ->
                if (focused) {
                    onInitialFocusAcquired()
                    contentReturnRequester = searchFieldRequester
                }
            },
            onContentFocusTargetChanged = { requester ->
                contentReturnRequester = requester
            },
            onFilterSelected = { filter ->
                selectedFilter = filter
                navigationMemory.save(
                    destination = MainDestination.SEARCH,
                    itemKey = "",
                    itemIndex = 0,
                    rowKey = filter.name,
                )
            },
            onOpenResult = recordAndOpen,
            onOpenRecent = openRecent,
            onRemoveRecent = { entry ->
                historyStore.remove(entry.contentType, entry.contentId)
                historyRevision++
            },
            onClearRecent = {
                historyStore.clear()
                historyRevision++
            },
            onToggleFavorite = onToggleFavorite,
        )
        if (!imeVisible) {
            Spacer(
                Modifier
                    .navigationBarsPadding()
                    .height(
                        stableMobileNavigationReservedHeight(
                            windowWidthDp = adaptiveUi.screenWidthDp,
                            downloadsEnabled = state.operations.features.downloadsEnabled,
                        ),
                    ),
            )
        }
    }
}

@Composable
private fun AstraTvSearchEmptyState(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = Color(0xFFE6C352),
            modifier = Modifier.size((unit * 2.36f).dp),
        )
        Spacer(Modifier.height((unit * .65f).dp))
        Text(
            text = text,
            color = colors.text,
            fontSize = (unit * 1.27f).sp,
            lineHeight = (unit * 1.27f * 1.5f).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AstraTvCountedTextTabs(
    selected: SmartSearchFilter,
    counts: Map<SmartSearchFilter, Int>,
    requesters: Map<SmartSearchFilter, FocusRequester>,
    searchFieldRequester: FocusRequester,
    downRequester: FocusRequester?,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    onSelect: (SmartSearchFilter) -> Unit,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    LazyRow(
        modifier = Modifier.fillMaxWidth().focusGroup(),
        horizontalArrangement = Arrangement.spacedBy((unit * 1.5f).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(SmartSearchFilter.entries, key = SmartSearchFilter::name) { filter ->
            val active = selected == filter
            val index = SmartSearchFilter.entries.indexOf(filter)
            val requester = requesters.getValue(filter)
            val leftNeighbor = SmartSearchFilter.entries.getOrNull(index + 1)
            val rightNeighbor = SmartSearchFilter.entries.getOrNull(index - 1)
            var focused by remember(filter) { mutableStateOf(false) }
            val shape = RoundedCornerShape((unit * .65f).dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (focused) v6.focusFill else Color.Transparent)
                    .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = true)
                    .focusRequester(requester)
                    .focusProperties {
                        up = searchFieldRequester
                        down = downRequester ?: FocusRequester.Cancel
                        left = leftNeighbor?.let(requesters::getValue) ?: FocusRequester.Cancel
                        right = rightNeighbor?.let(requesters::getValue) ?: FocusRequester.Cancel
                    }
                    .onFocusChanged { state ->
                        focused = state.isFocused
                        if (state.isFocused) onContentFocusTargetChanged(requester)
                    }
                    .semantics {
                        this.selected = active
                        contentDescription = "${filter.label} ${counts[filter] ?: 0}"
                    }
                    .clickable(role = Role.Tab, onClick = { onSelect(filter) })
                    .drawWithContent {
                        drawContent()
                        if (active) {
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
                    color = if (active) Color(0xFFE6C352) else Color(0xFFC0BAAE),
                    fontSize = (unit * 1f).sp,
                    lineHeight = (unit * 1.6f).sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(
                        start = (unit * .57f).dp,
                        end = (unit * .57f).dp,
                        top = (unit * .62f).dp,
                        bottom = (unit * .75f).dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AstraTvClearHistoryButton(
    requester: FocusRequester,
    searchFieldRequester: FocusRequester,
    downRequester: FocusRequester?,
    onFocused: () -> Unit,
    onClick: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(v6.utility)
            .border(1.dp, v6.rule, shape)
            .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = true)
            .focusRequester(requester)
            .focusProperties {
                up = searchFieldRequester
                down = downRequester ?: FocusRequester.Cancel
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics(mergeDescendants = true) { contentDescription = "مسح السجل" }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = (unit * 1.4f).dp, vertical = (unit * .64f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((unit * .65f).dp),
    ) {
        Text(
            text = "مسح السجل",
            color = colors.text,
            fontSize = (unit * 1f).sp,
            lineHeight = (unit * 1.7f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
        Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = colors.text,
            modifier = Modifier.size((unit * 1.1f).dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AstraTvSmartSearchContent(
    modifier: Modifier,
    state: HulkUiState,
    isTv: Boolean,
    recentEntries: List<ProfileContentSearchHistoryEntry>,
    results: List<ContentItem>,
    selectedFilter: SmartSearchFilter,
    filterCounts: Map<SmartSearchFilter, Int>,
    filterRequesters: Map<SmartSearchFilter, FocusRequester>,
    searchPending: Boolean,
    loadingCatalogs: Boolean,
    onRefresh: () -> Unit,
    navigationMemory: NavigationMemoryStore,
    searchFieldRequester: FocusRequester,
    headerFocusRequester: FocusRequester,
    firstResultRequester: FocusRequester,
    firstRecentRequester: FocusRequester,
    favorites: CatalogFavoriteSnapshot,
    onSearch: (String) -> Unit,
    onSearchFieldFocusChanged: (Boolean) -> Unit,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    onFilterSelected: (SmartSearchFilter) -> Unit,
    onOpenResult: (ContentItem) -> Unit,
    onOpenRecent: (ProfileContentSearchHistoryEntry) -> Unit,
    onRemoveRecent: (ProfileContentSearchHistoryEntry) -> Unit,
    onClearRecent: () -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val phoneWidth = adaptiveUi.screenWidthDp < 600
    val horizontalPadDp = if (phoneWidth) unit * 1.27f else unit * 3.25f
    val networkUsable by rememberUsableNetworkState()
    val errorMessage = state.errorMessage
    val offline = errorMessage != null && !networkUsable
    val retryRequester = remember { FocusRequester() }
    val query = state.searchQuery
    val queryEligible = query.trim().length >= SMART_SEARCH_MIN_QUERY_LENGTH
    val selectedFilterRequester = filterRequesters.getValue(selectedFilter)
    var tvEditing by remember { mutableStateOf(false) }
    val clearAllRequester = remember { FocusRequester() }
    val historyKeys = remember(recentEntries) { recentEntries.map { it.stableKey } }
    val historyRequesters = remember(historyKeys, firstRecentRequester) {
        historyKeys.mapIndexed { index, _ ->
            if (index == 0) firstRecentRequester else FocusRequester()
        }
    }
    val historyDeleteRequesters = remember(historyKeys) {
        historyKeys.map { FocusRequester() }
    }
    val rememberedSearchPosition = navigationMemory.position(MainDestination.SEARCH)
    val rememberedItemKey = rememberedSearchPosition.itemKey
    val rememberedViewportIndex = rememberedSearchPosition.viewportItemIndex
    val rememberedViewportOffset = rememberedSearchPosition.viewportItemScrollOffset
    val restoreKey = remember(rememberedItemKey, recentEntries) {
        rememberedItemKey.takeIf { key ->
            key.isNotBlank() && recentEntries.any { "history:${it.stableKey}" == key }
        }
    }
    val resultRestoreKey = remember(rememberedItemKey, results) {
        rememberedItemKey.takeIf { key ->
            key.isNotBlank() && results.any { "result:${it.type}:${it.id}" == key }
        }
    }
    var focusedHistoryKey by remember { mutableStateOf<String?>(null) }
    var focusedHistoryIndex by remember { mutableIntStateOf(-1) }
    val previousHistoryKeys = remember { mutableStateOf(historyKeys) }
    LaunchedEffect(historyKeys) {
        val previous = previousHistoryKeys.value
        previousHistoryKeys.value = historyKeys
        val removedKey = focusedHistoryKey
        val wasRemoval = removedKey != null && removedKey in previous && removedKey !in historyKeys
        if (!wasRemoval) return@LaunchedEffect
        withFrameNanos { }
        if (historyKeys.isEmpty()) {
            focusedHistoryKey = null
            focusedHistoryIndex = -1
            runCatching { searchFieldRequester.requestFocus() }
        } else {
            val oldIndex = previous.indexOf(removedKey).coerceAtLeast(0)
            val nextIndex = oldIndex.coerceIn(0, historyKeys.lastIndex)
            runCatching { historyRequesters.getOrNull(nextIndex)?.requestFocus() }
            focusedHistoryKey = historyKeys[nextIndex]
            focusedHistoryIndex = nextIndex
        }
    }
    LaunchedEffect(restoreKey, historyKeys) {
        if (restoreKey == null || tvEditing || focusedHistoryKey != null) return@LaunchedEffect
        val index = historyKeys.indexOf(restoreKey.removePrefix("history:"))
        if (index < 0) return@LaunchedEffect
        withFrameNanos { }
        runCatching { historyRequesters.getOrNull(index)?.requestFocus() }
    }
    val totalMatches = filterCounts[SmartSearchFilter.ALL] ?: results.size
    val hasVisibleTabs = queryEligible && totalMatches > 0 && !searchPending
    val firstFilterRequester = if (queryEligible) selectedFilterRequester else null

    Column(
        modifier = modifier
            .background(colors.background)
            .padding(horizontal = horizontalPadDp.dp, vertical = (unit * .5f).dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = (unit * 3.5f).dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "البحث",
                color = colors.text,
                fontSize = (unit * 1.72f).sp,
                lineHeight = (unit * 1.72f * 1.5f).sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height((unit * 1.2f).dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            SmartSearchInput(
                value = query,
                onValueChange = onSearch,
                isTv = true,
                editing = tvEditing,
                onEditingChange = { tvEditing = it },
                hasResults = results.isNotEmpty(),
                hasRecent = query.isBlank() && recentEntries.isNotEmpty(),
                searchFieldRequester = searchFieldRequester,
                headerFocusRequester = headerFocusRequester,
                firstFilterRequester = firstFilterRequester,
                firstResultRequester = firstResultRequester,
                firstRecentRequester = firstRecentRequester,
                onFocusStateChanged = onSearchFieldFocusChanged,
                onContentFocusTargetChanged = onContentFocusTargetChanged,
                modifier = if (phoneWidth) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .widthIn(max = (unit * 53f).dp)
                        .fillMaxWidth()
                },
            )
        }
        Spacer(Modifier.height((unit * 2.3f).dp))

        when {
            !queryEligible && query.isBlank() -> {
                if (recentEntries.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (unit * 3.5f).dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "عمليات البحث الاخيرة",
                            color = colors.text,
                            fontSize = (unit * 1.72f).sp,
                            lineHeight = (unit * 1.72f * 1.5f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f),
                        )
                        AstraTvClearHistoryButton(
                            requester = clearAllRequester,
                            searchFieldRequester = searchFieldRequester,
                            downRequester = historyRequesters.firstOrNull(),
                            onFocused = { onContentFocusTargetChanged(clearAllRequester) },
                            onClick = onClearRecent,
                        )
                    }
                    Spacer(Modifier.height((unit * 1.2f).dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = (unit * 47f).dp)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            recentEntries.forEachIndexed { index, entry ->
                                val rowRequester = historyRequesters[index]
                                val deleteRequester = historyDeleteRequesters[index]
                                val upMain = if (index > 0) {
                                    historyRequesters[index - 1]
                                } else {
                                    searchFieldRequester
                                }
                                val downMain = if (index < recentEntries.lastIndex) {
                                    historyRequesters[index + 1]
                                } else {
                                    FocusRequester.Cancel
                                }
                                val upDelete = if (index > 0) {
                                    historyDeleteRequesters[index - 1]
                                } else {
                                    clearAllRequester
                                }
                                val downDelete = if (index < recentEntries.lastIndex) {
                                    historyDeleteRequesters[index + 1]
                                } else {
                                    FocusRequester.Cancel
                                }
                                val key = "history:${entry.stableKey}"
                                var mainFocused by remember(entry.stableKey) { mutableStateOf(false) }
                                var deleteFocused by remember(entry.stableKey) { mutableStateOf(false) }
                                val rowShape = RoundedCornerShape((unit * .6f).dp)
                                Column(Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = (unit * .56f).dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy((unit * .85f).dp),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = (unit * 3.2f).dp)
                                                .clip(rowShape)
                                                .v6FocusEdge(
                                                    shape = rowShape,
                                                    visible = mainFocused,
                                                    unitDp = unit,
                                                    isTelevision = true,
                                                )
                                                .focusRequester(rowRequester)
                                                .focusProperties {
                                                    up = upMain
                                                    down = downMain
                                                    left = deleteRequester
                                                    right = FocusRequester.Cancel
                                                }
                                                .onFocusChanged { focusState ->
                                                    mainFocused = focusState.isFocused
                                                    if (focusState.isFocused) {
                                                        focusedHistoryKey = entry.stableKey
                                                        focusedHistoryIndex = index
                                                        onContentFocusTargetChanged(rowRequester)
                                                        navigationMemory.save(
                                                            destination = MainDestination.SEARCH,
                                                            itemKey = key,
                                                            itemIndex = index,
                                                            rowKey = selectedFilter.name,
                                                        )
                                                    }
                                                }
                                                .semantics(mergeDescendants = true) {
                                                    contentDescription = v6DisplayTitle(entry.title)
                                                }
                                                .clickable(role = Role.Button) { onOpenRecent(entry) }
                                                .padding(horizontal = (unit * .4f).dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy((unit * .85f).dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = Color(0xFFDFDACE),
                                                modifier = Modifier.size((unit * 1.47f).dp),
                                            )
                                            Text(
                                                text = v6DisplayTitle(entry.title),
                                                color = colors.text,
                                                fontSize = (unit * 1.15f).sp,
                                                lineHeight = (unit * 1.15f * 1.6f).sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Start,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size((unit * 2.95f).dp)
                                                .clip(CircleShape)
                                                .v6FocusEdge(
                                                    shape = CircleShape,
                                                    visible = deleteFocused,
                                                    unitDp = unit,
                                                    isTelevision = true,
                                                )
                                                .focusRequester(deleteRequester)
                                                .focusProperties {
                                                    up = upDelete
                                                    down = downDelete
                                                    left = FocusRequester.Cancel
                                                    right = rowRequester
                                                }
                                                .onFocusChanged { focusState ->
                                                    deleteFocused = focusState.isFocused
                                                    if (focusState.isFocused) {
                                                        focusedHistoryKey = entry.stableKey
                                                        focusedHistoryIndex = index
                                                        onContentFocusTargetChanged(deleteRequester)
                                                        navigationMemory.save(
                                                            destination = MainDestination.SEARCH,
                                                            itemKey = key,
                                                            itemIndex = index,
                                                            rowKey = selectedFilter.name,
                                                        )
                                                    }
                                                }
                                                .semantics(mergeDescendants = true) {
                                                    contentDescription = "ازالة"
                                                }
                                                .clickable(role = Role.Button) { onRemoveRecent(entry) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = Color(0xFFC0BAAE),
                                                modifier = Modifier.size((unit * 1.2f).dp),
                                            )
                                        }
                                    }
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(v6.rule),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    AstraTvSearchEmptyState(
                        text = "ابدا بكتابة اسم المحتوى",
                        modifier = Modifier.padding(top = (unit * 4f).dp),
                    )
                }
            }

            !queryEligible -> {
                AstraTvSearchEmptyState(
                    text = "اكتب حرفين على الاقل",
                    modifier = Modifier.padding(top = (unit * 4f).dp),
                )
            }

            searchPending || (loadingCatalogs && results.isEmpty()) -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = (unit * 4f).dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LoadingRing()
                    Spacer(Modifier.height((unit * .7f).dp))
                    Text(
                        text = "جاري البحث",
                        color = colors.text,
                        fontSize = (unit * 1.27f).sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            errorMessage != null && results.isEmpty() -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    MoviesOfflineEmptyState(
                        onRetry = onRefresh,
                        title = if (offline) {
                            "لا يوجد اتصال بالانترنت ، تحقق من اتصالك وحاول مرة اخرى"
                        } else {
                            "تعذر تحميل المحتوى ، حاول مرة اخرى"
                        },
                        body = null,
                        networkFailure = offline,
                        retryRequester = retryRequester,
                    )
                }
            }

            !hasVisibleTabs -> {
                AstraTvSearchEmptyState(
                    text = "لا توجد نتائج لهذا البحث",
                    modifier = Modifier.padding(top = (unit * 4f).dp),
                )
            }

            else -> {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = (unit * .52f).dp),
                ) {
                    AstraTvCountedTextTabs(
                        selected = selectedFilter,
                        counts = filterCounts,
                        requesters = filterRequesters,
                        searchFieldRequester = searchFieldRequester,
                        downRequester = if (results.isNotEmpty()) firstResultRequester else null,
                        onContentFocusTargetChanged = onContentFocusTargetChanged,
                        onSelect = onFilterSelected,
                    )
                }
                Spacer(Modifier.height((unit * 1f).dp))
                if (results.isEmpty()) {
                    AstraTvSearchEmptyState(
                        text = "لا توجد نتائج هنا",
                        modifier = Modifier.padding(top = (unit * 2f).dp),
                    )
                } else {
                    SmartSearchCatalogGrid(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        rows = results.map { SmartSearchGridRow.Result(it) },
                        isTv = isTv,
                        editing = false,
                        restoreKey = resultRestoreKey,
                        restoreViewportIndex = rememberedViewportIndex,
                        restoreViewportOffset = rememberedViewportOffset,
                        firstItemRequester = firstResultRequester,
                        onFocusedRow = { index, key, viewportIndex, viewportOffset ->
                            navigationMemory.save(
                                destination = MainDestination.SEARCH,
                                itemKey = key,
                                itemIndex = index,
                                rowKey = selectedFilter.name,
                                viewportItemIndex = viewportIndex,
                                viewportItemScrollOffset = viewportOffset,
                            )
                        },
                        onMoveUpFromFirstRow = {
                            runCatching { selectedFilterRequester.requestFocus() }.getOrDefault(false)
                        },
                        onContentFocusTargetChanged = onContentFocusTargetChanged,
                        onOpenRow = { row ->
                            (row as? SmartSearchGridRow.Result)?.let { onOpenResult(it.item) }
                        },
                        onDeleteRow = null,
                        favorites = favorites,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartSearchContent(
    modifier: Modifier,
    state: HulkUiState,
    isTv: Boolean,
    recentEntries: List<ProfileContentSearchHistoryEntry>,
    results: List<ContentItem>,
    selectedFilter: SmartSearchFilter,
    filterCounts: Map<SmartSearchFilter, Int>,
    filterRequesters: Map<SmartSearchFilter, FocusRequester>,
    searchPending: Boolean,
    loadingCatalogs: Boolean,
    imeVisible: Boolean,
    onRefresh: () -> Unit,
    navigationMemory: NavigationMemoryStore,
    searchFieldRequester: FocusRequester,
    headerFocusRequester: FocusRequester,
    firstResultRequester: FocusRequester,
    firstRecentRequester: FocusRequester,
    favorites: CatalogFavoriteSnapshot,
    onSearch: (String) -> Unit,
    onSearchFieldFocusChanged: (Boolean) -> Unit,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    onFilterSelected: (SmartSearchFilter) -> Unit,
    onOpenResult: (ContentItem) -> Unit,
    onOpenRecent: (ProfileContentSearchHistoryEntry) -> Unit,
    onRemoveRecent: (ProfileContentSearchHistoryEntry) -> Unit,
    onClearRecent: () -> Unit,
    onToggleFavorite: (ContentItem) -> Unit,
) {
    run {
        AstraTvSmartSearchContent(
            modifier = modifier,
            state = state,
            isTv = isTv,
            recentEntries = recentEntries,
            results = results,
            selectedFilter = selectedFilter,
            filterCounts = filterCounts,
            filterRequesters = filterRequesters,
            searchPending = searchPending,
            loadingCatalogs = loadingCatalogs,
            onRefresh = onRefresh,
            navigationMemory = navigationMemory,
            searchFieldRequester = searchFieldRequester,
            headerFocusRequester = headerFocusRequester,
            firstResultRequester = firstResultRequester,
            firstRecentRequester = firstRecentRequester,
            favorites = favorites,
            onSearch = onSearch,
            onSearchFieldFocusChanged = onSearchFieldFocusChanged,
            onContentFocusTargetChanged = onContentFocusTargetChanged,
            onFilterSelected = onFilterSelected,
            onOpenResult = onOpenResult,
            onOpenRecent = onOpenRecent,
            onRemoveRecent = onRemoveRecent,
            onClearRecent = onClearRecent,
            onToggleFavorite = onToggleFavorite,
        )
        return
    }
    val colors = v6SurfaceColors()
    val adaptiveUi = LocalAdaptiveUi.current
    val screenWidth = adaptiveUi.screenWidthDp
    val screenHeight = adaptiveUi.screenHeightDp
    val compactHeight = !isTv && screenHeight < 600
    val compactContent = compactHeight || imeVisible
    val tvSafeInsets = remember(screenWidth, screenHeight) {
        tvPageSafeInsets(
            screenWidthDp = screenWidth,
            screenHeightDp = screenHeight,
        )
    }
    // R02: one symmetric outer margin shared with Home/Movies/Series/Favorites, respecting safe
    // bounds instead of the old asymmetric 14dp/inset mix.
    val tvMarginDp = remember(screenWidth, screenHeight) {
        maxOf(TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP, tvSafeInsets.horizontalDp)
    }
    val selectedFilterRequester = filterRequesters.getValue(selectedFilter)
    val networkUsable by rememberUsableNetworkState()
    val errorMessage = state.errorMessage
    val offline = errorMessage != null && !networkUsable
    val retryRequester = remember { FocusRequester() }
    val query = state.searchQuery
    val queryEligible = query.trim().length >= SMART_SEARCH_MIN_QUERY_LENGTH
    val gridRows = remember(queryEligible, results, recentEntries, state.catalogs) {
        if (queryEligible) {
            results.map { SmartSearchGridRow.Result(it) }
        } else {
            recentEntries.map { entry ->
                SmartSearchGridRow.History(
                    entry = entry,
                    resolved = state.catalogs[entry.contentType]
                        ?.items
                        ?.firstOrNull { it.id == entry.contentId },
                )
            }
        }
    }
    val count = if (queryEligible) results.size else recentEntries.size
    val countUnit = if (queryEligible) "نتيجة" else "عنصر"
    val firstGridRequester = if (queryEligible) firstResultRequester else firstRecentRequester
    val firstContentRequester = when {
        gridRows.isNotEmpty() -> firstGridRequester
        errorMessage != null -> retryRequester
        else -> null
    }
    val hasRemovableHistory = recentEntries.isNotEmpty()
    // Restore the remembered card only while it still belongs to the current projection.
    val rememberedSearchPosition = navigationMemory.position(MainDestination.SEARCH)
    val rememberedItemKey = rememberedSearchPosition.itemKey
    val rememberedViewportIndex = rememberedSearchPosition.viewportItemIndex
    val rememberedViewportOffset = rememberedSearchPosition.viewportItemScrollOffset
    val restoreKey = remember(rememberedItemKey, gridRows) {
        rememberedItemKey.takeIf { key -> key.isNotBlank() && gridRows.any { it.key == key } }
    }
    // The one TV editing owner for the query field. While it is active, projection changes are
    // editing input, not content navigation: they must not move focus to filters, cards or a
    // restored row. Only the explicit IME Search/Done action, Back, intentional navigation or
    // the existing lifecycle exit ends editing.
    var tvEditing by remember { mutableStateOf(false) }
    // When the whole projection disappears (for example the last history deletion), focus returns
    // to the always-attached selected filter, which stays composed through the content change.
    var previouslyHadRows by remember { mutableStateOf(gridRows.isNotEmpty()) }
    val tvEditingNow = rememberUpdatedState(tvEditing)
    LaunchedEffect(gridRows.isNotEmpty(), selectedFilter, errorMessage) {
        val hasRows = gridRows.isNotEmpty()
        if (previouslyHadRows && !hasRows && isTv) {
            withFrameNanos { }
            // Recheck input ownership after the frame suspension: an active editing session owns
            // the focus and keeps it even while the projection is temporarily empty.
            if (!tvEditingNow.value) moveFocusTo(selectedFilterRequester)
        }
        previouslyHadRows = hasRows
    }

    Column(
        modifier = modifier
            .background(colors.background)
            .then(
                if (isTv) {
                    Modifier.padding(horizontal = tvMarginDp.dp)
                } else {
                    Modifier.padding(horizontal = MOBILE_SECTION_HORIZONTAL_PADDING)
                },
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTv) {
                        Modifier.padding(top = tvSafeInsets.verticalDp.dp)
                    } else {
                        Modifier
                    },
                ),
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val stackToolbar = !isTv && maxWidth < SEARCH_TOOLBAR_STACK_WIDTH_DP.dp
                if (isTv) {
                    // R02 TV Search header: «البحث» and the result count form one coherent group,
                    // and the search field expands across the remaining safe content width.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "البحث",
                                color = colors.text,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = v6BidiIsolate("$count $countUnit"),
                                color = colors.textMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        SmartSearchInput(
                            value = query,
                            onValueChange = onSearch,
                            isTv = isTv,
                            editing = isTv && tvEditing,
                            onEditingChange = { tvEditing = it },
                            hasResults = results.isNotEmpty(),
                            hasRecent = query.isBlank() && recentEntries.isNotEmpty(),
                            searchFieldRequester = searchFieldRequester,
                            headerFocusRequester = headerFocusRequester,
                            firstFilterRequester = selectedFilterRequester,
                            firstResultRequester = firstResultRequester,
                            firstRecentRequester = firstRecentRequester,
                            onFocusStateChanged = onSearchFieldFocusChanged,
                            onContentFocusTargetChanged = onContentFocusTargetChanged,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else if (stackToolbar) {
                    Column(Modifier.fillMaxWidth()) {
                        SmartSearchToolbarTitle(
                            title = "البحث",
                            count = count,
                            countUnit = countUnit,
                            isTv = isTv,
                        )
                        Spacer(Modifier.height(if (compactContent) 6.dp else 8.dp))
                        SmartSearchInput(
                            value = query,
                            onValueChange = onSearch,
                            isTv = isTv,
                            editing = false,
                            onEditingChange = { tvEditing = it },
                            hasResults = results.isNotEmpty(),
                            hasRecent = query.isBlank() && recentEntries.isNotEmpty(),
                            searchFieldRequester = searchFieldRequester,
                            headerFocusRequester = headerFocusRequester,
                            firstFilterRequester = null,
                            firstResultRequester = firstResultRequester,
                            firstRecentRequester = firstRecentRequester,
                            onFocusStateChanged = onSearchFieldFocusChanged,
                            onContentFocusTargetChanged = onContentFocusTargetChanged,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp),
                    ) {
                        SmartSearchToolbarTitle(
                            title = "البحث",
                            count = count,
                            countUnit = countUnit,
                            isTv = isTv,
                        )
                        SmartSearchInput(
                            value = query,
                            onValueChange = onSearch,
                            isTv = isTv,
                            editing = false,
                            onEditingChange = { tvEditing = it },
                            hasResults = results.isNotEmpty(),
                            hasRecent = query.isBlank() && recentEntries.isNotEmpty(),
                            searchFieldRequester = searchFieldRequester,
                            headerFocusRequester = headerFocusRequester,
                            firstFilterRequester = null,
                            firstResultRequester = firstResultRequester,
                            firstRecentRequester = firstRecentRequester,
                            onFocusStateChanged = onSearchFieldFocusChanged,
                            onContentFocusTargetChanged = onContentFocusTargetChanged,
                            modifier = Modifier.weight(1f).widthIn(max = 630.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(if (compactContent) 4.dp else 4.dp))
            val clearAllRequester = remember { FocusRequester() }
            val lastFilterRequester = filterRequesters.getValue(SmartSearchFilter.entries.last())
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    SmartSearchFilterBar(
                        selected = selectedFilter,
                        isTv = isTv,
                        requesters = filterRequesters,
                        searchFieldRequester = searchFieldRequester,
                        downRequester = firstContentRequester,
                        leftEdgeRequester = if (hasRemovableHistory) clearAllRequester else null,
                        onContentFocusTargetChanged = onContentFocusTargetChanged,
                        onSelect = onFilterSelected,
                    )
                }
                if (hasRemovableHistory) {
                    Spacer(Modifier.width(8.dp))
                    FocusButton(
                        text = "مسح الكل",
                        onClick = onClearRecent,
                        leadingIcon = Icons.Rounded.DeleteOutline,
                        compact = true,
                        outlined = true,
                        scaleOnFocus = false,
                        v6Style = true,
                        textSizeSp = 11,
                        horizontalPaddingDp = 10.dp,
                        verticalPaddingDp = 5.dp,
                        modifier = Modifier
                            .heightIn(min = 34.dp)
                            .focusRequester(clearAllRequester)
                            .onFocusChanged { focusState ->
                                if (isTv && focusState.isFocused) {
                                    onContentFocusTargetChanged(clearAllRequester)
                                }
                            }
                            .focusProperties {
                                if (isTv) {
                                    up = selectedFilterRequester
                                    down = firstContentRequester ?: FocusRequester.Cancel
                                    right = lastFilterRequester
                                    left = FocusRequester.Cancel
                                }
                            }
                            .onPreviewKeyEvent { event ->
                                if (!isTv || event.type != KeyEventType.KeyDown) {
                                    false
                                } else {
                                    when (event.key) {
                                        Key.DirectionUp -> moveFocusTo(selectedFilterRequester)
                                        Key.DirectionDown -> {
                                            firstContentRequester?.let { moveFocusTo(it) } ?: true
                                        }
                                        Key.DirectionRight -> moveFocusTo(lastFilterRequester)
                                        Key.DirectionLeft -> true
                                        else -> false
                                    }
                                }
                            },
                    )
                }
            }
        }

        when {
            state.searchQuery.isBlank() && gridRows.isNotEmpty() -> {
                SmartSearchCatalogGrid(
                    modifier = Modifier.weight(1f),
                    rows = gridRows,
                    isTv = isTv,
                    editing = isTv && tvEditing,
                    restoreKey = restoreKey,
                    restoreViewportIndex = rememberedViewportIndex,
                    restoreViewportOffset = rememberedViewportOffset,
                    firstItemRequester = firstGridRequester,
                    onFocusedRow = { index, key, viewportIndex, viewportOffset ->
                        navigationMemory.save(
                            destination = MainDestination.SEARCH,
                            itemKey = key,
                            itemIndex = index,
                            rowKey = selectedFilter.name,
                            viewportItemIndex = viewportIndex,
                            viewportItemScrollOffset = viewportOffset,
                        )
                    },
                    onMoveUpFromFirstRow = { moveFocusTo(selectedFilterRequester) },
                    onContentFocusTargetChanged = onContentFocusTargetChanged,
                    onOpenRow = { row ->
                        when (row) {
                            is SmartSearchGridRow.Result -> onOpenResult(row.item)
                            is SmartSearchGridRow.History -> onOpenRecent(row.entry)
                        }
                    },
                    onDeleteRow = { row -> onRemoveRecent(row.entry) },
                    favorites = favorites,
                    onToggleFavorite = onToggleFavorite,
                )
            }

            state.searchQuery.isBlank() -> {
                SmartSearchStateNotice(
                    modifier = Modifier.weight(1f),
                    isTv = isTv,
                    title = "ابدا البحث",
                    subtitle = "اكتب اسم فلم او مسلسل او قناة",
                )
            }

            !queryEligible -> {
                SmartSearchStateNotice(
                    modifier = Modifier.weight(1f),
                    isTv = isTv,
                    title = "اكتب حرفين على الاقل",
                    subtitle = "تظهر النتائج مباشرة بعد كتابة حرفين",
                )
            }

            results.isNotEmpty() -> {
                Column(Modifier.weight(1f).fillMaxWidth()) {
                    if (errorMessage != null) {
                        MoviesErrorNotice(
                            title = if (offline) "لا يوجد اتصال بالانترنت" else "تعذر تحميل المحتوى",
                            body = if (offline) "تحقق من اتصالك وحاول مرة اخرى" else "حاول مرة اخرى",
                            onRetry = onRefresh,
                            isTv = isTv,
                            networkFailure = offline,
                            retryRequester = retryRequester,
                            onRetryFocusChanged = { focused ->
                                if (isTv && focused) onContentFocusTargetChanged(retryRequester)
                            },
                            onRetryUp = if (isTv) {
                                { moveFocusTo(selectedFilterRequester) }
                            } else {
                                null
                            },
                            onRetryDown = if (isTv) {
                                { moveFocusTo(firstGridRequester) }
                            } else {
                                null
                            },
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    SmartSearchCatalogGrid(
                        modifier = Modifier.weight(1f),
                        rows = gridRows,
                        isTv = isTv,
                        editing = isTv && tvEditing,
                        restoreKey = restoreKey,
                        restoreViewportIndex = rememberedViewportIndex,
                        restoreViewportOffset = rememberedViewportOffset,
                        firstItemRequester = firstGridRequester,
                        onFocusedRow = { index, key, viewportIndex, viewportOffset ->
                            navigationMemory.save(
                                destination = MainDestination.SEARCH,
                                itemKey = key,
                                itemIndex = index,
                                rowKey = selectedFilter.name,
                                viewportItemIndex = viewportIndex,
                                viewportItemScrollOffset = viewportOffset,
                            )
                        },
                        onMoveUpFromFirstRow = { moveFocusTo(selectedFilterRequester) },
                        onContentFocusTargetChanged = onContentFocusTargetChanged,
                        onOpenRow = { row ->
                            (row as? SmartSearchGridRow.Result)?.let { onOpenResult(it.item) }
                        },
                        onDeleteRow = null,
                        favorites = favorites,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }

            searchPending -> {
                SmartSearchStateNotice(
                    modifier = Modifier.weight(1f),
                    isTv = isTv,
                    title = "جاري البحث",
                    subtitle = null,
                    loading = true,
                )
            }

            loadingCatalogs -> {
                SmartSearchStateNotice(
                    modifier = Modifier.weight(1f),
                    isTv = isTv,
                    title = "جاري تحميل المحتوى",
                    subtitle = null,
                    loading = true,
                )
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    MoviesOfflineEmptyState(
                        onRetry = onRefresh,
                        title = if (offline) {
                            "لا يوجد اتصال بالانترنت ، تحقق من اتصالك وحاول مرة اخرى"
                        } else {
                            "تعذر تحميل المحتوى ، حاول مرة اخرى"
                        },
                        body = null,
                        networkFailure = offline,
                        retryRequester = retryRequester,
                    )
                }
            }

            else -> {
                SmartSearchStateNotice(
                    modifier = Modifier.weight(1f),
                    isTv = isTv,
                    title = if (selectedFilter == SmartSearchFilter.ALL) {
                        "لا توجد نتائج مطابقة"
                    } else {
                        "لا توجد نتائج في ${selectedFilter.label}"
                    },
                    subtitle = "جرب اسما اخر او غير نوع المحتوى",
                )
            }
        }
    }
}

@Composable
private fun SmartSearchToolbarTitle(
    title: String,
    count: Int,
    countUnit: String,
    isTv: Boolean,
) {
    val colors = v6SurfaceColors()
    Column(Modifier.width(if (isTv) 185.dp else 105.dp)) {
        Text(
            text = title,
            color = colors.text,
            fontSize = if (isTv) 27.sp else MOBILE_SECTION_TITLE_SIZE,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "$count $countUnit",
            color = colors.textMuted,
            fontSize = if (isTv) 10.sp else MOBILE_SECTION_COUNT_SIZE,
        )
    }
}

@Composable
private fun SmartSearchStateNotice(
    modifier: Modifier,
    isTv: Boolean,
    title: String,
    subtitle: String?,
    loading: Boolean = false,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val shape = RoundedCornerShape((metrics.unitDp * 1.25f).coerceIn(12f, 20f).dp)
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isTv) 520.dp else 380.dp)
                .fillMaxWidth()
                .v6SheetSurface(shape)
                .padding(horizontal = 16.dp, vertical = if (isTv) 20.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (loading) {
                LoadingRing()
            } else {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = v6.action,
                    modifier = Modifier.size(if (isTv) 26.dp else 24.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                color = colors.text,
                fontWeight = FontWeight.Bold,
                fontSize = if (isTv) 15.sp else 14.sp,
                textAlign = TextAlign.Center,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    color = colors.textMuted,
                    fontSize = if (isTv) 11.sp else 10.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartSearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    isTv: Boolean,
    editing: Boolean,
    onEditingChange: (Boolean) -> Unit,
    hasResults: Boolean,
    hasRecent: Boolean,
    searchFieldRequester: FocusRequester,
    firstFilterRequester: FocusRequester?,
    firstResultRequester: FocusRequester,
    firstRecentRequester: FocusRequester,
    headerFocusRequester: FocusRequester?,
    onFocusStateChanged: (Boolean) -> Unit,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val windowInfo = LocalWindowInfo.current
    var backSequenceConsumed by remember { mutableStateOf(false) }
    val voiceSearchRequester = remember { FocusRequester() }
    // Immediate IME submission uses the synchronously captured final query even when the action
    // follows the last character before parent recomposition; duplicate actions in one editing
    // session are ignored. Temporary IME/window blur never ends editing or loses the query.
    val latestQuery = remember { mutableStateOf(value) }
    val submitGuard = remember { mutableStateOf(false) }
    LaunchedEffect(value) {
        if (latestQuery.value != value) latestQuery.value = value
    }
    LaunchedEffect(editing) {
        if (editing) submitGuard.value = false
    }

    val moveDown: () -> Boolean = {
        when {
            firstFilterRequester != null -> {
                keyboardController?.hide()
                runCatching { firstFilterRequester.requestFocus() }.getOrDefault(false)
            }
            hasResults -> {
                keyboardController?.hide()
                runCatching { firstResultRequester.requestFocus() }.getOrDefault(false)
            }
            hasRecent -> {
                keyboardController?.hide()
                runCatching { firstRecentRequester.requestFocus() }.getOrDefault(false)
            }
            else -> false
        }
    }
    val submitSearch: () -> Unit = submitSearch@{
        if (isTv && (!editing || submitGuard.value)) return@submitSearch
        if (isTv) submitGuard.value = true
        val currentQuery = latestQuery.value
        onValueChange(currentQuery)
        keyboardController?.hide()
        if (isTv) {
            // The explicit IME Search/Done transition ends editing once and hands the focus to
            // the first toolbar target without activating it.
            onEditingChange(false)
            moveDown()
        } else {
            focusManager.clearFocus(force = true)
        }
    }

    val tvModifier = if (isTv) {
        Modifier
            .focusRequester(searchFieldRequester)
            .focusProperties {
                firstFilterRequester?.let { down = it }
                up = headerFocusRequester ?: FocusRequester.Cancel
                left = voiceSearchRequester
                right = FocusRequester.Cancel
            }
            .onFocusChanged { state ->
                onFocusStateChanged(state.isFocused)
                // A transient platform/IME window blur is not intentional app navigation; only a
                // real focus transfer inside the focused app window ends the editing session.
                if (!state.isFocused && windowInfo.isWindowFocused && editing) {
                    onEditingChange(false)
                    keyboardController?.hide()
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.key == Key.Back && (backSequenceConsumed || editing)) {
                    // One Back owner: the first Back closes editing and keeps the query and the
                    // Search page; its matching KeyUp stays consumed even after recomposition so
                    // it can never escape into page navigation. Symmetric matching is handled
                    // when only the KeyUp is observed.
                    when (event.type) {
                        KeyEventType.KeyDown -> {
                            if (!backSequenceConsumed) {
                                backSequenceConsumed = true
                                onEditingChange(false)
                                keyboardController?.hide()
                            }
                            true
                        }
                        KeyEventType.KeyUp -> {
                            if (!backSequenceConsumed) {
                                onEditingChange(false)
                                keyboardController?.hide()
                            }
                            backSequenceConsumed = false
                            true
                        }
                        else -> true
                    }
                } else if (event.type != KeyEventType.KeyDown) {
                    false
                } else if (!editing && (event.key == Key.Enter || event.key == Key.DirectionCenter)) {
                    onEditingChange(true)
                    keyboardController?.show()
                    true
                } else if (!editing && event.key == Key.DirectionDown) {
                    moveDown()
                } else if (!editing && event.key == Key.DirectionUp) {
                    // Consume only when a real persistent-header focus target exists.
                    headerFocusRequester?.let {
                        runCatching { it.requestFocus() }.getOrDefault(false)
                    } ?: false
                } else if (!editing && event.key == Key.DirectionLeft) {
                    runCatching { voiceSearchRequester.requestFocus() }.getOrDefault(false)
                } else if (!editing && event.key == Key.DirectionRight) {
                    true
                } else {
                    false
                }
            }
    } else {
        Modifier.onFocusChanged { onFocusStateChanged(it.isFocused) }
    }

    val clearAction: (() -> Unit)? = if (value.isNotEmpty()) {
        {
            latestQuery.value = ""
            onValueChange("")
        }
    } else {
        null
    }
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((unit * .85f).dp),
    ) {
        Box(Modifier.weight(1f)) {
            HulkTextField(
                value = value,
                onValueChange = { updated ->
                    latestQuery.value = updated
                    onValueChange(updated)
                },
                label = "ابحث عن فيلم او مسلسل او قناة",
                modifier = Modifier.fillMaxWidth().then(tvModifier),
                readOnly = isTv && !editing,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { submitSearch() },
                    onDone = { submitSearch() },
                ),
                leadingIcon = Icons.Rounded.Search,
                leadingIconTint = v6.secondary,
                v6Style = true,
                denseV6 = true,
                onClear = clearAction,
                endActionSpace = 0.dp,
            )
        }
        InlineVoiceSearchAction(
            query = latestQuery.value,
            isTv = isTv,
            requester = voiceSearchRequester,
            searchFieldRequester = searchFieldRequester,
            downRequester = firstFilterRequester,
            modifier = Modifier,
            onFocused = { onContentFocusTargetChanged(voiceSearchRequester) },
        )
    }
}

@Composable
private fun SmartSearchFilterBar(
    selected: SmartSearchFilter,
    isTv: Boolean,
    requesters: Map<SmartSearchFilter, FocusRequester>,
    searchFieldRequester: FocusRequester,
    downRequester: FocusRequester?,
    leftEdgeRequester: FocusRequester?,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    onSelect: (SmartSearchFilter) -> Unit,
) {
    val itemMetrics = rememberLiveCategoryStripMetrics()
    val sidebarUnderlap = rememberCategorySidebarUnderlap(isTv, 8.dp)
    val focusScope = rememberCoroutineScope()
    var downFocusJob by remember { mutableStateOf<Job?>(null) }

    fun cancelDownFocusJob() {
        downFocusJob?.cancel()
        downFocusJob = null
    }

    DisposableEffect(Unit) {
        onDispose { downFocusJob?.cancel() }
    }

    fun moveFocus(target: FocusRequester?): Boolean =
        target != null && runCatching { target.requestFocus() }.getOrDefault(false)

    fun requestDownFocus(): Boolean {
        val target = downRequester ?: return false
        val focused = runCatching { target.requestFocus() }.getOrDefault(false)
        cancelDownFocusJob()
        if (focused) return true
        // The content may still be attaching; keep exactly one bounded retry and cancel it as soon
        // as this selector loses focus so an obsolete job cannot pull focus back to the content.
        downFocusJob = focusScope.launch {
            delay(TV_GRID_FOCUS_SETTLE_MS)
            runCatching { target.requestFocus() }
        }
        return false
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .extendCategoryViewportTowardStart(sidebarUnderlap.viewportExtraDp.dp)
            .focusGroup(),
        contentPadding = PaddingValues(
            start = sidebarUnderlap.startContentPaddingDp.dp,
            top = 4.dp,
            end = 8.dp,
            bottom = 4.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(
            items = SmartSearchFilter.entries,
            key = SmartSearchFilter::name,
        ) { filter ->
            val active = selected == filter
            val index = SmartSearchFilter.entries.indexOf(filter)
            val requester = requesters.getValue(filter)
            val leftNeighbor = SmartSearchFilter.entries.getOrNull(index + 1)
            val rightNeighbor = SmartSearchFilter.entries.getOrNull(index - 1)
            FocusButton(
                text = filter.label,
                onClick = { onSelect(filter) },
                modifier = Modifier
                    .focusRequester(requester)
                    .onFocusChanged { state ->
                        if (!state.isFocused) cancelDownFocusJob()
                        if (isTv && state.isFocused) onContentFocusTargetChanged(requester)
                    }
                    .focusProperties {
                        up = searchFieldRequester
                        if (downRequester != null) {
                            down = downRequester
                        } else if (isTv) {
                            down = FocusRequester.Cancel
                        }
                        if (isTv) {
                            left = leftNeighbor?.let(requesters::getValue)
                                ?: leftEdgeRequester
                                ?: FocusRequester.Cancel
                            right = rightNeighbor?.let(requesters::getValue)
                                ?: FocusRequester.Cancel
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (!isTv || event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            when (event.key) {
                                Key.DirectionUp -> {
                                    cancelDownFocusJob()
                                    moveFocus(searchFieldRequester)
                                }
                                Key.DirectionDown -> requestDownFocus()
                                Key.DirectionLeft -> {
                                    cancelDownFocusJob()
                                    when {
                                        leftNeighbor != null -> moveFocus(requesters.getValue(leftNeighbor))
                                        leftEdgeRequester != null -> moveFocus(leftEdgeRequester)
                                        else -> true
                                    }
                                }
                                Key.DirectionRight -> {
                                    cancelDownFocusJob()
                                    if (rightNeighbor != null) {
                                        moveFocus(requesters.getValue(rightNeighbor))
                                    } else {
                                        onContentFocusTargetChanged(requester)
                                        true
                                    }
                                }
                                else -> false
                            }
                        }
                    }
                    .heightIn(min = if (isTv) 34.dp else itemMetrics.itemMinHeight),
                primary = active,
                compact = true,
                scaleOnFocus = false,
                v6Style = true,
                v6Selected = active,
                textSizeSp = itemMetrics.textSizeSp,
                textLineHeightSp = 15,
                horizontalPaddingDp = if (isTv) 10.dp else null,
                verticalPaddingDp = if (isTv) 5.dp else null,
            )
        }
    }
}


/** One unified Search catalog row: a ranked result or a saved-history entry. */
private sealed interface SmartSearchGridRow {
    val key: String

    data class Result(val item: ContentItem) : SmartSearchGridRow {
        override val key: String get() = "result:${item.type}:${item.id}"
    }

    data class History(
        val entry: ProfileContentSearchHistoryEntry,
        val resolved: ContentItem?,
    ) : SmartSearchGridRow {
        override val key: String get() = "history:${entry.stableKey}"

        val cardItem: ContentItem
            get() = resolved ?: ContentItem(
                id = entry.contentId,
                name = entry.title,
                categoryId = "",
                type = entry.contentType,
                posterUrl = entry.posterUrl,
                rating = null,
                year = entry.year,
                containerExtension = null,
            )
    }
}

/**
 * One vertical Search catalog grid for both projections, on the accepted R10 single-scroll-owner
 * policy: accepted catalog metrics and column policy shared by layout and D-pad arithmetic, no
 * competing framework BringIntoView on TV, and a measured full-card reveal that includes the
 * footer/actions and the TV safe bottom inset. Search keeps its own memory row and never shares
 * another destination's navigation memory.
 */
@Composable
private fun SmartSearchCatalogGrid(
    modifier: Modifier,
    rows: List<SmartSearchGridRow>,
    isTv: Boolean,
    editing: Boolean,
    restoreKey: String?,
    restoreViewportIndex: Int = -1,
    restoreViewportOffset: Int = 0,
    firstItemRequester: FocusRequester,
    onFocusedRow: (Int, String, Int, Int) -> Unit,
    onMoveUpFromFirstRow: () -> Boolean,
    onContentFocusTargetChanged: (FocusRequester) -> Unit,
    onOpenRow: (SmartSearchGridRow) -> Unit,
    onDeleteRow: ((SmartSearchGridRow.History) -> Unit)?,
    favorites: CatalogFavoriteSnapshot,
    onToggleFavorite: (ContentItem) -> Unit,
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val isTelevision = adaptiveUi.isTelevision
    val density = LocalDensity.current
    val metrics = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        tvCatalogMetrics(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
            boxedCards = true,
        )
    }
    val keys = remember(rows) { rows.map { it.key } }
    val requesters = remember(keys, firstItemRequester) {
        List(keys.size) { index -> if (index == 0) firstItemRequester else FocusRequester() }
    }
    val deleteRequesters = remember(keys, onDeleteRow != null) {
        List(keys.size) { FocusRequester() }
    }
    val tvGridMarginDp = remember(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp) {
        val safe = tvPageSafeInsets(
            screenWidthDp = adaptiveUi.screenWidthDp,
            screenHeightDp = adaptiveUi.screenHeightDp,
        )
        maxOf(TV_CATEGORY_PARENT_HORIZONTAL_INSET_DP, safe.horizontalDp)
    }
    val focusMoveState = remember(keys) { TvCatalogFocusMoveState() }
    val scope = rememberCoroutineScope()
    var focusedIndex by remember { mutableIntStateOf(-1) }
    var focusedKey by remember { mutableStateOf<String?>(null) }
    var deleteFocusedIndex by remember { mutableIntStateOf(-1) }
    var suppressSelectKeyUp by remember { mutableStateOf(false) }
    val previousKeys = remember { mutableStateOf(keys) }
    val editingNow = rememberUpdatedState(editing)
    val initialIndex = remember(keys, restoreKey) {
        restoreKey?.let(keys::indexOf)?.takeIf { it >= 0 } ?: 0
    }
    val exactViewportRestore = restoreKey != null &&
        restoreViewportIndex in keys.indices
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = if (exactViewportRestore) {
            restoreViewportIndex
        } else {
            initialIndex
        },
        initialFirstVisibleItemScrollOffset = if (exactViewportRestore) {
            restoreViewportOffset.coerceAtLeast(0)
        } else {
            0
        },
    )
    val focusViewportInsetPx = with(density) { metrics.focusViewportInsetDp.dp.roundToPx() }
    val focusSafeBottomInsetPx = with(density) { metrics.focusSafeBottomInsetDp.dp.roundToPx() }
    val inheritedBringIntoViewSpec = LocalBringIntoViewSpec.current
    val searchBringIntoViewSpec = remember { moviesNoBringIntoViewSpec() }
    val gridBringIntoViewSpec = if (isTelevision) searchBringIntoViewSpec else inheritedBringIntoViewSpec

    DisposableEffect(focusMoveState) {
        onDispose { focusMoveState.job?.cancel() }
    }

    // Editing owns the input while it is active: obsolete grid focus jobs are cancelled the
    // moment editing begins so a queued relocation can never pull focus out of the query field.
    LaunchedEffect(editing) {
        if (editing) {
            focusMoveState.job?.cancel()
            focusMoveState.job = null
        }
    }

    fun currentIndexCorrection(index: Int): Int? {
        val layoutInfo = gridState.layoutInfo
        val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
        return focusedCardScrollCorrection(
            itemTop = targetInfo.offset.y,
            itemBottom = targetInfo.offset.y + targetInfo.size.height,
            usableStart = layoutInfo.viewportStartOffset + focusViewportInsetPx,
            usableEnd = layoutInfo.viewportEndOffset - focusSafeBottomInsetPx - focusViewportInsetPx,
            marginPx = focusViewportInsetPx,
        )
    }

    suspend fun ensureIndexFullyVisible(index: Int) {
        revealFocusedGridItem(
            gridState = gridState,
            index = index,
            focusInsetPx = focusViewportInsetPx,
            safeBottomInsetPx = focusSafeBottomInsetPx,
            extraMarginPx = focusViewportInsetPx,
        )
    }

    suspend fun focusIndex(index: Int, ensureFullyVisible: Boolean) {
        val requester = requesters.getOrNull(index) ?: return
        // An offscreen target first gets a bounded one-row reveal; the attachment below comes from
        // real layout, never from a fixed settle delay. Once attached, one measured correction is
        // applied and focus is granted immediately.
        if (currentIndexCorrection(index) == null) {
            repeat(2) {
                val visible = gridState.layoutInfo.visibleItemsInfo
                if (visible.any { it.index == index }) return@repeat
                val rowHeight = visible.firstOrNull()?.size?.height ?: return@repeat
                val step = rowHeight + with(density) { metrics.verticalSpacingDp.dp.roundToPx() }
                val firstVisible = visible.minOfOrNull { it.index } ?: return@repeat
                val lastVisible = visible.maxOfOrNull { it.index } ?: return@repeat
                when {
                    index > lastVisible -> gridState.animateScrollBy(step.toFloat())
                    index < firstVisible -> gridState.animateScrollBy(-step.toFloat())
                    else -> return@repeat
                }
            }
        }
        if (ensureFullyVisible) {
            currentIndexCorrection(index)?.let { correction ->
                if (correction != 0) gridState.scrollBy(correction.toFloat())
            }
        }
        runCatching { requester.requestFocus() }
    }

    fun saveFocusedRow(index: Int) {
        val key = keys.getOrNull(index) ?: return
        focusedIndex = index
        focusedKey = key
        onFocusedRow(
            index,
            key,
            gridState.firstVisibleItemIndex,
            gridState.firstVisibleItemScrollOffset,
        )
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val columnCount: Int
        val contentPadding: PaddingValues
        val horizontalSpacing: Dp
        val verticalSpacing: Dp
        val availableGridWidth: Dp
        if (isTelevision) {
            val unit = LocalV6AdaptiveMetrics.current.unitDp
            horizontalSpacing = (unit * 1.1f).dp
            verticalSpacing = (unit * 1.5f).dp
            contentPadding = PaddingValues(
                start = 0.dp,
                top = 0.dp,
                end = 0.dp,
                bottom = (unit * 1f).dp,
            )
            availableGridWidth = maxWidth
            // Sub-pixel rem rounding tolerance: 7 * 10.6rem + 6 * 1.1rem + 2 * 3.25rem is
            // 960.3dp at the 960x540 design unit, which floor-divided to 6 columns without this
            // 1dp tolerance. The actual cell width still derives from the real grid width.
            columnCount = movieCatalogColumnCount(
                availableWidthDp = availableGridWidth.value + 1f,
                spacingDp = unit * 1.1f,
                minCellWidthDp = unit * 10.6f,
            )
        } else {
            horizontalSpacing = FAVORITES_MOBILE_HORIZONTAL_SPACING
            verticalSpacing = FAVORITES_MOBILE_VERTICAL_SPACING
            contentPadding = PaddingValues(
                start = FAVORITES_MOBILE_HORIZONTAL_PADDING,
                top = 5.dp,
                end = FAVORITES_MOBILE_HORIZONTAL_PADDING,
                bottom = FAVORITES_MOBILE_BOTTOM_PADDING,
            )
            val compactWidth = adaptiveUi.windowWidthClass == HulkWindowWidthClass.COMPACT
            availableGridWidth = (
                maxWidth - FAVORITES_MOBILE_HORIZONTAL_PADDING * 2
                ).coerceAtLeast(1.dp)
            val minCellWidthDp = if (compactWidth) {
                FAVORITES_MOBILE_MIN_CELL_WIDTH.value
            } else {
                movieCatalogMinCellWidthDp(adaptiveUi.screenWidthDp)
            }
            val rawColumns = movieCatalogColumnCount(
                availableWidthDp = availableGridWidth.value,
                spacingDp = FAVORITES_MOBILE_HORIZONTAL_SPACING.value,
                minCellWidthDp = minCellWidthDp,
            )
            columnCount = if (compactWidth) rawColumns.coerceAtMost(2) else rawColumns
        }
        val cellWidth = (
            (availableGridWidth - horizontalSpacing * (columnCount - 1)) / columnCount
            ).coerceAtLeast(1.dp)
        val usableGridHeightPx = with(density) {
            (maxHeight - metrics.horizontalContentPaddingDp.dp -
                (if (isTelevision) metrics.focusSafeBottomInsetDp.dp else 0.dp))
                .coerceAtLeast(1.dp)
                .roundToPx()
        }
        // R02: Search keeps the approved square catalog artwork geometry; the previous
        // compact height fallback cropped posters into a short landscape band. The grid scrolls
        // normally and the real card footer is measured without altering the artwork ratio.
        val compactArtworkHeightDp: Dp? = null

        fun moveGridTo(nextIndex: Int): Boolean {
            val requester = requesters.getOrNull(nextIndex) ?: return false
            val layoutInfo = gridState.layoutInfo
            val targetInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == nextIndex }
            val focusPath = tvCatalogFocusPath(
                targetIndex = nextIndex,
                itemCount = rows.size,
                itemTop = targetInfo?.offset?.y,
                itemBottom = targetInfo?.let { it.offset.y + it.size.height },
                viewportStart = layoutInfo.viewportStartOffset + focusViewportInsetPx,
                viewportEnd = layoutInfo.viewportEndOffset -
                    focusSafeBottomInsetPx - focusViewportInsetPx,
                extraMargin = focusViewportInsetPx,
            )
            if (focusPath == TvCatalogFocusPath.INVALID) return false
            focusMoveState.begin(nextIndex)
            saveFocusedRow(nextIndex)
            focusMoveState.job?.cancel()
            focusMoveState.job = null
            val focusedDirectly = if (focusPath == TvCatalogFocusPath.DIRECT) {
                runCatching { requester.requestFocus() }.getOrDefault(false)
            } else {
                false
            }
            if (focusedDirectly) {
                focusMoveState.complete(nextIndex)
            } else {
                focusMoveState.job = scope.launch {
                    focusIndex(nextIndex, ensureFullyVisible = true)
                    focusMoveState.complete(nextIndex)
                }
            }
            return true
        }

        // One content transition owner: a removal moves focus to the next surviving stable key,
        // then the previous item; any other key transition resets the grid location. The release of
        // the deleting press is consumed once so it can never activate the replacement card.
        // While editing, a key change is a query/ranking change, never a deletion: it must not
        // relocate focus to a card.
        LaunchedEffect(keys) {
            val previous = previousKeys.value
            previousKeys.value = keys
            val removedKey = focusedKey
            val isRemoval = !editingNow.value &&
                removedKey != null && removedKey in previous && removedKey !in keys
            focusMoveState.job?.cancel()
            focusMoveState.job = null
            if (isRemoval) {
                val removedIndex = previous.indexOf(removedKey)
                val nextIndex = favoritesRemovalFocusIndex(removedIndex, keys.size)
                if (nextIndex == null) {
                    focusedIndex = -1
                    focusedKey = null
                    return@LaunchedEffect
                }
                val nextKey = keys[nextIndex]
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.any { it.key == nextKey }
                }.first { it }
                if (editingNow.value) return@LaunchedEffect
                ensureIndexFullyVisible(nextIndex)
                runCatching { requesters[nextIndex].requestFocus() }
                focusedIndex = nextIndex
                focusedKey = nextKey
                onFocusedRow(
                    nextIndex,
                    nextKey,
                    gridState.firstVisibleItemIndex,
                    gridState.firstVisibleItemScrollOffset,
                )
            } else {
                focusedIndex = -1
                focusedKey = null
                if (!editingNow.value && restoreKey == null && gridState.firstVisibleItemIndex != 0) {
                    gridState.scrollToItem(0)
                }
            }
        }

        LaunchedEffect(keys, restoreKey, restoreViewportIndex, restoreViewportOffset) {
            val index = restoreKey?.let(keys::indexOf) ?: -1
            if (index < 0 || focusedIndex == index) return@LaunchedEffect
            // Restoration is an entry/navigation effect; an active editing session owns the input
            // and an ordinary typing change must not restore a card over the query field.
            if (editingNow.value) return@LaunchedEffect
            if (exactViewportRestore) {
                // Saved LazyGrid viewport index+offset already positions the restored item at its
                // exact pre-navigation offset; wait for real attachment without re-aligning it.
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.any { it.index == index }
                }.first { it }
            } else {
                gridState.scrollToItem(index)
                snapshotFlow {
                    gridState.layoutInfo.visibleItemsInfo.any { it.index == index }
                }.first { it }
                if (editingNow.value) return@LaunchedEffect
                ensureIndexFullyVisible(index)
            }
            if (editingNow.value) return@LaunchedEffect
            runCatching { requesters[index].requestFocus() }
            // The framework focus restorer may re-apply its own target a frame later; re-assert
            // the restored card for a bounded number of frames, never with a sleep, and recheck
            // the input ownership after each suspension.
            for (attempt in 0 until 3) {
                withFrameNanos { }
                if (editingNow.value) break
                if (focusedIndex == index) break
                runCatching { requesters[index].requestFocus() }
            }
        }

        CompositionLocalProvider(LocalBringIntoViewSpec provides gridBringIntoViewSpec) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                state = gridState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isTelevision) {
                            Modifier.onPreviewKeyEvent { event ->
                                val selectKey = event.key == Key.Enter ||
                                    event.key == Key.DirectionCenter ||
                                    event.key == Key.NumPadEnter ||
                                    event.key == Key.Spacebar
                                when (
                                    favoritesSelectGuardDecision(
                                        armed = suppressSelectKeyUp,
                                        isSelectKey = selectKey,
                                        isKeyUp = event.type == KeyEventType.KeyUp,
                                        keyDownRepeatCount = event.nativeKeyEvent.repeatCount,
                                    )
                                ) {
                                    FavoritesSelectGuardDecision.CONSUME_RELEASE -> {
                                        suppressSelectKeyUp = false
                                        true
                                    }
                                    FavoritesSelectGuardDecision.CONSUME_PRESS -> true
                                    FavoritesSelectGuardDecision.PASS -> false
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentPadding = contentPadding,
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            ) {
                itemsIndexed(
                    items = rows,
                    key = { index, _ -> keys[index] },
                ) { index, row ->
                    val rowKey = keys[index]
                    val cardModifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(requesters[index])
                        .onFocusChanged { state ->
                            if (!state.isFocused && focusedIndex == index) {
                                focusedIndex = -1
                            }
                        }
                        .onPreviewKeyEvent { event ->
                            if (!isTelevision) return@onPreviewKeyEvent false
                            // While this card's Delete owns focus the ancestor body handler must
                            // not intercept the action's directional keys.
                            if (deleteFocusedIndex == index) return@onPreviewKeyEvent false
                            val move = when (event.key) {
                                Key.DirectionLeft -> TvGridFocusMove.LEFT
                                Key.DirectionRight -> TvGridFocusMove.RIGHT
                                Key.DirectionUp -> TvGridFocusMove.UP
                                Key.DirectionDown -> TvGridFocusMove.DOWN
                                else -> null
                            } ?: return@onPreviewKeyEvent false
                            if (event.type == KeyEventType.KeyUp) return@onPreviewKeyEvent true
                            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            if (
                                move == TvGridFocusMove.DOWN &&
                                onDeleteRow != null &&
                                row is SmartSearchGridRow.History
                            ) {
                                // The saved-content card body's DOWN entry point to its own
                                // Delete; only a real focus transfer is consumed.
                                return@onPreviewKeyEvent moveFocusTo(
                                    deleteRequesters.getOrNull(index),
                                )
                            }
                            val baseIndex = focusMoveState.baseIndex(index)
                            val nextIndex = nextTvGridFocusIndex(
                                currentIndex = baseIndex,
                                itemCount = rows.size,
                                columnCount = columnCount,
                                move = move,
                            )
                            if (nextIndex == null) {
                                return@onPreviewKeyEvent when (move) {
                                    TvGridFocusMove.UP -> {
                                        val onFirstRow = (baseIndex / columnCount) == 0
                                        if (onFirstRow) onMoveUpFromFirstRow() else false
                                    }
                                    TvGridFocusMove.RIGHT -> true
                                    TvGridFocusMove.DOWN, TvGridFocusMove.LEFT -> true
                                }
                            }
                            moveGridTo(nextIndex)
                        }
                    val onFocusedCard = {
                        saveFocusedRow(index)
                        onContentFocusTargetChanged(requesters[index])
                        // A card that received focus from outside the grid transaction (for
                        // example DOWN from the toolbar) still gets one measured reveal when its
                        // complete bounds are clipped.
                        val clipped = currentIndexCorrection(index)?.let { it != 0 } == true
                        if (isTelevision && clipped) {
                            scope.launch { ensureIndexFullyVisible(index) }
                        }
                    }
                    Box(Modifier.fillMaxWidth()) {
                        when (row) {
                            is SmartSearchGridRow.Result -> when (row.item.type) {
                                ContentType.LIVE -> LiveChannelHomeCard(
                                    name = row.item.name,
                                    artworkUrl = row.item.posterUrl,
                                    isFavorite = favorites.contains(row.item),
                                    onClick = { onOpenRow(row) },
                                    modifier = cardModifier,
                                    onLongClick = { onToggleFavorite(row.item) },
                                    onFocused = onFocusedCard,
                                    boxedCatalogGeometry = true,
                                    artworkHeightDp = null,
                                )

                                ContentType.SERIES -> SeriesCatalogBoxedCard(
                                    item = row.item,
                                    isFavorite = favorites.contains(row.item),
                                    onClick = { onOpenRow(row) },
                                    modifier = cardModifier,
                                    onLongClick = { onToggleFavorite(row.item) },
                                    onFocused = onFocusedCard,
                                    artworkHeightDp = null,
                                )

                                else -> MoviesCatalogBoxedCard(
                                    item = row.item,
                                    isFavorite = favorites.contains(row.item),
                                    onClick = { onOpenRow(row) },
                                    modifier = cardModifier,
                                    onLongClick = { onToggleFavorite(row.item) },
                                    onFocused = onFocusedCard,
                                    artworkHeightDp = null,
                                )
                            }

                            is SmartSearchGridRow.History -> {
                                val item = row.cardItem
                                when (item.type) {
                                    ContentType.LIVE -> LiveChannelHomeCard(
                                        name = item.name,
                                        artworkUrl = item.posterUrl,
                                        isFavorite = false,
                                        onClick = { onOpenRow(row) },
                                        modifier = cardModifier,
                                        onFocused = onFocusedCard,
                                        boxedCatalogGeometry = true,
                                        artworkHeightDp = null,
                                    )

                                    ContentType.SERIES -> SeriesCatalogBoxedCard(
                                        item = item,
                                        isFavorite = false,
                                        onClick = { onOpenRow(row) },
                                        modifier = cardModifier,
                                        onFocused = onFocusedCard,
                                        artworkHeightDp = null,
                                    )

                                    else -> MoviesCatalogBoxedCard(
                                        item = item,
                                        isFavorite = false,
                                        onClick = { onOpenRow(row) },
                                        modifier = cardModifier,
                                        onFocused = onFocusedCard,
                                        artworkHeightDp = null,
                                    )
                                }
                            }
                        }
                        if (row is SmartSearchGridRow.History && onDeleteRow != null) {
                            // R02 scoped external presentation control: the corner delete icon is
                            // a sibling over the frozen card (no card internals changed) and has
                            // its own independent D-pad focus/activation target.
                            val deleteRequester = deleteRequesters[index]
                            SmartSearchHistoryDeleteAction(
                                requester = deleteRequester,
                                cardRequester = requesters[index],
                                isTv = isTelevision,
                                onDelete = {
                                    suppressSelectKeyUp = false
                                    onDeleteRow(row)
                                },
                                onFocused = {
                                    deleteFocusedIndex = index
                                    saveFocusedRow(index)
                                    onContentFocusTargetChanged(deleteRequesters[index])
                                },
                                onFocusLost = {
                                    if (deleteFocusedIndex == index) {
                                        deleteFocusedIndex = -1
                                    }
                                },
                                onMoveDown = {
                                    val nextIndex = nextTvGridFocusIndex(
                                        currentIndex = index,
                                        itemCount = rows.size,
                                        columnCount = columnCount,
                                        move = TvGridFocusMove.DOWN,
                                    )
                                    if (nextIndex != null) moveGridTo(nextIndex) else true
                                },
                                onMoveLeft = {
                                    val nextIndex = nextTvGridFocusIndex(
                                        currentIndex = index,
                                        itemCount = rows.size,
                                        columnCount = columnCount,
                                        move = TvGridFocusMove.LEFT,
                                    )
                                    if (nextIndex != null) {
                                        moveFocusTo(deleteRequesters.getOrNull(nextIndex))
                                    } else {
                                        true
                                    }
                                },
                                onMoveRight = {
                                    val nextIndex = nextTvGridFocusIndex(
                                        currentIndex = index,
                                        itemCount = rows.size,
                                        columnCount = columnCount,
                                        move = TvGridFocusMove.RIGHT,
                                    )
                                    if (nextIndex != null) {
                                        moveFocusTo(deleteRequesters.getOrNull(nextIndex))
                                    } else {
                                        true
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartSearchHistoryDeleteAction(
    requester: FocusRequester,
    cardRequester: FocusRequester,
    isTv: Boolean,
    onDelete: () -> Unit,
    onFocused: () -> Unit,
    onFocusLost: () -> Unit,
    onMoveDown: () -> Boolean,
    onMoveLeft: () -> Boolean,
    onMoveRight: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = v6SurfaceColors()
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = .74f))
            .v6FocusEdge(
                shape = shape,
                visible = focused,
                unitDp = v6Metrics.unitDp,
                isTelevision = isTv,
            )
            .border(
                width = if (focused) 0.dp else 1.dp,
                color = if (focused) Color.Transparent else Color.White.copy(alpha = .30f),
                shape = shape,
            )
            .focusRequester(requester)
            .onFocusChanged { state ->
                focused = state.isFocused
                if (state.isFocused) onFocused() else onFocusLost()
            }
            .focusProperties {
                if (isTv) {
                    up = cardRequester
                    down = FocusRequester.Cancel
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                }
            }
            .onPreviewKeyEvent { event ->
                if (!isTv || event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    when (event.key) {
                        Key.DirectionUp -> moveFocusTo(cardRequester)
                        Key.DirectionDown -> onMoveDown()
                        Key.DirectionLeft -> onMoveLeft()
                        Key.DirectionRight -> onMoveRight()
                        else -> false
                    }
                }
            }
            .semantics(mergeDescendants = true) { contentDescription = "حذف" }
            .clickable(role = Role.Button, onClick = onDelete),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = if (focused) colors.goldBright else colors.text,
            modifier = Modifier.size(16.dp),
        )
    }
}

private fun smartSearchFilterFromMemoryKey(key: String?): SmartSearchFilter =
    SmartSearchFilter.entries.firstOrNull { it.name == key } ?: SmartSearchFilter.ALL


@Composable
private fun SmartSearchRail(
    isTv: Boolean,
    selected: MainDestination,
    searchFieldRequester: FocusRequester,
    searchRailRequester: FocusRequester,
    contentReturnRequester: FocusRequester,
    preferSearchFieldOnEnter: Boolean,
    onSelectDestination: (MainDestination) -> Unit,
    onSwitchProfile: () -> Unit,
) {
    val adaptiveUi = LocalAdaptiveUi.current
    val metrics = tvRailMetrics(adaptiveUi.screenWidthDp, adaptiveUi.screenHeightDp)
    var railHasFocus by remember { mutableStateOf(false) }
    val expanded = railHasFocus || !isTv
    val destinationRequesters = remember {
        smartSearchDestinations.associate { entry ->
            entry.destination to if (entry.destination == MainDestination.SEARCH) searchRailRequester else FocusRequester()
        }
    }
    val selectedRequester = destinationRequesters.getValue(selected)

    fun returnToContent(): Boolean {
        val restored = runCatching { contentReturnRequester.requestFocus() }.getOrDefault(false)
        if (!restored) runCatching { searchFieldRequester.requestFocus() }
        return true
    }

    // Every Search rail entry owns the same explicit content return. Without this, only the
    // selected Search entry has a LEFT route; the other entries fall through to spatial
    // navigation and can replace the remembered content origin.
    val contentReturnModifier = Modifier
        .focusProperties { if (isTv) left = contentReturnRequester }
        .onPreviewKeyEvent { event ->
            isTv && event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft &&
                returnToContent()
        }

    LaunchedEffect(isTv, preferSearchFieldOnEnter, railHasFocus) {
        if (isTv && preferSearchFieldOnEnter && railHasFocus) {
            delay(TV_RAIL_FOCUS_REDIRECT_DELAY_MS)
            runCatching { searchFieldRequester.requestFocus() }
        }
    }

    TvRailSurface(
        metrics = metrics,
        expanded = expanded,
        overlayExpansion = isTv,
        onRailFocusChanged = { railHasFocus = it },
        onRailEnter = {
            if (isTv && preferSearchFieldOnEnter) {
                searchFieldRequester.requestFocus()
            } else {
                selectedRequester.requestFocus()
            }
        },
    ) {
        BrandLogo(Modifier.size(metrics.logoSizeDp.dp))
        Spacer(Modifier.height(metrics.logoItemGapDp.dp))

        smartSearchDestinations
            .filterNot { it.destination == MainDestination.SETTINGS }
            .forEach { entry ->
                TvRailDestinationItem(
                    icon = entry.icon,
                    label = entry.label,
                    selected = selected == entry.destination,
                    expanded = expanded,
                    metrics = metrics,
                    modifier = Modifier
                        .focusRequester(destinationRequesters.getValue(entry.destination))
                        .then(contentReturnModifier),
                    onClick = {
                        // Activating the already selected Search destination must dismiss the
                        // rail, not run destination selection (which clears a nonblank query).
                        if (entry.destination == selected) {
                            returnToContent()
                        } else {
                            onSelectDestination(entry.destination)
                        }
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
            modifier = Modifier.then(contentReturnModifier),
            onClick = onSwitchProfile,
        )

        Spacer(Modifier.weight(1f))

        smartSearchDestinations.first { it.destination == MainDestination.SETTINGS }.let { entry ->
            TvRailDestinationItem(
                icon = entry.icon,
                label = entry.label,
                selected = false,
                expanded = expanded,
                metrics = metrics,
                modifier = Modifier
                    .focusRequester(destinationRequesters.getValue(entry.destination))
                    .then(contentReturnModifier),
                onClick = {
                    if (entry.destination == selected) {
                        returnToContent()
                    } else {
                        onSelectDestination(entry.destination)
                    }
                },
            )
        }
    }
}

internal suspend fun buildSmartSearchIndex(state: HulkUiState): SmartSearchIndex {
    val expectedSize = state.catalogs.values.sumOf { it.items.size }
    val entries = ArrayList<SmartSearchIndexEntry>(expectedSize)
    val seen = HashSet<String>(expectedSize.coerceAtLeast(16))
    var scanned = 0

    val orderedTypes = listOf(ContentType.SERIES, ContentType.MOVIE, ContentType.LIVE)
    for (type in orderedTypes) {
        val catalog = state.catalogs[type] ?: continue
        for (item in catalog.items) {
            if ((scanned++ and SEARCH_CANCELLATION_MASK) == 0) currentCoroutineContext().ensureActive()
            val stableKey = "${item.type}:${item.id}"
            if (!seen.add(stableKey)) continue

            val normalizedName = normalizeSearchText(item.name)
            val titleTokens = normalizedName.split(' ').filter(String::isNotBlank)
            val titleHasArabic = normalizedName.any(::isArabicSearchChar)
            val titleHasLatin = normalizedName.any(::isLatinSearchChar)
            val phoneticWords = phoneticSearchWordsNormalized(normalizedName)
            entries += SmartSearchIndexEntry(
                item = item,
                normalizedName = normalizedName,
                titleTokens = titleTokens,
                normalizedYear = normalizeSearchText(item.year.orEmpty()),
                normalizedGenre = normalizeSearchText(item.genre.orEmpty()),
                titleHasArabic = titleHasArabic,
                titleHasLatin = titleHasLatin,
                phoneticWords = phoneticWords,
                phoneticPhrase = phoneticWords.joinToString(" "),
            )
        }
    }
    return SmartSearchIndex(entries)
}

private data class RankedSearchMatch(
    val item: ContentItem,
    val orderIndex: Int,
)

private val smartSearchWithinRankComparator = compareByDescending<RankedSearchMatch> {
    it.item.rating?.toDoubleOrNull() ?: 0.0
}
    .thenByDescending { it.item.addedAtEpochSeconds ?: 0L }
    .thenBy { it.item.name.length }
    .thenBy { it.item.name }
    .thenBy { it.orderIndex }

/**
 * Computes ALL plus each content-type projection independently in one bounded pass. Every
 * projection owns its 48-per-rank / 120-overall buckets and selects the best ranked candidates
 * across the full eligible set, so index traversal order (SERIES, MOVIE, LIVE) and ALL caps can
 * never hide another type's eligible results or counts.
 */
private suspend fun boundedSmartSearchProjections(
    index: SmartSearchIndex,
    rawQuery: String,
): SmartSearchProjectionResult {
    val query = normalizeSearchText(rawQuery)
    if (query.length < SMART_SEARCH_MIN_QUERY_LENGTH) return SmartSearchProjectionResult()
    val queryTokens = query.split(' ').filter(String::isNotBlank)
    val queryHasArabic = query.any(::isArabicSearchChar)
    val queryHasLatin = query.any(::isLatinSearchChar)
    val queryPhoneticWords = phoneticSearchWordsNormalized(query)
    val queryPhoneticPhrase = queryPhoneticWords.joinToString(" ")

    val allBuckets = Array(SEARCH_RANK_COUNT) { mutableListOf<RankedSearchMatch>() }
    val moviesBuckets = Array(SEARCH_RANK_COUNT) { mutableListOf<RankedSearchMatch>() }
    val seriesBuckets = Array(SEARCH_RANK_COUNT) { mutableListOf<RankedSearchMatch>() }
    val liveBuckets = Array(SEARCH_RANK_COUNT) { mutableListOf<RankedSearchMatch>() }
    var scanned = 0

    // buildSmartSearchIndex owns unique stable "type:id" entries (same-type duplicates are
    // collapsed there; shared IDs across content types remain distinct). Projection therefore
    // scans the authoritative unique index without rebuilding keys or a per-query HashSet.
    index.entries.forEachIndexed { orderIndex, entry ->
        if ((scanned++ and SEARCH_CANCELLATION_MASK) == 0) currentCoroutineContext().ensureActive()
        val item = entry.item
        val rank = entry.smartSearchRankOrNull(
            normalizedQuery = query,
            queryTokens = queryTokens,
            queryHasArabic = queryHasArabic,
            queryHasLatin = queryHasLatin,
            queryPhoneticWords = queryPhoneticWords,
            queryPhoneticPhrase = queryPhoneticPhrase,
        ) ?: return@forEachIndexed
        val match = RankedSearchMatch(item, orderIndex)
        insertRankedMatch(allBuckets[rank], match)
        when (item.type) {
            ContentType.MOVIE -> insertRankedMatch(moviesBuckets[rank], match)
            ContentType.SERIES -> insertRankedMatch(seriesBuckets[rank], match)
            ContentType.LIVE -> insertRankedMatch(liveBuckets[rank], match)
        }
    }

    return SmartSearchProjectionResult(
        all = flattenRankedBuckets(allBuckets),
        movies = flattenRankedBuckets(moviesBuckets),
        series = flattenRankedBuckets(seriesBuckets),
        live = flattenRankedBuckets(liveBuckets),
    )
}

private fun insertRankedMatch(
    bucket: MutableList<RankedSearchMatch>,
    candidate: RankedSearchMatch,
) {
    if (
        bucket.size >= SMART_SEARCH_MAX_RESULTS_PER_RANK &&
        smartSearchWithinRankComparator.compare(candidate, bucket.last()) >= 0
    ) {
        return
    }
    var low = 0
    var high = bucket.size
    while (low < high) {
        val mid = (low + high) ushr 1
        if (smartSearchWithinRankComparator.compare(candidate, bucket[mid]) < 0) {
            high = mid
        } else {
            low = mid + 1
        }
    }
    bucket.add(low, candidate)
    if (bucket.size > SMART_SEARCH_MAX_RESULTS_PER_RANK) bucket.removeAt(bucket.lastIndex)
}

private fun flattenRankedBuckets(
    buckets: Array<MutableList<RankedSearchMatch>>,
): List<ContentItem> {
    val result = ArrayList<ContentItem>(SMART_SEARCH_MAX_RESULTS)
    for (bucket in buckets) {
        for (match in bucket) {
            if (result.size >= SMART_SEARCH_MAX_RESULTS) return result
            result.add(match.item)
        }
    }
    return result
}

/**
 * Production-path projection helper for focused JVM regression tests. It exercises the exact
 * index build, ranking, deduplication and bounded projection owners used by Search.
 */
internal suspend fun boundedSmartSearchProjection(
    state: HulkUiState,
    rawQuery: String,
): SmartSearchProjectionResult = boundedSmartSearchProjections(
    index = buildSmartSearchIndex(state),
    rawQuery = rawQuery,
)

private fun SmartSearchIndexEntry.smartSearchRankOrNull(
    normalizedQuery: String,
    queryTokens: List<String>,
    queryHasArabic: Boolean,
    queryHasLatin: Boolean,
    queryPhoneticWords: List<String>,
    queryPhoneticPhrase: String,
): Int? {
    when {
        normalizedName == normalizedQuery -> return 0
        normalizedName.startsWith(normalizedQuery) -> return 1
        titleTokens.any { it.startsWith(normalizedQuery) } -> return 2
        normalizedName.contains(normalizedQuery) -> return 3
        queryTokens.size > 1 && queryTokens.all { token ->
            titleTokens.any { word -> word.startsWith(token) || word.contains(token) }
        } -> return 4
    }

    val crossScriptCandidate =
        (queryHasArabic && titleHasLatin) || (queryHasLatin && titleHasArabic)
    if (crossScriptCandidate && queryPhoneticPhrase.length >= 3) {
        val phoneticRank = crossScriptPhoneticRankPrepared(
            queryWords = queryPhoneticWords,
            queryPhrase = queryPhoneticPhrase,
            titleWords = phoneticWords,
            titlePhrase = phoneticPhrase,
        )
        if (phoneticRank != null) return 5 + phoneticRank
    }

    if (normalizedYear == normalizedQuery) return 8

    return when {
        normalizedGenre.contains(normalizedQuery) -> 9
        queryTokens.size > 1 && queryTokens.all(normalizedGenre::contains) -> 10
        else -> null
    }
}

internal fun crossScriptPhoneticRank(query: String, title: String): Int? {
    val normalizedQuery = normalizeSearchText(query)
    val normalizedTitle = normalizeSearchText(title)
    val queryHasArabic = normalizedQuery.any(::isArabicSearchChar)
    val queryHasLatin = normalizedQuery.any(::isLatinSearchChar)
    val titleHasArabic = normalizedTitle.any(::isArabicSearchChar)
    val titleHasLatin = normalizedTitle.any(::isLatinSearchChar)
    val crossScriptCandidate =
        (queryHasArabic && titleHasLatin) || (queryHasLatin && titleHasArabic)
    if (!crossScriptCandidate) return null

    val queryWords = phoneticSearchWordsNormalized(normalizedQuery)
    val titleWords = phoneticSearchWordsNormalized(normalizedTitle)
    val queryPhrase = queryWords.joinToString(" ")
    val titlePhrase = titleWords.joinToString(" ")
    if (queryPhrase.length < 3) return null
    return crossScriptPhoneticRankPrepared(queryWords, queryPhrase, titleWords, titlePhrase)
}

private fun crossScriptPhoneticRankPrepared(
    queryWords: List<String>,
    queryPhrase: String,
    titleWords: List<String>,
    titlePhrase: String,
): Int? {
    if (queryWords.isEmpty() || titleWords.isEmpty()) return null

    return when {
        queryPhrase == titlePhrase -> 0
        titlePhrase.startsWith(queryPhrase) -> 1
        queryWords.all { queryWord ->
            titleWords.any { titleWord -> phoneticWordMatches(queryWord, titleWord) }
        } -> 2
        else -> null
    }
}

private fun phoneticWordMatches(queryWord: String, titleWord: String): Boolean {
    if (queryWord == titleWord) return true
    if (queryWord.length == 1 || titleWord.length == 1) return false
    if (titleWord.startsWith(queryWord) || titleWord.contains(queryWord)) return true
    return phoneticEditDistanceAtMostOne(queryWord, titleWord)
}

private fun phoneticEditDistanceAtMostOne(first: String, second: String): Boolean {
    if (kotlin.math.abs(first.length - second.length) > 1) return false
    if (first == second) return true

    var firstIndex = 0
    var secondIndex = 0
    var edits = 0

    while (firstIndex < first.length && secondIndex < second.length) {
        if (first[firstIndex] == second[secondIndex]) {
            firstIndex++
            secondIndex++
            continue
        }

        edits++
        if (edits > 1) return false
        when {
            first.length > second.length -> firstIndex++
            second.length > first.length -> secondIndex++
            else -> {
                firstIndex++
                secondIndex++
            }
        }
    }

    if (firstIndex < first.length || secondIndex < second.length) edits++
    return edits <= 1
}

internal fun phoneticSearchWords(raw: String): List<String> =
    phoneticSearchWordsNormalized(normalizeSearchText(raw))

private fun phoneticSearchWordsNormalized(normalized: String): List<String> = normalized
    .split(' ')
    .map(::phoneticSearchWord)
    .map(::collapseRepeatedPhoneticChars)
    .filter(String::isNotEmpty)

private fun collapseRepeatedPhoneticChars(value: String): String {
    if (value.length < 2) return value
    return buildString(value.length) {
        var previous: Char? = null
        value.forEach { char ->
            if (char != previous) {
                append(char)
                previous = char
            }
        }
    }
}

private fun phoneticSearchWord(word: String): String = buildString(word.length) {
    word.forEach { char ->
        when (char.lowercaseChar()) {
            'a', 'e', 'i', 'o', 'u', 'y', 'w',
            'ا', 'أ', 'إ', 'آ', 'و', 'ي', 'ى', 'ء', 'ع' -> Unit
            'b', 'p', 'ب', 'پ' -> append('b')
            'r', 'ر' -> append('r')
            's', 'z', 'ص', 'س', 'ز', 'ذ', 'ض', 'ظ' -> append('s')
            'n', 'ن' -> append('n')
            'k', 'q', 'c', 'g', 'ك', 'ق', 'غ' -> append('k')
            'f', 'v', 'ف', 'ڤ' -> append('f')
            'm', 'م' -> append('m')
            'l', 'ل' -> append('l')
            't', 'd', 'ت', 'ط', 'د' -> append('t')
            'h', 'ه', 'ح' -> append('h')
            'j', 'ج' -> append('j')
            'خ' -> append("kh")
            'ش' -> append("sh")
            'ث' -> append("th")
            'x' -> append("ks")
            else -> if (char.isLetterOrDigit()) append(char.lowercaseChar())
        }
    }
}

private fun isArabicSearchChar(char: Char): Boolean = char in '\u0600'..'\u06FF'
private fun isLatinSearchChar(char: Char): Boolean = char in 'a'..'z'

internal fun normalizeSearchText(raw: String): String {
    val normalized = StringBuilder(raw.length)
    var pendingSpace = false

    raw.forEach { original ->
        val lower = original.lowercaseChar()
        val mapped: Char? = when {
            lower in '\u064B'..'\u065F' || lower == '\u0670' || lower == 'ـ' -> null
            lower in '٠'..'٩' -> ('0'.code + lower.code - '٠'.code).toChar()
            lower in '۰'..'۹' -> ('0'.code + lower.code - '۰'.code).toChar()
            else -> when (lower) {
                'أ', 'إ', 'آ' -> 'ا'
                'ى' -> 'ي'
                'ؤ' -> 'و'
                'ئ' -> 'ي'
                'ة' -> 'ه'
                else -> lower
            }
        }

        if (mapped == null) return@forEach
        if (mapped.isLetterOrDigit()) {
            if (pendingSpace && normalized.isNotEmpty()) normalized.append(' ')
            normalized.append(mapped)
            pendingSpace = false
        } else if (normalized.isNotEmpty()) {
            pendingSpace = true
        }
    }

    return normalized.toString()
}

private fun ContentType.smartLabel(): String = when (this) {
    ContentType.LIVE -> "قناة"
    ContentType.MOVIE -> "فلم"
    ContentType.SERIES -> "مسلسل"
}

private const val SMART_SEARCH_MIN_QUERY_LENGTH = 2
private const val SEARCH_DEBOUNCE_MS = 90L
private const val TV_INITIAL_SEARCH_FOCUS_DELAY_MS = 40L
private const val TV_INITIAL_SEARCH_FOCUS_RETRY_MS = 120L
private const val TV_INITIAL_SEARCH_FOCUS_ATTEMPTS = 6
private const val TV_RAIL_FOCUS_REDIRECT_DELAY_MS = 20L
private const val TV_GRID_FOCUS_SETTLE_MS = 24L
private const val RECENT_FOCUS_REVEAL_MARGIN_DP = 6
private const val SEARCH_TOOLBAR_STACK_WIDTH_DP = 320
private const val SEARCH_TITLE_SLOT_WIDTH_DP = 185
private const val SEARCH_HEADER_GAP_DP = 11
private const val SEARCH_CANCELLATION_MASK = 63
private const val SEARCH_RANK_COUNT = 11
internal const val SMART_SEARCH_MAX_RESULTS_PER_RANK = 48
internal const val SMART_SEARCH_MAX_RESULTS = 120

/**
 * Focus transfer with real success reporting: an event is consumed only when the requested target
 * actually took focus, so a failed transfer is never swallowed and can fall back safely.
 */
private fun moveFocusTo(target: FocusRequester?): Boolean {
    if (target == null) return false
    return try {
        target.requestFocus()
    } catch (error: RuntimeException) {
        false
    }
}