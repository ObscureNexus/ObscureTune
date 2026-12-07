package com.metrolist.shared.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class YouTubeCommentsTest {
    private fun json(text: String) = Json.parseToJsonElement(text) as JsonObject

    @Test
    fun findsTheFirstTokenOfTheCommentsPanel() {
        val body =
            json(
                """{"engagementPanels":[
                    {"engagementPanelSectionListRenderer":{"panelIdentifier":"engagement-panel-structured-description",
                      "content":{"x":{"continuationCommand":{"token":"wrong"}}}}},
                    {"engagementPanelSectionListRenderer":{"panelIdentifier":"engagement-panel-comments-section",
                      "content":{"a":[{"continuationCommand":{"token":"first"}},{"continuationCommand":{"token":"second"}}]}}}
                ]}""",
            )
        assertEquals("first", findCommentsToken(body))
    }

    @Test
    fun noCommentsPanelMeansNoToken() {
        assertNull(findCommentsToken(json("""{"engagementPanels":[]}""")))
    }

    @Test
    fun readsThreadsFromEntityPayloadsAndTheNextToken() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[
                  {"reloadContinuationItemsCommand":{"continuationItems":[
                    {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{"commentKey":"k1"}}}},
                    {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{"commentKey":"missing"}}}},
                    {"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"next"}}}}
                  ]}}],
                 "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                  {"payload":{"commentEntityPayload":{"key":"k1",
                    "properties":{"commentId":"c1","content":{"content":"Hello"},"publishedTime":"1 year ago"},
                    "author":{"displayName":"@a"},
                    "toolbar":{"likeCountNotliked":"1.2K","replyCount":"1,234"}}}},
                  {"payload":{"other":{}}}
                 ]}}}""",
            )
        val page = parseCommentsPage(body)
        assertEquals("next", page.continuation)
        assertEquals(listOf(VideoComment("c1", "@a", "Hello", "1 year ago", "1.2K", 1234)), page.comments)
    }

    @Test
    fun lastPageHasNoToken() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[{"appendContinuationItemsAction":{"continuationItems":[
                    {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{"commentKey":"k"}}}}]}}]}""",
            )
        assertNull(parseCommentsPage(body).continuation)
    }
}
