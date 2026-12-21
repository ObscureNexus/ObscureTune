/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_seek_bar
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource

/**
 * Seek bar as one framed block: the frame slowly fills with the accent as the track plays, and the elapsed and
 * remaining times sit inside it. The text is drawn twice, each copy clipped to its own side of the fill edge, in the
 * content colour on the empty part and in the accent's own content colour on the filled part, so both stay readable. Its height equals a regular button.
 * A tap or a drag seeks. A [title] is drawn between the two times.
 */
@Composable
fun AhuSeekFrame(
    viewModel: PlayerViewModel,
    duration: Long,
    songId: String,
    isLive: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = Ahu.MIN_TOUCH_DP.dp,
    title: String? = null,
) {
    val position by viewModel.currentPosition.collectAsState()
    var dragFraction by remember(songId) { mutableStateOf<Float?>(null) }
    val total = duration.coerceAtLeast(0L)
    val fraction = (dragFraction ?: if (total > 0) position.toFloat() / total else 0f).coerceIn(0f, 1f)
    val shownMs = if (dragFraction != null) (fraction * total).toLong() else position
    val label = stringResource(Res.string.ahu_seek_bar)
    val frameColor = MaterialTheme.colorScheme.outline
    val fillColor = MaterialTheme.colorScheme.primary
    val onFill = MaterialTheme.colorScheme.onPrimary
    val onEmpty = MaterialTheme.colorScheme.onSurface
    val elapsed = formatClock(shownMs)
    val remaining = if (isLive || total <= 0) "" else "-" + formatClock((total - shownMs).coerceAtLeast(0L))

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .ahuEdges(frameColor, top = true, bottom = true)
                .semantics {
                    contentDescription = label
                    // A screen reader announces the bar as adjustable and can set the position itself.
                    if (total > 0) {
                        progressBarRangeInfo = ProgressBarRangeInfo(shownMs.toFloat().coerceIn(0f, total.toFloat()), 0f..total.toFloat())
                        stateDescription = "$elapsed / ${formatClock(total)}"
                        setProgress { target ->
                            viewModel.seekToPosition(target.toLong().coerceIn(0L, total))
                            true
                        }
                    }
                }.pointerInput(songId, total) {
                    if (total <= 0) return@pointerInput
                    detectTapGestures { offset -> viewModel.seekToPosition((offset.x / size.width * total).toLong().coerceIn(0L, total)) }
                }.pointerInput(songId, total) {
                    if (total <= 0) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragFraction = (offset.x / size.width).coerceIn(0f, 1f) },
                        onDragEnd = {
                            dragFraction?.let { viewModel.seekToPosition((it * total).toLong()) }
                            dragFraction = null
                        },
                        onDragCancel = { dragFraction = null },
                    ) { change, _ ->
                        dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                },
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).background(fillColor))
        SeekTimes(
            elapsed,
            remaining,
            title,
            onEmpty,
            Modifier.fillMaxSize().drawWithContent {
                clipRect(left = size.width * fraction, top = 0f, right = size.width, bottom = size.height) {
                    this@drawWithContent.drawContent()
                }
            },
        )
        SeekTimes(
            elapsed,
            remaining,
            title,
            onFill,
            Modifier.fillMaxSize().drawWithContent {
                clipRect(left = 0f, top = 0f, right = size.width * fraction, bottom = size.height) {
                    this@drawWithContent.drawContent()
                }
            },
        )
    }
}

@Composable
private fun SeekTimes(
    elapsed: String,
    remaining: String,
    title: String?,
    color: Color,
    modifier: Modifier,
) {
    Row(modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(elapsed, color = color, style = MaterialTheme.typography.titleMedium)
        if (title != null) {
            Text(
                title,
                color = color,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            )
        } else {
            Box(Modifier.weight(1f))
        }
        Text(remaining, color = color, style = MaterialTheme.typography.titleMedium)
    }
}

private fun formatClock(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}
