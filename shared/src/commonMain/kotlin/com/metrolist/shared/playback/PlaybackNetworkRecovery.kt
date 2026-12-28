package com.metrolist.shared.playback

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.TimeSource

object PlaybackNetworkRecovery {
    // A gap this much longer than the check interval means the system suspended the app and no attempt could run.
    private const val MAX_CHECK_GAP_MS = 2_000L
    private const val CHECK_INTERVAL_MS = 250L

    // A stream that plays this long without a stall no longer needs a replacement.
    private const val RESUMED_MS = 10_000L
    private const val RESUME_STALL_MS = 1_000L

    // The reported position of a stalled song can creep by a few milliseconds, which is not playback.
    private const val MIN_ADVANCE_MS = 25L

    fun handles(category: PlaybackFailureCategory): Boolean =
        category == PlaybackFailureCategory.NETWORK || category == PlaybackFailureCategory.TIMEOUT

    fun handles(
        failure: PlaybackFailure,
        preparationCategory: PlaybackFailureCategory,
    ): Boolean = handles(preparationCategory) || (failure.isMediaSourceFailure && handles(failure.category))

    /**
     * Runs [recover] until it ends or the interrupted stream has resumed by itself. A replacement would then only take
     * bandwidth from the stream that plays. [keepStream] tells whether the stream can carry on, and gets it ready to
     * report its next failure.
     */
    suspend fun untilResumed(
        positionMs: () -> Long,
        keepStream: () -> Boolean,
        recover: suspend () -> Unit,
    ) = coroutineScope {
        val recovery = launch { recover() }
        val observer =
            launch {
                var previousMs = positionMs()
                var playedMs = 0L
                var stalledMs = 0L
                while (true) {
                    delay(CHECK_INTERVAL_MS)
                    val position = positionMs()
                    if (position - previousMs >= MIN_ADVANCE_MS) {
                        playedMs += CHECK_INTERVAL_MS
                        stalledMs = 0L
                    } else {
                        stalledMs += CHECK_INTERVAL_MS
                        if (stalledMs >= RESUME_STALL_MS) playedMs = 0L
                    }
                    previousMs = position
                    if (stalledMs == 0L && playedMs >= RESUMED_MS && keepStream()) {
                        recovery.cancel()
                        break
                    }
                }
            }
        recovery.join()
        observer.cancel()
    }

    suspend fun recover(
        isCurrent: () -> Boolean,
        connected: () -> Boolean,
        wantsPlayback: () -> Boolean,
        positionMs: () -> Long,
        onReconnecting: (Boolean) -> Unit,
        stateChanges: Flow<Unit>,
        timeSource: TimeSource = TimeSource.Monotonic,
        retry: suspend () -> Boolean,
    ): Boolean =
        coroutineScope {
            val clock = timeSource.markNow()
            var previousTime = 0L
            var previousPosition = positionMs()
            var stalledMs = 0L
            var nextAttemptMs = 0L
            var backoffMs = 1_000L
            var attempt: Deferred<Boolean>? = null
            var recovered = false
            val revision = MutableStateFlow(0L)
            val observer = launch(start = CoroutineStart.UNDISPATCHED) { stateChanges.collect { revision.value++ } }
            var pausedAttemptRevision = -1L
            try {
                while (true) {
                    val now = clock.elapsedNow().inWholeMilliseconds
                    if (attempt?.isCompleted == true) {
                        if (attempt.await()) {
                            recovered = true
                            break
                        }
                        attempt = null
                        nextAttemptMs = now + backoffMs
                        backoffMs = (backoffMs * 2).coerceAtMost(10_000L)
                    }
                    if (!isCurrent()) break
                    if (!wantsPlayback()) {
                        stalledMs = 0L
                        onReconnecting(false)
                        if (attempt != null) {
                            if (attempt.await()) {
                                recovered = true
                                break
                            }
                            attempt = null
                            pausedAttemptRevision = revision.value
                        }
                        val pausedRevision = revision.value
                        if (!connected() || pausedAttemptRevision == pausedRevision) {
                            revision.first { it != pausedRevision }
                            previousTime = clock.elapsedNow().inWholeMilliseconds
                            previousPosition = positionMs()
                            nextAttemptMs = 0L
                            continue
                        }
                        pausedAttemptRevision = pausedRevision
                    }
                    val position = positionMs()
                    val sinceLastCheckMs = (now - previousTime).coerceAtMost(MAX_CHECK_GAP_MS)
                    // Time without a connection is not a failed recovery; the stall limit counts only connected time.
                    stalledMs =
                        when {
                            !wantsPlayback() || position != previousPosition -> 0L
                            connected() -> stalledMs + sinceLastCheckMs
                            else -> stalledMs
                        }
                    previousTime = now
                    previousPosition = position
                    onReconnecting(stalledMs >= 1_000L)
                    if (stalledMs >= 120_000L) break
                    if (attempt == null && connected() && now >= nextAttemptMs) {
                        attempt =
                            async {
                                try {
                                    withTimeoutOrNull(30_000L) { retry() } == true
                                } catch (cancelled: CancellationException) {
                                    currentCoroutineContext().ensureActive()
                                    false
                                }
                            }
                    }
                    delay(CHECK_INTERVAL_MS)
                }
                recovered
            } finally {
                attempt?.cancel()
                observer.cancel()
                onReconnecting(false)
            }
        }
}
