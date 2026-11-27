/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_info_boost
import com.metrolist.shared.generated.resources.ahu_info_buffer
import com.metrolist.shared.generated.resources.ahu_net_mobile
import com.metrolist.shared.generated.resources.ahu_net_offline
import com.metrolist.shared.generated.resources.ahu_net_wifi
import com.metrolist.shared.generated.resources.ahu_status_buffer_low
import com.metrolist.shared.generated.resources.ahu_status_offline
import com.metrolist.shared.generated.resources.ahu_status_wifi_wait
import com.metrolist.shared.generated.resources.bitrate_value
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.sample_rate_value
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.stringResource

/** Runtime facts other layers publish for the status banners. */
object AhuStatus {
    /** True while queued downloads wait for an unmetered connection ("Wi-Fi only"). */
    val downloadsWaitingForWifi = MutableStateFlow(false)
}

enum class AhuBannerKind { INFO, WARNING, ERROR, SUCCESS }

private const val BUFFER_LOW_MS = 3_000L
private const val SECONDS_PER_MINUTE = 60
private const val MILLIS_PER_SECOND = 1000L

private data class BannerColors(
    val accent: Color,
    val fill: Color,
)

/** Carbon support colours (error, warning, success, info) for the dark and the light theme. */
@Composable
private fun bannerColors(kind: AhuBannerKind): BannerColors {
    val light = Ahu.carbonLight
    val accent =
        when (kind) {
            AhuBannerKind.ERROR -> if (light) Color(0xFFDA1E28) else Color(0xFFFA4D56)
            AhuBannerKind.WARNING -> Color(0xFFF1C21B)
            AhuBannerKind.SUCCESS -> if (light) Color(0xFF24A148) else Color(0xFF42BE65)
            AhuBannerKind.INFO -> if (light) Color(0xFF0043CE) else Color(0xFF4589FF)
        }
    return BannerColors(accent, MaterialTheme.colorScheme.surfaceContainerHigh)
}

/** Carbon inline notification: flat block, coloured left edge, icon, one line of text. */
@Composable
fun AhuBanner(
    kind: AhuBannerKind,
    text: String,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = bannerColors(kind)
    val icon: ImageVector =
        when (kind) {
            AhuBannerKind.ERROR -> MetrolistIcons.Filled.Error
            AhuBannerKind.WARNING -> MetrolistIcons.Filled.Warning
            AhuBannerKind.SUCCESS -> MetrolistIcons.Filled.Check
            AhuBannerKind.INFO -> MetrolistIcons.Filled.Info
        }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(colors.fill, RectangleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(AhuSpacing.Xs).fillMaxHeight().background(colors.accent))
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.padding(horizontal = AhuSpacing.M).size(20.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(vertical = AhuSpacing.M),
        )
        if (onDismiss != null) {
            IconButton(onClick = onDismiss, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                Icon(MetrolistIcons.Filled.Close, contentDescription = stringResource(Res.string.close))
            }
        }
    }
}

/** Offline, low buffer and "downloads wait for Wi-Fi" as inline banners; nothing is shown while all is well. */
@Composable
fun AhuStatusBanners(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val network by PlaybackNetworkStateStore.state.collectAsState()
    val waiting by AhuStatus.downloadsWaitingForWifi.collectAsState()
    val ui by viewModel.uiState.collectAsState()
    val position by viewModel.currentPosition.collectAsState()
    val buffered by viewModel.bufferedPosition.collectAsState()
    val loading by viewModel.isPlaybackLoading.collectAsState()
    val bufferLow =
        network.connected && ui.isPlaying && !loading && !ui.isResourceLive &&
            ui.duration > 0 && buffered < ui.duration - BUFFER_LOW_MS &&
            position > BUFFER_LOW_MS && buffered - position < BUFFER_LOW_MS
    if (network.connected && !bufferLow && !waiting) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AhuSpacing.Xs)) {
        if (!network.connected) AhuBanner(AhuBannerKind.ERROR, stringResource(Res.string.ahu_status_offline))
        if (bufferLow) AhuBanner(AhuBannerKind.WARNING, stringResource(Res.string.ahu_status_buffer_low))
        if (waiting) AhuBanner(AhuBannerKind.INFO, stringResource(Res.string.ahu_status_wifi_wait))
    }
}

private fun codecLabel(codecs: String?): String? {
    val c = codecs?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
    return when {
        "opus" in c -> "Opus"
        c.startsWith("mp4a") -> "AAC"
        "vorbis" in c -> "Vorbis"
        "flac" in c -> "FLAC"
        else -> codecs.substringBefore('.').uppercase()
    }
}

private fun clock(milliseconds: Long): String {
    val total = milliseconds / MILLIS_PER_SECOND
    return "${total / SECONDS_PER_MINUTE}:${(total % SECONDS_PER_MINUTE).toString().padStart(2, '0')}"
}

/** One line of stream facts: codec, bitrate, sample rate, buffer ahead, boost and network. */
@Composable
fun AhuStreamInfo(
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
    val parts =
        buildList {
            codecLabel(current?.codecs)?.let { add(it) }
            current?.bitrate?.takeIf { it > 0 }?.let { add(stringResource(Res.string.bitrate_value, it / 1000)) }
            current?.sampleRate?.takeIf { it > 0 }?.let { add(stringResource(Res.string.sample_rate_value, it)) }
            if (buffered > position) add(stringResource(Res.string.ahu_info_buffer, clock(buffered - position)))
            if (boost > 0f) add(stringResource(Res.string.ahu_info_boost, boost.toInt()))
            if (isNotEmpty()) {
                add(
                    stringResource(
                        when {
                            !network.connected -> Res.string.ahu_net_offline
                            network.isCellular -> Res.string.ahu_net_mobile
                            else -> Res.string.ahu_net_wifi
                        },
                    ),
                )
            }
        }
    // Without stream facts (nothing playing yet) a bare "Wi-Fi" says nothing.
    if (parts.isEmpty()) return
    Text(
        text = parts.joinToString("  ·  "),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth(),
    )
}
