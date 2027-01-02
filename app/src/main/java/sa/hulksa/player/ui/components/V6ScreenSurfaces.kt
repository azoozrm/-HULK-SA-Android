package sa.hulksa.player.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sa.hulksa.player.ui.theme.LocalHulkV6Colors

/**
 * Approved Horizon Gold V6 sheet gradient: 140° from #222220 to #1B1B1A held at 74%. The final
 * stop resolves to the flat #1D1D1C overlay role used as the constrained-hardware fallback.
 */
@Composable
internal fun v6SheetBrush(): Brush {
    val v6 = LocalHulkV6Colors.current
    return Brush.linearGradient(
        colorStops = arrayOf(
            0f to v6.raised,
            0.74f to v6.end,
            1f to v6.end,
        ),
    )
}

/** Opaque V6 sheet surface with the approved gradient, one rule hairline and shape clip. */
@Composable
internal fun Modifier.v6SheetSurface(shape: Shape): Modifier {
    val v6 = LocalHulkV6Colors.current
    return this
        .clip(shape)
        .background(v6SheetBrush())
        .border(1.dp, v6.rule, shape)
}

/** Matte V6 environment used by migrated entry, login and identity screens. */
@Composable
internal fun Modifier.v6CanvasSurface(): Modifier {
    val v6 = LocalHulkV6Colors.current
    return this
        .background(v6.canvas)
}

/** Startup/loading presentation with the fitted NEO 4K mark and approved matte canvas. */
@Composable
internal fun V6LoadingScreen(
    label: String,
    modifier: Modifier = Modifier,
) {
    val v6 = LocalHulkV6Colors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(v6.canvas),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BrandLogo(
                Modifier
                    .size(96.dp)
                    .padding(6.dp),
            )
            LoadingRing(label = label)
        }
    }
}

/** Empty / recovery state inside migrated V6 surfaces. */
@Composable
internal fun V6EmptyState(
    text: String,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    supportingText: String? = null,
) {
    val v6 = LocalHulkV6Colors.current
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = v6.action,
                    modifier = Modifier.size(42.dp),
                )
            }
            Text(
                text = text,
                color = v6.text,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    color = v6.secondary,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
