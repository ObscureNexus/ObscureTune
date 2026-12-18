/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.api

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * One comment of a video. [likes] and [published] are the texts YouTube shows ("1.2K", "3 years ago").
 * [repliesToken] loads the replies of a top-level comment and is null when there are none; [liked] is the signed-in
 * viewer's own like and [hearted] the creator's heart. The action tokens are only present for a signed-in session:
 * [likeAction] and [unlikeAction] toggle the like, [replyParams] starts a reply.
 */
data class VideoComment(
    val id: String,
    val author: String,
    val text: String,
    val published: String,
    val likes: String,
    val replies: Int,
    val repliesToken: String? = null,
    val liked: Boolean = false,
    val hearted: Boolean = false,
    val likeAction: String? = null,
    val unlikeAction: String? = null,
    val replyParams: String? = null,
)

/**
 * A page of comments; [continuation] loads the next one and is null on the last page. [createParams] posts a new
 * top-level comment and is only sent with the first page of a signed-in session.
 */
data class CommentsPage(
    val comments: List<VideoComment>,
    val continuation: String?,
    val createParams: String? = null,
)

private const val COMMENTS_PANEL = "engagement-panel-comments-section"

private fun JsonElement?.obj() = this as? JsonObject

private fun JsonElement?.arr() = this as? JsonArray

private fun JsonElement?.str() = (this as? JsonPrimitive)?.contentOrNull

private fun JsonObject.path(vararg keys: String): JsonElement? {
    var current: JsonElement? = this
    for (key in keys) current = current.obj()?.get(key)
    return current
}

private fun JsonElement.collect(
    key: String,
    out: MutableList<JsonElement> = mutableListOf(),
): List<JsonElement> {
    when (this) {
        is JsonObject -> {
            for ((name, value) in this) {
                if (name == key) out += value
                value.collect(key, out)
            }
        }

        is JsonArray -> {
            for (value in this) value.collect(key, out)
        }

        else -> {}
    }
    return out
}

/** Token that loads the first page of comments, taken from the comments panel of a watch-next response; null when there is none. */
internal fun findCommentsToken(body: JsonObject): String? {
    val panel =
        body
            .collect("engagementPanelSectionListRenderer")
            .firstOrNull { it.obj()?.get("panelIdentifier").str() == COMMENTS_PANEL }
            ?: return null
    return panel.collect("continuationCommand").firstNotNullOfOrNull { it.obj()?.get("token").str() }
}

/** Reads the comment threads and the token of the next page from a comments continuation response. */
internal fun parseCommentsPage(body: JsonObject): CommentsPage {
    val items = continuationItems(body)
    val entities = commentEntities(body)
    val comments =
        items.mapNotNull { item ->
            val thread = item.obj()?.get("commentThreadRenderer").obj()
            val model = thread?.path("commentViewModel", "commentViewModel").obj()
            toVideoComment(model, entities, repliesToken(thread))
        }
    val next =
        items
            .lastOrNull()
            .obj()
            ?.path("continuationItemRenderer", "continuationEndpoint", "continuationCommand", "token")
            .str()
    val createParams =
        items
            .firstNotNullOfOrNull { it.obj()?.get("commentsHeaderRenderer") }
            ?.collect("createCommentParams")
            ?.firstNotNullOfOrNull { it.str() }
    return CommentsPage(comments, next, createParams)
}

/** Reads the replies of one comment and the token of the next page from a replies continuation response. */
internal fun parseRepliesPage(body: JsonObject): CommentsPage {
    val items = continuationItems(body)
    val entities = commentEntities(body)
    val replies = items.mapNotNull { item -> toVideoComment(item.obj()?.get("commentViewModel").obj(), entities, null) }
    val next =
        items
            .lastOrNull()
            .obj()
            ?.path("continuationItemRenderer", "button", "buttonRenderer", "command", "continuationCommand", "token")
            .str()
    return CommentsPage(replies, next)
}

private fun continuationItems(body: JsonObject): List<JsonElement> =
    buildList {
        for (endpoint in body["onResponseReceivedEndpoints"].arr().orEmpty()) {
            val command = endpoint.obj()?.let { it["reloadContinuationItemsCommand"] ?: it["appendContinuationItemsAction"] }
            addAll(
                command
                    .obj()
                    ?.get("continuationItems")
                    .arr()
                    .orEmpty(),
            )
        }
    }

/** The comment, toolbar-state and toolbar-surface payloads of a response by their entity key. */
private fun commentEntities(body: JsonObject): Map<String, JsonObject> =
    body
        .path("frameworkUpdates", "entityBatchUpdate", "mutations")
        .arr()
        .orEmpty()
        .mapNotNull { mutation ->
            val payload = mutation.obj()?.get("payload").obj()
            (
                payload?.get("commentEntityPayload")
                    ?: payload?.get("engagementToolbarStateEntityPayload")
                    ?: payload?.get("engagementToolbarSurfaceEntityPayload")
            ).obj()
        }.mapNotNull { payload -> payload["key"].str()?.let { it to payload } }
        .toMap()

private fun repliesToken(thread: JsonObject?): String? =
    thread
        ?.path("replies", "commentRepliesRenderer", "contents")
        .arr()
        .orEmpty()
        .firstNotNullOfOrNull {
            it.obj()?.path("continuationItemRenderer", "continuationEndpoint", "continuationCommand", "token").str()
        }

private fun toVideoComment(
    model: JsonObject?,
    entities: Map<String, JsonObject>,
    repliesToken: String?,
): VideoComment? {
    val key = model?.get("commentKey").str()
    val payload = entities[key] ?: return null
    val text = payload.path("properties", "content", "content").str()?.takeIf { it.isNotBlank() } ?: return null
    val state = entities[model?.get("toolbarStateKey").str()]
    val surface = entities[model?.get("toolbarSurfaceKey").str()]
    return VideoComment(
        id = payload.path("properties", "commentId").str() ?: key.orEmpty(),
        author = payload.path("author", "displayName").str().orEmpty(),
        text = text,
        published = payload.path("properties", "publishedTime").str().orEmpty(),
        likes = payload.path("toolbar", "likeCountNotliked").str().orEmpty(),
        replies =
            payload
                .path("toolbar", "replyCount")
                .str()
                ?.filter { it.isDigit() }
                ?.toIntOrNull() ?: 0,
        repliesToken = repliesToken,
        liked = state?.get("likeState").str() == "TOOLBAR_LIKE_STATE_LIKED",
        hearted = state?.get("heartState").str() == "TOOLBAR_HEART_STATE_HEARTED",
        likeAction = surface?.commentAction("likeCommand"),
        unlikeAction = surface?.commentAction("unlikeCommand"),
        replyParams =
            surface
                ?.path("replyCommand", "innertubeCommand", "createCommentReplyDialogEndpoint")
                ?.collect("createReplyParams")
                ?.firstNotNullOfOrNull { it.str() },
    )
}

private fun JsonObject.commentAction(command: String): String? =
    path(command, "innertubeCommand", "performCommentActionEndpoint", "action").str()
