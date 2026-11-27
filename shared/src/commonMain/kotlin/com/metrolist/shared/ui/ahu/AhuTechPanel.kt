/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_net_mobile
import com.metrolist.shared.generated.resources.ahu_net_offline
import com.metrolist.shared.generated.resources.ahu_net_wifi
import com.metrolist.shared.generated.resources.ahu_tech_boost
import com.metrolist.shared.generated.resources.ahu_tech_buffer
import com.metrolist.shared.generated.resources.ahu_tech_network
import com.metrolist.shared.generated.resources.ahu_tech_show_cover
import com.metrolist.shared.generated.resources.ahu_tech_show_info
import com.metrolist.shared.generated.resources.bitrate
import com.metrolist.shared.generated.resources.bitrate_value
import com.metrolist.shared.generated.resources.client
import com.metrolist.shared.generated.resources.codecs
import com.metrolist.shared.generated.resources.file_size
import com.metrolist.shared.generated.resources.itag
import com.metrolist.shared.generated.resources.loudness
import com.metrolist.shared.generated.resources.loudness_value
import com.metrolist.shared.generated.resources.mime_type
import com.metrolist.shared.generated.resources.sample_rate
import com.metrolist.shared.generated.resources.sample_rate_value
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.utils.formatLoudness
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import org.jetbrains.compose.resources.stringResource

private const val BYTES_PER_MB = 1_048_576.0
private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_MINUTE = 60

private fun clock(milliseconds: Long): String {
    val total = milliseconds / MILLIS_PER_SECOND
    return "${total / SECONDS_PER_MINUTE}:${(total % SECONDS_PER_MINUTE).toString().padStart(2, '0')}"
}

/** The live technical facts of the running stream, shown in place of the cover. */
@Composable
fun AhuTechPanel(
    viewModel: PlayerViewModel,
    songId: String,
    modifier: Modifier = Modifier,
) {
    val resource by viewModel.playbackResource.collectAsState()
    val network by PlaybackNetworkStateStore.state.collectAsState()
    val position by viewModel.currentPosition.collectAsState()
    val buffered by viewModel.bufferedPosition.collectAsState()
    val current = resource?.takeIf { it.videoId == songId }
    val boost = Settings.shared.audioBoostDb
    val rows =
        buildList {
            current?.codecs?.takeIf { it.isNotBlank() }?.let { add(stringResource(Res.string.codecs) to it) }
            current?.mimeType?.takeIf { it.isNotBlank() }?.let { add(stringResource(Res.string.mime_type) to it) }
            current?.bitrate?.takeIf { it > 0 }?.let {
                add(stringResource(Res.string.bitrate) to stringResource(Res.string.bitrate_value, it / 1000))
            }
            current?.sampleRate?.takeIf { it > 0 }?.let {
                add(stringResource(Res.string.sample_rate) to stringResource(Res.string.sample_rate_value, it))
            }
            current?.itag?.let { add(stringResource(Res.string.itag) to it.toString()) }
            current?.clientName?.takeIf { it.isNotBlank() && it != "unknown" }?.let { add(stringResource(Res.string.client) to it) }
            current?.contentLengthBytes?.takeIf { it > 0 }?.let {
                add(stringResource(Res.string.file_size) to "%.1f MB".format(it / BYTES_PER_MB))
            }
            current?.loudnessDb?.let {
                add(stringResource(Res.string.loudness) to stringResource(Res.string.loudness_value, formatLoudness(it)))
            }
            add(stringResource(Res.string.ahu_tech_buffer) to clock((buffered - position).coerceAtLeast(0)))
            add(stringResource(Res.string.ahu_tech_boost) to "+${boost.toInt()} dB")
            add(
                stringResource(Res.string.ahu_tech_network) to
                    stringResource(
                        when {
                            !network.connected -> Res.string.ahu_net_offline
                            network.isCellular -> Res.string.ahu_net_mobile
                            else -> Res.string.ahu_net_wifi
                        },
                    ),
            )
        }
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                .verticalScroll(rememberScrollState())
                .padding(AhuSpacing.M),
        verticalArrangement = Arrangement.spacedBy(AhuSpacing.S),
    ) {
        rows.forEach { (label, value) ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

/** Switch in the corner of the cover area: cover or technical information. */
@Composable
fun AhuTechToggle(
    showTech: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        IconButton(onClick = onToggle, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
            Icon(
                imageVector = if (showTech) MetrolistIcons.Outlined.Image else MetrolistIcons.Outlined.Info,
                contentDescription = stringResource(if (showTech) Res.string.ahu_tech_show_cover else Res.string.ahu_tech_show_info),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
