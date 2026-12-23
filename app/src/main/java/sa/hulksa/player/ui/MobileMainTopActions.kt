package sa.hulksa.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import sa.hulksa.player.MainDestination
import sa.hulksa.player.ui.components.FocusButton
import sa.hulksa.player.ui.screens.NotificationBellButton
import sa.hulksa.player.ui.screens.RoundAction
import sa.hulksa.player.ui.screens.homeHeaderActionTouchSizeDp
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.LocalHulkV6Fonts

/**
 * Natural width of the compact phone Home header group: five unchanged 48dp touch containers with
 * no extra gap (the smaller circles already leave their own visual gaps inside the containers).
 */
internal val MOBILE_INLINE_TOP_ACTIONS_WIDTH = homeHeaderActionTouchSizeDp().dp * 5

/**
 * Single-row fit decision for the phone Home header. The widest real title/subtitle line plus the
 * natural-width action group must fit the measured header content width; otherwise the caller
 * reflows inside the header instead of letting the group cover the title or the hero artwork.
 */
internal fun mobileInlineTopActionsFitSingleRow(
    titleWidth: Dp,
    subtitleWidth: Dp,
    availableWidth: Dp,
): Boolean =
    maxOf(titleWidth, subtitleWidth) + MOBILE_INLINE_TOP_ACTIONS_WIDTH <= availableWidth

/**
 * Natural-width compact five-action group for the original Home header slot: the group sits
 * directly beside the title area with the same physical right-to-left order
 * البحث، المفضلة، تغيير المستخدم، الإشعارات، تحديث المحتوى; Notifications and Refresh remain the
 * physical-left end. Uses the existing action atoms with the opt-in compact presentation. The
 * group is Home-only and scrolls with the original Home header/hero; no shared non-Home toolbar.
 */
@Composable
internal fun MobileInlineTopActions(
    selected: MainDestination,
    unreadNotificationCount: Int,
    refreshing: Boolean,
    onOpenSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onSwitchProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    onActionFocused: (() -> Unit)? = null,
    notificationBellModifier: Modifier = Modifier,
    onOpenDownloads: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    downloadsEnabled: Boolean = false,
) {
    val v6 = LocalHulkV6Colors.current
    val fonts = LocalHulkV6Fonts.current
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundAction(
            icon = Icons.Rounded.Search,
            description = "البحث",
            onClick = onOpenSearch,
            selected = selected == MainDestination.SEARCH,
            compact = true,
            onFocused = onActionFocused,
        )
        RoundAction(
            icon = Icons.Rounded.Favorite,
            description = "المفضلة",
            onClick = onOpenFavorites,
            selected = selected == MainDestination.FAVORITES,
            compact = true,
            onFocused = onActionFocused,
        )
        RoundAction(
            icon = Icons.Rounded.Person,
            description = "تغيير المستخدم",
            onClick = onSwitchProfile,
            compact = true,
            onFocused = onActionFocused,
        )
        NotificationBellButton(
            unreadCount = unreadNotificationCount,
            isTv = false,
            onClick = onOpenNotifications,
            modifier = notificationBellModifier,
            compact = true,
            onFocused = onActionFocused,
        )
        RoundAction(
            icon = Icons.Rounded.Refresh,
            description = "تحديث المحتوى",
            onClick = onRefresh,
            loading = refreshing,
            compact = true,
            onFocused = onActionFocused,
        )
        if (onOpenDownloads != null || onOpenSettings != null) {
            RoundAction(
                icon = Icons.Rounded.MoreVert,
                description = "المزيد",
                onClick = { menuOpen = true },
                compact = true,
                onFocused = onActionFocused,
            )
        }
    }
    if (menuOpen) {
        Dialog(
            onDismissRequest = { menuOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(v6.sheet)
                        .border(1.dp, v6.rule, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "المزيد",
                        color = v6.label,
                        fontFamily = fonts?.alexandria,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (downloadsEnabled && onOpenDownloads != null) {
                        FocusButton(
                            text = "التنزيلات",
                            onClick = {
                                menuOpen = false
                                onOpenDownloads()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            primary = false,
                            compact = true,
                            v6Style = true,
                        )
                    }
                    if (onOpenSettings != null) {
                        FocusButton(
                            text = "الاعدادات",
                            onClick = {
                                menuOpen = false
                                onOpenSettings()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            primary = false,
                            compact = true,
                            v6Style = true,
                        )
                    }
                    FocusButton(
                        text = "اغلاق",
                        onClick = { menuOpen = false },
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                        v6Style = true,
                    )
                }
            }
        }
    }
}
