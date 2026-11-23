# UI-ONBOARD-011 — First-run screens on the design system

**Date:** 2026-11-24
**Status:** Implemented, built; visual inspection blocked

## Problem

The dashboard, settings, floating counter and widget were all rebuilt on one design language, but the
first thing a new user sees — the four-step onboarding — still used stock Material components: default
`Button`/`OutlinedButton`, default `Card` with `primaryContainer` fills, the tall M3 `Slider`, four
different type scales, no brand marks, and a CTA that trailed the scrolling content instead of sitting
where a thumb reaches.

## Changes

| Area | Before | After |
| --- | --- | --- |
| Shell | one scrolling column, CTA at its end | fixed header, scrolling body (`weight(1f)`), pinned action bar |
| Progress | four flat bars + "Step 2 / 4" | `REELER` kicker, `02 / 04` in the numeral face, three-state rail (current / done / upcoming) |
| Platforms | text rows with a tick circle | brand glyph on a tinted tile, label + surface + normal-use subtitle, accent border when selected |
| Estimate | preset cards + stock slider | preset rows with numeral trailing value + `ReelerCard` "Fine-tune" using `ReelerSlider` |
| Problems | `primaryContainer` cards | `ReelerCard` rows with accent border and shared `CheckDot` |
| Impact | three mini cards, stock slider | one card with `MetricCell` + `MetricDivider`, limit card with `ReelerSlider` and a reclaimed-minutes line |
| CTA | "Continue" / "Lock In Strict Plan" at scroll end | pinned `PrimaryButton` ("Continue" / "Lock in strict plan") + text `Back` |
| Brand data | private copies in `SettingsScreen` | `ui/BrandMarks.kt` shared by both screens |

Design constraints taken from the project UI skill: primary actions in the bottom third, 8-pt spacing,
at most four type styles per screen, 60/30/10 colour use (accent only on the counter, selected borders
and values), 48 dp tap targets, and `navigationBarsPadding()` for the action bar.

## Behaviour

Unchanged: same four steps, same default selections (Instagram + YouTube, 75 reels, "lost time" and
"focus", limit 20), same `OnboardingResult`, and the same strict-limit suggestion
(`estimate × 0.35`, clamped to 5–40) when leaving the problems step.

## Verification

- `testDebugUnitTest assembleDebug` → `BUILD SUCCESSFUL in 1m 13s`; 53 tests, 0 failures; no warnings.
- `assembleRelease` and `bundleRelease` → both successful; artifacts copied to `dist/`.

## Limitations

The redesign has **not been rendered**. The phone dropped off USB during the session (`adb devices`
empty through server restarts and `adb reconnect`) and no emulator image is installed, so spacing,
scroll behaviour under the fixed bars, and contrast in the four themes are unverified by eye. Treat the
screens as compiled-but-unseen until someone walks the flow.
