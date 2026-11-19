# Project state

**Last updated:** 2026-11-19
**Project:** Reeler (`Rebuilt/`)
**Active task:** None (REEL-03 completed in Iteration 003)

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

## Verification baseline

- T003, from `Rebuilt/`, `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 22s` (5 executed, 19 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (3 executed, 33 up-to-date).
- JUnit XML reports total 16 tests (5 bonus, 4 cooldown, 6 daily-limit, 1 harness), 0 failures, 0 errors, and 0 skipped. The `testDebugUnitTest` task was executed, not `NO-SOURCE`.
- The shell's configured `JAVA_HOME` points to a missing `jdk-25` path. Builds succeed with a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; no persistent environment change has been made.
- Treat this as the last recorded result, not proof that the checkout remains unchanged or that runtime behavior is verified. Recheck status and rerun verification at the start of each implementation task.

## Current known constraints / open questions

- Unit tests cover pure threshold, bonus, and cooldown rules. They do not exercise `Prefs` preference persistence, `LocalDate.now()` integration, system-clock reads, or the `cooldownMillis` preference's use (the home UI currently passes the default constant directly).
- Accessibility counting, overlay permission, widget refresh, and system navigation have not been established by automated or device tests.
- Product intent for the "Lock reels now" action below the daily limit is unknown.
- Supported device/app-version matrix, history retention needs, and desired live-refresh behavior are unspecified.
- Do not infer defects from these gaps; use the relevant task and collect evidence.

## Working tree note

`screenshots/` and `shots/` remain untracked user-provided directories. Preserve them and inspect status before any later work so they are not mistaken for iteration output.
