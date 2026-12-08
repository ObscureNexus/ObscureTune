# Project information

Back to the [README](../README.md).

## Privacy

- No analytics and no crash reports. The app talks to YouTube Music for search, playback and downloads; if you sign in, the account cookies stay on the device.
- Library, history, cache and settings are stored in the app's private storage, and so are downloads unless you choose the shared music folder or another folder; files there stay when you uninstall. Android's cloud backup does not include the library database.
- Lyrics, Listen Together, Discord, scrobbling and the other online extras are off until you switch them on; only the comments tab, which reads public YouTube comments, is on by default. Artist pages ask Last.fm for names, photos and biographies only when you enable Scrobbling. With lyrics on, the title, artist, album and duration of the playing track go to the lyrics services you enabled. The comments tab reads public comments from YouTube.
- The update check is on by default: once an hour the app asks the GitHub releases of this project whether a newer version exists, and nothing else. Switch it off under Settings → Updates.

The full statement is in the app under Settings → Data → *Privacy statement*.

## Reporting problems

Report a problem as an issue at [github.com/ObscureNexus/ObscureTune](https://github.com/ObscureNexus/ObscureTune/issues). Include the app version (Settings, About), the Android version and device, the screen size and density (or the window width in dp), the layout profile and theme set under Display, whether it is the debug or the release build, and the steps to reproduce it. Do not post tokens, cookies or private playlist contents.

## Licence and attribution

ObscureTune is free software under the [GNU General Public License, version 3](../LICENSE). It comes with no warranty, to the extent permitted by law.

It is based on Metrolist by the Metrolist contributors, whose copyright notices stay in the source files; their names are in [AUTHORS.md](../AUTHORS.md) and the full history is at [github.com/MetrolistGroup/Metrolist](https://github.com/MetrolistGroup/Metrolist). It uses InnerTubeX for the YouTube connection. Thanks to everyone who contributed to these projects.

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
