package com.metrolist.shared.ui.settings

import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_group_network
import com.metrolist.shared.generated.resources.ahu_keys_desc
import com.metrolist.shared.generated.resources.ahu_keys_title
import com.metrolist.shared.generated.resources.ahu_player_buttons
import com.metrolist.shared.generated.resources.ahu_player_buttons_desc
import com.metrolist.shared.generated.resources.ahu_player_tabs
import com.metrolist.shared.generated.resources.audio_quality
import com.metrolist.shared.generated.resources.crossfade
import com.metrolist.shared.generated.resources.downloads
import com.metrolist.shared.generated.resources.driving_group
import com.metrolist.shared.generated.resources.general
import com.metrolist.shared.generated.resources.music_effects
import com.metrolist.shared.generated.resources.playback_group_behaviour
import com.metrolist.shared.generated.resources.playback_group_speed
import com.metrolist.shared.generated.resources.privacy_statement_title
import com.metrolist.shared.generated.resources.queue
import com.metrolist.shared.generated.resources.settings_cast_title
import com.metrolist.shared.generated.resources.settings_data_description
import com.metrolist.shared.generated.resources.settings_data_title
import com.metrolist.shared.generated.resources.settings_display_description
import com.metrolist.shared.generated.resources.settings_display_title
import com.metrolist.shared.generated.resources.settings_driving_description
import com.metrolist.shared.generated.resources.settings_driving_title
import com.metrolist.shared.generated.resources.settings_playback
import com.metrolist.shared.generated.resources.settings_playback_description
import com.metrolist.shared.generated.resources.settings_sound
import com.metrolist.shared.generated.resources.settings_ytm_description
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.generated.resources.youtube_music
import com.metrolist.shared.ui.ahu.AhuKeyBindingsEditor
import com.metrolist.shared.ui.ahu.AhuPlayerButtonsEditor
import com.metrolist.shared.ui.ahu.AhuPlayerTabsEditor
import com.metrolist.shared.ui.ahu.AhuPrivacyStatement
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** The order of the rows on the settings start page; pages that are not registered are left out. */
private val ROOT_ORDER =
    listOf(
        SettingsPageId.APPEARANCE,
        SettingsPageId.DRIVING,
        SettingsPageId.PLAYER,
        SettingsPageId.CONTENT,
        SettingsPageId.LYRICS,
        SettingsPageId.PRIVACY,
        SettingsPageId.LEGACY_FEATURES,
        SettingsPageId.ANDROID_AUTO,
        SettingsPageId.UPDATES,
        SettingsPageId.SUPPORTED_LINKS,
        SettingsPageId.ABOUT,
        SettingsPageId.DEVTOOLS,
    )

/** Options that belong to the car page, wherever the original registration put them. */
private val DRIVING_ITEM_IDS =
    setOf(
        "offlineMode",
        "ahuGestureMode",
        "autoResumeOnStart",
        "startVolumePercent",
        "pauseForPrompts",
        "pauseOnMute",
        "resumeOnBluetoothConnect",
        "keepScreenOnMode",
        "bufferAhead",
    )

/** The groups of the playback page, in order, with the options each one holds; options not listed here stay in a general group at the end. */
private val PLAYBACK_GROUPS =
    listOf(
        "quality" to listOf("audioQuality", "audioQualityMobile", "downloadAudioQuality"),
        "video" to listOf("musicVideoPlaybackEnabled", "musicVideoQuality"),
        "behaviour" to
            listOf(
                "seekDuration",
                "seekExtraSeconds",
                "skipSilence",
                "skipSilenceInstant",
                "autoSkipOnError",
                "keepPausedOnSongChange",
                "playOverOtherAudio",
                "stopOnTaskClear",
                "sponsorBlockEnabled",
            ),
        "speed" to listOf("playbackSpeed", "playbackPitch", "varispeed", "audioTrackPlaybackParams"),
        "sound" to listOf("audioNormalization", "loudnessLevel", "equalizer"),
        "effects" to listOf("compressorLevel", "warmthLevel", "lofiEffect", "reverbPreset"),
        "crossfade" to listOf("crossfadeEnabled", "crossfadeDuration", "crossfadeGapless"),
        "queue" to
            listOf(
                "playNextInOrder",
                "legacyShuffle",
                "spreadShuffle",
                "persistentShuffle",
                "rememberShuffleRepeat",
                "persistentQueue",
                "promptContinuePlayback",
                "preventDuplicates",
                "autoLoadMore",
                "classicRecommendations",
            ),
        "cast" to listOf("castEnabled", "castVolumeStep"),
    )

/** Download and sync options of the playback page; the data page shows them as one group. */
private val DOWNLOAD_ITEM_IDS = listOf("downloadWifiOnly", "autoDownloadOnLike", "autoDownloadSavedCollections", "prefetchPlaylists")

/** Network options of the playback page; the data page shows them as one group. */
private val NETWORK_ITEM_IDS = listOf("preferIpv4")

/**
 * Reduces the settings to a short list of pages without section headings and to two levels, page and group:
 * Display, Car, Playback, YouTube Music, Data and the additional features. The groups that the original app
 * tucked away on a "more settings" subpage stay on their page; account, blocklists and storage are folded in.
 */
@Composable
internal fun organizeSettingsRegistry(registry: SettingsUiRegistry): SettingsUiRegistry {
    val drivingGroupTitle = stringResource(Res.string.driving_group)
    val displayTitle = stringResource(Res.string.settings_display_title)
    val displaySubtitle = stringResource(Res.string.settings_display_description)
    val drivingTitle = stringResource(Res.string.settings_driving_title)
    val keysTitle = stringResource(Res.string.ahu_keys_title)
    val keysDescription = stringResource(Res.string.ahu_keys_desc)
    val playerButtonsTitle = stringResource(Res.string.ahu_player_buttons)
    val playerButtonsDescription = stringResource(Res.string.ahu_player_buttons_desc)
    val playerTabsTitle = stringResource(Res.string.ahu_player_tabs)
    val drivingSubtitle = stringResource(Res.string.settings_driving_description)
    val playbackTitle = stringResource(Res.string.settings_playback)
    val playbackSubtitle = stringResource(Res.string.settings_playback_description)
    val contentTitle = stringResource(Res.string.youtube_music)
    val contentSubtitle = stringResource(Res.string.settings_ytm_description)
    val dataTitle = stringResource(Res.string.settings_data_title)
    val dataSubtitle = stringResource(Res.string.settings_data_description)
    val privacyStatementTitle = stringResource(Res.string.privacy_statement_title)
    val downloadsTitle = stringResource(Res.string.downloads)
    val networkTitle = stringResource(Res.string.ahu_group_network)
    val playbackGroupTitles =
        mapOf(
            "quality" to stringResource(Res.string.audio_quality),
            "video" to stringResource(Res.string.video),
            "behaviour" to stringResource(Res.string.playback_group_behaviour),
            "speed" to stringResource(Res.string.playback_group_speed),
            "sound" to stringResource(Res.string.settings_sound),
            "effects" to stringResource(Res.string.music_effects),
            "crossfade" to stringResource(Res.string.crossfade),
            "queue" to stringResource(Res.string.queue),
            "cast" to stringResource(Res.string.settings_cast_title),
        )
    val generalTitle = stringResource(Res.string.general)

    val pages = registry.pages.associateBy { it.id }.toMutableMap()

    // Car page: the driving options of the playback page and the night and screen group of the appearance page.
    val takenItems = mutableListOf<SettingsItemRegistration>()
    val downloadItems = mutableListOf<SettingsItemRegistration>()
    val networkItems = mutableListOf<SettingsItemRegistration>()
    listOf(SettingsPageId.PLAYER).forEach { id ->
        val page = pages[id] ?: return@forEach
        pages[id] =
            page.copy(
                groups =
                    page.groups.mapNotNull { group ->
                        val (taken, kept) = group.items.partition { it.id in DRIVING_ITEM_IDS }
                        val (downloads, rest) = kept.partition { it.id in DOWNLOAD_ITEM_IDS }
                        val (network, left) = rest.partition { it.id in NETWORK_ITEM_IDS }
                        takenItems += taken
                        downloadItems += downloads.sortedBy { DOWNLOAD_ITEM_IDS.indexOf(it.id) }
                        networkItems += network
                        group.takeIf { left.isNotEmpty() }?.copy(items = left)
                    },
            )
    }
    val order = DRIVING_ITEM_IDS.toList()
    val drivingItems = takenItems.sortedBy { order.indexOf(it.id) }
    val nightGroups = pages[SettingsPageId.APPEARANCE]?.groups.orEmpty().filter { it.id == "nightAndScreen" }
    pages[SettingsPageId.APPEARANCE]?.let { page ->
        pages[page.id] = page.copy(groups = page.groups.filterNot { it.id == "nightAndScreen" })
    }
    val reference = pages[SettingsPageId.PLAYER] ?: pages[SettingsPageId.APPEARANCE]
    if (reference != null && (drivingItems.isNotEmpty() || nightGroups.isNotEmpty())) {
        pages[SettingsPageId.DRIVING] =
            SettingsPageRegistration(
                id = SettingsPageId.DRIVING,
                title = drivingTitle,
                subtitle = drivingSubtitle,
                icon = MetrolistIcons.Outlined.DirectionsCar,
                tone = SettingsTone.ORANGE,
                groups =
                    listOfNotNull(
                        SettingsGroupRegistration("driving", drivingGroupTitle, items = drivingItems).takeIf { drivingItems.isNotEmpty() },
                    ) + nightGroups +
                        SettingsGroupRegistration(
                            "keys",
                            keysTitle,
                            description = keysDescription,
                            items =
                                listOf(
                                    SettingsItemRegistration(
                                        id = "keyBindings",
                                        title = keysTitle,
                                        control = SettingsControl.CUSTOM,
                                        customContent = { AhuKeyBindingsEditor() },
                                    ),
                                ),
                        ),
            )
    }

    // YouTube Music page: the account on top, the hidden and blocked lists at the end.
    val accountGroups = pages.remove(SettingsPageId.ACCOUNT)?.groups.orEmpty()
    val blocklists = pages[SettingsPageId.PRIVACY]?.groups.orEmpty().filter { it.id == "blocklists" }
    pages[SettingsPageId.PRIVACY]?.let { page -> pages[page.id] = page.copy(groups = page.groups.filterNot { it.id == "blocklists" }) }
    pages[SettingsPageId.CONTENT]?.let { page ->
        pages[page.id] = page.copy(title = contentTitle, subtitle = contentSubtitle, groups = accountGroups + page.groups + blocklists)
    }

    // Data page: history and diagnostics, with the storage and backup pages one tap away.
    val dataNavigation =
        listOf(SettingsPageId.STORAGE, SettingsPageId.BACKUP_RESTORE).mapNotNull { id ->
            pages[id]?.let { target ->
                SettingsItemRegistration(
                    id = "data:$id",
                    title = target.title,
                    description = target.subtitle,
                    control = SettingsControl.NAVIGATION,
                    destination = id,
                )
            }
        }
    pages[SettingsPageId.PRIVACY]?.let { page ->
        val storage = SettingsGroupRegistration("storageData", dataTitle, items = dataNavigation).takeIf { dataNavigation.isNotEmpty() }
        val statement =
            SettingsGroupRegistration(
                "privacyStatement",
                privacyStatementTitle,
                items =
                    listOf(
                        SettingsItemRegistration(
                            id = "privacyStatement",
                            title = privacyStatementTitle,
                            control = SettingsControl.CUSTOM,
                            customContent = { AhuPrivacyStatement() },
                        ),
                    ),
            )
        val downloads = SettingsGroupRegistration("downloads", downloadsTitle, items = downloadItems).takeIf { downloadItems.isNotEmpty() }
        val network = SettingsGroupRegistration("network", networkTitle, items = networkItems).takeIf { networkItems.isNotEmpty() }
        pages[page.id] =
            page.copy(
                title = dataTitle,
                subtitle = dataSubtitle,
                groups =
                    listOfNotNull(storage, downloads, network) + page.groups + statement,
            )
    }

    pages[SettingsPageId.APPEARANCE]?.let {
        val buttons =
            SettingsGroupRegistration(
                "playerButtons",
                playerButtonsTitle,
                description = playerButtonsDescription,
                items =
                    listOf(
                        SettingsItemRegistration(
                            id = "playerButtons",
                            title = playerButtonsTitle,
                            control = SettingsControl.CUSTOM,
                            customContent = { AhuPlayerButtonsEditor() },
                        ),
                    ),
            )
        val tabs =
            SettingsGroupRegistration(
                "playerTabs",
                playerTabsTitle,
                items =
                    listOf(
                        SettingsItemRegistration(
                            id = "playerTabs",
                            title = playerTabsTitle,
                            control = SettingsControl.CUSTOM,
                            customContent = { AhuPlayerTabsEditor() },
                        ),
                    ),
            )
        // The buttons come right before the navigation tabs, not at the very end of the page.
        val tabsAt = it.groups.indexOfFirst { group -> group.id == "tabs" }
        val groups = if (tabsAt >= 0) it.groups.take(tabsAt) + buttons + tabs + it.groups.drop(tabsAt) else it.groups + buttons + tabs
        pages[it.id] = it.copy(title = displayTitle, subtitle = displaySubtitle, groups = groups)
    }
    pages[SettingsPageId.PLAYER]?.let { page ->
        val items = page.groups.flatMap { it.items }
        val grouped =
            PLAYBACK_GROUPS.mapNotNull { (id, ids) ->
                val members = ids.mapNotNull { itemId -> items.firstOrNull { it.id == itemId } }
                SettingsGroupRegistration(id, playbackGroupTitles.getValue(id), items = members).takeIf { members.isNotEmpty() }
            }
        val placed = PLAYBACK_GROUPS.flatMap { it.second }.toSet()
        val others = items.filter { it.id !in placed }
        val groups =
            grouped + listOfNotNull(SettingsGroupRegistration("general", generalTitle, items = others).takeIf { others.isNotEmpty() })
        pages[page.id] = page.copy(title = playbackTitle, subtitle = playbackSubtitle, groups = groups)
    }

    // Storage and backup are reached through the data page; they no longer stand on the start page.
    val rootPages = ROOT_ORDER.filter { it in pages }
    val sorted =
        pages.values.sortedBy { page -> rootPages.indexOf(page.id).takeIf { it >= 0 } ?: Int.MAX_VALUE }
    return SettingsUiRegistry(sorted, listOf(SettingsRootGroupRegistration("", rootPages)))
}
