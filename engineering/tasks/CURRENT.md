# Current task

**Status:** Done
**Task ID:** UI-BRAND-006 (brand logos, floating counter, home widget)
**Goal:** Use the real platform logos in Settings, and bring the overlay counter and home-screen widget up to the same design standard as the dashboard and settings screens.
**Initialized:** 2026-11-23
**Completed:** 2026-11-23

## Scope

- Guarded platforms: brand glyphs (Instagram, Facebook, YouTube, Snapchat) from Simple Icons (CC0) as vector drawables, tinted with each platform's brand colour on a 40 dp rounded badge; licence/attribution note in `assets/brand/README.txt`.
- Floating counter: progress ring + Space Grotesk count + accent capsule, both display modes preserved, fonts with system fallback.
- Widget: rebuilt layout on the app type scale, theme-aware background (four drawables), theme-coloured text, stateful status line (`N left today` / `limit reached` / `counting is off`), slim progress rail, vertically centred content.
- UI only: no counting, persistence, policy or navigation change; no new libraries or Gradle edits.

## Acceptance criteria

- [x] Settings shows the real logos of all four guarded platforms.
- [x] The floating counter shows the day's progress at a glance and keeps both display modes.
- [x] The widget inherits the active theme, shows count, limit, remaining and a progress rail, and is honest in the locked/counting-off states.
- [x] `.\\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` passes and each surface is inspected on the device.

## Verification results

- Build/tests: `BUILD SUCCESSFUL`; 39 tests, 0 failures, 0 errors, 0 skipped; no Kotlin warnings.
- Device (Infinix X6812, Android 11): brand badges in Settings; floating pill over YouTube Shorts (`4 / 62` with ring, updating to `6 / 62` on scroll); widget added via the launcher picker and rendering the new themed card with count 4 / limit 62.
- Fixed during verification: the widget background first rendered translucent because the gradient's alpha became the card alpha; replaced with an opaque base + tint overlay layer-list.
- Device state restored afterwards: count back to 4 (the Shorts test counted 2), theme Sunset, accessibility service bound, YouTube closed.

## Handoff

Report: `engineering/reports/UI-BRAND-006-brand-logos-pill-widget.md`. Remaining limits: Android 11 ignores
`previewLayout`, so the widget picker shows the app icon; the widget's progress rail stays neutral because
RemoteViews cannot tint a ProgressBar drawable before API 31; onboarding still uses default M3 controls.
No commit or push.
