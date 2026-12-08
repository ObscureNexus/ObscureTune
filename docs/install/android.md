# Install on Android

## Requirements and install

Use Android 7.0 (API 24) or later. The release app ID is `com.obscure.tune`, the debug build uses `com.obscure.tune.debug`. Both install next to Metrolist, which uses `com.metrolist.music`; nothing is migrated automatically.

Get the APK from the [Releases page](https://github.com/ObscureNexus/ObscureTune/releases), or build from source (see the [README](../../README.md#build-from-source)). To install an APK:

1. Open the APK and allow installation from that browser or file manager when Android prompts.
2. Install, then remove that installation permission if no longer needed.
3. Complete onboarding and check the version in Settings, About.
4. Play audio, lock the screen and check the system controls. If you sign in, check the account after reopening the app.

## Android Auto

Complete onboarding first; playback services remain disabled until it finishes. Sideloaded media apps may also need Android Auto's developer **Unknown sources** setting, separate from Android's APK installation permission. Follow [Google's car-app testing instructions](https://developer.android.com/training/cars/testing#unknown-sources), then check Android Auto's Customize launcher list.

If the app is missing, report the phone and Android versions, the Android Auto and app versions and the launcher-list state. If it appears but cannot browse, collect logs and see [service binding](../android-startup.md#service-binding).

## Update and uninstall

[Export a backup](README.md#before-updating-or-uninstalling) first. Install an APK with the same app ID and signing key over the existing app. The in-app updater (Settings → Updates) checks this project's GitHub releases once an hour; you can switch that off and install updates by hand.

Uninstalling removes private settings, library and downloads. Files exported to shared storage can remain; keep those and your backups before deleting data.

## Common problems

For a parsing or installation failure, check the package, the Android version, the app ID and the signing key. For a startup failure, record the exact build and device and use [crash recovery](../crash-recovery.md). Do not clear storage as a first step when a backup is still possible.
