# Playback errors and timers

## Error policy

`Settings.autoSkipNextOnError` defaults to false. All players try bounded recovery first. A terminal failure pauses on the failed occurrence and keeps retry controls available, including for local or downloaded audio.

When enabled, automatic advance requires active playback intent, network availability and an eligible failure. Repeat-one, pause, offline state and network/timeout errors stop instead. `PlaybackFailureAutoSkip.kt` limits consecutive skips to three; 30 seconds of healthy media progress rearms the budget.

Room guests and Device Connect followers do not change the host queue after a local failure. Failed preloads and renewals preserve the current song. Android publishes a terminal media-session error only when playback stops so an allowed advance retains its notification.

Android and desktop begin bounded SABR recovery when the producer fails, while buffered audio can still play. Replacements warm up muted and follow the current position before handoff. SABR can continue with pending attestation while media arrives within InnerTubeX's protection retry limits. A terminal attestation failure excludes that profile through the same recovery policy.

On Android, when a stream that stalled plays again for 10 seconds and its load has not failed, recovery stops and drops the replacement it was preparing, so the two do not share a slow link. A later stall starts recovery again. A failure at least 30 seconds after the previous one, or 30 seconds of playback further on, gets a new recovery budget. Time during which the system suspended the app does not count towards the stall limits.

A cached copy that ends well before both its container duration and the song duration is incomplete and is fetched again.

Android video-mode switches use bounded recovery when replacement preparation fails. Stream recovery derives audio/video mode from the failed resource, so a failure before the video toggle finishes committing still requests video.

On Android, an offload AudioTrack that stops advancing its playback head after entering offload sleep is switched to PCM after two seconds. Android also disables offload when Media3 resets a stalled offloaded track or reports that one never started. An offload failure is remembered for the current system build, so offload is tried again after a system update. The 12-second playback watchdog remains the fallback for other output stalls. It ignores a buffering player that has no audio ready, because that player is waiting for the network. The last two seconds of a song are the exception: if they do not arrive within 12 seconds, the song finishes and the queue moves on. When an output stalls after its load failed or while it has less than a second of audio, recovery handles the load failure.

## Android track transitions

When crossfade is disabled, or same-album gapless is enabled for consecutive tracks on one album, Android adds the resolved next audio source to the active ExoPlayer playlist before the current track ends. ExoPlayer handles the boundary without replacing the player or its audio session. Per-stream metadata selects both normalization attenuation and boost for queued PCM. Player volume applies only user, sleep timer and crossfade gains. Offload requires gapless support and stays disabled when either queued track needs normalization.

After a native handover, Android removes finished playlist items before queue promotion. The active player holds only the current source and, while preloading, the next source.

Cancellation after a native handover commits the playing track's identity, resource, reporter and queue occurrence together. Both normal promotion and cancellation preserve current queue title and artist edits. If that occurrence is no longer the intended next item, Android restores the previous track.

Other crossfades keep separate players and their gain ramps. Same-album gapless transitions use the playlist path and do not ramp, even when crossfade is enabled. Video, live streams and tracks restored at a nonzero position keep the separate-player preload path. Queue edits, repeat-one and end-of-song sleep timers cancel the queued source.

On Android, `MusicService.seekTo` cancels an active crossfade and leaves an unstarted preload queued. A ready preload is discarded before EOF or crossfade handoff if its requested audio/video mode no longer matches the current settings.

## Seek diagnostics

Export the playback log immediately after a jump. Android's 500-event buffer records `Android seek requested.` separately from `Android native position discontinuity.`. Compare source, player ID, queue request and playback instance with preparation and recovery events.

Lyrics taps include line indices, timestamps and offsets. Media-session seeks identify the command. Warm replacements remain muted until the outgoing player releases, while intentional crossfades keep their gain ramps.

Android keeps silent preloads out of system audio-effect session registration. A secondary player uses its own session ID and registers when overlap starts or when it becomes the primary player, which then adopts that ID. Silent preparation and cancellation send no effect-session broadcasts.

Seek-bar release requires a changed value and the same song and duration as the gesture. Track/duration changes cancel pending gestures. Unknown-duration and live tracks cannot use the shared scrubber.

## SponsorBlock

The shared observer sends a four-character SHA-256 prefix to the [SponsorBlock API](https://wiki.sponsor.ajay.app/w/API_Docs#GET_/api/skipSegments/:sha256HashPrefix) and matches video IDs locally. Invalid ranges and non-skip actions are ignored. Network failure does not interrupt playback. [SponsorBlock data](https://sponsor.ajay.app/) uses [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/).

## Sleep timer

The shared dialog accepts one minute through 23 hours and 59 minutes. Saved defaults include duration, finish-current-song and fade. Reset uses those defaults or 15 minutes with both options off. Closing the dialog keeps an active timer running; canceling stops it and restores gain.

Finish current song arms an end-of-song stop when the countdown expires and cancels crossfade. Fade applies to the final song. Unknown duration keeps full gain until a duration or end event is available. Desktop uses a wall-clock countdown, including suspension time.

## Verification

Run affected [platform checks](checks.md#platform-checks). Check both error-setting values, repeat modes, pause, local audio, synchronized playback and retry. For timers, check cancellation, unknown duration, crossfade and background/suspend behavior on each affected platform.

FCast v3 subscribes to media-end events and matches their media URL to the loaded item before advancing the queue. Older receivers retain playback-update completion detection. Stop keeps late playback updates from reactivating the item; Play reloads stopped media at the latest requested seek position. Verify end-to-next, Stop then Play, and seeking before replay on a receiver.

The Android and desktop cast proxy checks upstream byte offsets, total size and declared body length before sending success headers. Invalid or missing range metadata and unknown or mismatched lengths return HTTP 502. A complete HTTP 200 response is accepted only for requests starting at byte zero and must match the media's total size; the proxy forwards only the requested prefix.

Desktop Radio retains the initial page continuation and its recommendation mode for autoplay. Android persists explicit chip selection separately from the default selected chip, so restoring a queue keeps the chosen feed.

A seek during FCast startup updates the pending position used to accept receiver reports. This also applies when replay starts after Stop or an end event.

## Fork: playback buffer

The AHU fork adds the `bufferAhead` setting (Player and audio, Driving group). For HTTP audio, `PlaybackLoadControl` refills in bursts: with `NORMAL` it reloads below 20 s, buffers up to 90 s ahead and caps the allocator at 2 MB; with `LARGE` (fork default) it reloads below 60 s, buffers up to 240 s ahead and caps at 6 MB. Video targets are unchanged. The values are read on every load decision, so a change applies without recreating the player. The next-track preload (`NEXT_TRACK_PRELOAD_DELAY_MS`, 5 s into the current track) is unchanged. The preloaded next track uses the same limits: a same-album gapless item joins the active player's playlist, and any other preload runs on a secondary player built with the same `PlaybackLoadControl`, which has its own allocator, so peak memory during a preload is about twice the byte cap. `songCacheEnabled` defaults to on in the fork.

## Playback measures

Technical measures for steady playback on a moving, unreliable connection. Items marked *fork* were added or changed in ObscureTune; the others come from Metrolist. Back to the [README](../README.md).

- **Next track is loaded ahead** (Metrolist): shortly after a track starts, the following track is resolved and buffered, so the change does not wait for the network.
- **Gapless and crossfade** (Metrolist): consecutive tracks of one album can be joined without a gap, otherwise a second player crossfades. A prepared next track is discarded if the audio mode changed in the meantime.
- **Large buffer by default** (*fork*): the player reloads below 60 s and buffers up to 240 s ahead, with a 6 MB allocator cap. A "Normal" setting restores the upstream values (20 s, 90 s, 2 MB). The change applies live, and the prepared next track uses the same limits.
- **Song cache on by default** (*fork*): fully cached tracks stay playable when the signal drops, within the cache size limit; explicit downloads are kept.
- **Playlist refresh on Wi-Fi** (*fork*): every 30 minutes, up to ten library playlists older than six hours are refreshed on an unmetered connection.
- **Stored copy first** (*fork*): library and playlists open from the device copy; if the network is slow, a playlist falls back to the stored copy after 8 seconds.
- **Offline mode and "download only on Wi-Fi"** (*fork* settings).
- **Prefer IPv4** (*fork*, off by default): sorts IPv4 addresses first for networks where IPv6 is flaky.
- **Live status** (*fork*): the Codecs tab shows the buffer ahead, the recent download rate, the boost and the network type.
- **Not done on purpose:** tunnelled playback (video only and in conflict with the equalizer) and a different network stack (no measurable gain, one more dependency).
