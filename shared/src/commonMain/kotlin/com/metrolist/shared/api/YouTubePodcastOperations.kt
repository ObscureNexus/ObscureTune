package com.metrolist.shared.api

import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.models.YouTubeClient
import com.metrolist.innertubex.models.response.BrowseResponse
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PodcastPage
import com.metrolist.shared.youtube.logging.YtLogger
import io.ktor.http.isSuccess
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlin.time.Clock

internal class YouTubePodcastOperations(
    private val innerTube: InnerTube,
    private val requireCurrentSession: (InnerTube.SessionSnapshot) -> Unit,
    private val getSavedEpisodes: suspend (Int?) -> List<EpisodeItem>,
) {
    private companion object {
        const val TAG = "YouTubeRepository"
    }

    private val cacheLock = SynchronizedObject()
    private val firstPages = linkedMapOf<Pair<InnerTube.SessionSnapshot, String>, Pair<Long, PodcastPage>>()

    fun pageLoader(podcastId: String): (PodcastPage?) -> Flow<PodcastPage> {
        val session = innerTube.sessionSnapshot()
        return { initial ->
            flow {
                requireCurrentSession(session)
                emitAll(pages(podcastId, initialPage = initial))
            }
        }
    }

    fun pages(
        podcastId: String,
        savedEpisodes: List<EpisodeItem> = emptyList(),
        initialPage: PodcastPage? = null,
    ): Flow<PodcastPage> =
        flow {
            val session = innerTube.sessionSnapshot()
            require(initialPage == null || initialPage.podcast.id == podcastId)
            val key = session to podcastId
            val now = Clock.System.now().toEpochMilliseconds()
            val cached =
                synchronized(cacheLock) {
                    firstPages.entries.removeAll { it.key.first != session || now - it.value.first >= 5 * 60_000L }
                    firstPages[key]?.second
                }
            val first =
                initialPage ?: cached ?: run {
                    val response = innerTube.browse(YouTubeClient.WEB_REMIX, browseId = podcastId, setLogin = true)
                    check(response.status.isSuccess()) { "Podcast browse failed with HTTP ${response.status.value}" }
                    val parsed =
                        withContext(responseDecodeDispatcher) {
                            YouTubePodcastParser.parsePodcast(
                                response.bodyLimited<BrowseResponse>(FEED_RESPONSE_LIMIT),
                                podcastId,
                                emptyList(),
                            )
                        }
                    requireCurrentSession(session)
                    synchronized(cacheLock) {
                        firstPages[key] = now to parsed
                        while (firstPages.size > 8) firstPages.remove(firstPages.keys.first())
                    }
                    parsed
                }
            val savedById = savedEpisodes.associateBy { it.id }
            val decorated =
                first.copy(
                    episodes =
                        first.episodes.map { episode ->
                            savedById[episode.id]?.let { episode.copy(saved = true, playlistSetVideoId = it.playlistSetVideoId) } ?: episode
                        },
                )
            requireCurrentSession(session)
            emitAll(
                YouTubePodcastParser.pages(decorated, savedEpisodes) { token ->
                    requireCurrentSession(session)
                    val next = innerTube.browse(YouTubeClient.WEB_REMIX, continuation = token, setLogin = true)
                    check(next.status.isSuccess()) { "Podcast continuation failed with HTTP ${next.status.value}" }
                    withContext(responseDecodeDispatcher) {
                        next.bodyLimited<BrowseResponse>(FEED_RESPONSE_LIMIT)
                    }.also { requireCurrentSession(session) }
                },
            )
        }

    suspend fun latestEpisode(podcastId: String): EpisodeItem? =
        pages(podcastId)
            .firstOrNull { it.episodes.isNotEmpty() }
            ?.episodes
            ?.firstOrNull()

    suspend fun getPodcast(
        podcastId: String,
        initialPage: PodcastPage? = null,
    ): PodcastPage? =
        try {
            val session = innerTube.sessionSnapshot()
            val savedEpisodes = getSavedEpisodes(null)
            requireCurrentSession(session)
            val episodes = mutableListOf<EpisodeItem>()
            var last: PodcastPage? = null
            try {
                pages(podcastId, savedEpisodes, initialPage).collect { page ->
                    episodes.addAll(page.episodes)
                    last = page
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (last == null) throw e
            }
            last?.copy(episodes = episodes.toList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            YtLogger.e(TAG, "getPodcast failed type=${e::class.simpleName ?: "unknown"}")
            null
        }

    suspend fun setPodcastSaved(
        podcastId: String,
        saved: Boolean,
    ): Boolean =
        try {
            // Podcast browse IDs use MPSP as an alias; like endpoints require the underlying PL playlist ID.
            val playlistId = podcastLikePlaylistId(podcastId)
            val response =
                if (saved) {
                    innerTube.likePlaylist(YouTubeClient.WEB_REMIX, playlistId)
                } else {
                    innerTube.unlikePlaylist(YouTubeClient.WEB_REMIX, playlistId)
                }
            check(response.status.isSuccess()) { "Podcast save failed with HTTP ${response.status.value}" }
            synchronized(cacheLock) { firstPages.keys.removeAll { it.second == podcastId } }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            YtLogger.e(TAG, "setPodcastSaved failed type=${e::class.simpleName ?: "unknown"}")
            false
        }
}
