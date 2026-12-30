package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.data.withHomeHeroMetadataToken
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry
import java.util.Locale

/**
 * Differential parity tests: actual production buildSmartHomeRecommendations vs the frozen
 * build-78 reference implementation copied below from published HEAD. Ensures the bounded
 * featured-candidate optimization preserves exact recommendation identity and ordering.
 */
class SmartHomeRecommendationParityTest {

private fun legacyBuildSmartHomeRecommendations(
    movies: List<ContentItem>,
    series: List<ContentItem>,
    live: List<ContentItem>,
    history: List<HistoryEntry>,
    favorites: Set<String>,
    rotationSeed: Int = legacySmartHomeRotationSeed(movies, series, history, favorites),
): SmartHomeRecommendationResult {
    val orderedHistory = history.sortedWith(
        compareByDescending<HistoryEntry> { it.updatedAtEpochMs }
            .thenBy { it.key },
    )
    val continueWatching = orderedHistory.asSequence()
        .filter { it.legacySmartHomeResumable() }
        .distinctBy { it.legacySmartHomeResumeGroupKey() }
        .take(18)
        .toList()
    val lastLive = orderedHistory.firstOrNull { it.isLive }

    val movieById = movies.associateBy(ContentItem::id)
    val seriesById = series.associateBy(ContentItem::id)
    val seriesByName = series.associateBy { it.name.legacySmartHomeNormalized() }

    fun resolveHistoryItem(entry: HistoryEntry): ContentItem? = when (entry.streamKind) {
        "movie" -> movieById[entry.streamId]
        "series" -> {
            entry.parentContentId?.let(seriesById::get)
                ?: entry.seriesTitle?.legacySmartHomeNormalized()?.let(seriesByName::get)
                ?: entry.title.substringBefore("·").legacySmartHomeNormalized().let(seriesByName::get)
        }
        else -> null
    }

    val historySeeds = orderedHistory.asSequence()
        .filterNot { it.isLive }
        .mapNotNull(::resolveHistoryItem)
        .distinctBy { it.legacySmartHomeKey() }
        .take(32)
        .toList()
    fun isFavorite(item: ContentItem): Boolean = item.legacySmartHomeKey() in favorites
    val favoriteSeeds = (movies + series).filter(::isFavorite)

    val categoryWeights = mutableMapOf<String, Int>()
    val genreWeights = mutableMapOf<String, Int>()
    val typeWeights = mutableMapOf<ContentType, Int>()

    fun addSignal(item: ContentItem, weight: Int) {
        categoryWeights[item.categoryId] = (categoryWeights[item.categoryId] ?: 0) + weight
        item.legacySmartHomeGenres().forEach { genre ->
            genreWeights[genre] = (genreWeights[genre] ?: 0) + weight
        }
        typeWeights[item.type] = (typeWeights[item.type] ?: 0) + weight
    }

    historySeeds.forEachIndexed { index, item ->
        addSignal(item, (96 - index * 3).coerceAtLeast(18))
    }
    favoriteSeeds.forEach { item -> addSignal(item, 120) }

    val movieFreshness = movies.withIndex().associate { (index, item) -> item.legacySmartHomeKey() to legacySmartHomeFreshness(index) }
    val seriesFreshness = series.withIndex().associate { (index, item) -> item.legacySmartHomeKey() to legacySmartHomeFreshness(index) }
    val watchedKeys = historySeeds.mapTo(hashSetOf()) { it.legacySmartHomeKey() }
    val affinityScores = mutableMapOf<String, Int>()
    val totalScores = mutableMapOf<String, Int>()

    fun score(item: ContentItem): Int {
        val key = item.legacySmartHomeKey()
        val categoryScore = (categoryWeights[item.categoryId] ?: 0) * 100
        val genreScore = item.legacySmartHomeGenres().sumOf { genre -> (genreWeights[genre] ?: 0) * 34 }
        val affinityScore = categoryScore + genreScore
        affinityScores[key] = affinityScore
        val typeScore = (typeWeights[item.type] ?: 0) * 6
        val ratingScore = ((item.rating?.toDoubleOrNull() ?: 0.0) * 90.0).toInt()
        val freshnessScore = when (item.type) {
            ContentType.MOVIE -> movieFreshness[key] ?: 0
            ContentType.SERIES -> seriesFreshness[key] ?: 0
            ContentType.LIVE -> 0
        }
        return (affinityScore + typeScore + ratingScore + freshnessScore).also { totalScores[key] = it }
    }

    val candidatePool = (movies + series).asSequence()
        .filterNot { it.legacySmartHomeKey() in watchedKeys }
        .onEach(::score)
        .sortedWith(
            compareByDescending<ContentItem> { totalScores[it.legacySmartHomeKey()] ?: 0 }
                .thenByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
                .thenByDescending { it.addedAtEpochSeconds ?: 0L }
                .thenBy { it.legacySmartHomeKey() },
        )
        .toList()

    val affinityCandidates = candidatePool
        .filter { (affinityScores[it.legacySmartHomeKey()] ?: 0) > 0 }
        .take(160)
    val needsBecauseDiversification = affinityCandidates
        .groupingBy(ContentItem::categoryId)
        .eachCount()
        .values
        .any { count -> count > 4 }
    val becauseCandidates = if (needsBecauseDiversification) {
        (affinityCandidates + candidatePool.asSequence()
            .filter { (affinityScores[it.legacySmartHomeKey()] ?: 0) <= 0 }
            .take(80)
            .toList())
            .distinctBy { it.legacySmartHomeKey() }
    } else {
        affinityCandidates
    }
    val becauseYouWatched = legacySmartHomeDiversify(
        candidates = becauseCandidates,
        baseScores = totalScores,
        limit = 14,
        maxPerCategory = 4,
    )
    val becauseKeys = becauseYouWatched.mapTo(hashSetOf()) { it.legacySmartHomeKey() }
    val suggestedCandidates = candidatePool.asSequence()
        .filterNot { it.legacySmartHomeKey() in becauseKeys }
        .take(220)
        .toList()
    val suggestedWindow = legacySmartHomeRecommendationWindow(
        candidates = suggestedCandidates,
        rotationSeed = rotationSeed,
    )
    val minimumSuggestedPerType = 8
    val suggestedWindowKeys = suggestedWindow.mapTo(hashSetOf()) { it.legacySmartHomeKey() }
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
                .filter { it.type == ContentType.MOVIE && it.legacySmartHomeKey() !in suggestedWindowKeys }
                .take(movieDeficit)
                .toList() +
            suggestedCandidates.asSequence()
                .filter { it.type == ContentType.SERIES && it.legacySmartHomeKey() !in suggestedWindowKeys }
                .take(seriesDeficit)
                .toList()
        )
        .distinctBy { it.legacySmartHomeKey() }
    val diversifiedSuggested = legacySmartHomeDiversify(
        candidates = suggestedPool,
        baseScores = totalScores,
        limit = minOf(72, suggestedPool.size),
        maxPerCategory = 3,
    )
    val suggested = legacySmartHomeBalanceContentTypes(
        candidates = diversifiedSuggested + suggestedPool,
        limit = 24,
        minimumPerType = minimumSuggestedPerType,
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

    val rawFeaturedPool = sequenceOf(
        suggested,
        becauseYouWatched,
        popularMovies,
        popularSeries,
        movies,
        series,
    ).flatten()
        .filter { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
        .distinctBy { it.legacySmartHomeKey() }
        .toList()

    // Cinema Mode keeps the hero fresh when enough alternatives exist. A watched title
    // can still be used as a fail-safe when the catalog is small, but it will not crowd
    // out undiscovered content on normal catalogs.
    val unwatchedFeaturedPool = rawFeaturedPool.filterNot { it.legacySmartHomeKey() in watchedKeys }
    val freshFeaturedPool = if (unwatchedFeaturedPool.size >= 8) {
        unwatchedFeaturedPool
    } else {
        rawFeaturedPool
    }

    // Backdrops are preferred by the quality score, but never globally filter the pool by
    // artwork shape. Some providers expose backdrops for series while movies have poster
    // artwork only; filtering the whole pool would silently remove movies from the hero.
    // Keeping the full fresh pool lets the final type balancer preserve Movies / Series
    // representation while still ranking real backdrops first whenever they are available.
    val cinemaFeaturedPool = freshFeaturedPool

    val heroScores = cinemaFeaturedPool.associate { item ->
        val recommendationScore = (totalScores[item.legacySmartHomeKey()] ?: 0) / 6
        item.legacySmartHomeKey() to (item.legacySmartHomeHeroQualityScore() + recommendationScore)
    }
    val rankedFeatured = cinemaFeaturedPool.sortedWith(
        compareByDescending<ContentItem> { heroScores[it.legacySmartHomeKey()] ?: 0 }
            .thenByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
            .thenByDescending { it.addedAtEpochSeconds ?: 0L }
            .thenBy { it.legacySmartHomeKey() },
    )
    val diversifiedFeatured = legacySmartHomeDiversify(
        candidates = rankedFeatured,
        baseScores = heroScores,
        limit = minOf(24, rankedFeatured.size),
        maxPerCategory = 2,
    )
    val featuredCandidates = legacySmartHomeBalanceContentTypes(
        candidates = diversifiedFeatured + rankedFeatured,
        limit = 8,
        minimumPerType = 4,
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

private fun legacySmartHomeBalanceContentTypes(
    candidates: List<ContentItem>,
    limit: Int,
    minimumPerType: Int,
): List<ContentItem> {
    if (limit <= 0 || candidates.isEmpty()) return emptyList()

    val unique = candidates.distinctBy { it.legacySmartHomeKey() }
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

    val selectedKeys = selected.mapTo(hashSetOf()) { it.legacySmartHomeKey() }
    unique.asSequence()
        .filterNot { it.legacySmartHomeKey() in selectedKeys }
        .take((limit - selected.size).coerceAtLeast(0))
        .forEach { selected += it }
    return selected.take(limit)
}

private fun legacySmartHomeDiversify(
    candidates: List<ContentItem>,
    baseScores: Map<String, Int>,
    limit: Int,
    maxPerCategory: Int = Int.MAX_VALUE,
): List<ContentItem> {
    if (limit <= 0 || candidates.isEmpty()) return emptyList()
    val remaining = candidates.toMutableList()
    val selected = ArrayList<ContentItem>(minOf(limit, candidates.size))
    val categoryCounts = mutableMapOf<String, Int>()
    val typeCounts = mutableMapOf<ContentType, Int>()

    while (selected.size < limit && remaining.isNotEmpty()) {
        val underCategoryCap = remaining.filter { item ->
            (categoryCounts[item.categoryId] ?: 0) < maxPerCategory
        }
        val source = if (underCategoryCap.isNotEmpty()) underCategoryCap else remaining
        val best = source.maxWithOrNull(
            compareBy<ContentItem> { item ->
                val categoryPenalty = (categoryCounts[item.categoryId] ?: 0) * 1_600
                val typePenalty = (typeCounts[item.type] ?: 0) * 120
                (baseScores[item.legacySmartHomeKey()] ?: 0) - categoryPenalty - typePenalty
            }
                .thenBy { it.rating?.toDoubleOrNull() ?: 0.0 }
                .thenBy { it.addedAtEpochSeconds ?: 0L }
                .thenByDescending { it.id },
        ) ?: break
        remaining.remove(best)
        selected += best
        categoryCounts[best.categoryId] = (categoryCounts[best.categoryId] ?: 0) + 1
        typeCounts[best.type] = (typeCounts[best.type] ?: 0) + 1
    }
    return selected
}

private fun legacySmartHomeRecommendationWindow(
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

private fun legacySmartHomeRotationSeed(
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

private fun ContentItem.legacySmartHomeHeroQualityScore(): Int {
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

private fun legacySmartHomeFreshness(index: Int): Int = (720 - index * 18).coerceAtLeast(0)

private fun ContentItem.legacySmartHomeKey(): String = "${type.name}:$id"

private fun ContentItem.legacySmartHomeGenres(): List<String> = genre.orEmpty()
    .split(',', '،', '/', '|')
    .map { it.legacySmartHomeNormalized() }
    .filter(String::isNotBlank)
    .distinct()

private fun HistoryEntry.legacySmartHomeResumable(): Boolean =
    !isLive && positionMs > 0L && (durationMs <= 0L || positionMs.toDouble() / durationMs < .92)

private fun HistoryEntry.legacySmartHomeResumeGroupKey(): String = when (streamKind) {
    "series" -> parentContentId?.let { "SERIES:$it" }
        ?: seriesTitle?.legacySmartHomeNormalized()?.takeIf(String::isNotBlank)?.let { "SERIES_NAME:$it" }
        ?: "SERIES_ENTRY:${title.substringBefore("·").legacySmartHomeNormalized()}"
    else -> key
}

private fun String.legacySmartHomeNormalized(): String = trim().lowercase(Locale.ROOT)
    private fun movie(
        id: Int,
        category: String,
        rating: String? = null,
        added: Long? = null,
        poster: String? = "https://fixture.invalid/p.jpg",
        backdrop: String? = null,
        plot: String? = null,
        genre: String? = null,
        year: String? = null,
    ) = ContentItem(
        id = id,
        name = "Movie $id",
        categoryId = category,
        type = ContentType.MOVIE,
        posterUrl = poster,
        rating = rating,
        year = year,
        containerExtension = "mp4",
        addedAtEpochSeconds = added,
        plot = plot,
        genre = genre,
        backdropUrl = backdrop,
    )

    private fun series(
        id: Int,
        category: String,
        rating: String? = null,
        added: Long? = null,
        poster: String? = "https://fixture.invalid/p.jpg",
        backdrop: String? = null,
        plot: String? = null,
        genre: String? = null,
        year: String? = null,
    ) = ContentItem(
        id = id,
        name = "Series $id",
        categoryId = category,
        type = ContentType.SERIES,
        posterUrl = poster,
        rating = rating,
        year = year,
        containerExtension = "mp4",
        addedAtEpochSeconds = added,
        plot = plot,
        genre = genre,
        backdropUrl = backdrop,
    )

    private fun assertParity(
        label: String,
        movies: List<ContentItem>,
        series: List<ContentItem>,
        live: List<ContentItem> = emptyList(),
        history: List<HistoryEntry> = emptyList(),
        favorites: Set<String> = emptySet(),
        rotationSeed: Int = 0,
    ): List<ContentItem> {
        val actual = buildSmartHomeRecommendations(
            movies = movies,
            series = series,
            live = live,
            history = history,
            favorites = favorites,
            rotationSeed = rotationSeed,
        )
        val expected = legacyBuildSmartHomeRecommendations(
            movies = movies,
            series = series,
            live = live,
            history = history,
            favorites = favorites,
            rotationSeed = rotationSeed,
        )
        assertEquals("$label featuredCandidates identity/order", expected.featuredCandidates, actual.featuredCandidates)
        assertEquals("$label suggested identity/order", expected.suggested, actual.suggested)
        assertEquals("$label becauseYouWatched identity/order", expected.becauseYouWatched, actual.becauseYouWatched)
        return actual.featuredCandidates
    }

    private fun historyForMovie(item: ContentItem, updatedAt: Long = 10_000L) = HistoryEntry(
        key = "movie:${item.id}",
        title = item.name,
        posterUrl = item.posterUrl,
        streamKind = "movie",
        streamId = item.id,
        extension = "mp4",
        isLive = false,
        positionMs = 600_000L,
        durationMs = 5_400_000L,
        updatedAtEpochMs = updatedAt,
        episodeTitle = item.name,
    )

    @Test
    fun solReducedCounterexampleMatchesBuild78Ordering() {
        val movies = (1..10).map { id ->
            movie(id, if (id <= 5) "A" else "B")
        }
        val featured = assertParity("sol-counterexample", movies, emptyList())
        assertEquals(
            listOf("MOVIE:1", "MOVIE:6", "MOVIE:2", "MOVIE:7", "MOVIE:3", "MOVIE:8", "MOVIE:4", "MOVIE:9"),
            featured.map { "${it.type.name}:${it.id}" },
        )
    }

    @Test
    fun smallCatalogsAndSparseCategoriesMatchBuild78() {
        for (movieCount in 0..14) {
            val movies = (1..movieCount).map { id ->
                movie(id, "m-${id % 3}", rating = "%.1f".format(Locale.US, 6.0 + (id % 4) * 0.5),
                    added = (100 - id).toLong(), poster = if (id % 5 == 0) null else "p")
            }
            assertParity("small-movies-$movieCount", movies, emptyList())
        }
        val sparseMovies = listOf(
            movie(1, "solo-a", rating = "7.0"),
            movie(2, "pair", rating = "8.0"),
            movie(3, "pair", rating = "7.5"),
            movie(4, "solo-b", rating = "9.0", poster = null, backdrop = "b"),
            movie(5, "solo-c", rating = "6.0"),
        )
        val sparseSeries = (20..26).map { id ->
            series(id, "series-${id % 2}", rating = "%.1f".format(Locale.US, 6.5 + (id % 3) * 0.7),
                added = (50 - id).toLong())
        }
        assertParity("sparse-categories", sparseMovies, sparseSeries, rotationSeed = 3)
    }

    @Test
    fun categoryExhaustionFallbackMatchesBuild78() {
        val movies = (1..18).map { id ->
            movie(id, if (id % 2 == 0) "A" else "B", rating = "%.1f".format(Locale.US, 6.0 + id % 5),
                added = (500 - id).toLong())
        }
        val featured = assertParity("category-exhaustion", movies, emptyList())
        assertTrue(featured.isNotEmpty())
        val onlyTwoCategories = (1..12).map { id -> movie(100 + id, if (id <= 6) "A" else "B") }
        assertParity("category-exhaustion-poster-only", onlyTwoCategories, emptyList())
    }

    @Test
    fun sharedCategoryIdsAcrossContentTypesMatchBuild78() {
        val movies = (1..16).map { id ->
            movie(id, "shared-${id % 4}", rating = "%.1f".format(Locale.US, 7.0 + (id % 3)),
                added = (200 - id).toLong())
        }
        val series = (1..16).map { id ->
            series(id, "shared-${id % 4}", rating = "%.1f".format(Locale.US, 7.0 + ((id + 1) % 3)),
                added = (200 - id).toLong())
        }
        assertParity("shared-category-ids", movies, series, rotationSeed = 2)
    }

    @Test
    fun tiesAndLexicographicKeyOrderingMatchBuild78() {
        // Equal rating/added/artwork forces key-vs-id tie ordering (MOVIE:10 < MOVIE:2 lexicographically).
        val movies = listOf(2, 10, 1, 11, 3, 12, 4, 13, 5, 14, 6, 15).map { id ->
            movie(id, if (id % 2 == 0) "even" else "odd")
        }
        val series = listOf(2, 10, 1, 11, 3, 12).map { id ->
            series(id, if (id % 2 == 0) "even" else "odd")
        }
        assertParity("ties-key-order", movies, series, rotationSeed = 0)
        assertParity("ties-key-order-rotated", movies, series, rotationSeed = 9)
    }

    @Test
    fun watchedFallbackMatchesBuild78() {
        val movies = (1..12).map { id -> movie(id, "cat-${id % 3}", rating = "8.0", added = (100 - id).toLong()) }
        val history = movies.take(8).mapIndexed { index, item -> historyForMovie(item, updatedAt = 10_000L - index) }
        val featured = assertParity("watched-fallback", movies, emptyList(), history = history)
        // all watched keys must not be excluded because fresh unwatched pool < 8 falls back to raw
        assertTrue(featured.isNotEmpty())
    }

    @Test
    fun largeCatalogMatchesBuild78Exactly() {
        val movieCategories = (0 until 24).map { "m$it" }
        val seriesCategories = (0 until 18).map { "s$it" }
        val movies = List(69_310) { i ->
            val recency = 2_000_000L - i
            ContentItem(
                id = i,
                name = "PERF MOVIE ${i.toString().padStart(6, '0')}",
                categoryId = movieCategories[i % movieCategories.size],
                type = ContentType.MOVIE,
                posterUrl = "https://fixture.invalid/p.jpg",
                rating = if (i % 7 == 0) null else "%.1f".format(Locale.US, 5.0 + (i % 50) / 10.0),
                year = "2026",
                containerExtension = "mp4",
                addedAtEpochSeconds = recency,
                genre = if (i % 11 == 0) null else "GENRE ${i % 9}",
                backdropUrl = if (i % 5 == 0) "https://fixture.invalid/b.jpg" else null,
                plot = if (i % 13 == 0) "Long plot for feature ranking parity coverage across provider catalog rows." else null,
            )
        }
        val series = List(18_226) { i ->
            ContentItem(
                id = 500_000 + i,
                name = "PERF SERIES ${i.toString().padStart(6, '0')}",
                categoryId = seriesCategories[i % seriesCategories.size],
                type = ContentType.SERIES,
                posterUrl = if (i % 9 == 0) null else "https://fixture.invalid/p.jpg",
                rating = if (i % 5 == 0) null else "%.1f".format(Locale.US, 6.0 + (i % 40) / 10.0),
                year = "2025",
                containerExtension = "mp4",
                addedAtEpochSeconds = 1_000_000L - i,
                genre = "GENRE ${i % 6}",
                backdropUrl = if (i % 4 == 0) "https://fixture.invalid/b.jpg" else null,
            )
        }
        val history = listOf(
            historyForMovie(movies[3], updatedAt = 50_000L),
            historyForMovie(movies[317], updatedAt = 49_000L),
        )
        val favorites = setOf("MOVIE:0", "MOVIE:317", "SERIES:500001", "SERIES:500002")
        assertParity("large-catalog", movies, series, history = history, favorites = favorites, rotationSeed = 7)
    }
}
