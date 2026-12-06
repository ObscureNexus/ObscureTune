/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.lyrics_offset
import com.metrolist.shared.generated.resources.more_lyrics_options
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.lyrics.LyricsOffsetEditor
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.player.LocalPlayerPlatform
import com.metrolist.shared.ui.player.LyricsViewWithPosition
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

/**
 * The lyrics of the running song as a tab of the player pane. They load only while the tab is open. A slim bar above them
 * offers the timing offset and the full lyrics menu (translation, romanization, edit, other provider, share).
 */
@Composable
internal fun AhuLyricsPane(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val castState by LocalPlayerSession.current?.castState?.collectAsState() ?: remember { mutableStateOf(CastState()) }
    val song = uiState.currentSong
    var showOffset by remember(song?.id) { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    LaunchedEffect(
        song?.id,
        Settings.shared.lyricsProviderOrder,
        Settings.shared.lyricsEnabledProviders,
        Settings.shared.lyricsYoutubeCaptionsEnabled,
        Settings.shared.preferWordSyncedLyrics,
    ) {
        if (song != null) viewModel.loadLyrics(song)
    }
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = AhuSpacing.S), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = { showOffset = !showOffset }, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                Icon(MetrolistIcons.Outlined.Tune, contentDescription = stringResource(Res.string.lyrics_offset))
            }
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                Icon(MetrolistIcons.Default.MoreHoriz, contentDescription = stringResource(Res.string.more_lyrics_options))
            }
        }
        LyricsViewWithPosition(
            viewModel = viewModel,
            lyrics = uiState.lyrics,
            songwriters = uiState.lyricsSongwriters,
            agents = uiState.lyricsAgents,
            provider = uiState.lyricsProvider,
            timingOffsetMs = uiState.lyricsOffsetMs,
            onSeek = viewModel::seekToPosition,
            isLoading = uiState.isLyricsLoading,
            textColor = MaterialTheme.colorScheme.onSurface,
            isCasting = castState.isConnected,
            isBuffering = castState.isBuffering,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = AhuSpacing.M),
        )
        if (showOffset && song != null) {
            LyricsOffsetEditor(
                offsetMs = uiState.lyricsOffsetMs,
                onOffsetChange = { viewModel.setLyricsOffset(song.id, it) },
                onDone = { showOffset = false },
                modifier = Modifier.padding(horizontal = AhuSpacing.M),
            )
        }
    }
    PopupVisibility(visible = showMenu) {
        LocalPlayerPlatform.current.LyricsMenu(
            viewModel = viewModel,
            onDismiss = { showMenu = false },
            onShowLyricsOffset = {
                showMenu = false
                showOffset = true
            },
        )
    }
}
