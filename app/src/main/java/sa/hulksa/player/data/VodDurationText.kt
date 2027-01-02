package sa.hulksa.player.data

import java.util.Locale
import kotlin.math.roundToLong

/**
 * Bare numeric unit policy for an ambiguous provider duration text field.
 *
 * Xtream exposes explicit seconds in `duration_secs`/`duration_seconds`/`duration_sec` and an
 * ambiguous `duration` text field. The observed provider payload for feature films returns a bare
 * minute count in `duration` (for example `"133"` for a 2h 13m movie), while formatted values such
 * as `"2h 13m"`, `"01:54:00"` and `"2 mins"` carry their own units. The policy is explicit at
 * every call site so no numeric value is multiplied blindly.
 */
internal enum class BareDurationUnit {
    SECONDS,
    MINUTES,
    NONE,
}

/**
 * Unit-aware provider duration text parser shared by card metadata and details presentation.
 *
 * Supports `HH:MM:SS`/`MM:SS`, explicit hour/minute/second markers (`1h 54m`, `120 mins`,
 * `90 sec`) and - according to [bareNumericUnit] - a bare numeric value. Missing, malformed,
 * non-positive and unsupported values return null so no runtime is fabricated.
 */
internal fun parseVodDurationTextMs(
    raw: String?,
    bareNumericUnit: BareDurationUnit,
): Long? {
    val clean = raw?.trim()?.lowercase().orEmpty()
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
        return (totalSeconds * 1_000.0).roundToLong().takeIf { it > 0L }
    }

    // Explicit unit markers determine the source unit; never strip a marker and misread a number.
    var totalSeconds = 0.0
    var matchedUnit = false
    val remainder = VOD_DURATION_UNIT_TOKEN.replace(clean) { match ->
        val value = match.groupValues[1].toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?: return@replace match.value
        val unit = match.groupValues[2]
        val seconds = when {
            unit.startsWith("h") -> value * 3_600.0
            unit.startsWith("m") -> value * 60.0
            else -> value
        }
        if (seconds > 0.0) {
            totalSeconds += seconds
            matchedUnit = true
        }
        // Zero-valued unit tokens (for example a trailing `0m` in `2h 0m`) are legitimate
        // padding; they are removed without invalidating the explicit unit already parsed.
        ""
    }.replace(VOD_DURATION_SEPARATOR, "").trim()
    if (matchedUnit && remainder.isEmpty()) {
        return (totalSeconds * 1_000.0).roundToLong().takeIf { it > 0L }
    }

    val value = clean.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: return null
    return when (bareNumericUnit) {
        BareDurationUnit.MINUTES -> (value * 60.0 * 1_000.0).roundToLong().takeIf { it > 0L }
        BareDurationUnit.SECONDS -> (value * 1_000.0).roundToLong().takeIf { it > 0L }
        BareDurationUnit.NONE -> null
    }
}

/** Compact movie/hero duration label matching the approved `2h 13m`, `2h`, `45m` format. */
internal fun formatVodDurationMinutes(durationMs: Long?): String? {
    val totalMinutes = durationMs?.takeIf { it > 0L }?.div(60_000L) ?: return null
    if (totalMinutes <= 0L) return null
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L && minutes > 0L -> String.format(Locale.US, "%dh %02dm", hours, minutes)
        hours > 0L -> String.format(Locale.US, "%dh", hours)
        else -> String.format(Locale.US, "%dm", totalMinutes)
    }
}

private val VOD_DURATION_UNIT_TOKEN = Regex(
    """(\d+(?:\.\d+)?)\s*(hours?|hrs?|hr|h|minutes?|mins?|min|m|seconds?|secs?|sec|s)""",
)
private val VOD_DURATION_SEPARATOR = Regex("""[\s,]+""")
