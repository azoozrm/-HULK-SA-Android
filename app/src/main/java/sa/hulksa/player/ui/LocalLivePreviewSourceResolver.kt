package sa.hulksa.player.ui

import androidx.compose.runtime.staticCompositionLocalOf
import sa.hulksa.player.model.ContentItem

/**
 * Session-owned resolver for the silent Home Live Preview Wall. The App provides it from the same
 * ViewModel that owns full playback, so Home never needs the portal credentials itself and the
 * default keeps previews off for any surface that does not opt in.
 */
val LocalLivePreviewSourceResolver = staticCompositionLocalOf<(ContentItem) -> List<String>> {
    { emptyList() }
}
