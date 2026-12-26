package sa.hulksa.player.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import sa.hulksa.player.BuildConfig
import sa.hulksa.player.model.AuthenticatedSession
import java.io.IOException
import java.util.concurrent.TimeUnit

data class MovieCardTechnicalMetadata(
    val quality: String? = null,
    val durationMs: Long? = null,
    val plot: String? = null,
    val genre: String? = null,
    val artworkUrl: String? = null,
    /** True only for a successfully parsed valid provider payload. */
    val succeeded: Boolean = false,
)

class MovieCardMetadataClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    suspend fun fetch(
        session: AuthenticatedSession,
        movieId: Int,
    ): MovieCardTechnicalMetadata = withContext(Dispatchers.IO) {
        val url = (session.portal.baseUrl.trimEnd('/') + "/player_api.php")
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("username", session.credentials.username)
            .addQueryParameter("password", session.credentials.password)
            .addQueryParameter("action", "get_vod_info")
            .addQueryParameter("vod_id", movieId.toString())
            .build()

        val request = Request.Builder()
            .url(url)
            .get()
            .header("Accept", JSON.toString())
            .header("User-Agent", "HULK-SA/${BuildConfig.VERSION_NAME} Android")
            .build()

        val root = try {
            client.executeCancellable(request) { response ->
                val body = try {
                    BoundedJsonResponseReader.readResponse(response, XtreamJsonLimits.VOD_INFO)
                } catch (_: XtreamJsonGuardException) {
                    return@executeCancellable null
                }
                if (!response.isSuccessful || body.looksLikeChallenge()) {
                    return@executeCancellable null
                }
                try {
                    XtreamJsonParser.parseObject(body)
                } catch (_: XtreamJsonGuardException) {
                    null
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (_: IOException) {
            null
        } catch (_: Exception) {
            null
        } ?: return@withContext MovieCardTechnicalMetadata(succeeded = false)

        val info = root.optJSONObject("info")
        val movieData = root.optJSONObject("movie_data")

        val durationMs = sequenceOf(info, movieData, root)
            .filterNotNull()
            .mapNotNull(::durationMsFrom)
            .firstOrNull()

        val height = sequenceOf(
            info,
            info?.nestedObject("video"),
            info?.nestedObject("stream_info"),
            movieData,
            movieData?.nestedObject("video"),
            movieData?.nestedObject("stream_info"),
            root.nestedObject("video"),
            root.nestedObject("stream_info"),
            root,
        )
            .filterNotNull()
            .mapNotNull(::videoHeightFrom)
            .firstOrNull()

        // Presentation fields ride the same already-loaded payload; no extra request is made.
        val presentation = cardPresentationMetadataFrom(
            sources = listOf(info, movieData, root),
            portalBaseUrl = session.portal.baseUrl,
        )

        MovieCardTechnicalMetadata(
            quality = qualityLabel(height),
            durationMs = durationMs,
            plot = presentation.plot,
            genre = presentation.genre,
            artworkUrl = presentation.artworkUrl,
            succeeded = true,
        )
    }

    private fun durationMsFrom(source: JSONObject): Long? {
        val seconds = listOf(
            "duration_secs",
            "duration_seconds",
            "duration_sec",
        )
            .asSequence()
            .mapNotNull { key -> source.positiveLong(key) }
            .firstOrNull()
        if (seconds != null) return seconds * 1_000L

        source.nullableText("duration")
            ?.let { parseDurationTextMs(it, numericValueIsMinutes = false) }
            ?.let { return it }

        return source.nullableText("runtime")
            ?.let { parseDurationTextMs(it, numericValueIsMinutes = true) }
    }

    private fun videoHeightFrom(source: JSONObject): Int? {
        listOf(
            "height",
            "video_height",
            "resolution_height",
        )
            .asSequence()
            .mapNotNull { key -> source.positiveInt(key) }
            .firstOrNull()
            ?.let { return it }

        val resolution = listOf(
            "resolution",
            "video_resolution",
            "dimensions",
            "dimension",
        )
            .asSequence()
            .mapNotNull { key -> source.nullableText(key) }
            .firstOrNull()

        val match = resolution
            ?.let(RESOLUTION_REGEX::find)
            ?: return null

        val first = match.groupValues.getOrNull(1)?.toIntOrNull()
        val second = match.groupValues.getOrNull(2)?.toIntOrNull()
        if (first == null || second == null || first <= 0 || second <= 0) return null

        // Resolution may arrive as 1920x1080 or 1080x1920.
        // The smaller dimension is the stable vertical-resolution signal for
        // normal landscape and portrait video without guessing orientation.
        return minOf(first, second)
    }

    private fun qualityLabel(height: Int?): String? = when {
        height == null || height <= 0 -> null
        height >= 2160 -> "4K"
        height >= 1440 -> "QHD"
        height >= 1080 -> "FHD"
        height >= 720 -> "HD"
        else -> "SD"
    }

    private fun parseDurationTextMs(
        raw: String,
        numericValueIsMinutes: Boolean,
    ): Long? {
        val clean = raw.trim().lowercase()
        if (clean.isEmpty()) return null

        if (':' in clean) {
            val parts = clean.split(':').map(String::trim)
            val totalSeconds = when (parts.size) {
                3 -> {
                    val hours = parts[0].toLongOrNull() ?: return null
                    val minutes = parts[1].toLongOrNull() ?: return null
                    val seconds = parts[2].toDoubleOrNull() ?: return null
                    hours * 3_600.0 + minutes * 60.0 + seconds
                }
                2 -> {
                    val minutes = parts[0].toLongOrNull() ?: return null
                    val seconds = parts[1].toDoubleOrNull() ?: return null
                    minutes * 60.0 + seconds
                }
                else -> return null
            }
            return (totalSeconds * 1_000.0).toLong().takeIf { it > 0L }
        }

        // Explicit unit markers (for example `120 mins`, `1h 54m`, `90 sec`) determine the
        // source unit; never strip a minute marker and then misread the number as seconds.
        val unitToken = DURATION_UNIT_TOKEN
        var totalSeconds = 0.0
        var matchedUnit = false
        val remainder = unitToken.replace(clean) { match ->
            val value = match.groupValues[1].toDoubleOrNull()
                ?.takeIf { it.isFinite() && it > 0.0 }
                ?: return@replace match.value
            val unit = match.groupValues[2]
            totalSeconds += when {
                unit.startsWith("h") -> value * 3_600.0
                unit.startsWith("m") -> value * 60.0
                else -> value
            }
            matchedUnit = true
            ""
        }.replace(DURATION_SEPARATOR, "").trim()
        if (matchedUnit && remainder.isEmpty()) {
            return (totalSeconds * 1_000.0).toLong().takeIf { it > 0L }
        }

        // Bare numeric text keeps the field's documented default unit (`duration` seconds,
        // numeric `runtime` minutes) without guessing or rewriting the provider value.
        val value = clean.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
        val seconds = if (numericValueIsMinutes) value * 60.0 else value
        return (seconds * 1_000.0).toLong().takeIf { it > 0L }
    }

    private fun JSONObject.positiveLong(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val value = opt(key)
        return when (value) {
            is Number -> value.toLong()
            is String -> value.trim().toDoubleOrNull()?.toLong()
            else -> null
        }?.takeIf { it > 0L }
    }

    private fun JSONObject.positiveInt(key: String): Int? =
        positiveLong(key)?.toInt()?.takeIf { it > 0 }

    private fun JSONObject.nullableText(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key)
            .trim()
            .takeUnless { it.isEmpty() || it.equals("null", ignoreCase = true) }
    }

    private fun JSONObject.nestedObject(key: String): JSONObject? {
        val value = opt(key)
        return when (value) {
            is JSONObject -> value
            is String -> value
                .trim()
                .takeIf { it.startsWith("{") }
                ?.let { runCatching { XtreamJsonParser.parseObject(it) }.getOrNull() }
            else -> null
        }
    }

    private fun String.looksLikeChallenge(): Boolean {
        val prefix = trimStart().take(512).lowercase()
        return prefix.startsWith("<!doctype html") ||
            prefix.startsWith("<html") ||
            "cloudflare" in prefix ||
            "sorry, you have been blocked" in prefix
    }

    private companion object {
        val JSON = "application/json".toMediaType()
        val RESOLUTION_REGEX = Regex("""(\d{3,5})\s*[xX×]\s*(\d{3,5})""")
        val DURATION_UNIT_TOKEN = Regex(
            """(\d+(?:\.\d+)?)\s*(hours?|hrs?|hr|h|minutes?|mins?|min|m|seconds?|secs?|sec|s)""",
        )
        val DURATION_SEPARATOR = Regex("""[\s,]+""")
    }
}
