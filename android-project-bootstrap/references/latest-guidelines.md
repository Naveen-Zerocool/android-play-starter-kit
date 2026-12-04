# Checking the latest guidelines online

The skill's templates are a dated baseline. Before handing over a new project, and whenever the user asks to bring a
project up to date, check the sources below **online** (web search plus fetching the page; never answer from memory).
Focus on what changed **since the date in `docs/TECH_STACK.md` ("Last checked")** and on what applies to this app
(network, login, personal data, ads, kids, notifications, location, payments…).

Workflow: research → proposal table → **user confirms** → apply in the **project folder only** → record in
`docs/TECH_STACK.md`, `CHANGELOG.md` and an ADR. Never edit the skill; report stale baseline items to the user instead.

## 1. Build toolchain and versions

| What | Source |
|------|--------|
| All catalog versions, Gradle, SDK level | `python tools/check_versions.py` (in the project) |
| AGP release notes, AGP ↔ Gradle ↔ Studio compatibility | https://developer.android.com/build/releases/gradle-plugin |
| Android Studio releases | https://developer.android.com/studio/releases |
| SDK platforms (newest API level, minor levels) | https://developer.android.com/tools/releases/platforms |
| AndroidX release notes | https://developer.android.com/jetpack/androidx/versions |
| Compose BOM mapping | https://developer.android.com/develop/ui/compose/bom/bom-mapping |
| Kotlin releases | https://kotlinlang.org/docs/releases.html |
| KSP releases | https://github.com/google/ksp/releases |
| Hilt / Dagger releases (Kotlin metadata support) | https://github.com/google/dagger/releases |
| Gradle release notes | https://docs.gradle.org/current/release-notes.html |

## 2. Google Android guidance

| What | Source |
|------|--------|
| Behavior changes of the newest Android version (all apps / targeting it) | https://developer.android.com/about/versions |
| Guide to app architecture | https://developer.android.com/topic/architecture |
| Modularization | https://developer.android.com/topic/modularization |
| Compose and Material 3 | https://developer.android.com/develop/ui/compose |
| Edge-to-edge, predictive back | https://developer.android.com/develop/ui/views/layout/edge-to-edge |
| 16 KB memory page size | https://developer.android.com/guide/practices/page-sizes |
| App quality guidelines (core, large screens) | https://developer.android.com/docs/quality-guidelines/core-app-quality |
| Privacy and security | https://developer.android.com/privacy-and-security |
| Accessibility | https://developer.android.com/guide/topics/ui/accessibility |
| Reference app showing current patterns | https://github.com/android/nowinandroid |
| Announcements | https://android-developers.googleblog.com/ |

## 3. Google Play requirements and policy

| What | Source |
|------|--------|
| Target API level requirement and deadline | https://developer.android.com/google/play/requirements/target-sdk |
| Developer Program Policy (policy center) | https://play.google/developer-content-policy/ |
| Data safety section | https://support.google.com/googleplay/android-developer/answer/10787469 |
| Policy announcements / upcoming deadlines | https://support.google.com/googleplay/android-developer/ (search "policy updates") |
| App testing requirements for new personal developer accounts | Play Console Help: search "testing requirements for new personal developer accounts" |
| Permissions and sensitive APIs (location, SMS, photos, foreground services, exact alarms) | Play Console Help: "Permissions and APIs that access sensitive information" |
| Families / kids (only if the audience includes children) | Play Console Help: "Families policies" |

## 4. Industry standards

| What | Source |
|------|--------|
| Mobile app security (MASVS / MASTG) | https://mas.owasp.org/ |
| Accessibility (WCAG 2.2 AA as the target) | https://www.w3.org/WAI/standards-guidelines/wcag/ |
| Kotlin coding conventions | https://kotlinlang.org/docs/coding-conventions.html |
| Semantic Versioning, Keep a Changelog, Conventional Commits | https://semver.org · https://keepachangelog.com · https://www.conventionalcommits.org |

If a page cannot be reached, say so and mark that item as unverified; do not fill the gap from memory.

## What usually needs a change

- New stable SDK level → `app.compileSdk` (and `app.targetSdk` once the app is tested against the behavior changes).
- New Play target API deadline → record it in `docs/RELEASE.md`; plan the `targetSdk` bump before the deadline.
- New behavior changes (permissions, background work, intents, edge-to-edge, foreground services) → code/manifest
  changes plus an ADR.
- New Data safety or policy rules → `docs/PRIVACY.md` and the release checklist in `docs/RELEASE.md`.
- New library majors → only with the compatibility rules in `references/tech-stack.md` satisfied, and the build green.

## Proposal table (show it, then wait for the user)

| # | Area | Current (project) | Proposed | Why / source | Risk |
|---|------|-------------------|----------|--------------|------|
| 1 | Versions: compileSdk | 37.1 | 37.2 | newest stable platform (link) | low |
| 2 | Versions: Kotlin | 2.4.21 | keep | 2.5.0 not readable by Hilt yet (link) | — |
| 3 | Play policy | — | add item to RELEASE.md | target API deadline (link) | none |
