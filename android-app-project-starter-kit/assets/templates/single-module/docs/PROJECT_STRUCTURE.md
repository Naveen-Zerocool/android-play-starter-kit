# Project structure: {{APP_NAME}} (single-module)

This file is the map of the repository for humans and AI agents. **Keep it accurate**: update it in the same commit
whenever you add, move or remove a folder, package or module (see `docs/DOC_UPDATE_RULES.md`).

Base package: `{{PACKAGE}}` → `app/src/main/java/{{PACKAGE_PATH}}/`

## Top level

```
.
├── AGENTS.md                  # rules for AI agents (single source of truth)
├── CLAUDE.md, GEMINI.md       # pointers to AGENTS.md
├── README.md, CHANGELOG.md, CONTRIBUTING.md
├── app/                       # the Android application module (all code lives here)
├── branding/                  # icon + color sources; generated outputs in branding/out/
├── config/detekt/detekt.yml   # static analysis config
├── tools/                     # check_versions.py (online version check), generate_assets.py (icons/splash)
├── docs/                      # SPEC, TASKS, PROJECT_STRUCTURE, DOC_UPDATE_RULES, ADRs, …
├── gradle/                    # libs.versions.toml (all versions), wrapper
├── .github/                   # CI workflow, PR template, Dependabot, Copilot instructions
├── .claude/                   # Claude Code shared settings + slash commands
├── .cursor/rules/             # Cursor rules (pointer to AGENTS.md)
├── build.gradle.kts           # root plugins, Spotless, Detekt
├── settings.gradle.kts        # repositories, module list
├── gradle.properties          # Gradle flags + app.versionName / SDK levels
└── secrets.properties.example # copy to secrets.properties (git-ignored)
```

## `app/src/main/java/{{PACKAGE_PATH}}/`

```
├── {{APP_CLASS}}Application.kt   # @HiltAndroidApp; Timber + StrictMode in debug
├── MainActivity.kt               # splash screen, edge-to-edge, sets AppTheme + AppNavHost
├── navigation/
│   └── AppNavHost.kt             # NavHost wiring all feature destinations
├── ui/
│   ├── theme/                    # AppTheme, AppTypography, Dimens, BrandColors (generated)
│   ├── components/               # reusable composables shared by features (EmptyState, …)
│   └── home/                     # sample feature: one package per feature
│       ├── HomeNavigation.kt     #   @Serializable HomeRoute + NavGraphBuilder/NavController extensions
│       ├── HomeScreen.kt         #   stateful HomeScreen(viewModel) + stateless HomeScreen(uiState, …) + previews
│       ├── HomeViewModel.kt      #   @HiltViewModel exposing StateFlow<HomeUiState>
│       └── HomeUiState.kt
├── domain/
│   ├── model/                    # immutable models the UI uses (Item)
│   └── usecase/                  # (create when needed) logic shared by several ViewModels
├── data/
│   ├── repository/               # ItemRepository interface + OfflineFirstItemRepository
│   ├── local/                    # Room: AppDatabase, DAOs, entities (+ mappers to domain)
│   ├── remote/                   # Retrofit API interfaces + @Serializable DTOs (+ mappers to entities)
│   └── prefs/                    # DataStore preferences
├── di/                           # Hilt modules: Database, Network, Data (bindings), Dispatchers
└── util/                         # Dispatcher qualifiers, suspendRunCatching
```

## Other source sets and resources

| Path | Contents |
|------|----------|
| `app/src/main/res/values/strings.xml` | All user-visible strings (prefix by feature: `home_…`, `common_…`) |
| `app/src/main/res/values/themes.xml` | Window theme `Theme.App` (UI styling is in Compose) |
| `app/src/main/res/values/splash.xml`, `values*/colors.xml`, `mipmap-*`, `drawable/ic_*` | **Generated** from `branding/`. Don't edit |
| `app/src/main/res/xml/` | network security, backup/data extraction rules, locales config |
| `app/src/test/java/…` | JVM unit tests + Robolectric Compose tests; fakes in `data/repository/Fake*`, rules in `testing/` |
| `app/src/androidTest/java/…` | Instrumented tests (device/emulator) |
| `app/schemas/` | Exported Room schemas (commit them; needed for migration tests) |

## Where to put new code

| I want to add… | Put it in |
|----------------|-----------|
| A new feature/screen | `ui/<feature>/` with `<Feature>Navigation.kt`, `<Feature>Screen.kt`, `<Feature>ViewModel.kt`, `<Feature>UiState.kt`; register it in `navigation/AppNavHost.kt` |
| A reusable composable | `ui/components/` |
| A domain model | `domain/model/` |
| Business logic used by 2+ ViewModels | `domain/usecase/<Verb><Noun>UseCase.kt` |
| A repository | `data/repository/` (interface + implementation) and bind it in `di/DataModule.kt` |
| A Room table | `data/local/` entity + DAO, register in `AppDatabase` (bump version + migration) |
| An API endpoint | `data/remote/` (Retrofit interface + DTOs) and provide it in `di/NetworkModule.kt` |
| A preference | `data/prefs/UserPreferencesDataSource.kt` |
| A test fake | `app/src/test/java/{{PACKAGE_PATH}}/data/repository/Fake<Name>Repository.kt` |
| A dependency | `gradle/libs.versions.toml`, then `app/build.gradle.kts` |

When the app outgrows one module (3+ features, several developers), migrate to the multi-module layout:
`ui/<feature>` becomes `feature/<feature>`, and `data/*` becomes `core/*`. Record that decision in an ADR.
