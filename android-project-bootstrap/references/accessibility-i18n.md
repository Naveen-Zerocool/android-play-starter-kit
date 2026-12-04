# Accessibility and internationalization

## Accessibility (aim for WCAG 2.2 AA)

- Touch targets are at least 48×48dp. Material 3 components handle this, and custom clickables need `Modifier.minimumInteractiveComponentSize()`.
- Every meaningful `Icon`/`Image` has a `contentDescription` from string resources. Decorative ones use `null`.
- Text contrast is at least 4.5:1 for body text and 3:1 for large text and icons. Always check custom brand colors in both themes.
- Use `sp` for text and test at 200% font scale. Never set fixed heights on text containers.
- Merge semantics for list items (`Modifier.semantics(mergeDescendants = true) {}`) and give state descriptions to
  toggles. Use `Modifier.clickable(onClickLabel = ...)` for clear actions.
- Use headings (`semantics { heading() }`) for section titles so TalkBack users can navigate.
- Respect reduced-motion settings for non-essential animation.
- Test with TalkBack, Switch Access and the Accessibility Scanner. Compose UI tests can assert semantics.

## Internationalization

- All user-visible text goes in `res/values/strings.xml`, plus `plurals` for counts. Use placeholders
  (`%1$s`), never concatenation.
- Add each locale as `values-<lang>/strings.xml`. List supported locales in `res/xml/locales_config.xml` (per-app
  language preferences on Android 13+). The template includes `locales_config.xml` with `en`.
- Support RTL with `start`/`end`, never `left`/`right`. Auto-mirror directional icons (`autoMirrored = true`).
- Format dates, numbers and currency with locale-aware formatters (`java.time` + `DateTimeFormatter.ofLocalizedDate`,
  `NumberFormat`).
- Leave about 30% extra space in layouts for languages with longer words.
- Record each new locale in `docs/SPEC.md` (supported languages) and `CHANGELOG.md`.
