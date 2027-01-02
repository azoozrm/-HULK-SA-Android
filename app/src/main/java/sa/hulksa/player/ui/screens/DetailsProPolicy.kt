package sa.hulksa.player.ui.screens

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import sa.hulksa.player.data.BareDurationUnit
import sa.hulksa.player.data.parseVodDurationTextMs
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.Episode
import sa.hulksa.player.ui.theme.v6DisplayTitle
import java.util.Locale
import kotlin.math.roundToInt

/** Approved Astra V6 detail landscape fractions: artwork physical LEFT 54%, reading physical RIGHT 49%. */
internal const val V6_DETAILS_ARTWORK_FRACTION: Float = 0.54f
internal const val V6_DETAILS_READING_FRACTION: Float = 0.49f

/** Astra V6 title emphasis: long provider titles use the smaller 2.43rem/1.6 display style. */
internal fun detailsTvLongTitle(title: String): Boolean = title.trim().length > 18

/** Arabic ordinal season labels matching the Astra prototype ("الموسم الاول" / "الموسم الثاني"). */
internal fun detailsTvSeasonTitle(season: Int): String {
    val ordinal = when (season) {
        1 -> "الاول"
        2 -> "الثاني"
        3 -> "الثالث"
        4 -> "الرابع"
        5 -> "الخامس"
        6 -> "السادس"
        7 -> "السابع"
        8 -> "الثامن"
        9 -> "التاسع"
        10 -> "العاشر"
        else -> null
    }
    return if (ordinal != null) "الموسم $ordinal" else "الموسم $season"
}

/** Compact season-count wording for the single Astra metadata line. */
internal fun detailsTvSeasonCountLabel(count: Int): String = when {
    count <= 0 -> ""
    count == 1 -> "موسم واحد"
    count == 2 -> "موسمان"
    count <= 10 -> "$count مواسم"
    else -> "$count موسم"
}

private fun detailsTvArabicDigits(value: String): String = buildString(value.length) {
    for (ch in value) {
        append(
            when (ch) {
                in '0'..'9' -> '\u0660' + (ch - '0')
                else -> ch
            },
        )
    }
}

/** Episode row duration in the Astra compact Arabic-minute style (for example "٤٢ د"). */
internal fun detailsTvEpisodeDurationLabel(raw: String?): String? {
    val parsed = parseVodDurationTextMs(raw, BareDurationUnit.MINUTES)
    if (parsed != null) {
        val totalMinutes = (parsed / 60_000L).coerceAtLeast(1L)
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        val label = when {
            hours > 0L && minutes > 0L -> "${detailsTvArabicDigits(hours.toString())} س ${detailsTvArabicDigits(minutes.toString())} د"
            hours > 0L -> "${detailsTvArabicDigits(hours.toString())} س"
            else -> "${detailsTvArabicDigits(minutes.toString())} د"
        }
        return label
    }
    return raw?.trim()?.takeIf(String::isNotBlank)
}

/** Always-hours resume timestamp matching the Astra saved-progress line ("00:21:33"). */
internal fun detailsTvResumeTimeLabel(positionMs: Long): String {
    val totalSeconds = (positionMs / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

internal fun detailsTvFactRatingLabel(rating: String?): String? {
    val clean = rating?.trim()?.takeIf(String::isNotBlank) ?: return null
    return if ('/' in clean) clean else "$clean / 10"
}

internal fun detailsTvPrimaryActionLabel(hasResume: Boolean): String =
    if (hasResume) "اكمل المشاهدة" else "ابدا المشاهدة"

private val DETAILS_TV_SERIES_PREFIX_YEAR = Regex("""^[(\[]?\s*(?:19|20)\d{2}\s*[)\]]?$""")
private val DETAILS_TV_SERIES_COUNTRY = Regex("""^[(\[]?\s*[A-Za-z]{2,4}\s*[)\]]?$""")
private val DETAILS_TV_EPISODE_SEPARATORS = Regex("""^[\s\-–—:|·•]+|[\s\-–—:|·•]+$""")

/**
 * Display-only TV episode subtitle cleanup: drops redundant repeated series title, year and
 * country tokens while keeping meaningful episode names. Raw provider data and search are never
 * mutated. Generic `الحلقة N`/`Episode N` values collapse to null because the card title already
 * carries the episode number.
 */
internal fun detailsTvUsefulEpisodeTitle(
    rawTitle: String?,
    episodeNumber: Int,
    seriesName: String?,
): String? {
    val original = rawTitle?.trim()?.takeIf(String::isNotBlank) ?: return null
    val cleanedOriginal = v6DisplayTitle(original).trim()
    val generic = listOf(
        "الحلقة $episodeNumber",
        "episode $episodeNumber",
        "ep $episodeNumber",
    )
    fun isGeneric(value: String): Boolean =
        generic.any { it.equals(value.trim(), ignoreCase = true) }
    if (isGeneric(cleanedOriginal)) return null

    val redundantTokens = buildList {
        seriesName?.trim()?.takeIf(String::isNotBlank)?.let { rawSeries ->
            add(rawSeries)
            val displaySeries = v6DisplayTitle(rawSeries).trim()
            if (displaySeries.isNotBlank() && displaySeries != rawSeries) add(displaySeries)
        }
    }.sortedByDescending(String::length)

    var candidate = cleanedOriginal
    // Strip repeated leading series identity (title, optional year, optional country) and the
    // separator that follows it. Repeat to tolerate stacked provider prefixes.
    var changed = true
    while (changed) {
        changed = false
        for (series in redundantTokens) {
            if (!candidate.startsWith(series, ignoreCase = true)) continue
            var rest = candidate.substring(series.length)
            var consumed = false
            // Optional separators, year and country groups directly after the series name.
            while (true) {
                val trimmed = rest.trimStart()
                if (trimmed.length != rest.length) {
                    rest = trimmed
                    consumed = true
                }
                val sepMatch = DETAILS_TV_EPISODE_SEPARATORS.find(rest)
                if (sepMatch != null && sepMatch.range.first == 0 && sepMatch.value.isNotEmpty()) {
                    rest = rest.substring(sepMatch.range.last + 1)
                    consumed = true
                    continue
                }
                if (rest.startsWith("(") || rest.startsWith("[")) {
                    val end = rest.indexOf(')').takeIf { it > 0 }?.plus(1)
                        ?: rest.indexOf(']').takeIf { it > 0 }?.plus(1)
                    if (end != null) {
                        val group = rest.substring(0, end).trim()
                        val inner = group.trim('(', ')', '[', ']').trim()
                        if (DETAILS_TV_SERIES_PREFIX_YEAR.matches("($inner)") ||
                            DETAILS_TV_SERIES_COUNTRY.matches("($inner)")
                        ) {
                            rest = rest.substring(end)
                            consumed = true
                            continue
                        }
                    }
                }
                break
            }
            if (consumed || rest.isBlank() || rest.length != candidate.length - series.length) {
                candidate = DETAILS_TV_EPISODE_SEPARATORS.replace(rest, "").trim()
                changed = true
                break
            }
        }
    }
    // Also drop a leading orphan year/country group left after a non-matching series prefix.
    var groupChanged = true
    while (groupChanged) {
        groupChanged = false
        val trimmed = candidate.trim()
        if (trimmed.startsWith("(") || trimmed.startsWith("[")) {
            val end = trimmed.indexOf(')').takeIf { it > 0 }?.plus(1)
                ?: trimmed.indexOf(']').takeIf { it > 0 }?.plus(1)
            if (end != null) {
                val inner = trimmed.substring(0, end).trim('(', ')', '[', ']').trim()
                if (DETAILS_TV_SERIES_PREFIX_YEAR.matches("($inner)") ||
                    DETAILS_TV_SERIES_COUNTRY.matches("($inner)")
                ) {
                    candidate = DETAILS_TV_EPISODE_SEPARATORS
                        .replace(trimmed.substring(end), "")
                        .trim()
                    groupChanged = true
                }
            }
        }
    }
    if (candidate.isBlank() || isGeneric(candidate)) return null
    redundantTokens.firstOrNull { candidate.equals(it, ignoreCase = true) }?.let { return null }
    return candidate
}

internal data class DetailsProMetrics(
    val horizontalPaddingDp: Int,
    val verticalPaddingDp: Int,
    val heroHeightDp: Int,
    val heroPosterWidthDp: Int,
    val relatedCardWidthDp: Int,
    val titleSizeSp: Int,
    val plotSizeSp: Int,
    val episodeColumns: Int,
    val compactHeight: Boolean,
    val wideLayout: Boolean,
)

internal fun detailsProMetrics(
    screenWidthDp: Int,
    screenHeightDp: Int,
    isTv: Boolean,
): DetailsProMetrics {
    val width = screenWidthDp.coerceAtLeast(1)
    val height = screenHeightDp.coerceAtLeast(1)
    val landscape = width > height
    val compactHeight = height < if (isTv) 500 else 520
    val wideLayout = isTv || width >= 700

    val horizontalPadding = when {
        isTv -> (width / 34f).roundToInt().coerceIn(22, 48)
        width >= 840 -> 30
        width >= 600 -> 24
        else -> 16
    }
    val verticalPadding = when {
        isTv -> (height / 38f).roundToInt().coerceIn(12, 24)
        compactHeight -> 8
        else -> 14
    }
    val heroHeight = when {
        isTv -> (height * .67f).roundToInt().coerceIn(340, 620)
        landscape -> (height * .84f).roundToInt().coerceIn(270, 430)
        width >= 600 -> (height * .56f).roundToInt().coerceIn(380, 560)
        else -> (height * .58f).roundToInt().coerceIn(350, 520)
    }
    val heroPosterWidth = when {
        isTv -> (width * .17f).roundToInt().coerceIn(150, 230)
        width >= 840 -> 174
        width >= 600 -> 152
        landscape -> 118
        else -> 112
    }
    val relatedCardWidth = when {
        isTv -> (width * .145f).roundToInt().coerceIn(128, 176)
        width >= 840 -> 132
        width >= 600 -> 122
        else -> 108
    }
    val titleSize = when {
        isTv && width >= 1280 -> 42
        isTv -> 36
        width >= 840 -> 31
        width >= 600 -> 28
        compactHeight -> 23
        else -> 25
    }
    val plotSize = when {
        isTv -> 13
        width >= 600 -> 13
        else -> 11
    }

    return DetailsProMetrics(
        horizontalPaddingDp = horizontalPadding,
        verticalPaddingDp = verticalPadding,
        heroHeightDp = heroHeight,
        heroPosterWidthDp = heroPosterWidth,
        relatedCardWidthDp = relatedCardWidth,
        titleSizeSp = titleSize,
        plotSizeSp = plotSize,
        episodeColumns = detailsProEpisodeColumns(width, isTv),
        compactHeight = compactHeight,
        wideLayout = wideLayout,
    )
}

internal fun detailsProEpisodeColumns(screenWidthDp: Int, isTv: Boolean): Int {
    val width = screenWidthDp.coerceAtLeast(1)
    return when {
        isTv && width >= 1600 -> 5
        isTv && width >= 1120 -> 4
        isTv -> 3
        width >= 1100 -> 4
        width >= 720 -> 3
        width >= 340 -> 2
        else -> 1
    }
}

internal enum class DetailsInitialFocusAction { NONE, REQUEST_PLAY }

/**
 * One-shot readiness policy for the details primary action. The action becomes the initial focus
 * owner only when it is attached, the entry is not an explicit episode target, no error owns the
 * screen, and (for Series) the playable current episode exists. A tab/action move or a completed
 * request clears [initialFocusPending], so a late arrival cannot steal focus.
 */
internal fun detailsInitialFocusAction(
    isSeries: Boolean,
    targetEpisodePresent: Boolean,
    playActionAttached: Boolean,
    currentEpisodePresent: Boolean,
    initialFocusPending: Boolean,
    errorPresent: Boolean,
): DetailsInitialFocusAction = when {
    !initialFocusPending || errorPresent -> DetailsInitialFocusAction.NONE
    targetEpisodePresent -> DetailsInitialFocusAction.NONE
    !playActionAttached -> DetailsInitialFocusAction.NONE
    isSeries && !currentEpisodePresent -> DetailsInitialFocusAction.NONE
    else -> DetailsInitialFocusAction.REQUEST_PLAY
}

internal suspend fun detailsProRelatedItemsOffMain(
    source: ContentItem,
    candidates: List<ContentItem>,
    limit: Int = 12,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): List<ContentItem> = withContext(dispatcher) {
    detailsProRelatedItems(source = source, candidates = candidates, limit = limit)
}

internal fun detailsProRelatedItems(
    source: ContentItem,
    candidates: List<ContentItem>,
    limit: Int = 12,
): List<ContentItem> {
    if (limit <= 0) return emptyList()
    val sourceGenres = detailsProGenreTokens(source.genre)
    val sourceCategory = source.categoryId.trim().takeUnless { it.isEmpty() || it == "0" }
    val sourceYear = source.year?.trim()?.takeIf(String::isNotEmpty)

    return candidates
        .asSequence()
        .filter { it.type == source.type && it.id != source.id }
        .map { candidate ->
            val candidateGenres = detailsProGenreTokens(candidate.genre)
            val sharedGenres = sourceGenres.intersect(candidateGenres).size
            val sameCategory = sourceCategory != null && candidate.categoryId == sourceCategory
            val sameYear = sourceYear != null && candidate.year?.trim() == sourceYear
            val score =
                (if (sameCategory) 60 else 0) +
                    sharedGenres * 24 +
                    (if (sameYear) 4 else 0) +
                    (if (!candidate.backdropUrl.isNullOrBlank()) 2 else 0)
            candidate to score
        }
        .sortedWith(
            compareByDescending<Pair<ContentItem, Int>> { it.second }
                .thenByDescending { it.first.rating?.toDoubleOrNull() ?: 0.0 }
                .thenByDescending { it.first.addedAtEpochSeconds ?: 0L }
                .thenBy { it.first.name.lowercase(Locale.ROOT) }
                .thenBy { it.first.id },
        )
        .take(limit)
        .map(Pair<ContentItem, Int>::first)
        .toList()
}

internal fun detailsProAdjacentEpisode(
    orderedEpisodes: List<Episode>,
    currentEpisodeId: Int?,
    offset: Int,
): Episode? {
    if (orderedEpisodes.isEmpty() || currentEpisodeId == null || offset == 0) return null
    val index = orderedEpisodes.indexOfFirst { it.id == currentEpisodeId }
    if (index < 0) return null
    return orderedEpisodes.getOrNull(index + offset)
}

private fun detailsProGenreTokens(raw: String?): Set<String> {
    val clean = raw
        ?.lowercase(Locale.ROOT)
        ?.trim()
        ?.takeIf(String::isNotEmpty)
        ?: return emptySet()
    return clean
        .split(Regex("[,،/|&;·]+"))
        .asSequence()
        .map { it.trim() }
        .filter { it.length >= 2 }
        .toSet()
}
