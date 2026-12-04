---
description: Add a new feature (screen(s) + ViewModel + data) following the project architecture
argument-hint: <feature name and short description>
---

Add the feature: $ARGUMENTS

1. Read `AGENTS.md`, `docs/PROJECT_STRUCTURE.md` ("Adding a feature") and the related user story in `docs/SPEC.md`.
   If the feature is not in the spec, add a user story with acceptance criteria first.
2. Create the feature by copying the pattern of the sample `home` feature: `XxxNavigation.kt` (route key + extensions),
   stateful + stateless `XxxScreen`, `XxxViewModel`, `XxxUiState`, plus a repository and data source if new data is needed.
3. Wire the navigation in the app's `AppNavHost`. Put all strings in `strings.xml`. Add previews.
4. Write unit tests for the ViewModel and the repository using fakes.
5. Update the docs per `docs/DOC_UPDATE_RULES.md` ("New feature" row): SPEC, CHANGELOG `[Unreleased] → Added`, TASKS,
   and PROJECT_STRUCTURE if a module or package was added.
6. Run `./gradlew spotlessApply detekt lint testDebugUnitTest assembleDebug`, then make one commit: `feat(<feature>): <summary>`.
