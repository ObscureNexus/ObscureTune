/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.playback

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.refreshStoredPlaylist
import com.metrolist.shared.model.isSyncablePlaylistId
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.mp.KoinPlatform
import timber.log.Timber
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

/**
 * Keeps the playlists of the library up to date on an unmetered connection, so that starting one finds a current
 * local copy (see `AhuPlaylistSync`). Runs a few at a time, the stalest first, and only while the setting is on.
 */
internal object PlaylistPrefetcher {
    private const val START_DELAY_MS = 60_000L
    private const val INTERVAL_MS = 30 * 60_000L
    private const val BETWEEN_MS = 2_000L
    private const val PER_RUN = 10
    private val stale = 6.hours

    fun start(
        context: Context,
        scope: CoroutineScope,
    ) {
        scope.launch {
            delay(START_DELAY_MS)
            while (true) {
                if (Settings.shared.prefetchPlaylists && unmetered(context)) run(context)
                delay(INTERVAL_MS)
            }
        }
    }

    private fun unmetered(context: Context): Boolean {
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val caps = connectivity.getNetworkCapabilities(connectivity.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) && PlaybackNetworkStateStore.current.connected
    }

    private suspend fun run(context: Context) {
        try {
            val database = KoinPlatform.getKoin().get<MusicDatabase>()
            val cutoff =
                Clock.System
                    .now()
                    .minus(stale)
                    .toLocalDateTime(TimeZone.UTC)
            val due =
                database
                    .dao()
                    .allPlaylists()
                    .first()
                    .filter { !it.isLocal && it.bookmarkedAt != null && it.browseId?.isSyncablePlaylistId() == true }
                    .filter { (it.lastUpdateTime ?: cutoff) <= cutoff }
                    .sortedBy { it.lastUpdateTime }
                    .take(PER_RUN)
            for (playlist in due) {
                if (!Settings.shared.prefetchPlaylists || !unmetered(context)) return
                database.refreshStoredPlaylist(GlobalYouTubeRepository.instance, playlist.id)
                delay(BETWEEN_MS)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.tag("PlaylistPrefetcher").w(e, "refresh failed")
        }
    }
}
