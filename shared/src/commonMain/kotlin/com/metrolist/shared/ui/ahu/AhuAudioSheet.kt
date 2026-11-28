/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.EqualizerProfiles
import com.metrolist.shared.equalizer.MAX_AUDIO_BOOST_DB
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_audio_player_volume
import com.metrolist.shared.generated.resources.ahu_audio_system_volume
import com.metrolist.shared.generated.resources.equalizer
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.equalizer.MetroEqScreen
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private const val SYSTEM_VOLUME_POLL_MS = 500L
private const val PERCENT = 100
private val EqualizerHeight = 440.dp

@Composable
private fun VolumeRow(
    title: String,
    valueText: String,
    content: @Composable () -> Unit,
) {
    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Text(valueText, style = MaterialTheme.typography.titleMedium)
    }
    Box(Modifier.padding(horizontal = 16.dp)) { content() }
}

/**
 * The audio panel of the player pane, top to bottom: player volume, system (media) volume, volume boost (the MetroEQ
 * output preamp, 0 to +12 dB) and the equalizer. The player observes every value, so a change applies immediately.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhuAudioSheet(
    viewModel: PlayerViewModel,
    onDismiss: () -> Unit,
) {
    val boost = Settings.shared.audioBoostDb.coerceIn(0f, MAX_AUDIO_BOOST_DB.toFloat())
    val host = LocalAhuHostAudio.current
    val playerVolume by viewModel.playerVolume.collectAsState()
    val system = host?.systemVolume
    var systemLevel by remember { mutableIntStateOf(system?.current() ?: 0) }
    // The hardware keys change the system volume behind the panel's back; follow it while the panel is open.
    LaunchedEffect(system) {
        while (system != null) {
            systemLevel = system.current()
            delay(SYSTEM_VOLUME_POLL_MS)
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VolumeRow(stringResource(Res.string.ahu_audio_player_volume), "${(playerVolume * PERCENT).roundToInt()} %") {
                AhuSlider(value = playerVolume, onValueChange = viewModel::setPlayerVolume, valueRange = 0f..1f)
            }
            if (system != null && system.max > 0) {
                VolumeRow(stringResource(Res.string.ahu_audio_system_volume), "${systemLevel * PERCENT / system.max} %") {
                    AhuSlider(
                        value = systemLevel.toFloat(),
                        onValueChange = {
                            systemLevel = it.roundToInt()
                            system.set(systemLevel)
                        },
                        valueRange = 0f..system.max.toFloat(),
                        steps = (system.max - 1).coerceAtLeast(0),
                    )
                }
            }
            VolumeRow(stringResource(Res.string.volume_boost), "+${boost.roundToInt()} dB") {
                AhuSlider(
                    value = boost,
                    onValueChange = {
                        // The boost is part of the equalizer chain; it does nothing while the equalizer is off.
                        if (it > 0f && !Settings.shared.equalizerEnabled) EqualizerProfiles.setEnabled(true)
                        EqualizerProfiles.setPreamp(it.roundToInt().toDouble())
                    },
                    valueRange = 0f..MAX_AUDIO_BOOST_DB.toFloat(),
                    steps = MAX_AUDIO_BOOST_DB.toInt() - 1,
                )
            }
            Text(
                stringResource(Res.string.equalizer),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Box(Modifier.fillMaxWidth().height(EqualizerHeight)) {
                MetroEqScreen(rememberProfilePicker = host?.rememberProfilePicker)
            }
        }
    }
}
