/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Buttons in a pane header have no box of their own in the flat themes; a box only shows that one is switched on. */
@Composable
fun ahuHeaderButtonColors(): IconButtonColors =
    if (Ahu.carbon) {
        IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = Color.Transparent,
        )
    } else {
        IconButtonDefaults.filledTonalIconButtonColors()
    }

@Composable
fun ahuHeaderToggleColors(): IconToggleButtonColors =
    if (Ahu.carbon) {
        IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    } else {
        IconButtonDefaults.filledTonalIconToggleButtonColors()
    }

/**
 * Material buttons set their own corner shapes and ignore the theme's [androidx.compose.material3.Shapes].
 * These wrappers keep the Material defaults and return square shapes while the Carbon theme is active.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ahuButtonShapes(): ButtonShapes = if (Ahu.carbon) ButtonDefaults.shapes(RectangleShape, RectangleShape) else ButtonDefaults.shapes()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ahuIconButtonShapes(): IconButtonShapes =
    if (Ahu.carbon) IconButtonDefaults.shapes(RectangleShape, RectangleShape) else IconButtonDefaults.shapes()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ahuToggleableShapes(): IconToggleButtonShapes =
    if (Ahu.carbon) {
        IconButtonDefaults.toggleableShapes(RectangleShape, RectangleShape, RectangleShape)
    } else {
        IconButtonDefaults.toggleableShapes()
    }

/** Drop-in for [RoundedCornerShape] that is square in the Carbon theme. */
fun ahuRounded(size: Dp): RoundedCornerShape = RoundedCornerShape(if (Ahu.carbon) 0.dp else size)

fun ahuRounded(percent: Int): RoundedCornerShape = RoundedCornerShape(if (Ahu.carbon) 0 else percent)

fun ahuRounded(size: CornerSize): RoundedCornerShape = if (Ahu.carbon) RoundedCornerShape(0.dp) else RoundedCornerShape(size)

fun ahuRounded(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): RoundedCornerShape =
    if (Ahu.carbon) {
        RoundedCornerShape(0.dp)
    } else {
        RoundedCornerShape(topStart = topStart, topEnd = topEnd, bottomEnd = bottomEnd, bottomStart = bottomStart)
    }

/** [androidx.compose.foundation.shape.CircleShape], or a square in the Carbon theme. */
val AhuCircle: Shape
    get() = if (Ahu.carbon) RectangleShape else CircleShape

/** Split buttons (sort controls) are rectangular in the flat themes. */
@Composable
fun ahuSplitShapes(default: SplitButtonShapes): SplitButtonShapes =
    if (Ahu.carbon) SplitButtonShapes(RectangleShape, RectangleShape, RectangleShape) else default
