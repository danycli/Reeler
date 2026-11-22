# Project state

**Last updated:** 2026-11-22
**Project:** Reeler (`Rebuilt/`)
**Active task:** None (strict-mode overhaul completed this iteration)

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

- Dashboard-first: count hero, time-saved card, unified daily-vs-limit Canvas chart, weekly-goal Canvas chart (shared selected weekday), and a once-per-day streak celebration (reduced-motion aware).
- Settings screen: strict limit, theme, pill format, celebration toggle, guarded platforms (min 1), habit baseline, strict-rule summary, and focus reminders.

## Testing

- JUnit 4 local tests: `DailyLimitPolicy`, `StrictLimitPolicy` (canUpdateDailyLimit), `SessionPolicy`, `ShortVideoFeedPolicy`, `TimeSavedPolicy`, `ReelProjectionsPolicy`, `WeeklyGoalPolicy`, `WeeklyStatisticsPolicy`, and the harness test.
- Unit-test command from `Rebuilt/`: `.\gradlew.bat testDebugUnitTest`.

## Verification baseline

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`; JUnit XML reports 38 tests, 0 failures, 0 errors, 0 skipped.
- Debug APK installed and launched on the connected Infinix X6812: process alive, `MainActivity` resumed, no fatal exceptions; the UI hierarchy dump confirmed the dashboard and both charts render with real data.
- The shell's configured `JAVA_HOME` points to a missing `jdk-25` path; builds use a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`.

## Known constraints / open questions

- Short-video detection depends on English selected/checked accessibility labels; validate per app/version/device.
- No instrumentation or device-automation tests; accessibility, overlay, and widget flows remain unverified by automation.
- Celebration requires a non-empty week (guard against confetti on a fresh install).
- New UI copy is inlined English rather than `strings.xml` resources.
- Supported device/app matrix, history retention, and sync behavior remain unspecified.

## Working tree note

`screenshots/` and `shots/` remain untracked user-provided directories; preserve them.
