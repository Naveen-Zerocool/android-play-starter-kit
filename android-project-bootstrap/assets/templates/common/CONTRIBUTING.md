# Contributing

These rules apply to humans and AI agents alike. The full agent guide is in [AGENTS.md](AGENTS.md).

## Workflow

1. Take one task (from `docs/TASKS.md` or an issue). Branch from `main` as `feat/<name>` or `fix/<name>` (agents
   working locally may commit directly to the current branch unless told otherwise).
2. Implement it following `AGENTS.md`. Add or update tests.
3. Update docs per [docs/DOC_UPDATE_RULES.md](docs/DOC_UPDATE_RULES.md).
4. Run `./gradlew spotlessApply detekt lint testDebugUnitTest assembleDebug`.
5. **Make one commit per task.** Code, tests and docs go together in that commit.
6. Open a PR using the template. CI must be green before merging (squash merge recommended).

## Commit messages ([Conventional Commits](https://www.conventionalcommits.org))

```
<type>(<optional scope>): <imperative summary, ≤ 72 chars>

<optional body: why, not what>

<optional footer: BREAKING CHANGE: …, Refs #123>
```

| Type | Use for | CHANGELOG section |
|------|---------|-------------------|
| `feat` | new user-facing functionality | Added |
| `fix` | bug fix | Fixed |
| `perf` | performance improvement | Changed |
| `refactor` | code change with no behavior change | (none) |
| `test` | tests only | (none) |
| `docs` | documentation only | (none) |
| `build` | Gradle, dependencies | Changed (if user-visible) |
| `ci` | CI config | (none) |
| `chore` | maintenance, branding, release | as appropriate |
| `style` | formatting only | (none) |

## Never commit

`local.properties`, `secrets.properties`, `keystore.properties`, `*.jks`/`*.keystore`, `build/`, `.gradle/`, IDE workspace files.
