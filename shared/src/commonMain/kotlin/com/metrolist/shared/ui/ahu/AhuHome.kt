/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import com.metrolist.shared.model.isVideoShelf
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.HomeShelfStyle

/**
 * Reduces Home to short single-column lists. Tile carousels become song lists that keep the shelf
 * header and its first `homeShelfItems` rows. Mood chips and video shelves are dropped unless
 * `homeShowAllShelves` is on; then they keep their own style.
 */
fun List<HomeShelf>.toAhuShelves(): List<HomeShelf> =
    if (!Ahu.listLayout) {
        this
    } else {
        val showAll = Settings.shared.homeShowAllShelves
        val limit = Settings.shared.homeShelfItems
        filter { showAll || !it.isMoodOrVideo() }
            .map { shelf ->
                if (shelf.isMoodOrVideo()) {
                    shelf
                } else {
                    shelf.copy(style = HomeShelfStyle.SONG_LIST, items = shelf.items.take(limit))
                }
            }.filter { it.items.isNotEmpty() }
    }

private fun HomeShelf.isMoodOrVideo(): Boolean = style == HomeShelfStyle.MOOD_AND_GENRES || items.isVideoShelf()
