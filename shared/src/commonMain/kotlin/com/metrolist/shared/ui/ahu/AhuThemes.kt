/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.ui.graphics.Color
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.ThemeMode

/** The typeface a theme brings along; the user can switch it off and keep IBM Plex Sans. */
enum class ThemeFont { PLEX, MONOSPACE, SERIF }

/**
 * Facts about a flat theme that both the settings (preview) and the UI (shapes, support colours, font) need.
 * The colour tokens themselves live in the Android theme (`AhuTheme.kt`).
 */
data class AhuThemeSpec(
    val mode: ThemeMode,
    val light: Boolean,
    val font: ThemeFont,
    val previewBackground: Color,
    val previewAccent: Color,
)

object AhuThemes {
    /** Themes in the order the picker lists them. */
    val all: List<AhuThemeSpec> =
        listOf(
            AhuThemeSpec(ThemeMode.MUTAGEN_OOZE, false, ThemeFont.PLEX, Color(0xFF1D0038), Color(0xFF2AFF87)),
            AhuThemeSpec(ThemeMode.CARBON, false, ThemeFont.PLEX, Color(0xFF161616), Color(0xFF0F62FE)),
            AhuThemeSpec(ThemeMode.CARBON_LIGHT, true, ThemeFont.PLEX, Color(0xFFFFFFFF), Color(0xFF0F62FE)),
            AhuThemeSpec(ThemeMode.MS_DOS, false, ThemeFont.MONOSPACE, Color(0xFF000084), Color(0xFF00A8AC)),
            AhuThemeSpec(ThemeMode.FAKEDONALDS, false, ThemeFont.PLEX, Color(0xFFC31C2B), Color(0xFFFDAF17)),
            AhuThemeSpec(ThemeMode.GAMEBOY_LIGHT, true, ThemeFont.MONOSPACE, Color(0xFFC0D297), Color(0xFF9A2257)),
            AhuThemeSpec(ThemeMode.MATRIX, false, ThemeFont.MONOSPACE, Color(0xFF000000), Color(0xFF00FF41)),
            AhuThemeSpec(ThemeMode.DAGASHI_LIGHT, true, ThemeFont.PLEX, Color(0xFFEDF6EC), Color(0xFF2C87C0)),
            AhuThemeSpec(ThemeMode.E_INK, true, ThemeFont.SERIF, Color(0xFFFFFFFF), Color(0xFF000000)),
        )

    fun of(mode: ThemeMode): AhuThemeSpec? = all.firstOrNull { it.mode == mode }

    /** The font to use: the theme's own unless the user keeps Plex. */
    fun font(mode: ThemeMode): ThemeFont = if (Settings.shared.useThemeFont) of(mode)?.font ?: ThemeFont.PLEX else ThemeFont.PLEX
}
