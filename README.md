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

<p align="center">
  <b><a href="https://github.com/ObscureNexus/ObscureTune/releases/latest">Download the latest APK</a></b> · <a href="docs/install/README.md">Installation guide</a> · <a href="docs/GALLERY.md">Screenshots and demo</a> · <a href="https://github.com/ObscureNexus/ObscureTune/issues">Report a problem</a>
</p>

ObscureTune is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist), designed for tablets, Android car head units and phones. It combines a flat Carbon-inspired interface with configurable controls, flexible layouts and playback options for unreliable connections.

- **Three panes on wide screens:** library, queue and player side by side; one column with a player sheet on phones.
- **Direct control:** ten assignable player buttons, cover gestures, keyboard and D-pad navigation.
- **Player tabs:** cover, queue, lyrics with timing offset, codecs, related songs, comments with replies and likes, and video, each with a maximise button.
- **Live playback diagnostics:** codec, bitrate, buffer, download rate and network in the Codecs tab.
- **Sound:** equalizer with presets and AutoEQ, volume boost up to +12 dB, loudness normalisation, crossfade and gapless playback.
- **Queue:** drag-and-drop, fuzzy search that ignores accents ("bljn" finds "Billie Jean") and up to twenty saved queues.
- **Library and downloads:** library and playlists are cached on the device and open from the stored copy first (on a slow network a playlist falls back to it after 8 seconds); manual playlist order and local playlist folders; downloads to private storage, a folder or an SD card, a downloaded-only filter and Wi-Fi-only downloads.
- **Android head units:** touch targets of 56, 64 or 72 dp, configurable keyboard and steering-wheel keys, night dimming, a screen saver, resume on start with a start volume, and a performance mode for older devices.
- **Better handling of unreliable connections:** extended buffering, a song cache and an offline mode for downloaded and cached songs.
- **Backup:** library and settings synchronised through a shared folder such as Syncthing.
- **Optional integrations:** lyrics providers, Listen Together, Device Connect, casting, Discord presence, Last.fm and ListenBrainz scrobbling, playlist import and music recognition, all off until you switch them on.

![Library, queue and player side by side on a tablet](docs/media/library-queue-player.webp)

<p align="center">
  <img src="docs/media/comments-tab.webp" alt="Queue and the Comments tab with replies and likes" height="380" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="docs/media/phone-codecs.webp" alt="The Codecs tab in the phone layout" height="380" />
</p>

<details>
<summary><b>Screenshot gallery</b></summary>

![A short tour: player tabs and collapsible library](docs/media/three-panes-tour.webp)

![Library with the related songs tab](docs/media/library-related.webp)

![Queue and the Comments tab in the Mutagen Ooze theme](docs/media/queue-comments.webp)

![Switching themes under Display](docs/media/themes.webp)

![Choose the function of each player button under Display, on a phone](docs/media/phone-display.webp)

![Car settings on a phone](docs/media/phone-car.webp)

![Car settings: night mode, screen and steering-wheel keys](docs/media/phone-car-keys.webp)

</details>

## Contents

- [Overview and design philosophy](#overview-and-design-philosophy)
- [Features](#features)
- [Playback reliability and engineering](#playback-reliability-and-engineering)
- [Build from source](docs/BUILD.md)
- [Project layout](docs/development.md)
- [Differences from Metrolist](#differences-from-metrolist)
- [Documentation](#documentation)
- [Project information](#project-information)

## Overview and design philosophy

ObscureTune searches, plays and queues YouTube Music, with or without signing in, and downloads tracks for offline listening. Playback engine, YouTube Music integration and most library code come from Metrolist; ObscureTune changes the interface, input methods, large-screen layouts and defaults. It is an alternative for users who prefer dense interfaces and persistent controls, not a replacement.

The look is a Carbon-inspired design system: square corners, ruled lists, rows of 56 dp by default, one accent colour for the main action and IBM Plex Sans. Rows show title, artist and duration; technical details such as codecs are one tab away. Six principles guide it: information over decoration, persistent context over nested navigation, direct access over extra taps, configurable controls over fixed workflows, consistent colours over artwork-generated palettes, and optional integrations over background activity.

## Features

### Playback

- Search and play songs, albums, playlists and artists with background playback and no ads. Sign in for library, playlists, liked songs and history, or use no account.
- Queue with drag handles, swipe-to-remove with undo, search and a jump to the playing song. Up to twenty named saved queues keep the displayed order and playing track, shuffled playlists included.
- Equalizer (MetroEQ, presets, AutoEQ), volume boost up to +12 dB, loudness normalisation, crossfade.
- Large buffer option for dropouts such as tunnels. The song cache is on by default, so fully cached tracks keep playing without signal; it has a size limit, so download what you want to keep.
- Player tabs: Cover, Queue (full screen), Lyrics (timing offset, lyrics menu), Codecs, Related, Comments and Video where available. Comments show replies and mark comments you have liked and comments with a creator heart; the tab is on by default and can be switched off. Like, Reply and posting need the Write comments switch (off by default) and a signed-in account.
- Separate audio quality for mobile data and downloads (Settings → Playback).
- Private session: one button or menu entry pauses local history, YouTube history sync and scrobbling until you switch it off. Playback still contacts YouTube Music, and nothing sent earlier is undone.

### Library and offline use

- The library is kept on the device and shown immediately; a sync symbol shows stored, refreshing, current or failed. Playlists open from the stored copy first; on a slow network it appears after a short wait instead of an empty screen.
- Offline mode, downloads from the song actions and a "download only on Wi-Fi" switch. Offline mode blocks new online requests from the app's guarded network clients (streams, covers, sign-in pages, Listen Together), so only downloaded and cached songs play; Device Connect and Cast use the local network and stay available. It is not a system-wide firewall; see the feature guide.
- A library-header switch shows only downloaded items. Library sorting includes each track's listening time; Play next keeps insertion order.
- Downloads go to private storage, the shared music folder or a folder you choose, including an SD card from the system picker.
- **Removable storage:** Settings → Storage selects it for downloads and the audio cache; existing downloads move and new cache files follow. Android removes app-specific files on uninstall, so use a custom folder for downloads you keep. [Storage details](docs/audio-cache.md#removable-storage-on-android).
- **Playlist organisation:** Manual sorting with draggable covers; local playlist folders whose contents you reorder and play or shuffle from their entries. [Folder guide](docs/playlist-folders.md).
- **Shared backup folder:** library and settings sync through Syncthing, with confirmation before restoring from another device. Backups include most saved service credentials (not the Discord login), contain no audio and are not encrypted by ObscureTune.

### Interface

- **Layout:** with the large-screen profile and a window of at least 640 dp, three panes show content, queue and player. A button next to the home tab folds the left column away so queue and player share the window; the choice is remembered, and empty panes stay in place when nothing plays. Mirroring puts the player on the left; context menus open as a side panel. Narrower windows (split screen, phone) get one column with bottom navigation and a player sheet, with the same lists, themes and controls, and a split-screen player. The profile follows the physical display, not the window; force it under Display → Layout profile, for example on a landscape phone ([details](docs/FEATURES.md)).
- Ten freely assignable player buttons, the play button included: previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, music effects, share, sleep timer, video, download, speed or private session, with a preview in the settings. The Download button reflects the download state. The bottom row can be hidden, and a second row of five buttons can be switched on below it.
- A maximise button on every player tab slides the title and player buttons away, so the cover, comments or a list use the whole pane; a second tap brings them back.
- Adjustable list density, touch target size and text size. Settings lists are flat, with thin rules and help texts behind an info button.
- **Themes and palettes:** twenty-five presets, five with light variants, including Carbon, Mutagen Ooze, AMOLED black and retro styles. Edit single colours with a colour field and hue bar or by hex value, with live preview and reset; each theme keeps its own palette, independent of album art. Retro typefaces are optional. [Theme credits](docs/THIRD_PARTY_THEMES.md).
- **Keyboard and D-pad:** WASD moves focus, E selects, Q goes back by default; bind playback, seek, like, radio, shuffle and repeat under Settings → Car → Keys. Focus rings are visible, focused text fields get typing first and unbound keys pass through.
- Cover gestures (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns on scroll up; the queue search sits behind a floating symbol.
- The playlist you added to last comes first in the picker, already ticked.
- IBM Carbon icons instead of Material Symbols; brand logos and song status badges keep their own shape.
- Performance mode (Display) for low-powered head units and older phones: no animated covers, screen transitions or loading shimmer, and fewer covers kept in memory, decoded in a 16-bit pixel format (image changes need an app restart). Other animations, such as sheets and the seek bar, stay.
- **Android head units and tablets:** touch targets of 56, 64 or 72 dp; keyboard and steering-wheel keys where the device exposes compatible key events; night dimming or separate day and night themes; a screen saver with cover, title and clock; resume on start with a start volume; pause for navigation prompts on Android 8.0 or newer; extended buffering, mobile-data audio quality, offline mode, Wi-Fi-only downloads and an optional IPv4 preference. Compatibility depends on the device and its Android implementation; these options aim at usability and resilience and do not guarantee uninterrupted streaming or safe interaction while driving.

### Settings

Groups: Display, Car, Playback, YouTube Music, Data and Optional features. Car collects options for driving (night dimming, screen saver, resume on start, buffer, key bindings); Data holds storage, backup, downloads and network options.

- **Optional integrations:** lyrics (synchronisation and translation), Listen Together, Device Connect, Discord Rich Presence (limited OAuth permission, no account token), Last.fm and ListenBrainz scrobbling, playlist import and music recognition are off by default and enabled under Settings → Optional features; casting has its own switch under Settings → Playback and is off by default. Disabled features hide their entry points and stop their background services. The Comments tab is controlled under Display → Player and is on by default.

## Playback reliability and engineering

Measures for steady playback on an unreliable, moving connection. Items marked *fork* were added or changed here; the others come from Metrolist.

- **Next track loaded ahead** (Metrolist): shortly after a track starts, the next one is resolved and buffered, so the change does not wait for the network.
- **Gapless and crossfade** (Metrolist): consecutive tracks of one album can join without a gap, otherwise a second player crossfades; a prepared next track is discarded if the audio mode changed meanwhile.
- **Large buffer, song cache, offline mode and "download only on Wi-Fi"** (*fork*): buffer and song cache are on by default, so fully cached tracks stay playable when the signal drops, within the size limit; explicit downloads are kept. Buffer thresholds, allocator limits and normal-profile settings are in the [playback notes](docs/playback.md#playback-measures).
- **Playlist refresh on Wi-Fi** (*fork*): eligible library playlists refresh on an unmetered connection; details in the [playback notes](docs/playback.md#playback-measures).
- **Stored copy first** (*fork*): library and playlists open from the device copy; on a slow network a playlist falls back to it after 8 seconds.
- **Prefer IPv4** (*fork*, off by default): sorts IPv4 addresses first for networks where IPv6 is flaky.
- **Live status** (*fork*): the Codecs tab shows the buffer ahead, the recent download rate, the boost and the network type.

## Differences from Metrolist

Metrolist supplies most of the playback engine, library functionality and YouTube Music connection; ObscureTune differs in interface, input methods, large-screen layouts and defaults.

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

See the [full feature guide](docs/FEATURES.md), [playback notes](docs/playback.md#playback-measures) and [fork changelog](docs/AHU_FORK.md) for a detailed account of the changes.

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
| [Fork changelog](docs/AHU_FORK.md) | Detailed changes from Metrolist |
| [Project information](docs/PROJECT_INFO.md) | Privacy, credits, terms and contact |

## Project information

- **Licence:** free software under the [GPL-3.0](LICENSE), provided without warranty to the extent permitted by law.
- **Credits:** builds on [Metrolist and its contributors](AUTHORS.md) and InnerTubeX, with IBM Carbon icons, IBM Plex Sans and other [third-party components](docs/PROJECT_INFO.md). Related projects: [OuterTune](https://github.com/OuterTune/OuterTune), [AsterTune](https://github.com/yuuichi-s/AsterTune), [InterTune](https://github.com/ItzSkyeYT/InterTune) and [ArchiveTune](https://github.com/rukamori/ArchiveTune).
- **Privacy:** no analytics or crash reports. Optional services may process track metadata when enabled, and YouTube Music still receives playback requests. Update checks and the Comments tab are on by default and can be disabled; writing comments and automatic installation are off. Shared-folder backups contain most saved service credentials and are not encrypted by ObscureTune. Details are in the [privacy statement, credits and terms of use](docs/PROJECT_INFO.md).
- **Terms:** using an unofficial client may violate YouTube’s Terms of Service; service availability and account access are not guaranteed. ObscureTune is not affiliated with or endorsed by YouTube, Google, IBM or the Metrolist project.
- **Problems:** [report an issue](https://github.com/ObscureNexus/ObscureTune/issues) with your app version, device, Android version, layout profile and reproduction steps; never post credentials or private data.
- **Contact:** ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com).
- **AI:** developed with the help of Claude (Anthropic) and Codex (OpenAI).
