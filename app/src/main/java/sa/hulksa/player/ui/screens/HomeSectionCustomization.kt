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
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

/**
 * One stable Home content row. Keys are the LazyColumn identities and navigation-memory values;
 * labels are the accepted Home wording and must not be renamed by customization.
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
    HomeSectionDefinition("downloads", "التنزيلات الجارية"),
    HomeSectionDefinition("because-watched", "لانك شاهدت"),
    HomeSectionDefinition("recommended", "مقترح لك"),
    HomeSectionDefinition("recent-movies", "احدث اضافات NEO 4K — افلام"),
    HomeSectionDefinition("recent-series", "احدث اضافات NEO 4K — مسلسلات"),
    HomeSectionDefinition("top-movies", "الاعلى تقييما — افلام"),
    HomeSectionDefinition("top-series", "الاعلى تقييما — مسلسلات"),
    HomeSectionDefinition("popular-live", "قنوات مقترحة لك"),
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
 * Distinct resolvable series with a genuinely detected new-episode event. The existing local
 * notification list is already newest-first and profile-scoped; the first event per series is the
 * truthful latest one. [seriesById] is the bounded resolver output above, so eligibility is not
 * limited by the compact Home catalog. Disabled notifications, unsubscribed series and unresolved
 * series are omitted instead of being inferred.
 */
internal fun homeNewEpisodeItems(
    notifications: List<LocalNotificationItem>,
    seriesById: Map<Int, ContentItem>,
    subscribedSeriesIds: Set<Int>,
    enabled: Boolean,
    limit: Int = HOME_NEW_EPISODES_LIMIT,
): List<HomeNewEpisodeItem> {
    if (!enabled || subscribedSeriesIds.isEmpty() || seriesById.isEmpty()) return emptyList()
    val seenSeriesIds = hashSetOf<Int>()
    return notifications.asSequence()
        .filterIsInstance<LocalNotificationItem.Episode>()
        .map { it.notification }
        .filter { event ->
            event.seriesId in subscribedSeriesIds && seenSeriesIds.add(event.seriesId)
        }
        .mapNotNull { event ->
            seriesById[event.seriesId]?.let { item -> HomeNewEpisodeItem(item, event) }
        }
        .take(limit.coerceAtLeast(0))
        .toList()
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
