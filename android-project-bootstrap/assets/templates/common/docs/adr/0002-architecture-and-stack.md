# 0002. Architecture and tech stack

- **Status**: Accepted
- **Date**: {{DATE}}

## Context

We want an app that is maintainable, testable and consistent with Google's current guidance, and that AI agents can
extend predictably.

## Decision

- Follow Google's *Guide to app architecture*: UI layer (Compose + ViewModel + `StateFlow` UI state, unidirectional
  data flow), optional domain layer, and an offline-first data layer (repositories over Room, network sync).
- Stack: Kotlin, Jetpack Compose + Material 3, Hilt, Coroutines/Flow, type-safe Navigation Compose, Room, DataStore,
  Retrofit + OkHttp + kotlinx.serialization, Coil, Timber.
- Build: Gradle Kotlin DSL, version catalog, KSP (no kapt), configuration cache.
- Layout: {{LAYOUT_SUMMARY}}
- Quality: Spotless/ktlint, Detekt with Compose rules, Android Lint, unit tests with fakes, and GitHub Actions CI.

## Consequences

- One consistent pattern for every feature, documented in `AGENTS.md` and `docs/PROJECT_STRUCTURE.md`.
- Some boilerplate per screen (Navigation/Screen/ViewModel/UiState), accepted in exchange for testability.
- Upgrades must keep AGP/Kotlin/KSP/Hilt compatible; see `docs/TECH_STACK.md`.
