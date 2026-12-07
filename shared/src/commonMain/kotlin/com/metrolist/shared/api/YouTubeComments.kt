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

/** One top-level comment of a video. [likes] and [published] are the texts YouTube shows ("1.2K", "3 years ago"). */
data class VideoComment(
    val id: String,
    val author: String,
    val text: String,
    val published: String,
    val likes: String,
    val replies: Int,
)

/** A page of comments; [continuation] loads the next one and is null on the last page. */
data class CommentsPage(
    val comments: List<VideoComment>,
    val continuation: String?,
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
    val items =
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
    val payloads =
        body
            .path("frameworkUpdates", "entityBatchUpdate", "mutations")
            .arr()
            .orEmpty()
            .mapNotNull { it.obj()?.path("payload", "commentEntityPayload").obj() }
            .mapNotNull { payload -> payload["key"].str()?.let { it to payload } }
            .toMap()
    val comments =
        items.mapNotNull { item ->
            val key = item.obj()?.path("commentThreadRenderer", "commentViewModel", "commentViewModel", "commentKey").str()
            val payload = payloads[key] ?: return@mapNotNull null
            val text = payload.path("properties", "content", "content").str()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            VideoComment(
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
            )
        }
    val next =
        items
            .lastOrNull()
            .obj()
            ?.path("continuationItemRenderer", "continuationEndpoint", "continuationCommand", "token")
            .str()
    return CommentsPage(comments, next)
}
