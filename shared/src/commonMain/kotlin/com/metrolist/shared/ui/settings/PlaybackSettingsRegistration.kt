/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import com.metrolist.shared.equalizer.CompressorLevel
import com.metrolist.shared.equalizer.ReverbPreset
import com.metrolist.shared.equalizer.WarmthLevel
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.generated.resources.compressor
import com.metrolist.shared.generated.resources.lofi
import com.metrolist.shared.generated.resources.lofi_description
import com.metrolist.shared.generated.resources.music_effects_description
import com.metrolist.shared.generated.resources.reverb
import com.metrolist.shared.generated.resources.warmth
import com.metrolist.shared.settings.BufferAhead
import com.metrolist.shared.settings.KeepScreenOnMode
import com.metrolist.shared.settings.LoudnessLevel
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.Legacy
import com.metrolist.shared.ui.components.labelRes
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.utils.formatPlaybackPitch
import com.metrolist.shared.utils.formatPlaybackSpeed
import com.metrolist.shared.utils.playbackPitchToSemitones
import com.metrolist.shared.utils.semitonesToPlaybackPitch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
internal fun SettingsUiRegistryBuilder.registerPlaybackSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val audioQualityChoices =
        listOf(
            SettingsChoice("LOW", stringResource(Res.string.audio_quality_low)),
            SettingsChoice("AUTO", stringResource(Res.string.audio_quality_auto)),
            SettingsChoice("HIGH", stringResource(Res.string.audio_quality_high)),
        )
    val loudnessLevelChoices =
        LoudnessLevel.entries.map { level ->
            SettingsChoice(
                level.name,
                stringResource(
                    when (level) {
                        LoudnessLevel.AGGRESSIVE -> Res.string.loudness_level_aggressive
                        LoudnessLevel.LOUD -> Res.string.loudness_level_loud
                        LoudnessLevel.BALANCED -> Res.string.loudness_level_balanced
                        LoudnessLevel.QUIET -> Res.string.loudness_level_quiet
                    },
                ),
            )
        }
    page(
        id = SettingsPageId.PLAYER,
        title = stringResource(Res.string.player_settings_title),
        subtitle = stringResource(Res.string.settings_player_audio_description),
        icon = MetrolistIcons.Outlined.PlayArrow,
        tone = SettingsTone.ROSE,
    ) {
        if (host.platform != SettingsPlatform.IOS) {
            group("cast", stringResource(Res.string.settings_cast_title)) {
                switch(
                    id = "castEnabled",
                    title = stringResource(Res.string.settings_cast_title),
                    description = stringResource(Res.string.cast_description),
                    checked = settings.castEnabled,
                ) {
                    settings.castEnabled = it
                }
                if (host.platform == SettingsPlatform.ANDROID) {
                    inlineSlider(
                        id = "castVolumeStep",
                        title = stringResource(Res.string.cast_volume_step),
                        description = stringResource(Res.string.cast_volume_step_description),
                        valueLabel = "${settings.castVolumeStep}${stringResource(Res.string.percent_symbol)}",
                        value = settings.castVolumeStep.toFloat(),
                        defaultValue = settings.defaultValue(settings::castVolumeStep).toFloat(),
                        range = 1f..10f,
                        steps = 8,
                        enabled = settings.castEnabled,
                    ) { settings.castVolumeStep = it.roundToInt() }
                }
            }
        }
        if (host.platform != SettingsPlatform.IOS) {
            group("video", stringResource(Res.string.video)) {
                videoPlaybackSettings(host)
            }
        }
        group("audio", stringResource(Res.string.general)) {
            choice(
                id = "audioQuality",
                title = stringResource(Res.string.audio_quality),
                valueLabel = audioQualityChoices.firstOrNull { it.id == settings.audioQuality }?.label,
                choices = audioQualityChoices,
                selectedChoiceId = settings.audioQuality,
                description = stringResource(Res.string.settings_audio_quality_summary),
            ) {
                settings.audioQuality = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            val mobileChoices = listOf(SettingsChoice("SAME", stringResource(Res.string.audio_quality_same))) + audioQualityChoices
            choice(
                id = "audioQualityMobile",
                title = stringResource(Res.string.audio_quality_mobile),
                valueLabel = mobileChoices.firstOrNull { it.id == settings.audioQualityMobile }?.label,
                choices = mobileChoices,
                selectedChoiceId = settings.audioQualityMobile,
                description = stringResource(Res.string.audio_quality_mobile_desc),
            ) {
                settings.audioQualityMobile = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            choice(
                id = "downloadAudioQuality",
                title = stringResource(Res.string.ahu_download_quality),
                valueLabel = mobileChoices.firstOrNull { it.id == settings.downloadAudioQuality }?.label,
                choices = mobileChoices,
                selectedChoiceId = settings.downloadAudioQuality,
                description = stringResource(Res.string.ahu_download_quality_desc),
            ) {
                settings.downloadAudioQuality = it
            }
            if (host.platform != SettingsPlatform.IOS && Legacy.sponsorBlock) {
                switch(
                    id = "sponsorBlockEnabled",
                    title = stringResource(Res.string.sponsorblock_podcasts),
                    description = stringResource(Res.string.sponsorblock_podcasts_description),
                    checked = settings.sponsorBlockEnabled,
                ) { settings.sponsorBlockEnabled = it }
            }
            switch(
                id = "skipSilence",
                title = stringResource(Res.string.skip_silence),
                description = stringResource(Res.string.skip_silence_desc),
                checked = settings.skipSilence,
            ) {
                settings.skipSilence = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            if (host.platform != SettingsPlatform.IOS) {
                switch(
                    id = "skipSilenceInstant",
                    title = stringResource(Res.string.skip_silence_instant),
                    description =
                        if (settings.skipSilence) {
                            stringResource(Res.string.skip_silence_instant_desc)
                        } else {
                            stringResource(Res.string.settings_requires_enabled, stringResource(Res.string.skip_silence))
                        },
                    checked = settings.skipSilenceInstant,
                    enabled = settings.skipSilence,
                ) {
                    settings.skipSilenceInstant = it
                    host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
                }
            }
            switch(
                id = "keepPausedOnSongChange",
                title = stringResource(Res.string.keep_paused_on_song_change),
                description = stringResource(Res.string.keep_paused_on_song_change_description),
                checked = settings.keepPausedOnSongChange,
            ) { settings.keepPausedOnSongChange = it }
            switch(
                id = "autoSkipOnError",
                title = stringResource(Res.string.auto_skip_next_on_error),
                description = stringResource(Res.string.auto_skip_next_on_error_desc),
                checked = settings.autoSkipNextOnError,
            ) { settings.autoSkipNextOnError = it }
            inlineSlider(
                id = "seekDuration",
                title = stringResource(Res.string.seek_duration),
                description =
                    stringResource(
                        when (host.platform) {
                            SettingsPlatform.DESKTOP -> Res.string.seek_duration_description
                            SettingsPlatform.ANDROID -> Res.string.seek_duration_description_android
                            SettingsPlatform.IOS -> Res.string.seek_duration_description_skip_controls
                        },
                    ),
                valueLabel = stringResource(Res.string.settings_seconds_short, settings.seekDurationSeconds),
                value = settings.seekDurationSeconds.toFloat(),
                defaultValue = settings.defaultValue(settings::seekDurationSeconds).toFloat(),
                range = 5f..30f,
                steps = 4,
            ) { settings.seekDurationSeconds = it.roundToInt() }
            if (host.platform != SettingsPlatform.DESKTOP) {
                switch(
                    id = "seekExtraSeconds",
                    title = stringResource(Res.string.seek_seconds_addup),
                    description = stringResource(Res.string.seek_seconds_addup_desc),
                    checked = settings.seekExtraSeconds,
                ) { settings.seekExtraSeconds = it }
            }
            switch(
                id = "varispeed",
                title = stringResource(Res.string.varispeed),
                description = stringResource(Res.string.varispeed_description),
                checked = settings.varispeed,
            ) { enabled ->
                settings.varispeed = enabled
                if (enabled) {
                    settings.playbackPitch = settings.playbackSpeed
                    host.onFloatSettingChanged(SettingsChangeEffect.PLAYBACK_PITCH, settings.playbackPitch)
                }
            }
            if (host.platform == SettingsPlatform.ANDROID) {
                switch(
                    id = "audioTrackPlaybackParams",
                    title = stringResource(Res.string.audio_track_playback_params),
                    description = stringResource(Res.string.audio_track_playback_params_description),
                    checked = settings.audioTrackPlaybackParams,
                ) { settings.audioTrackPlaybackParams = it }
                switch(
                    id = "playOverOtherAudio",
                    title = stringResource(Res.string.play_over_other_audio),
                    description = stringResource(Res.string.play_over_other_audio_description),
                    checked = settings.playOverOtherAudio,
                ) { settings.playOverOtherAudio = it }
                val compressorChoices =
                    CompressorLevel.entries.map { SettingsChoice(it.ordinal.toString(), stringResource(it.labelRes())) }
                choice(
                    id = "compressorLevel",
                    title = stringResource(Res.string.compressor),
                    description = stringResource(Res.string.music_effects_description),
                    valueLabel = compressorChoices.first { it.id == settings.compressorLevel.toString() }.label,
                    choices = compressorChoices,
                    selectedChoiceId = settings.compressorLevel.toString(),
                ) { settings.compressorLevel = it.toInt() }
                val warmthChoices =
                    WarmthLevel.entries.map { SettingsChoice(it.ordinal.toString(), stringResource(it.labelRes())) }
                choice(
                    id = "warmthLevel",
                    title = stringResource(Res.string.warmth),
                    valueLabel = warmthChoices.first { it.id == settings.warmthLevel.toString() }.label,
                    choices = warmthChoices,
                    selectedChoiceId = settings.warmthLevel.toString(),
                ) { settings.warmthLevel = it.toInt() }
                switch(
                    id = "lofiEffect",
                    title = stringResource(Res.string.lofi),
                    description = stringResource(Res.string.lofi_description),
                    checked = settings.lofiEffect,
                ) { settings.lofiEffect = it }
                val reverbChoices =
                    ReverbPreset.entries.map { SettingsChoice(it.ordinal.toString(), stringResource(it.labelRes())) }
                choice(
                    id = "reverbPreset",
                    title = stringResource(Res.string.reverb),
                    valueLabel = reverbChoices.first { it.id == settings.reverbPreset.toString() }.label,
                    choices = reverbChoices,
                    selectedChoiceId = settings.reverbPreset.toString(),
                ) { settings.reverbPreset = it.toInt() }
            }
            if (host.platform == SettingsPlatform.DESKTOP) {
                val playbackSpeed = host.playbackSpeedOverride ?: settings.playbackSpeed
                inlineSlider(
                    id = "playbackSpeed",
                    title = stringResource(Res.string.playback_speed),
                    description = host.playbackSpeedDescription,
                    valueLabel = stringResource(Res.string.playback_speed_value, formatPlaybackSpeed(playbackSpeed)),
                    value = playbackSpeed.coerceIn(0.5f, 2f),
                    defaultValue = settings.defaultValue(settings::playbackSpeed),
                    range = 0.5f..2f,
                    steps = 29,
                    enabled = host.playbackSpeedEnabled,
                ) { value ->
                    val rounded = (value * 20).roundToInt() / 20f
                    settings.playbackSpeed = rounded
                    host.onFloatSettingChanged(SettingsChangeEffect.PLAYBACK_SPEED, rounded)
                    if (settings.varispeed) {
                        settings.playbackPitch = rounded
                        host.onFloatSettingChanged(SettingsChangeEffect.PLAYBACK_PITCH, rounded)
                    }
                }
                if (!settings.varispeed) {
                    val playbackPitchSemitones = playbackPitchToSemitones(settings.playbackPitch)
                    inlineSlider(
                        id = "playbackPitch",
                        title = stringResource(Res.string.playback_pitch),
                        valueLabel = formatPlaybackPitch(playbackPitchSemitones),
                        value = playbackPitchSemitones,
                        defaultValue = playbackPitchToSemitones(settings.defaultValue(settings::playbackPitch)),
                        range = -12f..12f,
                        steps = 479,
                    ) { value ->
                        val semitones = (value * 20).roundToInt() / 20f
                        settings.playbackPitch = semitonesToPlaybackPitch(semitones)
                        host.onFloatSettingChanged(SettingsChangeEffect.PLAYBACK_PITCH, settings.playbackPitch)
                    }
                }
            }
        }
        group("sound", stringResource(Res.string.settings_sound)) {
            switch(
                "audioNormalization",
                stringResource(Res.string.audio_normalization),
                checked = settings.audioNormalization,
                description = stringResource(Res.string.settings_normalization_summary),
            ) {
                settings.audioNormalization = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            choice(
                id = "loudnessLevel",
                title = stringResource(Res.string.loudness_level),
                valueLabel = loudnessLevelChoices.first { it.id == settings.loudnessLevel.name }.label,
                choices = loudnessLevelChoices,
                selectedChoiceId = settings.loudnessLevel.name,
                enabled = settings.audioNormalization,
                description = stringResource(Res.string.settings_loudness_target_summary),
            ) {
                settings.loudnessLevel = LoudnessLevel.valueOf(it)
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            if (SettingsPageId.EQUALIZER in host.availablePages) {
                navigation(
                    "equalizer",
                    stringResource(Res.string.metroeq),
                    SettingsPageId.EQUALIZER,
                    description = stringResource(Res.string.settings_equalizer_overview),
                )
            }
            switch(
                id = "crossfadeEnabled",
                title = stringResource(Res.string.crossfade),
                description = stringResource(Res.string.track_transition_fade_desc),
                checked = settings.crossfadeEnabled,
            ) {
                settings.crossfadeEnabled = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            inlineSlider(
                id = "crossfadeDuration",
                title = stringResource(Res.string.crossfade_duration),
                valueLabel = stringResource(Res.string.settings_seconds_short, settings.crossfadeDuration.roundToInt()),
                value = settings.crossfadeDuration,
                defaultValue = settings.defaultValue(settings::crossfadeDuration),
                range = 1f..15f,
                steps = 13,
                enabled = settings.crossfadeEnabled,
            ) {
                settings.crossfadeDuration = it.roundToInt().toFloat()
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
            switch(
                id = "crossfadeGapless",
                title = stringResource(Res.string.crossfade_gapless),
                description = stringResource(Res.string.crossfade_gapless_desc),
                checked = settings.crossfadeGapless,
                enabled = settings.crossfadeEnabled,
            ) {
                settings.crossfadeGapless = it
                host.onSettingChanged(SettingsChangeEffect.AUDIO, null)
            }
        }
        if (host.platform == SettingsPlatform.ANDROID) {
            val bufferChoices =
                listOf(
                    SettingsChoice(BufferAhead.NORMAL.name, stringResource(Res.string.buffer_ahead_normal)),
                    SettingsChoice(BufferAhead.LARGE.name, stringResource(Res.string.buffer_ahead_large)),
                )
            group("driving", stringResource(Res.string.driving_group)) {
                choice(
                    id = "bufferAhead",
                    title = stringResource(Res.string.buffer_ahead),
                    valueLabel = bufferChoices.first { it.id == settings.bufferAhead.name }.label,
                    choices = bufferChoices,
                    selectedChoiceId = settings.bufferAhead.name,
                    description = stringResource(Res.string.buffer_ahead_description),
                ) { settings.bufferAhead = BufferAhead.valueOf(it) }
                switch(
                    id = "offlineMode",
                    title = stringResource(Res.string.ahu_offline_mode),
                    description = stringResource(Res.string.ahu_offline_mode_desc),
                    checked = settings.offlineMode,
                ) { settings.offlineMode = it }
                switch(
                    id = "ahuGestureMode",
                    title = stringResource(Res.string.ahu_gesture_mode),
                    description = stringResource(Res.string.ahu_gesture_mode_desc),
                    checked = settings.ahuGestureMode,
                ) { settings.ahuGestureMode = it }
                switch(
                    id = "preferIpv4",
                    title = stringResource(Res.string.ahu_prefer_ipv4),
                    description = stringResource(Res.string.ahu_prefer_ipv4_desc),
                    checked = settings.preferIpv4,
                ) { settings.preferIpv4 = it }
                switch(
                    id = "autoResumeOnStart",
                    title = stringResource(Res.string.ahu_auto_resume),
                    description = stringResource(Res.string.ahu_auto_resume_desc),
                    checked = settings.autoResumeOnStart,
                ) { settings.autoResumeOnStart = it }
                choice(
                    id = "startVolumePercent",
                    title = stringResource(Res.string.ahu_start_volume),
                    description = stringResource(Res.string.ahu_start_volume_desc),
                    valueLabel =
                        if (settings.startVolumePercent == 0) {
                            stringResource(Res.string.ahu_start_volume_unchanged)
                        } else {
                            stringResource(Res.string.ahu_percent_value, settings.startVolumePercent)
                        },
                    choices =
                        listOf(0, 20, 30, 40, 50, 60).map {
                            SettingsChoice(
                                it.toString(),
                                if (it ==
                                    0
                                ) {
                                    stringResource(Res.string.ahu_start_volume_unchanged)
                                } else {
                                    stringResource(Res.string.ahu_percent_value, it)
                                },
                            )
                        },
                    selectedChoiceId = settings.startVolumePercent.toString(),
                ) { settings.startVolumePercent = it.toInt() }
                if (host.supportsNavigationPrompts) {
                    switch(
                        id = "pauseForPrompts",
                        title = stringResource(Res.string.ahu_pause_for_prompts),
                        description = stringResource(Res.string.ahu_pause_for_prompts_desc),
                        checked = settings.pauseForPrompts,
                    ) { settings.pauseForPrompts = it }
                }
                switch(
                    id = "prefetchPlaylists",
                    title = stringResource(Res.string.ahu_prefetch_playlists),
                    description = stringResource(Res.string.ahu_prefetch_playlists_desc),
                    checked = settings.prefetchPlaylists,
                ) { settings.prefetchPlaylists = it }
            }
        }
        group("queue", stringResource(Res.string.queue)) {
            switch(
                id = "playNextInOrder",
                title = stringResource(Res.string.ahu_play_next_in_order),
                description = stringResource(Res.string.ahu_play_next_in_order_desc),
                checked = settings.playNextInOrder,
            ) { settings.playNextInOrder = it }
            switch(
                id = "legacyShuffle",
                title = stringResource(Res.string.legacy_shuffle),
                description = stringResource(Res.string.legacy_shuffle_desc),
                checked = settings.useLegacyShuffle,
            ) { settings.useLegacyShuffle = it }
            switch(
                id = "spreadShuffle",
                title = stringResource(Res.string.spread_shuffle),
                description = stringResource(Res.string.spread_shuffle_description),
                checked = settings.spreadShuffle,
            ) { settings.spreadShuffle = it }
            switch(
                id = "persistentQueue",
                title = stringResource(Res.string.persistent_queue),
                description = stringResource(Res.string.persistent_queue_desc),
                checked = settings.persistentQueue,
            ) { settings.persistentQueue = it }
            if (settings.persistentQueue) {
                switch(
                    id = "promptContinuePlayback",
                    title = stringResource(Res.string.prompt_continue_playback),
                    description = stringResource(Res.string.settings_resume_prompt_summary),
                    checked = settings.promptContinuePlayback,
                ) { settings.promptContinuePlayback = it }
            }
            switch(
                id = "persistentShuffle",
                title = stringResource(Res.string.persistent_shuffle_title),
                description = stringResource(Res.string.persistent_shuffle_desc),
                checked = settings.persistentShuffleAcrossQueues,
            ) { settings.persistentShuffleAcrossQueues = it }
            switch(
                id = "preventDuplicates",
                title = stringResource(Res.string.prevent_duplicate_tracks_in_queue),
                description = stringResource(Res.string.prevent_duplicate_tracks_in_queue_desc),
                checked = settings.preventDuplicateTracksInQueue,
            ) { settings.preventDuplicateTracksInQueue = it }
            switch(
                id = "autoLoadMore",
                title = stringResource(Res.string.auto_load_more),
                description = stringResource(Res.string.auto_load_more_desc),
                checked = settings.autoLoadMore,
            ) { settings.autoLoadMore = it }
            switch(
                id = "classicRecommendations",
                title = stringResource(Res.string.classic_recommendations),
                description =
                    stringResource(
                        if (host.platform == SettingsPlatform.DESKTOP) {
                            Res.string.classic_recommendations_desc_desktop
                        } else {
                            Res.string.classic_recommendations_desc
                        },
                    ),
                checked = settings.classicRecommendations,
            ) { settings.classicRecommendations = it }
            switch(
                id = "rememberShuffleRepeat",
                title = stringResource(Res.string.remember_shuffle_and_repeat),
                description = stringResource(Res.string.remember_shuffle_and_repeat_desc),
                checked = settings.rememberShuffleAndRepeat,
            ) { settings.rememberShuffleAndRepeat = it }
            switch(
                id = "autoDownloadOnLike",
                title = stringResource(Res.string.auto_download_on_like),
                checked = settings.autoDownloadOnLike,
            ) { enabled ->
                if (host.platform == SettingsPlatform.ANDROID) {
                    host.onSettingChanged(SettingsChangeEffect.AUTO_DOWNLOAD_ON_LIKE, enabled)
                } else {
                    settings.autoDownloadOnLike = enabled
                }
            }
            if (host.platform == SettingsPlatform.ANDROID) {
                switch(
                    id = "downloadWifiOnly",
                    title = stringResource(Res.string.download_wifi_only),
                    description = stringResource(Res.string.download_wifi_only_desc),
                    checked = settings.downloadWifiOnly,
                ) { settings.downloadWifiOnly = it }
            }
            if (host.platform != SettingsPlatform.IOS) {
                switch(
                    id = "autoDownloadSavedCollections",
                    title = stringResource(Res.string.auto_download_saved_collections),
                    checked = settings.autoDownloadSavedCollections,
                ) { enabled ->
                    if (host.platform == SettingsPlatform.ANDROID) {
                        host.onSettingChanged(SettingsChangeEffect.AUTO_DOWNLOAD_SAVED_COLLECTIONS, enabled)
                    } else {
                        settings.autoDownloadSavedCollections = enabled
                    }
                }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("device", stringResource(Res.string.appearance_misc)) {
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        "stopOnTaskClear",
                        stringResource(Res.string.stop_music_on_task_clear),
                        checked = settings.stopMusicOnTaskClear,
                        description = stringResource(Res.string.settings_stop_on_close_summary),
                    ) {
                        settings.stopMusicOnTaskClear = it
                    }
                    switch(
                        id = "resumeOnBluetoothConnect",
                        title = stringResource(Res.string.resume_on_bluetooth_connect),
                        description = stringResource(Res.string.resume_on_bluetooth_connect_desc),
                        checked = settings.resumeOnBluetoothConnect,
                    ) { settings.resumeOnBluetoothConnect = it }
                }
                switch(
                    id = "pauseOnMute",
                    title = stringResource(Res.string.pause_music_when_media_is_muted),
                    description = stringResource(Res.string.pause_music_when_media_is_muted_desc),
                    checked = settings.pauseOnMute,
                ) { settings.pauseOnMute = it }
                val choices =
                    listOf(
                        SettingsChoice(KeepScreenOnMode.NEVER.name, stringResource(Res.string.none)),
                        SettingsChoice(KeepScreenOnMode.PLAYER.name, stringResource(Res.string.appearance_player)),
                        SettingsChoice(KeepScreenOnMode.LYRICS.name, stringResource(Res.string.lyrics)),
                        SettingsChoice(
                            KeepScreenOnMode.PLAYER_AND_LYRICS.name,
                            stringResource(
                                Res.string.keep_screen_on_both,
                                stringResource(Res.string.lyrics),
                                stringResource(Res.string.appearance_player),
                            ),
                        ),
                    )
                choice(
                    id = "keepScreenOnMode",
                    title = stringResource(Res.string.keep_screen_on),
                    valueLabel = choices.first { it.id == settings.keepScreenOnMode.name }.label,
                    choices = choices,
                    selectedChoiceId = settings.keepScreenOnMode.name,
                    description = stringResource(Res.string.settings_screen_awake_summary),
                ) { settings.keepScreenOnMode = KeepScreenOnMode.valueOf(it) }
            }
        }
    }
}

@Composable
private fun SettingsGroupRegistryBuilder.videoPlaybackSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val musicVideoQualityChoices =
        MusicVideoQuality.entries.map { quality ->
            SettingsChoice(
                quality.name,
                if (quality == MusicVideoQuality.AUTO) {
                    stringResource(Res.string.music_video_quality_auto)
                } else {
                    stringResource(Res.string.music_video_quality_resolution, quality.name.drop(1))
                },
            )
        }
    switch(
        id = "musicVideoPlaybackEnabled",
        title = stringResource(Res.string.play_music_videos),
        description = stringResource(Res.string.play_music_videos_description),
        checked = settings.musicVideoPlaybackEnabled,
    ) { enabled ->
        settings.musicVideoPlaybackEnabled = enabled
        host.onSettingChanged(SettingsChangeEffect.VIDEO_PLAYBACK, enabled)
    }
    choice(
        id = "musicVideoQuality",
        title = stringResource(Res.string.music_video_quality),
        description = stringResource(Res.string.music_video_quality_desc),
        valueLabel = musicVideoQualityChoices.firstOrNull { it.id == settings.musicVideoQuality.name }?.label,
        choices = musicVideoQualityChoices,
        selectedChoiceId = settings.musicVideoQuality.name,
        enabled = settings.musicVideoPlaybackEnabled,
    ) { choiceId ->
        runCatching { MusicVideoQuality.valueOf(choiceId) }.getOrNull()?.let {
            settings.musicVideoQuality = it
        }
    }
}
