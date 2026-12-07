/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.playback

import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** The few fields of a song that are needed to show it again and to play it. */
@Serializable
data class SavedQueueSong(
    val id: String,
    val title: String,
    val thumbnail: String? = null,
    val artists: List<ArtistTiny> = emptyList(),
    val duration: Long? = null,
    val isExplicit: Boolean = false,
    val musicVideoType: String? = null,
)

@Serializable
data class SavedQueue(
    val id: String,
    val name: String,
    val savedAt: Long,
    /** Position of the playing track when the queue was saved. */
    val index: Int,
    val songs: List<SavedQueueSong>,
)

/**
 * Queues the user keeps for later, stored as one JSON text in the settings. Only the songs are kept (in the order shown),
 * so a shuffled queue comes back in the same order and tracks already played are not added again.
 */
object SavedQueues {
    const val MAX_QUEUES = 20
    const val MAX_SONGS = 500

    private val json = Json { ignoreUnknownKeys = true }

    fun load(): List<SavedQueue> =
        runCatching { json.decodeFromString<List<SavedQueue>>(Settings.shared.savedQueuesJson.ifBlank { "[]" }) }
            .getOrDefault(emptyList())

    /** Adds a queue at the top. Returns null when [songs] is empty or the limit of [MAX_QUEUES] is reached. */
    fun save(
        name: String,
        songs: List<SongItem>,
        index: Int,
        now: Long,
    ): SavedQueue? {
        val saved = songs.filterNot { it.isUnavailable }.take(MAX_SONGS).map { it.toSaved() }
        val current = load()
        if (saved.isEmpty() || current.size >= MAX_QUEUES) return null
        val playable = songs.take(index.coerceAtLeast(0)).count { !it.isUnavailable }
        val queue =
            SavedQueue(
                id = "q$now",
                name = name.trim().ifEmpty { saved.first().title },
                savedAt = now,
                index = playable.coerceAtMost(saved.lastIndex),
                songs = saved,
            )
        write(listOf(queue) + current)
        return queue
    }

    fun delete(id: String) = write(load().filterNot { it.id == id })

    private fun write(queues: List<SavedQueue>) {
        Settings.shared.savedQueuesJson = json.encodeToString(queues)
    }
}

private fun SongItem.toSaved() = SavedQueueSong(id, title, thumbnail, artists, duration, isExplicit, musicVideoType)

fun SavedQueueSong.toSongItem() =
    SongItem(
        id = id,
        title = title,
        thumbnail = thumbnail,
        artists = artists,
        album = null,
        duration = duration,
        isExplicit = isExplicit,
        musicVideoType = musicVideoType,
    )
