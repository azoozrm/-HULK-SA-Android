package sa.hulksa.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import sa.hulksa.player.data.BareDurationUnit
import sa.hulksa.player.data.HomeHeroMetadataStore
import sa.hulksa.player.data.SeriesCardMetadataStore
import sa.hulksa.player.data.formatVodDurationMinutes
import sa.hulksa.player.data.parseVodDurationTextMs
import sa.hulksa.player.hulkPerfLog
import sa.hulksa.player.model.ContentDetails
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.Episode
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.model.OfflineDownload
import sa.hulksa.player.model.OfflineStatus
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.components.BrandLogo
import sa.hulksa.player.ui.components.MoviesCatalogBoxedCard
import sa.hulksa.player.ui.components.PhysicalLeftProgressFill
import sa.hulksa.player.ui.components.SeriesCatalogBoxedCard
import sa.hulksa.player.ui.components.movieRecentElapsedText
import sa.hulksa.player.ui.components.movieRecentTotalText
import sa.hulksa.player.ui.components.v6FocusEdge
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6DisplayTitle
import sa.hulksa.player.ui.theme.v6SurfaceColors
import java.util.Locale

private const val DETAILS_TV_POLISH_FOCUS_DELAY_MS = 110L

private val DETAILS_TV_PANEL = Color(0xFF0F0F0F)
private val DETAILS_TV_TEXT = Color(0xFFFAF5E7)
private val DETAILS_TV_LABEL = Color(0xFFDFDACE)
private val DETAILS_TV_SECONDARY = Color(0xFFC0BAAE)
private val DETAILS_TV_BODY = Color(0xFFE0DACE)
private val DETAILS_TV_META = Color(0xFFEFEADA)
private val DETAILS_TV_GOLD = Color(0xFFE6C352)
private val DETAILS_TV_SURFACE = Color(0x0EFFFFFF)
private val DETAILS_TV_RULE = Color(0x17FFFFFF)

private data class DetailsTvMovieTechnical(
    val quality: String? = null,
    val durationMs: Long? = null,
)

private data class DetailsTvLazyFocusRequest(
    val sourceItemKey: String,
    val targetItemKey: String,
    val targetRequester: FocusRequester,
    val token: Int = 0,
)

/**
 * One Series season/row focus handoff in the polished TV route. The target is identified by its
 * page slot and structural row offset, and its absolute page index is resolved from the current
 * layout when the handoff executes, so an error notice insertion/removal or a removed row can never
 * focus the wrong item. The token ties the request to the direction/selection generation that
 * created it; a newer command invalidates it before it can focus.
 */
private data class DetailsTvSeasonFocusRequest(
    val targetSeasonIndex: Int?,
    val targetItemKey: String,
    val targetSlot: SeriesLazyTargetSlot,
    val targetRowIndex: Int,
    val targetRequester: FocusRequester,
    val token: Int,
)

private data class DetailsTvFact(val label: String, val value: String)


@Composable
private fun DetailsTvBackButton(
    requester: FocusRequester,
    downRequester: FocusRequester,
    remDp: Float,
    onFocused: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Box(
        modifier = modifier
            .size((remDp * 2.95f).dp)
            .clip(shape)
            .background(DETAILS_TV_SURFACE)
            .border(1.dp, DETAILS_TV_RULE, shape)
            .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = true)
            .focusRequester(requester)
            .focusProperties {
                up = FocusRequester.Cancel
                down = downRequester
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .semantics(mergeDescendants = true) { contentDescription = "رجوع" }
            .clickable(role = Role.Button, onClick = onBack),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            tint = DETAILS_TV_LABEL,
            modifier = Modifier.size((remDp * 1.47f).dp),
        )
    }
}

@Composable
private fun DetailsTvPrimaryButton(
    text: String,
    onClick: () -> Unit,
    requester: FocusRequester,
    remDp: Float,
    upRequester: FocusRequester?,
    downRequester: FocusRequester?,
    leftRequester: FocusRequester?,
    rightRequester: FocusRequester?,
    onFocused: () -> Unit,
    onPlaced: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Row(
        modifier = modifier
            .heightIn(min = (remDp * 3.38f).dp)
            .clip(shape)
            .background(DETAILS_TV_GOLD)
            .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = true)
            .focusRequester(requester)
            .focusProperties {
                up = upRequester ?: FocusRequester.Cancel
                down = downRequester ?: FocusRequester.Cancel
                left = leftRequester ?: FocusRequester.Cancel
                right = rightRequester ?: FocusRequester.Cancel
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .onPlaced { onPlaced() }
            .semantics(mergeDescendants = true) { contentDescription = text }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = (remDp * 1.82f).dp,
                vertical = (remDp * .64f).dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((remDp * .65f).dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = Color(0xFF161307),
            modifier = Modifier.size((remDp * 1.23f).dp),
        )
        Text(
            text = text,
            color = Color(0xFF161307),
            fontSize = (remDp * 1.08f).sp,
            lineHeight = (remDp * 1.70f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun DetailsTvCircleAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    requester: FocusRequester,
    remDp: Float,
    modifier: Modifier = Modifier,
    unitRem: Float = 3.38f,
    iconRem: Float = 1.47f,
    enabled: Boolean = true,
    accent: Boolean = false,
    progress: Float? = null,
    upRequester: FocusRequester? = null,
    downRequester: FocusRequester? = null,
    leftRequester: FocusRequester? = null,
    rightRequester: FocusRequester? = null,
    onFocused: (() -> Unit)? = null,
    onPreviewKeyEvent: ((KeyEvent) -> Boolean)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    val sizeDp = remDp * unitRem
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(shape)
            .background(if (enabled) DETAILS_TV_SURFACE else DETAILS_TV_SURFACE.copy(alpha = .45f))
            .border(
                width = if (focused) 0.dp else 1.dp,
                color = if (focused) Color.Transparent else DETAILS_TV_RULE,
                shape = shape,
            )
            .v6FocusEdge(shape, focused && enabled, unitDp = unit, isTelevision = true)
            .focusRequester(requester)
            .focusProperties {
                up = upRequester ?: FocusRequester.Cancel
                down = downRequester ?: FocusRequester.Cancel
                left = leftRequester ?: FocusRequester.Cancel
                right = rightRequester ?: FocusRequester.Cancel
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .then(
                if (onPreviewKeyEvent != null) Modifier.onPreviewKeyEvent(onPreviewKeyEvent) else Modifier,
            )
            .semantics(mergeDescendants = true) { contentDescription = description }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = when {
                !enabled -> DETAILS_TV_SECONDARY.copy(alpha = .5f)
                accent -> DETAILS_TV_GOLD
                else -> DETAILS_TV_LABEL
            },
            modifier = Modifier.size((remDp * iconRem).dp),
        )
        if (progress != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = (remDp * .28f).dp)
                    .width((sizeDp * .5f).dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = .18f)),
            ) {
                PhysicalLeftProgressFill(
                    fraction = progress.coerceIn(0f, 1f),
                    color = DETAILS_TV_GOLD,
                )
            }
        }
    }
}

@Composable
private fun DetailsTvArtwork(
    backdrop: String?,
    title: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .fillMaxWidth(V6_DETAILS_ARTWORK_FRACTION)
            .background(LocalHulkV6Colors.current.underlay),
    ) {
        if (!backdrop.isNullOrBlank()) {
            AsyncImage(
                model = backdrop,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            BrandLogo(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(190.dp)
                    .graphicsLayer { alpha = .20f },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        .64f to Color.Transparent,
                        1f to DETAILS_TV_PANEL,
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        .55f to Color.Transparent,
                        1f to Color(0xFF090909).copy(alpha = .50f),
                    ),
                ),
        )
    }
}

@Composable
private fun DetailsTvTitle(
    displayTitle: String,
    remDp: Float,
) {
    val long = detailsTvLongTitle(displayTitle)
    val fontSize = remDp * if (long) 2.43f else 3.7f
    val lineHeight = fontSize * if (long) 1.6f else 1.5f
    Text(
        text = v6BidiIsolate(displayTitle),
        color = DETAILS_TV_TEXT,
        fontSize = fontSize.sp,
        lineHeight = lineHeight.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Start,
        softWrap = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = (remDp * if (long) .70f else .32f).dp,
                bottom = (remDp * if (long) 1.12f else .75f).dp,
            ),
    )
}

@Composable
private fun DetailsTvMetaDot(remDp: Float) {
    Box(
        Modifier
            .size((remDp * .25f).dp)
            .background(Color.White.copy(alpha = .47f), CircleShape),
    )
}

@Composable
private fun DetailsTvMetaText(
    text: String,
    remDp: Float,
) {
    Text(
        text = v6BidiIsolate(text),
        color = DETAILS_TV_META,
        fontSize = (remDp * .97f).sp,
        lineHeight = (remDp * .97f * 1.65f).sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        softWrap = false,
    )
}

@Composable
private fun DetailsTvMetaRow(
    rating: String?,
    year: String?,
    infoText: String?,
    quality: String?,
    remDp: Float,
) {
    val cleanRating = rating?.trim()?.takeIf(String::isNotBlank)
    val cleanYear = year?.trim()?.takeIf(String::isNotBlank)
    val cleanInfo = infoText?.trim()?.takeIf(String::isNotBlank)
    val cleanQuality = quality?.trim()?.takeIf(String::isNotBlank)
    if (cleanRating == null && cleanYear == null && cleanInfo == null && cleanQuality == null) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((remDp * .77f).dp),
    ) {
        if (cleanRating != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((remDp * .2f).dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = DETAILS_TV_GOLD,
                    modifier = Modifier.size((remDp * 1.03f).dp),
                )
                DetailsTvMetaText(cleanRating, remDp)
            }
        }
        if (cleanYear != null) {
            if (cleanRating != null) DetailsTvMetaDot(remDp)
            DetailsTvMetaText(cleanYear, remDp)
        }
        if (cleanInfo != null) {
            if (cleanRating != null || cleanYear != null) DetailsTvMetaDot(remDp)
            DetailsTvMetaText(cleanInfo, remDp)
        }
        if (cleanQuality != null) {
            val shape = RoundedCornerShape((remDp * .32f).dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(DETAILS_TV_SURFACE)
                    .border(1.dp, Color.White.copy(alpha = .40f), shape)
                    .padding(
                        horizontal = (remDp * .39f).dp,
                        vertical = (remDp * .06f).dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = cleanQuality,
                    color = DETAILS_TV_TEXT,
                    fontSize = (remDp * .78f).sp,
                    lineHeight = (remDp * .78f * 1.45f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun DetailsTvResumeStrip(
    progress: Float,
    positionMs: Long,
    remDp: Float,
    season: Int? = null,
    episodeNumber: Int? = null,
    modifier: Modifier = Modifier,
) {
    val time = detailsTvResumeTimeLabel(positionMs)
    val prefix = if (season != null && episodeNumber != null) {
        "الموسم $season · الحلقة $episodeNumber · "
    } else {
        ""
    }
    Column(
        modifier = modifier
            .widthIn(max = (remDp * 21f).dp)
            .fillMaxWidth(),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = (remDp * .5f).dp)
                .height((remDp * .25f).dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0x36FFFFFF)),
        ) {
            PhysicalLeftProgressFill(
                fraction = progress.coerceIn(0f, 1f),
                color = DETAILS_TV_GOLD,
            )
        }
        Text(
            text = prefix + "توقفت عند " + v6BidiIsolate(time),
            color = DETAILS_TV_SECONDARY,
            fontSize = (remDp * .86f).sp,
            lineHeight = (remDp * .86f * 1.7f).sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DetailsTvTabsRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    requesters: List<FocusRequester>,
    upTarget: FocusRequester?,
    downTargets: List<FocusRequester?>,
    onSelectedTabScrollKey: ((KeyEvent) -> Boolean)?,
    remDp: Float,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = (remDp * .52f).dp),
        horizontalArrangement = Arrangement.spacedBy((remDp * .5f).dp),
        verticalArrangement = Arrangement.spacedBy((remDp * .35f).dp),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            var focused by remember(index) { mutableStateOf(false) }
            val shape = RoundedCornerShape((remDp * .65f).dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (focused) LocalHulkV6Colors.current.focusFill else Color.Transparent)
                    .v6FocusEdge(
                        shape = shape,
                        visible = focused,
                        unitDp = remDp,
                        isTelevision = true,
                    )
                    .focusRequester(requesters.getOrNull(index) ?: FocusRequester.Default)
                    .focusProperties {
                        up = upTarget ?: FocusRequester.Cancel
                        down = downTargets.getOrNull(index) ?: FocusRequester.Cancel
                    }
                    .onFocusChanged { focused = it.isFocused }
                    .then(
                        if (isSelected && onSelectedTabScrollKey != null) {
                            Modifier.onPreviewKeyEvent(onSelectedTabScrollKey)
                        } else {
                            Modifier
                        },
                    )
                    .semantics {
                        this.selected = isSelected
                        contentDescription = label
                    }
                    .clickable(role = Role.Tab, onClick = { onSelectIndex(index) })
                    .drawWithContent {
                        drawContent()
                        if (isSelected) {
                            val underline = 3.dp.toPx()
                            drawRect(
                                color = DETAILS_TV_GOLD,
                                topLeft = Offset(0f, size.height - underline),
                                size = Size(size.width, underline),
                            )
                        }
                    },
            ) {
                Text(
                    text = label,
                    color = if (isSelected) DETAILS_TV_GOLD else DETAILS_TV_SECONDARY,
                    fontSize = (remDp * 1f).sp,
                    lineHeight = (remDp * 1.6f).sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(
                        start = (remDp * .57f).dp,
                        end = (remDp * .57f).dp,
                        top = (remDp * .62f).dp,
                        bottom = (remDp * .75f).dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DetailsTvSynopsis(
    plot: String?,
    remDp: Float,
    emptyMessage: String,
) {
    if (plot.isNullOrBlank()) {
        MovieDetailsEmptyTabMessage(emptyMessage, isTv = true)
        return
    }
    Text(
        text = plot,
        color = DETAILS_TV_BODY,
        fontSize = (remDp * 1.16f).sp,
        lineHeight = (remDp * 1.16f * 1.95f).sp,
        fontWeight = FontWeight.Normal,
        textAlign = TextAlign.Start,
        softWrap = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = (remDp * .6f).dp),
    )
}

@Composable
private fun DetailsTvFactsGrid(
    cells: List<DetailsTvFact>,
    remDp: Float,
    emptyMessage: String,
) {
    if (cells.isEmpty()) {
        MovieDetailsEmptyTabMessage(emptyMessage, isTv = true)
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = (remDp * 1f).dp),
    ) {
        cells.chunked(2).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) {
                Spacer(Modifier.height((remDp * .12f).dp))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = (remDp * 3.7f).dp),
                horizontalArrangement = Arrangement.spacedBy((remDp * 1.2f).dp),
                verticalAlignment = Alignment.Top,
            ) {
                row.forEach { fact ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .drawBehind {
                                drawLine(
                                    color = DETAILS_TV_RULE,
                                    start = androidx.compose.ui.geometry.Offset(0f, size.height),
                                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx(),
                                )
                            }
                            .padding(
                                horizontal = (remDp * .41f).dp,
                                vertical = (remDp * .87f).dp,
                            ),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = fact.label,
                            color = DETAILS_TV_SECONDARY,
                            fontSize = (remDp * .86f).sp,
                            lineHeight = (remDp * .86f * 1.7f).sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height((remDp * .1f).dp))
                        Text(
                            text = fact.value,
                            color = DETAILS_TV_TEXT,
                            fontSize = (remDp * 1.13f).sp,
                            lineHeight = (remDp * 1.13f * 1.55f).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            softWrap = true,
                        )
                    }
                }
                repeat(2 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DetailsTvSeasonPill(
    label: String,
    selected: Boolean,
    requester: FocusRequester,
    remDp: Float,
    rightRequester: FocusRequester?,
    leftRequester: FocusRequester?,
    onPreviewKeyEvent: (KeyEvent) -> Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Box(
        modifier = Modifier
            .heightIn(min = (remDp * 2.32f).dp)
            .clip(shape)
            .background(if (selected) Color(0x1DE6C352) else DETAILS_TV_SURFACE)
            .border(1.dp, DETAILS_TV_RULE, shape)
            .v6FocusEdge(shape, focused, unitDp = unit, isTelevision = true)
            .focusRequester(requester)
            .focusProperties {
                up = FocusRequester.Cancel
                down = FocusRequester.Cancel
                left = leftRequester ?: FocusRequester.Cancel
                right = rightRequester ?: FocusRequester.Cancel
            }
            .onFocusChanged { focused = it.isFocused }
            .onPreviewKeyEvent(onPreviewKeyEvent)
            .semantics {
                this.selected = selected
                contentDescription = label
            }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = (remDp * 1f).dp,
                vertical = (remDp * .58f).dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) DETAILS_TV_GOLD else DETAILS_TV_TEXT,
            fontSize = (remDp * .95f).sp,
            lineHeight = (remDp * .95f * 1.7f).sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun MovieDetailsProPolishedScreen(
    item: ContentItem,
    details: ContentDetails?,
    isLoading: Boolean,
    errorMessage: String?,
    isTv: Boolean,
    isFavorite: Boolean,
    download: OfflineDownload?,
    historyEntry: HistoryEntry?,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    if (!isTv) {
        MovieDetailsProScreen(
            item = item,
            details = details,
            isLoading = isLoading,
            errorMessage = errorMessage,
            isTv = false,
            isFavorite = isFavorite,
            download = download,
            historyEntry = historyEntry,
            relatedItems = relatedItems,
            isRelatedFavorite = isRelatedFavorite,
            onBack = onBack,
            onPlay = onPlay,
            onDownload = onDownload,
            onCancelDownload = onCancelDownload,
            onToggleFavorite = onToggleFavorite,
            onToggleRelatedFavorite = onToggleRelatedFavorite,
            onOpenRelated = onOpenRelated,
            onRetryDetails = onRetryDetails,
        )
        return
    }

    MovieDetailsProTvPolished(
        item = item,
        details = details,
        isLoading = isLoading,
        errorMessage = errorMessage,
        isFavorite = isFavorite,
        download = download,
        historyEntry = historyEntry,
        relatedItems = relatedItems,
        isRelatedFavorite = isRelatedFavorite,
        onBack = onBack,
        onPlay = onPlay,
        onDownload = onDownload,
        onCancelDownload = onCancelDownload,
        onToggleFavorite = onToggleFavorite,
        onToggleRelatedFavorite = onToggleRelatedFavorite,
        onOpenRelated = onOpenRelated,
        onRetryDetails = onRetryDetails,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovieDetailsProTvPolished(
    item: ContentItem,
    details: ContentDetails?,
    isLoading: Boolean,
    errorMessage: String?,
    isFavorite: Boolean,
    download: OfflineDownload?,
    historyEntry: HistoryEntry?,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val context = LocalContext.current
    val movieMetadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val movieMetadataOwner = movieMetadataStore.currentOwner()
    val backdrop = details?.backdropUrl ?: item.backdropUrl ?: item.posterUrl
    val technical = remember(item.id, movieMetadataOwner) {
        val cached = movieMetadataStore.cached(movieMetadataOwner, ContentType.MOVIE, item.id)
        DetailsTvMovieTechnical(cached.quality, cached.durationMs)
    }
    val progress = movieResumeProgress(
        positionMs = historyEntry?.positionMs ?: 0L,
        durationMs = historyEntry?.durationMs ?: 0L,
    )
    val detailsErrorRetryRequester = remember(item.id) { FocusRequester() }
    var detailsErrorRetryFocused by remember(item.id) { mutableStateOf(false) }
    val detailsNetworkUsable by rememberUsableNetworkState()
    val detailsOffline = errorMessage != null && !detailsNetworkUsable
    val detailsErrorCopy = moviesDetailsErrorCopy(
        offline = detailsOffline,
        serverMessage = errorMessage,
    )
    val playRequester = remember(item.id) { FocusRequester() }
    var watchActionPlaced by remember(item.id) { mutableStateOf(false) }
    var initialFocusPending by remember(item.id) { mutableStateOf(true) }
    LaunchedEffect(item.id) {
        hulkPerfLog { "detailsScreen type=MOVIE id=${item.id} composed" }
    }
    val favoriteRequester = remember(item.id) { FocusRequester() }
    val downloadRequester = remember(item.id) { FocusRequester() }
    val backRequester = remember(item.id) { FocusRequester() }
    val relatedKeys = relatedItems.map { "${it.type}:${it.id}" }
    val relatedRequesters = remember(relatedKeys) { List(relatedItems.size) { FocusRequester() } }
    val tabRequesters = remember(item.id) { MovieDetailsTab.entries.associateWith { FocusRequester() } }
    var selectedTab by rememberSaveable(item.id) { mutableStateOf(MovieDetailsTab.STORY) }
    var heroReturnRequester by remember(item.id) { mutableStateOf(playRequester) }
    val pageListState = rememberLazyListState()
    val pageScrollScope = rememberCoroutineScope()
    var pageScrollJob by remember(item.id) { mutableStateOf<Job?>(null) }
    val selectTab: (MovieDetailsTab) -> Unit = { tab ->
        initialFocusPending = false
        selectedTab = tab
    }
    LaunchedEffect(errorMessage) {
        if (errorMessage == null && detailsErrorRetryFocused) {
            // Notice removal while its Retry is focused restores the selected tab.
            withFrameNanos { }
            runCatching { tabRequesters.getValue(selectedTab).requestFocus() }
        }
    }
    // Usable D-pad reading path for overflowing Story/Information panels: the selected tab keeps
    // focus and steps the parent page, so long content stays reachable without field-by-field
    // focus stops or a second vertical scroller. Related keeps its existing card route.
    val handleSelectedTabScrollKey: (KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            val layout = pageListState.layoutInfo
            val viewportHeight = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val step = (viewportHeight * 3 / 4).coerceAtLeast(1)
            when (event.key) {
                Key.DirectionDown -> {
                    if (selectedTab == MovieDetailsTab.RELATED) {
                        false
                    } else {
                        val sectionKey = movieDetailsSectionItemKey(selectedTab, tvPolished = true)
                        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
                        if (
                            movieDetailsPanelNeedsMoreScroll(
                                sectionPresent = section != null,
                                sectionBottom = section?.let { it.offset + it.size } ?: 0,
                                viewportEnd = layout.viewportEndOffset,
                            )
                        ) {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                pageListState.scrollBy(step.toFloat())
                            }
                            true
                        } else {
                            false
                        }
                    }
                }
                Key.DirectionUp -> {
                    if (
                        errorMessage == null &&
                        movieDetailsTabUpHandsOffToWatchAction(selectedTab)
                    ) {
                        // One reveal/focus transition: the two informational tabs hand the first
                        // UP to the primary watch action. The existing parent scroll owner reveals
                        // the hero item first, obsolete reveal work is cancelled and focus is
                        // requested only once the watch target is laid out.
                        pageScrollJob?.cancel()
                        pageScrollJob = pageScrollScope.launch {
                            if (pageListState.layoutInfo.visibleItemsInfo.none { it.index == 0 }) {
                                pageListState.scrollToItem(0)
                                snapshotFlow {
                                    pageListState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
                                }.first { it }
                                withFrameNanos { }
                            }
                            runCatching { playRequester.requestFocus() }
                        }
                        true
                    } else {
                        val atPageTop = pageListState.firstVisibleItemIndex == 0 &&
                            pageListState.firstVisibleItemScrollOffset == 0
                        if (atPageTop) {
                            false
                        } else {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                pageListState.scrollBy(-step.toFloat())
                            }
                            true
                        }
                    }
                }
                else -> false
            }
        }
    }

    var showDownloadPanel by remember(item.id) { mutableStateOf(false) }
    var restoreDownloadFocus by remember(item.id) { mutableStateOf(false) }
    val closeDownloadPanel: () -> Unit = {
        showDownloadPanel = false
        restoreDownloadFocus = true
    }
    // Stale panel content (job removed or completed) dismisses without leaving an orphan window.
    LaunchedEffect(download?.downloadId, download?.status, item.id) {
        if (showDownloadPanel && (download == null || download.status == OfflineStatus.COMPLETED)) {
            showDownloadPanel = false
            restoreDownloadFocus = true
        }
    }
    // Panel dismissal/actions return focus to the same permanent download control; if the control
    // became disabled (completed), fall back to the adjacent favorite action instead of losing it.
    LaunchedEffect(showDownloadPanel) {
        if (!showDownloadPanel && restoreDownloadFocus) {
            withFrameNanos { }
            val restored = runCatching { downloadRequester.requestFocus() }.getOrDefault(false)
            if (!restored) {
                runCatching { favoriteRequester.requestFocus() }
            }
            restoreDownloadFocus = false
        }
    }

    LaunchedEffect(initialFocusPending, watchActionPlaced, item.id, errorMessage) {
        val action = detailsInitialFocusAction(
            isSeries = false,
            targetEpisodePresent = false,
            playActionAttached = watchActionPlaced,
            currentEpisodePresent = true,
            initialFocusPending = initialFocusPending,
            errorPresent = errorMessage != null,
        )
        if (action != DetailsInitialFocusAction.REQUEST_PLAY) {
            // A blocking error owns the screen. Once the owner moves to its Retry/other action,
            // a later error clear must not re-grant the primary action over that deliberate focus.
            if (errorMessage != null) initialFocusPending = false
            return@LaunchedEffect
        }
        withFrameNanos { }
        if (!initialFocusPending) return@LaunchedEffect
        val granted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
        var finalGranted = granted
        if (!granted) {
            withFrameNanos { }
            if (initialFocusPending) {
                finalGranted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
            }
        }
        hulkPerfLog { "detailsInitialFocus type=MOVIE id=${item.id} granted=$finalGranted" }
        initialFocusPending = false
    }

    val rem = LocalV6AdaptiveMetrics.current.unitDp
    val displayTitle = v6DisplayTitle(item.name)
    val durationLabel = detailsTvDuration(
        technical.durationMs ?: detailsTvParseDurationMs(details?.duration),
    )
    val ratingLabel = detailsTvRating(item.rating)
    val yearLabel = item.year?.trim()?.takeIf(String::isNotBlank)
    val detailsErrorRetryRequesterLocal = detailsErrorRetryRequester
    val heroActionFocused: (FocusRequester) -> Unit = { requester ->
        heroReturnRequester = requester
        if (initialFocusPending && requester != playRequester) {
            initialFocusPending = false
        }
    }
    val tabsDown = if (errorMessage != null) detailsErrorRetryRequester else tabRequesters.getValue(selectedTab)
    val watchCaption = detailsTvPrimaryActionLabel(progress != null && historyEntry != null)
    val downloadTracked = download?.status in setOf(
        OfflineStatus.QUEUED,
        OfflineStatus.CHECKING,
        OfflineStatus.DOWNLOADING,
        OfflineStatus.PAUSED,
    )
    val downloadProgress = if (downloadTracked && download != null && download.totalBytes > 0L) {
        download.progress.coerceIn(0f, 1f)
    } else {
        null
    }
    Box(Modifier.fillMaxSize().background(DETAILS_TV_PANEL)) {
        DetailsTvArtwork(
            backdrop = backdrop,
            title = displayTitle,
            modifier = Modifier.align(AbsoluteAlignment.CenterLeft),
        )
        LazyColumn(
            state = pageListState,
            modifier = Modifier
                .align(AbsoluteAlignment.CenterRight)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_READING_FRACTION)
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            .08f to DETAILS_TV_PANEL,
                            1f to DETAILS_TV_PANEL,
                        ),
                    ),
                ),
            contentPadding = PaddingValues(
                start = (rem * 3.25f).dp,
                end = (rem * 3.25f).dp,
                top = (rem * 6.8f).dp,
                bottom = (rem * 3f).dp,
            ),
        ) {
            item(key = "movie_tv_polished_hero") {
                Column(Modifier.fillMaxWidth()) {
                    DetailsTvTitle(displayTitle = displayTitle, remDp = rem)
                    DetailsTvMetaRow(
                        rating = ratingLabel,
                        year = yearLabel,
                        infoText = durationLabel,
                        quality = technical.quality,
                        remDp = rem,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = (rem * 1.65f).dp, bottom = (rem * 1.65f).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((rem * .72f).dp),
                    ) {
                        DetailsTvPrimaryButton(
                            text = watchCaption,
                            onClick = onPlay,
                            requester = playRequester,
                            remDp = rem,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = favoriteRequester,
                            rightRequester = null,
                            onFocused = { heroActionFocused(playRequester) },
                            onPlaced = {
                                watchActionPlaced = true
                                hulkPerfLog { "detailsWatchPlaced type=MOVIE id=${item.id}" }
                            },
                        )
                        DetailsTvCircleAction(
                            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            description = if (isFavorite) "ازالة من المفضلة" else "اضافة الى المفضلة",
                            onClick = onToggleFavorite,
                            requester = favoriteRequester,
                            remDp = rem,
                            accent = isFavorite,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = downloadRequester,
                            rightRequester = playRequester,
                            onFocused = { heroActionFocused(favoriteRequester) },
                        )
                        DetailsTvCircleAction(
                            icon = movieDownloadActionIcon(download),
                            description = detailsTvMovieDownloadLabel(download),
                            onClick = {
                                if (download == null) onDownload() else showDownloadPanel = true
                            },
                            requester = downloadRequester,
                            remDp = rem,
                            enabled = download?.status != OfflineStatus.COMPLETED,
                            accent = download != null,
                            progress = downloadProgress,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = null,
                            rightRequester = favoriteRequester,
                            onFocused = { heroActionFocused(downloadRequester) },
                        )
                    }
                    if (progress != null && historyEntry != null) {
                        DetailsTvResumeStrip(
                            progress = progress,
                            positionMs = historyEntry.positionMs,
                            remDp = rem,
                        )
                    }
                    if (isLoading) {
                        sa.hulksa.player.ui.components.LoadingRing(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = (rem * .9f).dp),
                            label = "جاري تجهيز التفاصيل…",
                        )
                    }
                }
            }
            if (errorMessage != null) {
                item(key = "movie_tv_polished_error") {
                    MoviesErrorNotice(
                        title = detailsErrorCopy.title,
                        body = detailsErrorCopy.body,
                        onRetry = onRetryDetails,
                        isTv = true,
                        networkFailure = detailsOffline,
                        retryRequester = detailsErrorRetryRequesterLocal,
                        onRetryFocusChanged = { detailsErrorRetryFocused = it },
                        onRetryUp = {
                            runCatching { heroReturnRequester.requestFocus() }.getOrDefault(false)
                        },
                        onRetryDown = {
                            runCatching { tabRequesters.getValue(selectedTab).requestFocus() }.getOrDefault(false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = (rem * .7f).dp),
                    )
                }
            }
            item(key = "movie_tv_polished_tabs") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = (rem * 1.72f).dp, bottom = (rem * 1f).dp),
                ) {
                    DetailsTvTabsRow(
                        labels = MovieDetailsTab.entries.map(MovieDetailsTab::label),
                        selectedIndex = selectedTab.ordinal,
                        onSelectIndex = { selectTab(MovieDetailsTab.entries[it]) },
                        requesters = MovieDetailsTab.entries.map { tabRequesters.getValue(it) },
                        upTarget = if (errorMessage != null) detailsErrorRetryRequester else heroReturnRequester,
                        downTargets = MovieDetailsTab.entries.map { tab ->
                            when (tab) {
                                MovieDetailsTab.RELATED -> relatedRequesters.firstOrNull()
                                else -> null
                            }
                        },
                        onSelectedTabScrollKey = handleSelectedTabScrollKey,
                        remDp = rem,
                    )
                }
            }
            when (selectedTab) {
                MovieDetailsTab.STORY -> item(key = "movie_tv_polished_story") {
                    DetailsTvSynopsis(
                        plot = details?.plot ?: item.plot,
                        remDp = rem,
                        emptyMessage = "لا يوجد وصف متاح لهذا الفلم",
                    )
                }
                MovieDetailsTab.INFORMATION -> item(key = "movie_tv_polished_information") {
                    DetailsTvFactsGrid(
                        cells = detailsTvMovieFacts(
                            item = item,
                            details = details,
                            durationLabel = durationLabel,
                            qualityLabel = technical.quality,
                            ratingLabel = ratingLabel,
                        ),
                        remDp = rem,
                        emptyMessage = "لا توجد معلومات متاحة لهذا الفلم",
                    )
                }
                MovieDetailsTab.RELATED -> item(key = "movie_tv_polished_related_tab") {
                    if (relatedItems.isEmpty()) {
                        MovieDetailsEmptyTabMessage("لا توجد افلام مشابهة متاحة", isTv = true)
                    } else {
                        DetailsTvRelatedMovies(
                            title = "",
                            showTitle = false,
                            items = relatedItems,
                            horizontalPaddingDp = 0,
                            requesters = relatedRequesters,
                            upRequester = tabRequesters.getValue(MovieDetailsTab.RELATED),
                            isFavorite = isRelatedFavorite,
                            onToggleFavorite = onToggleRelatedFavorite,
                            onOpen = onOpenRelated,
                            remDp = rem,
                        )
                    }
                }
            }
        }
        DetailsTvBackButton(
            requester = backRequester,
            downRequester = playRequester,
            remDp = rem,
            onFocused = { if (watchActionPlaced) initialFocusPending = false },
            onBack = onBack,
            modifier = Modifier
                .align(AbsoluteAlignment.TopRight)
                .padding(top = (rem * 2f).dp, start = (rem * 3.25f).dp),
        )
    }

    if (showDownloadPanel && download != null && download.status != OfflineStatus.COMPLETED) {
        MovieDownloadPanelDialog(
            download = download,
            isTv = true,
            onPauseResumeRetry = {
                onDownload()
                closeDownloadPanel()
            },
            onCancel = {
                onCancelDownload()
                closeDownloadPanel()
            },
            onDismiss = closeDownloadPanel,
        )
    }
}

@Composable
fun SeriesDetailsProPolishedScreen(
    series: ContentItem,
    details: ContentDetails?,
    episodes: List<Episode>,
    isLoading: Boolean,
    detailsFetchInFlight: Boolean,
    errorMessage: String?,
    isTv: Boolean,
    isFavorite: Boolean,
    notificationsEnabled: Boolean,
    notificationToggleAvailable: Boolean,
    targetEpisodeId: Int?,
    targetSeason: Int?,
    targetEpisodeNumber: Int?,
    downloads: List<OfflineDownload>,
    history: List<HistoryEntry>,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onDownload: (Episode) -> Unit,
    onCancelDownload: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    if (!isTv) {
        SeriesDetailsProScreen(
            series = series,
            details = details,
            episodes = episodes,
            isLoading = isLoading,
            errorMessage = errorMessage,
            isTv = false,
            isFavorite = isFavorite,
            notificationsEnabled = notificationsEnabled,
            notificationToggleAvailable = notificationToggleAvailable,
            targetEpisodeId = targetEpisodeId,
            targetSeason = targetSeason,
            targetEpisodeNumber = targetEpisodeNumber,
            downloads = downloads,
            history = history,
            relatedItems = relatedItems,
            isRelatedFavorite = isRelatedFavorite,
            onBack = onBack,
            onPlay = onPlay,
            onDownload = onDownload,
            onCancelDownload = onCancelDownload,
            onToggleFavorite = onToggleFavorite,
            onToggleNotifications = onToggleNotifications,
            onToggleRelatedFavorite = onToggleRelatedFavorite,
            onOpenRelated = onOpenRelated,
            onRetryDetails = onRetryDetails,
        )
        return
    }

    SeriesDetailsProTvPolished(
        series = series,
        details = details,
        episodes = episodes,
        isLoading = isLoading,
        detailsFetchInFlight = detailsFetchInFlight,
        errorMessage = errorMessage,
        isFavorite = isFavorite,
        notificationsEnabled = notificationsEnabled,
        notificationToggleAvailable = notificationToggleAvailable,
        targetEpisodeId = targetEpisodeId,
        targetSeason = targetSeason,
        targetEpisodeNumber = targetEpisodeNumber,
        downloads = downloads,
        history = history,
        relatedItems = relatedItems,
        isRelatedFavorite = isRelatedFavorite,
        onBack = onBack,
        onPlay = onPlay,
        onDownload = onDownload,
        onCancelDownload = onCancelDownload,
        onToggleFavorite = onToggleFavorite,
        onToggleNotifications = onToggleNotifications,
        onToggleRelatedFavorite = onToggleRelatedFavorite,
        onOpenRelated = onOpenRelated,
        onRetryDetails = onRetryDetails,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeriesDetailsProTvPolished(
    series: ContentItem,
    details: ContentDetails?,
    episodes: List<Episode>,
    isLoading: Boolean,
    detailsFetchInFlight: Boolean,
    errorMessage: String?,
    isFavorite: Boolean,
    notificationsEnabled: Boolean,
    notificationToggleAvailable: Boolean,
    targetEpisodeId: Int?,
    targetSeason: Int?,
    targetEpisodeNumber: Int?,
    downloads: List<OfflineDownload>,
    history: List<HistoryEntry>,
    relatedItems: List<ContentItem>,
    isRelatedFavorite: (ContentItem) -> Boolean,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onDownload: (Episode) -> Unit,
    onCancelDownload: (Episode) -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleNotifications: () -> Unit,
    onToggleRelatedFavorite: (ContentItem) -> Unit,
    onOpenRelated: (ContentItem) -> Unit,
    onRetryDetails: () -> Unit,
) {
    val colors = v6SurfaceColors()
    val context = LocalContext.current
    val metadataStore = remember(context) { SeriesCardMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    var technical by remember(series.id, metadataOwner) {
        mutableStateOf(metadataStore.cached(metadataOwner, series.id))
    }
    LaunchedEffect(
        series.id,
        metadataOwner,
        metadataStore,
        detailsFetchInFlight,
        errorMessage,
    ) {
        // Do not race seriesBundle with a second get_series_info request. The immediate shell sets
        // isLoading=false, so defer on the raw remote-details flag; metadata may enrich the header
        // afterwards from cache/network.
        if (detailsFetchInFlight || errorMessage != null) return@LaunchedEffect
        val owner = metadataOwner ?: return@LaunchedEffect
        val loaded = metadataStore.metadata(owner, series.id)
        metadataStore.publishIfCurrent(owner) { technical = loaded }
    }

    val ordered = remember(episodes) {
        episodes.sortedWith(compareBy(Episode::season, Episode::episodeNumber, Episode::id))
    }
    val seasons = remember(ordered) { ordered.map(Episode::season).filter { it > 0 }.distinct() }
    val historyByKey = remember(history) { history.associateBy(HistoryEntry::key) }
    val resumePair = remember(ordered, historyByKey) {
        ordered.mapNotNull { episode ->
            val entry = historyByKey["SERIES:${episode.id}"] ?: return@mapNotNull null
            val progress = entry.detailsTvWatchProgress() ?: return@mapNotNull null
            Triple(episode, entry, progress)
        }.maxByOrNull { it.second.updatedAtEpochMs }
    }
    val targetEpisode = remember(ordered, targetEpisodeId, targetSeason, targetEpisodeNumber) {
        if (targetEpisodeId != null) {
            ordered.firstOrNull { it.id == targetEpisodeId }
        } else {
            ordered.firstOrNull {
                targetSeason != null &&
                    targetEpisodeNumber != null &&
                    it.season == targetSeason &&
                    it.episodeNumber == targetEpisodeNumber
            }
        }
    }
    var selectedSeason by rememberSaveable(series.id, targetEpisodeId, targetSeason, targetEpisodeNumber) {
        mutableIntStateOf(
            targetEpisode?.season
                ?: targetSeason?.takeIf { it in seasons }
                ?: resumePair?.first?.season
                ?: seasons.firstOrNull()
                ?: 0,
        )
    }
    LaunchedEffect(targetEpisode?.id, targetSeason, seasons, resumePair?.first?.id) {
        selectedSeason = targetEpisode?.season
            ?: targetSeason?.takeIf { it in seasons }
            ?: resumePair?.first?.season
            ?: selectedSeason.takeIf { it in seasons }
            ?: seasons.firstOrNull()
            ?: 0
    }
    val visibleEpisodes = remember(ordered, selectedSeason) {
        if (selectedSeason == 0) ordered else ordered.filter { it.season == selectedSeason }
    }
    val completedCount = remember(ordered, historyByKey) {
        ordered.count { historyByKey["SERIES:${it.id}"]?.detailsTvCompleted() == true }
    }
    val currentEpisode = targetEpisode ?: resumePair?.first ?: ordered.firstOrNull()
    val backdrop = details?.backdropUrl ?: series.backdropUrl ?: series.posterUrl

    val backRequester = remember(series.id) { FocusRequester() }
    val playRequester = remember(series.id) { FocusRequester() }
    var watchActionPlaced by remember(series.id) { mutableStateOf(false) }
    var initialFocusPending by rememberSaveable(series.id) { mutableStateOf(true) }
    var downloadPanelEpisodeId by remember(series.id) { mutableStateOf<Int?>(null) }
    LaunchedEffect(series.id) {
        hulkPerfLog { "detailsScreen type=SERIES id=${series.id} composed" }
    }
    val favoriteRequester = remember(series.id) { FocusRequester() }
    val notificationRequester = remember(series.id) { FocusRequester() }
    val detailsErrorRetryRequester = remember(series.id) { FocusRequester() }
    var detailsErrorRetryFocused by remember(series.id) { mutableStateOf(false) }
    val focusRestoration = remember(series.id) { SeriesFocusRestorationOwner() }
    val detailsNetworkUsable by rememberUsableNetworkState()
    val detailsOffline = errorMessage != null && !detailsNetworkUsable
    val detailsErrorCopy = moviesDetailsErrorCopy(
        offline = detailsOffline,
        serverMessage = errorMessage,
        mediaLabel = "المسلسل",
    )
    var heroReturnRequester by remember(series.id) { mutableStateOf(playRequester) }
    val seasonRequesters = remember(series.id, seasons) { List(seasons.size) { FocusRequester() } }
    val episodeKeys = visibleEpisodes.map(Episode::id)
    val episodeCardRequesters = remember(series.id, selectedSeason, episodeKeys) {
        List(visibleEpisodes.size) { FocusRequester() }
    }
    val episodeActionRequesters = remember(series.id, selectedSeason, episodeKeys) {
        List(visibleEpisodes.size) { FocusRequester() }
    }
    val relatedKeys = relatedItems.map { "${it.type}:${it.id}" }
    val relatedRequesters = remember(series.id, relatedKeys) { List(relatedItems.size) { FocusRequester() } }
    val firstEpisodeRequester = episodeCardRequesters.firstOrNull()
    val tabRequesters = remember(series.id) {
        SeriesDetailsTab.entries.associateWith { FocusRequester() }
    }
    var selectedTab by rememberSaveable(series.id) {
        mutableStateOf(
            if (targetEpisode != null) SeriesDetailsTab.EPISODES else SeriesDetailsTab.STORY,
        )
    }
    // Hero actions hand DOWN to the selected details tab; the Episodes tab itself hands DOWN to
    // its season selector/episode grid.
    val heroDownTarget = tabRequesters.getValue(selectedTab)
    val listState = rememberLazyListState()
    val pageScrollScope = rememberCoroutineScope()
    var pageScrollJob by remember(series.id) { mutableStateOf<Job?>(null) }
    val selectTab: (SeriesDetailsTab) -> Unit = { tab ->
        initialFocusPending = false
        selectedTab = tab
        focusRestoration.invalidate()
    }
    var pendingLazyFocus by remember(series.id, selectedSeason) {
        mutableStateOf<DetailsTvLazyFocusRequest?>(null)
    }
    val seasonListState = rememberLazyListState()
    val seriesTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
    val currentErrorMessage by rememberUpdatedState(errorMessage)
    val selectedSeasonFocusIndex = seriesSelectedSeasonFocusIndex(selectedSeason, seasons)
    val selectedSeasonRequester = selectedSeasonFocusIndex?.let(seasonRequesters::getOrNull)
    val lazyFocusOwner = remember(series.id) { SeriesFocusRestorationOwner() }
    var pendingSeasonFocus by remember(series.id) {
        mutableStateOf<DetailsTvSeasonFocusRequest?>(null)
    }
    val lastEpisodeFocusBySeason = remember(series.id) { mutableMapOf<Int, Int>() }
    // Exact playback-return owner: survives the controlled player round-trip via the existing
    // series SaveableStateProvider; restored focus is consumed once and never steals later input.
    var returnEpisodeId by rememberSaveable(series.id) { mutableIntStateOf(-1) }
    var returnEpisodeFocusPending by rememberSaveable(series.id) { mutableStateOf(false) }

    fun cancelPendingLazyTransfer() {
        lazyFocusOwner.invalidate()
        pendingLazyFocus = null
        pendingSeasonFocus = null
    }

    fun beginLazyTransfer(request: DetailsTvLazyFocusRequest) {
        pendingSeasonFocus = null
        pendingLazyFocus = request.copy(token = lazyFocusOwner.begin())
    }

    fun beginSeasonFocusHandoff(): Boolean {
        val index = seriesSelectedSeasonFocusIndex(selectedSeason, seasons)
        val requester = index?.let(seasonRequesters::getOrNull)
        if (index == null || requester == null) {
            cancelPendingLazyTransfer()
            return false
        }
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = index,
            targetItemKey = "series_tv_polished_header",
            targetSlot = SeriesLazyTargetSlot.EPISODES_HEADER,
            targetRowIndex = 0,
            targetRequester = requester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun beginEpisodesTabHandoff() {
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_tabs",
            targetSlot = SeriesLazyTargetSlot.TABS,
            targetRowIndex = 0,
            targetRequester = tabRequesters.getValue(SeriesDetailsTab.EPISODES),
            token = lazyFocusOwner.begin(),
        )
    }

    fun beginEpisodeFocusHandoff(episodeIndex: Int, action: Boolean = false): Boolean {
        if (episodeIndex !in visibleEpisodes.indices) {
            cancelPendingLazyTransfer()
            return false
        }
        val requester = (if (action) episodeActionRequesters else episodeCardRequesters)
            .getOrNull(episodeIndex)
        if (requester == null) {
            cancelPendingLazyTransfer()
            return false
        }
        val rowIndex = episodeIndex
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_episode_row_${selectedSeason}_$rowIndex",
            targetSlot = SeriesLazyTargetSlot.EPISODE_ROW,
            targetRowIndex = rowIndex,
            targetRequester = requester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun beginEpisodesDownHandoff(): Boolean {
        if (beginSeasonFocusHandoff()) return true
        if (beginEpisodeFocusHandoff(0)) return true
        pendingLazyFocus = null
        pendingSeasonFocus = DetailsTvSeasonFocusRequest(
            targetSeasonIndex = null,
            targetItemKey = "series_tv_polished_hero",
            targetSlot = SeriesLazyTargetSlot.HERO,
            targetRowIndex = 0,
            targetRequester = playRequester,
            token = lazyFocusOwner.begin(),
        )
        return true
    }

    fun seasonDownEpisodeIndex(): Int? =
        seriesSeasonDownEpisodeIndex(episodeKeys, lastEpisodeFocusBySeason[selectedSeason])

    LaunchedEffect(pendingLazyFocus, listState) {
        val request = pendingLazyFocus ?: return@LaunchedEffect
        try {
            val granted = seriesLazyRevealFocus(
                isCurrent = { lazyFocusOwner.isCurrent(request.token) },
                reveal = reveal@{
                    if (listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }) {
                        true
                    } else {
                        val sourceIndex = listState.layoutInfo.visibleItemsInfo
                            .firstOrNull { it.key == request.sourceItemKey }
                            ?.index
                        if (
                            sourceIndex == null ||
                            sourceIndex + 1 >= listState.layoutInfo.totalItemsCount
                        ) {
                            false
                        } else {
                            listState.scrollToItem(sourceIndex + 1)
                            val revealed = snapshotFlow {
                                !lazyFocusOwner.isCurrent(request.token) ||
                                    listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                            }.first { it }
                            revealed &&
                                lazyFocusOwner.isCurrent(request.token) &&
                                listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                        }
                    }
                },
                requestFocus = { request.targetRequester.requestFocus() },
                onTargetMissing = {
                    if (lazyFocusOwner.isCurrent(request.token)) cancelPendingLazyTransfer()
                },
            )
            if (granted == false && lazyFocusOwner.isCurrent(request.token)) {
                withFrameNanos { }
                if (lazyFocusOwner.isCurrent(request.token)) {
                    val grantedAfterFrame = runCatching { request.targetRequester.requestFocus() }
                        .getOrDefault(false)
                    if (!grantedAfterFrame) cancelPendingLazyTransfer()
                }
            }
        } finally {
            if (pendingLazyFocus == request) pendingLazyFocus = null
        }
    }

    // A focused Retry whose notice disappears restores one attached surviving target through the
    // same route owners: the selected tab when it is still attached, otherwise the primary watch
    // action. The request carries a generation token: a new error, a tab selection, a new user
    // key, Retry regaining focus or leaving the route invalidates it, so the restore job can never
    // focus a stale target after the error state or ownership changed.
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            focusRestoration.invalidate()
            return@LaunchedEffect
        }
        if (!detailsErrorRetryFocused) return@LaunchedEffect
        detailsErrorRetryFocused = false
        val token = focusRestoration.begin()
        pageScrollJob?.cancel()
        pageScrollJob = pageScrollScope.launch {
            seriesDetailsRestoreFocus(
                isCurrent = { focusRestoration.isCurrent(token) },
                reveal = {
                    val tabsIndex = seriesDetailsTabsItemIndex(hasError = false)
                    if (listState.layoutInfo.visibleItemsInfo.none { it.key == "series_tv_polished_tabs" }) {
                        listState.scrollToItem(tabsIndex)
                        snapshotFlow {
                            listState.layoutInfo.visibleItemsInfo.any { it.key == "series_tv_polished_tabs" }
                        }.first { it }
                        withFrameNanos { }
                    }
                },
                requests = listOf(
                    { tabRequesters.getValue(selectedTab).requestFocus() },
                    { playRequester.requestFocus() },
                    { heroReturnRequester.requestFocus() },
                ),
            )
        }
    }

    LaunchedEffect(
        initialFocusPending,
        watchActionPlaced,
        currentEpisode?.id,
        targetEpisode?.id,
        errorMessage,
        series.id,
    ) {
        val action = detailsInitialFocusAction(
            isSeries = true,
            targetEpisodePresent = targetEpisode != null,
            playActionAttached = watchActionPlaced,
            currentEpisodePresent = currentEpisode != null,
            initialFocusPending = initialFocusPending,
            errorPresent = errorMessage != null,
        )
        if (action != DetailsInitialFocusAction.REQUEST_PLAY) {
            if (targetEpisode != null || errorMessage != null) initialFocusPending = false
            return@LaunchedEffect
        }
        withFrameNanos { }
        if (!initialFocusPending) return@LaunchedEffect
        val granted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
        var finalGranted = granted
        if (!granted) {
            withFrameNanos { }
            if (initialFocusPending) {
                finalGranted = runCatching { playRequester.requestFocus() }.getOrDefault(false)
            }
        }
        hulkPerfLog { "detailsInitialFocus type=SERIES id=${series.id} granted=$finalGranted" }
        initialFocusPending = false
    }
    LaunchedEffect(targetEpisode?.id) {
        if (targetEpisode != null && selectedTab != SeriesDetailsTab.EPISODES) {
            selectedTab = SeriesDetailsTab.EPISODES
        }
    }

    LaunchedEffect(targetEpisode?.id, selectedSeason, visibleEpisodes, selectedTab) {
        if (selectedTab != SeriesDetailsTab.EPISODES) return@LaunchedEffect
        val targetIndex = visibleEpisodes.indexOfFirst { it.id == targetEpisode?.id }
        if (targetIndex >= 0) {
            val targetTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
            listState.scrollToItem(targetTabsIndex + 2 + targetIndex)
            delay(DETAILS_TV_POLISH_FOCUS_DELAY_MS)
            episodeCardRequesters.getOrNull(targetIndex)?.let { requester ->
                runCatching { requester.requestFocus() }
            }
        }
    }

    // Returning from controlled playback restores the exact activated episode card, even when the
    // series was opened normally without a deep-link target. Tab, season and scroll are already
    // preserved by SaveableStateProvider; this effect only grants the exact card focus once.
    LaunchedEffect(
        returnEpisodeFocusPending,
        returnEpisodeId,
        selectedTab,
        selectedSeason,
        visibleEpisodes,
        errorMessage,
    ) {
        if (!returnEpisodeFocusPending) return@LaunchedEffect
        val episode = ordered.firstOrNull { it.id == returnEpisodeId }
        if (episode == null) {
            returnEpisodeFocusPending = false
            return@LaunchedEffect
        }
        if (selectedTab != SeriesDetailsTab.EPISODES) {
            selectedTab = SeriesDetailsTab.EPISODES
            return@LaunchedEffect
        }
        if (selectedSeason != episode.season) {
            selectedSeason = episode.season
            return@LaunchedEffect
        }
        val targetIndex = visibleEpisodes.indexOfFirst { it.id == episode.id }
        if (targetIndex < 0) return@LaunchedEffect
        val targetRowIndex = targetIndex
        val rowKey = "series_tv_polished_episode_row_${selectedSeason}_$targetRowIndex"
        withFrameNanos { }
        if (listState.layoutInfo.visibleItemsInfo.none { it.key == rowKey }) {
            val targetTabsIndex = seriesDetailsTabsItemIndex(errorMessage != null)
            listState.scrollToItem(targetTabsIndex + 2 + targetRowIndex)
            snapshotFlow {
                listState.layoutInfo.visibleItemsInfo.any { it.key == rowKey }
            }.first { it }
        }
        val requester = episodeCardRequesters.getOrNull(targetIndex)
        if (requester == null) {
            returnEpisodeFocusPending = false
            return@LaunchedEffect
        }
        var granted = false
        repeat(3) { attempt ->
            if (!granted) {
                delay(if (attempt == 0) DETAILS_TV_POLISH_FOCUS_DELAY_MS else 32L)
                granted = runCatching { requester.requestFocus() }.getOrDefault(false)
            }
        }
        if (granted) returnEpisodeFocusPending = false
    }

    LaunchedEffect(pendingSeasonFocus, listState, seasonListState) {
        val request = pendingSeasonFocus ?: return@LaunchedEffect
        try {
            val granted = seriesLazyRevealFocus(
                isCurrent = { lazyFocusOwner.isCurrent(request.token) },
                reveal = reveal@{
                    val targetIndex = seriesLazyTargetIndex(
                        slot = request.targetSlot,
                        tabsIndex = seriesDetailsTabsItemIndex(currentErrorMessage != null),
                        rowIndex = request.targetRowIndex,
                        totalItemsCount = listState.layoutInfo.totalItemsCount,
                    ) ?: return@reveal false
                    if (listState.layoutInfo.visibleItemsInfo.none { it.key == request.targetItemKey }) {
                        listState.scrollToItem(targetIndex)
                        val revealed = snapshotFlow {
                            !lazyFocusOwner.isCurrent(request.token) ||
                                listState.layoutInfo.visibleItemsInfo.any { it.key == request.targetItemKey }
                        }.first { it }
                        if (!revealed || !lazyFocusOwner.isCurrent(request.token)) return@reveal false
                        if (listState.layoutInfo.visibleItemsInfo.none { it.key == request.targetItemKey }) {
                            return@reveal false
                        }
                    }
                    request.targetSeasonIndex?.let { seasonIndex ->
                        if (seasonListState.layoutInfo.visibleItemsInfo.none { it.index == seasonIndex }) {
                            seasonListState.scrollToItem(seasonIndex)
                            val seasonRevealed = snapshotFlow {
                                !lazyFocusOwner.isCurrent(request.token) ||
                                    seasonListState.layoutInfo.visibleItemsInfo.any { it.index == seasonIndex }
                            }.first { it }
                            if (!seasonRevealed || !lazyFocusOwner.isCurrent(request.token)) return@reveal false
                            if (seasonListState.layoutInfo.visibleItemsInfo.none { it.index == seasonIndex }) {
                                return@reveal false
                            }
                        }
                    }
                    true
                },
                requestFocus = { request.targetRequester.requestFocus() },
                onTargetMissing = {
                    if (lazyFocusOwner.isCurrent(request.token)) cancelPendingLazyTransfer()
                },
            )
            if (granted == false && lazyFocusOwner.isCurrent(request.token)) {
                withFrameNanos { }
                if (lazyFocusOwner.isCurrent(request.token)) {
                    val grantedAfterFrame = runCatching { request.targetRequester.requestFocus() }
                        .getOrDefault(false)
                    if (!grantedAfterFrame) cancelPendingLazyTransfer()
                }
            }
        } finally {
            if (pendingSeasonFocus == request) pendingSeasonFocus = null
        }
    }

    LaunchedEffect(series.id, seasons, episodeKeys, errorMessage) {
        cancelPendingLazyTransfer()
    }
    LaunchedEffect(series.id, selectedTab, selectedSeason) {
        cancelPendingLazyTransfer()
        if (selectedTab == SeriesDetailsTab.EPISODES) {
            seriesSelectedSeasonFocusIndex(selectedSeason, seasons)?.let { index ->
                seasonListState.scrollToItem(index)
            }
        }
    }

    // The selected tab owns the parent read-scroll for the Story and Information panels. The first
    // UP from the two informational tabs hands off to the primary watch action in one
    // reveal/focus transition.
    val handleSelectedTabScrollKey: (KeyEvent) -> Boolean = { event ->
        if (event.type != KeyEventType.KeyDown) {
            false
        } else {
            // A newer user key invalidates any pending restore/handoff before it can focus.
            focusRestoration.invalidate()
            cancelPendingLazyTransfer()
            val layout = listState.layoutInfo
            val viewportHeight = (layout.viewportEndOffset - layout.viewportStartOffset).coerceAtLeast(1)
            val step = (viewportHeight * 3 / 4).coerceAtLeast(1)
            when (event.key) {
                Key.DirectionDown -> when (selectedTab) {
                    SeriesDetailsTab.EPISODES -> beginEpisodesDownHandoff()
                    SeriesDetailsTab.RELATED -> false
                    else -> {
                        val sectionKey = seriesDetailsSectionItemKey(selectedTab, tvPolished = true)
                        val section = layout.visibleItemsInfo.firstOrNull { it.key == sectionKey }
                        val needsMoreScroll = section == null ||
                            section.offset + section.size > layout.viewportEndOffset
                        if (needsMoreScroll) {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                listState.scrollBy(step.toFloat())
                            }
                            true
                        } else {
                            false
                        }
                    }
                }
                Key.DirectionUp -> {
                    if (errorMessage == null && seriesDetailsTabUpHandsOffToWatchAction(selectedTab)) {
                        val token = focusRestoration.begin()
                        pageScrollJob?.cancel()
                        pageScrollJob = pageScrollScope.launch {
                            seriesDetailsRestoreFocus(
                                isCurrent = { focusRestoration.isCurrent(token) },
                                reveal = {
                                    if (listState.layoutInfo.visibleItemsInfo.none { it.index == 0 }) {
                                        listState.scrollToItem(0)
                                        snapshotFlow {
                                            listState.layoutInfo.visibleItemsInfo.any { it.index == 0 }
                                        }.first { it }
                                        withFrameNanos { }
                                    }
                                },
                                requests = listOf(
                                    { playRequester.requestFocus() },
                                    { backRequester.requestFocus() },
                                ),
                            )
                        }
                        true
                    } else {
                        val atPageTop = listState.firstVisibleItemIndex == 0 &&
                            listState.firstVisibleItemScrollOffset == 0
                        if (atPageTop) {
                            false
                        } else {
                            pageScrollJob?.cancel()
                            pageScrollJob = pageScrollScope.launch {
                                listState.scrollBy(-step.toFloat())
                            }
                            true
                        }
                    }
                }
                else -> false
            }
        }
    }

    val rem = LocalV6AdaptiveMetrics.current.unitDp
    val displayTitle = v6DisplayTitle(series.name)
    val ratingLabel = detailsTvRating(series.rating)
    val seasonCount = technical.seasonCount?.takeIf { it > 0 } ?: seasons.size
    val seasonMetaLabel = detailsTvSeasonCountLabel(seasonCount).takeIf(String::isNotBlank)
    val yearLabel = series.year?.trim()?.takeIf(String::isNotBlank)
    val watchCaption = detailsTvPrimaryActionLabel(resumePair != null)
    val tabsDown = if (errorMessage != null) detailsErrorRetryRequester else heroDownTarget
    val bellCaption = seriesNotificationButtonLabel(notificationsEnabled, isTv = true)
    val bellEnabled = notificationsEnabled || notificationToggleAvailable
    val heroActionFocused: (FocusRequester) -> Unit = { requester ->
        heroReturnRequester = requester
        seriesDetailsNoteNewFocusOwner(focusRestoration)
        if (initialFocusPending && requester != playRequester) {
            initialFocusPending = false
        }
    }
    Box(Modifier.fillMaxSize().background(DETAILS_TV_PANEL)) {
        DetailsTvArtwork(
            backdrop = backdrop,
            title = displayTitle,
            modifier = Modifier.align(AbsoluteAlignment.CenterLeft),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .align(AbsoluteAlignment.CenterRight)
                .fillMaxHeight()
                .fillMaxWidth(V6_DETAILS_READING_FRACTION)
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            .08f to DETAILS_TV_PANEL,
                            1f to DETAILS_TV_PANEL,
                        ),
                    ),
                ),
            contentPadding = PaddingValues(
                start = (rem * 3.25f).dp,
                end = (rem * 3.25f).dp,
                top = (rem * 6.8f).dp,
                bottom = (rem * 3f).dp,
            ),
        ) {
            item(key = "series_tv_polished_hero") {
                Column(Modifier.fillMaxWidth()) {
                    DetailsTvTitle(displayTitle = displayTitle, remDp = rem)
                    DetailsTvMetaRow(
                        rating = ratingLabel,
                        year = yearLabel,
                        infoText = seasonMetaLabel,
                        quality = technical.quality,
                        remDp = rem,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = (rem * 1.65f).dp, bottom = (rem * 1.65f).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((rem * .72f).dp),
                    ) {
                        DetailsTvPrimaryButton(
                            text = watchCaption,
                            onClick = { currentEpisode?.let(onPlay) },
                            requester = playRequester,
                            remDp = rem,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = favoriteRequester,
                            rightRequester = null,
                            onFocused = { heroActionFocused(playRequester) },
                            onPlaced = {
                                watchActionPlaced = true
                                hulkPerfLog { "detailsWatchPlaced type=SERIES id=${series.id}" }
                            },
                        )
                        DetailsTvCircleAction(
                            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            description = if (isFavorite) "ازالة من المفضلة" else "اضافة الى المفضلة",
                            onClick = onToggleFavorite,
                            requester = favoriteRequester,
                            remDp = rem,
                            accent = isFavorite,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = notificationRequester,
                            rightRequester = playRequester,
                            onFocused = { heroActionFocused(favoriteRequester) },
                        )
                        DetailsTvCircleAction(
                            icon = Icons.Rounded.Notifications,
                            description = bellCaption,
                            onClick = onToggleNotifications,
                            requester = notificationRequester,
                            remDp = rem,
                            enabled = bellEnabled,
                            accent = notificationsEnabled,
                            upRequester = backRequester,
                            downRequester = tabsDown,
                            leftRequester = null,
                            rightRequester = favoriteRequester,
                            onFocused = { heroActionFocused(notificationRequester) },
                        )
                    }
                    resumePair?.let { (episode, entry, progress) ->
                        DetailsTvResumeStrip(
                            progress = progress,
                            positionMs = entry.positionMs,
                            remDp = rem,
                            season = episode.season,
                            episodeNumber = episode.episodeNumber,
                        )
                    }
                    if (isLoading) {
                        sa.hulksa.player.ui.components.LoadingRing(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = (rem * .9f).dp),
                            label = "جاري تجهيز تفاصيل المسلسل…",
                        )
                    }
                }
            }
            if (errorMessage != null) {
                item(key = "series_tv_polished_error") {
                    MoviesErrorNotice(
                        title = detailsErrorCopy.title,
                        body = detailsErrorCopy.body,
                        onRetry = onRetryDetails,
                        isTv = true,
                        networkFailure = detailsOffline,
                        retryRequester = detailsErrorRetryRequester,
                        onRetryFocusChanged = { focused ->
                            detailsErrorRetryFocused = focused
                            if (focused) focusRestoration.invalidate()
                        },
                        onRetryUp = {
                            runCatching { heroReturnRequester.requestFocus() }.getOrDefault(false)
                        },
                        onRetryDown = {
                            runCatching { tabRequesters.getValue(selectedTab).requestFocus() }
                                .getOrDefault(false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = (rem * .7f).dp),
                    )
                }
            }
            item(key = "series_tv_polished_tabs") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = (rem * 1.72f).dp, bottom = (rem * 1f).dp),
                ) {
                    DetailsTvTabsRow(
                        labels = SeriesDetailsTab.entries.map(SeriesDetailsTab::label),
                        selectedIndex = selectedTab.ordinal,
                        onSelectIndex = { selectTab(SeriesDetailsTab.entries[it]) },
                        requesters = SeriesDetailsTab.entries.map { tabRequesters.getValue(it) },
                        upTarget = if (errorMessage != null) detailsErrorRetryRequester else heroReturnRequester,
                        downTargets = SeriesDetailsTab.entries.map { tab ->
                            when (tab) {
                                SeriesDetailsTab.EPISODES ->
                                    selectedSeasonRequester ?: firstEpisodeRequester ?: playRequester
                                SeriesDetailsTab.RELATED -> relatedRequesters.firstOrNull()
                                else -> null
                            }
                        },
                        onSelectedTabScrollKey = handleSelectedTabScrollKey,
                        remDp = rem,
                    )
                }
            }
            when (selectedTab) {
                SeriesDetailsTab.STORY -> item(key = "series_tv_polished_story") {
                    DetailsTvSynopsis(
                        plot = details?.plot ?: series.plot,
                        remDp = rem,
                        emptyMessage = "لا يوجد وصف متاح لهذا المسلسل",
                    )
                }
                SeriesDetailsTab.INFORMATION -> item(key = "series_tv_polished_info") {
                    DetailsTvFactsGrid(
                        cells = detailsTvSeriesFacts(
                            series = series,
                            details = details,
                            seasonCount = seasonCount,
                            episodeCount = ordered.size,
                            qualityLabel = technical.quality,
                            ratingLabel = ratingLabel,
                        ),
                        remDp = rem,
                        emptyMessage = "لا توجد معلومات متاحة لهذا المسلسل",
                    )
                }
                SeriesDetailsTab.RELATED -> item(key = "series_tv_polished_related") {
                    if (relatedItems.isEmpty()) {
                        MovieDetailsEmptyTabMessage("لا توجد مسلسلات مشابهة متاحة", isTv = true)
                    } else {
                        DetailsTvRelatedSeries(
                            title = "",
                            showTitle = false,
                            items = relatedItems,
                            horizontalPaddingDp = 0,
                            requesters = relatedRequesters,
                            upRequester = tabRequesters.getValue(SeriesDetailsTab.RELATED),
                            isFavorite = isRelatedFavorite,
                            onToggleFavorite = onToggleRelatedFavorite,
                            onOpen = onOpenRelated,
                            remDp = rem,
                        )
                    }
                }
                SeriesDetailsTab.EPISODES -> {
                    item(key = "series_tv_polished_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = (rem * 1f).dp),
                        ) {
                            if (seasons.isNotEmpty()) {
                                LazyRow(
                                    state = seasonListState,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy((rem * .85f).dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    itemsIndexed(seasons, key = { _, season -> season }) { index, season ->
                                        val requester = seasonRequesters[index]
                                        DetailsTvSeasonPill(
                                            label = detailsTvSeasonTitle(season),
                                            selected = selectedSeason == season,
                                            requester = requester,
                                            remDp = rem,
                                            rightRequester = if (index > 0) seasonRequesters[index - 1] else null,
                                            leftRequester = if (index < seasonRequesters.lastIndex) {
                                                seasonRequesters[index + 1]
                                            } else {
                                                null
                                            },
                                            onPreviewKeyEvent = { event ->
                                                when {
                                                    event.type != KeyEventType.KeyDown -> false
                                                    event.key == Key.DirectionUp -> {
                                                        beginEpisodesTabHandoff()
                                                        true
                                                    }
                                                    event.key == Key.DirectionDown -> {
                                                        val target = seasonDownEpisodeIndex()
                                                        if (target == null) {
                                                            cancelPendingLazyTransfer()
                                                            false
                                                        } else {
                                                            beginEpisodeFocusHandoff(target)
                                                            true
                                                        }
                                                    }
                                                    else -> {
                                                        cancelPendingLazyTransfer()
                                                        false
                                                    }
                                                }
                                            },
                                            onClick = { selectedSeason = season },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (visibleEpisodes.isEmpty()) {
                        item(key = "series_tv_polished_episodes_empty") {
                            MovieDetailsEmptyTabMessage("لا توجد حلقات متاحة", isTv = true)
                        }
                    }
                    visibleEpisodes.forEachIndexed { episodeIndex, episode ->
                        val sourceRowKey = "series_tv_polished_episode_row_${selectedSeason}_$episodeIndex"
                        item(key = sourceRowKey) {
                            val cardRequester = episodeCardRequesters[episodeIndex]
                            val actionRequester = episodeActionRequesters[episodeIndex]
                            val download = downloads.firstOrNull { it.historyKey == "SERIES:${episode.id}" }
                            val historyEntry = historyByKey["SERIES:${episode.id}"]
                            val prevCard = episodeCardRequesters.getOrNull(episodeIndex - 1)
                            val nextCard = episodeCardRequesters.getOrNull(episodeIndex + 1)
                            val prevAction = episodeActionRequesters.getOrNull(episodeIndex - 1)
                            val nextAction = episodeActionRequesters.getOrNull(episodeIndex + 1)
                            val upCardRequester = prevCard ?: selectedSeasonRequester ?: playRequester
                            val upActionRequester = prevAction ?: selectedSeasonRequester ?: actionRequester
                            val nextRowKey = if (nextCard != null) {
                                "series_tv_polished_episode_row_${selectedSeason}_${episodeIndex + 1}"
                            } else {
                                null
                            }
                            val onCardMoveUp: (() -> Boolean)? = if (episodeIndex > 0) {
                                { beginEpisodeFocusHandoff(episodeIndex - 1, action = false) }
                            } else {
                                { beginSeasonFocusHandoff() }
                            }
                            val onActionMoveUp: (() -> Boolean)? = if (episodeIndex > 0) {
                                { beginEpisodeFocusHandoff(episodeIndex - 1, action = true) }
                            } else {
                                { beginSeasonFocusHandoff() }
                            }
                            val lazyDownCardRequest = if (nextCard != null && nextRowKey != null) {
                                DetailsTvLazyFocusRequest(
                                    sourceItemKey = sourceRowKey,
                                    targetItemKey = nextRowKey,
                                    targetRequester = nextCard,
                                )
                            } else {
                                null
                            }
                            val lazyDownActionRequest = if (nextAction != null && nextRowKey != null) {
                                DetailsTvLazyFocusRequest(
                                    sourceItemKey = sourceRowKey,
                                    targetItemKey = nextRowKey,
                                    targetRequester = nextAction,
                                )
                            } else {
                                null
                            }
                            val moveDownCard: (() -> Unit)? = lazyDownCardRequest?.let { request ->
                                { beginLazyTransfer(request) }
                            }
                            val moveDownAction: (() -> Unit)? = lazyDownActionRequest?.let { request ->
                                { beginLazyTransfer(request) }
                            }
                            DetailsTvEpisodeUnit(
                                episode = episode,
                                seriesName = series.name,
                                highlighted = targetEpisode?.id == episode.id,
                                fallbackArtwork = backdrop,
                                historyEntry = historyEntry,
                                download = download,
                                remDp = rem,
                                modifier = Modifier.fillMaxWidth(),
                                cardRequester = cardRequester,
                                actionRequester = actionRequester,
                                cardLinks = EpisodeFocusLinks(
                                    up = upCardRequester,
                                    down = nextCard,
                                    left = actionRequester,
                                    right = null,
                                ),
                                actionLinks = EpisodeFocusLinks(
                                    up = upActionRequester,
                                    down = nextAction,
                                    left = null,
                                    right = cardRequester,
                                ),
                                onMoveDownCard = moveDownCard,
                                onMoveDownAction = moveDownAction,
                                onCardMoveUp = onCardMoveUp,
                                onActionMoveUp = onActionMoveUp,
                                onCardFocusChanged = { focused ->
                                    if (focused) lastEpisodeFocusBySeason[episode.season] = episode.id
                                },
                                onCancelPendingMove = { cancelPendingLazyTransfer() },
                                onPlay = {
                                    returnEpisodeId = episode.id
                                    returnEpisodeFocusPending = true
                                    onPlay(episode)
                                },
                                onDownload = {
                                    if (download != null) {
                                        downloadPanelEpisodeId = episode.id
                                    } else {
                                        onDownload(episode)
                                    }
                                },
                                onCancelDownload = { onCancelDownload(episode) },
                            )
                        }
                    }
                }
            }
        }
        DetailsTvBackButton(
            requester = backRequester,
            downRequester = playRequester,
            remDp = rem,
            onFocused = { if (watchActionPlaced) initialFocusPending = false },
            onBack = onBack,
            modifier = Modifier
                .align(AbsoluteAlignment.TopRight)
                .padding(top = (rem * 2f).dp, start = (rem * 3.25f).dp),
        )
    }

    val panelEpisode = downloadPanelEpisodeId?.let { id -> ordered.firstOrNull { it.id == id } }
    val panelDownload = panelEpisode?.let { ep ->
        downloads.firstOrNull { it.historyKey == "SERIES:${ep.id}" }
    }
    if (panelEpisode != null && panelDownload != null && panelDownload.status != OfflineStatus.COMPLETED) {
        MovieDownloadPanelDialog(
            download = panelDownload,
            isTv = true,
            onPauseResumeRetry = {
                onDownload(panelEpisode)
                downloadPanelEpisodeId = null
            },
            onCancel = {
                onCancelDownload(panelEpisode)
                downloadPanelEpisodeId = null
            },
            onDismiss = { downloadPanelEpisodeId = null },
        )
    }
}


@Composable
private fun DetailsTvEpisodeUnit(
    episode: Episode,
    seriesName: String?,
    highlighted: Boolean,
    fallbackArtwork: String?,
    historyEntry: HistoryEntry?,
    download: OfflineDownload?,
    remDp: Float,
    cardRequester: FocusRequester,
    actionRequester: FocusRequester,
    cardLinks: EpisodeFocusLinks,
    actionLinks: EpisodeFocusLinks,
    onMoveDownCard: (() -> Unit)?,
    onMoveDownAction: (() -> Unit)?,
    onCardMoveUp: (() -> Boolean)?,
    onActionMoveUp: (() -> Boolean)?,
    onCardFocusChanged: (Boolean) -> Unit,
    onCancelPendingMove: () -> Unit,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = historyEntry?.detailsTvWatchProgress()
    val completed = historyEntry?.detailsTvCompleted() == true
    val statusLabel = when {
        completed -> "تمت المشاهدة"
        progress != null && historyEntry != null -> "اكمل المشاهدة"
        else -> null
    }
    val elapsed = if (!completed && progress != null && historyEntry != null) {
        movieRecentElapsedText(historyEntry.positionMs)
    } else {
        null
    }
    val total = if (!completed && progress != null && historyEntry != null) {
        movieRecentTotalText(historyEntry.durationMs)
    } else {
        null
    }
    val title = episode.title
    val displayTitle = detailsTvUsefulEpisodeTitle(title, episode.episodeNumber, seriesName)
    val durationLabel = detailsTvEpisodeDurationLabel(episode.duration)
    val artworkUrl = episode.posterUrl?.takeIf(String::isNotBlank) ?: fallbackArtwork
    val downloadPercent = download
        ?.takeIf { it.totalBytes > 0L }
        ?.let { (it.progress * 100).toInt().coerceIn(0, 100) }
    val downloadTracked = download?.status in setOf(
        OfflineStatus.QUEUED,
        OfflineStatus.CHECKING,
        OfflineStatus.DOWNLOADING,
        OfflineStatus.PAUSED,
    )
    val downloadProgress = if (downloadTracked && downloadPercent != null) downloadPercent / 100f else null
    val downloadCaption = if (download?.status == OfflineStatus.COMPLETED) {
        "تم التحميل، حذف التنزيل"
    } else {
        episodeDownloadControlCaption(download)
    }
    var cardFocused by remember(episode.id) { mutableStateOf(false) }
    val rowShape = RoundedCornerShape((remDp * .8f).dp)
    val unit = LocalV6AdaptiveMetrics.current.unitDp
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = (remDp * .24f).dp,
                    vertical = (remDp * 1f).dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((remDp * .85f).dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(rowShape)
                    .background(
                        if (cardFocused) LocalHulkV6Colors.current.focusFill else Color.Transparent,
                    )
                    .v6FocusEdge(
                        shape = rowShape,
                        visible = cardFocused,
                        unitDp = unit,
                        isTelevision = true,
                    )
                    .focusRequester(cardRequester)
                    .focusProperties {
                        up = cardLinks.up ?: FocusRequester.Cancel
                        down = cardLinks.down ?: FocusRequester.Cancel
                        left = cardLinks.left ?: actionRequester
                        right = cardLinks.right ?: FocusRequester.Cancel
                    }
                    .onFocusChanged {
                        cardFocused = it.isFocused
                        onCardFocusChanged(it.isFocused)
                    }
                    .onPreviewKeyEvent { event ->
                        when {
                            event.type != KeyEventType.KeyDown -> false
                            !cardFocused -> false
                            event.key == Key.DirectionUp && onCardMoveUp != null -> {
                                onCancelPendingMove()
                                onCardMoveUp()
                            }
                            event.key == Key.DirectionDown && onMoveDownCard != null -> {
                                onCancelPendingMove()
                                onMoveDownCard()
                                true
                            }
                            else -> {
                                onCancelPendingMove()
                                false
                            }
                        }
                    }
                    .semantics(mergeDescendants = true) {
                        contentDescription = listOfNotNull(
                            "الحلقة ${episode.episodeNumber}",
                            displayTitle,
                            durationLabel,
                            statusLabel,
                        ).joinToString(" ")
                    }
                    .clickable(role = Role.Button, onClick = onPlay),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((remDp * .85f).dp),
            ) {
                Box(
                    modifier = Modifier
                        .width((remDp * 8.7f).dp)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape((remDp * .9f).dp))
                        .background(LocalHulkV6Colors.current.raised),
                ) {
                    if (!artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = artworkUrl,
                            contentDescription = v6DisplayTitle(title),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        BrandLogo(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size((remDp * 4f).dp)
                                .graphicsLayer { alpha = .28f },
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size((remDp * 2.4f).dp)
                            .clip(CircleShape)
                            .background(Color(0x990A0A0A))
                            .padding((remDp * .64f).dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = DETAILS_TV_TEXT,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (progress != null || completed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height((remDp * .27f).dp)
                                .background(Color(0x61FFF6D6)),
                        ) {
                            PhysicalLeftProgressFill(
                                fraction = if (completed) 1f else progress ?: 0f,
                                color = DETAILS_TV_GOLD,
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = "الحلقة ${episode.episodeNumber}",
                        color = DETAILS_TV_SECONDARY,
                        fontSize = (remDp * .86f).sp,
                        lineHeight = (remDp * .86f * 1.7f).sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                    if (!displayTitle.isNullOrBlank()) {
                        Text(
                            text = v6BidiIsolate(displayTitle),
                            color = DETAILS_TV_TEXT,
                            fontSize = (remDp * 1.1f).sp,
                            lineHeight = (remDp * 1.1f * 1.5f).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((remDp * .4f).dp),
                    ) {
                        durationLabel?.let { value ->
                            Text(
                                text = value,
                                color = DETAILS_TV_SECONDARY,
                                fontSize = (remDp * .86f).sp,
                                lineHeight = (remDp * .86f * 1.7f).sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                        if (!statusLabel.isNullOrBlank()) {
                            Text(
                                text = statusLabel,
                                color = if (highlighted) DETAILS_TV_GOLD else DETAILS_TV_GOLD,
                                fontSize = (remDp * .86f).sp,
                                lineHeight = (remDp * .86f * 1.7f).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                        if (!elapsed.isNullOrBlank()) {
                            Text(
                                text = v6BidiIsolate("$elapsed / ${total.orEmpty()}"),
                                color = DETAILS_TV_TEXT,
                                fontSize = (remDp * .78f).sp,
                                lineHeight = (remDp * .78f * 1.7f).sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                DetailsTvCircleAction(
                    icon = episodeTvDownloadIcon(download),
                    description = downloadCaption,
                    onClick = {
                        if (download?.status == OfflineStatus.COMPLETED) {
                            onCancelDownload()
                        } else {
                            onDownload()
                        }
                    },
                    requester = actionRequester,
                    remDp = remDp,
                    unitRem = 2.95f,
                    iconRem = 1.47f,
                    accent = download != null,
                    progress = downloadProgress,
                    upRequester = actionLinks.up,
                    downRequester = actionLinks.down,
                    leftRequester = actionLinks.left,
                    rightRequester = actionLinks.right ?: cardRequester,
                    onPreviewKeyEvent = { event ->
                        when {
                            event.type != KeyEventType.KeyDown -> false
                            event.key == Key.DirectionUp && onActionMoveUp != null -> {
                                onCancelPendingMove()
                                onActionMoveUp()
                                true
                            }
                            event.key == Key.DirectionDown && onMoveDownAction != null -> {
                                onCancelPendingMove()
                                onMoveDownAction()
                                true
                            }
                            else -> {
                                onCancelPendingMove()
                                false
                            }
                        }
                    },
                )
                if (downloadTracked && downloadPercent != null) {
                    Spacer(Modifier.height((remDp * .25f).dp))
                    Text(
                        text = "$downloadPercent%",
                        color = DETAILS_TV_GOLD,
                        fontSize = (remDp * .72f).sp,
                        lineHeight = (remDp * .72f * 1.1f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DETAILS_TV_RULE),
        )
    }
}

private fun episodeTvDownloadIcon(download: OfflineDownload?): ImageVector = when (download?.status) {
    null, OfflineStatus.QUEUED, OfflineStatus.CHECKING -> Icons.Rounded.Download
    OfflineStatus.DOWNLOADING -> Icons.Rounded.Pause
    OfflineStatus.PAUSED,
    OfflineStatus.WAITING_SCHEDULE,
    OfflineStatus.WAITING_NETWORK,
    OfflineStatus.WAITING_STORAGE,
    -> Icons.Rounded.PlayArrow
    OfflineStatus.FAILED -> Icons.Rounded.Refresh
    OfflineStatus.COMPLETED -> Icons.Rounded.Check
}

@Composable
private fun DetailsTvRelatedMovies(
    title: String,
    items: List<ContentItem>,
    horizontalPaddingDp: Int,
    requesters: List<FocusRequester>,
    upRequester: FocusRequester,
    isFavorite: (ContentItem) -> Boolean,
    onToggleFavorite: (ContentItem) -> Unit,
    onOpen: (ContentItem) -> Unit,
    showTitle: Boolean = true,
    remDp: Float = 11f,
) {
    val rows = items.chunked(3)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = if (showTitle) (remDp * .9f).dp else 0.dp, bottom = (remDp * 1.5f).dp),
    ) {
        if (showTitle) {
            Text(
                title,
                color = DETAILS_TV_TEXT,
                fontSize = (remDp * 2f).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = horizontalPaddingDp.dp),
            )
            Spacer(Modifier.height((remDp * .7f).dp))
        }
        rows.forEachIndexed { rowIndex, rowItems ->
            if (rowIndex > 0) {
                Spacer(Modifier.height((remDp * 1.5f).dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((remDp * 1.1f).dp),
                verticalAlignment = Alignment.Top,
            ) {
                rowItems.forEachIndexed { columnIndex, item ->
                    val index = rowIndex * 3 + columnIndex
                    val requester = requesters.getOrNull(index)
                    MoviesCatalogBoxedCard(
                        item = item,
                        isFavorite = isFavorite(item),
                        onClick = { onOpen(item) },
                        onLongClick = { onToggleFavorite(item) },
                        modifier = Modifier
                            .weight(1f)
                            .then(requester?.let { Modifier.focusRequester(it) } ?: Modifier)
                            .focusProperties {
                                up = if (rowIndex > 0) {
                                    requesters.getOrNull(index - 3) ?: upRequester
                                } else {
                                    upRequester
                                }
                                down = if (rowIndex < rows.lastIndex) {
                                    requesters.getOrNull(index + 3) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                                left = if (columnIndex < rowItems.lastIndex) {
                                    requesters.getOrNull(index + 1) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                                right = if (columnIndex > 0) {
                                    requesters.getOrNull(index - 1) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                            },
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DetailsTvRelatedSeries(
    title: String,
    items: List<ContentItem>,
    horizontalPaddingDp: Int,
    requesters: List<FocusRequester>,
    upRequester: FocusRequester,
    isFavorite: (ContentItem) -> Boolean,
    onToggleFavorite: (ContentItem) -> Unit,
    onOpen: (ContentItem) -> Unit,
    showTitle: Boolean = true,
    remDp: Float = 11f,
) {
    val rows = items.chunked(3)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = if (showTitle) (remDp * .9f).dp else 0.dp, bottom = (remDp * 1.5f).dp),
    ) {
        if (showTitle) {
            Text(
                title,
                color = DETAILS_TV_TEXT,
                fontSize = (remDp * 2f).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = horizontalPaddingDp.dp),
            )
            Spacer(Modifier.height((remDp * .7f).dp))
        }
        rows.forEachIndexed { rowIndex, rowItems ->
            if (rowIndex > 0) {
                Spacer(Modifier.height((remDp * 1.5f).dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((remDp * 1.1f).dp),
                verticalAlignment = Alignment.Top,
            ) {
                rowItems.forEachIndexed { columnIndex, item ->
                    val index = rowIndex * 3 + columnIndex
                    val requester = requesters.getOrNull(index)
                    SeriesCatalogBoxedCard(
                        item = item,
                        isFavorite = isFavorite(item),
                        onClick = { onOpen(item) },
                        onLongClick = { onToggleFavorite(item) },
                        modifier = Modifier
                            .weight(1f)
                            .then(requester?.let { Modifier.focusRequester(it) } ?: Modifier)
                            .focusProperties {
                                up = if (rowIndex > 0) {
                                    requesters.getOrNull(index - 3) ?: upRequester
                                } else {
                                    upRequester
                                }
                                down = if (rowIndex < rows.lastIndex) {
                                    requesters.getOrNull(index + 3) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                                left = if (columnIndex < rowItems.lastIndex) {
                                    requesters.getOrNull(index + 1) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                                right = if (columnIndex > 0) {
                                    requesters.getOrNull(index - 1) ?: FocusRequester.Cancel
                                } else {
                                    FocusRequester.Cancel
                                }
                            },
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

private fun detailsTvMovieFacts(
    item: ContentItem,
    details: ContentDetails?,
    durationLabel: String?,
    qualityLabel: String?,
    ratingLabel: String?,
): List<DetailsTvFact> = listOfNotNull(
    v6DisplayTitle(item.name).trim().takeIf(String::isNotBlank)?.let {
        DetailsTvFact("اسم الفلم", v6BidiIsolate(it))
    },
    (details?.genre ?: item.genre)?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("التصنيف", v6BidiIsolate(v6DisplayTitle(it)))
    },
    durationLabel?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("المدة", it)
    },
    qualityLabel?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("الجودة", it)
    },
    detailsTvFactRatingLabel(ratingLabel)?.let {
        DetailsTvFact("التقييم", v6BidiIsolate(it))
    },
    (item.year?.trim()?.takeIf(String::isNotBlank)
        ?: details?.releaseDate?.trim()?.takeIf(String::isNotBlank))?.let {
        DetailsTvFact("سنة العرض", v6BidiIsolate(it))
    },
    details?.director?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("الاخراج", it)
    },
    details?.cast?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("البطولة", it)
    },
)

private fun detailsTvSeriesFacts(
    series: ContentItem,
    details: ContentDetails?,
    seasonCount: Int?,
    episodeCount: Int?,
    qualityLabel: String?,
    ratingLabel: String?,
): List<DetailsTvFact> = listOfNotNull(
    v6DisplayTitle(series.name).trim().takeIf(String::isNotBlank)?.let {
        DetailsTvFact("اسم المسلسل", v6BidiIsolate(it))
    },
    (details?.genre ?: series.genre)?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("التصنيف", v6BidiIsolate(v6DisplayTitle(it)))
    },
    seasonCount?.takeIf { it > 0 }?.let {
        DetailsTvFact("المواسم", detailsTvSeasonCountLabel(it))
    },
    episodeCount?.takeIf { it > 0 }?.let {
        DetailsTvFact("الحلقات", "$it حلقة")
    },
    qualityLabel?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("الجودة", it)
    },
    detailsTvFactRatingLabel(ratingLabel)?.let {
        DetailsTvFact("التقييم", v6BidiIsolate(it))
    },
    details?.releaseDate?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("تاريخ العرض", v6BidiIsolate(it))
    },
    details?.director?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("الاخراج", it)
    },
    details?.cast?.trim()?.takeIf(String::isNotBlank)?.let {
        DetailsTvFact("البطولة", it)
    },
)

private fun HistoryEntry.detailsTvWatchProgress(): Float? {
    if (positionMs <= 0L || durationMs <= 0L) return null
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f).takeIf { it < .95f }
}

private fun HistoryEntry.detailsTvCompleted(): Boolean =
    durationMs > 0L && positionMs.toDouble() / durationMs.toDouble() >= .95

internal fun detailsTvRating(raw: String?): String? =
    sa.hulksa.player.ui.theme.v6DisplayRating(raw)

private fun detailsTvParseDurationMs(raw: String?): Long? =
    parseVodDurationTextMs(raw, BareDurationUnit.MINUTES)

internal fun detailsTvDuration(durationMs: Long?): String? =
    formatVodDurationMinutes(durationMs)

private fun detailsTvEpisodeDuration(raw: String?): String? =
    detailsTvDuration(detailsTvParseDurationMs(raw)) ?: raw?.trim()?.takeIf(String::isNotBlank)

private fun detailsTvMovieDownloadLabel(download: OfflineDownload?): String = when (download?.status) {
    OfflineStatus.COMPLETED -> "تم التحميل"
    OfflineStatus.QUEUED,
    OfflineStatus.CHECKING,
    OfflineStatus.DOWNLOADING,
    -> "جاري التحميل ${(download.progress * 100).toInt().coerceIn(0, 100)}%"
    OfflineStatus.PAUSED,
    OfflineStatus.WAITING_SCHEDULE,
    OfflineStatus.WAITING_NETWORK,
    OfflineStatus.WAITING_STORAGE,
    -> "استئناف التحميل"
    OfflineStatus.FAILED -> "اعادة التحميل"
    null -> "تحميل الفلم"
}

private fun detailsTvFormatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
