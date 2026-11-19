# Current task

**Status:** Done
**Task ID:** REEL-03 (Iteration 003)
**Goal:** Test existing bonus allowance and cooldown behavior with deterministic inputs.
**Initialized:** 2026-11-19

## Scope

- Inspect `Prefs` and all bonus/cooldown call sites.
- Document source-derived behavior and test cases in `engineering/reports/REEL-03-bonus-and-cooldown-tests.md` before implementation.
- Add pure policy functions with explicit epoch-day/time inputs only where needed to test existing rules locally.
- Test bonus day matching, accumulation/clamp boundaries, effective-limit interaction, and cooldown start/active/expiry boundaries.
- Preserve existing REEL-01 and REEL-02 tests and behavior. No UI changes, new dependencies, commit, or push.

## Investigation and test design

- Bonus visibility compares stored bonus day to `LocalDate.now().toEpochDay()`; mismatch yields zero.
- `addBonus(amount)` writes the current day and stores `(current visible bonus + amount).coerceAtLeast(0)`. The block-screen caller supplies `SCROLL_MORE_REELS` (5). There is no direct bonus decrement; reel counts rise against the increased effective limit.
- `effectiveLimit()` is configured daily limit plus visible same-day bonus; lock comparison remains `count >= effectiveLimit`.
- Cooldown activation stores `System.currentTimeMillis() + millis`; active is strictly `now < unlockedUntil`, so exact expiry is inactive. Current UI passes the 15-minute default directly; `cooldownMillis` is not used by that path.
- Date derives from `LocalDate.now()` in the device's default time zone; cooldown uses wall-clock milliseconds. Pure policy seams will receive explicit day/time values.
- Proposed tests cover absent/stale/same-day zero and positive bonus, accumulation and zero clamp, effective-limit consumption at the last allowed count and exact threshold, unlock not started, active, just-before/exactly-at/after expiry, and zero-duration expiry.

## Measurable acceptance criteria

- [x] Investigation and proposed test behavior are recorded before code changes.
- [x] Bonus and cooldown rules are exposed through dependency-free policies used by `Prefs`.
- [x] New tests cover bonus day matching, zero/positive allowance, accumulation and clamp, effective-limit threshold, and deterministic cooldown boundaries.
- [x] Existing REEL-01 and REEL-02 tests continue to pass unchanged.
- [x] `testDebugUnitTest` and `assembleDebug` succeed.
- [x] No UI behavior or dependency versions changed; no commit or push occurred.

## Verification results

From `Rebuilt/`, using process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`:

- `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 22s`; 5 tasks executed, 19 up-to-date.
- `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s`; 3 tasks executed, 33 up-to-date.
- XML reports show 16 tests total (5 bonus, 4 cooldown, 6 daily-limit, 1 harness), 0 failures, 0 errors, 0 skipped.

## Handoff

REEL-03 is complete. Pure bonus/cooldown policy rules are tested with explicit day and time inputs. `Prefs` persistence, its integration with Android storage, and device behavior remain untested. No REEL-04 work was started; no commit or push was made.
