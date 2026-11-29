/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.metrolist.shared.model.SongItem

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
)

/** Download state and toggle of a single song, provided by the host platform. */
interface AhuHostDownloads {
    suspend fun isDownloaded(songId: String): Boolean

    /** Downloads the song, or removes the download when it already exists; [onDone] runs afterwards. */
    fun toggle(
        song: SongItem,
        downloaded: Boolean,
        onDone: () -> Unit,
    )
}

val LocalAhuHostAudio = staticCompositionLocalOf<AhuHostAudio?> { null }
