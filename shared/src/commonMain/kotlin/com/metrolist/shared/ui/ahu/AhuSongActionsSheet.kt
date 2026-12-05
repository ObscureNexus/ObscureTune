/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_download
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.add_to_queue
import com.metrolist.shared.generated.resources.play_next
import com.metrolist.shared.generated.resources.private_session
import com.metrolist.shared.generated.resources.remove_download
import com.metrolist.shared.generated.resources.remove_from_queue
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PlayerMenuActionGroup
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource

/**
 * What can be done with the running song in one place: put it into a playlist, queue it again, or take it out of the
 * queue, and like it. Opened by the playlist button of the player pane; the like button lives here since the first cell is start radio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhuSongActionsSheet(
    viewModel: PlayerViewModel,
    onDismiss: () -> Unit,
) {
    val ui by viewModel.uiState.collectAsState()
    val song = ui.currentSong ?: return
    val songItem = song.toSongItem()
    val addToPlaylist = LocalAhuHostAudio.current?.addToPlaylist
    val downloads = LocalAhuHostAudio.current?.downloads
    val downloaded by remember(downloads, song.id) {
        downloads?.observeDownloaded(song.id) ?: flowOf(false)
    }.collectAsState(false)
    val entryKey = ui.queueEntryKeys.getOrNull(ui.currentQueueIndex)
    val actions =
        listOfNotNull(
            PlayerMenuAction(
                icon = if (ui.isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                title = stringResource(if (ui.isLiked) Res.string.unlike else Res.string.action_like),
                selected = ui.isLiked,
            ) { viewModel.toggleLike() },
            addToPlaylist?.let {
                PlayerMenuAction(MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd, stringResource(Res.string.add_to_playlist)) {
                    it(listOf(songItem))
                    onDismiss()
                }
            },
            downloads?.let {
                PlayerMenuAction(
                    icon = if (downloaded) MetrolistIcons.Outlined.OfflinePin else MetrolistIcons.Outlined.Download,
                    title = stringResource(if (downloaded) Res.string.remove_download else Res.string.action_download),
                    selected = downloaded,
                ) { it.toggle(songItem, downloaded) }
            },
            PlayerMenuAction(
                // The eye is crossed out while the session is private.
                icon = if (Settings.shared.pauseListenHistory) MetrolistIcons.Filled.VisibilityOff else MetrolistIcons.Filled.Visibility,
                title = stringResource(Res.string.private_session),
                selected = Settings.shared.pauseListenHistory,
            ) { Settings.shared.pauseListenHistory = !Settings.shared.pauseListenHistory },
            PlayerMenuAction(MetrolistIcons.AutoMirrored.Filled.PlaylistPlay, stringResource(Res.string.play_next)) {
                viewModel.addToQueue(songItem, playNext = true)
                onDismiss()
            },
            PlayerMenuAction(MetrolistIcons.AutoMirrored.Outlined.QueueMusic, stringResource(Res.string.add_to_queue)) {
                viewModel.addToQueue(songItem)
                onDismiss()
            },
            entryKey?.let {
                PlayerMenuAction(MetrolistIcons.Outlined.Delete, stringResource(Res.string.remove_from_queue)) {
                    viewModel.removeQueueEntry(it)
                    onDismiss()
                }
            },
        )
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(song.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
            Text(
                song.artists.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            listOf(actions).ahuOrdered().forEach { PlayerMenuActionGroup(actions = it, modifier = Modifier.padding(bottom = 8.dp)) }
        }
    }
}
