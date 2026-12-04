# Security and privacy

## Secrets

- Never commit API keys, keystores, `google-services.json` with sensitive config, or passwords.
- Put local secrets in `secrets.properties` or `local.properties` (both git-ignored). The template's app build reads
  `secrets.properties` and exposes values as `BuildConfig` fields. CI injects them from GitHub Actions secrets.
- Anything shipped in an APK can be extracted. A truly secret key belongs on a backend.
- Release signing: `keystore.properties` (git-ignored) plus a keystore outside the repo. Prefer Play App Signing.

## Network

- HTTPS only. `network_security_config.xml` disallows cleartext traffic. Add a debug-only exception for
  `10.0.2.2`/localhost in `src/debug` if needed.
- OkHttp logging interceptor only in debug builds, at `BODY` level. Release builds log nothing.
- Use certificate pinning only if you control key rotation. Document it in an ADR.

## Data at rest

- Room and DataStore live in app-private storage. For sensitive tokens, encrypt with an Android Keystore-backed key
  (`androidx.security` crypto is deprecated, so use Tink or a Keystore AES key directly).
- `android:allowBackup` is configured through `data_extraction_rules.xml` / `backup_rules.xml`. Exclude tokens and caches.
- Do not log PII. Timber is only planted in debug builds.

## Permissions

- Request the minimum. Ask at runtime in context, using `rememberLauncherForActivityResult(RequestPermission())`, and show a rationale.
- Every permission in the manifest must be listed in `docs/PRIVACY.md` with its purpose.
- Prefer privacy-preserving APIs: the Photo Picker instead of storage permissions, approximate location, and
  `POST_NOTIFICATIONS` only when notifications are actually used.

## Components

- `android:exported="false"` on every component that is not an entry point. Use explicit intents internally.
- Use `PendingIntent.FLAG_IMMUTABLE` unless mutability is required.
- WebViews: JavaScript off unless needed, no `addJavascriptInterface` on untrusted content.

## Release hardening

- R8 enabled (`isMinifyEnabled = true`, `isShrinkResources = true`) for release builds, with keep rules kept in
  `proguard-rules.pro` and explained in comments.
- `debuggable` is false in release (the default). Do not ship test endpoints.

## Play Data safety

Keep `docs/PRIVACY.md` up to date with: the data collected, its purpose, whether it is shared, whether it is
encrypted in transit, and whether it can be deleted. That file is the source for the Play Console Data safety form and
the privacy policy.
