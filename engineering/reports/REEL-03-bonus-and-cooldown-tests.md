# REEL-03 — Bonus and cooldown tests

**Iteration:** 003
**Date:** 2026-11-19
**Status:** Complete — implementation and verification recorded below

## Existing behavior discovered

Inspection of `Rebuilt/app/src/main/java/com/reeler/app/core/data/Prefs.kt` and call sites shows:

### Bonus allowance

- The stored allowance is read only when its stored epoch-day key equals `LocalDate.now().toEpochDay()`; otherwise `bonusAllowance()` returns zero.
- An absent bonus-day preference defaults to epoch day `0`; the absent amount defaults to `0`.
- `addBonus(count)` records today's epoch day and stores `(bonusAllowance() + count).coerceAtLeast(0)`. Same-day additions accumulate. A stale prior-day allowance is invisible and therefore a new day's grant starts from zero.
- The current block-screen caller adds `Prefs.SCROLL_MORE_REELS`, which is 5. No production call site decrements the allowance directly.
- “Consumption” occurs through the unchanged count path: each accepted scroll increments `todayCount()`; `effectiveLimit()` is `dailyLimit + bonusAllowance()`, and blocking starts when count reaches or exceeds that effective limit. Example: with a configured limit of 30 and a same-day bonus of 5, counts 30–34 remain below the effective limit 35; count 35 reaches it.

### Cooldown

- `unlockFor(millis)` sets `unlockedUntil` to `System.currentTimeMillis() + millis`.
- `isUnlocked(now)` is exactly `now < unlockedUntil`. With the default `unlockedUntil` of 0 and ordinary nonnegative current time, cooldown is inactive. At the exact stored expiry timestamp it is inactive; it also remains inactive afterwards. Expiration does not clear the stored timestamp.
- `isLocked(now)` suppresses blocking while `isUnlocked(now)` is true; after expiry the ordinary blocking predicate applies again if the count has reached the effective limit.
- `cooldownMillis` defaults to 15 minutes and its setter clamps to nonnegative values, but the current home-screen break action passes `DEFAULT_COOLDOWN_MILLIS` directly to `unlockFor`. No current call site reads `cooldownMillis`.

### Time/date dependencies

- Bonus-day matching uses `LocalDate.now().toEpochDay()`, based on the device's default time zone.
- Cooldown timestamps use `System.currentTimeMillis()` wall-clock milliseconds.
- `isUnlocked` accepts an explicit `now`, but constructing `Prefs` still requires Android `Context`/`SharedPreferences`. `unlockFor` reads the system clock internally.

## Proposed test cases and source-derived expectations

| Area | Case | Expected result from current code |
| --- | --- | --- |
| Bonus | no bonus stored / stored day differs | visible allowance is 0 |
| Bonus | matching day with amount 0 | visible allowance is 0 |
| Bonus | matching day with positive amount | visible allowance equals stored amount |
| Bonus grant | add positive amount same day | allowance accumulates by that amount |
| Bonus grant boundary | resulting allowance below zero | stored new amount is clamped to 0 |
| Bonus rollover | stale allowance then grant on current day | prior amount is ignored; current-day grant starts from zero |
| Limit interaction | base limit 30, bonus 5, count 34 | not blocked |
| Limit interaction | base limit 30, bonus 5, count 35 | blocked by the existing `>=` rule |
| Cooldown | `unlockedUntil` 0 and now 0 or later | inactive (`now < 0` is false) |
| Cooldown activation | unlock at `now=1000` for 900000 ms | expiry is 901000; active immediately before expiry |
| Cooldown boundary | now equals expiry | inactive because comparison is strict `<` |
| Cooldown expired | now after expiry | inactive; stored timestamp remains an independent persisted value |
| Cooldown zero duration | unlock at now with duration 0 | expiry equals now and is immediately inactive |

No expected behavior is inferred beyond these operators, defaults, call sites, and constants. In particular, negative `unlockFor` durations are not used by the current UI path and are not assigned product expectations here.

## Testability plan before implementation

`Prefs` persists state directly through Android `Context` and `SharedPreferences`, while `unlockFor` reads wall time internally. The existing JUnit local JVM setup has no Android test runtime or mocking dependency. To test the calculations without introducing dependencies or changing UI, add small pure policy functions that accept stored/current epoch days and explicit timestamps/durations. `Prefs` will delegate its existing calculations to these functions. Tests will exercise the same policy code with deterministic values; persistence adapter behavior itself remains outside scope.

No production code had been changed as of this report section.

## Changes made

- Added `BonusAllowancePolicy` for same-day allowance visibility, additive adjustments with the existing zero floor, and `configuredLimit + bonusAllowance` calculation.
- Added `CooldownPolicy` for the existing `now + duration` expiry calculation and strict `now < unlockedUntil` active check.
- Updated `Prefs` to delegate its existing bonus and cooldown calculations to those pure functions. The persisted keys and values, caller-provided cooldown duration, UI, and bonus/count interaction remain unchanged.
- Added no dependencies and made no UI changes.

## Tests added

`BonusAllowancePolicyTest` covers:

- missing/stale day returns zero;
- same-day zero and positive allowance;
- adding a positive grant and clamping a negative adjustment at zero;
- a grant after rollover starts from zero visible allowance;
- base limit 30 plus bonus 5 gives effective limit 35, with count 34 below and count 35 at the blocking boundary.

`CooldownPolicyTest` covers:

- no cooldown started (`unlockedUntil` zero);
- activation from explicit `now=1000` and duration `900000` (15 minutes), active just before expiry;
- inactive exactly at expiry and after expiry;
- zero duration inactive at the same timestamp.

All dates and timestamps are explicit in tests. Existing REEL-01 harness and REEL-02 daily-limit tests remain unchanged.

## Verification results

From `Rebuilt/`, using process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`:

```powershell
.\gradlew.bat testDebugUnitTest --no-daemon
.\gradlew.bat assembleDebug --no-daemon
```

- `testDebugUnitTest`: `BUILD SUCCESSFUL in 22s`; 5 tasks executed, 19 up-to-date.
- `assembleDebug`: `BUILD SUCCESSFUL in 20s`; 3 tasks executed, 33 up-to-date.
- XML reports: 5 bonus tests, 4 cooldown tests, 6 daily-limit tests, and 1 harness test; **16 total, 0 failures, 0 errors, 0 skipped**.

## Known limitations

- Tests exercise pure policy functions, not `Prefs` with Android `SharedPreferences`; persistence, preference defaults, and actual day rollover through `LocalDate.now()` are not covered.
- `unlockFor()` clock integration is source-inspected but not executed through `Prefs`; the helper's deterministic timestamp arithmetic and active predicate are tested.
- `cooldownMillis` has a persisted getter/setter but the current home-screen action passes `DEFAULT_COOLDOWN_MILLIS` directly. This task documents that existing call path and does not change it.
- Negative cooldown durations are accepted by `unlockFor()` as written but are not used by the current UI and have no new expected behavior specified or tested.
- No device/runtime tests were run.

## Files modified

- `Rebuilt/app/src/main/java/com/reeler/app/core/data/Prefs.kt`
- `Rebuilt/app/src/main/java/com/reeler/app/core/domain/BonusAllowancePolicy.kt`
- `Rebuilt/app/src/main/java/com/reeler/app/core/domain/CooldownPolicy.kt`
- `Rebuilt/app/src/test/java/com/reeler/app/core/domain/BonusAllowancePolicyTest.kt`
- `Rebuilt/app/src/test/java/com/reeler/app/core/domain/CooldownPolicyTest.kt`
- `engineering/ARCHITECTURE.md`
- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-03-bonus-and-cooldown-tests.md`

No commit or push was made; REEL-04 was not started.
