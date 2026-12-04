# Changelog

All notable changes to this skill are documented here.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-04

### Added
- `android-project-bootstrap` skill with `SKILL.md` workflow and reference guides.
- Templates for single-module and multi-module (Now-in-Android style) Compose projects.
- Agent files: `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, Copilot and Cursor rules, `.claude/` commands.
- Docs: `PROJECT_STRUCTURE.md`, `DOC_UPDATE_RULES.md`, `SPEC.md`, `TASKS.md`, `TECH_STACK.md`, `ASSETS.md`,
  `PRIVACY.md`, `RELEASE.md`, ADRs.
- `scaffold.py`, `generate_assets.py` (adaptive/themed/legacy icons, Play icon, splash screen, notification icon)
  and `verify_structure.py`.
- Baseline versions checked against Google Maven / Maven Central on 2026-12-04: AGP 9.5.3, Kotlin 2.5.0,
  Gradle 9.9.3, Compose BOM 2026.12.00, compileSdk/targetSdk 37.
