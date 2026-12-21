package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.CompressorLevel
import com.metrolist.shared.equalizer.MusicEffectsConfiguration
import com.metrolist.shared.equalizer.ReverbPreset
import com.metrolist.shared.equalizer.WarmthLevel
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.compressor
import com.metrolist.shared.generated.resources.compressor_light
import com.metrolist.shared.generated.resources.compressor_medium
import com.metrolist.shared.generated.resources.compressor_strong
import com.metrolist.shared.generated.resources.effect_off
import com.metrolist.shared.generated.resources.lofi
import com.metrolist.shared.generated.resources.lofi_description
import com.metrolist.shared.generated.resources.mix
import com.metrolist.shared.generated.resources.music_effects
import com.metrolist.shared.generated.resources.music_effects_description
import com.metrolist.shared.generated.resources.reset
import com.metrolist.shared.generated.resources.reverb
import com.metrolist.shared.generated.resources.reverb_hall
import com.metrolist.shared.generated.resources.reverb_plate
import com.metrolist.shared.generated.resources.reverb_room
import com.metrolist.shared.generated.resources.warmth
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.AhuSlider
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Compressor, warmth, lo-fi and reverb of the player; the player follows every change at once. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicEffectsSheet(onDismiss: () -> Unit) {
    val settings = Settings.shared
    val compressor = CompressorLevel.fromOrdinal(settings.compressorLevel)
    val reverb = ReverbPreset.fromOrdinal(settings.reverbPreset)
    val warmth = WarmthLevel.fromOrdinal(settings.warmthLevel)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(Res.string.music_effects),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    enabled =
                        !settings.musicEffects.isIdentity ||
                            settings.reverbMixPercent != MusicEffectsConfiguration.DEFAULT_REVERB_MIX_PERCENT,
                    onClick = {
                        settings.compressorLevel = 0
                        settings.reverbPreset = 0
                        settings.warmthLevel = 0
                        settings.lofiEffect = false
                        settings.reverbMixPercent = MusicEffectsConfiguration.DEFAULT_REVERB_MIX_PERCENT
                    },
                ) { Text(stringResource(Res.string.reset)) }
            }
            Text(
                stringResource(Res.string.music_effects_description),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Text(
                stringResource(Res.string.compressor),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            ChipShelf(
                options = CompressorLevel.entries,
                selectedOption = compressor,
                onSelectionChange = { if (it != null) settings.compressorLevel = it.ordinal },
                label = { stringResource(it.labelRes()) },
                selectionRequired = true,
                contentPadding = PaddingValues(horizontal = 16.dp),
            )
            Text(
                stringResource(Res.string.warmth),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            ChipShelf(
                options = WarmthLevel.entries,
                selectedOption = warmth,
                onSelectionChange = { if (it != null) settings.warmthLevel = it.ordinal },
                label = { stringResource(it.labelRes()) },
                selectionRequired = true,
                contentPadding = PaddingValues(horizontal = 16.dp),
            )
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.lofi), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(Res.string.lofi_description), style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = settings.lofiEffect, onCheckedChange = { settings.lofiEffect = it })
            }
            Text(
                stringResource(Res.string.reverb),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            ChipShelf(
                options = ReverbPreset.entries,
                selectedOption = reverb,
                onSelectionChange = { if (it != null) settings.reverbPreset = it.ordinal },
                label = { stringResource(it.labelRes()) },
                selectionRequired = true,
                contentPadding = PaddingValues(horizontal = 16.dp),
            )
            if (reverb != ReverbPreset.OFF) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.mix), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("${settings.reverbMixPercent} %", style = MaterialTheme.typography.titleMedium)
                }
                AhuSlider(
                    value = settings.reverbMixPercent.toFloat(),
                    onValueChange = { settings.reverbMixPercent = it.roundToInt() },
                    valueRange = 0f..MAX_REVERB_MIX_PERCENT,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

private const val MAX_REVERB_MIX_PERCENT = 100f

internal fun CompressorLevel.labelRes() =
    when (this) {
        CompressorLevel.OFF -> Res.string.effect_off
        CompressorLevel.LIGHT -> Res.string.compressor_light
        CompressorLevel.MEDIUM -> Res.string.compressor_medium
        CompressorLevel.STRONG -> Res.string.compressor_strong
    }

internal fun WarmthLevel.labelRes() =
    when (this) {
        WarmthLevel.OFF -> Res.string.effect_off
        WarmthLevel.LIGHT -> Res.string.compressor_light
        WarmthLevel.MEDIUM -> Res.string.compressor_medium
        WarmthLevel.STRONG -> Res.string.compressor_strong
    }

internal fun ReverbPreset.labelRes() =
    when (this) {
        ReverbPreset.OFF -> Res.string.effect_off
        ReverbPreset.ROOM -> Res.string.reverb_room
        ReverbPreset.HALL -> Res.string.reverb_hall
        ReverbPreset.PLATE -> Res.string.reverb_plate
    }
