/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.ahu.Ahu

/** Indicator only: the surrounding row handles the click. Square in the Carbon theme. */
@Composable
fun ExpressiveRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (Ahu.carbon) {
        FlatMark(selected, modifier, enabled)
    } else {
        RadioButton(selected = selected, enabled = enabled, onClick = null, modifier = modifier)
    }
}

/** Indicator only: the surrounding row handles the click. Square in the Carbon theme. */
@Composable
fun ExpressiveCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (Ahu.carbon) {
        FlatMark(checked, modifier, enabled)
    } else {
        Checkbox(checked = checked, enabled = enabled, onCheckedChange = null, modifier = modifier)
    }
}

@Composable
private fun FlatMark(
    on: Boolean,
    modifier: Modifier,
    enabled: Boolean,
) {
    Box(
        modifier =
            modifier
                .alpha(if (enabled) 1f else 0.38f)
                .size(20.dp)
                .border(2.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center,
    ) {
        if (on) Box(Modifier.size(10.dp).background(MaterialTheme.colorScheme.primary))
    }
}
