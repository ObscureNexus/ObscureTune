/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.api.CommentsPage
import com.metrolist.shared.api.VideoComment
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.ahu_comments_empty
import com.metrolist.shared.generated.resources.ahu_comments_failed
import com.metrolist.shared.generated.resources.ahu_comments_like
import com.metrolist.shared.generated.resources.ahu_comments_liked
import com.metrolist.shared.generated.resources.ahu_comments_load_more
import com.metrolist.shared.generated.resources.ahu_comments_post
import com.metrolist.shared.generated.resources.ahu_comments_replies
import com.metrolist.shared.generated.resources.ahu_comments_reply
import com.metrolist.shared.generated.resources.ahu_comments_replying_to
import com.metrolist.shared.generated.resources.ahu_comments_sent
import com.metrolist.shared.generated.resources.ahu_comments_show_bar
import com.metrolist.shared.generated.resources.ahu_comments_sign_in
import com.metrolist.shared.generated.resources.ahu_comments_sort_newest
import com.metrolist.shared.generated.resources.ahu_comments_sort_top
import com.metrolist.shared.generated.resources.ahu_comments_write
import com.metrolist.shared.generated.resources.ahu_comments_writing_off
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.comment_writing
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private class CommentsState(
    val comments: List<VideoComment> = emptyList(),
    val continuation: String? = null,
    val loading: Boolean = true,
    val canPost: Boolean = false,
    val sortCount: Int = 0,
)

private class RepliesState(
    val replies: List<VideoComment> = emptyList(),
    val continuation: String? = null,
    val loading: Boolean = false,
    val expanded: Boolean = true,
)

private val AvatarSize = 28.dp
private val ThreadIndent = 16.dp

/** Replies start where the elbow of their thread line ends: half an avatar plus the elbow from the parent's avatar. */
private val ReplyIndent = AvatarSize / 2 + ThreadIndent

/**
 * Reads the top comments of the playing video and, on request, their replies; "Load more" fetches the next page.
 * A bar at the bottom picks the sort order and, with [Settings.commentWriting] on and a signed-in session, writes
 * comments and replies; like and reply sit under each comment.
 */
@Composable
fun AhuCommentsPane(
    videoId: String,
    modifier: Modifier = Modifier,
) {
    var state by remember(videoId) { mutableStateOf(CommentsState()) }
    var sort by remember(videoId) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    var replyTarget by remember(videoId) { mutableStateOf<VideoComment?>(null) }
    var draft by remember(videoId) { mutableStateOf("") }
    var barOpen by remember(videoId) { mutableStateOf(false) }
    var sending by remember(videoId) { mutableStateOf(false) }
    var notice by remember(videoId) { mutableStateOf<StringResource?>(null) }
    var likedOverrides by remember(videoId) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var replyStates by remember(videoId) { mutableStateOf<Map<String, RepliesState>>(emptyMap()) }
    val writing = Settings.shared.commentWriting

    suspend fun send(request: suspend () -> Boolean): Boolean =
        try {
            withContext(Dispatchers.IO) { request() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }

    fun submit() {
        val text = draft.trim()
        if (text.isEmpty() || sending) return
        val target = replyTarget
        scope.launch {
            sending = true
            val sent =
                send {
                    val repository = GlobalYouTubeRepository.instance
                    val params = target?.replyParams
                    if (target ==
                        null
                    ) {
                        repository.createComment(videoId, text)
                    } else {
                        params != null && repository.createCommentReply(params, text)
                    }
                }
            sending = false
            notice = if (sent) Res.string.ahu_comments_sent else Res.string.ahu_comments_failed
            if (sent) {
                draft = ""
                replyTarget = null
            }
        }
    }

    fun toggleLike(comment: VideoComment) {
        val action = (if (comment.liked) comment.unlikeAction else comment.likeAction) ?: return
        scope.launch {
            if (send { GlobalYouTubeRepository.instance.performCommentAction(action) }) {
                likedOverrides = likedOverrides + (comment.id to !comment.liked)
            } else {
                notice = Res.string.ahu_comments_failed
            }
        }
    }

    suspend fun load(continuation: String?) {
        val previous = if (continuation == null) CommentsState() else state
        state =
            CommentsState(
                comments = previous.comments,
                continuation = previous.continuation,
                loading = true,
                canPost = previous.canPost,
                sortCount = previous.sortCount,
            )
        val page =
            try {
                withContext(Dispatchers.IO) { GlobalYouTubeRepository.instance.loadComments(videoId, continuation, sort) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                CommentsPage(emptyList(), null)
            }
        state =
            CommentsState(
                comments = (previous.comments + page.comments).distinctBy { it.id },
                continuation = page.continuation,
                loading = false,
                canPost = previous.canPost || page.canPost,
                sortCount = maxOf(previous.sortCount, page.sortCount),
            )
    }
    LaunchedEffect(videoId, sort) {
        replyStates = emptyMap()
        load(null)
    }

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

    fun withLike(comment: VideoComment) = comment.copy(liked = likedOverrides[comment.id] ?: comment.liked)

    Column(modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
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
                        contentPadding = PaddingValues(bottom = AhuSpacing.S),
                        modifier = Modifier.fillMaxSize().ahuScrollbar(list),
                    ) {
                        items(current.comments, key = { it.id }) { topComment ->
                            val comment = withLike(topComment)
                            val repliesState = replyStates[comment.id]
                            val showReplies = repliesState != null && repliesState.expanded
                            CommentRow(
                                comment = comment,
                                writing = writing,
                                threadBelow = showReplies && repliesState.replies.isNotEmpty(),
                                onLike = { toggleLike(comment) },
                                onReply = {
                                    replyTarget = comment
                                    barOpen = true
                                },
                                repliesLabel =
                                    comment.repliesToken?.let { _ ->
                                        pluralStringResource(Res.plurals.ahu_comments_replies, comment.replies, comment.replies)
                                    },
                                onToggleReplies =
                                    comment.repliesToken?.let { token ->
                                        {
                                            if (repliesState == null) {
                                                scope.launch { loadReplies(comment.id, token) }
                                            } else {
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
                                    },
                            )
                            if (showReplies) {
                                val replies = repliesState.replies
                                replies.forEachIndexed { index, loaded ->
                                    val reply = withLike(loaded)
                                    val last = index == replies.lastIndex && repliesState.continuation == null
                                    CommentRow(
                                        comment = reply,
                                        writing = writing,
                                        threadBelow = false,
                                        onLike = { toggleLike(reply) },
                                        onReply = {
                                            replyTarget = reply
                                            barOpen = true
                                        },
                                        modifier = Modifier.replyThread(last),
                                        indent = ReplyIndent,
                                    )
                                }
                                repliesState.continuation?.let { next ->
                                    TextAction(
                                        text = stringResource(Res.string.ahu_comments_load_more),
                                        enabled = !repliesState.loading,
                                        modifier = Modifier.padding(start = AhuSpacing.M + ReplyIndent),
                                        onClick = { scope.launch { loadReplies(comment.id, next) } },
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        if (current.continuation != null) {
                            item {
                                TextAction(
                                    text = stringResource(Res.string.ahu_comments_load_more),
                                    enabled = !current.loading,
                                    modifier = Modifier.padding(horizontal = AhuSpacing.M),
                                    onClick = { scope.launch { load(current.continuation) } },
                                )
                            }
                        }
                    }
                }
            }
            if (!barOpen && ((writing && state.canPost) || state.sortCount >= 2)) {
                CommentsFloatingButton(onClick = { barOpen = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(AhuSpacing.M))
            }
        }
        if (barOpen) {
            CommentBarContent(
                notice = notice,
                replyTarget = replyTarget,
                onCancelReply = { replyTarget = null },
                writing = writing,
                canWrite = writing && state.canPost,
                draft = draft,
                onDraft = { draft = it },
                sending = sending,
                onSubmit = ::submit,
                sort = sort,
                sortCount = state.sortCount,
                onSort = {
                    sort = it
                    state = CommentsState()
                },
                onClose = {
                    barOpen = false
                    replyTarget = null
                },
            )
        }
    }
}

/** Draws the thread line of a reply: a vertical rule under the parent's avatar with an elbow into the reply's own avatar. */
@Composable
private fun Modifier.replyThread(last: Boolean): Modifier {
    val color = MaterialTheme.colorScheme.outlineVariant
    return drawBehind {
        val x = (AhuSpacing.M + AvatarSize / 2).toPx()
        val elbowY = (AhuSpacing.S + AvatarSize / 2).toPx()
        val width = 1.dp.toPx()
        drawLine(color, Offset(x, 0f), Offset(x, if (last) elbowY else size.height), strokeWidth = width)
        drawLine(color, Offset(x, elbowY), Offset(x + ThreadIndent.toPx(), elbowY), strokeWidth = width)
    }
}

@Composable
private fun CommentRow(
    comment: VideoComment,
    writing: Boolean,
    threadBelow: Boolean,
    onLike: () -> Unit,
    onReply: () -> Unit,
    modifier: Modifier = Modifier,
    indent: Dp = 0.dp,
    repliesLabel: String? = null,
    onToggleReplies: (() -> Unit)? = null,
) {
    val rule = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier
            .fillMaxWidth()
            .then(
                if (threadBelow) {
                    Modifier.drawBehind {
                        val x = (AhuSpacing.M + AvatarSize / 2).toPx()
                        drawLine(
                            rule,
                            Offset(x, (AhuSpacing.S + AvatarSize).toPx() + 2.dp.toPx()),
                            Offset(x, size.height),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                } else {
                    Modifier
                },
            ).padding(start = AhuSpacing.M + indent, end = AhuSpacing.M, top = AhuSpacing.S, bottom = AhuSpacing.Xs),
        horizontalArrangement = Arrangement.spacedBy(AhuSpacing.S),
    ) {
        if (comment.avatarUrl != null) {
            AsyncImage(url = comment.avatarUrl, modifier = Modifier.size(AvatarSize).clip(AhuCircle), shape = AhuCircle)
        } else {
            Spacer(Modifier.size(AvatarSize))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = listOf(comment.author, comment.published).filter { it.isNotBlank() }.joinToString("  ·  "),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(text = comment.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(
                Modifier.offset(x = -AhuSpacing.S),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AhuSpacing.Xs),
            ) {
                val likes = comment.likes.takeIf { it.isNotBlank() && it != "0" }
                val likeLabel = stringResource(if (comment.liked) Res.string.ahu_comments_liked else Res.string.ahu_comments_like)
                if (writing && comment.likeAction != null) {
                    TextAction(
                        text = "${if (comment.liked) "▲" else "△"} ${likes.orEmpty()}".trim(),
                        active = comment.liked,
                        toggle = true,
                        modifier = Modifier.semantics { contentDescription = "$likeLabel ${likes.orEmpty()}".trim() },
                        onClick = onLike,
                    )
                } else if (likes != null) {
                    Text(
                        text = "▲ $likes",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (comment.liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier =
                            Modifier.padding(
                                start = AhuSpacing.S,
                                top = AhuSpacing.Xs + AhuSpacing.Xxs,
                                bottom =
                                    AhuSpacing.Xs + AhuSpacing.Xxs,
                            ),
                    )
                }
                if (comment.hearted) {
                    Text("♥", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                if (writing && comment.replyParams != null) {
                    TextAction(text = stringResource(Res.string.ahu_comments_reply), onClick = onReply)
                }
                if (repliesLabel != null && onToggleReplies != null) {
                    TextAction(text = repliesLabel, onClick = onToggleReplies)
                }
            }
        }
    }
}

/** A compact text action; thinner than a Material button so comments stay dense. */
@Composable
private fun TextAction(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    toggle: Boolean = false,
    onClick: () -> Unit,
) {
    val highlighted = if (toggle) active else enabled
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (toggle && active) FontWeight.Bold else null),
        color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
            modifier.clickable(enabled = enabled, onClick = onClick).padding(
                horizontal = AhuSpacing.S,
                vertical =
                    AhuSpacing.Xs + AhuSpacing.Xxs,
            ),
    )
}

/** A symbol that floats over the comments; a tap opens the comment box and sort order, like the search symbol of the queue. */
@Composable
private fun CommentsFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(Ahu.MIN_TOUCH_DP.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            MetrolistIcons.Outlined.Forum,
            contentDescription = stringResource(Res.string.ahu_comments_show_bar),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Full-width bar under the comments: the comment box while writing is on and signed in, the sort order and a close button. */
@Composable
private fun CommentBarContent(
    notice: StringResource?,
    replyTarget: VideoComment?,
    onCancelReply: () -> Unit,
    writing: Boolean,
    canWrite: Boolean,
    draft: String,
    onDraft: (String) -> Unit,
    sending: Boolean,
    onSubmit: () -> Unit,
    sort: Int,
    sortCount: Int,
    onSort: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // Opening the bar or picking a comment to reply to starts the input at once instead of relying on a tap landing in the field.
    LaunchedEffect(canWrite, replyTarget?.id) {
        if (canWrite) {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .ahuEdges(MaterialTheme.colorScheme.outlineVariant, top = true),
    ) {
        notice?.let {
            Text(
                text = stringResource(it),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = AhuSpacing.M, vertical = AhuSpacing.Xs),
            )
        }
        replyTarget?.let { target ->
            Row(
                Modifier.fillMaxWidth().padding(start = AhuSpacing.M, end = AhuSpacing.S),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.ahu_comments_replying_to, target.author),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                TextAction(text = stringResource(Res.string.cancel), onClick = onCancelReply)
            }
        }
        Row(
            Modifier.fillMaxWidth().heightIn(min = Ahu.MIN_TOUCH_DP.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canWrite) {
                // Flat field like the queue search line, so both bars have the same height.
                Box(Modifier.weight(1f).padding(horizontal = AhuSpacing.M), contentAlignment = Alignment.CenterStart) {
                    if (draft.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.ahu_comments_write),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = onDraft,
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { if (it.isFocused) keyboard?.show() },
                    )
                }
                if (draft.isNotBlank()) {
                    TextButton(onClick = onSubmit, enabled = !sending, shapes = ahuButtonShapes()) {
                        Text(stringResource(Res.string.ahu_comments_post))
                    }
                }
            } else {
                Text(
                    text =
                        if (writing) {
                            stringResource(Res.string.ahu_comments_sign_in)
                        } else {
                            stringResource(Res.string.ahu_comments_writing_off, stringResource(Res.string.comment_writing))
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(horizontal = AhuSpacing.M),
                )
            }
            if (sortCount >= 2) {
                var open by remember { mutableStateOf(false) }
                val labels = listOf(stringResource(Res.string.ahu_comments_sort_top), stringResource(Res.string.ahu_comments_sort_newest))
                Box {
                    TextButton(onClick = { open = true }, shapes = ahuButtonShapes()) { Text("${labels[sort.coerceIn(0, 1)]} ▾") }
                    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                        labels.forEachIndexed { index, label ->
                            DropdownMenuItem(text = { Text(label) }, onClick = {
                                open = false
                                if (index != sort) onSort(index)
                            })
                        }
                    }
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.size(Ahu.MIN_TOUCH_DP.dp)) {
                Icon(
                    MetrolistIcons.Default.Clear,
                    contentDescription = stringResource(Res.string.close),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
