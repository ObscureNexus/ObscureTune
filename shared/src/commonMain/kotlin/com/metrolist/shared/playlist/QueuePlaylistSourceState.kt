package com.metrolist.shared.playlist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The id of the playlist the running queue was loaded from, for menus that offer to remove a song from it. */
object QueuePlaylistSourceState {
    private val mutableId = MutableStateFlow<String?>(null)
    val playlistId: StateFlow<String?> = mutableId.asStateFlow()

    fun set(id: String?) {
        mutableId.value = id
    }
}
