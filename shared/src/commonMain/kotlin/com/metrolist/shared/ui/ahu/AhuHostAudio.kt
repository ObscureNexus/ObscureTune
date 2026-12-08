/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.shared.model.SongItem
import kotlinx.coroutines.flow.Flow

/** The device's media volume (the system volume of the music stream), which only the host platform can read and set. */
interface AhuSystemVolume {
    val max: Int

    fun current(): Int

    fun set(level: Int)
}

/** What the player pane needs from the host app: the system volume, the equalizer profile picker and the playlist chooser. */
class AhuHostAudio(
    val systemVolume: AhuSystemVolume?,
    val rememberProfilePicker: (@Composable (onPicked: (fileName: String, content: String) -> Unit) -> () -> Unit)?,
    val addToPlaylist: ((List<SongItem>) -> Unit)? = null,
    val downloads: AhuHostDownloads? = null,
    /** Gives the action that takes the song out of the playlist the queue was loaded from, or null when there is none. */
    val removeFromQueuePlaylist: (@Composable (List<SongItem>) -> (() -> Unit)?)? = null,
)

/** Download state and toggle of a single song, provided by the host platform. */
interface AhuHostDownloads {
    fun observeDownloaded(songId: String): Flow<Boolean>

    /** Queues the song, or removes its completed download. Completion is observed through [observeDownloaded]. */
    fun toggle(
        song: SongItem,
        downloaded: Boolean,
    )
}

val LocalAhuHostAudio = staticCompositionLocalOf<AhuHostAudio?> { null }
