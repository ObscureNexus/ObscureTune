/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.animation.core.CubicBezierEasing

/** Carbon motion tokens (productive set): short durations and curves without overshoot, suited to flat themes. */
object AhuMotion {
    /** Panels and bars that slide in or out. */
    const val MODERATE_01 = 150

    /** A whole pane that is pushed aside by its neighbour. */
    const val SLIDE_PANE = 320

    /** Starts and ends softly, so a pushed frame does not jerk at the edges. */
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    val Entrance = CubicBezierEasing(0f, 0f, 0.38f, 0.9f)
    val Exit = CubicBezierEasing(0.2f, 0f, 1f, 0.9f)
}
