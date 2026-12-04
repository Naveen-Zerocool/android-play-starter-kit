# android-app-project-starter-kit — an AI-agent skill for new Android apps

A reusable **Agent Skill** that bootstraps a production-ready Android project the same way every time:

- **Verified**: both layouts are generated and built with the exact CI command
  (`spotlessCheck detekt lint testDebugUnitTest assembleDebug`): no compiler warnings, no lint issues, tests green.
- **Modern stack**: Kotlin, Jetpack Compose + Material 3, Hilt, Room, Retrofit + kotlinx.serialization,
  Coroutines/Flow, type-safe Navigation Compose, DataStore, version catalog, KSP, Detekt, Spotless/ktlint,
  JUnit/Turbine/Robolectric/Compose UI tests, GitHub Actions CI.
- **Your choice of layout**: single-module (`:app` with `data/domain/ui` packages) or multi-module
  (Now-in-Android style `app`, `core:*`, `feature:*` and `build-logic` convention plugins).
- **Agent-ready from day one**: `AGENTS.md` as the single source of truth, plus thin `CLAUDE.md`, `GEMINI.md`,
  `.github/copilot-instructions.md` and `.cursor/rules/project.mdc` that point to it.
- **Self-documenting**: `docs/PROJECT_STRUCTURE.md` explains where everything lives, and
  `docs/DOC_UPDATE_RULES.md` tells every agent which files to update for each kind of change
  (CHANGELOG, SPEC, TASKS, ADRs, PRIVACY, ASSETS…).
- **Branding & assets**: adaptive + themed (monochrome) launcher icon, legacy icons for every density,
  512×512 Play Store icon, Android 12+ splash screen, notification icon and brand colors, all generated
  from one editable `branding/` folder.
- **Always current, with your OK**: the templates are only a dated baseline. For every project the agent runs
  `tools/check_versions.py` and researches the latest Google Android guidance, Google Play policy and industry
  standards online, shows you a proposal table, and applies only what you confirm.
- **The skill stays untouched**: all changes go into the generated project. The scripts refuse to write into the
  skill folder, and the project gets its own copies of the tools in `tools/`.
- **Suggests companion skills**: if Google's Android skills, Google's Firebase skills or the kotlin-lsp plugin are
  missing, the agent offers their install commands (it never installs them without your OK).
- **Git discipline**: the project is initialised with git, and agents are told to make one Conventional Commit per task.

## Repository layout

```
.
├── README.md                     # this file
├── CHANGELOG.md                  # changes to the skill itself
├── LICENSE
├── tools/                        # maintainer scripts (not part of the installed skill)
└── android-app-project-starter-kit/    # ← the installable skill
    ├── SKILL.md                  # entry point the agent reads
    ├── scripts/                  # scaffold.py, check_versions.py, generate_assets.py, verify_structure.py
    ├── references/               # best-practice guides loaded on demand
    └── assets/templates/         # common/, single-module/, multi-module/ project templates
```

## Install

The skill folder follows the open [Agent Skills](https://agentskills.io) format (`SKILL.md` with YAML
front matter), so it works with any agent that supports skills.

| Agent | Install location |
|-------|------------------|
| Claude Code (personal) | `~/.claude/skills/android-app-project-starter-kit/` |
| Claude Code (one repo) | `<repo>/.claude/skills/android-app-project-starter-kit/` |
| OpenAI Codex CLI | `~/.codex/skills/android-app-project-starter-kit/` |
| Gemini CLI / others | the agent's skills directory, or point the agent at `SKILL.md` |

```powershell
# Windows (PowerShell): copy the skill into your personal Claude Code skills folder
Copy-Item -Recurse -Force .\android-app-project-starter-kit "$HOME\.claude\skills\android-app-project-starter-kit"
```

```bash
# macOS / Linux
mkdir -p ~/.claude/skills && cp -R android-app-project-starter-kit ~/.claude/skills/
```

Or symlink it, so a `git pull` here updates every agent at once.

## Use

Ask your agent something like:

> Create a new Android app called "Habit Hero" for tracking daily habits.

The agent will interview you (name, package, features, layout, colors, icon idea, …) and scaffold the project from
the baseline. It then checks online for the latest versions, Android guidance and Play policy, **asks you to confirm**
the proposed changes, applies them to the project only, generates icons and the splash screen, verifies the
structure and makes the first git commit.

You can also run the scripts directly:

```bash
python android-app-project-starter-kit/scripts/scaffold.py --name "Habit Hero" --package com.example.habithero \
    --dir ../HabitHero --layout multi --description "Track daily habits"
cd ../HabitHero
python tools/check_versions.py            # read-only report of newer versions
python tools/generate_assets.py --project .
cd -
python android-app-project-starter-kit/scripts/verify_structure.py --project ../HabitHero
```

Requirements: Python 3.9+. Pillow is optional; without it only the vector icons are generated.
To build the generated project you need JDK 17+ and the Android SDK.

## Maintaining the skill

- **Versions**: `assets/templates/common/gradle/libs.versions.toml` is a dated baseline (see `CHANGELOG.md`). Agents
  update each *project* after your confirmation and never edit the skill; when they report stale baseline items,
  bump them here yourself (`check_versions.py --project <sample>` helps), add a CHANGELOG entry and re-run the
  verification below.
- **Kotlin templates** must pass `spotlessCheck`. After editing them, generate a sample project, run
  `./gradlew spotlessApply` in it, and copy the formatting back:
  ```bash
  python tools/sync_template_formatting.py --project <sample> --layout single --name "Habit Hero" --package com.example.habithero
  ```
  `scaffold.py` re-sorts imports for each user's package, so the import order in the templates doesn't matter.
- **Verification** (run for `--layout single` and `--layout multi`, preferably with a non-`com.` package):
  ```bash
  python android-app-project-starter-kit/scripts/scaffold.py --name "Acme Notes" --package org.acme.notes --dir <tmp>/Acme --layout multi
  python android-app-project-starter-kit/scripts/verify_structure.py --project <tmp>/Acme
  cd <tmp>/Acme && ./gradlew spotlessCheck detekt lint testDebugUnitTest assembleDebug
  ```
