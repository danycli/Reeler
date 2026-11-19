# REEL-02 — Test daily limit calculations

**Iteration:** 002
**Date:** 2026-11-19
**Status:** Complete — implementation and verification recorded below

## Source-derived behavior

Inspection of `Rebuilt/app/src/main/java/com/reeler/app/core/data/Prefs.kt` shows:

- `today()` returns `LocalDate.now().toEpochDay()`.
- `countFor(epochDay)` reads the integer preference key `count_<epochDay>` and uses zero when that key is absent.
- `todayCount()` reads the count for `today()`.
- `setTodayCount(count)` writes to today's key after clamping negative values to zero.
- `incrementToday()` reads today's count, adds one, persists it, and returns the result.
- `dailyLimit` defaults to `DEFAULT_DAILY_LIMIT` (30). Writes are clamped to `MIN_LIMIT` (1) through `MAX_LIMIT` (200).
- `bonusAllowance()` returns the stored bonus only when its recorded epoch day equals today; otherwise it returns zero.
- `effectiveLimit()` is the configured daily limit plus today's bonus allowance.
- `isLocked(now)` returns true only when blocking is enabled, no active unlock exists (`now < unlockedUntil` is false), and `todayCount() >= effectiveLimit()`.

`MainActivity` displays the effective limit and uses it for the count progress and under-limit statistic. `ReelsAccessibilityService` calls `incrementToday()` and then `isLocked()` after accepted scrolls. The widget and overlay also read `todayCount()` and `effectiveLimit()`.

`TrackedApps` contains package IDs and resource mappings; it does not participate in count or limit calculations. The REEL-01 report confirms JUnit 4 is already configured, so this task required no dependency changes.

## Boundary conditions and proposed tests

The current REEL-02 scope tests the pure count/limit decision, using a limit argument that represents the effective limit supplied by `Prefs`:

| Case | Input example | Expected result | Source basis |
| --- | --- | --- | --- |
| Zero count | count 0, limit 30, enforcement active | not locked | `0 >= 30` is false |
| Below limit | count 29, limit 30, enforcement active | not locked | strict below-threshold result |
| Exactly at limit | count 30, limit 30, enforcement active | locked | source uses `>=` |
| Above limit | count 31, limit 30, enforcement active | locked | source uses `>=` |
| Varied limits | counts tested at limits 1, 30, 120, and 200 | result changes at equality | configured bounds and threshold rule |
| Enforcement disabled | count at or over limit, enforcement inactive | not locked | blocking-enabled conjunct in `isLocked` |

Tests for bonus contribution/staleness, unlock/cooldown timing, actual SharedPreferences reads/writes, count increment persistence, and calendar rollover are excluded. The user explicitly deferred bonus and cooldown tests; persistence/date behavior needs a separate test seam or Android test runtime.

## Testing limitation and implementation approach

The existing `Prefs` class creates its own Android `SharedPreferences` from a `Context`. The configured local JVM test environment uses JUnit 4 and does not provide a functioning Android `Context` or a mocking library. Instantiating `Prefs` directly would therefore test Android stubs or require extra infrastructure rather than isolate the comparison.

Before any production change, the plan was to extract only the pure threshold predicate to a small Kotlin policy helper and have `Prefs.isLocked(now)` call it with the same count, effective limit, and enforcement condition. This preserves the existing returned lock decision while allowing ordinary JVM assertions without adding dependencies. No code had been changed as of this report section.

## Implementation

The test design above was recorded before changing production code. Added `DailyLimitPolicy.shouldBlock(count, effectiveLimit, enforcementEnabled)` as a pure Kotlin rule and changed `Prefs.isLocked(now)` to delegate its existing `count >= effectiveLimit` decision with enforcement active only when blocking is enabled and no unlock is active. The `Prefs` bonus calculation, cooldown calculation, UI, and stored data format were not changed. No dependencies were added or upgraded.

Added six local JVM tests in `DailyLimitPolicyTest`:

- zero and below-limit counts do not block;
- count exactly at and above the limit blocks;
- values below, at, and above limits 1, 30, 120, and 200 follow the same threshold;
- disabled enforcement does not block at or above the threshold.

The existing REEL-01 harness test remains in the test suite. No bonus or cooldown tests were added.

## Verification results

From `Rebuilt/`, with process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`:

```powershell
.\gradlew.bat testDebugUnitTest --no-daemon
.\gradlew.bat assembleDebug --no-daemon
```

- `testDebugUnitTest`: `BUILD SUCCESSFUL in 28s`; 6 tasks executed, 18 up-to-date. The task was executed and was not `NO-SOURCE`.
- `assembleDebug`: `BUILD SUCCESSFUL in 24s`; 4 tasks executed, 32 up-to-date.
- XML reports: 6 `DailyLimitPolicyTest` cases and 1 `InfrastructureVerificationTest`; total 7 tests, 0 failures, 0 errors, 0 skipped.

## Limitations and unresolved coverage

- These tests exercise the pure threshold rule called by `Prefs`; they do not instantiate `Prefs` or prove `SharedPreferences` reads/writes.
- The unit tests do not cover daily date rollover, absent preference defaults, count increment persistence, configured-limit setter clamping, current-day bonus application, or stale-day bonus exclusion. Bonus/cooldown cases were explicitly deferred; date/storage coverage needs a separate seam or Android test runtime.
- Runtime behavior on a device was not part of this task.

## Files changed for REEL-02

- `Rebuilt/app/src/main/java/com/reeler/app/core/data/Prefs.kt`
- `Rebuilt/app/src/main/java/com/reeler/app/core/domain/DailyLimitPolicy.kt`
- `Rebuilt/app/src/test/java/com/reeler/app/core/domain/DailyLimitPolicyTest.kt`
- `engineering/ARCHITECTURE.md`
- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-02-daily-limit-calculations.md`

## Final Git status

At completion, `git status --short` reports:

- Modified `Rebuilt/app/build.gradle.kts` — the existing REEL-01 JUnit dependency; this was already an uncommitted prior-iteration change and was not modified in REEL-02.
- Modified `Rebuilt/app/src/main/java/com/reeler/app/core/data/Prefs.kt` — REEL-02 policy delegation.
- Untracked `Rebuilt/app/src/main/java/com/reeler/app/core/domain/DailyLimitPolicy.kt` — REEL-02 helper.
- Untracked `Rebuilt/app/src/test/` — contains the REEL-01 harness test and REEL-02 policy tests.
- Untracked `AGENTS.md` and `engineering/` — loop workflow files from initialization; REEL-02 updated the report, architecture, task, and state documents listed above.
- Pre-existing untracked `screenshots/` and `shots/` directories remain untouched.

No commit or push was performed.
