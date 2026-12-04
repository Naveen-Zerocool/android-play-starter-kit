# Release and Google Play

## Versioning

- `versionName` follows SemVer (`MAJOR.MINOR.PATCH`). `versionCode` is a monotonically increasing integer. The
  template derives it as `MAJOR*10000 + MINOR*100 + PATCH` from `gradle.properties` (`app.versionName`).
- Bump the version, move `CHANGELOG.md`'s `[Unreleased]` entries under the new version heading and the date, and tag
  `vX.Y.Z` in git.

## Signing

- Use Play App Signing. Keep the upload key in a keystore outside the repo. `keystore.properties` (git-ignored) holds
  `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. The template's release build type only signs when that file exists.
- In CI, decode the keystore from a base64 secret into a temporary file.

## Build

```
./gradlew bundleRelease          # AAB for Play (required format)
./gradlew assembleRelease        # APK for local testing
```

Before uploading:
- R8 is on. Test the release build on a real device, because reflection or serialization issues only show up there.
- The Baseline Profile is regenerated, if you have one.
- `targetSdk` meets the current Play requirement. New apps and updates must target an API level within one year of
  the latest major release, and the deadline is usually August 31 each year. Check
  https://developer.android.com/google/play/requirements/target-sdk
- The Data safety form matches `docs/PRIVACY.md`. A privacy policy URL is required if any personal data is collected.
- 16 KB page-size compatibility: if the app uses native libraries, rebuild them with NDK r28 or later (Play requires
  16 KB support for apps targeting Android 15+).

## Store listing assets

The launcher and Play icon come from `branding/` via `generate_assets.py`. The feature graphic (1024×500),
screenshots, promo video and ASO text are produced by the separate `android-play-launch-kit` skill.

## Tracks

Internal testing → Closed testing (new personal developer accounts need 12+ testers for 14 days before production) →
Open testing → Production with a staged rollout (for example 10% → 50% → 100%). Watch Android Vitals (ANR < 0.47%,
crash rate < 1.09% user-perceived) between stages.

Record each release in `docs/RELEASE.md` (version, date, track, notes).
