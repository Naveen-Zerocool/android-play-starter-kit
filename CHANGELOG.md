# Changelog

All notable changes to this skill are documented here.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- `scripts/check_versions.py`: read-only online report comparing a project's catalog, Gradle wrapper and
  compileSdk/targetSdk with Google Maven, Maven Central, the Gradle Plugin Portal, Gradle and Google's SDK index.
- `references/latest-guidelines.md`: official Android, Google Play and industry sources to check for every project.
- Companion skills: the agent checks whether Google's Android skills, Google's Firebase skills and Anthropic's
  kotlin-lsp plugin are available and suggests the missing ones with install commands and how to turn on auto-update for the
  Google marketplaces (`references/companion-skills.md`,
  plus a "Recommended agent tooling" section in the generated `AGENTS.md`). Nothing is installed without the user's yes.
- Generated projects get `tools/check_versions.py` and `tools/generate_assets.py`, a `/check-updates` command and a
  "Keeping the project current" section in `AGENTS.md`.

### Changed
- `SKILL.md` workflow: templates are a dated baseline; after scaffolding the agent must research online, propose
  changes in a table, wait for the user's confirmation and apply them to the project folder only.
- `scaffold.py` and `generate_assets.py` refuse to write inside the skill folder.
- Renamed the skill from `android-project-bootstrap` to `android-app-project-starter-kit` (folder and `name`).
  Reinstall it under the new folder name.

### Fixed
- `scaffold.py` creates the Gradle wrapper jar with `--no-validate-url`, so a slow connection to
  services.gradle.org no longer skips the jar.

## [1.0.0] - 2026-12-04

### Added
- `android-project-bootstrap` skill with `SKILL.md` workflow and reference guides.
- Templates for single-module and multi-module (Now-in-Android style) Compose projects.
- Agent files: `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, Copilot and Cursor rules, `.claude/` commands.
- Docs: `PROJECT_STRUCTURE.md`, `DOC_UPDATE_RULES.md`, `SPEC.md`, `TASKS.md`, `TECH_STACK.md`, `ASSETS.md`,
  `PRIVACY.md`, `RELEASE.md`, ADRs.
- `scaffold.py`, `generate_assets.py` (adaptive/themed/legacy icons, Play icon, splash screen, notification icon)
  and `verify_structure.py`.
- Baseline versions checked against Google Maven / Maven Central on 2026-12-04: AGP 9.5.3, Gradle 9.9.3,
  Compose BOM 2026.12.00, Hilt 2.61, KSP 2.3.15, compileSdk 37.1 / targetSdk 37. Kotlin is pinned to 2.4.21 because
  Hilt 2.61 cannot read Kotlin 2.5 metadata yet.
- `tools/sync_template_formatting.py` to copy ktlint formatting from a generated project back into the templates.
