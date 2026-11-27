/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Where a playlist that is playing stands against the account: from the local copy, refreshing, or current. */
enum class PlaylistSyncState { CACHED, SYNCING, SYNCED, FAILED }

/**
 * Sync state of the playlists started from the local copy, keyed by queue title (the queue only knows its
 * source by title). The queue header reads it to grey out, animate or colour its sync symbol.
 */
object AhuPlaylistSync {
    private val mutableStates = MutableStateFlow<Map<String, PlaylistSyncState>>(emptyMap())
    val states: StateFlow<Map<String, PlaylistSyncState>> = mutableStates.asStateFlow()

    fun key(title: String): String = title.trim().lowercase()

    fun set(
        title: String,
        state: PlaylistSyncState,
    ) {
        mutableStates.value = mutableStates.value + (key(title) to state)
    }
}
