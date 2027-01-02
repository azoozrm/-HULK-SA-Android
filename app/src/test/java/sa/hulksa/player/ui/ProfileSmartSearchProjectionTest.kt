package sa.hulksa.player.ui

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.HulkScreen
import sa.hulksa.player.HulkUiState
import sa.hulksa.player.MainDestination
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

/**
 * Regression proofs for bounded Search projections:
 * ALL and each content type compute eligibility, ranking and caps independently before any
 * result-slot sharing, while preserving stable typed keys and ordering.
 */
class ProfileSmartSearchProjectionTest {
    private fun item(
        id: Int,
        type: ContentType,
        name: String,
        rating: String? = "5.0",
        addedAt: Long = 1_000L - id,
    ): ContentItem = ContentItem(
        id = id,
        name = name,
        categoryId = "cat",
        type = type,
        posterUrl = null,
        rating = rating,
        year = "2026",
        containerExtension = "mp4",
        genre = "Drama",
        addedAtEpochSeconds = addedAt,
    )

    private fun state(
        movies: List<ContentItem> = emptyList(),
        series: List<ContentItem> = emptyList(),
        live: List<ContentItem> = emptyList(),
    ): HulkUiState = HulkUiState(
        screen = HulkScreen.MAIN,
        destination = MainDestination.SEARCH,
        catalogs = mapOf(
            ContentType.MOVIE to Catalog(
                categories = listOf(Category("cat", "افلام", ContentType.MOVIE)),
                items = movies,
            ),
            ContentType.SERIES to Catalog(
                categories = listOf(Category("cat", "مسلسلات", ContentType.SERIES)),
                items = series,
            ),
            ContentType.LIVE to Catalog(
                categories = listOf(Category("cat", "قنوات", ContentType.LIVE)),
                items = live,
            ),
        ),
        favorites = emptySet(),
        history = emptyList(),
        isProfileLibraryReady = true,
    )

    private fun key(item: ContentItem): String = "${item.type}:${item.id}"

    @Test
    fun `48 or more same-rank Series matches followed by Movie and Live keep all types eligible`() {
        runBlocking {
            val series = (0 until 55).map {
                item(
                    id = 1000 + it,
                    type = ContentType.SERIES,
                    name = "Match Series ${it.toString().padStart(2, '0')}",
                    rating = "2.0",
                )
            }
            val movie = item(7, ContentType.MOVIE, "Match Movie", rating = "9.4")
            val live = item(9, ContentType.LIVE, "Match Live", rating = "9.1")

            val projection = boundedSmartSearchProjection(
                state = state(movies = listOf(movie), series = series, live = listOf(live)),
                rawQuery = "match",
            )

            // Best-ranked candidates across all eligible types win the shared ALL rank bucket.
            assertTrue("Movie must not be displaced by 48+ Series matches", key(movie) in projection.all.map(::key))
            assertTrue("Live must not be displaced by 48+ Series matches", key(live) in projection.all.map(::key))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.all.size)
            assertEquals(listOf(key(movie)), projection.movies.map(::key))
            assertEquals(listOf(key(live)), projection.live.map(::key))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.series.size)
            assertEquals(1, projection.countFor(ContentType.MOVIE))
            assertEquals(1, projection.countFor(ContentType.LIVE))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(ContentType.SERIES))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(null))
        }
    }

    @Test
    fun `counts stay independent of the ALL cap even when higher-rated Series fill ALL`() {
        runBlocking {
            val series = (0 until 55).map {
                item(
                    id = 2000 + it,
                    type = ContentType.SERIES,
                    name = "Match Top Series ${it.toString().padStart(2, '0')}",
                    rating = "9.9",
                )
            }
            val movie = item(8, ContentType.MOVIE, "Match Lower Movie", rating = "4.0")
            val live = item(6, ContentType.LIVE, "Match Lower Live", rating = "3.0")

            val projection = boundedSmartSearchProjection(
                state = state(movies = listOf(movie), series = series, live = listOf(live)),
                rawQuery = "match",
            )

            // ALL legitimately keeps the 48 highest ranked candidates, but individual projections
            // and their counts must still expose the eligible Movie and Live matches.
            assertFalse(key(movie) in projection.all.map(::key))
            assertFalse(key(live) in projection.all.map(::key))
            assertEquals(listOf(key(movie)), projection.resultsFor(ContentType.MOVIE).map(::key))
            assertEquals(listOf(key(live)), projection.resultsFor(ContentType.LIVE).map(::key))
            assertEquals(1, projection.countFor(ContentType.MOVIE))
            assertEquals(1, projection.countFor(ContentType.LIVE))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(ContentType.SERIES))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(null))
        }
    }

    @Test
    fun `more than 120 mixed matches across ranks keep rank order overall cap and per-type counts`() {
        runBlocking {
            val series = (0 until 60).map {
                item(
                    id = 3000 + it,
                    type = ContentType.SERIES,
                    name = "Match Series ${it.toString().padStart(2, '0')}", // rank 1 prefix
                    rating = "9.0",
                )
            }
            val movies = (0 until 60).map {
                item(
                    id = 4000 + it,
                    type = ContentType.MOVIE,
                    name = "Series Match Movie ${it.toString().padStart(2, '0')}", // rank 2 token prefix
                    rating = "8.0",
                )
            }
            val live = (0 until 60).map {
                item(
                    id = 5000 + it,
                    type = ContentType.LIVE,
                    name = "Rematch Live ${it.toString().padStart(2, '0')}", // rank 3 contains
                    rating = "7.0",
                )
            }

            val projection = boundedSmartSearchProjection(
                state = state(movies = movies, series = series, live = live),
                rawQuery = "match",
            )

            assertEquals(SMART_SEARCH_MAX_RESULTS, projection.all.size)
            assertEquals(
                "rank 1 fills 48, rank 2 fills 48, rank 3 contributes the remaining 24",
                listOf(
                    ContentType.SERIES to 48,
                    ContentType.MOVIE to 48,
                    ContentType.LIVE to 24,
                ),
                projection.all.groupingBy { it.type }.eachCount().toList()
                    .sortedBy { (type, _) ->
                        listOf(ContentType.SERIES, ContentType.MOVIE, ContentType.LIVE).indexOf(type)
                    },
            )
            val lastSeriesIndex = projection.all.indexOfLast { it.type == ContentType.SERIES }
            val firstMovieIndex = projection.all.indexOfFirst { it.type == ContentType.MOVIE }
            val lastMovieIndex = projection.all.indexOfLast { it.type == ContentType.MOVIE }
            val firstLiveIndex = projection.all.indexOfFirst { it.type == ContentType.LIVE }
            assertTrue("rank 1 before rank 2", lastSeriesIndex < firstMovieIndex)
            assertTrue("rank 2 before rank 3", lastMovieIndex < firstLiveIndex)

            // Per-type projections retain their own bounded eligible sets independent of ALL.
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.series.size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.movies.size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.live.size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(ContentType.SERIES))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(ContentType.MOVIE))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, projection.countFor(ContentType.LIVE))
            assertEquals(SMART_SEARCH_MAX_RESULTS, projection.countFor(null))
            assertEquals(
                "ALL results keep unique stable typed keys",
                projection.all.size,
                projection.all.map(::key).distinct().size,
            )
        }
    }

    @Test
    fun `duplicate ids across content types keep distinct stable keys while same-type duplicates collapse`() {
        runBlocking {
            val movie = item(7, ContentType.MOVIE, "Match Shared")
            val series = item(7, ContentType.SERIES, "Match Shared")
            val live = item(7, ContentType.LIVE, "Match Shared")
            val duplicateSeries = item(7, ContentType.SERIES, "Match Duplicate Same Type")

            val projection = boundedSmartSearchProjection(
                state = state(
                    movies = listOf(movie),
                    series = listOf(series, duplicateSeries),
                    live = listOf(live),
                ),
                rawQuery = "match",
            )

            assertEquals(3, projection.all.size)
            assertEquals(setOf("MOVIE:7", "SERIES:7", "LIVE:7"), projection.all.map(::key).toSet())
            assertEquals(3, projection.all.map(::key).distinct().size)
            assertEquals(listOf("SERIES:7"), projection.resultsFor(ContentType.SERIES).map(::key))
            assertEquals("Match Shared", projection.series.single().name)
            assertNotNull(projection.resultsFor(ContentType.MOVIE).singleOrNull())
            assertNotNull(projection.resultsFor(ContentType.LIVE).singleOrNull())
        }
    }

    @Test
    fun `index owns unique typed keys collapsing same-type duplicates and preserving cross-type shared ids`() {
        runBlocking {
            val movie = item(7, ContentType.MOVIE, "Match Shared Movie")
            val seriesFirst = item(7, ContentType.SERIES, "Match Shared Series First")
            val seriesDuplicate = item(7, ContentType.SERIES, "Match Shared Series Duplicate")
            val live = item(7, ContentType.LIVE, "Match Shared Live")
            val duplicateMovie = item(7, ContentType.MOVIE, "Match Shared Movie Duplicate")
            val index = buildSmartSearchIndex(
                state(
                    movies = listOf(movie, duplicateMovie),
                    series = listOf(seriesFirst, seriesDuplicate),
                    live = listOf(live),
                ),
            )
            val keys = index.entries.map { key(it.item) }
            assertEquals(listOf("SERIES:7", "MOVIE:7", "LIVE:7"), keys)
            assertEquals("index keys are unique", keys.size, keys.distinct().size)
            assertEquals("Match Shared Series First", index.entries.first { it.item.type == ContentType.SERIES }.item.name)
            assertEquals("Match Shared Movie", index.entries.first { it.item.type == ContentType.MOVIE }.item.name)

            val projection = boundedSmartSearchProjection(
                state(
                    movies = listOf(movie, duplicateMovie),
                    series = listOf(seriesFirst, seriesDuplicate),
                    live = listOf(live),
                ),
                rawQuery = "match",
            )
            assertEquals(listOf("LIVE:7", "MOVIE:7", "SERIES:7"), projection.all.map(::key))
            assertEquals(setOf("SERIES:7", "MOVIE:7", "LIVE:7"), projection.all.map(::key).toSet())
        }
    }

    @Test
    fun `large mixed catalog keeps deterministic unique independent projections and bounded caps`() {
        runBlocking {
            val series = (0 until 320).map {
                item(
                    id = 10_000 + it,
                    type = ContentType.SERIES,
                    name = "Match Large Series ${it.toString().padStart(3, '0')}",
                    rating = "8.${it % 10}",
                )
            }
            val movies = (0 until 320).map {
                item(
                    id = 20_000 + it,
                    type = ContentType.MOVIE,
                    name = "Match Large Movie ${it.toString().padStart(3, '0')}",
                    rating = "7.${it % 10}",
                )
            }
            val live = (0 until 320).map {
                item(
                    id = 30_000 + it,
                    type = ContentType.LIVE,
                    name = "Match Large Live ${it.toString().padStart(3, '0')}",
                    rating = "6.${it % 10}",
                )
            }
            val state = state(movies = movies, series = series, live = live)
            val index = buildSmartSearchIndex(state)
            val indexKeys = index.entries.map { key(it.item) }
            assertEquals(960, index.entries.size)
            assertEquals(indexKeys.size, indexKeys.distinct().size)

            val first = boundedSmartSearchProjection(state, "match")
            val second = boundedSmartSearchProjection(state, "match")
            assertEquals(first.all.map(::key), second.all.map(::key))
            assertEquals(first.movies.map(::key), second.movies.map(::key))
            assertEquals(first.series.map(::key), second.series.map(::key))
            assertEquals(first.live.map(::key), second.live.map(::key))
            // All 960 items share rank 1, so the per-rank cap (48) bounds both ALL and each type
            // while the overall 120 cap remains an upper bound for mixed-rank catalogs.
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.all.size)
            assertTrue(first.all.size <= SMART_SEARCH_MAX_RESULTS)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.movies.size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.series.size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.live.size)
            assertEquals(first.all.size, first.all.map(::key).distinct().size)
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.countFor(ContentType.MOVIE))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.countFor(ContentType.SERIES))
            assertEquals(SMART_SEARCH_MAX_RESULTS_PER_RANK, first.countFor(ContentType.LIVE))
        }
    }

    @Test
    fun `rare match in a large catalog stays discoverable in its type and ALL projections`() {
        runBlocking {
            val noiseMovies = (0 until 250).map {
                item(40_000 + it, ContentType.MOVIE, "فيلم عادي ${it.toString().padStart(3, '0')}")
            }
            val noiseSeries = (0 until 250).map {
                item(50_000 + it, ContentType.SERIES, "مسلسل عادي ${it.toString().padStart(3, '0')}")
            }
            val rare = item(60_001, ContentType.MOVIE, "الهدف النادر جدا", rating = "9.9")
            val state = state(movies = noiseMovies + rare, series = noiseSeries)
            val projection = boundedSmartSearchProjection(state, "النادر")
            assertEquals(listOf("MOVIE:60001"), projection.movies.map(::key))
            assertEquals(listOf("MOVIE:60001"), projection.all.map(::key))
            assertEquals(0, projection.series.size)
            assertEquals(0, projection.live.size)
            assertEquals(1, projection.countFor(ContentType.MOVIE))
            assertEquals(1, projection.countFor(null))
        }
    }

    @Test
    fun `no-match query returns empty projections and zero counts without index fallback`() {
        runBlocking {
            val series = (0 until 220).map {
                item(70_000 + it, ContentType.SERIES, "Match Only Series ${it.toString().padStart(3, '0')}")
            }
            val state = state(series = series)
            val index = buildSmartSearchIndex(state)
            assertEquals(220, index.entries.size)
            val projection = boundedSmartSearchProjection(state, "شلالات بعيدة")
            assertTrue(projection.all.isEmpty())
            assertTrue(projection.movies.isEmpty())
            assertTrue(projection.series.isEmpty())
            assertTrue(projection.live.isEmpty())
            assertEquals(0, projection.countFor(null))
            assertEquals(0, projection.countFor(ContentType.MOVIE))
            assertEquals(0, projection.countFor(ContentType.SERIES))
            assertEquals(0, projection.countFor(ContentType.LIVE))
        }
    }

}
