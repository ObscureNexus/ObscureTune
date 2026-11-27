/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.components.loadingShimmer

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

/** Carbon skeleton: flat layer-coloured blocks in the shape of the list rows that will replace them. */
@Composable
fun AhuListSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 8,
) {
    val block = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(modifier.fillMaxWidth().padding(horizontal = AhuSpacing.L)) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth().height(Ahu.listRowDp.dp).ahuRowDivider(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(Ahu.listArtworkDp.dp).loadingShimmer().background(block, RectangleShape))
                Column(
                    Modifier.padding(start = AhuSpacing.L),
                    verticalArrangement =
                        androidx.compose.foundation.layout.Arrangement
                            .spacedBy(AhuSpacing.S),
                ) {
                    Box(
                        Modifier
                            .width(180.dp)
                            .height(AhuSpacing.M)
                            .loadingShimmer()
                            .background(block, RectangleShape),
                    )
                    Box(
                        Modifier
                            .width(110.dp)
                            .height(AhuSpacing.S)
                            .loadingShimmer()
                            .background(block, RectangleShape),
                    )
                }
            }
        }
    }
}

/** Section headings are one compact style in Carbon instead of large accent-coloured headlines. */
@Composable
fun ahuHeading(default: androidx.compose.ui.text.TextStyle): androidx.compose.ui.text.TextStyle =
    if (Ahu.carbon) MaterialTheme.typography.titleMedium else default

@Composable
fun ahuHeadingColor(default: androidx.compose.ui.graphics.Color): androidx.compose.ui.graphics.Color =
    if (Ahu.carbon) MaterialTheme.colorScheme.onSurface else default
