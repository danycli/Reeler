# UI-BRAND-006 — Brand logos, floating counter and home widget

**Date:** 2026-11-23
**Area:** `SettingsScreen.kt`, `feature_overlay/ReelCounterOverlay.kt`, `feature_widget/CounterWidgetProvider.kt`, `res/layout/widget_counter.xml`, `res/drawable/` (brand glyphs, widget backgrounds, progress), `res/values/widget_strings.xml`

## Request

Use the real app logos in Settings → Guarded platforms, and improve the counter that floats over reels plus the home-screen widget.

## 1. Real brand marks in Guarded platforms

- Added `ic_brand_instagram`, `ic_brand_facebook`, `ic_brand_youtube`, `ic_brand_snapchat` as vector drawables generated from the Simple Icons (CC0) path data, each tinted with the platform's own colour:
  Instagram `#FF3D82`, Facebook `#4B8CFF`, YouTube `#FF4A4A`, Snapchat `#FFE420` (tones adjusted for a dark surface).
- The row badge changed from a two-letter monogram to a 40 dp rounded tile (12 dp radius, 12 % brand fill, 22 % brand hairline) holding the 21 dp glyph — the same construction as app icons, so the rows read instantly as Instagram / Facebook / YouTube / Snapchat.
- Source, licence and the "not affiliated" note recorded in `assets/brand/README.txt`.

## 2. Floating counter (over Reels / Shorts / Spotlight)

Rebuilt from a logo + bold text + 26×4 bar to a design that matches the app:

- 30 dp progress ring (3 dp stroke, rounded caps, track at 20 % white) that fills with the day's fraction, in the theme accent.
- Count in Space Grotesk SemiBold 16 sp with tabular figures, followed by `/ 62` or `left` in Inter 11.5 sp muted.
- Capsule: 12 dp radius background `#F20E0B14`, 1 dp accent border at 55 % alpha, tightened padding (9/6/14/6).
- Both display modes kept (`fraction` and `remaining`); ring, text colour, border and value all update in place through the existing `show()`/`update()` path, so no view churn while scrolling.
- Fonts loaded through `ResourcesCompat` with system fallbacks, so a missing resource cannot crash the overlay.

## 3. Home-screen widget

- Layout rebuilt on the app's type scale: app icon + `REELER` wordmark (Space Grotesk 600, tracked), right-aligned `LIMIT 62`, a 46 sp Space Grotesk count with tabular figures, `/ 62` on the same baseline, a status line and a slimmer progress rail. Content is centred vertically so taller widget cells no longer leave dead space at the bottom.
- The card is now **theme-aware**: four layer-list backgrounds (`widget_bg_purple/emerald/midnight/sunset`) with an opaque base, an accent tint gradient on top and an accent hairline border. The provider selects one with `setBackgroundResource` and also sets the count, limit, remaining and status colours from the active palette.
- Status is honest and stateful: `58 left today`, `limit reached` (error red), or `counting is off` (error red); the count itself turns error red when locked.
- Progress drawable rounded to 3 dp with a brighter fill; strings split so the layout no longer hard-codes preview values.

## Verification

- `cd Rebuilt && .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`, 39 tests, 0 failures, 0 errors, 0 skipped, no Kotlin warnings.
- Device (Infinix X6812, Android 11):
  - Settings → Guarded platforms renders the four brand glyphs in their colours (`shots/ui-final-brands.png`).
  - Floating counter over YouTube Shorts: capsule with ring and `4 / 62` while scrolling, count updating to `6 / 62` after two swipes (`shots/ui-final-pill.jpg`).
  - Widget: added through the launcher's widget picker, first render came out translucent (the gradient's start alpha was becoming the card's overall alpha), fixed with an opaque base layer under the tint; final card is solid, Sunset-tinted, correct count and remaining (`shots/ui-final-widget.jpg`).
- Verification side effects were reverted: today's count was restored from 6 to 4 after the Shorts test, theme left on Sunset, accessibility service re-bound, YouTube force-stopped to clear its PiP window.

## Limitations

- The launcher on Android 11 ignores `previewLayout` (API 31+), so the widget picker shows the app icon rather than a rendered preview; the added widget itself renders the new layout.
- The widget's progress rail is a fixed light fill: RemoteViews cannot retint a `ProgressBar` drawable before API 31, so the accent is carried by the count, border and background instead.
- Snapchat's official `#FFFC00` was toned to `#FFE420` for legibility on dark surfaces.
- No screenshot of the pill in `reels left` mode (the device is set to `count / limit`) and no locked-state widget capture; both paths were reviewed in code only.

## Scope

UI only: no counting, persistence, policy or navigation change. No new libraries or Gradle edits. One CC0 icon set and four drawables added.

## Outcome

Done. No commit or push.
