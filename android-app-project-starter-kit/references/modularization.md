# Modularization

## Choosing a layout

| Choose **single** when | Choose **multi** when |
|------------------------|------------------------|
| Prototype, utility, or MVP with 1–3 screens | 3+ features, or the app is expected to grow |
| One developer, fast iteration | Multiple developers/agents working in parallel |
| Build times are not a concern | You want enforced boundaries and faster incremental builds |

You can migrate from single to multi later. Keeping the `data/domain/ui` package split in single-module makes the move mechanical.

## Single-module layout

```
app/src/main/java/<package>/
├── <AppName>Application.kt, MainActivity.kt
├── navigation/        AppNavHost + route definitions
├── ui/theme/          Material 3 theme
├── ui/components/     shared composables
├── ui/<feature>/      Navigation, Screen, ViewModel, UiState per feature
├── domain/model/      immutable domain models
├── domain/usecase/    optional use cases
├── data/repository/   repository interfaces + implementations
├── data/local/        Room database, DAOs, entities
├── data/remote/       Retrofit API, DTOs
├── data/prefs/        DataStore
├── di/                Hilt modules
└── util/              small helpers (dispatchers, result helpers)
```

## Multi-module layout (Now in Android style)

```
app/                    Application, MainActivity, AppNavHost; depends on feature/* and core/*
build-logic/convention/ Gradle convention plugins (shared Android/Kotlin/Compose/Hilt config)
core/model/             pure Kotlin (JVM) domain models; no Android dependencies
core/common/            dispatchers, Result helpers, coroutine scopes (Android library, no UI)
core/database/          Room DB, DAOs, entities, DatabaseModule
core/network/           Retrofit/OkHttp, DTOs, NetworkModule
core/datastore/         Preferences DataStore + UserPreferences repository source
core/data/              repositories (interfaces + offline-first implementations), DataModule
core/designsystem/      theme, colors, typography, reusable UI-kit components (no feature knowledge)
core/ui/                composables that know domain models (cards, list items)
core/testing/           fakes, test rules (MainDispatcherRule), test data
feature/<name>/         one module per feature: Screen/ViewModel/UiState + navigation/
```

### Dependency rules

- `feature:*` may depend on `core:*` and **never on another feature**. Cross-feature navigation goes through lambdas
  wired in `app`.
- `core:data` depends on `core:database`, `core:network`, `core:datastore`, `core:model` and `core:common`.
- `core:designsystem` does not depend on `core:model`. `core:ui` may depend on both.
- `core:model` is a pure Kotlin/JVM module.
- Use `implementation` by default. Use `api` only when a module's public API exposes another module's types.

### Convention plugins (`build-logic/convention`)

| Plugin id | Applies |
|-----------|---------|
| `<slug>.android.application` | AGP application, compile/target/min SDK, Java toolchain, build types |
| `<slug>.android.application.compose` | Compose compiler plugin + BOM for the app |
| `<slug>.android.library` | AGP library + shared defaults |
| `<slug>.android.library.compose` | Compose for a library |
| `<slug>.android.feature` | library + compose + hilt + standard feature deps (core:ui, core:designsystem, lifecycle, navigation) |
| `<slug>.hilt` | Hilt + KSP |
| `<slug>.android.room` | Room + KSP + schema export directory |
| `<slug>.jvm.library` | pure Kotlin/JVM module |

### Adding a feature module

1. Create `feature/<name>/build.gradle.kts`:
   ```kotlin
   plugins { alias(libs.plugins.<slug>.android.feature) }
   android { namespace = "<package>.feature.<name>" }
   dependencies { implementation(projects.core.data) }
   ```
2. Add `include(":feature:<name>")` to `settings.gradle.kts`.
3. Create `navigation/<Name>Navigation.kt` with the route, `NavGraphBuilder.<name>Screen()` and `NavController.navigateTo<Name>()`.
4. Add `implementation(projects.feature.<name>)` in `app/build.gradle.kts` and wire it in `AppNavHost`.
5. Update `docs/PROJECT_STRUCTURE.md`, `docs/SPEC.md` and `CHANGELOG.md`.
