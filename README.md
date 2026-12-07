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

- **Information density first:** flat, ruled lists with title, artist and duration, and technical details one tab away.
- **Debloated:** fewer menus and fewer levels, with extras switched off until you want them.
- **Everything essential at a glance:** content, queue and player side by side on wide screens, or queue and player alone with the library folded away, not behind taps.
- **IBM Carbon inspired:** square, calm, one accent colour for the main action.
- **For every screen:** built for tablets and car head units, with keyboard control, and just as at home on a phone, where the dense lists and short menus show more at once.

![Three panes on a tablet: the library on the left, the queue in the middle, the player on the right](docs/media/library-three-panes.webp)

![A short tour: the player tabs Related and Codecs, then the library column folded away and back](docs/media/three-panes-tour.webp)

ObscureTune is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist). It is **not affiliated with, endorsed by or sponsored by** YouTube, Google, IBM or the Metrolist project. YouTube and YouTube Music are trademarks of Google LLC; IBM and Carbon are trademarks of International Business Machines Corporation. The code of Metrolist is the base of this fork and keeps its GPL-3.0 licence; its authors are listed in [AUTHORS.md](AUTHORS.md), and the full upstream history is at [github.com/MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist).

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
- [Reporting problems](#reporting-problems)
- [Differences from Metrolist](#differences-from-metrolist)
- [How it relates to other projects](#how-it-relates-to-other-projects)
- [Licence and attribution](#licence-and-attribution)
- [Terms of use](#terms-of-use)

## What it is

ObscureTune lets you search, play and queue music from YouTube Music, with or without signing in, and download it for offline listening. Playback, the YouTube Music connection and most of the library code come from Metrolist. What ObscureTune changes is the interface and the defaults:

- it shows content, queue and player at the same time when the large-screen profile is active and the window is at least 640 dp wide, and keeps lists dense and menus short on every screen;
- it is designed to be operated with big touch targets, or a keyboard;
- it ships with the extras switched off and sends nothing to anyone except YouTube Music unless you turn a service on.

On a phone you get the same flat, dense lists, the same themes and the same short settings in a single column with a bottom bar and a player sheet. The multi-pane layout (three panes, or two) needs a wide window; a phone in landscape can use them by switching *Layout profile* under Display to the large-screen option.

## Features

### Playback

- Search YouTube Music and play songs, albums, playlists and artists, with background playback and no ads.
- Sign in to see your library, playlists, liked songs and history; or use the app without an account.
- Queue with drag handles, swipe-to-remove with undo, and a search field for the queue.
- Saved queues: keep up to 20 queues under a name and load one later, for example to continue a shuffled playlist without adding the tracks you already heard again. A queue is saved with the tracks in the order shown (suggestions that follow the queue are left out) and starts at the track that was playing.
- Equalizer (MetroEQ, with presets and AutoEQ), volume boost of up to +12 dB, loudness normalisation and crossfade.
- Large buffer option for dropouts such as tunnels. The song cache is on by default, so fully cached tracks keep playing when the signal is lost; the cache has a size limit, so download the tracks you want to keep.
- Music video tab in the player for tracks that have a video.
- A separate audio quality for mobile data (Settings → Playback), so the car can use less data than Wi-Fi.
- A separate quality for downloads (Settings → Playback → Download quality); "Same as above" follows the playback quality.
- A sync folder (Settings → Data → Backup & import): pick a folder that your devices share, for example a cloud or Syncthing folder. The app keeps one backup file in it and asks at start whether to restore a newer one from another device. Nothing is restored without asking; the file contains your library and settings, so keep the folder private.
- A private session: one button or menu entry pauses the local listening history, the YouTube history sync and scrobbling until you switch it off. Playback still contacts YouTube Music, and it does not undo anything that was sent earlier.

### Library and offline use

- The library is kept on the device and shown immediately; a sync symbol shows whether the copy is stored, refreshing, current or failed.
- Playlists open from the stored copy first. When the network is slow the stored copy is shown after a short wait instead of an empty screen.
- Offline mode, downloads from the song actions and a "download only on Wi-Fi" switch. Offline mode blocks new online requests from the app's guarded network clients (streams, covers, sign-in pages, Listen Together); only downloaded and cached songs play. Device Connect and Cast use the local network and stay available. Transfers that are already running and local-network playback have not been verified.
- A switch in the library header shows only downloaded items.
- Downloads can go to the app's private storage, the shared music folder or a folder you choose. The folder can be on an SD card, as long as the system file picker offers it.
- Library sorting includes the listening time of each track.

### Interface

- Three panes on wide screens: content on the left, queue in the middle, player on the right. A button next to the home tab folds the left column away; queue and player then share the whole window as two panes, and the choice is remembered. The panes stay in place, empty, when nothing is playing.
- Context menus open as a side panel instead of a bottom sheet on wide screens.
- Ten freely assignable player buttons, the play button included: choose which of previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session sits on which button, with a preview in the settings.
- Adjustable list density, touch target size and text size.
- Editable theme colours (Settings → Display → *Edit theme colours*): a row of swatches shows the colours of the chosen flat theme; open it to change background, the three layers, lines, text, secondary text, accent, second accent and error by their hex value, with a live preview. The changes belong to that theme only and can be reset.
- Animated switching between the player tabs (cover, lyrics, codecs and so on): a short slide, off in lite mode and with reduced motion. The cover opens the album when you tap it (not in the cover gesture mode).
- A gesture mode for the player cover (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, swipe up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns when you scroll up; the queue search sits behind a floating search symbol.
- The playlist you added to last comes first in the playlist picker and is already ticked.
- IBM Carbon icons instead of Material Symbols (brand logos and song status badges keep their own shape).
- A lite mode (Display) for weak head units and older phones: no animated covers, no screen transitions, no loading shimmer, and fewer covers kept in memory, decoded in 16 bit (the image part applies after a restart). Other animations, such as sheets and the seek bar, stay.
- A split-screen player for narrow windows.

![Choosing the function of every player button under Display](docs/media/player-buttons.webp)

### Settings

Settings are grouped into Display, Car, Playback, YouTube Music, Data and Legacy features. The Car page collects the options for driving: night dimming, screen saver, resume on start, buffer and key bindings.

## Layout and design

The look follows a flat, IBM-Carbon-like design language: square corners, ruled lists, 56 dp rows, one accent colour used for the main action only, and IBM Plex Sans as the default typeface. Rows show title, artist and duration and nothing decorative; technical details such as codecs are one tab away in the player pane.

| Window | Layout |
| --- | --- |
| 640 dp wide or more, a track loaded or not | Content, queue and player side by side (three panes), or queue and player alone (two panes) when the library column is folded away |
| Narrower windows (split screen, phone) | One column, bottom navigation, player as a sheet; the same flat design and themes |

With the library column folded away, the queue and the player share the window; the player's Codecs tab shows the live technical details of the stream:

![Queue and the Codecs tab: codec, bitrate, buffer, download rate and network](docs/media/codecs-tab.webp)

On a phone the player takes the whole screen and the same settings sit in one column:

![The queue and its search field in the phone layout](docs/media/phone.webp)

The large-screen layout is chosen from the physical display, not from the current window, so entering split screen does not rebuild the whole interface. You can force it on or off under Display → Layout profile.

## Themes

Every theme is a fixed palette; there are no colours generated from the album art.

![Switching themes under Display: Carbon with its light variant, MS-DOS Editor, GameBoy Classic Light, Hacker Green, E-Ink, Mutagen Ooze](docs/media/themes.webp)

![Carbon dark and light, Mutagen Ooze, fairyfloss, Kawaii dark and light, Dracula, AMOLED black, Pink Bow](docs/media/themes-overview.webp)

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

Colour values of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes follow the VS Code themes of the same name (MIT licensed). Kawaii and Pink Bow are own pink palettes. See [docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md).

## Keyboard control

Settings → Car → *Keys* lets you bind keyboard keys to actions. Tap an action, press the key.

- Default navigation: **W A S D** move the focus, **E** selects, **Q** goes back.
- Actions you can bind: play/pause, next, previous, seek, like, radio, shuffle and repeat.
- Letters, digits and the space bar go to a focused text field first, so typing is never swallowed.
- Keys that are not bound pass through unchanged.


## Privacy

- No analytics and no crash reports. The app checks for updates only when you switch that on under Settings → Updates; it then asks the GitHub release list of this project once an hour and nothing else.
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
- Comments (a tab in the player that reads the top YouTube comments of the playing video, read only; not every track has comments). Unlike the others, this one is switched on by default.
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
- Any phone or tablet. The panes (three, or two with the library column folded away) appear on windows at least 640 dp wide. The large-screen profile is chosen automatically from the physical display: a smallest side of 540 dp or more, or a landscape-built display (such as a head unit panel) with a longest side of 640 dp or more.

Download the APK from the [Releases page](https://github.com/ObscureNexus/ObscureTune/releases) and check its SHA-256 sum (see [docs/install](docs/install/README.md)), or build from source. Release builds use the application ID `com.obscure.tune`, debug builds `com.obscure.tune.debug`; both install next to Metrolist, which they neither replace nor read. An update must have the same application ID and be signed with the same key. See [docs/install](docs/install/README.md) before updating or uninstalling.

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
| Wide screens | One column with a player sheet | Three panes (content, queue, player), or two (queue, player) with the library column folded away, from 640 dp window width with the large-screen profile |
| Online extras | Lyrics, Listen Together, Device Connect, Discord, scrobbling, import, recognition and SponsorBlock are on | All of them are off until you enable them under *Legacy features* |
| Statistics and updates | Wrapped and statistics screens, in-app updater | Wrapped and the statistics screens are removed, the updater is switched off |

### Added in this fork

**Layout and navigation**
- An automatic large-screen profile for tablets and head units, chosen from the physical display (smallest side 540 dp, or a landscape-built display with a longest side of 640 dp), with a manual override under Display.
- Three panes on wide windows; a button folds the library column away and leaves two (queue and player). Optional mirrored panes (player on the left). Context menus open as a side panel instead of a bottom sheet.
- Icon-only navigation tabs that name themselves on long press, hover or focus; a settings button in the header; the history symbol moved into the library header.
- Lists instead of tiles on every screen, with three list densities, three touch target sizes (56, 64, 72 dp) and three text sizes.
- One mini player (previous, play/pause, next, a playlist button), swipe to dismiss. A split-screen player for narrow windows.
- The full-screen player opens on its Queue tab, swipes between tabs, hides its tab header while a list scrolls down and puts the queue search behind a floating symbol.

**Player**
- Player tabs: Cover, Queue (full screen), Lyrics (with offset and the full lyrics menu), Codecs (codec, bitrate, sample rate, buffer ahead, live download rate, boost, network), Related and, for tracks that have one, Video.
- Ten freely assignable buttons, the large centre button included, with seventeen functions: previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session. The Download button shows the live download state.
- A gesture mode for the cover (tap, swipe sideways, swipe up and down for the volume).
- Bindable keyboard and steering wheel keys (W, A, S, D, E, Q by default) that never swallow text input; visible focus rings for keyboard and D-pad.
- Volume boost that really switches the equalizer chain on, and a lower audio quality for mobile data.

**Library and lists**
- The library is kept on the device and shown first; playlist names appear before the rest, and the library is preloaded shortly after start. A sync symbol shows whether the copy is stored, refreshing, current or failed.
- Playlist pages show the stored copy after eight seconds when the network is slow; playlists refresh on Wi-Fi every 30 minutes.
- A downloaded-only filter, sorting by listening time, the last used playlist first when adding a song, "Play next" in the order you added tracks.

**Car and head unit**
- Offline mode, "download only on Wi-Fi", resume on start with a start volume, pause for navigation prompts (Android 8.0 or newer), night dimming or a day and night theme, a screen saver with cover, title and clock, a large buffer by default, an optional preference for IPv4.
- Notification and Android Auto symbols in the same Carbon style, and the new launcher icon, TV banner and start screen with a loading bar.

**Design**
- Fifteen fixed colour themes (Carbon, Mutagen Ooze, GitHub, Gruvbox Material, Tokyo Night, Dracula, fairyfloss, Kawaii, Pink Bow, AMOLED black, MS-DOS Editor, FakeDonald's, GameBoy Classic Light, Hacker Green, E-Ink), several with a light variant; IBM Carbon icons and IBM Plex Sans; a lite mode for weak hardware.

**Privacy**
- No analytics, no crash reports, no support prompt; an update check against the GitHub releases of this project that is off until you switch it on, with download, SHA-256 check and installation of the signed release APK. A privacy statement in the app; the library database stays out of Android's cloud backup; Last.fm is asked for artist data only when scrobbling is on; offline mode also locks the web-view login pages; a private session that pauses listening history, history sync and scrobbling.

### Removed in this fork

- The iOS and desktop targets with their packaging and CI, Wrapped and the statistics screens, the in-app updater, crash reporting and the "Enjoying the app?" prompt.
- Material themes and generated colour palettes, the font page, the alternative app icons, the mini player styles and most player style options, unused strings and unused code.
- The online extras are not removed but off by default: lyrics, Listen Together, Device Connect, Discord, scrobbling, playlist import, music recognition and SponsorBlock (Settings, Legacy features).

## How it relates to other projects

ObscureTune is part of a family of free YouTube Music clients for Android. This overview is based on the projects' own descriptions.

| Project | Base | Focus |
| --- | --- | --- |
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | – | YouTube Music client for Android, iOS and desktop; Material 3 Expressive; lyrics, casting, Listen Together, scrobbling |
| **ObscureTune** | Metrolist | Information-dense interface for tablets, head units and phones, two or three panes on wide screens, keyboard control, no tracking |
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
- Colour palettes of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes, MIT ([docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md))
- Icon outlines from IBM Carbon (Apache-2.0, [docs/THIRD_PARTY_ICONS.md](docs/THIRD_PARTY_ICONS.md)) and Google Material Symbols (Apache-2.0)
- Open source libraries under their own licences

YouTube and YouTube Music are trademarks of Google LLC. This project is not affiliated with Google or YouTube.

## Terms of use

Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. You use ObscureTune at your own risk and are responsible for the consequences; the contributors are not liable for damages, claims or actions against your account. YouTube Music is region-restricted: where it is not available you need a VPN or proxy in a supported region.

## Provider and contact

ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com). ObscureTune is developed with the help of AI assistants, Claude (Anthropic) and Codex (OpenAI).
