package sa.hulksa.player.data

import java.util.Locale
import sa.hulksa.player.model.Catalog
import sa.hulksa.player.model.Category
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType

/** Stable app-only Live category ID; never a provider category ID. */
internal const val VIRTUAL_SPORTS_4K_CATEGORY_ID = "virtual-sports-4k"
internal const val VIRTUAL_SPORTS_4K_CATEGORY_NAME = "قنوات رياضية 4K"

/**
 * Every app-only Live category shares this prefix; membership comes from its id list.
 */
internal const val VIRTUAL_LIVE_CATEGORY_ID_PREFIX = "virtual-"

/** Resolved presentation state for the active catalog. */
data class LiveSports4kCategory(
    val category: Category,
    val channelIds: List<Int>,
)

/**
 * Verified channels only.
 *
 * The provider catalog is noisy and channel names lie: `8K:`/`4K:`/`UHD:` are folder prefixes
 * that also carry SD and LQ feeds, `####` rows are section headers, and several channels named
 * «4K 3840p» deliver 544p or 720p on probe. Membership is therefore matched against this
 * measured list (normalized name), never against the name pattern alone. A channel that is not
 * present in the active catalog is skipped; the category disappears when nothing matches.
 */
internal val BUNDLED_LIVE_SPORTS_4K_ALIASES: List<String> = listOf(
    "BE: SOLO SPORT ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)",
    "NM: beIN ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)",
    "SS: beIN 2 ⁴ᴷ ³⁸⁴⁰ᵖ (EVENT ONLY)",
    "PL: ELEVEN SPORTS 1 4K/UHD",
    "PL: ELEVEN SPORTS 1 4K+",
)

private val FOLDER_PREFIX = Regex("^\\s*(8k|4k|uhd)\\s*:\\s*", RegexOption.IGNORE_CASE)

private val UHD_TOKENS = setOf("4k", "8k", "2160", "2160p", "3840", "3840p")

private fun normalizedAlias(raw: String): String =
    normalizeLiveForeignSportsAlias(FOLDER_PREFIX.replace(raw, ""))

private fun qualityRank(normalized: String): Int {
    val tokens = normalized.split(' ').toSet()
    return when {
        "8k" in tokens -> 2
        "4k" in tokens || "2160" in tokens || "2160p" in tokens ||
            "3840" in tokens || "3840p" in tokens -> 1
        else -> 0
    }
}

internal fun resolveLiveSports4kCategory(
    catalog: Catalog?,
    verifiedAliases: List<String> = BUNDLED_LIVE_SPORTS_4K_ALIASES,
): LiveSports4kCategory? {
    if (catalog == null) return null
    val aliases = verifiedAliases
        .asSequence()
        .map(::normalizedAlias)
        .filter(String::isNotEmpty)
        .distinct()
        .toList()
    if (aliases.isEmpty()) return null
    val aliasOrder = aliases.withIndex().associate { it.value to it.index }
    val matched = catalog.items.asSequence()
        .filter { it.type == ContentType.LIVE }
        .mapNotNull { item ->
            val alias = normalizedAlias(item.name)
            val index = aliasOrder[alias] ?: return@mapNotNull null
            Triple(index, item, alias)
        }
        .sortedWith(
            compareByDescending<Triple<Int, ContentItem, String>> { qualityRank(it.third) }
                .thenBy { it.first },
        )
        .map { it.second }
        .distinctBy(ContentItem::id)
        .toList()
    if (matched.isEmpty()) return null
    return LiveSports4kCategory(
        category = Category(
            id = VIRTUAL_SPORTS_4K_CATEGORY_ID,
            name = VIRTUAL_SPORTS_4K_CATEGORY_NAME,
            type = ContentType.LIVE,
        ),
        channelIds = matched.map(ContentItem::id),
    )
}

/** Kept for the probe tooling and tests: a name alone never grants membership. */
internal fun isSportsHighDefinitionLiveName(rawName: String): Boolean {
    if (rawName.contains('#')) return false
    val normalized = normalizedAlias(rawName)
    if (normalized.isEmpty() || normalized.contains("no event streaming")) return false
    val tokens = normalized.split(' ').toSet()
    if (tokens.any { it in setOf("sd", "lq") }) return false
    val sports = setOf(
        "bein", "ssc", "sport", "sports", "dazn", "eurosport", "espn", "ufc", "wwe",
        "nba", "nfl", "racing", "spo", "alkass", "tnt", "sky",
        "الرياضية", "رياضية", "رياضه",
    )
    if (tokens.none { it in sports }) return false
    return tokens.any { it in UHD_TOKENS } || normalized.contains("event only")
}
