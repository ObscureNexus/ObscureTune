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

- **Information first:** structured lists, clear typography and live playback diagnostics.
- **Persistent context:** library, queue and player side by side on wide screens.
- **Direct control:** ten assignable player buttons, gestures, keyboard and D-pad navigation.
- **Your layout, your colours:** collapsible and mirrored panes, editable palettes and adjustable density.
- **Playback resilience:** extended buffering, local caching, offline downloads and removable storage.
- **Privacy-conscious defaults:** no analytics or crash reports; optional integrations are disabled by default, with separate controls for comments and updates.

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

- [Install and update](#install-and-update)
- [Overview and design philosophy](#overview-and-design-philosophy)
- [Features](#features)
- [Layout and design](#layout-and-design)
- [Android head units and tablets](#android-head-units-and-tablets)
- [Themes](#themes)
- [Keyboard control](#keyboard-control)
- [Privacy](#privacy)
- [Playback reliability and engineering](#playback-reliability-and-engineering)
- [Optional integrations](#optional-integrations)
- [Build from source](#build-from-source)
- [Project layout](#project-layout)
- [Reporting problems](#reporting-problems)
- [Differences from Metrolist](#differences-from-metrolist)
- [Related projects](#related-projects)
- [Licence and attribution](#licence-and-attribution)
- [Terms of use](#terms-of-use)
- [Provider and contact](#provider-and-contact)
- [Documentation](#documentation)

## Install and update

- Android 7.0 (API 24) or newer.
- Any phone or tablet. The panes (three, or two with the library column folded away) appear on windows at least 640 dp wide. The large-screen profile is chosen automatically from the physical display: a smallest side of 540 dp or more, or a landscape-built display (such as a head unit panel) with a longest side of 640 dp or more.

Download the APK from the [Releases page](https://github.com/ObscureNexus/ObscureTune/releases) and check its SHA-256 sum (see [docs/install](docs/install/README.md)), or build from source. Release builds use the application ID `com.obscure.tune`, debug builds `com.obscure.tune.debug`; both install next to Metrolist, which they neither replace nor read. The update check is on by default under Settings → Updates and can be disabled. Automatic installation is a separate option and is off by default. Updates require the same application ID and signing key. See [docs/install](docs/install/README.md) before updating or uninstalling.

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
- Player tabs include Cover, Queue (full screen), Lyrics with timing offset and the lyrics menu, Codecs, Related, Comments and Video where available. Comments are read-only and can be switched off; they are enabled by default.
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
- **Shared backup folder:** synchronise library and settings through Syncthing, with confirmation before restoring from another device. Backups include most saved service credentials, contain no audio files and are not encrypted by ObscureTune.
- Play next tracks retain insertion order.
- Library sorting includes the listening time of each track.

### Interface

- Three panes on wide screens: content on the left, queue in the middle, player on the right. A button next to the home tab folds the left column away; queue and player then share the whole window as two panes, and the choice is remembered. The panes stay in place, empty, when nothing is playing. Mirror the layout to put the player on the left.
- Context menus open as a side panel instead of a bottom sheet on wide screens.
- Ten freely assignable player buttons, the play button included: choose which of previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session sits on which button, with a preview in the settings. The Download button reflects the current download state.
- Adjustable list density, touch target size and text size.
- A gesture mode for the player cover (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, swipe up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns when you scroll up; the queue search sits behind a floating search symbol.
- The playlist you added to last comes first in the playlist picker and is already ticked.
- IBM Carbon icons instead of Material Symbols (brand logos and song status badges keep their own shape).
- A lite mode (Display) for low-powered head units and older phones: no animated covers, no screen transitions, no loading shimmer, and fewer covers kept in memory, decoded in 16 bit (the image part applies after a restart). Other animations, such as sheets and the seek bar, stay.
- A split-screen player for narrow windows.

### Settings

Settings are grouped into Display, Car, Playback, YouTube Music, Data and Legacy features. The Car page collects the options for driving: night dimming, screen saver, resume on start, buffer and key bindings.

## Layout and design

The look follows a flat, IBM-Carbon-like design language: square corners, ruled lists, 56 dp rows, one accent colour used for the main action only, and IBM Plex Sans as the default typeface. Rows show title, artist and duration and nothing decorative; technical details such as codecs are one tab away in the player pane.

| Window | Layout |
| --- | --- |
| 640 dp wide or more, with the large-screen profile enabled, a track loaded or not | Content, queue and player side by side (three panes), or queue and player alone (two panes) when the library column is folded away |
| Narrower windows (split screen, phone) | One column, bottom navigation, player as a sheet; the same flat design and themes |

With the library column folded away, the queue and the player share the window; the player’s Codecs tab shows the live technical details of the stream.

On a phone the player takes the whole screen and the same settings sit in one column.

The layout profile is chosen from the physical display, not from the current window. The available window width determines whether the multi-pane arrangement is shown. You can force it on or off under Display → Layout profile.

## Android head units and tablets

The large-screen profile is designed for landscape displays and touch or hardware-key input. It can be enabled manually, including on phones in landscape.

- Adjustable touch targets (56, 64 or 72 dp), list density and text size.
- Configurable keyboard and steering-wheel keys where the device exposes compatible key events; visible focus rings for keyboard and D-pad navigation.
- Resume on start with a configurable start volume, and pause for navigation prompts on Android 8.0 or newer.
- Night dimming or separate day and night themes; a screen saver with cover, title and clock.
- Extended buffering, mobile-data audio quality, offline mode, Wi-Fi-only downloads and optional IPv4 preference.
- Lite mode for resource-constrained devices, with reduced animations and cover memory usage.

Head-unit compatibility depends on the device and its Android implementation. These options are intended to improve usability and playback resilience, not to guarantee uninterrupted streaming or safe interaction while driving.

## Themes

Every theme starts from a preset palette. Individual colours can be edited by hex value with a live preview and a reset option. Each theme retains its own changes; colours are not generated from album art.

| Theme | Light variant |
| --- | --- |
| Mutagen Ooze | – |
| Carbon | yes |
| GitHub | yes |
| Gruvbox Material | yes |
| Tokyo Night | yes |
| Dracula | – |
| fairyfloss | – |
| Kawaii | yes |
| Pink Bow | – |
| AMOLED black | – |
| MS-DOS Editor | – |
| FakeDonald's | – |
| GameBoy Classic Light | – |
| Hacker Green (Matrix) | – |
| E-Ink | – |

Themes that have a light and a dark half appear once in the list. A **Light variant** switch under Display → Theme changes between the two. The retro themes bring a monospace or serif typeface; a switch lets you keep IBM Plex Sans instead.

Colour values of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes follow the VS Code themes of the same name (MIT licensed). Kawaii and Pink Bow are own pink palettes. See [docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md).

## Keyboard control

Settings → Car → *Keys* lets you bind keyboard keys to actions. Tap an action, press the key.

- Default navigation: **W A S D** move the focus, **E** selects, **Q** goes back.
- Actions you can bind: play/pause, next, previous, seek, like, radio, shuffle and repeat.
- Letters, digits and the space bar go to a focused text field first, so typing is never swallowed.
- Keys that are not bound pass through unchanged.


## Privacy

- No analytics or crash reports. Release update checks are enabled by default and can be disabled under Settings → Updates; automatic installation is off by default.
- The app talks to YouTube Music for search, playback and downloads. If you sign in, the account cookies stay on the device.
- Library, history, cache and settings are stored in the app's private storage, and so are downloads unless you choose the shared music folder or another folder; files there stay when you uninstall. Android's cloud backup does not include the library database.
- Lyrics, scrobbling, Discord status and the other online extras are off until you switch them on under *Legacy features*. Artist pages ask Last.fm for names, photos and biographies only when you enable Scrobbling. When lyrics are enabled, the title, artist, album and duration of the playing track are sent to the lyrics services you have enabled.

- The read-only comments tab is enabled by default and has its own switch.
- Shared-folder backups are not encrypted by ObscureTune and contain most saved service credentials. Protect access to the backup location and any synchronised copies.

See the [project information and privacy statement](docs/PROJECT_INFO.md) and the in-app privacy statement.

Private sessions and local privacy settings do not prevent YouTube Music or enabled third-party services from processing requests under their own policies. Offline mode is not a system-wide network firewall.

## Playback reliability and engineering

Technical measures for steady playback on a moving, unreliable connection. Items marked *fork* were added or changed here; the others come from Metrolist.

- **Next track is loaded ahead** (Metrolist): shortly after a track starts, the following track is resolved and buffered, so the change does not wait for the network.
- **Gapless and crossfade** (Metrolist): consecutive tracks of one album can be joined without a gap, otherwise a second player crossfades. A prepared next track is discarded if the audio mode changed in the meantime.
- **Large buffer by default** (*fork*): extended buffering is enabled by default. See [PLAYBACK.md](docs/PLAYBACK.md) for buffer thresholds, allocator limits and normal-profile settings.
- **Song cache on by default** (*fork*): fully cached tracks stay playable when the signal drops, within the cache size limit; explicit downloads are kept.
- **Playlist refresh on Wi-Fi** (*fork*): eligible library playlists are refreshed on an unmetered connection. See the [playback notes](docs/PLAYBACK.md) for implementation details.
- **Stored copy first** (*fork*): library and playlists open from the device copy; if the network is slow, a playlist falls back to the stored copy after 8 seconds.
- **Offline mode and "download only on Wi-Fi"** (*fork* settings).
- **Prefer IPv4** (*fork*, off by default): sorts IPv4 addresses first for networks where IPv6 is flaky.
- **Live status** (*fork*): the Codecs tab shows the buffer ahead, the recent download rate, the boost and the network type.

## Optional integrations

These come from Metrolist and are switched off by default. Enable them under Settings → *Legacy features* (the current in-app label):

- Lyrics (synced lyrics from several providers, translation)
- Listen Together
- Device Connect
- Discord Rich Presence
- Scrobbling to Last.fm and ListenBrainz
- Playlist import
- Music recognition
- SponsorBlock

With a feature off, its entry points disappear and its background service is stopped. The code is still part of the app. Comments are controlled separately and are on by default.

## Build from source

Consult the [current build guide](docs/BUILD.md) for the required JDK version, Android SDK and native dependencies before building. The project uses Git submodules (`metroproto`, `libopus`).

```sh
git clone --recurse-submodules https://github.com/ObscureNexus/ObscureTune.git
cd ObscureTune
# in an existing clone: git submodule update --init --recursive
./gradlew :androidApp:assembleDebug
```

The debug APK is written to `androidApp/build/outputs/apk/debug/`. A release build needs a signing key, read from environment variables:

```sh
KEYSTORE_PATH=/path/to/keystore \
KEYSTORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... \
./gradlew :androidApp:assembleRelease
```

Code style is checked with ktlint:

```sh
./gradlew :shared:ktlintCheck :androidApp:ktlintCheck
```

The module layout, build notes and change log of this fork are in [docs/](docs/); start with [docs/AHU_FORK.md](docs/AHU_FORK.md) and [docs/development.md](docs/development.md).

## Project layout

| Path | Contents |
| --- | --- |
| `androidApp/` | The Android app: activities, playback service, widgets, platform integration and the host side of the flat interface (`ui/ahu/`). |
| `shared/` | Logic and Compose UI shared by the app. `commonMain` is platform-free; `jvmSharedMain` (HTTP, SABR streaming) is compiled into the Android build; `androidMain` holds Android-only code. User-visible strings live in `shared/src/commonMain/composeResources/values/strings.xml`. |
| `listenTogetherProto/` | Generation of the protobuf code for Listen Together. |
| `opusDecoder/` | Vendored Media3 Opus decoder with JNI code. |
| `metroproto/`, `opusDecoder/src/main/jni/libopus/` | Git submodules (protocol schema and libopus). |
| `docs/` | Guides and the change log of this fork, [docs/AHU_FORK.md](docs/AHU_FORK.md). |

## Reporting problems

Report a problem as an issue at [github.com/ObscureNexus/ObscureTune](https://github.com/ObscureNexus/ObscureTune/issues). Include the app version (Settings, About), the Android version and device, the screen size and density (or the window width in dp), the layout profile and theme set under Display, whether it is the debug or the release build, and the steps to reproduce it. Do not post tokens, cookies or private playlist contents.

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
| Defaults | Optional integrations start off; comments and update checks start on. No analytics or crash reports. |
| Updates | Release checks and optional automatic installation for this project's releases. |
| Scope | Android only. Desktop/iOS targets, Wrapped, statistics screens, alternative app icons and the font-selection page are removed. |

Additional interface refinements include icon-only navigation tabs with labels on long press, hover or focus; a settings shortcut in the header; history access in the library header; a single mini-player style with swipe-to-dismiss; and Carbon-style notification and Android Auto symbols. The full-screen player opens on Queue and supports swiping between tabs.

See the [full feature guide](docs/FEATURES.md), [playback notes](docs/PLAYBACK.md) and [fork change log](docs/AHU_FORK.md) for a detailed account of the changes.

## Related projects

ObscureTune is part of a wider family of open-source music clients. Explore [Metrolist](https://github.com/MetrolistGroup/Metrolist), [OuterTune](https://github.com/OuterTune/OuterTune), [AsterTune](https://github.com/yuuichi-s/AsterTune), [InterTune](https://github.com/ItzSkyeYT/InterTune) and [ArchiveTune](https://github.com/rukamori/ArchiveTune) for other approaches to music playback and library management. Consult each project's own documentation for current capabilities and maintenance status.

## Licence and attribution

ObscureTune is free software under the [GNU General Public License, version 3](LICENSE). It comes with no warranty, to the extent permitted by law.

It is based on Metrolist by the Metrolist contributors, whose copyright notices stay in the source files, and uses InnerTubeX for the YouTube connection. Thanks to everyone who contributed to these projects.

Included components:

- IBM Plex Sans, SIL Open Font License 1.1 ([docs/THIRD_PARTY_FONTS.md](docs/THIRD_PARTY_FONTS.md))
- Colour palettes of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes, MIT ([docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md))
- Icon outlines from IBM Carbon (Apache-2.0, [docs/THIRD_PARTY_ICONS.md](docs/THIRD_PARTY_ICONS.md)) and Google Material Symbols (Apache-2.0)
- Open source libraries under their own licences

YouTube and YouTube Music are trademarks of Google LLC; IBM and Carbon are trademarks of International Business Machines Corporation. ObscureTune is not affiliated with, endorsed by or sponsored by YouTube, Google, IBM or the Metrolist project. See [contributors](AUTHORS.md) and [third-party credits](docs/PROJECT_INFO.md).

## Terms of use

Using a third-party client to access YouTube Music may violate YouTube’s Terms of Service. You are responsible for your use of the application. Account restrictions or changes to the service may affect availability. See [project information](docs/PROJECT_INFO.md) for the applicable terms and notices. YouTube Music availability depends on regional restrictions; the application does not guarantee access in unsupported regions.

## Provider and contact

ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com). ObscureTune is developed with the help of AI assistants, Claude (Anthropic) and Codex (OpenAI).

## Documentation

| Guide | Contents |
| --- | --- |
| [Features](docs/FEATURES.md) | Detailed feature reference |
| [Gallery](docs/GALLERY.md) | Screenshots and demos |
| [Playback](docs/PLAYBACK.md) | Playback behaviour and reliability |
| [Playlist folders](docs/playlist-folders.md) | Organising playlists |
| [Audio cache and storage](docs/audio-cache.md) | Cache and removable storage |
| [Installation](docs/install/README.md) | APK installation and updates |
| [Build](docs/BUILD.md) | Current build requirements |
| [Developer documentation](docs/README.md) | Technical documentation |
| [Fork change log](docs/AHU_FORK.md) | Detailed changes from Metrolist |
| [Project information](docs/PROJECT_INFO.md) | Privacy, credits, terms and contact |
