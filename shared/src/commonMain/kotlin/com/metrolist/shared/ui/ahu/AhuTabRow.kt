/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Flat scrolling tab row: text cells with a line under the active one. Tapping the active tab clears it when allowed. */
@Composable
fun <T> AhuTabRow(
    options: List<T>,
    selected: T?,
    label: @Composable (T) -> String,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    clearable: Boolean = true,
    height: androidx.compose.ui.unit.Dp = AhuSpacing.Header,
) {
    BoxWithConstraints(modifier.height(height)) {
        // Like the player's tab header: equal cells over the full width, scrolling sideways only when they do not fit.
        val scrolls = maxWidth < MIN_CELL_WIDTH * options.size
        Row(Modifier.fillMaxSize().then(if (scrolls) Modifier.horizontalScroll(rememberScrollState()) else Modifier)) {
            options.forEach { option ->
                val active = option == selected
                Box(
                    modifier =
                        Modifier
                            .then(if (scrolls) Modifier.width(MIN_CELL_WIDTH) else Modifier.weight(1f))
                            .fillMaxHeight()
                            .clickable { onSelect(if (active && clearable) null else option) }
                            .semantics {
                                role = Role.Tab
                                this.selected = active
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (active) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }
    }
}

private val MIN_CELL_WIDTH = 76.dp
