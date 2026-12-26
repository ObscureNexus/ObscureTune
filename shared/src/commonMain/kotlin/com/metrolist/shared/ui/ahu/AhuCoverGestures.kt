package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

private val SWIPE_SKIP_DISTANCE = 72.dp

/** A drag along the long side that is longer than this counts as a volume change, not a skip. */
private const val VOLUME_FULL_RANGE = 1.2f

/**
 * The gesture mode of the player cover: a tap plays or pauses, a swipe sideways skips to the next or previous song,
 * and a swipe up or down changes the system volume (the player volume when the host gives no access to it).
 */
@androidx.compose.runtime.Composable
internal fun Modifier.ahuCoverGestures(viewModel: PlayerViewModel): Modifier {
    val system = LocalAhuHostAudio.current?.systemVolume
    val skipDistance = with(LocalDensity.current) { SWIPE_SKIP_DISTANCE.toPx() }
    var height by remember { mutableStateOf(1f) }
    return this
        .pointerInput(viewModel) { detectTapGestures(onTap = { viewModel.togglePlayPause() }) }
        .pointerInput(viewModel, system, skipDistance) {
            var dx = 0f
            var dy = 0f
            var startLevel = 0
            var startPlayer = 0f
            detectDragGestures(
                onDragStart = {
                    dx = 0f
                    dy = 0f
                    height = size.height.toFloat().coerceAtLeast(1f)
                    startLevel = system?.current() ?: 0
                    startPlayer = viewModel.playerVolume.value
                },
                onDrag = { change, amount ->
                    change.consume()
                    dx += amount.x
                    dy += amount.y
                    // Vertical drags change the volume while they are still going on.
                    if (abs(dy) > abs(dx)) {
                        val fraction = -dy / height * VOLUME_FULL_RANGE
                        if (system != null && system.max > 0) {
                            system.set((startLevel + fraction * system.max).roundToInt().coerceIn(0, system.max))
                        } else {
                            viewModel.setPlayerVolume((startPlayer + fraction).coerceIn(0f, 1f))
                        }
                    }
                },
                onDragEnd = {
                    if (abs(dx) > abs(dy) && abs(dx) > skipDistance) {
                        if (dx < 0) viewModel.next() else viewModel.previousFromSwipe()
                    }
                },
            )
        }
}
