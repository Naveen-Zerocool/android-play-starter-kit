# Tech stack and version policy

## Stack

| Concern | Choice | Why |
|---------|--------|-----|
| Language | Kotlin (built into AGP 9+, so the separate `kotlin-android` plugin is not applied) | Google's first-class language |
| UI | Jetpack Compose + Material 3 (via Compose BOM), edge-to-edge | Google's recommended UI toolkit |
| Architecture | MVVM + UDF, `ViewModel` + `StateFlow` | Guide to app architecture |
| DI | Hilt (Dagger) + KSP | Official Jetpack DI, compile-time safe |
| Async | Kotlin Coroutines + Flow | Structured concurrency |
| Navigation | Navigation Compose with type-safe `@Serializable` routes | Compile-time-checked arguments |
| Local DB | Room (KSP) with exported schemas | SQLite with Flow support and migrations |
| Key-value storage | DataStore Preferences | Replaces SharedPreferences |
| Networking | Retrofit 3 + OkHttp 5 + kotlinx.serialization converter | De facto standard, no reflection |
| Serialization | kotlinx.serialization | Multiplatform-ready, also powers navigation routes |
| Images | Coil 3 (`coil-compose`, `coil-network-okhttp`) | Compose-native, coroutine-based |
| Splash | `androidx.core:core-splashscreen` | Backports the Android 12 SplashScreen API |
| Logging | Timber (debug tree only in debug builds) | No logs in release builds |
| Static analysis | Android Lint, Detekt (+ Compose rules), Spotless with ktlint | Style and bug checks in CI |
| Unit tests | JUnit 4, kotlinx-coroutines-test, Turbine, Truth, Robolectric | Fast JVM tests |
| UI tests | Compose UI test (`ui-test-junit4`), AndroidX Test, Hilt testing | Official tooling |
| Performance | ProfileInstaller (+ optional Baseline Profile module) | Faster startup |
| Build | Gradle Kotlin DSL, version catalog, type-safe project accessors, configuration cache | Reproducible, fast builds |
| CI | GitHub Actions (`setup-java`, `gradle/actions/setup-gradle`) | Cached, simple |

Avoid (unless an ADR justifies it): kapt (use KSP), LiveData, RxJava, Gson/Moshi reflection, SharedPreferences,
Accompanist modules that are now in Compose, `findViewById`/XML layouts for new screens, and Groovy build scripts.

## Baseline versions (checked 2026-12-04)

These are the boilerplate's starting point, **not** a promise of the latest versions. For every project, run
`tools/check_versions.py`, check the sources in `references/latest-guidelines.md`, propose the updates to the user and
apply the confirmed ones in the project only. Do not edit this table from a project session; tell the user if it is stale.

| Item | Version |
|------|---------|
| Gradle | 9.9.3 |
| AGP | 9.5.3 |
| Kotlin | 2.4.21 (**pinned**: 2.5.0 is out, but Hilt 2.61 reads Kotlin metadata only up to 2.4; move to 2.5.x once a Hilt release supports it) |
| KSP | 2.3.15 (KSP2 versions are no longer tied to the Kotlin version) |
| compileSdk / targetSdk | 37.1 / 37 (Compose BOM 2026.12 requires compileSdk 37.1; minor levels use `compileSdk { version = release(37) { minorApiLevel = 1 } }`) |
| minSdk | 26 (default; adaptive icons need no PNG fallbacks at 26+, but the generator still writes them) |
| JDK (toolchain) | 17 for bytecode, any JDK 17–21+ to run Gradle |
| Compose BOM | 2026.12.00 |
| Hilt | 2.61 |
| Room | 2.8.5 |
| Navigation | 2.10.2 |
| Lifecycle | 2.11.1 |

## How to check the latest stable versions

Read the `<versioning>` block of each `maven-metadata.xml` and ignore `alpha`, `beta`, `rc`, `dev` and `-M` versions:

| Artifact | URL |
|----------|-----|
| AGP | https://dl.google.com/dl/android/maven2/com/android/tools/build/gradle/maven-metadata.xml |
| AndroidX `<group>/<artifact>` | https://dl.google.com/dl/android/maven2/androidx/<group>/<artifact>/maven-metadata.xml |
| Compose BOM | https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml |
| Maven Central libs | https://repo1.maven.org/maven2/<group path>/<artifact>/maven-metadata.xml |
| Gradle plugins (Detekt, Spotless) | https://plugins.gradle.org/m2/<id path>/<id>.gradle.plugin/maven-metadata.xml |
| Gradle | https://services.gradle.org/versions/current |
| Latest SDK level | https://developer.android.com/tools/releases/platforms |

Compatibility rules:
- AGP has a minimum Gradle version; see the AGP release notes table. Android Studio must support the AGP version.
- Hilt must support the AGP version (Hilt 2.59+ supports AGP 9) **and** the Kotlin metadata version. If `hiltJavaCompile`
  fails with "Provided Metadata instance has version X, while maximum supported version is Y", stay on Kotlin Y.
- KSP2 (2.3.x) works with any recent Kotlin. Older KSP1 versions were named `<kotlin>-<ksp>`.
- The Compose BOM release notes state the minimum `compileSdk`; raise it if needed. `checkDebugAarMetadata` failures
  name the required level, which may be a minor level such as 37.1. Put it in `gradle.properties` → `app.compileSdk`.
- Kotlin and the Compose compiler share one version (the `org.jetbrains.kotlin.plugin.compose` plugin).
- Detekt 1.x analyses newer Kotlin sources fine, but it needs the `detekt` configuration pinned to its own Kotlin
  compiler (the template does this). Move to Detekt 2.x once it is stable.

## Adding a dependency

1. Add it to `gradle/libs.versions.toml` (version in `[versions]`, coordinates in `[libraries]`, and a `[bundles]` entry if useful).
2. Use it through `libs.xxx`. Never hardcode coordinates in module build files.
3. Update `docs/TECH_STACK.md` and `CHANGELOG.md`. For a significant choice (a new framework), add an ADR.
