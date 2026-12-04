/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.ahu

import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.viewmodels.currentLibraryAccountKey
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Where a collection stands against the account in this session. */
enum class PlaylistSyncState { CACHED, SYNCING, SYNCED, FAILED }

fun playlistSyncState(
    syncing: Boolean,
    failed: Boolean,
    synced: Boolean,
): PlaylistSyncState =
    when {
        syncing -> PlaylistSyncState.SYNCING
        failed -> PlaylistSyncState.FAILED
        synced -> PlaylistSyncState.SYNCED
        else -> PlaylistSyncState.CACHED
    }

data class PlaylistSyncSession(
    val accountKey: String,
    val generation: Long,
)

data class PlaylistSyncKey(
    val playlistId: String,
    val session: PlaylistSyncSession,
)

/** No display title or credentials are kept in the identity of a playlist refresh. */
object AhuPlaylistSync {
    private val lock = SynchronizedObject()
    private var activeSession: PlaylistSyncSession? = null
    private val mutableStates = MutableStateFlow<Map<PlaylistSyncKey, PlaylistSyncState>>(emptyMap())
    val states: StateFlow<Map<PlaylistSyncKey, PlaylistSyncState>> = mutableStates.asStateFlow()

    fun session(): PlaylistSyncSession = PlaylistSyncSession(currentLibraryAccountKey(), GlobalYouTube.accountSessionGeneration.value)

    fun key(playlistId: String): PlaylistSyncKey = PlaylistSyncKey(playlistId.removePrefix("VL"), session())

    fun invalidateSession() {
        synchronized(lock) { invalidateSessionLocked() }
    }

    private fun invalidateSessionLocked(): PlaylistSyncSession {
        val current = session()
        if (activeSession != current) {
            activeSession = current
            mutableStates.value = emptyMap()
        }
        return current
    }

    fun set(
        key: PlaylistSyncKey,
        syncing: Boolean = false,
        failed: Boolean = false,
        synced: Boolean = false,
    ) {
        synchronized(lock) {
            if (key.session != invalidateSessionLocked()) return@synchronized
            mutableStates.value = mutableStates.value + (key to playlistSyncState(syncing, failed, synced))
        }
    }
}
