package com.metrolist.android.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.playlist_folder_count
import com.metrolist.shared.generated.resources.playlist_folder_create
import com.metrolist.shared.generated.resources.playlist_folder_load_failed
import com.metrolist.shared.generated.resources.playlist_folder_play_all
import com.metrolist.shared.generated.resources.playlist_folders
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.settings.PlaylistFolder
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal fun LazyGridScope.playlistFoldersSection(
    folders: List<PlaylistFolder>,
    failedToRead: Boolean,
    busyFolderId: String?,
    onCreate: () -> Unit,
    onOpen: (PlaylistFolder) -> Unit,
    onPlay: (PlaylistFolder, Boolean) -> Unit,
) {
    item(key = "playlist_folders_header", span = { GridItemSpan(maxLineSpan) }) {
        Column {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.playlist_folders), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = onCreate, enabled = !failedToRead) { Text(stringResource(Res.string.playlist_folder_create)) }
            }
            if (failedToRead) Text(stringResource(Res.string.playlist_folder_load_failed), Modifier.padding(8.dp))
        }
    }
    items(folders, key = { "playlist_folder:${it.id}" }, span = { GridItemSpan(maxLineSpan) }) { folder ->
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(folder) }.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(MetrolistIcons.Folder, contentDescription = null, modifier = Modifier.size(40.dp))
                Column(Modifier.weight(1f)) {
                    Text(folder.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        pluralStringResource(Res.plurals.playlist_folder_count, folder.playlistIds.size, folder.playlistIds.size),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(onClick = { onPlay(folder, false) }, enabled = folder.playlistIds.isNotEmpty() && busyFolderId == null) {
                    Icon(MetrolistIcons.Outlined.PlayArrow, contentDescription = stringResource(Res.string.playlist_folder_play_all))
                }
                IconButton(onClick = { onPlay(folder, true) }, enabled = folder.playlistIds.isNotEmpty() && busyFolderId == null) {
                    Icon(MetrolistIcons.Outlined.Shuffle, contentDescription = stringResource(Res.string.shuffle))
                }
            }
            if (busyFolderId == folder.id) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}
