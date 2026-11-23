# UI-HERO-004 — Dashboard hero card redesign

**Date:** 2026-11-23
**Area:** `Rebuilt/app/src/main/java/com/reeler/app/DashboardScreen.kt`

## Problem

The "today" card was the generic generated-UI pattern: a large number, a stock Material
`LinearProgressIndicator`, a caption, and a label row. It carried no sense of state, its
progress bar was the single loudest element on the screen, and the header repeated the same
`3 / 62 reels today` line directly above it.

## Design changes

Followed `.agents/skills/mobile-app-ui-design` (hierarchy, 60/30/10 colour, 8-point spacing,
tabular figures, all-states design).

| Element | Before | After |
| --- | --- | --- |
| Surface | flat `surface` card, default radius | 24 dp card, `primary`-tinted vertical wash (14% → surface), 1 dp `primary` border at 16% alpha |
| Header row | none | uppercase `TODAY` label (tracked letterspacing) + status pill (`Counting live` / `Counting paused` / `Limit reached`) with a dot |
| Hero metric | 56 sp number + thin `/ limit` | 60 sp tabular number, tightened tracking, `/ limit` aligned to the numeral baseline, `Reels watched today` caption |
| Progress | full-width linear bar | 78 dp revolution ring: 7 dp round-cap arc, `%` + `of limit` centred, animated with `animateFloatAsState` (700 ms, `FastOutSlowInEasing`) |
| Footer | `$remaining remaining today` + `7d avg` inline | hairline divider, then three labelled columns — `Left today`, `7-day avg`, `Resets — Midnight` — separated by vertical hairlines |
| Locked state | red number + red bar | same layout, accent switches to `colorScheme.error`, pill reads `Limit reached`, caption reads `Limit reached for today` |
| Card chrome | text inset 20 dp, 12 dp radius | hero and every `SectionCard` now share a 20 dp text inset and a visible hairline border, so all card text sits on one left edge |

Also changed the dashboard header subtitle from the duplicated `3 / 62 reels today` to
`Strict daily limit` (or `Limit reached for today` when locked) so the hero owns the metric.

No domain, prefs, counting, overlay, or widget change. No new dependency. Accent colours come
from the existing four palettes via `colorScheme.primary`/`error`, so the redesign follows the
selected theme.

## Verification

- `cd Rebuilt && .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`;
  39 tests, 0 failures, 0 errors, 0 skipped.
- Installed on the connected Infinix X6812 (`adb install -r`) and inspected on device:
  - live state — `Counting live` pill, `4 / 62`, ring at `6%`, `Left today 58`, `7-day avg 4.0`,
    `Resets Midnight`, all card text left-aligned with the sections below;
  - paused state — `Counting paused` pill with muted dot while the accessibility service was
    unbound, `Counting is off` prompt above.
- Not verified: the locked (`Limit reached`) state on device — it was inspected in code only;
  no screenshot was taken of it.

## Limitations

- The `Resets — Midnight` value is static copy; the daily counter resets at local midnight, but
  the card does not count down to it, so it does not need to re-render.
- Rotations/small screens below 360 dp width were not checked; the three footer columns use
  `weight(1f)` and the labels are short.

## Outcome

Done. No commit or push.
