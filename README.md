<img src="fastlane/metadata/android/en-US/images/icon.png" alt="ObscureTune app icon" width="128" height="128" align="right" />

# ObscureTune

**A YouTube Music player for Android that puts everything essential in view at once.**

- **Information density first:** flat, ruled lists with title, artist and duration, and technical details one tab away.
- **Debloated:** fewer menus and fewer levels, with extras switched off until you want them.
- **Everything essential at a glance:** content, queue and player side by side on wide screens, not behind taps.
- **IBM Carbon inspired:** square, calm, one accent colour for the main action.
- **For every screen:** built for tablets and car head units, with keyboard control, and just as at home on a phone, where the dense lists and short menus show more at once.

![Three panes: browse the library, play tracks, switch player tabs, star a playlist](docs/media/three-panes-tour.webp)

*This animation shows an earlier development version; icons and navigation have changed since.*

> **Status: pre-release.** The first release is being prepared. Everything below describes the current source tree. Release downloads will be listed in this README once the first release is published.

> [!WARNING]
> Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. You use ObscureTune at your own risk and are solely responsible for any consequences. The contributors are not liable for damages, claims or actions against your account.
>
> YouTube Music is region-restricted. Where it is not available you need a VPN or proxy in a supported region.

ObscureTune is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist). It is **not affiliated with, endorsed by or sponsored by** YouTube, Google, IBM or the Metrolist project. YouTube and YouTube Music are trademarks of Google LLC; IBM and Carbon are trademarks of International Business Machines Corporation.

## Contents

- [What it is](#what-it-is)
- [Features](#features)
- [Layout and design](#layout-and-design)
- [Themes](#themes)
- [Keyboard control](#keyboard-control)
- [Privacy](#privacy)
- [Playback engineering](#playback-engineering)
- [Optional features](#optional-features)
- [Requirements and install](#requirements-and-install)
- [Build from source](#build-from-source)
- [Project layout](#project-layout)
- [Known limitations](#known-limitations)
- [Reporting problems](#reporting-problems)
- [Differences from Metrolist](#differences-from-metrolist)
- [How it relates to other projects](#how-it-relates-to-other-projects)
- [Licence and attribution](#licence-and-attribution)

## What it is

ObscureTune lets you search, play and queue music from YouTube Music, with or without signing in, and download it for offline listening. Playback, the YouTube Music connection and most of the library code come from Metrolist. What ObscureTune changes is the interface and the defaults:

- it shows content, queue and player at the same time when the large-screen profile is active and the window is at least 640 dp wide, and keeps lists dense and menus short on every screen;
- it is designed to be operated with big touch targets, or a keyboard;
- it ships with the extras switched off and sends nothing to anyone except YouTube Music unless you turn a service on.

On a phone you get the same flat, dense lists, the same themes and the same short settings in a single column with a bottom bar and a player sheet. The three panes need a wide window; a phone in landscape can use them by switching *Layout profile* under Display to the large-screen option.

## Features

### Playback

- Search YouTube Music and play songs, albums, playlists and artists, with background playback and no ads.
- Sign in to see your library, playlists, liked songs and history; or use the app without an account.
- Queue with drag handles, swipe-to-remove with undo, and a search field for the queue.
- Equalizer (MetroEQ, with presets and AutoEQ), volume boost of up to +12 dB, loudness normalisation and crossfade.
- Large buffer option for dropouts such as tunnels. The song cache is on by default, so fully cached tracks keep playing when the signal is lost; the cache has a size limit, so download the tracks you want to keep.
- Music video tab in the player for tracks that have a video.
- A separate audio quality for mobile data (Settings → Playback), so the car can use less data than Wi-Fi.
- A private session: one button or menu entry pauses the local listening history, the YouTube history sync and scrobbling until you switch it off. Playback still contacts YouTube Music, and it does not undo anything that was sent earlier.

### Library and offline use

- The library is kept on the device and shown immediately; a sync symbol shows whether the copy is stored, refreshing, current or failed.
- Playlists open from the stored copy first. When the network is slow the stored copy is shown after a short wait instead of an empty screen.
- Offline mode, downloads from the song actions and a "download only on Wi-Fi" switch. Offline mode blocks new online requests from the app's guarded network clients (streams, covers, sign-in pages, Listen Together); only downloaded and cached songs play. Device Connect and Cast use the local network and stay available. Transfers that are already running and local-network playback have not been verified.
- A switch in the library header shows only downloaded items.
- Downloads can go to the app's private storage, the shared music folder or a folder you choose.
- Library sorting includes the listening time of each track.

### Interface

- Three panes on wide screens: content on the left, queue in the middle, player on the right. They stay in place, empty, when nothing is playing.
- Context menus open as a side panel instead of a bottom sheet on wide screens.
- Ten freely assignable player buttons, the play button included: choose which of previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session sits on which button, with a preview in the settings.
- Adjustable list density, touch target size and text size.
- A gesture mode for the player cover (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, swipe up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns when you scroll up; the queue search sits behind a floating search symbol.
- The playlist you added to last comes first in the playlist picker and is already ticked.
- IBM Carbon icons instead of Material Symbols (brand logos and song status badges keep their own shape).
- A lite mode (Display) for weak head units and older phones: no animated covers, no screen transitions, no loading shimmer, and fewer covers kept in memory, decoded in 16 bit (the image part applies after a restart). Other animations, such as sheets and the seek bar, stay.
- A split-screen player for narrow windows.

### Settings

Settings are grouped into Display, Car, Playback, YouTube Music, Data and Legacy features. The Car page collects the options for driving: night dimming, screen saver, resume on start, buffer and key bindings.

## Layout and design

The look follows a flat, IBM-Carbon-like design language: square corners, ruled lists, 56 dp rows, one accent colour used for the main action only, and IBM Plex Sans as the default typeface. Rows show title, artist and duration and nothing decorative; technical details such as codecs are one tab away in the player pane.

| Window | Layout |
| --- | --- |
| 640 dp wide or more, a track loaded or not | Content, queue and player side by side |
| Narrower windows (split screen, phone) | One column, bottom navigation, player as a sheet; the same flat design and themes |

The large-screen layout is chosen from the physical display, not from the current window, so entering split screen does not rebuild the whole interface. You can force it on or off under Display → Layout profile.

## Themes

Every theme is a fixed palette; there are no colours generated from the album art.

![Switching themes and the light variant under Display](docs/media/themes.webp)

*Earlier development version; there are more themes now.*

| Theme | Light variant |
| --- | --- |
| Mutagen Ooze (default) | – |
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

Colour values of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes follow the VS Code themes of the same name (MIT licensed); the Kawaii colours follow the Kawaii VS Code theme (AGPL-3.0, colour values only). Pink Bow is a generic pink palette in the spirit of a Hello Kitty VS Code theme. See [docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md).

## Keyboard control

Settings → Car → *Keys* lets you bind keyboard keys to actions. Tap an action, press the key.

- Default navigation: **W A S D** move the focus, **E** selects, **Q** goes back.
- Actions you can bind: play/pause, next, previous, seek, like, radio, shuffle and repeat.
- Letters, digits and the space bar go to a focused text field first, so typing is never swallowed.
- Keys that are not bound pass through unchanged.


## Privacy

- No analytics and no crash reports. The app does not check for updates.
- The app talks to YouTube Music for search, playback and downloads. If you sign in, the account cookies stay on the device.
- Library, history, cache and settings are stored in the app's private storage, and so are downloads unless you choose the shared music folder or another folder; files there stay when you uninstall. Android's cloud backup does not include the library database.
- Lyrics, scrobbling, Discord status and the other online extras are off until you switch them on under *Legacy features*. Artist pages ask Last.fm for names, photos and biographies only when you enable Scrobbling. When lyrics are enabled, the title, artist, album and duration of the playing track are sent to the lyrics services you have enabled.

The full statement is in the app under Settings → Data → *Privacy statement*.

## Playback engineering

Technical measures for steady playback on a moving, unreliable connection. Items marked *fork* were added or changed here; the others come from Metrolist.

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

## Optional features

These come from Metrolist and are switched off by default. Enable them under Settings → *Legacy features*:

- Lyrics (synced lyrics from several providers, translation)
- Listen Together
- Device Connect
- Discord Rich Presence
- Scrobbling to Last.fm and ListenBrainz
- Playlist import
- Music recognition
- SponsorBlock

With a feature off, its entry points disappear and its background service is stopped. The code is still part of the app.

## Requirements and install

- Android 7.0 (API 24) or newer.
- Any phone or tablet. The three panes appear on windows at least 640 dp wide. The large-screen profile is chosen automatically from the physical display: a smallest side of 540 dp or more, or a landscape-built display (such as a head unit panel) with a longest side of 640 dp or more.

Release builds will be published as APK files. Until then, build from source. Release builds use the application ID `com.obscure.tune`, debug builds `com.obscure.tune.debug`; both install next to Metrolist, which they neither replace nor read. An update must have the same application ID and be signed with the same key. See [docs/install](docs/install/README.md) before updating or uninstalling.

## Build from source

You need JDK 25.0.5.1 or a newer Java 25 update (the build refuses older ones), the Android SDK and the two Git submodules (`metroproto`, `libopus`).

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

## Known limitations

- The audio quality on mobile data, the gesture mode and the playlist shortcut have been exercised on an emulator only, not on a real device. The larger layouts and the lite mode have not been measured on weak hardware; on one emulator the baseline profile inherited from Metrolist shortened a cold start from about 630 to 440 ms (fully compiled: 410 ms); this is a single measurement, see [docs/AHU_FORK.md](docs/AHU_FORK.md).
- Tested so far: the debug build on emulators at 1024×600 (240 dpi), 1280×720 (204 dpi), 720×1280 (320 dpi) and 2560×1600 (320 dpi, Android 16 tablet), and a release build on one Android 13 head unit. Other devices and Android versions, including API 24 and 25, are untested.
- The Share and Download player buttons and the steering wheel keys have not been exercised on a device.
- Apps that send Android intents (instead of key events) cannot control it yet.
- Focus rings for keyboard and D-pad navigation are drawn on all flat themes, but they have not been checked on a real head unit or rotary knob.
- New texts are English only for now.
- Optional features inherited from Metrolist have not all been tested in this fork.

## Reporting problems

Report a problem as an issue at [github.com/ObscureNexus/ObscureTune](https://github.com/ObscureNexus/ObscureTune/issues). Include the app version (Settings, About), the Android version and device, the screen size and density (or the window width in dp), the layout profile and theme set under Display, whether it is the debug or the release build, and the steps to reproduce it. Do not post tokens, cookies or private playlist contents.

## Differences from Metrolist

What changed against the original, in short. The detailed log of every decision is [docs/AHU_FORK.md](docs/AHU_FORK.md) (in German).

| Area | Metrolist | ObscureTune |
| --- | --- | --- |
| Platforms | Android, iOS, desktop | Android only; the iOS and desktop targets and their packaging are removed |
| Look | Material 3 Expressive, tiles, dynamic colours | Flat, ruled lists in an IBM Carbon style, 56 dp touch rows, fixed palettes (no colours from the cover) |
| Themes | Material themes, generated palettes | Fixed palettes, with a selectable light variant for several of them, own typefaces for the retro ones |
| Icons and fonts | Material Symbols, a font page, alternative app icons | Carbon icons, IBM Plex Sans; the font page and the alternative app icons are removed |
| Wide screens | One column with a player sheet | Three panes (content, queue, player) from 640 dp window width with the large-screen profile |
| Online extras | Lyrics, Listen Together, Device Connect, Discord, scrobbling, import, recognition and SponsorBlock are on | All of them are off until you enable them under *Legacy features* |
| Statistics and updates | Wrapped and statistics screens, in-app updater | Wrapped and the statistics screens are removed, the updater is switched off |

Added in this fork:

- **Interface:** a collapsible left column, an automatic profile for head units, ten freely assignable player buttons with seventeen functions, a gesture mode for the cover, bindable keys with focus rings, a floating queue search, a lite mode, a lyrics tab in the player pane.
- **Car:** offline mode, resume on start, start volume, pause for navigation prompts (Android 8.0 or newer), night dimming, screen saver, a large buffer by default, a separate audio quality on mobile data.
- **Library:** stored copy first with a sync symbol, playlist names before the rest, a downloaded-only filter, the last used playlist first when adding.
- **Privacy:** no analytics, no crash reports, no update check; offline mode blocks new online requests of the app's network clients; a privacy statement in the app; the library database stays out of Android's cloud backup; a private session.

## How it relates to other projects

ObscureTune is part of a family of free YouTube Music clients for Android. This overview is based on the projects' own descriptions.

| Project | Base | Focus |
| --- | --- | --- |
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | – | YouTube Music client for Android, iOS and desktop; Material 3 Expressive; lyrics, casting, Listen Together, scrobbling |
| **ObscureTune** | Metrolist | Information-dense interface for tablets, head units and phones, three panes on wide screens, keyboard control, no tracking |
| [OuterTune](https://github.com/OuterTune/OuterTune) | InnerTune | Local files and YouTube Music; its maintainers have stopped development |
| [AsterTune](https://github.com/yuuichi-s/AsterTune) | OuterTune | Local files and YouTube Music; tablet and small landscape screen support |
| [InterTune](https://github.com/ItzSkyeYT/InterTune) | OuterTune | YouTube Music and your own music in one app |
| [ArchiveTune](https://github.com/rukamori/ArchiveTune) | – | YouTube Music client with many audio, lyrics and customisation options |

ObscureTune does not play local audio files; the projects above that do may suit you better for that.

## Licence and attribution

ObscureTune is free software under the [GNU General Public License, version 3](LICENSE). It comes with no warranty, to the extent permitted by law.

It is based on Metrolist by the Metrolist contributors, whose copyright notices stay in the source files, and uses InnerTubeX for the YouTube connection. Thanks to everyone who contributed to these projects.

Included components:

- IBM Plex Sans, SIL Open Font License 1.1 ([docs/THIRD_PARTY_FONTS.md](docs/THIRD_PARTY_FONTS.md))
- Colour palettes of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes, MIT, and of the Kawaii theme, AGPL-3.0 ([docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md))
- Icon outlines from IBM Carbon (Apache-2.0, [docs/THIRD_PARTY_ICONS.md](docs/THIRD_PARTY_ICONS.md)) and Google Material Symbols (Apache-2.0)
- Open source libraries under their own licences

YouTube and YouTube Music are trademarks of Google LLC. This project is not affiliated with Google or YouTube.

## Provider and contact

ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com). ObscureTune is developed with the help of AI assistants, Claude (Anthropic) and Codex (OpenAI).
