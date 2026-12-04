# CLAUDE.md

@AGENTS.md

All project instructions for AI agents live in [AGENTS.md](AGENTS.md). Read it first, along with
[docs/PROJECT_STRUCTURE.md](docs/PROJECT_STRUCTURE.md) and [docs/DOC_UPDATE_RULES.md](docs/DOC_UPDATE_RULES.md).
Do not add rules here; add them to AGENTS.md so every agent sees them.

Claude-specific notes:
- Project slash commands live in `.claude/commands/` (`/add-feature`, `/add-screen`, `/update-docs`,
  `/check-updates`, `/release`).
- Shared permission settings are in `.claude/settings.json`. Personal overrides go in `.claude/settings.local.json` (git-ignored).
