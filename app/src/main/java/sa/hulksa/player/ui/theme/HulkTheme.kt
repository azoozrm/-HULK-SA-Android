package sa.hulksa.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import sa.hulksa.player.R
import java.util.Locale

@Immutable
data class HulkColors(
    val gold: Color = Color(0xFFE6C352),
    val goldBright: Color = Color(0xFFFFF0A8),
    val goldDeep: Color = Color(0xFF9A7A23),
    val background: Color = Color(0xFF030402),
    val surface: Color = Color(0xFF111108),
    val surfaceRaised: Color = Color(0xFF1B1A0E),
    val text: Color = Color(0xFFFFF9EB),
    val textMuted: Color = Color(0xFFB8B3A4),
    val line: Color = Color(0x47E6C352),
    val danger: Color = Color(0xFFFF746C),
)

/**
 * Horizon Gold V6 semantic token layer (P01). Immutable roles are opt-in for migrated
 * surfaces; legacy [HulkColors] and Material defaults remain untouched for unported callers.
 */
@Immutable
data class HulkV6Colors(
    val canvas: Color = Color(0xFF0E0E0E),
    val underlay: Color = Color(0xFF0B0B0B),
    val sheet: Color = Color(0xFF1D1D1C),
    val raised: Color = Color(0xFF222220),
    val end: Color = Color(0xFF1B1B1A),
    val rule: Color = Color(0x17FFFFFF),
    val utility: Color = Color(0x0EFFFFFF),
    val action: Color = Color(0xFFE6C352),
    val persistent: Color = Color(0xFFE6C352),
    val progress: Color = Color(0xFFE6C352),
    val onAction: Color = Color(0xFF161307),
    val remote: Color = Color(0xFFFFF0A8),
    val innerKeyline: Color = Color(0xBA130F09),
    val text: Color = Color(0xFFFAF5E7),
    val label: Color = Color(0xFFDFDACE),
    val secondary: Color = Color(0xFFC0BAAE),
    val hint: Color = Color(0xFFA09D92),
    val negative: Color = Color(0xFFFF837E),
    val tint: Color = Color(0x19E6C352),
    val focusFill: Color = Color(0x0DFFFFFF),
    val selectedFocusFill: Color = Color(0x2BE6C352),
    val video: Color = Color(0xFF050505),
    val toast: Color = Color(0xFF242423),
    val categoryFocus: Color = Color(0xFF252525),
)

val LocalHulkColors = staticCompositionLocalOf { HulkColors() }
val LocalHulkV6Colors = staticCompositionLocalOf { HulkV6Colors() }

@Composable
fun HulkTheme(content: @Composable () -> Unit) {
    val colors = HulkColors()
    val v6Colors = HulkV6Colors()
    val plex = FontFamily(
        Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
    )
    val baseTypography = Typography()
    val typography = Typography(
        displayLarge = baseTypography.displayLarge.withFamily(plex),
        displayMedium = baseTypography.displayMedium.withFamily(plex),
        displaySmall = baseTypography.displaySmall.withFamily(plex),
        headlineLarge = baseTypography.headlineLarge.withFamily(plex),
        headlineMedium = baseTypography.headlineMedium.withFamily(plex),
        headlineSmall = baseTypography.headlineSmall.withFamily(plex),
        titleLarge = baseTypography.titleLarge.withFamily(plex),
        titleMedium = baseTypography.titleMedium.withFamily(plex),
        titleSmall = baseTypography.titleSmall.withFamily(plex),
        bodyLarge = baseTypography.bodyLarge.withFamily(plex),
        bodyMedium = baseTypography.bodyMedium.withFamily(plex),
        bodySmall = baseTypography.bodySmall.withFamily(plex),
        labelLarge = baseTypography.labelLarge.withFamily(plex),
        labelMedium = baseTypography.labelMedium.withFamily(plex),
        labelSmall = baseTypography.labelSmall.withFamily(plex),
    )
    CompositionLocalProvider(
        LocalHulkColors provides colors,
        LocalHulkV6Colors provides v6Colors,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = colors.gold,
                onPrimary = Color(0xFF100E04),
                background = colors.background,
                surface = colors.surface,
                onBackground = colors.text,
                onSurface = colors.text,
                error = colors.danger,
            ),
            typography = typography,
        ) {
            ProvideTextStyle(
                value = typography.bodyLarge.copy(color = colors.text),
                content = content,
            )
        }
    }
}

private fun TextStyle.withFamily(fontFamily: FontFamily): TextStyle = copy(fontFamily = fontFamily)

// ---------------------------------------------------------------------------
// V6 text and bidi helpers (pure, JVM-testable).
// ---------------------------------------------------------------------------

private const val LRI = '\u2066'
private const val PDI = '\u2069'

private fun isLatinOrDigit(c: Char): Boolean =
    c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9'

private fun isLtrInlinePunctuation(c: Char): Boolean =
    c == '.' || c == ',' || c == ':' || c == '+' || c == '-' || c == '/' || c == '%' ||
        c == '×' || c == '&' || c == '\'' || c == '\u2014' || c == '\u2013'

/**
 * Wraps LTR runs (Latin provider names, years, numeric values, mixed Latin phrases and terminal
 * HD/4K quality suffixes) in Unicode LRI/PDI isolates. A complete Latin phrase such as
 * "The Last Light Beyond the Mountains — Extended Edition 4K" stays one isolated LTR run so RTL
 * paragraphs do not reverse its words. Arabic text and existing isolates are preserved verbatim.
 * The canonical source string is never modified by display helpers; this only affects rendering.
 */
fun v6BidiIsolate(text: String): String {
    if (text.isEmpty()) return text
    val out = StringBuilder(text.length + 8)
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (c == LRI) {
            val close = text.indexOf(PDI, startIndex = i + 1)
            if (close >= 0) {
                out.append(text, i, close + 1)
                i = close + 1
                continue
            }
            out.append(c)
            i += 1
            continue
        }
        if (c == PDI) {
            out.append(c)
            i += 1
            continue
        }
        if (isLatinOrDigit(c)) {
            val start = i
            var lastCore = i + 1
            i += 1
            while (i < text.length) {
                val n = text[i]
                if (isLatinOrDigit(n) || isLtrInlinePunctuation(n)) {
                    i += 1
                    lastCore = i
                } else if (n.isWhitespace()) {
                    var j = i
                    while (
                        j < text.length &&
                        (text[j].isWhitespace() || isLtrInlinePunctuation(text[j])) &&
                        text[j] != LRI && text[j] != PDI
                    ) {
                        j += 1
                    }
                    if (j < text.length && isLatinOrDigit(text[j])) {
                        i = j
                    } else {
                        break
                    }
                } else {
                    break
                }
            }
            out.append(LRI).append(text, start, lastCore).append(PDI)
            i = lastCore
        } else {
            out.append(c)
            i += 1
        }
    }
    return out.toString()
}


/**
 * Display-only provider-prefix formatter for Home hero and VOD/Continue Watching titles.
 *
 * Only complete known leading provider tags with their delimiter are stripped. The explicit
 * allowlist covers the previously supported technical tags plus the r04g provider tags and their
 * composite forms. Optional surrounding horizontal whitespace is tolerated before/after the
 * colon, and repeated recognized prefixes are removed in sequence. Internal punctuation, unknown
 * prefixes, case-only differences and canonical/source strings stay intact. If stripping would
 * leave an empty title, the original string is returned unchanged.
 */
private const val V6_LEADING_PROVIDER_TAG_PATTERN =
    "^[ \\t]*(?:" +
        "AR-TR-S|AR-DUB|AR-SUBS|AR-PTV|AR-EG|AR-DE|AR-KH|" +
        "4K-FR-HDR|4K-AR|4K-EN|4K-FR|4K-TR|4K-ES|IN-PI|" +
        "8K-AR|8K-EN|FHD|UHD|8K|AR|EN|FR|TR|HD|4K|SH|WIT|IN" +
        ")[ \\t]*:[ \\t]*"
private val V6_LEADING_PROVIDER_TAG = Regex(V6_LEADING_PROVIDER_TAG_PATTERN)

fun v6DisplayTitle(raw: String): String {
    var current = raw
    while (true) {
        val match = V6_LEADING_PROVIDER_TAG.find(current) ?: break
        val next = current.substring(match.range.last + 1)
        if (next.isBlank()) return raw
        current = next
    }
    return current.ifEmpty { raw }
}

private val V6_LEADING_CHANNEL_PREFIX = Regex("^[ \\t]*(?:AR|SS)[ \\t]*:[ \\t]*")

/**
 * Display-only cleaner for Home channel-row names. Confirmed leading `AR:` and `SS:` provider
 * prefixes are removed; channel numbers, quality/source cues (`4K`, `HD`, `RAW`, `25FPS`,
 * `EVENT ONLY`) and every other character remain untouched. If cleaning leaves nothing, the
 * original canonical name is displayed. Stored names, IDs, search, sorting and playback are
 * never mutated.
 */
fun v6DisplayChannelName(raw: String): String {
    var current = raw
    while (true) {
        val match = V6_LEADING_CHANNEL_PREFIX.find(current) ?: break
        val next = current.substring(match.range.last + 1)
        if (next.isBlank()) return raw
        current = next
    }
    return current.ifEmpty { raw }
}

/**
 * Display formatter for provider ratings in their documented source units. Xtream `rating` is a
 * 0–10 scale and `rating_5based` is a 0–5 subset; values outside those units (for example a
 * three-digit `608`) are not valid display ratings and are omitted instead of being rescaled or
 * replaced with an invented value. Positive valid values keep the accepted one-decimal format.
 */
internal fun v6DisplayRating(raw: String?): String? {
    val value = raw
        ?.trim()
        ?.toDoubleOrNull()
        ?.takeIf { it.isFinite() && it > 0.0 && it <= 10.0 }
        ?: return null
    return String.format(Locale.US, "%.1f", value)
}

/** Aref Ruqaa is restricted to short pure-Arabic display titles; everything else uses sans. */
fun v6UseDisplayFaceForTitle(title: String): Boolean {
    val trimmed = title.trim()
    if (trimmed.isEmpty() || trimmed.length > 24) return false
    var hasArabic = false
    for (c in trimmed) {
        if (isLatinOrDigit(c)) return false
        if (c in '\u0600'..'\u06FF') hasArabic = true
        if (c in '\u0660'..'\u0669') return false
    }
    return hasArabic
}
