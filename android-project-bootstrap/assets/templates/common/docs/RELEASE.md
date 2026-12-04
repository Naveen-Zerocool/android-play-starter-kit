# Release process

## Versioning

- `app.versionName` in `gradle.properties` follows SemVer `MAJOR.MINOR.PATCH`.
- `versionCode` is derived as `MAJOR*10000 + MINOR*100 + PATCH`, so never set it by hand.

## Signing

Create `keystore.properties` in the project root (git-ignored):

```properties
storeFile=/absolute/path/to/upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

The release build type signs only if this file exists. Use Play App Signing; this keystore is the upload key.

## Checklist

- [ ] `CHANGELOG.md`: `[Unreleased]` moved to `[X.Y.Z] - date`
- [ ] `app.versionName` bumped
- [ ] `./gradlew spotlessCheck detekt lint testDebugUnitTest` green
- [ ] `./gradlew bundleRelease` built; release APK smoke-tested on a real device (R8 enabled)
- [ ] targetSdk meets the current Google Play requirement
- [ ] `docs/PRIVACY.md` matches the Play Data safety form
- [ ] Store listing assets current (see `docs/ASSETS.md`)
- [ ] Commit `chore(release): vX.Y.Z`, tag `vX.Y.Z`
- [ ] Upload to the internal track → closed → production (staged rollout)

## Release history

| Version | Date | Track | Notes |
|---------|------|-------|-------|
| — | — | — | Not released yet |
