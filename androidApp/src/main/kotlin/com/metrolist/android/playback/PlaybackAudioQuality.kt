package com.metrolist.android.playback

import com.metrolist.innertubex.extraction.AudioQuality
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore

internal fun playbackAudioQuality(): AudioQuality =
    try {
        val onMobile = Settings.shared.audioQualityMobile != "SAME" && PlaybackNetworkStateStore.current.isCellular
        AudioQuality.valueOf(if (onMobile) Settings.shared.audioQualityMobile else Settings.shared.audioQuality)
    } catch (_: IllegalArgumentException) {
        AudioQuality.AUTO
    }
