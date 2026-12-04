# Performance

## Startup

- Keep `Application.onCreate` minimal: initialize lazily, avoid disk or network work there, and avoid eager
  `ContentProvider` initializers.
- The splash screen (`installSplashScreen()`) is for the launch transition only. Use `setKeepOnScreenCondition` only
  while essential state is loading, and keep it short.
- `androidx.profileinstaller` is included. Add a Baseline Profile module (`androidx.baselineprofile` plugin plus a
  macrobenchmark test) once the main user journeys exist. Generate it before every release.

## Compose

- Read state as late as possible. Use lambda modifiers (`Modifier.offset { }`, `graphicsLayer { }`) for frequently
  changing values.
- Use `derivedStateOf` for values derived from fast-changing state (scroll position).
- Give lazy lists stable `key`s and `contentType`. Never put a `LazyColumn` inside a vertical scroll.
- Check skippability with Compose compiler reports when a screen janks. Strong skipping mode is on by default.
- Never do heavy work in composition. Move it to the ViewModel or `remember(key)`.

## General

- Enable `StrictMode` in debug builds (the template does this in the Application class) to catch disk or network
  access on the main thread.
- Use Paging 3 for large lists from the database or network.
- Images: Coil with correct `size` and memory/disk cache. Use WebP/AVIF assets.
- Build releases with R8 full mode (the AGP default) and measure with the Macrobenchmark library and Android Vitals.

## Build speed

`gradle.properties` turns on the configuration cache, parallel builds, the build cache and non-transitive R classes.
Convention plugins and type-safe project accessors keep module scripts small.
