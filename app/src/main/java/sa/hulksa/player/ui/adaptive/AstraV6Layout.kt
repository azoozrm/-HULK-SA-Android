package sa.hulksa.player.ui.adaptive

import sa.hulksa.player.ui.theme.v6UseDisplayFaceForTitle

/**
 * Horizon Gold V6 / Astra layout specifications shared by the active TV, phone, tablet and
 * foldable entry points. All values are expressed in design units (U), matching the frozen
 * NEO4K-Horizon-Gold-V6 stylesheet and the universal adaptation contract. Compose applies the
 * platform font scale once; these helpers never multiply sp by the font scale.
 */
internal enum class AstraDeviceFamily {
    TV,
    PHONE,
    PHONE_FLAT,
    TABLET,
    FOLD,
}

internal data class AstraHeaderSpec(
    val family: AstraDeviceFamily,
    val heightU: Float,
    val markSizeU: Float,
    val horizontalPaddingU: Float,
    val tabFontU: Float,
    val tabGapU: Float,
    val brandGapU: Float,
    val utilityGapU: Float,
    val utilityCircleU: Float,
    val showTabs: Boolean,
    val touchMinimumPx: Boolean,
)

internal fun astraFamily(
    usableWidthDp: Float,
    usableHeightDp: Float,
    isTelevision: Boolean,
    hasFeatureData: Boolean = false,
): AstraDeviceFamily = when {
    isTelevision -> AstraDeviceFamily.TV
    hasFeatureData -> AstraDeviceFamily.FOLD
    usableWidthDp < 600f || (usableHeightDp < 500f && usableWidthDp < 1000f) ->
        if (usableWidthDp > usableHeightDp) AstraDeviceFamily.PHONE_FLAT else AstraDeviceFamily.PHONE
    else -> AstraDeviceFamily.TABLET
}

internal fun astraHeaderSpec(
    usableWidthDp: Float,
    usableHeightDp: Float,
    isTelevision: Boolean,
    hasFeatureData: Boolean = false,
): AstraHeaderSpec = when (astraFamily(usableWidthDp, usableHeightDp, isTelevision, hasFeatureData)) {
    AstraDeviceFamily.TV -> AstraHeaderSpec(
        family = AstraDeviceFamily.TV,
        heightU = 6.6f,
        markSizeU = 4.9f,
        horizontalPaddingU = 3.25f,
        tabFontU = 1.08f,
        tabGapU = 2.45f,
        brandGapU = 3.0f,
        utilityGapU = 0.52f,
        utilityCircleU = 2.95f,
        showTabs = true,
        touchMinimumPx = false,
    )
    AstraDeviceFamily.PHONE -> AstraHeaderSpec(
        family = AstraDeviceFamily.PHONE,
        heightU = 4.95f,
        markSizeU = 4.12f,
        horizontalPaddingU = 1.12f,
        tabFontU = 0.98f,
        tabGapU = 1.15f,
        brandGapU = 1.0f,
        utilityGapU = 0.12f,
        utilityCircleU = 3.15f,
        showTabs = false,
        touchMinimumPx = true,
    )
    AstraDeviceFamily.PHONE_FLAT -> AstraHeaderSpec(
        family = AstraDeviceFamily.PHONE_FLAT,
        heightU = 4.1f,
        markSizeU = 3.53f,
        horizontalPaddingU = 1.12f,
        tabFontU = 0.98f,
        tabGapU = 1.15f,
        brandGapU = 1.0f,
        utilityGapU = 0.12f,
        utilityCircleU = 2.64f,
        showTabs = true,
        touchMinimumPx = true,
    )
    AstraDeviceFamily.TABLET -> AstraHeaderSpec(
        family = AstraDeviceFamily.TABLET,
        heightU = 5.9f,
        markSizeU = 4.9f,
        horizontalPaddingU = 1.95f,
        tabFontU = 0.98f,
        tabGapU = 1.65f,
        brandGapU = 2.4f,
        utilityGapU = 0.12f,
        utilityCircleU = 2.64f,
        showTabs = true,
        touchMinimumPx = true,
    )
    AstraDeviceFamily.FOLD -> AstraHeaderSpec(
        family = AstraDeviceFamily.FOLD,
        heightU = 5.9f,
        markSizeU = 4.9f,
        horizontalPaddingU = 1.7f,
        tabFontU = 0.98f,
        tabGapU = 1.65f,
        brandGapU = 2.4f,
        utilityGapU = 0.12f,
        utilityCircleU = 2.64f,
        showTabs = true,
        touchMinimumPx = true,
    )
}

internal fun astraContentPaddingU(family: AstraDeviceFamily): Float = when (family) {
    AstraDeviceFamily.TV -> 3.25f
    AstraDeviceFamily.PHONE, AstraDeviceFamily.PHONE_FLAT -> 1.12f
    AstraDeviceFamily.TABLET -> 1.95f
    AstraDeviceFamily.FOLD -> 1.7f
}

/** One conservative edge per side: the live safe inset can only widen the design gutter. */
internal fun astraAppliedInset(designDp: Float, safeInsetDp: Float): Float =
    maxOf(designDp.coerceAtLeast(0f), safeInsetDp.coerceAtLeast(0f))

/**
 * Astra header utility overflow decision shared by the shell header and the regressions.
 * Compact landscape keeps all utilities inline at >= 810 dp and only collapses to Search + menu
 * below that threshold. Portrait phones keep their compact Search + notifications + menu header.
 * Non-compact families (TV/Tablet/Fold) use the measured `lite` state (`W / (U * F) < 66`).
 */
internal fun astraHeaderLite(usableWidthDp: Float, unitDp: Float, fontScale: Float): Boolean =
    usableWidthDp / (unitDp * fontScale.coerceAtLeast(0.1f)) < 66f

internal fun astraHeaderSlimRow(
    family: AstraDeviceFamily,
    usableWidthDp: Float,
    lite: Boolean,
): Boolean = when (family) {
    AstraDeviceFamily.PHONE_FLAT -> usableWidthDp < 810f
    AstraDeviceFamily.PHONE -> false
    AstraDeviceFamily.TV, AstraDeviceFamily.TABLET, AstraDeviceFamily.FOLD -> lite
}

/** Lite headers keep tabs in a flexible scrollable row while utilities stay inline. */
internal fun astraHeaderFlexibleTabs(family: AstraDeviceFamily, lite: Boolean): Boolean =
    lite && family != AstraDeviceFamily.PHONE

internal fun astraSectionSpacingU(family: AstraDeviceFamily): Float = when (family) {
    AstraDeviceFamily.PHONE -> 1.12f
    else -> 1.42f
}

internal fun astraRailHeadingGapU(family: AstraDeviceFamily): Float = when (family) {
    AstraDeviceFamily.PHONE -> 0.55f
    else -> 0.86f
}

internal fun astraContinueRailVisibleCards(family: AstraDeviceFamily): Float = when (family) {
    AstraDeviceFamily.TV -> 4f
    AstraDeviceFamily.TABLET -> 3f
    AstraDeviceFamily.FOLD -> 3f
    AstraDeviceFamily.PHONE, AstraDeviceFamily.PHONE_FLAT -> 2.2f
}

internal data class AstraHeroSpec(
    val heightDp: Float,
    val radiusU: Float,
    val titleFontSizeU: Float,
    val titleLineHeightRatio: Float,
    val titleMaxLines: Int,
    val displayFace: Boolean,
    val centerCopy: Boolean,
    val horizontalCopyPaddingU: Float,
    val topPaddingU: Float,
    val bottomPaddingU: Float,
)

internal fun astraHeroSpec(
    family: AstraDeviceFamily,
    availableWidthDp: Float,
    availableHeightDp: Float,
    unitDp: Float,
    fontScale: Float,
    displayTitle: String,
    foldBook: Boolean = false,
): AstraHeroSpec {
    val u = unitDp.coerceAtLeast(1f)
    val width = availableWidthDp.coerceAtLeast(1f)
    val height = availableHeightDp.coerceAtLeast(1f)
    val displayFace = v6UseDisplayFaceForTitle(displayTitle)
    val largeType = fontScale >= 1.5f
    val expandedType = fontScale >= 1.25f
    val radiusU = if (family == AstraDeviceFamily.PHONE) 1.38f else 1.6f

    var heightDp = width / 3.05f
    var titleU = 2.62f
    var lineRatio = 1.52f
    var maxLines = 2
    var centerCopy = false
    when (family) {
        AstraDeviceFamily.TV -> {
            val minHeightU = when {
                largeType -> 29f
                expandedType -> 28f
                else -> 25f
            }
            heightDp = maxOf(width / 3.05f, minHeightU * u)
            titleU = when {
                !displayFace -> if (largeType) 1.82f else 2.62f
                largeType -> 3.7f
                else -> 5.32f
            }
            maxLines = if (!displayFace || largeType) 2 else 1
            lineRatio = if (!displayFace) 1.52f else if (largeType) 1.5f else 1.42f
        }
        AstraDeviceFamily.PHONE -> {
            heightDp = maxOf(width / 0.9f, 24f * u)
            titleU = when {
                !displayFace -> if (largeType) 1.32f else 1.68f
                largeType -> 2.0f
                else -> 3.64f
            }
            maxLines = if (!displayFace || largeType) 2 else 1
            lineRatio = if (!displayFace) 1.52f else if (largeType) 1.5f else 1.42f
            centerCopy = true
        }
        AstraDeviceFamily.PHONE_FLAT -> {
            // Accepted flat-phone CSS overrides the 1.85 aspect ratio with content-driven height
            // and a 15.5 U minimum (`#screen.flat .premiere{aspect-ratio:auto;height:auto;
            // min-height:15.5rem}`). The caller's effectiveHeroHeightDp grows this floor when a
            // longer title, enlarged text or measured copy band needs more vertical space.
            heightDp = 15.5f * u
            titleU = when {
                !displayFace -> if (largeType) 1.08f else 1.28f
                largeType -> 1.49f
                else -> 2.12f
            }
            maxLines = if (!displayFace || largeType) 2 else 1
            lineRatio = if (!displayFace) 1.49f else if (largeType) 1.5f else 1.42f
        }
        AstraDeviceFamily.TABLET -> {
            val tall = height > width
            heightDp = if (tall) {
                maxOf(width / 1.94f, 26f * u)
            } else {
                maxOf(width / 3.18f, 21.3f * u)
            }
            titleU = when {
                !displayFace -> if (largeType) 1.32f else 2.62f
                largeType -> 2.0f
                else -> 4.35f
            }
            maxLines = if (!displayFace || largeType) 2 else 1
            lineRatio = if (!displayFace) 1.52f else if (largeType) 1.5f else 1.42f
        }
        AstraDeviceFamily.FOLD -> {
            heightDp = maxOf(width / 2.3f, 28f * u)
            titleU = when {
                !displayFace -> if (largeType) 1.32f else 2.62f
                largeType -> 2.0f
                foldBook -> 2.55f
                else -> 3.8f
            }
            maxLines = if (!displayFace || largeType || foldBook) 2 else 1
            lineRatio = if (!displayFace) 1.52f else if (largeType) 1.5f else 1.42f
        }
    }
    val copyInlineU = when (family) {
        AstraDeviceFamily.TV -> 3.35f
        AstraDeviceFamily.PHONE -> 1.22f
        AstraDeviceFamily.PHONE_FLAT -> 1.1f
        AstraDeviceFamily.TABLET, AstraDeviceFamily.FOLD -> 2.0f
    }
    val copyTopU = when (family) {
        AstraDeviceFamily.TV -> 2.55f
        AstraDeviceFamily.PHONE -> 3.0f
        AstraDeviceFamily.PHONE_FLAT -> 0.85f
        AstraDeviceFamily.FOLD, AstraDeviceFamily.TABLET -> 2.0f
    }
    val copyBottomU = when (family) {
        AstraDeviceFamily.TV -> 3.5f
        AstraDeviceFamily.PHONE -> 2.75f
        AstraDeviceFamily.PHONE_FLAT -> 1.5f
        AstraDeviceFamily.TABLET, AstraDeviceFamily.FOLD -> 3.5f
    }
    return AstraHeroSpec(
        heightDp = heightDp,
        radiusU = radiusU,
        titleFontSizeU = titleU,
        titleLineHeightRatio = lineRatio,
        titleMaxLines = maxLines,
        displayFace = displayFace,
        centerCopy = centerCopy,
        horizontalCopyPaddingU = copyInlineU,
        topPaddingU = copyTopU,
        bottomPaddingU = copyBottomU,
    )
}
