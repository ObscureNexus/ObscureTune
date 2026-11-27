/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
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
    val videoTabAvailable = Settings.shared.ahuVideoTab && uiState.isVideoAvailable && !compact
    var videoSelected by remember(song.id) { mutableStateOf(false) }
    val savedTab = runCatching { PlayerPaneTab.valueOf(Settings.shared.playerPaneTab) }.getOrDefault(PlayerPaneTab.COVER)
    val tab =
        if (videoSelected &&
            videoTabAvailable
        ) {
            PlayerPaneTab.VIDEO
        } else {
            savedTab.takeIf { it != PlayerPaneTab.VIDEO } ?: PlayerPaneTab.COVER
        }
    // The video only plays while its tab is open; leaving the tab (or the song) returns to audio.
    LaunchedEffect(videoSelected) { if (videoSelected) viewModel.setVideoMode(true) }
    DisposableEffect(videoSelected) { onDispose { if (videoSelected) viewModel.setVideoMode(false) } }
    var showSongActions by remember { mutableStateOf(false) }
    val seekSeconds = Settings.shared.seekDurationSeconds

    Column(
        // No bottom padding: like the queue, the pane runs down to the system bar.
        modifier =
            modifier.fillMaxSize().padding(
                start = AhuSpacing.L,
                end = AhuSpacing.L,
                top = if (compact) AhuSpacing.S else AhuSpacing.M,
            ),
        verticalArrangement = Arrangement.spacedBy(if (compact) AhuSpacing.S else AhuSpacing.M),
    ) {
        if (compact) {
            // Split-screen: the cover shrinks into the header so the queue list gets the room.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                onCollapse?.let {
                    IconButton(onClick = it, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                        Icon(
                            MetrolistIcons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(Res.string.collapse),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                AsyncImage(
                    url = song.displayThumbnail,
                    contentDescription = null,
                    modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp).clip(ahuRounded(if (Ahu.carbon) 0.dp else 8.dp)),
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artists.joinToString(", ") { it.name },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                onMenu?.let {
                    IconButton(onClick = it, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                        Icon(
                            MetrolistIcons.Rounded.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(AhuSpacing.S)) {
                AhuPaneTabs(
                    selected = tab,
                    onSelect = {
                        videoSelected = it == PlayerPaneTab.VIDEO
                        if (it != PlayerPaneTab.VIDEO) Settings.shared.playerPaneTab = it.name
                    },
                    tabs = PlayerPaneTab.entries.filter { it != PlayerPaneTab.VIDEO || videoTabAvailable },
                )
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    when (tab) {
                        PlayerPaneTab.CODECS -> {
                            AhuTechPanel(viewModel, song.id)
                        }

                        PlayerPaneTab.RELATED -> {
                            AhuRelatedList(viewModel, song.id)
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
            }
            Column {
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
        if (compact) AhuStreamInfo(viewModel, song.id)
        AhuSeekFrame(
            viewModel = viewModel,
            duration = uiState.duration,
            songId = song.id,
            isLive = uiState.isResourceLive,
        )
        // Left grid: previous over rewind. Centre: play at twice the height of the lower buttons. Right grid: next over forward.
        Row(
            modifier = Modifier.fillMaxWidth().height((Ahu.MIN_TOUCH_DP * 2).dp),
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
                modifier = Modifier.weight(1.6f).fillMaxHeight(),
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AHU_GAP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val cell = Modifier.weight(1f).height(Ahu.MIN_TOUCH_DP.dp)
            AhuToggle(
                checked = uiState.isLiked,
                onCheckedChange = { viewModel.toggleLike() },
                description = stringResource(Res.string.action_like),
                icon = if (uiState.isLiked) MetrolistIcons.Default.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                modifier = cell,
            )
            AhuIconCell(
                icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                description = stringResource(Res.string.add_to_playlist),
                onClick = { showSongActions = true },
                modifier = cell,
            )
            AhuToggle(
                checked = uiState.isShuffleOn,
                onCheckedChange = { viewModel.toggleShuffle() },
                description = stringResource(Res.string.shuffle),
                icon = MetrolistIcons.Rounded.Shuffle,
                modifier = cell,
            )
            AhuToggle(
                checked = uiState.repeatMode != REPEAT_OFF,
                onCheckedChange = { viewModel.toggleRepeat() },
                description = stringResource(Res.string.repeat),
                icon = if (uiState.repeatMode == REPEAT_ONE) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
                modifier = cell,
            )
            AhuToggle(
                checked = Settings.shared.audioBoostDb > 0f,
                onCheckedChange = { showAudio = true },
                description = stringResource(Res.string.volume_boost),
                icon = MetrolistIcons.AutoMirrored.Filled.VolumeUp,
                modifier = cell,
            )
        }
        if (compact) {
            QueueScreen(
                onClose = {},
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth().weight(1f),
                backHandlerEnabled = false,
                handleDismissalBack = false,
                showCollapse = false,
            )
        }
    }
    if (showSongActions) AhuSongActionsSheet(viewModel = viewModel, onDismiss = { showSongActions = false })
    if (showAudio) AhuAudioSheet(viewModel = viewModel, onDismiss = { showAudio = false })
}

private val AHU_GAP = AhuSpacing.S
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
        modifier = modifier.focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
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
        modifier = modifier.focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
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
        modifier = modifier.focusOutline(if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape),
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
