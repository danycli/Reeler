# Project state

**Last updated:** 2026-11-20
**Project:** Reeler (`Rebuilt/`)
**Active task:** None (USER-STATS-001 completed; REEL-08 and REEL-09 remain blocked pending target runtime evidence)

## Baseline

- One Android application module: `:app`.
- Kotlin / Jetpack Compose, single Activity-centered UI with a service, preferences store, overlay, block Activity, and widget.
- Build configuration observed: AGP 9.1.0; Compose compiler plugin 2.2.10; Gradle wrapper 9.3.1; SDK 36; min SDK 29; Java/Kotlin target 17.
- Persistent local state uses `SharedPreferences`; no database or navigation framework is present.
- Existing features are summarized in `SPEC.md`; component responsibilities and limitations are in `ARCHITECTURE.md`.

## Testing

- Local JVM unit-test infrastructure established in REEL-01: `junit:junit:4.13.2` (`testImplementation`) plus one harness-verification test in `Rebuilt/app/src/test/`.
- Unit-test command (from `Rebuilt/`): `.\gradlew.bat testDebugUnitTest`.
- No instrumentation/device tests yet; accessibility, overlay, widget, and system-navigation behavior remain unverified by automated tests.
- REEL-02 added pure `DailyLimitPolicy.shouldBlock` coverage without adding dependencies. Six policy tests cover zero, below/equal/above threshold, varied limits (1, 30, 120, 200), and disabled enforcement. The existing REEL-01 harness test also runs.
- `Prefs` is backed by Android `Context`/`SharedPreferences`; local JVM tests do not cover persisted daily counts, date rollover, the daily-limit setter clamp, or effective-limit bonus storage. No Android runtime or mocking dependency was added.
- REEL-03 added `BonusAllowancePolicy` and `CooldownPolicy`, used by `Prefs` and tested with explicit epoch-day and timestamp values. No dependency was added.
- REEL-04 source trace confirms `Prefs.lockNow()` only clears `unlockedUntil`; it does not override the daily limit. `isLocked()` still requires blocking enabled, no active break, and count at/above effective limit.
- `MainActivity` floors remaining cooldown to whole minutes; under one minute displays zero and shows “Lock reels now” although `isUnlocked()` may still be true. The callback then clears that remaining cooldown.
- REEL-05 source trace: `MainActivity` reads preferences on `onResume()` and after local callbacks; the accessibility service updates preferences, widget, and overlay but does not publish state to a visible Activity. Freshness and battery expectations are unresolved, so implementation is held.
- REEL-06 source evaluation: “Last 7 days” sums today plus six preceding local calendar dates; “Days under limit” counts all seven values below the current effective limit, including zero-count days. An empty history at positive limit yields total 0 and 7 days under limit. Report: `engineering/reports/REEL-06-weekly-statistics-evaluation.md`.
- REEL-07 expanded the root README with verified project setup, build/test commands, permission requirements, feature summary, local storage notes, and explicit accessibility/platform limitations. `testDebugUnitTest assembleDebug` succeeded; forced test execution ran 16 tests with no failures/errors/skips. Report: `engineering/reports/REEL-07-readme-documentation.md`.
- REEL-09 now filters count events to forward-dominant vertical movement in selected/checked English section labels (Instagram/Facebook Reels, YouTube Shorts, Snapchat Spotlight). The floating pill is hidden when the current window is not identified as that section; visibility is rechecked on service connection and window/content changes. Local policy tests/build pass, but actual app label/state exposure is unverified because `adb devices -l` reports no devices. Report: `engineering/reports/REEL-09-short-video-section-filtering.md`.
- USER-STATS-001 adds a dedicated statistics screen with two shared-selection weekly charts, selected-day detail, loading/error/retry, and all-zero empty states. `WeeklyStatisticsPolicy` retains today-plus-six-days and existing under-limit semantics; three JVM tests cover ordering, totals, threshold behavior, truncation, and empty data. On-device check on Infinix X6812 verified opening the screen, chart selection updating detail, theme styling, scrolling, and system Back. Load error was not forced on-device. Report: `engineering/reports/USER-STATS-001-weekly-statistics-screen.md`.

## Verification baseline

- T003, from `Rebuilt/`, `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 22s` (5 executed, 19 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (3 executed, 33 up-to-date).
- JUnit XML reports total 16 tests (5 bonus, 4 cooldown, 6 daily-limit, 1 harness), 0 failures, 0 errors, and 0 skipped. The `testDebugUnitTest` task was executed, not `NO-SOURCE`.
- The shell's configured `JAVA_HOME` points to a missing `jdk-25` path. Builds succeed with a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; no persistent environment change has been made.
- REEL-04 ran the existing unit suite: `testDebugUnitTest --no-daemon --rerun-tasks` succeeded, 16 tests with 0 failures/errors/skips. There was no attached device (`adb devices -l` empty), so no runtime reproduction was done.
- Treat this as the last recorded result, not proof that the checkout remains unchanged or that runtime behavior is verified. Recheck status and rerun verification at the start of each implementation task.

## Loop Engineering controller

- Repository-local skill: `.agents/skills/loop-engineering/SKILL.md`, invoked in Codex as `$loop-engineering`.
- One explicit invocation may process at most three eligible backlog iterations, selecting proposed/ready independent tasks in backlog order and skipping blocked or decision-dependent work.
- Each implementation task allows at most two focused repair attempts and requires `testDebugUnitTest` plus `assembleDebug`; exact results must be recorded. Documentation/investigation-only work records applicable checks and explains when an app build is not applicable.
- The skill never commits or pushes and retains human approval gates for significant architecture and release work. Setup validation did not run the autonomous loop.
- Setup report: `engineering/reports/LOOP-CONTROLLER-SETUP.md`.
- The skill now selects Backlog Mode for a bare invocation or an explicit backlog request, and User Instruction Mode when an explicit task accompanies invocation (unless backlog execution is explicitly requested). User mode is capped at five implementation/improvement cycles; both modes allow at most two focused repair attempts per failing verification stage. This setup changed no app functionality and executed neither mode. Details: `engineering/reports/LOOP-CONTROLLER-SETUP.md`.

## Current known constraints / open questions

- Unit tests cover pure threshold, bonus, cooldown, and weekly-statistics rules. They do not exercise `Prefs` preference persistence, `LocalDate.now()` integration, system-clock reads, or the `cooldownMillis` preference's use (the home UI currently passes the default constant directly).
- Existing tests do not cover the “Lock reels now” UI callback, `Prefs.lockNow()` integration, or service event response after the timestamp is cleared. Product intent for forcing a lock below limit is unresolved.
- UI rounding and refresh timing for the final partial cooldown minute are not covered by tests.
- Accessibility counting, overlay permission, widget refresh, and system navigation have not been established by automated or device tests.
- Product intent for the "Lock reels now" action below the daily limit is unknown.
- REEL-05 needs product direction on visible-screen update latency, lifecycle coverage (foreground vs multi-window), and acceptable battery/refresh trade-offs before implementation.
- REEL-09 detection deliberately fails closed when its selected/checked English label is absent or not found in the bounded 500-node accessibility-tree scan. App versions, languages, and device accessibility hierarchies may expose different labels/states; validate each target app on-device before calling platform coverage complete.
- REEL-08 source review records current event/package/section/direction/timing/lifecycle gates and a per-app runtime matrix. `adb devices -l` returned no device and `emulator` is unavailable on PATH; no app event or reliability measurements were made. Report: `engineering/reports/REEL-08-accessibility-reliability-review.md`.
- No application code or dependencies changed during this loop invocation. The combined `testDebugUnitTest assembleDebug` command was successful, but its test task was initially `UP-TO-DATE`; the subsequent `--rerun-tasks` execution freshly ran all 16 unit tests.
- Supported device/app-version matrix, history retention needs, and desired live-refresh behavior are unspecified.
- Statistics error/retry behavior is implemented and compile-verified, but a synthetic storage failure was not induced on-device. Weekly values are a snapshot captured on screen open/retry; this screen does not observe count changes while left open.
- Do not infer defects from these gaps; use the relevant task and collect evidence.

## Working tree note

`screenshots/` and `shots/` remain untracked user-provided directories. Preserve them and inspect status before any later work so they are not mistaken for iteration output.
