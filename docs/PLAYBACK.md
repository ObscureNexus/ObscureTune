# Playback engineering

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
