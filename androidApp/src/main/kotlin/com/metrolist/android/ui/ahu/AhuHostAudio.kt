/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.content.Context
import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.metrolist.android.ui.component.rememberMetroEqProfilePicker
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.ahu.AhuHostAudio
import com.metrolist.shared.ui.ahu.AhuSystemVolume

/** The Android side of the audio panel: the media stream volume and the equalizer profile picker. */
@Composable
internal fun rememberAhuHostAudio(addToPlaylist: (List<SongItem>) -> Unit): AhuHostAudio {
    val context = LocalContext.current
    return remember(context, addToPlaylist) {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        AhuHostAudio(
            systemVolume =
                object : AhuSystemVolume {
                    override val max: Int = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

                    override fun current(): Int = manager.getStreamVolume(AudioManager.STREAM_MUSIC)

                    override fun set(level: Int) = manager.setStreamVolume(AudioManager.STREAM_MUSIC, level.coerceIn(0, max), 0)
                },
            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
            addToPlaylist = addToPlaylist,
        )
    }
}
