# Install ObscureTune

ObscureTune is an Android app (Android 7.0, API 24, or newer). The release app ID is `com.obscure.tune` and the debug build uses `com.obscure.tune.debug`, so it installs next to Metrolist and does not replace it. Details: [Android](android.md).

## Get the package

Download `ObscureTune-<version>.apk` and its `.sha256` file from the [Releases page](https://github.com/ObscureNexus/ObscureTune/releases). Or build the APK from source as described in the [README](../../README.md#build-from-source); the debug APK is written to `androidApp/build/outputs/apk/debug/`, the release APK to `androidApp/build/outputs/apk/release/`.

## Verify a download

Once APKs are published, compare their SHA-256 digest with the value published next to them before opening the file:

```sh
sha256sum ObscureTune.apk
```

Release APKs are signed with one certificate. Its SHA-256 fingerprint is

```
7C:3E:28:C2:A6:64:D6:05:78:B8:C1:4D:8F:73:CE:66:FF:87:66:66:E0:5D:27:5A:8F:72:AD:16:ED:ED:7A:48
```

Check it with `apksigner verify --print-certs ObscureTune.apk` (Android SDK build tools). An update only installs over an existing copy if the certificate is the same.

## Before updating or uninstalling

Export a backup first (Settings, Data). Install a new APK with the same app ID and signing key over the old one; a debug and a release build do not update each other. Uninstalling removes the private settings, library and downloads. Files exported to the shared music folder or a folder you chose can remain.
