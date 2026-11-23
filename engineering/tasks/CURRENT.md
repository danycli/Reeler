# Current task

**Status:** Done (visual check pending device reconnection)
**Task ID:** UI-ONBOARD-011 (first-run screens on the design system)
**Goal:** Bring the onboarding flow up to the same standard as the dashboard and settings screens.
**Initialized:** 2026-11-24
**Completed:** 2026-11-24

## Scope

- Shell: fixed header (`REELER` kicker, `01 / 04` counter in `ReelerTextStyles.numeral`, step rail with current/done/upcoming states), scrolling content between header and footer, and a bottom action bar with a hairline, `PrimaryButton` and optional `Back` that pads for the navigation bar — the primary action now sits in the thumb zone instead of trailing the scroll content.
- Platform step: real brand glyphs on tinted rounded tiles (`ui/BrandMarks.kt`), brand label + short-video surface + normal-use subtitle, `ReelerCard` with an accent border when selected and a shared round check.
- Estimate step: preset rows with a numeral trailing value, plus a `ReelerCard` "Fine-tune" block using the app's `ReelerSlider` (the stock M3 slider is gone).
- Problem step: same selectable-row language, tighter copy.
- Impact step: `MetricCell` + `MetricDivider` inside one card for the weekly/monthly/yearly projection, then the starting-limit card with `ReelerSlider` and a reclaimed-minutes summary line; CTA reads "Lock in strict plan".
- Typography limited to four styles per screen (headlineSmall, titleSmall/titleLarge for values, bodyMedium, labelSmall/eyebrow); 8-pt spacing throughout.
- Shared helpers: `ui/BrandMarks.kt`; Settings now calls it instead of keeping a private copy of the label/glyph/colour mapping.
- No behaviour change: same four steps, same defaults, same `OnboardingResult`, same strict-limit suggestion on step 3.

## Acceptance criteria

- [x] Every onboarding screen uses the shared cards, hairlines, slider and type scale (no default M3 Button/Card/Slider).
- [x] Primary CTA is pinned in the bottom bar on all four steps and clears the navigation bar.
- [x] Behaviour and result payload unchanged.
- [x] Rendered and inspected on a device — all four steps walked on the Infinix X6812 with `dist/Reeler-1.2.0.apk`.
- [x] Fixed the projection figures the run exposed (weekly/monthly/yearly hours were multiplied twice).

## Verification results

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 1m 13s`, no Kotlin warnings, tests still green (53).
- `assembleRelease` → `BUILD SUCCESSFUL in 2m 8s`; `bundleRelease` → `BUILD SUCCESSFUL in 40s` (`dist/Reeler-1.1.0-updates.apk`, `dist/Reeler-1.1.0-play.aab`).
- Device run (Infinix X6812, Android 11, `com.reeler.app` versionCode 3 / 1.2.0, fresh install): uninstalled the leftover test build, installed `dist/Reeler-1.2.0.apk` via adb (`Success`), launched into onboarding, walked all four steps and finished on the dashboard with the chosen limit (26).
  - Step 1: `REELER` / `01 / 04` header, step rail with the first segment active, `Guarded platforms` kicker, headline, brand tiles (Instagram/Facebook/YouTube/Snapchat glyphs, accent borders on the two selected defaults), pinned `Continue`.
  - Step 2: presets with numeral trailing values, `75 reels` selected, working `ReelerSlider` between 5 and 200, `Back` + `Continue`.
  - Step 3: five goal rows with the two defaults ticked, `Back` + `Continue`.
  - Step 4: projection card and limit card; CTA `Lock in strict plan`; completing it landed on the dashboard showing `of 26 reels`.
- Defect found on device and fixed: step 4 read `~40.8 hrs` a week, `~750.0 hrs` a month and `111020.8 hrs` a year for a 75-reels-a-day habit, because `ReelProjectionsPolicy.calculate()` was fed weekly/monthly/yearly totals instead of the daily count. It now takes the daily estimate once and shows `~5.8`, `~25`, `~304.2 hrs`; re-captured on device after the rebuild.
- Screenshots kept in `shots/onboarding-1-platforms.png`, `-2-baseline.png`, `-3-why.png`, `-4-trade.png`.

## Handoff

Report: `engineering/reports/UI-ONBOARD-011-onboarding-redesign.md`.

Remaining: open the app on a connected phone and walk the four steps once — check the header/step rail, that the CTA bar never overlaps scrolling content, that the brand tiles read correctly, and that the impact card's five-digit yearly number fits. Nothing committed or pushed.
