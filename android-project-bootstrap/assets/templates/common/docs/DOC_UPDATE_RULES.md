# Doc update rules: which file to update for what

Every agent and human follows this table. Doc updates go in the **same commit** as the change that caused them
(one task = one commit; see `AGENTS.md`). If a change matches several rows, apply all of them.

## The matrix

| Change | Update these files | Notes |
|--------|--------------------|-------|
| **New feature / user-visible behavior** | `docs/SPEC.md` (user story + acceptance criteria), `CHANGELOG.md` → `[Unreleased] / Added`, `docs/TASKS.md` | Add the spec entry *before* coding if it is missing |
| **Change to existing behavior** | `docs/SPEC.md`, `CHANGELOG.md` → `Changed` | |
| **Bug fix** | `CHANGELOG.md` → `Fixed`, a regression test | Mention the issue id if there is one |
| **Feature removed / deprecated** | `docs/SPEC.md`, `CHANGELOG.md` → `Removed` / `Deprecated` | |
| **New screen** | `docs/SPEC.md` (screens/flows section), `CHANGELOG.md` | |
| **New module, package or top-level folder** | `docs/PROJECT_STRUCTURE.md`, `settings.gradle.kts` (modules) | Keep the tree diagram accurate |
| **Architecture or pattern decision** (new library category, error-handling style, sync strategy…) | new `docs/adr/NNNN-title.md` (copy `docs/adr/template.md`) and the ADR index in `docs/adr/README.md` | Never edit an accepted ADR's decision; supersede it with a new one |
| **Dependency added / removed / upgraded** | `gradle/libs.versions.toml`, `docs/TECH_STACK.md`, `CHANGELOG.md` → `Changed` (or `Security`) | A new framework also needs an ADR |
| **AGP / Kotlin / Gradle / SDK level bump** | `libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, `gradle.properties` (`app.compileSdk`/`app.targetSdk`), `docs/TECH_STACK.md` | Bump compatible versions together |
| **Online update check** (versions, Android guidance, Play policy, standards; see `AGENTS.md` → Keeping the project current) | Only after the user confirms: the changed config/code files, `docs/TECH_STACK.md` ("Last checked" date), `CHANGELOG.md`, an ADR for policy-driven changes, `docs/RELEASE.md` for new Play deadlines | Never edit files outside this repository |
| **New permission, SDK, analytics, or any personal data collected/shared** | `docs/PRIVACY.md` (permissions table + Data safety section), `AndroidManifest.xml`, `CHANGELOG.md` | Must also be reflected in the Play Data safety form |
| **Branding: icon, colors, splash** | `branding/brand.json` and/or `branding/icon_foreground.path`, then re-run `generate_assets.py`, `docs/ASSETS.md` if the process changed, `CHANGELOG.md` → `Changed` | Never hand-edit generated assets |
| **Strings / new locale** | `res/values*/strings.xml`, `res/xml/locales_config.xml` (new locale), `docs/SPEC.md` (supported languages) | |
| **Database schema change** | Room entity + `@Database(version = n+1)` + a migration + a migration test, exported schema JSON in `schemas/`, `CHANGELOG.md` | Never use destructive migration in release |
| **API / backend contract change** | DTOs in the network layer, `docs/SPEC.md` (integrations section), `CHANGELOG.md` | |
| **Build, CI or tooling change** | the config file, `AGENTS.md` "Commands" table if a command changed, `CONTRIBUTING.md` if the workflow changed | |
| **New agent rule or convention** | `AGENTS.md` **only** (the pointer files `CLAUDE.md`, `GEMINI.md`, Copilot and Cursor stay thin) | |
| **Task started / finished** | `docs/TASKS.md` (move it to In progress / check it off) | Same commit as the work |
| **Release** | `gradle.properties` (`app.versionName`), `CHANGELOG.md` (move Unreleased → version + date), `docs/RELEASE.md` history, git tag `vX.Y.Z` | Use `/release` |
| **Security fix** | `CHANGELOG.md` → `Security`, `docs/PRIVACY.md` if data handling changed | |

## Formats

- **CHANGELOG.md**: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Sections: Added, Changed, Deprecated,
  Removed, Fixed, Security. Write each entry for users, in the past tense, one line.
- **SPEC.md**: user stories `As a <user>, I want <goal> so that <benefit>`, plus checklist acceptance criteria.
- **ADR**: Context → Decision → Consequences. Status: Proposed / Accepted / Superseded by NNNN.
- **TASKS.md**: checkbox list grouped by milestone. Each task is small enough for one commit.
- **Commits**: Conventional Commits. The type should match the CHANGELOG section (`feat` → Added, `fix` → Fixed, …).

## Never edit by hand

`app/src/main/res/mipmap-*`, `drawable/ic_launcher_*`, `drawable/ic_splash.xml`, `drawable/ic_stat_notification.xml`,
`values*/splash.xml`, `values/colors.xml`, `BrandColors.kt`, `branding/out/*`: these are generated from `branding/`.
`build/` folders are build output.
