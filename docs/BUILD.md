# Build and project layout

Back to the [README](../README.md). More notes are in [development.md](development.md) and [checks.md](checks.md).

## Build from source

You need JDK 25.0.5.1 or a newer Java 25 update (the build refuses older ones), the Android SDK and the two Git submodules (`metroproto`, `libopus`).

```sh
git clone --recurse-submodules https://github.com/ObscureNexus/ObscureTune.git
cd ObscureTune
# in an existing clone: git submodule update --init --recursive
./gradlew :androidApp:assembleDebug
```

The debug APK is written to `androidApp/build/outputs/apk/debug/`. A release build needs a signing key, read from environment variables:

```sh
KEYSTORE_PATH=/path/to/keystore \
KEYSTORE_PASSWORD=... KEY_ALIAS=... KEY_PASSWORD=... \
./gradlew :androidApp:assembleRelease
```

Code style is checked with ktlint:

```sh
./gradlew :shared:ktlintCheck :androidApp:ktlintCheck
```

## Project layout

| Path | Contents |
| --- | --- |
| `androidApp/` | The Android app: activities, playback service, widgets, platform integration and the host side of the flat interface (`ui/ahu/`). |
| `shared/` | Logic and Compose UI shared by the app. `commonMain` is platform-free; `jvmSharedMain` (HTTP, SABR streaming) is compiled into the Android build; `androidMain` holds Android-only code. User-visible strings live in `shared/src/commonMain/composeResources/values/strings.xml`. |
| `listenTogetherProto/` | Generation of the protobuf code for Listen Together. |
| `opusDecoder/` | Vendored Media3 Opus decoder with JNI code. |
| `metroproto/`, `opusDecoder/src/main/jni/libopus/` | Git submodules (protocol schema and libopus). |
| `docs/` | Guides and the change log of this fork, [AHU_FORK.md](AHU_FORK.md). |
