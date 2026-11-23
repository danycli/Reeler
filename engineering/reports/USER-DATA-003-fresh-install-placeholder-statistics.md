# USER-DATA-003 — Fresh-install statistics showed invented week data

**Date:** 2026-11-23
**Status:** Done

## Problem

A fresh install displayed a full-week picture that had never been observed:

- "Under limit 7/7" (the weekly streak stat).
- "Time saved → 7-day: 3h 51m / 347 skipped", because week savings were computed as
  `(estimatedDailyReels − count)` summed over seven zero-filled days.
- "7d avg 0.4/d" derived from the same zero-filled days.

Cause: `Prefs.history(7)` always returns today plus six previous dates with `0` for missing
keys, and `WeeklyStatisticsPolicy.summarize` counted every zero day as "under the limit", while
`TimeSavedPolicy` treated the pre-install days as days the user had actually saved reels on.

## Change

1. `Prefs.trackedSince()` returns the local date the app first tracked usage and persists it on
   first call (`tracked_since`). There is no migration path that fabricates earlier days.
2. `WeeklyStatisticsPolicy.summarize(history, effectiveLimit, trackedSince)` drops entries before
   `trackedSince`. Day counts, totals, averages, charts, and time-saved inputs all derive from the
   filtered list, so an install day shows one day, not seven.
3. `DashboardScreen` no longer presents estimates before any reel is counted:
   - "Under limit" shows `—` while fewer than two days are tracked.
   - Time saved shows `0 min / 0 skipped / 0 hrs` while the tracked window has no counted reels.
4. Added `WeeklyStatisticsPolicyTest.summarize_dropsDaysBeforeTrackedSinceSoAFreshInstallHasNoFakeWeek`.

## Scope

`Prefs`, `WeeklyStatisticsPolicy`, `MainActivity` (one call site), `DashboardScreen`, one test.
No dependency, Gradle, or counting/overlay/widget behavior change.

## Verification

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` from `Rebuilt/` → `BUILD SUCCESSFUL`;
  39 tests, 0 failures, 0 errors, 0 skipped (38 before, plus the new case).
- Device (Infinix X6812), fresh install simulated with `pm clear` and only onboarding/limit prefs:
  dashboard showed `0 / 30`, `7d avg 0.0/d`, "Time saved 0 min / 0 skipped / 0 hrs",
  "Under limit —", a single chart day, and "Weekly goal 0 / 30". No 7/7 streak and no invented
  week savings.
- Previous settings restored afterwards (limit 62, Emerald, 3 reels on epoch day 20780,
  `tracked_since` 20776 → 5 tracked days, "Under limit 5/5", time saved 2h 45m / 247).

## Limitations

- `tracked_since` is written on first `trackedSince()` call, so a user who installs but never opens
  the app until later starts their history on the first launch date, not the install date.
- Existing installs keep all seven days; only days before the recorded first-use date are dropped.
- Chart weekday labels and the "7-day" label still describe a seven-day window even when fewer
  days are tracked.
