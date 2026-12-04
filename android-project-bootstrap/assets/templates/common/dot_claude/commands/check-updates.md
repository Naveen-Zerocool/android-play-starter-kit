---
description: Check online for newer versions, Android guidance and Play policy changes, then propose updates
---

Follow "Keeping the project current" in `AGENTS.md`. Do not change any file until the user confirms.

1. Run `python tools/check_versions.py` and note every `UPDATE AVAILABLE` row.
2. For each update, read the release notes and check the compatibility rules in `docs/TECH_STACK.md`
   (AGP ↔ Gradle ↔ Android Studio, Hilt ↔ Kotlin metadata, KSP ↔ Kotlin, Compose BOM ↔ compileSdk).
3. Search the web and read the official sources for changes since the "Last checked" date in `docs/TECH_STACK.md`:
   - Android: behavior changes of the newest Android version, architecture/Compose guidance, edge-to-edge,
     16 KB page size (developer.android.com).
   - Google Play: target API level requirement and deadline, Developer Program Policy updates, Data safety,
     permission policies that apply to this app (play.google, support.google.com/googleplay/android-developer).
   - Industry standards: OWASP MASVS, WCAG 2.2, Kotlin coding conventions.
   If a source can't be reached, say so; don't fill the gap from memory.
4. Show the user one table: `# | Area | Current | Proposed | Why / source link | Risk`, including versions you
   recommend holding back and why. **Stop and wait for the user's answer.**
5. Apply only the approved items, only in this repository. Update `docs/TECH_STACK.md` (versions and "Last checked"
   date), `CHANGELOG.md` (`Changed` / `Security`), and add an ADR for policy-driven changes.
6. Run the pre-commit check from `AGENTS.md`, then make one commit, e.g. `build: update dependencies (<date>)`.
