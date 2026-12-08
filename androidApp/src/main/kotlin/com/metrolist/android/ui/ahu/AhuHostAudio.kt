/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.ahu

import android.content.Context
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.metrolist.android.playback.AudioCacheManager
import com.metrolist.android.playback.SongDownloadManager
import com.metrolist.android.ui.component.rememberMetroEqProfilePicker
import com.metrolist.android.ui.download.rememberDownloadPermissionGate
import com.metrolist.android.ui.menu.rememberRemoveFromSourcePlaylist
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.could_not_queue_download
import com.metrolist.shared.generated.resources.download_not_found
import com.metrolist.shared.generated.resources.queued_song
import com.metrolist.shared.generated.resources.removed_download
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.ahu.AhuHostAudio
import com.metrolist.shared.ui.ahu.AhuHostDownloads
import com.metrolist.shared.ui.ahu.AhuSystemVolume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject

/** The Android side of the audio panel: the media stream volume and the equalizer profile picker. */
@Composable
internal fun rememberAhuHostAudio(addToPlaylist: (List<SongItem>) -> Unit): AhuHostAudio {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val downloadManager: SongDownloadManager = koinInject()
    val audioCache: AudioCacheManager = koinInject()
    val requireNotifications = rememberDownloadPermissionGate()
    val downloads =
        remember(context, scope, downloadManager, audioCache, requireNotifications) {
            object : AhuHostDownloads {
                override fun observeDownloaded(songId: String): Flow<Boolean> = audioCache.observeDownloaded(songId)

                override fun toggle(
                    song: SongItem,
                    downloaded: Boolean,
                ) {
                    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                    if (downloaded) {
                        scope.launch {
                            val removed = downloadManager.removeDownload(song)
                            toast(getString(if (removed) Res.string.removed_download else Res.string.download_not_found))
                        }
                    } else {
                        requireNotifications {
                            scope.launch {
                                val ok = downloadManager.download(song)
                                toast(
                                    if (ok) {
                                        getString(
                                            Res.string.queued_song,
                                            song.title,
                                        )
                                    } else {
                                        getString(Res.string.could_not_queue_download)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    return remember(context, addToPlaylist, downloads) {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        AhuHostAudio(
            systemVolume =
                object : AhuSystemVolume {
                    override val max: Int = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

                    override fun current(): Int = manager.getStreamVolume(AudioManager.STREAM_MUSIC)

                    override fun set(level: Int) = manager.setStreamVolume(AudioManager.STREAM_MUSIC, level.coerceIn(0, max), 0)
                },
            rememberProfilePicker = { onPicked -> rememberMetroEqProfilePicker(onPicked) },
            addToPlaylist = addToPlaylist,
            downloads = downloads,
            removeFromQueuePlaylist = { songs -> rememberRemoveFromSourcePlaylist(songs) },
        )
    }
}
