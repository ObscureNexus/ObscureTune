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
    /** The other half of a dark/light pair; the settings offer a switch between the two instead of two list entries. */
    val counterpart: ThemeMode? = null,
    /** False for the light half of a pair: it is reached through the switch, not the list. */
    val listed: Boolean = true,
)

private fun pairedSpec(
    mode: ThemeMode,
    light: Boolean,
    background: Long,
    accent: Long,
    counterpart: ThemeMode?,
    listed: Boolean = true,
) = AhuThemeSpec(mode, light, ThemeFont.PLEX, Color(background), Color(accent), counterpart, listed)

object AhuThemes {
    /** Themes in the order the picker lists them. */
    val all: List<AhuThemeSpec> =
        listOf(
            AhuThemeSpec(ThemeMode.MUTAGEN_OOZE, false, ThemeFont.PLEX, Color(0xFF1D0038), Color(0xFF2AFF87)),
            pairedSpec(ThemeMode.CARBON, false, 0xFF161616, 0xFF0F62FE, ThemeMode.CARBON_LIGHT),
            pairedSpec(ThemeMode.CARBON_LIGHT, true, 0xFFFFFFFF, 0xFF0F62FE, ThemeMode.CARBON, listed = false),
            pairedSpec(ThemeMode.MIDNIGHT_SYNTH, false, 0xFF0C0020, 0xFFFF7EDB, null),
            pairedSpec(ThemeMode.AMETHYST_LIGHT, true, 0xFFEDDDFF, 0xFF7D16BF, null),
            pairedSpec(ThemeMode.DARK_MAGIC_LIGHT, true, 0xFFEAEAFF, 0xFF00753A, null),
            pairedSpec(ThemeMode.JELLYFISH, false, 0xFF00002C, 0xFFFF0055, null),
            pairedSpec(ThemeMode.VUE_HIGH_CONTRAST, false, 0xFF002933, 0xFF14C5AB, null),
            AhuThemeSpec(ThemeMode.MS_DOS, false, ThemeFont.MONOSPACE, Color(0xFF000084), Color(0xFFFFFF55)),
            pairedSpec(ThemeMode.PINK_BOW, true, 0xFFFFF3F7, 0xFFE91E63, null),
            AhuThemeSpec(ThemeMode.GAMEBOY_LIGHT, true, ThemeFont.MONOSPACE, Color(0xFFC0D297), Color(0xFF9A2257)),
            AhuThemeSpec(ThemeMode.E_INK, true, ThemeFont.SERIF, Color(0xFFFFFFFF), Color(0xFF000000)),
            AhuThemeSpec(ThemeMode.FAKEDONALDS, false, ThemeFont.PLEX, Color(0xFFC31C2B), Color(0xFFFDAF17)),
            AhuThemeSpec(ThemeMode.MATRIX, false, ThemeFont.MONOSPACE, Color(0xFF000000), Color(0xFF00FF41)),
            pairedSpec(ThemeMode.GITHUB_DARK, false, 0xFF0D1117, 0xFF2F81F7, ThemeMode.GITHUB_LIGHT),
            pairedSpec(ThemeMode.GITHUB_LIGHT, true, 0xFFFFFFFF, 0xFF0969DA, ThemeMode.GITHUB_DARK, listed = false),
            pairedSpec(ThemeMode.GRUVBOX_DARK, false, 0xFF292828, 0xFFA9B665, ThemeMode.GRUVBOX_LIGHT),
            pairedSpec(ThemeMode.GRUVBOX_LIGHT, true, 0xFFFBF1C7, 0xFF6C782E, ThemeMode.GRUVBOX_DARK, listed = false),
            pairedSpec(ThemeMode.TOKYO_NIGHT, false, 0xFF1A1B26, 0xFF7AA2F7, ThemeMode.TOKYO_NIGHT_LIGHT),
            pairedSpec(ThemeMode.TOKYO_NIGHT_LIGHT, true, 0xFFE6E7ED, 0xFF2959AA, ThemeMode.TOKYO_NIGHT, listed = false),
            pairedSpec(ThemeMode.TOKYO_NIGHT_LIGHT_FRAMELESS, true, 0xFFD5D6DB, 0xFF34548A, null),
            pairedSpec(ThemeMode.DRACULA, false, 0xFF282A36, 0xFFBD93F9, null),
            pairedSpec(ThemeMode.AMOLED_BLACK, false, 0xFF000000, 0xFF4589FF, null),
            pairedSpec(ThemeMode.FAIRYFLOSS, false, 0xFF464258, 0xFFFFB8D1, null),
            pairedSpec(ThemeMode.KAWAII_DARK, false, 0xFF1C1118, 0xFFFF6FC8, ThemeMode.KAWAII_LIGHT),
            pairedSpec(ThemeMode.KAWAII_LIGHT, true, 0xFFFFF7FB, 0xFFB02A6B, ThemeMode.KAWAII_DARK, listed = false),
            pairedSpec(ThemeMode.REMEDY_BRIGHT, true, 0xFFF9E7C4, 0xFFB04A35, null),
            pairedSpec(ThemeMode.SNAZZY_LIGHT, true, 0xFFFAFBFC, 0xFF0872B4, null),
            pairedSpec(ThemeMode.NIGHT_OWL, false, 0xFF011627, 0xFF82AAFF, null),
            pairedSpec(ThemeMode.AYU_DARK, false, 0xFF10141C, 0xFFE6B450, null),
        )

    fun of(mode: ThemeMode): AhuThemeSpec? = all.firstOrNull { it.mode == mode }

    /** The entry the picker shows for a mode: the dark half when the mode is the hidden light half of a pair. */
    fun listedMode(mode: ThemeMode): ThemeMode = of(mode)?.takeIf { !it.listed }?.counterpart ?: mode

    /** The font to use: the theme's own unless the user keeps Plex. */
    fun font(mode: ThemeMode): ThemeFont = if (Settings.shared.useThemeFont) of(mode)?.font ?: ThemeFont.PLEX else ThemeFont.PLEX
}
