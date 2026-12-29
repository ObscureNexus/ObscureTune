# Features

Everything ObscureTune does, in one place. The [README](../README.md) names the highlights; the change log of this fork is [AHU_FORK.md](AHU_FORK.md) (in German).

## Playback

- Search YouTube Music and play songs, albums, playlists and artists, with background playback and no ads.
- Sign in to see your library, playlists, liked songs and history; or use the app without an account.
- Queue with drag handles, swipe-to-remove with undo, and a fuzzy search that ignores accents ("bljn" finds "Billie Jean").
- Saved queues: keep up to 20 queues under a name and load one later, for example to continue a shuffled playlist without adding the tracks you already heard again. A queue is saved with the tracks in the order shown (suggestions that follow the queue are left out) and starts at the track that was playing.
- Music effects (player menu, a player button of its own and Playback settings): a compressor (light, medium, strong) that evens out loud and quiet passages, warmth (soft saturation in three strengths), a lo-fi switch (muffled highs, reduced sample rate and bit depth), a reverb (room, hall, plate) with a mix control, and a peak limiter behind them that keeps the output from clipping. With an effect on, the audio is no longer handed to the hardware offload.
- First setup: the theme step also offers the switches for colours from the cover and the light variant, and a step of its own lets you choose what the player buttons do.
- Player buttons (Display): the bottom row of the player can be hidden, and a second row of five buttons, off by default, can be switched on below it. All fifteen buttons are assignable; a function sits on one button at most. Choices saved before keep their ten buttons and get the unused functions in the second row.
- Playback › Queue can spread artists when shuffling: a shuffled queue then avoids placing tracks of the same artist within three positions of each other, as far as the queue allows.
- Equalizer (MetroEQ, with presets and AutoEQ), volume boost of up to +12 dB, loudness normalisation and crossfade.
- Large buffer option for dropouts such as tunnels. The song cache is on by default, so fully cached tracks keep playing when the signal is lost; the cache has a size limit, so download the tracks you want to keep.
- Music video tab in the player for tracks that have a video.
- A separate audio quality for mobile data (Settings → Playback), so the car can use less data than Wi-Fi.
- A separate quality for downloads (Settings → Playback → Download quality); "Same as above" follows the playback quality.
- A sync folder (Settings → Data → Backup & import): pick a folder that your devices share, for example a cloud or Syncthing folder. The app keeps one backup file in it and asks at start whether to restore a newer one from another device. Nothing is restored without asking; the file contains your library and settings, so keep the folder private.
- A private session: one button or menu entry pauses the local listening history, the YouTube history sync and scrobbling until you switch it off. Playback still contacts YouTube Music, and it does not undo anything that was sent earlier.

## Library and offline use

- The library is kept on the device and shown immediately; a sync symbol shows whether the copy is stored, refreshing, current or failed.
- Playlists open from the stored copy first. When the network is slow the stored copy is shown after a short wait instead of an empty screen.
- Offline mode, downloads from the song actions and a "download only on Wi-Fi" switch. Offline mode blocks new online requests from the app's guarded network clients (streams, covers, sign-in pages, Listen Together); only downloaded and cached songs play. Device Connect and Cast use the local network and stay available. Transfers that are already running and local-network playback have not been verified.
- A switch in the library header shows only downloaded items.
- Downloads can go to the app's private storage, the shared music folder or a folder you choose. The folder can be on an SD card, as long as the system file picker offers it.
- Library sorting includes the listening time of each track.
- Settings → Storage selects removable storage for downloads and the audio cache; existing downloads move. Android removes app-specific files on uninstall, so use a custom folder for downloads you keep. [Storage details](audio-cache.md#removable-storage-on-android).
- Manual playlist sorting with draggable covers, and local [playlist folders](playlist-folders.md).

## Interface

- Three panes on wide screens: content on the left, queue in the middle, player on the right. A button next to the home tab folds the left column away; queue and player then share the whole window as two panes, and the choice is remembered. The panes stay in place, empty, when nothing is playing.
- A maximise button on every player tab slides the title and player buttons away; a second tap brings them back.
- Mirroring puts the player on the left.
- Column widths for wide screens: standard, wide queue or wide player (Display → Layout). With a wide queue the list shows artist and time in their own columns.
- The queue search opens from a symbol in the queue header.
- Context menus open as a side panel instead of a bottom sheet on wide screens.
- Ten freely assignable player buttons, the play button included: choose which of previous, rewind, play/pause, next, forward, radio, like, song actions, shuffle, repeat, audio, share, sleep timer, video, download, speed and private session sits on which button, with a preview in the settings.
- Adjustable list density, touch target size and text size.
- Editable theme colours (Settings → Display → *Edit theme colours*): a row of swatches shows the colours of the chosen flat theme; open it to change background, the three layers, lines, text, secondary text, accent, second accent and error by their hex value, with a live preview. The changes belong to that theme only and can be reset.
- Animated switching between the player tabs (cover, lyrics, codecs and so on): a short slide, off in performance mode and with reduced motion. The cover opens the album when you tap it (not in the cover gesture mode).
- A gesture mode for the player cover (Settings → Car): tap to play or pause, swipe sideways for the next or previous song, swipe up or down for the volume.
- In the full-screen player the tab header hides while a list scrolls down and returns when you scroll up; the queue search sits behind a floating search symbol.
- Display › Layout can hide the status bar and the navigation bar; with both hidden the app is full-screen, and a swipe from the edge shows the bars briefly. Video full-screen restores the chosen state afterwards.
- The playlist you added to last comes first in the playlist picker and is already ticked.
- IBM Carbon icons instead of Material Symbols (brand logos and song status badges keep their own shape).
- A performance mode (Display) for weak head units and older phones: no animated covers, no screen transitions, no loading shimmer, and fewer covers kept in memory, decoded in 16 bit (the image part applies after a restart). Other animations, such as sheets and the seek bar, stay.
- Auto playlists (liked, downloaded, top, uploaded, cached) are off by default.
- Settings keep help texts behind an info icon in the flat themes. Sliders open when you tap the row, with the reset button beside the slider, and durations read in seconds ("s").
- Steering-wheel and keyboard keys can be assigned to volume up, volume down and mute (Settings → Car).
- One switch for the Comments tab instead of two.
- First setup can switch on comment writing.
- Playback settings are grouped into audio quality, behaviour, speed and pitch, sound, effects, crossfade, queue and cast.
- Title and artist can be drawn inside the seek bar between the elapsed and remaining time instead of in a frame of their own (Display → Player); the artist link is not available then.
- A split-screen player for narrow windows.

![Choosing the function of every player button under Display, on a phone](media/phone-display.webp)

## Settings

Settings are grouped into Display, Car, Playback, YouTube Music, Data and Optional features. The Car page collects the options for driving: night dimming, screen saver, resume on start, buffer and key bindings.

## Layout and design

Six principles guide the design: information over decoration, persistent context over nested navigation, direct access over extra taps, configurable controls over fixed workflows, consistent colours over artwork-generated palettes, and optional integrations over background activity.

The look follows a flat, IBM-Carbon-like design language: square corners, ruled lists, 56 dp rows, one accent colour used for the main action only, and IBM Plex Sans as the default typeface. Rows show title, artist and duration and nothing decorative; technical details such as codecs are one tab away in the player pane.

| Window | Layout |
| --- | --- |
| 640 dp wide or more, a track loaded or not | Content, queue and player side by side (three panes), or queue and player alone (two panes) when the library column is folded away |
| Narrower windows (split screen, phone) | One column, bottom navigation, player as a sheet; the same flat design and themes |

With the library column folded away, the queue and the player share the window; the player's tabs, such as Comments, Related and Codecs, sit next to the queue:

![Queue and the Comments tab with replies and likes](media/comments-tab.webp)

On a phone the player takes the whole screen and the same settings sit in one column:

![The Codecs tab in the phone layout: codec, bitrate, buffer, download rate and network](media/phone-codecs.webp)

The large-screen layout is chosen from the physical display, not from the current window (smallest side at least 540 dp, or a landscape-built display with a longest side of at least 640 dp), so entering split screen does not rebuild the whole interface. You can force it on or off under Display → Layout profile. Android TV always uses it.

## Themes

Every theme is a fixed palette. A switch below the theme choice ("Colours from the cover") replaces the colours of a flat theme with ones taken from the cover of the playing track; it is off by default.

![Switching themes under Display: Carbon with its light variant, MS-DOS Editor, GameBoy Classic Light, Hacker Green, E-Ink, Mutagen Ooze](media/themes.webp)


| Theme | Light variant |
| --- | --- |
| Midnight Synth (default) | – |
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

Colour values of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes follow the VS Code themes of the same name (MIT licensed). Kawaii and Pink Bow are own pink palettes. See [THIRD_PARTY_THEMES.md](THIRD_PARTY_THEMES.md).

## Keyboard control

Settings → Car → *Keys* lets you bind keyboard keys to actions. Tap an action, press the key.

- Default navigation: **W A S D** move the focus, **E** selects, **Q** goes back.
- Actions you can bind: play/pause, next, previous, seek, like, radio, shuffle and repeat.
- Letters, digits and the space bar go to a focused text field first, so typing is never swallowed.
- Keys that are not bound pass through unchanged.

## Car and head unit

- Offline mode, "download only on Wi-Fi", resume on start with a start volume, pause for navigation prompts (Android 8.0 or newer), night dimming or a day and night theme, a screen saver with cover, title and clock, a large buffer by default and an optional preference for IPv4.
- Notification and Android Auto symbols in the same Carbon style, and the launcher icon, TV banner and start screen with the flipping logo.
- Touch targets of 56, 64 or 72 dp.
- These options do not guarantee uninterrupted streaming or safe interaction while driving; compatibility depends on the device.
- Bindable keyboard and steering wheel keys with visible focus rings for keyboard and D-pad.

## Comments

A tab in the player reads the top YouTube comments of the playing video and, on request, their replies; it marks the creator's heart and your own like. Not every track has comments. It is on by default; switch it under Settings → *Display* → Player.

Comments show the author's picture, thread lines for replies and the creator's heart. A symbol over the list opens a bar at the bottom with the sort order (top or newest) and, when writing is on, the comment box; the bar closes with its X, like the search line of the queue.

A second switch, *Write comments* (off by default), adds Like, Reply and a field for your own comment while you are signed in. Turning it on shows a warning first: the actions are public and use YouTube's unofficial web interface, so they may lead to restrictions on the account. The actions are single taps with no automation, and the app cannot delete a comment; do that in YouTube.

## Optional features

These come from Metrolist. They are switched off by default. Enable or disable them under Settings → *Optional features*:

- Lyrics (synced lyrics from several providers, translation)
- Listen Together
- Device Connect
- Discord Rich Presence
- Scrobbling to Last.fm and ListenBrainz
- Playlist import
- Music recognition
- SponsorBlock

With a feature off, its entry points disappear and its background service is stopped. The code is still part of the app.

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
