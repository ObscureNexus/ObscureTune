/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.block_artist
import com.metrolist.shared.generated.resources.delete_downloaded_episodes
import com.metrolist.shared.generated.resources.delete_playlist
import com.metrolist.shared.generated.resources.remove
import com.metrolist.shared.generated.resources.remove_all_downloads
import com.metrolist.shared.generated.resources.remove_download
import com.metrolist.shared.generated.resources.remove_from_library
import com.metrolist.shared.generated.resources.remove_from_playlist
import com.metrolist.shared.generated.resources.remove_from_queue
import com.metrolist.shared.generated.resources.remove_from_saved_podcasts
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.generated.resources.unsubscribe
import com.metrolist.shared.ui.components.PlayerMenuAction
import org.jetbrains.compose.resources.stringResource

/** Titles of actions that remove or delete something; the menus show them last, in the error colour. */
@Composable
private fun destructiveTitles(): Set<String> {
    val titles =
        listOf(
            stringResource(Res.string.remove),
            stringResource(Res.string.remove_from_library),
            stringResource(Res.string.remove_from_playlist),
            stringResource(Res.string.remove_from_queue),
            stringResource(Res.string.remove_from_saved_podcasts),
            stringResource(Res.string.remove_download),
            stringResource(Res.string.remove_all_downloads),
            stringResource(Res.string.delete_downloaded_episodes),
            stringResource(Res.string.delete_playlist),
            stringResource(Res.string.unsubscribe),
            stringResource(Res.string.unlike),
            stringResource(Res.string.block_artist),
        )
    return remember(titles) { titles.toSet() }
}

/** Carbon menu rule: destructive actions are last and red. Outside the AHU profile nothing changes. */
@Composable
fun PlayerMenuAction.isDestructive(): Boolean = Ahu.active && title in destructiveTitles()

@Composable
fun destructiveColor(): Color = if (Ahu.carbonLight) Color(0xFFDA1E28) else Color(0xFFFA4D56)

/** Moves destructive actions out of their groups into one final group. */
@Composable
fun List<List<PlayerMenuAction>>.ahuOrdered(): List<List<PlayerMenuAction>> {
    if (!Ahu.active) return this
    val titles = destructiveTitles()
    val (danger, rest) = flatten().partition { it.title in titles }
    if (danger.isEmpty()) return this
    val kept = map { group -> group.filter { it.title !in titles } }.filter { it.isNotEmpty() }
    return kept + listOf(danger)
}

@Composable
fun menuTextColor(destructive: Boolean): Color = if (destructive) destructiveColor() else MaterialTheme.colorScheme.onSurface
