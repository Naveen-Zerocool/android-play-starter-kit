---
description: Add a screen to an existing feature
argument-hint: <feature> <screen name and purpose>
---

Add the screen: $ARGUMENTS

1. Find the feature's package or module using `docs/PROJECT_STRUCTURE.md`.
2. Add the `@Serializable` navigation key `XxxRoute` with its `NavGraphBuilder`/`NavController` extensions, a stateful
   `XxxScreen(viewModel = hiltViewModel())` (collects state with `collectAsStateWithLifecycle`), a stateless
   `XxxScreen(uiState, onXxx…)`, and `XxxViewModel` (`@HiltViewModel`, a single `StateFlow<XxxUiState>`).
3. Use Material 3 components and theme tokens. Put strings in resources, add content descriptions, and add light/dark previews.
4. Add ViewModel unit tests.
5. Update `CHANGELOG.md` (`[Unreleased]`) and `docs/SPEC.md` if the behavior is user-visible. Run the pre-commit check
   from `AGENTS.md`, then make one commit.
