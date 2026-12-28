# Contributing to ObscureTune

To install the app, use the [installation guide](install/README.md) and the [Android notes](install/android.md). The change log of this fork is [AHU_FORK.md](AHU_FORK.md).

Start with [development.md](development.md) to build the app and find the code for your change. Then run the relevant [checks](checks.md). Read [strings.md](strings.md) when adding UI text or changing translations.

For the Android architecture map and maintenance boundaries, see [ARCHITECTURE.md](ARCHITECTURE.md).

Contributor rules are in [AGENTS.md](../AGENTS.md).

## References for specific changes

Read these when working on the corresponding feature. They are not prerequisites for a first contribution.

| Area | Reference |
| --- | --- |
| Package-manager recipes and distribution automation | [Distribution](distribution.md) |
| Sizes, type, headers, lines and separators of the flat themes | [UI rules](UI.md) |
| Artwork, animated covers and system colors | [Rendering](rendering.md) |
| Playlist folders and manual library ordering | [Playlist folders](playlist-folders.md) |
| Media menus, action ownership and platform differences | [Media menus](media-menus.md) |
| YouTube integration, pagination and live tests | [InnerTube](innertube.md) |
| Cache, downloads and storage safety | [Audio caching](audio-cache.md) |
| Crash recovery, saved reports and downgrade safety | [Crash recovery](crash-recovery.md) |
| Android service binding and startup | [Android startup](android-startup.md) |
| Device pairing and remote playback | [Device Connect](device-connect.md) |
| Shared rooms, codecs and invitation links | [Listen Together](listen-together.md) |
| Playback failures and automatic error skipping | [Playback errors](playback.md) |
| Audio processing and equalizer profiles | [Audio processing](audio-processing.md) |

## Release and CI

- [Releasing](releasing.md) covers the local build, signing and publication of ObscureTune releases.
- [Build performance](build-performance.md) covers local Gradle caching, build measurement and Kotlin compiler settings.
- [Test fixtures](test-fixtures.md) records provenance and regeneration commands.
- [Romanization and language detection](romanization.md) covers glyphmind, dictionary downloads and local translation decisions.
- [Translation attribution](translation-attribution.md) records imported translation credits and revisions.

Stable release history is in [changelog.md](changelog.md).
