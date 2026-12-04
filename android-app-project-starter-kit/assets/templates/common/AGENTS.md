# AGENTS.md — {{APP_NAME}}

This is the **single source of truth for AI coding agents** (Claude Code, Codex, Gemini, Copilot, Cursor, …) working in
this repository. `CLAUDE.md`, `GEMINI.md`, `.github/copilot-instructions.md` and `.cursor/rules/project.mdc` only point
here. If you change a rule, change it **here**.

## Project summary

- **App**: {{APP_NAME}}: {{DESCRIPTION}}
- **Application id / base package**: `{{PACKAGE}}`
- **Layout**: {{LAYOUT_SUMMARY}}
- **Min SDK** {{MIN_SDK}} · **Target/compile SDK**: see `gradle.properties`
- **Product spec**: [`docs/SPEC.md`](docs/SPEC.md) · **Current tasks**: [`docs/TASKS.md`](docs/TASKS.md)

<!-- Agents: during bootstrap, complete this section with target users and the MVP scope summary. -->

## Read before you start

1. [`docs/PROJECT_STRUCTURE.md`](docs/PROJECT_STRUCTURE.md): where everything lives and where new code goes.
2. [`docs/DOC_UPDATE_RULES.md`](docs/DOC_UPDATE_RULES.md): **which files to update for every kind of change**.
3. [`docs/SPEC.md`](docs/SPEC.md) and [`docs/TASKS.md`](docs/TASKS.md): what to build and in what order.
4. [`docs/adr/`](docs/adr/): decisions already made. Don't contradict them without writing a new ADR.

## Commands

| Purpose | Command (use `gradlew.bat` on Windows cmd/PowerShell) |
|---------|-------------------------------------------------------|
| Build debug APK | `./gradlew assembleDebug` |
| Unit tests | `./gradlew testDebugUnitTest` |
| Instrumented tests | `./gradlew connectedDebugAndroidTest` (needs device/emulator) |
| Format | `./gradlew spotlessApply` |
| Static checks | `./gradlew spotlessCheck detekt lint` |
| **Pre-commit check (run before every commit)** | `./gradlew spotlessApply detekt lint testDebugUnitTest assembleDebug` |
| Release bundle | `./gradlew bundleRelease` |
| Regenerate icons/splash | `python tools/generate_assets.py --project .` (see `docs/ASSETS.md`) |
| Check for newer versions (read-only) | `python tools/check_versions.py` |

## Keeping the project current

The project started from a dated boilerplate. Versions, SDK levels and platform rules move fast, so:

1. **Check online, not from memory.** Before upgrading anything, or when asked to "update"/"check for updates", run
   `python tools/check_versions.py` and research the official sources (Android developer docs and behavior changes,
   AGP/Gradle compatibility, Google Play target-API, Data safety and policy updates, OWASP MASVS, WCAG). Use the
   `/check-updates` command if your agent supports it.
2. **Propose, then wait.** Show the user a table (area · current · proposed · why/source link · risk), including the
   versions you are holding back and why. Change nothing until the user confirms.
3. **Apply only what was approved, in this repository only.** Never edit files outside this project folder (for
   example the boilerplate/skill it was generated from).
4. **Record it**: `docs/TECH_STACK.md` (versions + "Last checked" date), `CHANGELOG.md`, and an ADR for
   policy-driven or significant changes. Bump compatible versions together and run the pre-commit check.

## Recommended agent tooling

These official add-ons make agents better at this project. If one is missing from your session, suggest it to the
user once (never install it without their yes):

| Add-on | Install (Claude Code) |
|--------|-----------------------|
| Android skills (Google) | `/plugin marketplace add android/skills`, then `/plugin install android-skills@android-skills` |
| Firebase skills (Google) | `/plugin marketplace add firebase/agent-skills`, then `/plugin install firebase@firebase` |
| kotlin-lsp (Anthropic) | install JetBrains' `kotlin-lsp` on PATH, then `/plugin marketplace add anthropics/claude-plugins-official` and `/plugin install kotlin-lsp@claude-plugins-official` |

Auto-update is on by default only for Anthropic's marketplace. Suggest the user turn it on for the Google ones:
`/plugin` → Marketplaces → `android-skills` / `firebase` → enable auto-update (it's the user's setting; don't change it
for them). Manual update: `claude plugin update <plugin>@<marketplace>`.

Other agents: see https://developer.android.com/tools/agents/android-skills and
https://firebase.google.com/docs/ai-assistance/agent-skills. If a command has changed, check those pages online.

## Architecture rules (non-negotiable)

- **MVVM + unidirectional data flow.** Each screen has a stateful `XxxScreen(viewModel = hiltViewModel())` overload
  (collects state) and a stateless `XxxScreen(uiState, onXxx…)` overload (previews/tests). The ViewModel exposes one
  `StateFlow<XxxUiState>`. `XxxRoute` is the `@Serializable` navigation key in `XxxNavigation.kt`.
- **Layers**: UI → (optional domain use cases) → data repositories → data sources (Room / Retrofit / DataStore).
  The UI never touches DAOs, Retrofit or DataStore directly.
- **Offline-first**: repositories expose `Flow` from Room as the single source of truth and sync the network into it.
- **Hilt** for DI (`@HiltViewModel`, `@Inject constructor`, `@Binds` for interfaces). No manual singletons.
- **Coroutines/Flow** only. No LiveData, RxJava, `GlobalScope` or `runBlocking` in production code. Inject dispatchers.
- **Type-safe Navigation Compose** with `@Serializable` routes. Pass IDs, not objects.
- **Compose + Material 3** only for UI. Colors and type come from `MaterialTheme`; strings come from `strings.xml`.
- **Dependencies** only through `gradle/libs.versions.toml`. Don't add a new library without recording it
  (see DOC_UPDATE_RULES).
{{LAYOUT_RULES}}

## Coding conventions

- Kotlin style per `.editorconfig` (ktlint via Spotless) and `config/detekt/detekt.yml`. No `!!`, no wildcard imports.
- Names: `XxxRepository` / `OfflineFirstXxxRepository`, `XxxDao`, `XxxEntity`, `NetworkXxx`, `XxxViewModel`,
  `XxxUiState`, `XxxScreen`, `XxxRoute` (navigation key), `XxxNavigation.kt`.
- Every public composable takes `modifier: Modifier = Modifier`. Each screen gets light/dark previews.
- Accessibility: content descriptions, 48dp touch targets, contrast. RTL-safe (`start`/`end`).
- Never commit secrets. Use `secrets.properties` (git-ignored) → `BuildConfig`.

## Testing

- Fakes over mocks. New ViewModel or repository logic gets unit tests (JUnit4 + coroutines-test + Turbine + Truth).
- Every bug fix includes a regression test.
- See the existing tests next to the sample `home` feature for the pattern.

## Workflow: one task = one commit

1. Pick the next task in `docs/TASKS.md` (or the user's request). Keep the change focused on that one task.
2. Implement it following the rules above.
3. **Update the docs that `docs/DOC_UPDATE_RULES.md` requires** for this kind of change (at minimum the
   `CHANGELOG.md` `[Unreleased]` section for user-visible changes, and the task's checkbox in `docs/TASKS.md`).
4. Run the pre-commit check command. Everything must pass. If you could not run it, say so in your reply.
5. Commit **once per task** with a [Conventional Commit](https://www.conventionalcommits.org) message:
   `feat(scope): …`, `fix: …`, `docs: …`, `refactor: …`, `test: …`, `build: …`, `ci: …`, `chore: …`, `perf: …`.
   Code, tests and doc updates for the task go in the **same** commit.
6. Never commit `local.properties`, `secrets.properties`, `keystore.properties`, keystores or `build/` output.
   Never force-push `main`, and never rewrite published history.

## Definition of done

- [ ] Code follows the architecture and conventions above
- [ ] Tests added or updated, and the pre-commit check passes
- [ ] Docs updated per `docs/DOC_UPDATE_RULES.md`
- [ ] No new warnings, hardcoded strings or secrets
- [ ] One Conventional Commit for the task

## Don'ts

- Don't edit generated assets by hand (`mipmap-*`, `ic_launcher_*`, `splash.xml`, `BrandColors.kt`). Edit
  `branding/` and regenerate.
- Don't bump the AGP/Kotlin/Gradle versions alone, or without the user's confirmation. Check the compatibility notes in
  `docs/TECH_STACK.md` and update them all together.
- Don't disable lint/detekt rules to make a build pass. Fix the cause, or suppress locally with a comment that explains why.
- Don't create new top-level folders or modules without updating `docs/PROJECT_STRUCTURE.md`.
