package com.metrolist.shared.settings

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Local references only: deleting a folder never mutates its playlists. */
@Serializable
data class PlaylistFolder(
    val id: String,
    val name: String,
    val playlistIds: List<String> = emptyList(),
)

private val folderJson = Json { ignoreUnknownKeys = true }

fun decodePlaylistFolders(value: String): List<PlaylistFolder> =
    folderJson.decodeFromString<List<PlaylistFolder>>(value).also { folders ->
        require(folders.map { it.id }.distinct().size == folders.size)
        require(folders.all { it.id.isNotBlank() && it.name.isNotBlank() && it.playlistIds.distinct().size == it.playlistIds.size })
    }

fun encodePlaylistFolders(folders: List<PlaylistFolder>): String = folderJson.encodeToString(folders)
