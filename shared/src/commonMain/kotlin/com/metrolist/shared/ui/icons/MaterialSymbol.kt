package com.metrolist.shared.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings

/** One filled outline of an IBM Carbon icon on its 32 by 32 grid. */
internal data class CarbonShape(
    val pathData: String,
    val evenOdd: Boolean,
)

/** The Carbon replacement for a Material symbol, or null when the switch is off or Carbon has no matching icon. */
private fun carbonSymbol(
    name: String,
    autoMirror: Boolean,
    fill: Color,
    defaultSize: Dp,
): ImageVector? {
    if (!Settings.shared.carbonIcons) return null
    val shapes = carbonIconShapes[name] ?: return null
    return ImageVector
        .Builder(
            name = name,
            defaultWidth = defaultSize,
            defaultHeight = defaultSize,
            viewportWidth = 32f,
            viewportHeight = 32f,
            autoMirror = autoMirror,
        ).apply {
            shapes.forEach { shape ->
                addPath(
                    pathData = PathParser().parsePathString(shape.pathData).toNodes(),
                    pathFillType = if (shape.evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
                    fill = SolidColor(fill),
                )
            }
        }.build()
}

internal fun materialSymbol(
    name: String,
    pathData: String,
    autoMirror: Boolean = false,
    fill: Color = Color.Black,
    defaultSize: Dp = 24.dp,
): ImageVector =
    carbonSymbol(name, autoMirror, fill, defaultSize) ?: ImageVector
        .Builder(
            name = name,
            defaultWidth = defaultSize,
            defaultHeight = defaultSize,
            viewportWidth = 960f,
            viewportHeight = 960f,
            autoMirror = autoMirror,
        ).apply {
            addGroup(translationY = 960f)
            addPath(
                pathData = PathParser().parsePathString(pathData).toNodes(),
                fill = SolidColor(fill),
            )
            clearGroup()
        }.build()
