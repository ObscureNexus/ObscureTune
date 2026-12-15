# Build performance

ObscureTune builds locally; there is no CI. The Metrolist CI path selection, release gate, runner and desktop/iOS packaging notes that used to be here do not apply to this fork. Build and check commands are in [checks](checks.md); the release steps are in [releasing](releasing.md).

## Caches

`gradle.properties` enables the Gradle build cache, the configuration cache, parallel execution and Kotlin incremental compilation. `buildOpusJni` compiles the Opus JNI library for ARM ABIs only and is cacheable. Measure cold and warm builds separately, and state whether only build outputs or also the Gradle dependency cache were empty.

Room's schema argument is an `InputDirectory` with relative path sensitivity, following the [Room schema export example](https://developer.android.com/training/data-storage/room/migrating-db-versions#export-schemas), so KSP does not treat the checkout's absolute path as an input. Compare every file under `shared/schemas` after generation. Android string catalogs and shared Compose accessors are cacheable Gradle tasks.

```sh
time ./gradlew :androidApp:assembleDebug --profile
```

`--profile` writes an HTML report to `build/reports/profile/`.

## Local edit regression in Kotlin 2.5

The build pins Kotlin and the Compose compiler to 2.4.21. Kotlin 2.5 [disables](https://github.com/JetBrains/kotlin/blob/v2.5.0-Beta2/libraries/tools/kotlin-gradle-plugin/src/common/kotlin/org/jetbrains/kotlin/gradle/plugin/PropertiesProvider.kt#L631-L666) `kotlin.jvm.enableIncrementalCompilationOfCommonSources` by default, so any `commonMain` edit reports `Incremental compilation might be incorrect (KT-62686)` and rebuilds all shared sources. Enabling that option can fail common ABI edits with `EXPECT_ACTUAL_IR_MISMATCH`. Kotlin 2.5 keeps the old `kotlin.internal.incremental.enableUnsafeOptimizationsForMultiplatform` name only for a [deprecation error](https://github.com/JetBrains/kotlin/blob/v2.5.0-Beta2/libraries/tools/kotlin-gradle-plugin/src/common/kotlin/org/jetbrains/kotlin/gradle/plugin/diagnostics/checkers/GradleDeprecatedPropertyChecker.kt#L138-L145). Do not use Kotlin 2.5 language features such as unnamed local variables.

`gradle.properties` does not set the internal property because KGP reports its use. Do not disable `kotlin.internal.jvm.enableKmpClasspathMetadataForIncrementalCompilation`; [Kotlin PR 7638](https://github.com/JetBrains/kotlin/pull/7638) explains why common fragments need that metadata. Fresh CI checkouts compile non-incrementally. Clean `:shared` if a local build misbehaves after changing an expect/actual pair.

Room 3 requires KSP with Kotlin code generation ([Room 3 release notes](https://developer.android.com/jetpack/androidx/releases/room3#3.0.3)). [KSP2](https://github.com/google/ksp/blob/2.3.14/docs/ksp2.md) runs separately from the Kotlin compiler. Room KSP runs only in shared production source sets; `androidApp` does not apply KSP.
