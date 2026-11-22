# REEL-07 — README documentation

**Date:** 2026-11-19  
**Loop invocation:** Iteration 3 of 3  
**Outcome:** Done

## Changes

Expanded the root README with:

- Project location (`Rebuilt/`) and single application module (`:app`).
- AGP 9.1.0, Gradle 9.3.1 wrapper, Compose compiler plugin 2.2.10, SDK 36, min API 29, and Java/Kotlin bytecode target 17, read from checked-in Gradle files.
- Android Studio setup and Windows/macOS/Linux wrapper commands for tests and debug builds.
- Debug APK output path and guidance to use a JDK compatible with configured AGP if `JAVA_HOME` points elsewhere.
- Accessibility service and overlay permission requirements as separate capabilities.
- Existing counting, limit, blocking, break/bonus, theme, widget, and local-storage behavior.
- Explicit caveat that third-party accessibility event behavior varies and should be validated on target devices.

No app code, tests, dependencies, build configuration, or runtime behavior changed.

## Verification

Inspected `settings.gradle.kts`, project/app build files, Gradle wrapper properties and scripts, manifest, accessibility service config, UI strings, `MainActivity`, service, preferences, widget, and overlay implementation.

From `Rebuilt/`, with a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`:

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 13s`; all tasks, including tests, were `UP-TO-DATE`.
- `.\gradlew.bat testDebugUnitTest --no-daemon --rerun-tasks` → `BUILD SUCCESSFUL in 49s`; 24 tasks executed.
- Summed JUnit XML reports: 16 tests, 0 failures, 0 errors, 0 skipped.
- `git diff --check` → no whitespace errors. Git warned that modified Markdown LF endings will normalize to CRLF on a future Git touch.

No device check was needed for this documentation-only task.

## Files changed for this iteration

- `README.md`
- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-07-readme-documentation.md`

## Loop handoff

The three-iteration invocation limit has been reached. REEL-05 remains `Needs decision` until acceptable freshness, lifecycle coverage, and battery trade-offs are defined. REEL-06 and REEL-07 are done. No commit or push was made.
