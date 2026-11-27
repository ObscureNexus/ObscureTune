/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.ThumbnailCornerRadius
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.Ahu

val MetrolistShapes =
    Shapes(
        extraSmall = RoundedCornerShape(16.dp),
        small = RoundedCornerShape(20.dp),
        medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

/** Carbon is square: every corner radius collapses to zero, whatever the Material value would be. */
private fun r(radius: Dp): Dp = if (Ahu.carbon) 0.dp else radius

/** Square variant of [MetrolistShapes] for the Carbon theme. */
val CarbonShapes =
    Shapes(
        extraSmall = RoundedCornerShape(0.dp),
        small = RoundedCornerShape(0.dp),
        medium = RoundedCornerShape(0.dp),
        large = RoundedCornerShape(0.dp),
        extraLarge = RoundedCornerShape(0.dp),
    )

object ComponentShapes {
    val CardShape get() = RoundedCornerShape(r(20.dp))
    val BottomSheetShape get() = RoundedCornerShape(topStart = r(32.dp), topEnd = r(32.dp))
    val SmallThumbnailShape get() = RoundedCornerShape(r(uiEnhanced(4.dp, 8.dp)))
    val ThumbnailShape get() = RoundedCornerShape(r(uiEnhanced(6.dp, 12.dp)))
    val AlbumArtShape get() = RoundedCornerShape(r(uiEnhanced(16.dp, 32.dp)))
    val MenuExteriorShape get() = RoundedCornerShape(r(28.dp))
    val MenuGroupShape get() = RoundedCornerShape(r(20.dp))
    val MenuItemShape get() = RoundedCornerShape(r(8.dp))
    val SearchExteriorCornerRadius get() = r(24.dp)
    val SearchItemCornerRadius get() = r(6.dp)
}

/** The expressive artwork shapes and playing indicators are always on; the setting for them is gone. */
const val UI_ENHANCEMENTS = true

fun <T> uiEnhanced(
    legacy: T,
    enhanced: T,
): T = if (UI_ENHANCEMENTS) enhanced else legacy

fun gridCellShape(): RoundedCornerShape = RoundedCornerShape(r(uiEnhanced(ThumbnailCornerRadius, 12.dp)))

fun gridCellInset(): Dp = uiEnhanced(1.dp, 4.dp)
