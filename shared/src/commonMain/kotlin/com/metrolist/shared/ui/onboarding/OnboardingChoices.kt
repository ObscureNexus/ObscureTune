package com.metrolist.shared.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.appearance_auto_playlists
import com.metrolist.shared.generated.resources.appearance_show_cached_playlist
import com.metrolist.shared.generated.resources.appearance_show_downloaded_playlist
import com.metrolist.shared.generated.resources.appearance_show_liked_playlist
import com.metrolist.shared.generated.resources.appearance_show_top_playlist
import com.metrolist.shared.generated.resources.appearance_show_uploaded_playlist
import com.metrolist.shared.generated.resources.comment_writing
import com.metrolist.shared.generated.resources.comment_writing_desc
import com.metrolist.shared.generated.resources.comment_writing_warning
import com.metrolist.shared.generated.resources.continue_action
import com.metrolist.shared.generated.resources.list_density
import com.metrolist.shared.generated.resources.list_density_compact
import com.metrolist.shared.generated.resources.list_density_roomy
import com.metrolist.shared.generated.resources.list_density_standard
import com.metrolist.shared.generated.resources.onboarding_look_example_artist
import com.metrolist.shared.generated.resources.onboarding_look_example_duration
import com.metrolist.shared.generated.resources.onboarding_look_example_title
import com.metrolist.shared.generated.resources.settings_home_sections
import com.metrolist.shared.generated.resources.show_list_artwork
import com.metrolist.shared.settings.ListDensity
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.ExpressiveSwitch
import com.metrolist.shared.ui.components.SwitchRowWithHelp
import com.metrolist.shared.ui.screens.homeContentText
import com.metrolist.shared.ui.settings.SettingsConfirmDialog
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val ROW_ROOMY_DP = 64
private const val ROW_STANDARD_DP = 56
private const val ROW_COMPACT_DP = 48

/** First-run choice of the start page: the automatic playlists and the fixed sections of the start page. */
@Composable
fun OnboardingStartPageChoices() {
    val settings = Settings.shared
    val text = homeContentText()
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(stringResource(Res.string.appearance_auto_playlists))
        StoredSwitch(stringResource(Res.string.appearance_show_liked_playlist), settings.showLikedPlaylist) {
            settings.showLikedPlaylist =
                it
        }
        StoredSwitch(stringResource(Res.string.appearance_show_downloaded_playlist), settings.showDownloadedPlaylist) {
            settings.showDownloadedPlaylist = it
        }
        StoredSwitch(stringResource(Res.string.appearance_show_top_playlist), settings.showTopPlaylist) { settings.showTopPlaylist = it }
        StoredSwitch(stringResource(Res.string.appearance_show_uploaded_playlist), settings.showUploadedPlaylist) {
            settings.showUploadedPlaylist = it
        }
        StoredSwitch(stringResource(Res.string.appearance_show_cached_playlist), settings.showCachedPlaylist) {
            settings.showCachedPlaylist =
                it
        }
        SectionLabel(stringResource(Res.string.settings_home_sections))
        listOf(
            "speed_dial" to text.speedDial,
            "keep_listening" to text.keepListening,
            "quick_picks" to text.quickPicks,
            "forgotten_favorites" to text.forgottenFavorites,
            "new_releases" to text.newReleases,
            "trending" to text.charts,
            "album_charts" to text.albumCharts,
            "community_playlists" to text.editorialPlaylists,
            "recap_playlists" to text.recapPlaylists,
            "podcasts" to text.podcastsForYou,
            "moods" to text.moodsAndGenres,
        ).forEach { (key, title) ->
            StoredSwitch(title, settings.shouldShowHomeSection(key, title)) { settings.toggleHomeSectionVisibility(key, it) }
        }
    }
}

/** First-run choice of writing comments, offered next to the sign-in; turning it on shows the same warning as the setting. */
@Composable
fun OnboardingCommentWritingChoice() {
    val settings = Settings.shared
    var enabled by remember { mutableStateOf(settings.commentWriting) }
    var confirming by remember { mutableStateOf(false) }
    SwitchRowWithHelp(
        title = stringResource(Res.string.comment_writing),
        checked = enabled,
        onCheckedChange = {
            if (it) {
                confirming = true
            } else {
                enabled = false
                settings.commentWriting = false
            }
        },
        help = stringResource(Res.string.comment_writing_desc),
    )
    if (confirming) {
        SettingsConfirmDialog(
            title = stringResource(Res.string.comment_writing),
            message = stringResource(Res.string.comment_writing_warning),
            confirmLabel = stringResource(Res.string.continue_action),
            onConfirm = {
                enabled = true
                settings.commentWriting = true
            },
            onDismiss = { confirming = false },
        )
    }
}

/** First-run choice of the row height and of the cover images in lists, with an example row for each height. */
@Composable
fun OnboardingListLookChoices() {
    val settings = Settings.shared
    var density by remember { mutableStateOf(settings.listDensity) }
    var covers by remember { mutableStateOf(settings.showListArtwork) }
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(Res.string.list_density))
        ListDensity.entries.forEach { option ->
            val selected = option == density
            val height =
                when (option) {
                    ListDensity.ROOMY -> ROW_ROOMY_DP
                    ListDensity.STANDARD -> ROW_STANDARD_DP
                    ListDensity.COMPACT -> ROW_COMPACT_DP
                }
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ).selectable(selected = selected, role = Role.RadioButton, onClick = {
                        density = option
                        settings.listDensity = option
                    }),
            ) {
                Text(
                    stringResource(densityLabel(option)),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, end = 12.dp),
                )
                ExampleRow(height = height, covers = covers)
                ExampleRow(height = height, covers = covers)
            }
        }
        SwitchRow(stringResource(Res.string.show_list_artwork), covers) {
            covers = it
            settings.showListArtwork = it
        }
    }
}

private fun densityLabel(density: ListDensity): StringResource =
    when (density) {
        ListDensity.ROOMY -> Res.string.list_density_roomy
        ListDensity.STANDARD -> Res.string.list_density_standard
        ListDensity.COMPACT -> Res.string.list_density_compact
    }

@Composable
private fun ExampleRow(
    height: Int,
    covers: Boolean,
) {
    Row(
        Modifier.fillMaxWidth().height(height.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (covers) {
            Surface(
                shape = RectangleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size((height - 16).dp),
            ) {}
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.onboarding_look_example_title), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            Text(
                stringResource(Res.string.onboarding_look_example_artist),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(
            stringResource(Res.string.onboarding_look_example_duration),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StoredSwitch(
    title: String,
    initial: Boolean,
    write: (Boolean) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    SwitchRow(title, value) {
        value = it
        write(it)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Box { ExpressiveSwitch(checked = checked, onCheckedChange = null) }
    }
}
