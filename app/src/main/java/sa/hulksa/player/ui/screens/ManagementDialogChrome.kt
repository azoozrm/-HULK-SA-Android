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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.NeoNeutralSurfaces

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
    val colors = LocalHulkColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("management-dialog-header")
            .padding(bottom = 14.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 44.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The approved reference places the management glyph physically LEFT of the title.
            // Pin the inner order so the inherited RTL layout direction cannot mirror it.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = colors.goldBright,
                        modifier = Modifier
                            .size(20.dp)
                            .testTag("management-header-icon"),
                    )
                    Text(
                        text = title,
                        color = colors.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        ManagementCloseButton(
            description = closeDescription,
            onClick = onClose,
            focusRequester = closeFocusRequester,
            modifier = Modifier.align(AbsoluteAlignment.CenterLeft),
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
    val colors = LocalHulkColors.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(shape)
            .background(NeoNeutralSurfaces.control)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) colors.goldBright else NeoNeutralSurfaces.stroke,
                shape = shape,
            )
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = description,
            tint = if (focused) colors.goldBright else colors.text,
            modifier = Modifier.size(18.dp),
        )
    }
}

private data class ManagementHint(
    /** Remote key or touch word shown as the key indicator, or null when the back glyph is drawn. */
    val key: String?,
    val label: String,
    /** Optional qualifier between the key and the label, e.g. the browser's `مطولا`. */
    val qualifier: String? = null,
    val backIcon: Boolean = false,
)

/**
 * Fixed contextual bar of the four management dialogs. TV hints follow the physical RIGHT-to-LEFT
 * order of the owner reference; phone hints describe the touch gestures instead of remote keys.
 * Hints are passive: they add no focus stop and never scroll with the list.
 *
 * R03/R04 presentation is the shared [RemoteHintStrip], the same component the Live channel browser
 * uses: one integrated line of light 10sp tokens under a hairline, no chips, BACK drawn with the
 * app's back glyph facing physically right. Meaning, wording, physical order and behaviour are
 * unchanged.
 */
@Composable
internal fun ManagementHintBar(
    isTv: Boolean,
    moving: Boolean,
    reorderEnabled: Boolean,
) {
    val hints = when {
        isTv && moving -> listOf(
            ManagementHint("OK", "حفظ"),
            ManagementHint("↑ ↓", "تحريك"),
            ManagementHint(null, "الغاء", backIcon = true),
        )
        isTv -> buildList {
            add(ManagementHint("OK", "اظهار / اخفاء"))
            if (reorderEnabled) add(ManagementHint("OK", "ترتيب", qualifier = "مطولا"))
            add(ManagementHint(null, "حفظ وخروج", backIcon = true))
        }
        moving -> listOf(
            ManagementHint("اسحب", "تحريك"),
            ManagementHint("افلت", "حفظ"),
        )
        else -> buildList {
            add(ManagementHint("اضغط", "اظهار / اخفاء"))
            if (reorderEnabled) add(ManagementHint("اضغط", "ترتيب", qualifier = "مطولا"))
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(NeoNeutralSurfaces.stroke),
        )
        Spacer(Modifier.height(9.dp))
        RemoteHintStrip(
            items = hints.map { hint ->
                RemoteHintItem(
                    key = hint.key,
                    label = hint.label,
                    qualifier = hint.qualifier,
                    backIcon = hint.backIcon,
                )
            },
        )
    }
}
