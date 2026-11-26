/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** Mutagen Ooze palette tokens (see docs/TUI_HANDBUCH_MUTAGEN_OOZE.md). */
internal object AhuPalette {
    val bg = Color(0xFF1D0038)
    val shell = Color(0xFF240047)
    val surface = Color(0xFF2A0841)
    val menu = Color(0xFF350A58)
    val deep = Color(0xFF160326)
    val fg = Color(0xFFD4D4D4)
    val strong = Color(0xFFFFFFFF)
    val muted = Color(0xFF8C8499)
    val border = Color(0xFF5B2678)
    val active = Color(0xFF400D8A)
    val selection = Color(0xFF5B2678)
    val line = Color(0xFF3A254B)
    val green = Color(0xFF2AFF87)
    val cyan = Color(0xFF00DBFF)
    val lavender = Color(0xFFE692FF)
    val red = Color(0xFFFF2B00)
}

/** Fixed dark scheme: no dynamic or artwork colors, so contrast stays predictable while driving. */
internal fun ahuColorScheme(): ColorScheme =
    with(AhuPalette) {
        darkColorScheme(
            primary = green,
            onPrimary = deep,
            primaryContainer = active,
            onPrimaryContainer = strong,
            inversePrimary = active,
            secondary = lavender,
            onSecondary = deep,
            secondaryContainer = selection,
            onSecondaryContainer = strong,
            tertiary = cyan,
            onTertiary = deep,
            tertiaryContainer = line,
            onTertiaryContainer = fg,
            background = bg,
            onBackground = fg,
            surface = bg,
            onSurface = fg,
            surfaceVariant = surface,
            onSurfaceVariant = muted,
            surfaceTint = green,
            inverseSurface = fg,
            inverseOnSurface = deep,
            error = red,
            onError = deep,
            errorContainer = menu,
            onErrorContainer = strong,
            outline = border,
            outlineVariant = line,
            scrim = Color.Black,
            surfaceBright = menu,
            surfaceDim = deep,
            surfaceContainerLowest = deep,
            surfaceContainerLow = shell,
            surfaceContainer = surface,
            surfaceContainerHigh = menu,
            surfaceContainerHighest = active,
        )
    }

private const val AHU_TYPE_SCALE = 1.2f

private fun TextStyle.scaled(): TextStyle =
    copy(
        fontSize = fontSize * AHU_TYPE_SCALE,
        lineHeight = lineHeight * AHU_TYPE_SCALE,
    )

/** Larger type for reading at arm's length; the scale applies to every role. */
internal fun Typography.ahuScaled(): Typography =
    copy(
        displayLarge = displayLarge.scaled(),
        displayMedium = displayMedium.scaled(),
        displaySmall = displaySmall.scaled(),
        headlineLarge = headlineLarge.scaled(),
        headlineMedium = headlineMedium.scaled(),
        headlineSmall = headlineSmall.scaled(),
        titleLarge = titleLarge.scaled(),
        titleMedium = titleMedium.scaled(),
        titleSmall = titleSmall.scaled(),
        bodyLarge = bodyLarge.scaled(),
        bodyMedium = bodyMedium.scaled(),
        bodySmall = bodySmall.scaled(),
        labelLarge = labelLarge.scaled(),
        labelMedium = labelMedium.scaled(),
        labelSmall = labelSmall.scaled(),
    )
