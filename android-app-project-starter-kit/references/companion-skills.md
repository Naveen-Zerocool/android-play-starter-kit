# Companion skills and plugins

This skill sets the project up. These official companions help with the day-to-day work afterwards. Suggest the
missing ones to the user once per project, in the Step 1 message. They are optional: **never install anything without
the user's explicit yes**, and never block the bootstrap on them. Also suggest turning on **auto-update** for the
Google ones (see below).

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

## Keeping them up to date

Claude Code updates plugins itself; agents don't. Whether it does so automatically depends on the marketplace:

| Companion | Marketplace | Auto-update by default |
|-----------|-------------|------------------------|
| kotlin-lsp | `claude-plugins-official` (Anthropic) | **On** |
| Android skills | `android-skills` (third party) | **Off**: suggest turning it on |
| Firebase skills | `firebase` (third party) | **Off**: suggest turning it on |

When you suggest installing Android or Firebase skills, and also when they are already installed but you can't
confirm that auto-update is on, tell the user once how to turn it on (they do this themselves; it's their setting):

- In Claude Code: run `/plugin`, open the **Marketplaces** tab, select `android-skills`, turn **auto-update** on, and do
  the same for `firebase`.
- With auto-update on, Claude Code refreshes these marketplaces within about 10 minutes of the first message of an
  interactive session and installs new plugin versions, which load from the next session.
- To update by hand instead: `/plugin` → **Installed** → select the plugin → **Update now**, or in a terminal
  `claude plugin update android-skills@android-skills` / `claude plugin update firebase@firebase`.

Don't edit the user's Claude Code settings yourself to turn this on unless they explicitly ask you to. If the menu
names or commands differ, check https://code.claude.com/docs/en/discover-plugins online.

Other agents (Codex, Gemini CLI, Cursor…): Android skills can be installed with Google's Android CLI, and Firebase
skills are also published for other agents. Point the user to the sources below.

Commands and names change. If one fails, check the source page **online** and give the user the current command;
don't edit this skill (tell the user if this file looks out of date).

## Sources

- Android skills: https://github.com/android/skills · https://developer.android.com/tools/agents/android-skills
- Firebase skills: https://firebase.google.com/docs/ai-assistance/agent-skills
- kotlin-lsp plugin: https://github.com/anthropics/claude-plugins-official/tree/main/plugins/kotlin-lsp
- Installing and updating plugins in Claude Code: https://code.claude.com/docs/en/discover-plugins
