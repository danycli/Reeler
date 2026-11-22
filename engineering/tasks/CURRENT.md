# Current task

**Status:** Done
**Task ID:** USER-STRICT-001 (strict-mode overhaul)
**Goal:** Enforce strict limits with no bypasses; make the floating pill and blocking section-aware; add an animated 4-step onboarding; split a dashboard-first home from a dedicated settings screen; expand unit tests.
**Initialized:** 2026-11-22
**Completed:** 2026-11-22

## Scope

- Remove bonus allowance, cooldown, blocking/counting toggle, counter reset, and manual lock.
- Strict `shouldBlock`, `incrementTodayStrict`, and `canUpdateDailyLimit` enforced in `Prefs`, the slider UI, and the block screen.
- Pill only in short-video sections; normal sections preserved at the limit; short-video dismissed at the limit.
- Animated onboarding, dashboard (hero, time-saved, unified chart, weekly-goal chart, celebration), and settings screen.

## Acceptance criteria

- [x] Bonus/cooldown/toggle/reset/lock-now removed and tests deleted.
- [x] `shouldBlock(count, dailyLimit)` strict; counting stops at the limit; raising blocked once reached.
- [x] Block screen has no "Scroll More" and a single exit action.
- [x] Pill hidden outside short-video sections; normal use preserved at the limit; short-video closed at the limit.
- [x] Animated 4-step onboarding persists selections and opens the dashboard.
- [x] Dashboard-first with top-right settings gear; dashboard shows hero, time-saved, unified chart, weekly-goal chart, and celebration.
- [x] Settings screen covers limit, appearance, platforms, and baseline.
- [x] `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` passes (38 tests, 0 failures).

## Verification results

- Build/tests: `BUILD SUCCESSFUL`; 38 tests, 0 failures/errors.
- Runtime smoke test on Infinix X6812: launched, no fatal exceptions, dashboard charts confirmed via UI dump.

## Handoff

Strict-mode overhaul is complete and builds cleanly. Next candidates: real device validation of section detection across the four apps, and possibly moving inlined UI copy into `strings.xml`. No commit/push was performed.
