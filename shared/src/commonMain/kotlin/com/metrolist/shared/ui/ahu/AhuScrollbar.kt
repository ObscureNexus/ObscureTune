/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

private val ScrollbarWidth = 4.dp
private val ScrollbarMinThumb = 32.dp

/** A thin scroll indicator at the right edge; drawn only while there is more content than fits. */
@Composable
fun Modifier.ahuScrollbar(state: ScrollState): Modifier {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    return drawWithContent {
        drawContent()
        if (state.maxValue in 1 until Int.MAX_VALUE) {
            val viewport = size.height
            val thumb = (viewport * viewport / (viewport + state.maxValue)).coerceAtLeast(ScrollbarMinThumb.toPx())
            val top = state.value.toFloat() / state.maxValue * (viewport - thumb)
            drawRect(color, Offset(size.width - ScrollbarWidth.toPx(), top), Size(ScrollbarWidth.toPx(), thumb))
        }
    }
}

/** Same indicator for a lazy list; the thumb follows the first visible row. */
@Composable
fun Modifier.ahuScrollbar(state: LazyListState): Modifier {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    return drawWithContent {
        drawContent()
        val info = state.layoutInfo
        val total = info.totalItemsCount
        val visible = info.visibleItemsInfo.size
        if (total > visible && visible > 0) {
            val viewport = size.height
            val thumb = (viewport * visible / total).coerceAtLeast(ScrollbarMinThumb.toPx())
            val progress = (state.firstVisibleItemIndex.toFloat() / (total - visible).coerceAtLeast(1)).coerceIn(0f, 1f)
            drawRect(color, Offset(size.width - ScrollbarWidth.toPx(), progress * (viewport - thumb)), Size(ScrollbarWidth.toPx(), thumb))
        }
    }
}
