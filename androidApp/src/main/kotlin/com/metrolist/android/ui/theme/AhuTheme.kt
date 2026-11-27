/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.metrolist.android.R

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

/**
 * Colour tokens of a flat, layered theme. A theme is one set of tokens; [toColorScheme] maps them onto the Material
 * roles for every theme of this kind, so a further theme only needs a new [AhuTokens] value and a theme mode entry.
 */
internal data class AhuTokens(
    val dark: Boolean,
    val background: Color,
    val layer01: Color,
    val layer02: Color,
    val layer03: Color,
    val borderStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val accentAlt: Color,
    val error: Color,
)

/** IBM Carbon Gray 100 (dark) with the blue interactive accent. */
internal val CarbonGray100 =
    AhuTokens(
        dark = true,
        background = Color(0xFF161616),
        layer01 = Color(0xFF262626),
        layer02 = Color(0xFF393939),
        layer03 = Color(0xFF525252),
        borderStrong = Color(0xFF6F6F6F),
        text = Color(0xFFF4F4F4),
        textSecondary = Color(0xFFC6C6C6),
        accent = Color(0xFF4589FF),
        onAccent = Color(0xFF161616),
        accentAlt = Color(0xFF78A9FF),
        error = Color(0xFFFA4D56),
    )

/** IBM Carbon White (light) with the blue interactive accent. */
internal val CarbonWhite =
    AhuTokens(
        dark = false,
        background = Color(0xFFFFFFFF),
        layer01 = Color(0xFFF4F4F4),
        layer02 = Color(0xFFE0E0E0),
        layer03 = Color(0xFFC6C6C6),
        borderStrong = Color(0xFF8D8D8D),
        text = Color(0xFF161616),
        textSecondary = Color(0xFF525252),
        accent = Color(0xFF0F62FE),
        onAccent = Color(0xFFFFFFFF),
        accentAlt = Color(0xFF0043CE),
        error = Color(0xFFDA1E28),
    )

/** Tokens of the Carbon theme for the chosen mode. */
internal fun carbonTokens(light: Boolean): AhuTokens = if (light) CarbonWhite else CarbonGray100

internal fun AhuTokens.toColorScheme(): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        // Blue is for the primary action only; selection and secondary buttons are layers of grey.
        primaryContainer = layer02,
        onPrimaryContainer = text,
        inversePrimary = accent,
        secondary = textSecondary,
        onSecondary = background,
        secondaryContainer = layer02,
        onSecondaryContainer = text,
        tertiary = accentAlt,
        onTertiary = background,
        tertiaryContainer = layer02,
        onTertiaryContainer = text,
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = layer01,
        onSurfaceVariant = textSecondary,
        surfaceTint = background,
        inverseSurface = text,
        inverseOnSurface = background,
        error = error,
        onError = background,
        errorContainer = layer02,
        onErrorContainer = text,
        outline = borderStrong,
        outlineVariant = layer02,
        scrim = Color.Black,
        surfaceBright = layer02,
        surfaceDim = background,
        surfaceContainerLowest = background,
        surfaceContainerLow = layer01,
        surfaceContainer = layer01,
        surfaceContainerHigh = layer02,
        surfaceContainerHighest = layer03,
    )
}

/** Carbon palette on the Material roles: flat layers of grey, blue for what can be operated. */
internal fun carbonColorScheme(light: Boolean = false): ColorScheme = carbonTokens(light).toColorScheme()

private val PlexSans =
    FontFamily(
        Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
    )

private fun carbonStyle(
    size: Int,
    line: Int,
    weight: FontWeight = FontWeight.Normal,
    tracking: Float = 0f,
) = TextStyle(
    fontFamily = PlexSans,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
    // Tabular figures keep times, sizes and percentages from shifting while they change.
    fontFeatureSettings = "tnum",
)

/** Carbon productive type scale on the Material roles; compact line heights, Plex Sans. */
internal fun carbonTypography(): Typography =
    Typography(
        displayLarge = carbonStyle(54, 64),
        displayMedium = carbonStyle(42, 50),
        displaySmall = carbonStyle(32, 40),
        headlineLarge = carbonStyle(32, 40),
        headlineMedium = carbonStyle(28, 36),
        headlineSmall = carbonStyle(24, 32),
        titleLarge = carbonStyle(20, 28),
        titleMedium = carbonStyle(16, 22, FontWeight.SemiBold),
        titleSmall = carbonStyle(14, 18, FontWeight.SemiBold, 0.16f),
        bodyLarge = carbonStyle(16, 22, tracking = 0f),
        bodyMedium = carbonStyle(14, 18, tracking = 0.16f),
        bodySmall = carbonStyle(12, 16, tracking = 0.32f),
        labelLarge = carbonStyle(14, 18, FontWeight.Medium, 0.16f),
        labelMedium = carbonStyle(12, 16, FontWeight.Medium, 0.32f),
        labelSmall = carbonStyle(11, 14, FontWeight.Medium, 0.32f),
    )
