package sa.hulksa.player.ui.screens

import sa.hulksa.player.data.withHomeHeroMetadataToken
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry
import java.util.Locale

internal data class SmartHomeRecommendationResult(
    val continueWatching: List<HistoryEntry>,
    val lastLive: HistoryEntry?,
    val becauseYouWatched: List<ContentItem>,
    val suggested: List<ContentItem>,
    val personalizedLive: List<ContentItem>,
    val popularMovies: List<ContentItem>,
    val popularSeries: List<ContentItem>,
    val featuredCandidates: List<ContentItem>,
)

private data class RankedFeatured(val item: ContentItem, val key: String, val score: Int)

private fun featuredRankedCompare(a: RankedFeatured, b: RankedFeatured): Int {
    val scoreCmp = b.score.compareTo(a.score)
    if (scoreCmp != 0) return scoreCmp
    val ratingCmp = (b.item.rating?.toDoubleOrNull() ?: 0.0)
        .compareTo(a.item.rating?.toDoubleOrNull() ?: 0.0)
    if (ratingCmp != 0) return ratingCmp
    val addedCmp = (b.item.addedAtEpochSeconds ?: 0L)
        .compareTo(a.item.addedAtEpochSeconds ?: 0L)
    if (addedCmp != 0) return addedCmp
    return a.key.compareTo(b.key)
}

// smartHomeDiversify's within-category order uses the same base score/rating/added tie-breaks
// and id ascending (compare returns negative for the preferred earlier item).
private fun featuredDiversifyBaseCompare(a: RankedFeatured, b: RankedFeatured): Int {
    val scoreCmp = b.score.compareTo(a.score)
    if (scoreCmp != 0) return scoreCmp
    val ratingCmp = (b.item.rating?.toDoubleOrNull() ?: 0.0)
        .compareTo(a.item.rating?.toDoubleOrNull() ?: 0.0)
    if (ratingCmp != 0) return ratingCmp
    val addedCmp = (b.item.addedAtEpochSeconds ?: 0L)
        .compareTo(a.item.addedAtEpochSeconds ?: 0L)
    if (addedCmp != 0) return addedCmp
    return a.item.id.compareTo(b.item.id)
}

/**
 * Exact bounded collector for the legacy full-pool featured ranking. Within one (type, category)
 * bucket the diversify order is invariant (category/type penalties are constant), so retaining the
 * best `limit` entries per bucket is sufficient for at most `limit` picks. Categories are pruned
 * to the best `limit` categories per content type by their best entry; a category outside that
 * bound cannot contribute within the 24-pick limit. Keeping top-ranked per-type winners separately
 * preserves the legacy type-balancer fallback order and ties.
 */
private class FeaturedCandidateCollector(
    private val limit: Int,
) {
    private val bucketsByType = HashMap<ContentType, HashMap<String, MutableList<RankedFeatured>>>()
    private val topRankedByType = HashMap<ContentType, MutableList<RankedFeatured>>()
    var count: Int = 0
        private set

    fun add(entry: RankedFeatured) {
        count += 1
        val type = entry.item.type
        val typeBuckets = bucketsByType.getOrPut(type) { HashMap() }
        val bucket = typeBuckets.getOrPut(entry.item.categoryId) { ArrayList(limit) }
        var pos = 0
        while (pos < bucket.size && featuredDiversifyBaseCompare(bucket[pos], entry) <= 0) pos++
        if (pos < limit) {
            bucket.add(pos, entry)
            if (bucket.size > limit) bucket.removeAt(bucket.size - 1)
        }
        if (typeBuckets.size > limit * 2) {
            val kept = typeBuckets.entries.sortedWith { a, b ->
                featuredDiversifyBaseCompare(a.value.first(), b.value.first())
            }.take(limit)
            typeBuckets.clear()
            for (item in kept) typeBuckets[item.key] = item.value
        }
        val topRanked = topRankedByType.getOrPut(type) { ArrayList(4) }
        var rankedPos = 0
        while (rankedPos < topRanked.size && featuredRankedCompare(topRanked[rankedPos], entry) <= 0) {
            rankedPos++
        }
        if (rankedPos < 4) {
            topRanked.add(rankedPos, entry)
            if (topRanked.size > 4) topRanked.removeAt(topRanked.size - 1)
        }
    }

    fun retainedEntries(): List<RankedFeatured> {
        val result = LinkedHashMap<String, RankedFeatured>()
        for (typeBuckets in bucketsByType.values) {
            for (bucket in typeBuckets.values) {
                for (entry in bucket) {
                    if (!result.containsKey(entry.key)) result[entry.key] = entry
                }
            }
        }
        for (top in topRankedByType.values) {
            for (entry in top) {
                if (!result.containsKey(entry.key)) result[entry.key] = entry
            }
        }
        return result.values.toList()
    }

    fun topRanked(type: ContentType, max: Int = 4): List<RankedFeatured> =
        topRankedByType[type]?.take(max).orEmpty()
}

internal fun buildSmartHomeRecommendations(
    movies: List<ContentItem>,
    series: List<ContentItem>,
    live: List<ContentItem>,
    history: List<HistoryEntry>,
    favorites: Set<String>,
    rotationSeed: Int = smartHomeRotationSeed(movies, series, history, favorites),
): SmartHomeRecommendationResult {
    // Identity-keyed display/ranking key cache: comparators/sorts run over the complete catalogs
    // (69k/18k items) and must not allocate a new "TYPE:id" string per comparison.
    val homeKeyCache = java.util.IdentityHashMap<ContentItem, String>(
        (movies.size + series.size + live.size).coerceAtLeast(16),
    )
    fun ContentItem.homeKey(): String = homeKeyCache[this]
        ?: "${type.name}:$id".also { homeKeyCache[this] = it }

    val orderedHistory = history.sortedWith(
        compareByDescending<HistoryEntry> { it.updatedAtEpochMs }
            .thenBy { it.key },
    )
    val continueWatching = orderedHistory.asSequence()
        .filter { it.smartHomeResumable() }
        .distinctBy { it.smartHomeResumeGroupKey() }
        .take(18)
        .toList()
    val lastLive = orderedHistory.firstOrNull { it.isLive }

    val movieById = movies.associateBy(ContentItem::id)
    val seriesById = series.associateBy(ContentItem::id)
    val seriesByName = series.associateBy { it.name.smartHomeNormalized() }

    fun resolveHistoryItem(entry: HistoryEntry): ContentItem? = when (entry.streamKind) {
        "movie" -> movieById[entry.streamId]
        "series" -> {
            entry.parentContentId?.let(seriesById::get)
                ?: entry.seriesTitle?.smartHomeNormalized()?.let(seriesByName::get)
                ?: entry.title.substringBefore("·").smartHomeNormalized().let(seriesByName::get)
        }
        else -> null
    }

    val historySeeds = orderedHistory.asSequence()
        .filterNot { it.isLive }
        .mapNotNull(::resolveHistoryItem)
        .distinctBy { it.homeKey() }
        .take(32)
        .toList()
    fun isFavorite(item: ContentItem): Boolean = item.homeKey() in favorites
    val favoriteSeeds = buildList {
        movies.forEach { if (isFavorite(it)) add(it) }
        series.forEach { if (isFavorite(it)) add(it) }
    }

    val categoryWeights = mutableMapOf<String, Int>()
    val genreWeights = mutableMapOf<String, Int>()
    val typeWeights = mutableMapOf<ContentType, Int>()

    fun addSignal(item: ContentItem, weight: Int) {
        categoryWeights[item.categoryId] = (categoryWeights[item.categoryId] ?: 0) + weight
        item.smartHomeGenres().forEach { genre ->
            genreWeights[genre] = (genreWeights[genre] ?: 0) + weight
        }
        typeWeights[item.type] = (typeWeights[item.type] ?: 0) + weight
    }

    historySeeds.forEachIndexed { index, item ->
        addSignal(item, (96 - index * 3).coerceAtLeast(18))
    }
    favoriteSeeds.forEach { item -> addSignal(item, 120) }

    val movieFreshness = java.util.IdentityHashMap<ContentItem, Int>(movies.size.coerceAtLeast(16)).apply {
        movies.forEachIndexed { index, item -> put(item, smartHomeFreshness(index)) }
    }
    val seriesFreshness = java.util.IdentityHashMap<ContentItem, Int>(series.size.coerceAtLeast(16)).apply {
        series.forEachIndexed { index, item -> put(item, smartHomeFreshness(index)) }
    }
    val watchedKeys = historySeeds.mapTo(hashSetOf()) { it.homeKey() }
    val affinityScores = mutableMapOf<String, Int>()
    val totalScores = mutableMapOf<String, Int>()

    fun score(item: ContentItem): Int {
        val key = item.homeKey()
        val categoryScore = (categoryWeights[item.categoryId] ?: 0) * 100
        val genreScore = item.smartHomeGenres().sumOf { genre -> (genreWeights[genre] ?: 0) * 34 }
        val affinityScore = categoryScore + genreScore
        affinityScores[key] = affinityScore
        val typeScore = (typeWeights[item.type] ?: 0) * 6
        val ratingScore = ((item.rating?.toDoubleOrNull() ?: 0.0) * 90.0).toInt()
        val freshnessScore = when (item.type) {
            ContentType.MOVIE -> movieFreshness[item] ?: 0
            ContentType.SERIES -> seriesFreshness[item] ?: 0
            ContentType.LIVE -> 0
        }
        return (affinityScore + typeScore + ratingScore + freshnessScore).also { totalScores[key] = it }
    }

    val candidatePool = (movies.asSequence() + series.asSequence())
        .filterNot { it.homeKey() in watchedKeys }
        .onEach(::score)
        .sortedWith(
            compareByDescending<ContentItem> { totalScores[it.homeKey()] ?: 0 }
                .thenByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
                .thenByDescending { it.addedAtEpochSeconds ?: 0L }
                .thenBy { it.homeKey() },
        )
        .toList()

    val affinityCandidates = candidatePool
        .filter { (affinityScores[it.homeKey()] ?: 0) > 0 }
        .take(160)
    val needsBecauseDiversification = affinityCandidates
        .groupingBy(ContentItem::categoryId)
        .eachCount()
        .values
        .any { count -> count > 4 }
    val becauseCandidates = if (needsBecauseDiversification) {
        (affinityCandidates + candidatePool.asSequence()
            .filter { (affinityScores[it.homeKey()] ?: 0) <= 0 }
            .take(80)
            .toList())
            .distinctBy { it.homeKey() }
    } else {
        affinityCandidates
    }
    val becauseYouWatched = smartHomeDiversify(
        candidates = becauseCandidates,
        baseScores = totalScores,
        limit = 14,
        maxPerCategory = 4,
        keyOf = { it.homeKey() },
    )
    val becauseKeys = becauseYouWatched.mapTo(hashSetOf()) { it.homeKey() }
    val suggestedCandidates = candidatePool.asSequence()
        .filterNot { it.homeKey() in becauseKeys }
        .take(220)
        .toList()
    val suggestedWindow = smartHomeRecommendationWindow(
        candidates = suggestedCandidates,
        rotationSeed = rotationSeed,
    )
    val minimumSuggestedPerType = 8
    val suggestedWindowKeys = suggestedWindow.mapTo(hashSetOf()) { it.homeKey() }
    val hasSuggestedMovies = suggestedCandidates.any { it.type == ContentType.MOVIE }
    val hasSuggestedSeries = suggestedCandidates.any { it.type == ContentType.SERIES }
    val movieDeficit = if (hasSuggestedMovies && hasSuggestedSeries) {
        (minimumSuggestedPerType - suggestedWindow.count { it.type == ContentType.MOVIE }).coerceAtLeast(0)
    } else {
        0
    }
    val seriesDeficit = if (hasSuggestedMovies && hasSuggestedSeries) {
        (minimumSuggestedPerType - suggestedWindow.count { it.type == ContentType.SERIES }).coerceAtLeast(0)
    } else {
        0
    }
    val suggestedPool = (
        suggestedWindow +
            suggestedCandidates.asSequence()
                .filter { it.type == ContentType.MOVIE && it.homeKey() !in suggestedWindowKeys }
                .take(movieDeficit)
                .toList() +
            suggestedCandidates.asSequence()
                .filter { it.type == ContentType.SERIES && it.homeKey() !in suggestedWindowKeys }
                .take(seriesDeficit)
                .toList()
        )
        .distinctBy { it.homeKey() }
    val diversifiedSuggested = smartHomeDiversify(
        candidates = suggestedPool,
        baseScores = totalScores,
        limit = minOf(72, suggestedPool.size),
        maxPerCategory = 3,
        keyOf = { it.homeKey() },
    )
    val suggested = smartHomeBalanceContentTypes(
        candidates = diversifiedSuggested + suggestedPool,
        limit = 24,
        minimumPerType = minimumSuggestedPerType,
        keyOf = { it.homeKey() },
    )

    val popularMovies = movies.sortedWith(
        compareByDescending<ContentItem> { it.rating?.toDoubleOrNull() ?: 0.0 }
            .thenByDescending { it.addedAtEpochSeconds ?: 0L }
            .thenBy { it.id },
    ).take(22)
    val popularSeries = series.sortedWith(
        compareByDescending<ContentItem> { it.rating?.toDoubleOrNull() ?: 0.0 }
            .thenByDescending { it.addedAtEpochSeconds ?: 0L }
            .thenBy { it.id },
    ).take(22)

    // Exact bounded featured-pool ranking: stream the catalog once and keep the bounded winners
    // needed to reproduce the build-78 diversify + type-balance result identity/order without
    // materializing or sorting the complete 69k+18k artwork pool. Unlike the fix1 top-2 shortcut,
    // this preserves smartHomeDiversify's fallback after every category reaches its cap.
    val featuredLimit = 24
    val featuredPrefix = buildList {
        addAll(suggested)
        addAll(becauseYouWatched)
        addAll(popularMovies)
        addAll(popularSeries)
    }
    val featuredRaw = FeaturedCandidateCollector(featuredLimit)
    val featuredUnwatched = FeaturedCandidateCollector(featuredLimit)
    val seenFeaturedKeys = HashSet<String>((movies.size + series.size).coerceAtLeast(16))

    fun considerFeatured(item: ContentItem) {
        if (item.backdropUrl.isNullOrBlank() && item.posterUrl.isNullOrBlank()) return
        val key = item.homeKey()
        if (!seenFeaturedKeys.add(key)) return
        val recommendationScore = (totalScores[key] ?: 0) / 6
        val entry = RankedFeatured(
            item = item,
            key = key,
            score = item.smartHomeHeroQualityScore() + recommendationScore,
        )
        featuredRaw.add(entry)
        if (key !in watchedKeys) featuredUnwatched.add(entry)
    }

    featuredPrefix.forEach(::considerFeatured)
    movies.forEach(::considerFeatured)
    series.forEach(::considerFeatured)

    val freshFeatured = if (featuredUnwatched.count >= 8) featuredUnwatched else featuredRaw
    val freshRetained = freshFeatured.retainedEntries()
        .sortedWith { a, b -> featuredRankedCompare(a, b) }

    val diversifiedFeatured = ArrayList<RankedFeatured>(minOf(featuredLimit, freshRetained.size))
    run {
        val remaining = freshRetained.toMutableList()
        val categoryCounts = HashMap<String, Int>()
        val typeCounts = HashMap<ContentType, Int>()

        fun dynamicCompare(a: RankedFeatured, b: RankedFeatured): Int {
            val aScore = a.score -
                (categoryCounts[a.item.categoryId] ?: 0) * 1_600 -
                (typeCounts[a.item.type] ?: 0) * 120
            val bScore = b.score -
                (categoryCounts[b.item.categoryId] ?: 0) * 1_600 -
                (typeCounts[b.item.type] ?: 0) * 120
            var result = aScore.compareTo(bScore)
            if (result != 0) return result
            result = (a.item.rating?.toDoubleOrNull() ?: 0.0)
                .compareTo(b.item.rating?.toDoubleOrNull() ?: 0.0)
            if (result != 0) return result
            result = (a.item.addedAtEpochSeconds ?: 0L)
                .compareTo(b.item.addedAtEpochSeconds ?: 0L)
            if (result != 0) return result
            return b.item.id.compareTo(a.item.id)
        }

        val limit = minOf(featuredLimit, freshFeatured.count)
        while (diversifiedFeatured.size < limit && remaining.isNotEmpty()) {
            var bestAnyIndex = -1
            var bestUnderIndex = -1
            for (index in remaining.indices) {
                val item = remaining[index]
                if (bestAnyIndex < 0 || dynamicCompare(item, remaining[bestAnyIndex]) > 0) {
                    bestAnyIndex = index
                }
                if ((categoryCounts[item.item.categoryId] ?: 0) < 2) {
                    if (bestUnderIndex < 0 || dynamicCompare(item, remaining[bestUnderIndex]) > 0) {
                        bestUnderIndex = index
                    }
                }
            }
            val bestIndex = if (bestUnderIndex >= 0) bestUnderIndex else bestAnyIndex
            if (bestIndex < 0) break
            val best = remaining.removeAt(bestIndex)
            diversifiedFeatured += best
            categoryCounts[best.item.categoryId] = (categoryCounts[best.item.categoryId] ?: 0) + 1
            typeCounts[best.item.type] = (typeCounts[best.item.type] ?: 0) + 1
        }
    }

    val rankedFallback = (
        freshFeatured.topRanked(ContentType.MOVIE) +
            freshFeatured.topRanked(ContentType.SERIES)
        ).sortedWith { a, b -> featuredRankedCompare(a, b) }
    val featuredCandidates = smartHomeBalanceContentTypes(
        candidates = diversifiedFeatured.map { it.item } + rankedFallback.map { it.item },
        limit = 8,
        minimumPerType = 4,
        keyOf = { it.homeKey() },
    ).map(ContentItem::withHomeHeroMetadataToken)

    val liveById = live.associateBy(ContentItem::id)
    val viewedLive = orderedHistory.asSequence()
        .filter { it.isLive }
        .mapNotNull { liveById[it.streamId] }
        .take(30)
        .toList()
    val liveCategoryWeights = mutableMapOf<String, Int>()
    viewedLive.forEachIndexed { index, item ->
        val weight = (60 - index * 2).coerceAtLeast(6)
        liveCategoryWeights[item.categoryId] = (liveCategoryWeights[item.categoryId] ?: 0) + weight
    }
    live.filter(::isFavorite).forEach { item ->
        liveCategoryWeights[item.categoryId] = (liveCategoryWeights[item.categoryId] ?: 0) + 90
    }
    val viewedLiveIds = viewedLive.mapTo(hashSetOf(), ContentItem::id)
    val personalizedLive = live.sortedWith(
        compareByDescending<ContentItem> { item ->
            (if (isFavorite(item)) 20_000 else 0) +
                (liveCategoryWeights[item.categoryId] ?: 0) * 100 +
                (if (item.id in viewedLiveIds) 500 else 0) +
                (if (!item.nowPlaying.isNullOrBlank()) 80 else 0)
        }
            .thenBy { it.name.lowercase(Locale.ROOT) }
            .thenBy { it.id },
    )

    return SmartHomeRecommendationResult(
        continueWatching = continueWatching,
        lastLive = lastLive,
        becauseYouWatched = becauseYouWatched,
        suggested = suggested,
        personalizedLive = personalizedLive,
        popularMovies = popularMovies,
        popularSeries = popularSeries,
        featuredCandidates = featuredCandidates,
    )
}

private fun smartHomeBalanceContentTypes(
    candidates: List<ContentItem>,
    limit: Int,
    minimumPerType: Int,
    keyOf: (ContentItem) -> String = { it.smartHomeKey() },
): List<ContentItem> {
    if (limit <= 0 || candidates.isEmpty()) return emptyList()

    val unique = candidates.distinctBy(keyOf)
    val movieCandidates = unique.filter { it.type == ContentType.MOVIE }
    val seriesCandidates = unique.filter { it.type == ContentType.SERIES }
    if (movieCandidates.isEmpty() || seriesCandidates.isEmpty()) return unique.take(limit)

    val requiredEach = minOf(
        minimumPerType.coerceAtLeast(0),
        limit / 2,
        movieCandidates.size,
        seriesCandidates.size,
    )
    if (requiredEach <= 0) return unique.take(limit)

    val selected = ArrayList<ContentItem>(minOf(limit, unique.size))
    var movieIndex = 0
    var seriesIndex = 0
    val movieFirst = unique.firstOrNull()?.type != ContentType.SERIES

    repeat(requiredEach) {
        if (movieFirst) {
            selected += movieCandidates[movieIndex++]
            selected += seriesCandidates[seriesIndex++]
        } else {
            selected += seriesCandidates[seriesIndex++]
            selected += movieCandidates[movieIndex++]
        }
    }

    val selectedKeys = selected.mapTo(hashSetOf(), keyOf)
    unique.asSequence()
        .filterNot { keyOf(it) in selectedKeys }
        .take((limit - selected.size).coerceAtLeast(0))
        .forEach { selected += it }
    return selected.take(limit)
}

private fun smartHomeDiversify(
    candidates: List<ContentItem>,
    baseScores: Map<String, Int>,
    limit: Int,
    maxPerCategory: Int = Int.MAX_VALUE,
    keyOf: (ContentItem) -> String = { it.smartHomeKey() },
): List<ContentItem> {
    if (limit <= 0 || candidates.isEmpty()) return emptyList()
    val remaining = candidates.toMutableList()
    val selected = ArrayList<ContentItem>(minOf(limit, candidates.size))
    val categoryCounts = mutableMapOf<String, Int>()
    val typeCounts = mutableMapOf<ContentType, Int>()

    fun compare(a: ContentItem, b: ContentItem): Int {
        val aScore = (baseScores[keyOf(a)] ?: 0) -
            (categoryCounts[a.categoryId] ?: 0) * 1_600 -
            (typeCounts[a.type] ?: 0) * 120
        val bScore = (baseScores[keyOf(b)] ?: 0) -
            (categoryCounts[b.categoryId] ?: 0) * 1_600 -
            (typeCounts[b.type] ?: 0) * 120
        var result = aScore.compareTo(bScore)
        if (result != 0) return result
        result = (a.rating?.toDoubleOrNull() ?: 0.0).compareTo(b.rating?.toDoubleOrNull() ?: 0.0)
        if (result != 0) return result
        result = (a.addedAtEpochSeconds ?: 0L).compareTo(b.addedAtEpochSeconds ?: 0L)
        if (result != 0) return result
        return b.id.compareTo(a.id)
    }

    while (selected.size < limit && remaining.isNotEmpty()) {
        var bestIndex = -1
        var bestAnyIndex = -1
        var bestUnderIndex = -1
        for (index in remaining.indices) {
            val item = remaining[index]
            if (bestAnyIndex < 0 || compare(item, remaining[bestAnyIndex]) > 0) bestAnyIndex = index
            if ((categoryCounts[item.categoryId] ?: 0) < maxPerCategory) {
                if (bestUnderIndex < 0 || compare(item, remaining[bestUnderIndex]) > 0) bestUnderIndex = index
            }
        }
        bestIndex = if (bestUnderIndex >= 0) bestUnderIndex else bestAnyIndex
        if (bestIndex < 0) break
        val best = remaining.removeAt(bestIndex)
        selected += best
        categoryCounts[best.categoryId] = (categoryCounts[best.categoryId] ?: 0) + 1
        typeCounts[best.type] = (typeCounts[best.type] ?: 0) + 1
    }
    return selected
}

private fun smartHomeRecommendationWindow(
    candidates: List<ContentItem>,
    rotationSeed: Int,
): List<ContentItem> {
    if (candidates.size <= 32 || rotationSeed == 0) return candidates.take(120)
    val maxOffset = minOf(56, (candidates.size - 24).coerceAtLeast(0))
    if (maxOffset <= 0) return candidates.take(120)
    val step = 8
    val pageCount = (maxOffset / step) + 1
    val offset = Math.floorMod(rotationSeed, pageCount) * step
    return candidates.drop(offset).take(120)
}

private fun smartHomeRotationSeed(
    movies: List<ContentItem>,
    series: List<ContentItem>,
    history: List<HistoryEntry>,
    favorites: Set<String>,
): Int {
    var result = 17
    history.sortedByDescending { it.updatedAtEpochMs }.take(8).forEach { entry ->
        result = 31 * result + entry.key.hashCode()
        result = 31 * result + entry.updatedAtEpochMs.hashCode()
        result = 31 * result + entry.positionMs.hashCode()
    }
    favorites.sorted().take(16).forEach { key -> result = 31 * result + key.hashCode() }
    (movies.take(4) + series.take(4)).forEach { item ->
        result = 31 * result + item.id
        result = 31 * result + (item.addedAtEpochSeconds ?: 0L).hashCode()
    }
    result = 31 * result + movies.size
    result = 31 * result + series.size
    return result
}

private fun ContentItem.smartHomeHeroQualityScore(): Int {
    val plotLength = plot?.trim().orEmpty().length
    val plotScore = when {
        plotLength >= 90 -> 3_200
        plotLength > 0 -> 1_900
        else -> 0
    }
    val ratingScore = (((rating?.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 10.0)) * 140.0).toInt()
    return (if (!backdropUrl.isNullOrBlank()) 9_000 else 0) +
        plotScore +
        (if (!genre.isNullOrBlank()) 1_200 else 0) +
        (if (!year.isNullOrBlank()) 700 else 0) +
        ratingScore +
        (if (!posterUrl.isNullOrBlank()) 250 else 0)
}

private fun smartHomeFreshness(index: Int): Int = (720 - index * 18).coerceAtLeast(0)

private fun ContentItem.smartHomeKey(): String = "${type.name}:$id"

private fun ContentItem.smartHomeGenres(): List<String> = genre.orEmpty()
    .split(',', '،', '/', '|')
    .map(String::smartHomeNormalized)
    .filter(String::isNotBlank)
    .distinct()

private fun HistoryEntry.smartHomeResumable(): Boolean =
    !isLive && positionMs > 0L && (durationMs <= 0L || positionMs.toDouble() / durationMs < .92)

private fun HistoryEntry.smartHomeResumeGroupKey(): String = when (streamKind) {
    "series" -> parentContentId?.let { "SERIES:$it" }
        ?: seriesTitle?.smartHomeNormalized()?.takeIf(String::isNotBlank)?.let { "SERIES_NAME:$it" }
        ?: "SERIES_ENTRY:${title.substringBefore("·").smartHomeNormalized()}"
    else -> key
}

private fun String.smartHomeNormalized(): String = trim().lowercase(Locale.ROOT)