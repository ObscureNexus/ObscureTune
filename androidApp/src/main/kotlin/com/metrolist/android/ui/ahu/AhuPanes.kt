/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.metrolist.shared.ui.ahu.AhuPlayerPane
import com.metrolist.shared.ui.player.QueueScreen
import com.metrolist.shared.viewmodels.PlayerViewModel

/** Window width from which the queue and player panes sit next to the tab content. */
internal const val AHU_THREE_PANE_MIN_WIDTH_DP = 900

/** Share of the window width taken by the queue and player panes together; the tab content keeps the rest. */
internal const val AHU_PANES_WIDTH_FRACTION = 0.6f

private const val QUEUE_PANE_WEIGHT = 1.2f
private const val PLAYER_PANE_WEIGHT = 1f

/** Middle pane: the running queue. Right pane: the current track with transport controls. */
@Composable
internal fun AhuPanes(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)),
    ) {
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.weight(QUEUE_PANE_WEIGHT).fillMaxHeight()) {
            QueueScreen(
                onClose = {},
                viewModel = viewModel,
                modifier = Modifier.fillMaxHeight(),
                backHandlerEnabled = false,
                handleDismissalBack = false,
                showCollapse = false,
            )
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.weight(PLAYER_PANE_WEIGHT).fillMaxHeight()) {
            AhuPlayerPane(viewModel = viewModel)
        }
    }
}
