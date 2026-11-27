/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.ui.unit.dp

/** Carbon spacing scale (2x grid). Use these instead of ad-hoc dp values in the AHU layouts. */
object AhuSpacing {
    val Xxs = 2.dp
    val Xs = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val Xl = 24.dp
    val Xxl = 32.dp

    /** Height of the header rows of the three panes (tabs, queue header, player tabs). */
    val Header = 64.dp
}
