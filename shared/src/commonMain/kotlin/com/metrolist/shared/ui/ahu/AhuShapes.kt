/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape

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
