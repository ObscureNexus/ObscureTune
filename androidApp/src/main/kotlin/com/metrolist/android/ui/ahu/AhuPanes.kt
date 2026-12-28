/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_left_hide
import com.metrolist.shared.generated.resources.ahu_left_show
import com.metrolist.shared.generated.resources.ahu_queue_empty
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.AhuPlayerPane
import com.metrolist.shared.ui.ahu.ahuIconButtonShapes
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.LocalPlayerPlatform
import com.metrolist.shared.ui.player.QueueScreen
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

/** Window width from which the queue and player panes sit next to the tab content. */
internal const val AHU_THREE_PANE_MIN_WIDTH_DP = Ahu.EXPANDED_MIN_WIDTH_DP

/** Widest the side menu gets when no player panes narrow the content column. */
internal const val AHU_SIDE_MENU_MAX_WIDTH_DP = 480

/** The tab content never gets narrower than this, so the header icons and list rows still fit. */
private const val CONTENT_MIN_WIDTH_DP = 280

/** Width of the queue and player panes together for a window [windowWidthDp] wide. */
internal fun ahuPanesWidthDp(windowWidthDp: Int): Float =
    windowWidthDp - maxOf(windowWidthDp * Settings.shared.ahuPaneWidths.contentFraction, CONTENT_MIN_WIDTH_DP.toFloat())

/** The player pane lines up five buttons in a row. */
private const val PLAYER_BUTTONS_PER_ROW = 5

/** Middle pane: the running queue. Right pane: the current track with transport controls. */
@Composable
internal fun AhuPanes(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false,
    leftCollapsed: Boolean = false,
    onShowLeft: () -> Unit = {},
    onNavigateToArtist: ((String) -> Unit)? = null,
    onNavigateToAlbum: ((String) -> Unit)? = null,
    onNavigateToListenTogether: () -> Unit = {},
) {
    val platform = LocalPlayerPlatform.current
    val widths = Settings.shared.ahuPaneWidths
    var panesWidthPx by remember { mutableIntStateOf(0) }
    val panesWidth = with(LocalDensity.current) { panesWidthPx.toDp() }
    val smallerShare = minOf(widths.queueWeight, widths.playerWeight) / (widths.queueWeight + widths.playerWeight)
    // Uneven columns would squeeze the player buttons of a narrow window below their touch size.
    val uneven = panesWidth * smallerShare >= (PLAYER_BUTTONS_PER_ROW * Ahu.MIN_TOUCH_DP).dp
    val queueWeight = if (uneven) widths.queueWeight else 1f
    val playerWeight = if (uneven) widths.playerWeight else 1f
    var showPlayerMenu by remember { mutableStateOf(false) }
    var showSongDetails by remember { mutableStateOf(false) }
    val edge = if (mirrored) WindowInsetsSides.Start else WindowInsetsSides.End
    val queuePane: @Composable RowScope.() -> Unit = {
        Box(Modifier.weight(queueWeight).fillMaxHeight()) {
            val uiState by viewModel.uiState.collectAsState()
            if (uiState.queueItems.isEmpty()) {
                if (leftCollapsed) {
                    AhuLeftColumnButton(
                        collapsed = true,
                        onClick = onShowLeft,
                        modifier = Modifier.align(Alignment.TopStart),
                    )
                }
                Text(
                    text = stringResource(Res.string.ahu_queue_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
            } else {
                QueueScreen(
                    onClose = {},
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxHeight(),
                    backHandlerEnabled = false,
                    handleDismissalBack = false,
                    showCollapse = false,
                    headerLeading = if (leftCollapsed) ({ AhuLeftColumnButton(collapsed = true, onClick = onShowLeft) }) else null,
                )
            }
        }
    }
    val playerPane: @Composable RowScope.() -> Unit = {
        Box(Modifier.weight(playerWeight).fillMaxHeight()) {
            AhuPlayerPane(
                viewModel = viewModel,
                onMenu = { showPlayerMenu = true },
                onNavigateToArtist = onNavigateToArtist,
                onNavigateToAlbum = onNavigateToAlbum,
            )
        }
    }
    // The keyboard is left out on purpose: it covers the lower part of these panes instead of squeezing them.
    val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val statusBarHeight = insets.getTop(LocalDensity.current).toFloat()
    // Behind the status bar the pane headers continue in their own colour, like the header of the left column.
    val statusBarColor = MaterialTheme.colorScheme.surfaceContainer
    Row(
        modifier =
            modifier
                .fillMaxHeight()
                .onSizeChanged { panesWidthPx = it.width }
                .background(MaterialTheme.colorScheme.background)
                .drawBehind { drawRect(statusBarColor, size = Size(size.width, statusBarHeight)) }
                .windowInsetsPadding(insets.only(WindowInsetsSides.Vertical + edge)),
    ) {
        // Mirrored: player on the left, queue in the middle, content on the right.
        if (mirrored) {
            playerPane()
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            queuePane()
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        } else {
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            queuePane()
            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            playerPane()
        }
    }
    if (showPlayerMenu) {
        platform.PlayerMenu(
            viewModel = viewModel,
            onDismiss = { showPlayerMenu = false },
            onNavigateToAlbum = { albumId -> onNavigateToAlbum?.invoke(albumId) },
            onNavigateToArtist = { artistId -> onNavigateToArtist?.invoke(artistId) },
            onNavigateToListenTogether = onNavigateToListenTogether,
            onShowSongDetails = {
                showPlayerMenu = false
                showSongDetails = true
            },
            extraActions = emptyList(),
        )
    }
    if (showSongDetails) platform.SongDetailsSheet(viewModel = viewModel, onDismiss = { showSongDetails = false })
}

/** Folds the content column of the three-pane view away or brings it back; it sits left of the tabs, or left of the queue name once folded. */
@Composable
internal fun AhuLeftColumnButton(
    collapsed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(onClick = onClick, modifier = modifier.size(Ahu.MIN_TOUCH_DP.dp), shapes = ahuIconButtonShapes()) {
        Icon(
            imageVector = if (collapsed) MetrolistIcons.Filled.Menu else MetrolistIcons.AutoMirrored.Filled.MenuOpen,
            contentDescription = stringResource(if (collapsed) Res.string.ahu_left_show else Res.string.ahu_left_hide),
            // Inside the queue header the content colour is not the theme's text colour.
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
