# Code style

Base: the [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html) and the
[Android Kotlin style guide](https://developer.android.com/kotlin/style-guide), enforced by Spotless/ktlint
(formatting), Detekt with Compose rules (smells), and Android Lint.

## Kotlin

- 4-space indent, max line length 120, trailing commas on multiline lists (`.editorconfig` enforces these).
- Prefer `val`, immutable collections in public APIs (`List`, not `MutableList`), `data class` for models, and
  `sealed interface` for closed hierarchies (UI states, results).
- Visibility: keep it as narrow as possible. Use `internal` for module-private classes in multi-module projects.
- No `!!` in production code. Handle null explicitly.
- Name classes and functions by what they are: `XxxRepository`, `DefaultXxxRepository` / `OfflineFirstXxxRepository`,
  `XxxDao`, `XxxEntity`, `NetworkXxx`, `XxxViewModel`, `XxxUiState`, `XxxScreen` (stateful + stateless overloads), `XxxRoute` (navigation key).
- One public top-level class per file. The file name matches the class.
- Write constants as `UPPER_SNAKE_CASE` in a `companion object` or at top level as `private const val`.
- Use KDoc for public APIs of `core` modules. Comments explain *why*, not *what*.

## Compose

- Composables that emit UI are `PascalCase` nouns and return `Unit`. Composables that return a value are `camelCase`.
- The first optional parameter of every public UI composable is `modifier: Modifier = Modifier`. Apply it to the root element.
- Hoist state: screens are stateless and take state plus `onXxx` lambdas. Use `remember`/`rememberSaveable` only for UI-element state.
- Mark UI model classes `@Immutable`/`@Stable` only when that is true. Use `kotlinx.collections.immutable` or
  stable wrappers if lists cause recompositions.
- Give lazy lists stable keys: `items(list, key = { it.id })`.
- Take all strings from `stringResource(R.string.x)`. Never hardcode user-visible text.
- Take colors and typography from `MaterialTheme.colorScheme` / `MaterialTheme.typography`. Never hardcode hex colors in features.
- Use `PreviewLightDark` / `PreviewScreenSizes` previews for every screen, with fake state.
- Content descriptions on meaningful images and icons; `null` for decorative ones.

## Resources

- Prefix resource names by type and screen: `ic_`, `img_`, `bg_`; string keys like `home_title` and `common_retry`.
- Use vector drawables for icons. Use WebP for raster images.
- Dimensions come from the design system spacing (`Dimens`, 4dp grid), not magic numbers.

## Commits and branches

- [Conventional Commits](https://www.conventionalcommits.org): `feat:`, `fix:`, `docs:`, `refactor:`, `test:`,
  `build:`, `ci:`, `chore:`, `perf:`, `style:`. Use an optional scope, e.g. `feat(home): show empty state`.
- One logical task per commit. The message body says *why* when that is not obvious.
- Branches: `main` is always releasable. Use `feat/<short-name>` and `fix/<short-name>` for work branches.

## Tooling commands

```
./gradlew spotlessApply        # format
./gradlew spotlessCheck detekt lint   # check
```
