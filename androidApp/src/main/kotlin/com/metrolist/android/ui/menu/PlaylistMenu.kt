package com.metrolist.android.ui.menu

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.metrolist.android.LocalPlaylistMerger
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.home_load_item_failed
import com.metrolist.shared.generated.resources.merge_into_playlist
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.localizedBuiltinPlaylist
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.MediaDownloadState
import com.metrolist.shared.ui.menu.MediaMenuSheetContent
import com.metrolist.shared.ui.menu.loadMediaItemSongs
import com.metrolist.shared.ui.menu.playlistMediaMenuModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlaylistMenu(
    playlist: PlaylistItem,
    onDismiss: () -> Unit,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    onPlay: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null,
    onPlayNext: (() -> Unit)? = null,
    onAddToQueue: (() -> Unit)? = null,
    onRename: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onHideFromLibrary: (() -> Unit)? = null,
    onExport: (() -> Unit)? = null,
    fallbackIcon: ImageVector? = null,
    loadSongs: suspend () -> List<SongItem> = { loadMediaItemSongs(playlist) },
    showSpeedDialAction: Boolean = true,
    hideFromLibraryLabel: String? = null,
) {
    val playlist = localizedBuiltinPlaylist(playlist)
    var loadingMergeSongs by remember(playlist.id) { mutableStateOf(false) }
    val mergePlaylists = LocalPlaylistMerger.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val mergeLabel = stringResource(Res.string.merge_into_playlist)
    val download = rememberMediaDownloadAction(playlist, onDismiss, onDownload, loadSongs)
    val pin = rememberSpeedDialToggle(playlist)
    val model =
        playlistMediaMenuModel(
            playlist = playlist,
            isFavorite = isFavorite,
            onFavorite = onFavorite,
            onDismiss = { if (!loadingMergeSongs && !download.isConfirming()) onDismiss() },
            fallbackIcon = fallbackIcon,
            isPinned = pin.isPinned,
            showPinAction = showSpeedDialAction,
            downloadState = if (download.isDownloaded) MediaDownloadState.DOWNLOADED else MediaDownloadState.NOT_DOWNLOADED,
            onPlay = onPlay,
            onShuffle = onShuffle,
            onShare = onShare.takeUnless { playlist.isLocal || playlist.id.startsWith("auto:") },
            onPlayNext = onPlayNext,
            onAddToQueue = onAddToQueue,
            onTogglePin = pin.toggle,
            onDownload = download.invoke,
            onHideFromLibrary = onHideFromLibrary,
            hideFromLibraryLabel = hideFromLibraryLabel,
            onExport = onExport,
            onRename = onRename,
            onDelete = onDelete,
            additionalActions =
                listOf(
                    PlayerMenuAction(
                        icon = MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                        title = mergeLabel,
                        isLoading = loadingMergeSongs,
                        onClick = {
                            loadingMergeSongs = true
                            scope.launch {
                                try {
                                    val songs =
                                        try {
                                            loadSongs().distinctBy { it.id }
                                        } catch (error: CancellationException) {
                                            throw error
                                        } catch (_: Exception) {
                                            emptyList()
                                        }
                                    if (songs.isEmpty()) {
                                        Toast
                                            .makeText(
                                                context,
                                                getString(Res.string.home_load_item_failed, playlist.title),
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                    } else {
                                        mergePlaylists(songs)
                                        onDismiss()
                                    }
                                } finally {
                                    loadingMergeSongs = false
                                }
                            }
                        },
                    ),
                ),
        )
    MediaMenuBottomSheet(model = model, onDismissRequest = onDismiss, canDismiss = { !loadingMergeSongs && !download.isConfirming() }) {
        MediaMenuSheetContent(model)
    }
    download.confirmationDialog(onDismiss)
}
