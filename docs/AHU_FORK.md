# Metrolist AHU (Android Head Unit) Fork

Eigenständiger Fork von Metrolist für Android-Tablets/Head Units (8–14 Zoll, u. a. 1280×720, 1920×720, 1024×600). Nur Touch. Gestaltung nach `../docs/TUI_HANDBUCH_MUTAGEN_OOZE.md` (Prinzipien, nicht TUI-Spezifika).

## Git / Upstream

- Remote `upstream` = mostafaalagamy/Metrolist. Branch `main` bleibt unverändert Upstream-Spiegel, Arbeit auf `ahu/main`.
- Updates: `git fetch upstream && git merge upstream/main` (rerere aktiv). Insbesondere YouTube-/InnerTube-Code (`shared/.../api`, `youtube`, innertubex) wird nie lokal verändert.
- Regel für Konfliktarmut: AHU-UI als **neue Dateien/Pakete** (`.../ui/ahu/`) und über **einen Schalter** einhängen; bestehende Upstream-Dateien nur an wenigen Einstiegsstellen minimal ändern. Desktop/iOS-Module bleiben im Baum, werden nur aus `settings.gradle.kts` ausgenommen.

## Layoutsysteme

Entscheidung nach **verfügbarer Fensterbreite** (dp), nicht nach Gerät. Split-Screen ändert die Fenstergröße zur Laufzeit.

| System | Bedingung | Aufbau |
|---|---|---|
| THREE-PANE | Breite ≥ 900 dp, Titel läuft | links Tab-Inhalt (40 %), Mitte Warteschlange, rechts Player (zusammen 60 %). Mini-Player und Player-Sheet entfallen. Tabs Home/Search/Library im Header. |
| WIDE | breit, nichts läuft | Tabs im Header, einspaltige Liste über die volle Breite. |
| COMPACT | schmale Fenster (Split-Screen) | eine Spalte, untere Navigationsleiste, Player als Sheet. Upstream-Logik unverändert. |

Konstanten: `AHU_THREE_PANE_MIN_WIDTH_DP`, `AHU_PANES_WIDTH_FRACTION` in `androidApp/.../ui/ahu/AhuPanes.kt`.

Bekannte Einschränkungen: Nach einem Kaltstart ist die mittlere Spalte leer (mit Hinweistext), bis ein Titel gespielt wird (Upstream stellt die Queue erst beim Abspielen wieder her). Die Schwelle von 900 dp ist auf einer echten Head Unit noch ungeprüft (`adb shell wm size` / `wm density`).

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
