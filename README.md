<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="ObscureTune app icon" width="160" height="160" />
</p>

<h1 align="center"><a href="https://github.com/ObscureNexus/ObscureTune">ObscureTune</a></h1>

<p align="center"><strong>Everything in sight. Nothing in the way.</strong></p>

<p align="center">An unofficial YouTube Music player for Android, built around information density, persistent context and direct control.</p>

<p align="center">
  <a href="https://github.com/ObscureNexus/ObscureTune/releases/latest"><img src="https://img.shields.io/github/v/release/ObscureNexus/ObscureTune?label=release&color=0f62fe" alt="Latest release" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-GPL--3.0-0f62fe" alt="Licence: GPL-3.0" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-24a148" alt="Android 7.0 and newer" />
</p>

ObscureTune is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), designed for tablets, Android car head units and phones. It combines a flat Carbon-inspired interface with configurable controls, flexible layouts and playback options for unreliable connections.

- **Three panes on wide screens:** library, queue and player side by side; one column with a player sheet on phones.
- **Direct control:** ten assignable player buttons, cover gestures, keyboard and D-pad navigation.
- **Player tabs:** cover, queue, lyrics with timing offset, codecs, related songs, comments with replies and likes, and video, each with a maximize button.
- **Live playback diagnostics:** codec, bitrate, buffer, download rate and network in the Codecs tab.
- **Sound:** equalizer with presets and AutoEQ, volume boost up to +12 dB, loudness normalisation, crossfade and gapless playback.
- **Queue:** drag-and-drop, fuzzy search that ignores accents ("bljn" finds "Billie Jean") and up to twenty saved queues.
- **Library and downloads:** library and playlists are cached on the device and open instantly from the stored copy, even on a slow network; manual playlist order and local playlist folders; downloads to private storage, a folder or an SD card, a downloaded-only filter and Wi-Fi-only downloads.
- **Android head units:** touch targets of 56, 64 or 72 dp, configurable keyboard and steering-wheel keys, night dimming, a screen saver, resume on start with a start volume, and a lite mode for older devices.
- **Built for weak connections:** large buffer, song cache and offline mode.
- **Backup:** library and settings synchronised through a shared folder such as Syncthing.
- **Optional integrations:** lyrics providers, Listen Together, Device Connect, casting, Discord presence, Last.fm and ListenBrainz scrobbling, playlist import, music recognition and SponsorBlock, all off until you switch them on.

**[Download the latest APK](https://github.com/ObscureNexus/ObscureTune/releases/latest)** · [Installation guide](docs/install/README.md) · [Screenshots and demo](docs/GALLERY.md) · [Report a problem](https://github.com/ObscureNexus/ObscureTune/issues)

![Library, queue and player side by side on a tablet](docs/media/library-three-panes.webp)

![Queue and the Codecs tab: codec, bitrate, buffer, download rate and network](docs/media/codecs-tab.webp)

![The queue in the phone layout](docs/media/phone-queue.webp)

<details>
<summary><b>Screenshot gallery</b></summary>

![A short tour: player tabs and collapsible library](docs/media/three-panes-tour.webp)

![Choose the function of each player button](docs/media/player-buttons.webp)

![Switching themes under Display](docs/media/themes.webp)

![Theme overview](docs/media/themes-overview.webp)

![Queue search on a phone](docs/media/phone.webp)

</details>

## Contents

- [Overview and design philosophy](#overview-and-design-philosophy)
- [Features](#features)
- [Layout and design](#layout-and-design)
- [Android head units and tablets](#android-head-units-and-tablets)
- [Playback reliability and engineering](#playback-reliability-and-engineering)
- [Build from source](docs/BUILD.md)
- [Project layout](docs/development.md)
- [Differences from Metrolist](#differences-from-metrolist)
- [Documentation](#documentation)
- [Project information](#project-information)

## Overview and design philosophy

ObscureTune lets you search, play and queue music from YouTube Music, with or without signing in, and download tracks for offline listening. The playback engine, YouTube Music integration and most of the library code come from Metrolist. ObscureTune takes a different approach to the interface, input methods, large-screen layouts and default settings.

The design follows six principles: information over decoration, persistent context over nested navigation, direct access over additional taps, configurable controls over fixed workflows, consistent colours over artwork-generated palettes, and optional integrations over unnecessary background activity.

On phones, the same structured lists, themes and controls are available in a single-column layout with bottom navigation and a player sheet. With the large-screen profile enabled and a window at least 640 dp wide, the library, queue and player can be shown together. A phone in landscape can use this layout by selecting the large-screen option under Display → Layout profile.

The goal is not to replace Metrolist, but to offer an alternative for users who prefer dense interfaces and persistent controls.

## Features

### Playback

- Search YouTube Music and play songs, albums, playlists and artists, with background playback and no ads.
- Sign in to see your library, playlists, liked songs and history; or use the app without an account.
- Queue with drag handles, swipe-to-remove with undo, search and a shortcut to jump to the playing song.
- Save up to twenty named queues, preserving displayed track order and the track that was playing, including shuffled playlists.
- Equalizer (MetroEQ, with presets and AutoEQ), volume boost of up to +12 dB, loudness normalisation and crossfade.
- Large buffer option for dropouts such as tunnels. The song cache is on by default, so fully cached tracks keep playing when the signal is lost; the cache has a size limit, so download the tracks you want to keep.
- Player tabs include Cover, Queue (full screen), Lyrics with timing offset and the lyrics menu, Codecs, Related, Comments and Video where available. The Comments tab shows replies and the comments you liked or the creator hearted; it is on by default and can be switched off. Like, Reply and posting your own comment need the Write comments switch (off by default) and a signed-in account.
- Separate audio quality settings for mobile data and downloads (Settings → Playback).
- A private session: one button or menu entry pauses the local listening history, the YouTube history sync and scrobbling until you switch it off. Playback still contacts YouTube Music, and it does not undo anything that was sent earlier.

### Library and offline use

- The library is kept on the device and shown immediately; a sync symbol shows whether the copy is stored, refreshing, current or failed.
- Playlists open from the stored copy first. When the network is slow the stored copy is shown after a short wait instead of an empty screen.
- Offline mode, downloads from the song actions and a "download only on Wi-Fi" switch. Offline mode blocks new online requests from the app's guarded network clients (streams, covers, sign-in pages, Listen Together); only downloaded and cached songs play. Device Connect and Cast use the local network and stay available. Offline mode is not a system-wide network firewall; see the current feature guide for its limits.
- A switch in the library header shows only downloaded items.
- Downloads can go to the app’s private storage, the shared music folder or a folder you choose, including an SD card offered by the system picker.
- **Removable storage:** Settings → Storage lets you choose removable storage for downloads and the audio cache. Existing downloads move to the selected location; new cache files use it too. Android removes app-specific files on uninstall; use a custom folder for downloads you want to keep. [Storage details](docs/audio-cache.md#removable-storage-on-android).
- **Playlist organisation:** choose Manual sorting and drag covers to set your library order. Create local playlist folders, reorder their contents and play or shuffle them from their entries. [Folder guide](docs/playlist-folders.md).
- **Shared backup folder:** synchronise library and settings through Syncthing, with confirmation before restoring from another device. Backups include most saved service credentials (not the Discord login), contain no audio files and are not encrypted by ObscureTune.
- Play next tracks retain insertion order.
- Library sorting includes the listening time of each track.

### Interface

- Three panes on wide screens: content on the left, queue in the middle, player on the right. A button next to the home tab folds the left column away; queue and player then share the whole window as two panes, and the choice is remembered. The panes stay in place, empty, when nothing is playing. Mirror the layout to put the player on the left.
- Context menus open as a side panel instead of a bottom sheet on wide screens.
- Ten freely assignable player buttons, the play button included: choose which of previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session sits on which button, with a preview in the settings. The Download button reflects the current download state.
- A maximize button on every player tab slides the title and the player buttons away, so the cover, comments or a list use the whole pane; a second tap brings them back.
- Adjustable list density, touch target size and text size. Settings lists are flat, with thin rules between rows and help texts behind an info button.
- **Themes and palettes:** fifteen presets, five with light variants, including Carbon, Mutagen Ooze, AMOLED black and retro styles. Edit individual colours with a colour field and hue bar or by hex value, with live preview and reset; each theme retains its own palette, independent of album art. Retro typefaces are optional. [Theme credits](docs/THIRD_PARTY_THEMES.md).
- **Keyboard and D-pad control:** WASD moves focus, E selects and Q goes back by default. Bind playback, seek, like, radio, shuffle and repeat under Settings → Car → Keys. Visible focus rings support navigation; focused text fields receive typing first and unbound keys pass through.
- A gesture mode for the player cover (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, swipe up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns when you scroll up; the queue search sits behind a floating search symbol.
- The playlist you added to last comes first in the playlist picker and is already ticked.
- IBM Carbon icons instead of Material Symbols (brand logos and song status badges keep their own shape).
- A lite mode (Display) for low-powered head units and older phones: no animated covers, no screen transitions, no loading shimmer, and fewer covers kept in memory, decoded in 16 bit (the image part applies after a restart). Other animations, such as sheets and the seek bar, stay.
- A split-screen player for narrow windows.

### Settings

Settings are grouped into Display, Car, Playback, YouTube Music, Data and Optional features. The Car page collects the options for driving: night dimming, screen saver, resume on start, buffer and key bindings. Data holds storage, backup, downloads and network options.

- **Optional integrations:** lyrics (including synchronisation and translation), Listen Together, Device Connect, Discord Rich Presence (limited OAuth permission, no account token), Last.fm and ListenBrainz scrobbling, playlist import, music recognition and SponsorBlock are off by default and can be enabled under Settings → Optional features. Disabled features hide their entry points and stop their background services; the Comments tab is controlled under Display → Player and is on by default.

## Layout and design

The look follows a flat, IBM-Carbon-like design language: square corners, ruled lists, 56 dp rows, one accent colour used for the main action only, and IBM Plex Sans as the default typeface. Rows show title, artist and duration and nothing decorative; technical details such as codecs are one tab away in the player pane.

| Window | Layout |
| --- | --- |
| 640 dp wide or more, with the large-screen profile enabled, a track loaded or not | Content, queue and player side by side (three panes), or queue and player alone (two panes) when the library column is folded away |
| Narrower windows (split screen, phone) | One column, bottom navigation, player as a sheet; the same flat design and themes |

With the library column folded away, the queue and the player share the window; the player’s Codecs tab shows the live technical details of the stream.

On a phone the player takes the whole screen and the same settings sit in one column.

The layout profile is chosen from the physical display, not from the current window: a smallest side of at least 540 dp, or a landscape-built display with a longest side of at least 640 dp. The available window width determines whether the multi-pane arrangement is shown. You can force it on or off under Display → Layout profile.

## Android head units and tablets

The large-screen profile is designed for landscape displays and touch or hardware-key input. It can be enabled manually, including on phones in landscape.

- Adjustable touch targets (56, 64 or 72 dp), list density and text size.
- Configurable keyboard and steering-wheel keys where the device exposes compatible key events; visible focus rings for keyboard and D-pad navigation.
- Resume on start with a configurable start volume, and pause for navigation prompts on Android 8.0 or newer.
- Night dimming or separate day and night themes; a screen saver with cover, title and clock.
- Extended buffering, mobile-data audio quality, offline mode, Wi-Fi-only downloads and optional IPv4 preference.
- Lite mode for resource-constrained devices, with reduced animations and cover memory usage.

Head-unit compatibility depends on the device and its Android implementation. These options are intended to improve usability and playback resilience, not to guarantee uninterrupted streaming or safe interaction while driving.

## Playback reliability and engineering

Technical measures for steady playback on a moving, unreliable connection. Items marked *fork* were added or changed here; the others come from Metrolist.

- **Next track is loaded ahead** (Metrolist): shortly after a track starts, the following track is resolved and buffered, so the change does not wait for the network.
- **Gapless and crossfade** (Metrolist): consecutive tracks of one album can be joined without a gap, otherwise a second player crossfades. A prepared next track is discarded if the audio mode changed in the meantime.
- **Large buffer by default** (*fork*): extended buffering is enabled by default. See [playback notes](docs/playback.md#playback-measures) for buffer thresholds, allocator limits and normal-profile settings.
- **Song cache on by default** (*fork*): fully cached tracks stay playable when the signal drops, within the cache size limit; explicit downloads are kept.
- **Playlist refresh on Wi-Fi** (*fork*): eligible library playlists are refreshed on an unmetered connection. See the [playback notes](docs/playback.md#playback-measures) for implementation details.
- **Stored copy first** (*fork*): library and playlists open from the device copy; if the network is slow, a playlist falls back to the stored copy after 8 seconds.
- **Offline mode and "download only on Wi-Fi"** (*fork* settings).
- **Prefer IPv4** (*fork*, off by default): sorts IPv4 addresses first for networks where IPv6 is flaky.
- **Live status** (*fork*): the Codecs tab shows the buffer ahead, the recent download rate, the boost and the network type.

## Differences from Metrolist

Metrolist supplies most of the playback engine, library functionality and YouTube Music connection. ObscureTune takes a different approach to interface design, input methods, large-screen layouts and defaults. The goal is to offer an alternative, not to diminish the upstream project.

| Area | Changes in ObscureTune |
| --- | --- |
| Interface | Flat ruled lists, Carbon icons and IBM Plex Sans; collapsible and mirrored panes, side-panel menus on wide screens. |
| Player | Configurable button positions, cover gestures, stream diagnostics, saved queues and keyboard bindings. |
| Appearance | Preset and editable palettes replace Material themes and cover-generated colours; density and touch targets are adjustable. |
| Library | Manual playlist ordering, local playlist folders, stored-copy-first behaviour and downloaded-only filtering. |
| Storage | Removable storage for downloads and audio cache; shared backup folder with confirmed restore. |
| Head units | Large buffer and cache by default, mobile-data quality, resume/start-volume controls and night settings. |
| Defaults | Optional integrations and writing comments start off; the Comments tab and update checks start on. No analytics or crash reports. |
| Updates | Release checks and optional automatic installation for this project's releases. |
| Scope | Android only. Desktop/iOS targets, Wrapped, statistics screens, alternative app icons and the font-selection page are removed. |

Additional interface refinements include icon-only navigation tabs with labels on long press, hover or focus; a settings shortcut in the header; history access in the library header; a single mini-player style with swipe-to-dismiss; and Carbon-style notification and Android Auto symbols. The full-screen player opens on Queue and supports swiping between tabs.

See the [full feature guide](docs/FEATURES.md), [playback notes](docs/playback.md#playback-measures) and [fork change log](docs/AHU_FORK.md) for a detailed account of the changes.

## Documentation

| Guide | Contents |
| --- | --- |
| [Features](docs/FEATURES.md) | Detailed feature reference |
| [Gallery](docs/GALLERY.md) | Screenshots and demos |
| [Playback](docs/playback.md#playback-measures) | Playback behaviour and reliability |
| [Playlist folders](docs/playlist-folders.md) | Organising playlists |
| [Audio cache and storage](docs/audio-cache.md) | Cache and removable storage |
| [Installation](docs/install/README.md) | APK installation and updates |
| [Build](docs/BUILD.md) | Current build requirements |
| [Developer documentation](docs/README.md) | Technical documentation |
| [Fork change log](docs/AHU_FORK.md) | Detailed changes from Metrolist |
| [Project information](docs/PROJECT_INFO.md) | Privacy, credits, terms and contact |

## Project information

- **Licence:** free software under the [GPL-3.0](LICENSE), provided without warranty to the extent permitted by law.
- **Credits:** builds on [Metrolist and its contributors](AUTHORS.md) and InnerTubeX, with IBM Carbon icons, IBM Plex Sans and other [third-party components](docs/PROJECT_INFO.md). Related projects: [OuterTune](https://github.com/OuterTune/OuterTune), [AsterTune](https://github.com/yuuichi-s/AsterTune), [InterTune](https://github.com/ItzSkyeYT/InterTune) and [ArchiveTune](https://github.com/rukamori/ArchiveTune).
- **Privacy:** no analytics or crash reports. Optional services may process track metadata when enabled, and YouTube Music still receives playback requests. Update checks and the Comments tab are on by default and can be disabled; writing comments and automatic installation are off. Shared-folder backups contain most saved service credentials and are not encrypted by ObscureTune. Details are in the [privacy statement, credits and terms of use](docs/PROJECT_INFO.md).
- **Terms:** using an unofficial client may violate YouTube’s Terms of Service; service availability and account access are not guaranteed. ObscureTune is not affiliated with or endorsed by YouTube, Google, IBM or the Metrolist project.
- **Problems:** [report an issue](https://github.com/ObscureNexus/ObscureTune/issues) with your app version, device, Android version, layout profile and reproduction steps; never post credentials or private data.
- **Contact:** ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com).
- **AI:** developed with the help of Claude (Anthropic) and Codex (OpenAI).
