# Project information

Back to the [README](../README.md).

## Privacy

- No analytics and no crash reports. The app talks to YouTube Music for search, playback and downloads; sign-in cookies are stored in the app's secure settings and used for authenticated YouTube Music requests.
- Library, history, settings and audio files are stored locally. Android cloud backup excludes the library database, secure settings and app-managed audio. Device-transfer rules exclude secure settings and app audio but allow the database; actual transfer depends on Android. Explicit ObscureTune backup ZIPs contain the database and settings but no audio files; settings include most saved service credentials, except the Discord login, and the ZIPs are not encrypted by the app. Keep exported or synced backups private. Downloads in a shared music folder or another chosen location can remain after uninstall.
- Listen Together, Discord, scrobbling, SponsorBlock and lyrics translation are off until enabled. Discord signs in on Discord's own authorisation page (OAuth with PKCE) with a limited presence permission: the app never sees your Discord password or full account token, the login is kept in the encrypted settings and left out of backups, and you can revoke it under Authorised Apps in Discord. The public comments tab and AI-artist blocklist are enabled by default; comments load from YouTube when opened and the blocklist downloads from GitHub. Artist pages use Last.fm for names, photos and biographies only when you enable Scrobbling. With lyrics on, the playing track's title, artist, album and duration go to the lyrics services you enabled.
- The update check is on by default: once an hour the app asks the GitHub releases of this project whether a newer version exists, and nothing else. Switch it off under Settings → Updates.

The full statement is in the app under Settings → Data → *Privacy statement*.

## Reporting problems

Report a problem as an issue at [github.com/ObscureNexus/ObscureTune](https://github.com/ObscureNexus/ObscureTune/issues). Include the app version (Settings, About), the Android version and device, the screen size and density (or the window width in dp), the layout profile and theme set under Display, whether it is the debug or the release build, and the steps to reproduce it. Do not post tokens, cookies or private playlist contents.

## Licence and attribution

ObscureTune is free software under the [GNU General Public License, version 3](../LICENSE). It comes with no warranty, to the extent permitted by law.

It is based on Metrolist by the Metrolist contributors, whose copyright notices stay in the source files; their names are in [AUTHORS.md](../AUTHORS.md) and the full history is at [github.com/MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist). It uses InnerTubeX for the YouTube connection. Thanks to everyone who contributed to these projects.

Related projects: [OuterTune](https://github.com/OuterTune/OuterTune), [AsterTune](https://github.com/yuuichi-s/AsterTune), [InterTune](https://github.com/ItzSkyeYT/InterTune) and [ArchiveTune](https://github.com/rukamori/ArchiveTune).

Included components:

- IBM Plex Sans, SIL Open Font License 1.1 ([docs/THIRD_PARTY_FONTS.md](THIRD_PARTY_FONTS.md))
- Colour palettes of the GitHub, Gruvbox Material, Tokyo Night, Dracula and fairyfloss themes, MIT ([docs/THIRD_PARTY_THEMES.md](THIRD_PARTY_THEMES.md))
- Icon outlines from IBM Carbon (Apache-2.0, [docs/THIRD_PARTY_ICONS.md](THIRD_PARTY_ICONS.md)) and Google Material Symbols (Apache-2.0)
- Open source libraries under their own licences

YouTube and YouTube Music are trademarks of Google LLC; IBM and Carbon are trademarks of International Business Machines Corporation. This project is not affiliated with them.

ObscureTune is not affiliated with, endorsed by or sponsored by YouTube, Google, IBM or the Metrolist project.

## Terms of use

Using a third-party client to access YouTube Music may violate YouTube's Terms of Service. You use ObscureTune at your own risk and are responsible for the consequences; the contributors are not liable for damages, claims or actions against your account. YouTube Music is region-restricted: where it is not available you need a VPN or proxy in a supported region.

## Provider and contact

ObscureNexus, [info@obscurenexus.com](mailto:info@obscurenexus.com). ObscureTune is developed with the help of AI assistants, Claude (Anthropic) and Codex (OpenAI).
