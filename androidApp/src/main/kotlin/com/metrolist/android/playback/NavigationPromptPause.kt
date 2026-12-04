package com.metrolist.android.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import androidx.compose.runtime.snapshotFlow
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Kept outside PlayerConnection so API 24/25 never instantiate an API-26 callback. */
@RequiresApi(Build.VERSION_CODES.O)
internal class NavigationPromptPause(
    private val context: Context,
    private val scope: CoroutineScope,
    private val service: () -> MusicService?,
    private val commands: Flow<Long>,
) {
    private var pausedService: MusicService? = null
    private var pausedGeneration = 0L
    private var resumeJob: Job? = null
    private var promptActive = false

    private fun cancelResume() {
        resumeJob?.cancel()
        resumeJob = null
        pausedService = null
    }

    private fun ownsPause(): Boolean {
        val paused = pausedService ?: return false
        return Settings.shared.pauseForPrompts && service() === paused &&
            paused.playbackCommandGeneration == pausedGeneration && !paused.player.wantsPlayback
    }

    private val callback =
        object : AudioManager.AudioPlaybackCallback() {
            override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                promptActive =
                    configs.orEmpty().any {
                        it.audioAttributes.usage == AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE ||
                            it.audioAttributes.usage == AudioAttributes.USAGE_ASSISTANT
                    }
                if (!Settings.shared.pauseForPrompts) {
                    cancelResume()
                    return
                }
                if (pausedService != null && !ownsPause()) cancelResume()
                val current = service() ?: return
                if (promptActive) {
                    resumeJob?.cancel()
                    resumeJob = null
                    if (pausedService == null && current.player.wantsPlayback) {
                        current.player.pause()
                        pausedService = current
                        // The prompt's own pause is a command too. Any later command invalidates ownership.
                        pausedGeneration = current.playbackCommandGeneration
                    }
                } else if (ownsPause() && resumeJob == null) {
                    resumeJob =
                        scope.launch {
                            delay(600L)
                            val mayResume = !promptActive && ownsPause()
                            cancelResume()
                            if (mayResume) current.player.resume()
                        }
                }
            }
        }

    fun start() {
        scope.launch {
            val audio = context.getSystemService(AudioManager::class.java)
            audio.registerAudioPlaybackCallback(callback, Handler(Looper.getMainLooper()))
            try {
                combine(snapshotFlow { Settings.shared.pauseForPrompts }, commands) { enabled, _ -> enabled }
                    .collect { enabled ->
                        if (!enabled || (pausedService != null && !ownsPause())) cancelResume()
                    }
            } finally {
                cancelResume()
                audio.unregisterAudioPlaybackCallback(callback)
            }
        }
    }
}
