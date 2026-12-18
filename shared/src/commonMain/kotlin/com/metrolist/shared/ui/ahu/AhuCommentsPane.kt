/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.metrolist.shared.api.CommentsPage
import com.metrolist.shared.api.VideoComment
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_comments_empty
import com.metrolist.shared.generated.resources.ahu_comments_load_more
import com.metrolist.shared.generated.resources.ahu_comments_replies
import com.metrolist.shared.state.GlobalYouTubeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private class CommentsState(
    val comments: List<VideoComment> = emptyList(),
    val continuation: String? = null,
    val loading: Boolean = true,
)

private class RepliesState(
    val replies: List<VideoComment> = emptyList(),
    val continuation: String? = null,
    val loading: Boolean = false,
    val expanded: Boolean = true,
)

/** Reads the top comments of the playing video and, on request, their replies; "Load more" fetches the next page. Read only. */
@Composable
fun AhuCommentsPane(
    videoId: String,
    modifier: Modifier = Modifier,
) {
    var state by remember(videoId) { mutableStateOf(CommentsState()) }
    val scope = rememberCoroutineScope()

    suspend fun load(continuation: String?) {
        val previous = state
        state = CommentsState(previous.comments, previous.continuation, loading = true)
        val page =
            try {
                withContext(Dispatchers.IO) { GlobalYouTubeRepository.instance.loadComments(videoId, continuation) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                CommentsPage(emptyList(), null)
            }
        val merged = (previous.comments + page.comments).distinctBy { it.id }
        state = CommentsState(merged, page.continuation, loading = false)
    }
    LaunchedEffect(videoId) { load(null) }

    var replyStates by remember(videoId) { mutableStateOf<Map<String, RepliesState>>(emptyMap()) }

    suspend fun loadReplies(
        commentId: String,
        token: String,
    ) {
        val previous = replyStates[commentId] ?: RepliesState()
        replyStates = replyStates + (commentId to RepliesState(previous.replies, previous.continuation, loading = true))
        val page =
            try {
                withContext(Dispatchers.IO) { GlobalYouTubeRepository.instance.loadReplies(token) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                CommentsPage(emptyList(), null)
            }
        replyStates =
            replyStates + (commentId to RepliesState((previous.replies + page.comments).distinctBy { it.id }, page.continuation))
    }

    Box(modifier.fillMaxSize()) {
        val current = state
        when {
            current.comments.isEmpty() && current.loading -> {
                AhuListSkeleton(Modifier.padding(top = AhuSpacing.S), rows = 6)
            }

            current.comments.isEmpty() -> {
                Text(
                    text = stringResource(Res.string.ahu_comments_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center).padding(AhuSpacing.L),
                )
            }

            else -> {
                val list = rememberLazyListState()
                LazyColumn(
                    state = list,
                    contentPadding = PaddingValues(bottom = AhuSpacing.M),
                    modifier = Modifier.fillMaxSize().ahuScrollbar(list),
                ) {
                    items(current.comments, key = { it.id }) { comment ->
                        val repliesState = replyStates[comment.id]
                        CommentRow(
                            comment = comment,
                            onToggleReplies =
                                comment.repliesToken?.let { token ->
                                    {
                                        when {
                                            repliesState == null -> {
                                                scope.launch { loadReplies(comment.id, token) }
                                            }

                                            else -> {
                                                replyStates =
                                                    replyStates +
                                                    (
                                                        comment.id to
                                                            RepliesState(
                                                                repliesState.replies,
                                                                repliesState.continuation,
                                                                repliesState.loading,
                                                                !repliesState.expanded,
                                                            )
                                                    )
                                            }
                                        }
                                    }
                                },
                        )
                        if (repliesState != null && repliesState.expanded) {
                            repliesState.replies.forEach { reply ->
                                CommentRow(reply, modifier = Modifier.padding(start = AhuSpacing.L))
                            }
                            repliesState.continuation?.let { next ->
                                TextButton(
                                    onClick = { scope.launch { loadReplies(comment.id, next) } },
                                    enabled = !repliesState.loading,
                                    shapes = ahuButtonShapes(),
                                    modifier = Modifier.padding(start = AhuSpacing.L, end = AhuSpacing.M),
                                ) { Text(stringResource(Res.string.ahu_comments_load_more)) }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (current.continuation != null) {
                        item {
                            TextButton(
                                onClick = { scope.launch { load(current.continuation) } },
                                enabled = !current.loading,
                                shapes = ahuButtonShapes(),
                                modifier = Modifier.padding(horizontal = AhuSpacing.M),
                            ) { Text(stringResource(Res.string.ahu_comments_load_more)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentRow(
    comment: VideoComment,
    modifier: Modifier = Modifier,
    onToggleReplies: (() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = AhuSpacing.M, vertical = AhuSpacing.S)) {
        Text(
            text = listOf(comment.author, comment.published).filter { it.isNotBlank() }.joinToString("  ·  "),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = comment.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        val likes = comment.likes.takeIf { it.isNotBlank() && it != "0" }?.let { "▲ $it" }
        val replies = comment.replies.takeIf { it > 0 }?.let { pluralStringResource(Res.plurals.ahu_comments_replies, it, it) }
        val meta = listOfNotNull(likes, replies.takeIf { onToggleReplies == null }, "♥".takeIf { comment.hearted }).joinToString("  ·  ")
        if (meta.isNotEmpty()) {
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = if (comment.liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onToggleReplies != null && replies != null) {
            TextButton(onClick = onToggleReplies, shapes = ahuButtonShapes()) { Text(replies) }
        }
    }
}
