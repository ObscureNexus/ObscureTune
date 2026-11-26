/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.EqualizerProfiles
import com.metrolist.shared.equalizer.MAX_AUDIO_BOOST_DB
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_audio
import com.metrolist.shared.generated.resources.ahu_audio_equalizer_description
import com.metrolist.shared.generated.resources.audio_normalization
import com.metrolist.shared.generated.resources.equalizer
import com.metrolist.shared.generated.resources.loudness_level
import com.metrolist.shared.generated.resources.loudness_level_aggressive
import com.metrolist.shared.generated.resources.loudness_level_balanced
import com.metrolist.shared.generated.resources.loudness_level_loud
import com.metrolist.shared.generated.resources.loudness_level_quiet
import com.metrolist.shared.generated.resources.settings_normalization_summary
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.generated.resources.volume_boost_description
import com.metrolist.shared.settings.LoudnessLevel
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ModalBottomSheet
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Quick sound controls for the player pane: volume boost (the MetroEQ output preamp), loudness normalization and
 * the entry to the full equalizer. Settings are observed by the player, so changes apply immediately.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AhuAudioSheet(
    onDismiss: () -> Unit,
    onOpenEqualizer: () -> Unit,
) {
    val settings = Settings.shared
    val boost = settings.audioBoostDb.coerceIn(0f, MAX_AUDIO_BOOST_DB.toFloat())
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(Res.string.ahu_audio), style = MaterialTheme.typography.titleLarge)

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(Res.string.volume_boost),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text("+${boost.roundToInt()} dB", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    stringResource(Res.string.volume_boost_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = boost,
                    onValueChange = { EqualizerProfiles.setPreamp(it.roundToInt().toDouble()) },
                    valueRange = 0f..MAX_AUDIO_BOOST_DB.toFloat(),
                    steps = MAX_AUDIO_BOOST_DB.toInt() - 1,
                )
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.audio_normalization), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(Res.string.settings_normalization_summary),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = settings.audioNormalization, onCheckedChange = { settings.audioNormalization = it })
                }
                if (settings.audioNormalization) {
                    Text(
                        stringResource(Res.string.loudness_level),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        LoudnessLevel.entries.forEach { level ->
                            FilterChip(
                                selected = settings.loudnessLevel == level,
                                onClick = { settings.loudnessLevel = level },
                                label = {
                                    Text(
                                        stringResource(
                                            when (level) {
                                                LoudnessLevel.AGGRESSIVE -> Res.string.loudness_level_aggressive
                                                LoudnessLevel.LOUD -> Res.string.loudness_level_loud
                                                LoudnessLevel.BALANCED -> Res.string.loudness_level_balanced
                                                LoudnessLevel.QUIET -> Res.string.loudness_level_quiet
                                            },
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenEqualizer).padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(MetrolistIcons.Outlined.Equalizer, contentDescription = null)
                Column {
                    Text(stringResource(Res.string.equalizer), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(Res.string.ahu_audio_equalizer_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
