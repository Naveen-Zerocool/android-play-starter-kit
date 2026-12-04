# Companion skills and plugins

This skill sets the project up. These official companions help with the day-to-day work afterwards. Suggest the
missing ones to the user once per project, in the Step 1 message. They are optional: **never install anything without
the user's explicit yes**, and never block the bootstrap on them.

| Companion | Publisher | What it adds | When to suggest |
|-----------|-----------|--------------|-----------------|
| **Android skills** | Google | Official Android guidance: AGP upgrades, Navigation 3, Compose performance, R8, edge-to-edge, migrating to Compose and more | Always |
| **Firebase skills** | Google | Firebase best practices (Auth, Firestore, Crashlytics, Remote Config, Cloud Messaging…) | Always; mention that it matters most if the app uses (or may use) Firebase |
| **kotlin-lsp** | Anthropic | Kotlin language server: Claude sees type errors and can jump to definitions while editing | Always |

## How to tell whether they are already available

Check, in this order, and treat a match as "installed":
1. Your own list of available skills / plugins in this session (names containing `android-skills`/Android skills,
   `firebase`, `kotlin-lsp`).
2. If you can run shell commands: `claude plugin list` (when the `claude` CLI is on PATH).
3. The folders `~/.claude/skills/` and `~/.claude/plugins/` (look for `android`, `firebase`, `kotlin-lsp`).

If you can't tell, say so and offer the commands anyway; installing an existing plugin again is harmless.

## Install commands (Claude Code)

Give the user these commands to run (inside Claude Code, or prefix with `claude` in a terminal, e.g.
`claude plugin install …`). Plugins are loaded when a session starts, so they work from the next session.

```text
# Android skills (Google)
/plugin marketplace add android/skills
/plugin install android-skills@android-skills

# Firebase skills (Google)
/plugin marketplace add firebase/agent-skills
/plugin install firebase@firebase

# kotlin-lsp (Anthropic). Needs JetBrains' kotlin-lsp program on PATH first:
#   macOS: brew install JetBrains/utils/kotlin-lsp
#   Windows/Linux: download it as described in https://github.com/Kotlin/kotlin-lsp and add its folder to PATH
/plugin marketplace add anthropics/claude-plugins-official
/plugin install kotlin-lsp@claude-plugins-official
```

Other agents (Codex, Gemini CLI, Cursor…): Android skills can be installed with Google's Android CLI, and Firebase
skills are also published for other agents. Point the user to the sources below.

Commands and names change. If one fails, check the source page **online** and give the user the current command;
don't edit this skill (tell the user if this file looks out of date).

## Sources

- Android skills: https://github.com/android/skills · https://developer.android.com/tools/agents/android-skills
- Firebase skills: https://firebase.google.com/docs/ai-assistance/agent-skills
- kotlin-lsp plugin: https://github.com/anthropics/claude-plugins-official/tree/main/plugins/kotlin-lsp
- Installing plugins in Claude Code: https://code.claude.com/docs/en/plugins/install
