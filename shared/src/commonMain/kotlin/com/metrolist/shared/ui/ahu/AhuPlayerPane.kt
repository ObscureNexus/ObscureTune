/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.ahu_audio
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.PlayerPrimaryControls
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.LocalPlayerPlatform
import com.metrolist.shared.ui.player.PlayerProgressSlider
import com.metrolist.shared.ui.player.QueueScreen
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private const val REPEAT_OFF = 0
private const val REPEAT_ONE = 1
private const val MILLIS_PER_SECOND = 1000L

/**
 * Right pane of the AHU three-pane layout: the current track with large transport controls.
 * It replaces the mini player and the expanded player while all three panes are visible.
 */
@Composable
fun AhuPlayerPane(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onCollapse: (() -> Unit)? = null,
    onMenu: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isPlaybackLoading.collectAsState()
    val song = uiState.currentSong ?: return
    var showAudio by remember { mutableStateOf(false) }
    val videoTabAvailable = Settings.shared.ahuVideoTab && uiState.isVideoAvailable
    var videoSelected by remember(song.id) { mutableStateOf(false) }
    // The stand-alone (full-screen) pane opens on the queue; next to the queue pane the default is the cover.
    val savedName = if (compact) Settings.shared.playerPaneTabCompact else Settings.shared.playerPaneTab
    val savedTab = runCatching { PlayerPaneTab.valueOf(savedName) }.getOrDefault(if (compact) PlayerPaneTab.QUEUE else PlayerPaneTab.COVER)
    // The queue tab exists only when the pane stands alone (small displays); next to the queue pane it would repeat it.
    val tabs = PlayerPaneTab.entries.filter { (it != PlayerPaneTab.VIDEO || videoTabAvailable) && (it != PlayerPaneTab.QUEUE || compact) }
    val tab =
        if (videoSelected && videoTabAvailable) {
            PlayerPaneTab.VIDEO
        } else {
            savedTab.takeIf { it in tabs && it != PlayerPaneTab.VIDEO } ?: tabs.first()
        }
    val selectTab: (PlayerPaneTab) -> Unit = {
        videoSelected = it == PlayerPaneTab.VIDEO
        if (it != PlayerPaneTab.VIDEO) {
            if (compact) Settings.shared.playerPaneTabCompact = it.name else Settings.shared.playerPaneTab = it.name
        }
    }
    // The video only plays while its tab is open; leaving the tab (or the song) returns to audio.
    LaunchedEffect(videoSelected) { if (videoSelected) viewModel.setVideoMode(true) }
    DisposableEffect(videoSelected) { onDispose { if (videoSelected) viewModel.setVideoMode(false) } }
    var showSongActions by remember { mutableStateOf(false) }
    val seekSeconds = Settings.shared.seekDurationSeconds

    BoxWithConstraints(
        // The same ground as the start page and the library, full screen and next to the queue.
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        // On a low display the controls shrink and the title shares one line, so the tab content keeps some room.
        val tight = maxHeight < TIGHT_HEIGHT
        val cellHeight = if (tight) TIGHT_CELL_HEIGHT else Ahu.MIN_TOUCH_DP.dp
        // No bottom padding: like the queue, the pane runs down to the system bar.
        Column(Modifier.fillMaxSize()) {
            AhuPaneTabs(
                selected = tab,
                onSelect = selectTab,
                tabs = tabs,
                leading =
                    if (compact &&
                        onCollapse != null
                    ) {
                        { PaneEdgeButton(MetrolistIcons.Rounded.KeyboardArrowDown, stringResource(Res.string.collapse), onCollapse) }
                    } else {
                        null
                    },
                trailing =
                    if (compact &&
                        onMenu != null
                    ) {
                        { PaneEdgeButton(MetrolistIcons.Rounded.MoreVert, stringResource(Res.string.more_options), onMenu) }
                    } else {
                        null
                    },
            )
            // Like the full-screen player, the pane runs edge to edge, with no margins or gaps between the blocks.
            Column(Modifier.fillMaxWidth().weight(1f)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(tabs, tab) {
                            // Swiping sideways moves to the neighbouring tab.
                            var travelled = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { travelled = 0f },
                                onHorizontalDrag = { _, amount -> travelled += amount },
                                onDragEnd = {
                                    if (abs(travelled) > SWIPE_TAB_DISTANCE.toPx()) {
                                        tabs.getOrNull(tabs.indexOf(tab) + if (travelled < 0) 1 else -1)?.let(selectTab)
                                    }
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    when (tab) {
                        PlayerPaneTab.CODECS -> {
                            AhuTechPanel(viewModel, song.id, framed = false)
                        }

                        PlayerPaneTab.RELATED -> {
                            AhuRelatedList(viewModel, song.id, framed = false)
                        }

                        PlayerPaneTab.QUEUE -> {
                            QueueScreen(
                                onClose = {},
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize(),
                                backHandlerEnabled = false,
                                handleDismissalBack = false,
                                showCollapse = false,
                                headerScrolls = true,
                            )
                        }

                        PlayerPaneTab.VIDEO -> {
                            LocalPlayerPlatform.current.MusicVideoSurface(
                                modifier = Modifier.fillMaxWidth().aspectRatio(VIDEO_ASPECT),
                                cornerRadius = 0.dp,
                                fillContainer = true,
                                showControls = false,
                                useSurfaceView = false,
                                onFullscreenClick = null,
                                onPiPClick = null,
                            )
                        }

                        PlayerPaneTab.COVER -> {
                            AsyncImage(
                                url = song.displayThumbnail,
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .fillMaxHeight()
                                        .aspectRatio(1f, matchHeightConstraintsFirst = true)
                                        .clip(ahuRounded(if (Ahu.carbon) 0.dp else 8.dp)),
                            )
                        }
                    }
                }
                // On a small display the queue tab needs the room; the running song is highlighted in the list anyway.
                if (!(compact && tab == PlayerPaneTab.QUEUE) && tight) {
                    val artists = song.artists.joinToString(", ") { it.name }
                    Text(
                        text =
                            buildAnnotatedString {
                                append(song.title)
                                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append("  ·  $artists") }
                            },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = AhuSpacing.M, vertical = AhuSpacing.S),
                    )
                } else if (!(compact && tab == PlayerPaneTab.QUEUE)) {
                    Column(Modifier.padding(horizontal = AhuSpacing.M)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = song.artists.joinToString(", ") { it.name },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                AhuStatusBanners(viewModel)
                Column {
                    AhuSeekFrame(
                        viewModel = viewModel,
                        duration = uiState.duration,
                        songId = song.id,
                        isLive = uiState.isResourceLive,
                        height = cellHeight,
                    )
                    // Left grid: previous over rewind. Centre: play at twice the height of the lower buttons. Right grid: next over forward.
                    Row(
                        modifier = Modifier.fillMaxWidth().height(cellHeight * 2),
                        horizontalArrangement = Arrangement.spacedBy(AHU_GAP),
                    ) {
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(AHU_GAP)) {
                            AhuIconCell(
                                icon = MetrolistIcons.Rounded.SkipPrevious,
                                description = stringResource(Res.string.previous),
                                onClick = viewModel::previous,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                            AhuSeekButton(
                                seconds = seekSeconds,
                                forward = false,
                                description = stringResource(Res.string.menu_seek_backward),
                                onClick = { viewModel.seekBy(-seekSeconds * MILLIS_PER_SECOND) },
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                        FilledIconButton(
                            onClick = viewModel::togglePlayPause,
                            shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
                            modifier = Modifier.weight(1.6f).fillMaxHeight().ahuCellBorder(),
                        ) {
                            if (isLoading) {
                                ContainedLoadingIndicator(Modifier.size(32.dp))
                            } else {
                                Icon(
                                    if (uiState.isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                                    contentDescription = stringResource(if (uiState.isPlaying) Res.string.pause else Res.string.play),
                                    modifier = Modifier.size(48.dp),
                                )
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(AHU_GAP)) {
                            AhuIconCell(
                                icon = MetrolistIcons.Rounded.SkipNext,
                                description = stringResource(Res.string.next),
                                onClick = viewModel::next,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                            AhuSeekButton(
                                seconds = seekSeconds,
                                forward = true,
                                description = stringResource(Res.string.menu_seek_forward),
                                onClick = { viewModel.seekBy(seekSeconds * MILLIS_PER_SECOND) },
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    }
                    // The buttons keep equal widths even on a narrow pane instead of growing to their minimum size.
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AHU_GAP),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val cell = Modifier.weight(1f).height(cellHeight)
                            AhuPlayerCells.current().forEach { kind ->
                                when (kind) {
                                    AhuCell.RADIO -> {
                                        AhuIconCell(
                                            icon = kind.icon,
                                            description = kind.title(),
                                            onClick = { viewModel.startRadio(song.toSongItem()) },
                                            modifier = cell,
                                        )
                                    }

                                    AhuCell.SONG_ACTIONS -> {
                                        AhuIconCell(
                                            icon = kind.icon,
                                            description = kind.title(),
                                            onClick = { showSongActions = true },
                                            modifier = cell,
                                        )
                                    }

                                    AhuCell.LIKE -> {
                                        AhuToggle(
                                            checked = uiState.isLiked,
                                            onCheckedChange = { viewModel.toggleLike() },
                                            description = kind.title(),
                                            icon = if (uiState.isLiked) MetrolistIcons.Filled.Favorite else kind.icon,
                                            modifier = cell,
                                        )
                                    }

                                    AhuCell.SHUFFLE -> {
                                        AhuToggle(
                                            checked = uiState.isShuffleOn,
                                            onCheckedChange = { viewModel.toggleShuffle() },
                                            description = kind.title(),
                                            icon = kind.icon,
                                            modifier = cell,
                                        )
                                    }

                                    AhuCell.REPEAT -> {
                                        AhuToggle(
                                            checked = uiState.repeatMode != REPEAT_OFF,
                                            onCheckedChange = { viewModel.toggleRepeat() },
                                            description = kind.title(),
                                            icon = if (uiState.repeatMode == REPEAT_ONE) MetrolistIcons.Rounded.RepeatOne else kind.icon,
                                            modifier = cell,
                                        )
                                    }

                                    AhuCell.AUDIO -> {
                                        AhuToggle(
                                            checked = Settings.shared.audioBoostDb > 0f,
                                            onCheckedChange = { showAudio = true },
                                            description = kind.title(),
                                            icon = kind.icon,
                                            modifier = cell,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showSongActions) AhuSongActionsSheet(viewModel = viewModel, onDismiss = { showSongActions = false })
    if (showAudio) AhuAudioSheet(viewModel = viewModel, onDismiss = { showAudio = false })
}

private val SWIPE_TAB_DISTANCE = 72.dp
private val AHU_GAP = 0.dp
private val TIGHT_HEIGHT = 480.dp
private val TIGHT_CELL_HEIGHT = 48.dp
private const val VIDEO_ASPECT = 16f / 9f

@Composable
private fun AhuToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        modifier = modifier.ahuCellBorder().focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun AhuIconCell(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        modifier = modifier.ahuCellBorder().focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun AhuSeekButton(
    seconds: Int,
    forward: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        modifier = modifier.ahuCellBorder().focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                MetrolistIcons.Outlined.FastForward,
                contentDescription = description,
                modifier = Modifier.size(24.dp).graphicsLayer { scaleX = if (forward) 1f else -1f },
            )
            Text(text = seconds.toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** With no gap between the buttons, one thin line on the end and bottom edge of each keeps them apart. */
@Composable
private fun Modifier.ahuCellBorder(): Modifier = ahuEdges(MaterialTheme.colorScheme.outline, bottom = true, end = true)
