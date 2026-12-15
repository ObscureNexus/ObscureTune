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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

/**
 * One pixel lines on chosen edges only, drawn over the content so a filled button does not cover them. Blocks that touch each other or the pane divider draw just one side of their
 * shared edge, so no line is drawn twice and shows up thicker than the others.
 */
fun Modifier.ahuEdges(
    color: Color,
    top: Boolean = false,
    bottom: Boolean = false,
    start: Boolean = false,
    end: Boolean = false,
): Modifier =
    drawWithContent {
        drawContent()
        val t = 1.dp.toPx()
        if (top) drawRect(color, topLeft = Offset(0f, 0f), size = Size(size.width, t))
        if (bottom) drawRect(color, topLeft = Offset(0f, size.height - t), size = Size(size.width, t))
        if (start) drawRect(color, topLeft = Offset(0f, 0f), size = Size(t, size.height))
        if (end) drawRect(color, topLeft = Offset(size.width - t, 0f), size = Size(t, size.height))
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

/** Row height of every list in the flat themes: fixed, so rows do not change size with their content. */
@Composable
fun Modifier.ahuRowHeight(fallbackMin: androidx.compose.ui.unit.Dp): Modifier =
    if (Ahu.carbon) {
        height(Ahu.listRowDp.dp)
    } else {
        heightIn(min = if (Ahu.active) Ahu.listRowDp.dp else fallbackMin)
    }

/** Weight of a row title in the flat themes: Carbon's regular 400, or semi-bold when the user prefers it. */
fun ahuRowTitleWeight(): androidx.compose.ui.text.font.FontWeight =
    if (com.metrolist.shared.settings.Settings.shared.boldListTitles) {
        androidx.compose.ui.text.font.FontWeight.SemiBold
    } else {
        androidx.compose.ui.text.font.FontWeight.Normal
    }

/** Title style of a list row; the queue's, so every list reads the same in the flat themes. */
@Composable
fun ahuRowTitleStyle(default: androidx.compose.ui.text.TextStyle): androidx.compose.ui.text.TextStyle =
    if (Ahu.carbon) {
        MaterialTheme.typography.titleMedium.copy(
            fontSize = 15.sp,
            fontWeight = ahuRowTitleWeight(),
            lineHeight = 20.sp,
            letterSpacing = 0.15.sp,
        )
    } else {
        default
    }

/** Subtitle style of a list row (artist, duration). */
@Composable
fun ahuRowSubtitleStyle(default: androidx.compose.ui.text.TextStyle): androidx.compose.ui.text.TextStyle =
    if (Ahu.carbon) {
        MaterialTheme.typography.bodyMedium.copy(
            fontSize = 13.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            lineHeight = 18.sp,
            letterSpacing = 0.1.sp,
        )
    } else {
        default
    }

/** Touch box of the row menu button in the flat themes (40 dp, like the queue). */
val AhuRowMenuModifier: Modifier get() = Modifier.size(40.dp)
