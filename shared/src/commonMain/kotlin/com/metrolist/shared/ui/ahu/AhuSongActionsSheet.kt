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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.add_to_playlist
import com.metrolist.shared.generated.resources.add_to_queue
import com.metrolist.shared.generated.resources.play_next
import com.metrolist.shared.generated.resources.private_session
import com.metrolist.shared.generated.resources.remove_from_playlist
import com.metrolist.shared.generated.resources.remove_from_queue
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PlayerMenuActionGroup
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveMediaMenuHeader
import com.metrolist.shared.ui.menu.MediaMenuHeaderAction
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

/**
 * What can be done with the running song in one place: put it into a playlist, queue it again, or take it out of the
 * queue, and like it. Opened by the playlist button of the player pane; the like button lives here since the first cell is start radio. Downloading has its own button, so it is not repeated here.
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
    val entryKey = ui.queueEntryKeys.getOrNull(ui.currentQueueIndex)
    // The queue's own entry keeps the identifier of its place in the playlist.
    val queueSong = entryKey?.let { viewModel.getQueueSongs(setOf(it)).firstOrNull() } ?: songItem
    val removeFromPlaylist = LocalAhuHostAudio.current?.removeFromQueuePlaylist?.invoke(listOf(queueSong))
    val actions =
        listOfNotNull(
            addToPlaylist?.let {
                PlayerMenuAction(MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd, stringResource(Res.string.add_to_playlist)) {
                    it(listOf(songItem))
                    onDismiss()
                }
            },
            removeFromPlaylist?.let {
                PlayerMenuAction(MetrolistIcons.Outlined.Delete, stringResource(Res.string.remove_from_playlist)) {
                    it()
                    onDismiss()
                }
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
            PlayerMenuAction(MetrolistIcons.AddToQueue, stringResource(Res.string.add_to_queue)) {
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
            ExpressiveMediaMenuHeader(
                title = song.title,
                subtitle = song.artists.joinToString(", ") { it.name },
                thumbnail = songItem.thumbnail,
                modifier = Modifier.padding(bottom = 12.dp),
                actions =
                    listOf(
                        MediaMenuHeaderAction(
                            icon = if (ui.isLiked) MetrolistIcons.Filled.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(if (ui.isLiked) Res.string.unlike else Res.string.action_like),
                            onClick = viewModel::toggleLike,
                            isToggle = true,
                            isChecked = ui.isLiked,
                        ),
                    ),
            )
            listOf(actions).ahuOrdered().forEachIndexed { index, group ->
                if (index > 0) AhuMenuGroupDivider()
                PlayerMenuActionGroup(actions = group, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
    }
}
