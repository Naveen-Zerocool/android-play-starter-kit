# {{APP_NAME}}: Product specification

> Living document. Update it per `docs/DOC_UPDATE_RULES.md` whenever behavior changes.
> Last updated: {{DATE}}

## 1. Vision

{{DESCRIPTION}}

<!-- Agents: expand into 2–4 sentences: the problem, who has it, and how the app solves it. -->

## 2. Target users

- _Primary persona_: …
- _Secondary persona_: …

## 3. MVP scope

### Features (user stories)

#### F1. Home (sample, replace)
As a user, I want to see my items on the home screen, so that I can find what I need quickly.

Acceptance criteria:
- [ ] Shows a loading state, then the list of items.
- [ ] Shows an empty state with a call to action when there are no items.
- [ ] Shows an error message with a retry action when loading fails.

<!-- Agents: add F2…Fn from the interview, each with acceptance criteria. -->

### Non-goals (for MVP)

- …

## 4. Screens and navigation

| Screen | Route | Purpose |
|--------|-------|---------|
| Home | `HomeRoute` | Sample start screen |

## 5. Data and integrations

- Local storage: Room (offline-first), DataStore for preferences.
- Network/API: _describe the backend, auth and endpoints, or "none"_.

## 6. Non-functional requirements

- Min SDK {{MIN_SDK}}, phones first; must not break on tablets/foldables (adaptive layouts where it matters).
- Supported languages: English.
- Accessibility: TalkBack support, 48dp touch targets, WCAG AA contrast, dynamic font sizes.
- Performance: cold start under 1 s on a mid-range device; no jank on lists.
- Privacy: see `docs/PRIVACY.md`.

## 7. Open questions

- …
