# Metrolist AHU (Android Head Unit) Fork

Dieser Fork ist ein eigenständiges Projekt auf Basis von Metrolist (GPL-3.0, Urheber siehe Git-Historie). Er ist nicht mit den Metrolist-Maintainern verbunden. Der endgültige Produktname ist noch offen; „Metrolist“ steht hier nur als Herkunftsangabe.

Eigenständiger Fork von Metrolist für Android-Tablets/Head Units (8–14 Zoll, u. a. 1280×720, 1920×720, 1024×600). Nur Touch. Gestaltung nach `../docs/TUI_HANDBUCH_MUTAGEN_OOZE.md` (Prinzipien, nicht TUI-Spezifika).

> **Hinweis (Stand 1.0.7):** Diese Datei ist das chronologische Änderungsprotokoll des Forks und bleibt als Historie erhalten. Frühe Abschnitte beschreiben Zwischenstände, die später geändert oder entfernt wurden; maßgeblich sind der Code und die aktuellen Anleitungen ([BUILD.md](BUILD.md), [releasing.md](releasing.md), [checks.md](checks.md), [playback.md](playback.md)). Der Abschnitt „Git / Upstream“ gibt den Ablauf aus der Anfangszeit wieder: Aktuell liegt `origin/main` auf dem Branch `publish`, `upstream` ist Metrolist, und Änderungen von dort werden einzeln übernommen statt als Vollmerge.

## Git / Upstream

- Remote `upstream` = mostafaalagamy/Metrolist. Branch `main` bleibt unverändert Upstream-Spiegel, Arbeit auf `ahu/main`.
- Updates: `git fetch upstream && git merge upstream/main` (rerere aktiv). Letzter Test: Upstream hatte keine neuen Commits, ein Merge ist noch nicht erprobt. Insbesondere YouTube-/InnerTube-Code (`shared/.../api`, `youtube`, innertubex) wird nie lokal verändert.
- Regel für Konfliktarmut (größte Eingriffsflächen in Upstream-Dateien: `MetrolistApp.kt`, `LibraryScreen.kt`, `LibraryContent.kt`, `PlayerLayout.kt`; bei Merges dort zuerst prüfen): AHU-UI als **neue Dateien/Pakete** (`.../ui/ahu/`) und über **einen Schalter** einhängen; bestehende Upstream-Dateien nur an wenigen Einstiegsstellen minimal ändern. Desktop/iOS-Module bleiben im Baum, werden nur aus `settings.gradle.kts` ausgenommen.

## Profil statt Fest-Schalter

`Ahu.active` (`shared/.../ui/ahu/Ahu.kt`) wird zur Laufzeit aus der Einstellung `uiProfile` bestimmt (Einstellungen → Aussehen → „Large screens and cars“):

| Profil | Wirkung |
|---|---|
| AUTO (Standard) | aktiv, wenn die **kleinste Display-Seite ≥ 600 dp** ist (Gerät, nicht Fenster; Split-Screen ändert das Layout also nicht grundlegend). Handys bleiben im Standard-Layout. |
| STANDARD | Upstream-Layout. |
| DRIVE | immer das Großbildschirm-Layout. |

Drei Schalter, nach Zweck getrennt:
- `Ahu.active`: Layout und Dichte (Listen, Header-Tabs, Touchziele, Schriftgröße ×1,2, gekürzter Einrichtungsassistent).
- `Ahu.mutagenTheme`: wahr, wenn „Theme mode“ auf **Mutagen Ooze** steht (eigener Eintrag neben Auto, Light, Dark, Pure black, unabhängig vom Layout-Profil). Feste dunkle Palette statt Upstream-Farben. Standard ist inzwischen **Midnight Synth** mit grünem Akzent.
- `Ahu.hideExtras` (`active` und nicht `showAdvancedFeatures`): blendet Statistiken, Integrationen, Listen Together, Android Auto, AI-Übersetzung aus.

Updater: seit 1.0.2 aktiv und auf die GitHub-Releases dieses Projekts gerichtet (siehe Eintrag „Updater“ am Ende); die Prüfung ist aus, bis der Nutzer sie einschaltet.

## Fahr-Optionen (Einstellungen → „Fahren“)

Ideen teils aus den YouTube-Morphe-Patches, bewertet für Musik im Auto. Standardwerte gelten nur bei aktivem Profil (`Ahu.active`), sonst bleibt Upstream-Verhalten.

| Option | Status | Begründung |
|---|---|---|
| Puffer: Normal / Groß (Einstellungen → Player und Audio → Driving) | umgesetzt | Funklöcher und Tunnel. Normal = Upstream (Nachladen unter 20 s, bis 90 s voraus, 2 MB). Groß = Standard im Fork (Nachladen unter 60 s, bis 240 s voraus, 6 MB). Wirkt live, ohne Neustart. Gilt auch für den vorgeladenen Folgetitel (Gapless-Playlist und zweiter Player nutzen dieselbe `PlaybackLoadControl`; der zweite Player hat ein eigenes Byte-Budget, Spitzenbedarf also bis 2 × 6 MB). Aus dem Code abgeleitet, nicht auf einem Gerät gemessen. |
| Nächsten Titel früher laden | entfällt | Upstream startet den Preload des Folgetitels schon 5 s nach Start des aktuellen (`NEXT_TRACK_PRELOAD_DELAY_MS`), dazu Gapless und Crossfade (`docs/playback.md`). Kein Bedarf. |
| Song-Cache standardmäßig an | umgesetzt | Bereits gespielte Titel bleiben bei Funkverlust verfügbar (Standardwert `songCacheEnabled` von aus auf an, Fork-Abweichung). |
| Sleep-Timer-Taste im Player-Bereich | umgesetzt | Die schwebende Queue-Leiste (mit Sleep-Timer) entfällt in der Drei-Spalten-Ansicht. Reihe unter der Seekbar: −N s, Like, Shuffle, Repeat, Sleep-Timer, +N s. |
| Spultasten −/+ N s im Player-Bereich | umgesetzt | Nutzt die vorhandene Einstellung `seekDurationSeconds`. Ersetzt Doppeltipp, der beim Fahren fehleranfällig ist. |
| Breitere Ziehgriffe in der Warteschlange | umgesetzt | Touchziele ≥ 56 dp. |
| Sync-Taste in der Warteschlange (links neben dem Schloss, nur im aktiven Profil) | umgesetzt | Startet die Upstream-Synchronisierung (`refreshStoredPlaylist`). Die Warteschlange kennt ihre Quelle nur über den Titel, die Playlist wird deshalb über den Namen zugeordnet: genau eine synchronisierbare Library-Playlist mit diesem Namen, sonst keine Taste. Mit einer Test-Playlist geprüft (Taste erscheint, Fehlerdialog ohne Verbindung); eine echte Synchronisierung mit Konto ist nicht getestet. |
| Home-Regale: Länge 3/5/8/12 und Video-/Stimmungs-Regale (Einstellungen → Aussehen → Large screens and cars) | umgesetzt | Die festen Werte aus `AhuHome.kt` sind Einstellungen (`homeShelfItems`, `homeShowAllShelves`). Gelten nur im aktiven Profil. |
| Entfernen ohne Rückfrage | entfällt | Das Entfernen aus der Warteschlange hat keinen Bestätigungsdialog, es gibt direkt „Rückgängig“. Das Löschen einer Playlist fragt nach und soll das wegen Datenverlust auch tun. |
| Größere Touch-Fläche der Seekbar | entfällt | Der Standard-Slider von Material 3 hat bereits eine Zielhöhe von 48 dp (nach den M3-Vorgaben, nicht auf dem Gerät gemessen). Ein Wrapper für 56 dp brächte wenig und berührt die Upstream-Regel „Standard-Slider unverändert“. |

Bewusst nicht übernommen: eigene Seekbar-Thumbs/GIFs (Dekoration, Upstream-Regel), Doppeltipp-Spulen, Umsortieren per Long-Press (versehentliche Eingriffe), Mute-/Link-kopieren-/Watch-later-/PiP-Tasten (kein Nutzen im Auto), Live-/DVR-Seeking (Musik).

## Kontextmenü als Seitenpanel

Ab 960 dp Fensterbreite (aktives Profil) öffnen alle Sheets (`ModalBottomSheet`, darunter das Drei-Punkte-Menü) als Panel am linken Rand statt unten (`LocalAhuSidePanelWidth`, `AhuSidePanel`). In der Drei-Spalten-Ansicht deckt es genau die linke Spalte ab, sonst bis 440 dp. Tippen daneben oder Zurück schließt es. Hauptaktionen im Menü: Radio, Zu Playlist hinzufügen und, innerhalb einer Playlist, „Aus Playlist entfernen“; „Teilen“ steht als normaler Listeneintrag. Das „Entfernen“ in Playlisten ist nur im Code umgesetzt, nicht im Emulator geprüft.

## Absturz-Fenster

Entfernt, weil sie zum Upstream-Projekt führen: der Upload des Logs zu einem öffentlichen Paste-Dienst (samt Hinweis, Fortschritt und Wiederholen), die Update-Prüfung mit Dialog und Taste sowie die Texte „Report-Link teilen“. Erhalten: „Share logs“ (Android-Auswahldialog, der Nutzer wählt das Ziel selbst), „Copy logs“, „Crash logs“ und „Restart app“. Das Log wird weiterhin vor dem Teilen und Anzeigen geschwärzt (`redactCrashLog`). `CrashLogUploader` bleibt für Listen Together im Quellbaum (dort im Profil ausgeblendet). Das Fenster ist nur kompiliert, nicht im Emulator angesehen (die Activity ist nicht exportiert).

## Sound im Player-Bereich

Siebte Taste unter der Seekbar öffnet ein Panel (`AhuAudioSheet`): Lautstärke-Boost 0 bis +12 dB (der MetroEQ-Vorverstärker `audioBoostDb`, mit Spitzenschutz), Normalisierung mit Zielpegel (Aggressive −7, Loud −11, Balanced −14, Quiet −19 LUFS) und der Zugang zum vollständigen MetroEQ (Bänder, Presets, AutoEQ, Tempo). Die Funktionen sind Upstream; neu ist nur der schnelle Zugang. Änderungen wirken sofort (die Wiedergabe beobachtet die Einstellungen). Tonhöhe im Tempo-Dialog ist hier nicht angebunden. Nicht per Gehör geprüft, nur Bedienung im Emulator.

## Legacy features

Einstellungen → Legacy features (nur im aktiven Profil sichtbar). Zehn Schalter, alle standardmäßig aus: Lyrics, Listen Together, Device Connect, Discord, Scrobbling (Last.fm und ListenBrainz), Playlist-Import, Wrapped, Statistiken, Musikerkennung, SponsorBlock. Im Standard-Layout sind alle Funktionen an wie bei Upstream (`Legacy.*` ist dort immer wahr).

„Aus“ heißt zweierlei: (1) die Einstiegspunkte verschwinden (Konto-Menü, Integrationsliste, Home-Karte, Suche, Bibliotheksmenü, Einstellungszeilen, App-Intents), (2) `Legacy.sync()` stellt den eigenen Hauptschalter des Features aus (`listenTogetherEnabled`, `deviceConnectEnabled`, `enableDiscordIntegration`, `lastFmEnabled`, `listenBrainzEnabled`, `sponsorBlockEnabled`), damit Dienste, Verbindungen und Hintergrundarbeit nicht starten. Das nutzt Upstreams eigene Prüfungen, ohne sie zu ändern. Daten werden nie gelöscht. Beim Einschalten werden Listen Together und Last.fm wieder aktiviert, die übrigen Hauptschalter setzt man in der jeweiligen Integrationsseite selbst.

Grenzen: Der Code bleibt im Build, die App wird dadurch nicht kleiner; für den Arbeitsspeicher bringt nur das Wegfallen laufender Dienste etwas (nicht gemessen). Wer vom aktiven Profil zurück auf Standard wechselt, behält die ausgeschalteten Hauptschalter. Lyrics aus heißt: keine Lyrics-Taste im Player, keine Lyrics-Einstellungsseite, kein Laden oder Vorladen von Texten (`PlayerViewModel.setLyricsVisible` und `prefetchLyrics` sind dann wirkungslos); gespeicherte Texte bleiben in der Datenbank. Wrapped, Statistiken und Playlist-Import nur über die Oberfläche geprüft, nicht über Intents.

## Split-Screen-Player

Im aktiven Profil ersetzt `AhuPlayerPane(compact = true)` den Hochformat-Player (`PlayerScreen`, `ahuCompact`): Kopfzeile mit Einklappen, kleinem Cover (56 dp), Titel/Künstler und Menü, darunter Seekbar, die unveränderte Steuerung (zurück, Play, weiter), die Tastenreihe (±N s, Favorit, Shuffle, Repeat, Sleep, Sound) und der Rest der Höhe als Warteschlangen-Liste. Weggefallen sind im kompakten Fenster das große Cover, der Audio/Video-Umschalter, Cast, Teilen (steckt im Menü) und die Lyrics-Taste. Die Liste braucht Höhe: bei 640×720 Pixel (450 dp) bleiben vier Zeilen, bei sehr niedrigen Fenstern weniger. Das Hochformat-Layout von Upstream wird nicht mehr komponiert, wenn `ahuCompact` gilt. In `PlayerScreen.kt` steht dafür `@Suppress("ktlint")` an einer Stelle, damit der große Block nicht neu eingerückt wird und Upstream-Merges nicht konfliktieren.

## Carbon-Theme (Prototyp)

Neuer Eintrag „Carbon“ bei Theme mode (`ThemeMode.CARBON`, `Ahu.carbon`), Akzent Carbon-Blau. Er übersetzt die IBM-Carbon-Sprache auf die Material-Komponenten, ohne sie zu ersetzen:
- Farben: Gray 100 (`#161616`, Ebenen `#262626`, `#393939`, `#525252`), Blau `#4589FF` nur für die Hauptaktion (Play, Seekbar, Akzenttexte), Auswahl und Sekundärtasten in Grau (`carbonColorScheme`).
- Formen: alle Radien 0 (`CarbonShapes`, `ComponentShapes` als Getter), dazu Play-/Skip-Tasten, Toggle-Tasten, aktuelle Warteschlangenzeile.
- Schrift: IBM Plex Sans (OFL, siehe `docs/THIRD_PARTY_FONTS.md`) mit der Carbon-Skala (`carbonTypography`), ohne den Faktor 1,2 des Mutagen-Themes.
- Listen: flache Zeilen mit 1-dp-Linie (`ahuRowDivider`), Höhe 56 dp statt 64 dp, Cover 40 dp, kein Abstand und kein Seitenrand in Bibliothek/Home-Regalen und Warteschlange. Auf 1280×720: Warteschlange etwa 11 statt 9 Zeilen, Home-Regal 5 statt 4 (nach Screenshots gezählt). Trefferfläche der Zeile bleibt die ganze Zeile.
- Einstellungen: eckige Zeilen (`segmentedGroupShape`, `connectedShape`), Höhe 56 statt 72 dp, 1 dp Abstand in der Gruppenliste, Zeilenfarbe eine Stufe dunkler. Gesehen auf Integrations- und Last.fm-Seite.
- Tasten: Material-Tasten ignorieren das Theme. Rund 520 Stellen nutzen jetzt `ahuButtonShapes()`, `ahuIconButtonShapes()` und `ahuToggleableShapes()` (`ui/ahu/AhuShapes.kt`, 131 Dateien mechanisch ersetzt), im Carbon-Theme eckig. Dazu Regal-Pfeile und das Menü-Panel (`menuCorner`). Entscheidung: Carbon überall als Optik auf Material-Komponenten, keine eigene Komponentenbibliothek.
- Dichte: Einstellung „List density“ (Roomy 64 / Standard 56 / Compact 48 dp Zeilenhöhe, Cover = Zeile − 16 dp, Einstellungszeilen = Zeile + 8 dp), nur im Carbon-Theme. Compact zeigt in der Warteschlange 12 statt 11 Zeilen. Trefferflächen bleiben ≥ 48 dp (Regel des Forks war 56 dp; Compact unterschreitet sie bewusst).
- Bewegung: Carbon nutzt `MotionScheme.standard()`; mit den federnden Expressive-Kurven stürzte die App ab, weil animierte Eckradien von 0 aus unter null überschwingen.
- Formen: alle `RoundedCornerShape(...)`-Aufrufe (ca. 320) laufen über `ahuRounded(...)`, alle `CircleShape` über `AhuCircle` (`ui/ahu/AhuShapes.kt`), beide im Carbon-Theme eckig. Ausnahme: die Warteschlangenzeile rechnet mit `CircleShape.topStart` (dort ist der Wert im Carbon 0). Auch Künstlerbilder und Avatare sind damit eckig; will man sie rund, muss man die betroffenen Stellen ausnehmen. Suchfelder: `SearchBarDefaults.inputFieldShape` ersetzt.
- Seekbar: im Carbon-Theme flache rechteckige Spur (8 dp) mit schmalem Balken als Daumen statt Material-Slider-Optik (`PlaybackProgressSlider`). Damit weicht der Fork von der Upstream-Regel „Standard-Slider unverändert“ ab (bewusst, nur Carbon). Gepufferter Bereich wird dort nicht gezeichnet.
- Kopfzeilen kompakter: Warteschlange 48 statt 64 dp, Regalköpfe 44 dp mit `titleLarge`.
- Themes sind Token-Sätze (`AhuTokens` in `AhuTheme.kt`): `CarbonGray100` (dunkel, Theme mode „Carbon“) und `CarbonWhite` (hell, „Carbon Light“); `toColorScheme()` bildet jeden Satz auf die Material-Rollen ab. Ein weiteres Theme braucht nur einen neuen Token-Satz und einen `ThemeMode`-Eintrag. Dark, Light und Mutagen Ooze bleiben erhalten (Entscheidung: vorerst alle behalten).
- Player-Bereich (`AhuPlayerPane`): Play doppelt so hoch wie die unteren Tasten (112 dp); links Raster Zurück über Rücklauf, rechts Weiter über Vorlauf; untere Reihe Favorit, Shuffle, Repeat, Lautstärke-Boost (nur der Boost 0 bis +12 dB; Sleep-Timer-Taste und Equalizer-Taste entfallen, beides bleibt im Player-Menü). Seekleiste (`AhuSeekFrame`): ein Rahmen in Tastenhöhe (56 dp), der sich beim Abspielen füllt, mit verstrichener und Restzeit darin; Tippen und Ziehen spulen.
- Menü-Panel: öffnet mittig im Fenster (90 % Höhe, Breite der linken Spalte, mindestens 480 dp) statt die linke Spalte zu überdecken.

Entscheidung: Nur die Verbindung zu YouTube Music muss mit Upstream kompatibel bleiben; für den Rest darf der Fork abweichen und sich bei neuen Upstream-Funktionen nur inspirieren lassen. Das macht einen späteren tieferen Carbon-Umbau möglich.

## Entfernte Funktionen (Debloat) und Legacy

Aus dem Quellbaum gelöscht, nicht nur ausgeschaltet: Wrapped, Statistik-Oberfläche und die gesamte geteilte iOS-/Desktop-Oberfläche (`shared/.../ui/mobile`, `shared/src/iosMain`). iOS und Desktop bauen deshalb nicht mehr; der Fork zielt auf Android.

Wieder da, als Legacy-Funktionen (Einstellungen > Legacy-Funktionen, standardmäßig aus): Discord Rich Presence, Scrobbling (Last.fm, ListenBrainz) und Musikerkennung (Bildschirm, Verlauf, Widget, Schnellkachel, Dienst). Solange ein Schalter aus ist, werden die zugehörigen Hauptschalter (`enableDiscordIntegration`, `lastFmEnabled`, `listenBrainzEnabled`) per `Legacy.sync()` ausgeschaltet und Einstiegspunkte (Startseiten-Taste, Suche, Konto-Seite) ausgeblendet. Einstiege: Seite „User“ in den Einstellungen zeigt „Integrations“ (Discord, Last.fm, ListenBrainz) und „Recognize music“, sobald der jeweilige Legacy-Schalter an ist.

Bewusst behalten: Playlist-Import, Datenbank-Tabellen, kleine Hilfen (`DeviceCrypto`, Base64-Codecs, `StatisticsFormatter`).

Zurückgestellt: Listen Together und Device Connect. Sie sind tief in die Wiedergabe eingewoben (`MusicService`, `PlayerConnection`, Warteschlange, `MediaSessionPlayer`; beim Löschversuch rund 700 Compilerfehler), das Herausschneiden ist ein eigener, riskanter Schritt. Beide bleiben über die Legacy-Schalter ausgeschaltet. Legacy-Seite: Listen Together, Device Connect, Playlist-Import, Lyrics, SponsorBlock.

Hinweis zur Methode (Debloat): Beim Entfernen traten mehrere Rückgriffe auf kleine, scheinbar zugehörige Dateien auf (z. B. `observeAndroidScrobbles` ist ein allgemeiner Wiedergabe-Beobachter, `DeviceCrypto` wird von Lyrics und SponsorBlock genutzt). Wer weiter entfernt, sollte nach jedem Paket bauen.

## Konto in den Einstellungen

Das Konto-Symbol im Kopf öffnet direkt die Einstellungen (`Screen.Settings`); der frühere Konto-Dialog (`AccountMenu`) ist entfernt. Oben in den Einstellungen steht die Seite „Account“ (`AccountSettingsRegistration`, `SettingsPageId.ACCOUNT`, Daten über `SharedSettingsHost.account`): abgemeldet „Sign in“ und „Log in with token“, angemeldet „Switch YouTube channel“ und „Log out“. Der Verlauf ist weiter über das Verlauf-Symbol im Kopf erreichbar.

## Datenschutz und Herkunft (Prüfung der Einstellungen)

- Keine Absturzberichte: Der Release-Build enthielt die feste Sentry-Adresse des Originalprojekts. Release und Benchmark nutzen jetzt wie Debug die leeren Reporter (`src/debug/kotlin`), das Sentry-Plugin, die Bibliothek und die Konfiguration sind aus `androidApp/build.gradle.kts` entfernt, `src/release` ist gelöscht, und `isCrashReportingAvailable()` liefert immer `false` (Einrichtungsschritt und Datenschutzoption entfallen). Lyprio-Zugangsdaten stehen nicht im Repository (nur Umgebungsvariablen/`local.properties`, sonst leer).
- Einstellungen: 13 ungenutzte Variablen der entfernten Funktionen sind gelöscht; die Seiten-IDs `DISCORD`, `LAST_FM`, `LISTEN_BRAINZ` ebenso. Material You, Songfarben und Palettenstil sind in Carbon/Mutagen ausgegraut. Texte zu „stats“ und „Show all features“ bereinigt.
- About: Fork-Hinweis, nur noch der Link zum Originalprojekt (keine Discord-/Telegram-Gemeinschaft des Originals). Mitwirkende und Lizenz bleiben (GPL).

## Layoutsysteme

Entscheidung nach **verfügbarer Fensterbreite** (dp), nicht nach Gerät. Split-Screen ändert die Fenstergröße zur Laufzeit.

| System | Bedingung | Aufbau |
|---|---|---|
| THREE-PANE | Breite ≥ 960 dp, Titel läuft | links Tab-Inhalt (30 %, mind. 320 dp, Header nur Symbole), Mitte Warteschlange, rechts Player (zusammen 70 %). Mini-Player und Player-Sheet entfallen. Tabs Home/Search/Library im Header. |
| WIDE | breit, nichts läuft | Tabs im Header, einspaltige Liste über die volle Breite. |
| COMPACT | schmale Fenster (Split-Screen) | eine Spalte, untere Navigationsleiste, Player als Sheet. Upstream-Logik unverändert. |

Die Breiten werden in der effektiven App-Dichte gerechnet (Pixelbreite des Fensters durch `LocalDensity`), nicht aus `Configuration.screenWidthDp`: Upstream skaliert die Oberfläche automatisch (`appearanceDensity`, hier Faktor 0,85 im Emulator), sonst wäre die linke Spalte breiter als 30 %.

Konstanten: `AHU_THREE_PANE_MIN_WIDTH_DP`, `ahuPanesWidthDp` in `androidApp/.../ui/ahu/AhuPanes.kt`.

Bekannte Einschränkungen: Nach einem Kaltstart ist die mittlere Spalte leer (mit Hinweistext), bis ein Titel gespielt wird (Upstream stellt die Queue erst beim Abspielen wieder her). Die Schwelle von 960 dp ist auf einer echten Head Unit noch ungeprüft (`adb shell wm size` / `wm density`).

Onboarding: im AHU-Modus 4 statt 6 Schritte (ohne Sprache/Lyrics und Wiedergabe), ohne Dekor-Hintergrund. Integrationen sind nur über das Konto-Menü erreichbar und dort ausgeblendet.

## Grundsätze

- Listen statt Kacheln; eine Zeile = Titel, Künstler, Dauer; Zeilenhöhe ≥ 64 dp, Touchziele ≥ 56 dp.
- Dunkel, ruhig, keine Verläufe, keine dynamischen Albumfarben, keine dekorativen Animationen.
- Wenige Navigationsziele: Wiedergabe, Bibliothek, Suche, Warteschlange (+ Einstellungen).
- Alle Texte in `strings.xml` (Projektregel), keine Hardcodes.

## Arbeitspakete (Reihenfolge)

1. Build-Fundament: JDK 25, Android SDK, eigene App-ID `com.metrolist.music.ahu`, Desktop/iOS aus Build nehmen.
2. AHU-Modus-Schalter + Tokens (`ui/ahu/theme`).
3. Layout-Gerüst WIDE/COMPACT (Shell, Navigation).
4. Listenkomponente + Home/Bibliothek als Listen.
5. Player (WIDE: Cover klein, Titel groß, große Tasten; COMPACT: Mini + Vollbild).
6. Warteschlange als Liste.
7. Reduktion (Statistiken, Wrapped, Listen-Together, Discord, Recognition etc. ausblenden).
8. Optional: Offline-Vorrang, Sprachsuche.

## Download only on Wi-Fi

Setting `downloadWifiOnly` (Playback > Queue). `DownloadService` waits before each
download while the active network is metered (polls every 5 s) and continues once an
unmetered network is available. The queue is not changed. Only built and installed,
not tested with a real metered/unmetered switch.

## Carbon: Informationsdichte (Status, Tabelle, Menüregeln)

- Info-Zeile im Player (`AhuStreamInfo`): Codec, Bitrate, Abtastrate, Puffer voraus, Boost und Netz (Wi-Fi/Mobile/Offline). Werte kommen aus `PlaybackResource` und `PlaybackNetworkStateStore`; ohne laufenden Stream nur das Netz.
- Inline-Banner statt Toasts (`AhuBanner`, `AhuStatusBanners`): Offline (Fehler), Puffer fast leer (Warnung), Downloads warten auf WLAN (Info, `AhuStatus.downloadsWaitingForWifi`, gesetzt vom `DownloadService`). Farben aus Carbons Support-Palette.
- Fokus-Ring: im Carbon-Theme eckig und 2 dp (`focusOutline`), zusätzlich auf den Player-Tasten.
- Spacing-Tokens `AhuSpacing` (2/4/8/12/16/24/32 dp), im Player-Bereich, Banner und Skeleton genutzt; ältere Stellen nutzen noch feste Werte.
- Tabellenzeilen: ab 520 dp Breite zeigt die Warteschlange im Carbon-Theme Titel, Künstler und Zeit als Spalten (ohne Sortierung; die Reihenfolge ist die Wiedergabereihenfolge).
- Menüregel: Löschen/Entfernen-Aktionen stehen zuletzt und in Rot (`ahuOrdered`, `isDestructive`; Erkennung über den Titeltext der Aktion, nur im AHU-Profil).
- Skeleton: die Startseite zeigt beim Laden flache Listenzeilen statt Kachel-Platzhaltern.
- Tabellarische Ziffern (`tnum`) in allen Carbon-Textstilen.

## Linke Spalte im Carbon-Look

- Regalköpfe (`SectionTitle`): Überschrift in `onSurface` (titleMedium) statt großer Akzentschrift, Trennlinie darunter, kleine Beschriftung darüber; der Chevron ist ein schlichtes Symbol statt eines blauen Blocks. Suche („Recent searches“) und Browse-Abschnitte nutzen dieselbe Überschrift (`ahuHeading`).
- Die schwebenden Tasten (Mischen, Erkennung) der Startseite entfallen im AHU-Profil; die Musikerkennung (Legacy) sitzt als Symbol in der Kopfzeile.
- Bibliothek- und Song-Listenzeilen (`ListCard`, `SongListItem`) haben die Trennlinie und die Zeilenhöhe der übrigen Listen.
- Teilen steht auch im Warteschlangen-Menü in der Liste, nicht mehr als Hauptknopf (`QueueMediaMenuModel`).

## Themes: Material entfernt, Retro-Themes, Schrift, Spiegelung

- Die Material-Themes (Auto, Hell, Dunkel, Reines Schwarz) sind aus der Auswahl entfernt; gespeicherte Werte wandern beim Start nach Carbon oder Carbon Light (`Settings.migrateDeprecatedTheme`, die Enum-Einträge bleiben wegen Migration und Backups). Material You, Songfarben, Paletten und Seed-Farbe entfallen im Einstellungsdialog, weil jedes Theme eine feste Palette hat.
- Neue flache Themes (`AhuThemes`, Token in `AhuTheme.kt`, alle wie Carbon eckig mit Linien): MS-DOS Editor, FakeDonald's, GameBoy Classic Light, Hacker Green (Matrix), Dagashi Light, E-Ink. Die Farben stammen aus den Theme-Dateien der Erweiterungen (MS-DOS Editor Theme, FakeDonald's, GameBoy Classic Theme, Showa Retro Dagashi, E-Ink) und für Matrix aus den Terminalfarben von Retro Terminal Themes (`#00ff41` auf Schwarz). Sie wurden auf die Material-Rollen abgebildet und sind nicht 1:1 die Editor-Optik.
- Schrift: Schalter „Use the theme's own font" (Standard an). MS-DOS, GameBoy und Matrix nutzen die System-Monospace-Schrift, E-Ink eine Serifenschrift, die übrigen IBM Plex Sans. Die Originalschriften der Themes (DOS VGA 437, VT323) sind nicht eingebunden.
- Schalter „Player on the left" (`ahuMirrorPanes`): Player links, Warteschlange in der Mitte, Inhalt rechts.
- Warteschlange: Im flachen Theme ist die Zeilenhöhe fest (`listRowDp`); Ziehgriff und Checkbox passen hinein, die Zeilen springen beim Entsperren oder Auswählen nicht mehr.

## Mutagen flach, technische Anzeige, Status-Icons, Startseite wie Warteschlange

- Mutagen Ooze ist jetzt ein flaches Theme wie die anderen (eckig, Linien, `MutagenOoze`-Token aus der alten Palette); es hing noch am Material-Aussehen.
- Player: Symbol oben rechts im Coverbereich schaltet zwischen Cover und technischen Laufzeitdaten (`AhuTechPanel`: Codec, MIME, Bitrate, Abtastrate, itag, Client, Größe, Lautstärke, Puffer, Boost, Netz). Die Wahl wird gespeichert (`playerShowTechInfo`). Im kompakten Layout gibt es nur die Info-Zeile.
- Schalter „Small status icons in lists“ (`showStatusIcons`, Aussehen): blendet Gefällt-mir-, Gespeichert-, Heruntergeladen- und Explicit-Symbole aus.
- Listenzeilen der Startseite, Bibliothek und Songlisten folgen jetzt dem Aufbau der Warteschlange: feste Zeilenhöhe (`ahuRowHeight`), gleiche Titel- und Untertitelschrift (`ahuRowTitleStyle`, `ahuRowSubtitleStyle`), 40-dp-Menütaste, kein Abstand zwischen den Zeilen, Zeilen randlos.

## Playlist aus lokaler Kopie, Sync-Symbol der Warteschlange

- `PlayerConnection.playPlaylist` startet eine Playlist zuerst aus der lokalen Kopie in der Datenbank (`cachedRemotePlaylistSections`, nur wenn die Kopie vollständig ist) und fragt erst danach das Netz. Ohne Kopie läuft der bisherige Weg; danach wird die Kopie im Hintergrund angelegt.
- Im Hintergrund aktualisiert `refreshStoredPlaylist` die Kopie. Der Zustand (`AhuPlaylistSync`, Schlüssel ist der Titel der Warteschlange) steuert das Symbol im Kopf der Warteschlange: aus der Kopie gestartet = ausgegraut und nicht bedienbar, Aktualisierung läuft = dreht sich, fertig = Akzentfarbe, Fehler = Fehlerfarbe.
- Die laufende Warteschlange wird dabei nicht verändert; geänderte Titel stehen erst beim nächsten Start der Playlist drin. Die Playlist-Seite selbst lud schon vorher zuerst aus der Datenbank.

## Player-Tabs, Related, Scrollbalken, Warteschlangen-Suche, Playlist-Seite

- Player-Pane: Tabs Cover, Codecs und Related (`AhuPaneTabs`, gespeichert in `playerPaneTab`). Related (`AhuRelatedList`) zeigt die Songs, die YouTube zum laufenden Titel vorschlägt (`startRadio`, wie die Empfehlungen im Verlauf), als Liste; Tippen startet den Song, das Symbol rechts hängt ihn an die Warteschlange. Ergebnisse werden pro Sitzung zwischengespeichert. Die Info-Zeile unter dem Cover entfällt (nur im kompakten Layout bleibt sie, und ohne Stream-Daten wird nur „Wi-Fi“ nicht mehr angezeigt).
- Codecs-Tab und Related haben einen Scrollbalken am rechten Rand, wenn mehr Inhalt da ist als sichtbar (`ahuScrollbar`).
- Suchleiste unten in der Warteschlange (`AhuQueueSearchBar`, abschaltbar unter Aussehen: „Search bar in the queue“): unscharfe Suche wie ein Fuzzy-Finder, die Buchstaben müssen in der Reihenfolge, aber nicht direkt hintereinander vorkommen („bljn“ findet „Billie Jean“); mehrere Wörter müssen alle passen; beste Treffer zuerst. Während einer Suche ist die Reihenfolge nicht änderbar; Tippen auf einen Treffer spielt ihn und leert die Suche.
- Playlist- und Albumseite in den flachen Themes: eckige Tasten „Shuffle“ und „Play all“, eckige Favoriten-Taste, Titel und Autor in den Schriften der übrigen Listen.

## Mehrfachauswahl-Symbol, Audio-Fenster

- Der Schalter oben rechts in der Warteschlange zeigt im AHU-Profil ein Mehrfachauswahl-Symbol statt des Schlosses (Funktion unverändert: schaltet Auswahl-Kästchen, Ziehgriffe und Wischen zum Entfernen).
- Das Audio-Fenster (Lautsprecher-Taste im Player) enthält von oben nach unten: Player-Lautstärke (Lautstärke des Players, 0 bis 100 %), Systemlautstärke (Medien-Lautstärke von Android, folgt den Hardwaretasten), Lautstärke-Boost (0 bis +12 dB) und darunter den Equalizer (`MetroEqScreen`). Die Systemlautstärke und die Dateiauswahl für Profile liefert der Android-Teil über `LocalAhuHostAudio`.

## Playlist-Taste, Video-Tab, Cover-Schalter

- Untere Reihe des Players: neben dem Herz eine Playlist-Taste. Sie öffnet ein Fenster (`AhuSongActionsSheet`) mit „Add to playlist“ (öffnet die vorhandene Playlist-Auswahl über `AhuHostAudio.addToPlaylist`), „Play next“, „Add to queue“ und „Remove from queue“ (rot, zuletzt).
- Tab „Video“ im Coverbereich, nur wenn der Titel ein Musikvideo hat (`isVideoAvailable`) „Play music videos“ an ist und „Video“ unter „Player tabs“ nicht abgeschaltet wurde. Das Video läuft nur, solange der Tab offen ist; beim Verlassen oder Songwechsel geht es zurück auf Audio (`setVideoMode`). Das Video wird nicht gespeichert gewählt. Hinweis: Video während der Fahrt ist in vielen Ländern verboten; der Schalter unter „Player tabs“ ist dafür da.
- Schalter für Cover in Listen: Startseite, Warteschlange, übrige Listen (`listArtworkHome`, `listArtworkQueue`, `listArtworkOther`). Aus = Zeilen nur mit Text.

## Entfernt: Schriften, App-Icons, UI-Verbesserungen; ein Cover-Schalter; Vollbild-Player

- Aus Oberfläche und Code entfernt: Seite „Fonts“ (`AppFontManager`, `QuickFontManager`, `CustomFontSelection`, `FontOption`, Einstellungen und Schlüssel), die alternativen App-Icons (`IconUtils`, alle `activity-alias` außer dem Original, die Launcher-Varianten und ihre Bilder) und die Einstellung „UI enhancements“ (der Wert ist jetzt fest `UI_ENHANCEMENTS = true`). Das Desktop-Modul wurde dabei nicht angepasst (baut ohnehin nicht mehr).
- Die drei Schalter für Cover in Listen sind ein einziger (`showListArtwork`).
- Vollbild-Player auf kleinen Displays (Smartphone, schmale Fenster): in den flachen Themes zeigt er dieselbe Fläche wie die dritte Spalte (`AhuPlayerPane`), mit Tabs Cover, Queue, Codecs, Related und Video, oben Einklappen und Menü. Im Tab Queue fehlen Titelzeile und Radio-Chips, damit die Liste Platz hat. Das Querformat auf dem Handy nutzt weiter den alten Player.
- Linke Spalte: Bibliothek (Listenansicht) randlos mit Trennlinien über die ganze Zeile, Suchergebnisse als gleiche Listenzeilen statt der großen „Top results“-Karte, Abschnittsüberschriften wie auf der Startseite.
- Audio-Fenster: flache Regler (`AhuSlider`); Menüs ohne Beschreibungszeilen und mit niedrigeren Zeilen.

## Optionen für den Einsatz im Auto

Aussehen > „Large screens and cars“ und „Night and screen“, Player > „Driving“:

- Touch-Größe (56/64/72 dp, `Ahu.MIN_TOUCH_DP` ist jetzt einstellbar) und Textgröße (100/115/130 %, skaliert die Typografie der flachen Themes).
- Nacht (`nightMode`): folgt dem Nachtmodus des Systems (`uiMode`). „Dim the app“ legt eine schwarze Schicht (30/50/70 %) über die App; „Switch theme“ wechselt zwischen einem Tag- und einem Nacht-Theme (die Auswahl bietet nur helle bzw. dunkle Themes, abgeleitet aus `AhuThemeSpec.light`).
- Ruhebildschirm (`screensaverMinutes`, aus/1/3/5/10 min): nach der Zeit ohne Berührung wird der Bildschirm fast schwarz und zeigt schwach Cover, Künstler – Titel und die Uhrzeit; jede Berührung weckt. Berührungen meldet `MainActivity` (`AhuIdle`).
- Beim Start fortsetzen (`autoResumeOnStart`, braucht die gespeicherte Warteschlange) mit optionaler Startlautstärke (Medien-Lautstärke).
- „Pause for navigation prompts“: pausiert die Musik, solange eine andere App Navigationsansagen oder den Assistenten abspielt (erkannt über `AudioPlaybackCallback`), und setzt danach fort. Auf einem echten Gerät noch nicht getestet; ob Android die Nutzung fremder Wiedergaben meldet, hängt vom Gerät ab.
- Playlists im WLAN aktualisieren (`PlaylistPrefetcher`): alle 30 Minuten werden bis zu zehn Bibliotheks-Playlists, die älter als sechs Stunden sind, auf einer nicht getakteten Verbindung aktualisiert.
- Entfernt/nicht umgesetzt: Fahrsperre.

## Flacher Rahmen und kompakte Bibliothek

- Untere Navigationsleiste der flachen Themes: gleich breite Zellen mit Symbol und Beschriftung, die gewählte mit Ebene und Akzentlinie oben (statt Pille). Mini-Player: rechteckig mit Rahmen, kein Pillenlayout.
- Schalter in den flachen Themes (`ExpressiveSwitch`): rechteckige Spur mit quadratischem Knopf, auch im Equalizer.
- Bibliothek: Filter-Leiste 40 dp, Sortierzeile klein, kein Abstand dazwischen.

## Tab-Leiste und Tasten im Player

- Die Tab-Leiste des Players ist wie die Köpfe der anderen Spalten 64 dp hoch (`AhuSpacing.Header`, auch Warteschlangenkopf), steht ganz oben und läuft über die volle Breite mit Trennlinie.
- Vollbild auf kleinen Displays: die Leiste über den Tabs entfällt; der Pfeil nach unten sitzt links, die drei Punkte rechts der Tab-Leiste, jeweils mit senkrechtem Trenner. Passen die Tabs nicht neben die Tasten, scrollt die Leiste seitlich.
- Steuertasten ohne Abstand: jede Taste hat eine 1-dp-Linie, damit sie unterscheidbar bleiben; auch zwischen Zeitleiste und Tasten gibt es keinen Abstand mehr.

## Bibliothek (flach)

- Kopf: Filter als scrollende Tab-Leiste (`AhuTabRow`, 64 dp, Linie unter dem aktiven Tab, erneut antippen hebt den Filter auf), darunter eine Zeile mit Sortierfeld und Suche. Das Sortierfeld öffnet die Optionen; dieselbe Option erneut wählen kehrt die Richtung um (der Pfeil zeigt sie).
- Die festen Playlists (Liked, Downloaded, My top 100, Cached, Uploaded) haben keine Drei-Punkte-Taste und kein Menü mehr.
- Playlists zeigen ihre Größe als Zahl am rechten Rand; der Untertitel enthält nur noch den Autor.
- Erste Zeile der Liste: die zuletzt gespielte Warteschlange mit laufendem Titel; Tippen schaltet Wiedergabe/Pause (`LibraryResumeRow`).
- Favoriten: Jede eigene oder gespeicherte Playlist hat in der Bibliothek (flache Themes, Listenansicht) einen Stern. Ausgefüllt = Favorit; Favoriten stehen direkt unter der „zuletzt gespielt“-Zeile, vor den festen Playlists (Liked usw.), danach die übrigen in der gewählten Reihenfolge (`Settings.favoritePlaylistIds`). Die festen Playlists haben keinen Stern.

## Info-Seite

- Name der App in der Oberfläche: „Metrolist AHU“ (`app_name`, Titel der Info-Seite).
- Abschnitt „This fork“: Hinweis auf den unabhängigen Fork, Zweck (Fahrer, ruhig, informationsdicht), nur die YouTube-Music-Verbindung bleibt kompatibel, Link zum Originalprojekt; darunter der Fork-Entwickler. Dessen Name ist ein **erzeugter Platzhalter** („Mika Testfeld“, `AboutContributors.forkDeveloper`) und muss vor einer Veröffentlichung ersetzt werden; er hat weder Konto noch Spendenlink.
- Danach die Namensnennung der Metrolist-Mitwirkenden (Creator, Leads, Collaborators) mit Hinweis auf die gleiche GPL-3.0-Lizenz.
- Der Satz „Stands with Palestine“ des Originals ist entfernt (die Aussage gehört dem Originalprojekt, nicht diesem Fork).

## Phone: Listen, Queue-Tab, Boost

- Flache Themes zeigen Startseite und Bibliothek auch auf kleinen Displays als Liste (`Ahu.listLayout = active || carbon`); die Umschaltung Raster/Liste entfällt dort.
- Queue-Tab im Vollbild-Player: der Playlist-Titel mit Sync- und Mehrfachauswahl-Symbol ist das erste Element der Liste und scrollt mit (`headerScrolls`); der unscharfe Rand unten ist in den flachen Themes aus; die Suchleiste der Warteschlange sitzt fest über der Zeitleiste und erscheint in allen flachen Themes. Das Mehrfachauswahl- und das Sync-Symbol hängen jetzt an `Ahu.carbon` statt am Profil.
- Lautstärke-Boost: wirkte nicht, weil der Boost Teil der Equalizer-Kette ist und diese nur bei eingeschaltetem Equalizer arbeitet; der Boost-Regler schaltet ihn jetzt ein. Außerdem nahm der Spitzenbegrenzer den Gewinn bei laut gemasterten Titeln sofort zurück; bei Boost lässt er bis zu +6 dB durch, die der Soft-Clip trägt (`BOOST_CEILING_FACTOR`). Das erhöht die Lautstärke, kann aber hörbar verzerren; nicht mit Messgerät oder auf Hardware geprüft.

## Mini-Player, Player-Optionen, weitere Anpassungen

- Mini-Player (flache Themes): nur noch eine Variante (die alten Stile, Hintergründe und die Seite „Mini player“ sind aus den Einstellungen entfernt), mit Zurück- und Weiter-Taste neben Wiedergabe/Pause. Wischen zur Seite beendet ihn (`PlayerConnection.stop()`: Wiedergabe stoppt, Warteschlange wird geleert).
- Player-Stil: Seitenvarianten, Cover-Form, rechteckige Wiedergabetaste, Hintergrund und Fortschrittsbalken-Optionen sind entfernt.
- Einrichtung: Cast-Frage entfällt, Cast ist standardmäßig aus; „Listen Together“ ist standardmäßig aus, und die Legacy-Funktionen sind in den flachen Themes auch auf dem Handy aus (Schalter hängen an `Ahu.listLayout`).
- Vollbild-Player: öffnet auf dem Tab Queue (`playerPaneTabCompact`), Wischen wechselt zwischen den Tabs; im Menü der drei Punkte gibt es keinen Lautstärkeregler mehr (Lautstärken im Audio-Fenster).
- Playlist-Seite: das Cover steht klein links im Kopf (96 dp), Sortier-Tasten sind eckig.
- Bibliothek: Favoriten haben einen Abstand zur übrigen Liste; die Filterleiste verhält sich wie die Tab-Leiste des Players; die Untere Leiste hat eine feine Trennlinie.

## Profilerkennung auf Head Units

- Die automatische Erkennung (`UiProfile.AUTO`) hing nur an der kürzesten Bildschirmseite (≥ 600 dp). Eine Head Unit mit hoher Dichte hat oft weniger (z. B. 1280×720 bei 240 dpi = 853×480 dp) und wurde deshalb als Handy behandelt: keine drei Spalten, linke Navigationsleiste, Player des Originals. Jetzt gilt auch ein von Natur aus querformatiges Display (Breite > Höhe in der natürlichen Drehung) mit einer langen Seite ≥ 800 dp als Head Unit/Tablet (`Ahu.deviceLandscapeByNature`, `deviceLongestWidthDp`, gesetzt in `MainActivity.updateAhuDisplay`).
- Drei Spalten ab 800 statt 960 dp Fensterbreite.
- Der Vollbild-Player mit Tabs gilt auch im Querformat (vorher nur im Hochformat); der Player des Originals erscheint in den flachen Themes nicht mehr.
- Queue (flache Themes): beim Wechsel des Titels scrollt die Liste zum laufenden Titel (`animateScrollToItem`).
- Offen: Bei sehr geringer Höhe (480 dp) bleibt für das Cover im Player-Bereich wenig Platz.

## Legacy-Schalter, Download-Rate, IPv4, entfernte Prompts

- Der Schalter "Android Auto and AI translation" (`showAdvancedFeatures`) steht jetzt unter Einstellungen, Legacy, "Mehr" statt unter Darstellung.
- Codecs-Tab: neue Zeile "Download rate" (`PlaybackBandwidthMeter.recentBandwidthBps`, 30-s-Fenster, Aktualisierung je Sekunde). Ohne laufenden Netzwerktransfer steht dort "–".
- Neuer Schalter "Prefer IPv4" (Wiedergabe, Gruppe Fahren; `Settings.preferIpv4`, Default aus): ein `Dns`-Resolver im gemeinsamen OkHttp-Client sortiert IPv4-Adressen nach vorn und liest den Schalter bei jeder Abfrage.
- Gesperrter Stream-Link (HTTP 403): `YouTubeAddressFamily` (`shared/.../youtube/playback/`) prüft zuerst, ob IPv4/IPv6-Wechsel zwischen `player`-Anfrage und Medienabruf die Ursache ist. `DefaultStreamResolver.reportPlaybackFailure` markiert den Client dann nicht als fehlgeschlagen, sondern fragt ihn einmal erneut mit auf IPv4 festgelegtem YouTube (`Dns` in `SharedHttp`). Spielt der Link, bleibt das Netzwerk auf IPv4; sonst 30 Minuten Pause. Ein Connect-Fehler auf einem festgelegten Netzwerk hebt die Festlegung auf. Der Netzwerkschlüssel ist der bestehende `PlaybackNetworkState.scope`; es wird nichts gespeichert. Idee nach BitChord (GPL-3.0, https://github.com/kushagrasinghx/BitChord).
- Bewusst nicht umgesetzt: Tunneled Playback (nur Video, kollidiert mit EQ/Boost) und Cronet (kein Nutzen, zusätzliche Abhängigkeit).
- Entfernt: Upstream-Dialog "Enjoying the app?" (`SupportPrompt`) samt Einstellungen und Preference-Keys.
- In flachen Themes gibt es keine Abschnittsüberschrift "Queue" mehr in der Warteschlange; Listen Together fehlt standardmäßig in der Navigation.

## Konsolidierung (Bereinigung)

- Entfernt, weil nirgends mehr verwendet (Verweiszählung über alle Quellsätze): `AccountPopupDialog`, `DevtoolsEnabledSwitch`, `ReorderHandle`, `PlaylistBookmark`, `RetainedRootNavDisplay`, `ExpressiveMiniPlayerShapes`, `SelectionToolbar` (ganze Dateien); `AhuStreamInfo`, `carbonColorScheme`, `menuTextColor`, `offscreenCompat`, `PlayerVolumeControl`, `FullscreenArtworkBackdropCanvas`, `StorageContent`, `YtGridItem` (einzelne Funktionen).
- 120 ungenutzte englische Strings aus `strings.xml` entfernt (u. a. Reste von Schriften, Player-Stil, Support-Prompt, Statistik-Diagramme). Die `values-*`-Übersetzungen bleiben unberührt (Upstream-Regel).
- Compiler-Warnungen: 12, fast alle aus Upstream-Code (veraltete Compose-APIs); im Fork-Code nur `AhuSlider` und `AhuQueueSearch` (veraltete Slider-/BasicTextField-Überladungen).

## Desktop und iOS entfernt

- Entfernt: Module `desktopApp` und `iosApp`; die Quellsätze `desktopMain`, `desktopTest`, `iosMain`, `iosTest` in `shared` (rund 130 Dateien); die Gradle-Ziele `jvm("desktop")` und `iosArm64`/`iosSimulatorArm64` samt ffmpeg-/icu4j-Paketierung, Desktop-Tests und Jar-Prüfung in `shared/build.gradle.kts`; der Eintrag `:desktopApp` in `settings.gradle.kts`.
- Ebenfalls entfernt, weil nur für Desktop/iOS: `aur`, `flatpak`, `metro-wv2-helper`, `packaging/*` (außer `release.json`), `Makefile`, `flake.nix`/`flake.lock`, die zugehörigen Skripte unter `scripts/` und Dokumente (`desktop*.md`, `ios-opus.md`, `install/ios.md`, `kotlin-reflect.md`).
- Die Opus-Testdatei `opus-251.webm` liegt jetzt unter `shared/src/commonTest/resources/ffmpeg/`.
- `jvmSharedMain` bleibt als Zwischen-Quellsatz unter `androidMain` bestehen. Er enthält noch Code, den vorwiegend der Desktop nutzte (Cast-Sessions, ffmpeg-Hilfsklassen); das ist ein Kandidat für die nächste Bereinigung.
- Nicht angefasst: die Workflows unter `.github` (CI, Release, Desktop und iOS) und `.github/tests`. Sie verweisen auf entfernte Ziele und laufen im Fork nicht.
- `YouTubeUrlParsingTest` verwies auf die schon früher entfernte `resolveMobileDeepLink`; diese Zeilen sind gestrichen, damit die Unit-Tests wieder kompilieren (ausgeführt wurden sie nicht).

## Dreispaltenlayout bei 800x480 dp

- Spaltenbreite: Der Inhalt behält mindestens 280 dp (vorher 320), Warteschlange und Player teilen sich den Rest zu gleichen Teilen. Der Player ist damit rund 260 statt 217 dp breit.
- Steuerleiste: Die Buttons verlieren ihre Mindestgröße (`LocalMinimumInteractiveComponentSize`), sodass alle Zellen gleich breit sind und der Rahmen mit den Reihen darüber fluchtet.
- Niedrige Fenster (unter 480 dp Höhe des Players): Seekbar und Buttonzellen 48 statt 56 dp; Titel und Künstler stehen in einer Zeile. Dadurch bleibt im Tab-Inhalt Platz.
- Tabs: Mindestbreite 64 statt 76 dp, damit Cover, Codecs, Related und Video ohne Scrollen passen.
- Codecs-Tab: Die Beschriftungen brechen nicht mehr um, der Wert bekommt den Rest der Zeile.

- Der Player im Dreispaltenlayout läuft wie der Vollbildplayer randlos: kein Seitenrand, keine Abstände zwischen den Blöcken, keine Rahmen um Codecs- und Related-Liste. Titel und Künstler behalten einen Innenabstand von `AhuSpacing.M`.

## Doppelte Linien, Tastatur, Erkennen-Button

- Der Erkennen-Button (Musikerkennung) steht nicht mehr in der Kopfzeile von Startseite und Bibliothek; erreichbar bleibt er über den Button in der Suche (nur mit Legacy, Musikerkennung).
- Linien: `ahuEdges` zeichnet gezielt einzelne Kanten (über dem Inhalt). Die Buttonzellen im Player haben nur noch eine Linie am unteren und rechten Rand, die Seekbar oben und unten, die Suchleiste der Warteschlange nur oben. So liegen an Nahtstellen und neben den Pane-Trennern keine zwei Linien nebeneinander.
- Tastatur: Warteschlange und Player im Dreispaltenlayout berücksichtigen den Tastatur-Inset nicht mehr. Die Tastatur deckt den unteren Teil ab, statt alle Elemente zusammenzuschieben.
- Die Fuzzy-Suche der Warteschlange filtert nur die Ansicht: Ein Treffer spielt den Titel an seiner Stelle in der vollständigen Warteschlange und leert die Suche; ausgeblendete Titel bleiben in der Warteschlange und werden danach normal gespielt.

- Hintergrund der Warteschlange und des Players im Dreispaltenlayout ist `colorScheme.background`, wie bei Startseite und Bibliothek (vorher `surfaceContainerLow`); ebenso die Trefferliste der Fuzzy-Suche in flachen Themes.

- Dreispaltenlayout, Kopfbereich: Hinter der Statusleiste setzen Warteschlange und Player ihre Kopfleiste in `surfaceContainer` fort (wie die linke Spalte). Die Warteschlange hatte zusätzlich einen 4-dp-Abstand oben und lag dadurch 4 dp tiefer als die anderen Spalten; in flachen Themes entfällt er.

## Version 1.0.0, Infoseite, Radio-Button

- Version `1.0.0` (`appVersion` in `gradle.properties`); `versionCode` bleibt 155, damit installierte Testbuilds ohne Downgrade-Fehler aktualisiert werden. Die Update-Prüfung ist abgeschaltet (`UPDATER_ENABLED=false`), die Version löst also keine Vorschläge aus Upstream-Releases aus.
- Infoseite reduziert: Kopf (Logo, Name, Version, Architektur, Build-Typ), ein Satz „Metrolist AHU is a fork of Metrolist for Android head units and tablets in cars.“ und die Lizenzzeile (GPL-3.0, verweist auf gnu.org). Entfernt: Mitwirkenden-Listen, Platzhalter-Entwickler, Community-Links, Texte zum Originalprojekt, Datei `AboutContent.kt`.
- 406 weitere ungenutzte Strings entfernt (Reste von Desktop, Tray, Menüleiste, Spotify-Import, Tastenkürzel u. a.).
- Player, untere Buttonreihe: Die erste Zelle ist nicht mehr das Herz, sondern „Start radio“. Das Herz („Like“/„Unlike“) steht im Dreipunktmenü des Vollbildplayers (eigene Gruppe unter den Primäraktionen) und im Songaktionen-Menü hinter dem Playlist-Button, also auch im Dreispaltenlayout.

- Fuzzy-Suche der Warteschlange ignoriert Akzente (`foldAccents`, Zeichen für Zeichen, damit die Positionen stimmen): „egal“ findet „égal“. Anlass: Upstream-Issues #5366 und #2033.

## Neue Optionsstruktur, Offline-Modus, Play next in Reihenfolge

- Einstellungen: sieben Zeilen ohne Abschnittsüberschriften und höchstens zwei Ebenen (Seite, Gruppe): **Display** (Theme, Layout, Größe, Dichte, Navigation, Player-Aussehen), **Car** (Offline-Modus, Fortsetzen, Startlautstärke, Pause bei Ansagen, bei Stummschaltung, Bluetooth, Display an, Puffer, Vorladen, nur WLAN, IPv4 sowie Nachtabdunklung und Bildschirmschoner), **Playback**, **YouTube Music** (Konto, Sprache, Filter, Home/Library, versteckte und blockierte Listen), **Data** (Speicher und Backup als Sprungziele, Verlauf, Diagnose), Zusatzfunktionen (Legacy) und Info. Umsetzung: `SettingsOrganization.kt` baut die Registry nach der Registrierung um; die „More settings“-Unterseiten (Navigation, Queue, Home und Library) entfallen, die Konto-Seite ist in YouTube Music aufgegangen. Die Seite `DRIVING` ist neu.
- Offline-Modus (`Settings.offlineMode`, Car): Ein OkHttp-Interceptor im gemeinsamen Client (`SharedHttp.kt`) bricht jede Anfrage ab, solange der Schalter an ist. Es spielen nur heruntergeladene und im Cache vorhandene Titel. Ein Rest-Pfad ohne OkHttp (`DefaultHttpDataSource` für ältere Direktquellen) ist nicht gesperrt.
- „Play next in Reihenfolge des Hinzufügens“ (`Settings.playNextInOrder`, Playback, Gruppe Queue): `MusicQueue.playNext(inOrder = true)` reiht neue Titel hinter die zuvor mit „Play next“ eingereihten ein.
- Suche, leerer Zustand: Der Hinweistext hat seitlichen Abstand und ist zentriert (Upstream-Issue #5445).
- Pause durch das Auto (Upstream-Issue #5408): Im Code gibt es zwei Wege, auf denen die Wiedergabe nach einer äußeren Pause wieder anlaufen kann, beide standardmäßig aus: „Pause bei Stummschaltung“ (setzt beim Aufheben der Stummschaltung fort) und „Bei Bluetooth-Verbindung fortsetzen“. Die Ansagen-Pause pausiert nur, solange Navigationsansagen laufen. Nicht reproduziert, kein Auto vorhanden.

- Tests auf dem Emulator: Android 8.0 (API 26, x86_64) startet die App ohne Absturz bis zum Einrichtungsassistenten (nur dort geprüft, Wiedergabe und Hauptoberfläche nicht). Fokusnavigation (D-Pad) funktioniert im Dreispaltenlayout, der Fokus ist an den Player-Schaltflächen als grüner Rahmen sichtbar; an den Tabs ist er nur schwach zu erkennen.
- Einrichtungsassistent: Titel „Welcome to Metrolist AHU“; der Link auf die Datenschutzerklärung des Originalprojekts ist durch einen kurzen Hinweistext ersetzt (keine Analyse- oder Absturzdaten, nur YouTube Music und selbst aktivierte Dienste).
- Infoseite: Beschreibung als Stichpunkte (Dreispaltenansicht, IBM-Carbon-Design, Querformat first für Tablets, Head Units und Handys, informationsdicht).

## Schnellaktionen, Sortierung, langsames Netz

- Songaktionen des Players (Playlist-Zelle): neuer Eintrag Download / Download entfernen (`AhuHostDownloads`, Android-Umsetzung in `AhuHostAudio.kt`, gleiche Logik wie im ⋮-Menü).
- Library, Tracks: Sortierung „Listening time“ (Most played), absteigend als Standard; `SongItem.playtime` aus `totalPlayTime`. Die Sortierung „Updated“ (zuletzt verwendet) gab es für Playlists schon.
- Langsames Netz (Upstream-Issue #5280): Playlist-Seiten warten höchstens 8 s auf das Netz, wenn eine lokale Kopie existiert, und zeigen sonst diese (`SLOW_NETWORK_LOCAL_FALLBACK_MS`). Alben nutzen eine vollständige lokale Kopie ohnehin sofort. Nicht auf einem langsamen Netz getestet.
- Gapless/Crossfade: im Code vorhanden (`crossfadeGapless`: Album-Übergänge ohne Überblendung, Crossfade-Controller); eine Messung mit langen Alben steht aus, auf dem Emulator nicht aussagekräftig.
- Library: Sync-Symbol in der Sortierzeile (nur Carbon-Layout), analog zur Queue: grau = gespeicherte Kopie, dreht sich = Abgleich läuft, Akzent = in dieser Sitzung abgeglichen, rot = Abgleich fehlgeschlagen; Tipp gleicht neu ab. Die Library selbst zeigt schon vorher sofort die lokale Datenbank (`LibraryViewModel.uiState.synced`).

## Tastenbelegung und frei wählbare Player-Tasten

- Gemeinsames Aktionsmodell (`AhuControls.kt`): `AhuAction` (Navigation hoch/runter/links/rechts, Auswählen, Zurück sowie Play/Pause, Next, Previous, Seek ±, Like, Radio, Shuffle, Repeat) und `AhuCell` (Radio, Like, Playlist-Aktionen, Shuffle, Repeat, Lautstärke/Boost).
- Tasten und Lenkradtasten (`AhuKeyDispatch.kt`, aufgerufen aus `MainActivity.dispatchKeyEvent`): Eine Zuordnung von Android-Tastencodes auf Aktionen; Standard W/A/S/D = Navigation, E = Auswählen, Q = Zurück. Navigationsaktionen werden als D-Pad-Taste weitergegeben, so dass das Fokussystem die drei Panes bedient. Wiedergabeaktionen laufen über `AhuActionBus` zum `PlayerViewModel` (`AhuKeyActionRunner`). Tasten, die Text eingeben (Buchstaben, Ziffern, Leertaste), gehen zuerst an die fokussierte Ansicht, damit Textfelder weiter funktionieren; alle anderen Tasten (Medientasten, Lenkradtasten, Sondertasten) werden vor der Ansicht ausgewertet. Tasten ohne Zuordnung laufen unverändert durch (Systemmedientasten bleiben beim System).
- Einstellungen: Car, Gruppe „Keys and steering wheel buttons“ (Aktion antippen, Taste drücken; „Restore defaults“); Display, Gruppe „Player buttons“ (die fünf Tasten der unteren Playerreihe als Vorschau, antippen wählt die Funktion; doppelte Belegung tauscht die Plätze).
- Nicht umgesetzt: Auswahl eines eigenen Symbols unabhängig von der Funktion, Belegung der oberen Reihe (Vorherige, Rücklauf, Vor, Vorlauf) und Tastenbelegung über Intents von außerhalb der App. Lenkradtasten, die nur als Systemmedientaste ohne Aktivität ankommen (App im Hintergrund), gehen weiter über die Media-Session.

## Umbenennung: ObscureTune

- App-Name `ObscureTune` (`app_name`, Info-Seite, Onboarding, Launcher-Label; Debug: `ObscureTune Debug`).
- `applicationId` von `com.metrolist.music.ahu` auf `com.obscure.tune` (Debug: `com.obscure.tune.debug`). Das ist eine neue App für Android: Daten, Einstellungen und Anmeldung der alten Installation werden nicht übernommen.
- Unverändert: Kotlin-Namespace `com.metrolist.android`/`com.metrolist.shared` und die internen Intent-Actions `com.metrolist.music.action.*`.
- `values-*/strings.xml` nicht angefasst (Weblate); dort kann der alte Name noch vorkommen.

## Datenschutzerklärung in der App

- Einstellungen → Daten → Gruppe „Privacy statement“ (`AhuPrivacyStatement.kt`, Strings `privacy_statement_*` nur in `values/strings.xml`).
- Inhalt nach Codestand: keine Analyse/Absturzberichte/Update-Prüfung; YouTube Music als Kernverbindung; Lyrics sind im AHU-Profil aus, bis „Legacy features → Lyrics“ eingeschaltet ist (`Legacy.lyrics`); danach sind alle Dienste aktiv (`parseEnabledFromStoredCsv`: leer = alle) und erhalten Titel, Interpret, Album, Dauer; optionale Dienste (Discord, ListenBrainz, Listen Together, SponsorBlock, Übersetzung, Blocklisten-Download) sind aus, bis eingeschaltet.
- Der Onboarding-Text („nur YouTube Music und selbst eingeschaltete Dienste“) bleibt unverändert; er stimmt im AHU-Profil, weil Lyrics ein Legacy-Schalter sind.
- Keine Rechtsberatung: Betreiberangaben/Impressum (bei öffentlicher Verteilung) sind nicht enthalten.

## Namen „Metrolist“ im Code

Geändert auf „ObscureTune“: sichtbare Texte in `values/strings.xml` (Schlüsselnamen bleiben, Weblate), Zwischenablage-Labels, Ordner `ObscureTune/Downloads|Cache` und `ObscureTune` für Künstlerfotos, Wake-Lock-Tag, Debug-/Ereignisprotokoll-Kopfzeilen, WebM-Vendor, FCast-Namen, OpenRouter `X-Title`/`key_label`, ListenBrainz `submission_client`.

Bewusst unverändert: Pakete/Namespaces `com.metrolist.*` (Merge-Fähigkeit zum Original), Abhängigkeiten `MetrolistGroup.*`, Lizenz-/Herkunftstexte („fork of Metrolist“, `GPL-3.0 MetrolistGroup`, Migration „standalone Metrolist“), Links auf das Originalprojekt (Update-URLs, Discord-Button, `HTTP-Referer`), PaxSenix-`User-Agent` (Dienst könnte darauf prüfen), `rootProject.name`, `.github`, Trace-Namen, interne Intent-Actions, (`values-*` siehe unten).

Auch die Sprachdateien `values-*/strings.xml` wurden per Skript angepasst („Metrolist“ → „ObscureTune“ in Textwerten, 1524 Ersetzungen in 57 Dateien; ausgenommen Lizenz-/Herkunfts-/Migrations-/Equalizer-Texte, Werte mit URLs und `MetrolistGroup`). Das weicht von der Upstream-Regel ab (Weblate pflegt diese Dateien); bei einer späteren Weblate-Synchronisierung kann es Konflikte geben.

## Themes GitHub, Gruvbox Material, Tokyo Night, Dracula

- Neue `ThemeMode`-Einträge je Variante (`GITHUB_DARK/LIGHT`, `GRUVBOX_DARK/LIGHT`, `TOKYO_NIGHT/_LIGHT`, `DRACULA`); Tokens in `AhuTheme.kt`, Vorschau-Daten in `AhuThemes.kt`.
- Themes mit Hell/Dunkel-Paar stehen einmal in der Liste; der Schalter „Light variant“ (Anzeige → Theme) wechselt zwischen den beiden Hälften (`AhuThemeSpec.counterpart`, `listed`). Dracula hat keine helle Variante.
- Umgesetzt: je eine Dunkel- und Hellvariante (GitHub Dark/Light Default, Gruvbox Material medium, Tokyo Night ohne Storm). Nicht enthalten: GitHub Dimmed/High Contrast, Gruvbox hard/soft, Tokyo Night Storm.
- Farben sind aus den Theme-Repositories abgelesen (Gruvbox, Tokyo Night, Dracula) bzw. aus der Primer-Palette (GitHub); Quellen und Lizenzen in `docs/THIRD_PARTY_THEMES.md`.

## Dagashi entfernt, Carbon als Paar

- Theme „Dagashi Light“ ist entfernt (`ThemeMode.DAGASHI_LIGHT`, Tokens, Texte). Achtung: Themes werden als Ordinalwert gespeichert; wegen der Entfernung in der Mitte der Liste verschieben sich gespeicherte Werte der danach stehenden Einträge (E-Ink und die neuen Themes). Bei einer neuen App-ID ohne vorhandene Daten ist das unkritisch.
- „Carbon“ und „Carbon Light“ stehen als ein Eintrag „Carbon“ in der Liste; der Schalter „Light variant“ wechselt (wie bei GitHub, Gruvbox, Tokyo Night). `CARBON_LIGHT` bleibt als helle Hälfte (`listed = false`).

## Drei Spalten ohne laufenden Titel

- `ahuThreePane` verlangt kein `hasMedia` mehr: Warteschlangen- und Player-Spalte stehen auch bei leerer Wiedergabe da (Warteschlange: graue Meldung `ahu_queue_empty`; Player: Tabs Cover/Codecs/Related mit grauer Meldung `ahu_player_empty`, `EmptyPlayerPane` in `AhuPlayerPane.kt`). Mini-Player und Player-Sheet entfallen wie bisher in diesem Layout.
- Die Wiedergabetasten und die untere Reihe fehlen im leeren Zustand (nicht ausgegraut angezeigt).

## Info-Seite

- Abschnitte: Was ist die App, Funktionen (allgemein formuliert), Herkunft (Fork von Metrolist, Link), keine Verbindung zu YouTube/Google/Metrolist, Lizenz (GPL-3.0, Link, keine Gewährleistung), enthaltene Komponenten, Hinweis auf die Datenschutzerklärung. Strings `about_*` in `values/strings.xml`.
- Noch offen: Anbieter/Kontakt und Link zum Quellcode dieser Fassung (GPL verlangt das Angebot des Quellcodes); bewusst nicht als Platzhalter eingebaut.

## Navigationsleiste: Optionen

- „Force bottom navigation bar“ ist aus den Einstellungen entfernt und wirkt im Großbild-Profil nicht mehr (`MetrolistApp.kt`: `forceBottomNavBar = Settings.forceBottomNavBar && !Ahu.active`). Der gespeicherte Wert und die Migration bleiben bestehen (Test `LegacySettingsMigrationTest`).
- „Slim bottom navigation bar“ steht nur noch im Standard-Layout (`!Ahu.active`), weil nur die untere Leiste Beschriftungen hat.

## Obscure Nexus in der Info-Seite

- Info-Seite: Button „Obscure Nexus“ über dem Abschnitt „What it is“ (`about_nexus_button`, nicht übersetzbar). Er öffnet einen Vollbild-Dialog (`AhuNexusDialog`, `androidApp/.../ui/ahu/AhuNexusDialog.kt`) mit einer WebView, die die Startseite von obscurenexus.com (Gravity-Lens-Animation und Gedicht) aus den App-Assets zeigt. Die Seite `AboutScreen` in `shared` bekommt den Dialog als Slot (`nexusContent`), bleibt also plattformfrei.
- Assets in `androidApp/src/main/assets/obscure-nexus/`: `index.html` (aus `layouts/_default/home.html` und `data/home_poem.yaml` zusammengesetzt, Sprachlinks auf `#de`/`#en`), `home-gravity-lens.css`, `home-gravity-lens.js`, `home-poem-loop.js` (Kopien aus dem Theme `obscure-nexus-theme`, Stand der Dateien vom 9. Oktober). Bei Änderungen an der Website müssen sie neu kopiert werden.
- Kein Netz: Die WebView beantwortet nur Anfragen an den nie aufgelösten Host `obscure-nexus.invalid` aus den Assets, alles andere bekommt 404; `blockNetworkLoads` ist an, Navigation ist gesperrt. Die Datenschutzerklärung bleibt damit richtig.
- Ohne WebView (manche Head Units) zeigt der Dialog nur einen Hinweis (`about_nexus_unavailable`).
- Die Schrift der Animation ist `Iosevka` mit Rückfall auf eine systemeigene Monospace-Schrift; sie ist nicht mitgeliefert.

## Alle Player-Tasten frei belegbar

- `AhuCell` kennt jetzt auch Zurück, Rücklauf, Play/Pause, Weiter und Vorlauf. `AhuPlayerCells` hat zehn Plätze: 0–4 der Transportblock (links oben, links unten, **großer Mittelknopf**, rechts oben, rechts unten), 5–9 die untere Reihe. Jede Funktion höchstens einmal; elf Funktionen für zehn Plätze, eine bleibt frei. Ein früher gespeicherter Wert mit nur fünf Einträgen gilt weiter als untere Reihe.
- Die Vorschau in Anzeige → Player buttons hat den Aufbau des Players. Im Mittelknopf kann jede Funktion stehen (gefüllt, groß); Play/Pause zeigt dort weiter den Ladekreis.
- Gerendert wird alles über `PlayerCellView` in `AhuPlayerPane.kt` (ersetzt `AhuToggle`, `AhuIconCell`, `AhuSeekButton`).
- Tastenbelegung (WASD, Lenkrad) ist unabhängig davon und unverändert.

Neue Funktionen für die Player-Tasten: Teilen (`shareSong`), Sleep-Timer (öffnet `SleepTimerDialog`, an solange ein Timer läuft), Video ein/aus (`toggleVideoMode`, an im Videomodus), Download (an wenn geladen; `AhuHostDownloads`) und Geschwindigkeit (wechselt 1x, 1,25x, 1,5x, 0,75x über `PlayerSession.setPlaybackSpeed`, zeigt den Wert als Text, an bei ≠ 1x). Zusammen 16 Funktionen für 10 Plätze.
Getestet auf dem Emulator (Android 16): Auswahlmenü mit allen 16 Funktionen, Sleep-Timer-Dialog, Geschwindigkeitswechsel (nur mit laufender Wiedergabe wirksam). Video-Taste ist ausgegraut, wenn der Titel kein Video hat. Nicht ausgeführt: Teilen und Download.

## App-Symbol

- Neues Symbol aus `AppIcons.zip`: adaptives Symbol mit dunkelviolettem Hintergrund (`ic_launcher_background` = `#290048`, fest, nicht mehr dynamisch), Vordergrund `drawable-nodpi/ic_launcher_foreground.png` (die schwarzen Ecken des Entwurfs sind transparent gemacht) und Monochrom-Fassung `ic_launcher_monochrome.png` (helle Teile weiß) für themed icons. Die alten Vektoren sind entfernt; Splash-Screen und Vor-API-26-Symbol nutzen dieselbe Ebene.
- `fastlane/.../images/icon.png` ist das 512-px-Store-Symbol (`playstore.png`), im README eingebunden.
- Nicht übernommen: die iOS-Teile des Pakets (`AppIcon.icon`, `Assets.xcassets`, `appstore.png`) und die fertigen `mipmap-*`-PNGs (die adaptive Variante ersetzt sie).
- Auch ersetzt: `composeResources/drawable/logo.png` (Info-Seite, Platzhalter von Playlist-Covern, Lyrics-Teilen) durch die einfarbige weiße Fassung des Symbols mit transparentem Grund, damit die vorhandene Einfärbung weiter funktioniert, und `mipmap-xhdpi/tv_banner.png` (320×180, Symbol auf Violett).
- Info-Seite zeigt das Symbol in Originalfarben (`logo_color.png`, `AboutScreen(logoColor=…)`); das Hintergrundmuster bleibt die eingefärbte einfarbige Fassung (`logo.png`).
- Die Ebenen des adaptiven Symbols liegen je Dichte vor (`drawable-mdpi` bis `-xxxhdpi`, 108 bis 432 px), nicht mehr als ein großes `nodpi`-Bild: Launcher mussten es sonst stark verkleinern und zeigten gezackte Kanten.
- Das Hintergrundmuster hinter dem Logo der Info-Seite ist entfernt (`logoStripes`).
- Symbol überarbeitet (`AppIcons (1).zip`): ohne grünen Rahmen. Der Vordergrund ist nur das Motiv (der violette Grund des Entwurfs ist transparent, der Hintergrund der adaptiven Ebene liefert `#290048`), auf 48 % der Breite vergrößert (mehr passt nicht in die runde Sicherheitszone); Monochrom-Fassung, Store-Symbol (`playstore.png`), Info-Logo (farbig auf abgerundetem Quadrat, einfarbige Fassung für Platzhalter) und TV-Banner sind daraus abgeleitet.
- Neues Logo (1.0.8): violettes Oktagon aus zwei Klammern mit mintgrünem Play-Dreieck auf fast schwarzem Grund. Adaptiver Vordergrund und Monochrom-Fassung sind wieder Vektoren (`ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, Motiv 48 dp hoch in der Sicherheitszone), `ic_launcher_background` ist `#0E0516`. Store-Symbol, Info-Logo (farbig und einfarbig), TV-Banner und `assets/ic_launcher-playstore.png` sind aus denselben Formen gerendert; die Quellen liegen in `assets/app-icons/default/` (`full.svg` 512 px, `foreground.svg`).

## Schwellen für Head Units (Dezember)

Gemessen an einer echten Head Unit (QCM6125, Panel 720×1280 hochformatig, per Software auf Querformat gedreht, Dichte 204): `sw564dp`, Fensterbreite 1003 dp. Das Gerät ist von Natur aus Hochformat, die Querformat-Regel griff daher nicht, und 564 dp lag unter 600 dp. Neu: kleinste Seite ab **540 dp** (`AUTO_MIN_SMALLEST_WIDTH_DP`), lange Seite eines Querformatgeräts ab **640 dp**, Drei Spalten ab **640 dp** Fensterbreite (`EXPANDED_MIN_WIDTH_DP`). Handys bleiben darunter (kleinste Seite höchstens etwa 430 dp).

## Linke Spalte einklappen (Drei Spalten → zwei)

- Knopf links neben dem Startseiten-Tab (`AhuLeftColumnButton`, Symbol „Menü offen“) klappt die linke Spalte weg (`Settings.ahuLeftCollapsed`, wird gespeichert). Dann belegen Warteschlange und Player das ganze Fenster, und der Knopf (Symbol „Menü“) sitzt links vom Warteschlangen-Namen (`QueueScreen(headerLeading=…)`) bzw. bei leerer Warteschlange oben links in der Spalte. Ein Tipp holt die Spalte zurück.
- Gilt nur in der Drei-Spalten-Ansicht; unter der Schwelle wird der Wert ignoriert. Kontextmenüs öffnen eingeklappt als Panel (480 dp) über dem linken Rand der Warteschlange.
- Eingeklappt gibt es keine Navigation (Tabs, Bibliothek); sie kommt mit dem Ausklappen zurück.

## Großbild-Profil und Desktop-Layout

- Gefunden beim Lesen des Codes (nicht am Gerät bestätigt): `useDesktopLayout` war wahr, sobald ein Eingabegerät mit Mauszeiger oder der Desk-Modus erkannt wurde. Dann gilt `useDesktopUi`, und die Drei-Spalten-Ansicht (`ahuThreePane` verlangt `!useDesktopUi`) entfällt, auch bei „Large screens“. Manche Head Units melden einen virtuellen Zeiger. Jetzt greift das Desktop-Layout nur noch, wenn das Großbild-Profil nicht aktiv ist (`&& !Ahu.active`).
- Das Einklapp-Symbol der linken Spalte hat eine feste Farbe (`onSurface`); in der Warteschlangenkopfzeile war der Inhaltston schwarz.

## Neuer Player auch ohne flaches Theme

`PlayerScreen`: `ahuCompact = (Ahu.active || Ahu.carbon) && !isTv` (vorher nur `Ahu.carbon`). Das Großbild-Profil erzwingt damit den flachen Player im Vollbild-Sheet, unabhängig vom Theme. Auf einem TV-Gerät bleibt der Player des Originals (Steuerkreuz).

## Mini-Player im Carbon-Look

Im flachen Theme sind Zurück und Weiter schlichte Tasten ohne Füllung (vorher trug Weiter die Sekundärfüllung des Originals), Play ist die einzige gefüllte Taste in der Akzentfarbe (wie im Player-Bereich), der Abstand zwischen den Tasten entfällt. Die übrigen Carbon-Anpassungen waren schon da (1-dp-Rahmen, eckige Formen, Vintage-Aufbau, kein Verlauf).
- Mini-Player (flache Themes): links vor „Zurück“ eine Playlist-Taste (`mini_player_song_actions`), die dasselbe Fenster wie der Player-Bereich öffnet (`AhuSongActionsSheet`: Add to playlist, Play next, Add to queue, Download). Das `PlayerViewModel` kommt per `koinInject` (ist ein `single`).

## Kopfzeile der linken Spalte: Verlauf und Einstellungen

- In den flachen Themes entfällt das Verlaufssymbol in der Kopfzeile der Startseite; der Verlauf liegt im Kopf der Bibliothek (links neben dem Sync-Symbol, `LibraryContent(onHistory=…)`). Grund: In der schmalen linken Spalte (rund 385 dp) verdrängten Verlauf, Konto und der Einklapp-Knopf den Bibliotheks-Tab.
- Das Kontosymbol (Profilbild) ist durch ein Einstellungs-Symbol ersetzt (`Screen.Settings` wie vorher; das Konto liegt in den Einstellungen). Im Standard-Layout bleibt das Profilbild.
- Symbol-Tabs der linken Spalte (Drei-Spalten-Ansicht): Die Tabs teilen sich die Breite (`weight`), statt feste 56 dp zu verlangen. In einer schmalen Spalte (683-dp-Fenster, Spalte ca. 211 dp) wurde der Bibliotheks-Tab vorher auf einen Punkt zusammengedrückt, nachdem Konto- und Einklapp-Knopf ihren Platz genommen hatten. Der Einklapp-Knopf ist 44 dp breit.

## Phase 2, Paket 1: Ansagen und Lint

- Ansagen-Callback in einer getrennten API-26-Klasse; Erstellung und Registrierung erst ab Android 8. Unter API 24/25 wird der Einstellungseintrag nicht angeboten, minSdk bleibt 24.
- Die Ansagen-Fortsetzung besitzt einen abbrechbaren Job und darf nur fortsetzen, solange dieselbe Serviceinstanz und dieselbe Wiedergabebefehl-Generation gelten. Neue Ansagen verschieben die Fortsetzung; Benutzerbefehle, Servicewechsel und Ausschalten der Einstellung verwerfen sie. Callback wird beim Ende des besitzenden Scopes abgemeldet.
- `dispatchKeyEvent`: eng begrenztes `@SuppressLint("RestrictedApi")` nur am Framework-Override. Die Annotation stammt vom AndroidX-Vorfahren; die normale Activity-Weiterleitung über `super` muss erhalten bleiben. Kein Nachbau des Framework-Dispatch und keine globale Lint-Unterdrückung.
- API 24/25 ist vor Ort nicht verfügbar; Start dort bleibt nicht verifiziert. Build-/Lint- und Emulatorergebnisse stehen im Phase-2-Bericht.

## Phase 2, Paket 2: Last.fm-Künstlerdaten

- Netzwerkaktualisierungen in `LastFmArtistCache.refresh` sind ausschließlich durch `Legacy.scrobbling` freigegeben. Ein wartender oder laufender Refresh wird bei Entzug dieser Freigabe abgebrochen, einschließlich API-/Web-Fallback. `lastFmEnabled` und Kontodaten sind keine zusätzliche Sperre.
- Artist- und AboutArtist-ViewModel überspringen Netzwerkjobs ohne Freigabe, bereits gespeicherte Metadaten bleiben darstellbar. Suche nach weiteren Aufrufern der Künstler-Endpunkte ergab nur den gemeinsamen Cachepfad.
- Onboarding und Datenschutzhinweis nennen die Last.fm-Künstlerabfragen und die Ausnahme des Standardlayouts ausdrücklich. Lyrics-Policy und alle nicht freigegebenen Befunde bleiben unverändert.

## Phase 2, Paket 3: Playerzellen und Downloadstatus

- Player und Songaktionen beobachten den vorhandenen Room-Downloadstatus als Flow; Datei-Verfügbarkeit wird bei Statusänderung ebenfalls geprüft. Abschluss, Entfernen und Änderungen aus anderen Menüs werden ohne erneutes Öffnen sichtbar. Der Host meldet Einreihen nicht mehr als abgeschlossenen Download zurück.
- Für große und kleine Playerzellen gelten dieselben Regeln für Verfügbarkeit, Aktionsname, Togglezustand und Fokus. Im Mittelplatz wird bei Togglefunktionen die gefüllte Material-Togglevariante verwendet; Play behält die gefüllte große Taste. Keine Änderung an Paletten oder Anordnung.
- Aktionsnamen bleiben auch bei Ladeindikator und Geschwindigkeitsanzeige zugänglich; Like und Download benennen die aktuelle Gegenaktion.

## Phase 2, Paket 4: Syncstatus und Playlist-Identität

- Library-Sync-Erfolg wird bei neuem Refresh, Kontositzungswechsel und Fehler zurückgenommen. Ergebnisse und Wiederholungen prüfen neben dem Konto die Sitzungsgeneration; späte Antworten dürfen keinen alten Erfolg veröffentlichen.
- Eine gemeinsame Funktion bildet den Lade-/Fehler-/Erfolgszustand auf `PlaylistSyncState` ab. Die Library verwendet sie im ViewModel statt eigener Screenlogik; Playlist-Publikationen verwenden dieselbe Funktion.
- Die laufende Queue führt eine optionale Quelle aus Playlist-ID und Kontositzung mit. Der Sync-Knopf sucht die gespeicherte Playlist ausschließlich anhand dieser ID. Der Statusspeicher verwirft alte Sitzungen und prüft beim Schreiben erneut die Sitzung. Keine Zuordnung über gleichlautende Titel mehr.
- Beim Ersetzen der Queue wird ihre Herkunft zurückgesetzt. Alte oder wiederhergestellte Queues ohne eindeutige gespeicherte Herkunft zeigen keinen geratenen Playlist-Syncstatus; erneutes Öffnen der Playlist stellt die Herkunft her. Persistenzformat und alte gespeicherte Einträge bleiben unverändert.

## Phase 2: Abschlussprüfung am 4. Dezember

- Alle vier freigegebenen Pakete sind umgesetzt. Bei Widerruf der Last.fm-Freigabe beendet AboutArtist auch seine Ladeanzeige. Die Sitzungsprüfung der Library erfolgt zusätzlich unmittelbar beim Veröffentlichen von Erfolg und Fehler.
- Endprüfung: ktlint, Debug, test-signiertes Release und `lintDebug`, zusammen Exit 0; Lint 0 Fehler, 44 Warnungen und 1 Hinweis (vorher 8 Fehler).
- Am 3. Dezember wurden ausschließlich auf `emulator-5554` die vorgegebenen drei Größen verwendet. WASD/E/Q im Suchfeld und Download → Remove download → Download im offen gebliebenen Songaktionen-Menü wurden beobachtet; der neue Testdownload wurde entfernt. Größe und Dichte wurden danach zurückgesetzt. Am 4. Dezember war der Emulator nicht verbunden; der Endstand wurde nicht erneut am Gerät geprüft.
- API 24/25, echte aufeinanderfolgende Navigationsansagen und Kontowechsel mit verspäteten Antworten bleiben nicht verifiziert. Details, Dateien und Prüfgrenzen pro Paket: der Phase-2-Bericht (lokal, nicht im Repository). Keine Commits oder Pushes.

## Fläche unter dem Mini-Player ohne untere Leiste

Auf Unterseiten ist die untere Leiste ausgeblendet; der Streifen der Systemgestenleiste blieb leer, und die Liste schien darunter durch. In den flachen Themes füllt nun eine Fläche in der App-Hintergrundfarbe (Höhe der sichtbaren Navigationsleiste des Systems, `windowInsetsBottomHeight`) diesen Bereich; sie blendet mit der Leiste aus, sobald diese erscheint.

## Thema AMOLED black

Neues eigenes Thema (keine fremde Palette, kein Eintrag in `THIRD_PARTY_THEMES.md`): `ThemeMode.AMOLED_BLACK` am Ende des Enums (die gespeicherten Ordinale der übrigen Themes bleiben unverändert). Tokens `AmoledBlack` in `AhuTheme.kt`: Hintergrund `#000000`, Ebenen `#0B0B0B`/`#181818`/`#262626`, Akzent Carbon-Blau `#4589FF` mit schwarzer Schrift darauf, Schrift `#F4F4F4`, Sekundärschrift `#A8A8A8`. Schrift IBM Plex wie bei Carbon, kein Paar mit hellem Gegenstück. Eingetragen in Picker (`AhuThemes`), Vorschau, Namen (`theme_mode_amoled_black`, nur Basiskatalog), Dunkel-Zuordnung und Widget-Farben.

## Trennlinie über dem Titelblock im Player

Im Player-Bereich und im Vollbild-Player trennt eine 1-dp-Linie (`outline`, wie die Linien um die Fortschrittsleiste) das Cover vom Block mit Titel und Künstler (`ahuEdges(top = true)`), in beiden Varianten (einzeilig bei geringer Höhe und zweizeilig). Gilt für alle flachen Themes.

## Legacy-Seite auch auf dem Handy sichtbar

`Legacy` sperrt Funktionen, sobald `Ahu.listLayout` gilt (Großbild-Profil **oder** ein flaches Theme, also immer, weil die Material-Themes entfallen sind). Die Einstellungsseite „Legacy features“ wurde dagegen nur bei `Ahu.active` (Großbild-Profil) registriert und gelistet. Auf einem Handy mit Automatik-Profil waren Listen Together, Discord, Scrobbling usw. damit ausgeschaltet und ausgeblendet, aber nicht einschaltbar. Registrierung und Listeneintrag in `MetrolistSettingsRegistry.kt` hängen jetzt ebenfalls an `Ahu.listLayout`.

## Dokumentation für das Repository bereinigt

README: 640 dp statt 800 dp, automatische Profilerkennung, AMOLED black, zehn Player-Tasten, tatsächlicher Prüfstand, JDK 25.0.5.1 und Submodule im Build-Abschnitt. `docs/install/` beschreibt nur noch Android (App-ID `com.obscure.tune`, parallele Installation, Updater aus); die Seiten für Linux, macOS und Windows sind entfernt. Verweise auf nicht mehr vorhandene Desktop-/iOS-Dokumente sind zu einfachem Text geworden (Prüfung: 0 defekte lokale Verweise außerhalb der lokalen Codex-Berichte). `AGENTS.md` nennt `desktopApp` und `iosApp` nicht mehr. `CODEX_CONSOLIDATION.md` ist als historischer Auftrag gekennzeichnet. Offen: CI-Workflows, `SECURITY.md`, `FUNDING.yml`.

## Repository, CI und Datenschutztexte (Dezember)

- GitHub Actions werden nicht genutzt: das gesamte Verzeichnis `.github/workflows` und `.github/actions` ist entfernt, ebenso `.github/scripts`, `.github/tests`, `actionlint.yaml`, `FUNDING.yml` (Upstream-Spendenempfänger) und `SECURITY.md` (verwies auf das Metrolist-Team). Issue- und PR-Vorlagen bleiben. Prüfungen laufen lokal (ktlint, Gradle, die Skripte unter `scripts/`); die Übersetzungsprüfung `check_translation_mechanics.py` scheitert schon auf dem Stand vor dieser Änderung mit verwaisten Schlüsseln in `values-*` (Weblate). Ein Release-Ablauf müsste eigene Schlüssel für `LASTFM_*` und `LYPRIO_*` verwenden, die zu Diensten des Originals gehören.
- `docs/releasing.md`, `docs/checks.md` und `docs/distribution.md` tragen den Hinweis, dass sie die Abläufe des Originals beschreiben.
- README: Abschnitte „Project layout“ und „Reporting problems“.
- Backup und Datenschutz (F05): Die Bibliotheksdatenbank (`song.db`) ist vom Cloud-Backup und vom alten Auto-Backup ausgenommen (nicht von der Geräteübertragung), die Ausnahmen für `Downloads` und `Cache` gelten auch für den Ordner `ObscureTune/` statt nur `Metrolist/`. Die Texte „Stored on this device“, die Onboarding-Zeile und der Abschnitt zu optionalen Diensten sind angepasst: Downloads können in einem freigegebenen Ordner liegen, automatische Sicherungen schreiben Dateien, und Last.fm für Künstlerseiten läuft nur mit aktiviertem Scrobbling.
- `.github/` ist ganz entfernt (Issue- und PR-Vorlagen verwiesen auf das Metrolist-Repository). Das Repository ist für `https://github.com/ObscureNexus/ObscureTune` vorgesehen: README (Clone-Adresse, Issues-Link) und Remote `origin` sind darauf eingerichtet, nichts ist hochgeladen. Das Beispiel in `CODEX_CONSOLIDATION.md` nennt keine Test-Zugangsdaten mehr.

## Offline-Modus sperrt alle Internet-Wege

Der Offline-Schalter hing nur am gemeinsamen OkHttp-Client; Media3 und der Listen-Together-Client liefen daran vorbei (Befund F03). Neu: `offlineGuarded()` (`shared/.../network/OfflineDataSource.kt`) umhüllt eine `DataSource.Factory` und verweigert im Offline-Modus jede http/https-Anfrage; lokale und gecachte Quellen laufen weiter, weil die Sperre nur an der Netzseite sitzt. Angewendet auf: Audio-/Video-Streams im Player (`buildDirectDataSourceFactory`), `VideoPlayer`, animiertes Cover (Vorladen, Cache-Upstream, Streaming) und den Cover-Preload. Listen Together fängt Anfragen und WebSocket-Verbindungen über `HttpSend` ab. Nicht gesperrt, weil kein Internet: Device Connect und Cast (lokales Netz); der Schaltertext sagt das jetzt. Ein bereits geöffneter Stream läuft bis zum Pufferende weiter.
- Offline-Modus, WebViews: Seiten in einer WebView laufen am gemeinsamen HTTP-Client vorbei. Gesperrt werden jetzt die Anmeldeseiten (`LoginScreen`, `ProviderLoginShell` für Tidal, Deezer, Apple Music, Amazon Music, `SpotifyLoginScreen`; sie zeigen `OfflineLoginNotice`), das Vorladen des BotGuard-Minters für PO-Tokens (`BotGuardPoTokenMinter.create`) und die Last.fm-Galerie (`LastFmGalleryBrowser.load`). Geprüft am Gerät (Dezember): ein nicht gecachter Titel schlägt im Offline-Modus fehl, ein gecachter und ein heruntergeladener laufen, ein laufender Stream spielt bis zum Pufferende.

## Bibliothek: Namen zuerst und Vorladen

Die Bibliothek liest ihren gespeicherten Stand erst, wenn der Tab geöffnet wird; davor zeigt sie einen Ladekreis. Zwei Änderungen in `LibraryViewModel`: (1) 1,5 s nach dem Start wird die gespeicherte Bibliothek einmal im Hintergrund geladen (`WARM_UP_DELAY`), solange noch nichts da ist und der Tab nicht aktiv ist; beim Öffnen steht die Liste dann schon (die Beobachtung der Datenbank startet wie bisher beim Öffnen). (2) Beim Laden werden zuerst die Playlist-Namen in einer günstigen Abfrage veröffentlicht (`publishPlaylistNamesFirst`), danach folgen Verlaufs-Playlists, Statistik, Songs, Alben und Künstler. Die Auswahl der Playlists (`libraryPlaylistEntities`) ist für beide Wege dieselbe.

## Symbolsatz im Carbon-Stil

Alle Symbole laufen über `materialSymbol(name, …)`. Ist der Schalter *Carbon icons* (Display, Standard an, Neustart nötig) gesetzt und gibt es für den Namen einen Eintrag in `CarbonIconData.kt`, wird stattdessen die Carbon-Form (32-px-Raster) gezeichnet; 188 Symbole sind zugeordnet, der Rest (Marken, Status-Badges) bleibt Material. Quelle und Lizenz (Apache-2.0): `docs/THIRD_PARTY_ICONS.md`; erzeugt mit `scripts/generate_carbon_icons.py`.

## Ideenliste (Dezember): neue Funktionen

- **Private Sitzung:** Player-Taste `PRIVATE` (frei belegbar) und Eintrag in den Songaktionen schalten `pauseListenHistory`; im privaten Zustand senden auch Last.fm und ListenBrainz nichts (`ScrobbleManager.currentAccounts`).
- **Playlist-Schnellzugriff:** Die zuletzt benutzte Playlist (`lastAddedPlaylistId`) steht im Auswahlfenster oben und ist vorgewählt, wenn der Titel dort noch nicht liegt.
- **Lite-Modus** (`liteMode`, Display): keine animierten Cover, keine Bildschirmübergänge, kein Ladeschimmer; dazu der kleinere Bildspeicher (siehe unten, wirkt nach einem Neustart). Andere Animationen (Fenster, Fortschrittsbalken) bleiben.
- **Audioqualität im Mobilnetz** (`audioQualityMobile`, Playback): „Same as above“ oder eine eigene Stufe, solange `PlaybackNetworkState.isCellular` gilt.
- **Bibliothek: Nur Heruntergeladenes** (`libraryDownloadedOnly`): Schalter im Kopf der Bibliothek, filtert Titel, Playlists und Alben.
- **Tab-Leiste im Vollbild-Player** blendet beim Scrollen von Listen aus und beim Hochscrollen wieder ein.
- **Suche in der Warteschlange (Vollbild-Player):** Statt der festen Suchzeile unten schwebt ein Suchsymbol über der Liste (`AhuFloatingSearchButton`); ein Tipp blendet die Suchzeile ein (mit Fokus im Feld), der Schließen-Knopf leert die Suche und blendet sie wieder aus. Im Drei-Spalten-Layout bleibt die feste Zeile.
- **Gestenmodus** (`ahuGestureMode`, Car, Standard aus): Die Cover-Fläche im Player wird zur Touch-Fläche (`ahuCoverGestures`): Tippen = Wiedergabe/Pause, Wischen nach links/rechts (ab 72 dp) = nächster/vorheriger Titel, Wischen nach oben/unten = Systemlautstärke (Playerlautstärke, wenn der Host keinen Zugriff gibt). Die Tab-Wischgeste bleibt auf den anderen Reitern.
- **Lite-Modus, Bildspeicher:** Im Lite-Modus hält der Bildlader nur 10 % statt 25 % des Heaps an dekodierten Covern und dekodiert undurchsichtige Bilder in 16 Bit (`allowRgb565`); wirkt nach einem Neustart.
- **Messung am Emulator (Dezember, x86, 4 GB, Release):** Das Profil des Originals (`baseline-prof.txt`) senkt den Kaltstart von rund 630 auf rund 440 ms (vollständig vorkompiliert: 410 ms) und das Ruckeln bei der Bedienung von 2,2 bis 2,5 % auf 0,6 bis 1,3 %. Sechs zusätzliche Regeln für `ui/ahu`, Symbole und Bibliothek brachten im Drei-Spalten-Layout keine messbare Änderung (Start 494 bis 555 ms statt 486 bis 561 ms) und wurden nicht übernommen. Leerlauf: PSS 186 MB. Eine Messung auf einer echten Head Unit steht aus.
- **Warteschlange, Zeilenkosten:** Die Wisch-zum-Löschen-Animationen (zwei Farben, ein Symbol) liegen in `SwipeDeleteBackground` und laufen nur noch während eines Wischens; vorher trug sie jede Zeile mit. Die Fokus-Wiederherstellung pro Zeile läuft nur auf TV-Geräten. Messung am Emulator (Release, Vollbild-Player, 120 Bilder je Lauf): Rechenzeit der Oberfläche vorher und nachher im Mittel 1,6 ms (p99 3 bis 5 ms), also nicht messbar verändert; die Grafikeinheit braucht bei 90 % der Bilder rund 15 ms (Software-Rendering des Emulators, Startseite und Bibliothek gleich). Die Überzeichnungsansicht zeigt im Vollbild-Player fast überall vierfaches Übermalen (Sheet, Player-Hintergrund, Pane, Zeilen); das ist der wahrscheinlichere Engpass auf schwacher Hardware und noch nicht angegangen.

## Splash screen without an oversized icon
- Cause: `windowSplashScreenAnimatedIcon` was `@null` on API 31+, which makes Android fall back to the launcher icon (drawn large, cropped to a circle). Below API 31 the foreground icon was drawn on a purple tile.
- Fix: both theme variants use the transparent `drawable/splash_empty.xml`, so the splash screen is only the start background (light or dark by system mode). Parent changed from `Theme.SplashScreen.IconBackground` to `Theme.SplashScreen`.
- Checked: debug build on the API 36 emulator at 2560x1600, cold start shows a plain light surface without an icon. Not checked: API 24 to 30, dark mode, release APK on a device.

## Carbon guidelines: focus ring, tooltips, motion
Source: the Carbon guide from a side project (focus, motion). Only parts that fit a touch music app were taken.
- **Focus ring** (`FocusOutline.kt`): in the flat themes the ring is 2 dp on the edge plus a 1 dp line of the opposite tone inside, and it is shown for keyboard and D-pad focus on every device, not only on TV (`FocusOutlineProvider(ringOnly = carbon)`). The ripple stays; touch input never shows the ring. Colour: accent, or the text colour when the accent has less than 3:1 against the surface.
- **Tooltips**: the icon-only tabs of the left column show their name on long press, mouse hover and keyboard focus (`AhuNavTabs`).
- **Motion**: `AhuMotion` (150 ms, entrance and exit curves) for the header of the full-screen player. Lite mode now counts as reduced motion (`rememberReducedMotion` on Android), which switches off the colour-scheme fade, the artwork motion and the queue motion that already honour it.
- Checked: Debug and Release build, ktlint, lint (0 errors); on the API 36 emulator at 2560x1600 Tab moves a visible ring over the tabs (Carbon and Mutagen) and the tooltip appears. Not checked: ring on other controls, Light theme, a real head unit or rotary knob, lite mode on weak hardware.
- Not taken: extra colour tokens (no user yet), Carbon buttons, toggles, text fields and dialogs, toast and skeleton (later packages).

## Loading bar on start
- The system splash screen has no progress bar, so it now only bridges to a start overlay (`StartupOverlay.kt`): a plain view in the splash colour with the system's thin indeterminate bar (192 dp wide) in the middle, added to the window's decor view. It appears before Compose and the settings are loaded and stays when the content replaces the content view.
- The overlay is removed (150 ms fade, at once in lite mode) when the old splash condition (`StartupPresentation.keepSplash`: startup finished, content and home laid out, cache and avatar ready, 1.2 s cap) no longer holds. The system splash ends as soon as the overlay has drawn its first frame; recovery and backup restore still skip it.
- Checked: Debug and Release build, ktlint, lint (0 errors); cold start on the API 36 emulator at 2560x1600 shows the bar centred on the light surface until the app appears (log line `overlay released elapsedMs=1366`). Not checked: dark system mode, API 24 to 30, a real head unit. The bar uses the platform drawable and is thinner than the 4 dp view height suggests. With a light system mode and a dark app theme the colour still jumps once, as before.

## New app icon
- Motif: three columns in the ratio 1 : 2 : 1 (queue, list, player). The outer ones are Carbon grey (#393939) with three list marks, the middle one is Carbon blue (#0F62FE) with a white play triangle, on Gray 100 (#161616). Drawn after an image-generator draft that the maintainer approved; the geometry was measured on that draft.
- Adaptive icon as vectors: `drawable/ic_launcher_foreground.xml` (scaled to 77 % so the corners of the outer columns stay inside the circular mask) and `ic_launcher_monochrome.xml` (silhouette with the triangle cut out, for themed icons). The old per-density PNGs are removed. `ic_launcher_background` is now #161616.
- Also changed: the widget glyph uses the monochrome vector (a tint would hide the triangle on the coloured one), `tv_banner.png` (640x360, icon only) and the store icon `fastlane/metadata/android/en-US/images/icon.png` (512x512, used by the README).
- Checked: Debug and Release build, ktlint, lint (0 errors); the release build on the API 36 emulator shows the new icon in the launcher. Not checked: themed icons on Android 13+, API 24 to 25 (layer-list of vectors), the widgets, the TV banner on a TV, other launcher masks.

## Lyrics tab in the player pane
- Cause of the report "lyrics switched on, nothing shows": the Legacy switch only released the lyrics settings and loading, but the flat player pane had no place for lyrics (the lyrics view lived only in the upstream player layouts).
- New tab "Lyrics" in `AhuPaneTabs` / `AhuPlayerPane` (also in the full-screen pane), shown only while `Legacy.lyrics` is on. `AhuLyricsPane` reuses `LyricsViewWithPosition` of the upstream player (synced lines, tap to seek, provider note) and loads the lyrics only while the tab is open. Tab names are stored by name, so older settings stay valid; a stored `LYRICS` tab falls back to the first tab when the feature is off.
- Audit of the other Legacy switches (emulator, API 36, 2560x1600, each switched on in turn and the entry points looked up): Listen Together (tab in the header), Device Connect, Discord, Last.fm, ListenBrainz (Settings, YouTube Music, Integrations), Playlist import (Library, New playlist), Music recognition (Settings, YouTube Music; button on the search page) and SponsorBlock (Settings, Playback) are all reachable. The master switches match the upstream defaults after switching on (Listen Together and Last.fm are switched on by the Legacy switch, the others default to off like upstream and are enabled on their own page).
- Not checked: that each integration works after the switch (needs accounts), the lyrics tab on a phone and with the song actions menu (offset editor, translation) which the tab does not offer, the Light theme, a real head unit.
- Seen on the side, not changed: on the search page the vertical search-type rail covers the start of the "Recent searches" heading in the narrow left column.

## Player buttons: no line on the outer right edge
- The buttons of the last column (right grid of the transport block and the last button of the bottom row) no longer draw their end line, so the right edge matches the left edge, which never had one. Checked on the API 36 emulator at 2560x1600 with Debug and Release builds, ktlint and lint (0 errors).

## Lyrics tab extras, no switch back to Material icons
- The lyrics tab has a slim bar with two buttons: the timing offset (the same editor as in the upstream player, stored per song) and the full lyrics menu of the player platform (AI translation, romanization, edit, other provider, search, share). The menu opens the offset editor through its own entry.
- The setting *Carbon icons* (Display) is removed together with its two base strings: the app always draws Carbon icons. `materialSymbol` still falls back to the Material shape for names Carbon has no match for (brand logos, song status badges); an old stored value of the removed preference is simply ignored. The `values-*` catalogs are untouched (Weblate).

## Carbon symbols for notifications and Android Auto
- The playback actions that Android Auto and the media notification draw (heart, shuffle, repeat, radio, add to playlist, add to queue, previous, play, pause, next, close) and the Android Auto shuffle entry are now vector drawables made from the Carbon outlines of `CarbonIconData` (24 dp on the 32 px grid, white; "off" states of shuffle and repeat at half opacity, as the repeat icon was before). The new `ic_notification_shuffle_off` replaces `shuffle` as the off state in `MusicService`; `shuffle` stays full opacity as the artwork of the Android Auto shuffle entry.
- `ic_notification` (status bar symbol of the playback and download notifications) is the silhouette of the app icon: three columns with the play triangle cut out.
- Android Auto draws its own colours and layout; the app cannot theme them. Only the symbols, the launcher icon, texts and artwork come from the app.
- Not checked: the Android Auto display itself (no head unit or desktop head unit emulator here), light or dark status bar rendering on other Android versions.

## Own "add to queue" symbol
- Carbon has no "add to queue" icon, and the list icon that stood in for it also stands for the queue itself. New symbol `MetrolistIcons.AddToQueue`: three list rows and a plus on the 32 px grid, flat, square corners (`Outlined.AddToQueue` in `scripts/generate_carbon_icons.py` under `CUSTOM` and in `CarbonIconData.kt`; the Material fallback is the same shape on the 960 grid).
- Used by the song menus (`MediaMenuModel`, `AhuSongActionsSheet`), the swipe action to add to the queue and the Android Auto / notification button (`ic_notification_queue_add`). The queue buttons keep the list icon.

## Four more themes: fairyfloss, Kawaii (dark and light), Pink Bow
- New `ThemeMode` entries appended after `AMOLED_BLACK` (`FAIRYFLOSS`, `KAWAII_DARK`, `KAWAII_LIGHT`, `PINK_BOW`; the stored ordinal of the older modes does not change), tokens in `AhuTheme.kt`, picker entries in `AhuThemes.kt` (Kawaii is one list entry with the light switch, like GitHub), names in the base strings, and the lists of dark and flat themes in `Settings`, `SettingsFeatureControls` and `MusicWidgetColors`.
- Palettes: fairyfloss from nopjmp/vscode-fairyfloss (MIT); Kawaii from EmmiiChan/kawaii-vscode-color (**AGPL-3.0**, colour values only); Pink Bow is a generic pink palette in the spirit of the Hello Kitty VS Code theme, which has no licence file and a trademarked name, hence the neutral name. See `docs/THIRD_PARTY_THEMES.md` and the README.
- Where a VS Code colour would have been too faint for secondary text, a second colour of the same theme (fairyfloss) or the next shade of the same ramp (Pink Bow) is used. Contrast text on the base surface: 9.0 (fairyfloss), 17.5 (Kawaii dark), 15.1 (Kawaii light), 12.7 (Pink Bow); outlines stay below 3:1 as in several other themes.

## Repository validation fixes
Source: the review in `docs/REPO_VALIDATION.md` (local, untracked). Applied:
- Store texts: English `title`, `short_description` and `full_description` describe ObscureTune; the Italian and Russian titles say ObscureTune. The other locales' short and full descriptions are Weblate-owned and still describe Metrolist (Material 3); they should be dropped or translated again before a store release. The old changelogs (versionCodes 142 to 154) belong to Metrolist.
- README: theme counts removed from the comparison, private session added to the button list and described in its real scope, offline and cache wording narrowed (new requests only, size-limited cache, download to keep), install and update paragraph (application IDs, same signing key), prompt pause needs Android 8.0, focus limitation updated, screenshots labelled as an earlier version, trademark line for IBM and Google, the comparison row renamed "Statistics and updates".
- Strings: the Discord default button reads "Visit ObscureTune" and links to this repository (`DiscordDefaults`), the equalizer warning names the ObscureTune developers. `onboarding_crash_reports_title` still names Metrolist but is unreachable (`isCrashReportingAvailable()` is false).
- Docs: four links to removed workflows are plain text now; `docs/development.md` and `AGENTS.md` say the fork is Android-only.
- Third-party themes: source revisions, retrieval date and copies of the five MIT licences (`docs/licenses/`); the Kawaii (AGPL-3.0) decision and the missing licence of the original fairyfloss palette are stated openly.
- The local publication clone had its checked-out branch named `ahu/main`; it is now a fresh single-branch clone of `publish` (no remote, no other branches).
- Open: replace the two animations in `docs/media`, decide on the Kawaii palette, do not publish the inherited upstream tags (`nightly`, `v14.0.1`) or the branch `ahu/main` of the source repository, a historic test-signing example stays in the history of `docs/CODEX_CONSOLIDATION.md` (commit `7ff321a8da`).

## Before the first push
- **Kawaii** now has an own palette (plum and candy pink, blush and raspberry) instead of the values of the AGPL-3.0 VS Code theme, so no AGPL material is in the tree. Contrast of text on the base surface is 17.1 (dark) and 15.9 (light); outlines reach 4.0 and 4.5. The note in the entry "Four more themes" about the AGPL source is obsolete.
- **History:** the test-signing example in `docs/CODEX_CONSOLIDATION.md` (first introduced by the commit "docs: add README, demo clips, third-party theme notice and consolidation guide") was removed from all 42 commits of `publish` that carried it; the content of the branch tip is unchanged, authors and committers are unchanged, the hashes after that commit are new. Hashes quoted in older entries of this file may therefore be out of date. The local branch `ahu/main` and the old objects there are untouched and must not be published. An old copy of `publish` is kept outside the repository (`~/ahu-backup/publish-pre-rewrite.bundle`).
- **Store metadata:** the folders of all locales except `en-US` are removed from `fastlane/metadata/android`; they described Metrolist (Material 3) and were not maintained here.
- **Screenshots:** the three old animations in `docs/media` (earlier design) are replaced by current stills: tablet three panes in the Carbon theme, an overview of six themes and the phone view. They were taken on an emulator with a public cover and no account data (the left column shows the settings, not the library).

## Release signing
- The release APK is signed with an own key (RSA 4096, alias `obscuretune`, valid until 2056, subject `CN=ObscureTune, O=ObscureNexus`), stored outside the repository together with its passwords. The build reads it from `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. The certificate fingerprint is in `docs/install/README.md`. Losing the key means that no update can be installed over existing copies; keep an offline backup.
- Build 1.0.0 (versionCode 155) from the commit before this entry: ktlint, `lintDebug` (0 errors) and `assembleRelease` exit 0; `apksigner verify` passes with the v2 scheme (enough for API 24 and newer); application ID `com.obscure.tune`; the APK starts on the API 36 emulator (first-run welcome page) without a crash. Not checked: installation and use on a real device, an update from an older signature (there is none), the v1/v3 signature schemes.

## New logo in the About page and the placeholders
- `logo_color.png` (About page) is the flat app icon (Carbon grey, blue centre column, white triangle on Gray 100) and `logo.png` (white silhouette used as playlist cover placeholder and in the lyrics share image) is the same mark with the triangle cut out. Both replace the old pixel-art logo. Checked: the About page on the API 36 emulator. Not checked: the playlist placeholder and the lyrics share image.
- The release APK was rebuilt for this change (same key, version 1.0.0); its SHA-256 differs from the one of the first build.
- **Screenshots (maintainer's own):** the README now uses the maintainer's screenshots from the device: the library with three panes (the first image), the Codecs tab with the library column folded away, the player-button editor, two phone views and, together with six emulator shots, a nine-theme overview. The hero image shows the maintainer's own playlist names and channel name. `docs/media/tablet-carbon.webp` is removed.
- **Two or three panes:** the README, the English store text and the layout profile description now say that the wide layout has three panes, or two (queue and player) when the library column is folded away.
- **First release:** `v1.0.0` on GitHub with the signed APK and its SHA-256 file; the install pages point to the Releases page.
- **Demo clips:** two screen recordings of the emulator (1920x1080 at 240 dpi, no sound) as animated WebP in `docs/media` (`three-panes-tour.webp`, 17 s; `themes.webp`, 26 s) and as one MP4 (`ObscureTune-demo.mp4`, 43 s) attached to the release `v1.0.0`. They show the maintainer's library, as the other screenshots do.

## Artist in the player links to its page

- The artist name in the player (three-pane/two-pane player pane and the full-screen player on phones) opens the artist page; each artist of a song is its own link. In the phone player the sheet collapses first. Checked on the emulator (tight and normal title line); not checked with several artists in one song.

## Artist page: square header buttons

- The radio/shuffle/play buttons and the round back/menu buttons over the artist photo are square in the flat design (they were round). Checked on the emulator (tablet, artist page). Not checked: the recognition screen (optional feature), which still uses connected round button shapes.

## Recognition screen: square result buttons

- The connected result buttons of the music recognition screen (Legacy feature) use square shapes in the flat design. Built (ktlint, assembleDebug exit 0) but not looked at: it needs microphone input and a recognition result. Also checked now: tapping each of two artists of one song (Rihanna, Calvin Harris) opens the matching artist page. This change is not part of the 1.0.1 release.

## Search: header tabs stay visible

- On wide windows the header tabs (home, search, library, settings) disappeared as soon as search results appeared, because the upstream layout hides its bottom navigation there. They now stay. Checked on the tablet emulator with a search that shows results. Not checked: the phone layout (unchanged code path, the tabs are only used in the wide header), and head-unit/TV navigation.

## History: upstream imported as one commit

- The published history starts with one commit that holds the Metrolist source at upstream commit `fc27b782c` (Nov 2026), followed by the commits of this fork. The upstream authors are listed in `AUTHORS.md` (names and commit counts from the original history); the code stays under GPL-3.0. GitHub therefore counts only this repository's own commits as contributors. Commit hashes named in older entries of this file refer to the history before this change and no longer exist; the tags `v1.0.0` and `v1.0.1` were moved to the matching new commits. A backup of the old history is kept outside the repository.

## Saved queues and comments tab (1.0.2)

- **Saved queues:** a button in the queue header opens a list; the running queue can be saved under a name (at most 20 queues, 500 tracks each) and a saved queue replaces the running one when tapped, starting at the saved position. Stored as one JSON text in the settings (`savedQueuesJson`), only id, title, artists, thumbnail, duration and flags per track. The suggestions that follow the queue are not saved. Checked on the tablet emulator (save, list, load, delete not tried). Not checked: the phone layout, a shuffled queue, the position inside the track (not saved).
- **Comments tab:** new Legacy feature `Comments` (off by default); a tab in the player pane reads the top comments of the playing video, 20 per page, with "Load more". Two requests to YouTube per video (watch page with the web client for the comments token, then the comments page); none while the switch is off. Read only; replies are only counted. Checked on the tablet emulator with an audio track that has comments (first page, load more). Not checked: tracks without comments (empty text), an account session, the phone layout.
- The queue header now shows the saved-queue button in every layout.

## Updater (1.0.2)

- The existing updater of Metrolist (`AppUpdateManager`, Settings → Updates) is switched on (`UPDATER_ENABLED=true`) and points at `github.com/ObscureNexus/ObscureTune/releases`; it offers the newest stable release with the changelog from the release text, downloads the APK named `ObscureTune-<version>.apk`, checks it against the SHA-256 digest GitHub lists for the asset and installs it through the system installer. Nightly builds are removed (there are none); the update cache source was renamed so old upstream data is dropped.
- **Off by default:** `checkForUpdates` now starts as false (it was true), so a fresh install contacts GitHub only after the user switches the check on or presses "Check for updates". The switch carries a description saying what is sent. The in-app privacy statement and the README name the check.
- **Changed after 1.0.4** (`dba53e1e9`): update checking now defaults to on. Existing saved choices are retained. The off-by-default description above records the 1.0.2 behavior. Favourites now match saved playlists with or without the VL prefix, and Library refreshes at every startup.
- Also after 1.0.4 (`b8f15fbdb`), the player menu gained sleep timer, video, private session and volume actions. These changes are included in the draft release notes for versionCode 160.

- Checked end to end on the API 36 emulator: a release build 1.0.0 (versionCode 150, own key) found 1.0.1 (13.6 MB, changelog from the release), downloaded it, verified the digest, asked for the permission to install apps and updated itself to 1.0.1. Not checked: root/Shizuku install methods, the automatic install, a real device, a release with a wrong digest (the failure text exists upstream, not triggered here).
- The tab bar of the player pane keeps scrolling sideways when its tabs do not fit; the tabs now take the width of their label (84 dp at least), so the last tab (Comments) is fully visible at the end of the scroll on a phone. Before, the label was cut at the right edge.

## Sync folder and song menu order (1.0.2)

- **Sync folder** (Settings → Data → Backup & import): the user picks a folder with the system file picker (any provider, so a cloud or Syncthing folder works). The app keeps one backup file `obscuretune-sync.zip` in it (the normal backup archive: library, settings, saved queues). Every time the app goes to the background it writes the file, at most every 30 minutes, in the background and only when no newer file of another device is waiting. At start it asks, with the date, whether to restore a file that is newer than what this device wrote or restored last; "Not now" is remembered per file date, "Restore" uses the normal restore with its rollback. Buttons: save now, look for a newer backup, stop syncing. The sync settings themselves are not part of a backup, so a restore does not point this device at another device's folder.
- Checked on the tablet emulator: choose folder, the file appears (0.8 MB), a newer file triggers the prompt at start, Restore brings the queue back after the restart and keeps the folder setting. Not checked: a real cloud or Syncthing folder, two real devices, a folder that disappears, conflicts when both devices changed (the newer file wins after a question, nothing is merged).
- The earlier note that automatic backups go to a chosen folder was wrong: they stay in the private storage of the app; the sync folder is new.
- **Song menu:** artist and album entries now sit right after the queue actions in every song menu (before they were at the bottom of the list outside the player menu).
- Version number is 1.0.2 (an earlier entry said 1.0.3 by mistake).

## Accent colour, download quality, tab animation, cover to album (1.0.3 in preparation)

- **Theme colour editor** (Display, replaces the first idea of nine accent colours): `AhuThemeColors` stores per theme the colours the user changed (`themeColorOverrides`, JSON: theme name to colour name to ARGB); a row of swatches under *Theme mode* opens an inline editor with the ten colours of a flat theme (background, layers 1 to 3, lines, text, secondary text, accent, second accent, error) as hex fields, applied while typing, with *Reset*. The text on the accent follows the accent by luminance. All flat themes and Mutagen Ooze can be edited; the Material themes cannot. Checked on the tablet emulator: Carbon, background changed to a purple, the whole app followed at once. Not checked: the other themes, the light variants, the music widget, invalid input beyond the red field, whether text stays readable (the editor does not warn about low contrast).
- **Download quality** (Playback): `downloadAudioQuality`, "Same as above" by default; new downloads resolve the stream with it. Songs that were downloaded before stay as they are. Not checked: an actual download at a different quality.
- **Tab animation:** the content of the player tabs slides by an eighth of the width and fades (150 ms, Carbon motion curves) in the direction of the move; none in lite mode or with reduced motion. Looked at only in stills on the emulator, so the motion itself has not been judged.
- **Cover to album:** a tap on the cover in the player opens the album of the playing song when its album is known; the gesture mode keeps tap = play/pause. Checked in the three-pane layout; in the phone player the sheet collapses first (not checked).
- **Already there, no change:** the library has a "Manual" sort with drag handles for playlists (checked on the emulator: handles appear), and downloads can go to any folder of the system picker, so also an SD card (not checked with a real SD card).

- Comments tab: the Legacy switch is now on by default (`legacyComments` = true); existing installs keep their stored choice.

- Player tabs: Comments sits next to Queue, Codecs is the last tab.
- Menus: Share moved from the main buttons into the list of every song, album, artist and playlist menu. In the queue and in the full-screen player a main "Remove from playlist" button appears when the queue was loaded from a playlist the user can edit (`rememberRemoveFromSourcePlaylist`, uses the queue's playlist source). Not tested with a signed-in account.
- Slim bottom navigation now also applies to the flat (Carbon) bar: no labels, 44 dp.
- Settings: "Player buttons" group moved above "Navigation tabs".
- First start: the empty "Playback" page is gone; new pages "Start page" (automatic playlists and the fixed start page sections) and "List look" (row density with example rows, cover images on or off). Comments tab is on by default.

- README shortened to the highlights; features, layout, themes, keys and optional features moved to docs/FEATURES.md, playback measures to docs/PLAYBACK.md, build and project layout to docs/BUILD.md, pictures to docs/GALLERY.md. The "other projects" table was dropped. Contradictions about the updater and the default of the comments tab were removed.

- README restructured around features and differences; privacy, credits, terms and contact moved to docs/PROJECT_INFO.md, with the non-affiliation line and the contact kept in the README. A collapsible screenshot gallery was added.

- 1.0.4: the playlist a queue came from is saved with the queue; Remove from playlist for a queue selection; stored playlists open in the order YouTube returned last; toast crash fixed; crash screen follows the theme.

## SD-Karten für Downloads und Audiocache (unveröffentlicht)

- Einstellungen → Speicher bietet app-eigenen Wechselspeicher für Downloads und Audiocache an. Android kann dort auch einen USB-Datenträger melden; gewählt wird der erste eingehängte Wechseldatenträger.
- Downloads werden über die bestehende Migrationslogik verschoben; der Cacheort gilt für neue Dateien. Bei entfernter Karte bleibt der gespeicherte Pfad erhalten. Android löscht app-eigene Dateien bei der Deinstallation; für dauerhaft erhaltene Downloads kann weiterhin ein eigener Ordner über den Dateipicker gewählt werden.
- Der gerätespezifische Pfad wird von portablen Backups ausgeschlossen. Fehlt er nach einer Wiederherstellung, wird interner Speicher verwendet, bis wieder eine Karte gewählt wird.
- Prüfung: Debug-Build und beide ktlint-Prüfungen auch nach der Backup-Korrektur erfolgreich (8. Dezember 2026). Hardwareprüfung mit SD-Karte/USB, Entnahme und Wiederherstellung auf einem anderen Gerät steht aus.
- Release-Notiz für den nächsten versionCode: `fastlane/metadata/android/en-US/changelogs/160.txt`; Versionsnummer und versionCode sind unverändert.

## Lokale Playlistordner und manuelle Sortierung (unveröffentlicht)

- Bestehende Bibliothekssortierung „Manuell“ verwendet weiterhin gespeicherte Reihenfolge und Ziehen am Cover samt Verschiebeaktionen. Die Ordnerverwaltung erläutert diese Bedienung.
- Bibliothek → Alle/Playlists → Playlist folders: Ordner anlegen, umbenennen, nach Bestätigung löschen und Playlists mehreren Ordnern zuordnen. Das Löschen entfernt ausschließlich den Ordner.
- Ordnerinhalte können per Griff oder Auf/Ab-Aktion sortiert werden. Alle abspielen/Shuffle lädt die verfügbaren Playlists in eine gemeinsame Queue; offline werden heruntergeladene Titel aus der gespeicherten Zuordnung verwendet.
- Einstellungen sichern Ordnernamen, Referenzen und Reihenfolgen im vorhandenen Backup. Nicht verfügbare Playlistreferenzen bleiben erhalten. Unlesbare Ordnerdaten werden nicht durch eine leere Liste überschrieben.
- Bedienung und Grenzen: [playlist-folders.md](playlist-folders.md). Keine Versionsänderung.

Prüfung der Ordner: Debug-Build und beide ktlint-Prüfungen erfolgreich; 35 Settings-Migrationstests einschließlich Ordner-Backup bestanden. API-36-Emulator: Anlegen, Zuordnen zweier lokaler Testplaylists, Persistenz nach Neustart, Verschiebeaktion und Ziehgriff sowie Ordnerlöschen ohne Playlistverlust geprüft. Kombinierte Wiedergabe mit befüllten Playlists und Offline-Wiedergabe noch nicht manuell geprüft; Details in der Bedienungsdoku.

### Ordnerbedienung überarbeitet (unveröffentlicht)

- Eigener Ordnerabschnitt in Bibliothek → Alle/Playlists mit Symbol, Playlistanzahl und direktem Play/Shuffle pro Eintrag.
- Create folder öffnet nur einen Namensdialog. Ordneransicht und Verwaltungsmenü sind davon getrennt; die gewählte Ordner-ID und Verwaltungsmodi werden bei Konfigurationsänderungen erhalten.
- Sichtbar bleibt pro Playlist nur der Ziehgriff (lang drücken). Tippen öffnet Auf/Ab im Menü; beide Aktionen stehen auch für Barrierefreiheit bereit.
- Speicherung, Backup und Playlistreferenzen verwenden das bestehende Format weiter.

Prüfung der überarbeiteten Bedienung: Debug-Build und beide ktlint-Prüfungen erfolgreich. Auf API 36 mit Debug-App: separaten Anlegen-Dialog, Bibliothekseintrag samt Anzahl, Öffnen, Verwaltungsmenü und Umbenennen geprüft; dieselbe Ordneransicht blieb beim Wechsel von Quer- auf Hochformat geöffnet. Langdruck-Menü und Barrierefreiheitsaktionen mit befülltem Ordner noch nicht erneut manuell geprüft.

Abschluss: Ordnersymbol im finalen Debug-APK sichtbar geprüft, Testordner wieder entfernt, Emulatoranzeige auf 2560×1600/320 dpi zurückgesetzt. Direkte Ordnerwiedergabe mit befüllten Playlists bleibt ungeprüft.

## Prüfprotokoll der Playlistordner (aus der Bedienungsanleitung übernommen)

### Verification (8 December 2026)

The initial folder implementation passed Debug packaging and both ktlint checks. All 35 tests in the existing settings migration suite passed, including a new backup round trip preserving folder names, playlist order and references to unavailable playlists. No UI test suite was added.

Initial manual checks used only API 36 emulator-5554 with com.obscure.tune.debug, at 1024×600/240 dpi and 720×1280/320 dpi. A disposable folder and two empty local playlists were created; playlist assignment, persistence after APK replacement/restart, Move down and drag-handle reordering were observed. Deleting the folder preserved both playlists, which were then removed separately. The emulator display was restored to 2560×1600/320 dpi. These checks preceded the revised folder-entry and menu layout described above.

The revised layout also passed Debug packaging and both ktlint checks. On the same API 36 debug emulator, the separate creation dialog, visible library entry with zero-playlist count, folder opening, management menu and rename dialog were exercised. Changing from 1024×600/240 dpi to 720×1280/320 dpi kept the renamed folder open. The corrected folder icon was verified in the final APK; the temporary folder was deleted and the display restored to 2560×1600/320 dpi. The revised long-press handle menu and its accessibility actions have not yet been exercised with populated folders.

Combined playback/shuffle with populated remote playlists, offline folder playback, multiple-folder assignment and physical head-unit input remain unverified manually. Build and backup checks do not establish those runtime behaviors.

## Korrekturen an Ordner-Offlinewiedergabe und Leerzustand (unveröffentlicht)

- Ordner-Offlinewiedergabe löst die Bibliotheks-/YouTube-ID über findPlaylistEntity auf und liest die gespeicherte Mitgliedschaft mit deren interner Primärschlüssel-ID. Heruntergeladene Titel werden weiterhin über die bestehende Zuordnung geladen.
- Keine spielbaren Titel beziehungsweise keine heruntergeladenen Titel im Offlinefall ergeben eigene Meldungen. Die Queue wird in diesen Fällen nicht ersetzt.
- Die Bedienungsanleitung enthält nur Bedienung und Verhalten; das bisherige Prüfprotokoll steht hier.

Prüfung dieser Korrektur (8. Dezember 2026): Offline-Debug-Build sowie Android- und Shared-ktlint erfolgreich, XML und Diff geprüft. Die Abweichung zwischen Browse-ID und interner ID ist anhand des DAO und Playlist-Modells belegt; dieser konkrete Offline-Fall und die neuen Toasts wurden nicht erneut im Emulator ausgeführt. Keine neuen Tests hinzugefügt oder bestehenden Tests in diesem Korrekturschritt ausgeführt.

## Kürzere Ausgabeübergabe bei Stream-Erneuerung (1.0.6 Debug, unveröffentlicht)

- Nach dem protokollierten Wechsel von tokenlosem AAC auf tokenisiertes Opus wird der neue Player aktiviert, bevor der alte synchron freigegeben wird. Die bisherige Freigabedauer liegt damit nicht mehr zwischen Stummschalten und neuem Lautstärkebefehl.
- Ein Marker auf dem alten Wiedergabethread bestätigt Stummschalten und Abgabe des Audiofokus. Erst danach wird der neue Player übernommen. Erneute Gültigkeits- und Positionsprüfung schützt den Übergang während Pause, Seek oder überholter Vorbereitung.
- Bei fehlender Bestätigung oder verworfener Vorbereitung werden Lautstärke und Fokus der weiterhin aktuellen alten Ausgabe wiederhergestellt. Das Event-Log erfasst Bestätigungs-, Aktivierungs- und Freigabezeiten.
- Version bleibt 1.0.6, Code 161. Der erste Vergleichshörtest meldete weiterhin Aussetzer; die proaktive Stream-Erneuerung und SABR-Pufferregel werden nicht umgestellt.

Prüfung: finaler Offline-Debug-Build, Android-/Shared-ktlint und lintDebug erfolgreich; Lint meldet 44 Warnungen, einen Hinweis und keine Fehler. Neue 1.0.6-Debug-APK (Code 161) am 8. Dezember 2026 per WLAN auf Xiaomi 2210129SG installiert und Paketversion geprüft. Vergleichsaufzeichnung gestartet; hörbare Verbesserung und Pause-/Seek-Verhalten während der Umschaltung sind noch nicht bestätigt. Keine neuen Tests hinzugefügt oder Unit-Tests in diesem Änderungssatz ausgeführt.


## Ersatzquelle vor Übernahme auf HTTP-Ablehnung prüfen (1.0.6 Debug, unveröffentlicht)

Der Vergleich auf dem Xiaomi zeigte HTTP 403 schon während des Vorladens der WEB_REMIX-Ersatzquelle. Media3 meldete wegen vorhandener Samples trotzdem Bereitschaft; nach der Übernahme lief der Puffer leer und die Wiedergabe musste neu aufgebaut werden. Die Vorbereitung merkt nun HTTP 401/403/404/410 threadsicher und verwirft die Quelle beim Aufwärmen, vor der Übernahme und nochmals nach der Ausgabe-Bestätigung. Solange die Ersatzquelle im Hintergrund vorbereitet wird, bleibt der bisherige Player erhalten. Die Ablehnung eines tokenisierten Web-Streams wird schon beim HTTP-Abruf an WebPoTokenHealth gemeldet, damit der bestehende Rückfall auf VISIONOS beim nächsten Auflösungsversuch greifen kann.

Die vorherige Ausgabeänderung verkürzte im Geräteprotokoll den Abstand zwischen Stumm- und Lautschaltbefehl von ungefähr 158 auf 33 ms. Dies misst keine hörbare Stille. Der zweite gemeldete Aussetzer fiel in ein Zeitfenster mit erneutem Quellenwechsel ohne belegten neuen HTTP-403-Fehler; dessen Ursache bleibt offen. Der neue Fehlerfilter ist deshalb eine gezielte Korrektur des belegten Übernahmefehlers, kein Nachweis vollständig störungsfreier Wiedergabe. Der erneute Gerätehörtest steht aus.

Prüfung der HTTP-Korrektur: Offline-assembleDebug, Android-/Shared-ktlintCheck und lintDebug erfolgreich; 44 Lint-Warnungen, ein Hinweis, keine Fehler. Keine neuen Tests oder Unit-Test-Ausführung. APK weiterhin 1.0.6/161.

Device deployment: Debug 1.0.6/161 installed successfully on the authorised Xiaomi Wi-Fi target at 15:32 CET; package version confirmed and MainActivity launched. Comparison monitoring restarted for the user hearing test.


## WLAN-Sperre vom Audiothread lösen (1.0.6 Debug, unveröffentlicht)

Der folgende Hörtest bestätigte die Ablehnung der HTTP-403-Ersatzquelle, meldete aber weiter einen Aussetzer. Um 15:35:30 protokollierte der Audio-Wiedergabethread einen 554-ms-Binderaufruf an IWifiManager, unmittelbar gefolgt von AudioFlinger-/Media3-Unterläufen. Der Mediapuffer lag deutlich voraus. Das ist ein belegter blockierender Aufruf, aber noch kein vollständiger Nachweis für sämtliche zuvor gemeldeten Aussetzer.

Die Android-Player verwenden nun WAKE_MODE_LOCAL für Media3s CPU-Schutz. Eine gemeinsame PlaybackWifiLock hält den bisherigen WLAN-Schutz über Media3s WifiLockManager auf einem eigenen HandlerThread. Sie berücksichtigt alle vorbereiteten und aktiven Player mit playWhenReady in BUFFERING/READY, auch beim Aufwärmen und Crossfade. Abmelden eines einzelnen Players löst die Sperre nicht, wenn ein anderer sie noch benötigt. Beim Freigeben der Wiedergabe werden Listener entfernt und die abschließende Sperrenfreigabe auf dem Worker abgearbeitet, bevor dieser beendet wird. Neue Berechtigungen oder geänderte Nutzereinstellungen sind dafür nicht nötig.

Version bleibt 1.0.6/161. Hörprüfung von Pause/Wiederaufnahme, Quellenwechsel und Bildschirm-aus-Wiedergabe steht für diese Fassung aus. Der Text der kurz aufblinkenden Meldung ist weiterhin unbekannt. Keine neuen Tests hinzugefügt.

Verification/deployment (8 December): offline assembleDebug, Android/shared ktlintCheck and lintDebug passed (44 warnings, one hint, no lint errors). No unit tests run or added. Debug 1.0.6/161 installed successfully on the authorised Xiaomi at 15:41 CET and MainActivity launched (PID 11483). APK SHA-256: `71b16ef3aadfb2a8d0e38e7c9019dd6fad8f4a8bfe9217477a5f4486b010d7d2`. Hearing-test capture started in `/tmp/obscuretune-wifi-lock-monitor-_xh9ww_o/`, capped at 20 minutes. Runtime improvement, screen-off behavior and final lock cleanup still require device verification.


### Final Debug device comparison, 8 December 2026

The user reported no audible stutters and finished the test. Capture started at 15:42 CET in `/tmp/obscuretune-wifi-lock-monitor-_xh9ww_o/` and was stopped on that message. Neither app logcat nor captured AudioFlinger warnings contains an underrun. At 15:47:00.521 another prefetched replacement returns HTTP 403; preparation fails at .546 and the candidate is released without promotion. At 15:49:18.313 a 1005-ms IWifiManager transaction is recorded on TID 15633; reading `/proc/11483/task/15633/comm` confirms `ObscureTune:Wif`, the dedicated lock worker. No output underrun accompanies it. This supports both corrections for this observed device run, not a guarantee across devices or prolonged background operation. Pause/resume, screen-off duration and every transition were not individually confirmed by the user. No new tests added, no commit/push/publication performed.


Release artifact (8 December 2026): signed/minified assembleRelease completed successfully; final incremental confirmation is in `build/obscuretune-1.0.6-release-build.log`. APK package `com.obscure.tune`, version 1.0.6/code 161; APK v2 signature verifies and certificate SHA-256 matches 1.0.5 (`7c3e28c2a664d60578b8c14d8f73ce66ff876666e05d275a8f72ad16eded7a48`). Local artifacts: `/home/anib/ahu-release/ObscureTune-1.0.6.apk` and `.apk.sha256`; APK SHA-256 `6b8e3f36e20bf21a7b4baf1d62c4532b82cd4bee133e1b9960327459e30e8c5d`. The previous prepared 1.0.6 APK was preserved under `~/ahu-release/previous-builds/`. Release APK has not been installed or hearing-tested; the successful hearing run used Debug. No commit, git push or publication.

## Manueller Bibliotheks- und Playlist-Abgleich (unveröffentlicht)

- Der Aktualisieren-Button der Bibliothek fordert zuerst die Kontobibliothek an. Erst nach einem vollständigen Listenabgleich synchronisiert ein separater Lauf im Anwendungs-Scope die Titel jeder dort aufgeführten Remote-Playlist. Gleiche Titelanzahlen werden nicht als Beleg für gleichen Inhalt gewertet. Lokale und automatisch erzeugte Playlists werden ausgelassen. Ein erneuter manueller Lauf bricht den alten Inhaltslauf ab; Kontowechsel oder ein neuerer Listenlauf stoppen den veralteten Lauf vor der nächsten Playlist.
- Automatische Aktualisierungen beim Start und nach Netz-/Kontowechsel aktualisieren nur die Bibliotheksliste. Die bisherige automatische Reparatur unvollständiger Playlist-Mitgliedschaften bei vorhandenen Downloads wurde dafür aus diesem Pfad entfernt.
- Nach erfolgreichem „Remove from playlist“ werden die zuvor identifizierten Queue-Einträge aus derselben noch aktuellen Playlist-Queue entfernt. Die Auswahl nutzt die Eintragskennung und, wo vorhanden, die Playlist-Vorkommenskennung. Eine gescheiterte Remote-Entfernung verändert die Queue nicht.
- „Sync playlist“ steht im Overflow-Menü einer Remote-Playlist nun in der primären Aktionszeile rechts neben Shuffle.

Die ausstehenden Geräteprüfungen sind: eine Remote-Playlist bei unveränderter Titelanzahl extern bearbeiten und manuell aktualisieren; im Player einen doppelten Titel entfernen und die Queue prüfen; automatischen Startabgleich ohne Inhaltssync beobachten. Es wurden keine neuen Tests hinzugefügt.

A16-Emulatorprüfung (9. Dezember 2026): `obscure_a16` (API 36.1, 2560×1600/320 dpi) gestartet; aktuelle Debug 1.0.6/161 per `adb -s emulator-5554 install -r` installiert. Bibliothek und Playlist-Tab geöffnet, manuellen Aktualisieren-Button betätigt. Der Listenabgleich meldete im Log `Refresh complete=true music=0 musicComplete=true podcastsOk=true episodesOk=true`; kein App-Absturz beobachtet. In den YouTube-Music-Einstellungen steht `Sign in`: Im Emulator ist kein Konto angemeldet und die Bibliothek enthält nur automatische Playlists. Die zweite Phase mit Remote-Playlist-Inhalten, „Remove from playlist“ gegen YouTube und die sichtbare Platzierung von „Sync playlist“ für eine Remote-Playlist konnten damit nicht funktional geprüft werden. Der Emulator bleibt für einen späteren Kontotest gestartet. Der erste Start aus dem gespeicherten Emulatorzustand zeigte kurz eine System-UI-ANR; nach Neustart ohne Snapshot startete die App normal.

A16-Kontotest (9. Dezember 2026): Nach Anmeldung durch den Nutzer meldete der manuelle Listenabgleich `Refresh complete=true music=395 musicComplete=true podcastsOk=true episodesOk=true`. Danach lagen die `lastUpdateTime`-Werte aller 34 gespeicherten Remote-Playlists innerhalb des Testzeitfensters; dies belegt den Inhaltslauf auf diesem Konto. „Sync playlist“ war rechts neben Shuffle sichtbar. In einer eigens angelegten YouTube-Test-Playlist mit zwei Titeln erschien „Remove from playlist“ für den zweiten Queue-Eintrag. Nach erfolgreicher Entfernung zeigte die Playlist einen Titel, und der entfernte Titel war nicht mehr in der Queue. Die Test-Playlist wurde gelöscht; nach erneutem Bibliotheksabgleich blieb ihre lokale Datenbankzeile weg. Nicht geprüft: extern geänderter Inhalt bei gleicher Titelanzahl, doppelte Titel in einer Playlist und automatischer Startabgleich ohne Inhaltssync.

Finaler lokaler 1.0.6-Build (9. Dezember 2026): `:shared:ktlintCheck`, `:androidApp:ktlintCheck`, `:androidApp:lintDebug`, `:androidApp:testDebugUnitTest` und `:shared:testAndroidHostTest` erfolgreich; Lint meldete 44 Warnungen, einen Hinweis und keine Fehler. Signiertes `:androidApp:assembleRelease` erfolgreich (Code 161, `com.obscure.tune`); APK-v2-Signatur gültig und Zertifikat identisch mit 1.0.5. Das frühere lokale 1.0.6-APK liegt unter `~/ahu-release/previous-builds/`; neuer Build und Prüfsumme liegen unter `~/ahu-release/ObscureTune-1.0.6.apk` und `.apk.sha256`. SHA-256: `395130458fc85aa1d3cddedc48ba8851b6ae5baedd8210fe23143896287b3210`. Der neue Release-Build wurde nicht auf einem Gerät installiert; der Kontotest verwendete Debug.

- 1.0.7: Discord access and refresh tokens (and the device ids of the Discord login) are left out of backup exports and are no longer replaced when a backup is restored; older backups that still contain them do not restore them. Privacy statement, PROJECT_INFO and README state that Discord uses OAuth with a limited presence permission (scope `openid sdk.social_layer_presence`, PKCE, no WebView). The Discord application ID and the redirect scheme `metrolist-auth` are still those of Metrolist and should be replaced by an own Discord application.

- Carbon polish: a contrast test for every flat theme (secondary text and text on the accent of FakeDonald's, GameBoy, Gruvbox light, Tokyo Night light and Pink Bow were adjusted to reach 4.5:1); the seek bar is an adjustable control for screen readers; the queue search shows the number of results and an empty state; list titles are regular weight (Settings → Display → Bold titles in lists restores semi-bold); settings headings are neutral in the flat themes; switches show On/Off; Restore defaults uses the flat button shape.

- 1.0.7, from Metrolist 14.1.0 (cherry-picked, 16 commits): focus loss and app-op check (`c99842d29`, `7a40f7e98`), resume on Bluetooth connect (`4d9adbe9a`), paused notification keeps queue (`d9fecc255`), offload watchdog (`0d4380646`), muted buffered playback (`ba1e8e681`), Previous offline (`c707f17ed`), library playlists loader (`f00d67b9a`), keep playback when removing another entry (`221b68997`), SABR retry limits (`1399b8370`), watch controls (`eb54dd7b5`), sleep timer (`041e35cfe`), wake locks while casting (`4d95bafd9`), full storage (`520291691`, `3c1792fea`), download timeout error (`63f8940e4`), saved cached songs as downloads (`6d645c477`) and "Cache whole song while playing" (`b55dba3a2`, without the slider part; off by default). Not taken: system equalizer across track changes (`c6c844753`, conflicts with the HyperOS audio session handling), persisted queue on transient empty state (`db10fc94c`) and highlight of duplicate rows (`c908fba2e`), both in conflict with changes of this fork; `a7b51c7c8` is already contained.

- 1.1.0, full change list (the store changelog `163.txt` keeps the 500-character short form):

```
Comments
• Replies; creator hearts and your likes are marked.
• Write comments switch (Display, Player): like, reply and post while signed in. Off by default.
• A liked comment shows a filled, bold arrow.
• Compact tab with profile pictures, thread lines, sort order (top or newest) and comment box.
• Comments switch moved from Legacy features to Display, Player.
• Comment box takes focus and opens the keyboard when the bar opens; flat field with the height of the queue search line.
• With Write comments off or signed out, the bar says why there is no comment box.

Player
• Maximize button on every pane tab hides title and buttons.
• Codecs panel grouped; low buffer or no network in red.

Playback
• Waits for the connection after a long outage.
• Keeps trying other stream profiles instead of stopping.
• Token provider stays ready six minutes after playback stops.
• A refused stream link is retried once over IPv4; a network where that helps stays on IPv4.
• Several selected songs: add to or remove from the library in one step.

Themes
• Ten new: Dark Magic Light, Remedy Bright, Amethyst Light, Snazzy Light, Tokyo Night Light Frameless, Midnight Synth, Vue High Contrast, JellyFish, Night Owl, Ayu Dark.
• Picker starts with Mutagen Ooze, Carbon, Midnight Synth, Amethyst Light, Dark Magic Light, JellyFish, Vue High Contrast, MS-DOS, Pink Bow, GameBoy, E-Ink.
• Colour chooser (field and hue bar) for theme colours.

Carbon theme
• Queue: accent edge on the current track, different fill for selected tracks.
• Compact menus; all actions fit on tablets.
• One flat look and header for all song and playlist menus; play button in the queue menu.
• Removals first, rare entries (Details, Refetch, Share) last, thin lines between groups.
• Dislike with library actions, Download in its own group, Block artist at the end.
• Flat settings lists that follow the list density.
• Help texts and main list subtitles behind an info button; On/Off labels gone.

Settings
• Legacy features is now Optional features.
• Download, Wi-Fi and network options moved to Data.
• Display layout options split into Layout, Lists and Home.
• Devtools always below About; logo tap and Developer tools switch gone.
• About: square GitHub and website icon buttons in the logo card; text no longer claims there is no update check.
• First-run setup: new Theme page to pick the theme and its light variant.

App icon
• New app, store and info logo and TV banner: a violet octagon with a mint play symbol.

Listen Together, casting, integrations
• Listen Together: hosts publish the room first, no idle connection, guests see mute state.
• Device Connect ignores stale transfer-back sessions.
• DLNA gets artist, album and artwork; casting checks byte ranges.
• Discord presence stays visible, reconnects, explains its setting; text cut by UTF-8 bytes.

Fixes and internals
• Leaving music recognition stops the service; a denied tile refresh no longer breaks it.
• Parallel backup imports no longer interfere.
• Lyrics editor limits undo history and autosaves off the main thread.
• Build cleanups: Lyprio and debug flag per variant, Navigation3 patch check.
```

- 1.1.1: fixes a crash (`NetworkOnMainThreadException`) in the IPv4 retry of 1.1.0. After a refused stream link the failure handler, which runs on the main thread, closed the pooled connections, and closing a TLS socket writes to the network. The pool is now cleared on a background thread (`SharedHttp.kt`). Closing is slightly delayed, so an old connection could still be reused for a moment; a crash is no longer possible.
- 1.1.2: music effects (compressor, warmth, lo-fi, reverb, limiter), a bottom player button row that can be hidden and an optional second row, colours from the cover for the flat themes, reorderable and hideable player tabs, sleep timer by track count, merge into playlist, play over other audio, hide status and navigation bar, volume and mute keys for steering-wheel buttons, info-icon help texts with hidden square sliders, grouped Playback settings, title and artist inside the seek bar (option), Lite mode renamed Performance mode. Auto playlists are off by default, so users who never switched them lose them from the library until they turn them on again. Checked on the API 36 emulator: effects, settings pages, player rows, seek bar title, release APK install over the previous release. Not checked: phone layout, real head unit, sound and CPU of the effects on weak hardware.

## Ein Player, auch auf Android TV

- Der ursprüngliche Metrolist-Player ist entfernt. Er war zuletzt nur noch auf Android TV mit dem Layout-Profil „Standard“ erreichbar. Vollbild-Player und rechte Spalte sind derselbe `AhuPlayerPane`.
- Android TV nutzt immer das Großbild-Layout (`Ahu.television`); die Auswahl „Layout profile“ wird dort nicht angeboten.
- Mit dem alten Player sind die Einstellungen entfernt, die nur er gelesen hat (u. a. Wischen über das Cover, Lyrics auf dem Player, Untertitelgröße, Progressive seek). Die Seite „Artwork“ ist auf Android ausgeblendet, die Künstlerbild-Schalter stehen unter Inhalt.
- Offen: Der Ladecode für animierte Cover im `PlayerViewModel` läuft nicht mehr, ist aber noch vorhanden.

## Flache Playlist- und Albumseite, flache Seitenleiste

- Playlist- und Albumseite haben in den flachen Themes kein großes Cover und keinen Info-Kasten mehr (ersetzt „Cover klein links im Kopf“). Oben liegt eine gefüllte Leiste mit dem Namen, darunter Autor, Anzahl und Dauer, Beschreibung, eine Zellenreihe (Play, Shuffle, Favorit, Bearbeiten) und die Liste mit Trennlinien statt Kacheln.
- Die seitliche Navigationsleiste nutzt statt der Material-Pille dieselbe Form wie die untere Leiste: gefüllte Zelle mit Akzentlinie.

## TV-Fernbedienung: Fokusring und Fokussprünge

- Material-Komponenten ignorieren `LocalIndication`; sie bekommen den zweifarbigen Innenring über `LocalRippleConfiguration`. Auf TV entfällt die Mindest-Touchfläche, damit dieser Ring und `focusOutline` deckungsgleich liegen.
- Die Listen auf Album-, Playlist- und Auto-Playlist-Seite beginnen unter der Titelleiste, sonst findet das Steuerkreuz die Zeilen nicht und der Fokus verschwindet hinter der Leiste.
- `focusRestorer()` ersetzt `onExit` am selben Fokusziel; die Ausstiegsregel des Inhaltsbereichs hat deshalb eine eigene Fokusgruppe.
- 1.1.3: Midnight Synth with a green accent is the default theme; the old player is removed and Android TV uses the three-pane layout; flat playlist and album pages; wide-screen column widths; queue search from the queue header; floating navigation and top bars and the Player style page removed; playback recovery for slow connections, audio offload and half-cached songs; backup restore accepts other versions and no longer lets a backup redirect AI keys or the update installer; D-pad focus, search field, library sort button and mini player spacing fixed. Checked on the API 36 emulators: Android TV (setup, playback, search, library; the TV build before the version bump), phone layout (playlist page, mini player) and release APK install over 1.1.2. Not checked: real TV or head unit, tablets.
