package sa.hulksa.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.MainDestination
import sa.hulksa.player.R
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.theme.HulkV6FontFamilies
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.LocalHulkV6Fonts

private data class StableMobileEntry(
    val destination: MainDestination,
    val painterRes: Int,
    val label: String,
)

private const val MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS = 4
private val MOBILE_BOTTOM_NAVIGATION_MIN_ITEM_HEIGHT = 56.dp
private val MOBILE_BOTTOM_NAVIGATION_VERTICAL_PADDING = 6.dp
private val MOBILE_BOTTOM_NAVIGATION_HORIZONTAL_PADDING = 4.dp
private val MOBILE_BOTTOM_NAVIGATION_ITEM_HORIZONTAL_PADDING = 2.dp
private val MOBILE_BOTTOM_NAVIGATION_ITEM_VERTICAL_PADDING = 3.dp
private val MOBILE_BOTTOM_NAVIGATION_ICON_LABEL_GAP = 1.dp
private const val MOBILE_BOTTOM_NAVIGATION_MIN_SLOT_WIDTH_DP = 48

private val stableMobileEntries = listOf(
    StableMobileEntry(MainDestination.HOME, R.drawable.v6_ic_home, "الرئيسية"),
    StableMobileEntry(MainDestination.LIVE, R.drawable.v6_ic_live, "البث المباشر"),
    StableMobileEntry(MainDestination.MOVIES, R.drawable.v6_ic_movies, "الافلام"),
    StableMobileEntry(MainDestination.SERIES, R.drawable.v6_ic_series, "المسلسلات"),
    StableMobileEntry(MainDestination.DOWNLOADS, R.drawable.v6_ic_downloads, "التنزيلات"),
    StableMobileEntry(MainDestination.SETTINGS, R.drawable.v6_ic_settings, "الاعدادات"),
)

private val stableMobileVisibleEntries =
    stableMobileEntries.take(MOBILE_BOTTOM_NAVIGATION_VISIBLE_DESTINATIONS)

internal fun stableMobileEntryCount(downloadsEnabled: Boolean): Int =
    if (downloadsEnabled) stableMobileEntries.size else stableMobileEntries.size - 1

private fun stableMobileNavigationSlotWidthDp(windowWidthDp: Int): Float {
    val usableWidthDp = (windowWidthDp - MOBILE_BOTTOM_NAVIGATION_HORIZONTAL_PADDING.value * 2)
        .coerceAtLeast(0f)
    return usableWidthDp / stableMobileVisibleEntries.size.coerceAtLeast(1)
}

/**
 * One full-width row while every visible destination slot keeps an accessible width; otherwise
 * the explicit two-row fallback keeps all four destinations visible instead of clipping or
 * scrolling. The visible C02 destinations are fixed at four; downloadsEnabled remains part of the
 * caller contract but never changes the four-target bar geometry.
 */
@Suppress("UNUSED_PARAMETER")
internal fun stableMobileNavigationRows(windowWidthDp: Int, downloadsEnabled: Boolean): Int {
    val count = stableMobileVisibleEntries.size
    if (count <= 0) return 1
    return if (stableMobileNavigationSlotWidthDp(windowWidthDp) >= MOBILE_BOTTOM_NAVIGATION_MIN_SLOT_WIDTH_DP) {
        1
    } else {
        2
    }
}

private fun stableMobileNavigationIconSizeDp(unitDp: Float): Dp =
    (unitDp * 1.6f).coerceIn(20f, 28f).dp

private fun stableMobileNavigationFontSizeSp(unitDp: Float): TextUnit =
    (unitDp * 0.77f).coerceIn(9f, 13f).sp

private fun stableMobileNavigationLineHeightSp(unitDp: Float): TextUnit =
    (unitDp * 0.95f).coerceIn(11f, 16f).sp

/** Pure measured-item height: icon + gap + measured wrapped label + item padding, min 56dp. */
internal fun stableMobileNavigationItemHeightDp(
    iconSizeDp: Dp,
    labelHeightDp: Dp,
    itemVerticalPaddingDp: Dp = MOBILE_BOTTOM_NAVIGATION_ITEM_VERTICAL_PADDING,
    iconLabelGapDp: Dp = MOBILE_BOTTOM_NAVIGATION_ICON_LABEL_GAP,
    minItemHeightDp: Dp = MOBILE_BOTTOM_NAVIGATION_MIN_ITEM_HEIGHT,
): Dp = maxOf(
    minItemHeightDp,
    labelHeightDp + iconSizeDp + iconLabelGapDp + itemVerticalPaddingDp * 2,
)

internal fun stableMobileNavigationReservedHeightDp(
    itemHeightDp: Dp,
    rows: Int,
): Dp = itemHeightDp * rows.coerceAtLeast(1) + MOBILE_BOTTOM_NAVIGATION_VERTICAL_PADDING * 2

private fun measureStableMobileNavigationItemHeightDp(
    slotWidthDp: Float,
    density: Density,
    textMeasurer: TextMeasurer,
    baseTextStyle: TextStyle,
    fonts: HulkV6FontFamilies?,
    unitDp: Float,
): Dp {
    val slotTextWidthPx = with(density) {
        (slotWidthDp.dp - MOBILE_BOTTOM_NAVIGATION_ITEM_HORIZONTAL_PADDING * 2)
            .coerceAtLeast(0.dp)
            .roundToPx()
    }
    val iconSizeDp = stableMobileNavigationIconSizeDp(unitDp)
    val fontSizeSp = stableMobileNavigationFontSizeSp(unitDp)
    val lineHeightSp = stableMobileNavigationLineHeightSp(unitDp)
    val boldStyle = baseTextStyle.copy(
        fontFamily = fonts?.alexandria,
        fontSize = fontSizeSp,
        lineHeight = lineHeightSp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )
    val mediumStyle = boldStyle.copy(fontWeight = FontWeight.Medium)
    val maxLabelHeightPx = stableMobileVisibleEntries.maxOf { entry ->
        listOf(boldStyle, mediumStyle).maxOf { style ->
            textMeasurer.measure(
                text = AnnotatedString(entry.label),
                style = style,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Clip,
                constraints = Constraints(maxWidth = slotTextWidthPx),
            ).size.height
        }
    }
    return with(density) {
        val iconPx = iconSizeDp.roundToPx()
        val gapPx = MOBILE_BOTTOM_NAVIGATION_ICON_LABEL_GAP.roundToPx()
        val itemPaddingPx = MOBILE_BOTTOM_NAVIGATION_ITEM_VERTICAL_PADDING.roundToPx()
        val minHeightPx = MOBILE_BOTTOM_NAVIGATION_MIN_ITEM_HEIGHT.roundToPx()
        maxOf(minHeightPx, maxLabelHeightPx + iconPx + gapPx + itemPaddingPx * 2).toDp()
    }
}

@Composable
private fun rememberStableMobileNavigationItemHeight(slotWidthDp: Float): Dp {
    val density = LocalDensity.current
    val metrics = LocalV6AdaptiveMetrics.current
    val fonts = LocalHulkV6Fonts.current
    val textMeasurer = rememberTextMeasurer()
    val baseTextStyle = LocalTextStyle.current
    return remember(slotWidthDp, density, metrics.unitDp, fonts, textMeasurer, baseTextStyle) {
        measureStableMobileNavigationItemHeightDp(
            slotWidthDp = slotWidthDp,
            density = density,
            textMeasurer = textMeasurer,
            baseTextStyle = baseTextStyle,
            fonts = fonts,
            unitDp = metrics.unitDp,
        )
    }
}

/**
 * Measured reserved clearance for the stable phone navigation, matching the composed bar for the
 * current font scale and four visible destinations (including wrapped labels).
 */
@Composable
internal fun stableMobileNavigationReservedHeight(
    windowWidthDp: Int,
    downloadsEnabled: Boolean,
): Dp {
    val rows = stableMobileNavigationRows(windowWidthDp, downloadsEnabled)
    val slotWidthDp = stableMobileNavigationSlotWidthDp(windowWidthDp)
    val itemHeightDp = rememberStableMobileNavigationItemHeight(slotWidthDp)
    return stableMobileNavigationReservedHeightDp(itemHeightDp = itemHeightDp, rows = rows)
}

/**
 * Stable phone navigation shared by the normal shell and Smart Search.
 *
 * The remaining destinations share the available width as equally distributed slots. Favorites,
 * Search and Switch User moved to the compact top action area, so this bar owns only real
 * destinations and Download eligibility. Selection uses the restrained gold surface/icon
 * treatment without a top indicator line or any geometry change. Dock height and reserved space
 * are measured from the icon and wrapped label at the active font scale.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StableMobileBottomNavigation(
    selected: MainDestination,
    downloadsEnabled: Boolean,
    onSelectDestination: (MainDestination) -> Unit,
    homeFocusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier,
) {
    if (WindowInsets.isImeVisible) return

    // P01 Horizon Gold shell: four primary destinations ordered from the physical right
    // (Home, Live, Movies, Series). Secondary destinations live in the persistent header/menu.
    val visibleEntries = stableMobileVisibleEntries
    val v6 = LocalHulkV6Colors.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF171716))
            .border(1.dp, Color(0x14FFFFFF))
            .navigationBarsPadding()
            .padding(
                horizontal = MOBILE_BOTTOM_NAVIGATION_HORIZONTAL_PADDING,
                vertical = MOBILE_BOTTOM_NAVIGATION_VERTICAL_PADDING,
            ),
    ) {
        val slotWidthDp = if (visibleEntries.isEmpty()) 0f else maxWidth.value / visibleEntries.size
        val rows = if (slotWidthDp >= MOBILE_BOTTOM_NAVIGATION_MIN_SLOT_WIDTH_DP) 1 else 2
        val itemHeightDp = rememberStableMobileNavigationItemHeight(slotWidthDp)
        if (rows == 1) {
            StableMobileNavigationRow(
                entries = visibleEntries,
                selected = selected,
                onSelectDestination = onSelectDestination,
                homeFocusRequester = homeFocusRequester,
                itemHeightDp = itemHeightDp,
            )
        } else {
            val split = (visibleEntries.size + 1) / 2
            Column {
                StableMobileNavigationRow(
                    entries = visibleEntries.take(split),
                    selected = selected,
                    onSelectDestination = onSelectDestination,
                    homeFocusRequester = homeFocusRequester,
                    itemHeightDp = itemHeightDp,
                )
                StableMobileNavigationRow(
                    entries = visibleEntries.drop(split),
                    selected = selected,
                    onSelectDestination = onSelectDestination,
                    homeFocusRequester = homeFocusRequester,
                    itemHeightDp = itemHeightDp,
                )
            }
        }
    }
}

@Composable
private fun StableMobileNavigationRow(
    entries: List<StableMobileEntry>,
    selected: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    homeFocusRequester: FocusRequester?,
    itemHeightDp: Dp,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        entries.forEach { entry ->
            StableMobileNavItem(
                painterRes = entry.painterRes,
                label = entry.label,
                active = selected == entry.destination,
                onClick = { onSelectDestination(entry.destination) },
                focusRequester = homeFocusRequester.takeIf { entry.destination == MainDestination.HOME },
                itemHeightDp = itemHeightDp,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StableMobileNavItem(
    painterRes: Int,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    itemHeightDp: Dp = MOBILE_BOTTOM_NAVIGATION_MIN_ITEM_HEIGHT,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val fonts = LocalHulkV6Fonts.current
    val metrics = LocalV6AdaptiveMetrics.current
    val shape = RoundedCornerShape(0.dp)

    Box(
        modifier = modifier
            .height(itemHeightDp)
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = MOBILE_BOTTOM_NAVIGATION_ITEM_HORIZONTAL_PADDING,
                vertical = MOBILE_BOTTOM_NAVIGATION_ITEM_VERTICAL_PADDING,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(painterRes),
                contentDescription = label,
                tint = if (active) v6.action else v6.secondary,
                modifier = Modifier.size(stableMobileNavigationIconSizeDp(metrics.unitDp)),
            )
            Spacer(Modifier.height(MOBILE_BOTTOM_NAVIGATION_ICON_LABEL_GAP))
            Text(
                text = label,
                color = if (active) v6.action else v6.secondary,
                fontFamily = fonts?.alexandria,
                fontSize = stableMobileNavigationFontSizeSp(metrics.unitDp),
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 2,
                lineHeight = stableMobileNavigationLineHeightSp(metrics.unitDp),
                textAlign = TextAlign.Center,
            )
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .width(if (active) 18.dp else 0.dp)
                .height(3.dp)
                .background(if (active) v6.action else Color.Transparent),
        )
    }
}
