/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.refreshStoredPlaylist
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.ok
import com.metrolist.shared.generated.resources.sync_playlist
import com.metrolist.shared.model.isSyncablePlaylistId
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.ahu.ahuButtonShapes
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.ContainedLoadingIndicator
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.mp.KoinPlatform

/**
 * Sync button for the queue header. The queue only knows its source by title, so the playlist is the
 * single synced library playlist with that name; no match or several matches show nothing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AhuQueueSyncButton(
    queueTitle: String?,
    modifier: Modifier = Modifier,
) {
    val title = queueTitle?.trim()?.takeIf { it.isNotEmpty() } ?: return
    val database = remember { KoinPlatform.getKoin().get<MusicDatabase>() }
    val playlists by remember(database) { database.dao().allPlaylists() }.collectAsState(emptyList())
    val playlist =
        remember(playlists, title) {
            playlists
                .filter { !it.isLocal && it.name.equals(title, ignoreCase = true) && it.browseId?.isSyncablePlaylistId() == true }
                .singleOrNull()
        } ?: return
    val scope = rememberCoroutineScope()
    var syncing by remember(playlist.id) { mutableStateOf(false) }
    var failed by remember(playlist.id) { mutableStateOf(false) }
    val label = stringResource(Res.string.sync_playlist)
    PopupVisibility(failed) {
        AlertDialog(
            onDismissRequest = { failed = false },
            title = { Text(label) },
            text = { Text(stringResource(Res.string.error_occurred)) },
            confirmButton = {
                TextButton(onClick = { failed = false }, shapes = ahuButtonShapes()) {
                    Text(stringResource(Res.string.ok))
                }
            },
        )
    }
    FilledTonalIconButton(
        onClick = {
            if (!syncing) {
                syncing = true
                scope.launch {
                    try {
                        withContext(Dispatchers.Default) { database.refreshStoredPlaylist(GlobalYouTubeRepository.instance, playlist.id) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        failed = true
                    } finally {
                        syncing = false
                    }
                }
            }
        },
        enabled = !syncing,
        modifier = modifier.padding(end = 6.dp).size(48.dp),
    ) {
        if (syncing) {
            ContainedLoadingIndicator(Modifier.size(24.dp), label = label)
        } else {
            Icon(MetrolistIcons.Outlined.Sync, contentDescription = label, modifier = Modifier.size(22.dp))
        }
    }
}
