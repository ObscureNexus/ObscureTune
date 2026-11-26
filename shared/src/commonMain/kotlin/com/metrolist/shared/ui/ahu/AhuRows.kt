/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

/** Carbon separates list rows with a one pixel line instead of gaps between tiles. */
@Composable
fun Modifier.ahuRowDivider(): Modifier {
    if (!Ahu.carbon) return this
    val color = MaterialTheme.colorScheme.outlineVariant
    return drawBehind {
        val thickness = 1.dp.toPx()
        drawRect(color, topLeft = Offset(0f, size.height - thickness), size = Size(size.width, thickness))
    }
}
