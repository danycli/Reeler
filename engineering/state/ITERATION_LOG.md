# Iteration log

Append a dated entry after every iteration, including initialization, implementation, blocked work, or a stopped attempt. Preserve earlier entries.

## 2026-11-19 — Engineering workflow initialization

- **Task:** Initialize persistent loop engineering workspace.
- **Outcome:** Created root guidance, product/architecture/acceptance references, initial backlog, current-task record, project state, and reports guidance.
- **Source review:** Rechecked the actual Kotlin components and Gradle configuration in `Rebuilt/` before documenting behavior.
- **Application code/dependencies:** No application source or build configuration changes were made; no feature or test infrastructure was implemented.
- **Verification reference:** Prior audit recorded `testDebugUnitTest assembleDebug --no-daemon` successful for debug build, with test tasks `NO-SOURCE`. This initialization did not rerun the build because it changed documentation only.
- **Open:** Await user selection/authorization of a backlog task.

## 2026-11-19 — REEL-01: Add unit testing infrastructure (Iteration 001)

- **Task:** Establish minimal local JVM unit-testing infrastructure for the `:app` module.
- **Outcome:** Done. Added `testImplementation("junit:junit:4.13.2")` to `Rebuilt/app/build.gradle.kts` and created `Rebuilt/app/src/test/java/com/reeler/app/InfrastructureVerificationTest.kt`.
- **Verification:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` from `Rebuilt/` → `BUILD SUCCESSFUL in 31s`. `testDebugUnitTest` ran 1 test (0 failures); `assembleDebug` succeeded. Report: `engineering/reports/REEL-01-unit-testing-infrastructure.md`.
- **Environment note:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2` (the configured `JAVA_HOME` points to a missing `jdk-25`).
- **Open:** Await user selection of the next backlog item. REEL-02/REEL-03 are natural next steps but require deterministic time seams and/or a testable `Prefs` abstraction.

## 2026-11-19 — REEL-01 verification confirmation

- **Task:** T001 / REEL-01. The implementation and state files were already present in the working tree at the start of this verification turn; reviewed the one-dependency Gradle diff and the `src/test` harness test without changing application source.
- **Commands from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 20s` (`UP-TO-DATE`); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (`UP-TO-DATE`).
- **Fresh test execution:** `.\gradlew.bat testDebugUnitTest --no-daemon --rerun-tasks` → `BUILD SUCCESSFUL in 1m 1s`; JUnit XML reports 1 test, 0 failures, 0 errors, 0 skipped.
- **Environment:** Process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; the configured `jdk-25` path remains invalid.
- **Outcome:** T001 acceptance criteria confirmed. No commit/push and no next task started.

## 2026-11-19 — REEL-02: Test daily limit calculations (Iteration 002)

- **Investigation:** Confirmed from `Prefs.kt` that counts are stored under the current epoch-day key, default to zero, and increment by one; configured limits default to 30 and clamp to 1–200; `effectiveLimit()` adds the current day's bonus; `isLocked()` uses blocking enabled, unlock expiry, and `count >= effectiveLimit`.
- **Test design:** Recorded in `engineering/reports/REEL-02-daily-limit-calculations.md` before production edits. Direct `Prefs` instantiation needs Android `Context`/`SharedPreferences`, unavailable as usable local JVM implementations in the current JUnit-only setup. Extracted only the pure threshold decision; no new test library.
- **Changes:** Added `DailyLimitPolicy` and six policy tests. `Prefs.isLocked` delegates the existing threshold condition. No bonus/cooldown tests, UI edits, dependency upgrades, or storage changes.
- **Verification from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 28s` (6 executed, 18 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 24s` (4 executed, 32 up-to-date). XML reports: 7 tests total, 0 failures/errors/skips.
- **Environment:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; persistent environment unchanged.
- **Outcome:** REEL-02 done. Persistence/date boundaries and bonus/cooldown behavior remain untested and documented. No commit/push; no next task started.

## 2026-11-19 — REEL-03: Test bonus and cooldown logic (Iteration 003)

- **Investigation:** `bonusAllowance()` exposes the stored amount only for today's epoch day; `addBonus()` stores today's day and adds the adjustment with a zero floor; bonus raises `effectiveLimit()` and is not directly decremented. `unlockFor()` stores wall-clock now plus duration; `isUnlocked(now)` is true only strictly before expiry. The current UI passes the 15-minute default, while `cooldownMillis` is not used by that flow.
- **Test design:** Recorded in `engineering/reports/REEL-03-bonus-and-cooldown-tests.md` before implementation. Existing persistence and time calls are Android/system dependent, so pure policy functions accept explicit dates and timestamps.
- **Changes:** Added `BonusAllowancePolicy` and `CooldownPolicy`; `Prefs` delegates existing calculations. Added 5 bonus tests and 4 cooldown tests. No UI edits, dependencies, or REEL-04 changes.
- **Verification from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 22s` (5 executed, 19 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (3 executed, 33 up-to-date). XML reports: 16 total tests, 0 failures/errors/skips.
- **Environment:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; persistent environment unchanged.
- **Outcome:** REEL-03 done. Prefs persistence and runtime integration remain untested. No commit/push; stopped after this iteration.
