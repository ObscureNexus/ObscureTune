# Install ObscureTune

ObscureTune is an Android app (Android 7.0, API 24, or newer). The release app ID is `com.obscure.tune` and the debug build uses `com.obscure.tune.debug`, so it installs next to Metrolist and does not replace it. Details: [Android](android.md).

## Get the package

There is no download channel yet. Build the APK from source as described in the [README](../../README.md#build-from-source); the debug APK is written to `androidApp/build/outputs/apk/debug/`, the release APK to `androidApp/build/outputs/apk/release/`.

## Verify a download

Once APKs are published, compare their SHA-256 digest with the value published next to them before opening the file:

```sh
sha256sum ObscureTune.apk
```

## Before updating or uninstalling

Export a backup first (Settings, Data). Install a new APK with the same app ID and signing key over the old one; a debug and a release build do not update each other. Uninstalling removes the private settings, library and downloads. Files exported to the shared music folder or a folder you chose can remain.
