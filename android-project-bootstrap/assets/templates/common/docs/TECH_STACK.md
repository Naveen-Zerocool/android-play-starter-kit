# Tech stack

Versions live in [`gradle/libs.versions.toml`](../gradle/libs.versions.toml). This file explains **why** each choice
was made and how to upgrade safely. Last checked: {{DATE}}.

The project started from a dated boilerplate baseline. Check for updates with `python tools/check_versions.py`
plus the official release notes, propose them to the user, and apply only what they confirm
(see `AGENTS.md` → Keeping the project current).

| Concern | Library | Notes |
|---------|---------|-------|
| Language | Kotlin (built into AGP 9+) | JVM target 17 |
| UI | Jetpack Compose (BOM) + Material 3 | Edge-to-edge, dynamic color |
| DI | Hilt + KSP | `hilt-lifecycle-viewmodel-compose` for `hiltViewModel()` |
| Async | Coroutines + Flow | Dispatchers injected |
| Navigation | Navigation Compose (type-safe routes) | Routes are `@Serializable` |
| Database | Room + KSP | Schemas exported to `schemas/` |
| Preferences | DataStore Preferences | |
| Network | Retrofit + OkHttp + kotlinx.serialization | Logging interceptor only in debug builds |
| Images | Coil 3 | |
| Splash | core-splashscreen | Generated theme |
| Logging | Timber | Debug tree only |
| Quality | Android Lint, Detekt (+ Compose rules), Spotless (ktlint) | `config/detekt/detekt.yml`, `.editorconfig` |
| Tests | JUnit4, coroutines-test, Turbine, Truth, Robolectric, Compose UI test | |
| CI | GitHub Actions | `.github/workflows/ci.yml` |

## Platform versions

| Item | Where |
|------|-------|
| Gradle | `gradle/wrapper/gradle-wrapper.properties` |
| AGP, Kotlin, KSP | `gradle/libs.versions.toml` |
| compileSdk / targetSdk / minSdk | `gradle.properties` (`app.*`) |
| Java toolchain | 17 (convention in build scripts) |

## Upgrade rules

1. Bump AGP, Gradle, Kotlin and KSP together, and check the AGP ↔ Gradle compatibility table and Hilt/KSP support.
2. Compose BOM release notes list the minimum `compileSdk`.
3. Run the full pre-commit check. Read deprecation warnings and fix them in the same task.
4. Record the change below and in `CHANGELOG.md`.

## Change log of stack decisions

| Date | Change | Reason / ADR |
|------|--------|--------------|
| {{DATE}} | Initial stack | ADR 0002 |
