# Branding and generated assets

## Source files (in the generated project)

```
branding/
├── brand.json              # colors, names, icon options
├── icon_foreground.path    # icon glyph as SVG pathData on a 108×108 canvas
└── out/                    # generated: play_store_icon_512.png, preview.png (committed)
```

### brand.json

```json
{
  "app_name": "Habit Hero",
  "primary": "#3F51B5",
  "secondary": "#5C6BC0",
  "tertiary": "#FF7043",
  "icon_background": "#3F51B5",
  "icon_background_end": "#283593",
  "icon_foreground": "#FFFFFF",
  "splash_background_light": "#FFFFFF",
  "splash_background_dark": "#121212",
  "fill_type": "nonZero",
  "legacy_shape": "squircle"
}
```

- `icon_background_end` is optional. If it is set, the background is a top-left → bottom-right linear gradient.
- `fill_type`: `nonZero` or `evenOdd`. Use `evenOdd` to punch holes (rings, letter counters) with overlapping subpaths.
- `legacy_shape`: `squircle`, `circle` or `square`. Sets the shape of the pre-Android 8 `ic_launcher` PNG/WebP.
  `ic_launcher_round` is always a circle.

## Glyph rules

- The canvas is 108×108. The launcher mask may crop everything outside the centered 72×72, and only the centered
  **66×66 (21..87)** is guaranteed visible. Keep the glyph within roughly 30..78 for a balanced look.
- Use one color (the glyph is drawn in `icon_foreground`, and in the system tint for themed icons).
- Commands: `M L H V C S Q T Z` (upper/lower case). **No arcs (`A`)**: the rasterizer does not support them.
- Bold strokes only. Any detail thinner than about 4 units disappears at 48 px.

### Recipes

Circle with centre (cx, cy) and radius r (k = 0.5523·r):
```
M cx-r,cy C cx-r,cy-k cx-k,cy-r cx,cy-r C cx+k,cy-r cx+r,cy-k cx+r,cy C cx+r,cy+k cx+k,cy+r cx,cy+r C cx-k,cy+r cx-r,cy+k cx-r,cy Z
```
Ring: two circles with `"fill_type": "evenOdd"`.

Rounded square: use `Q` corners. `M 34,30 H 74 Q 78,30 78,34 V 74 Q 78,78 74,78 H 34 Q 30,78 30,74 V 34 Q 30,30 34,30 Z`

Check mark: `M 34,56 L 41,49 L 50,58 L 70,38 L 77,45 L 50,72 Z`

Letter glyphs: build them from rectangles and polygons (for example, "H" = two vertical bars + one cross bar, as
three `M…Z` subpaths with nonZero fill).

## What `generate_assets.py` writes

| Output | Purpose |
|--------|---------|
| `res/drawable/ic_launcher_foreground.xml` | adaptive icon foreground (vector) |
| `res/drawable/ic_launcher_background.xml` | adaptive icon background (solid or gradient vector) |
| `res/drawable/ic_launcher_monochrome.xml` | themed icon layer (Android 13+) |
| `res/mipmap-anydpi/ic_launcher.xml`, `ic_launcher_round.xml` (`mipmap-anydpi-v26` when minSdk < 26) | adaptive icon definitions |
| `res/mipmap-{m,h,xh,xxh,xxxh}dpi/ic_launcher.webp`, `ic_launcher_round.webp` | legacy icons, 48/72/96/144/192 px |
| `res/drawable/ic_splash.xml` | splash icon (the glyph; the system scales it into the 240dp splash icon area) |
| `res/values/splash.xml` | `Theme.App.Starting` (core-splashscreen) |
| `res/drawable/ic_stat_notification.xml` | white notification icon |
| `res/values/colors.xml`, `res/values-night/colors.xml` | brand colors, splash backgrounds (light/dark) |
| `.../theme/BrandColors.kt` | brand seed colors for the Compose theme |
| `branding/out/play_store_icon_512.png` | Play Console hi-res icon (512×512 PNG; Play applies its own mask) |
| `branding/out/preview.png` | a contact sheet for human or agent review |

In single-module projects the res outputs go to `app/src/main/res`. In multi-module projects, launcher, splash and
notification assets go to `app/src/main/res`, and `BrandColors.kt` goes to `core/designsystem`.

Re-run the script after every brand change, then commit with `chore(branding): ...` and add a CHANGELOG entry.
