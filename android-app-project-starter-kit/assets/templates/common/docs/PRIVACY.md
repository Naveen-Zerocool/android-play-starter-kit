# Privacy and permissions

Source of truth for the Play Console **Data safety** form and the privacy policy. Update it whenever a permission, SDK
or data flow changes (see `docs/DOC_UPDATE_RULES.md`).

## Permissions

| Permission | Why | Runtime? | Added |
|------------|-----|----------|-------|
| `android.permission.INTERNET` | Load data from the network | No | {{DATE}} |

## Data collected

| Data type | Purpose | Stored where | Shared with | Encrypted in transit | User can delete |
|-----------|---------|--------------|-------------|----------------------|-----------------|
| _None yet_ | | | | | |

## Third-party SDKs

| SDK | Purpose | Data it collects |
|-----|---------|------------------|
| _None yet_ | | |

## Backup

Auto Backup follows `res/xml/data_extraction_rules.xml` (Android 12+) and `res/xml/backup_rules.xml` (older).
Exclude tokens and caches from backup.

## Privacy policy

URL: _not published yet_. Required on Google Play as soon as any personal or sensitive data is collected.
