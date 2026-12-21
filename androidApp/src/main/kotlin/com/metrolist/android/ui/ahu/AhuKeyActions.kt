/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.platform.LocalContext
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.AhuAction
import com.metrolist.shared.ui.ahu.AhuActionBus
import com.metrolist.shared.ui.ahu.AhuKeyHost
import com.metrolist.shared.viewmodels.PlayerViewModel

/** Key names and codes for the key binding editor. */
internal object AndroidKeyHost : AhuKeyHost {
    override fun name(keyCode: Int): String = KeyEvent.keyCodeToString(keyCode).removePrefix("KEYCODE_").replace('_', ' ')

    override fun codeOf(event: androidx.compose.ui.input.key.KeyEvent): Int = event.key.nativeKeyCode
}

/** Carries out the playback actions that keys and steering wheel buttons trigger. */
@Composable
internal fun AhuKeyActionRunner(viewModel: PlayerViewModel) {
    val audioManager = LocalContext.current.getSystemService(AudioManager::class.java)
    LaunchedEffect(viewModel) {
        AhuActionBus.events.collect { action ->
            val seekMs = Settings.shared.seekDurationSeconds * 1000L
            when (action) {
                AhuAction.PLAY_PAUSE -> {
                    viewModel.togglePlayPause()
                }

                AhuAction.NEXT -> {
                    viewModel.next()
                }

                AhuAction.PREVIOUS -> {
                    viewModel.previous()
                }

                AhuAction.SEEK_BACK -> {
                    viewModel.seekBy(-seekMs)
                }

                AhuAction.SEEK_FORWARD -> {
                    viewModel.seekBy(seekMs)
                }

                AhuAction.LIKE -> {
                    viewModel.toggleLike()
                }

                AhuAction.RADIO -> {
                    viewModel.uiState.value.currentSong
                        ?.let { viewModel.startRadio(it.toSongItem()) }
                }

                AhuAction.SHUFFLE -> {
                    viewModel.toggleShuffle()
                }

                AhuAction.REPEAT -> {
                    viewModel.toggleRepeat()
                }

                AhuAction.VOLUME_UP -> {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                }

                AhuAction.VOLUME_DOWN -> {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                }

                AhuAction.MUTE -> {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI)
                }

                else -> {
                    Unit
                }
            }
        }
    }
}
