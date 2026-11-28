/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_queue
import com.metrolist.shared.generated.resources.ahu_related_empty
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isNonMusicalVideo
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.components.YTListItem
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

private const val RELATED_LIMIT = 30
private const val CACHE_SIZE = 20

/** Related songs already fetched this session, so switching tabs or songs back and forth costs nothing. */
private val relatedCache = LinkedHashMap<String, List<SongItem>>()

private sealed interface RelatedState {
    data object Loading : RelatedState

    data class Loaded(
        val songs: List<SongItem>,
    ) : RelatedState
}

/** Songs YouTube relates to the running one (the radio of that song), as a list; a tap starts that song. */
@Composable
fun AhuRelatedList(
    viewModel: PlayerViewModel,
    songId: String,
    modifier: Modifier = Modifier,
    framed: Boolean = true,
) {
    var state by remember(songId) {
        mutableStateOf<RelatedState>(relatedCache[songId]?.let { RelatedState.Loaded(it) } ?: RelatedState.Loading)
    }
    LaunchedEffect(songId) {
        if (state is RelatedState.Loaded) return@LaunchedEffect
        val songs =
            try {
                withContext(Dispatchers.IO) {
                    GlobalYouTubeRepository.instance
                        .startRadio(songId)
                        .filter { it.id.isNotBlank() && it.id != songId && !it.isNonMusicalVideo }
                        .distinctBy { it.id }
                        .take(RELATED_LIMIT)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        if (songs.isNotEmpty()) {
            relatedCache[songId] = songs
            if (relatedCache.size > CACHE_SIZE) relatedCache.remove(relatedCache.keys.first())
        }
        state = RelatedState.Loaded(songs)
    }
    Box(
        modifier
            .fillMaxSize()
            .then(if (framed) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape) else Modifier),
    ) {
        when (val current = state) {
            RelatedState.Loading -> {
                AhuListSkeleton(Modifier.padding(top = AhuSpacing.S), rows = 6)
            }

            is RelatedState.Loaded -> {
                if (current.songs.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.ahu_related_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center).padding(AhuSpacing.L),
                    )
                } else {
                    val list = rememberLazyListState()
                    LazyColumn(state = list, modifier = Modifier.fillMaxSize().ahuScrollbar(list)) {
                        items(current.songs, key = { it.id }) { song ->
                            YTListItem(
                                item = song,
                                onClick = { viewModel.startRadio(song) },
                                trailingContent = {
                                    IconButton(onClick = { viewModel.addToQueue(song) }, modifier = Modifier.size(40.dp)) {
                                        Icon(
                                            MetrolistIcons.AutoMirrored.Outlined.PlaylistAdd,
                                            contentDescription = stringResource(Res.string.add_to_queue),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
