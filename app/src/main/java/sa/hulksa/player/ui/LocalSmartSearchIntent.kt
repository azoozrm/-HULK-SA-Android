package sa.hulksa.player.ui

import sa.hulksa.player.model.ContentType

/**
 * Fully local Arabic search intent. No model, key, network call or server dependency: a small
 * closed vocabulary turns a natural request such as «ابي فلم اكشن مصري» into a content type plus
 * genre/title keywords that the existing phonetic index can rank. Anything unrecognized returns
 * null so the accepted plain search keeps its exact behavior.
 */
internal data class LocalSearchIntent(
    val types: Set<ContentType>,
    val keywords: List<String>,
)

private val TYPE_WORDS: Map<String, ContentType> = mapOf(
    "فيلم" to ContentType.MOVIE,
    "فلم" to ContentType.MOVIE,
    "افلام" to ContentType.MOVIE,
    "أفلام" to ContentType.MOVIE,
    "موفي" to ContentType.MOVIE,
    "movie" to ContentType.MOVIE,
    "movies" to ContentType.MOVIE,
    "مسلسل" to ContentType.SERIES,
    "مسلسلات" to ContentType.SERIES,
    "سيريز" to ContentType.SERIES,
    "series" to ContentType.SERIES,
    "قناة" to ContentType.LIVE,
    "قنوات" to ContentType.LIVE,
    "بث" to ContentType.LIVE,
    "مباشر" to ContentType.LIVE,
    "لايف" to ContentType.LIVE,
    "live" to ContentType.LIVE,
    "channel" to ContentType.LIVE,
    "channels" to ContentType.LIVE,
)

private val INTENT_STOP_WORDS: Set<String> = setOf(
    "ابي", "ابغى", "ابحث", "بحث", "عن", "لي", "ورني", "عطني", "اعطني", "اريد", "ابا",
    "وش", "ايش", "شي", "شيء", "محتوى", "جديد", "افضل", "احسن", "كل", "جميع", "في", "من",
    "على", "مع", "او", "و", "اشوف", "شوف", "شاهد", "اقترح", "تنصحني", "ودي", "ابغا",
    "show", "me", "find", "want", "the", "a", "an", "for", "of", "please", "watch", "see",
)

/** Arabic request word to provider-facing genre/title keywords (Arabic + English). */
private val KEYWORD_SYNONYMS: Map<String, List<String>> = mapOf(
    "اكشن" to listOf("اكشن", "action"),
    "أكشن" to listOf("اكشن", "action"),
    "حركة" to listOf("اكشن", "action"),
    "كوميدي" to listOf("كوميديا", "كوميدي", "comedy"),
    "كوميديا" to listOf("كوميديا", "comedy"),
    "ضحك" to listOf("كوميديا", "comedy"),
    "دراما" to listOf("دراما", "drama"),
    "رعب" to listOf("رعب", "horror"),
    "مرعب" to listOf("رعب", "horror"),
    "خيال" to listOf("خيال", "sci-fi", "science fiction"),
    "انمي" to listOf("انمي", "anime"),
    "كرتون" to listOf("كرتون", "انيميشن", "animation", "cartoon"),
    "اطفال" to listOf("اطفال", "kids", "family", "عائلي"),
    "تركي" to listOf("تركي", "تركية", "turkish"),
    "تركية" to listOf("تركي", "تركية", "turkish"),
    "مصري" to listOf("مصري", "مصرية", "egyptian"),
    "مصرية" to listOf("مصري", "مصرية", "egyptian"),
    "هندي" to listOf("هندي", "هندية", "indian", "bollywood"),
    "هندية" to listOf("هندي", "هندية", "indian", "bollywood"),
    "اجنبي" to listOf("اجنبي", "اجنبية", "foreign"),
    "رياضة" to listOf("رياضة", "رياضي", "sport", "sports"),
    "رياضي" to listOf("رياضة", "رياضي", "sport", "sports"),
    "كورة" to listOf("كورة", "رياضة", "sport", "football"),
    "مباريات" to listOf("مباريات", "كورة", "sport", "football"),
    "وثائقي" to listOf("وثائقي", "documentary"),
    "رومانسي" to listOf("رومانسي", "romance", "romantic"),
    "اثارة" to listOf("اثارة", "thriller"),
    "غموض" to listOf("غموض", "mystery"),
    "عربي" to listOf("عربي", "عربية", "arabic"),
    "عربية" to listOf("عربي", "عربية", "arabic"),
)

internal fun parseLocalSearchIntent(raw: String): LocalSearchIntent? {
    val normalized = normalizeSearchText(raw)
    if (normalized.isBlank()) return null
    val words = normalized.split(' ').filter(String::isNotBlank)
    if (words.isEmpty()) return null

    val typeWords = normalizedTypeWords
    val stopWords = normalizedIntentStopWords
    val synonyms = normalizedKeywordSynonyms
    val types = words.mapNotNull { typeWords[it] }.toSet()
    val keywords = LinkedHashSet<String>()
    var recognized = types.isNotEmpty()
    words.forEach { word ->
        if (word in typeWords || word in stopWords) return@forEach
        val synonym = synonyms[word]
        if (synonym != null) {
            recognized = true
            keywords += synonym
        } else if (word.length >= 3) {
            keywords += word
        }
    }
    // Only a recognized type or genre word opts into intent handling; any other wording keeps
    // the accepted plain phonetic search exactly as it was.
    if (!recognized) return null
    return LocalSearchIntent(types = types, keywords = keywords.toList())
}

private val normalizedTypeWords: Map<String, ContentType> by lazy {
    TYPE_WORDS.entries.associate { (word, type) -> normalizeSearchText(word) to type }
}

private val normalizedIntentStopWords: Set<String> by lazy {
    INTENT_STOP_WORDS.mapTo(LinkedHashSet()) { normalizeSearchText(it) }
}

private val normalizedKeywordSynonyms: Map<String, List<String>> by lazy {
    KEYWORD_SYNONYMS.entries.associate { (word, keywords) ->
        normalizeSearchText(word) to keywords.map(::normalizeSearchText)
    }
}
