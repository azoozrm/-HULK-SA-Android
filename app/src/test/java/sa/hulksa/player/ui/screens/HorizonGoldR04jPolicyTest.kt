package sa.hulksa.player.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.ui.adaptive.AstraDeviceFamily
import sa.hulksa.player.ui.adaptive.v6DesignUnitDp
import sa.hulksa.player.ui.theme.V6DisplayTextType
import sa.hulksa.player.ui.theme.v6DisplayChannel
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayText
import sa.hulksa.player.ui.theme.v6DisplayTitle
import sa.hulksa.player.ui.theme.v6BidiIsolate

class HorizonGoldR04jPolicyTest {
    @Test
    fun sharedDisplayTitleCleansCaseInsensitiveAllowlistStackedTagsMarksAndNaturalFallbacks() {
        val positives = linkedMapOf(
            "AR-AS-S: Live In This Moment (2026) (CN)" to "Live In This Moment (2026) (CN)",
            "AR-DOC-S: Selena y Mind & Me" to "Selena y Mind & Me",
            "AR-TR-D: هذا البحر سوف يفيض" to "هذا البحر سوف يفيض",
            "AR-CAM: 3 صاحبك راجل" to "3 صاحبك راجل",
            "DE: Street Fighter: The Legend of Chun-Li (2009)" to
                "Street Fighter: The Legend of Chun-Li (2009)",
            "ar: 4K-AR: نبض: الجزء الاول" to "نبض: الجزء الاول",
            "ar-kh: HD: Dogs 7" to "Dogs 7",
            "Ar: الفيلم" to "الفيلم",
            "AR-TR: عنوان" to "عنوان",
            "AR: فيلم" to "فيلم",
            "IN: The Story" to "The Story",
            "IN-PI: المدار" to "المدار",
            "SA: beIN 4K 3840p (EVENT ONLY)" to "beIN 4K 3840p (EVENT ONLY)",
            "NM: beIN 4K 3840p (EVENT ONLY)" to "beIN 4K 3840p (EVENT ONLY)",
            "SS: 202 EVENT ONLY" to "202 EVENT ONLY",
            "FHD: فيلم" to "فيلم",
            "HD: فيلم" to "فيلم",
            "4K: فيلم" to "فيلم",
            "8K: فيلم" to "فيلم",
            "4K-FR-HDR: Le Film" to "Le Film",
        )
        for ((raw, expected) in positives) {
            assertEquals(raw, expected, v6DisplayTitle(raw))
            // Idempotence: already-cleaned display text is stable.
            assertEquals(raw + " idempotent", expected, v6DisplayTitle(expected))
        }
        // Stacked prefixes, whitespace and direction marks.
        assertEquals(
            "Dogs 7",
            v6DisplayTitle("\u200Ear-kh\u200F : \u2066HD: \u2069Dogs 7"),
        )
        assertEquals(
            "نبض: الجزء الاول",
            v6DisplayTitle("  \u200EAR: \u200F 4K-AR :   نبض: الجزء الاول"),
        )
        // Natural titles/internal colons and unknown or incomplete prefixes stay intact.
        for (natural in listOf(
            "Mission: Impossible",
            "IT: Chapter Two",
            "Flat: 4K",
            "ARGO",
            "نبض: الجزء الاول",
            "مسلسل: الجزء الثاني",
            "Dune: Part Two",
            "ARAB: The Story",
            "SHOW: The Story",
            "4K-AR آخر ضوء",
        )) {
            assertEquals(natural, natural, v6DisplayTitle(natural))
        }
        // Empty-cleaning fallback preserves the original text.
        assertEquals("AR:   ", v6DisplayTitle("AR:   "))
        assertEquals("WIT:   ", v6DisplayTitle("WIT:   "))
        assertEquals("AR-DE: ", v6DisplayTitle("AR-DE: "))
        assertEquals("", v6DisplayTitle(""))
    }

    @Test
    fun typeAwareFormatterReturnsChannelMetadataWithoutMutatingSource() {
        val sa = v6DisplayChannel("SA: beIN 4K 3840p (EVENT ONLY)")
        assertEquals("beIN 4K 3840p (EVENT ONLY)", sa.text)
        assertEquals("beIN", sa.primaryText)
        assertEquals(listOf("SA"), sa.sourceTags)
        assertEquals(listOf("4K", "3840p", "EVENT ONLY"), sa.qualityTags)
        assertTrue(sa.channelNumbers.isEmpty())

        val nm = v6DisplayChannel("NM: beIN 4K 3840p (EVENT ONLY)")
        assertEquals("beIN", nm.primaryText)
        assertEquals(listOf("NM"), nm.sourceTags)
        // Formatter parity for unchanged callers: identical cleaned names retain distinct source tags.
        assertEquals(sa.text, nm.text)
        assertFalse(sa.sourceTags == nm.sourceTags)

        val elissa = v6DisplayChannel("AR: ELISSA ᴿᴬᵂ")
        assertEquals("ELISSA ᴿᴬᵂ", elissa.text)
        assertEquals("ELISSA ᴿᴬᵂ", elissa.primaryText)
        assertEquals(listOf("AR"), elissa.sourceTags)
        assertTrue(elissa.qualityTags.isEmpty())

        val dumooa = v6DisplayChannel("AR: DUMOOA TAHSEEN ᴿᴬᵂ")
        assertEquals("DUMOOA TAHSEEN ᴿᴬᵂ", dumooa.primaryText)
        assertEquals("DUMOOA TAHSEEN ᴿᴬᵂ", dumooa.text)

        val numbered = v6DisplayChannel("AR: 101 beIN 4K HD RAW 25FPS")
        assertEquals("101 beIN 4K HD RAW 25FPS", numbered.text)
        assertEquals("beIN", numbered.primaryText)
        assertEquals(listOf("101"), numbered.channelNumbers)
        assertEquals(listOf("4K", "HD", "RAW", "25FPS"), numbered.qualityTags)

        val eventOnly = v6DisplayChannel("SS: 202 EVENT ONLY")
        assertEquals("202 EVENT ONLY", eventOnly.text)
        assertEquals("202", eventOnly.primaryText)
        assertEquals(listOf("202"), eventOnly.channelNumbers)
        assertEquals(listOf("EVENT ONLY"), eventOnly.qualityTags)

        // Complete cleaned name wrapper and idempotence.
        assertEquals("beIN 4K 3840p (EVENT ONLY)", v6DisplayChannelName("SA: beIN 4K 3840p (EVENT ONLY)"))
        assertEquals("ELISSA ᴿᴬᵂ", v6DisplayChannelName("AR: ELISSA ᴿᴬᵂ"))
        assertEquals("beIN 4K 3840p (EVENT ONLY)", v6DisplayChannelName("beIN 4K 3840p (EVENT ONLY)"))
        assertEquals("AR:   ", v6DisplayChannelName("AR:   "))

        // One shared formatter: title mode never splits quality tokens out of a natural title.
        val title = v6DisplayText("Dune: Part Two 4K", V6DisplayTextType.TITLE)
        assertEquals("Dune: Part Two 4K", title.text)
        assertEquals("Dune: Part Two 4K", title.primaryText)
        assertTrue(title.qualityTags.isEmpty())
    }

    @Test
    fun catalogCountsUseEnglishDigitsWithThousandsSeparators() {
        assertEquals("0", formatCatalogCount(0))
        assertEquals("7", formatCatalogCount(7))
        assertEquals("999", formatCatalogCount(999))
        assertEquals("1,000", formatCatalogCount(1000))
        assertEquals("18,225", formatCatalogCount(18225))
        assertEquals("69,275", formatCatalogCount(69275))
        assertEquals("123,456", formatCatalogCount(123456))
    }

    @Test
    fun catalogHeaderReflowReservesToolsAndCountsWithoutTruncation() {
        // 400 - 100 - 8 = 292 title area; heading 180 + gap 12 + count 80 = 272 fits inline.
        assertEquals(
            V6CatalogTitleLayout.INLINE,
            v6CatalogTitleLayout(400f, 100f, 8f, 180f, 80f, 12f, 100f),
        )
        // Heading alone fits (180 <= 272) but heading+count does not -> count moves to line two.
        assertEquals(
            V6CatalogTitleLayout.COUNT_SECOND_LINE,
            v6CatalogTitleLayout(380f, 100f, 8f, 180f, 90f, 12f, 100f),
        )
        // Title wraps inside the remaining width when heading alone does not fit.
        assertEquals(
            V6CatalogTitleLayout.WRAP_TITLE_WITH_COUNT_BELOW,
            v6CatalogTitleLayout(320f, 100f, 8f, 250f, 80f, 12f, 100f),
        )
        // At extreme narrow/enlarged widths the tools stack below so no word is truncated/shrunk.
        assertEquals(
            V6CatalogTitleLayout.STACKED_TOOLS_BELOW,
            v6CatalogTitleLayout(200f, 100f, 8f, 250f, 80f, 12f, 120f),
        )
        // Local controls share the exact management visual dimension with 30..46dp clamp.
        assertEquals(30f, v6CatalogLocalControlSizeDp(10f).value, 0.001f)
        assertEquals(31.284f, v6CatalogLocalControlSizeDp(14.22f).value, 0.01f)
        assertEquals(46f, v6CatalogLocalControlSizeDp(25f).value, 0.001f)
        assertEquals(48f, v6CatalogLocalControlOuterSizeDp(14.22f, isTv = false).value, 0.001f)
        assertEquals(40f, v6CatalogLocalControlOuterSizeDp(14.22f, isTv = true).value, 0.001f)
    }

    @Test
    fun sharedTvOwnerDialogWidthIsMeasuredHintReservedHalfAvailableSafeClamp() {
        // r04k supersedes the narrow midpoint with the measured shared TV dialog width policy.
        val tv720Unit = v6DesignUnitDp(1280f, 720f, isTelevision = true, compactTouch = false)
        val home720 = homeSectionManagerTvPanelWidthDp(1280f, tv720Unit)
        val oldMidpoint720 = (home720 + tv720Unit * 31f) * 0.5f
        val shared720 = managementDialogTvWidthDp(
            usableWidthDp = 1280f,
            unitDp = tv720Unit,
            availableSafeWidthDp = 1244f,
            measuredHintStripWidthDp = 320f,
            panelHorizontalPaddingDp = managementDialogHorizontalPaddingDp(tv720Unit, true),
        )
        assertEquals(622f, shared720, 0.05f)
        assertTrue(shared720 > oldMidpoint720 + 100f)
        assertTrue(shared720 <= 1244f)

        val tv1080Unit = v6DesignUnitDp(1920f, 1080f, isTelevision = true, compactTouch = false)
        val home1080 = homeSectionManagerTvPanelWidthDp(1920f, tv1080Unit)
        val oldMidpoint1080 = (home1080 + tv1080Unit * 31f) * 0.5f
        val shared1080 = managementDialogTvWidthDp(
            usableWidthDp = 1920f,
            unitDp = tv1080Unit,
            availableSafeWidthDp = 1884f,
            measuredHintStripWidthDp = 320f,
            panelHorizontalPaddingDp = managementDialogHorizontalPaddingDp(tv1080Unit, true),
        )
        assertEquals(942f, shared1080, 0.05f)
        assertTrue(shared1080 > oldMidpoint1080 + 100f)
        // The measured hint reserve dominates when it exceeds half the available width.
        assertEquals(
            1300f + 21f * 2f + tv1080Unit * 1.6f,
            managementDialogTvWidthDp(1920f, tv1080Unit, 1884f, 1300f, 21f),
            0.05f,
        )
        // Clamped to actually available safe width when space is tight.
        assertEquals(
            300f,
            managementDialogTvWidthDp(1920f, tv1080Unit, 300f, 0f, 12f),
            0.001f,
        )
        // A wider measured hint strip expands the panel up to the safe available width.
        val wideHint = managementDialogTvWidthDp(1920f, tv1080Unit, 1884f, 1900f, 21f)
        assertEquals(1884f, wideHint, 0.001f)
        assertEquals(18f, managementDialogOuterMarginDp(30f), 0.001f)
        assertEquals(13f, managementDialogOuterMarginDp(20f), 0.001f)
        assertEquals(8f, managementDialogOuterMarginDp(10f), 0.001f)
        val vertical = homeSectionManagerTvVerticalMarginDp(
            unitDp = tv720Unit,
            screenWidthDp = 1280,
            screenHeightDp = 720,
            usableWidthDp = 1280f,
            usableHeightDp = 720f,
            fontScale = 1.5f,
        )
        assertTrue(vertical > 40f && vertical < 300f)
    }

    @Test
    fun regularAndHistoryCatalogGridsShareOneColumnAndSpacingPolicy() {
        val tv720Unit = v6DesignUnitDp(1280f, 720f, isTelevision = true, compactTouch = false)
        val spacing = v6CatalogGridHorizontalSpacingDp(AstraDeviceFamily.TV, tv720Unit)
        val cols = v6CatalogGridColumns(
            viewportWidthDp = 1280f,
            viewportHeightDp = 720f,
            gridWidthDp = 928.42f,
            gridHeightDp = 600f,
            fontScale = 1f,
            isTelevision = true,
            paneConstrained = false,
            horizontalSpacingDp = spacing,
            homePreferredCardWidthDp = 198.67f,
        )
        assertEquals(4, cols)
        val phoneSpacing = v6CatalogGridHorizontalSpacingDp(
            AstraDeviceFamily.PHONE,
            v6DesignUnitDp(390f, 844f, isTelevision = false, compactTouch = true),
        )
        assertTrue(phoneSpacing > 0f)
        assertEquals(
            2,
            v6CatalogGridColumns(
                viewportWidthDp = 390f,
                viewportHeightDp = 844f,
                gridWidthDp = 356f,
                gridHeightDp = 700f,
                fontScale = 1f,
                isTelevision = false,
                paneConstrained = false,
                horizontalSpacingDp = phoneSpacing,
                homePreferredCardWidthDp = null,
            ),
        )
        // Compact 320dp @200% stays one column, independent of item count.
        assertEquals(
            1,
            v6CatalogGridColumns(
                viewportWidthDp = 320f,
                viewportHeightDp = 568f,
                gridWidthDp = 320f,
                gridHeightDp = 250f,
                fontScale = 2f,
                isTelevision = false,
                paneConstrained = false,
                horizontalSpacingDp = 12f,
                homePreferredCardWidthDp = null,
            ),
        )
        // History and regular grids both use the same 1.5U vertical spacing.
        assertEquals(tv720Unit * 1.5f, v6CatalogGridVerticalSpacingDp(tv720Unit), 0.001f)
    }

    @Test
    fun bidiIsolateKeepsParentheticalLtrPhrasesTogetherInRtlParagraphs() {
        assertEquals(
            "\u2066Live In This Moment (2026) (CN)\u2069",
            v6BidiIsolate("Live In This Moment (2026) (CN)"),
        )
        assertEquals(
            "\u2066A Different World (2026)\u2069",
            v6BidiIsolate("A Different World (2026)"),
        )
        assertEquals(
            "\u2066Street Fighter: The Legend of Chun-Li (2009)\u2069",
            v6BidiIsolate("Street Fighter: The Legend of Chun-Li (2009)"),
        )
        assertEquals("\u2066(EVENT ONLY)\u2069", v6BidiIsolate("(EVENT ONLY)"))
        assertEquals("فيلم \u2066(4K)\u2069", v6BidiIsolate("فيلم (4K)"))
        // Existing explicit isolates are still preserved verbatim.
        assertEquals("\u2066NEO 4K\u2069", v6BidiIsolate("\u2066NEO 4K\u2069"))
        // Arabic-only and natural-colon inputs are never altered.
        assertEquals("هذا البحر سوف يفيض", v6BidiIsolate("هذا البحر سوف يفيض"))
        assertEquals("Mission: Impossible", v6BidiIsolate("Mission: Impossible").replace("\u2066", "").replace("\u2069", ""))
    }
}
