/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Width of the start-edge panel that replaces bottom sheets, or null for regular bottom sheets. Set by the app
 * shell while the large-screen layout is wide enough: a sheet at the bottom is far from the content it belongs to
 * on a wide touch screen, so menus open as a panel over the left column instead.
 */
val LocalAhuSidePanelWidth = staticCompositionLocalOf<Dp?> { null }

/**
 * Full-height panel on the start edge; slides in as [visibleFraction] goes from 0 to 1. The content scrolls itself;
 * wrapping it in another vertical scroll would hand it an infinite height.
 */
@Composable
fun BoxScope.AhuSidePanel(
    width: Dp,
    visibleFraction: Float,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier =
            modifier
                .align(Alignment.CenterStart)
                .width(width)
                .fillMaxHeight()
                .graphicsLayer { translationX = -(1f - visibleFraction) * size.width }
                // Taps on the panel must not reach the dismissing scrim behind it.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(
            modifier =
                Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            content = content,
        )
    }
}
