/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.settings

import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.legacy_comments
import com.metrolist.shared.generated.resources.legacy_comments_desc
import com.metrolist.shared.generated.resources.legacy_deviceconnect
import com.metrolist.shared.generated.resources.legacy_deviceconnect_desc
import com.metrolist.shared.generated.resources.legacy_discord
import com.metrolist.shared.generated.resources.legacy_discord_desc
import com.metrolist.shared.generated.resources.legacy_features
import com.metrolist.shared.generated.resources.legacy_features_overview
import com.metrolist.shared.generated.resources.legacy_imports
import com.metrolist.shared.generated.resources.legacy_imports_desc
import com.metrolist.shared.generated.resources.legacy_integrations
import com.metrolist.shared.generated.resources.legacy_listentogether
import com.metrolist.shared.generated.resources.legacy_listentogether_desc
import com.metrolist.shared.generated.resources.legacy_lyrics
import com.metrolist.shared.generated.resources.legacy_lyrics_desc
import com.metrolist.shared.generated.resources.legacy_more
import com.metrolist.shared.generated.resources.legacy_recognition
import com.metrolist.shared.generated.resources.legacy_recognition_desc
import com.metrolist.shared.generated.resources.legacy_scrobbling
import com.metrolist.shared.generated.resources.legacy_scrobbling_desc
import com.metrolist.shared.generated.resources.legacy_sponsorblock
import com.metrolist.shared.generated.resources.legacy_sponsorblock_desc
import com.metrolist.shared.generated.resources.show_advanced_features
import com.metrolist.shared.generated.resources.show_advanced_features_description
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.ahu.Legacy
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** Settings page that switches rarely used features on or off completely; see [Legacy]. */
@Composable
internal fun SettingsUiRegistryBuilder.registerLegacySettings() {
    val settings = Settings.shared
    page(
        id = SettingsPageId.LEGACY_FEATURES,
        title = stringResource(Res.string.legacy_features),
        subtitle = stringResource(Res.string.legacy_features_overview),
        icon = MetrolistIcons.Outlined.Api,
        tone = SettingsTone.GOLD,
    ) {
        group("legacyIntegrations", stringResource(Res.string.legacy_integrations)) {
            switch(
                id = "legacyListenTogether",
                title = stringResource(Res.string.legacy_listentogether),
                description = stringResource(Res.string.legacy_listentogether_desc),
                checked = settings.legacyListenTogether,
            ) {
                settings.legacyListenTogether = it
                if (it) settings.listenTogetherEnabled = true
                Legacy.sync()
            }
            switch(
                id = "legacyDeviceConnect",
                title = stringResource(Res.string.legacy_deviceconnect),
                description = stringResource(Res.string.legacy_deviceconnect_desc),
                checked = settings.legacyDeviceConnect,
            ) {
                settings.legacyDeviceConnect = it
                Legacy.sync()
            }
            switch(
                id = "legacyDiscord",
                title = stringResource(Res.string.legacy_discord),
                description = stringResource(Res.string.legacy_discord_desc),
                checked = settings.legacyDiscord,
            ) {
                settings.legacyDiscord = it
                Legacy.sync()
            }
            switch(
                id = "legacyScrobbling",
                title = stringResource(Res.string.legacy_scrobbling),
                description = stringResource(Res.string.legacy_scrobbling_desc),
                checked = settings.legacyScrobbling,
            ) {
                settings.legacyScrobbling = it
                if (it) settings.lastFmEnabled = true
                Legacy.sync()
            }
        }
        group("legacyMore", stringResource(Res.string.legacy_more)) {
            switch(
                id = "legacyImports",
                title = stringResource(Res.string.legacy_imports),
                description = stringResource(Res.string.legacy_imports_desc),
                checked = settings.legacyImports,
            ) { settings.legacyImports = it }
            switch(
                id = "legacyRecognition",
                title = stringResource(Res.string.legacy_recognition),
                description = stringResource(Res.string.legacy_recognition_desc),
                checked = settings.legacyRecognition,
            ) { settings.legacyRecognition = it }
            switch(
                id = "legacyLyrics",
                title = stringResource(Res.string.legacy_lyrics),
                description = stringResource(Res.string.legacy_lyrics_desc),
                checked = settings.legacyLyrics,
            ) { settings.legacyLyrics = it }
            switch(
                id = "legacyComments",
                title = stringResource(Res.string.legacy_comments),
                description = stringResource(Res.string.legacy_comments_desc),
                checked = settings.legacyComments,
            ) { settings.legacyComments = it }
            switch(
                id = "showAdvancedFeatures",
                title = stringResource(Res.string.show_advanced_features),
                description = stringResource(Res.string.show_advanced_features_description),
                checked = settings.showAdvancedFeatures,
            ) { settings.showAdvancedFeatures = it }
            switch(
                id = "legacySponsorBlock",
                title = stringResource(Res.string.legacy_sponsorblock),
                description = stringResource(Res.string.legacy_sponsorblock_desc),
                checked = settings.legacySponsorBlock,
            ) {
                settings.legacySponsorBlock = it
                Legacy.sync()
            }
        }
    }
}
