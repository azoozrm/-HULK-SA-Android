package sa.hulksa.player.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import sa.hulksa.player.data.AccountProfileStateScope
import sa.hulksa.player.data.AccountProfileStateStore
import sa.hulksa.player.data.LegacyProfileStatePolicy
import sa.hulksa.player.data.LocalEpisodeNotification
import sa.hulksa.player.data.LocalNotificationItem
import sa.hulksa.player.data.playbackIsCompleted
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.ui.components.BoxedCardArtworkBadge

/**
 * One stable Home content row. Keys are the LazyColumn identities and navigation-memory values;
 * labels are the accepted Home wording and must not be renamed by customization. The order below is
 * the owner-approved default order (R09) and is the migration append order for saved orders that
 * predate a row.
 */
internal data class HomeSectionDefinition(
    val key: String,
    val label: String,
)

internal val HOME_SECTION_DEFINITIONS = listOf(
    HomeSectionDefinition("continue", "متابعة المشاهدة"),
    HomeSectionDefinition("favorite-live", "قنواتك المفضلة"),
    HomeSectionDefinition("favorite-vod", "المفضلة"),
    HomeSectionDefinition("new-episodes", "حلقات جديدة لك"),
    HomeSectionDefinition("recent-movies", "احدث اضافات NEO 4K — افلام"),
    HomeSectionDefinition("recent-series", "احدث اضافات NEO 4K — مسلسلات"),
    HomeSectionDefinition("because-watched", "لانك شاهدت"),
    HomeSectionDefinition("recommended", "مقترح لك"),
    HomeSectionDefinition("popular-live", "قنوات مقترحة لك"),
    HomeSectionDefinition("top-movies", "الاعلى تقييما — افلام"),
    HomeSectionDefinition("top-series", "الاعلى تقييما — مسلسلات"),
    HomeSectionDefinition("downloads", "التنزيلات الجارية"),
)

internal val HOME_DEFAULT_SECTION_ORDER: List<String> =
    HOME_SECTION_DEFINITIONS.map(HomeSectionDefinition::key)

private val HOME_SECTION_KEYS: Set<String> = HOME_DEFAULT_SECTION_ORDER.toSet()
private val HOME_SECTION_LABELS: Map<String, String> =
    HOME_SECTION_DEFINITIONS.associate { it.key to it.label }

internal data class HomeSectionCustomization(
    val order: List<String> = HOME_DEFAULT_SECTION_ORDER,
    val hidden: Set<String> = emptySet(),
)

/**
 * One effective Home row for both rendering and focus. [hidden] is the customer's intentional
 * preference; [visible] additionally requires current content, so an unavailable section never
 * creates a blank row and a hidden section keeps its committed position for later restoration.
 */
internal data class HomeSectionRow(
    val key: String,
    val label: String,
    val hidden: Boolean,
    val hasContent: Boolean,
    val visible: Boolean,
)

/** Bounded Home rails; the full collection remains in the existing destinations. */
internal const val HOME_SAVED_FAVORITES_LIMIT = 28
internal const val HOME_NEW_EPISODES_LIMIT = 20

internal data class HomeNewEpisodeItem(
    val series: ContentItem,
    val event: LocalEpisodeNotification,
    val episodeCount: Int,
)

/**
 * Saved VOD favorites only. Live channels keep their separate `favorite-live` row. The input is
 * the existing favorites projection, so ordering and stable identities are the established ones.
 */
internal fun homeSavedFavoriteItems(
    items: List<ContentItem>,
    limit: Int = HOME_SAVED_FAVORITES_LIMIT,
): List<ContentItem> = items.asSequence()
    .filter { it.type == ContentType.MOVIE || it.type == ContentType.SERIES }
    .distinctBy { "${it.type}:${it.id}" }
    .take(limit.coerceAtLeast(0))
    .toList()

/**
 * Bounded profile-qualified series targets for the Home new-episode row. The complete profile
 * series catalog is the authoritative metadata source when it is already loaded; the bounded Home
 * presentation subset is deliberately not used, so a genuine event for a series outside that
 * subset stays eligible. While the complete catalog is not loaded yet, the existing stored
 * notification target (the same target notification opening uses) is the cached metadata. Once the
 * complete catalog is available, a series that is no longer present is omitted instead of being
 * resurrected from stale notification data.
 */
internal fun resolveHomeNewEpisodeSeriesTargets(
    notifications: List<LocalNotificationItem>,
    subscribedSeriesIds: Set<Int>,
    activeAccountId: String?,
    activeProfileId: String,
    seriesCatalog: List<ContentItem>?,
): Map<Int, ContentItem> {
    if (activeAccountId.isNullOrBlank() || activeProfileId.isBlank()) return emptyMap()
    if (subscribedSeriesIds.isEmpty()) return emptyMap()
    val catalogById = seriesCatalog?.asSequence()
        ?.filter { it.type == ContentType.SERIES }
        ?.associateBy(ContentItem::id)
    val targets = LinkedHashMap<Int, ContentItem>()
    notifications.asSequence()
        .filterIsInstance<LocalNotificationItem.Episode>()
        .map { it.notification }
        .filter { event ->
            event.seriesId > 0 &&
                event.accountId == activeAccountId &&
                event.profileId == activeProfileId &&
                event.seriesId in subscribedSeriesIds &&
                event.seriesId !in targets
        }
        .forEach { event ->
            val resolved = catalogById?.get(event.seriesId) ?: if (seriesCatalog == null) {
                storedNotificationSeriesTarget(event)
            } else {
                null
            }
            if (resolved != null) targets[event.seriesId] = resolved
        }
    return targets
}

private fun storedNotificationSeriesTarget(event: LocalEpisodeNotification): ContentItem? {
    if (event.seriesName.isBlank()) return null
    return ContentItem(
        id = event.seriesId,
        name = event.seriesName,
        categoryId = event.categoryId,
        type = ContentType.SERIES,
        posterUrl = event.posterUrl,
        rating = null,
        year = null,
        containerExtension = null,
    )
}

/**
 * Completed-episode index for the Home new-episode row, derived from the existing persisted
 * playback completion policy and existing history identity. Only genuine completion hides a card;
 * opening details, starting playback or partial progress stays eligible. A history entry is matched
 * to an event by the persisted series identity plus either the episode stream id or the
 * season/episode numbers the playback record already carries. Entries without a persisted series
 * identity are never treated as completed, so the row can never hide a card speculatively.
 */
internal class HomeCompletedEpisodeIndex(history: List<HistoryEntry>) {
    private val completedEpisodeIds: Set<Pair<Int, Int>>
    private val completedEpisodeNumbers: Set<Triple<Int, Int, Int>>

    init {
        val completedSeriesEntries = history.asSequence()
            .filter { entry ->
                !entry.isLive &&
                    entry.parentContentId != null &&
                    (
                        entry.streamKind.equals("series", ignoreCase = true) ||
                            entry.key.startsWith("SERIES:")
                        ) &&
                    playbackIsCompleted(entry.positionMs, entry.durationMs)
            }
            .toList()
        completedEpisodeIds = completedSeriesEntries.mapNotNullTo(hashSetOf()) { entry ->
            val seriesId = entry.parentContentId ?: return@mapNotNullTo null
            entry.streamId.takeIf { it > 0 }?.let { episodeId -> seriesId to episodeId }
        }
        completedEpisodeNumbers = completedSeriesEntries.mapNotNullTo(hashSetOf()) { entry ->
            val seriesId = entry.parentContentId ?: return@mapNotNullTo null
            val season = entry.season?.takeIf { it > 0 } ?: return@mapNotNullTo null
            val episode = entry.episodeNumber?.takeIf { it > 0 } ?: return@mapNotNullTo null
            Triple(seriesId, season, episode)
        }
    }

    fun isCompleted(event: LocalEpisodeNotification): Boolean {
        val episodeId = event.episodeId
        if (episodeId != null && event.seriesId to episodeId in completedEpisodeIds) return true
        if (event.seasonNumber <= 0 || event.episodeNumber <= 0) return false
        return Triple(event.seriesId, event.seasonNumber, event.episodeNumber) in
            completedEpisodeNumbers
    }
}

/**
 * One card per series with at least one remaining eligible detected episode. Equivalent
 * notification events for the same logical episode are grouped *before* eligibility is decided:
 * the stored stable key, the same valid season/episode numbers, or the same provider episode id
 * (only while the numbers do not conflict) make one logical episode. If any equivalent event is
 * read or its viewing is completed, that logical episode is suppressed; otherwise it is counted
 * exactly once. Read or completed duplicates therefore cannot keep a hidden episode on Home.
 * [seriesById] is the bounded resolver output above, so eligibility is not limited by the compact
 * Home catalog. Disabled notifications, unsubscribed series and unresolved series are omitted
 * instead of being inferred. The footer is the highest season/episode among the remaining logical
 * episodes, never the newest notification timestamp; series keep the newest-remaining order and the
 * 20-series cap is applied after eligibility and grouping.
 */
internal fun homeNewEpisodeItems(
    notifications: List<LocalNotificationItem>,
    seriesById: Map<Int, ContentItem>,
    subscribedSeriesIds: Set<Int>,
    enabled: Boolean,
    history: List<HistoryEntry> = emptyList(),
    limit: Int = HOME_NEW_EPISODES_LIMIT,
): List<HomeNewEpisodeItem> {
    if (!enabled || subscribedSeriesIds.isEmpty() || seriesById.isEmpty()) return emptyList()
    val completedIndex = HomeCompletedEpisodeIndex(history)
    val eventsBySeries = LinkedHashMap<Int, MutableList<LocalEpisodeNotification>>()
    notifications.asSequence()
        .filterIsInstance<LocalNotificationItem.Episode>()
        .map(LocalNotificationItem.Episode::notification)
        .filter { event -> event.seriesId in subscribedSeriesIds && event.seriesId in seriesById }
        .forEach { event ->
            eventsBySeries.getOrPut(event.seriesId) { mutableListOf() } += event
        }
    val cards = eventsBySeries.entries.mapNotNull { (seriesId, events) ->
        val pending = homePendingLogicalEpisodes(events, completedIndex)
        if (pending.isEmpty()) return@mapNotNull null
        val series = seriesById[seriesId] ?: return@mapNotNull null
        HomeSeriesNewEpisodes(
            series = series,
            pending = pending,
            firstEventIndex = pending.minOf(HomePendingEpisode::firstEventIndex),
        )
    }
    return cards.asSequence()
        .sortedBy(HomeSeriesNewEpisodes::firstEventIndex)
        .take(limit.coerceAtLeast(0))
        .map { card ->
            HomeNewEpisodeItem(
                series = card.series,
                event = card.pending.maxWithOrNull(HOME_PENDING_EPISODE_ORDER)?.event
                    ?: card.pending.first().event,
                episodeCount = card.pending.size,
            )
        }
        .toList()
}

private data class HomeSeriesNewEpisodes(
    val series: ContentItem,
    val pending: List<HomePendingEpisode>,
    val firstEventIndex: Int,
)

private data class HomeLogicalEpisode(
    val events: List<LocalEpisodeNotification>,
    val firstEventIndex: Int,
)

private data class HomePendingEpisode(
    val event: LocalEpisodeNotification,
    val firstEventIndex: Int,
)

private val HOME_EPISODE_ORDER: Comparator<LocalEpisodeNotification> =
    compareBy(LocalEpisodeNotification::seasonNumber, LocalEpisodeNotification::episodeNumber)

private val HOME_PENDING_EPISODE_ORDER: Comparator<HomePendingEpisode> =
    compareBy({ it.event.seasonNumber }, { it.event.episodeNumber })

/**
 * Equivalence classes for the stored events of one series. Events are merged transitively by the
 * existing stable episode key, by identical valid season/episode identity, and by the same provider
 * episode id. Two events that both carry valid but different season/episode numbers are never merged
 * by id, so unrelated episodes cannot collapse into one count.
 */
private fun homeLogicalEpisodeGroups(
    events: List<LocalEpisodeNotification>,
): List<HomeLogicalEpisode> {
    if (events.isEmpty()) return emptyList()
    val parent = IntArray(events.size) { it }

    fun find(index: Int): Int {
        var root = index
        while (parent[root] != root) root = parent[root]
        var current = index
        while (parent[current] != current) {
            val next = parent[current]
            parent[current] = root
            current = next
        }
        return root
    }

    fun union(first: Int, second: Int) {
        val firstRoot = find(first)
        val secondRoot = find(second)
        if (firstRoot != secondRoot) parent[secondRoot] = firstRoot
    }

    val firstByStableKey = HashMap<String, Int>()
    val firstByNumber = HashMap<Pair<Int, Int>, Int>()
    val firstByEpisodeId = HashMap<Int, Int>()

    events.forEachIndexed { index, event ->
        event.episodeStableKey.trim().takeIf(String::isNotEmpty)?.let { stableKey ->
            val previous = firstByStableKey[stableKey]
            if (previous == null) {
                firstByStableKey[stableKey] = index
            } else {
                union(previous, index)
            }
        }
        val hasValidNumbers = event.seasonNumber > 0 && event.episodeNumber > 0
        if (hasValidNumbers) {
            val number = event.seasonNumber to event.episodeNumber
            val previous = firstByNumber[number]
            if (previous == null) {
                firstByNumber[number] = index
            } else {
                union(previous, index)
            }
        }
        event.episodeId?.takeIf { it > 0 }?.let { episodeId ->
            val previous = firstByEpisodeId[episodeId]
            if (previous == null) {
                firstByEpisodeId[episodeId] = index
            } else {
                val previousEvent = events[previous]
                val previousHasValidNumbers =
                    previousEvent.seasonNumber > 0 && previousEvent.episodeNumber > 0
                val sameNumbers = previousEvent.seasonNumber == event.seasonNumber &&
                    previousEvent.episodeNumber == event.episodeNumber
                if (!previousHasValidNumbers || !hasValidNumbers || sameNumbers) {
                    union(previous, index)
                }
            }
        }
    }

    val groups = LinkedHashMap<Int, MutableList<Pair<Int, LocalEpisodeNotification>>>()
    events.forEachIndexed { index, event ->
        groups.getOrPut(find(index)) { mutableListOf() } += index to event
    }
    return groups.values.map { members ->
        HomeLogicalEpisode(
            events = members.map { it.second },
            firstEventIndex = members.minOf { it.first },
        )
    }
}

/**
 * Remaining logical episodes of one series: a logical episode is suppressed when any equivalent
 * notification is read or when the authoritative playback history confirms completion.
 */
private fun homePendingLogicalEpisodes(
    events: List<LocalEpisodeNotification>,
    completedIndex: HomeCompletedEpisodeIndex,
): List<HomePendingEpisode> = homeLogicalEpisodeGroups(events).mapNotNull { group ->
    val suppressed = group.events.any { it.read } || group.events.any(completedIndex::isCompleted)
    if (suppressed) {
        null
    } else {
        group.events.maxWithOrNull(HOME_EPISODE_ORDER)?.let { newest ->
            HomePendingEpisode(event = newest, firstEventIndex = group.firstEventIndex)
        }
    }
}

/**
 * Approved multiple-episode indicator. One remaining episode keeps the existing season/episode
 * footer only; two uses the Arabic dual form; 3..10 the plural form and 11+ the singular form.
 */
internal fun homeNewEpisodeCountLabel(count: Int): String? = when {
    count <= 1 -> null
    count == 2 -> "حلقتان جديدتان"
    count <= 10 -> "$count حلقات جديدة"
    else -> "$count حلقة جديدة"
}

/**
 * Passive artwork badge for the Home new-episode card: the short visible number plus the full
 * Arabic phrase for accessibility. Exactly one pending episode returns null and reserves nothing.
 */
internal fun homeNewEpisodeArtworkBadge(count: Int): BoxedCardArtworkBadge? =
    homeNewEpisodeCountLabel(count)?.let { description ->
        BoxedCardArtworkBadge(text = count.toString(), contentDescription = description)
    }

internal fun homeNewEpisodeLabel(event: LocalEpisodeNotification): String =
    if (event.seasonNumber > 0 && event.episodeNumber > 0) {
        "الموسم ${event.seasonNumber} • الحلقة ${event.episodeNumber}"
    } else {
        "حلقة جديدة"
    }

/**
 * Known keys in committed order, then genuinely new rows appended in the stable definition order.
 * Unknown/corrupt persisted keys and duplicates cannot create phantom rows or reset the order.
 */
internal fun normalizeHomeSectionOrder(committed: List<String>): List<String> {
    val known = committed.asSequence()
        .filter { it in HOME_SECTION_KEYS }
        .distinct()
        .toList()
    val seen = known.toHashSet()
    return known + HOME_DEFAULT_SECTION_ORDER.filterNot { it in seen }
}

internal fun normalizeHiddenHomeSectionKeys(hidden: Set<String>): Set<String> =
    hidden.asSequence().filter { it in HOME_SECTION_KEYS }.toSet()

/**
 * One stale-callback gate for the Home manager. A callback may change local presentation or
 * persisted state only while its captured authenticated account/profile scope is still the active
 * scope and the Home interaction session is alive.
 */
internal fun canApplyHomeSectionCustomization(
    hasActiveManagerSession: Boolean,
    capturedScope: AccountProfileStateScope?,
    currentScope: AccountProfileStateScope?,
): Boolean = hasActiveManagerSession &&
    capturedScope != null &&
    capturedScope == currentScope

internal fun homeSectionRows(
    customization: HomeSectionCustomization,
    availableKeys: Set<String>,
): List<HomeSectionRow> {
    val hiddenKeys = normalizeHiddenHomeSectionKeys(customization.hidden)
    return normalizeHomeSectionOrder(customization.order).map { key ->
        val hasContent = key in availableKeys
        HomeSectionRow(
            key = key,
            label = HOME_SECTION_LABELS.getValue(key),
            hidden = key in hiddenKeys,
            hasContent = hasContent,
            visible = hasContent && key !in hiddenKeys,
        )
    }
}

/** Committed visible order before content availability is considered; used by row removal focus. */
internal fun homeSectionCustomizationVisibleOrder(
    customization: HomeSectionCustomization,
): List<String> {
    val hiddenKeys = normalizeHiddenHomeSectionKeys(customization.hidden)
    return normalizeHomeSectionOrder(customization.order).filterNot { it in hiddenKeys }
}

internal fun decodeHomeSectionKeys(raw: String?): List<String> = raw
    .orEmpty()
    .split(',')
    .map(String::trim)
    .filter(String::isNotBlank)
    .distinct()

internal fun encodeHomeSectionKeys(keys: Collection<String>): String =
    keys.filter(String::isNotBlank).distinct().joinToString(",")

/** Moves one stable Home row; unknown keys or an out-of-range target leave the order unchanged. */
internal fun moveHomeSectionKey(
    keys: List<String>,
    sectionKey: String,
    targetIndex: Int,
): List<String> {
    val from = keys.indexOf(sectionKey)
    if (from < 0 || keys.isEmpty()) return keys
    val to = targetIndex.coerceIn(0, keys.lastIndex)
    if (to == from) return keys
    return keys.toMutableList().apply { add(to, removeAt(from)) }
}

/** One laid-out manager row in viewport coordinates, keyed by the stable section key. */
internal data class HomeSectionRowViewportItem(
    val key: String,
    val offset: Int,
    val size: Int,
)

/**
 * Smallest non-animated scroll delta that makes the moving row completely visible inside the
 * manager list viewport, resolved by stable row identity rather than a list index. Null means the
 * row is not laid out at all (the caller scrolls to its item index); zero means it is already fully
 * visible. A row that is laid out but clipped by an edge still returns the exact deficit, so it can
 * never stay attached half-hidden at the upper or lower boundary.
 */
internal fun homeSectionRevealScrollDelta(
    visibleRows: List<HomeSectionRowViewportItem>,
    sectionKey: String,
    viewportStart: Int,
    viewportEnd: Int,
): Int? {
    val row = visibleRows.firstOrNull { it.key == sectionKey } ?: return null
    return when {
        row.offset < viewportStart -> row.offset - viewportStart
        row.offset + row.size > viewportEnd -> row.offset + row.size - viewportEnd
        else -> 0
    }
}

/**
 * One interaction draft for the Home manager. TV confirmation and phone drop commit exactly once;
 * BACK/cancellation restores the committed order and never persists the interrupted draft.
 */
internal class HomeSectionOrderDraft(committedKeys: List<String>) {
    var committedKeys by mutableStateOf(committedKeys.distinct())
        private set

    private var draftKeys by mutableStateOf<List<String>?>(null)

    val isMoving: Boolean get() = draftKeys != null
    val displayKeys: List<String> get() = draftKeys ?: committedKeys

    fun reset(committedKeys: List<String>) {
        this.committedKeys = committedKeys.distinct()
        draftKeys = null
    }

    fun start() {
        draftKeys = committedKeys
    }

    fun move(sectionKey: String, targetIndex: Int) {
        val current = draftKeys ?: return
        val moved = moveHomeSectionKey(current, sectionKey, targetIndex)
        if (moved != current) draftKeys = moved
    }

    fun commit(): List<String>? {
        val draft = draftKeys ?: return null
        committedKeys = draft
        draftKeys = null
        return draft
    }

    fun cancel() {
        draftKeys = null
    }
}

private const val HOME_SECTION_CUSTOMIZATION_PREFS = "home_section_customization"
private const val HOME_SECTION_ORDER_KEY = "order_keys"
private const val HOME_SECTION_HIDDEN_KEY = "hidden_keys"

private class HomeSectionCustomizationStore(context: Context) {
    private val state = AccountProfileStateStore(
        context = context.applicationContext,
        basePreferencesName = HOME_SECTION_CUSTOMIZATION_PREFS,
        legacyPolicy = LegacyProfileStatePolicy.CLEAR,
    )

    fun customization(): HomeSectionCustomization = HomeSectionCustomization(
        order = normalizeHomeSectionOrder(
            decodeHomeSectionKeys(state.read(HOME_SECTION_ORDER_KEY)),
        ),
        hidden = normalizeHiddenHomeSectionKeys(
            decodeHomeSectionKeys(state.read(HOME_SECTION_HIDDEN_KEY)).toSet(),
        ),
    )

    fun save(scope: AccountProfileStateScope?, customization: HomeSectionCustomization) {
        val order = encodeHomeSectionKeys(normalizeHomeSectionOrder(customization.order))
        val hidden = encodeHomeSectionKeys(
            normalizeHiddenHomeSectionKeys(customization.hidden).sorted(),
        )
        if (scope == null) {
            state.write(HOME_SECTION_ORDER_KEY, order)
            state.write(HOME_SECTION_HIDDEN_KEY, hidden)
        } else {
            state.write(scope, HOME_SECTION_ORDER_KEY, order)
            state.write(scope, HOME_SECTION_HIDDEN_KEY, hidden)
        }
    }

    fun activeScope(): AccountProfileStateScope? = state.activeScope()

    fun removeProfile(accountId: String, profileId: String) {
        state.remove(accountId, profileId, HOME_SECTION_ORDER_KEY, HOME_SECTION_HIDDEN_KEY)
    }

    companion object {
        @Volatile
        private var instance: HomeSectionCustomizationStore? = null

        fun get(context: Context): HomeSectionCustomizationStore = instance ?: synchronized(this) {
            instance ?: HomeSectionCustomizationStore(context.applicationContext).also {
                instance = it
            }
        }
    }
}

internal fun Context.homeSectionCustomization(): HomeSectionCustomization =
    HomeSectionCustomizationStore.get(this).customization()

internal fun Context.saveHomeSectionCustomization(
    scope: AccountProfileStateScope?,
    customization: HomeSectionCustomization,
) {
    HomeSectionCustomizationStore.get(this).save(scope, customization)
}

internal fun Context.homeSectionStateScope(): AccountProfileStateScope? =
    HomeSectionCustomizationStore.get(this).activeScope()

internal fun Context.removeHomeSectionCustomizationProfileState(
    accountId: String,
    profileId: String,
) {
    HomeSectionCustomizationStore.get(this).removeProfile(accountId, profileId)
}
