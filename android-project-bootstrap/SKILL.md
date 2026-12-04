---
name: android-project-bootstrap
description: Creates a new, production-ready Android app project from scratch following current Google guidance and industry best practices (Kotlin, Jetpack Compose + Material 3, Hilt, Room, Retrofit, Coroutines/Flow, type-safe Navigation, version catalog, Detekt/Spotless, tests, GitHub Actions CI). Interviews the user about the app, scaffolds a single-module or multi-module (Now-in-Android style) structure, generates the launcher icon in every size (adaptive, themed, legacy, Play Store 512px), splash screen and notification icon, writes AGENTS.md / CLAUDE.md / GEMINI.md / Copilot / Cursor agent files, PROJECT_STRUCTURE.md, DOC_UPDATE_RULES.md (which file to update for what), SPEC, CHANGELOG, TASKS and ADRs, then initializes git. Use when the user wants to create, start, bootstrap, scaffold or set up a new Android app or Android project, or asks for an Android boilerplate/template. Not for iOS, KMP-only, or adding features to an existing app.
---

# Android Project Bootstrap

Create a new Android app that is consistent across all of the user's projects and ready for AI agents to work on.
Scripts live in `scripts/` (relative to this file), templates in `assets/templates/`, and deeper guidance in
`references/`. Read a reference file only when the step below points to it.

Use `python` (or `python3`) for every script. All scripts use only the standard library, except
`generate_assets.py`, which uses Pillow for PNG/WebP output when it is installed.

## Step 1 — Interview the user

Ask these questions in **one** message, offering the recommended default in brackets, so the user can answer
quickly or just say "defaults". Skip anything they already told you.

1. **App name** and **application id / package** [`com.<owner>.<appname>` in lowercase].
2. **One-line pitch**, **target users**, and the **core features / MVP scope** (3–7 bullets). These feed `docs/SPEC.md`.
3. **Module layout**: `single` (one `:app` module, good for small apps and prototypes) or
   `multi` (`app` + `core:*` + `feature:*` + `build-logic`, good for apps that will grow or have a team) [recommend
   `multi` if the MVP has 3 or more features or several data sources, otherwise `single`]. See `references/modularization.md`.
4. **Min SDK** [26]. Target/compile SDK always use the latest stable SDK.
5. **Brand**: primary color (hex) and mood/style (e.g. calm, playful, professional), or "propose one". Dark-mode
   splash color [derived automatically].
6. **Icon concept**: what the icon should show (an object, a symbol, or the initial letter) [Claude proposes one
   from the app concept].
7. **Other needs**: languages/locales [English], works offline? needs network/API? needs login? [defaults: offline-first,
   network yes, no login].
8. **Output folder** [a sibling folder of the current directory, named after the app in PascalCase].

Wait for the answers before generating anything.

## Step 2 — Check the latest stable versions

The template's `libs.versions.toml` is a dated baseline (see the date in its header). Before scaffolding, check the
current **stable** versions, using a web search or the Google Maven / Maven Central `maven-metadata.xml` files:
AGP, Kotlin, KSP, Gradle, Compose BOM, compileSdk/targetSdk, and the AndroidX/Hilt/Room/Retrofit/OkHttp libraries.
`references/tech-stack.md` lists exactly where to look and the compatibility rules (for example, Hilt has to support
the AGP version, and KSP has to support the Kotlin version). Note the versions; you will apply them in Step 5.

## Step 3 — Scaffold

```bash
python scripts/scaffold.py --name "<App Name>" --package <app.id> --dir <output-folder> \
    --layout <single|multi> --min-sdk <26> --compile-sdk <37.1> --description "<one-line pitch>"
```

The script:
- copies `assets/templates/common` plus the layout folder and fills the `{{PLACEHOLDERS}}`;
- turns `__package__` path segments into package directories and sorts Kotlin imports for the real package (so
  `spotlessCheck` passes);
- creates `gradle/wrapper/gradle-wrapper.jar` by running `gradle wrapper` in a temporary folder, using `gradle` from
  PATH or the newest distribution in `~/.gradle/wrapper/dists`;
- runs `generate_assets.py` once with the default brand, so the project builds immediately.

It refuses to write into a non-empty folder unless `--force` is given. Never use `--force` on a folder that has user
work in it without asking. `--compile-sdk` accepts a minor API level (`37.1`); `targetSdk` gets the major level.

## Step 4 — Branding and assets

1. Edit `<project>/branding/brand.json`: colors (`primary`, `secondary`, `tertiary`, `icon_background`,
   `splash_background_light`, `splash_background_dark`), app name and icon style. Pick accessible colors: the icon
   glyph is white on `icon_background`, so keep a contrast ratio of 3:1 or higher.
2. Design the icon glyph in `<project>/branding/icon_foreground.path`. It is SVG/Android `pathData` on a **108×108**
   canvas. Keep all drawing inside the **centered 66×66 safe zone** (x and y from 21 to 87); for a bold launcher look,
   use roughly 24–84. Allowed commands are `M L H V C S Q T Z` (upper or lower case); `A` (arcs) is **not allowed**, so
   write circles as 4 cubic curves. Make it simple, bold, recognisable at 48 px and a single color. Use even-odd fill
   (`"fill_type": "evenOdd"` in brand.json) to cut holes. See `references/branding-assets.md` for glyph recipes.
3. Re-run the generator:
   ```bash
   python scripts/generate_assets.py --project <output-folder>
   ```
   This writes the adaptive and monochrome (themed) launcher icons, legacy `mipmap-*dpi` WebP icons in every density,
   `branding/out/play_store_icon_512.png`, the splash-screen theme, the notification icon, and the brand colors in
   `colors.xml` and `BrandColors.kt`. It warns if the glyph leaves the safe zone or the contrast is too low. If Pillow is missing, ask the user before running `pip install pillow`. If
   they decline, the script still writes every vector/XML asset and lists the raster files it skipped.
4. Open `branding/out/preview.png` with your image viewer/Read tool and check that the icon looks right. Iterate on
   the path if needed.

## Step 5 — Fill in project content

- Apply the versions from Step 2 to `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties` and the
  `compileSdk`/`targetSdk` values (`gradle.properties` → `app.compileSdk`, `app.targetSdk`). Update the "Last checked"
  date and record the bumps in `docs/TECH_STACK.md`.
- `docs/SPEC.md`: write the product vision, users, MVP features as user stories with acceptance criteria, and the
  non-goals, all from the interview.
- `docs/TASKS.md`: break the MVP into small, ordered tasks (one commit each).
- `AGENTS.md`: complete the "Project summary" section. Keep the rest. `README.md`: complete the description.
- Remove whatever the user does not need. For example, with no network, delete the network module or package and its
  dependencies, the INTERNET permission and `network_security_config.xml`, then update `PROJECT_STRUCTURE.md` to match.

## Step 6 — Verification

1. Gradle wrapper jar: `scaffold.py` reports whether it created one. If it was skipped because no Gradle was found,
   tell the user to open the folder in Android Studio once (sync creates the jar), or to run `gradle wrapper` there.
   If you changed the Gradle version in Step 5, also update `distributionUrl` in `gradle-wrapper.properties`.
2. `python scripts/verify_structure.py --project <output-folder>`: this checks the required files, that no
   placeholders are left, the icon densities and the agent files. Fix any errors it reports.
3. If the wrapper exists and an Android SDK is installed (`ANDROID_HOME` or `local.properties`), run
   `./gradlew spotlessApply` and then the CI command
   `./gradlew spotlessCheck detekt lint testDebugUnitTest assembleDebug` (on Windows use `gradlew.bat`). Fix any
   failures. The first run downloads dependencies and takes a few minutes, so run it in the background if your tool
   has a timeout. If you cannot build, say so plainly in your summary; do not claim the build passed.

### Troubleshooting

| Symptom | Fix |
|---------|-----|
| `checkDebugAarMetadata`: "requires … compile against version 37.1" | Set `app.compileSdk` in `gradle.properties` to the level it names |
| `hiltJavaCompile…`: "Metadata instance has version X, maximum supported version is Y" | Hilt does not support that Kotlin yet: use the newest Kotlin Y.x in `libs.versions.toml` |
| Robolectric: "Failed to fetch maven artifact … PKIX path building failed" | A proxy or antivirus is intercepting HTTPS. Have the test JVM trust the OS store, e.g. set `JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStoreType=Windows-ROOT` on Windows (`KeychainStore` on macOS) |
| `spotlessCheck` fails after you edit code | Run `./gradlew spotlessApply` |
| SDK location not found | Create `local.properties` with `sdk.dir=…`, or set `ANDROID_HOME` |

## Step 7 — Git

```bash
git init -b main
git add -A
git commit -m "chore: bootstrap project from android-project-bootstrap skill"
```

Before committing, check that `.gitignore` covers `local.properties`, `*.jks`/`*.keystore`, `build/`, `.gradle/`,
`.idea/` (except shared configs) and `keystore.properties`. From then on, the **commit-per-task rule** in `AGENTS.md`
applies to every agent: one logical task = one Conventional Commit, with docs updated and checks run before the commit.

## Step 8 — Report

Tell the user, briefly:
- the folder, the layout and the key versions;
- what was generated (agent files, docs, icons and splash, CI);
- what was verified and what was not (for example, "build not run: no Android SDK found");
- next steps: open in Android Studio, add `local.properties` if needed, and start on the first task in `docs/TASKS.md`.

## Rules while using this skill

- Follow `references/architecture.md` and `references/code-style.md` for any code you add or change.
- Every agent-facing statement in the generated docs must be true for the generated tree. After removing or adding
  modules or packages, update `docs/PROJECT_STRUCTURE.md` and `docs/DOC_UPDATE_RULES.md`.
- Never put secrets, keystores or real API keys in the project. Use `local.properties`/`secrets.properties` (ignored by
  git) and `BuildConfig` fields, as described in `references/security-privacy.md`.
- Do not add libraries beyond the documented stack without the user's agreement. If one is added, record it in
  `docs/TECH_STACK.md` and an ADR.

## Reference index

| File | Read when |
|------|-----------|
| `references/architecture.md` | writing any app code; explaining layers, UDF, state |
| `references/modularization.md` | choosing the layout; adding modules |
| `references/tech-stack.md` | checking or bumping versions; adding a dependency |
| `references/code-style.md` | writing Kotlin/Compose; configuring lint |
| `references/testing.md` | writing tests; setting up CI test tasks |
| `references/security-privacy.md` | permissions, secrets, network, data safety |
| `references/performance.md` | startup, baseline profiles, Compose performance |
| `references/accessibility-i18n.md` | UI work, strings, localization |
| `references/release-play.md` | signing, versioning, Play Store release |
| `references/ci-cd.md` | GitHub Actions workflow |
| `references/branding-assets.md` | icon glyph design, splash, regenerating assets |
