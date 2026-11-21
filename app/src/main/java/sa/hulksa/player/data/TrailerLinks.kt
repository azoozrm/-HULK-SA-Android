package sa.hulksa.player.data

/**
 * Xtream portals expose an optional trailer inside `get_vod_info` / `get_series_info`.
 * Providers are inconsistent: some send a full link, some send a bare YouTube id, some send
 * the embed/shorts form. Every value is normalized to a single watchable link so the details
 * action can appear only when the provider actually supplied one.
 */
private val YOUTUBE_ID = Regex("^[A-Za-z0-9_-]{11}$")

internal fun normalizeTrailerUrl(raw: String?): String? {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty() || value.equals("null", true) || value.equals("[]", true)) return null
    if (YOUTUBE_ID.matches(value)) return youtubeWatchUrl(value)
    val lower = value.lowercase()
    if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
    if ("youtu.be/" in lower) {
        val id = value.substringAfter("youtu.be/").substringBefore('?').substringBefore('&').trim('/')
        return id.takeIf(YOUTUBE_ID::matches)?.let(::youtubeWatchUrl) ?: value
    }
    if ("youtube.com" in lower || "youtube-nocookie.com" in lower) {
        // Already a watch link: keep the provider's own timestamp/playlist parameters intact.
        if ("watch?" in lower) return value
        val id = when {
            "/embed/" in lower -> value.substringAfter("/embed/")
            "/shorts/" in lower -> value.substringAfter("/shorts/")
            "/v/" in lower -> value.substringAfter("/v/")
            else -> ""
        }.substringBefore('&').substringBefore('?').trim('/')
        return id.takeIf(YOUTUBE_ID::matches)?.let(::youtubeWatchUrl) ?: value
    }
    return value
}

private fun youtubeWatchUrl(id: String): String = "https://www.youtube.com/watch?v=$id"
