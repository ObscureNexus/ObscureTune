/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.player.LyricsViewWithPosition
import com.metrolist.shared.viewmodels.PlayerViewModel

/** The lyrics of the running song as a tab of the player pane; it loads them only while the tab is open. */
@Composable
internal fun AhuLyricsPane(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val castState by LocalPlayerSession.current?.castState?.collectAsState() ?: remember { mutableStateOf(CastState()) }
    val song = uiState.currentSong
    LaunchedEffect(
        song?.id,
        Settings.shared.lyricsProviderOrder,
        Settings.shared.lyricsEnabledProviders,
        Settings.shared.lyricsYoutubeCaptionsEnabled,
        Settings.shared.preferWordSyncedLyrics,
    ) {
        if (song != null) viewModel.loadLyrics(song)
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
        modifier = modifier.fillMaxSize().padding(horizontal = AhuSpacing.M),
    )
}
