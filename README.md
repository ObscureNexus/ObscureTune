<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="ObscureTune app icon" width="160" height="160" />
</p>

<h3 align="center"><a href="https://github.com/ObscureNexus/ObscureTune">ObscureTune</a></h3>

<p align="center">A YouTube Music player for Android that puts everything essential in view at once.</p>

<p align="center">
  <a href="https://github.com/ObscureNexus/ObscureTune/releases/latest"><img src="https://img.shields.io/github/v/release/ObscureNexus/ObscureTune?label=release&color=0f62fe" alt="Latest release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-GPL--3.0-0f62fe" alt="Licence: GPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-24a148" alt="Android 7.0 and newer" />
</p>


ObscureTune is an Android player for YouTube Music, built for tablets, car head units and phones. It is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), with a flat Carbon-inspired interface, configurable controls and two or three panes on wide screens.

**[Download the latest APK](https://github.com/ObscureNexus/ObscureTune/releases/latest)** · Android 7.0 or newer · [Screenshots and demo](docs/GALLERY.md)

![Library, queue and player side by side on a tablet](docs/media/library-three-panes.webp)

![Queue and the Codecs tab: codec, bitrate, buffer, download rate and network](docs/media/codecs-tab.webp)

![The queue in the phone layout](docs/media/phone-queue.webp)

<details>
<summary><b>Screenshot gallery</b></summary>

<br />

![A short tour: the player tabs Related and Codecs, then the library column folded away and back](docs/media/three-panes-tour.webp)

![Choose the function of each player button](docs/media/player-buttons.webp)

![Switching themes under Display: Carbon with its light variant, MS-DOS Editor, GameBoy Classic Light, Hacker Green, E-Ink, Mutagen Ooze](docs/media/themes.webp)

![Carbon dark and light, Mutagen Ooze, fairyfloss, Kawaii dark and light, Dracula, AMOLED black, Pink Bow](docs/media/themes-overview.webp)

![The queue and its search field on a phone](docs/media/phone.webp)

</details>

## Layout and controls

- **Two or three panes:** keep the library, queue and player visible together, or fold the library away so the queue and player share the window. Mirror the panes to put the player on the left. The large-screen profile supports this from 640 dp of window width, with automatic detection and a manual override.
- **A phone layout too:** the same flat lists and themes in one column, with a mini player and a full-screen player. A split-screen player is available for narrow windows.
- **Ten configurable player buttons:** assign seventeen actions, including playback, shuffle, repeat, radio, like, song actions, download, share, sleep timer, speed and private session. The Download button reflects the current download state.
- **Touch or keys:** tap and swipe the cover to control playback, tracks and volume; bind keyboard or steering-wheel key events to actions. Keyboard and D-pad navigation have visible focus rings, and focused text fields receive typing first.
- **A queue you can work with:** drag to reorder, swipe to remove with undo, search within the queue and jump to the playing song. The full-screen player opens on Queue and supports swiping between tabs.
- **Player tabs:** Cover, Lyrics with timing offset and the lyrics menu, Codecs with live stream details, Related, Comments and Video where available. Comments are read-only and can be switched off.

## Playback, library and downloads

- **Listen with or without an account:** search and play songs, albums, playlists and artists with background playback and no ads; sign in for your YouTube Music library, liked songs and history.
- **Audio controls:** MetroEQ presets and AutoEQ, volume boost up to +12 dB, loudness normalisation, gapless album playback and crossfade. Choose separate quality levels for mobile data and downloads.
- **Save a queue for later:** keep up to twenty named queues, preserving their displayed track order and the track that was playing, so you can return to a shuffled playlist.
- **Organise playlists:** choose Manual sorting and drag covers to set your library order. Create local playlist folders shown directly in the library, reorder their contents and play or shuffle them from their entries. [Folder guide](docs/playlist-folders.md).
- **Local library first:** stored library data appears immediately, with sync indicators. A slow playlist refresh falls back to the stored copy after eight seconds; eligible playlists refresh on an unmetered connection.
- **Offline listening:** a downloaded-only library filter, Wi-Fi-only downloads and an offline mode. Save downloads in private storage, the shared music folder or a chosen folder, including an SD card offered by the system picker.
- **SD-card storage:** choose removable storage for downloads and the audio cache in Settings → Storage. Existing downloads move to the selected location; new cache files use it too. Android removes app-specific files on uninstall; choose a custom folder for downloads you want to keep. [Storage details](docs/audio-cache.md#removable-storage-on-android).
- **Useful playlist shortcuts:** sort by listening time, keep Play next tracks in insertion order, and find the last playlist used first and already selected when adding another song.
- **Shared backup folder:** sync library and settings through Syncthing, with confirmation before restoring from another device. Backups include most saved service credentials, no audio files, and are not encrypted by ObscureTune.
- **Private session:** pause local listening history, YouTube history sync and scrobbling while it is active.

## Head units and customisation

- **Car settings in one place:** resume on start, start volume, night dimming, day/night themes and a screen saver with cover, title and clock. Pause for navigation prompts is available on Android 8.0 or newer.
- **Playback through signal drops:** a large buffer and song cache are enabled by default. Fully cached tracks remain playable within the cache limit; explicit downloads keep the tracks you choose. An IPv4 preference is available for networks with unreliable IPv6.
- **Fifteen preset themes:** Carbon, Mutagen Ooze, GitHub, Gruvbox Material, Tokyo Night, Dracula, fairyfloss, Kawaii, Pink Bow, AMOLED black, MS-DOS Editor, FakeDonald's, GameBoy Classic Light, Hacker Green and E-Ink. Five have light variants.
- **Edit the palette:** change individual theme colours by hex value with a live preview and a reset option. Each theme keeps its own changes; colours are not generated from the cover.
- **Adjust the density:** three list densities, three text sizes and touch targets of 56, 64 or 72 dp. Retro typefaces are optional if you prefer IBM Plex Sans.
- **Lite mode:** disables animated covers, screen transitions and loading shimmer, and reduces cover-image memory use. Image-cache changes apply after restarting.
- **Optional services:** enable lyrics, Listen Together, Device Connect, Discord status, Last.fm or ListenBrainz scrobbling, playlist import, music recognition and SponsorBlock under *Legacy features*. These are off by default; the separate comments tab is on by default.

## What changes from Metrolist?

Metrolist supplies most of the playback, library and YouTube Music connection. This fork changes how those capabilities are presented and adds controls for wide screens and head units.

| Area | Changes in ObscureTune |
| --- | --- |
| Interface | Flat ruled lists, Carbon icons and IBM Plex Sans; collapsible and mirrored panes, side-panel menus on wide screens. |
| Player | Configurable button positions, cover gestures, stream diagnostics, saved queues and keyboard bindings. |
| Appearance | Preset and editable palettes replace Material themes and cover-generated colours; density and touch targets are adjustable. |
| Head units | Large buffer and cache by default, mobile-data quality, resume/start-volume controls and night settings. |
| Defaults | Optional integrations start off; comments have their own switch and start on. No analytics or crash reports. |
| Backups and updates | A shared backup folder with confirmed restore; optional checks and installation for this project's releases. |
| Scope | Android only. Desktop/iOS targets, Wrapped, statistics screens, alternative app icons and the font-selection page are removed. |

See the [full feature guide](docs/FEATURES.md), [playback notes](docs/PLAYBACK.md) and [fork change log](docs/AHU_FORK.md) for details.

## Install and update

Download an APK from [Releases](https://github.com/ObscureNexus/ObscureTune/releases), check its SHA-256 sum and install on Android 7.0 or newer. The release package `com.obscure.tune` installs alongside Metrolist; debug builds use `com.obscure.tune.debug`.

The update check is on by default under *Settings → Updates* and can be switched off there; automatic installation is a separate option and is off by default. Updates require the same application ID and signing key. See the [installation guide](docs/install/README.md) or [build from source](docs/BUILD.md).

## Links and credits

[Feature guide](docs/FEATURES.md) · [Gallery](docs/GALLERY.md) · [Build guide](docs/BUILD.md) · [Developer documentation](docs/README.md) · [Report a problem](https://github.com/ObscureNexus/ObscureTune/issues)

No analytics and no crash reports. ObscureTune is not affiliated with YouTube, Google, IBM or the Metrolist project. Contact: [info@obscurenexus.com](mailto:info@obscurenexus.com).

[GPL-3.0](LICENSE). Based on Metrolist and its [contributors' work](AUTHORS.md), with InnerTubeX for the YouTube connection. [Privacy, third-party credits, terms and contact](docs/PROJECT_INFO.md).
