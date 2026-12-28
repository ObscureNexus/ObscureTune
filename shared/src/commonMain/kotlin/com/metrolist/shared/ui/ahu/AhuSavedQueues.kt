/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_saved_queues
import com.metrolist.shared.generated.resources.ahu_saved_queues_delete
import com.metrolist.shared.generated.resources.ahu_saved_queues_empty
import com.metrolist.shared.generated.resources.ahu_saved_queues_full
import com.metrolist.shared.generated.resources.ahu_saved_queues_name
import com.metrolist.shared.generated.resources.ahu_saved_queues_save
import com.metrolist.shared.generated.resources.ahu_saved_queues_tracks
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.playback.SavedQueues
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.viewmodels.PlayerViewModel
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/**
 * Header button of the queue: opens a list of saved queues. The running queue can be saved under a name, a saved queue
 * replaces the running one when tapped.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AhuSavedQueuesButton(viewModel: PlayerViewModel) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(Res.string.ahu_saved_queues)
    FilledTonalIconButton(
        onClick = { open = true },
        shape = if (Ahu.carbon) RectangleShape else androidx.compose.material3.IconButtonDefaults.filledShape,
        colors = ahuHeaderButtonColors(),
        modifier = Modifier.padding(end = 6.dp).size(48.dp),
    ) {
        Icon(MetrolistIcons.Outlined.LibraryMusic, contentDescription = label, modifier = Modifier.size(22.dp))
    }
    PopupVisibility(open) { SavedQueuesDialog(viewModel, onDismiss = { open = false }) }
}

@Composable
private fun SavedQueuesDialog(
    viewModel: PlayerViewModel,
    onDismiss: () -> Unit,
) {
    var queues by remember { mutableStateOf(SavedQueues.load()) }
    val (running, runningIndex) = remember { viewModel.runningQueue() }
    var name by remember { mutableStateOf("") }
    val full = queues.size >= SavedQueues.MAX_QUEUES
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.ahu_saved_queues)) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (running.isNotEmpty()) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(60) },
                        label = { Text(stringResource(Res.string.ahu_saved_queues_name)) },
                        placeholder = { Text(running.first().title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = if (Ahu.carbon) RectangleShape else androidx.compose.material3.OutlinedTextFieldDefaults.shape,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(
                        onClick = {
                            SavedQueues.save(name, running, runningIndex, Clock.System.now().toEpochMilliseconds())
                            name = ""
                            queues = SavedQueues.load()
                        },
                        enabled = !full,
                        shapes = ahuButtonShapes(),
                    ) { Text(stringResource(Res.string.ahu_saved_queues_save)) }
                    if (full) {
                        Text(
                            stringResource(Res.string.ahu_saved_queues_full),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                }
                if (queues.isEmpty()) {
                    Text(
                        stringResource(Res.string.ahu_saved_queues_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                queues.forEach { queue ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.playSavedQueue(queue)
                                onDismiss()
                            }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(queue.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                stringResource(Res.string.ahu_saved_queues_tracks, queue.songs.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = {
                            SavedQueues.delete(queue.id)
                            queues = SavedQueues.load()
                        }) {
                            Icon(MetrolistIcons.Outlined.Delete, stringResource(Res.string.ahu_saved_queues_delete))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ahuButtonShapes()) { Text(stringResource(Res.string.close)) }
        },
    )
}
