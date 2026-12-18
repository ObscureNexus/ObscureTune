package com.metrolist.shared.youtube.playback

import com.metrolist.shared.youtube.logging.YtLogger
import kotlin.time.Clock

/**
 * Whether YouTube is reached over IPv4 only, network by network.
 *
 * A googlevideo link is tied to the address of the `player` request that minted it. That request and the media
 * fetch are different hosts on different connections, and OkHttp races IPv6 against IPv4 for each connection on its
 * own. On a dual-stack network the two can leave by different families, and the link answers 403 whichever client
 * minted it.
 *
 * Pinning YouTube to IPv4 everywhere would send every user through the shared carrier addresses, so it only happens
 * after a refused link: the same client is asked once more with YouTube pinned ([onLinkRefused]). If that link plays,
 * the network stays pinned ([onPlaybackSucceeded]); if it is refused too, IPv4 was not the cause and the network is
 * left alone for [TRIAL_COOLDOWN_MS]. Nothing is written to disk: the network key changes whenever Android rejoins a
 * network, so a pinned network is forgotten with it and costs one retry the next time.
 *
 * The approach follows the one described in BitChord (https://github.com/kushagrasinghx/BitChord, GPL-3.0).
 */
object YouTubeAddressFamily {
    private const val TAG = "YouTubeIPv4"
    private const val TRIAL_COOLDOWN_MS = 30 * 60 * 1000L
    private const val TRIAL_TIMEOUT_MS = 60 * 1000L
    private const val MAX_PINNED = 16

    private val youtubeDomains = listOf("googlevideo.com", "youtube.com", "youtubei.googleapis.com", "youtube-nocookie.com")

    /** The network in use, as an opaque key. Asked on every YouTube lookup, so it must stay cheap. */
    @Volatile
    var networkKey: () -> String = { PlaybackNetworkStateStore.current.scope }

    /** Drops the idle connections that were opened the other way; set by the HTTP client once it exists. */
    @Volatile
    var evictConnections: () -> Unit = {}

    private val lock = Any()
    private val pinned = LinkedHashSet<String>()
    private var trialKey: String? = null
    private var trialStartedAt = 0L
    private val noHelpAt = HashMap<String, Long>()

    fun isYouTubeHost(host: String): Boolean {
        val lower = host.lowercase()
        return youtubeDomains.any { lower == it || lower.endsWith(".$it") }
    }

    /** Whether YouTube goes over IPv4 only on the network in use. */
    fun ipv4Only(): Boolean {
        val key = networkKey()
        var expired = false
        val pin =
            synchronized(lock) {
                expireTrial()?.let {
                    pinned -= it
                    expired = true
                }
                key in pinned
            }
        if (expired) evictConnections()
        return pin
    }

    /**
     * A link was refused (HTTP 403). Returns true when the refusal is to be treated as a trial of IPv4: the caller asks
     * the same client again instead of marking it as failed. Returns false when the client is to blame.
     */
    fun onLinkRefused(): Boolean {
        val key = networkKey()
        val now = Clock.System.now().toEpochMilliseconds()
        val outcome =
            synchronized(lock) {
                expireTrial(now)?.let { pinned -= it }
                when {
                    trialKey == key -> {
                        trialKey = null
                        pinned -= key
                        noHelpAt[key] = now
                        Outcome.REFUSED_ON_IPV4
                    }

                    trialKey != null || key in pinned -> {
                        Outcome.NONE
                    }

                    noHelpAt[key]?.let { now - it < TRIAL_COOLDOWN_MS } == true -> {
                        Outcome.NONE
                    }

                    else -> {
                        pinned += key
                        trialKey = key
                        trialStartedAt = now
                        Outcome.STARTED
                    }
                }
            }
        when (outcome) {
            Outcome.STARTED -> {
                evictConnections()
                YtLogger.w(TAG, "link refused; asking again with YouTube on IPv4 only for this network")
            }

            Outcome.REFUSED_ON_IPV4 -> {
                evictConnections()
                YtLogger.w(TAG, "refused over IPv4 too; the address family is not the cause on this network")
            }

            Outcome.NONE -> {
                Unit
            }
        }
        return outcome == Outcome.STARTED
    }

    /** Something played: a running trial succeeded, so the network stays on IPv4. */
    fun onPlaybackSucceeded() {
        val confirmed =
            synchronized(lock) {
                val key = trialKey ?: return
                trialKey = null
                while (pinned.size > MAX_PINNED) pinned -= pinned.first()
                key
            }
        YtLogger.w(TAG, "IPv4 fixed the refusal; YouTube stays on IPv4 for this network (${confirmed.hashCode().toUInt().toString(16)})")
    }

    /**
     * IPv4 could not connect on a pinned network: the network may have lost its IPv4 route, and a pinned family without
     * a route would cost every track.
     */
    fun onConnectFailed(host: String) {
        if (!isYouTubeHost(host)) return
        val key = networkKey()
        synchronized(lock) {
            if (key !in pinned) return
            pinned -= key
            if (trialKey == key) trialKey = null
            noHelpAt[key] = Clock.System.now().toEpochMilliseconds()
        }
        YtLogger.w(TAG, "IPv4 could not connect to $host; YouTube is back on either family here")
    }

    /** Ends a trial that never produced a result (the track was skipped, the app was closed); under the lock. */
    private fun expireTrial(now: Long = Clock.System.now().toEpochMilliseconds()): String? {
        val key = trialKey ?: return null
        if (now - trialStartedAt < TRIAL_TIMEOUT_MS) return null
        trialKey = null
        return key
    }

    private enum class Outcome { STARTED, REFUSED_ON_IPV4, NONE }
}
