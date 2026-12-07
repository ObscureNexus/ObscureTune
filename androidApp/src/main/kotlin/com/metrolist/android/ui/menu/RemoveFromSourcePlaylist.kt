package com.metrolist.android.ui.menu

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.could_not_finish_removing_songs
import com.metrolist.shared.generated.resources.error_unknown
import com.metrolist.shared.generated.resources.removed_songs_from_playlist
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playlist.QueuePlaylistSourceState
import com.metrolist.shared.playlist.removeSongsFromStoredPlaylist
import com.metrolist.shared.state.GlobalYouTubeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

/**
 * "Remove from playlist" for a song of the running queue, when that queue was loaded from a playlist the user can edit.
 * Null when the queue has no such source, so the menu shows no entry.
 */
@Composable
fun rememberRemoveFromSourcePlaylist(song: SongItem?): (() -> Unit)? {
    val database: MusicDatabase = koinInject()
    val context = LocalContext.current
    // The menu closes right away, so the work runs in the application scope.
    val scope: CoroutineScope = koinInject()
    val playlistId by QueuePlaylistSourceState.playlistId.collectAsState()
    val id = playlistId
    val editable by produceState(false, id) {
        value = id != null && database.dao().findPlaylistEntity(id)?.isEditable == true
    }
    if (song == null || id == null || !editable) return null
    return {
        scope.launch {
            val result = removeSongsFromStoredPlaylist(database, GlobalYouTubeRepository.instance, id, listOf(song))
            val message =
                result.fold(
                    onSuccess = { getPluralString(Res.plurals.removed_songs_from_playlist, 1, 1) },
                    onFailure = {
                        getString(Res.string.could_not_finish_removing_songs, it.message ?: getString(Res.string.error_unknown))
                    },
                )
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
