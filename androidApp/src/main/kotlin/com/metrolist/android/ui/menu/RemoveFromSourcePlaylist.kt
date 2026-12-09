package com.metrolist.android.ui.menu

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.could_not_finish_removing_songs
import com.metrolist.shared.generated.resources.error_unknown
import com.metrolist.shared.generated.resources.removed_songs_from_playlist
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.playlist.QueuePlaylistSourceState
import com.metrolist.shared.playlist.removeSongsFromStoredPlaylist
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.youtube.playback.PlaybackEventKind
import com.metrolist.shared.youtube.playback.PlaybackEventLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

/**
 * "Remove from playlist" for a song of the running queue, when that queue was loaded from a playlist the user can edit.
 * Null when the queue has no such source, so the menu shows no entry.
 */
@Composable
fun rememberRemoveFromSourcePlaylist(song: SongItem?): (() -> Unit)? = rememberRemoveFromSourcePlaylist(listOfNotNull(song))

/** The same for several songs, for example the selection in the queue. */
@Composable
fun rememberRemoveFromSourcePlaylist(songs: List<SongItem>): (() -> Unit)? {
    val database: MusicDatabase = koinInject()
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    // The menu closes right away, so the work runs in the application scope.
    val scope: CoroutineScope = koinInject()
    val playlistId by QueuePlaylistSourceState.playlistId.collectAsState()
    val id = playlistId
    // Watched, not read once: the background sync may correct the editing right after the menu was built.
    val editable by
        remember(id, database) {
            database
                .dao()
                .allPlaylists()
                .map { playlists ->
                    val plain = id?.removePrefix("VL")
                    val entity =
                        playlists.firstOrNull { it.id == id } ?: playlists.firstOrNull { it.browseId?.removePrefix("VL") == plain }
                    entity?.isEditable == true
                }.distinctUntilChanged()
        }.collectAsState(false)
    val eligible = songs.isNotEmpty() && id != null && editable
    LaunchedEffect(songs.isNotEmpty(), id, editable) {
        // A missing button leaves no trace otherwise; the reason helps when a user reports it.
        if (songs.isNotEmpty() && !eligible) {
            PlaybackEventLog.debug(
                PlaybackEventKind.QUEUE,
                "Remove from playlist is not offered.",
                details = mapOf("reason" to if (id == null) "no_queue_source" else "not_editable_or_unknown", "playlist" to (id ?: "")),
            )
        }
    }
    if (!eligible) return null
    val sourceId = id ?: return null
    return {
        scope.launch {
            val queue = playerConnection?.queueState?.value
            val available = queue?.entries.orEmpty().toMutableList()
            val removedKeys =
                songs
                    .mapNotNull { song ->
                        available
                            .firstOrNull { entry ->
                                entry.song.id == song.id && song.playlistSetVideoId != null &&
                                    entry.song.playlistSetVideoId == song.playlistSetVideoId
                            }?.also(available::remove)
                            ?.key
                    }.toSet()
            val result = removeSongsFromStoredPlaylist(database, GlobalYouTubeRepository.instance, sourceId, songs)
            if (result.isSuccess && removedKeys.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    if (QueuePlaylistSourceState.playlistId.value == sourceId) {
                        val stillMatching =
                            playerConnection
                                ?.queueState
                                ?.value
                                ?.entries
                                .orEmpty()
                                .filter { it.key in removedKeys }
                                .all { current -> queue?.entries?.any { it.key == current.key && it.song == current.song } == true }
                        if (stillMatching) playerConnection?.removeQueueEntries(removedKeys)
                    }
                }
            }
            val message =
                result.fold(
                    onSuccess = { getPluralString(Res.plurals.removed_songs_from_playlist, songs.size, songs.size) },
                    onFailure = {
                        getString(Res.string.could_not_finish_removing_songs, it.message ?: getString(Res.string.error_unknown))
                    },
                )
            // The application scope runs on a worker thread, and a toast needs the main looper.
            withContext(Dispatchers.Main) { Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
        }
    }
}
