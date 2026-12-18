/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.block_artist
import com.metrolist.shared.generated.resources.delete_downloaded_episodes
import com.metrolist.shared.generated.resources.delete_playlist
import com.metrolist.shared.generated.resources.details
import com.metrolist.shared.generated.resources.refetch
import com.metrolist.shared.generated.resources.remove
import com.metrolist.shared.generated.resources.remove_all_downloads
import com.metrolist.shared.generated.resources.remove_download
import com.metrolist.shared.generated.resources.remove_from_library
import com.metrolist.shared.generated.resources.remove_from_playlist
import com.metrolist.shared.generated.resources.remove_from_queue
import com.metrolist.shared.generated.resources.remove_from_saved_podcasts
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.song_details
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.generated.resources.unsubscribe
import com.metrolist.shared.ui.components.PlayerMenuAction
import org.jetbrains.compose.resources.stringResource

/** Titles of actions that remove or delete something; the menus show them in the error colour. */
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

/** Titles of the actions used least; the menus show them last. */
@Composable
private fun rareTitles(): Set<String> {
    val titles =
        listOf(
            stringResource(Res.string.details),
            stringResource(Res.string.song_details),
            stringResource(Res.string.refetch),
            stringResource(Res.string.share),
        )
    return remember(titles) { titles.toSet() }
}

/** Titles of actions that remove or delete an entry; the menus show them first. */
@Composable
private fun removalTitles(): Set<String> {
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
        )
    return remember(titles) { titles.toSet() }
}

/** Carbon menu order: removals first, the regular actions next, rarely used ones last. Outside the AHU profile nothing changes. */
@Composable
fun List<List<PlayerMenuAction>>.ahuOrdered(): List<List<PlayerMenuAction>> {
    if (!Ahu.active) return this
    val removals = removalTitles()
    val rare = rareTitles()
    val first = flatten().filter { it.title in removals }
    val last = flatten().filter { it.title in rare && it.title !in removals }
    if (first.isEmpty() && last.isEmpty()) return this
    val kept =
        map { group -> group.filter { it.title !in removals && it.title !in rare } }
            .filter { it.isNotEmpty() }
    return listOf(first, *kept.toTypedArray(), last).filter { it.isNotEmpty() }
}

/** Thin line between two action groups in the Carbon menus. */
@Composable
fun AhuMenuGroupDivider() {
    if (Ahu.carbon) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
