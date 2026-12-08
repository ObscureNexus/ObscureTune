package com.metrolist.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.delete
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.move_down
import com.metrolist.shared.generated.resources.move_up
import com.metrolist.shared.generated.resources.playlist_folder_create
import com.metrolist.shared.generated.resources.playlist_folder_delete_question
import com.metrolist.shared.generated.resources.playlist_folder_done
import com.metrolist.shared.generated.resources.playlist_folder_empty
import com.metrolist.shared.generated.resources.playlist_folder_manage
import com.metrolist.shared.generated.resources.playlist_folder_name
import com.metrolist.shared.generated.resources.playlist_folder_no_playlists
import com.metrolist.shared.generated.resources.playlist_folder_play_all
import com.metrolist.shared.generated.resources.playlist_folder_unavailable
import com.metrolist.shared.generated.resources.playlist_reorder
import com.metrolist.shared.generated.resources.rename
import com.metrolist.shared.generated.resources.save
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.settings.PlaylistFolder
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.groupedMenuItemShapes
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.DragGestureDetector
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun PlaylistFolderNameDialog(
    initialName: String = "",
    creating: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (creating) Res.string.playlist_folder_create else Res.string.rename)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(Res.string.playlist_folder_name)) },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim()) }, enabled = name.isNotBlank()) { Text(stringResource(Res.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}

@Composable
internal fun PlaylistFolderDialog(
    folder: PlaylistFolder,
    playlists: List<PlaylistItem>,
    busy: Boolean,
    onDismiss: () -> Unit,
    onUpdate: (PlaylistFolder) -> Unit,
    onDelete: () -> Unit,
    onOpenPlaylist: (PlaylistItem) -> Unit,
    onPlay: (Boolean) -> Unit,
) {
    var choosing by rememberSaveable(folder.id) { mutableStateOf(false) }
    var editingName by rememberSaveable(folder.id) { mutableStateOf(false) }
    var confirmDelete by rememberSaveable(folder.id) { mutableStateOf(false) }
    val playlistMap = playlists.associateBy { it.id.removePrefix("VL") }
    val members = folder.playlistIds.mapNotNull { playlistMap[it.removePrefix("VL")] }
    val listState = rememberLazyListState()

    fun move(
        from: String,
        to: String,
    ) {
        val ids = folder.playlistIds.toMutableList()
        val fromIndex = ids.indexOf(from)
        val toIndex = ids.indexOf(to)
        if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return
        ids.add(toIndex, ids.removeAt(fromIndex))
        onUpdate(folder.copy(playlistIds = ids))
    }

    val reorderState = rememberReorderableLazyListState(listState) { from, to -> move(from.key as String, to.key as String) }
    val moveUpText = stringResource(Res.string.move_up)
    val moveDownText = stringResource(Res.string.move_down)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.9f), shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(MetrolistIcons.Folder, contentDescription = null)
                    Text(
                        folder.name,
                        Modifier.weight(1f).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    FolderActionsMenu(
                        actions =
                            listOf(
                                FolderAction(stringResource(Res.string.rename), !busy) { editingName = true },
                                FolderAction(stringResource(Res.string.playlist_folder_manage), !busy) { choosing = true },
                                FolderAction(stringResource(Res.string.delete), !busy) { confirmDelete = true },
                            ),
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(Res.string.close)) }
                }
                Row {
                    IconButton(onClick = { onPlay(false) }, enabled = members.isNotEmpty() && !busy) {
                        Icon(MetrolistIcons.Outlined.PlayArrow, contentDescription = stringResource(Res.string.playlist_folder_play_all))
                    }
                    IconButton(onClick = { onPlay(true) }, enabled = members.isNotEmpty() && !busy) {
                        Icon(MetrolistIcons.Outlined.Shuffle, contentDescription = stringResource(Res.string.shuffle))
                    }
                    if (choosing) {
                        TextButton(onClick = { choosing = false }) { Text(stringResource(Res.string.playlist_folder_done)) }
                    } else if (members.isEmpty()) {
                        TextButton(
                            onClick = { choosing = true },
                            enabled = !busy,
                        ) { Text(stringResource(Res.string.playlist_folder_manage)) }
                    }
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (folder.playlistIds.size > members.size) Text(stringResource(Res.string.playlist_folder_unavailable))
                if (choosing && playlists.isEmpty()) Text(stringResource(Res.string.playlist_folder_no_playlists))
                if (!choosing && members.isEmpty()) Text(stringResource(Res.string.playlist_folder_empty))
                LazyColumn(state = listState, modifier = Modifier.weight(1f)) {
                    items(if (choosing) playlists else members, key = { it.id.removePrefix("VL") }) { playlist ->
                        val id = playlist.id.removePrefix("VL")
                        val index = members.indexOf(playlist)
                        val up: (() -> Unit)? = if (!busy && index > 0) ({ move(id, members[index - 1].id.removePrefix("VL")) }) else null
                        val down: (() -> Unit)? =
                            if (!busy && index >= 0 &&
                                index < members.lastIndex
                            ) {
                                ({ move(id, members[index + 1].id.removePrefix("VL")) })
                            } else {
                                null
                            }
                        ReorderableItem(reorderState, key = id, enabled = !choosing && !busy) {
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp).semantics {
                                    if (!choosing) {
                                        customActions =
                                            listOfNotNull(
                                                up?.let {
                                                    CustomAccessibilityAction(moveUpText) {
                                                        it()
                                                        true
                                                    }
                                                },
                                                down?.let {
                                                    CustomAccessibilityAction(moveDownText) {
                                                        it()
                                                        true
                                                    }
                                                },
                                            )
                                    }
                                },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (choosing) {
                                    Checkbox(
                                        checked = id in folder.playlistIds,
                                        onCheckedChange = { checked ->
                                            onUpdate(
                                                folder.copy(
                                                    playlistIds =
                                                        if (checked) {
                                                            folder.playlistIds + id
                                                        } else {
                                                            folder.playlistIds -
                                                                id
                                                        },
                                                ),
                                            )
                                        },
                                        enabled = !busy,
                                    )
                                }
                                TextButton(
                                    onClick = { onOpenPlaylist(playlist) },
                                    modifier = Modifier.weight(1f),
                                    enabled = !busy,
                                ) { Text(playlist.title) }
                                if (!choosing) {
                                    FolderActionsMenu(
                                        actions =
                                            listOf(
                                                FolderAction(moveUpText, up != null) { up?.invoke() },
                                                FolderAction(
                                                    moveDownText,
                                                    down != null,
                                                ) { down?.invoke() },
                                            ),
                                        dragHandle = true,
                                        enabled = !busy,
                                        modifier =
                                            Modifier.draggableHandle(
                                                enabled = !busy,
                                                dragGestureDetector = DragGestureDetector.LongPress,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (editingName) {
        PlaylistFolderNameDialog(initialName = folder.name, creating = false, onDismiss = { editingName = false }, onSave = {
            onUpdate(folder.copy(name = it))
            editingName = false
        })
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = { Text(stringResource(Res.string.playlist_folder_delete_question)) },
            confirmButton = { TextButton(onClick = onDelete) { Text(stringResource(Res.string.delete)) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.cancel)) } },
        )
    }
}

private data class FolderAction(
    val label: String,
    val enabled: Boolean,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FolderActionsMenu(
    actions: List<FolderAction>,
    modifier: Modifier = Modifier,
    dragHandle: Boolean = false,
    enabled: Boolean = true,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = modifier, enabled = enabled) {
            Icon(
                if (dragHandle) MetrolistIcons.Outlined.DragHandle else MetrolistIcons.Outlined.MoreVert,
                contentDescription = stringResource(if (dragHandle) Res.string.playlist_reorder else Res.string.more_options),
            )
        }
        DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                actions.forEachIndexed { index, action ->
                    DropdownMenuItem(
                        text = { Text(action.label) },
                        shape = groupedMenuItemShapes(index, actions.size).shape,
                        enabled = action.enabled,
                        onClick = {
                            expanded = false
                            action.onClick()
                        },
                    )
                }
            }
        }
    }
}
