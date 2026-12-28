/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.RectangleShape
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
 * Sync button for a queue with a stable playlist source in the current account session.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AhuQueueSyncButton(
    source: PlaylistSyncKey?,
    modifier: Modifier = Modifier,
) {
    val session = AhuPlaylistSync.session()
    LaunchedEffect(session) { AhuPlaylistSync.invalidateSession() }
    val key = source?.takeIf { it.session == session } ?: return
    val database = remember { KoinPlatform.getKoin().get<MusicDatabase>() }
    val playlists by remember(database) { database.dao().allPlaylists() }.collectAsState(emptyList())
    val playlist =
        remember(playlists, key) {
            playlists
                .filter {
                    !it.isLocal && it.browseId?.isSyncablePlaylistId() == true &&
                        (it.id == key.playlistId || it.browseId.removePrefix("VL") == key.playlistId)
                }.singleOrNull()
        }
    val scope = rememberCoroutineScope()
    val states by AhuPlaylistSync.states.collectAsState()
    val state = states[key]
    if (playlist == null && state == null) return
    var syncing by remember(key) { mutableStateOf(false) }
    var failed by remember(key) { mutableStateOf(false) }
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
    // Copy shown while the account is asked: grey and not operable; refreshing: turning; current: accent colour.
    val busy = syncing || state == PlaylistSyncState.SYNCING
    val fromCopy = state == PlaylistSyncState.CACHED
    FilledTonalIconButton(
        onClick = {
            val target = playlist ?: return@FilledTonalIconButton
            if (!busy && !fromCopy && key.session == AhuPlaylistSync.session()) {
                syncing = true
                AhuPlaylistSync.set(key, syncing = true)
                scope.launch {
                    if (key.session != AhuPlaylistSync.session()) return@launch
                    try {
                        withContext(Dispatchers.Default) { database.refreshStoredPlaylist(GlobalYouTubeRepository.instance, target.id) }
                        AhuPlaylistSync.set(key, synced = true)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        if (key.session != AhuPlaylistSync.session()) return@launch
                        failed = true
                        AhuPlaylistSync.set(key, failed = true)
                    } finally {
                        syncing = false
                    }
                }
            }
        },
        enabled = !busy && !fromCopy && playlist != null,
        shape = if (Ahu.carbon) RectangleShape else IconButtonDefaults.filledShape,
        colors = ahuHeaderButtonColors(),
        modifier = modifier.padding(end = 6.dp).size(48.dp),
    ) {
        val spin = rememberInfiniteTransition(label = "sync")
        val angle by spin.animateFloat(0f, 360f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "angle")
        val tint =
            when {
                state == PlaylistSyncState.SYNCED -> MaterialTheme.colorScheme.primary
                state == PlaylistSyncState.FAILED -> MaterialTheme.colorScheme.error
                fromCopy -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                else -> LocalContentColor.current
            }
        Icon(
            MetrolistIcons.Outlined.Sync,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp).then(if (busy) Modifier.rotate(angle) else Modifier),
        )
    }
}
