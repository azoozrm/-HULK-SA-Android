package sa.hulksa.player.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.ContextWrapper
import android.view.KeyEvent as AndroidKeyEvent
import android.view.Choreographer
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import coil3.compose.AsyncImage
import sa.hulksa.player.HulkViewModel
import sa.hulksa.player.R
import sa.hulksa.player.data.AuthenticatedSessionOwner
import sa.hulksa.player.data.HomeHeroMetadataStore
import sa.hulksa.player.data.SeriesCardMetadataStore
import sa.hulksa.player.data.decodeHomeHeroMetadataToken
import sa.hulksa.player.model.ContentItem
import sa.hulksa.player.model.ContentType
import sa.hulksa.player.model.HistoryEntry
import sa.hulksa.player.ui.adaptive.LocalAdaptiveUi
import sa.hulksa.player.ui.adaptive.LocalV6AdaptiveMetrics
import sa.hulksa.player.ui.adaptive.astraFamily
import sa.hulksa.player.ui.theme.LocalHulkColors
import sa.hulksa.player.ui.theme.LocalHulkV6Colors
import sa.hulksa.player.ui.theme.v6BidiIsolate
import sa.hulksa.player.ui.theme.v6DisplayChannel
import sa.hulksa.player.ui.theme.v6DisplayChannelName
import sa.hulksa.player.ui.theme.v6DisplayRating
import sa.hulksa.player.ui.theme.v6HomeChannelCardPresentation
import sa.hulksa.player.ui.theme.v6DisplayTitle
import java.util.Locale
import kotlin.math.sqrt
import sa.hulksa.player.ui.theme.v6DisplayCategoryName

/**
 * Measured clearance from the outer C05 card bounds to its footer content on Android TV.
 *
 * The V6 focus edge (pale outer stroke plus dark inner keyline) is drawn fully inside the card
 * bounds, and the rounded lower corners pull the inner safe shape inward. The footer title,
 * metadata and quality badge therefore use this inset on both physical edges and the bottom. It
 * depends only on the measured card metrics, never on focus state, so normal and focused footer
 * geometry (and the measured footer height) stay identical.
 */
internal fun v6CardTvFooterFocusInsetDp(
    unitDp: Float,
    density: Float,
    isTelevision: Boolean,
    cornerRadiusDp: Float,
): Float {
    if (!isTelevision) return 0f
    val focusBandDp = v6FocusEdgeWidthDp(
        unitDp = unitDp,
        density = density,
        isTelevision = true,
    ).value + V6_FOCUS_INNER_KEYLINE.value
    val radius = cornerRadiusDp.coerceAtLeast(0f)
    val innerRadius = (radius - focusBandDp).coerceAtLeast(0f)
    val cornerClearanceDp = radius - innerRadius / sqrt(2f)
    return maxOf(focusBandDp, cornerClearanceDp)
}

private data class VerifiedMovieCardMetadata(
    val quality: String? = null,
    val durationMs: Long? = null,
    val artworkUrl: String? = null,
)

/**
 * Ordered real artwork candidates for one boxed card. The catalog poster stays preferred while it
 * is usable; the current-owner provider presentation artwork is only a fallback. Duplicate URLs
 * are collapsed so a failed candidate is never retried under a second role.
 */
internal fun boxedCardArtworkCandidates(
    posterUrl: String?,
    metadataArtworkUrl: String?,
): List<String> = listOfNotNull(
    posterUrl?.trim()?.takeIf(String::isNotBlank),
    metadataArtworkUrl?.trim()?.takeIf(String::isNotBlank),
).distinct()

/** The first real candidate that has not already failed in this composition. */
internal fun activeBoxedCardArtwork(
    candidates: List<String>,
    failedUrls: Set<String>,
): String? = candidates.firstOrNull { it !in failedUrls }

/**
 * Keeps failure state only for candidates that are still offered. A newly supplied usable
 * candidate is therefore eligible immediately, while a still-present failed URL is not retried
 * in a loop.
 */
internal fun retainedBoxedCardArtworkFailures(
    candidates: List<String>,
    failedUrls: Set<String>,
): Set<String> = failedUrls.intersect(candidates.toSet())

/**
 * A late card-metadata result is accepted only for the current composition generation and the
 * current authenticated owner. The request key already scopes the item; the generation rejects a
 * callback that outlives an item/owner change in the same card slot.
 */
internal fun movieCardMetadataResultIsCurrent(
    requestGeneration: Long,
    currentGeneration: Long,
    requestedOwner: AuthenticatedSessionOwner?,
    currentOwner: AuthenticatedSessionOwner?,
): Boolean = requestGeneration == currentGeneration &&
    requestedOwner != null &&
    requestedOwner === currentOwner

enum class HulkArtworkSurface {
    SQUARE,
    POSTER,
    WIDE,
}

private fun compactMovieDuration(durationMs: Long?): String? {
    val totalMinutes = durationMs
        ?.takeIf { it > 0L }
        ?.div(60_000L)
        ?: return null
    if (totalMinutes <= 0L) return null

    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0L && minutes > 0L -> String.format(Locale.US, "%dh %02dm", hours, minutes)
        hours > 0L -> String.format(Locale.US, "%dh", hours)
        else -> String.format(Locale.US, "%dm", minutes)
    }
}

private fun compactMovieRating(raw: String?): String? = v6DisplayRating(raw)

@Composable
private fun MovieMetadataBadge(
    text: String,
    modifier: Modifier = Modifier,
    filledAccent: Boolean = false,
    accentText: Boolean = false,
    compactHorizontalPadding: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .height(21.dp)
            .clip(shape)
            .background(
                if (filledAccent) {
                    Color.Black.copy(alpha = .82f)
                } else {
                    Color.Black.copy(alpha = .78f)
                },
            )
            .border(
                1.dp,
                if (filledAccent) colors.goldBright.copy(alpha = .38f) else Color.White.copy(alpha = .22f),
                shape,
            )
            .padding(horizontal = if (compactHorizontalPadding) 5.dp else 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = when {
                filledAccent -> Color.White
                accentText -> colors.goldBright
                else -> Color.White
            },
            fontSize = 9.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
        )
    }
}

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.hulk_sa_mark_reference),
            contentDescription = "NEO 4K",
            modifier = Modifier.fillMaxSize(),
            contentScale = contentScale,
        )
    }
}

/** Draw the original mark centered in any frame, independently of a remote image's crop policy. */
@Composable
internal fun rememberHulkPlaceholderPainter(): Painter {
    val mark = painterResource(R.drawable.hulk_sa_mark_reference)
    val background = LocalHulkColors.current.background
    return remember(mark, background) {
        object : Painter() {
            override val intrinsicSize: Size = Size.Unspecified

            override fun DrawScope.onDraw() {
                drawRect(background)
                val side = minOf(size.width, size.height)
                translate((size.width - side) / 2f, (size.height - side) / 2f) {
                    with(mark) { draw(Size(side, side)) }
                }
            }
        }
    }
}

@Composable
fun HulkFallbackArtwork(
    modifier: Modifier = Modifier,
    surface: HulkArtworkSurface = HulkArtworkSurface.SQUARE,
) {
    val colors = LocalHulkColors.current
    val shape = RoundedCornerShape(
        when (surface) {
            HulkArtworkSurface.SQUARE -> 10.dp
            HulkArtworkSurface.POSTER -> 12.dp
            HulkArtworkSurface.WIDE -> 14.dp
        },
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.background)
            .border(1.dp, colors.gold.copy(alpha = .24f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = rememberHulkPlaceholderPainter(),
            contentDescription = "NEO 4K",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
fun BrandBadge(
    modifier: Modifier = Modifier,
    light: Boolean = false,
    fittedTvMark: Boolean = false,
) {
    val shape = RoundedCornerShape(16.dp)
    val background = if (light) Color(0xFFF0EEE7) else LocalHulkColors.current.background
    val borderColor =
        if (light) Color.White.copy(alpha = .72f) else LocalHulkColors.current.gold.copy(alpha = .72f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (light) {
            Icon(
                painter = painterResource(
                    if (fittedTvMark) R.drawable.hulk_sa_tv_mark_fitted else R.drawable.hulk_sa_badge_light,
                ),
                contentDescription = "NEO 4K",
                tint = Color(0xFF171912),
                modifier = Modifier.fillMaxSize().padding(if (fittedTvMark) 4.dp else 2.dp),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.hulk_sa_mark_reference),
                contentDescription = "NEO 4K",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(2.dp),
            )
        }
    }
}

@Composable
fun FocusButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    compact: Boolean = false,
    outlined: Boolean = false,
    onFocused: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    scaleOnFocus: Boolean = true,
    accent: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingIconTint: Color? = null,
    textMaxLines: Int = 1,
    textSizeSp: Int? = null,
    textLineHeightSp: Int? = null,
    contentColor: Color? = null,
    shape: Shape = RoundedCornerShape(12.dp),
    // P01 opt-in Horizon Gold V6 semantics. Default false keeps every unported caller's
    // accepted V5 paint/scale/behavior unchanged.
    v6Style: Boolean = false,
    v6Selected: Boolean = false,
    v6ActiveUnderline: Boolean = false,
    v6UnderlineOnlySelection: Boolean = false,
    textSizeValueSp: TextUnit? = null,
    horizontalPaddingDp: Dp? = null,
    verticalPaddingDp: Dp? = null,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val density = LocalDensity.current
    val v6UnderlinePx = with(density) {
        (v6Metrics.unitDp * 0.18f).coerceAtLeast(2f).dp.toPx()
    }
    val v6UnderlineInsetPx = with(density) {
        if (v6UnderlineOnlySelection) 0.dp.toPx() else 4.dp.toPx()
    }
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    // Original navigation label weight role: Medium while idle, Bold while selected/focused.
    val resolvedFontWeight = if (
        v6Style && v6UnderlineOnlySelection && !v6Selected && !focused
    ) {
        FontWeight.Medium
    } else {
        FontWeight.Bold
    }
    val animateScale = scaleOnFocus && !v6Style
    val scale = if (animateScale) {
        animateFloatAsState(
            if (showFocused) 1.035f else 1f,
            label = "buttonScale",
        ).value
    } else {
        1f
    }
    val background = when {
        !enabled -> (if (v6Style) v6.raised else colors.surfaceRaised).copy(alpha = if (v6Style) .38f else .5f)
        v6Style && primary -> v6.action
        v6Style && showFocused -> if (v6Selected) v6.selectedFocusFill else v6.focusFill
        v6Style && v6Selected -> if (v6UnderlineOnlySelection) Color.Transparent else v6.selectedFocusFill
        v6Style && v6UnderlineOnlySelection -> Color.Transparent
        v6Style && outlined -> v6.underlay
        v6Style -> v6.sheet
        primary -> colors.gold
        showFocused -> Color(0xFF2A281B)
        outlined -> Color(0xFF151711)
        else -> Color(0xFF181914)
    }
    val textColor = contentColor ?: when {
        v6Style && primary -> v6.onAction
        v6Style && (accent || v6Selected) -> v6.action
        v6Style -> v6.text
        primary -> Color.Black
        accent -> colors.goldBright
        else -> colors.text
    }

    val borderWidth = when {
        v6Style -> if (showFocused) 0.dp else if (outlined) 1.dp else 0.dp
        showFocused && primary -> 0.dp
        showFocused -> 2.dp
        accent -> 1.5.dp
        outlined -> 1.dp
        else -> 0.dp
    }
    val borderColor = when {
        v6Style -> if (showFocused) Color.Transparent else if (outlined) v6.rule else Color.Transparent
        showFocused -> colors.goldBright
        accent -> colors.goldBright.copy(alpha = .88f)
        outlined -> colors.gold.copy(alpha = .42f)
        else -> Color.Transparent
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(
                if (animateScale) {
                    Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                } else Modifier,
            )
            .clip(shape)
            .then(if (background != Color.Transparent) Modifier.background(background) else Modifier)
            .then(
                if (v6Style) {
                    Modifier.v6FocusEdge(
                        shape = shape,
                        visible = showFocused,
                        unitDp = v6Metrics.unitDp,
                        isTelevision = adaptiveUi.isTelevision,
                    )
                } else {
                    Modifier.goldFocusEdge(shape = shape, visible = showFocused && primary)
                },
            )
            .then(
                if (borderWidth > 0.dp && borderColor != Color.Transparent) {
                    Modifier.border(width = borderWidth, color = borderColor, shape = shape)
                } else Modifier,
            )
            .then(
                if (v6Style && v6ActiveUnderline) {
                    Modifier.drawWithContent {
                        drawContent()
                        if (size.width > v6UnderlineInsetPx * 2f) {
                            drawRect(
                                color = v6.action,
                                topLeft = Offset(v6UnderlineInsetPx, size.height - v6UnderlinePx),
                                size = Size(size.width - v6UnderlineInsetPx * 2f, v6UnderlinePx),
                            )
                        }
                    }
                } else Modifier,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = v6BidiIsolate(text)
                if (v6Style) this.selected = v6Selected
            }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .then(
                if (onLongClick != null) {
                    Modifier.onPreviewKeyEvent { e -> if(enabled && e.type==KeyEventType.KeyDown && (e.key==Key.Enter||e.key==Key.DirectionCenter)){onLongClick();true}else false }
                } else Modifier,
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(
                horizontal = horizontalPaddingDp ?: if (compact) 12.dp else 21.dp,
                vertical = verticalPaddingDp ?: if (compact) 9.dp else 12.dp,
            ),
    ) {
        if (leadingIcon == null && trailingIcon == null) {
            Text(
                text = if (v6Style) v6BidiIsolate(text) else text,
                color = textColor,
                fontSize = textSizeValueSp ?: (textSizeSp ?: if (compact) 13 else 15).sp,
                lineHeight = textLineHeightSp?.sp ?: TextUnit.Unspecified,
                fontWeight = resolvedFontWeight,
                maxLines = textMaxLines,
            )
        } else {
            val resolvedIconSize = if (compact) 17.dp else 19.dp
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                leadingIcon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(resolvedIconSize),
                    )
                }
                Text(
                    text = if (v6Style) v6BidiIsolate(text) else text,
                    color = textColor,
                    fontSize = textSizeValueSp ?: (textSizeSp ?: if (compact) 13 else 15).sp,
                    lineHeight = textLineHeightSp?.sp ?: if (compact) 15.sp else 18.sp,
                    fontWeight = resolvedFontWeight,
                    maxLines = textMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
                trailingIcon?.let { icon ->
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = trailingIconTint ?: textColor,
                        modifier = Modifier.size(resolvedIconSize),
                    )
                }
            }
        }
    }
}

@Composable
fun NavRailButton(
    glyph: String,
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape(13.dp)
    val active = showFocused || selected
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (active) colors.gold.copy(alpha = if (showFocused) .25f else .13f) else Color.Transparent)
            .border(
                if (showFocused) 2.dp else 0.dp,
                if (showFocused) colors.goldBright else Color.Transparent,
                shape,
            )
            .semantics(mergeDescendants = true) { contentDescription = text }
            .onFocusChanged { focused = it.isFocused }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (active) colors.gold else colors.surfaceRaised),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, color = if (active) Color.Black else colors.textMuted, fontSize = 13.sp)
        }
        Text(
            text = text,
            color = if (active) colors.text else colors.textMuted,
            fontSize = 14.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun HulkTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color? = null,
    endActionSpace: Dp = 0.dp,
    v6Style: Boolean = false,
    denseV6: Boolean = false,
    // Opt-in inline clear action for migrated fields; unrelated callers keep their layout/semantics.
    onClear: (() -> Unit)? = null,
    clearContentDescription: String = "مسح النص",
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(
        when {
            denseV6 -> v6Metrics.unitDp.dp
            v6Style -> (v6Metrics.unitDp * 1.0f).coerceIn(12f, 20f).dp
            else -> 12.dp
        },
    )
    val fieldFontSize = if (denseV6) (v6Metrics.unitDp * 1.0f).sp else 15.sp

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        modifier = modifier
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (v6Style) Color(0xFF242423) else Color(0xFF12130F))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) {
                    if (v6Style) v6.action else colors.gold
                } else {
                    if (v6Style) v6.rule else colors.line
                },
                shape = shape,
            )
            .then(
                when {
                    denseV6 -> Modifier.heightIn(min = (v6Metrics.unitDp * 3.45f).dp)
                    v6Style -> Modifier.heightIn(min = (v6Metrics.unitDp * 3.45f).coerceIn(48f, 64f).dp)
                    else -> Modifier
                },
            )
            .padding(
                horizontal = when {
                    denseV6 -> (v6Metrics.unitDp * 1.1f).dp
                    v6Style -> (v6Metrics.unitDp * 1.1f).coerceIn(14f, 24f).dp
                    else -> 15.dp
                },
                vertical = when {
                    denseV6 -> (v6Metrics.unitDp * 0.6f).dp
                    v6Style -> (v6Metrics.unitDp * 0.6f).coerceIn(8f, 16f).dp
                    else -> 13.dp
                },
            ),
        singleLine = true,
        textStyle = TextStyle(
            color = if (v6Style) v6.text else colors.text,
            fontSize = fieldFontSize,
            textAlign = TextAlign.Start,
        ),
        cursorBrush = Brush.verticalGradient(
            listOf(
                if (v6Style) v6.action else colors.gold,
                if (v6Style) v6.action else colors.gold,
            ),
        ),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerField ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                @Composable
                fun LeadingIcon() {
                    leadingIcon?.let { icon ->
                        Spacer(Modifier.width(if (denseV6) (v6Metrics.unitDp * .8f).dp else 8.dp))
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = leadingIconTint ?: if (v6Style) v6.secondary else colors.textMuted,
                            modifier = Modifier.size(
                                if (denseV6) {
                                    (v6Metrics.unitDp * 1.47f).dp
                                } else if (v6Style) {
                                    (v6Metrics.unitDp * 1.15f).coerceIn(16f, 24f).dp
                                } else {
                                    18.dp
                                },
                            ),
                        )
                    }
                }
                if (denseV6) {
                    LeadingIcon()
                    // Astra dense Search keeps a breathing gap between the leading glyph and the
                    // right-aligned query/placeholder instead of letting them touch.
                    Spacer(Modifier.width((v6Metrics.unitDp * 0.55f).dp))
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(
                        text = label,
                        color = if (v6Style) v6.secondary else colors.textMuted,
                        fontSize = if (v6Style) fieldFontSize else 14.sp,
                    )
                    innerField()
                }
                if (!denseV6) LeadingIcon()
                if (onClear != null && value.isNotEmpty()) {
                    val clearSize = if (v6Style) {
                        (v6Metrics.unitDp * 1.55f).coerceIn(22f, 32f).dp
                    } else {
                        28.dp
                    }
                    Spacer(Modifier.width(if (v6Style) 6.dp else 4.dp))
                    Box(
                        modifier = Modifier
                            .size(clearSize)
                            // Inline clear keeps the text field's editing focus and keyboard
                            // ownership: it is clickable for touch/accessibility but not a
                            // separate D-pad focus target.
                            .focusProperties { canFocus = false }
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onClear)
                            .semantics { contentDescription = clearContentDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.v6_header_ic_close),
                            contentDescription = null,
                            tint = if (v6Style) v6.secondary else colors.textMuted,
                            modifier = Modifier.size(if (v6Style) 16.dp else 15.dp),
                        )
                    }
                }
                if (endActionSpace > 0.dp) {
                    Spacer(Modifier.width(endActionSpace))
                }
            }
        },
    )
}

@Composable
fun ErrorNotice(message: String, modifier: Modifier = Modifier) {
    val colors = LocalHulkColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.danger.copy(alpha = .12f))
            .border(1.dp, colors.danger.copy(alpha = .45f), RoundedCornerShape(12.dp))
            .padding(13.dp),
    ) {
        Text(text = message, color = Color(0xFFFFB5B0), fontSize = 13.sp, lineHeight = 20.sp)
    }
}

@Composable
fun LoadingRing(
    modifier: Modifier = Modifier,
    label: String? = null,
    constantRotation: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val transition = rememberInfiniteTransition(label = "loading")
    // The television Live channel-startup loader keeps a constant angular velocity; every other
    // caller preserves the existing default easing exactly.
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(
                durationMillis = 900,
                easing = if (constantRotation) LinearEasing else FastOutSlowInEasing,
            ),
        ),
        label = "loadingRotation",
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(Modifier.size(36.dp)) {
            drawArc(
                color = colors.gold,
                startAngle = rotation,
                sweepAngle = 265f,
                useCenter = false,
                topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                style = Stroke(4.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        if (label != null) {
            Spacer(Modifier.height(10.dp))
            Text(label, color = colors.textMuted, fontSize = 13.sp)
        }
    }
}

@Composable
fun CompactPosterCard(
    item: ContentItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val context = LocalContext.current
    val polishMovieCard = item.type == ContentType.MOVIE
    val displayTitle = remember(item.name) { v6DisplayTitle(item.name) }
    val metadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    val viewModel = remember(context) {
        context.findViewModelStoreOwner()?.let { owner -> ViewModelProvider(owner)[HulkViewModel::class.java] }
    }
    var verifiedMovieMetadata by remember(
        item.type,
        item.id,
        metadataOwner,
    ) {
        val cached = metadataStore.cached(metadataOwner, item)
        mutableStateOf(
            VerifiedMovieCardMetadata(
                quality = cached.quality,
                durationMs = cached.durationMs,
            ),
        )
    }
    LaunchedEffect(polishMovieCard, item.id, metadataOwner, viewModel) {
        if (polishMovieCard && viewModel != null) {
            viewModel.prefetchMovieCardMetadata(item) { quality, durationMs, _ ->
                verifiedMovieMetadata = VerifiedMovieCardMetadata(
                    quality = quality,
                    durationMs = durationMs,
                )
            }
        }
    }

    var focused by remember { mutableStateOf(false) }
    var artworkFailed by remember(item.posterUrl) { mutableStateOf(false) }
    var remoteLongPressHandled by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val scale = if (adaptiveUi.isTelevision) {
        1f
    } else {
        animateFloatAsState(if (showFocused) 1.04f else 1f, label = "posterScale").value
    }
    val focusTransform = if (adaptiveUi.isTelevision) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = if (showFocused) 14.dp.toPx() else 0f
        }
    }
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .then(focusTransform)
            .aspectRatio(2f / 3f)
            .clip(shape)
            .background(Color(0xFF15160F))
            .border(
                if (showFocused) 3.dp else 0.dp,
                if (focused) colors.goldBright else Color.Transparent,
                shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .onPreviewKeyEvent { event ->
                if (onLongClick == null || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                        !remoteLongPressHandled
                    ) {
                        remoteLongPressHandled = true
                        onLongClick()
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteLongPressHandled) onClick()
                    remoteLongPressHandled = false
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        if (!item.posterUrl.isNullOrBlank() && !artworkFailed) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = displayTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = rememberHulkPlaceholderPainter(),
                onError = { artworkFailed = true },
            )
        } else {
            HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.POSTER)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    if (polishMovieCard) {
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            .42f to Color.Transparent,
                            .62f to Color.Black.copy(alpha = .28f),
                            .76f to Color.Black.copy(alpha = .64f),
                            .90f to Color.Black.copy(alpha = .90f),
                            1f to Color.Black.copy(alpha = .98f),
                        )
                    } else {
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            .56f to Color.Transparent,
                            1f to Color.Black.copy(alpha = .96f),
                        )
                    },
                ),
        )
        if (polishMovieCard) {
            verifiedMovieMetadata.quality
                ?.takeIf(String::isNotBlank)
                ?.let { quality ->
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        MovieMetadataBadge(
                            text = quality,
                            modifier = Modifier
                                .align(AbsoluteAlignment.TopLeft)
                                .padding(7.dp),
                            filledAccent = true,
                        )
                    }
                }
        }
        if (isFavorite) {
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopRight)
                    .padding(7.dp)
                    .size(25.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = .78f))
                    .border(1.dp, Color.White.copy(alpha = .16f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("★", color = colors.goldBright, fontSize = 14.sp, fontWeight = FontWeight.Black)
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(if (polishMovieCard) 10.dp else 9.dp),
        ) {
            Text(
                text = v6BidiIsolate(displayTitle),
                color = Color.White,
                fontWeight = if (polishMovieCard) FontWeight.Black else FontWeight.Bold,
                fontSize = if (polishMovieCard && adaptiveUi.isTelevision) 13.sp else 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = if (polishMovieCard && adaptiveUi.isTelevision) 16.sp else 15.sp,
            )
            if (polishMovieCard) {
                val rating = compactMovieRating(item.rating)
                val duration = compactMovieDuration(verifiedMovieMetadata.durationMs)
                if (rating != null || duration != null) {
                    Spacer(Modifier.height(5.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                rating?.let {
                                    MovieMetadataBadge(
                                        text = "★ $it",
                                        accentText = true,
                                        compactHorizontalPadding = !adaptiveUi.isTelevision,
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                duration?.let {
                                    MovieMetadataBadge(
                                        text = it,
                                        compactHorizontalPadding = !adaptiveUi.isTelevision,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val meta = listOfNotNull(item.year, item.rating?.let { "★ $it" }).joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(meta, color = Color(0xFFE0D7B8), fontSize = 9.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun PosterCard(
    item: ContentItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) = CompactPosterCard(item, isFavorite, onClick, modifier, onLongClick)

/**
 * Truthful numeric-first count element: null for missing/zero data instead of a fabricated count.
 */
internal fun orderedCountNumber(count: Int): String? = count.takeIf { it > 0 }?.toString()

/**
 * Ordered aggregate count group: physical positions are icon (optional) LEFT, word MIDDLE and the
 * number RIGHT, so Arabic reading from the right is number, word, then the icon. The number is a
 * separate stable LTR element independent of the surrounding layout direction.
 */
@Composable
internal fun OrderedNumberWordInline(
    count: Int,
    word: String,
    fontSizeSp: Int,
    lineHeightSp: Int,
    textColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconSizeDp: Int = 0,
    iconTint: Color = Color.Unspecified,
    fontWeight: FontWeight = FontWeight.Bold,
) {
    val number = orderedCountNumber(count) ?: return
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            icon?.let { imageVector ->
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(iconSizeDp.dp),
                )
            }
            Text(
                text = word,
                color = textColor,
                fontSize = fontSizeSp.sp,
                lineHeight = lineHeightSp.sp,
                fontWeight = fontWeight,
                maxLines = 1,
            )
            Text(
                text = number,
                color = textColor,
                fontSize = fontSizeSp.sp,
                lineHeight = lineHeightSp.sp,
                fontWeight = fontWeight,
                maxLines = 1,
            )
        }
    }
}

/**
 * Ordered Series season-count group: number RIGHT, `موسم` MIDDLE, existing Layers icon LEFT.
 */
@Composable
internal fun SeriesSeasonCountInline(
    count: Int,
    iconSizeDp: Int,
    fontSizeSp: Int,
    lineHeightSp: Int,
    iconTint: Color,
    textColor: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier,
) {
    OrderedNumberWordInline(
        count = count,
        word = "موسم",
        fontSizeSp = fontSizeSp,
        lineHeightSp = lineHeightSp,
        textColor = textColor,
        modifier = modifier,
        icon = Icons.Rounded.Layers,
        iconSizeDp = iconSizeDp,
        iconTint = iconTint,
        fontWeight = fontWeight,
    )
}

/** Ordered Series aggregate count group: number RIGHT, fixed singular word MIDDLE, no icon. */
@Composable
internal fun SeriesEpisodeCountInline(
    count: Int,
    word: String = "حلقة",
    fontSizeSp: Int,
    lineHeightSp: Int,
    textColor: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier,
) {
    OrderedNumberWordInline(
        count = count,
        word = word,
        fontSizeSp = fontSizeSp,
        lineHeightSp = lineHeightSp,
        textColor = textColor,
        modifier = modifier,
        fontWeight = fontWeight,
    )
}

/**
 * Passive numeric badge over boxed artwork, opposite the saved-favorite heart. [text] is the short
 * visible number; [contentDescription] keeps the full accessible phrase. It never changes the card
 * measurement and is not a separate focus or click target.
 */
data class BoxedCardArtworkBadge(
    val text: String,
    val contentDescription: String,
)

/**
 * Horizon Gold V6 Continue Watching resume row: 1.56:1 thumbnail at the physical right with the
 * saved-progress fill on its bottom edge and title/identity/remaining-time copy to its left. The
 * title is formatted display-only; the source history identity is never rewritten. Removal stays
 * on the row's existing long-press semantics without a separate visible control or focus target.
 */
@Composable
internal fun V6ContinueWatchingCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: (() -> Unit)? = null,
    identityText: String? = null,
    reserveIdentitySlot: Boolean = true,
    onRemoveRequested: ((HistoryEntry, Boolean) -> Unit)? = null,
) {
    val v6 = LocalHulkV6Colors.current
    val metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    val density = LocalDensity.current
    val unit = metrics.unitDp
    val family = sa.hulksa.player.ui.adaptive.astraFamily(
        metrics.usableWidthDp, metrics.usableHeightDp, metrics.isTelevision, metrics.hasFeatureData,
    )
    val phone = family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.PHONE ||
        family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.PHONE_FLAT
    var focused by remember(entry.key) { mutableStateOf(false) }
    var artworkFailed by remember(entry.key, entry.posterUrl) { mutableStateOf(false) }
    var remoteLongPressHandled by remember(entry.key) { mutableStateOf(false) }
    val canDismiss = !entry.isLive
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val cardCornerRadiusDp = (unit * 1.0f).coerceIn(10f, 20f)
    val shape = RoundedCornerShape(cardCornerRadiusDp.dp)
    val thumbShape = RoundedCornerShape((unit * 0.92f).coerceIn(10f, 18f).dp)
    // Keep the complete resume row inside the measured TV focus edge/keyline and rounded
    // corners in both normal and focused states. The inset depends only on card metrics.
    val tvFocusInsetDp = v6CardTvFooterFocusInsetDp(
        unitDp = unit,
        density = density.density,
        isTelevision = adaptiveUi.isTelevision,
        cornerRadiusDp = cardCornerRadiusDp,
    ).dp
    val displayTitle = v6DisplayTitle(historyPrimaryTitle(entry))
    // Restored pre-V6 Continue Watching/Recent card typography roles (IBM Plex, platform sp).
    val isTv = adaptiveUi.isTelevision
    val titleFontSize = if (isTv) 12.sp else 11.sp
    val titleLineHeight = if (isTv) 15.sp else 14.sp
    val metaFontSize = if (isTv) 10.sp else 9.sp
    val metaLineHeight = if (isTv) 12.sp else 11.sp
    val playedFraction = movieRecentPlayedFraction(entry.positionMs, entry.durationMs)
    val elapsed = movieRecentElapsedText(entry.positionMs)
    val total = movieRecentTotalText(entry.durationMs)
    val timeText = if (total.isNullOrBlank()) elapsed else "\u2066$elapsed / $total\u2069"
    val primaryMeta = identityText?.trim()?.takeIf(String::isNotBlank)
        ?: timeText.takeIf(String::isNotBlank)
    val remainingMinutes = if (entry.durationMs > entry.positionMs && entry.durationMs > 0L) {
        ((entry.durationMs - entry.positionMs + 59_999L) / 60_000L).toInt()
    } else null
    val etaText = remainingMinutes?.takeIf { it > 0 }?.let { "تبقى $it د" }
    val requestRemoval: (Boolean) -> Unit = { remote ->
        if (canDismiss) {
            if (onRemoveRequested != null) onRemoveRequested(entry, remote)
        }
    }
    val cardRowSurface = family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.FOLD ||
        (
            family == sa.hulksa.player.ui.adaptive.AstraDeviceFamily.TABLET &&
                metrics.usableHeightDp <= metrics.usableWidthDp
            )
    Row(
        modifier = modifier
            .then(
                if (cardRowSurface) {
                    Modifier
                        .clip(shape)
                        .background(v6.utility)
                        .border(1.dp, v6.rule, shape)
                        .padding((unit * 0.43f).coerceIn(5f, 10f).dp)
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .clip(shape)
                .v6FocusEdge(shape, showFocused, unit, adaptiveUi.isTelevision)
                .semantics(mergeDescendants = true) { contentDescription = displayTitle }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused?.invoke()
                }
                .onPreviewKeyEvent { event ->
                    if (!canDismiss || onRemoveRequested == null || !event.nativeKeyEvent.isRemoteSelectKey()) {
                        false
                    } else if (event.type == KeyEventType.KeyDown) {
                        if (
                            (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                            !remoteLongPressHandled
                        ) {
                            remoteLongPressHandled = true
                            requestRemoval(true)
                        }
                        true
                    } else if (event.type == KeyEventType.KeyUp) {
                        if (!remoteLongPressHandled) onClick()
                        remoteLongPressHandled = false
                        true
                    } else {
                        false
                    }
                }
                .focusable()
                .combinedClickable(
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = if (canDismiss && onRemoveRequested != null) ({ requestRemoval(false) }) else null,
                )
                .padding(tvFocusInsetDp),
        ) {
            val thumbWidth = maxWidth * if (cardRowSurface) 0.41f else 0.45f
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // DOM order in the RTL shell: thumbnail physical right, copy grows to the left.
                Box(
                    modifier = Modifier
                        .width(thumbWidth)
                        .aspectRatio(1.56f)
                        .clip(thumbShape)
                        .background(v6.raised),
                ) {
                    if (!entry.posterUrl.isNullOrBlank() && !artworkFailed) {
                        AsyncImage(
                            model = entry.posterUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            placeholder = rememberHulkPlaceholderPainter(),
                            onError = { artworkFailed = true },
                        )
                    } else {
                        HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.WIDE)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height((unit * 0.27f).coerceIn(3f, 6f).dp)
                            .background(Color(0x61FFF6D6)),
                    ) {
                        PhysicalLeftProgressFill(fraction = playedFraction, color = v6.action)
                    }
                }
                Spacer(Modifier.width((unit * 1.0f).coerceIn(8f, 22f).dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = (unit * 0.2f).dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = v6BidiIsolate(displayTitle),
                        color = v6.text,
                        fontSize = titleFontSize,
                        lineHeight = titleLineHeight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (primaryMeta != null) {
                        Spacer(Modifier.height((unit * 0.2f).dp))
                        Text(
                            text = v6BidiIsolate(primaryMeta),
                            color = v6.label,
                            fontSize = metaFontSize,
                            lineHeight = metaLineHeight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else if (reserveIdentitySlot) {
                        Spacer(Modifier.height(if (isTv) 12.dp else 11.dp))
                    }
                    if (etaText != null) {
                        Text(
                            text = v6BidiIsolate(etaText),
                            color = v6.action,
                            fontSize = metaFontSize,
                            lineHeight = metaLineHeight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shared accepted boxed catalog card: square artwork plus a fixed two-line title and one metadata
 * footer slot. Movies and Series supply their own truthful footer metadata while geometry, focus,
 * long-press favorite, fallback artwork and reserved footer slots stay identical.
 *
 * [footerMetadata] replaces the accepted rating/season content inside that same single metadata
 * row (it never appends a row), and [artworkBadge] draws a passive numeric mark inside the square
 * artwork. Both default to null so every existing caller keeps its exact appearance.
 */
@Composable
internal fun BoxedCatalogCard(
    item: ContentItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    artworkHeightDp: Dp? = null,
    onFooterHeightMeasured: ((Int) -> Unit)? = null,
    footerPrimary: String?,
    footerSecondary: String?,
    footerSecondaryIcon: ImageVector,
    footerSeasonCount: Int? = null,
    footerAction: (@Composable () -> Unit)? = null,
    footerMetadata: (@Composable () -> Unit)? = null,
    artworkBadge: BoxedCardArtworkBadge? = null,
    artworkFallbackUrl: String? = null,
    catalogPresentation: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val artworkCandidates = remember(item.posterUrl, artworkFallbackUrl) {
        boxedCardArtworkCandidates(item.posterUrl, artworkFallbackUrl)
    }
    var failedArtworkUrls by remember(item.type, item.id) {
        mutableStateOf<Set<String>>(emptySet())
    }
    LaunchedEffect(artworkCandidates) {
        failedArtworkUrls = retainedBoxedCardArtworkFailures(
            candidates = artworkCandidates,
            failedUrls = failedArtworkUrls,
        )
    }
    val activeArtworkUrl = activeBoxedCardArtwork(artworkCandidates, failedArtworkUrls)
    val displayTitle = v6DisplayTitle(item.name)
    var remoteLongPressHandled by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val scale = if (adaptiveUi.isTelevision) {
        1f
    } else {
        animateFloatAsState(if (showFocused) 1.035f else 1f, label = "movieBoxedScale").value
    }
    val focusTransform = if (adaptiveUi.isTelevision) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = if (showFocused) 14.dp.toPx() else 0f
        }
    }
    val shape = RoundedCornerShape(if (adaptiveUi.isTelevision) 12.dp else 10.dp)
    val rating = footerPrimary
    val duration = footerSecondary
    val secondSecondaryPresent = footerSeasonCount != null || duration != null
    Column(
        modifier = modifier
            .then(focusTransform)
            .clip(shape)
            .background(Color(0xFF10110C))
            .goldFocusEdge(shape = shape, visible = showFocused && adaptiveUi.isTelevision)
            .border(
                width = if (showFocused) 2.dp else 1.dp,
                color = if (showFocused) {
                    colors.goldBright
                } else {
                    Color.White.copy(alpha = if (catalogPresentation) .06f else .10f)
                },
                shape = shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .onPreviewKeyEvent { event ->
                if (onLongClick == null || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                        !remoteLongPressHandled
                    ) {
                        remoteLongPressHandled = true
                        onLongClick()
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteLongPressHandled) onClick()
                    remoteLongPressHandled = false
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics(mergeDescendants = true) { contentDescription = displayTitle },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .then(
                    // Accepted normal geometry is the square artwork. The override is the
                    // constraint-aware compact fallback for unusually short usable windows
                    // and is never passed by the accepted TV/phone catalog paths.
                    if (artworkHeightDp != null) {
                        Modifier.height(artworkHeightDp)
                    } else {
                        Modifier.aspectRatio(1f)
                    },
                ),
        ) {
            if (activeArtworkUrl != null) {
                AsyncImage(
                    model = activeArtworkUrl,
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = rememberHulkPlaceholderPainter(),
                    onError = {
                        failedArtworkUrls = failedArtworkUrls + activeArtworkUrl
                    },
                )
            } else {
                HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.POSTER)
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            .78f to Color.Transparent,
                            1f to Color(0xFF12130E),
                        ),
                    ),
            )
            if (isFavorite) {
                Box(
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopRight)
                        .padding(7.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = .78f))
                        .border(1.dp, Color.White.copy(alpha = .16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = colors.gold,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            artworkBadge?.let { badge ->
                // Same geometry as the accepted saved-heart badge, on the opposite physical corner.
                // It is inside the square artwork, so it cannot change the card measurement.
                // R12 appearance follows the notification counter (goldBright body, black numeral,
                // 1dp background border); the 24dp/7dp geometry is the accepted badge's, not the
                // notification badge's 18dp box, so its text offset is not copied.
                Box(
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopLeft)
                        .padding(7.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colors.goldBright)
                        .border(1.dp, colors.background, CircleShape)
                        .clearAndSetSemantics { contentDescription = badge.contentDescription },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badge.text,
                        color = Color.Black,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF12130E))
                .onSizeChanged { onFooterHeightMeasured?.invoke(it.height) }
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (footerMetadata != null) {
                // R11 footer balance: the probe keeps the accepted R10 content height (two title
                // line boxes + 5dp + one metadata line), while the real one/two-line title and the
                // caller's episode line sit as one tight group centered inside it. The card
                // measurement therefore stays exactly the accepted series-card height.
                val titleFontSize = if (adaptiveUi.isTelevision) 12.sp else 11.sp
                val titleLineHeight = if (adaptiveUi.isTelevision) 15.sp else 14.sp
                val titleStyle = LocalTextStyle.current.copy(
                    fontSize = titleFontSize,
                    lineHeight = titleLineHeight,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Box(Modifier.fillMaxWidth()) {
                    Column(Modifier.clearAndSetSemantics { }) {
                        Text(
                            text = "\u00A0\n\u00A0",
                            style = titleStyle,
                            color = Color.Transparent,
                            maxLines = 2,
                            minLines = 2,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "\u00A0",
                            color = Color.Transparent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            minLines = 1,
                        )
                    }
                    Column(
                        modifier = Modifier.matchParentSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = v6BidiIsolate(displayTitle),
                            color = colors.text,
                            style = titleStyle,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(3.dp))
                        footerMetadata()
                    }
                }
            } else {
                val titleFontSize = if (adaptiveUi.isTelevision) 12.sp else 11.sp
                val titleLineHeight = if (adaptiveUi.isTelevision) 15.sp else 14.sp
                val catalogTitleSlotHeight = if (catalogPresentation) {
                    // Measure the real two-line layout instead of multiplying the nominal line
                    // height: scaled fonts add line-box metrics above 2 * lineHeight, and a
                    // too-short fixed slot collapses two-line titles to a single ellipsized line.
                    val titleProbeStyle = LocalTextStyle.current.copy(
                        fontSize = titleFontSize,
                        lineHeight = titleLineHeight,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    val slotPx = rememberTextMeasurer().measure(
                        text = "\u00A0\n\u00A0",
                        style = titleProbeStyle,
                        maxLines = 2,
                    ).size.height
                    with(LocalDensity.current) { slotPx.toDp() }
                } else {
                    null
                }
                if (catalogTitleSlotHeight != null) {
                    // Bounded catalog polish: preserve the accepted two-line title capacity and
                    // fixed metadata slot while anchoring the measured title to the slot bottom,
                    // eliminating the excessive blank gap beneath short titles and aligning
                    // titles/metadata consistently across each row.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(catalogTitleSlotHeight),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Text(
                            text = v6BidiIsolate(displayTitle),
                            color = colors.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = titleFontSize,
                            lineHeight = titleLineHeight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Text(
                        text = v6BidiIsolate(displayTitle),
                        color = colors.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = titleFontSize,
                        lineHeight = titleLineHeight,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(5.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (rating != null) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = colors.gold,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = rating.orEmpty(),
                            color = if (rating != null) colors.text else Color.Transparent,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            minLines = 1,
                        )
                        if (rating != null && secondSecondaryPresent) {
                            Spacer(Modifier.width(7.dp))
                            Box(
                                Modifier
                                    .width(1.dp)
                                    .height(11.dp)
                                    .background(Color.White.copy(alpha = .18f)),
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                        if (footerSeasonCount != null) {
                            SeriesSeasonCountInline(
                                count = footerSeasonCount,
                                iconSizeDp = 12,
                                fontSizeSp = 10,
                                lineHeightSp = 12,
                                iconTint = colors.gold,
                                textColor = colors.text,
                            )
                        } else {
                            if (duration != null) {
                                Icon(
                                    imageVector = footerSecondaryIcon,
                                    contentDescription = null,
                                    tint = colors.gold,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                text = duration.orEmpty(),
                                color = if (duration != null) colors.text else Color.Transparent,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                minLines = 1,
                            )
                        }
                    }
                }
            }
            if (footerAction != null) {
                Spacer(Modifier.height(4.dp))
                footerAction()
            }
        }
    }

}

/**
 * Owner-approved Movies catalog card: square artwork area with natural crop plus one fixed footer.
 *
 * Every card reserves exactly two title lines (a one-line title leaves the second line blank) and
 * an identical metadata row even when values are missing, so loading/cached metadata arrival and
 * missing values never change neighboring card geometry. Warm-gold star/clock/heart icons sit on
 * the physical left of their ivory values.
 */
@Composable
fun MoviesCatalogBoxedCard(
    item: ContentItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    artworkHeightDp: Dp? = null,
    onFooterHeightMeasured: ((Int) -> Unit)? = null,
    footerAction: (@Composable () -> Unit)? = null,
    catalogPresentation: Boolean = false,
) {
    val context = LocalContext.current
    val metadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    val viewModel = remember(context) {
        context.findViewModelStoreOwner()?.let { owner -> ViewModelProvider(owner)[HulkViewModel::class.java] }
    }
    var verifiedMovieMetadata by remember(item.id, metadataOwner) {
        val cached = metadataStore.cached(metadataOwner, item)
        mutableStateOf(
            VerifiedMovieCardMetadata(
                quality = cached.quality,
                durationMs = cached.durationMs,
                artworkUrl = cached.artworkUrl,
            ),
        )
    }
    val metadataGeneration = remember { longArrayOf(0L) }
    LaunchedEffect(item.id, metadataOwner, viewModel) {
        if (viewModel != null) {
            val owner = metadataOwner ?: return@LaunchedEffect
            val generation = ++metadataGeneration[0]
            viewModel.prefetchMovieCardMetadata(item) { quality, durationMs, artworkUrl ->
                if (
                    movieCardMetadataResultIsCurrent(
                        requestGeneration = generation,
                        currentGeneration = metadataGeneration[0],
                        requestedOwner = owner,
                        currentOwner = metadataStore.currentOwner(),
                    )
                ) {
                    verifiedMovieMetadata = VerifiedMovieCardMetadata(
                        quality = quality,
                        durationMs = durationMs,
                        artworkUrl = artworkUrl,
                    )
                }
            }
        }
    }

    BoxedCatalogCard(
        item = item,
        isFavorite = isFavorite,
        onClick = onClick,
        modifier = modifier,
        onLongClick = onLongClick,
        onFocused = onFocused,
        artworkHeightDp = artworkHeightDp,
        onFooterHeightMeasured = onFooterHeightMeasured,
        artworkFallbackUrl = verifiedMovieMetadata.artworkUrl,
        footerPrimary = compactMovieRating(item.rating),
        footerSecondary = compactMovieDuration(verifiedMovieMetadata.durationMs),
        footerSecondaryIcon = Icons.Rounded.Schedule,
        footerAction = footerAction,
        catalogPresentation = catalogPresentation,
    )
}

/**
 * Series catalog card: the shared boxed geometry with the real Series metadata footer
 * (rating and verified season count only; missing data stays an empty reserved slot).
 */
@Composable
fun SeriesCatalogBoxedCard(
    item: ContentItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    artworkHeightDp: Dp? = null,
    onFooterHeightMeasured: ((Int) -> Unit)? = null,
    footerAction: (@Composable () -> Unit)? = null,
    footerMetadata: (@Composable () -> Unit)? = null,
    artworkBadge: BoxedCardArtworkBadge? = null,
    catalogPresentation: Boolean = false,
) {
    require(item.type == ContentType.SERIES)
    val context = LocalContext.current
    val metadataStore = remember(context) { SeriesCardMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    var metadata by remember(item.id, metadataOwner) {
        mutableStateOf(metadataStore.cached(metadataOwner, item.id))
    }
    LaunchedEffect(item.id, metadataOwner, metadataStore) {
        val owner = metadataOwner ?: return@LaunchedEffect
        val loaded = metadataStore.metadata(owner, item.id)
        metadataStore.publishIfCurrent(owner) { metadata = loaded }
    }
    val seasonCount = metadata.seasonCount?.takeIf { it > 0 }
    BoxedCatalogCard(
        item = item,
        isFavorite = isFavorite,
        onClick = onClick,
        modifier = modifier,
        onLongClick = onLongClick,
        onFocused = onFocused,
        artworkHeightDp = artworkHeightDp,
        onFooterHeightMeasured = onFooterHeightMeasured,
        footerPrimary = compactSeriesCardRating(item.rating),
        footerSecondary = null,
        footerSecondaryIcon = Icons.Rounded.Layers,
        footerSeasonCount = seasonCount,
        footerAction = footerAction,
        footerMetadata = footerMetadata,
        artworkBadge = artworkBadge,
        catalogPresentation = catalogPresentation,
    )
}

private fun compactSeriesCardRating(raw: String?): String? = v6DisplayRating(raw)



@Composable
fun HistoryCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val layoutDirection = LocalLayoutDirection.current
    val viewModel = remember(context) {
        context.findViewModelStoreOwner()?.let { owner -> ViewModelProvider(owner)[HulkViewModel::class.java] }
    }
    val canDismiss = !entry.isLive
    var focused by remember(entry.key) { mutableStateOf(false) }
    var artworkFailed by remember(entry.posterUrl) { mutableStateOf(false) }
    var remoteLongPressHandled by remember(entry.key) { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val scale = if (adaptiveUi.isTelevision) {
        1f
    } else {
        animateFloatAsState(if (showFocused) 1.035f else 1f, label = "historyScale").value
    }
    val focusTransform = if (adaptiveUi.isTelevision) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    }
    val shape = RoundedCornerShape(if (adaptiveUi.isTelevision) 14.dp else 12.dp)
    val progress = if (entry.durationMs > 0L) {
        (entry.positionMs.toFloat() / entry.durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val primaryTitle = v6DisplayTitle(
        if (entry.streamKind.equals("series", ignoreCase = true)) {
            historyPrimaryTitle(entry)
        } else {
            entry.title
        },
    )
    val metadata = historyMetadata(entry)
    val episodeTitle = if (adaptiveUi.isTelevision) null else usefulEpisodeTitle(entry)
    val dismissFromContinueWatching: (Boolean) -> Unit = { moveFocusFirst ->
        if (canDismiss && viewModel != null) {
            if (moveFocusFirst) {
                val forward = if (layoutDirection == LayoutDirection.Rtl) FocusDirection.Left else FocusDirection.Right
                val backward = if (layoutDirection == LayoutDirection.Rtl) FocusDirection.Right else FocusDirection.Left
                val movedToNeighbor = focusManager.moveFocus(forward) || focusManager.moveFocus(backward)
                if (!movedToNeighbor) {
                    focusManager.moveFocus(FocusDirection.Up)
                }
            }
            viewModel.removeHistoryEntry(entry.key)
        }
    }
    Box(
        modifier = modifier
            .then(focusTransform)
            .aspectRatio(16f / 9f)
            .clip(shape)
            .background(Color(0xFF15160F))
            .border(if (showFocused) 2.dp else 0.dp, if (showFocused) colors.goldBright else Color.Transparent, shape)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke()
            }
            .onPreviewKeyEvent { event ->
                if (!canDismiss || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                        !remoteLongPressHandled
                    ) {
                        remoteLongPressHandled = true
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (remoteLongPressHandled) {
                        dismissFromContinueWatching(true)
                    } else {
                        onClick()
                    }
                    remoteLongPressHandled = false
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = if (canDismiss) ({ dismissFromContinueWatching(false) }) else null,
            ),
    ) {
        if (!entry.posterUrl.isNullOrBlank() && !artworkFailed) {
            AsyncImage(
                model = entry.posterUrl,
                contentDescription = primaryTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { artworkFailed = true },
            )
        } else {
            HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.WIDE)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        .40f to Color.Transparent,
                        .66f to Color.Black.copy(alpha = .38f),
                        .84f to Color.Black.copy(alpha = .78f),
                        1f to Color.Black.copy(alpha = .96f),
                    ),
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = if (adaptiveUi.isTelevision) 12.dp else 10.dp, vertical = if (adaptiveUi.isTelevision) 10.dp else 9.dp),
        ) {
            Text(
                text = v6BidiIsolate(primaryTitle),
                color = Color.White,
                fontSize = if (adaptiveUi.isTelevision) 12.sp else 12.sp,
                lineHeight = if (adaptiveUi.isTelevision) 14.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = if (adaptiveUi.isTelevision) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(if (adaptiveUi.isTelevision) 4.dp else 3.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (metadata.time.isNotBlank()) {
                        Text(
                            metadata.time,
                            color = colors.goldBright,
                            fontSize = if (adaptiveUi.isTelevision) 11.sp else 9.sp,
                            lineHeight = if (adaptiveUi.isTelevision) 13.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "·",
                            color = colors.goldBright,
                            fontSize = if (adaptiveUi.isTelevision) 11.sp else 9.sp,
                            lineHeight = if (adaptiveUi.isTelevision) 13.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        metadata.label,
                        color = colors.goldBright,
                        fontSize = if (adaptiveUi.isTelevision) 11.sp else 9.sp,
                        lineHeight = if (adaptiveUi.isTelevision) 13.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (episodeTitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    episodeTitle,
                    color = Color.White.copy(alpha = .82f),
                    fontSize = if (adaptiveUi.isTelevision) 9.sp else 8.sp,
                    lineHeight = if (adaptiveUi.isTelevision) 11.sp else 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(if (adaptiveUi.isTelevision) 7.dp else 5.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (adaptiveUi.isTelevision) 5.dp else 3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = .28f)),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(colors.goldBright),
                )
            }
        }
    }
}

/**
 * Movie-only Recent time text. Elapsed always comes from the authoritative saved position; the
 * total is appended only for a real positive stored duration so an unknown total never invents
 * data. Numeric groups stay LTR through [formatHistoryTime].
 */
internal fun movieRecentTimeText(positionMs: Long, durationMs: Long): String {
    val elapsed = formatHistoryTime(positionMs)
    return if (durationMs > 0L) {
        "$elapsed / ${formatHistoryTime(durationMs)}"
    } else {
        elapsed
    }
}

/** Elapsed part of the approved Recent time group; the numeric value stays internally LTR. */
internal fun movieRecentElapsedText(positionMs: Long): String = formatHistoryTime(positionMs)

/** Total part of the approved Recent time group; null when no real positive duration is stored. */
internal fun movieRecentTotalText(durationMs: Long): String? =
    if (durationMs > 0L) formatHistoryTime(durationMs) else null

/**
 * Shared Episodes/Series Recent time group reused by [BoxedHistoryCard] and the Series episode
 * card footer. Forced LTR keeps elapsed then total in numeric reading order, and separate layout
 * elements keep the warm-gold clock physically LEFT of the time so the Arabic layout direction
 * can never move the icon right of the time or reverse the two values. A blank [elapsedText]
 * keeps the same measured height with invisible content (stable footer) instead of collapsing it.
 */
/** Pure compact-width decision for [RecentTimeRow]: full LTR values must reflow, never clip. */
internal fun recentTimeRowNeedsReflow(
    availableWidthPx: Int,
    iconWidthPx: Int,
    gapWidthPx: Int,
    elapsedWidthPx: Int,
    separatorWidthPx: Int,
    totalWidthPx: Int?,
): Boolean {
    if (totalWidthPx == null) return false
    val required = iconWidthPx.coerceAtLeast(0) + gapWidthPx.coerceAtLeast(0) +
        elapsedWidthPx.coerceAtLeast(0) + separatorWidthPx.coerceAtLeast(0) +
        totalWidthPx.coerceAtLeast(0)
    return required > availableWidthPx.coerceAtLeast(0)
}

@Composable
internal fun RecentTimeRow(
    elapsedText: String,
    totalText: String?,
    iconSize: Dp,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    valueColor: Color = LocalHulkColors.current.text,
) {
    val colors = LocalHulkColors.current
    val hasTime = elapsedText.isNotBlank()
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val baseStyle = LocalTextStyle.current.copy(
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = FontWeight.Bold,
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val availableWidthPx = with(density) { maxWidth.roundToPx() }
            val iconWidthPx = with(density) { iconSize.roundToPx() }
            val iconGapPx = with(density) { 4.dp.roundToPx() }
            val elapsedWidthPx = textMeasurer.measure(
                elapsedText,
                style = baseStyle,
                maxLines = 1,
            ).size.width
            val totalWidthPx = totalText
                ?.takeIf { it.isNotBlank() }
                ?.let { text ->
                    textMeasurer.measure(text, style = baseStyle, maxLines = 1).size.width
                }
            val separatorLabel = " / "
            val separatorWidthPx = textMeasurer.measure(
                separatorLabel,
                style = baseStyle,
                maxLines = 1,
            ).size.width
            val reflow = recentTimeRowNeedsReflow(
                availableWidthPx = availableWidthPx,
                iconWidthPx = iconWidthPx,
                gapWidthPx = iconGapPx,
                elapsedWidthPx = elapsedWidthPx,
                separatorWidthPx = separatorWidthPx,
                totalWidthPx = totalWidthPx,
            )
            if (!reflow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = if (hasTime) colors.gold else Color.Transparent,
                        modifier = Modifier.size(iconSize),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = elapsedText,
                        color = if (hasTime) valueColor else Color.Transparent,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        minLines = 1,
                    )
                    if (totalText != null && totalWidthPx != null) {
                        Text(
                            text = " / ",
                            color = valueColor,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            minLines = 1,
                        )
                        Text(
                            text = totalText,
                            color = valueColor,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            minLines = 1,
                        )
                    }
                }
            } else {
                // Compact reflow: keep the clock on the physical left of LTR elapsed text and move
                // the complete total to its own full-width line instead of reducing type or clipping.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (hasTime) colors.gold else Color.Transparent,
                            modifier = Modifier.size(iconSize),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (hasTime) "$elapsedText /" else "",
                            color = if (hasTime) valueColor else Color.Transparent,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            minLines = 1,
                            softWrap = false,
                        )
                    }
                    Text(
                        text = totalText.orEmpty(),
                        color = valueColor,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        minLines = 1,
                        softWrap = true,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Movie-only Recent played fraction. Invalid totals yield an empty (muted) track instead of a
 * fabricated minimum; legitimate fractions are clamped and a tiny value stays tiny.
 */
internal fun movieRecentPlayedFraction(positionMs: Long, durationMs: Long): Float {
    if (durationMs <= 0L) return 0f
    return (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

/**
 * Physical-left fill origin for every watched-progress indicator (Continue Watching, inline
 * Details resume strips and the Resume decision dialog). Absolute alignment is
 * direction-independent, so the gold segment always starts at the physical left and grows
 * rightward exactly like the player timeline under both RTL and LTR.
 */
internal val physicalLeftProgressAlignment: Alignment = AbsoluteAlignment.CenterLeft

/**
 * One production played-fill atom shared by the Continue Watching card, the Movie/Series inline
 * Details resume strip and the Movie/Series Resume dialog. The caller owns the track; this atom
 * only paints the truthful fraction from the physical left with no layout-direction inversion.
 */
@Composable
internal fun BoxScope.PhysicalLeftProgressFill(
    fraction: Float,
    color: Color,
) {
    Box(
        Modifier
            .align(physicalLeftProgressAlignment)
            .fillMaxWidth(fraction.coerceIn(0f, 1f))
            .fillMaxHeight()
            .background(color),
    )
}

/** Real Series season/episode identity for the Recent card; null when the entry carries none. */
internal fun seriesHistoryIdentityText(entry: HistoryEntry): String? {
    val season = entry.season ?: return null
    val episode = entry.episodeNumber ?: return null
    return "الموسم $season • الحلقة $episode"
}

/**
 * Shared boxed Recent card (Movies and Series). Reuses the approved catalog card chrome (square
 * artwork, common two-line title area and identical footer paddings) and replaces the catalog
 * metadata row with the authoritative saved time and a thin informational progress track. The
 * warm-gold clock sits physically LEFT of the LTR numeric group; the gold played segment starts at
 * the physical LEFT and grows rightward, matching the player timeline under RTL and LTR.
 * `identityText`/`reserveIdentitySlot` add the Series season/episode line without changing the
 * Movie footer. No rating, seek thumb, fake minimum fill or extra playback/delete control.
 * When [onRemoveRequested] is supplied, Home owns removal/focus/input completion; otherwise the
 * legacy card-local removal behavior (including the pre-removal focus move) remains unchanged.
 */
@Composable
fun BoxedHistoryCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocused: (() -> Unit)? = null,
    onFocusLost: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    artworkHeightDp: Dp? = null,
    onFooterHeightMeasured: ((Int) -> Unit)? = null,
    identityText: String? = null,
    reserveIdentitySlot: Boolean = false,
    onRemoveRequested: ((HistoryEntry, Boolean) -> Unit)? = null,
    catalogPresentation: Boolean = false,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val layoutDirection = LocalLayoutDirection.current
    val viewModel = remember(context) {
        context.findViewModelStoreOwner()?.let { owner -> ViewModelProvider(owner)[HulkViewModel::class.java] }
    }
    val canDismiss = !entry.isLive
    var focused by remember(entry.key) { mutableStateOf(false) }
    var artworkFailed by remember(entry.posterUrl) { mutableStateOf(false) }
    var remoteLongPressHandled by remember(entry.key) { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val scale = if (adaptiveUi.isTelevision) {
        1f
    } else {
        animateFloatAsState(if (showFocused) 1.035f else 1f, label = "movieHistoryScale").value
    }
    val focusTransform = if (adaptiveUi.isTelevision) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = if (showFocused) 14.dp.toPx() else 0f
        }
    }
    val shape = RoundedCornerShape(if (adaptiveUi.isTelevision) 12.dp else 10.dp)
    val title = historyPrimaryTitle(entry)
    val displayTitle = v6DisplayTitle(title)
    val playedFraction = movieRecentPlayedFraction(entry.positionMs, entry.durationMs)
    val requestRemoval: (Boolean) -> Unit = { remote ->
        if (canDismiss) {
            if (onRemoveRequested != null) {
                onRemoveRequested(entry, remote)
            } else if (viewModel != null) {
                if (remote) {
                    val forward = if (layoutDirection == LayoutDirection.Rtl) FocusDirection.Left else FocusDirection.Right
                    val backward = if (layoutDirection == LayoutDirection.Rtl) FocusDirection.Right else FocusDirection.Left
                    val movedToNeighbor = focusManager.moveFocus(forward) || focusManager.moveFocus(backward)
                    if (!movedToNeighbor) {
                        focusManager.moveFocus(FocusDirection.Up)
                    }
                }
                viewModel.removeHistoryEntry(entry.key)
            }
        }
    }
    Column(
        modifier = modifier
            .then(focusTransform)
            .clip(shape)
            .background(Color(0xFF10110C))
            .goldFocusEdge(shape = shape, visible = showFocused && adaptiveUi.isTelevision)
            .border(
                width = if (showFocused) 2.dp else 1.dp,
                color = if (showFocused) {
                    colors.goldBright
                } else {
                    Color.White.copy(alpha = if (catalogPresentation) .06f else .10f)
                },
                shape = shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused?.invoke() else onFocusLost?.invoke()
            }
            .onPreviewKeyEvent { event ->
                if (!canDismiss || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (event.nativeKeyEvent.repeatCount == 0 && !event.nativeKeyEvent.isLongPress) {
                        // A fresh press clears any stale guard left when the shell consumed the
                        // previous removal's KeyUp. No time-based lock is involved.
                        remoteLongPressHandled = false
                    }
                    if (
                        (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                        !remoteLongPressHandled
                    ) {
                        remoteLongPressHandled = true
                        requestRemoval(true)
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteLongPressHandled) onClick()
                    remoteLongPressHandled = false
                    true
                } else {
                    false
                }
            }
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester).focusable(enabled = true)
                } else {
                    Modifier
                },
            )
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = if (canDismiss) ({ requestRemoval(false) }) else null,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .then(
                    // Accepted normal geometry is the square artwork; the override is the
                    // constraint-aware compact fallback for short usable windows only.
                    if (artworkHeightDp != null) {
                        Modifier.height(artworkHeightDp)
                    } else {
                        Modifier.aspectRatio(1f)
                    },
                ),
        ) {
            if (!entry.posterUrl.isNullOrBlank() && !artworkFailed) {
                AsyncImage(
                    model = entry.posterUrl,
                    contentDescription = displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { artworkFailed = true },
                )
            } else {
                HulkFallbackArtwork(Modifier.fillMaxSize(), HulkArtworkSurface.POSTER)
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            .78f to Color.Transparent,
                            1f to Color(0xFF12130E),
                        ),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF12130E))
                .onSizeChanged { onFooterHeightMeasured?.invoke(it.height) }
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val historyTitleFontSize = if (adaptiveUi.isTelevision) 12.sp else 11.sp
            val historyTitleLineHeight = if (adaptiveUi.isTelevision) 15.sp else 14.sp
            val catalogTitleSlotHeight = if (catalogPresentation) {
                // Measured two-line height (see BoxedCatalogCard): preserves capacity at 150%+.
                val titleProbeStyle = LocalTextStyle.current.copy(
                    fontSize = historyTitleFontSize,
                    lineHeight = historyTitleLineHeight,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                val slotPx = rememberTextMeasurer().measure(
                    text = "\u00A0\n\u00A0",
                    style = titleProbeStyle,
                    maxLines = 2,
                ).size.height
                with(LocalDensity.current) { slotPx.toDp() }
            } else {
                null
            }
            if (catalogTitleSlotHeight != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(catalogTitleSlotHeight),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Text(
                        text = v6BidiIsolate(displayTitle),
                        color = colors.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = historyTitleFontSize,
                        lineHeight = historyTitleLineHeight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Text(
                    text = v6BidiIsolate(displayTitle),
                    color = colors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = historyTitleFontSize,
                    lineHeight = historyTitleLineHeight,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
            if (reserveIdentitySlot || !identityText.isNullOrBlank()) {
                Spacer(Modifier.height(3.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = identityText.orEmpty(),
                        color = colors.gold,
                        fontSize = if (adaptiveUi.isTelevision) 10.sp else 9.sp,
                        lineHeight = if (adaptiveUi.isTelevision) 12.sp else 11.sp,
                        fontWeight = FontWeight.Bold,
                        // Complete season/episode identity wraps on compact cards instead of
                        // losing the episode number to a single clipped line.
                        maxLines = Int.MAX_VALUE,
                        minLines = 1,
                        softWrap = true,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
            RecentTimeRow(
                elapsedText = movieRecentElapsedText(entry.positionMs),
                totalText = movieRecentTotalText(entry.durationMs),
                iconSize = 12.dp,
                fontSize = 10.sp,
                lineHeight = 12.sp,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (adaptiveUi.isTelevision) 4.dp else 3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = .16f)),
            ) {
                PhysicalLeftProgressFill(
                    fraction = playedFraction,
                    color = colors.gold,
                )
            }
        }
    }
}

/**
 * Row-level measured title layout for the two Home channel rows only. [maxLines] is the actual
 * wrapped line count of the longest name in the row at the current width/font scale and
 * [slotHeight] is the measured title+live-footer content height so every card in the row keeps
 * identical outer geometry without a fixed four-line reservation.
 */
data class V6ChannelRowTitleLayout(
    val maxLines: Int,
    val slotHeight: Dp,
    val footerSingleLine: Boolean = true,
)

internal fun homeChannelTitleFontSizeSp(isTv: Boolean): Float = if (isTv) 12f else 11f
internal fun homeChannelTitleLineHeightSp(isTv: Boolean): Float = if (isTv) 15f else 14f
internal fun homeChannelLiveFontSizeSp(isTv: Boolean): Float = if (isTv) 10f else 9f
internal fun homeChannelLiveLineHeightSp(isTv: Boolean): Float = if (isTv) 12f else 11f
internal fun homeChannelLiveIconDp(isTv: Boolean): Float = if (isTv) 12f else 11f
internal const val HOME_CHANNEL_TITLE_FOOTER_GAP_DP = 3f
internal const val HOME_CHANNEL_LIVE_ICON_GAP_DP = 4f
internal const val HOME_CHANNEL_QUALITY_GAP_DP = 2.5f
internal const val HOME_CHANNEL_FOOTER_WRAP_GAP_DP = 2f

/**
 * Home channel-row live-icon pulse: one short focus/touch pulse only when system animations are
 * enabled. Reduced-motion (animator scale 0 / animations disabled) stays fully static.
 */
@SuppressLint("NewApi")
internal fun v6ChannelRowMotionEnabled(context: Context): Boolean = runCatching {
    android.animation.ValueAnimator.areAnimatorsEnabled() &&
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) > 0f
}.getOrDefault(true)

/**
 * Home live channel card: 16:9 contained channel artwork, the real channel name and the
 * «بث مباشر» caption in one centered footer. Live cards never grow a VOD duration, rating or
 * resume footer. Focus uses the shared boxed-card treatment inside stable bounds; the favorite
 * badge and long-press behavior match the accepted boxed VOD card family. The last-channel
 * variant passes no favorite state and no long-press, preserving its open-only behavior.
 */
@Composable
fun LiveChannelHomeCard(
    name: String,
    artworkUrl: String?,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onFocused: (() -> Unit)? = null,
    footerAction: (@Composable () -> Unit)? = null,
    // Scoped opt-in for Favorites/Search mixed grids. Standalone Home/Live callers keep the
    // accepted 16:9 logo card; these grids need the Movies/Series boxed outer geometry so VOD
    // and channel cards align. The channel logo stays contained (Fit), never cropped.
    boxedCatalogGeometry: Boolean = false,
    artworkHeightDp: Dp? = null,
    onFooterHeightMeasured: ((Int) -> Unit)? = null,
    // Home channel rows: shared display-only cleaning/metadata split and one unified
    // deep-charcoal surface; other Live/Favorites/Search callers keep their presentation.
    channelRowPresentation: Boolean = false,
    channelTitleLayout: V6ChannelRowTitleLayout? = null,
) {
    val colors = LocalHulkColors.current
    val v6 = LocalHulkV6Colors.current
    val adaptiveUi = LocalAdaptiveUi.current
    val context = LocalContext.current
    // Home favorite-live/popular-live use the opt-in display-only card formatter (leading provider
    // tags and standalone RAW/resolution markers cleaned, explicit quality kept for the footer);
    // all other callers retain the frozen build-78 channel display formatter and raw Live TV data.
    val homePresentation = remember(name, channelRowPresentation) {
        if (channelRowPresentation) v6HomeChannelCardPresentation(name) else null
    }
    val channelDisplay = remember(name, channelRowPresentation) {
        if (channelRowPresentation) null else v6DisplayChannel(name)
    }
    val visibleName = if (channelRowPresentation) {
        homePresentation?.title.orEmpty()
    } else {
        channelDisplay?.text.orEmpty()
    }
    val homeQuality = if (channelRowPresentation) homePresentation?.quality else null
    val channelPulseNode = remember { ChannelLivePulseNode() }
    val channelRowMotionEnabled = remember(channelRowPresentation) {
        channelRowPresentation && v6ChannelRowMotionEnabled(context)
    }
    fun triggerTouchPulse() {
        if (!channelRowPresentation || !channelRowMotionEnabled) return
        channelPulseNode.startPulse()
    }
    val channelLogoSurface = if (channelRowPresentation) v6.end else Color(0xFF15160F)
    val cardSurface = if (channelRowPresentation) v6.end else Color(0xFF10110C)
    val footerSurface = if (channelRowPresentation) v6.end else Color(0xFF12130E)
    val logoPlaceholder = if (channelRowPresentation) {
        remember(channelLogoSurface) { ColorPainter(channelLogoSurface) }
    } else {
        rememberHulkPlaceholderPainter()
    }
    var focused by remember { mutableStateOf(false) }
    var artworkFailed by remember(artworkUrl) { mutableStateOf(false) }
    var remoteLongPressHandled by remember(name) { mutableStateOf(false) }
    // One short 180ms rise / 220ms fall pulse per card focus entry or touch activation, timed by
    // the attached draw node's retained bounded Choreographer callback (no per-frame snapshot
    // writes, state, layers, recomposition or coroutine resumption); reduced motion is static.
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val scale = if (adaptiveUi.isTelevision) {
        1f
    } else {
        animateFloatAsState(if (showFocused) 1.035f else 1f, label = "liveChannelHomeScale").value
    }
    val focusTransform = if (adaptiveUi.isTelevision) {
        Modifier
    } else {
        Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = if (showFocused) 14.dp.toPx() else 0f
        }
    }
    val shape = RoundedCornerShape(if (adaptiveUi.isTelevision) 12.dp else 10.dp)
    Column(
        modifier = modifier
            .then(focusTransform)
            .clip(shape)
            .background(cardSurface)
            .then(if (channelRowPresentation) Modifier.testTag("home-channel-card") else Modifier)
            .goldFocusEdge(shape = shape, visible = showFocused && adaptiveUi.isTelevision)
            .border(
                width = if (showFocused) 2.dp else 1.dp,
                color = if (showFocused) {
                    colors.goldBright
                } else {
                    Color.White.copy(alpha = if (channelRowPresentation) .06f else .10f)
                },
                shape = shape,
            )
            .onFocusChanged {
                val gainedFocus = it.isFocused && !focused
                val lostFocus = !it.isFocused && focused
                focused = it.isFocused
                if (lostFocus) {
                    channelPulseNode.stopPulse()
                } else if (gainedFocus && channelRowMotionEnabled) {
                    channelPulseNode.startPulse()
                }
                if (gainedFocus) {
                    onFocused?.invoke()
                }
            }
            .onPreviewKeyEvent { event ->
                if (onLongClick == null || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        (event.nativeKeyEvent.repeatCount > 0 || event.nativeKeyEvent.isLongPress) &&
                        !remoteLongPressHandled
                    ) {
                        remoteLongPressHandled = true
                        onLongClick()
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteLongPressHandled) {
                        triggerTouchPulse()
                        onClick()
                    }
                    remoteLongPressHandled = false
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = {
                    triggerTouchPulse()
                    onClick()
                },
                onLongClick = onLongClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (boxedCatalogGeometry) {
                        if (artworkHeightDp != null) {
                            Modifier.height(artworkHeightDp)
                        } else {
                            Modifier.aspectRatio(1f)
                        }
                    } else {
                        Modifier.aspectRatio(16f / 9f)
                    },
                )
                .background(channelLogoSurface),
            contentAlignment = Alignment.Center,
        ) {
            if (channelRowPresentation) {
                // r04k visual-only polish: one softly rounded, subtly darker integrated logo well
                // inside the same unified deep-charcoal card surface. Balanced padding + centered
                // ContentScale.Fit keep every logo proportion complete and optically centered.
                val wellShape = RoundedCornerShape(if (adaptiveUi.isTelevision) 10.dp else 9.dp)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(9.dp)
                        .clip(wellShape)
                        .background(v6.underlay.copy(alpha = 0.55f))
                        .border(1.dp, v6.utility, wellShape)
                        .testTag("home-channel-logo-well"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!artworkUrl.isNullOrBlank() && !artworkFailed) {
                        AsyncImage(
                            model = artworkUrl,
                            contentDescription = if (channelRowPresentation) null else channelDisplay?.text,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .testTag("home-channel-logo-artwork"),
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.Center,
                            placeholder = logoPlaceholder,
                            onError = { artworkFailed = true },
                        )
                    } else {
                        BrandLogo(
                            modifier = Modifier
                                .fillMaxWidth(0.46f)
                                .aspectRatio(1f)
                                .graphicsLayer { alpha = .55f },
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            } else if (!artworkUrl.isNullOrBlank() && !artworkFailed) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = channelDisplay?.text,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    contentScale = ContentScale.Fit,
                    placeholder = logoPlaceholder,
                    onError = { artworkFailed = true },
                )
            } else {
                Image(
                    painter = rememberHulkPlaceholderPainter(),
                    contentDescription = "NEO 4K",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
            if (isFavorite) {
                Box(
                    modifier = Modifier
                        .align(AbsoluteAlignment.TopRight)
                        .padding(7.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = .78f))
                        .border(1.dp, Color.White.copy(alpha = .16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = colors.gold,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(footerSurface)
                .then(
                    if (boxedCatalogGeometry && onFooterHeightMeasured != null) {
                        Modifier.onSizeChanged { onFooterHeightMeasured(it.height) }
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (channelRowPresentation) {
                val layout = channelTitleLayout
                val isTvCard = adaptiveUi.isTelevision
                val titleLineHeight = homeChannelTitleLineHeightSp(isTvCard).sp
                val slot = layout?.slotHeight ?: Dp.Unspecified
                val maxTitleLines = layout?.maxLines ?: Int.MAX_VALUE
                val liveFontSize = homeChannelLiveFontSizeSp(isTvCard).sp
                val liveLineHeight = homeChannelLiveLineHeightSp(isTvCard).sp
                val liveIconSize = homeChannelLiveIconDp(isTvCard).dp
                val footerSingleLine = layout?.footerSingleLine ?: true
                val footerContent: @Composable () -> Unit = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clearAndSetSemantics { contentDescription = visibleName },
                        ) {
                            Text(
                                text = v6BidiIsolate(visibleName),
                                color = v6.text,
                                fontWeight = FontWeight.Bold,
                                fontSize = homeChannelTitleFontSizeSp(isTvCard).sp,
                                lineHeight = titleLineHeight,
                                maxLines = maxTitleLines,
                                softWrap = true,
                                overflow = if (layout != null) TextOverflow.Clip else TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home-channel-title"),
                            )
                        }
                        Spacer(Modifier.height(HOME_CHANNEL_TITLE_FOOTER_GAP_DP.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            if (footerSingleLine) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home-channel-live-footer"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.v6_ic_broadcast),
                                        contentDescription = null,
                                        tint = Color(0xFFFF4E55),
                                        modifier = Modifier
                                            .size(liveIconSize)
                                            .then(Modifier.channelLivePulse(channelPulseNode))
                                            .testTag("home-channel-live-icon"),
                                    )
                                    Spacer(Modifier.width(HOME_CHANNEL_LIVE_ICON_GAP_DP.dp))
                                    Text(
                                        text = v6BidiIsolate("بث مباشر"),
                                        color = v6.secondary,
                                        fontSize = liveFontSize,
                                        lineHeight = liveLineHeight,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.testTag("home-channel-live-label"),
                                    )
                                    if (homeQuality != null) {
                                        Spacer(Modifier.width(HOME_CHANNEL_QUALITY_GAP_DP.dp))
                                        Text(
                                            text = "·",
                                            color = v6.hint,
                                            fontSize = liveFontSize,
                                            lineHeight = liveLineHeight,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("home-channel-quality-dot"),
                                        )
                                        Spacer(Modifier.width(HOME_CHANNEL_QUALITY_GAP_DP.dp))
                                        Text(
                                            text = v6BidiIsolate(homeQuality),
                                            color = v6.secondary,
                                            fontSize = liveFontSize,
                                            lineHeight = liveLineHeight,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("home-channel-quality"),
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("home-channel-live-footer"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.v6_ic_broadcast),
                                            contentDescription = null,
                                            tint = Color(0xFFFF4E55),
                                            modifier = Modifier
                                                .size(liveIconSize)
                                                .then(Modifier.channelLivePulse(channelPulseNode))
                                                .testTag("home-channel-live-icon"),
                                        )
                                        Spacer(Modifier.width(HOME_CHANNEL_LIVE_ICON_GAP_DP.dp))
                                        Text(
                                            text = v6BidiIsolate("بث مباشر"),
                                            color = v6.secondary,
                                            fontSize = liveFontSize,
                                            lineHeight = liveLineHeight,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            modifier = Modifier.testTag("home-channel-live-label"),
                                        )
                                    }
                                    if (homeQuality != null) {
                                        Spacer(Modifier.height(HOME_CHANNEL_FOOTER_WRAP_GAP_DP.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            // RTL Row: first child sits physically right, so dot then
                                            // quality keeps quality physically left, matching single-line.
                                            Text(
                                                text = "·",
                                                color = v6.hint,
                                                fontSize = liveFontSize,
                                                lineHeight = liveLineHeight,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                modifier = Modifier.testTag("home-channel-quality-dot"),
                                            )
                                            Spacer(Modifier.width(HOME_CHANNEL_QUALITY_GAP_DP.dp))
                                            Text(
                                                text = v6BidiIsolate(homeQuality),
                                                color = v6.secondary,
                                                fontSize = liveFontSize,
                                                lineHeight = liveLineHeight,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                modifier = Modifier.testTag("home-channel-quality"),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (layout != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(slot)
                            .testTag("home-channel-title-slot"),
                        contentAlignment = Alignment.Center,
                    ) { footerContent() }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home-channel-title-slot"),
                    ) { footerContent() }
                }
            } else {
                Text(
                    text = v6BidiIsolate(visibleName),
                    color = colors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (adaptiveUi.isTelevision) 12.sp else 11.sp,
                    lineHeight = if (adaptiveUi.isTelevision) 15.sp else 14.sp,
                    maxLines = if (boxedCatalogGeometry) 2 else 1,
                    minLines = if (boxedCatalogGeometry) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(if (boxedCatalogGeometry) 5.dp else 3.dp))
                Text(
                    text = "بث مباشر",
                    color = colors.textMuted,
                    fontSize = if (boxedCatalogGeometry) 10.sp else if (adaptiveUi.isTelevision) 10.sp else 9.sp,
                    fontWeight = if (boxedCatalogGeometry) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    minLines = 1,
                )
            }
            if (footerAction != null) {
                Spacer(Modifier.height(4.dp))
                footerAction()
            }
        }
    }
}

/**
 * Draw-only pulse modifier for the Home channel live icon. Frame updates come from one retained
 * bounded Choreographer callback that writes a plain field and calls `invalidateDraw()` on the
 * attached node instead of writing a snapshot state or resuming a coroutine every frame, so the
 * single 180/220ms pulse never creates a layer, recomposes the card, or triggers snapshot apply
 * work; reduced-motion callers never start the pulse. The 0.14 scale matches the accepted pulse.
 */
private class ChannelLivePulseNode : Modifier.Node(), DrawModifierNode {
    private var pulse = 0f
    private var animating = false
    private var startFrameNanos = 0L
    private var lastDrawFrameNanos = Long.MIN_VALUE
    // The callback evaluates the exact 180/220ms envelope at elapsed time; draw invalidation is
    // coalesced to >=30ms intervals (~33Hz) so the tiny icon pulse stays visually intact without
    // forcing a full Compose redraw on every 16ms host frame.
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!animating) return
            if (startFrameNanos == 0L) startFrameNanos = frameTimeNanos
            val elapsedMs = ((frameTimeNanos - startFrameNanos) / 1_000_000f).coerceAtLeast(0f)
            val due = lastDrawFrameNanos == Long.MIN_VALUE ||
                elapsedMs <= 0.01f || elapsedMs >= 400f ||
                frameTimeNanos - lastDrawFrameNanos >= 30_000_000L
            if (due) {
                lastDrawFrameNanos = frameTimeNanos
                setPulse(
                    if (elapsedMs <= 180f) {
                        (elapsedMs / 180f).coerceIn(0f, 1f)
                    } else {
                        (1f - FastOutSlowInEasing.transform(
                            ((elapsedMs - 180f) / 220f).coerceIn(0f, 1f),
                        )).coerceIn(0f, 1f)
                    },
                )
            }
            if (elapsedMs < 400f) {
                Choreographer.getInstance().postFrameCallback(this)
            } else {
                animating = false
                setPulse(0f)
            }
        }
    }

    fun startPulse() {
        val choreographer = Choreographer.getInstance()
        choreographer.removeFrameCallback(frameCallback)
        startFrameNanos = 0L
        lastDrawFrameNanos = Long.MIN_VALUE
        animating = true
        setPulse(0f)
        choreographer.postFrameCallback(frameCallback)
    }

    fun stopPulse() {
        animating = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        setPulse(0f)
    }

    override fun onDetach() {
        stopPulse()
    }

    fun setPulse(value: Float) {
        if (pulse != value) {
            pulse = value
            if (isAttached) invalidateDraw()
        }
    }

    override fun ContentDrawScope.draw() {
        val scale = 1f + 0.14f * pulse
        if (scale == 1f) {
            drawContent()
        } else {
            val content = this
            withTransform({ scale(scale, scale) }) {
                content.drawContent()
            }
        }
    }
}

private class ChannelLivePulseElement(
    private val node: ChannelLivePulseNode,
) : ModifierNodeElement<ChannelLivePulseNode>() {
    override fun create(): ChannelLivePulseNode = node
    override fun update(node: ChannelLivePulseNode) = Unit
    override fun equals(other: Any?): Boolean = other is ChannelLivePulseElement && other.node === node
    override fun hashCode(): Int = System.identityHashCode(node)
}

private fun Modifier.channelLivePulse(node: ChannelLivePulseNode): Modifier =
    then(ChannelLivePulseElement(node))

/**
 * Row-local remote SELECT latch. A fresh initial KeyDown starts a new gesture and clears the
 * latch, so a row that survives a failed removal cannot swallow the next independent short SELECT.
 * Repeats/long-press events still produce exactly one action; the release resets the latch when it
 * reaches the row (the shell guard may own that release after a removal).
 */
internal class RemoteSelectGestureLatch {
    private var longPressHandled = false

    /** Returns true exactly once for the long-press/repeat transition of the current gesture. */
    fun onKeyDown(repeatCount: Int, isLongPress: Boolean): Boolean {
        if (repeatCount == 0 && !isLongPress) longPressHandled = false
        if ((repeatCount > 0 || isLongPress) && !longPressHandled) {
            longPressHandled = true
            return true
        }
        return false
    }

    /** Returns true when the release belongs to a consumed long press. */
    fun onKeyUp(): Boolean {
        val handled = longPressHandled
        longPressHandled = false
        return handled
    }
}

@Composable
fun ChannelListItem(
    item: ContentItem,
    selected: Boolean,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onRemoteLongClick: (() -> Unit)? = null,
) {
    val colors = LocalHulkColors.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val remoteSelectLatch = remember { RemoteSelectGestureLatch() }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape(11.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(
                when {
                    showFocused -> colors.gold.copy(alpha = .16f)
                    selected -> colors.gold.copy(alpha = .10f)
                    else -> Color(0xFF14150F)
                },
            )
            .border(
                width = when {
                    showFocused -> 2.dp
                    selected -> 1.dp
                    else -> 1.dp
                },
                color = when {
                    showFocused -> colors.goldBright
                    selected -> colors.gold.copy(alpha = .50f)
                    else -> Color.White.copy(alpha = .08f)
                },
                shape = shape,
            )
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .onPreviewKeyEvent { event ->
                val remoteLongClick = onRemoteLongClick ?: onLongClick
                if (remoteLongClick == null || !event.nativeKeyEvent.isRemoteSelectKey()) {
                    false
                } else if (event.type == KeyEventType.KeyDown) {
                    if (
                        remoteSelectLatch.onKeyDown(
                            repeatCount = event.nativeKeyEvent.repeatCount,
                            isLongPress = event.nativeKeyEvent.isLongPress,
                        )
                    ) {
                        remoteLongClick()
                    }
                    true
                } else if (event.type == KeyEventType.KeyUp) {
                    if (!remoteSelectLatch.onKeyUp()) onClick()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        val channelDisplayName = remember(item.name) { v6DisplayChannelName(item.name) }
        ChannelLogo(item, Modifier.size(48.dp))
        Text(
            text = v6BidiIsolate(channelDisplayName),
            color = colors.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = when {
                    isFavorite -> colors.gold
                    showFocused -> colors.goldBright
                    else -> colors.textMuted
                },
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
fun ChannelLogo(
    item: ContentItem,
    modifier: Modifier = Modifier,
) {
    var imageFailed by remember(item.posterUrl) { mutableStateOf(false) }
    var imageLoaded by remember(item.posterUrl) { mutableStateOf(false) }
    val colors = LocalHulkColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (imageLoaded && !imageFailed) Color(0xFFF0EEE7) else colors.background)
            .border(1.dp, Color.White.copy(alpha = .18f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (!item.posterUrl.isNullOrBlank() && !imageFailed) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = v6DisplayChannelName(item.name),
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentScale = ContentScale.Fit,
                placeholder = rememberHulkPlaceholderPainter(),
                onSuccess = { imageLoaded = true },
                onError = { imageFailed = true },
            )
        } else {
            Image(
                painter = rememberHulkPlaceholderPainter(),
                contentDescription = "NEO 4K",
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

private fun AndroidKeyEvent.isRemoteSelectKey(): Boolean =
    keyCode == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_ENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_SPACE

private tailrec fun Context.findViewModelStoreOwner(): ViewModelStoreOwner? = when (this) {
    is ViewModelStoreOwner -> this
    is ContextWrapper -> baseContext.findViewModelStoreOwner()
    else -> null
}

@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    val adaptiveUi = LocalAdaptiveUi.current
    val heroToken = remember(text) { decodeHomeHeroMetadataToken(text) }
    if (heroToken == null || !adaptiveUi.isTelevision) {
        InfoPillBox(text = heroToken?.label ?: text, modifier = modifier)
        return
    }

    val context = LocalContext.current
    val metadataStore = remember(context) { HomeHeroMetadataStore.get(context) }
    val metadataOwner = metadataStore.currentOwner()
    var metadata by remember(heroToken.type, heroToken.contentId, metadataOwner) {
        mutableStateOf(metadataStore.cached(metadataOwner, heroToken.type, heroToken.contentId))
    }
    LaunchedEffect(heroToken.type, heroToken.contentId, metadataOwner) {
        val owner = metadataOwner ?: return@LaunchedEffect
        val cached = metadataStore.cached(owner, heroToken.type, heroToken.contentId)
        metadataStore.publishIfCurrent(owner) { metadata = cached }
        val loaded = metadataStore.metadata(owner, heroToken.type, heroToken.contentId)
        metadataStore.publishIfCurrent(owner) { metadata = loaded }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InfoPillBox(heroToken.label.ifBlank { if (heroToken.type == ContentType.MOVIE) "فيلم" else "مسلسل" })
        when (heroToken.type) {
            ContentType.MOVIE -> {
                compactMovieDuration(metadata.durationMs)?.let { InfoPillBox(it) }
                metadata.quality?.takeIf(String::isNotBlank)?.let { InfoPillBox("الجودة $it") }
            }
            ContentType.SERIES -> {
                metadata.episodeCount?.takeIf { it > 0 }?.let { InfoPillBox("$it حلقة") }
                metadata.seasonCount?.takeIf { it > 0 }?.let { InfoPillBox("$it موسم") }
                metadata.quality?.takeIf(String::isNotBlank)?.let { InfoPillBox("الجودة $it") }
            }
            ContentType.LIVE -> Unit
        }
    }
}

@Composable
private fun InfoPillBox(text: String, modifier: Modifier = Modifier) {
    val colors = LocalHulkColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = .46f))
            .border(1.dp, colors.line.copy(alpha = .72f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(text, color = colors.textMuted, fontSize = 11.sp, maxLines = 1)
    }
}

internal fun historyPrimaryTitle(entry: HistoryEntry): String {
    if (!entry.streamKind.equals("series", ignoreCase = true)) return entry.title
    return entry.seriesTitle
        ?.trim()
        ?.takeIf(String::isNotBlank)
        ?: entry.title
            .substringBefore(" · ")
            .trim()
            .takeIf(String::isNotBlank)
        ?: entry.title
}

private data class HistoryMetadata(
    val label: String,
    val time: String,
)

private fun historyMetadata(entry: HistoryEntry): HistoryMetadata {
    if (entry.isLive) return HistoryMetadata(label = "بث مباشر", time = "")

    val elapsed = formatHistoryTime(entry.positionMs)
    val time = if (entry.durationMs > 0L) {
        "$elapsed / ${formatHistoryTime(entry.durationMs)}"
    } else {
        elapsed
    }

    val label = if (entry.streamKind.equals("series", ignoreCase = true)) {
        val (season, episodeNumber) = historyEpisodeNumbers(entry)
        listOfNotNull(
            season?.let { "S${latinInt(it)}" },
            episodeNumber?.let { "E${latinInt(it)}" },
        ).joinToString(" · ").ifBlank { "مسلسل" }
    } else {
        "فيلم"
    }

    return HistoryMetadata(label = label, time = time)
}

private fun historyEpisodeNumbers(entry: HistoryEntry): Pair<Int?, Int?> {
    var season = entry.season
    var episodeNumber = entry.episodeNumber
    if (!entry.streamKind.equals("series", ignoreCase = true) || (season != null && episodeNumber != null)) {
        return season to episodeNumber
    }

    val source = listOfNotNull(entry.episodeTitle, entry.title)
        .joinToString(" ")
        .toLatinDigits()
    val patterns = listOf(
        Regex("""\bS\s*(\d{1,3})\s*[-._· ]*E(?:P)?\s*(\d{1,4})\b""", RegexOption.IGNORE_CASE),
        Regex("""\bSeason\s*(\d{1,3})\s*[-._· ]*(?:Episode|Ep|E)\s*(\d{1,4})\b""", RegexOption.IGNORE_CASE),
        Regex("""الموسم\s*(\d{1,3}).{0,12}الحلقة\s*(\d{1,4})""", RegexOption.IGNORE_CASE),
        Regex("""\b(\d{1,3})\s*[xX]\s*(\d{1,4})\b"""),
    )
    for (pattern in patterns) {
        val match = pattern.find(source) ?: continue
        if (season == null) season = match.groupValues.getOrNull(1)?.toIntOrNull()
        if (episodeNumber == null) episodeNumber = match.groupValues.getOrNull(2)?.toIntOrNull()
        if (season != null || episodeNumber != null) break
    }
    return season to episodeNumber
}

private fun usefulEpisodeTitle(entry: HistoryEntry): String? {
    if (!entry.streamKind.equals("series", ignoreCase = true)) return null
    val title = entry.episodeTitle
        ?.trim()
        ?.takeIf(String::isNotBlank)
        ?: entry.title.substringAfter(" · ", "").trim().takeIf(String::isNotBlank)
        ?: return null
    val seriesTitle = historyPrimaryTitle(entry)
    if (title.equals(seriesTitle, ignoreCase = true)) return null
    val normalized = title.toLatinDigits()
    if (Regex("""^(?:episode|ep|الحلقة)\s*\d+$""", RegexOption.IGNORE_CASE).matches(normalized)) return null
    return v6DisplayTitle(title)
}

private fun String.toLatinDigits(): String = buildString(length) {
    for (character in this@toLatinDigits) {
        append(
            when (character) {
                in '٠'..'٩' -> ('0'.code + character.code - '٠'.code).toChar()
                in '۰'..'۹' -> ('0'.code + character.code - '۰'.code).toChar()
                else -> character
            },
        )
    }
}

private fun latinInt(value: Int): String = String.format(Locale.US, "%d", value)

private fun formatHistoryTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0L) / 1000L
    return if (seconds >= 3600L) {
        String.format(
            Locale.US,
            "%d:%02d:%02d",
            seconds / 3600L,
            (seconds % 3600L) / 60L,
            seconds % 60L,
        )
    } else {
        String.format(Locale.US, "%02d:%02d", seconds / 60L, seconds % 60L)
    }
}

/**
 * Horizon Gold V6 vertical category/selector row (P03a/P03b shared).
 *
 * Full provider names wrap naturally (no artificial maxLines/ellipsis). Selection is a
 * persistent gold label + physical-right marker; focus adds the inset pale edge and dark
 * inner separator without moving neighbors. Caller-owned focus modifiers and selection
 * callbacks are preserved.
 */
internal const val V6_CATEGORY_ROW_HORIZONTAL_PADDING_U = 0.45f
internal const val V6_CATEGORY_ROW_CONTENT_GAP_U = 0.36f

@Composable
internal fun V6CategoryRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    isTv: Boolean = false,
    tightSpacing: Boolean = false,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    val v6 = LocalHulkV6Colors.current
    val v6Metrics = LocalV6AdaptiveMetrics.current
    val adaptiveUi = LocalAdaptiveUi.current
    var focused by remember { mutableStateOf(false) }
    val showFocused = focused && adaptiveUi.showFocusHighlights
    val shape = RoundedCornerShape((v6Metrics.unitDp * 0.8f).coerceIn(9f, 16f).dp)
    val unit = v6Metrics.unitDp
    val displayLabel = v6DisplayCategoryName(label)
    val horizontalPadding = if (tightSpacing) unit * V6_CATEGORY_ROW_HORIZONTAL_PADDING_U else unit * 1.0f
    val contentGap = if (tightSpacing) unit * V6_CATEGORY_ROW_CONTENT_GAP_U else unit * 0.91f
    val verticalPadding = unit * 0.83f
    val labelWeight = if (isTv) {
        if (selected) FontWeight.SemiBold else FontWeight.Medium
    } else {
        FontWeight.Bold
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("v6-category-row")
            .clip(shape)
            .background(
                when {
                    !enabled -> v6.raised.copy(alpha = 0.38f)
                    showFocused && selected -> v6.selectedFocusFill
                    showFocused -> v6.categoryFocus
                    selected -> v6.tint
                    else -> Color.Transparent
                },
            )
            .then(
                if (selected) {
                    Modifier.drawWithContent {
                        drawContent()
                        // V6 persistent selection stripe on the physical right edge (26%-74%).
                        val markerWidth = (unit * 0.23f).dp.toPx().coerceAtLeast(2f)
                        val radius = markerWidth / 2f
                        val top = size.height * 0.26f
                        val bottom = size.height * 0.74f
                        drawRoundRect(
                            color = v6.action,
                            topLeft = Offset(size.width - markerWidth, top),
                            size = Size(markerWidth, (bottom - top).coerceAtLeast(markerWidth)),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                        )
                    }
                } else Modifier,
            )
            .v6FocusEdge(
                shape = shape,
                visible = showFocused,
                unitDp = unit,
                isTelevision = adaptiveUi.isTelevision,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = displayLabel
                this.selected = selected
            }
            .onFocusChanged {
                focused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(
                horizontal = horizontalPadding.dp,
                vertical = verticalPadding.dp,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = (unit * 3.35f - (verticalPadding * 2f)).coerceAtLeast(20f).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(contentGap.dp),
        ) {
            when {
                iconRes != null -> Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) v6.action else v6.secondary,
                    modifier = Modifier.size((unit * 1.55f).coerceIn(18f, 28f).dp),
                )
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) v6.action else v6.secondary,
                    modifier = Modifier.size((unit * 1.55f).coerceIn(18f, 28f).dp),
                )
            }
            Text(
                text = v6BidiIsolate(displayLabel),
                color = when {
                    !enabled -> v6.hint
                    selected -> v6.action
                    else -> v6.text
                },
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = labelWeight,
                maxLines = Int.MAX_VALUE,
                softWrap = true,
                textAlign = TextAlign.Right,
                modifier = Modifier.weight(1f),
            )
            if (trailing != null) {
                // Intrinsic trailing width: each actual grouped count reserves only its own
                // glyphs; the Row's trailing slot still shares one common physical-left edge.
                trailing()
            }
        }
    }
}
