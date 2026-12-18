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

    @Test
    fun readsTheRepliesTokenAndTheToolbarState() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[{"reloadContinuationItemsCommand":{"continuationItems":[
                    {"commentThreadRenderer":{
                      "replies":{"commentRepliesRenderer":{"contents":[
                        {"continuationItemRenderer":{"continuationEndpoint":{"continuationCommand":{"token":"replies"}}}}]}},
                      "commentViewModel":{"commentViewModel":{"commentKey":"k1","toolbarStateKey":"t1"}}}}
                  ]}}],
                 "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                  {"payload":{"commentEntityPayload":{"key":"k1",
                    "properties":{"commentId":"c1","content":{"content":"Hello"},"publishedTime":"1 year ago"},
                    "author":{"displayName":"@a"},"toolbar":{"likeCountNotliked":"3","replyCount":"2"}}}},
                  {"payload":{"engagementToolbarStateEntityPayload":{"key":"t1",
                    "likeState":"TOOLBAR_LIKE_STATE_LIKED","heartState":"TOOLBAR_HEART_STATE_HEARTED"}}}
                 ]}}}""",
            )
        val comment = parseCommentsPage(body).comments.single()
        assertEquals("replies", comment.repliesToken)
        assertEquals(true, comment.liked)
        assertEquals(true, comment.hearted)
    }

    @Test
    fun readsRepliesAndTheShowMoreToken() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[{"appendContinuationItemsAction":{"continuationItems":[
                    {"commentViewModel":{"commentKey":"r1","toolbarStateKey":"t1"}},
                    {"continuationItemRenderer":{"button":{"buttonRenderer":{"command":{"continuationCommand":{"token":"more"}}}}}}
                  ]}}],
                 "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                  {"payload":{"commentEntityPayload":{"key":"r1",
                    "properties":{"commentId":"c1.r1","content":{"content":"Reply"},"publishedTime":"now"},
                    "author":{"displayName":"@b"},"toolbar":{"likeCountNotliked":"","replyCount":"0"}}}}
                 ]}}}""",
            )
        val page = parseRepliesPage(body)
        assertEquals("more", page.continuation)
        assertEquals(listOf(VideoComment("c1.r1", "@b", "Reply", "now", "", 0)), page.comments)
    }

    @Test
    fun readsTheActionTokensOfASignedInResponse() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[{"reloadContinuationItemsCommand":{"continuationItems":[
                    {"commentsHeaderRenderer":{"createRenderer":{"commentSimpleboxRenderer":{"submitButton":{"buttonRenderer":{
                      "serviceEndpoint":{"createCommentEndpoint":{"createCommentParams":"create"}}}}}}}},
                    {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{
                      "commentKey":"k1","toolbarSurfaceKey":"s1"}}}}
                  ]}}],
                 "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                  {"payload":{"commentEntityPayload":{"key":"k1",
                    "properties":{"commentId":"c1","content":{"content":"Hello"},"publishedTime":"now"},
                    "author":{"displayName":"@a"},"toolbar":{"likeCountNotliked":"","replyCount":"0"}}}},
                  {"payload":{"engagementToolbarSurfaceEntityPayload":{"key":"s1",
                    "likeCommand":{"innertubeCommand":{"performCommentActionEndpoint":{"action":"like"}}},
                    "unlikeCommand":{"innertubeCommand":{"performCommentActionEndpoint":{"action":"unlike"}}},
                    "replyCommand":{"innertubeCommand":{"createCommentReplyDialogEndpoint":{"dialog":{"commentReplyDialogRenderer":{
                      "replyButton":{"buttonRenderer":{"serviceEndpoint":{"createCommentReplyEndpoint":{"createReplyParams":"reply"}}}}}}}}}}}}
                 ]}}}""",
            )
        val page = parseCommentsPage(body)
        assertEquals(true, page.canPost)
        val comment = page.comments.single()
        assertEquals("like", comment.likeAction)
        assertEquals("unlike", comment.unlikeAction)
        assertEquals("reply", comment.replyParams)
    }

    @Test
    fun aSignedOutResponseHasNoActionTokens() {
        val body =
            json(
                """{"onResponseReceivedEndpoints":[{"reloadContinuationItemsCommand":{"continuationItems":[
                    {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{"commentKey":"k1"}}}}]}}],
                 "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                  {"payload":{"commentEntityPayload":{"key":"k1",
                    "properties":{"commentId":"c1","content":{"content":"Hello"},"publishedTime":"now"},
                    "author":{"displayName":"@a"},"toolbar":{"likeCountNotliked":"","replyCount":"0"}}}}
                 ]}}}""",
            )
        val page = parseCommentsPage(body)
        assertEquals(false, page.canPost)
        assertNull(page.comments.single().likeAction)
    }

    @Test
    fun readsTheSortTokensOfTheCommentsPanelAndTheAvatar() {
        val panel =
            json(
                """{"engagementPanels":[{"engagementPanelSectionListRenderer":{"panelIdentifier":"engagement-panel-comments-section",
                    "header":{"engagementPanelTitleHeaderRenderer":{"menu":{"sortFilterSubMenuRenderer":{"subMenuItems":[
                      {"title":"Top","serviceEndpoint":{"continuationCommand":{"token":"top"}}},
                      {"title":"Newest","serviceEndpoint":{"continuationCommand":{"token":"newest"}}}]}}}}}}]}""",
            )
        assertEquals(listOf("top", "newest"), findCommentSorts(panel))
        val page =
            parseCommentsPage(
                json(
                    """{"onResponseReceivedEndpoints":[{"reloadContinuationItemsCommand":{"continuationItems":[
                        {"commentThreadRenderer":{"commentViewModel":{"commentViewModel":{"commentKey":"k1"}}}}]}}],
                     "frameworkUpdates":{"entityBatchUpdate":{"mutations":[
                      {"payload":{"commentEntityPayload":{"key":"k1",
                        "properties":{"commentId":"c1","content":{"content":"Hello"},"publishedTime":"now"},
                        "author":{"displayName":"@a","avatarThumbnailUrl":"https://example.test/a.jpg"},
                        "toolbar":{"likeCountNotliked":"","replyCount":"0"}}}}]}}}""",
                ),
            )
        assertEquals("https://example.test/a.jpg", page.comments.single().avatarUrl)
    }
}
