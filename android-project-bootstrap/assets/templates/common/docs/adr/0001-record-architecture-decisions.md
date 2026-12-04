# 0001. Record architecture decisions

- **Status**: Accepted
- **Date**: {{DATE}}

## Context

Both humans and AI agents work on this project. Agents have no memory between sessions, so decisions must be
written down where they will find them.

## Decision

Significant decisions are recorded as ADRs in `docs/adr/`, using `template.md`. `AGENTS.md` and
`docs/DOC_UPDATE_RULES.md` tell agents when to write one.

## Consequences

Decisions are discoverable and reviewable. Changing a decision requires a new ADR that supersedes the old one.
