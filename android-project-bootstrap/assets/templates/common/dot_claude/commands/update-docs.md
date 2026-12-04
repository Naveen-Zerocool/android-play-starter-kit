---
description: Bring the project docs in sync with the current changes
---

1. Run `git status` and `git diff` (staged and unstaged) to see what changed since the last commit.
2. For each change, look up its row in `docs/DOC_UPDATE_RULES.md` and update every file listed there.
3. Check that `docs/PROJECT_STRUCTURE.md` still matches the real folder and module tree, and fix any drift.
4. Report which docs you updated and why. Do not commit unless asked. The docs normally go in the same commit as the code change.
