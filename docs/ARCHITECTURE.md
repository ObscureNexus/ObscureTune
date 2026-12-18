# ObscureTune architecture and maintenance baseline

This document records the current Android application structure and a cautious direction for maintenance work. It describes the repository at the time of writing; it does not prescribe a broad rewrite. Update the relevant sections when a change moves ownership or changes a data flow.

## Runtime map

```text
Android Activity / Application
  ├─ Compose UI in androidApp and shared
  │    └─ ViewModels and shared UI state
  ├─ Android services and platform adapters
  │    ├─ Media3 / ExoPlayer and MediaSession
  │    ├─ notifications, widgets, Android Auto, file access
  │    └─ Android networking and storage implementations
  └─ shared application code
       ├─ YouTube Music API, parsing and repositories
       ├─ Room database, settings, backup formats and models
       ├─ playback coordination and optional integrations
       └─ feature UI and common Compose resources
```

The Gradle build has four active projects: `androidApp`, `shared`, `listenTogetherProto` and `opusDecoder`. `shared` is a Kotlin Multiplatform module, but the product target is Android. Its `commonMain` is not automatically platform-neutral in the architectural sense: inspect actual callers and source-set dependencies before moving code. `jvmSharedMain` is compiled into the Android app for JVM networking and related code; its name alone does not make it an obsolete desktop remnant.

The tree contains both `shared/src/commonMain/.../ui/ahu` and `androidApp/src/main/.../ui/ahu`. The former hosts shared UI/state integration; the latter contains Android host integration. Preserve this distinction when changing UI or platform behavior.

## Main ownership areas

| Area | Current home | Boundary to preserve |
|---|---|---|
| Android lifecycle and OS integration | `androidApp/...` | Keep framework services, MediaSession, notifications, widgets, file pickers and Android-only APIs behind Android code. |
| Shared Compose UI and screen state | `shared/.../ui`, `shared/.../viewmodels` | Screens should render state and dispatch user intent; avoid moving Android framework types into common code. |
| YouTube Music requests and parsing | `shared/.../api`, `shared/.../youtube` | Keep request transport, response parsing, session/account identity and app-facing results distinguishable. |
| Persistence | `shared/.../db`, `settings`, `backup`; Android storage adapters | Treat schemas, enum encodings, preference keys, backup formats and migration behavior as compatibility contracts. |
| Playback | `shared/.../playback`, Android `.../playback` | Shared policy/co-ordination and Android player/service lifetime are different responsibilities; document the owner of mutable playback state before extracting code. |
| Optional integrations | feature packages in both modules | Each integration should have a clear enable/disable lifecycle and explicit network/data ownership. Do not assume a hidden UI entry point stops background work. |

### Playback ownership snapshot

The current Android ownership split is already partway through extraction:

- `ExoPlaybackPlayer` owns the concrete Media3 player instances, the shared `MusicQueue`, playback state flows, media-source preparation, preloaded next-player state, stream failure/recovery and output/focus handling.
- `MusicService` owns the Android `MediaLibraryService` and `MediaSession` lifetime, foreground-service demand, Android Auto/controller entry points, and coordination among local playback, cast, Device Connect, Listen Together, persistence, scrobbling and widgets.
- Existing service delegates include `AndroidQueueCoordinator`, `AndroidQueueTransitions`, `AndroidVideoModeController`, `PlaybackPersistenceWriter`/`PlaybackPersistenceLifecycle`, and `RoomForegroundOwner`. Keep their contracts in view before choosing another extraction.
- The preloaded-player lifecycle is split across `AndroidQueueTransitions` and `ExoPlaybackPlayer`: the former owns trigger collection, the preload coroutine, invalidation, expected current instance and commit token; the latter owns the ExoPlayer/source, playback reporter, player listener, generation, held/started/failed state, progress job and cleanup. The queue coordinator separately owns the queue session and EOF advancement.

#### Preload and next-track transition map

1. `AndroidQueueTransitions.observe()` combines current position/index/queue/repeat state with preload invalidation, sleep-timer state and active preload validity. A trigger waits for any crossfade to finish, settles, then schedules a preload.
2. `scheduleNextTrackPreload()` rejects guest/follower playback and stale queue/session/current-instance targets. It resolves a video/audio counterpart or cached resource, fetches the resource if needed, skips preloading podcast episodes with a saved resume position, then calls `ExoPlaybackPlayer.prepareNextTrack()`.
3. `prepareNextTrack()` selects one of two playback shapes. Eligible paused audio preload appends a source to the current ExoPlayer playlist for gapless/same-album handling. Other cases allocate a muted secondary ExoPlayer with its own audio session, source producers, reporter and listener. It returns a generation-scoped token only after the target is prepared.
4. Crossfade starts and renders through `AndroidQueueTransitions`; at completion it asks the player to commit. At EOF, `AndroidQueueCoordinator.tryStartPreloadedNextAtEof()` delegates to the same transition owner when repeat/remote-playback conditions permit.
5. `swapToPreloaded()` validates the token, resource identity, expected current playback instance/video ID, queue-entry key, failure state and candidate player state. It then transfers the active player/source/reporter/listener ownership, commits the queue advance and publishes the new playback instance/song.
6. Queue/session changes, video/crossfade mode changes, sleep timer, remote playback, stale requests and errors can cancel the preload. `AndroidQueueTransitions.cancelNextTrackPreload()` cancels the resolving job and invalidates its token; `ExoPlaybackPlayer.cancelNextInternal()` increments its generation, detaches listeners, closes sources and retires the reporter. If the appended playlist item was already playing, the player restores the current item and position.

The protocol is not a safe helper-only extraction seam: the trigger token and cancellation job live in `AndroidQueueTransitions`, while player/source/resource ownership and rollback live in `ExoPlaybackPlayer`; queue/session validity and EOF policy live in `AndroidQueueCoordinator` and `MusicService`. Moving just one group would leave commit/rollback invariants split. A future extraction should either keep this ownership split explicit or move the complete preload lifecycle behind one owner with a narrow queue/resource interface, then verify gapless, crossfade, pause/resume, queue edits, EOF, mode changes, failure and service teardown on Android. No such extraction was made in this audit.

#### Service, command and recovery ownership

- `MusicService.onCreate()` constructs `ExoPlaybackPlayer`, then wires `AndroidQueueCoordinator`, `AndroidQueueTransitions`, `AndroidVideoModeController`, `MediaSessionPlayer`, `AndroidDeviceConnectPlayback`, persistence, cache, history and integration observers. Its `serviceScope` owns the observers and service work; the player has its own main-dispatcher scope.
- UI and media-session queue commands become player queue requests. A `collectLatest` observer invokes `playQueueRequest()` and always finishes the request transition in `finally`. The service invalidates old crossfade/preload work, resolves podcast resume position and playback resource, then routes to Cast or local playback. Before committing asynchronous work it checks queue session, request identity, current song and requested video mode, so a late resolution cannot replace newer intent.
- Android Auto and verified media controllers enter through `MediaSessionPlayer` and `AutomotiveMediaLibrary`. Device Connect uses the separate `AndroidDeviceConnectPlayback` bridge. Cast owns a remote route in `MusicService`; remote/follower and Listen Together guest states block local queue transitions where required. Android Auto disconnect cancels pending automotive requests and pauses local playback to prevent a delayed focus recovery from resuming on the phone speaker.
- Stream failures arrive as transition-ID-scoped recovery requests. The service rejects stale song/instance failures, cancels preload and crossfade, handles fresh-audio-session replacement separately, then applies the retry budget and profile exclusions. A nonrecoverable failure either advances under the bounded auto-skip policy or publishes a terminal MediaSession error. Network reconnect invalidation and tokenless resource renewal are separate observers with current-instance/request guards.
- Service lifetime observes requested local playback, loading, Cast, connected Device Connect peers and Listen Together demand. A saved queue alone does not require the service. Task removal checkpoints playback; shutdown flushes playback, podcast progress and history before releasing remote routes, scopes, MediaSession and ExoPlayer.

The service remains a coordinator by design, but its boundaries now have named owners for queue policy, next-track transitions, video mode, persistence and remote playback. A new extraction should start with one event source and one teardown boundary; moving a callback handler alone risks breaking request invalidation or MediaSession state. Source review confirms these paths are coupled, but does not establish interruption behavior on hardware. Still-unrun manual checks include headset/focus changes, Android Auto connect/disconnect, Cast handoff, Device Connect follower transitions, app task removal during buffering, and recovery after network loss.

The static pass does not establish a behavior-preserving extraction small enough to start immediately. A useful next code review should trace one concrete player transition end to end (request → preload → retarget/cancel → commit or recovery) and identify the existing checks and manual playback steps for that exact path. Do not split either file by line count or move a helper without moving its state owner and cancellation lifetime.

### YouTube operation ownership snapshot

`YouTubeRepository` remains the public facade and still owns account/session handling, library and upload flows, playlist/album operations, radio, comments, votes and stream information. Several boundaries already exist beside it: browse, search, history, playlist edits/membership and playback tracking operations, plus dedicated response parser objects. Its current size is 2,850 lines.

The first v1.0.4 code slice moves podcast detail paging, the session-keyed first-page cache, latest-episode lookup, complete detail loading and save/unsave cache invalidation into `YouTubePodcastOperations`. The repository keeps its public method signatures and delegates to that class. `YouTubePodcastParser` remains responsible for response-to-model parsing and continuation mapping. The caller inventory reaches `PodcastScreen`, `PodcastSearchActions`, `PodcastLibrary` and `MediaMenuData`; library podcast and saved-episode listing remain in the facade because they reuse generic browse and playlist methods. Existing tests cover URL parsing, episode classification and new-episode parsing, but there is no fixture test for `YouTubePodcastParser` continuation paging or the operations cache/save lifecycle.

This operation refactor compiles and packages successfully, but no dedicated fixture test for the podcast detail paging/parser path was found in the initial search, and no authenticated YouTube/device run was performed. Treat those behaviors as **not run**, not as verified by the build. Further API extraction should start only after choosing an operation with fixture coverage or separately approving the required test work.

## High-coupling files to approach carefully

Several files combine many related behaviors and are expensive change points:

| File | Approximate size in this checkout | First useful investigation |
|---|---:|---|
| `androidApp/src/main/kotlin/com/metrolist/android/playback/ExoPlaybackPlayer.kt` | 4,300 lines | Map player instances, preparation/recovery transitions, queue ownership and listener callbacks. |
| `androidApp/src/main/kotlin/com/metrolist/android/playback/MusicService.kt` | 3,900 lines | Map service lifetime, MediaSession callbacks, foreground state and integration-driven service demand. |
| `androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt` | 3,100 lines | Map root composition, navigation and platform/content providers before extracting UI composition. |
| `shared/src/commonMain/kotlin/com/metrolist/shared/api/YouTubeRepository.kt` | 2,850 lines | Inventory remaining operations and callers; distinguish parsing, transport and app-level policy. |

Line count is a signal for inspection, not proof that a file should be split. Extract only a responsibility with a clear owner, lifecycle and narrow interface. Move related mutable state with its operations; avoid creating pass-through classes that only relocate methods.

## Data flows to keep explicit

- **Browse:** screen intent → ViewModel → repository/API or local database → parsed/model result → UI state.
- **Playback:** UI or system media command → shared playback coordination / Android service → Media3 player and session → playback state and system metadata.
- **Download/cache:** user request → Android download/cache manager → file and database state → player/cache availability.
- **Account changes:** authentication/session update → account-scoped requests and caches. Late responses must not publish into a newer account session.
- **Optional integration:** explicit setting → visible entry point and worker/service lifecycle → external request or local data. Disabling must stop new work and cancel work where the implementation supports cancellation.
- **Backup/restore:** user-selected document location → staged backup → format/schema validation → confirmation → database/settings restore. Preserve recovery behavior and never silently restore a newer shared copy.

When changing one of these paths, document the state owner, cancellation/lifetime behavior, persistence effects and the observable result. A diagram should reflect actual call sites, not just package names.

## Maintenance direction

1. **Map before moving.** Trace callers, state ownership, source-set dependencies and registration/DI for the target behavior. Record confirmed facts separately from intended boundaries.
2. **Keep changes behavior-preserving.** Refactor one responsibility at a time; do not combine cleanup with new behavior, dependency updates or unrelated formatting.
3. **Preserve user data contracts.** Database migrations, enum ordinals, preference keys, backup formats and downloaded-file layouts require explicit compatibility review.
   Settings removed from the current UI may still exist in users' stores or be read by older versions. For example, the comments setting and the former selected accent colour have migration/history implications. Trace their migration and compatibility handling before removing keys or conversion code.
4. **Separate integration lifecycles.** Optional integrations should expose the smallest operations needed by callers and make enabled state, cancellation and data sent explicit.
5. **Retain Android platform boundaries.** The app currently targets Android only, but common/JVM source sets still participate in its build. Remove code only after checking Gradle targets, reflection/DI registrations, migration needs and callers.
6. **Keep upstream merges practical.** Prefer focused extractions and fork-local adapters. Avoid renaming or rearranging large upstream-owned areas without a concrete maintenance gain.

## Verification map

The repository's detailed commands and device checklist are in [checks.md](checks.md). The following contracts deserve attention when relevant:

| Change area | Automated evidence already present | Additional review needed |
|---|---|---|
| Room migrations and backup/restore | `shared/src/androidHostTest/.../AndroidDatabaseMigrationTest.kt` opens exported schemas; `shared/src/commonTest/.../LegacySettingsMigrationTest.kt` covers legacy settings/portable enum encodings; `BackupFormatTest.kt` covers format/version/path validation; Android tests cover database snapshots, pending restore, concurrent export and staged-file cleanup. | This preparation did not run them. Confirm oldest supported schema, interrupted restore and real document-provider behavior when those paths change. The portable INT validator does not semantically check enum ranges. |
| YouTube response parsing | Recorded/reduced parser fixtures under `shared/src/commonTest` | Check malformed, missing and newly nested response fields; opt-in live probes are not a substitute for deterministic fixtures. |
| Cache and downloads | Cache corruption, metadata and legacy import checks in `androidApp/src/test` | Verify on-device storage permissions, eviction, interruption and playback of cached/downloaded media when affected. |
| Protocols and integrations | Codec/crypto and selected parser tests | Test account changes, feature disable/cancellation and real external account behavior separately where needed. |
| Playback/service lifecycle | Some queue/state contract checks | Emulator/device check of audio, interruption, recovery, system controls and service shutdown for changes to player ownership. |
| UI/layout/input | Primarily manual checks in `checks.md` | Check the relevant profile, screen dimensions, keyboard/D-pad and accessibility behavior on emulator/device. |
| Playlist removal and update installation | No result established by this architecture snapshot | Exercise playlist removal and the signed update path on a supported test setup before claiming either path verified. |

Do not add tests just to increase coverage. Follow `AGENTS.md`'s test policy and report device behavior that could not be exercised.

### v1.0.4 verification status (updated 8 December 2026)

| Contract | Evidence from this preparation | Status |
|---|---|---|
| Kotlin/style and Android packaging | Current-source offline command on 8 December: both `ktlintCheck` tasks, Debug/Release assembly and `lintDebug`; Release R8 minification completed. | **Passed**, exit 0; `lintDebug` reports 44 warnings and 1 hint, no errors. |
| Fresh checkout and submodules | Temporary local clone at `3ebe51235`, both submodules at recorded gitlinks, no project outputs at start | **Passed with populated Gradle caches**; not an empty-cache or network resolution check. |
| Podcast detail fetch/paging/save behavior | Source moved behind a delegate; build confirms compilation only. No dedicated `YouTubePodcastParser` detail-flow fixture was found in the initial search. | **Not run** against authenticated YouTube or a device; behavior remains unverified. |
| Playback and service lifecycle | Fresh debug APK on API 36: MediaSession reached `PLAYING`, error `null`, advanced from about 28 s to 75 s, and responded to pause then resume. | **Partially checked**; interruption, gapless/crossfade, recovery, system controls and head-unit behavior remain **not verified**. |
| Room migrations and backup/restore | Existing Shared Android-host/common and Android Debug unit suites passed, including `AndroidDatabaseMigrationTest`, `BackupFormatTest`, `LegacySettingsMigrationTest`, `PendingRestoreTest`, `RoomDatabaseSnapshotTest`, `ConcurrentBackupExportTest` and `BackupStagingCleanupTest`. On the signed-in Release package, a backup was exported through the Android document picker to Downloads, selected through the restore picker, confirmed, and the app relaunched to Home. The temporary archive was immediately deleted from the emulator without inspecting or transferring its contents. | **Automated checks and one manual document-provider round trip passed.** The app warned that the archive includes credentials, cookies and session tokens; it remained only on the emulator. |
| Download/cache, playlist removal and updater | On emulator, one real track download completed (`1 downloaded, 0 failed`), appeared in Downloaded, was removed, and the collection returned to 0 songs. A newly created local disposable playlist was deleted. In the signed-in Release package, a uniquely named temporary YouTube playlist was created and deleted through its explicit Delete playlist action; it disappeared from Library. | Download and local/remote playlist deletion **checked**; remote removal-from-library semantics and signed update download/install remain **not verified**. |
| UI profiles, input and accessibility | Fresh debug APK on API 36 `emulator-5554` launched and rendered at 1024×600/240 dpi, 1280×720/204 dpi and 720×1280/320 dpi. Home, Library, playlist list, Settings, full player and mini-player transition were inspected. Share opened Android Sharesheet; no target was chosen. The signed-in Release app's YouTube settings showed Switch YouTube channel and Log out. Tapping Switch YouTube channel led to a black screen with no selectable channel; Back returned to settings and the existing session remained. The Release Library refresh was tapped and the existing playlists remained visible. No `FATAL EXCEPTION` appeared in the inspected log window. | **Smoke checked** for these routes; the channel chooser behavior needs investigation. No account switch or late-result behavior was verified. Accessibility, keyboard/D-pad, TV/original-layout cases and broader UI are **not verified**. |
| Shared and Android Debug unit suites | `:shared:testAndroidHostTest :androidApp:testDebugUnitTest` | **Passed**; 346 shared tests + 38 Android app tests, 0 failures, 0 errors, 0 skipped. |

The commands and build results are recorded below. “Not run” means there is no evidence from this preparation; it does not mean the path failed. Today's UI checks used the APK produced by today's successful source build.

## Documentation ownership

- User-visible features, installation and compatibility: [README](../README.md), [feature guide](FEATURES.md), and [installation guide](install/README.md).
- Playback/cache behavior: [playback](playback.md#playback-measures) and [audio cache](audio-cache.md).
- Build and contributor setup: [build guide](BUILD.md), [development guide](development.md), and [checks](checks.md). Some inherited sections describe removed desktop/iOS targets and must not be used as Android instructions without checking.
- Fork decisions: [AHU_FORK.md](AHU_FORK.md).

This is a current-state map, not a promise that every named subsystem is already cleanly layered. Proposed boundaries should be validated against code before refactoring.

## Baseline and scope

This work started from the local `publish` checkout at commit `3ebe51235`, which the maintainer reports is already pushed to `main`. The worktree also contains unrelated untracked reports and publication drafts; they are outside this v1.0.4 preparation. The initial architecture-document update did not change application code or dependencies. The podcast-operation extraction is a separate, behavior-preserving source change; `appVersion` remains 1.0.3.

The 8 December smoke check exercised local playlist deletion, and the follow-up Release check exercised creation and deletion of one new temporary remote playlist. It does not establish remove-from-library semantics for an existing remote playlist or the update/install flow.

## Repository/build audit status

The runtime requirements, submodule revisions, configured repositories and a fresh-checkout replay are recorded below. The replay used populated Gradle dependency/build caches, so it is not a clean-cache or network resolution check. On 8 December, an offline `releaseRuntimeClasspath` dependency report and root/Android `buildEnvironment` reports completed. The selected Android release graph contains 382 coordinates: cached source URLs mapped 162 to Google, 215 to Maven Central and six JitPack module variants to JitPack (one selected coordinate had matching metadata from more than one host). The JitPack modules are InnerTubeX, QuackJS and Glyphmind. The build-environment report contains 136 coordinates: 38 mapped to Google, 95 to Maven Central and three plugin-marker coordinates to Gradle Plugin Portal. No selected coordinate in these two reports matched cached source URLs from Aliyun, JogAmp or FirstDark. This is evidence for these resolved configurations and the existing global Gradle metadata, not a clean isolated repository-resolution experiment; do not remove repositories based on this alone. No cache was cleared. The developer guide's desktop/iOS portions are inherited and do not describe supported ObscureTune targets.

### Read-only environment snapshot

- Gradle wrapper: 9.8.2, distribution checksum pinned in `gradle/wrapper/gradle-wrapper.properties`.
- Gradle JVM present during this inspection: OpenJDK 25.0.5.1. The root build requires this patched Java 25 baseline.
- Android target configuration: min SDK 24, target SDK 37, compile SDK 37/API 37 extension in `androidApp`; `shared` and `opusDecoder` also set min SDK 24.
- NDK: pinned through the version catalog as 30.0.16248370. Opus CMake: 4.1.2.
- Submodule worktrees are initialized at the gitlinks recorded by this checkout: `metroproto` at `c65557e90e90c23e62101e69bbdc98af9f6c7ce5`, and `libopus` at `a8b2545eec71e0f53ecead2d583e7b6baa42684d`.
- Dependency/plugin repositories configured: Google, Maven Central, Gradle Plugin Portal, JitPack (restricted groups), Aliyun public mirror, JogAmp Maven, FirstDark Maven; `mavenLocal()` is opt-in. Settings can substitute a sibling `../innertubex` composite build or resolve InnerTubeX from Maven Local using mutually exclusive Gradle properties.
- Main app dependency versions are centralized in `gradle/libs.versions.toml`; InnerTubeX is pinned by `innerTubeXVersion=v0.13.1`. Some entries intentionally use alpha, beta, RC or development versions. Their presence is a review item for release stability, not proof of an outdated or vulnerable dependency.
- Storage measurements varied by time and scope: the initial inspection showed 20 GB available; after the maintainer freed space, the baseline build showed 29 GB available. During the fresh-checkout replay, `~/.gradle/caches` measured 2.7 GB, the project checkout and generated outputs peaked near 2 GB on `/tmp`, and 15 GB remained afterward. The temporary checkout was removed, restoring `/tmp` to 15 GB free. No cache data was removed. These are environment snapshots, not project minimum-space requirements.

The repository-source inventory is descriptive only. Before removing a Maven repository, establish which resolved artifacts depend on it using dependency reports or a clean, isolated Gradle user home. Do not infer repository use from the artifact's group alone.

### Persistence contract findings (initial)

This is a risk map, not a complete migration audit:

| Contract | Current evidence | Maintenance consequence |
|---|---|---|
| Room database | `DATABASE_VERSION` is 68; the schema is exported and Android registers migrations through 67→68. Backup restore accepts database version 1 and versions 36 through the current version, with explicit legacy data/table conversion. | Treat entity, table, column, index and migration edits as user-data changes. Check both app upgrade and backup restore paths. |
| Enum preferences and portable backups | The generic enum preference delegate in `Settings.kt` stores `ordinal` as an integer and reads it through `enumEntries<E>()`; an out-of-range value falls back to the declared default. Portable backups preserve those integers as `SettingType.INT`. `validatePortableSettings()` checks that an INT parses, but does not check enum bounds. By contrast, `LegacySettingsMigration.isValidCurrent()` validates ordinal range for the selected `enumTypes` keys. `LibraryFilterType` uses stable `storedValue` IDs and maps removed value `4` to `PLAYLISTS`. | Reordering or inserting enum entries can silently change persisted meanings. A malformed but numeric enum backup may pass validation and resolve to the preference default at read time. Stable IDs/names require an explicit compatibility migration and backup/import review. Backup restore was not exercised in this preparation. |
| Backup archive | `backup.json` declares format version 2 and a database version. The ZIP contains `song.db`, `settings.json` and the manifest; it contains no audio file bytes. The settings export includes most `secureSettingsKeys` as values in the unencrypted JSON entry. Restore validates versions and stages data before replacing the active database. Portable settings have version 1. | Treat exported/shared archives as sensitive credential material. Android Keystore encryption at rest does not protect credentials once written into an archive. Test restore separately; the database can retain `cached_audio` rows whose files are not included. |
| Android backup rules | `backup_rules.xml` and cloud rules in `data_extraction_rules.xml` exclude `song.db`, database sidecars, secure settings and app-managed audio. The `device-transfer` section excludes secure settings and app audio, but does not exclude `song.db`; the platform can transfer it. | Do not describe cloud backup and device transfer as having identical coverage. Restore behavior depends on Android and the transfer implementation. |
| Download/cache metadata | `cached_audio` stores `songId`, `filePath`, `fileSize`, timestamps, `cacheLocation` and string `kind` (`CACHE`/`DOWNLOAD`). The Android manager writes file and database state together and supports internal, shared-media and user-selected locations. `reconcileStorage()` removes rows whose files are confirmed missing; the archive itself does not migrate those audio bytes. | A metadata or path change must account for already-written files, interrupted writes, relocation and eviction; cross-device restore may not preserve downloaded audio. Verify on a real restore before claiming it does. |
| Application ID | Release ID is `com.obscure.tune`; docs explicitly state it installs alongside Metrolist and data does not migrate automatically. Android app-private database, settings and automatic-backup files are scoped to the app ID. | Users must export a transferable backup from the old installation before switching. Only exported/shared backup files can be imported by the new app; code inside the new package cannot read the old package's private sandbox. |

The app-ID consequence is described in [Android installation notes](install/android.md) and the [installation guide](install/README.md). The existing `LegacyInstallMigration` handles legacy database layouts available inside the current app sandbox; it is not a cross-package data transfer mechanism.

### Android reference build (7 December 2026)

After the maintainer reported that storage had been freed, the filesystem showed 29 GB available and the existing Gradle cache was 1.3 GB. The following offline command completed successfully, using the existing cache and the external test signing key:

```sh
./gradlew --offline \
  -Dorg.gradle.jvmargs='-Xmx8g -XX:MaxMetaspaceSize=1g -XX:+UseParallelGC -Dfile.encoding=UTF-8' \
  :shared:ktlintCheck :androidApp:ktlintCheck \
  :androidApp:assembleDebug :androidApp:assembleRelease :androidApp:lintDebug
```

Result: **BUILD SUCCESSFUL, exit 0, 5m49s**; 252 tasks (228 executed, 24 from cache). Both ktlint tasks passed; Debug and test-signed Release packages assembled. `lintDebug` reported **44 warnings and 1 hint**. Release vital lint reported no errors or warnings; Gradle noted its baseline was created for a different variant. The complete local log is `/tmp/obscuretune-v104-baseline.log`.

This verifies the current checkout against the existing dependency/build cache, not a clean-room clone. No device or emulator tests were run. In particular, playlist removal and the update download/sign/install path remain unverified in this run. No cache was cleared.

### Reference state 1.0.7 (15 December 2026)

Checkout `15eae69ae` (tag `v1.0.7`, `origin/main`), version code 162, submodules at the gitlinks listed above, JDK 25.0.5.1, Gradle 9.8.2, Android SDK at `~/Android/Sdk`, NDK 30.0.16248370. The Gradle cache and build outputs were populated, so this is not a clean-cache run.

`./gradlew --continue :shared:ktlintCheck :androidApp:ktlintCheck :androidApp:lintDebug :shared:testAndroidHostTest :androidApp:testDebugUnitTest` finished with **BUILD SUCCESSFUL, exit 0, 13 s**. Several tasks were restored from the build cache or up to date; `lintDebug` and `:shared:testAndroidHostTest` ran. The test result files report 391 test cases with no failures, errors or skips. `lintDebug` reports **45 warnings and 1 hint**.

Cold-process start of the Debug build (`am force-stop`, then `am start -W`, 10 runs) on the `obscure_a16` emulator (Android 16, x86_64): TotalTime 1385–1436 ms, median about 1413 ms, with existing app data present. This is not comparable with the earlier 630 → 440 ms figure, whose build type and device are not recorded here; compare only against runs of the same build type and emulator. Startup network requests were not counted. Instrumented tests, backup restore and the update path were not run.

### Fresh-checkout replay (7 December 2026)

A temporary clone of commit `3ebe51235` was created from the local repository object store, with both submodules checked out at the exact gitlink revisions listed above. No network access was used. The clone began without project build outputs; the SDK path was passed with `ANDROID_HOME` rather than copying the original checkout's `local.properties`.

The same offline command completed successfully there: **BUILD SUCCESSFUL in 6 seconds**, 252 tasks (116 executed, 136 from the existing Gradle build cache). Both ktlint checks passed; Debug and test-signed Release packages assembled; `lintDebug` reported 44 warnings and 1 hint. Release vital lint reported no errors or warnings and repeated the baseline-variant note. This checks checkout and submodule reproducibility against the populated local Gradle dependency/build caches; it is not an empty-cache or network-resolved build. The temporary checkout and its generated outputs were removed after recording the result. No cache was cleared.

### Podcast operation extraction build (7 December 2026)

After the source extraction, the same offline command completed successfully: **BUILD SUCCESSFUL in 3m43s**, 252 tasks (33 executed, 219 up-to-date). Both ktlint checks passed; Debug and test-signed Release packages assembled; `lintDebug` reported 44 warnings and 1 hint. Release vital lint reported no errors or warnings. The build verifies compilation and packaging only; no unit tests, authenticated YouTube requests or device checks were run. Existing cache data was retained.

### Wrapped-path removal build (7 December 2026)

After removing the unreferenced `wrappedStatisticsSnapshot` wrapper, its now-unused source-merging SQL branch and the unused settings import, the same offline command completed successfully: **BUILD SUCCESSFUL in 3m41s**, 252 tasks (33 executed, 219 up-to-date). Both ktlint checks passed; Debug and test-signed Release packages assembled; `lintDebug` reported 44 warnings and 1 hint. Release vital lint reported no errors or warnings. The historical preference key and base resource remain. No tests, device checks or cache cleanup were performed.

### Consolidated read-only findings for legacy paths

| Candidate | Evidence observed | Current classification |
|---|---|---|
| Desktop/iOS application projects | Not included in current `settings.gradle.kts`; active modules are Android app, shared library, protobuf generator and Opus decoder. | Removed product targets; inherited documentation and compatibility references remain to audit. |
| `jvmSharedMain` | Active shared source set, including JVM networking/playback support used by Android. | Active; not a deletion candidate by source-set name. |
| Desktop-named settings/helpers and device enums | References remain in common code, including desktop download/render settings and Device Connect peer types. | Needs caller/serialization/migration tracing before any removal; some may be inert compatibility state. |
| Statistics | UI history/statistics queries and repository operations still have callers; old full Statistics screen is a separate question. | Backend statistics are active; screen-specific remnants require a registration/resource/caller audit. |
| Wrapped | The unused `wrappedStatisticsSnapshot` helper and its private-only aggregation mode are removed in this working change. `WrappedCardDismissedYearKey` remains only as a historical key declaration; `wrapped` remains as a base string. Upstream history shows the key and Wrapped UI were used by the former Home card. | Keep the historical preference key and string until backup/upgrade compatibility is resolved. Locale catalogs remain managed through Weblate. |
| Comments | `Settings.showComments` (stored under the old key `legacyComments`, default true) is read by `AhuPlayerPane` and set on the Display page; it is no longer part of Optional features (formerly Legacy features). | Active feature, not stale code. |
| Former selected accent color | `selectedThemeColor` is read by `CommonTheme`, exposed by appearance settings and converted by `LegacySettingsMigration`. | Active compatibility/data path; do not delete as cleanup. |
| Old catalog strings | Some base strings are explicitly marked retained for translator compatibility or not currently referenced. | Do not remove locale/base resource keys without following Weblate and resource policy. |

This list is a triage result from targeted searches, not a proof of absence. Before a removal, inspect the complete set of references for the exact symbol/key, generated code, reflection and DI registration, Android manifest/resources, database and settings migrations, and backup import behavior.

### Wrapped path: reference trace

`wrappedStatisticsSnapshot` in `shared/.../db/HistoryStats.kt` had no caller, so the wrapper and its now-unreachable private-only aggregation mode were removed. `historyStatisticsSnapshot` and `mobileHistoryStatisticsSnapshot` remain separate active entry points. `WrappedCardDismissedYearKey` remains declared in `shared/.../constants/PreferenceKeys.kt` because it records historical persisted state, although no current code reads or writes it. The base `wrapped` string remains in the resource catalog; translations must not be edited manually under the repository's Weblate policy.

### Optional integration lifecycle snapshot (static review)

`Legacy` is a visibility and master-setting policy, not a global network interceptor. On the standard layout its gates resolve to enabled as upstream behavior; on the list layout, the `legacy*` switches control visibility and `Legacy.sync()` disables associated master preferences. The sync is called when relevant switches change and observed from the app composition. It does not erase stored credentials or cached data.

| Integration | Entry/start and controlling state | Stop boundary and remaining evidence |
|---|---|---|
| Listen Together | `legacyListenTogether` gates surfaces; `listenTogetherEnabled` controls the manager/socket. Enabling the Legacy switch also turns on the master. | The manager observes the master and rejects stale connection generations. Turning it off closes manager work; live server/reconnect behavior was not exercised in this review. |
| Device Connect | `legacyDeviceConnect` gates settings/surfaces; `deviceConnectEnabled` and saved peers govern Android restore. `App.restoreDeviceConnectIfEnabled()` invokes restore during app startup. | Restore exits when disabled. Startup ordering relative to `Legacy.sync()` and LAN behavior with imported settings still need a device check. |
| Discord | `legacyDiscord` gates the UI; `enableDiscordIntegration` controls gateway and player reporting. `DiscordRpcManager` observes the master. | Gateway lifecycle follows the master, but reconnect races and remote disconnect behavior were not exercised. |
| Last.fm / ListenBrainz | `legacyScrobbling` gates scrobbling-related UI and master sync; `lastFmEnabled` defaults true and ListenBrainz defaults false. `LastFmArtistCache.refresh()` and both artist ViewModel callers now check `Legacy.scrobbling`. | The artist cache cancels refresh work when the gate is revoked. Source search found no other callers of the artist metadata endpoints; no live request/cancellation race was exercised. |
| Imports | `legacyImports` hides the shared import entry points. No import master preference is toggled by `Legacy.sync()`. | Entry-point hiding does not prove that an already-running import job is cancelled. No import was run in this review. |
| Recognition | `legacyRecognition` gates common search/account entry points. Recognition also has widget, Quick Settings and `RecognitionLaunchActivity` launch paths. | Those explicit user launch paths do not share the same Legacy check; no automatic microphone start was found. Active-session behavior after permission revocation remains unverified. |
| SponsorBlock | `legacySponsorBlock` and `sponsorBlockEnabled` jointly gate playback skipping; the master defaults false. | `MusicService` observes the enabled state. No live API/LAN path was exercised. |
| Comments / AI-artist blocklist | Comments default enabled and load on opening their tab. The AI-artist blocklist defaults enabled and refreshes from GitHub. | These are active network paths outside the optional integration master sync. No request capture was performed here. |
| Cast / updater | Cast master defaults false; discovery starts from an explicit device sheet. Automatic update checks default false. `UPDATER_ENABLED` is true in the standard Android build and false in the Izzy build. | Cast discovery uses a separate network path and updater can be invoked manually. No network request was captured in this review. |

This matrix is based on source and call-site inspection, not runtime proof. The prior evaluation file may describe an earlier revision; reconcile findings with current source before treating old “open” or “fixed” labels as current evidence. In particular, do not infer that hidden UI stops an already running job unless its owner observes the controlling state and cancels/closes its work.

## Consolidated v1.0.4 work plan

Group work by shared evidence and ownership so each review can cover several related concerns without mixing unrelated code changes. Keep each implementation change behavior-preserving unless a separate bug fix is explicitly in scope. Do not bump `appVersion` until release work is approved.

### A. Baseline map and safe-removal inventory

Combine architecture mapping with the first half of the stale-code audit. For each candidate path, record source set/Gradle target, production callers, DI or reflection registration, resource references, persisted keys/schema use, and whether it is still included in the Android build. Classify it as **active**, **compatibility/migration**, **unreferenced candidate**, or **not checked**. Do not delete based on search results alone.

Initial confirmed examples:

- Android-only Gradle projects are `androidApp`, `shared`, `listenTogetherProto` and `opusDecoder`; desktop/iOS app projects are absent.
- `jvmSharedMain` is used by Android; desktop-specific names and comments inside active common code are not sufficient evidence for deletion.
- Statistics queries and history statistics remain active in `PlayHistoryRepository` and database extensions, even though the old Statistics screen was removed.
- `showComments` keeps the stored key `legacyComments` so earlier choices survive. It is read by `AhuPlayerPane`, set under Display → Player, and on by default.
- `commentWriting` (default off, confirmation dialog on enabling) gates Like, Reply and posting in `AhuCommentsPane`. The like and reply tokens come from the signed-in comments response (`YouTubeComments.kt`); a comment box in the first page's header (`CommentsPage.canPost`) marks a signed-in session. They go through InnerTubeX `performCommentAction`, `createCommentReply` and `createComment` (which takes the video ID); there is no delete or retry.
- `selectedThemeColor` remains in theme selection and `CommonTheme`, and has legacy type conversion in `LegacySettingsMigration`; retain the migration path unless data compatibility is separately resolved.
- The Wrapped UI is absent from this checkout. The unreferenced statistics wrapper and unused import were removed; the historical key and resource remain until backup/upgrade compatibility is resolved. Upstream history confirms the old Home card used both.

Deliverable: a short table with evidence and disposition, then remove only a confirmed, bounded group in a separate reviewed change.

### B. Playback ownership and lifecycle extraction

Combine the `MusicService` and `ExoPlaybackPlayer` investigations because they coordinate player lifetime. The source pass now maps preload, service lifetime, MediaSession queue requests, player promotion/rollback, recovery and the main remote-control routes above. Before implementation, choose one seam with a single event source and teardown boundary, then validate its transition path on Android; the static map alone does not establish runtime behavior.

Pick one seam with a single lifecycle, such as a callback/command adapter or a small queue coordinator. Move the state and operations together behind a narrow interface; do not split solely by line count. Keep the system media contract and error/recovery behavior unchanged. For each extraction, run relevant Android build/style checks and the manual playback/system-control steps from `checks.md`; record device gaps.

### C. YouTube operation and parser boundaries

The first slice has moved podcast detail paging/cache/save orchestration into `YouTubePodcastOperations`, keeping `YouTubeRepository` signatures stable and retaining the existing parser. The build is green, but the operation's fixture and live/device coverage are still unverified. Complete the public-method/caller inventory and parser fixture audit before another extraction. For later slices, choose a family with existing fixture coverage; keep transport, session identity, parser behavior and cancellation explicit.

### D. Optional integration lifecycle boundaries

Use the existing Legacy settings and service/worker registrations to make an integration matrix: setting key, visible entry points, startup trigger, coroutine/service owner, network destinations, stored data and stop/cancel behavior. Choose one integration for an initial extraction. Keep its enabled gate, cancellation, credentials and data retention explicit. Do not create a generic integration framework until multiple concrete adapters demonstrate the same contract.

### E. Persistence and obsolete-setting audit

Review settings, Room schemas, backup format, serialized enum values and downloaded-file metadata together. For each apparently obsolete item, identify introduction/removal commits if available, migration code, old-install behavior, backup import/export behavior and downgrade consequences. Preserve old keys where they serve migration or compatibility even if no current screen shows them. Any actual data-contract change requires its own migration/backup review and the specific permitted tests in `AGENTS.md`.

### F. Verification matrix

Maintain one matrix of contract, existing automated coverage, manual device check and current evidence. Include database migration and backup/restore; YouTube parsing; cache/download integrity; integration disable/account-switch behavior; player/service interruption and recovery; UI/input; playlist removal; update check/download/sign/install. Mark “not run” distinctly from “failed” and record model/device/API/build when run. Do not treat historical emulator checks as evidence for later code.

### G. Reproducible build and dependency-source audit

Runtime requirements, configured plugin/dependency repositories, pinned InnerTubeX version, submodule URLs/revisions, local InnerTubeX substitution modes and a fresh-checkout offline replay are recorded. The 8 December `releaseRuntimeClasspath`, root `buildEnvironment` and `:androidApp:buildEnvironment` reports were parsed against exact-version URL entries in Gradle's cached resource metadata; see Repository/build audit status above. This identifies sources for the selected cached coordinates, not every possible build variant or a clean isolated repository-resolution result. No repository was removed and no cache was cleared.

### Remaining work and review units

The static inventories for A, D and E are recorded above; the podcast method/caller and fixture inventory is partially recorded under C. Current-source builds, unit suites and emulator evidence are recorded in the verification matrix. Still open: authenticated YouTube/podcast detail behavior; gapless/crossfade and interruption recovery; API 24/25; a real account switch with late responses; user document-provider backup export/import; remote playlist removal; signed update download/install; accessibility and keyboard/D-pad coverage; and whether the additional Maven repositories matter in other build variants or a clean isolated resolution. Do not infer these from the current host tests or screenshots.

Further B, C and D implementation work should remain separate, small and behavior-preserving, with each slice independently reviewed and checked. No additional code change follows solely from the audit. Preserve the fork's focused upstream-merge strategy.

### Current-source build, test and emulator checks (8 December 2026)

The current checkout passed the following offline build command with exit code 0 in 2 minutes 9 seconds (251 actionable tasks, 15 executed, 236 up-to-date). It ran both ktlint checks, Debug and Release packaging including R8, and `lintDebug`:

```sh
./gradlew --offline --console=plain \
  -Dorg.gradle.jvmargs='-Xmx8g -XX:MaxMetaspaceSize=1g -XX:+UseParallelGC -Dfile.encoding=UTF-8' \
  :shared:ktlintCheck :androidApp:ktlintCheck \
  :androidApp:assembleDebug :androidApp:assembleRelease :androidApp:lintDebug
```

`lintDebug` reported 44 warnings and 1 hint, with no errors. The current report is `androidApp/build/reports/lint-results-debug.xml`; Release R8 minification and packaging completed successfully. Existing Gradle caches and the configured test-signing key were used; this was not a clean build.

The existing unit suites also passed offline: `:shared:testAndroidHostTest :androidApp:testDebugUnitTest`, exit 0 in 2 minutes 18 seconds. XML reports show 346 shared tests in 39 suites and 38 Android app tests in 11 suites; 384 total, with 0 failures, 0 errors and 0 skipped. The suites include the existing Room migration, backup format, settings migration, pending restore, Room snapshot, concurrent backup export and staging cleanup checks. No test was added. These tests do not exercise a real Android document picker/export-import round trip.

Only `emulator-5554` was used; `adb devices -l` showed no other target. It runs API 36. The freshly built debug APK was installed and launched as `com.obscure.tune.debug`. The player/queue layout rendered at 1024×600/240 dpi and 1280×720/204 dpi; at 720×1280/320 dpi Home, Library, playlist list, Settings, full player and mini-player-to-player navigation rendered. On an earlier 1024×600 cold launch, the first screenshot was still a white loading surface after 3 seconds; the app rendered after a further 7 seconds, and the inspected log window contained no fatal exception. This is a startup delay observation, not a crash.

Playback on the fresh build reached MediaSession `PLAYING` with `error=null`; position advanced from 28,414 ms to 43,361 ms and later to 75,297 ms. Pause changed the session to `PAUSED`; resume returned it to `PLAYING` and position advanced again. No gapless/crossfade, interruption or recovery claim follows from this sample. The Share action opened Android Sharesheet with a YouTube Music URL; no recipient was selected. A real track download produced the app notification `Downloads completed — 1 downloaded, 0 failed`, and the Downloaded collection showed the track. The same test download was removed and the collection returned to 0 songs. A local disposable playlist created for this check was deleted through the app; the Library then returned to its prior list. No existing playlist was deleted.

The signed-in Release package `com.obscure.tune` was also opened on `emulator-5554`. Its YouTube settings exposed Switch YouTube channel and Log out, confirming an existing session. Switch YouTube channel led to a black screen without selectable entries; Back returned to settings and did not change the session. No second account was available, so account-switch/late-result behavior remains unverified. A uniquely named temporary YouTube playlist was created and deleted through its Delete playlist action, then disappeared from Library; this does not verify removing an existing playlist from Library. Library refresh left the existing playlists visible.

A real SAF backup/restore round trip was completed in that Release session. The app warned that the ZIP contains credentials, cookies and session tokens. The archive was saved to emulator Downloads, selected in the restore picker, and restore was confirmed; the app relaunched to Home. The archive was not inspected or transferred and was deleted immediately afterward; Downloads was empty. This is one manual round trip, not a broader restore-corruption or interruption test.

The only connected emulator is API 36 and the `emulator` executable/AVD manager is unavailable, so API 24/25 behavior remains unverified. No authenticated podcast-detail run, signed update download/install, or accessibility/keyboard/D-pad audit was performed. The notification permission granted temporarily to observe the debug test download was revoked afterward. Emulator size and density were restored to 2560×1600 at 320 dpi. Temporary screenshots and Gradle reports are in `/tmp`; no caches were cleared and no files were staged or committed.
