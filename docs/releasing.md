# Releasing

ObscureTune releases are built and signed locally. The repository has no GitHub Actions workflows, so every check runs on the maintainer's machine. Change `appVersion` and `versionCode` only for an authorized release, and publish only on the maintainer's request.

The Metrolist release pipeline (desktop, iOS, nightly and package-manager workflows) does not apply here. Package names and download channels are in [installation](install/README.md#get-the-package).

## Before building

1. Start from a clean `git status` on the release commit.
2. Raise `versionCode` in `androidApp/build.gradle.kts` above the previous release and set `appVersion` in `gradle.properties`. Users update in place, so the application ID `com.obscure.tune` and the signing key must stay the same.
3. Add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`. Keep it plain text, at most 500 characters.
4. Add the release entry to [AHU_FORK.md](AHU_FORK.md).
5. Run the [checks](checks.md): `:shared:ktlintCheck`, `:androidApp:ktlintCheck`, `:androidApp:lintDebug`, `:shared:testAndroidHostTest` and `:androidApp:testDebugUnitTest`. Documentation-only commits need only a link check and `git diff --check`.

## Build and sign

`androidApp/build.gradle.kts` signs the release build when `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set in the environment. Without them the release build is unsigned. Keep the keystore and the file that exports these variables outside the repository; never commit them.

```sh
set -a; . <path-to-signing.env>; set +a
./gradlew :androidApp:assembleRelease
```

Release builds use R8 minification and resource shrinking. Verify the result before publishing:

```sh
apksigner verify --verbose --print-certs <release.apk>
sha256sum <release.apk>
```

The certificate must match the one on the previous release, otherwise installed apps cannot update. Install the release over the previous version on an emulator and start it before publishing.

## Publish

On the maintainer's request only:

1. Name the files `ObscureTune-<version>.apk` and `ObscureTune-<version>.apk.sha256`.
2. Tag the release commit `v<version>`.
3. Push the commit and tag, then create the GitHub release with the APK and checksum attached, using the store changelog as the notes.

R8 preserves class and method names but optimizes line numbers. Keep the `mapping.txt` of each release (normally under `androidApp/build/outputs/mapping/release/`) to retrace crash reports.

## Store metadata

Android store metadata lives in `fastlane/metadata/android/`, with per-version notes under `changelogs/<versionCode>.txt`. Translated listings come from the original app; keep source provenance. This does not authorize Google Play publication.
