# Task for Codex: technical consolidation of Metrolist AHU

> Historical work order from an earlier round (before the rename to ObscureTune). It is kept for the record and is not part of the normal onboarding. For current guidance read [AHU_FORK.md](AHU_FORK.md) and the README.

## Goal
Make the existing fork cleaner, safer and verifiable. **No new features, no UI redesign.**
Behaviour visible to the user must stay identical unless a bug is fixed (then note it).

## Context
- Metrolist AHU: independent Metrolist fork, Android, Compose Multiplatform (`shared` = commonMain UI/logic, `androidApp` = host).
- Flat IBM-Carbon-like, information-dense, three-pane landscape layout (tablet/head unit/phone). Runtime profile `Ahu`.
- Read first: `docs/AHU_FORK.md` (change log of every fork decision). Append a section there for everything you change.
- Rule: `commonMain` stays platform-free. Platform access goes through host interfaces (`AhuHostAudio`, `AhuKeyHost`, ...) implemented in `androidApp/.../ui/ahu/`.

## Build and checks (must be green before every commit)
```
export KEYSTORE_PATH=<path-to-test-keystore> KEYSTORE_PASSWORD=<password> KEY_ALIAS=<alias> KEY_PASSWORD=<password>
./gradlew -Dorg.gradle.jvmargs="-Xmx8g -XX:MaxMetaspaceSize=1g -XX:+UseParallelGC -Dfile.encoding=UTF-8" \
  :shared:ktlintFormat :androidApp:ktlintFormat :shared:ktlintCheck :androidApp:ktlintCheck \
  :androidApp:assembleDebug :androidApp:assembleRelease -q
```
- Takes more than 2 minutes: run in background. **Check the exit code**; on failure the installed APK is stale.
- ktlint is strict (import order, block bodies for multiline composables, max line length 140).
- Emulator `emulator-5554` (1280x720), package `com.obscure.tune.debug`. Smoke test after each work package: start app, open Library, open a playlist, play a track, open player + song actions sheet, open Settings (Car, Display), press W/A/S/D and E/Q.

## Rules from CLAUDE.md that apply
Read `CLAUDE.md` first. Key points: one task per change, check `git status` and preserve existing work, no rejected features, no hardcoded locale defaults, preference keys only in `PreferenceKeys.kt`, no test by default, no version bump.

## Work packages (in this order, one change set each)
Do **not** commit or push without explicit approval from the human. Leave the working tree per package and report; if approved, use Conventional Commits (`refactor(ahu): ...`).

### 1. Dead code and leftovers
- Remove desktop/`jvmSharedMain` leftovers that no target compiles. Verify by deleting, building, and checking nothing references them.
- Remove unused strings from the base `values/strings.xml` only. **Never add, remove or rename keys in `values-*/strings.xml`** (Weblate owns them). Also remove unused resources and imports. Do not remove settings keys that existing users may have stored without a migration note.
- Remove remaining references to the original project in user-visible text (onboarding, about, links). The onboarding welcome/privacy texts are already fixed; check the rest.

### 2. Settings and key handling
- `AhuControls.kt`, `AhuControlsSettings.kt`, `AhuKeyDispatch.kt`, `AhuKeyActions.kt`: review for duplicated logic between keyboard and steering-wheel handling, and between the action model and `PlayerViewModel`.
- Review `AhuKeyBindings` parsing/serialisation by reading: format `keyCode:ACTION;...`, empty string = defaults, `none` = nothing bound, duplicate key codes, unknown action names, corrupt input must not crash. Fix defects. Follow the Tests section of `CLAUDE.md`: add no tests unless they fall in its allowed list (this does not).
- Make sure text input is never swallowed (printing keys and space go to the focused view first).
- The capture dialog cannot bind Back. Document this or fix it without breaking dialog dismissal.

### 3. Library cache and sync state
- `PlaylistSyncState` (CACHED, SYNCING, SYNCED, FAILED) is used for playlists and Library. Unify the mapping so both screens use one function instead of per-screen logic (`LibraryScreen.kt`, `LibraryViewModel.kt`, playlist code).
- `YouTubeRepository.getPlaylistPageData`: the 8 s network timeout with local fallback (`SLOW_NETWORK_LOCAL_FALLBACK_MS`) is untested. Review it by reading and report what remains unverified; add no test (not in the `CLAUDE.md` allowed list).
- Check that offline mode really blocks all network paths, including `DefaultHttpDataSource` (known gap).

### 4. Player consistency
- Verify gapless/crossfade (`crossfadeGapless`) by reading the code path and, if possible, a short measured test. Report findings, change only on proven bugs.
- Tunneled playback is a known open issue: do not enable it; document the current state.
- Check the configurable bottom row (`AhuPlayerCells`) for unhandled enum values and empty/corrupt stored values.

### 5. Layout and focus
- Focus outline is weak on tabs and in the left pane. Make focus clearly visible for keyboard use, using the existing Carbon tokens only.
- The three-pane left pane has no search field. Report it, do not add it.

### 6. Localisation
- New strings exist in English only, which is correct per `CLAUDE.md` (Weblate translates; runtime falls back to base). Do not touch `values-*`. Check only that no hardcoded user-facing Kotlin text and no inline fully qualified class names exist in the AHU files.

## Constraints
- Small, reviewable diffs. Any PR body needs an `AI usage:` line naming the exact model(s) used.
- Do not change signing, application id, versioning, or dependencies unless a package above requires it. If it does, say why.
- Do not touch upstream-derived code beyond what is needed. Keep diffs minimal and mechanical.
- Never claim something was tested unless you ran it. Unrun checks go into the report as "not verified".

## Report format (at the end)
For each work package: what changed, files touched, build exit code, smoke test result, and a list of **not verified** and **left open** items.
