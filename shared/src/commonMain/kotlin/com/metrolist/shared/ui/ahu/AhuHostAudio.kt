/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** The device's media volume (the system volume of the music stream), which only the host platform can read and set. */
interface AhuSystemVolume {
    val max: Int

    fun current(): Int

    fun set(level: Int)
}

/** What the audio panel needs from the host app: the system volume and the file picker for equalizer profiles. */
class AhuHostAudio(
    val systemVolume: AhuSystemVolume?,
    val rememberProfilePicker: (@Composable (onPicked: (fileName: String, content: String) -> Unit) -> () -> Unit)?,
)

val LocalAhuHostAudio = staticCompositionLocalOf<AhuHostAudio?> { null }
