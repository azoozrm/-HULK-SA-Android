package sa.hulksa.player.ui.components

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import sa.hulksa.player.R
import java.util.concurrent.ConcurrentHashMap

/**
 * Process-scoped cache for the static V6 header vector assets.
 *
 * The V6 header is the first component composed on every cold shell/screen mount and its fitted
 * NEO mark is a large vector. Compose's [ImageVector] cache lives inside each Activity recomposer,
 * so a fresh Activity (or a fresh isolated screen mount) parses the same immutable XML again.
 * The header assets are fixed path data with literal white fills except for the fitted mark's
 * `@color/hulk_icon_gold`; they do not reference theme attributes. The key includes the exact
 * Resources identity, density/ui-mode/orientation/font configuration and the resolved mark color
 * so configuration or resource changes never reuse stale path/color data. Only immutable
 * ImageVector objects are retained; no Context, Activity, view or painter is cached.
 */
private object V6HeaderVectorCache {
    private val cache = ConcurrentHashMap<String, ImageVector>()

    fun key(resources: Resources, @DrawableRes id: Int): String {
        val config = resources.configuration
        val metrics = resources.displayMetrics
        val gold = runCatching { resources.getColor(R.color.hulk_icon_gold, null) }.getOrDefault(0)
        return "$id|${System.identityHashCode(resources)}|${config.uiMode}|${config.orientation}|" +
            "${metrics.densityDpi}|${config.fontScale}|${config.screenWidthDp}|${config.screenHeightDp}|$gold"
    }

    fun get(key: String): ImageVector? = cache[key]

    fun put(key: String, vector: ImageVector): ImageVector {
        if (cache.size >= 64) cache.clear()
        return cache.putIfAbsent(key, vector) ?: vector
    }
}

@Composable
internal fun rememberV6HeaderVector(@DrawableRes id: Int): ImageVector {
    val resources = LocalContext.current.resources
    val key = V6HeaderVectorCache.key(resources, id)
    V6HeaderVectorCache.get(key)?.let { return it }
    val loaded = ImageVector.vectorResource(id)
    SideEffect { V6HeaderVectorCache.put(key, loaded) }
    return loaded
}
