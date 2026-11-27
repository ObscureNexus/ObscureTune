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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.metrolist.shared.generated.resources.ahu_audio
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.ahuRounded
import com.metrolist.shared.ui.components.PlayerPrimaryControls
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TempoPitchControls
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.equalizer.MetroEqSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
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
    val session = LocalPlayerSession.current
    val sleepTimerState by session?.sleepTimerState?.collectAsState() ?: remember { mutableStateOf(SleepTimerState()) }
    var showSleepTimer by remember { mutableStateOf(false) }
    var showAudio by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }
    val seekSeconds = Settings.shared.seekDurationSeconds
    val speed by viewModel.playbackSpeed.collectAsState()

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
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
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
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
        PlayerProgressSlider(
            viewModel = viewModel,
            duration = uiState.duration,
            isPlaying = uiState.isPlaying,
            textBackgroundColor = MaterialTheme.colorScheme.onSurface,
            canSeek = true,
            isCasting = false,
            songId = song.id,
            isLive = uiState.isResourceLive,
        )
        PlayerPrimaryControls(
            isPlaying = uiState.isPlaying,
            isLoading = isLoading,
            playText = stringResource(Res.string.play),
            pauseText = stringResource(Res.string.pause),
            onSkipPrevious = viewModel::previous,
            onTogglePlay = viewModel::togglePlayPause,
            onSkipNext = viewModel::next,
            buttonHeight = if (compact) 64.dp else 72.dp,
            showLabels = false,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AhuSeekButton(
                seconds = seekSeconds,
                forward = false,
                description = stringResource(Res.string.menu_seek_backward),
                onClick = { viewModel.seekBy(-seekSeconds * MILLIS_PER_SECOND) },
            )
            AhuToggle(
                checked = uiState.isLiked,
                onCheckedChange = { viewModel.toggleLike() },
                description = stringResource(Res.string.action_like),
                icon = if (uiState.isLiked) MetrolistIcons.Default.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
            )
            AhuToggle(
                checked = uiState.isShuffleOn,
                onCheckedChange = { viewModel.toggleShuffle() },
                description = stringResource(Res.string.shuffle),
                icon = MetrolistIcons.Rounded.Shuffle,
            )
            AhuToggle(
                checked = uiState.repeatMode != REPEAT_OFF,
                onCheckedChange = { viewModel.toggleRepeat() },
                description = stringResource(Res.string.repeat),
                icon = if (uiState.repeatMode == REPEAT_ONE) MetrolistIcons.Rounded.RepeatOne else MetrolistIcons.Rounded.Repeat,
            )
            AhuToggle(
                checked = sleepTimerState.isActive,
                onCheckedChange = { showSleepTimer = true },
                description = stringResource(Res.string.sleep_timer),
                icon = MetrolistIcons.Outlined.Bedtime,
            )
            AhuToggle(
                checked = Settings.shared.audioNormalization || Settings.shared.audioBoostDb > 0f || Settings.shared.equalizerEnabled,
                onCheckedChange = { showAudio = true },
                description = stringResource(Res.string.ahu_audio),
                icon = MetrolistIcons.Outlined.Equalizer,
            )
            AhuSeekButton(
                seconds = seekSeconds,
                forward = true,
                description = stringResource(Res.string.menu_seek_forward),
                onClick = { viewModel.seekBy(seekSeconds * MILLIS_PER_SECOND) },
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
    if (showAudio) {
        AhuAudioSheet(
            onDismiss = { showAudio = false },
            onOpenEqualizer = {
                showAudio = false
                showEqualizer = true
            },
        )
    }
    if (showEqualizer) {
        MetroEqSheet(onDismiss = { showEqualizer = false }, varispeed = Settings.shared.varispeed) { onBack ->
            TempoPitchControls(
                speed = speed,
                pitch = 1f,
                onSpeedChange = { session?.setPlaybackSpeed(it) },
                onPitchChange = null,
                varispeed = Settings.shared.varispeed,
                onDone = onBack,
            )
        }
    }
    if (showSleepTimer) {
        SleepTimerDialog(
            state = sleepTimerState,
            onDismiss = { showSleepTimer = false },
            onStart = { durationMs, fadeOut, finishCurrentSong -> session?.startSleepTimer(durationMs, fadeOut, finishCurrentSong) },
            onStopAfterCurrentSong = { fadeOut -> session?.stopAfterCurrentSong(fadeOut) },
            onCancelTimer = { session?.cancelSleepTimer() },
        )
    }
}

@Composable
private fun AhuToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    description: String,
    icon: ImageVector,
) {
    FilledTonalIconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp),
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
) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp),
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
