package sa.hulksa.player.ui.adaptive

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V6AdaptiveUiTest {
    @Test
    fun designUnitFollowsApprovedFormulas() {
        assertEquals(12.9f, v6DesignUnitDp(320f, 568f, isTelevision = false, compactTouch = true), 0.001f)
        assertEquals(15.2f, v6DesignUnitDp(1200f, 2000f, isTelevision = false, compactTouch = true), 0.001f)
        assertEquals(14.222f, v6DesignUnitDp(1280f, 720f, isTelevision = true), 0.01f)
        assertEquals(11f, v6DesignUnitDp(320f, 200f, isTelevision = true), 0.001f)
        assertEquals(17f, v6DesignUnitDp(1600f, 900f, isTelevision = false, compactTouch = false), 0.001f)
        assertEquals(13.3f, v6DesignUnitDp(600f, 900f, isTelevision = false, compactTouch = false), 0.01f)
    }

    @Test
    fun compactTouchWindowClassificationMatchesCompactAndShortRules() {
        assertTrue(v6CompactTouchWindow(320f, 568f))
        assertTrue(v6CompactTouchWindow(390f, 844f))
        assertTrue(v6CompactTouchWindow(844f, 390f))
        assertTrue(v6CompactTouchWindow(780f, 360f))
        assertFalse(v6CompactTouchWindow(800f, 1280f))
        assertFalse(v6CompactTouchWindow(840f, 720f))
        assertFalse(v6CompactTouchWindow(1024f, 810f))
        assertFalse(v6CompactTouchWindow(960f, 780f))
    }

    @Test
    fun breakpointsAndEditorialCapHoldAtBoundaries() {
        assertEquals(V6WindowBucket.TV, v6WindowBucket(960f, 540f, isTelevision = true))
        assertEquals(V6WindowBucket.SHORT, v6WindowBucket(480f, 320f, isTelevision = false))
        assertEquals(V6WindowBucket.COMPACT, v6WindowBucket(359f, 700f, isTelevision = false))
        assertEquals(V6WindowBucket.COMPACT, v6WindowBucket(360f, 700f, isTelevision = false))
        assertEquals(V6WindowBucket.COMPACT_WIDE, v6WindowBucket(376f, 736f, isTelevision = false))
        assertEquals(V6WindowBucket.COMPACT_LARGE, v6WindowBucket(460f, 700f, isTelevision = false))
        assertEquals(V6WindowBucket.MEDIUM_SMALL, v6WindowBucket(600f, 760f, isTelevision = false))
        assertEquals(V6WindowBucket.MEDIUM, v6WindowBucket(720f, 760f, isTelevision = false))
        assertEquals(V6WindowBucket.EXPANDED, v6WindowBucket(840f, 720f, isTelevision = false))
        assertEquals(V6WindowBucket.WIDE, v6WindowBucket(1060f, 600f, isTelevision = false))
        assertEquals(1440f, v6EditorialWidthCapDp(2000f), 0f)
        assertEquals(1060f, v6EditorialWidthCapDp(1060f), 0f)
    }

    @Test
    fun tvGridColumnsFollowFiveHundredAndTwoHundredPercentRules() {
        assertEquals(6, v6GridColumnCount(1280f, V6WindowBucket.TV, 1.0f, hasCategoryPane = true, categoryPaneDp = 200f))
        assertEquals(6, v6GridColumnCount(1280f, V6WindowBucket.TV, 1.25f, hasCategoryPane = true, categoryPaneDp = 200f))
        assertEquals(5, v6GridColumnCount(1280f, V6WindowBucket.TV, 1.5f, hasCategoryPane = true, categoryPaneDp = 200f))
        assertEquals(4, v6GridColumnCount(1280f, V6WindowBucket.TV, 2.0f, hasCategoryPane = true, categoryPaneDp = 200f))
        assertEquals(1, v6GridColumnCount(320f, V6WindowBucket.COMPACT, 2.0f, hasCategoryPane = false))
        assertEquals(2, v6GridColumnCount(320f, V6WindowBucket.COMPACT, 1.0f, hasCategoryPane = false))
        assertEquals(4, v6GridColumnCount(840f, V6WindowBucket.EXPANDED, 1.0f, hasCategoryPane = false, openFold = true))
    }

    @Test
    fun insetUnionTakesLargerBottomNeverAddsTwice() {
        val insets = v6UnionInsets(leftDp = 4f, topDp = 24f, rightDp = 4f, bottomDp = 24f, imeBottomDp = 320f)
        assertEquals(320f, insets.effectiveBottomDp, 0f)
        val noIme = v6UnionInsets(leftDp = 0f, topDp = 24f, rightDp = 0f, bottomDp = 32f, imeBottomDp = 0f)
        assertEquals(32f, noIme.effectiveBottomDp, 0f)
    }

    @Test
    fun foldPanesUseRealFeatureBoundsAndClearanceWithoutModelHeuristics() {
        val noFeatures = v6UsablePanes(1000, 800, emptyList(), clearancePx = 30f)
        assertEquals(listOf(Rect(0f, 0f, 1000f, 800f)), noFeatures)
        assertEquals(V6WindowPosture.CONTINUOUS, v6PostureFromFeatures(emptyList()))

        val nonSeparating = listOf(
            V6DisplayFeature(
                leftPx = 490, topPx = 0, rightPx = 510, bottomPx = 800,
                verticalHinge = true, separatingOrOccluding = false,
            ),
        )
        assertEquals(1, v6UsablePanes(1000, 800, nonSeparating, clearancePx = 30f).size)
        assertEquals(V6WindowPosture.FLAT, v6PostureFromFeatures(nonSeparating))

        val vertical = listOf(
            V6DisplayFeature(
                leftPx = 490, topPx = 0, rightPx = 510, bottomPx = 800,
                verticalHinge = true, separatingOrOccluding = true,
            ),
        )
        val panes = v6UsablePanes(1000, 800, vertical, clearancePx = 30f)
        assertEquals(2, panes.size)
        assertEquals(Rect(0f, 0f, 460f, 800f), panes[0])
        assertEquals(Rect(540f, 0f, 1000f, 800f), panes[1])
        assertEquals(V6WindowPosture.HALF_OPENED_VERTICAL, v6PostureFromFeatures(vertical))
        assertTrue(v6LargestSafePane(panes)?.width == 460f)

        val tabletop = listOf(
            V6DisplayFeature(
                leftPx = 0, topPx = 380, rightPx = 1000, bottomPx = 420,
                verticalHinge = false, separatingOrOccluding = true,
            ),
        )
        val horizontalPanes = v6UsablePanes(1000, 800, tabletop, clearancePx = 30f)
        assertEquals(2, horizontalPanes.size)
        assertEquals(350f, horizontalPanes[0].height, 0f)
        assertEquals(350f, horizontalPanes[1].height, 0f)
        assertEquals(V6WindowPosture.HALF_OPENED_HORIZONTAL, v6PostureFromFeatures(tabletop))
    }

    @Test
    fun r02RealScreenGridRulesAtCompactAndMediumBoundaries() {
        // 320–359 dp at 200% is one column; 360–375 stays two.
        listOf(320f, 340f, 359f).forEach { width ->
            assertEquals(
                "width=$width",
                1,
                v6CatalogGridColumnCount(width, 700f, fontScale = 2.0f, isTelevision = false),
            )
        }
        listOf(360f, 375f).forEach { width ->
            assertEquals(
                "width=$width",
                2,
                v6CatalogGridColumnCount(width, 700f, fontScale = 2.0f, isTelevision = false),
            )
        }
        assertEquals(2, v6CatalogGridColumnCount(376f, 736f, 1.0f, false))
        assertEquals(2, v6CatalogGridColumnCount(459f, 736f, 1.0f, false))
        assertEquals(3, v6CatalogGridColumnCount(460f, 900f, 1.25f, false))
        assertEquals(2, v6CatalogGridColumnCount(460f, 900f, 1.5f, false))
        assertEquals(6, v6CatalogGridColumnCount(1280f, 720f, 1.0f, true))
        assertEquals(6, v6CatalogGridColumnCount(1280f, 720f, 1.25f, true))
        assertEquals(5, v6CatalogGridColumnCount(1280f, 720f, 1.5f, true))
        assertEquals(4, v6CatalogGridColumnCount(1280f, 720f, 2.0f, true))
        // Actual Book grid pane width drives columns rather than a whole-window estimate.
        assertEquals(2, v6CatalogGridColumnCount(360f, 780f, 1.0f, false, bookOrUnusualPane = true))
        assertEquals(2, v6CatalogGridColumnCount(360f, 780f, 2.0f, false, bookOrUnusualPane = true))
    }

    @Test
    fun r02CategoryPaneDrawerRuleAtSixToSevenHundredDpAndLargeType() {
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(599f, 760f, 1.0f, false))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(320f, 568f, 1.0f, false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(600f, 760f, 1.0f, false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(719f, 760f, 1.25f, false))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(600f, 760f, 1.5f, false))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(719f, 760f, 2.0f, false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(720f, 760f, 1.5f, false))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(1280f, 720f, 1.0f, true))
        assertEquals(V6CategoryPaneMode.PERSISTENT, v6CategoryPaneMode(600f, 760f, 2.0f, false, hasBookSplit = true))
        assertEquals(V6CategoryPaneMode.DRAWER, v6CategoryPaneMode(720f, 460f, 1.0f, false))
    }

    @Test
    fun r02HeaderUtilityPolicyKeepsSearchAndOverflowWhenAllUtilitiesDoNotFit() {
        val primary = listOf(80f, 100f, 80f, 100f)
        val utilities = listOf(70f, 85f, 95f, 90f, 85f, 70f)
        assertEquals(
            V6HeaderUtilityPolicy.INLINE_ALL,
            v6HeaderUtilityPolicy(
                availableWidthDp = 1200f,
                primaryWidthsDp = primary,
                utilityWidthsDp = utilities,
                markWidthDp = 60f,
                gapDp = 7f,
            ),
        )
        assertEquals(
            V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW,
            v6HeaderUtilityPolicy(
                availableWidthDp = 700f,
                primaryWidthsDp = primary,
                utilityWidthsDp = utilities,
                markWidthDp = 60f,
                gapDp = 7f,
            ),
        )
    }

    @Test
    fun r04eMeasuredHeaderFitCollapsesSecondaryUtilitiesBeforeClippingTabs() {
        // 844x390 compact landscape, unit 15: horizontal padding 16.8 dp each side, real 48 dp
        // touch targets and measured Arabic label widths at the header's 14.7 sp bold font.
        val available = 844f - 16.8f * 2f
        val mark = 3.53f * 15f
        val brandGap = 15f
        val tabGap = 15f
        val utilityGap = 0.12f * 15f
        val utility = 48f
        val labelsAt100 = listOf(59.6f, 88.8f, 48.9f, 86.4f)
        fun phoneFlatFit(scale: Float) = v6HeaderUtilityPolicy(
            availableWidthDp = available,
            markWidthDp = mark,
            brandGapDp = brandGap,
            tabWidthsDp = labelsAt100.map { it * scale },
            tabGapDp = tabGap,
            inlineUtilityWidthsDp = List(6) { utility },
            overflowUtilityWidthsDp = List(2) { utility },
            utilityGapDp = utilityGap,
        )
        val at100 = phoneFlatFit(1f)
        assertEquals(V6HeaderUtilityPolicy.INLINE_ALL, at100.policy)
        assertTrue(at100.tabsFitComplete)
        val at125 = phoneFlatFit(1.25f)
        assertEquals(V6HeaderUtilityPolicy.INLINE_ALL, at125.policy)
        assertTrue(at125.tabsFitComplete)
        val at150 = phoneFlatFit(1.5f)
        assertEquals(V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW, at150.policy)
        assertTrue("150% tabs stay complete after collapsing utilities", at150.tabsFitComplete)
        val at200 = phoneFlatFit(2f)
        assertEquals(V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW, at200.policy)
        assertTrue(at200.tabsFitComplete)

        // Tablet 800x1280 at 200%: collapsed utilities still leave the tab row genuinely scrollable.
        val tabletUnit = 13.3f
        val tabletAvailable = 800f - (1.95f * tabletUnit) * 2f
        fun tabletFit(scale: Float) = v6HeaderUtilityPolicy(
            availableWidthDp = tabletAvailable,
            markWidthDp = 4.9f * tabletUnit,
            brandGapDp = 2.4f * tabletUnit,
            tabWidthsDp = labelsAt100.map { it * (0.98f * tabletUnit * scale / (0.98f * 15f)) },
            tabGapDp = 1.65f * tabletUnit,
            inlineUtilityWidthsDp = List(6) { utility },
            overflowUtilityWidthsDp = List(2) { utility },
            utilityGapDp = 0.12f * tabletUnit,
        )
        val tablet150 = tabletFit(1.5f)
        assertEquals(V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW, tablet150.policy)
        assertTrue(tablet150.tabsFitComplete)
        val tablet200 = tabletFit(2f)
        assertEquals(V6HeaderUtilityPolicy.SEARCH_AND_OVERFLOW, tablet200.policy)
        assertFalse("tablet 200% needs genuine tab scrolling", tablet200.tabsFitComplete)
    }

    @Test
    fun r04eTabRevealScrollTargetUsesMeasuredWidthsAndKeepsSelectedTabComplete() {
        val compactWidths = listOf(107f, 159f, 87f, 155f)
        val gap = 13.846154f
        assertEquals(
            143,
            v6TabRevealScrollTargetPx(compactWidths, gap, 407f, 0f, 143, 3),
        )
        assertEquals(
            0,
            v6TabRevealScrollTargetPx(compactWidths, gap, 407f, 143f, 143, 0),
        )
        val tabletWidths = listOf(128f, 179f, 109f, 173f)
        assertEquals(
            48,
            v6TabRevealScrollTargetPx(tabletWidths, 4f, 553f, 0f, 48, 3),
        )
        assertEquals(
            0,
            v6TabRevealScrollTargetPx(tabletWidths, 4f, 553f, 48f, 48, 0),
        )
        // Middle tabs stay put when already visible, and targets clamp to the scroll range.
        assertEquals(
            0,
            v6TabRevealScrollTargetPx(tabletWidths, 4f, 553f, 0f, 48, 1),
        )
        assertEquals(
            100,
            v6TabRevealScrollTargetPx(compactWidths, gap, 407f, 0f, 100, 3),
        )
        assertEquals(
            48,
            v6TabRevealScrollTargetPx(tabletWidths, 4f, 553f, 48f, 48, -1),
        )
        assertEquals(
            12,
            v6TabRevealScrollTargetPx(emptyList(), 4f, 553f, 12f, 48, 0),
        )
    }

    @Test
    fun r02ActualLocalPanePlanHandlesBookUnequalPanesAndClearance() {
        val windowW = 1000f
        val windowH = 800f
        // Separating vertical feature at 300..320 with 30px clearance -> left 270, right 650.
        val feature = listOf(
            V6DisplayFeature(
                leftPx = 300, topPx = 0, rightPx = 320, bottomPx = 800,
                verticalHinge = true, separatingOrOccluding = true,
            ),
        )
        val panesPx = v6UsablePanes(windowW.toInt(), windowH.toInt(), feature, clearancePx = 30f)
        assertEquals(2, panesPx.size)
        val plan = v6LocalPanePlan(
            paneBoundsPx = panesPx,
            rootBoundsPx = Rect(0f, 0f, windowW, windowH),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = windowW,
            fallbackHeightDp = windowH,
        )
        assertEquals(V6ScreenPaneMode.BOOK_SPLIT, plan.mode)
        // Physical right pane is primary (feature/categories), physical left is secondary (grid/queue).
        assertEquals(650f, plan.primary.widthDp, 0.01f)
        assertEquals(350f, plan.primary.leftDp, 0.01f)
        assertEquals(270f, plan.secondary?.widthDp ?: 0f, 0.01f)
        assertEquals(0f, plan.secondary?.leftDp ?: -1f, 0.01f)

        // Too-narrow secondary pane falls back to the largest actual safe pane, never crossing the hinge.
        val unequalPanes = listOf(
            Rect(0f, 0f, 150f, 800f),
            Rect(210f, 0f, 1000f, 800f),
        )
        val fallback = v6LocalPanePlan(
            paneBoundsPx = unequalPanes,
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.SINGLE_LARGEST, fallback.mode)
        assertEquals(790f, fallback.primary.widthDp, 0.01f)
        assertEquals(210f, fallback.primary.leftDp, 0.01f)
    }

    @Test
    fun r02ActualLocalPanePlanHandlesTabletopUnequalPanesAndContinuousFallback() {
        val panes = listOf(
            Rect(0f, 0f, 1000f, 300f),
            Rect(0f, 360f, 1000f, 800f),
        )
        val tabletop = v6LocalPanePlan(
            paneBoundsPx = panes,
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_HORIZONTAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.TABLETOP_STACK, tabletop.mode)
        assertEquals(440f, tabletop.primary.heightDp, 0.01f)
        assertEquals(360f, tabletop.primary.topDp, 0.01f)
        assertEquals(300f, tabletop.secondary?.heightDp ?: 0f, 0.01f)

        // Missing feature metadata or non-separating fold remains the continuous safe viewport.
        val continuous = v6LocalPanePlan(
            paneBoundsPx = emptyList(),
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.CONTINUOUS,
            hasSeparatingFeature = false,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.CONTINUOUS, continuous.mode)
        assertEquals(1000f, continuous.primary.widthDp, 0.01f)
        assertEquals(800f, continuous.primary.heightDp, 0.01f)

        val nonSeparating = v6LocalPanePlan(
            paneBoundsPx = listOf(Rect(0f, 0f, 1000f, 800f)),
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.FLAT,
            hasSeparatingFeature = false,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.CONTINUOUS, nonSeparating.mode)

        // Root-local translation handles an offset parent (header/nav) and clips panes to the root.
        val offsetPlan = v6LocalPanePlan(
            paneBoundsPx = listOf(
                Rect(0f, 0f, 1000f, 200f),
                Rect(0f, 260f, 1000f, 700f),
            ),
            rootBoundsPx = Rect(0f, 120f, 1000f, 720f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_HORIZONTAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 600f,
        )
        assertEquals(V6ScreenPaneMode.SINGLE_LARGEST, offsetPlan.mode) // upper clipped to 80dp < 96dp min
        assertEquals(440f, offsetPlan.primary.heightDp, 0.01f)
    }


    @Test
    fun r03WindowLocalFoldFeatureBoundsIgnoreNonzeroWindowOrigin() {
        val windowBounds = Rect(120f, 240f, 1120f, 1040f) // nonzero screen origin, 1000x800 window
        val features = v6WindowLocalFoldFeatures(
            features = listOf(
                V6DisplayFeature(
                    leftPx = 490, topPx = 0, rightPx = 510, bottomPx = 800,
                    verticalHinge = true, separatingOrOccluding = true,
                ),
                V6DisplayFeature(
                    leftPx = 0, topPx = 390, rightPx = 1000, bottomPx = 410,
                    verticalHinge = false, separatingOrOccluding = true,
                ),
            ),
            windowBoundsPx = windowBounds,
        )
        assertEquals(2, features.size)
        // Window-local bounds must not subtract the window bounds' (120,240) origin.
        assertEquals(490, features[0].leftPx)
        assertEquals(510, features[0].rightPx)
        assertEquals(0, features[0].topPx)
        assertEquals(800, features[0].bottomPx)
        assertEquals(390, features[1].topPx)
        assertEquals(410, features[1].bottomPx)
    }

    @Test
    fun r03ZeroWidthAndZeroHeightSeparatingLineFoldsKeepTwelveDpClearancePerSide() {
        // density 2 => 12dp = 24px clearance per side, 48px total gap.
        val verticalLine = listOf(
            V6DisplayFeature(
                leftPx = 500, topPx = 0, rightPx = 500, bottomPx = 800,
                verticalHinge = true, separatingOrOccluding = true,
            ),
        )
        val bookPanes = v6UsablePanes(1000, 800, verticalLine, clearancePx = 24f)
        assertEquals(2, bookPanes.size)
        assertEquals(Rect(0f, 0f, 476f, 800f), bookPanes[0])
        assertEquals(Rect(524f, 0f, 1000f, 800f), bookPanes[1])
        assertEquals(48f, bookPanes[1].left - bookPanes[0].right, 0f)
        val bookPlan = v6LocalPanePlan(
            paneBoundsPx = bookPanes,
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 2f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 500f,
            fallbackHeightDp = 400f,
        )
        assertEquals(V6ScreenPaneMode.BOOK_SPLIT, bookPlan.mode)
        assertEquals(238f, bookPlan.secondary?.widthDp ?: 0f, 0.01f) // 476px / 2density
        assertEquals(24f, bookPlan.primary.leftDp - bookPlan.secondary!!.rightDp, 0.01f) // 48px / 2 = 12dp per side
    }

    @Test
    fun r03ZeroHeightHorizontalSeparatingLineAndSingleRetainedPane() {
        val horizontalLine = listOf(
            V6DisplayFeature(
                leftPx = 0, topPx = 400, rightPx = 1000, bottomPx = 400,
                verticalHinge = false, separatingOrOccluding = true,
            ),
        )
        val panes = v6UsablePanes(1000, 900, horizontalLine, clearancePx = 24f)
        assertEquals(2, panes.size)
        assertEquals(Rect(0f, 0f, 1000f, 376f), panes[0])
        assertEquals(Rect(0f, 424f, 1000f, 900f), panes[1])
        assertEquals(48f, panes[1].top - panes[0].bottom, 0f)
        val plan = v6LocalPanePlan(
            paneBoundsPx = panes,
            rootBoundsPx = Rect(0f, 0f, 1000f, 900f),
            density = 2f,
            posture = V6WindowPosture.HALF_OPENED_HORIZONTAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 500f,
            fallbackHeightDp = 450f,
        )
        assertEquals(V6ScreenPaneMode.TABLETOP_STACK, plan.mode)
        assertEquals(238f, plan.primary.heightDp, 0.01f)
        assertEquals(24f, plan.primary.topDp - (plan.secondary?.bottomDp ?: 0f), 0.01f) // 48px/2 = 12dp per side

        // Zero-width separating fold near the left edge leaves only one usable pane; retain it.
        val edgeLine = listOf(
            V6DisplayFeature(
                leftPx = 10, topPx = 0, rightPx = 10, bottomPx = 800,
                verticalHinge = true, separatingOrOccluding = true,
            ),
        )
        val singlePanes = v6UsablePanes(1000, 800, edgeLine, clearancePx = 24f)
        assertEquals(1, singlePanes.size)
        assertEquals(Rect(34f, 0f, 1000f, 800f), singlePanes[0])
        val retained = v6LocalPanePlan(
            paneBoundsPx = singlePanes,
            rootBoundsPx = Rect(0f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.SINGLE_LARGEST, retained.mode)
        assertEquals(34f, retained.primary.leftDp, 0.01f)
        assertEquals(966f, retained.primary.widthDp, 0.01f)

        // Clipping to a nonzero root leaves only one pane; preserve that actual safe pane.
        val clipped = v6LocalPanePlan(
            paneBoundsPx = listOf(Rect(0f, 0f, 376f, 800f), Rect(424f, 0f, 1000f, 800f)),
            rootBoundsPx = Rect(400f, 0f, 1000f, 800f),
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 600f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.SINGLE_LARGEST, clipped.mode)
        assertEquals(24f, clipped.primary.leftDp, 0.01f)
        assertEquals(576f, clipped.primary.widthDp, 0.01f)
    }

    @Test
    fun r03BookAndTabletopWithNonzeroWindowOriginTranslateLocally() {
        val root = Rect(120f, 240f, 1120f, 1040f)
        val book = v6LocalPanePlan(
            paneBoundsPx = listOf(
                Rect(120f, 240f, 590f, 1040f),
                Rect(650f, 240f, 1120f, 1040f),
            ),
            rootBoundsPx = root,
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_VERTICAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.BOOK_SPLIT, book.mode)
        assertEquals(530f, book.primary.leftDp, 0.01f)
        assertEquals(470f, book.primary.widthDp, 0.01f)
        assertEquals(0f, book.secondary?.leftDp ?: -1f, 0.01f)
        assertEquals(470f, book.secondary?.widthDp ?: 0f, 0.01f)

        val tabletop = v6LocalPanePlan(
            paneBoundsPx = listOf(
                Rect(120f, 240f, 1120f, 500f),
                Rect(120f, 560f, 1120f, 1040f),
            ),
            rootBoundsPx = root,
            density = 1f,
            posture = V6WindowPosture.HALF_OPENED_HORIZONTAL,
            hasSeparatingFeature = true,
            fallbackWidthDp = 1000f,
            fallbackHeightDp = 800f,
        )
        assertEquals(V6ScreenPaneMode.TABLETOP_STACK, tabletop.mode)
        assertEquals(320f, tabletop.primary.topDp, 0.01f)
        assertEquals(480f, tabletop.primary.heightDp, 0.01f)
        assertEquals(0f, tabletop.secondary?.topDp ?: -1f, 0.01f)
        assertEquals(260f, tabletop.secondary?.heightDp ?: 0f, 0.01f)
    }

    @Test
    fun r03ContentGridClassifiesContinuousSafeViewportAndClampsMeasuredCellFit() {
        // P320 320x568dp at 200%: header leaves grid height 250dp, but classification uses the
        // V6 safe viewport height 568dp, so this is COMPACT (not SHORT) and yields one column.
        assertEquals(
            1,
            v6ContentGridColumns(
                viewportWidthDp = 320f,
                viewportHeightDp = 568f,
                gridWidthDp = 320f,
                gridHeightDp = 250f,
                fontScale = 2.0f,
                isTelevision = false,
                paneConstrained = false,
            ),
        )
        // P320 at 100% remains two columns.
        assertEquals(
            2,
            v6ContentGridColumns(320f, 568f, 320f, 250f, 1.0f, false, false),
        )
        // 360–375dp stays two at 200%.
        assertEquals(
            2,
            v6ContentGridColumns(360f, 800f, 360f, 260f, 2.0f, false, false),
        )
        // Genuine short safe viewport (H < 500) preserves the short-window formula.
        assertEquals(
            5,
            v6ContentGridColumns(720f, 480f, 720f, 400f, 1.0f, false, false),
        )
        assertEquals(
            2,
            v6ContentGridColumns(480f, 320f, 480f, 240f, 2.0f, false, false),
        )
        // Measured grid width clamps cell fit instead of overflowing.
        assertEquals(
            1,
            v6ContentGridColumns(800f, 1280f, 200f, 1000f, 1.0f, false, false),
        )
        // Fold/Book/Tabletop pane behavior remains actual-pane based (preserved from r02).
        assertEquals(
            v6CatalogGridColumnCount(360f, 780f, 2.0f, false, bookOrUnusualPane = true),
            v6ContentGridColumns(840f, 720f, 360f, 780f, 2.0f, false, paneConstrained = true),
        )
    }

}
