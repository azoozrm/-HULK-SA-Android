package sa.hulksa.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.NeoNeutralSurfaces

/** Shared measured metrics of the integrated remote hint strip (must match rendering below). */
internal const val REMOTE_HINT_KEYCAP_HORIZONTAL_PADDING_DP = 5f
internal const val REMOTE_HINT_ITEM_GAP_DP = 4f
internal const val REMOTE_HINT_DIVIDER_WIDTH_DP = 1f
internal const val REMOTE_HINT_DIVIDER_HORIZONTAL_PADDING_DP = 8f
internal const val REMOTE_HINT_SEPARATOR_WIDTH_DP =
    REMOTE_HINT_DIVIDER_WIDTH_DP + REMOTE_HINT_DIVIDER_HORIZONTAL_PADDING_DP * 2f
internal const val REMOTE_HINT_TEXT_SIZE_SP = 10f
internal const val REMOTE_HINT_LINE_HEIGHT_SP = 14f

/**
 * One passive remote/touch hint.
 *
 * Physical order inside a group, left to right: the outlined keycap, the optional `مطولا`
 * qualifier, the colon, then the Arabic action label — so reading right-to-left gives
 * `label : qualifier [KEY]` exactly as the owner specified. The strip is shared by the four
 * management dialogs and the Live channel browser.
 */
internal data class RemoteHintItem(
    /** Keycap caption such as `OK`, `BACK` or `↑ ↓`; rendered inside the outlined keycap. */
    val key: String,
    val label: String,
    /** Optional qualifier between the keycap and the colon, e.g. `مطولا`. */
    val qualifier: String? = null,
)

/**
 * Exact horizontal width required to place the complete hint strip on one line. Uses the same
 * text/glyph widths, keycap padding, inside-group gap and separator padding as [RemoteHintStrip],
 * so management-dialog width can reserve the wider ordinary/reorder strip before layout.
 */
internal fun remoteHintStripRequiredWidthDp(
    items: List<RemoteHintItem>,
    measureTextDp: (text: String, fontWeight: FontWeight) -> Float,
): Float {
    if (items.isEmpty()) return 0f
    var groupsWidth = 0f
    for (item in items) {
        var contentWidth = measureTextDp(item.key, FontWeight.Bold) +
            REMOTE_HINT_KEYCAP_HORIZONTAL_PADDING_DP * 2f
        var children = 1
        if (item.qualifier != null) {
            contentWidth += measureTextDp(item.qualifier, FontWeight.Medium)
            children += 1
        }
        contentWidth += measureTextDp(":", FontWeight.Medium)
        contentWidth += measureTextDp(item.label, FontWeight.Medium)
        children += 2
        groupsWidth += contentWidth + REMOTE_HINT_ITEM_GAP_DP * (children - 1)
    }
    return groupsWidth + REMOTE_HINT_SEPARATOR_WIDTH_DP * (items.size - 1)
}

/**
 * Compose-side measured required width for the current font family/size/scale and density.
 * Called for both ordinary and reorder hints so the dialog width never changes across modes.
 */
@Composable
internal fun rememberRemoteHintStripRequiredWidthDp(items: List<RemoteHintItem>): Float {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val baseStyle = LocalTextStyle.current
    return remember(items, density, baseStyle) {
        val boldStyle = baseStyle.copy(
            fontSize = REMOTE_HINT_TEXT_SIZE_SP.sp,
            lineHeight = REMOTE_HINT_LINE_HEIGHT_SP.sp,
            fontWeight = FontWeight.Bold,
        )
        val mediumStyle = baseStyle.copy(
            fontSize = REMOTE_HINT_TEXT_SIZE_SP.sp,
            lineHeight = REMOTE_HINT_LINE_HEIGHT_SP.sp,
            fontWeight = FontWeight.Medium,
        )
        val measureTextDp: (String, FontWeight) -> Float = { text, weight ->
            val result = measurer.measure(
                text = text,
                style = if (weight == FontWeight.Bold) boldStyle else mediumStyle,
                maxLines = 1,
                softWrap = false,
            )
            with(density) { result.size.width.toDp().value }
        }
        remoteHintStripRequiredWidthDp(items, measureTextDp)
    }
}

/**
 * Integrated hint strip: one centred line of 10sp / 14sp Medium tokens, groups separated by a thin
 * hairline, no chips or per-hint boxes.
 *
 * Groups follow the ambient layout direction (physical RIGHT-to-LEFT in this app). Within a group
 * the key indicator sits physically LEFT of its Arabic label, pinned so RTL cannot reverse it.
 *
 * The single-row layout is chosen only when the **measured** groups and separators actually fit the
 * available width: the row is measured first (unbounded) and compared with the incoming constraint.
 * A fixed dp breakpoint cannot work here because the required width depends on the active font
 * scale and on the specific labels/qualifiers of the current window. When the row does not fit, the
 * groups stack into centred lines, so nothing is ever clipped, truncated or shrunk.
 */
@Composable
internal fun RemoteHintStrip(
    items: List<RemoteHintItem>,
    modifier: Modifier = Modifier,
    barTestTag: String = "management-hint-bar",
    groupTestTag: String = "management-hint-group",
) {
    SubcomposeLayout(modifier.fillMaxWidth().testTag(barTestTag)) { constraints ->
        val availableWidth = constraints.maxWidth.takeIf { it != Constraints.Infinity }

        // Composed once, in order: group, separator, group, separator, group. Only the placement
        // depends on the fit decision, so a hint is never composed twice.
        val children = subcompose(HintSlot.Content) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    Box(Modifier.padding(horizontal = REMOTE_HINT_DIVIDER_HORIZONTAL_PADDING_DP.dp)) {
                        RemoteHintDivider()
                    }
                }
                RemoteHintGroup(item, groupTestTag)
            }
        }.map { it.measure(Constraints()) }
        val groups = children.filterIndexed { index, _ -> index % 2 == 0 }
        val separators = children.filterIndexed { index, _ -> index % 2 == 1 }

        val rowWidth = children.sumOf { it.width }
        val rowHeight = children.maxOfOrNull { it.height } ?: 0
        val fitsOneRow = availableWidth == null || rowWidth <= availableWidth

        if (fitsOneRow) {
            val width = availableWidth ?: rowWidth
            layout(width, rowHeight) {
                var x = ((width - rowWidth) / 2).coerceAtLeast(0)
                children.forEach { placeable ->
                    placeable.placeRelative(x, (rowHeight - placeable.height) / 2)
                    x += placeable.width
                }
            }
        } else {
            val gapPx = 4.dp.roundToPx()
            val height = groups.sumOf { it.height } + gapPx * (groups.size - 1).coerceAtLeast(0)
            layout(availableWidth, height) {
                var y = 0
                groups.forEach { placeable ->
                    placeable.placeRelative((availableWidth - placeable.width) / 2, y)
                    y += placeable.height + gapPx
                }
                // Separators are not part of the stacked presentation; they stay unplaced.
                separators.size
            }
        }
    }
}

/** Stable subcompose slot ids; each slot is composed once per strip. */
private enum class HintSlot { Content }

@Composable
private fun RemoteHintDivider() {
    Box(
        Modifier
            .width(REMOTE_HINT_DIVIDER_WIDTH_DP.dp)
            .height(12.dp)
            .background(NeoNeutralSurfaces.stroke),
    )
}

@Composable
private fun RemoteHintGroup(item: RemoteHintItem, groupTestTag: String) {
    val colors = LocalHulkColors.current
    // Pin the group to LTR so the inherited RTL direction cannot move the keycap to the right of
    // the label: physically the keycap is always the leftmost element of its group.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = Modifier.testTag(groupTestTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(REMOTE_HINT_ITEM_GAP_DP.dp),
        ) {
            RemoteKeycap(item.key)
            if (item.qualifier != null) {
                Text(
                    text = item.qualifier,
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
            Text(
                text = ":",
                color = colors.textMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            Text(
                text = item.label,
                color = colors.textMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

/**
 * Outlined remote keycap. Every keycap shares the same corner radius, border, typography, padding
 * and vertical alignment, so `OK` and `BACK` read as one family; the width is content-driven.
 * A keycap is a passive indicator: it is not clickable and never takes focus.
 */
@Composable
private fun RemoteKeycap(caption: String) {
    val colors = LocalHulkColors.current
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(NeoNeutralSurfaces.control)
            .border(1.dp, NeoNeutralSurfaces.stroke, shape)
            .padding(horizontal = REMOTE_HINT_KEYCAP_HORIZONTAL_PADDING_DP.dp, vertical = 1.dp)
            .testTag("management-hint-keycap"),
    ) {
        Text(
            text = caption,
            color = colors.goldBright,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
