# Project state

**Last updated:** 2026-11-23
**Project:** Reeler (`Rebuilt/`)
**Active task:** None (UI-BRAND-006 completed this iteration)

## Baseline

- One Android application module: `:app`.
- Kotlin / Jetpack Compose; a single `MainActivity` routes onboarding, the dashboard, and the settings screen.
- Build configuration: AGP 9.1.0; Compose compiler plugin 2.2.10; Gradle wrapper 9.3.1; compile/target SDK 36; min SDK 29; Java/Kotlin 17.
- Local-only `SharedPreferences` (`Prefs`); no database, navigation framework, DI, or third-party UI libraries.

## Strict mode

- No bonus allowance, cooldown/break, blocking or counting shutoff toggle, daily counter reset, or manual "Lock reels now".
- `DailyLimitPolicy.shouldBlock(count, dailyLimit) = count >= max(1, dailyLimit)`; `Prefs.incrementTodayStrict()` stops at the limit; `canUpdateDailyLimit` blocks raising the limit once reached.
- Section-aware: the floating pill appears only in recognized short-video sections; at/above the limit only the short-video section closes, while normal app sections stay open.

## Dashboard & settings

- Fresh-install data: `Prefs.trackedSince()` records the first tracked local date and `WeeklyStatisticsPolicy.summarize` drops earlier days, so a new install has one day rather than seven zero-filled ones; "Under limit" shows `—` below two tracked days and the time-saved card stays at zero until a reel is counted.
- Dashboard-first: wordmark + date header, ticked budget-dial hero (count, remaining reels, reset line, hairline metric footer; live/paused/locked variants), one chart with a Daily/Weekly segmented control (shared selected weekday, bar value labels, dashed limit line), time-reclaimed card with state-aware explainer, and a once-per-day streak celebration (reduced-motion aware).

## Design system

- `ui/theme/Type.kt`: Space Grotesk (wordmark, headings, metrics) + Inter (copy, labels) as bundled OFL fonts; full Material type scale with tabular figures, plus `ReelerTextStyles.eyebrow`/`.numeral`.
- `ReelerTokens` (in `Theme.kt`): `hairline`, `hairlineStrong`, `muted`, `subtleFill`, `heroWash(accent)` derived from the active palette, so all four themes share one depth language.
- `ui/ReelerComponents.kt`: `Hairline`, `SectionLabel`, `ReelerCard`, `MetricCell`, `MetricDivider`, `SegmentedControl`, `StatusPill`, `CircleIconButton`, `PrimaryButton`, `Caption`, and `ReelerSlider` (rail + round thumb, tap/drag, progress semantics) which replaces the M3 slider.
- Settings is fully designed: labelled sections, limit card with app-styled slider and conditional save, theme tiles, live floating-counter preview, brand-badged platform rows, habit-baseline card, trust footer.
- Guarded platforms use the real brand glyphs (Simple Icons, CC0) tinted with each platform's colour on rounded badges.
- Floating counter: capsule with a 30 dp progress ring, Space Grotesk count and `/ limit` (or `left`), accent border, in-place updates.
- Widget: app-type-scale layout with REELER wordmark, LIMIT chip, tabular count, status line and slim rail; four theme-aware backgrounds selected by the provider; status reflects `left today` / `limit reached` / `counting is off`.
- Not yet redesigned: onboarding still uses default M3 sliders and pill buttons.
- Settings screen: strict limit, theme, pill format, celebration toggle, guarded platforms (min 1), habit baseline, strict-rule summary, and focus reminders.

## Service reliability

- `ReelsAccessibilityService.isConnected` is process-local bound state, set in `onServiceConnected()` and cleared in `onUnbind()`/`onDestroy()`; `HomeUiState.countingOn` requires it *and* the secure-settings entry, so a service that Android killed and disabled is detected.
- Dashboard shows "Counting is off" (re-enable action) when counting is not live, and "Keep counting reliable" with an "Allow background" action while the app is not battery-exempt. `MainActivity` requests `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` for its own package (fallback: the optimisation settings list) and refreshes 800 ms after resume so a just-enabled service is picked up.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` is declared; it is acceptable for this locally distributed build but restricted on Google Play.

## Testing

- JUnit 4 local tests: `DailyLimitPolicy`, `StrictLimitPolicy` (canUpdateDailyLimit), `SessionPolicy`, `ShortVideoFeedPolicy`, `TimeSavedPolicy`, `ReelProjectionsPolicy`, `WeeklyGoalPolicy`, `WeeklyStatisticsPolicy`, and the harness test.
- Unit-test command from `Rebuilt/`: `.\gradlew.bat testDebugUnitTest`.
- 39 tests, 0 failures (includes the fresh-install `trackedSince` regression case).

## Verification baseline

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`; JUnit XML reports 38 tests, 0 failures, 0 errors, 0 skipped.
- USER-RELIABILITY-002 device checks: "Counting is off" shown with the service disabled; exemption action added `user,com.reeler.app` to `dumpsys deviceidle whitelist`; re-enable action opened accessibility settings and the notice cleared once the service bound; force-stop re-crashed the service and the notice returned; pill still shown over Shorts and cleared on Home.
- The installed build is now the debug APK; the previous release-signed package was removed by uninstall (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).
- Debug APK installed and launched on the connected Infinix X6812: process alive, `MainActivity` resumed, no fatal exceptions; the UI hierarchy dump confirmed the dashboard and both charts render with real data.
- The shell's configured `JAVA_HOME` points to a missing `jdk-25` path; builds use a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`.

## Known constraints / open questions

- Short-video detection depends on English selected/checked accessibility labels; validate per app/version/device.
- No instrumentation or device-automation tests; accessibility, overlay, and widget flows remain unverified by automation.
- `isConnected` can stay `true` if the service is unbound without `onUnbind`; late service binding after the 800 ms post-resume refresh can briefly show a false "Counting is off".
- The battery exemption reduces but cannot prevent OEM task killing.
- Celebration requires a non-empty week (guard against confetti on a fresh install).
- `tracked_since` is written on first use, not at install time; when the key is absent (upgrading from an older build) it is seeded from the earliest of the last seven days with a non-zero count so existing history is not hidden. The "7-day" label still implies seven days when fewer are tracked.
- "Time saved" is `(onboarding baseline − counted reels) × ~40 s` summed over tracked days, so it is an estimate relative to the stated habit, not to the daily limit; the yearly figure uses `baseline − daily limit` and reads 0 when the limit exceeds the baseline.
- New UI copy is inlined English rather than `strings.xml` resources.
- Supported device/app matrix, history retention, and sync behavior remain unspecified.

## Working tree note

`shots/` holds the final UI captures referenced by the README; the older `screenshots/` set was removed in REL-007. Release signing material (`Rebuilt/release.keystore`, `Rebuilt/keystore.properties`, `.env`) is local-only and must never be committed.
