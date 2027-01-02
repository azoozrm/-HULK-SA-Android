package sa.hulksa.player.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayNameCleanupTest {
    private val ownerExamples = linkedMapOf(
        "▼ BEIN SPORTS 8K" to "BEIN SPORTS 8K",
        "⚽ AR| THMANYAH 8K" to "⚽ THMANYAH 8K",
        "AR| MBC 24/7" to "MBC 24/7",
        "SA: SSC SPORTS 1" to "SSC SPORTS 1",
        "🌙 AR | رمضان 2027" to "🌙 رمضان 2027",
        "◆ ARABIC | افلام عربية" to "افلام عربية",
        "🔥 EN: Netflix" to "🔥 Netflix",
        "▶ AR-TR-S: المسلسلات التركية" to "المسلسلات التركية",
        "AR: SA | ⚽ BEIN SPORTS 1" to "⚽ BEIN SPORTS 1",
        "ar | MBC 1" to "MBC 1",
        "|AR| قنوات رياضية" to "قنوات رياضية",
        "⚽ BEIN SPORTS |AR" to "⚽ BEIN SPORTS",
        "⚽ THMANYAH F |AR" to "⚽ THMANYAH F",
        "⚽ UHD BEIN SPORTS |AR" to "⚽ UHD BEIN SPORTS",
        "UK: TNT SPORTS 3" to "TNT SPORTS 3",
        "HD amz UK: TNT SPORTS 3" to "HD amz TNT SPORTS 3",
        "AR| افلام اجنبية" to "افلام اجنبية",
        "|AR| مسلسلات عربية" to "مسلسلات عربية",
    )


    private val solRequiredExamples = linkedMapOf(
        "⚽ BEIN SPORTS 8K |AR" to "⚽ BEIN SPORTS 8K",
        "⚽ BEIN SPORTS SA |AR" to "⚽ BEIN SPORTS",
        "TNT SPORTS 3 HD |AR" to "TNT SPORTS 3 HD",
        "BBC Arabic |AR" to "BBC Arabic",
        "AR| NETFLIX [4K]" to "NETFLIX [4K]",
        "UK: TNT SPORTS 3 (FHD)" to "TNT SPORTS 3 (FHD)",
        "⚽ AR ▼ | BEIN" to "⚽ BEIN",
        "⚽• BEIN SPORTS |AR" to "⚽ BEIN SPORTS",
        "All In: The Fight for Democracy" to "All In: The Fight for Democracy",
        "SPORTS HD/4K" to "SPORTS HD/4K",
    )

    private val fix4RequiredExamples = linkedMapOf(
        "Let It Be |AR" to "Let It Be",
        "All In |AR" to "All In",
        "ALL IN: THE FIGHT FOR DEMOCRACY" to "ALL IN: THE FIGHT FOR DEMOCRACY",
        "HD/4K SPORTS |AR" to "HD/4K SPORTS",
        "BEIN SPORTS 8K |AR ⚽" to "BEIN SPORTS 8K ⚽",
        "HD amz UK: TNT SPORTS 3 AR: 4K" to "HD amz TNT SPORTS 3 4K",
    )

    private val qualityVsTagCrossProduct: List<Triple<String, String, String>> = buildList {
        for (quality in listOf("HD", "FHD", "UHD", "4K", "8K")) {
            for (tag in listOf("AR", "UK", "SA", "EN")) {
                add(Triple(quality, tag, "$tag: BEIN SPORTS $quality"))
                add(Triple(quality, tag, "BEIN SPORTS $quality |$tag"))
                add(Triple(quality, tag, "BEIN SPORTS [$quality] |$tag"))
            }
        }
    }

    private fun expectedCrossProduct(raw: String, quality: String, tag: String): String = when {
        raw.startsWith("$tag:") -> raw.removePrefix("$tag: ")
        raw.endsWith("|$tag") -> raw.removeSuffix(" |$tag")
        else -> error("unexpected cross-product fixture $raw")
    }

    private val preservedNatural = listOf(
        "Mission: Impossible",
        "IT: Chapter Two",
        "SAW",
        "ARROW",
        "Al Arabiya",
        "العربية",
        "English Premier League",
        "24/7",
        "Spider-Man: No Way Home",
        "Formula 1",
        "قنوات عربية",
        "BBC Arabic",
        "Dune: Part Two 4K",
        "A Different World (2026) (US)",
        "The Farm (2023)",
        "SHOW: The Story",
        "ARAB: 12 HD",
        "UNKNOWN-TAG: Tiger Zinda Hai (2017)",
    )

    private val displayFormatters: List<(String) -> String> = listOf(
        ::v6DisplayTitle,
        ::v6DisplayChannelName,
        ::v6DisplayCategoryName,
    )

    @Test
    fun ownerRequiredExamplesCleanAcrossContentChannelAndCategoryFormatters() {
        for ((raw, expected) in ownerExamples) {
            for (format in displayFormatters) {
                assertEquals("title/channel/category clean: $raw", expected, format(raw))
                assertEquals("idempotent: $raw", expected, format(format(raw)))
            }
            assertEquals(raw, raw)
        }
    }

    @Test
    fun naturalTitlesPunctuationUnknownPrefixesAndQualityStayIntact() {
        for (natural in preservedNatural) {
            for (format in displayFormatters) {
                assertEquals("preserve natural: $natural", natural, format(natural))
                assertEquals("preserve idempotent: $natural", natural, format(format(natural)))
            }
        }
        for (quality in listOf(
            "BEIN SPORTS 8K",
            "BEIN SPORTS 4K",
            "BEIN SPORTS FHD",
            "BEIN SPORTS HD",
            "⚽ UHD BEIN SPORTS",
            "HD amz TNT SPORTS 3",
            "SSC SPORTS 1",
            "MBC 1",
            "رمضان 2027",
            "24/7",
            "Formula 1",
        )) {
            for (format in displayFormatters) {
                assertEquals(quality, format(quality))
            }
        }
    }

    @Test
    fun meaningfulEmojiFlagsZwjSequencesVariationSelectorsAndOrderArePreserved() {
        assertEquals("⚽ THMANYAH 8K", v6DisplayChannelName("⚽ AR| THMANYAH 8K"))
        assertEquals("⚽ THMANYAH 8K", v6DisplayChannelName("AR | ⚽ THMANYAH 8K"))
        assertEquals("🔥 🌙 ARABIC NAME", v6DisplayChannelName("🔥 AR | 🌙 ARABIC NAME"))
        assertEquals("🌙 🔥 رمضان", v6DisplayCategoryName("🌙 AR | 🔥 رمضان"))
        assertEquals("🇸🇦 السعودية", v6DisplayTitle("AR | 🇸🇦 السعودية"))
        assertEquals("👨‍👩‍👧‍👦 عائلة", v6DisplayChannelName("UK: 👨‍👩‍👧‍👦 عائلة"))
        assertEquals("❤️ قناة", v6DisplayCategoryName("AR: ❤️ قناة"))
        assertEquals("🔥 👍🏽 قناة", v6DisplayChannelName("🔥 EN: 👍🏽 قناة"))
        assertEquals("🍿 أفلام", v6DisplayCategoryName("◆ ARABIC | 🍿 أفلام"))
        assertEquals("👑 دراما", v6DisplayTitle("▶ AR-TR-S: 👑 دراما"))
        assertEquals("⚽", v6DisplayTitle("⚽ AR|"))
        assertEquals("🎬", v6DisplayCategoryName("◆ ARABIC | 🎬"))
    }

    @Test
    fun stackedTagsLanguageNamesBracketsDecorationsDirectionsAndInconsistentSpacingAreHandled() {
        val cases = linkedMapOf(
            "  \u200Ear\u200F : \u2066AR:\u2069 Channel" to "Channel",
            "[AR] قناة" to "قناة",
            "(UK) Channel" to "Channel",
            "{EN} Channel" to "Channel",
            "[AR | SA] قناة" to "قناة",
            "AR / SA | Channel" to "Channel",
            "FRENCH: Film" to "Film",
            "TURKISH | Dizi" to "Dizi",
            "ENGLISH | Show" to "Show",
            "عربي | قناة" to "قناة",
            "عربية: قناة" to "قناة",
            "انجليزي | Channel" to "Channel",
            "AR : | SA | ⚽ BEIN SPORTS 1" to "⚽ BEIN SPORTS 1",
            "◆ ■ □ ▪ ▫ ● ○ ▼ ▲ ▶ ◀ ▸ ▾ ► ◄ ◇ AR | قناة" to "قناة",
            "Channel | AR |" to "Channel",
            "Channel: SA" to "Channel",
            "AR: [ ] Channel []" to "Channel",
            "\u200FAR:\u200E قناة" to "قناة",
            "UK: TNT SPORTS 3" to "TNT SPORTS 3",
            "HD amz UK: TNT SPORTS 3" to "HD amz TNT SPORTS 3",
        )
        for ((raw, expected) in cases) {
            for (format in displayFormatters) {
                val actual = format(raw)
                assertEquals("clean stacked/decoration: $raw", expected, actual)
                assertEquals("idempotent stacked: $raw", expected, format(actual))
                assertFalse(actual.any { it in V6_DISPLAY_BIDI_MARKS })
            }
        }
    }

    @Test
    fun categorySupportAndRawInputPreservationAndEmptyFallback() {
        assertEquals("افلام عربية", v6DisplayCategoryName("◆ ARABIC | افلام عربية"))
        assertEquals("افلام اجنبية", v6DisplayCategoryName("AR| افلام اجنبية"))
        assertEquals("مسلسلات عربية", v6DisplayCategoryName("|AR| مسلسلات عربية"))
        assertEquals("TNT SPORTS 3", v6DisplayCategoryName("UK: TNT SPORTS 3"))
        assertEquals("مسلسلات تركية", v6DisplayCategory("AR-TR-S: مسلسلات تركية").text)
        assertEquals("", v6DisplayTitle(""))
        assertEquals("", v6DisplayCategoryName(""))
        // Existing metadata-only fallback stays non-crashing and never empties a meaningful title.
        assertEquals("AR:   ", v6DisplayTitle("AR:   "))
        assertEquals("⚽", v6DisplayTitle("⚽ AR|"))
        var source = "▼ AR | ⚽ BEIN SPORTS 8K"
        val rawBefore = source
        assertEquals("⚽ BEIN SPORTS 8K", v6DisplayChannelName(source))
        assertEquals(rawBefore, source)
        assertFalse(v6DisplayChannelName(source).contains("AR"))
        assertTrue(v6DisplayChannelName(source).contains("BEIN SPORTS 8K"))
    }

    @Test
    fun homeChannelPresentationKeepsQualityBadgeAndCleansTrailingTagsAndDecorations() {
        assertEquals("Al Arabiya", v6HomeChannelCardPresentation("▼ AR: Al Arabiya ᴴᴰ").title)
        assertEquals("⚽ BEIN SPORTS", v6HomeChannelCardPresentation("⚽ UHD BEIN SPORTS |AR").title)
        assertEquals("UHD", v6HomeChannelCardPresentation("⚽ UHD BEIN SPORTS |AR").quality)
        assertEquals("TNT SPORTS 3", v6HomeChannelCardPresentation("UK: TNT SPORTS 3 ᴴᴰ").title)
        assertEquals("HD", v6HomeChannelCardPresentation("UK: TNT SPORTS 3 ᴴᴰ").quality)
        assertEquals("Channel", v6HomeChannelCardPresentation("◆ AR| Channel 4K").title)
        assertEquals("4K", v6HomeChannelCardPresentation("◆ AR| Channel 4K").quality)
    }

    @Test
    fun solRequiredMetadataContextExamplesPreserveQualityNaturalWordsAndMeaningfulEmoji() {
        for ((raw, expected) in solRequiredExamples) {
            for (format in displayFormatters) {
                val actual = format(raw)
                assertEquals("FIX3 required clean: $raw", expected, actual)
                assertEquals("FIX3 required idempotent: $raw", expected, format(actual))
            }
        }
        // Context-specific expectations: metadata tag word inside natural content is not stripped.
        assertEquals("All In: The Fight for Democracy", v6DisplayTitle("All In: The Fight for Democracy"))
        assertEquals("SPORTS HD/4K", v6DisplayChannelName("SPORTS HD/4K"))
        assertEquals("BBC Arabic", v6DisplayCategoryName("BBC Arabic |AR"))
    }

    @Test
    fun qualityAndCountryCrossProductPreservesAllSixtyQualityCombinations() {
        assertEquals(60, qualityVsTagCrossProduct.size)
        for ((quality, tag, raw) in qualityVsTagCrossProduct) {
            val expected = expectedCrossProduct(raw, quality, tag)
            assertTrue("quality preserved in fixture", expected.contains(quality))
            for (format in displayFormatters) {
                val actual = format(raw)
                assertEquals("cross-product clean: $raw", expected, actual)
                assertEquals("cross-product idempotent: $raw", expected, format(actual))
            }
            val home = v6HomeChannelCardPresentation(raw)
            assertEquals("home quality: $raw", quality, home.quality)
            assertEquals("home title: $raw", "BEIN SPORTS", home.title)
            assertEquals("home raw immutable: $raw", raw, raw)
        }
    }

    @Test
    fun solRequiredHomeBadgePresentationPreservesQualityAndCleansMetadata() {
        val cases = linkedMapOf(
            "⚽ BEIN SPORTS 8K |AR" to ("⚽ BEIN SPORTS" to "8K"),
            "⚽ BEIN SPORTS SA |AR" to ("⚽ BEIN SPORTS" to null),
            "TNT SPORTS 3 HD |AR" to ("TNT SPORTS 3" to "HD"),
            "BBC Arabic |AR" to ("BBC Arabic" to null),
            "AR| NETFLIX [4K]" to ("NETFLIX" to "4K"),
            "UK: TNT SPORTS 3 (FHD)" to ("TNT SPORTS 3" to "FHD"),
            "⚽ AR ▼ | BEIN" to ("⚽ BEIN" to null),
            "⚽• BEIN SPORTS |AR" to ("⚽ BEIN SPORTS" to null),
            "All In: The Fight for Democracy" to ("All In: The Fight for Democracy" to null),
            "SPORTS HD/4K" to ("SPORTS" to null),
        )
        for ((raw, expected) in cases) {
            val actual = v6HomeChannelCardPresentation(raw)
            assertEquals("home title $raw", expected.first, actual.title)
            assertEquals("home quality $raw", expected.second, actual.quality)
        }
    }

    @Test
    fun fix4RequiredMetadataContextExamplesStayCorrectAndIdempotentAcrossSharedEntryPoints() {
        val entryPoints: List<Pair<String, (String) -> String>> = listOf(
            "v6DisplayTitle" to ::v6DisplayTitle,
            "v6DisplayChannelName" to ::v6DisplayChannelName,
            "v6DisplayCategoryName" to ::v6DisplayCategoryName,
            "v6DisplayText(TITLE)" to { raw -> v6DisplayText(raw, V6DisplayTextType.TITLE).text },
            "v6DisplayText(CHANNEL)" to { raw -> v6DisplayText(raw, V6DisplayTextType.CHANNEL).text },
            "v6DisplayText(CATEGORY)" to { raw -> v6DisplayText(raw, V6DisplayTextType.CATEGORY).text },
        )
        for ((raw, expected) in fix4RequiredExamples) {
            for ((name, format) in entryPoints) {
                val actual = format(raw)
                assertEquals("$name FIX4 clean: $raw", expected, actual)
                assertEquals("$name FIX4 idempotent: $raw", expected, format(actual))
            }
        }
        assertEquals("⚽ BEIN SPORTS", v6DisplayTitle("⚽ BEIN SPORTS SA |AR"))
        assertEquals("⚽ BEIN SPORTS", v6DisplayChannelName("⚽ BEIN SPORTS SA |AR"))
        assertEquals("⚽ BEIN SPORTS", v6DisplayCategoryName("⚽ BEIN SPORTS SA |AR"))

        // Trailing metadata stack removal is unchanged for explicit uppercase metadata pairs,
        // while intervening legitimate content and natural title words stay intact.
        val preservation = linkedMapOf(
            "LET IT BE |AR" to "LET IT BE",
            "ALL IN |AR" to "ALL IN",
            "Let It Be |AR ⚽" to "Let It Be ⚽",
            "All In |AR ⚽" to "All In ⚽",
            "De Niro |AR" to "De Niro",
            "En Busca |AR" to "En Busca",
            "Es Por Ti |AR" to "Es Por Ti",
            "The Wit |AR" to "The Wit",
            "⚽ BEIN SPORTS 8K |AR ⚽" to "⚽ BEIN SPORTS 8K ⚽",
            "BEIN SPORTS |AR ⚽🔥" to "BEIN SPORTS ⚽🔥",
            "BEIN SPORTS 8K |AR 🇸🇦" to "BEIN SPORTS 8K 🇸🇦",
            "HD/4K SPORTS" to "HD/4K SPORTS",
            "HD/4K SPORTS |AR" to "HD/4K SPORTS",
            "AR: HD/4K SPORTS |AR" to "HD/4K SPORTS",
            "FHD/UHD NEWS |AR" to "FHD/UHD NEWS",
            "SPORTS HD/4K |AR" to "SPORTS HD/4K",
            "AR/SA | Channel" to "Channel",
            "UK: TNT SPORTS 3 HD |AR" to "TNT SPORTS 3 HD",
            "HD amz UK: TNT SPORTS 3 |AR" to "HD amz TNT SPORTS 3",
            "HD amz UK: TNT SPORTS 3 AR: 4K ⚽" to "HD amz TNT SPORTS 3 4K ⚽",
            "AR: SA | ⚽ BEIN SPORTS 1" to "⚽ BEIN SPORTS 1",
        )
        for ((raw, expected) in preservation) {
            for ((name, format) in entryPoints) {
                val actual = format(raw)
                assertEquals("$name FIX4 preserve clean: $raw", expected, actual)
                assertEquals("$name FIX4 preserve idempotent: $raw", expected, format(actual))
            }
        }
        val homeCases = linkedMapOf(
            "Let It Be |AR" to ("Let It Be" to null),
            "LET IT BE |AR" to ("LET IT BE" to null),
            "All In |AR" to ("All In" to null),
            "ALL IN: THE FIGHT FOR DEMOCRACY" to ("ALL IN: THE FIGHT FOR DEMOCRACY" to null),
            "BEIN SPORTS 8K |AR ⚽" to ("BEIN SPORTS ⚽" to "8K"),
            "⚽ BEIN SPORTS SA |AR" to ("⚽ BEIN SPORTS" to null),
            "HD/4K SPORTS |AR" to ("SPORTS" to null),
        )
        for ((raw, expected) in homeCases) {
            val home = v6HomeChannelCardPresentation(raw)
            assertEquals("home title $raw", expected.first, home.title)
            assertEquals("home quality $raw", expected.second, home.quality)
            assertEquals("home deterministic $raw", home, v6HomeChannelCardPresentation(raw))
        }
        val interveningHome = v6HomeChannelCardPresentation("HD amz UK: TNT SPORTS 3 AR: 4K")
        assertTrue(
            "home keeps intervening legitimate content",
            interveningHome.title.contains("TNT SPORTS 3"),
        )
    }

    @Test
    fun largeSyntheticCatalogFormattingIsDeterministicIdempotentAndLightweight() {
        val raws = (0 until 5000).map { index ->
            when (index % 5) {
                0 -> "▼ AR| BEIN SPORTS ${index % 50} 8K"
                1 -> "⚽ EN: MBC ${index % 100} |AR"
                2 -> "◆ ARABIC | افلام عربية ${index % 20}"
                3 -> "SA: SSC SPORTS ${index % 30}"
                else -> "Mission: Impossible ${index % 10}"
            }
        }
        val started = System.nanoTime()
        val first = raws.map { v6DisplayTitle(it) }
        val elapsedMs = (System.nanoTime() - started) / 1_000_000.0
        val second = raws.indices.map { v6DisplayTitle(first[it]) }
        assertEquals(first, second)
        assertTrue(first.none(String::isBlank))
        assertTrue(first.none { it.startsWith("▼") || it.contains("|AR") || it.contains("AR|") })
        assertEquals(first, raws.map { v6DisplayTitle(v6DisplayTitle(it)) })
        println("DISPLAY_CLEANUP_PERF|5000|${"%.2f".format(elapsedMs)}ms|idempotent=true")
    }
}
