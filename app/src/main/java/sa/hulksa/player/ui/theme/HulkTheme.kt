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

/**
 * Legacy field-name view over the V6 token layer for screens migrated in Batch 02.
 *
 * The property names stay stable for callers that still read `colors.gold`, `colors.surface`,
 * `colors.line` and friends while the rendered values become the approved Horizon Gold matte
 * neutral palette. Unported callers keep [LocalHulkColors] and its accepted defaults.
 */
internal fun HulkV6Colors.asLegacySurfacePalette(): HulkColors = HulkColors(
    gold = action,
    goldBright = remote,
    goldDeep = Color(0xFF9A7A23),
    background = canvas,
    surface = sheet,
    surfaceRaised = raised,
    text = text,
    textMuted = secondary,
    line = rule,
    danger = negative,
)

@Composable
fun v6SurfaceColors(): HulkColors = LocalHulkV6Colors.current.asLegacySurfacePalette()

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
        c == '×' || c == '&' || c == '\'' || c == '\u2014' || c == '\u2013' ||
        c == '(' || c == ')'

/**
 * Wraps LTR runs (Latin provider names, years, numeric values, mixed Latin phrases, parenthesized
 * LTR groups such as "(2026)" or "(EVENT ONLY)" and terminal HD/4K quality suffixes) in Unicode
 * LRI/PDI isolates. A complete Latin phrase such as "The Last Light Beyond the Mountains —
 * Extended Edition 4K" or "Live In This Moment (2026) (CN)" stays one isolated LTR run so RTL
 * paragraphs do not reverse its words or parenthetical tokens. Arabic text and existing isolates
 * are preserved verbatim. The canonical source string is never modified by display helpers; this
 * only affects rendering.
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
        val startsParenthesizedLtr = c == '(' && i + 1 < text.length && isLatinOrDigit(text[i + 1])
        if (isLatinOrDigit(c) || startsParenthesizedLtr) {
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


/** Display-only text roles for the shared idempotent title/channel formatter. */
internal enum class V6DisplayTextType {
    TITLE,
    CHANNEL,
    CATEGORY,
}

/**
 * Display-only result of the shared formatter. [text] is the complete cleaned display text;
 * [primaryText] separates the channel's primary name from recognized quality/number metadata for
 * the Home channel-card hierarchy. Canonical titles/names and stored data are never modified.
 */
internal data class V6DisplayText(
    val text: String,
    val primaryText: String,
    val sourceTags: List<String> = emptyList(),
    val qualityTags: List<String> = emptyList(),
    val channelNumbers: List<String> = emptyList(),
)

internal const val V6_DISPLAY_BIDI_MARKS =
    "\u061C\u200E\u200F\u202A\u202B\u202C\u202D\u202E\u2066\u2067\u2068\u2069\uFEFF"

private const val V6_DISPLAY_NOISE_CLASS = "\\s$V6_DISPLAY_BIDI_MARKS"

/**
 * Explicit, bounded provider-prefix allowlist. Order is longest-first so composite tags consume
 * their full token before (`AR-TR-D` before `AR-TR`, `AR`). Matching is case-insensitive only
 * for these complete tags followed by an optional-noise colon; arbitrary leading words are never
 * stripped. All prior r04/r04g/r04i tags remain supported.
 */
internal val V6_PROVIDER_TAGS: List<String> = listOf(
    "AR-ANM-S", "AR-IN-S", "AR-007", "AR-SHAM", "AR-POD", "AR-MA", "KRD-S",
    "AR-TR-D", "AR-TR-S", "AR-AS-S", "AR-DOC-S", "4K-FR-HDR",
    "AR-SUBS", "AR-CAM", "AR-PTV", "AR-DUB", "AR-EG", "AR-DE", "AR-KH", "AR-TR",
    "4K-AR", "4K-EN", "4K-FR", "4K-TR", "4K-ES", "IN-PI", "8K-AR", "8K-EN",
    "AR", "DE", "EN", "FHD", "FR", "TR", "UHD", "8K", "HD", "4K", "IN", "NM", "SA", "SH", "SS", "WIT", "NF",
).sortedByDescending { it.length }
private val V6_TITLE_PROVIDER_TAGS: Set<String> = V6_PROVIDER_TAGS.toSet()

// Frozen channel-prefix grammar (build 78 behavior must remain byte-identical).
private const val V6_LEADING_PROVIDER_TAG_PATTERN =
    "^[$V6_DISPLAY_NOISE_CLASS]*(" + "AR-TR-D|AR-TR-S|AR-AS-S|AR-DOC-S|4K-FR-HDR|" +
        "AR-SUBS|AR-CAM|AR-PTV|AR-DUB|AR-EG|AR-DE|AR-KH|AR-TR|" +
        "4K-AR|4K-EN|4K-FR|4K-TR|4K-ES|IN-PI|8K-AR|8K-EN|" +
        "AR|DE|EN|FHD|FR|TR|UHD|8K|HD|4K|IN|NM|SA|SH|SS|WIT" +
        ")[$V6_DISPLAY_NOISE_CLASS]*:[$V6_DISPLAY_NOISE_CLASS]*"

private val V6_LEADING_PROVIDER_TAG = Regex(
    V6_LEADING_PROVIDER_TAG_PATTERN,
    RegexOption.IGNORE_CASE,
)

// Type-aware movie/series title extension: adds the verified AR-ANM-S/AR-007/AR-MA/AR-POD/AR-SHAM/NF
// plus AR-IN-S/KRD-S prefixes while keeping the channel grammar above completely unchanged.
private const val V6_TITLE_LEADING_PROVIDER_TAG_PATTERN =
    "^[$V6_DISPLAY_NOISE_CLASS]*(AR-ANM-S|AR-IN-S|KRD-S|AR-007|AR-SHAM|AR-POD|AR-MA|NF|" +
        "AR-TR-D|AR-TR-S|AR-AS-S|AR-DOC-S|4K-FR-HDR|" +
        "AR-SUBS|AR-CAM|AR-PTV|AR-DUB|AR-EG|AR-DE|AR-KH|AR-TR|" +
        "4K-AR|4K-EN|4K-FR|4K-TR|4K-ES|IN-PI|8K-AR|8K-EN|" +
        "AR|DE|EN|FHD|FR|TR|UHD|8K|HD|4K|IN|NM|SA|SH|SS|WIT" +
        ")[$V6_DISPLAY_NOISE_CLASS]*:[$V6_DISPLAY_NOISE_CLASS]*"

private val V6_TITLE_LEADING_PROVIDER_TAG = Regex(
    V6_TITLE_LEADING_PROVIDER_TAG_PATTERN,
    RegexOption.IGNORE_CASE,
)

// Home favorite/recommended channel cards additionally recognize verified country/language source
// tags present in the live catalog aliases. Other Live TV channel formatting stays frozen.
private const val V6_HOME_CHANNEL_LEADING_PROVIDER_TAG_PATTERN =
    "^[$V6_DISPLAY_NOISE_CLASS]*(AR-ANM-S|AR-IN-S|KRD-S|AR-007|AR-SHAM|AR-POD|AR-MA|NF|" +
        "AR-TR-D|AR-TR-S|AR-AS-S|AR-DOC-S|4K-FR-HDR|" +
        "AR-SUBS|AR-CAM|AR-PTV|AR-DUB|AR-EG|AR-DE|AR-KH|AR-TR|" +
        "4K-AR|4K-EN|4K-FR|4K-TR|4K-ES|IN-PI|8K-AR|8K-EN|" +
        "AR|DE|EN|FHD|FR|TR|UHD|8K|HD|4K|IN|NM|SA|SH|SS|WIT|" +
        "BE|ES|NL|PL|PT|RO|RS|AZ|UK" +
        ")[$V6_DISPLAY_NOISE_CLASS]*:[$V6_DISPLAY_NOISE_CLASS]*"

private val V6_HOME_CHANNEL_LEADING_PROVIDER_TAG = Regex(
    V6_HOME_CHANNEL_LEADING_PROVIDER_TAG_PATTERN,
    RegexOption.IGNORE_CASE,
)

private val V6_SOURCE_TAG_SET = setOf(
    "AR", "AR-TR", "AR-TR-D", "AR-TR-S", "AR-DUB", "AR-EG", "AR-CAM", "AR-DOC-S",
    "AR-AS-S", "AR-DE", "AR-SUBS", "AR-PTV", "AR-KH", "IN", "IN-PI", "DE", "SH",
    "WIT", "SS", "SA", "NM", "AR-IN-S", "AR-ANM-S", "AR-007", "AR-MA", "AR-POD",
    "AR-SHAM", "KRD-S", "NF", "BE", "ES", "NL", "PL", "PT", "RO", "RS", "AZ", "UK",
)

private val V6_QUALITY_TAG_SET = setOf(
    "4K", "8K", "FHD", "UHD", "HD", "4K-AR", "4K-EN", "4K-FR", "4K-TR", "4K-ES",
    "4K-FR-HDR", "8K-AR", "8K-EN", "EN", "FR", "TR",
)

private val V6_CHANNEL_QUALITY_AND_EVENT = Regex(
    "(?i)\\(\\s*EVENT\\s+ONLY\\s*\\)|(?<![A-Za-z0-9])(?:EVENT\\s+ONLY|3840p|2160p|1080p|720p|480p|4K|8K|UHD|FHD|HD|SD|HDR|RAW|[0-9]{1,3}[ ]?FPS)(?![A-Za-z0-9])",
)

private val V6_CHANNEL_NUMBER_TOKEN = Regex(
    "(?<![A-Za-z0-9\u0660-\u0669\u06F0-\u06F9])([0-9\u0660-\u0669\u06F0-\u06F9]{1,4})(?![A-Za-z0-9\u0660-\u0669\u06F0-\u06F9])",
)

private fun extractChannelPresentation(cleaned: String): V6DisplayText {
    val quality = mutableListOf<String>()
    val numbers = mutableListOf<String>()
    val withoutQuality = V6_CHANNEL_QUALITY_AND_EVENT.replace(cleaned) { match ->
        val token = match.value.trim()
        quality += if (token.contains("EVENT", ignoreCase = true)) "EVENT ONLY" else token
        " "
    }
    val withoutNumbers = V6_CHANNEL_NUMBER_TOKEN.replace(withoutQuality) { match ->
        numbers += match.groupValues[1]
        " "
    }
    val primary = v6CollapseWhitespace(v6StripEmptyBrackets(withoutNumbers))
        .trim(' ', '\t', '-', ':', '|', '/', '\u00A0')
        .ifBlank { numbers.joinToString(" ").ifBlank { cleaned } }
    return V6DisplayText(
        text = cleaned,
        primaryText = primary,
        qualityTags = quality,
        channelNumbers = numbers,
    )
}

private val V6_UNIFIED_EXTRA_SOURCE_TAGS = listOf(
    "BE", "ES", "NL", "PL", "PT", "RO", "RS", "AZ", "UK",
)
private val V6_LANGUAGE_NAME_TAGS = listOf(
    "ARABIC", "ENGLISH", "TURKISH", "FRENCH",
    "عربي", "عربية", "انجليزي", "انجليزية", "تركي", "تركية", "فرنسي", "فرنسية",
    "إنجليزي", "إنجليزية",
)
private const val V6_GEOMETRIC_DECORATION_CHARS = "▼▲▶◀▸▾►◄◆◇■□▪▫●○"
private val V6_TRAILING_QUALITY_EXCLUSIONS = setOf(
    "HD", "FHD", "UHD", "4K", "8K", "4K-AR", "4K-EN", "4K-FR", "4K-TR", "4K-ES",
    "4K-FR-HDR", "8K-AR", "8K-EN",
)
// Tags that are also ordinary title words in at least one supported language. They only act as
// metadata when an explicit metadata delimiter supplies context, never as untouched title words.
private val V6_NATURAL_WORD_TAGS = setOf("BE", "DE", "EN", "ES", "IN", "WIT")
private val V6_LANGUAGE_NAME_TAG_SET: Set<String> =
    V6_LANGUAGE_NAME_TAGS.mapTo(HashSet()) { it.uppercase(Locale.ROOT) }
private val V6_LEADING_METADATA_TAGS: Set<String> =
    (V6_PROVIDER_TAGS + V6_UNIFIED_EXTRA_SOURCE_TAGS + V6_LANGUAGE_NAME_TAGS)
        .mapTo(HashSet()) { it.uppercase(Locale.ROOT) }
private val V6_TRAILING_METADATA_TAGS: Set<String> =
    (V6_PROVIDER_TAGS + V6_UNIFIED_EXTRA_SOURCE_TAGS)
        .mapTo(HashSet()) { it.uppercase(Locale.ROOT) }
        .also { tags -> tags.removeAll(V6_TRAILING_QUALITY_EXCLUSIONS) }
private val V6_INTERNAL_METADATA_TAGS: Set<String> =
    (V6_PROVIDER_TAGS + V6_UNIFIED_EXTRA_SOURCE_TAGS)
        .mapTo(HashSet()) { it.uppercase(Locale.ROOT) }
        .also { tags -> tags.removeAll(V6_TRAILING_QUALITY_EXCLUSIONS) }
private const val V6_DISPLAY_EDGE_SEPARATORS = "|: /\\,–—·•_-"

private data class V6CleanDisplayName(
    val text: String,
    val removedTags: List<String>,
)

private fun v6IsDisplayWhitespace(c: Char): Boolean = c.isWhitespace() || c == '\u00A0'

private fun v6IsDisplayWhitespaceCodePoint(cp: Int): Boolean =
    Character.isWhitespace(cp) || cp == 0x00A0

private fun v6IsEmojiLikeCodePoint(cp: Int): Boolean =
    cp in 0x1F000..0x1FAFF ||
        cp in 0x2600..0x27BF ||
        cp in 0x2B00..0x2BFF ||
        cp in 0x2300..0x23FF ||
        cp in 0x2190..0x21FF ||
        cp == 0xFE0F ||
        cp == 0xFE0E ||
        cp == 0x200D ||
        cp == 0x20E3

private fun v6IsEmojiBaseCodePoint(cp: Int): Boolean =
    cp in 0x1F000..0x1FAFF ||
        cp in 0x2600..0x27BF ||
        cp in 0x2B00..0x2BFF ||
        cp in 0x2300..0x23FF

private fun v6IsRegionalIndicator(cp: Int): Boolean = cp in 0x1F1E6..0x1F1FF

private fun v6LeadingEmojiEnd(input: String, start: Int): Int {
    if (start >= input.length) return start
    val first = input.codePointAt(start)
    if (v6IsRegionalIndicator(first)) {
        var i = start + Character.charCount(first)
        if (i < input.length) {
            val second = input.codePointAt(i)
            if (v6IsRegionalIndicator(second)) i += Character.charCount(second)
        }
        return i
    }
    if (!v6IsEmojiBaseCodePoint(first)) return start
    var i = start + Character.charCount(first)
    while (i < input.length) {
        val next = input.codePointAt(i)
        val width = Character.charCount(next)
        if (next == 0xFE0F || next == 0xFE0E || next == 0x20E3 || next in 0x1F3FB..0x1F3FF) {
            i += width
            continue
        }
        if (next == 0x200D) {
            val after = i + width
            if (after < input.length) {
                val joined = input.codePointAt(after)
                if (v6IsEmojiBaseCodePoint(joined) || v6IsRegionalIndicator(joined) ||
                    joined in 0x2640..0x2642 || joined in 0x2695..0x2696 || joined == 0x2764
                ) {
                    i = after + Character.charCount(joined)
                    continue
                }
            }
        }
        break
    }
    return i
}

private fun v6NeedsDisplayClean(raw: String): Boolean {
    val n = raw.length
    if (n == 0) return false
    var previousSpace = false
    for (i in 0 until n) {
        val c = raw[i]
        if (c == ' ') {
            if (i == 0 || i == n - 1 || previousSpace) return true
            previousSpace = true
        } else {
            previousSpace = false
            if (c == '\u00A0' || c.isWhitespace() || c in V6_DISPLAY_BIDI_MARKS ||
                c in V6_GEOMETRIC_DECORATION_CHARS ||
                c == '•' || c == ':' || c == '|' || c == '/' ||
                c == '[' || c == ']' || c == '(' || c == ')' || c == '{' || c == '}'
            ) return true
        }
    }
    return raw[0] in V6_DISPLAY_EDGE_SEPARATORS || raw[n - 1] in V6_DISPLAY_EDGE_SEPARATORS
}

private fun v6HasAnyBracket(input: String): Boolean {
    for (c in input) {
        if (c == '[' || c == ']' || c == '(' || c == ')' || c == '{' || c == '}') return true
    }
    return false
}

private fun v6StripDisplayNoise(input: String): String {
    var out: StringBuilder? = null
    for (i in input.indices) {
        val c = input[i]
        if (c in V6_DISPLAY_BIDI_MARKS || c in V6_GEOMETRIC_DECORATION_CHARS) {
            if (out == null) {
                out = StringBuilder(input.length)
                out.append(input, 0, i)
            }
            out.append(' ')
        } else if (out != null) {
            out.append(c)
        }
    }
    return out?.toString() ?: input
}

private fun v6StripRedundantBullets(input: String): String {
    if ('•' !in input) return input
    var out: StringBuilder? = null
    var i = 0
    while (i < input.length) {
        val c = input[i]
        if (c == '•') {
            var p = i
            var previous = -1
            while (p > 0) {
                val cp = input.codePointBefore(p)
                if (v6IsDisplayWhitespaceCodePoint(cp)) {
                    p -= Character.charCount(cp)
                } else {
                    previous = cp
                    break
                }
            }
            var q = i + 1
            var next = -1
            while (q < input.length) {
                val cp = input.codePointAt(q)
                if (v6IsDisplayWhitespaceCodePoint(cp)) {
                    q += Character.charCount(cp)
                } else {
                    next = cp
                    break
                }
            }
            if (previous < 0 || next < 0 ||
                v6IsEmojiLikeCodePoint(previous) || v6IsEmojiLikeCodePoint(next)
            ) {
                if (out == null) {
                    out = StringBuilder(input.length)
                    out.append(input, 0, i)
                }
                i += 1
                continue
            }
        }
        if (out != null) out.append(c)
        i += 1
    }
    return out?.toString() ?: input
}

private fun v6ReadTagTokenEnd(input: String, start: Int): Int {
    var i = start
    while (i < input.length) {
        val c = input[i]
        if (c.isLetterOrDigit() || c == '-') i++ else break
    }
    return i
}

private fun v6ParseBracketMetadata(content: String): List<String>? {
    val n = content.length
    var i = 0
    val tags = ArrayList<String>(2)
    while (i < n) {
        while (i < n && (v6IsDisplayWhitespace(content[i]) || content[i] == ',' ||
                content[i] == '/' || content[i] == '|' || content[i] == ':')
        ) i++
        if (i >= n) break
        val start = i
        while (i < n) {
            val c = content[i]
            if (c.isLetterOrDigit() || c == '-') i++ else break
        }
        if (i == start) return null
        val upper = content.substring(start, i).uppercase(Locale.ROOT)
        if (upper in V6_TRAILING_QUALITY_EXCLUSIONS) return null
        if (upper !in V6_LEADING_METADATA_TAGS) return null
        tags += upper
        if (i < n) {
            val c = content[i]
            if (!(v6IsDisplayWhitespace(c) || c == ',' || c == '/' || c == '|' || c == ':')) {
                return null
            }
        }
    }
    return tags.ifEmpty { null }
}

private fun v6StripBracketedMetadata(input: String, removed: MutableList<String>): String {
    if (!v6HasAnyBracket(input)) return input
    val n = input.length
    var out: StringBuilder? = null
    var i = 0
    while (i < n) {
        val c = input[i]
        val close = when (c) {
            '[' -> ']'
            '(' -> ')'
            '{' -> '}'
            else -> null
        }
        if (close != null) {
            var j = i + 1
            var depth = 1
            while (j < n) {
                if (input[j] == c) depth++
                else if (input[j] == close) {
                    depth--
                    if (depth == 0) break
                }
                j++
            }
            if (j < n && depth == 0) {
                val tags = v6ParseBracketMetadata(input.substring(i + 1, j))
                if (tags != null) {
                    if (out == null) {
                        out = StringBuilder(n)
                        out.append(input, 0, i)
                    }
                    out.append(' ')
                    removed += tags
                    i = j + 1
                    continue
                }
            }
        }
        if (out != null) out.append(c)
        i++
    }
    return out?.toString() ?: input
}

private fun v6StripEmptyBracketsOnce(input: String): String {
    val n = input.length
    var out: StringBuilder? = null
    var i = 0
    while (i < n) {
        val c = input[i]
        val close = when (c) {
            '[' -> ']'
            '(' -> ')'
            '{' -> '}'
            else -> null
        }
        if (close != null) {
            var j = i + 1
            while (j < n && v6IsDisplayWhitespace(input[j])) j++
            if (j < n && input[j] == close) {
                if (out == null) {
                    out = StringBuilder(n)
                    out.append(input, 0, i)
                }
                out.append(' ')
                i = j + 1
                continue
            }
        }
        if (out != null) out.append(c)
        i++
    }
    return out?.toString() ?: input
}

private fun v6StripEmptyBrackets(input: String): String {
    if (!v6HasAnyBracket(input)) return input
    var current = input
    repeat(4) {
        val next = v6StripEmptyBracketsOnce(current)
        if (next == current) return current
        current = next
    }
    return current
}

private fun v6StripLeadingMetadata(input: String, removed: MutableList<String>): String {
    val n = input.length
    var i = 0
    var out: StringBuilder? = null
    var changed = false
    while (i < n) {
        var j = i
        while (j < n && (v6IsDisplayWhitespace(input[j]) || input[j] == '|' ||
                input[j] == ':' || input[j] == '/')
        ) j++
        val emojiEnd = v6LeadingEmojiEnd(input, j)
        if (emojiEnd > j) {
            if (out != null) out.append(input, i, emojiEnd)
            i = emojiEnd
            continue
        }
        val tokenEnd = v6ReadTagTokenEnd(input, j)
        if (tokenEnd > j) {
            val upper = input.substring(j, tokenEnd).uppercase(Locale.ROOT)
            if (upper in V6_LEADING_METADATA_TAGS) {
                var k = tokenEnd
                while (k < n && v6IsDisplayWhitespace(input[k])) k++
                val compoundQuality = k < n && input[k] == '/' &&
                    upper in V6_TRAILING_QUALITY_EXCLUSIONS &&
                    run {
                        var next = k + 1
                        while (next < n && v6IsDisplayWhitespace(input[next])) next++
                        val nextEnd = v6ReadTagTokenEnd(input, next)
                        nextEnd > next &&
                            input.substring(next, nextEnd).uppercase(Locale.ROOT) in
                            V6_TRAILING_QUALITY_EXCLUSIONS
                    }
                if (k < n && !compoundQuality &&
                    (input[k] == ':' || input[k] == '|' || input[k] == '/' ||
                        input[k] == ']' || input[k] == ')' || input[k] == '}')
                ) {
                    if (out == null) {
                        out = StringBuilder(n)
                        out.append(input, 0, i)
                    }
                    out.append(' ')
                    removed += upper
                    changed = true
                    i = k
                    while (i < n && (v6IsDisplayWhitespace(input[i]) || input[i] == ':' ||
                            input[i] == '|' || input[i] == '/' || input[i] == ']' ||
                            input[i] == ')' || input[i] == '}')
                    ) i++
                    continue
                }
            }
        }
        if (changed) {
            out!!.append(input, i, n)
            return out.toString()
        }
        return input
    }
    return if (changed) out!!.toString() else input
}

private fun v6TrailingEmojiSuffixStart(input: String): Int {
    var i = input.length
    var sawEmoji = false
    while (i > 0) {
        val cp = input.codePointBefore(i)
        when {
            v6IsDisplayWhitespaceCodePoint(cp) -> i -= Character.charCount(cp)
            v6IsEmojiLikeCodePoint(cp) -> {
                sawEmoji = true
                i -= Character.charCount(cp)
            }
            else -> return if (sawEmoji) i else input.length
        }
    }
    return if (sawEmoji) i else input.length
}

private fun v6StripTrailingMetadata(input: String, removed: MutableList<String>): String {
    val n = input.length
    if (n == 0) return input
    val suffixStart = v6TrailingEmojiSuffixStart(input)
    if (suffixStart == 0) return input
    val suffix = if (suffixStart < n) input.substring(suffixStart) else ""
    var end = suffixStart
    var cutStart = suffixStart
    var consumed = false
    val pending = ArrayList<String>(2)
    while (true) {
        var p = end
        while (p > 0 && (v6IsDisplayWhitespace(input[p - 1]) || input[p - 1] == '|' ||
                input[p - 1] == ':' || input[p - 1] == '/')
        ) p--
        if (p <= 0) break
        var start = p
        while (start > 0) {
            val c = input[start - 1]
            if (c.isLetterOrDigit() || c == '-') start-- else break
        }
        if (start == p) break
        val token = input.substring(start, p)
        val upper = token.uppercase(Locale.ROOT)
        if (upper !in V6_TRAILING_METADATA_TAGS) break
        var sep = start
        while (sep > 0 && v6IsDisplayWhitespace(input[sep - 1])) sep--
        val hasExplicitSeparator = sep > 0 &&
            (input[sep - 1] == ':' || input[sep - 1] == '|' || input[sep - 1] == '/')
        if (!consumed) {
            if (!hasExplicitSeparator) break
        } else if (!hasExplicitSeparator) {
            // Only an explicit metadata stack token continues after the separated tag. Natural
            // title words (regardless of capitalization) and mixed-case title words stay intact.
            if (token != upper || upper in V6_NATURAL_WORD_TAGS) break
        }
        pending += upper
        consumed = true
        var removeStart = start
        if (hasExplicitSeparator) {
            removeStart = sep - 1
        }
        cutStart = removeStart
        end = removeStart
    }
    if (!consumed) return input
    removed += pending
    return input.substring(0, cutStart) + " " + suffix
}

private fun v6InternalTagCaseAllowed(token: String): Boolean {
    var hasUpper = false
    var hasLower = false
    for (c in token) {
        if (c in 'A'..'Z') hasUpper = true
        else if (c in 'a'..'z') hasLower = true
    }
    return !(hasUpper && hasLower)
}

private fun v6StripEmbeddedMetadata(input: String, removed: MutableList<String>): String {
    if (':' !in input) return input
    val n = input.length
    var i = 0
    var out: StringBuilder? = null
    while (i < n) {
        val colon = input.indexOf(':', i)
        if (colon < 0) break
        var p = colon
        while (p > 0 && v6IsDisplayWhitespace(input[p - 1])) p--
        var start = p
        while (start > 0) {
            val c = input[start - 1]
            if (c.isLetterOrDigit() || c == '-') start-- else break
        }
        if (start < p) {
            val token = input.substring(start, p)
            val upper = token.uppercase(Locale.ROOT)
            val boundary = start == 0 || v6IsDisplayWhitespace(input[start - 1]) ||
                input[start - 1] == '|' || input[start - 1] == '/' || input[start - 1] == '(' ||
                input[start - 1] == '[' || input[start - 1] == '{'
            if (boundary && upper in V6_INTERNAL_METADATA_TAGS &&
                upper !in V6_TRAILING_QUALITY_EXCLUSIONS &&
                upper !in V6_LANGUAGE_NAME_TAG_SET &&
                upper !in V6_NATURAL_WORD_TAGS &&
                v6InternalTagCaseAllowed(token)
            ) {
                if (out == null) {
                    out = StringBuilder(n)
                    out.append(input, 0, start)
                } else if (i < start) {
                    out.append(input, i, start)
                }
                out.append(' ')
                removed += upper
                var next = colon + 1
                while (next < n && v6IsDisplayWhitespace(input[next])) next++
                i = next
                continue
            }
        }
        if (out != null) out.append(input, i, colon + 1)
        i = colon + 1
    }
    if (out == null) return input
    out.append(input, i, n)
    return out.toString()
}

private fun v6CollapseWhitespace(input: String): String {
    val n = input.length
    var start = 0
    while (start < n && v6IsDisplayWhitespace(input[start])) start++
    var end = n
    while (end > start && v6IsDisplayWhitespace(input[end - 1])) end--
    if (start >= end) return ""
    var needsWork = start != 0 || end != n
    if (!needsWork) {
        var previousSpace = false
        for (i in start until end) {
            val space = v6IsDisplayWhitespace(input[i])
            if (space && previousSpace) {
                needsWork = true
                break
            }
            previousSpace = space
        }
    }
    if (!needsWork) return input
    val out = StringBuilder(end - start)
    var previousSpace = false
    for (i in start until end) {
        val c = input[i]
        if (v6IsDisplayWhitespace(c)) {
            if (!previousSpace) {
                out.append(' ')
                previousSpace = true
            }
        } else {
            out.append(c)
            previousSpace = false
        }
    }
    return out.toString()
}

private fun v6NormalizeCleanedText(input: String): String {
    val collapsed = v6CollapseWhitespace(input)
    if (collapsed.isEmpty()) return ""
    var start = 0
    var end = collapsed.length
    while (start < end && (collapsed[start] in V6_DISPLAY_EDGE_SEPARATORS || v6IsDisplayWhitespace(collapsed[start]))) start++
    while (end > start && (collapsed[end - 1] in V6_DISPLAY_EDGE_SEPARATORS || v6IsDisplayWhitespace(collapsed[end - 1]))) end--
    if (start == 0 && end == collapsed.length) return collapsed
    return collapsed.substring(start, end)
}

private fun v6CleanProviderDisplayName(raw: String): V6CleanDisplayName {
    if (raw.isEmpty()) return V6CleanDisplayName("", emptyList())
    if (!v6NeedsDisplayClean(raw)) return V6CleanDisplayName(raw, emptyList())
    val removed = ArrayList<String>(4)
    var current = raw
    var guard = 0
    while (guard++ < 8) {
        val before = current
        var next = v6StripDisplayNoise(current)
        if ('•' in next) next = v6StripRedundantBullets(next)
        if (v6HasAnyBracket(next)) {
            next = v6StripBracketedMetadata(next, removed)
            next = v6StripEmptyBrackets(next)
        }
        next = v6StripLeadingMetadata(next, removed)
        next = v6StripTrailingMetadata(next, removed)
        next = v6StripEmbeddedMetadata(next, removed)
        if (v6HasAnyBracket(next)) next = v6StripEmptyBrackets(next)
        next = v6NormalizeCleanedText(next)
        if (next == before) break
        current = next
        if (!v6NeedsDisplayClean(current)) break
    }
    return V6CleanDisplayName(current, removed)
}

/**
 * The one shared, idempotent, display-only formatter. Case-insensitive confirmed leading provider
 * tags are stripped repeatedly (stacked prefixes, surrounding whitespace and direction marks),
 * while natural internal colons/punctuation and unknown prefixes stay intact. CHANNEL results
 * additionally separate recognized source/quality/channel-number metadata from the primary name.
 * If cleaning would produce empty text the original source string is returned unchanged. Raw
 * provider data, stored titles, IDs, search, sorting and callbacks are never mutated.
 */
internal fun v6DisplayText(raw: String, type: V6DisplayTextType): V6DisplayText {
    val cleaned = v6CleanProviderDisplayName(raw)
    if (cleaned.text.isBlank()) {
        // Preserve existing empty-fallback policy for raw strings that contain only metadata.
        return V6DisplayText(text = raw, primaryText = raw)
    }
    val cleanedText = cleaned.text
    val sourceTags = cleaned.removedTags.filter { it in V6_SOURCE_TAG_SET || it in V6_UNIFIED_EXTRA_SOURCE_TAGS }
    val prefixQuality = cleaned.removedTags.filter { it in V6_QUALITY_TAG_SET }
    if (type == V6DisplayTextType.CHANNEL) {
        val base = extractChannelPresentation(cleanedText)
        return base.copy(
            sourceTags = sourceTags,
            qualityTags = prefixQuality + base.qualityTags,
        )
    }
    return V6DisplayText(
        text = cleanedText,
        primaryText = cleanedText,
        sourceTags = sourceTags,
        qualityTags = prefixQuality,
    )
}

/** Display-only content/episode title cleaner (no metadata splitting). */
fun v6DisplayTitle(raw: String): String = v6DisplayText(raw, V6DisplayTextType.TITLE).text

/** Display-only channel-name cleaner including the shared prefix allowlist and metadata split. */
internal fun v6DisplayChannel(raw: String): V6DisplayText =
    v6DisplayText(raw, V6DisplayTextType.CHANNEL)

/** Complete cleaned channel display name (source/quality cues preserved in the text). */
fun v6DisplayChannelName(raw: String): String =
    v6DisplayText(raw, V6DisplayTextType.CHANNEL).text

/** Display-only provider category cleaner using the same shared metadata/decoration policy. */
fun v6DisplayCategoryName(raw: String): String =
    v6DisplayText(raw, V6DisplayTextType.CATEGORY).text

internal fun v6DisplayCategory(raw: String): V6DisplayText =
    v6DisplayText(raw, V6DisplayTextType.CATEGORY)

/**
 * Home `favorite-live` / `popular-live` card presentation only. The raw provider string is never
 * modified; this returns a display title with recognized leading provider/country/language tags and
 * standalone resolution/RAW markers removed, plus the explicit provider-supplied quality label.
 * Quality tokens are canonicalized only within their explicit resolution equivalence group;
 * duplicate equivalents collapse, conflicting resolution groups omit the quality label, and RAW,
 * language codes, FPS and EVENT ONLY are never treated as resolution labels.
 */
internal data class V6HomeChannelCardPresentation(
    val title: String,
    val quality: String?,
)

private val V6_SUPERSCRIPT_EQUIVALENTS: Map<Char, Char> = mapOf(
    '\u1D2C' to 'A', '\u1D2E' to 'B', '\u1D30' to 'D', '\u1D31' to 'E', '\u1DA0' to 'F',
    '\u1D33' to 'G', '\u1D34' to 'H', '\u1D35' to 'I', '\u1D36' to 'J', '\u1D37' to 'K',
    '\u1D38' to 'L', '\u1D39' to 'M', '\u1D3A' to 'N', '\u1D3C' to 'O', '\u1D3E' to 'P',
    '\u1D3F' to 'R', '\u02E2' to 'S', '\u1D40' to 'T', '\u1D41' to 'U', '\u1D42' to 'W',
    '\u02E3' to 'X', '\u1D56' to 'p', '\u2070' to '0', '\u00B9' to '1', '\u00B2' to '2',
    '\u00B3' to '3', '\u2074' to '4', '\u2075' to '5', '\u2076' to '6', '\u2077' to '7',
    '\u2078' to '8', '\u2079' to '9',
)

private val V6_HOME_CHANNEL_MARKER = Regex(
    "(?i)(?<![A-Za-z0-9])(?:RAW|SD|HD|FHD|UHD|4K|8K|4320P|3840P|2160P|1080P|720P|480P)(?![A-Za-z0-9])",
)

private fun v6NormalizeChannelSuperscripts(text: String): String {
    if (text.isEmpty()) return text
    val out = StringBuilder(text.length)
    for (c in text) out.append(V6_SUPERSCRIPT_EQUIVALENTS[c] ?: c)
    return out.toString()
}

private fun v6HomeChannelQualityGroup(token: String): String? {
    val clean = token.uppercase(Locale.ROOT)
    return when (clean) {
        "SD", "480P" -> "SD"
        "HD", "720P" -> "HD"
        "FHD", "1080P" -> "FHD"
        "UHD", "4K", "2160P", "3840P" -> "4K"
        "8K", "4320P" -> "8K"
        else -> when {
            clean.startsWith("4K-") || clean == "4K" -> "4K"
            clean.startsWith("8K-") || clean == "8K" -> "8K"
            clean.startsWith("FHD-") -> "FHD"
            clean.startsWith("UHD-") -> "4K"
            clean.startsWith("HD-") -> "HD"
            clean.startsWith("SD-") -> "SD"
            else -> null
        }
    }
}

private fun v6HomeChannelResolvedQuality(tokens: List<String>): String? {
    if (tokens.isEmpty()) return null
    val byGroup = linkedMapOf<String, MutableList<String>>()
    for (token in tokens) {
        val group = v6HomeChannelQualityGroup(token) ?: continue
        byGroup.getOrPut(group) { mutableListOf() } += token.uppercase(Locale.ROOT)
    }
    if (byGroup.size != 1) return null
    val (group, values) = byGroup.entries.first()
    return when (group) {
        "4K" -> when {
            values.any { it == "4K" } -> "4K"
            values.any { it == "UHD" } -> "UHD"
            else -> "4K"
        }
        else -> group
    }
}

private val V6_HOME_CHANNEL_PROVIDER_TAGS: Set<String> =
    (V6_PROVIDER_TAGS + listOf("BE", "ES", "NL", "PL", "PT", "RO", "RS", "AZ", "UK")).toSet()

private val V6_HOME_CHANNEL_MARKER_TOKENS: Set<String> = setOf(
    "RAW", "SD", "HD", "FHD", "UHD", "4K", "8K",
    "4320P", "3840P", "2160P", "1080P", "720P", "480P",
)

private fun v6HomeDisplayNoise(c: Char): Boolean =
    c.isWhitespace() || c in V6_DISPLAY_BIDI_MARKS

private fun v6HomeAsciiAlnum(c: Char): Boolean =
    c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9'

private fun v6StripProviderTag(text: String, tags: Set<String>): Pair<String, Int>? {
    var i = 0
    while (i < text.length && v6HomeDisplayNoise(text[i])) i++
    // Optional leading pipe or opening bracket metadata delimiter.
    if (i < text.length && (text[i] == '|' || text[i] == '[' || text[i] == '(' || text[i] == '{')) i++
    while (i < text.length && v6HomeDisplayNoise(text[i])) i++
    val start = i
    while (i < text.length && !v6HomeDisplayNoise(text[i]) &&
        text[i] != ':' && text[i] != '|' && text[i] != ']' && text[i] != ')' && text[i] != '}'
    ) i++
    if (i == start) return null
    val tag = text.substring(start, i).uppercase(Locale.ROOT)
    if (tag !in tags) return null
    var delimiter = i
    while (delimiter < text.length && v6HomeDisplayNoise(text[delimiter])) delimiter++
    val hasDelimiter = delimiter < text.length &&
        (text[delimiter] == ':' || text[delimiter] == '|' || text[delimiter] == ']' ||
            text[delimiter] == ')' || text[delimiter] == '}')
    if (!hasDelimiter) return null
    delimiter += 1
    while (delimiter < text.length && v6HomeDisplayNoise(text[delimiter])) delimiter++
    return tag to delimiter
}

internal fun v6HomeChannelCardPresentation(raw: String): V6HomeChannelCardPresentation {
    val cleanedDisplay = v6CleanProviderDisplayName(raw)
    if (cleanedDisplay.text.isBlank()) {
        return V6HomeChannelCardPresentation(
            title = raw.trim().ifEmpty { raw },
            quality = null,
        )
    }
    val prefixQuality = cleanedDisplay.removedTags.toMutableList()
    val body = cleanedDisplay.text
    val normalized = v6NormalizeChannelSuperscripts(body)
    val qualityTokens = mutableListOf<String>()
    val markerRanges = mutableListOf<IntRange>()
    var scan = 0
    while (scan < normalized.length) {
        if (v6HomeAsciiAlnum(normalized[scan])) {
            val start = scan
            var end = scan + 1
            while (end < normalized.length && v6HomeAsciiAlnum(normalized[end])) end++
            val token = normalized.substring(start, end).uppercase(Locale.ROOT)
            if (token in V6_HOME_CHANNEL_MARKER_TOKENS) {
                markerRanges += start until end
                if (token != "RAW") qualityTokens += token
            }
            scan = end
        } else {
            scan += 1
        }
    }
    val removeRanges = mutableListOf<IntRange>()
    for (range in markerRanges) {
        if (removeRanges.isNotEmpty()) {
            val prev = removeRanges.last()
            val gapStart = prev.last + 1
            if (gapStart <= range.first) {
                val gap = normalized.substring(gapStart, range.first)
                // Markers separated only by quality punctuation/whitespace (e.g. 4K/UHD)
                // collapse as one metadata span so no orphan slash remains in the title.
                if (gap.isEmpty() || gap.all { it.isWhitespace() || it in "/|·,-_" }) {
                    removeRanges[removeRanges.lastIndex] = prev.first..range.last
                    continue
                }
            }
        }
        removeRanges += range
    }
    val titleBuilder = StringBuilder(body.length)
    var cursor = 0
    for (range in removeRanges) {
        if (range.first > cursor) titleBuilder.append(body, cursor, range.first)
        cursor = range.last + 1
    }
    if (cursor < body.length) titleBuilder.append(body, cursor, body.length)
    val cleanedTitle = v6CollapseWhitespace(v6StripEmptyBrackets(titleBuilder.toString()))
    if (cleanedTitle.isBlank()) {
        return V6HomeChannelCardPresentation(
            title = raw.trim().ifEmpty { raw },
            quality = null,
        )
    }
    return V6HomeChannelCardPresentation(
        title = cleanedTitle,
        quality = v6HomeChannelResolvedQuality(prefixQuality + qualityTokens),
    )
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
