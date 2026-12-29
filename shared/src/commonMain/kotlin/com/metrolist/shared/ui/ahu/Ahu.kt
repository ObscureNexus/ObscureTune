/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.metrolist.shared.settings.ListDensity
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.ThemeMode
import com.metrolist.shared.settings.UiProfile

/**
 * Large-screen presentation for tablets and car head units: lists instead of tile grids, header tabs,
 * larger touch targets and type, and a three-pane layout while a title plays.
 *
 * The profile is a runtime setting ([UiProfile]). Reads are snapshot state, so composables that check
 * [active] recompose when the profile or the device configuration changes. The single entry point keeps
 * the upstream code paths intact so upstream merges stay small.
 */
object Ahu {
    /** Smallest touch target in dp; the user can enlarge it (56, 64 or 72). */
    val MIN_TOUCH_DP: Int get() = Settings.shared.touchSizeDp.coerceIn(MIN_TOUCH_BASE_DP, MAX_TOUCH_DP)

    private const val MIN_TOUCH_BASE_DP = 56
    private const val MAX_TOUCH_DP = 72

    /** Row height of AHU lists. */
    const val LIST_ROW_DP = 64

    /** Width from which collection headers put the cover beside the title; lower than upstream so narrow panes stay compact. */
    const val MEDIUM_HEADER_MIN_WIDTH_DP = 400

    /** List row height: Carbon rows are denser because lines replace the gaps between tiles. */
    val listRowDp: Int
        get() =
            if (!carbon) {
                LIST_ROW_DP
            } else {
                when (Settings.shared.listDensity) {
                    ListDensity.ROOMY -> 64
                    ListDensity.STANDARD -> 56
                    ListDensity.COMPACT -> 48
                }
            }

    /** Artwork slot in list rows. */
    val listArtworkDp: Int get() = if (carbon) listRowDp - 16 else 56

    /** Items shown per home shelf before the shelf header leads to the full list. */
    const val HOME_SHELF_ITEMS = 5

    /** Smallest screen dimension (not window) from which the automatic profile switches to the large-screen layout. */
    const val AUTO_MIN_SMALLEST_WIDTH_DP = 540

    /** A landscape-by-nature display at least this long (in dp) is a head unit or tablet even when its short side is smaller. */
    const val AUTO_MIN_LONGEST_WIDTH_DP = 640

    /** Window width from which the queue and player panes sit next to the tab content. */
    const val EXPANDED_MIN_WIDTH_DP = 640

    /**
     * Smallest width of the physical display in dp, set by the host activity. The device value, not the window,
     * decides the automatic profile so entering split-screen does not swap the whole interface.
     */
    var deviceSmallestWidthDp by mutableIntStateOf(0)

    /**
     * Longest side of the display in dp and whether the display is landscape by nature (width greater than height in
     * its natural rotation), set by the host activity. A head unit is landscape by nature and often has a smallest
     * side below 600 dp at a high density, so the smallest side alone would take it for a phone.
     */
    var deviceLongestWidthDp by mutableIntStateOf(0)
    var deviceLandscapeByNature by mutableStateOf(false)

    /** A television, set by the host activity. */
    var television by mutableStateOf(false)

    /** True when the large-screen layout applies: lists, header tabs, larger touch targets and type. */
    val active: Boolean
        get() =
            // A TV always gets the large-screen layout: it is operated from across the room and has the width for the columns.
            television ||
                when (Settings.shared.uiProfile) {
                    UiProfile.DRIVE -> {
                        true
                    }

                    UiProfile.STANDARD -> {
                        false
                    }

                    UiProfile.AUTO -> {
                        deviceSmallestWidthDp >= AUTO_MIN_SMALLEST_WIDTH_DP ||
                            (deviceLandscapeByNature && deviceLongestWidthDp >= AUTO_MIN_LONGEST_WIDTH_DP)
                    }
                }

    /** True when rarely used features are tucked away, so the interface keeps to the essentials. */
    val hideExtras: Boolean
        get() = active && !Settings.shared.showAdvancedFeatures

    /** True for every flat theme (Carbon and the retro themes): square, flat, ruled lists on the Material components. */
    val carbon: Boolean
        get() = AhuThemes.of(Settings.shared.themeMode) != null

    /** Lists instead of tiles: the large-screen profile and every flat theme (so also on a phone). */
    val listLayout: Boolean
        get() = active || carbon

    /** True for the light variant of the Carbon theme. */
    val carbonLight: Boolean
        get() = AhuThemes.of(Settings.shared.themeMode)?.light == true

    /** True when the user picked the Mutagen Ooze theme: fixed dark palette instead of the upstream colors. */
    val mutagenTheme: Boolean
        get() = Settings.shared.themeMode == ThemeMode.MUTAGEN_OOZE
}
