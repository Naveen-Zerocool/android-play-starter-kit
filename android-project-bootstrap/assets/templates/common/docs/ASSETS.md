# Branding and assets

All launcher icons, the splash screen, the notification icon and the brand colors are **generated** from the
`branding/` folder. Do not edit the generated files by hand.

## Source files

| File | What it controls |
|------|------------------|
| `branding/brand.json` | App name, brand colors (`primary`, `secondary`, `tertiary`), icon background (+ optional gradient end), glyph color, splash backgrounds (light/dark), fill type, legacy icon shape |
| `branding/icon_foreground.path` | The icon glyph as SVG `pathData` on a 108×108 canvas. Keep it inside the centered 66×66 safe zone (21..87). Commands `M L H V C S Q T Z` only (no arcs). |

## Regenerate

```bash
python <path-to-skill>/android-project-bootstrap/scripts/generate_assets.py --project .
```

Pillow (`pip install pillow`) is needed for the PNG/WebP outputs. Without it, only the vector/XML assets are written.
Then open `branding/out/preview.png` to review the result.

## Generated outputs

| Output | Used for |
|--------|----------|
| `{{RES_DIR}}/mipmap-anydpi/ic_launcher.xml`, `ic_launcher_round.xml` (in `mipmap-anydpi-v26` when minSdk < 26) | Adaptive launcher icon (Android 8+), with a monochrome layer for themed icons (Android 13+) |
| `{{RES_DIR}}/drawable/ic_launcher_foreground.xml`, `_background.xml`, `_monochrome.xml` | Adaptive icon layers |
| `{{RES_DIR}}/mipmap-{mdpi…xxxhdpi}/ic_launcher.webp`, `ic_launcher_round.webp` | Legacy icons: 48, 72, 96, 144, 192 px |
| `{{RES_DIR}}/drawable/ic_splash.xml`, `values/splash.xml` | Android 12+ splash screen via `core-splashscreen` (`Theme.App.Starting`) |
| `{{RES_DIR}}/drawable/ic_stat_notification.xml` | Notification small icon (white silhouette) |
| `{{RES_DIR}}/values/colors.xml`, `values-night/colors.xml`, `BrandColors.kt` | Brand colors and light/dark splash backgrounds for XML; seed colors for the Compose theme |
| `branding/out/play_store_icon_512.png` | Google Play hi-res icon (512×512, 32-bit PNG) |
| `branding/out/preview.png` | Contact sheet for review |

## Store listing assets

The feature graphic (1024×500), phone and tablet screenshots, promo video and ASO texts are not generated here. Use the
`android-play-launch-kit` skill and record the results here.

## Changing branding

1. Edit `branding/brand.json` and/or `branding/icon_foreground.path`.
2. Regenerate, check `preview.png`, and build the app.
3. Add a `CHANGELOG.md` entry (`Changed`), then commit `chore(branding): …`.
