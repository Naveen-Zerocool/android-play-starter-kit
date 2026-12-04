# Project structure: {{APP_NAME}} (multi-module)

This file is the map of the repository for humans and AI agents. **Keep it accurate**: update it in the same commit
whenever you add, move or remove a module, package or folder (see `docs/DOC_UPDATE_RULES.md`).

Base package: `{{PACKAGE}}`. Each module's namespace is `{{PACKAGE}}.<path>`, e.g. `{{PACKAGE}}.core.data` and
`{{PACKAGE}}.feature.home`.

## Top level

```
.
├── AGENTS.md                  # rules for AI agents (single source of truth)
├── CLAUDE.md, GEMINI.md       # pointers to AGENTS.md
├── README.md, CHANGELOG.md, CONTRIBUTING.md
├── app/                       # application module: Application, MainActivity, AppNavHost, launcher assets
├── build-logic/               # included build with Gradle convention plugins (shared module config)
├── core/                      # shared libraries (model, data, database, network, UI kit, …)
├── feature/                   # one module per feature (UI + ViewModel)
├── branding/                  # icon + color sources; generated outputs in branding/out/
├── config/detekt/detekt.yml   # static analysis config
├── tools/                     # check_versions.py (online version check), generate_assets.py (icons/splash)
├── docs/                      # SPEC, TASKS, PROJECT_STRUCTURE, DOC_UPDATE_RULES, ADRs, …
├── gradle/                    # libs.versions.toml (all versions + convention plugin ids), wrapper
├── .github/ .claude/ .cursor/ # CI + agent configuration
├── build.gradle.kts           # root: plugin versions (apply false), Spotless, Detekt
├── settings.gradle.kts        # module list, includeBuild("build-logic"), type-safe project accessors
└── gradle.properties          # Gradle flags + app.versionName / SDK levels
```

## Modules

| Module | Type (convention plugin) | Contains | May depend on |
|--------|--------------------------|----------|---------------|
| `:app` | `{{PROJECT_SLUG}}.android.application` (+ compose, hilt) | `{{APP_CLASS}}Application`, `MainActivity`, `navigation/AppNavHost.kt`, launcher icon/splash resources | everything |
| `:feature:home` | `{{PROJECT_SLUG}}.android.feature` | sample feature: `HomeScreen`, `HomeViewModel`, `HomeUiState`, `navigation/HomeNavigation.kt`, its strings | `core:*` only |
| `:core:model` | `{{PROJECT_SLUG}}.jvm.library` | immutable domain models (`Item`), pure Kotlin | nothing |
| `:core:common` | `android.library` + `hilt` | dispatcher qualifiers + module, `suspendRunCatching` | nothing |
| `:core:database` | `android.library` + `android.room` + `hilt` | `AppDatabase`, DAOs, entities, `DatabaseModule`; schemas in `core/database/schemas/` | `core:model` |
| `:core:network` | `android.library` + `hilt` | Retrofit APIs, `@Serializable` DTOs, `NetworkModule`, `BuildConfig.API_BASE_URL` | `core:common` |
| `:core:datastore` | `android.library` + `hilt` | DataStore preferences (`UserPreferencesDataSource`, `DataStoreModule`) | `core:common` |
| `:core:data` | `android.library` + `hilt` | repository interfaces + `OfflineFirst*` implementations, DTO/entity mappers, `DataModule` | `core:model`, `core:common`, `core:database`, `core:network`, `core:datastore` |
| `:core:designsystem` | `android.library.compose` | `AppTheme`, typography, `Dimens`, `BrandColors` (generated), UI-kit components (`EmptyState`) | nothing |
| `:core:ui` | `android.library.compose` | composables that know domain models (`ItemListItem`) | `core:model`, `core:designsystem` |
| `:core:testing` | `android.library` | test helpers: `MainDispatcherRule`, fakes (`FakeItemRepository`) | `core:data`, `core:model` |

Dependency rules: features never depend on other features, `core:model` stays pure Kotlin, and `core:designsystem`
never depends on `core:model`.

## build-logic/convention

```
build-logic/
├── settings.gradle.kts                  # uses ../gradle/libs.versions.toml as `libs`
└── convention/
    ├── build.gradle.kts                 # registers the plugin ids below
    └── src/main/kotlin/
        ├── AndroidApplicationConventionPlugin.kt         # {{PROJECT_SLUG}}.android.application
        ├── AndroidApplicationComposeConventionPlugin.kt  # {{PROJECT_SLUG}}.android.application.compose
        ├── AndroidLibraryConventionPlugin.kt             # {{PROJECT_SLUG}}.android.library
        ├── AndroidLibraryComposeConventionPlugin.kt      # {{PROJECT_SLUG}}.android.library.compose
        ├── AndroidFeatureConventionPlugin.kt             # {{PROJECT_SLUG}}.android.feature
        ├── AndroidRoomConventionPlugin.kt                # {{PROJECT_SLUG}}.android.room
        ├── HiltConventionPlugin.kt                       # {{PROJECT_SLUG}}.hilt
        ├── JvmLibraryConventionPlugin.kt                 # {{PROJECT_SLUG}}.jvm.library
        └── {{PACKAGE_PATH}}/buildlogic/            # shared helpers (SDK levels, Kotlin options, Compose, libs accessor)
```

## Package layout inside a module

`<module>/src/main/java/{{PACKAGE_PATH}}/<module path>/…`, e.g.
`feature/home/src/main/java/{{PACKAGE_PATH}}/feature/home/HomeScreen.kt`. Tests go in `src/test` (JVM and
Robolectric) and `src/androidTest` (device).

## Where to put new code

| I want to add… | Put it in |
|----------------|-----------|
| A new feature | new module `feature/<name>/` (see "Adding a feature module" below) |
| A screen in an existing feature | `feature/<name>/` + its `navigation/<Name>Navigation.kt` |
| A domain model | `core/model` |
| A repository | `core/data/.../repository/` (interface + `OfflineFirst*` impl), bind in `core/data/.../di/DataModule.kt` |
| A Room table | `core/database` (entity + DAO, register in `AppDatabase`, bump version + migration) |
| An API endpoint | `core/network` (Retrofit interface + DTOs), mapper in `core/data` |
| A preference | `core/datastore` |
| A reusable UI-kit component (no domain knowledge) | `core/designsystem/.../component/` |
| A composable that renders a domain model | `core/ui` |
| A test fake or rule | `core/testing` |
| A use case shared by features | create `core/domain` (android.library + hilt) and document it here |
| Shared build configuration | a convention plugin in `build-logic/convention` (never copy-paste build blocks) |
| A dependency | `gradle/libs.versions.toml`, then the module's `build.gradle.kts` |

## Adding a feature module

1. Create `feature/<name>/build.gradle.kts`:
   ```kotlin
   plugins { alias(libs.plugins.{{PROJECT_SLUG}}.android.feature) }
   android { namespace = "{{PACKAGE}}.feature.<name>" }
   dependencies { implementation(projects.core.data) }
   ```
2. Add `include(":feature:<name>")` to `settings.gradle.kts`.
3. Copy the structure of `feature/home`: `<Name>Screen.kt`, `<Name>ViewModel.kt`, `<Name>UiState.kt`,
   `navigation/<Name>Navigation.kt`, `src/main/res/values/strings.xml`, and tests.
4. Add `implementation(projects.feature.<name>)` to `app/build.gradle.kts` and register it in `AppNavHost`.
5. Update this file, `docs/SPEC.md`, `docs/TASKS.md` and `CHANGELOG.md`.
