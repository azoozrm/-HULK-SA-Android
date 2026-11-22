package sa.hulksa.player.ui.screens

import sa.hulksa.player.data.VIRTUAL_LIVE_CATEGORY_ID_PREFIX
import sa.hulksa.player.model.ContentItem

/**
 * Shared membership for the main Live screen and the player channel browser.
 *
 * The app-only category is a view over the original provider records: item IDs, playback identity,
 * favorites and history remain the canonical provider identity. No duplicate catalog item is
 * created.
 */
internal fun liveCategoryItems(
    items: List<ContentItem>,
    categoryId: String?,
    virtualChannelIds: List<Int>,
): List<ContentItem> {
    if (categoryId != null && categoryId.startsWith(VIRTUAL_LIVE_CATEGORY_ID_PREFIX)) {
        val byId = items.associateBy(ContentItem::id)
        return virtualChannelIds.mapNotNull(byId::get)
    }
    return items.filter { it.categoryId == categoryId }
}

/** Category matcher used by the Live projection; virtual membership wins before categoryId. */
internal fun liveCategoryMatches(
    item: ContentItem,
    selectedId: String?,
    virtualChannelIds: List<Int>,
    isFavorite: (ContentItem) -> Boolean,
): Boolean = if (selectedId != null && selectedId.startsWith(VIRTUAL_LIVE_CATEGORY_ID_PREFIX)) {
    item.id in virtualChannelIds
} else {
    categoryMatches(item, selectedId, isFavorite)
}
