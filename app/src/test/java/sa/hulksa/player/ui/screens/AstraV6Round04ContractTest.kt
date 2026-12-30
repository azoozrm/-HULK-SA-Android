package sa.hulksa.player.ui.screens

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.adaptive.AstraDeviceFamily
import sa.hulksa.player.ui.adaptive.V6CategoryPaneMode
import sa.hulksa.player.ui.adaptive.V6ScreenPaneMode
import sa.hulksa.player.ui.adaptive.V6WindowPosture
import sa.hulksa.player.ui.adaptive.astraAppliedInset
import sa.hulksa.player.ui.adaptive.astraFamily
import sa.hulksa.player.ui.adaptive.astraHeaderFlexibleTabs
import sa.hulksa.player.ui.adaptive.astraHeaderLite
import sa.hulksa.player.ui.adaptive.astraHeaderSlimRow
import sa.hulksa.player.ui.adaptive.astraHeroSpec
import sa.hulksa.player.ui.adaptive.astraHeaderSpec
import sa.hulksa.player.ui.adaptive.astraSectionSpacingU
import sa.hulksa.player.ui.adaptive.v6CatalogGridColumnCount
import sa.hulksa.player.ui.adaptive.v6CategoryPaneMode
import sa.hulksa.player.ui.adaptive.v6CompactTouchWindow
import sa.hulksa.player.ui.adaptive.v6ContentGridColumns
import sa.hulksa.player.ui.adaptive.v6DesignUnitDp
import sa.hulksa.player.ui.adaptive.v6LocalPanePlan
import sa.hulksa.player.ui.adaptive.v6TvPosterColumnCount
import sa.hulksa.player.ui.components.V6_FOCUS_INNER_KEYLINE
import sa.hulksa.player.ui.components.v6CardTvFooterFocusInsetDp
import sa.hulksa.player.ui.components.v6FocusEdgeWidthPx
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6DisplayTitle
import sa.hulksa.player.ui.theme.v6UseDisplayFaceForTitle

class AstraV6Round04ContractTest {
    @Test
    fun displayTitleStripsCompleteKnownLeadingProviderTagsOnly() {
        assertEquals("آخر ضوء", v6DisplayTitle("4K-AR: آخر ضوء"))
        assertEquals("حارة البحر", v6DisplayTitle("AR: حارة البحر"))
        assertEquals("تاج الممالك", v6DisplayTitle("8K: تاج الممالك"))
        assertEquals("العاصفة", v6DisplayTitle("HD: العاصفة"))
        assertEquals("خط فاصل", v6DisplayTitle("FHD: خط فاصل"))
        assertEquals("المدار", v6DisplayTitle("UHD: المدار"))
        assertEquals("نبض: الجزء الأول", v6DisplayTitle("4K: نبض: الجزء الأول"))
        assertEquals("عنوان", v6DisplayTitle("HD: 4K: عنوان"))
        assertEquals("The Last Light Beyond the Mountains — Extended Edition 4K",
            v6DisplayTitle("The Last Light Beyond the Mountains — Extended Edition 4K"))
        assertEquals("مسلسل: الجزء الثاني", v6DisplayTitle("مسلسل: الجزء الثاني"))
        assertEquals("Flat: 4K", v6DisplayTitle("Flat: 4K"))
        assertEquals("Title: 4K", v6DisplayTitle("Title: 4K"))
        // r04j: admitted leading tags match case-insensitively; incomplete prefixes stay intact.
        assertEquals("آخر ضوء", v6DisplayTitle("4k-AR: آخر ضوء"))
        assertEquals("آخر ضوء", v6DisplayTitle("ar-kh: آخر ضوء"))
        assertEquals("4K آخر ضوء", v6DisplayTitle("4K آخر ضوء"))
        // Empty/blank fallback returns the original string unchanged.
        assertEquals("4K: ", v6DisplayTitle("4K: "))
        assertEquals("AR:   ", v6DisplayTitle("AR:   "))
        assertEquals("", v6DisplayTitle(""))

        // r04g provider allowlist: required composite/provider tags and repeated/whitespace forms.
        assertEquals("آخر ضوء", v6DisplayTitle("AR-KH: آخر ضوء"))
        assertEquals("المدار", v6DisplayTitle("IN-PI: المدار"))
        assertEquals("خط فاصل", v6DisplayTitle("AR-TR-S: خط فاصل"))
        assertEquals("مسلسل: الجزء الثاني", v6DisplayTitle("AR-DUB: مسلسل: الجزء الثاني"))
        assertEquals("بيت بابا", v6DisplayTitle("AR-EG: بيت بابا"))
        assertEquals("سيدو", v6DisplayTitle("SH: سيدو"))
        assertEquals("الفيلم", v6DisplayTitle("4K-AR: الفيلم"))
        assertEquals("عنوان", v6DisplayTitle("  AR-KH :   IN-PI:  4K-AR: عنوان"))
        assertEquals("Mission: Impossible", v6DisplayTitle("AR-KH: Mission: Impossible"))
        assertEquals("Dune: Part Two 4K", v6DisplayTitle("HD: Dune: Part Two 4K"))

        // r04i provider allowlist additions, natural colons and mixed-title preservation.
        assertEquals("The Story", v6DisplayTitle("IN: The Story"))
        assertEquals("A Different World (2026) (US)", v6DisplayTitle("AR-DE: A Different World (2026) (US)"))
        assertEquals("The Farm (2023)", v6DisplayTitle("AR-SUBS: The Farm (2023)"))
        assertEquals("Le Film", v6DisplayTitle("4K-FR-HDR: Le Film"))
        assertEquals("Dogs 7", v6DisplayTitle("WIT: Dogs 7"))
        assertEquals("Dogs 7", v6DisplayTitle("AR-PTV: Dogs 7"))
        assertEquals("Dogs 7", v6DisplayTitle("IN: WIT: Dogs 7"))
        assertEquals("Mission: Impossible — 7", v6DisplayTitle("AR-PTV: Mission: Impossible — 7"))
        assertEquals("AR-DE: ", v6DisplayTitle("AR-DE: "))
        assertEquals("WIT:   ", v6DisplayTitle("WIT:   "))

        // r04g/r04i negative matrix: natural titles, unknown prefixes, case changes and punctuation stay.
        for (unchanged in listOf(
            "نبض: الجزء الأول",
            "مسلسل: الجزء الثاني",
            "Mission: Impossible",
            "IT: Chapter Two",
            "UP: The Story",
            "Flat: 4K",
            "Dune: Part Two",
            "SHOW: The Story",
            "INX: The Story",
            "ARAB: The Story",
            "WIX: Dogs 7",
            "4K-AR آخر ضوء",
        )) {
            assertEquals(unchanged, v6DisplayTitle(unchanged))
        }
        assertEquals("HD: 4K: ", v6DisplayTitle("HD: 4K: "))
        assertEquals("AR-KH:   ", v6DisplayTitle("AR-KH:   "))
    }

    @Test
    fun displayFaceStaysLimitedToShortPureArabicTitles() {
        assertTrue(v6UseDisplayFaceForTitle("حرب النجوم"))
        assertFalse(v6UseDisplayFaceForTitle("فيلم 4K"))
        assertFalse(v6UseDisplayFaceForTitle("The Last Light"))
        assertFalse(v6UseDisplayFaceForTitle("عنوان عربي طويل جدا يتجاوز حد العرض المخصص للخط"))
        assertFalse(v6UseDisplayFaceForTitle("   "))
    }

    @Test
    fun bidiIsolateKeepsContiguousLatinPhraseOrderAndPreservesSourceCharacters() {
        val mixed = "في الليلة — NEO Cinema 2026 4K"
        val isolated = v6BidiIsolate(mixed)
        assertTrue(isolated.contains("\u2066NEO Cinema 2026 4K\u2069"))
        assertEquals(mixed, isolated.replace("\u2066", "").replace("\u2069", ""))
        val arabicNumbers = "الموسم 2 · الحلقة 5"
        val isolatedNumbers = v6BidiIsolate(arabicNumbers)
        assertTrue(isolatedNumbers.contains("\u20662\u2069"))
        assertTrue(isolatedNumbers.contains("\u20665\u2069"))
        // Existing explicit isolates are preserved verbatim.
        assertEquals("\u2066NEO 4K\u2069", v6BidiIsolate("\u2066NEO 4K\u2069"))
    }

    @Test
    fun heroSelectionLabelTypeWordsMatchOwnerDecision() {
        assertEquals("فيلم", v6HeroSelectionTypeLabel(ContentType.MOVIE))
        assertEquals("مسلسل", v6HeroSelectionTypeLabel(ContentType.SERIES))
        assertEquals("بث مباشر", v6HeroSelectionTypeLabel(ContentType.LIVE))
    }

    @Test
    fun tvGridColumnsHonorFontScaleCeilingsAndMeasuredFit() {
        assertEquals(6, v6TvPosterColumnCount(usableGridWidthDp = 920f, fontScale = 1f, spacingDp = 15f, minCellWidthDp = 100f))
        assertEquals(5, v6TvPosterColumnCount(usableGridWidthDp = 920f, fontScale = 1.5f, spacingDp = 15f, minCellWidthDp = 100f))
        assertEquals(4, v6TvPosterColumnCount(usableGridWidthDp = 920f, fontScale = 2f, spacingDp = 15f, minCellWidthDp = 100f))
        assertEquals(4, v6TvPosterColumnCount(usableGridWidthDp = 500f, fontScale = 1f, spacingDp = 14f, minCellWidthDp = 100f))
    }

    @Test
    fun tabletGridUsesResidualWidthAndCompactKeepsTwoColumns() {
        assertEquals(
            4,
            v6ContentGridColumns(
                viewportWidthDp = 800f,
                viewportHeightDp = 1280f,
                gridWidthDp = 532f,
                gridHeightDp = 900f,
                fontScale = 1f,
                isTelevision = false,
                paneConstrained = false,
                horizontalSpacingDp = 17f,
                minCellWidthDp = 100f,
            ),
        )
        assertEquals(
            2,
            v6ContentGridColumns(
                viewportWidthDp = 390f,
                viewportHeightDp = 844f,
                gridWidthDp = 356f,
                gridHeightDp = 650f,
                fontScale = 1f,
                isTelevision = false,
                paneConstrained = false,
                horizontalSpacingDp = 12f,
                minCellWidthDp = 100f,
            ),
        )
        assertTrue(v6CatalogGridColumnCount(500f, 730f, 1f, false, bookOrUnusualPane = true) in 2..4)
    }

    @Test
    fun separatingFoldPlansKeepPrimaryRightOrLowerPaneAndSingleSafeFallback() {
        val book = v6LocalPanePlan(
            paneBoundsPx = listOf(Rect(0f, 0f, 500f, 810f), Rect(524f, 0f, 1024f, 810f)),
            rootBoundsPx = Rect(0f, 0f, 1024f, 810f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1024f,
            fallbackHeightDp = 810f,
            minPrimaryWidthDp = 240f,
            minSecondaryWidthDp = 220f,
        )
        assertEquals(V6ScreenPaneMode.BOOK_SPLIT, book.mode)
        assertEquals(524f, book.primary.leftDp, 0f)
        assertEquals(0f, book.secondary!!.leftDp, 0f)
        assertEquals(0f, book.primary.topDp, 0f)

        val tabletop = v6LocalPanePlan(
            paneBoundsPx = listOf(Rect(0f, 0f, 960f, 378f), Rect(0f, 402f, 960f, 780f)),
            rootBoundsPx = Rect(0f, 0f, 960f, 780f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_HORIZONTAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 960f,
            fallbackHeightDp = 780f,
        )
        assertEquals(V6ScreenPaneMode.TABLETOP_STACK, tabletop.mode)
        assertEquals(402f, tabletop.primary.topDp, 0f)
        assertEquals(0f, tabletop.secondary!!.topDp, 0f)

        val clipped = v6LocalPanePlan(
            paneBoundsPx = listOf(Rect(1200f, 0f, 1400f, 810f)),
            rootBoundsPx = Rect(0f, 0f, 1024f, 810f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1024f,
            fallbackHeightDp = 810f,
        )
        assertEquals(V6ScreenPaneMode.CONTINUOUS, clipped.mode)
    }

    @Test
    fun categoryPaneModeFollowsBreakpointsAndLargeTypeDrawer() {
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(1280f, 720f, 1f, isTelevision = true))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(390f, 844f, 1f, isTelevision = false))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(844f, 390f, 1f, isTelevision = false))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(680f, 1000f, 1.5f, isTelevision = false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(800f, 1280f, 1f, isTelevision = false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(1024f, 810f, 1f, isTelevision = false, hasBookSplit = true))
    }

    @Test
    fun familyAndHeroSpecsCoverAllFourFamiliesAndLongTitlesWrap() {
        assertEquals(AstraDeviceFamily.TV, astraFamily(1280f, 720f, isTelevision = true))
        assertEquals(AstraDeviceFamily.PHONE, astraFamily(390f, 844f, isTelevision = false))
        assertEquals(AstraDeviceFamily.PHONE_FLAT, astraFamily(844f, 390f, isTelevision = false))
        assertEquals(AstraDeviceFamily.TABLET, astraFamily(800f, 1280f, isTelevision = false))
        assertEquals(AstraDeviceFamily.FOLD, astraFamily(1024f, 810f, isTelevision = false, hasFeatureData = true))

        val shortArabic = astraHeroSpec(AstraDeviceFamily.PHONE, 356f, 844f, 15f, 1f, "آخر ضوء")
        assertTrue(shortArabic.displayFace)
        assertEquals(1, shortArabic.titleMaxLines)
        val longArabic = astraHeroSpec(
            AstraDeviceFamily.PHONE, 356f, 844f, 15f, 1f,
            "في الليلة التي اختفت فيها أنوار المدينة وابتعد القمر خلف الغيوم",
        )
        assertFalse(longArabic.displayFace)
        assertEquals(2, longArabic.titleMaxLines)
        assertTrue(longArabic.centerCopy)
        val longEnglish = astraHeroSpec(
            AstraDeviceFamily.TV, 1184f, 720f, 14.2f, 1f,
            "The Last Light Beyond the Mountains — Extended Edition 4K",
        )
        assertFalse(longEnglish.displayFace)
        assertEquals(2, longEnglish.titleMaxLines)
        assertEquals(AstraDeviceFamily.TV, astraHeaderSpec(1280f, 720f, isTelevision = true).family)
        assertTrue(astraHeaderSpec(1280f, 720f, isTelevision = true).showTabs)
        assertFalse(astraHeaderSpec(390f, 844f, isTelevision = false).showTabs)
        assertNotNull(longEnglish)
        assertNull(null)
    }

    @Test
    fun r04bMeasuredHeroOrderIsLabelTitleFactsActionsAcrossFamiliesTitlesScalesAndFoldPostures() {
        data class HeroCase(
            val label: String,
            val family: AstraDeviceFamily,
            val widthDp: Float,
            val heightDp: Float,
            val isTv: Boolean,
            val hasFeatureData: Boolean,
            val foldBook: Boolean,
        )
        val cases = listOf(
            HeroCase("TV", AstraDeviceFamily.TV, 1280f, 720f, true, false, false),
            HeroCase("Phone", AstraDeviceFamily.PHONE, 390f, 844f, false, false, false),
            HeroCase("Phone flat P390R", AstraDeviceFamily.PHONE_FLAT, 844f, 390f, false, false, false),
            HeroCase("Tablet", AstraDeviceFamily.TABLET, 800f, 1280f, false, false, false),
            HeroCase("Fold open", AstraDeviceFamily.FOLD, 840f, 720f, false, true, false),
            HeroCase("Fold book", AstraDeviceFamily.FOLD, 1024f, 810f, false, true, true),
            HeroCase("Fold tabletop", AstraDeviceFamily.FOLD, 960f, 780f, false, true, false),
        )
        val titles = listOf(
            "آخر ضوء",
            "في الليلة التي اختفت فيها أنوار المدينة وابتعد القمر خلف الغيوم",
            "The Last Light Beyond the Mountains — Extended Edition 4K",
            "4K-AR: حكاية المدينة القديمة",
        )
        val density = Density(2f, 1f)
        fun px(value: Float): Int = with(density) { value.dp.roundToPx() }
        for (case in cases) {
            for (scale in listOf(1f, 1.25f, 1.5f, 2f)) {
                for (rawTitle in titles) {
                    val title = v6DisplayTitle(rawTitle)
                    val unit = v6DesignUnitDp(
                        widthDp = case.widthDp,
                        heightDp = case.heightDp,
                        isTelevision = case.isTv,
                        compactTouch = !case.isTv && v6CompactTouchWindow(case.widthDp, case.heightDp),
                    )
                    val spec = astraHeroSpec(
                        family = case.family,
                        availableWidthDp = case.widthDp,
                        availableHeightDp = case.heightDp,
                        unitDp = unit,
                        fontScale = scale,
                        displayTitle = title,
                        foldBook = case.foldBook,
                    )
                    val metrics = homeHeroCopyMetrics(
                        isTv = case.isTv,
                        fontScale = scale,
                        titleFontSizeSp = spec.titleFontSizeU * unit,
                        titleLineHeightSp = spec.titleFontSizeU * unit * spec.titleLineHeightRatio,
                        titleMaxLines = spec.titleMaxLines,
                        titleDisplayFace = spec.displayFace,
                        titleCenter = spec.centerCopy,
                        genreSlotLines = 2,
                    )
                    val actionsHeight = 48f
                    val heroHeight = maxOf(
                        spec.heightDp.dp,
                        effectiveHeroHeightDp(
                            policyHeightDp = spec.heightDp.dp,
                            headerMinHeightDp = 0.dp,
                            actionsHeightDp = actionsHeight.dp,
                            metrics = metrics,
                        ),
                    )
                    val placement = resolveHeroCopyPlacement(
                        availableHeightPx = px(heroHeight.value) + 16,
                        titleSlotPx = px(metrics.titleSlotDp.value),
                        genreSlotPx = px(metrics.genreSlotDp.value),
                        measuredFactsHeightPx = px(metrics.factsSlotDp.value),
                        actionsHeightPx = px(actionsHeight),
                        normalSpacing = HeroCopySpacing(
                            topGapPx = px(metrics.topGapDp.value),
                            titleGenreGapPx = px(metrics.titleGenreGapDp.value),
                            genreFactsGapPx = px(metrics.genreFactsGapDp.value),
                            factsActionsGapPx = px(metrics.factsActionsGapDp.value),
                            bottomPaddingPx = px(metrics.bottomPaddingDp.value),
                        ),
                        compactSpacing = HeroCopySpacing(px(4f), px(4f), px(4f), px(4f), px(8f)),
                        minimalSpacing = HeroCopySpacing(0, px(2f), px(2f), px(4f), 0),
                    )
                    val context = "${case.label} scale=$scale title=$title"
                    assertTrue("$context fitsContent", placement.fitsContent)
                    assertTrue("$context label slot positive", placement.genreSlotPx > 0)
                    assertTrue("$context label above title", placement.genreBottomPx <= placement.titleTopPx)
                    assertTrue("$context title above facts", placement.titleBottomPx <= placement.factsTopPx)
                    assertTrue(
                        "$context facts above actions",
                        placement.factsBottomPx + placement.spacing.factsActionsGapPx <=
                            placement.actionsTopPx,
                    )
                    assertTrue(
                        "$context actions inside hero",
                        placement.actionsBottomPx <= px(heroHeight.value) + 16,
                    )
                }
            }
        }
    }

    @Test
    fun r04bTvC05FooterClearanceCoversMeasuredFocusStrokeKeylineAndLowerCorners() {
        for ((width, height) in listOf(1280 to 720, 1920 to 1080, 3840 to 2160)) {
            val unit = v6DesignUnitDp(width.toFloat(), height.toFloat(), isTelevision = true)
            val radius = (unit * 1.03f).coerceIn(10f, 24f)
            for (density in listOf(1f, 1.5f, 2f, 3f)) {
                val focusBand = v6FocusEdgeWidthPx(unit, density, isTelevision = true) / density +
                    V6_FOCUS_INNER_KEYLINE.value
                val inset = v6CardTvFooterFocusInsetDp(
                    unitDp = unit,
                    density = density,
                    isTelevision = true,
                    cornerRadiusDp = radius,
                )
                assertTrue("${width}x$height@$density clears focus band", inset >= focusBand)
                val innerRadius = maxOf(0f, radius - focusBand)
                val cornerClearance = radius - innerRadius / sqrt(2f)
                assertEquals(maxOf(focusBand, cornerClearance), inset, 0.001f)
                // The axis-aligned footer content corner stays inside the rounded inner shape.
                if (inset < radius) {
                    assertTrue(
                        "${width}x$height@$density corner inside",
                        sqrt(2f) * (radius - inset) <= innerRadius + 0.001f,
                    )
                }
                // Touch families keep their existing footer geometry.
                assertEquals(
                    0f,
                    v6CardTvFooterFocusInsetDp(unit, density, isTelevision = false, cornerRadiusDp = radius),
                    0f,
                )
            }
        }
    }

    @Test
    fun r04dPhoneFlatHeroUsesAcceptedContentDrivenFloorAndInitialViewportBudget() {
        val unit = v6DesignUnitDp(844f, 390f, isTelevision = false, compactTouch = v6CompactTouchWindow(844f, 390f))
        assertEquals(15f, unit, 0.001f)
        val spec = astraHeroSpec(
            family = AstraDeviceFamily.PHONE_FLAT,
            availableWidthDp = 810.4f,
            availableHeightDp = 390f,
            unitDp = unit,
            fontScale = 1f,
            displayTitle = "آخر ضوء",
        )
        // Accepted flat-phone CSS: content-driven height with a 15.5 U floor (no width/1.85).
        assertEquals(15.5f * unit, spec.heightDp, 0.001f)
        val metrics = homeHeroCopyMetrics(
            isTv = false,
            fontScale = 1f,
            titleFontSizeSp = spec.titleFontSizeU * unit,
            titleLineHeightSp = spec.titleFontSizeU * unit * spec.titleLineHeightRatio,
            titleMaxLines = spec.titleMaxLines,
            titleDisplayFace = spec.displayFace,
            titleCenter = spec.centerCopy,
            genreSlotLines = 2,
        )
        val normalHero = maxOf(
            spec.heightDp.dp,
            effectiveHeroHeightDp(
                policyHeightDp = spec.heightDp.dp,
                headerMinHeightDp = 0.dp,
                actionsHeightDp = 48.dp,
                metrics = metrics,
            ),
        )
        assertEquals(232.5f, normalHero.value, 0.01f)
        val headerHeight = 4.1f * unit + 1f
        val heroTop = headerHeight + 0.4f * unit
        val heroBottom = heroTop + normalHero.value
        val cwHeadingTop = heroBottom + astraSectionSpacingU(AstraDeviceFamily.PHONE_FLAT) * unit
        assertTrue("CW heading starts inside 390dp viewport: $cwHeadingTop", cwHeadingTop < 390f)
        assertTrue("hero bottom leaves room for CW: $heroBottom", heroBottom < 390f)
        assertTrue("old aspect height would overflow", normalHero.value < 810.4f / 1.85f)

        // Short landscape window keeps the accepted floor and still exposes the CW heading.
        val shortUnit = v6DesignUnitDp(780f, 360f, isTelevision = false, compactTouch = v6CompactTouchWindow(780f, 360f))
        assertEquals(360f / 26f, shortUnit, 0.01f)
        val shortSpec = astraHeroSpec(
            family = AstraDeviceFamily.PHONE_FLAT,
            availableWidthDp = 749f,
            availableHeightDp = 360f,
            unitDp = shortUnit,
            fontScale = 1f,
            displayTitle = "آخر ضوء",
        )
        assertEquals(15.5f * shortUnit, shortSpec.heightDp, 0.01f)
        val shortMetrics = homeHeroCopyMetrics(
            isTv = false,
            fontScale = 1f,
            titleFontSizeSp = shortSpec.titleFontSizeU * shortUnit,
            titleLineHeightSp = shortSpec.titleFontSizeU * shortUnit * shortSpec.titleLineHeightRatio,
            titleMaxLines = shortSpec.titleMaxLines,
            titleDisplayFace = shortSpec.displayFace,
            titleCenter = shortSpec.centerCopy,
            genreSlotLines = 2,
        )
        val shortHero = maxOf(
            shortSpec.heightDp.dp,
            effectiveHeroHeightDp(
                policyHeightDp = shortSpec.heightDp.dp,
                headerMinHeightDp = 0.dp,
                actionsHeightDp = 48.dp,
                metrics = shortMetrics,
            ),
        )
        val shortCwTop = 4.1f * shortUnit + 1f + 0.4f * shortUnit + shortHero.value +
            astraSectionSpacingU(AstraDeviceFamily.PHONE_FLAT) * shortUnit
        assertTrue("short landscape CW heading visible: $shortCwTop", shortCwTop < 360f)

        // Long mixed title and enlarged text grow the hero so the copy stays complete and the
        // existing scroll owner exposes every control instead of clipping or shrinking type.
        val longSpec = astraHeroSpec(
            family = AstraDeviceFamily.PHONE_FLAT,
            availableWidthDp = 810.4f,
            availableHeightDp = 390f,
            unitDp = unit,
            fontScale = 1f,
            displayTitle = "The Last Light Beyond the Mountains — Extended Edition 4K",
        )
        assertEquals(2, longSpec.titleMaxLines)
        val longMetrics = homeHeroCopyMetrics(
            isTv = false,
            fontScale = 1f,
            titleFontSizeSp = longSpec.titleFontSizeU * unit,
            titleLineHeightSp = longSpec.titleFontSizeU * unit * longSpec.titleLineHeightRatio,
            titleMaxLines = longSpec.titleMaxLines,
            titleDisplayFace = longSpec.displayFace,
            titleCenter = longSpec.centerCopy,
            genreSlotLines = 2,
        )
        val longHero = effectiveHeroHeightDp(
            policyHeightDp = longSpec.heightDp.dp,
            headerMinHeightDp = 0.dp,
            actionsHeightDp = 48.dp,
            metrics = longMetrics,
        )
        assertTrue("long title grows hero beyond floor: ${longHero.value}", longHero.value > 15.5f * unit)
        val largeMetrics = homeHeroCopyMetrics(
            isTv = false,
            fontScale = 1.5f,
            titleFontSizeSp = spec.titleFontSizeU * unit,
            titleLineHeightSp = spec.titleFontSizeU * unit * spec.titleLineHeightRatio,
            titleMaxLines = spec.titleMaxLines,
            titleDisplayFace = spec.displayFace,
            titleCenter = spec.centerCopy,
            genreSlotLines = 2,
        )
        val largeHero = effectiveHeroHeightDp(
            policyHeightDp = spec.heightDp.dp,
            headerMinHeightDp = 0.dp,
            actionsHeightDp = 48.dp,
            metrics = largeMetrics,
        )
        assertTrue("150% hero grows and scrolls instead of clipping: ${largeHero.value}", largeHero.value > 15.5f * unit)
    }

    @Test
    fun r04dHeaderUtilityPresentationMatchesAstraAcrossFamilies() {
        // Compact/short design-unit classification.
        assertTrue(v6CompactTouchWindow(844f, 390f))
        assertTrue(v6CompactTouchWindow(780f, 360f))
        assertTrue(v6CompactTouchWindow(390f, 844f))
        assertFalse(v6CompactTouchWindow(800f, 1280f))
        assertFalse(v6CompactTouchWindow(840f, 720f))
        assertFalse(v6CompactTouchWindow(1024f, 810f))
        assertFalse(v6CompactTouchWindow(960f, 780f))
        assertEquals(
            13.3f,
            v6DesignUnitDp(960f, 780f, isTelevision = false, compactTouch = v6CompactTouchWindow(960f, 780f)),
            0.01f,
        )

        // Compact landscape keeps every utility + profile inline at >= 810dp; narrow flat and
        // lite non-compact windows collapse to Search + menu; portrait stays compact.
        assertFalse(astraHeaderSlimRow(AstraDeviceFamily.PHONE_FLAT, 844f, lite = true))
        assertTrue(astraHeaderFlexibleTabs(AstraDeviceFamily.PHONE_FLAT, lite = true))
        assertTrue(astraHeaderSlimRow(AstraDeviceFamily.PHONE_FLAT, 809f, lite = true))
        assertTrue(astraHeaderSlimRow(AstraDeviceFamily.PHONE_FLAT, 780f, lite = true))
        assertFalse(astraHeaderSlimRow(AstraDeviceFamily.PHONE, 390f, lite = true))
        assertFalse(astraHeaderFlexibleTabs(AstraDeviceFamily.PHONE, lite = true))
        assertTrue(astraHeaderSlimRow(AstraDeviceFamily.TABLET, 800f, lite = true))
        assertTrue(astraHeaderSlimRow(AstraDeviceFamily.FOLD, 840f, lite = true))
        assertFalse(astraHeaderSlimRow(AstraDeviceFamily.FOLD, 1024f, lite = false))
        assertFalse(astraHeaderSlimRow(AstraDeviceFamily.FOLD, 960f, lite = false))
        assertFalse(astraHeaderSlimRow(AstraDeviceFamily.TV, 1280f, lite = false))
        assertTrue(astraHeaderSlimRow(AstraDeviceFamily.TV, 1280f, lite = true))
        assertTrue(astraHeaderFlexibleTabs(AstraDeviceFamily.TV, lite = true))

        val flatUnit = v6DesignUnitDp(844f, 390f, false, v6CompactTouchWindow(844f, 390f))
        assertTrue(astraHeaderLite(844f, flatUnit, 1f))
        assertTrue(astraHeaderLite(780f, 360f / 26f, 1f))
        assertFalse(astraHeaderLite(1024f, 1024f / 73f, 1f))
        assertTrue(astraHeaderLite(1280f, v6DesignUnitDp(1280f, 720f, true), 1.5f))
    }

    @Test
    fun r04dSafeInsetsOnlyWidenGuttersAndKeepHeroFloor() {
        val unit = v6DesignUnitDp(844f, 390f, false, v6CompactTouchWindow(844f, 390f))
        val designGutter = 1.12f * unit
        assertEquals(designGutter, astraAppliedInset(designGutter, 0f), 0.001f)
        assertEquals(designGutter, astraAppliedInset(designGutter, 8f), 0.001f)
        assertEquals(24f, astraAppliedInset(designGutter, 24f), 0.001f)
        // A safe inset only widens the applied gutter; the accepted hero floor stays 15.5 U.
        val spec = astraHeroSpec(
            family = AstraDeviceFamily.PHONE_FLAT,
            availableWidthDp = 748f,
            availableHeightDp = 390f,
            unitDp = unit,
            fontScale = 1f,
            displayTitle = "المدار",
        )
        assertEquals(232.5f, spec.heightDp, 0.01f)
        val safeHorizontal = maxOf(16.8f, 24f)
        assertEquals(24f, astraAppliedInset(designGutter, safeHorizontal), 0.001f)
        val usableWidth = 844f - 24f * 2f
        assertTrue(usableWidth - safeHorizontal * 2f > 700f)
    }

    @Test
    fun r04cTvContinueWatchingFocusInsetKeepsEtaInsideAt150Percent() {
        for ((width, height) in listOf(1280 to 720, 1920 to 1080, 960 to 540)) {
            val unit = v6DesignUnitDp(width.toFloat(), height.toFloat(), isTelevision = true)
            val cardCornerRadiusDp = (unit * 1.0f).coerceIn(10f, 20f)
            for (density in listOf(1f, 1.5f, 2f)) {
                val focusBandDp = v6FocusEdgeWidthPx(unit, density, isTelevision = true) / density +
                    V6_FOCUS_INNER_KEYLINE.value
                val inset = v6CardTvFooterFocusInsetDp(
                    unitDp = unit,
                    density = density,
                    isTelevision = true,
                    cornerRadiusDp = cardCornerRadiusDp,
                )
                assertTrue("focus band cleared at ${width}x$height@$density", inset >= focusBandDp)
                val innerRadius = maxOf(0f, cardCornerRadiusDp - focusBandDp)
                val cornerClearance = cardCornerRadiusDp - innerRadius / sqrt(2f)
                assertEquals(maxOf(focusBandDp, cornerClearance), inset, 0.001f)
                // The same inset pads the card in normal and focused states; removing the old
                // separate removal target gives the full 24 U row width to the resume content.
                val cardWidthDp = unit * 24f
                val innerWidthDp = cardWidthDp - inset * 2
                val thumbWidthDp = innerWidthDp * 0.45f
                val spacerDp = (unit * 1.0f).coerceIn(8f, 22f)
                val endPaddingDp = unit * 0.2f
                val textColumnWidthDp = innerWidthDp - thumbWidthDp - spacerDp - endPaddingDp
                val etaApproxWidthDp = 10f * 1.5f * 4.5f
                assertTrue("text column positive at ${width}x$height@$density", textColumnWidthDp > 0f)
                assertTrue(
                    "eta fits inside inset at ${width}x$height@$density",
                    textColumnWidthDp >= etaApproxWidthDp,
                )
            }
        }
    }
}
