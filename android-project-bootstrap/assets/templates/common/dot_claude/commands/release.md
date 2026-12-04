---
description: Prepare a release (version bump, changelog, tag)
argument-hint: <major|minor|patch or explicit X.Y.Z>
---

Prepare release: $ARGUMENTS

1. Read `docs/RELEASE.md` and its release checklist.
2. Compute the new version from `app.versionName` in `gradle.properties` and update it (the versionCode is derived automatically).
3. In `CHANGELOG.md`, move the `[Unreleased]` entries under `## [X.Y.Z] - YYYY-MM-DD`, leave an empty `[Unreleased]`
   section, and update the compare links.
4. Add a row to the release history table in `docs/RELEASE.md`.
5. Run `./gradlew spotlessCheck detekt lint testDebugUnitTest bundleRelease`. If signing is not configured, say so and
   run `assembleRelease` only if the user agrees.
6. Commit `chore(release): vX.Y.Z` and create the tag `vX.Y.Z`. Do **not** push unless the user asks.
