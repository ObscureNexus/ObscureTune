/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Slider in the flat style: a plain bar with a narrow upright handle instead of the rounded Material track. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AhuSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
) {
    if (!Ahu.carbon) {
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps, modifier = modifier)
        return
    }
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.surfaceContainerHighest
    val span = valueRange.endInclusive - valueRange.start
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val state = rememberSliderState(value = fraction, steps = steps)
    LaunchedEffect(fraction) { state.value = fraction }
    Slider(
        state = state,
        onValueChange = { moved ->
            state.value = moved
            onValueChange(valueRange.start + moved * span)
        },
        modifier = modifier.fillMaxWidth(),
        thumb = { Box(Modifier.size(width = 4.dp, height = 28.dp).background(active)) },
        track = { sliderState ->
            Box(Modifier.fillMaxWidth().height(8.dp).background(inactive)) {
                Box(Modifier.fillMaxWidth(sliderState.value.coerceIn(0f, 1f)).fillMaxHeight().background(active))
            }
        },
    )
}
