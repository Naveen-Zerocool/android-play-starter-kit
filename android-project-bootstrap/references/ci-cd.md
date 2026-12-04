# CI/CD (GitHub Actions)

The template ships `.github/workflows/ci.yml`. It runs on pull requests and pushes to `main`:

1. `actions/checkout`
2. `actions/setup-java` (Temurin 17+)
3. `gradle/actions/setup-gradle`: Gradle caching and wrapper validation
4. `./gradlew spotlessCheck detekt lint testDebugUnitTest assembleDebug`
5. Upload the lint/test reports as artifacts when the run fails

`.github/dependabot.yml` opens weekly update PRs for Gradle dependencies (grouped for AndroidX, Compose, Kotlin) and
for GitHub Actions. Check every update PR against the compatibility rules in `tech-stack.md`.

## Optional additions

- **Instrumented tests**: a job using `reactivecircus/android-emulator-runner`, or Gradle Managed Devices
  (`./gradlew pixel6api35DebugAndroidTest`).
- **Release workflow**: on a `v*` tag, decode the keystore from secrets, run `bundleRelease`, and upload to Play using
  `r0adkll/upload-google-play` (needs a service-account JSON secret). Keep it on the internal track.
- **Baseline profile generation** on a schedule.

## Rules

- CI must be green before merging. Agents run the same command locally before committing.
- Secrets live only in GitHub Actions secrets. Never echo them in logs.
- Pin third-party actions to major versions at minimum (or SHAs for higher assurance).
