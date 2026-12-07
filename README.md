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

ObscureTune is a YouTube Music player for Android, built for tablets, car head units and phones. On wide screens it shows your library, queue and player side by side; on phones the same flat design adapts to one column. Lists are dense, and the extras are switched off until you want them. It is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist) and **not affiliated with, endorsed by or sponsored by** YouTube, Google, IBM or the Metrolist project.

**[Download the latest APK](https://github.com/ObscureNexus/ObscureTune/releases/latest)** · Android 7.0 or newer · GPL-3.0

![Three panes on a tablet: the library on the left, the queue in the middle, the player on the right](docs/media/library-three-panes.webp)

![Queue and the Codecs tab: codec, bitrate, buffer, download rate and network](docs/media/codecs-tab.webp)

![The queue in the phone layout](docs/media/phone-queue.webp)

## Highlights

- **Dense and flat:** ruled lists with title, artist and duration, in an IBM Carbon style. Technical details such as codec, bitrate, buffer and download rate are one tab away.
- **Everything at a glance:** on wide screens the library, the queue and the player sit side by side; fold the library away and the queue and player share the window. On a phone the same design runs in one column with a player sheet.
- **Yours to arrange:** ten freely assignable player buttons, a gesture mode for the cover, bindable keyboard and steering wheel keys, three list densities and text sizes.
- **Fifteen preset themes**, five with light variants, with individually editable colours for the flat themes. No colours are generated from the cover.
- **Queues and backups:** saved queues you can load later, and a shared backup folder: the app keeps one backup file in it and asks before restoring a newer one from another device.
- **Comments:** an optional, read-only tab with the top YouTube comments of the playing video, on by default.
- **Made for the car:** offline mode, a large buffer and song cache for dropouts, separate qualities for mobile data and downloads, night dimming, resume on start.
- **Quiet by default:** apart from the comments tab, the optional services are off: lyrics, Listen Together, Device Connect, Discord, scrobbling, playlist import, music recognition and SponsorBlock are off until you enable them under *Legacy features*.
- **No tracking:** no analytics, no crash reports. An optional update check asks the release list of this project, nothing else.

The complete list is in [docs/FEATURES.md](docs/FEATURES.md); more pictures are in the [gallery](docs/GALLERY.md).

## Install and update

Download the APK from the [Releases page](https://github.com/ObscureNexus/ObscureTune/releases) and check its SHA-256 sum (see [docs/install](docs/install/README.md)), or [build it from source](docs/BUILD.md). Release builds use the application ID `com.obscure.tune`, debug builds `com.obscure.tune.debug`; both install next to Metrolist, which they neither replace nor read.

Updates: the update check is off until you switch it on under *Settings → Updates*. It then looks at the GitHub releases of this project once an hour and nothing else. The download is checked against its SHA-256 sum before it is installed. Automatic installation is a separate option, also off by default. An update must have the same application ID and be signed with the same key. Read [docs/install](docs/install/README.md) before updating or uninstalling.

## Documentation

| Document | Contents |
| --- | --- |
| [docs/FEATURES.md](docs/FEATURES.md) | All features, layout rules, themes, keyboard control, optional features |
| [docs/PLAYBACK.md](docs/PLAYBACK.md) | Buffering, cache and offline measures for steady playback |
| [docs/BUILD.md](docs/BUILD.md) | Build, signing, code style and project layout |
| [docs/development.md](docs/development.md) | Code map and guides inherited from Metrolist (Android parts apply) |
| [docs/AHU_FORK.md](docs/AHU_FORK.md) | Change log of this fork, in German |

## Privacy

- No analytics and no crash reports. The app talks to YouTube Music for search, playback and downloads; if you sign in, the account cookies stay on the device.
- Library, history, cache and settings are stored in the app's private storage, and so are downloads unless you choose the shared music folder or another folder; files there stay when you uninstall. Android's cloud backup does not include the library database.
- Lyrics, Listen Together, Discord, scrobbling and the other online extras are off until you switch them on; only the comments tab, which reads public YouTube comments, is on by default. Artist pages ask Last.fm for names, photos and biographies only when you enable Scrobbling. With lyrics on, the title, artist, album and duration of the playing track go to the lyrics services you enabled. The comments tab reads public comments from YouTube.
- The update check is off until you switch it on.

The full statement is in the app under Settings → Data → *Privacy statement*.

## Differences from Metrolist

ObscureTune keeps Metrolist's playback, YouTube Music connection and most of its library code. It changes the interface (flat lists, multi-pane layout, fixed themes, Carbon icons and IBM Plex Sans) and the defaults (extras off, large buffer, song cache on). It is Android only: the iOS and desktop targets, Wrapped and the statistics screens, crash reporting, the font page, the alternative app icons and the Material themes with generated palettes are removed. The in-app updater was rebuilt to follow this project's releases and is off until you enable it. The detailed log of every decision is [docs/AHU_FORK.md](docs/AHU_FORK.md) (in German).

## Reporting problems

Report a problem as an issue at [github.com/ObscureNexus/ObscureTune](https://github.com/ObscureNexus/ObscureTune/issues). Include the app version (Settings, About), the Android version and device, the screen size and density (or the window width in dp), the layout profile and theme set under Display, whether it is the debug or the release build, and the steps to reproduce it. Do not post tokens, cookies or private playlist contents.

## Licence and attribution

ObscureTune is free software under the [GNU General Public License, version 3](LICENSE). It comes with no warranty, to the extent permitted by law.

It is based on Metrolist by the Metrolist contributors, whose copyright notices stay in the source files; their names are in [AUTHORS.md](AUTHORS.md) and the full history is at [github.com/MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist). It uses InnerTubeX for the YouTube connection. Thanks to everyone who contributed to these projects.

Included components:

- IBM Plex Sans, SIL Open Font License 1.1 ([docs/THIRD_PARTY_FONTS.md](docs/THIRD_PARTY_FONTS.md))
- Colour palettes of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes, MIT ([docs/THIRD_PARTY_THEMES.md](docs/THIRD_PARTY_THEMES.md))
- Icon outlines from IBM Carbon (Apache-2.0, [docs/THIRD_PARTY_ICONS.md](docs/THIRD_PARTY_ICONS.md)) and Google Material Symbols (Apache-2.0)
- Open source libraries under their own licences

YouTube and YouTube Music are trademarks of Google LLC; IBM and Carbon are trademarks of International Business Machines Corporation. This project is not affiliated with them.

## Terms of use

Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. You use ObscureTune at your own risk and are responsible for the consequences; the contributors are not liable for damages, claims or actions against your account. YouTube Music is region-restricted: where it is not available you need a VPN or proxy in a supported region.

## Provider and contact

ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com). ObscureTune is developed with the help of AI assistants, Claude (Anthropic) and Codex (OpenAI).
