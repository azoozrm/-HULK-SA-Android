package sa.hulksa.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.theme.HorizonGoldV6Surfaces
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
// V6 chrome supersedes NeoNeutralSurfaces.control for migrated management close buttons.
import sa.hulksa.player.ui.theme.NeoNeutralSurfaces

/** Shared outer safety margin for the premium management-dialog family. */
internal fun managementDialogOuterMarginDp(unitDp: Float): Float =
    (unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f).times(0.65f).coerceIn(8f, 18f)

/**
 * Shared TV management-dialog width: midpoint between the current Home TV width and 31 design
 * units, clamped to the actually available safe width. Home, Movies and Series TV managers all
 * use this one measured width so the three dialogs stay consistent.
 */
internal fun managementDialogSharedTvWidthDp(
    usableWidthDp: Float,
    unitDp: Float,
    availableSafeWidthDp: Float,
): Float {
    val unit = unitDp.takeIf { it.isFinite() && it > 0f } ?: 14f
    val homeWidth = homeSectionManagerTvPanelWidthDp(usableWidthDp, unit)
    val categoryWidth = unit * 31f
    val midpoint = (homeWidth + categoryWidth) * 0.5f
    return midpoint.coerceAtMost(availableSafeWidthDp.coerceAtLeast(1f))
}

/** Stable mapping from the Home section registry key to an existing application icon. */
internal fun homeSectionIcon(sectionKey: String): ImageVector = when (sectionKey) {
    "continue" -> Icons.Rounded.PlayArrow
    "favorite-live" -> Icons.Rounded.LiveTv
    "favorite-vod" -> Icons.Rounded.Favorite
    "new-episodes" -> Icons.Rounded.Tv
    "recent-movies" -> Icons.Rounded.Movie
    "recent-series" -> Icons.Rounded.Tv
    "because-watched" -> Icons.Rounded.Schedule
    "recommended" -> Icons.Rounded.VideoLibrary
    "popular-live" -> Icons.Rounded.LiveTv
    "top-movies" -> Icons.Rounded.Star
    "top-series" -> Icons.Rounded.Star
    "downloads" -> Icons.Rounded.Download
    else -> Icons.Rounded.Tune
}

/**
 * Shared header of the four management windows: a centered management glyph/title and the close
 * action at the physical LEFT. The close action is intentionally outside the centered group so it
 * can never shift the title.
 *
 * The header carries no scope/subtitle line (owner R03): none of the four windows shows one, so no
 * empty slot is reserved and the freed space goes into the header's bottom gap.
 */
@Composable
internal fun ManagementDialogHeader(
    title: String,
    closeDescription: String,
    onClose: () -> Unit,
    closeFocusRequester: FocusRequester? = null,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val unit = metrics.unitDp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("management-dialog-header")
            .padding(bottom = (unit * 0.85f).coerceIn(8f, 18f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((unit * 0.55f).dp),
    ) {
        Text(
            text = title,
            color = v6.text,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Right,
        )
        ManagementCloseButton(
            description = closeDescription,
            onClick = onClose,
            focusRequester = closeFocusRequester,
        )
    }
}

@Composable
private fun ManagementCloseButton(
    description: String,
    onClick: () -> Unit,
    focusRequester: FocusRequester?,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    var focused by remember { mutableStateOf(false) }
    val diameter = (metrics.unitDp * 2.45f).coerceIn(40f, 56f).dp
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(diameter)
            .clip(shape)
            .background(v6.raised)
            .v6FocusEdge(
                shape = shape,
                visible = focused,
                unitDp = metrics.unitDp,
                isTelevision = LocalAdaptiveUi.current.isTelevision,
            )
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = androidx.compose.ui.res.painterResource(sa.hulksa.player.R.drawable.v6_ic_close),
            contentDescription = null,
            tint = v6.text,
            modifier = Modifier.size((diameter * 0.46f).coerceIn(16.dp, 26.dp)),
        )
    }
}

private data class ManagementHint(
    /** Keycap caption: `OK`, `BACK` or the arrows key. */
    val key: String,
    val label: String,
    /** Optional qualifier between the keycap and the colon, e.g. `مطولا`. */
    val qualifier: String? = null,
)

@Composable
internal fun ManagementHintBar(
    isTv: Boolean,
    moving: Boolean,
    reorderEnabled: Boolean,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val unit = metrics.unitDp
    val hints = when {
        isTv && moving -> listOf(
            ManagementHint("OK", "حفظ"),
            ManagementHint("↑ ↓", "تحريك"),
            ManagementHint("BACK", "الغاء"),
        )
        isTv -> buildList {
            add(ManagementHint("OK", "إخفاء أو إظهار"))
            if (reorderEnabled) add(ManagementHint("OK", "ترتيب", qualifier = "مطولا"))
            add(ManagementHint("BACK", "خروج"))
        }
        else -> emptyList()
    }
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height((unit * 0.7f).dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(v6.rule),
        )
        Spacer(Modifier.height((unit * 0.7f).dp))
        if (isTv) {
            RemoteHintStrip(
                items = hints.map { hint ->
                    RemoteHintItem(
                        key = hint.key,
                        label = hint.label,
                        qualifier = hint.qualifier,
                    )
                },
            )
        } else {
            val touchText = if (moving) {
                "أفلت للحفظ · اسحب للتحريك"
            } else if (reorderEnabled) {
                "لمسة للإخفاء أو الإظهار · اضغط مطولًا واسحب لتغيير الترتيب"
            } else {
                "لمسة للإخفاء أو الإظهار"
            }
            Text(
                text = touchText,
                color = v6.label,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = (unit * 0.4f).dp),
            )
        }
    }
}
