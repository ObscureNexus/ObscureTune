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

ObscureTune plays YouTube Music on tablets, Android car head units and phones, with or without an account. It is an independent fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist) with a flat, dense interface inspired by IBM Carbon.

![Library, queue and player side by side on a tablet](docs/media/library-queue-player.webp)

<p align="center">
  <img src="docs/media/comments-tab.webp" alt="Queue and the Comments tab with replies and likes" height="380" />
  &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
  <img src="docs/media/phone-codecs.webp" alt="The Codecs tab in the phone layout" height="380" />
</p>

## Features

### Interface

- **Three panes:** library, queue and player side by side on wide screens. Fold the library away or mirror the layout.
- **Flat Carbon look:** square corners, ruled lists, one accent colour, IBM Plex Sans.
- **25 themes:** Carbon, Mutagen Ooze, Gruvbox, Tokyo Night, Dracula, AMOLED black, MS-DOS, GameBoy, E-Ink and more, all with editable colours.
- **Your density:** list spacing, touch targets of 56, 64 or 72 dp and text size.

### Player

- **15 assignable buttons:** pick from 18 functions, including radio, sleep timer, download, speed and private session.
- **Seven tabs:** cover, queue, lyrics, comments, related songs, video and codecs.
- **Codecs tab:** live codec, bitrate, sample rate, buffer, download rate and network.
- **Cover gestures:** tap to pause, swipe sideways to skip, swipe up or down for volume.

### Sound

- **Equalizer:** MetroEQ with presets and AutoEQ, plus up to +12 dB volume boost.
- **Effects:** compressor, warmth, lo-fi and reverb.
- **Smooth playback:** gapless albums, crossfade and loudness normalisation, in the background and without ads.

### Library and offline

- **Fast on slow networks:** library and playlists open from the copy on your device.
- **Offline mode:** plays downloads and fully cached songs only.
- **Downloads where you want them:** private storage, a folder or an SD card.
- **Queues and playlists:** up to 20 saved queues, fuzzy queue search and local playlist folders.

### Car and head unit

- **Steering wheel, keyboard and D-pad:** bind keys to actions, with visible focus rings.
- **Ready when you start:** resume on start with a set volume, pause for navigation prompts.
- **Built for tunnels:** large buffer by default and a separate audio quality for mobile data.
- **Night and older devices:** dimming, day and night themes, a screen saver and a performance mode.

### Optional, off by default

Synced lyrics and translation, Listen Together, Device Connect, casting, Discord presence, Last.fm and ListenBrainz scrobbling, playlist import, music recognition and SponsorBlock.

[All features in detail](docs/FEATURES.md)

## Installation

1. Download the APK from the [latest release](https://github.com/ObscureNexus/ObscureTune/releases/latest).
2. Open it on Android 7.0 or newer and allow the installation.
3. Later versions are offered in the app; [verify a download](docs/install/README.md#verify-a-download) if you like.

## Documentation

[Features](docs/FEATURES.md) · [Changes from Metrolist](docs/FEATURES.md#differences-from-metrolist) · [Gallery](docs/GALLERY.md) · [Build](docs/BUILD.md) · [Developer docs](docs/README.md) · [Privacy, credits and terms](docs/PROJECT_INFO.md)

## Project

- **Privacy:** no analytics or crash reports. Shared-folder backups contain saved service credentials and are not encrypted; keep the folder private.
- **Credits:** built on [Metrolist](AUTHORS.md) and InnerTubeX, with IBM Carbon icons and IBM Plex Sans. Developed with the help of Claude (Anthropic) and Codex (OpenAI).
- **Licence:** [GPL-3.0](LICENSE), without warranty.
- **Disclaimer:** not affiliated with YouTube, Google, IBM or Metrolist. Using an unofficial client may violate YouTube's Terms of Service.
