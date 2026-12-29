package sa.hulksa.player.ui.screens

import java.util.EnumMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import sa.hulksa.player.MainDestination
import sa.hulksa.player.data.VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID
import sa.hulksa.player.hulkPerfLog
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry

internal class CatalogFavoriteSnapshot(
    val persisted: Set<String>,
    val optimistic: Map<String, Boolean> = emptyMap(),
) {
    fun contains(item: ContentItem): Boolean {
        val key = "${item.type.name}:${item.id}"
        return optimistic[key] ?: (key in persisted)
    }
}

/**
 * O(1) composition key for a profile-owned catalog screen model.
 *
 * Catalog, history, and persisted favorites are immutable state snapshots. Referential
 * comparison avoids invoking their structural O(N) equality from Compose on every focus
 * recomposition. A new snapshot identity is the catalog/history/favorites revision boundary.
 */
internal class CatalogScreenModelInput(
    val catalog: Catalog?,
    val history: List<HistoryEntry>,
    val favorites: CatalogFavoriteSnapshot,
    val type: ContentType,
    val destination: MainDestination,
    val categoryId: String?,
    val query: String,
) {
    init {
        require(destination == MainDestination.MOVIES || destination == MainDestination.SERIES)
        require(type == ContentType.MOVIE || type == ContentType.SERIES)
    }

    override fun equals(other: Any?): Boolean =
        other is CatalogScreenModelInput &&
            catalog === other.catalog &&
            history === other.history &&
            favorites.persisted === other.favorites.persisted &&
            favorites.optimistic == other.favorites.optimistic &&
            type == other.type &&
            destination == other.destination &&
            categoryId == other.categoryId &&
            query == other.query

    override fun hashCode(): Int {
        var result = System.identityHashCode(catalog)
        result = 31 * result + System.identityHashCode(history)
        result = 31 * result + System.identityHashCode(favorites.persisted)
        result = 31 * result + favorites.optimistic.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + destination.hashCode()
        result = 31 * result + (categoryId?.hashCode() ?: 0)
        return 31 * result + query.hashCode()
    }
}

internal data class CatalogCategoryCounts(
    val all: Int,
    val favorites: Int,
    val recent: Int,
    val byCategory: Map<String, Int>,
)

/** Real item counts for the V6 vertical category list; search filtering never mutates counts. */
internal fun deriveCatalogCategoryCounts(
    catalog: Catalog?,
    favorites: CatalogFavoriteSnapshot,
    history: List<HistoryEntry>,
    type: ContentType,
): CatalogCategoryCounts {
    val items = catalog?.items.orEmpty()
    val kind = if (type == ContentType.MOVIE) "movie" else "series"
    return CatalogCategoryCounts(
        all = items.size,
        favorites = items.count { favorites.contains(it) },
        recent = history.count { it.streamKind == kind && it.isResumable() },
        byCategory = items.groupingBy(ContentItem::categoryId).eachCount(),
    )
}

internal data class CatalogScreenModel(
    val visible: List<ContentItem>,
    val continueWatching: List<HistoryEntry>,
    val contentKeys: List<String>,
    val contentKeyIndex: Map<String, Int>,
    /** Derived with the model on the store dispatcher; category switching never rescans on UI. */
    val counts: CatalogCategoryCounts,
)

internal data class KeyedCatalogScreenModel(
    val input: CatalogScreenModelInput,
    val model: CatalogScreenModel,
)

/**
 * Stable ordering and category/key indexes for one immutable catalog revision. The newest order is
 * computed once per catalog identity; category/query/favorites/history changes only filter this
 * reusable structure. The catalog reference is the revision boundary.
 */
internal class CatalogRevisionIndex(
    val catalog: Catalog?,
    val newestItems: List<ContentItem>,
    val itemsByCategory: Map<String, List<ContentItem>>,
    val itemByKey: Map<String, ContentItem>,
    val categoryItemCounts: Map<String, Int>,
) {
    companion object {
        fun build(catalog: Catalog?): CatalogRevisionIndex {
            val ordered = newest(catalog?.items.orEmpty())
            val byCategory = ordered.groupBy(ContentItem::categoryId)
            return CatalogRevisionIndex(
                catalog = catalog,
                newestItems = ordered,
                itemsByCategory = byCategory,
                itemByKey = ordered.associateBy { item -> "${item.type}:${item.id}" },
                categoryItemCounts = byCategory.mapValues { (_, items) -> items.size },
            )
        }
    }
}

/**
 * Favorites count for one catalog revision without rescanning every catalog row. Iterates only the
 * persisted/optimistic favorite keys and confirms membership through the revision's key index,
 * matching [CatalogFavoriteSnapshot.contains] semantics (optimistic false overrides persisted).
 */
internal fun countCatalogFavorites(
    itemByKey: Map<String, ContentItem>,
    favorites: CatalogFavoriteSnapshot,
    type: ContentType,
): Int {
    val typePrefix = "${type.name}:"
    var count = 0
    for (key in favorites.persisted) {
        if (!key.startsWith(typePrefix)) continue
        if (favorites.optimistic[key] == false) continue
        if (itemByKey.containsKey(key)) count += 1
    }
    for ((key, value) in favorites.optimistic) {
        if (!value || !key.startsWith(typePrefix) || key in favorites.persisted) continue
        if (itemByKey.containsKey(key)) count += 1
    }
    return count
}

internal class HomeContentModelInput(
    val movieCatalog: Catalog?,
    val seriesCatalog: Catalog?,
    val liveCatalog: Catalog?,
    val history: List<HistoryEntry>,
    val favorites: Set<String>,
) {
    override fun equals(other: Any?): Boolean =
        other is HomeContentModelInput &&
            movieCatalog === other.movieCatalog &&
            seriesCatalog === other.seriesCatalog &&
            liveCatalog === other.liveCatalog &&
            history === other.history &&
            favorites === other.favorites

    override fun hashCode(): Int {
        var result = System.identityHashCode(movieCatalog)
        result = 31 * result + System.identityHashCode(seriesCatalog)
        result = 31 * result + System.identityHashCode(liveCatalog)
        result = 31 * result + System.identityHashCode(history)
        return 31 * result + System.identityHashCode(favorites)
    }
}

/**
 * O(1) composition key for the Favorites projection. Catalog map identity is the catalog
 * revision; favorites content is small and compared structurally so an equal reload can reuse
 * the projection.
 */
internal class FavoriteCatalogProjectionInput(
    val catalogs: Map<ContentType, Catalog>,
    val favorites: Set<String>,
) {
    override fun equals(other: Any?): Boolean =
        other is FavoriteCatalogProjectionInput &&
            catalogs === other.catalogs &&
            favorites == other.favorites

    override fun hashCode(): Int = 31 * System.identityHashCode(catalogs) + favorites.hashCode()
}

/**
 * O(1) composition key for the Live category/search projection. The catalog identity is the
 * revision; category, query and the observed favorite snapshot define the visible view.
 */
internal class LiveCatalogProjectionInput(
    val catalog: Catalog?,
    val categoryId: String?,
    val query: String,
    val favorites: CatalogFavoriteSnapshot,
    val virtualChannelIds: List<Int> = emptyList(),
) {
    override fun equals(other: Any?): Boolean =
        other is LiveCatalogProjectionInput &&
            catalog === other.catalog &&
            categoryId == other.categoryId &&
            query == other.query &&
            favorites.persisted === other.favorites.persisted &&
            favorites.optimistic == other.favorites.optimistic &&
            virtualChannelIds == other.virtualChannelIds

    override fun hashCode(): Int {
        var result = System.identityHashCode(catalog)
        result = 31 * result + (categoryId?.hashCode() ?: 0)
        result = 31 * result + query.hashCode()
        result = 31 * result + System.identityHashCode(favorites.persisted)
        result = 31 * result + favorites.optimistic.hashCode()
        return 31 * result + virtualChannelIds.hashCode()
    }
}

internal data class KeyedHomeContentModel(
    val input: HomeContentModelInput,
    val model: HomeContentSnapshot,
    /**
     * True only for the cheap first-frame presentation that excludes history, favorites and
     * every personalized/recommendation row. Consumers use it to re-apply a remembered row
     * position/focus once the exact model settles instead of anchoring on missing rows.
     */
    val isFirstFrameFallback: Boolean = false,
)

/**
 * Presentation identity for a Home visit. Favorites remain a real recommendation input for the
 * builder, but a favorites-only commit must not replace the rows the owner is interacting with.
 * Catalog, history, Live and profile-owned source changes still define a new presentation revision.
 */
internal fun homePresentationSourcesEqual(
    accepted: HomeContentModelInput,
    current: HomeContentModelInput,
): Boolean =
    accepted.movieCatalog === current.movieCatalog &&
        accepted.seriesCatalog === current.seriesCatalog &&
        accepted.liveCatalog === current.liveCatalog &&
        accepted.history === current.history

/**
 * Keeps the accepted presentation input (including its favorites revision) for a favorites-only
 * change during the current Home visit. A genuine source change returns the current input and
 * therefore rebuilds recommendations normally.
 */
internal fun stableHomePresentationInput(
    accepted: HomeContentModelInput,
    current: HomeContentModelInput,
): HomeContentModelInput =
    if (homePresentationSourcesEqual(accepted, current)) accepted else current

/**
 * Continue Watching may be carried into a cheap fallback only while the history source still
 * contains exactly the same keys in the same order. A removal, addition or reorder changes the
 * keys and must be reflected, never masked by the previous profile-owned presentation.
 */
internal fun retainableHomeContinueWatching(
    previous: KeyedHomeContentModel?,
    current: HomeContentModelInput,
): List<HistoryEntry> {
    val exact = previous?.takeIf { !it.isFirstFrameFallback } ?: return emptyList()
    val previousKeys = exact.input.history.map(HistoryEntry::key)
    val currentKeys = current.history.map(HistoryEntry::key)
    return if (previousKeys == currentKeys) exact.model.continueWatching else emptyList()
}

/**
 * Cheap first-frame Home presentation for a fresh profile-owned store.
 *
 * It only references the already-loaded account catalogs and deliberately excludes favorites and
 * every smart/personalized recommendation. The optional Continue Watching list is supplied only
 * when [retainableHomeContinueWatching] proved that the history source is unchanged, so an
 * already-visible row is not retracted while updated catalogs are being prepared. No sorting,
 * filtering, grouping, or recommendation work is performed here, so the exact Home model can
 * remain on Dispatchers.Default.
 */
internal fun initialHomePresentation(
    input: HomeContentModelInput,
    continueWatching: List<HistoryEntry> = emptyList(),
): HomeContentSnapshot =
    HomeContentSnapshot(
        movies = input.movieCatalog?.items.orEmpty(),
        series = input.seriesCatalog?.items.orEmpty(),
        live = input.liveCatalog?.items.orEmpty(),
        continueWatching = continueWatching,
        lastLive = null,
        becauseYouWatched = emptyList(),
        suggested = emptyList(),
        personalizedLive = emptyList(),
        popularMovies = emptyList(),
        popularSeries = emptyList(),
        featuredCandidates = emptyList(),
    )

internal fun deriveCatalogScreenModel(
    input: CatalogScreenModelInput,
    revisionIndex: CatalogRevisionIndex? = null,
): CatalogScreenModel {
    val matchingIndex = revisionIndex?.takeIf { it.catalog === input.catalog }
    val ordered = matchingIndex?.newestItems ?: newest(input.catalog?.items.orEmpty())
    val categoryBase = when (input.categoryId) {
        null -> ordered
        FAVORITES_CATEGORY_ID -> ordered.filter { input.favorites.contains(it) }
        CONTINUE_CATEGORY_ID -> emptyList()
        else -> matchingIndex?.itemsByCategory?.get(input.categoryId)
            ?: ordered.filter { it.categoryId == input.categoryId }
    }
    val visible = if (input.query.isBlank()) {
        categoryBase
    } else {
        categoryBase.filter { item -> item.matchesSearch(input.query) }
    }
    val kind = if (input.type == ContentType.MOVIE) "movie" else "series"
    val normalizedQuery = input.query.trim()
    val continueWatching = input.history.filter { entry ->
        entry.streamKind == kind && entry.isResumable() &&
            (normalizedQuery.isBlank() || entry.title.contains(normalizedQuery, ignoreCase = true))
    }
    val contentKeys = if (visible.isEmpty()) emptyList() else visible.map { item -> "${item.type}:${item.id}" }
    val counts = if (matchingIndex != null) {
        CatalogCategoryCounts(
            all = matchingIndex.newestItems.size,
            favorites = countCatalogFavorites(matchingIndex.itemByKey, input.favorites, input.type),
            recent = input.history.count { it.streamKind == kind && it.isResumable() },
            byCategory = matchingIndex.categoryItemCounts,
        )
    } else {
        deriveCatalogCategoryCounts(input.catalog, input.favorites, input.history, input.type)
    }
    return CatalogScreenModel(
        visible = visible,
        continueWatching = continueWatching,
        contentKeys = contentKeys,
        contentKeyIndex = indexContentKeys(contentKeys),
        counts = counts,
    )
}

internal fun indexContentKeys(contentKeys: List<String>): Map<String, Int> {
    val indexByKey = HashMap<String, Int>(contentKeys.size)
    contentKeys.forEachIndexed { index, key ->
        if (!indexByKey.containsKey(key)) indexByKey[key] = index
    }
    return indexByKey
}

internal fun deriveFavoriteCatalogProjection(
    input: FavoriteCatalogProjectionInput,
): List<ContentItem> = input.catalogs.values.asSequence()
    .flatMap { it.items.asSequence() }
    .filter { item -> "${item.type.name}:${item.id}" in input.favorites }
    .distinctBy { item -> "${item.type.name}:${item.id}" }
    .toList()

internal fun deriveLiveCatalogProjection(
    input: LiveCatalogProjectionInput,
): List<ContentItem> {
    val items = input.catalog?.items.orEmpty()
    val query = input.query.trim()
    if (input.categoryId == null && query.isEmpty()) return items
    val scoped = if (input.categoryId == VIRTUAL_FOREIGN_SPORTS_CATEGORY_ID) {
        liveCategoryItems(
            items = items,
            categoryId = input.categoryId,
            virtualChannelIds = input.virtualChannelIds,
        )
    } else {
        items.filter { item ->
            liveCategoryMatches(
                item = item,
                selectedId = input.categoryId,
                virtualChannelIds = input.virtualChannelIds,
                isFavorite = input.favorites::contains,
            )
        }
    }
    return scoped.filter { item -> item.matchesSearchNormalized(query) }
}

internal fun deriveHomeContentModel(input: HomeContentModelInput): HomeContentSnapshot {
    val movies = newest(input.movieCatalog?.items.orEmpty())
    val series = newest(input.seriesCatalog?.items.orEmpty())
    val live = input.liveCatalog?.items.orEmpty()
    val smartHome = buildSmartHomeRecommendations(
        movies = movies,
        series = series,
        live = live,
        history = input.history,
        favorites = input.favorites,
    )
    return HomeContentSnapshot(
        movies = movies,
        series = series,
        live = live,
        continueWatching = smartHome.continueWatching,
        lastLive = smartHome.lastLive,
        becauseYouWatched = smartHome.becauseYouWatched,
        suggested = smartHome.suggested,
        personalizedLive = smartHome.personalizedLive,
        popularMovies = smartHome.popularMovies,
        popularSeries = smartHome.popularSeries,
        featuredCandidates = smartHome.featuredCandidates,
    )
}

private data class KeyedFavoriteProjection(
    val input: FavoriteCatalogProjectionInput,
    val items: List<ContentItem>,
)

/**
 * Identity-keyed projection result. The items list is intentionally not part of equality; Compose
 * must not deep-compare a full Live catalog merely to decide whether a projection completed.
 */
internal class LiveCatalogProjectionResult(
    val input: LiveCatalogProjectionInput,
    val items: List<ContentItem>,
)

internal fun LiveCatalogProjectionResult.exactItemsFor(
    input: LiveCatalogProjectionInput,
): List<ContentItem>? = takeIf { this.input == input }?.items

private data class KeyedLiveProjection(
    val input: LiveCatalogProjectionInput,
    val items: List<ContentItem>,
)

/** Profile-owned, bounded derived-model cache. */
internal class CatalogScreenEntryModelStore(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val catalogBuilder: (CatalogScreenModelInput) -> CatalogScreenModel = ::deriveCatalogScreenModel,
    private val indexedCatalogBuilder: ((CatalogScreenModelInput, CatalogRevisionIndex) -> CatalogScreenModel)? = null,
    private val homeBuilder: (HomeContentModelInput) -> HomeContentSnapshot = ::deriveHomeContentModel,
    private val liveBuilder: (LiveCatalogProjectionInput) -> List<ContentItem> =
        ::deriveLiveCatalogProjection,
    private val revisionIndexBuilder: (Catalog?) -> CatalogRevisionIndex = CatalogRevisionIndex::build,
) {
    private val lock = Any()
    private val catalogModels = EnumMap<MainDestination, KeyedCatalogScreenModel>(MainDestination::class.java)
    private val latestCatalogInputs = EnumMap<MainDestination, CatalogScreenModelInput>(MainDestination::class.java)
    private val catalogRevisionIndexes = EnumMap<MainDestination, CatalogRevisionIndex>(MainDestination::class.java)
    private val latestRevisionCatalogs = EnumMap<MainDestination, Catalog?>(MainDestination::class.java)
    private var catalogRevisionEpoch = 0L
    private var homeModel: KeyedHomeContentModel? = null
    private var homePresentationFallback: KeyedHomeContentModel? = null
    private var latestHomeInput: HomeContentModelInput? = null
    private var favoriteProjection: KeyedFavoriteProjection? = null
    private var latestFavoriteInput: FavoriteCatalogProjectionInput? = null
    private var liveProjection: KeyedLiveProjection? = null
    private var latestLiveInput: LiveCatalogProjectionInput? = null

    fun cachedCatalog(input: CatalogScreenModelInput): KeyedCatalogScreenModel? = synchronized(lock) {
        catalogModels[input.destination]?.takeIf { it.input == input }
    }

    fun lastGoodCatalog(destination: MainDestination): KeyedCatalogScreenModel? = synchronized(lock) {
        catalogModels[destination]
    }

    suspend fun catalog(input: CatalogScreenModelInput): KeyedCatalogScreenModel {
        synchronized(lock) {
            latestCatalogInputs[input.destination] = input
            latestRevisionCatalogs[input.destination] = input.catalog
            catalogModels[input.destination]?.takeIf { it.input == input }
        }?.let { return it }
        val revisionIndex = indexedCatalogBuilder?.let { revisionIndex(input) }
        val derived = withContext(dispatcher) {
            if (revisionIndex == null) {
                catalogBuilder(input)
            } else {
                requireNotNull(indexedCatalogBuilder).invoke(input, revisionIndex)
            }
        }
        val keyed = KeyedCatalogScreenModel(input, derived)
        return synchronized(lock) {
            catalogModels[input.destination]
                ?.takeIf { it.input == input }
                ?: keyed.also {
                    if (latestCatalogInputs[input.destination] == input) {
                        catalogModels[input.destination] = it
                    }
                }
        }
    }

    private suspend fun revisionIndex(input: CatalogScreenModelInput): CatalogRevisionIndex {
        val catalog = input.catalog
        val startEpoch: Long
        synchronized(lock) {
            catalogRevisionIndexes[input.destination]
                ?.takeIf { it.catalog === catalog }
                ?.let { return it }
            startEpoch = catalogRevisionEpoch
        }
        val built = withContext(dispatcher) { revisionIndexBuilder(catalog) }
        return synchronized(lock) {
            // A clear() or a newer catalog revision that completed while this build was suspended
            // must not be repopulated or evicted by the late result.
            if (
                startEpoch == catalogRevisionEpoch &&
                latestRevisionCatalogs[input.destination] === catalog
            ) {
                catalogRevisionIndexes[input.destination] = built
            }
            built
        }
    }

    fun cachedFavoriteProjection(input: FavoriteCatalogProjectionInput): List<ContentItem>? =
        synchronized(lock) {
            latestFavoriteInput = input
            favoriteProjection?.takeIf { it.input == input }?.items
        }

    fun lastGoodFavoriteProjection(
        catalogs: Map<ContentType, Catalog>,
    ): List<ContentItem>? = synchronized(lock) {
        favoriteProjection?.takeIf { it.input.catalogs === catalogs }?.items
    }

    suspend fun favoriteProjection(input: FavoriteCatalogProjectionInput): List<ContentItem> {
        synchronized(lock) {
            latestFavoriteInput = input
            favoriteProjection?.takeIf { it.input == input }
        }?.let { return it.items }
        val derived = withContext(dispatcher) { deriveFavoriteCatalogProjection(input) }
        return synchronized(lock) {
            favoriteProjection
                ?.takeIf { it.input == input }
                ?.items
                ?: derived.also {
                    if (latestFavoriteInput == input) {
                        favoriteProjection = KeyedFavoriteProjection(input, it)
                    }
                }
        }
    }

    fun cachedLiveProjection(
        input: LiveCatalogProjectionInput,
    ): LiveCatalogProjectionResult? = synchronized(lock) {
        latestLiveInput = input
        liveProjection?.takeIf { it.input == input }?.let {
            LiveCatalogProjectionResult(it.input, it.items)
        }
    }

    fun lastGoodLiveProjection(catalog: Catalog?): List<ContentItem>? = synchronized(lock) {
        liveProjection?.takeIf { it.input.catalog === catalog }?.items
    }

    suspend fun liveProjection(
        input: LiveCatalogProjectionInput,
    ): LiveCatalogProjectionResult {
        synchronized(lock) {
            latestLiveInput = input
            liveProjection?.takeIf { it.input == input }
        }?.let { return LiveCatalogProjectionResult(it.input, it.items) }
        val derived = withContext(dispatcher) { liveBuilder(input) }
        return synchronized(lock) {
            liveProjection
                ?.takeIf { it.input == input }
                ?.let { LiveCatalogProjectionResult(it.input, it.items) }
                ?: derived.also {
                    if (latestLiveInput == input) {
                        liveProjection = KeyedLiveProjection(input, it)
                    }
                }.let { LiveCatalogProjectionResult(input, it) }
        }
    }

    fun cachedHome(input: HomeContentModelInput): KeyedHomeContentModel? = synchronized(lock) {
        // Register the current profile-owned input before presentation asks for last-good.
        // This lets a fresh store expose a cheap current-input fallback without sharing state.
        latestHomeInput = input
        homeModel?.takeIf { it.input == input }
    }

    fun lastGoodHome(): KeyedHomeContentModel? = synchronized(lock) {
        val input = latestHomeInput ?: return@synchronized homeModel
        homeModel
            ?.takeIf { it.input == input }
            ?: homePresentationFallback
                ?.takeIf { it.input == input }
            ?: KeyedHomeContentModel(
                input = input,
                model = initialHomePresentation(
                    input = input,
                    continueWatching = retainableHomeContinueWatching(homeModel, input),
                ),
                isFirstFrameFallback = true,
            ).also { homePresentationFallback = it }
    }

    suspend fun home(input: HomeContentModelInput): KeyedHomeContentModel {
        synchronized(lock) {
            latestHomeInput = input
            homeModel?.takeIf { it.input == input }
        }?.let { return it }
        val startedNs = System.nanoTime()
        val derived = withContext(dispatcher) { homeBuilder(input) }
        hulkPerfLog {
            "homeModel movies=${input.movieCatalog?.items?.size ?: 0} " +
                "series=${input.seriesCatalog?.items?.size ?: 0} " +
                "live=${input.liveCatalog?.items?.size ?: 0} ms=" +
                "${(System.nanoTime() - startedNs) / 1_000_000}"
        }
        val keyed = KeyedHomeContentModel(input, derived)
        return synchronized(lock) {
            homeModel
                ?.takeIf { it.input == input }
                ?: keyed.also {
                    if (latestHomeInput == input) {
                        homeModel = it
                        homePresentationFallback = null
                    }
                }
        }
    }

    /** Releases heavy derived payloads while keeping the owning profile's navigation store alive. */
    fun clear() {
        synchronized(lock) {
            catalogRevisionEpoch += 1L
            catalogModels.clear()
            latestCatalogInputs.clear()
            catalogRevisionIndexes.clear()
            latestRevisionCatalogs.clear()
            homeModel = null
            homePresentationFallback = null
            latestHomeInput = null
            favoriteProjection = null
            latestFavoriteInput = null
            liveProjection = null
            latestLiveInput = null
        }
    }
}
