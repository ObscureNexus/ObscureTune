/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.metrolist.shared.generated.resources.ahu_tech_download_rate
import com.metrolist.shared.generated.resources.ahu_tech_group_connection
import com.metrolist.shared.generated.resources.ahu_tech_group_playback
import com.metrolist.shared.generated.resources.ahu_tech_group_stream
import com.metrolist.shared.generated.resources.ahu_tech_loudness
import com.metrolist.shared.generated.resources.ahu_tech_network
import com.metrolist.shared.generated.resources.bitrate
import com.metrolist.shared.generated.resources.bitrate_value
import com.metrolist.shared.generated.resources.client
import com.metrolist.shared.generated.resources.codecs
import com.metrolist.shared.generated.resources.file_size
import com.metrolist.shared.generated.resources.itag
import com.metrolist.shared.generated.resources.loudness_value
import com.metrolist.shared.generated.resources.mime_type
import com.metrolist.shared.generated.resources.sample_rate
import com.metrolist.shared.generated.resources.sample_rate_value
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.utils.formatLoudness
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackBandwidthMeter
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val BYTES_PER_MB = 1_048_576.0
private const val BITS_PER_MBIT = 1_000_000.0
private const val RATE_REFRESH_MS = 1_000L
private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_MINUTE = 60
private const val LOW_BUFFER_MS = 5_000L

private class TechRow(
    val label: String,
    val value: String,
    val warn: Boolean = false,
)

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
    framed: Boolean = true,
) {
    val resource by viewModel.playbackResource.collectAsState()
    val network by PlaybackNetworkStateStore.state.collectAsState()
    val position by viewModel.currentPosition.collectAsState()
    val buffered by viewModel.bufferedPosition.collectAsState()
    val current = resource?.takeIf { it.videoId == songId }
    val boost = Settings.shared.audioBoostDb
    var downloadRate by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            downloadRate = PlaybackBandwidthMeter.recentBandwidthBps()
            delay(RATE_REFRESH_MS)
        }
    }
    val bufferAhead = (buffered - position).coerceAtLeast(0)
    val streamRows =
        buildList {
            current?.codecs?.takeIf { it.isNotBlank() }?.let { add(TechRow(stringResource(Res.string.codecs), it)) }
            current?.mimeType?.takeIf { it.isNotBlank() }?.let { add(TechRow(stringResource(Res.string.mime_type), it)) }
            current?.bitrate?.takeIf { it > 0 }?.let {
                add(TechRow(stringResource(Res.string.bitrate), stringResource(Res.string.bitrate_value, it / 1000)))
            }
            current?.sampleRate?.takeIf { it > 0 }?.let {
                add(TechRow(stringResource(Res.string.sample_rate), stringResource(Res.string.sample_rate_value, it)))
            }
            current?.itag?.let { add(TechRow(stringResource(Res.string.itag), it.toString())) }
        }
    val connectionRows =
        buildList {
            current?.clientName?.takeIf { it.isNotBlank() && it != "unknown" }?.let { add(TechRow(stringResource(Res.string.client), it)) }
            current?.contentLengthBytes?.takeIf { it > 0 }?.let {
                add(TechRow(stringResource(Res.string.file_size), "%.1f MB".format(it / BYTES_PER_MB)))
            }
            add(
                TechRow(
                    stringResource(Res.string.ahu_tech_network),
                    stringResource(
                        when {
                            !network.connected -> Res.string.ahu_net_offline
                            network.isCellular -> Res.string.ahu_net_mobile
                            else -> Res.string.ahu_net_wifi
                        },
                    ),
                    warn = !network.connected,
                ),
            )
            add(
                TechRow(
                    stringResource(Res.string.ahu_tech_download_rate),
                    downloadRate?.let { "%.1f Mbit/s".format(it / BITS_PER_MBIT) } ?: "–",
                ),
            )
        }
    val playbackRows =
        buildList {
            current?.loudnessDb?.let {
                add(TechRow(stringResource(Res.string.ahu_tech_loudness), stringResource(Res.string.loudness_value, formatLoudness(it))))
            }
            add(
                TechRow(
                    stringResource(Res.string.ahu_tech_buffer),
                    clock(bufferAhead),
                    warn =
                        bufferAhead < LOW_BUFFER_MS && current != null,
                ),
            )
            add(TechRow(stringResource(Res.string.ahu_tech_boost), "+${boost.toInt()} dB"))
        }
    val groups =
        listOf(
            stringResource(Res.string.ahu_tech_group_stream) to streamRows,
            stringResource(Res.string.ahu_tech_group_connection) to connectionRows,
            stringResource(Res.string.ahu_tech_group_playback) to playbackRows,
        ).filter { it.second.isNotEmpty() }
    val scroll = rememberScrollState()
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .then(if (framed) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape) else Modifier)
                .ahuScrollbar(scroll)
                .verticalScroll(scroll)
                .padding(AhuSpacing.M),
        verticalArrangement = Arrangement.spacedBy(AhuSpacing.S),
    ) {
        groups.forEach { (title, rows) ->
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = AhuSpacing.S),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.padding(end = AhuSpacing.M),
                    )
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        color = if (row.warn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
