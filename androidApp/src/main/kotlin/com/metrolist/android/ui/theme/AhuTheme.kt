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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.metrolist.android.R
import com.metrolist.shared.settings.ThemeMode
import com.metrolist.shared.ui.ahu.AhuThemeColors
import com.metrolist.shared.ui.ahu.AhuThemes
import com.metrolist.shared.ui.ahu.ThemeFont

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

private fun TextStyle.scaledBy(factor: Float): TextStyle =
    copy(
        fontSize = fontSize * factor,
        lineHeight = lineHeight * factor,
    )

/** Larger type for reading at arm's length; the factor applies to every role. */
internal fun Typography.scaledBy(factor: Float): Typography =
    copy(
        displayLarge = displayLarge.scaledBy(factor),
        displayMedium = displayMedium.scaledBy(factor),
        displaySmall = displaySmall.scaledBy(factor),
        headlineLarge = headlineLarge.scaledBy(factor),
        headlineMedium = headlineMedium.scaledBy(factor),
        headlineSmall = headlineSmall.scaledBy(factor),
        titleLarge = titleLarge.scaledBy(factor),
        titleMedium = titleMedium.scaledBy(factor),
        titleSmall = titleSmall.scaledBy(factor),
        bodyLarge = bodyLarge.scaledBy(factor),
        bodyMedium = bodyMedium.scaledBy(factor),
        bodySmall = bodySmall.scaledBy(factor),
        labelLarge = labelLarge.scaledBy(factor),
        labelMedium = labelMedium.scaledBy(factor),
        labelSmall = labelSmall.scaledBy(factor),
    )

internal fun Typography.ahuScaled(): Typography = scaledBy(AHU_TYPE_SCALE)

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

/** MS-DOS Editor Theme (IonicaBizau): blue screen; trial: yellow as the main accent, cyan as the second. */
internal val MsDos =
    AhuTokens(
        dark = true,
        background = Color(0xFF000084),
        layer01 = Color(0xFF00009A),
        layer02 = Color(0xFF0000B8),
        layer03 = Color(0xFF2424D0),
        borderStrong = Color(0xFFBBBBBB),
        text = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFBBBBBB),
        accent = Color(0xFFFFFF55),
        onAccent = Color(0xFF000000),
        accentAlt = Color(0xFF00A8AC),
        error = Color(0xFFFF5555),
    )

/** FakeDonald's (Samuele Pignone): red screen, yellow accent. */
internal val FakeDonalds =
    AhuTokens(
        dark = true,
        background = Color(0xFFC31C2B),
        layer01 = Color(0xFFA51525),
        layer02 = Color(0xFF8C101F),
        layer03 = Color(0xFF730B19),
        borderStrong = Color(0xFFFDAF17),
        text = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFFDAF17),
        accent = Color(0xFFFDAF17),
        onAccent = Color(0xFFC1192A),
        accentAlt = Color(0xFFFFD27A),
        error = Color(0xFFFFFFFF),
    )

/** GameBoy Classic Light (Sanchodelniglo): green LCD, grey console body, purple and magenta buttons. */
internal val GameBoyLight =
    AhuTokens(
        dark = false,
        background = Color(0xFFC0D297),
        layer01 = Color(0xFFB4C68A),
        layer02 = Color(0xFFC4BEBB),
        layer03 = Color(0xFFAFA9A6),
        borderStrong = Color(0xFF494786),
        text = Color(0xFF0F380F),
        textSecondary = Color(0xFF526525),
        accent = Color(0xFF9A2257),
        onAccent = Color(0xFFF8F8F2),
        accentAlt = Color(0xFF494786),
        error = Color(0xFFB3261E),
    )

/** Hacker Green (Matrix) from Retro Terminal Themes (Toqir Ahmad): #00ff41 on pure black. */
internal val Matrix =
    AhuTokens(
        dark = true,
        background = Color(0xFF000000),
        layer01 = Color(0xFF04130A),
        layer02 = Color(0xFF003B09),
        layer03 = Color(0xFF008F11),
        borderStrong = Color(0xFF008F11),
        text = Color(0xFF00FF41),
        textSecondary = Color(0xFF00B02D),
        accent = Color(0xFF00FF41),
        onAccent = Color(0xFF000000),
        accentAlt = Color(0xFF66FF8C),
        error = Color(0xFFFF5555),
    )

/** E-Ink (hui890514): black on white, no greys that an e-paper panel would dither. */
internal val EInk =
    AhuTokens(
        dark = false,
        background = Color(0xFFFFFFFF),
        layer01 = Color(0xFFF0F0F0),
        layer02 = Color(0xFFDDDDDD),
        layer03 = Color(0xFFBBBBBB),
        borderStrong = Color(0xFF000000),
        text = Color(0xFF000000),
        textSecondary = Color(0xFF333333),
        accent = Color(0xFF000000),
        onAccent = Color(0xFFFFFFFF),
        accentAlt = Color(0xFF000000),
        error = Color(0xFFB5200D),
    )

/** Mutagen Ooze (docs/TUI_HANDBUCH_MUTAGEN_OOZE.md) as a flat theme: deep purple layers, green accent. */
internal val MutagenOoze =
    AhuTokens(
        dark = true,
        background = AhuPalette.bg,
        layer01 = AhuPalette.surface,
        layer02 = AhuPalette.menu,
        layer03 = AhuPalette.active,
        borderStrong = AhuPalette.border,
        text = AhuPalette.fg,
        textSecondary = AhuPalette.muted,
        accent = AhuPalette.green,
        onAccent = AhuPalette.deep,
        accentAlt = AhuPalette.cyan,
        error = AhuPalette.red,
    )

/** GitHub Dark (Primer, MIT): near-black canvas, blue accent. */
internal val GithubDark =
    AhuTokens(
        dark = true,
        background = Color(0xFF0D1117),
        layer01 = Color(0xFF161B22),
        layer02 = Color(0xFF21262D),
        layer03 = Color(0xFF30363D),
        borderStrong = Color(0xFF6E7681),
        text = Color(0xFFE6EDF3),
        textSecondary = Color(0xFF8B949E),
        accent = Color(0xFF2F81F7),
        onAccent = Color(0xFF0D1117),
        accentAlt = Color(0xFFA371F7),
        error = Color(0xFFF85149),
    )

/** GitHub Light (Primer, MIT): white canvas, blue accent. */
internal val GithubLight =
    AhuTokens(
        dark = false,
        background = Color(0xFFFFFFFF),
        layer01 = Color(0xFFF6F8FA),
        layer02 = Color(0xFFEAEEF2),
        layer03 = Color(0xFFD0D7DE),
        borderStrong = Color(0xFF8C959F),
        text = Color(0xFF1F2328),
        textSecondary = Color(0xFF656D76),
        accent = Color(0xFF0969DA),
        onAccent = Color(0xFFFFFFFF),
        accentAlt = Color(0xFF8250DF),
        error = Color(0xFFCF222E),
    )

/** Gruvbox Material Dark (sainnhe, MIT): warm greys, green accent. */
internal val GruvboxMaterialDark =
    AhuTokens(
        dark = true,
        background = Color(0xFF292828),
        layer01 = Color(0xFF32302F),
        layer02 = Color(0xFF45403D),
        layer03 = Color(0xFF5A524C),
        borderStrong = Color(0xFF7C6F64),
        text = Color(0xFFD4BE98),
        textSecondary = Color(0xFFA89984),
        accent = Color(0xFFA9B665),
        onAccent = Color(0xFF292828),
        accentAlt = Color(0xFF89B482),
        error = Color(0xFFEA6962),
    )

/** Gruvbox Material Light (sainnhe, MIT): cream paper, green accent. */
internal val GruvboxMaterialLight =
    AhuTokens(
        dark = false,
        background = Color(0xFFFBF1C7),
        layer01 = Color(0xFFF4E8BE),
        layer02 = Color(0xFFE0CFA9),
        layer03 = Color(0xFFD3C29A),
        borderStrong = Color(0xFF928374),
        text = Color(0xFF654735),
        textSecondary = Color(0xFF7C6F64),
        accent = Color(0xFF6C782E),
        onAccent = Color(0xFFFBF1C7),
        accentAlt = Color(0xFF45707A),
        error = Color(0xFFC14A4A),
    )

/** Tokyo Night (enkia, MIT): deep blue-black, blue accent. */
internal val TokyoNight =
    AhuTokens(
        dark = true,
        background = Color(0xFF1A1B26),
        layer01 = Color(0xFF202330),
        layer02 = Color(0xFF292E42),
        layer03 = Color(0xFF3B4261),
        borderStrong = Color(0xFF545C7E),
        text = Color(0xFFC0CAF5),
        textSecondary = Color(0xFF9AA5CE),
        accent = Color(0xFF7AA2F7),
        onAccent = Color(0xFF1A1B26),
        accentAlt = Color(0xFFBB9AF7),
        error = Color(0xFFF7768E),
    )

/** Tokyo Night Light (enkia, MIT): pale lavender grey, blue accent. */
internal val TokyoNightLight =
    AhuTokens(
        dark = false,
        background = Color(0xFFE6E7ED),
        layer01 = Color(0xFFD6D8DF),
        layer02 = Color(0xFFC1C2C7),
        layer03 = Color(0xFFACB0BF),
        borderStrong = Color(0xFF707280),
        text = Color(0xFF343B58),
        textSecondary = Color(0xFF5A607D),
        accent = Color(0xFF2959AA),
        onAccent = Color(0xFFE6E7ED),
        accentAlt = Color(0xFF5A3E8E),
        error = Color(0xFF8C4351),
    )

/** Dracula (Zeno Rocha, MIT): purple accent on a blue-grey canvas. */
internal val Dracula =
    AhuTokens(
        dark = true,
        background = Color(0xFF282A36),
        layer01 = Color(0xFF343746),
        layer02 = Color(0xFF44475A),
        layer03 = Color(0xFF565A72),
        borderStrong = Color(0xFF6272A4),
        text = Color(0xFFF8F8F2),
        textSecondary = Color(0xFFB4B9D6),
        accent = Color(0xFFBD93F9),
        onAccent = Color(0xFF282A36),
        accentAlt = Color(0xFF8BE9FD),
        error = Color(0xFFFF5555),
    )

/** AMOLED black: true black canvas that switches the pixels off, near-black layers, Carbon blue accent. */
internal val AmoledBlack =
    AhuTokens(
        dark = true,
        background = Color(0xFF000000),
        layer01 = Color(0xFF0B0B0B),
        layer02 = Color(0xFF181818),
        layer03 = Color(0xFF262626),
        borderStrong = Color(0xFF525252),
        text = Color(0xFFF4F4F4),
        textSecondary = Color(0xFFA8A8A8),
        accent = Color(0xFF4589FF),
        onAccent = Color(0xFF000000),
        accentAlt = Color(0xFF78A9FF),
        error = Color(0xFFFF8389),
    )

/** fairyfloss (sailorhg, ported by nopjmp, MIT): cotton-candy purple with a pink accent. Layers run from the activity bar to the selection colour. */
internal val Fairyfloss =
    AhuTokens(
        dark = true,
        background = Color(0xFF464258),
        layer01 = Color(0xFF514C66),
        layer02 = Color(0xFF5A5475),
        layer03 = Color(0xFF716799),
        borderStrong = Color(0xFF8077A8),
        text = Color(0xFFF8F8F2),
        textSecondary = Color(0xFFD5C6F0),
        accent = Color(0xFFFFB8D1),
        onAccent = Color(0xFF464258),
        accentAlt = Color(0xFFC2FFDF),
        error = Color(0xFFFF857F),
    )

/** Kawaii, dark half (own palette): plum canvas, candy pink accent, lavender as the second colour. */
internal val KawaiiDark =
    AhuTokens(
        dark = true,
        background = Color(0xFF1C1118),
        layer01 = Color(0xFF2A1A26),
        layer02 = Color(0xFF402638),
        layer03 = Color(0xFF5A3350),
        borderStrong = Color(0xFFA0608A),
        text = Color(0xFFFFF4FA),
        textSecondary = Color(0xFFCDBBC6),
        accent = Color(0xFFFF6FC8),
        onAccent = Color(0xFF1C1118),
        accentAlt = Color(0xFFB69BE0),
        error = Color(0xFFFF5C6C),
    )

/** Kawaii, light half (own palette): blush paper, raspberry accent. */
internal val KawaiiLight =
    AhuTokens(
        dark = false,
        background = Color(0xFFFFF7FB),
        layer01 = Color(0xFFFDEBF4),
        layer02 = Color(0xFFFAD9E8),
        layer03 = Color(0xFFF5C2D8),
        borderStrong = Color(0xFFB5527F),
        text = Color(0xFF2A1826),
        textSecondary = Color(0xFF6E4D62),
        accent = Color(0xFFB02A6B),
        onAccent = Color(0xFFFFF7FB),
        accentAlt = Color(0xFFE87AA6),
        error = Color(0xFFC62840),
    )

/** Pink Bow: pastel pink paper with a candy pink accent, in the spirit of the Hello Kitty VS Code theme (generic pink palette, no licence given). */
internal val PinkBow =
    AhuTokens(
        dark = false,
        background = Color(0xFFFFF3F7),
        layer01 = Color(0xFFFCE4EC),
        layer02 = Color(0xFFF8BBD9),
        layer03 = Color(0xFFF48FB1),
        borderStrong = Color(0xFFF48FB1),
        text = Color(0xFF2D2D2D),
        textSecondary = Color(0xFFAD1457),
        accent = Color(0xFFE91E63),
        onAccent = Color(0xFFFFFFFF),
        accentAlt = Color(0xFFC2185B),
        error = Color(0xFFD32F2F),
    )

/** Tokens of any flat theme; Carbon for modes that are not one. */
internal fun flatTokens(mode: ThemeMode): AhuTokens =
    when (mode) {
        ThemeMode.MUTAGEN_OOZE -> MutagenOoze
        ThemeMode.MS_DOS -> MsDos
        ThemeMode.FAKEDONALDS -> FakeDonalds
        ThemeMode.GAMEBOY_LIGHT -> GameBoyLight
        ThemeMode.MATRIX -> Matrix
        ThemeMode.E_INK -> EInk
        ThemeMode.CARBON_LIGHT -> CarbonWhite
        ThemeMode.GITHUB_DARK -> GithubDark
        ThemeMode.GITHUB_LIGHT -> GithubLight
        ThemeMode.GRUVBOX_DARK -> GruvboxMaterialDark
        ThemeMode.GRUVBOX_LIGHT -> GruvboxMaterialLight
        ThemeMode.TOKYO_NIGHT -> TokyoNight
        ThemeMode.TOKYO_NIGHT_LIGHT -> TokyoNightLight
        ThemeMode.DRACULA -> Dracula
        ThemeMode.AMOLED_BLACK -> AmoledBlack
        ThemeMode.FAIRYFLOSS -> Fairyfloss
        ThemeMode.KAWAII_DARK -> KawaiiDark
        ThemeMode.KAWAII_LIGHT -> KawaiiLight
        ThemeMode.PINK_BOW -> PinkBow
        else -> CarbonGray100
    }

internal fun flatColorScheme(mode: ThemeMode): ColorScheme = flatTokens(mode).withUserColors(AhuThemeColors.overrides(mode)).toColorScheme()

/** The colours of a flat theme as the editor lists them (ARGB), or none for a mode that is not a flat theme. */
internal fun flatThemeColors(mode: ThemeMode): Map<String, Long> =
    if (mode == ThemeMode.MUTAGEN_OOZE || AhuThemes.of(mode) != null) {
        with(flatTokens(mode)) {
            mapOf(
                "background" to background.toLong(),
                "layer01" to layer01.toLong(),
                "layer02" to layer02.toLong(),
                "layer03" to layer03.toLong(),
                "border" to borderStrong.toLong(),
                "text" to text.toLong(),
                "textSecondary" to textSecondary.toLong(),
                "accent" to accent.toLong(),
                "accentAlt" to accentAlt.toLong(),
                "error" to error.toLong(),
            )
        }
    } else {
        emptyMap()
    }

private fun Color.toLong(): Long = toArgb().toLong() and 0xFFFFFFFFL

private fun Color.fromUser(argb: Long): Color = Color(argb.toInt())

/** Replaces the colours the user changed; the text on the accent follows the accent by luminance. */
internal fun AhuTokens.withUserColors(changed: Map<String, Long>): AhuTokens {
    if (changed.isEmpty()) return this
    val newAccent = changed["accent"]?.let { accent.fromUser(it) } ?: accent
    return copy(
        background = changed["background"]?.let { background.fromUser(it) } ?: background,
        layer01 = changed["layer01"]?.let { layer01.fromUser(it) } ?: layer01,
        layer02 = changed["layer02"]?.let { layer02.fromUser(it) } ?: layer02,
        layer03 = changed["layer03"]?.let { layer03.fromUser(it) } ?: layer03,
        borderStrong = changed["border"]?.let { borderStrong.fromUser(it) } ?: borderStrong,
        text = changed["text"]?.let { text.fromUser(it) } ?: text,
        textSecondary = changed["textSecondary"]?.let { textSecondary.fromUser(it) } ?: textSecondary,
        accent = newAccent,
        onAccent = if ("accent" in changed) onAccentFor(newAccent) else onAccent,
        accentAlt = changed["accentAlt"]?.let { accentAlt.fromUser(it) } ?: accentAlt,
        error = changed["error"]?.let { error.fromUser(it) } ?: error,
    )
}

/** The text on an accent colour is black or white, whichever reads better. */
internal fun onAccentFor(accent: Color): Color = if (accent.luminance() > ACCENT_DARK_TEXT_LUMINANCE) Color.Black else Color.White

/** Above this luminance black text on the accent has the better contrast (the point where black and white are equally readable). */
private const val ACCENT_DARK_TEXT_LUMINANCE = 0.179f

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

private val PlexSans =
    FontFamily(
        Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
    )

private fun carbonStyle(
    family: FontFamily,
    size: Int,
    line: Int,
    weight: FontWeight = FontWeight.Normal,
    tracking: Float = 0f,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
    // Tabular figures keep times, sizes and percentages from shifting while they change.
    fontFeatureSettings = "tnum",
)

/** Carbon productive type scale on the Material roles; compact line heights, Plex Sans. */
internal fun carbonTypography(font: ThemeFont = ThemeFont.PLEX): Typography {
    val family =
        when (font) {
            ThemeFont.PLEX -> PlexSans
            ThemeFont.MONOSPACE -> FontFamily.Monospace
            ThemeFont.SERIF -> FontFamily.Serif
        }
    return Typography(
        displayLarge = carbonStyle(family, 54, 64),
        displayMedium = carbonStyle(family, 42, 50),
        displaySmall = carbonStyle(family, 32, 40),
        headlineLarge = carbonStyle(family, 32, 40),
        headlineMedium = carbonStyle(family, 28, 36),
        headlineSmall = carbonStyle(family, 24, 32),
        titleLarge = carbonStyle(family, 20, 28),
        titleMedium = carbonStyle(family, 16, 22, FontWeight.SemiBold),
        titleSmall = carbonStyle(family, 14, 18, FontWeight.SemiBold, 0.16f),
        bodyLarge = carbonStyle(family, 16, 22, tracking = 0f),
        bodyMedium = carbonStyle(family, 14, 18, tracking = 0.16f),
        bodySmall = carbonStyle(family, 12, 16, tracking = 0.32f),
        labelLarge = carbonStyle(family, 14, 18, FontWeight.Medium, 0.16f),
        labelMedium = carbonStyle(family, 12, 16, FontWeight.Medium, 0.32f),
        labelSmall = carbonStyle(family, 11, 14, FontWeight.Medium, 0.32f),
    )
}
