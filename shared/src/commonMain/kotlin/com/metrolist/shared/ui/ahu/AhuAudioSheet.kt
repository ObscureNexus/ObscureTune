/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.equalizer.EqualizerProfiles
import com.metrolist.shared.equalizer.MAX_AUDIO_BOOST_DB
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.volume_boost
import com.metrolist.shared.generated.resources.volume_boost_description
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ModalBottomSheet
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Volume boost only: the MetroEQ output preamp from 0 to +12 dB. The full equalizer and the normalization stay in
 * the regular player menu and the settings. The player observes the value, so a change applies immediately.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhuAudioSheet(onDismiss: () -> Unit) {
    val boost = Settings.shared.audioBoostDb.coerceIn(0f, MAX_AUDIO_BOOST_DB.toFloat())
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.volume_boost), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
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
    }
}
