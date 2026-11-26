/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

/**
 * Switches the Android Head Unit (AHU) presentation: dark fixed palette, larger type,
 * lists instead of tile grids. This fork always runs in AHU mode; the single flag keeps
 * the upstream code paths intact so upstream merges stay small.
 */
object Ahu {
    const val ENABLED = true

    /** Smallest touch target used by AHU controls. */
    const val MIN_TOUCH_DP = 56

    /** Row height of AHU lists. */
    const val LIST_ROW_DP = 64

    /** Width from which collection headers put the cover beside the title; lower than upstream so narrow panes stay compact. */
    const val MEDIUM_HEADER_MIN_WIDTH_DP = 400

    /** Items shown per home shelf before the shelf header leads to the full list. */
    const val HOME_SHELF_ITEMS = 5
}
