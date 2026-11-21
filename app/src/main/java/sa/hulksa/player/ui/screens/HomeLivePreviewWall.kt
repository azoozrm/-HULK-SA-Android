package sa.hulksa.player.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import sa.hulksa.player.R
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.ui.theme.LocalHulkColors

/**
 * Home Live Preview Wall policy.
 *
 * The wall is silent by design: only the focused tile decodes one preview stream and the preview
 * is released as soon as the row is left or Home itself goes away. Mobile devices only preview
 * on an unmetered link so browsing Home never spends the viewer's mobile data.
 */
internal fun homeLivePreviewAllowed(isTv: Boolean, metered: Boolean): Boolean = isTv || !metered

internal fun homeLivePreviewChannels(
    channels: List<ContentItem>,
    limit: Int = 12,
): List<ContentItem> = channels.asSequence()
    .filter { it.type == ContentType.LIVE && it.name.isNotBlank() }
    .distinctBy { it.id }
    .take(limit.coerceAtLeast(0))
    .toList()

/** True only when the active network reports itself as metered (mobile data / tethering). */
@Composable
internal fun rememberMeteredNetworkState(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val capabilities = manager?.getNetworkCapabilities(manager.activeNetwork)
        when {
            capabilities == null -> false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) -> false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> false
            else -> true
        }
    }
}

/**
 * One wall tile. The preview surface only exists for the active tile, so a single decoder is
 * attached at any moment and sliding the row never leaves a background stream running.
 */
@OptIn(UnstableApi::class)
@Composable
internal fun LivePreviewWallCard(
    item: ContentItem,
    width: Dp,
    isFavorite: Boolean,
    player: ExoPlayer?,
    active: Boolean,
    hasSources: Boolean,
    onFocus: () -> Unit,
    onFocusLost: () -> Unit,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val showPlayer = active && player != null && hasSources
    Column(
        modifier = modifier
            .width(width)
            .clip(shape)
            .background(Color(0xFF10110C))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) colors.goldBright else Color.White.copy(alpha = .10f),
                shape = shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocus() else onFocusLost()
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onToggleFavorite,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            contentAlignment = Alignment.Center,
        ) {
            if (showPlayer) {
                AndroidView(
                    factory = { context ->
                        val parent = android.widget.FrameLayout(context)
                        (LayoutInflater.from(context)
                            .inflate(R.layout.view_live_preview, parent, false) as PlayerView).apply {
                            this.player = player
                        }
                    },
                    update = { view -> view.player = player },
                    onRelease = { view -> view.player = null },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (!item.posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.posterUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                )
            } else {
                Text(
                    text = item.name.take(2),
                    color = colors.textMuted,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD3262E))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text("مباشر", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            if (isFavorite) {
                Text(
                    text = "★",
                    color = colors.goldBright,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = item.name,
                color = colors.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (showPlayer) "معاينة" else "تشغيل",
                color = if (focused) colors.goldBright else colors.textMuted,
                fontSize = 9.sp,
            )
        }
    }
}
