# {{APP_NAME}}

{{DESCRIPTION}}

## Tech

Kotlin · Jetpack Compose · Material 3 · Hilt · Room · Retrofit · Coroutines/Flow · Navigation Compose.
See [docs/TECH_STACK.md](docs/TECH_STACK.md). Layout: {{LAYOUT_SUMMARY_SHORT}}; see
[docs/PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md).

## Getting started

Requirements: Android Studio (latest stable), JDK 17+, Android SDK {{COMPILE_SDK}}.

```bash
./gradlew assembleDebug          # build
./gradlew testDebugUnitTest      # unit tests
./gradlew spotlessApply detekt lint   # format + static checks
```

Optional secrets go in `secrets.properties` (git-ignored), for example `API_BASE_URL=https://api.example.com/`.

## Documentation

| Doc | Purpose |
|-----|---------|
| [AGENTS.md](AGENTS.md) | Rules for AI agents and humans: commands, architecture, workflow |
| [docs/SPEC.md](docs/SPEC.md) | Product specification |
| [docs/TASKS.md](docs/TASKS.md) | Task list / roadmap |
| [docs/PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md) | Folder and module map |
| [docs/DOC_UPDATE_RULES.md](docs/DOC_UPDATE_RULES.md) | Which doc to update for each change |
| [docs/adr/](docs/adr/) | Architecture decision records |
| [docs/ASSETS.md](docs/ASSETS.md) | Icons, splash, branding |
| [docs/PRIVACY.md](docs/PRIVACY.md) | Permissions and Data safety |
| [docs/RELEASE.md](docs/RELEASE.md) | Release process |
| [CHANGELOG.md](CHANGELOG.md) | Release notes |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Commit and branch conventions |
