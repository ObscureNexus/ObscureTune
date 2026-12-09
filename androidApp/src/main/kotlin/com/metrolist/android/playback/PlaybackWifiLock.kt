package com.metrolist.android.playback

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import androidx.annotation.MainThread
import androidx.media3.common.Player
import androidx.media3.common.util.Clock
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.WifiLockManager

/** Keeps blocking Wi-Fi service calls off both the audio and application threads. */
@UnstableApi
@MainThread
internal class PlaybackWifiLock(
    context: Context,
) {
    private val thread = HandlerThread("ObscureTune:WifiLock").apply { start() }
    private val manager = WifiLockManager(context.applicationContext, thread.looper, Clock.DEFAULT)
    private val listeners = mutableMapOf<Player, Player.Listener>()
    private var closed = false

    init {
        manager.setEnabled(true)
    }

    fun attach(player: Player) {
        check(!closed)
        if (player in listeners) return
        val listener =
            object : Player.Listener {
                override fun onEvents(
                    player: Player,
                    events: Player.Events,
                ) {
                    update()
                }
            }
        listeners[player] = listener
        player.addListener(listener)
        update()
    }

    fun detach(player: Player) {
        listeners.remove(player)?.let(player::removeListener)
        update()
    }

    private fun update() {
        if (closed) return
        // Match Media3's network wake policy, including muted warming/crossfade players.
        manager.setStayAwake(
            listeners.keys.any {
                it.playWhenReady && (it.playbackState == Player.STATE_BUFFERING || it.playbackState == Player.STATE_READY)
            },
        )
    }

    fun close() {
        if (closed) return
        closed = true
        listeners.forEach { (player, listener) -> player.removeListener(listener) }
        listeners.clear()
        manager.setEnabled(false)
        // Drain the queued lock release before retiring its worker; never join from the UI thread.
        Handler(thread.looper).post { thread.quitSafely() }
    }
}
