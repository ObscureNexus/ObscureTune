/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.generated.resources.ahu_pane_widths
import com.metrolist.shared.generated.resources.ahu_pane_widths_desc
import com.metrolist.shared.generated.resources.ahu_pane_widths_player
import com.metrolist.shared.generated.resources.ahu_pane_widths_queue
import com.metrolist.shared.generated.resources.ahu_pane_widths_standard
import com.metrolist.shared.generated.resources.ahu_title_in_seek_bar
import com.metrolist.shared.generated.resources.ahu_title_in_seek_bar_desc
import com.metrolist.shared.generated.resources.lite_mode
import com.metrolist.shared.generated.resources.lite_mode_desc
import com.metrolist.shared.settings.AnimatedCoverResolution
import com.metrolist.shared.settings.AppLayout
import com.metrolist.shared.settings.DensityScale
import com.metrolist.shared.settings.LibraryGridColumnsRange
import com.metrolist.shared.settings.ListDensity
import com.metrolist.shared.settings.MiniPlayerType
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.NightMode
import com.metrolist.shared.settings.PaneWidths
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.PlayerThumbnailStyle
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.settings.ThemeMode
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.settings.UiProfile
import com.metrolist.shared.settings.YouTubeCanvasMode
import com.metrolist.shared.settings.desktopDefaultOpenTab
import com.metrolist.shared.settings.desktopDefaultOpenTabs
import com.metrolist.shared.settings.isDesktopMac
import com.metrolist.shared.settings.normalizeDefaultOpenTab
import com.metrolist.shared.settings.updateDefaultOpenTab
import com.metrolist.shared.ui.ahu.Ahu
import com.metrolist.shared.ui.ahu.AhuThemeColors
import com.metrolist.shared.ui.ahu.AhuThemeColorsEditor
import com.metrolist.shared.ui.ahu.AhuThemes
import com.metrolist.shared.ui.ahu.ThemeFont
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private fun listDensityLabel(density: ListDensity) =
    when (density) {
        ListDensity.ROOMY -> Res.string.list_density_roomy
        ListDensity.STANDARD -> Res.string.list_density_standard
        ListDensity.COMPACT -> Res.string.list_density_compact
    }

private fun themeLabel(mode: ThemeMode) =
    when (mode) {
        ThemeMode.MUTAGEN_OOZE -> Res.string.theme_mode_mutagen_ooze
        ThemeMode.MS_DOS -> Res.string.theme_mode_ms_dos
        ThemeMode.FAKEDONALDS -> Res.string.theme_mode_fakedonalds
        ThemeMode.GAMEBOY_LIGHT -> Res.string.theme_mode_gameboy_light
        ThemeMode.MATRIX -> Res.string.theme_mode_matrix
        ThemeMode.E_INK -> Res.string.theme_mode_e_ink
        ThemeMode.GITHUB_DARK, ThemeMode.GITHUB_LIGHT -> Res.string.theme_mode_github
        ThemeMode.GRUVBOX_DARK, ThemeMode.GRUVBOX_LIGHT -> Res.string.theme_mode_gruvbox
        ThemeMode.TOKYO_NIGHT, ThemeMode.TOKYO_NIGHT_LIGHT -> Res.string.theme_mode_tokyo_night
        ThemeMode.DRACULA -> Res.string.theme_mode_dracula
        ThemeMode.AMOLED_BLACK -> Res.string.theme_mode_amoled_black
        ThemeMode.FAIRYFLOSS -> Res.string.theme_mode_fairyfloss
        ThemeMode.KAWAII_DARK, ThemeMode.KAWAII_LIGHT -> Res.string.theme_mode_kawaii
        ThemeMode.PINK_BOW -> Res.string.theme_mode_pink_bow
        ThemeMode.DARK_MAGIC_LIGHT -> Res.string.theme_mode_dark_magic_light
        ThemeMode.REMEDY_BRIGHT -> Res.string.theme_mode_remedy_bright
        ThemeMode.AMETHYST_LIGHT -> Res.string.theme_mode_amethyst_light
        ThemeMode.SNAZZY_LIGHT -> Res.string.theme_mode_snazzy_light
        ThemeMode.MIDNIGHT_SYNTH -> Res.string.theme_mode_midnight_synth
        ThemeMode.VUE_HIGH_CONTRAST -> Res.string.theme_mode_vue_high_contrast
        ThemeMode.JELLYFISH -> Res.string.theme_mode_jellyfish
        ThemeMode.NIGHT_OWL -> Res.string.theme_mode_night_owl
        ThemeMode.AYU_DARK -> Res.string.theme_mode_ayu_dark
        ThemeMode.TOKYO_NIGHT_LIGHT_FRAMELESS -> Res.string.theme_mode_tokyo_night_light_frameless
        else -> Res.string.theme_mode_carbon
    }

private val HomeShelfItemChoices = listOf(3, 5, 8, 12)

@Composable
internal fun SettingsUiRegistryBuilder.registerAppearanceSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val themeChoices =
        AhuThemes.all.filter { it.listed }.map { spec ->
            SettingsChoice(
                spec.mode.name,
                stringResource(themeLabel(spec.mode)),
                preview = { ThemeModePreview(spec.mode) },
            )
        }
    val selectedThemeMode = settings.themeMode
    val pickerMode = AhuThemes.listedMode(selectedThemeMode)
    val paletteChoices =
        listOf(
            SettingsChoice(ThemePaletteStyle.TONAL_SPOT.name, stringResource(Res.string.theme_palette_tonal_spot)),
            SettingsChoice(ThemePaletteStyle.VIBRANT.name, stringResource(Res.string.theme_palette_vibrant)),
            SettingsChoice(ThemePaletteStyle.EXPRESSIVE.name, stringResource(Res.string.expressive_style)),
            SettingsChoice(ThemePaletteStyle.RAINBOW.name, stringResource(Res.string.theme_palette_rainbow)),
            SettingsChoice(ThemePaletteStyle.FRUIT_SALAD.name, stringResource(Res.string.theme_palette_fruit_salad)),
            SettingsChoice(ThemePaletteStyle.MONOCHROME.name, stringResource(Res.string.theme_palette_monochrome)),
            SettingsChoice(ThemePaletteStyle.NEUTRAL.name, stringResource(Res.string.theme_palette_neutral)),
            SettingsChoice(ThemePaletteStyle.CONTENT.name, stringResource(Res.string.theme_palette_content)),
        )
    val selectedPalette = paletteChoices.first { it.id == settings.themePaletteStyle.name }.label
    page(
        id = SettingsPageId.APPEARANCE,
        title = stringResource(Res.string.appearance_title),
        icon = MetrolistIcons.Outlined.Palette,
        tone = SettingsTone.ORANGE,
        subtitle = stringResource(Res.string.settings_appearance_overview),
    ) {
        group("theme", stringResource(Res.string.appearance_theme)) {
            choice(
                id = "themeMode",
                title = stringResource(Res.string.theme_mode),
                valueLabel = (themeChoices.firstOrNull { it.id == pickerMode.name } ?: themeChoices.first()).label,
                choices = themeChoices,
                selectedChoiceId = pickerMode.name,
            ) { id ->
                // Picking a theme keeps the dark or light half that is active.
                val picked = ThemeMode.valueOf(id)
                val wantsLight = AhuThemes.of(selectedThemeMode)?.light == true && AhuThemes.of(selectedThemeMode)?.counterpart != null
                settings.themeMode = if (wantsLight) AhuThemes.of(picked)?.counterpart ?: picked else picked
            }
            if (AhuThemeColors.editable(selectedThemeMode)) {
                switch(
                    id = "artworkTheme",
                    title = stringResource(Res.string.artwork_theme),
                    description = stringResource(Res.string.artwork_theme_desc),
                    checked = settings.artworkTheme,
                ) { settings.artworkTheme = it }
                // A theme with its own light variant switches to it; the others get a light version of the cover colours.
                if (settings.artworkTheme && AhuThemeColors.artworkLightAvailable(selectedThemeMode)) {
                    switch(
                        id = "artworkThemeLight",
                        title = stringResource(Res.string.artwork_theme_light),
                        description = stringResource(Res.string.artwork_theme_light_desc),
                        checked = settings.artworkThemeLight,
                    ) { settings.artworkThemeLight = it }
                }
                // The colours from the cover replace the editable ones while they are on, so the editor would change nothing.
                if (!settings.artworkTheme) {
                    custom(
                        id = "themeColors",
                        title = stringResource(Res.string.theme_colors),
                        description = stringResource(Res.string.theme_colors_desc),
                    ) {
                        AhuThemeColorsEditor(selectedThemeMode)
                    }
                }
            }
            val themeSpec = AhuThemes.of(selectedThemeMode)
            val counterpart = themeSpec?.counterpart
            if (themeSpec != null && counterpart != null) {
                switch(
                    id = "themeLightVariant",
                    title = stringResource(Res.string.theme_light_variant),
                    description = stringResource(Res.string.theme_light_variant_desc),
                    checked = themeSpec.light,
                ) { settings.themeMode = counterpart }
            }
            // Only a theme that brings its own typeface has anything to switch off.
            if (AhuThemes.of(selectedThemeMode)?.font.let { it != null && it != ThemeFont.PLEX }) {
                switch(
                    id = "useThemeFont",
                    title = stringResource(Res.string.use_theme_font),
                    description = stringResource(Res.string.use_theme_font_desc),
                    checked = settings.useThemeFont,
                ) { settings.useThemeFont = it }
            }
            switch(
                id = "liteMode",
                title = stringResource(Res.string.lite_mode),
                description = stringResource(Res.string.lite_mode_desc),
                checked = settings.liteMode,
            ) { settings.liteMode = it }
            if (host.platform == SettingsPlatform.DESKTOP) {
                switch(
                    id = "matugen",
                    title = stringResource(Res.string.matugen_colors),
                    description = stringResource(Res.string.matugen_colors_description),
                    checked = settings.matugenTheme,
                ) { settings.matugenTheme = it }
            }
            // A fixed theme (Carbon, Mutagen Ooze) or Matugen on desktop sets the palette; the generated-color options then do nothing.
            val matugenActive = (host.platform == SettingsPlatform.DESKTOP && settings.matugenTheme) || Ahu.carbon || Ahu.mutagenTheme
            // Every theme is a fixed palette now; the generated-colour options only exist for the retired Material themes.
            if (!matugenActive) {
                switch(
                    id = "materialYou",
                    title = stringResource(Res.string.material_you),
                    description = stringResource(Res.string.material_you_description),
                    checked = settings.materialYouEnabled,
                    enabled = !matugenActive,
                ) { settings.materialYouEnabled = it }
            }
            if (!matugenActive) {
                if (!settings.materialYouEnabled && !matugenActive) {
                    custom(
                        id = "themeColor",
                        title = stringResource(Res.string.settings_theme_color),
                        description = stringResource(Res.string.settings_theme_color_description),
                    ) {
                        ThemeSeedColorSetting(
                            title = stringResource(Res.string.settings_theme_color),
                            description = stringResource(Res.string.settings_theme_color_description),
                            selectedValue = settings.selectedThemeColor,
                            onColorSelected = { color ->
                                settings.selectedThemeColor = color
                                host.onSeedColorSelected(color)
                            },
                        )
                    }
                }
                switch(
                    id = "dynamicTheme",
                    title = stringResource(Res.string.song_artwork_colors),
                    description = stringResource(Res.string.song_artwork_colors_description),
                    checked = settings.dynamicTheme,
                    enabled = settings.materialYouEnabled && !matugenActive,
                ) { settings.dynamicTheme = it }
                choice(
                    id = "paletteStyle",
                    title = stringResource(Res.string.theme_palette_style),
                    valueLabel = selectedPalette,
                    choices = paletteChoices,
                    selectedChoiceId = settings.themePaletteStyle.name,
                    description = stringResource(Res.string.settings_palette_style_summary),
                    enabled = !matugenActive,
                ) { settings.themePaletteStyle = ThemePaletteStyle.valueOf(it) }
            }
        }
        if (host.platform == SettingsPlatform.ANDROID) {
            val profileChoices =
                listOf(
                    SettingsChoice(UiProfile.AUTO.name, stringResource(Res.string.ui_profile_auto)),
                    SettingsChoice(UiProfile.STANDARD.name, stringResource(Res.string.ui_profile_standard)),
                    SettingsChoice(UiProfile.DRIVE.name, stringResource(Res.string.ui_profile_drive)),
                )
            val paneWidthChoices =
                listOf(
                    SettingsChoice(PaneWidths.STANDARD.name, stringResource(Res.string.ahu_pane_widths_standard)),
                    SettingsChoice(PaneWidths.WIDE_QUEUE.name, stringResource(Res.string.ahu_pane_widths_queue)),
                    SettingsChoice(PaneWidths.WIDE_PLAYER.name, stringResource(Res.string.ahu_pane_widths_player)),
                )
            group("uiProfile", stringResource(Res.string.layout)) {
                choice(
                    id = "uiProfile",
                    title = stringResource(Res.string.ui_profile),
                    valueLabel = profileChoices.first { it.id == settings.uiProfile.name }.label,
                    choices = profileChoices,
                    selectedChoiceId = settings.uiProfile.name,
                    description = stringResource(Res.string.ui_profile_description),
                ) { settings.uiProfile = UiProfile.valueOf(it) }
                choice(
                    id = "touchSizeDp",
                    title = stringResource(Res.string.ahu_touch_size),
                    description = stringResource(Res.string.ahu_touch_size_desc),
                    valueLabel = stringResource(Res.string.ahu_dp_value, settings.touchSizeDp),
                    choices = listOf(56, 64, 72).map { SettingsChoice(it.toString(), stringResource(Res.string.ahu_dp_value, it)) },
                    selectedChoiceId = settings.touchSizeDp.toString(),
                ) { settings.touchSizeDp = it.toInt() }
                choice(
                    id = "textScalePercent",
                    title = stringResource(Res.string.ahu_text_size),
                    description = stringResource(Res.string.ahu_text_size_desc),
                    valueLabel = stringResource(Res.string.ahu_percent_value, settings.textScalePercent),
                    choices = listOf(100, 115, 130).map { SettingsChoice(it.toString(), stringResource(Res.string.ahu_percent_value, it)) },
                    selectedChoiceId = settings.textScalePercent.toString(),
                ) { settings.textScalePercent = it.toInt() }
                switch(
                    id = "ahuMirrorPanes",
                    title = stringResource(Res.string.ahu_mirror_panes),
                    description = stringResource(Res.string.ahu_mirror_panes_desc),
                    checked = settings.ahuMirrorPanes,
                ) { settings.ahuMirrorPanes = it }
                choice(
                    id = "ahuPaneWidths",
                    title = stringResource(Res.string.ahu_pane_widths),
                    description = stringResource(Res.string.ahu_pane_widths_desc),
                    valueLabel = paneWidthChoices.first { it.id == settings.ahuPaneWidths.name }.label,
                    choices = paneWidthChoices,
                    selectedChoiceId = settings.ahuPaneWidths.name,
                ) { settings.ahuPaneWidths = PaneWidths.valueOf(it) }
                switch(
                    id = "ahuVideoTab",
                    title = stringResource(Res.string.ahu_video_tab),
                    description = stringResource(Res.string.ahu_video_tab_desc),
                    checked = settings.ahuVideoTab,
                ) { settings.ahuVideoTab = it }
                switch(
                    id = "hideStatusBar",
                    title = stringResource(Res.string.hide_status_bar),
                    description = stringResource(Res.string.hide_status_bar_desc),
                    checked = settings.hideStatusBar,
                ) { settings.hideStatusBar = it }
                switch(
                    id = "hideNavigationBar",
                    title = stringResource(Res.string.hide_navigation_bar),
                    description = stringResource(Res.string.hide_navigation_bar_desc),
                    checked = settings.hideNavigationBar,
                ) { settings.hideNavigationBar = it }
                switch(
                    id = "queueSearchBar",
                    title = stringResource(Res.string.queue_search_bar),
                    description = stringResource(Res.string.queue_search_bar_desc),
                    checked = settings.queueSearchBar,
                ) { settings.queueSearchBar = it }
                switch(
                    id = "showStatusIcons",
                    title = stringResource(Res.string.show_status_icons),
                    description = stringResource(Res.string.show_status_icons_desc),
                    checked = settings.showStatusIcons,
                ) { settings.showStatusIcons = it }
            }
            group("lists", stringResource(Res.string.ahu_group_lists)) {
                switch(
                    id = "showListArtwork",
                    title = stringResource(Res.string.show_list_artwork),
                    description = stringResource(Res.string.show_list_artwork_desc),
                    checked = settings.showListArtwork,
                ) { settings.showListArtwork = it }
                switch(
                    id = "boldListTitles",
                    title = stringResource(Res.string.bold_list_titles),
                    description = stringResource(Res.string.bold_list_titles_desc),
                    checked = settings.boldListTitles,
                ) { settings.boldListTitles = it }
                choice(
                    id = "listDensity",
                    title = stringResource(Res.string.list_density),
                    valueLabel = stringResource(listDensityLabel(settings.listDensity)),
                    choices = ListDensity.entries.map { SettingsChoice(it.name, stringResource(listDensityLabel(it))) },
                    selectedChoiceId = settings.listDensity.name,
                    description = stringResource(Res.string.list_density_description),
                ) { settings.listDensity = ListDensity.valueOf(it) }
            }
            group("home", stringResource(Res.string.home)) {
                choice(
                    id = "homeShelfItems",
                    title = stringResource(Res.string.home_shelf_items),
                    valueLabel = settings.homeShelfItems.toString(),
                    choices = HomeShelfItemChoices.map { SettingsChoice(it.toString(), it.toString()) },
                    selectedChoiceId = settings.homeShelfItems.toString(),
                    description = stringResource(Res.string.home_shelf_items_description),
                ) { settings.homeShelfItems = it.toInt() }
                switch(
                    id = "homeShowAllShelves",
                    title = stringResource(Res.string.home_show_all_shelves),
                    description = stringResource(Res.string.home_show_all_shelves_description),
                    checked = settings.homeShowAllShelves,
                ) { settings.homeShowAllShelves = it }
            }
            group("nightAndScreen", stringResource(Res.string.ahu_night_group)) {
                val nightChoices =
                    listOf(
                        SettingsChoice(NightMode.OFF.name, stringResource(Res.string.ahu_night_off)),
                        SettingsChoice(NightMode.DIM.name, stringResource(Res.string.ahu_night_dim)),
                        SettingsChoice(NightMode.THEME.name, stringResource(Res.string.ahu_night_theme)),
                    )
                choice(
                    id = "nightMode",
                    title = stringResource(Res.string.ahu_night_mode),
                    description = stringResource(Res.string.ahu_night_mode_desc),
                    valueLabel = nightChoices.first { it.id == settings.nightMode.name }.label,
                    choices = nightChoices,
                    selectedChoiceId = settings.nightMode.name,
                ) { settings.nightMode = NightMode.valueOf(it) }
                if (settings.nightMode == NightMode.THEME) {
                    val dayChoices =
                        AhuThemes.all.filter { it.light }.map { SettingsChoice(it.mode.name, stringResource(themeLabel(it.mode))) }
                    val nightThemeChoices =
                        AhuThemes.all.filter { !it.light }.map { SettingsChoice(it.mode.name, stringResource(themeLabel(it.mode))) }
                    choice(
                        id = "nightDayTheme",
                        title = stringResource(Res.string.ahu_night_day_theme),
                        valueLabel = (dayChoices.firstOrNull { it.id == settings.nightDayTheme.name } ?: dayChoices.first()).label,
                        choices = dayChoices,
                        selectedChoiceId = settings.nightDayTheme.name,
                    ) { settings.nightDayTheme = ThemeMode.valueOf(it) }
                    choice(
                        id = "nightNightTheme",
                        title = stringResource(Res.string.ahu_night_night_theme),
                        valueLabel =
                            (nightThemeChoices.firstOrNull { it.id == settings.nightNightTheme.name } ?: nightThemeChoices.first())
                                .label,
                        choices = nightThemeChoices,
                        selectedChoiceId = settings.nightNightTheme.name,
                    ) { settings.nightNightTheme = ThemeMode.valueOf(it) }
                }
                if (settings.nightMode == NightMode.DIM) {
                    choice(
                        id = "nightDimPercent",
                        title = stringResource(Res.string.ahu_night_dim_level),
                        valueLabel = stringResource(Res.string.ahu_percent_value, settings.nightDimPercent),
                        choices =
                            listOf(
                                30,
                                50,
                                70,
                            ).map { SettingsChoice(it.toString(), stringResource(Res.string.ahu_percent_value, it)) },
                        selectedChoiceId = settings.nightDimPercent.toString(),
                    ) { settings.nightDimPercent = it.toInt() }
                }
                choice(
                    id = "screensaverMinutes",
                    title = stringResource(Res.string.ahu_screensaver),
                    description = stringResource(Res.string.ahu_screensaver_desc),
                    valueLabel =
                        if (settings.screensaverMinutes == 0) {
                            stringResource(Res.string.ahu_night_off)
                        } else {
                            stringResource(Res.string.ahu_minutes_value, settings.screensaverMinutes)
                        },
                    choices =
                        listOf(0, 1, 3, 5, 10).map {
                            SettingsChoice(
                                it.toString(),
                                if (it == 0) stringResource(Res.string.ahu_night_off) else stringResource(Res.string.ahu_minutes_value, it),
                            )
                        },
                    selectedChoiceId = settings.screensaverMinutes.toString(),
                ) { settings.screensaverMinutes = it.toInt() }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("libraryGrid", stringResource(Res.string.library)) {
                choice(
                    id = "libraryGridColumns",
                    title = stringResource(Res.string.settings_library_grid_columns),
                    valueLabel = settings.libraryGridColumns.toString(),
                    choices = LibraryGridColumnsRange.map { SettingsChoice(it.toString(), it.toString()) },
                    selectedChoiceId = settings.libraryGridColumns.toString(),
                    description = stringResource(Res.string.settings_library_density_summary),
                ) { settings.libraryGridColumns = it.toInt() }
            }
        }
        if (host.platform == SettingsPlatform.ANDROID || host.platform == SettingsPlatform.DESKTOP) {
            val densityChoices =
                DensityScale.entries.map { scale ->
                    SettingsChoice(
                        scale.name,
                        stringResource(
                            when (scale) {
                                DensityScale.MASSIVE -> Res.string.density_massive
                                DensityScale.HUGE -> Res.string.density_huge
                                DensityScale.EXTRA_LARGE -> Res.string.density_extra_large
                                DensityScale.LARGE -> Res.string.density_large
                                DensityScale.SLIGHTLY_LARGE -> Res.string.density_slightly_large
                                DensityScale.NATIVE -> Res.string.density_native
                                DensityScale.SLIGHTLY_COMPACT -> Res.string.density_slightly_compact
                                DensityScale.COMPACT -> Res.string.density_compact
                                DensityScale.VERY_COMPACT -> Res.string.density_very_compact
                                DensityScale.ULTRA_COMPACT -> Res.string.density_ultra_compact
                            },
                        ),
                    )
                }
            val selectedDensity = DensityScale.fromValue(settings.densityScaleFactor)
            group("displayDensity", stringResource(Res.string.display_density)) {
                choice(
                    id = "densityScaleFactor",
                    title = stringResource(Res.string.display_density),
                    valueLabel = densityChoices.first { it.id == selectedDensity.name }.label,
                    choices = densityChoices,
                    selectedChoiceId = selectedDensity.name,
                    description = stringResource(Res.string.settings_interface_density_summary),
                ) { settings.densityScaleFactor = DensityScale.valueOf(it).value }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "enableLandscapeScaling",
                        title = stringResource(Res.string.enable_landscape_scaling),
                        description = stringResource(Res.string.enable_landscape_scaling_desc),
                        checked = settings.enableLandscapeScaling,
                    ) { settings.enableLandscapeScaling = it }
                }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("tabs", stringResource(Res.string.appearance_navigation_tabs)) {
                val tabChoices =
                    settings.desktopDefaultOpenTabs().map { tab ->
                        SettingsChoice(
                            tab,
                            stringResource(
                                when (tab) {
                                    "HOME" -> Res.string.home
                                    "SEARCH" -> Res.string.search
                                    "TRACKS" -> Res.string.tracks
                                    "FAVORITES" -> Res.string.favorites
                                    "DOWNLOADS" -> Res.string.downloads
                                    "ARTISTS" -> Res.string.artists
                                    "ALBUMS" -> Res.string.albums
                                    "PLAYLISTS" -> Res.string.playlists
                                    "PODCASTS" -> Res.string.podcasts
                                    else -> Res.string.library
                                },
                            ),
                        )
                    }
                val selectedTab = settings.desktopDefaultOpenTab()
                choice(
                    id = "defaultOpenTab",
                    title = stringResource(Res.string.appearance_default_open_tab),
                    valueLabel = tabChoices.first { it.id == selectedTab }.label,
                    choices = tabChoices,
                    selectedChoiceId = selectedTab,
                    description = stringResource(Res.string.settings_initial_tab_summary),
                ) { settings.updateDefaultOpenTab(it) }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            val appLayoutChoices =
                listOf(
                    SettingsChoice(AppLayout.EXPRESS.name, stringResource(Res.string.settings_layout_canvas)),
                    SettingsChoice(AppLayout.FOCUSED.name, stringResource(Res.string.settings_layout_stage)),
                )
            val selectedAppLayout =
                when (settings.appLayout) {
                    AppLayout.COMFORTABLE -> AppLayout.EXPRESS
                    AppLayout.DYNAMIC -> AppLayout.FOCUSED
                    else -> settings.appLayout
                }
            group("desktopLayouts", stringResource(Res.string.settings_layouts)) {
                choice(
                    id = "appLayout",
                    title = stringResource(Res.string.settings_app_layout),
                    valueLabel = appLayoutChoices.first { it.id == selectedAppLayout.name }.label,
                    choices = appLayoutChoices,
                    selectedChoiceId = selectedAppLayout.name,
                    description = stringResource(Res.string.settings_app_layout_summary),
                ) { settings.appLayout = AppLayout.valueOf(it) }
                switch(
                    id = "floatingSearch",
                    title = stringResource(Res.string.settings_floating_search),
                    description = stringResource(Res.string.settings_floating_search_description),
                    checked = settings.floatingSearch,
                ) { settings.floatingSearch = it }
                switch(
                    id = "systemWindowFrame",
                    title = stringResource(Res.string.settings_system_window_frame),
                    description = stringResource(Res.string.settings_system_window_frame_description),
                    checked = settings.enableSystemWindowFrame,
                ) {
                    settings.enableSystemWindowFrame = it
                    host.onSettingChanged(SettingsChangeEffect.RESTART, null)
                }
                switch(
                    id = "disableWaylandScaleFix",
                    title = stringResource(Res.string.settings_disable_wayland_fix),
                    description = stringResource(Res.string.settings_disable_wayland_fix_description),
                    checked = settings.disableWaylandScaleFix,
                ) {
                    settings.disableWaylandScaleFix = it
                    host.onSettingChanged(SettingsChangeEffect.RESTART, null)
                }
                switch(
                    id = "minimizeToTrayOnClose",
                    title = stringResource(Res.string.desktop_minimize_to_tray),
                    description = stringResource(Res.string.desktop_minimize_to_tray_desc),
                    checked = settings.minimizeToTrayOnClose,
                ) { settings.minimizeToTrayOnClose = it }
                switch(
                    id = "desktopTrayToggleOnClick",
                    title = stringResource(Res.string.desktop_tray_toggle_on_click),
                    description =
                        stringResource(
                            if (isDesktopMac()) {
                                Res.string.desktop_tray_toggle_on_click_desc_mac
                            } else {
                                Res.string.desktop_tray_toggle_on_click_desc
                            },
                        ),
                    checked = settings.desktopTrayToggleOnClick,
                ) { settings.desktopTrayToggleOnClick = it }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("playerAppearance", stringResource(Res.string.appearance_player)) {
                if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "playerStyle",
                        title = stringResource(Res.string.appearance_player_style),
                        destination = SettingsPageId.PLAYER_STYLE,
                        description = stringResource(Res.string.appearance_player_style_description),
                    )
                }
                if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
                    navigation(
                        id = "playerArtwork",
                        title = stringResource(Res.string.artwork),
                        destination = SettingsPageId.PLAYER_ARTWORK,
                        description = stringResource(Res.string.settings_artwork_overview),
                    )
                }
                if (SettingsPageId.MINI_PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "miniPlayerStyle",
                        title = stringResource(Res.string.appearance_mini_player),
                        destination = SettingsPageId.MINI_PLAYER_STYLE,
                        description = stringResource(Res.string.settings_mini_player_overview),
                    )
                }
                switch(
                    id = "ahuTitleInSeekBar",
                    title = stringResource(Res.string.ahu_title_in_seek_bar),
                    description = stringResource(Res.string.ahu_title_in_seek_bar_desc),
                    checked = settings.ahuTitleInSeekBar,
                ) { settings.ahuTitleInSeekBar = it }
                switch(
                    id = "commentWriting",
                    title = stringResource(Res.string.comment_writing),
                    description = stringResource(Res.string.comment_writing_desc),
                    checked = settings.commentWriting,
                    enabled = settings.showComments,
                    confirmationMessage = stringResource(Res.string.comment_writing_warning),
                ) { settings.commentWriting = it }
                switch(
                    id = "playVideosInMiniPlayer",
                    title = stringResource(Res.string.appearance_play_videos_in_mini_player),
                    description =
                        stringResource(
                            if (settings.musicVideoPlaybackEnabled) {
                                Res.string.appearance_play_videos_in_mini_player_desc
                            } else {
                                Res.string.mini_player_video_prerequisite
                            },
                        ),
                    enabled = settings.musicVideoPlaybackEnabled,
                    checked = settings.playVideosInMiniPlayer,
                ) { settings.playVideosInMiniPlayer = it }
                inlineSlider(
                    id = "swipeSensitivity",
                    title = stringResource(Res.string.appearance_mini_player_swipe_sensitivity),
                    valueLabel = "${settings.swipeSensitivity.roundToInt()}${stringResource(Res.string.percent_symbol)}",
                    value = settings.swipeSensitivity,
                    defaultValue = settings.defaultValue(settings::swipeSensitivity),
                    range = 0f..100f,
                    steps = 99,
                    description = stringResource(Res.string.settings_swipe_sensitivity_summary),
                ) { settings.swipeSensitivity = it }
            }
            group("tabs", stringResource(Res.string.appearance_navigation_tabs)) {
                switch(
                    id = "showHomeTab",
                    title = stringResource(Res.string.appearance_show_home_tab),
                    checked = settings.showBottomNavHome,
                ) {
                    settings.showBottomNavHome = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, it, settings.showBottomNavSearch, settings.showBottomNavLibrary)
                }
                switch(
                    id = "showSearchTab",
                    title = stringResource(Res.string.appearance_show_search_tab),
                    checked = settings.showBottomNavSearch,
                ) {
                    settings.showBottomNavSearch = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, settings.showBottomNavHome, it, settings.showBottomNavLibrary)
                }
                switch(
                    id = "showLibraryTab",
                    title = stringResource(Res.string.appearance_show_library_tab),
                    checked = settings.showBottomNavLibrary,
                ) {
                    settings.showBottomNavLibrary = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, settings.showBottomNavHome, settings.showBottomNavSearch, it)
                }
                val tabChoices =
                    buildList {
                        if (settings.showBottomNavHome) add(SettingsChoice("HOME", stringResource(Res.string.home)))
                        if (settings.showBottomNavSearch) add(SettingsChoice("SEARCH", stringResource(Res.string.search)))
                        if (settings.showBottomNavLibrary) {
                            add(SettingsChoice("LIBRARY", stringResource(Res.string.library)))
                            if (host.platform == SettingsPlatform.ANDROID) {
                                add(SettingsChoice("TRACKS", stringResource(Res.string.tracks)))
                                add(SettingsChoice("FAVORITES", stringResource(Res.string.favorites)))
                            }
                            add(SettingsChoice("DOWNLOADS", stringResource(Res.string.downloads)))
                            add(SettingsChoice("ARTISTS", stringResource(Res.string.artists)))
                            add(SettingsChoice("ALBUMS", stringResource(Res.string.albums)))
                            add(SettingsChoice("PLAYLISTS", stringResource(Res.string.playlists)))
                            if (!settings.hidePodcasts) {
                                add(SettingsChoice("PODCASTS", stringResource(Res.string.podcasts)))
                            }
                        }
                        if (isEmpty()) add(SettingsChoice("MYSTERIOUS", stringResource(Res.string.mysterious_fourth_tab)))
                    }
                val normalized =
                    normalizeDefaultOpenTab(
                        settings.defaultOpenTab,
                        settings.showBottomNavHome,
                        settings.showBottomNavSearch,
                        settings.showBottomNavLibrary,
                        settings.hidePodcasts,
                    )
                choice(
                    id = "defaultOpenTab",
                    title = stringResource(Res.string.appearance_default_open_tab),
                    valueLabel = tabChoices.firstOrNull { it.id == normalized }?.label,
                    choices = tabChoices,
                    selectedChoiceId = normalized,
                    description = stringResource(Res.string.settings_initial_tab_summary),
                ) { settings.updateDefaultOpenTab(it) }
                // The labels only exist on the bottom bar; the large-screen layout has its tabs in the header.
                if (!Ahu.active) {
                    switch(
                        id = "slimNavigation",
                        title = stringResource(Res.string.appearance_slim_bottom_nav),
                        description = stringResource(Res.string.appearance_slim_bottom_nav_description),
                        checked = settings.slimNavBar,
                        enabled = !settings.floatingNavBar,
                    ) { settings.slimNavBar = it }
                }
                switch(
                    id = "floatingNavigation",
                    title = stringResource(Res.string.appearance_floating_bottom_nav),
                    description = stringResource(Res.string.appearance_floating_bottom_nav_description),
                    checked = settings.floatingNavBar,
                ) { settings.floatingNavBar = it }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "floatingTopBar",
                        title = stringResource(Res.string.appearance_floating_top_bar),
                        description = stringResource(Res.string.appearance_floating_top_bar_description),
                        checked = settings.floatingTopBar,
                    ) { settings.floatingTopBar = it }
                }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "voiceSearch",
                        title = stringResource(Res.string.voice_search),
                        description = stringResource(Res.string.voice_search_setting_desc),
                        checked = settings.voiceSearchEnabled,
                    ) { settings.voiceSearchEnabled = it }
                }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("playerAppearance", stringResource(Res.string.appearance_player)) {
                if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "playerStyle",
                        title = stringResource(Res.string.appearance_player_style),
                        destination = SettingsPageId.PLAYER_STYLE,
                        description = stringResource(Res.string.appearance_player_style_description),
                    )
                }
                if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
                    navigation(
                        id = "playerArtwork",
                        title = stringResource(Res.string.artwork),
                        destination = SettingsPageId.PLAYER_ARTWORK,
                        description = stringResource(Res.string.settings_artwork_overview),
                    )
                }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("gestures", stringResource(Res.string.song_gestures)) {
                switch(
                    id = "swipeThumbnail",
                    title = stringResource(Res.string.appearance_enable_swipe_to_change_track),
                    checked = settings.swipeThumbnail,
                ) { settings.swipeThumbnail = it }
                switch(
                    id = "swipeToSong",
                    title = stringResource(Res.string.appearance_swipe_song_gesture),
                    description = stringResource(Res.string.appearance_swipe_song_gesture_description),
                    checked = settings.swipeToSong,
                ) { settings.swipeToSong = it }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "swipeToRemoveSong",
                        title = stringResource(Res.string.appearance_swipe_song_gesture_playlists),
                        description = stringResource(Res.string.appearance_swipe_song_gesture_playlists_description),
                        checked = settings.swipeToRemoveSong,
                    ) { settings.swipeToRemoveSong = it }
                }
                switch(
                    id = "swipeToRemoveFromQueue",
                    title = stringResource(Res.string.appearance_swipe_song_gesture_queue),
                    description = stringResource(Res.string.appearance_swipe_song_gesture_queue_description),
                    checked = settings.swipeToRemoveFromQueue,
                ) { settings.swipeToRemoveFromQueue = it }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("misc", stringResource(Res.string.appearance_misc)) {
                switch(
                    id = "haptics",
                    title = stringResource(Res.string.appearance_enable_haptic_feedback),
                    description = stringResource(Res.string.appearance_enable_haptic_feedback_description),
                    checked = settings.enableHapticFeedback,
                ) { settings.enableHapticFeedback = it }
            }
        }
    }

    if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
        val thumbnailChoices =
            listOf(
                SettingsChoice(PlayerThumbnailStyle.COMPACT.name, stringResource(Res.string.compact_rounded)),
                SettingsChoice(PlayerThumbnailStyle.FULLSCREEN.name, stringResource(Res.string.full_screen)),
            )
        val selectedThumbnailStyle =
            settings.playerThumbnailStyle.takeIf { style -> thumbnailChoices.any { it.id == style.name } }
                ?: PlayerThumbnailStyle.COMPACT
        val playerTypeChoices =
            if (host.platform == SettingsPlatform.DESKTOP) {
                listOf(
                    SettingsChoice(PlayerType.MODERN.name, stringResource(Res.string.player_type_modern)),
                    SettingsChoice(PlayerType.VINTAGE.name, stringResource(Res.string.player_type_vintage)),
                )
            } else {
                listOf(
                    SettingsChoice(PlayerType.MODERN.name, stringResource(Res.string.player_type_modern)),
                    SettingsChoice(PlayerType.VINTAGE.name, stringResource(Res.string.player_type_vintage)),
                    SettingsChoice(PlayerType.CLASSIC.name, stringResource(Res.string.player_type_classic)),
                )
            }
        val selectedPlayerType =
            if (host.platform == SettingsPlatform.DESKTOP && settings.playerType == PlayerType.CLASSIC) {
                PlayerType.VINTAGE
            } else {
                settings.playerType
            }
        val playerBackgroundChoices =
            buildList {
                add(SettingsChoice(PlayerBackgroundStyle.BLURRED_ARTWORK.name, stringResource(Res.string.blurred_artwork)))
                add(SettingsChoice(PlayerBackgroundStyle.SOLID.name, stringResource(Res.string.settings_solid)))
                add(SettingsChoice(PlayerBackgroundStyle.GRADIENT.name, stringResource(Res.string.gradient)))
                add(SettingsChoice(PlayerBackgroundStyle.ANIMATED_GRADIENT.name, stringResource(Res.string.animated_gradient)))
                add(SettingsChoice(PlayerBackgroundStyle.LIQUID.name, stringResource(Res.string.liquid)))
            }
        val selectedBackground = settings.playerBackgroundStyle
        val selectedSliderStyle =
            when (settings.sliderStyle) {
                SliderStyle.LINEAR -> SliderStyle.SLIM
                SliderStyle.LINEAR_WAVY -> SliderStyle.WAVY
                else -> settings.sliderStyle
            }
        val sliderChoices = sliderStyleChoices()
        page(
            id = SettingsPageId.PLAYER_STYLE,
            title = stringResource(Res.string.appearance_player_style),
            subtitle = stringResource(Res.string.appearance_player_style_description),
            icon = MetrolistIcons.Outlined.Tune,
            tone = SettingsTone.ROSE,
        ) {
            group("layout", stringResource(Res.string.layout)) {
                if (host.platform != SettingsPlatform.IOS) {
                    switch(
                        id = "showPlayerCastButton",
                        title = stringResource(Res.string.show_player_cast_button),
                        checked = settings.showPlayerCastButton,
                        enabled = settings.castEnabled,
                        description = stringResource(Res.string.settings_player_control_summary),
                    ) { settings.showPlayerCastButton = it }
                    videoPlaybackSettings(host)
                    switch(
                        id = "showPlayerVideoButton",
                        title = stringResource(Res.string.show_player_video_button),
                        checked = settings.showPlayerVideoButton,
                        enabled = settings.musicVideoPlaybackEnabled,
                        description = stringResource(Res.string.settings_player_control_summary),
                    ) { settings.showPlayerVideoButton = it }
                }

                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "immersivePlayer",
                        title = stringResource(Res.string.immersive_player),
                        description = stringResource(Res.string.immersive_player_description),
                        checked = settings.immersivePlayer,
                    ) { settings.immersivePlayer = it }
                }
                if (host.platform == SettingsPlatform.DESKTOP) {
                    switch(
                        id = "cropAlbumArt",
                        title = stringResource(Res.string.settings_crop_album_art),
                        description = stringResource(Res.string.settings_crop_album_art_description),
                        checked = settings.cropAlbumArt,
                    ) { settings.cropAlbumArt = it }
                    switch(
                        id = "swapPlayerControls",
                        title = stringResource(Res.string.settings_swap_player_controls),
                        description = stringResource(Res.string.settings_swap_player_controls_description),
                        checked = settings.swapPlayerControls,
                    ) { settings.swapPlayerControls = it }
                }
            }
        }
    }

    if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
        val resolutionChoices =
            AnimatedCoverResolution.entries.map { resolution ->
                SettingsChoice(
                    resolution.name,
                    stringResource(
                        when (resolution) {
                            AnimatedCoverResolution.LOW_360 -> Res.string.animated_cover_resolution_low
                            AnimatedCoverResolution.MEDIUM_720 -> Res.string.animated_cover_resolution_medium
                            AnimatedCoverResolution.HIGH_1080 -> Res.string.animated_cover_resolution_high
                            AnimatedCoverResolution.ORIGINAL -> Res.string.animated_cover_resolution_original
                        },
                    ),
                )
            }
        page(
            id = SettingsPageId.PLAYER_ARTWORK,
            title = stringResource(Res.string.artwork),
            subtitle = stringResource(Res.string.settings_artwork_overview),
            icon = MetrolistIcons.Outlined.Palette,
            tone = SettingsTone.ROSE,
        ) {
            val isAndroid = host.platform == SettingsPlatform.ANDROID
            val canvasEnabled = settings.isCanvasEnabled
            group("animatedCovers", stringResource(Res.string.settings_playback)) {
                if (isAndroid) {
                    switch(
                        id = "playerCanvasEnabled",
                        title = stringResource(Res.string.canvas),
                        description = stringResource(Res.string.player_canvas_desc),
                        checked = settings.playerCanvasEnabled,
                    ) { settings.playerCanvasEnabled = it }
                }
                switch(
                    id = "animatedCovers",
                    title = stringResource(Res.string.enable_animated_covers),
                    description = stringResource(Res.string.enable_animated_covers_desc),
                    checked = settings.enableAnimatedCovers,
                ) { settings.enableAnimatedCovers = it }
                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "disableAnimatedArtworkOnMobileData",
                        title = stringResource(Res.string.disable_animated_artwork_on_mobile_data),
                        description = stringResource(Res.string.disable_animated_artwork_on_mobile_data_desc),
                        checked = settings.disableAnimatedArtworkOnMobileData,
                    ) { settings.disableAnimatedArtworkOnMobileData = it }
                }
                choice(
                    id = "animatedCoverResolution",
                    title = stringResource(Res.string.animated_cover_resolution),
                    description = stringResource(Res.string.animated_cover_resolution_desc),
                    valueLabel = resolutionChoices.first { it.id == settings.animatedCoverResolution.name }.label,
                    choices = resolutionChoices,
                    selectedChoiceId = settings.animatedCoverResolution.name,
                    enabled = settings.enableAnimatedCovers,
                ) { settings.animatedCoverResolution = AnimatedCoverResolution.valueOf(it) }
            }
            group(
                "sources",
                stringResource(Res.string.artwork_sources),
                stringResource(Res.string.canvas_content_order_desc),
                enabled = canvasEnabled || settings.enableAnimatedCovers,
            ) {
                custom(
                    id = "canvasContentOrder",
                    title = stringResource(Res.string.canvas_content_order),
                ) {
                    CanvasContentOrderSetting(host.platform, canvasEnabled, settings.enableAnimatedCovers)
                }
            }
            if (host.platform != SettingsPlatform.IOS) {
                group("artistArtwork", stringResource(Res.string.settings_artist_sources)) {
                    switch(
                        id = "appleMusicArtistImages",
                        title = stringResource(Res.string.apple_music_artist_images_title),
                        description = stringResource(Res.string.apple_music_artist_images_description),
                        checked = settings.enableAppleMusicArtistImages,
                    ) { settings.enableAppleMusicArtistImages = it }
                    switch(
                        id = "appleMusicArtistVideos",
                        title = stringResource(Res.string.apple_music_artist_videos_title),
                        description = stringResource(Res.string.apple_music_artist_videos_description),
                        checked = settings.enableAppleMusicArtistVideos,
                    ) { settings.enableAppleMusicArtistVideos = it }
                    choice(
                        id = "appleMusicArtistVideoResolution",
                        title = stringResource(Res.string.apple_music_artist_video_quality_title),
                        description = stringResource(Res.string.apple_music_artist_video_quality_description),
                        valueLabel = resolutionChoices.first { it.id == settings.appleMusicArtistVideoResolution.name }.label,
                        choices = resolutionChoices,
                        selectedChoiceId = settings.appleMusicArtistVideoResolution.name,
                    ) { settings.appleMusicArtistVideoResolution = AnimatedCoverResolution.valueOf(it) }
                }
            }
            if (host.platform == SettingsPlatform.ANDROID) {
                group(
                    "youtubeCanvas",
                    stringResource(Res.string.youtube_video_canvas),
                    enabled = settings.isCanvasEnabled && settings.musicVideoPlaybackEnabled,
                ) {
                    val canvasQualityChoices =
                        MusicVideoQuality.entries.map { quality ->
                            SettingsChoice(
                                quality.name,
                                if (quality == MusicVideoQuality.AUTO) {
                                    stringResource(Res.string.music_video_quality_auto)
                                } else {
                                    stringResource(Res.string.music_video_quality_resolution, quality.name.drop(1))
                                },
                            )
                        }
                    val canvasModeChoices =
                        listOf(
                            SettingsChoice(YouTubeCanvasMode.SHORT_CLIPS.name, stringResource(Res.string.youtube_canvas_mode_short_clips)),
                            SettingsChoice(YouTubeCanvasMode.FULL_VIDEO.name, stringResource(Res.string.youtube_canvas_mode_full_video)),
                        )
                    choice(
                        id = "youtubeCanvasQuality",
                        title = stringResource(Res.string.youtube_canvas_quality),
                        description = stringResource(Res.string.youtube_canvas_quality_desc),
                        valueLabel = canvasQualityChoices.first { it.id == settings.youtubeCanvasQuality.name }.label,
                        choices = canvasQualityChoices,
                        selectedChoiceId = settings.youtubeCanvasQuality.name,
                    ) { settings.youtubeCanvasQuality = MusicVideoQuality.valueOf(it) }
                    choice(
                        id = "youtubeCanvasMode",
                        title = stringResource(Res.string.youtube_canvas_mode),
                        valueLabel = canvasModeChoices.first { it.id == settings.youtubeCanvasMode.name }.label,
                        choices = canvasModeChoices,
                        selectedChoiceId = settings.youtubeCanvasMode.name,
                        description = stringResource(Res.string.settings_canvas_playback_summary),
                    ) { settings.youtubeCanvasMode = YouTubeCanvasMode.valueOf(it) }
                }
            }
        }
    }

    if (SettingsPageId.MINI_PLAYER_STYLE in host.availablePages) {
        val miniPlayerTypeChoices =
            listOf(
                SettingsChoice(MiniPlayerType.EXPRESSIVE.name, stringResource(Res.string.player_type_expressive)),
                SettingsChoice(MiniPlayerType.MODERN.name, stringResource(Res.string.player_type_modern)),
                SettingsChoice(MiniPlayerType.VINTAGE.name, stringResource(Res.string.player_type_vintage)),
            )
        val miniPlayerBackgroundChoices =
            listOf(
                SettingsChoice("DEFAULT", stringResource(Res.string.themed)),
                SettingsChoice("BLURRED_ARTWORK", stringResource(Res.string.blurred_artwork)),
                SettingsChoice("GRADIENT", stringResource(Res.string.gradient)),
                SettingsChoice("SOLID_BLACK", stringResource(Res.string.solid_black)),
            )
        val selectedMiniPlayerBackground =
            settings.miniPlayerBackgroundStyle.takeIf { selected -> miniPlayerBackgroundChoices.any { it.id == selected } } ?: "DEFAULT"
        page(
            id = SettingsPageId.MINI_PLAYER_STYLE,
            title = stringResource(Res.string.appearance_mini_player),
            subtitle = stringResource(Res.string.settings_mini_player_overview),
            icon = MetrolistIcons.Outlined.PlayArrow,
            tone = SettingsTone.ROSE,
        ) {
            group("style", stringResource(Res.string.appearance_style)) {
                choice(
                    id = "miniPlayerType",
                    title = stringResource(Res.string.appearance_mini_player_type),
                    description = stringResource(Res.string.settings_player_layout_summary),
                    valueLabel = miniPlayerTypeChoices.first { it.id == settings.miniPlayerType.name }.label,
                    choices = miniPlayerTypeChoices,
                    selectedChoiceId = settings.miniPlayerType.name,
                ) { settings.miniPlayerType = MiniPlayerType.valueOf(it) }
                if (settings.miniPlayerType != MiniPlayerType.EXPRESSIVE) {
                    choice(
                        id = "miniPlayerBackground",
                        title = stringResource(Res.string.player_background_style),
                        valueLabel = miniPlayerBackgroundChoices.first { it.id == selectedMiniPlayerBackground }.label,
                        choices = miniPlayerBackgroundChoices,
                        selectedChoiceId = selectedMiniPlayerBackground,
                    ) { settings.miniPlayerBackgroundStyle = it }
                }
            }
            if (settings.miniPlayerType == MiniPlayerType.EXPRESSIVE) {
                group("expressiveControls", stringResource(Res.string.menu_controls)) {
                    switch(
                        id = "expressiveMiniPlayerCookieArtwork",
                        title = stringResource(Res.string.mini_player_cookie_artwork),
                        checked = settings.expressiveMiniPlayerCookieArtwork,
                    ) { settings.expressiveMiniPlayerCookieArtwork = it }
                    if (settings.expressiveMiniPlayerCookieArtwork) {
                        switch(
                            id = "expressiveMiniPlayerShapeMotion",
                            title = stringResource(Res.string.mini_player_shape_motion),
                            checked = settings.expressiveMiniPlayerShapeMotion,
                        ) { settings.expressiveMiniPlayerShapeMotion = it }
                    }
                    switch(
                        id = "showExpressiveMiniPlayerProgress",
                        title = stringResource(Res.string.mini_player_progress_overlay),
                        checked = settings.showExpressiveMiniPlayerProgress,
                        description = stringResource(Res.string.settings_mini_player_progress_summary),
                    ) { settings.showExpressiveMiniPlayerProgress = it }
                    switch(
                        id = "expressiveMiniPlayerArtworkPlayback",
                        title = stringResource(Res.string.mini_player_artwork_playback),
                        checked = settings.expressiveMiniPlayerArtworkPlayback,
                    ) { settings.expressiveMiniPlayerArtworkPlayback = it }
                    switch(
                        id = "showExpressiveMiniPlayerPreviousButton",
                        title = stringResource(Res.string.previous),
                        checked = settings.showExpressiveMiniPlayerPreviousButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPreviousButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerPlayPauseButton",
                        title = stringResource(Res.string.mini_player_play_pause_button),
                        checked = settings.showExpressiveMiniPlayerPlayPauseButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPlayPauseButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerNextButton",
                        title = stringResource(Res.string.next),
                        checked = settings.showExpressiveMiniPlayerNextButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerNextButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerPlaylistButton",
                        title = stringResource(Res.string.add_to_playlist),
                        checked = settings.showExpressiveMiniPlayerPlaylistButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPlaylistButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerSubscribeButton",
                        title = stringResource(Res.string.subscribe),
                        checked = settings.showExpressiveMiniPlayerSubscribeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerSubscribeButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerLikeButton",
                        title = stringResource(Res.string.action_like),
                        checked = settings.showExpressiveMiniPlayerLikeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerLikeButton = it }
                }
            }
            if (settings.miniPlayerType == MiniPlayerType.MODERN) {
                group("controls", stringResource(Res.string.menu_controls)) {
                    switch(
                        id = "showMiniPlayerPlaylistButton",
                        title = stringResource(Res.string.add_to_playlist),
                        checked = settings.showMiniPlayerPlaylistButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerPlaylistButton = it }
                    switch(
                        id = "showMiniPlayerLikeButton",
                        title = stringResource(Res.string.action_like),
                        checked = settings.showMiniPlayerLikeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerLikeButton = it }
                    switch(
                        id = "showMiniPlayerSubscribeButton",
                        title = stringResource(Res.string.subscribe),
                        checked = settings.showMiniPlayerSubscribeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerSubscribeButton = it }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupRegistryBuilder.videoPlaybackSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val musicVideoQualityChoices =
        MusicVideoQuality.entries.map { quality ->
            SettingsChoice(
                quality.name,
                if (quality == MusicVideoQuality.AUTO) {
                    stringResource(Res.string.music_video_quality_auto)
                } else {
                    stringResource(Res.string.music_video_quality_resolution, quality.name.drop(1))
                },
            )
        }
    switch(
        id = "musicVideoPlaybackEnabled",
        title = stringResource(Res.string.play_music_videos),
        description = stringResource(Res.string.play_music_videos_description),
        checked = settings.musicVideoPlaybackEnabled,
    ) { enabled ->
        settings.musicVideoPlaybackEnabled = enabled
        host.onSettingChanged(SettingsChangeEffect.VIDEO_PLAYBACK, enabled)
    }
    choice(
        id = "musicVideoQuality",
        title = stringResource(Res.string.music_video_quality),
        description = stringResource(Res.string.music_video_quality_desc),
        valueLabel = musicVideoQualityChoices.firstOrNull { it.id == settings.musicVideoQuality.name }?.label,
        choices = musicVideoQualityChoices,
        selectedChoiceId = settings.musicVideoQuality.name,
        enabled = settings.musicVideoPlaybackEnabled,
    ) { choiceId ->
        runCatching { MusicVideoQuality.valueOf(choiceId) }.getOrNull()?.let {
            settings.musicVideoQuality = it
        }
    }
}
