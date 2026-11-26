/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfStyle

/**
 * Reduces Home to short single-column lists. Tile carousels, mood chips and video shelves are
 * dropped; each remaining shelf keeps its header and its first [Ahu.HOME_SHELF_ITEMS] rows.
 */
fun List<HomeShelf>.toAhuShelves(): List<HomeShelf> =
    if (!Ahu.ENABLED) {
        this
    } else {
        filterNot { it.style == HomeShelfStyle.MOOD_AND_GENRES || it.items.isVideoShelf() }
            .map { shelf ->
                shelf.copy(
                    style = HomeShelfStyle.SONG_LIST,
                    items = shelf.items.take(Ahu.HOME_SHELF_ITEMS),
                )
            }.filter { it.items.isNotEmpty() }
    }
