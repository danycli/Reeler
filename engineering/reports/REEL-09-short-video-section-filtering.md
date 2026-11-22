# REEL-09 — Short-video section filtering

**Date:** 2026-11-19  
**Mode:** User Instruction Mode  
**Status:** Implementation and local verification complete; blocked pending target-device validation

## Original request

> “The thing is it is counting by detecting the slide of the finger I think, make some changes to it and make it completely bound to the reels scrolling. And there is one problem more when the desired apps of the tracking opens up the counter keep showing at the top, as I only needs to be showing and updating when the user in the reels/shorts section.”

## Evidence before changes

- `ReelsAccessibilityService.onScrolled()` previously counted any positive `scrollDeltaX` or `scrollDeltaY` from a tracked package. It did not inspect the current screen section.
- `activeTrackedPackage()` considered any foreground screen in a tracked package eligible for the counter pill.
- The existing `shots/pill-youtube.jpg` screenshot shows the pill over YouTube's standard home feed, not the Shorts player. This confirms the package-only overlay visibility issue for that captured screen.
- `adb devices -l` returned no attached devices, so current accessibility labels and selected/checked states could not be inspected for Instagram, Facebook, YouTube, or Snapchat.

## Requirements and implementation

- Count only forward-dominant vertical scroll deltas (`scrollDeltaY > 0` and at least the absolute horizontal delta).
- Require a selected/checked accessibility label for the matching surface: “Reels” for Instagram/Facebook, “Shorts” for YouTube, “Spotlight” for Snapchat.
- Fail closed on unknown package, missing/unselected label, inactive app toggle, or unavailable active-window context.
- Scope overlay display/update and window-triggered lock enforcement to the same recognized section. Schedule section reevaluation after service connection and window/content changes.
- Preserve existing count increment, 700 ms debounce, widget refresh, daily-limit predicate, blocking UI, package list, and service/overlay architecture.

Implementation is in `ShortVideoFeedPolicy.kt` and `ReelsAccessibilityService.kt`. A bounded breadth-first accessibility-node scan checks at most 500 nodes. The policy is pure and covered by `ShortVideoFeedPolicyTest`.

## Tests and build

From `Rebuilt/`, with process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`:

- Final `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 43s`; 42 tasks total, 8 executed and 34 up-to-date.
- JUnit XML reports: 20 tests, 0 failures, 0 errors, 0 skipped. The four new policy tests cover per-app markers, unselected/wrong/missing markers, whole-word matching, and vertical scroll direction boundaries.
- Earlier refinement verification exposed two compile errors in successive runs (stale helper/type references, then a JVM extension-method signature collision). Both were diagnosed and fixed; the final verification above passed without compiler warnings from the new code.
- Final review also fixed whole-word matching to continue past an earlier embedded occurrence, with a regression assertion; the final verification above includes this change.
- `git diff --check` reports no whitespace errors; Git reports expected LF-to-CRLF normalization warnings for modified Markdown/source files.

## Evaluation and remaining limitation

The implementation enforces the requested boundary in source and pure policy tests. It cannot establish that each external app exposes the expected English section label as a selected/checked accessibility node, or that the bounded tree scan reaches that node. Localization, app updates, and device accessibility trees may cause fail-closed behavior (no counting/pill) or require marker adjustments.

No Android device was attached, so acceptance of real app hierarchy signals and runtime transitions remains unmet. The task is therefore marked **Blocked pending device validation**, not fully complete. Do not claim complete platform coverage until the four target apps are checked on-device, ideally including switching between each short-video section and its regular home/browse sections.

No new library or dependency was added. No commit or push was made.

## Files changed

- `Rebuilt/app/src/main/java/com/reeler/app/core/domain/ShortVideoFeedPolicy.kt` (new)
- `Rebuilt/app/src/main/java/com/reeler/app/services/ReelsAccessibilityService.kt`
- `Rebuilt/app/src/test/java/com/reeler/app/core/domain/ShortVideoFeedPolicyTest.kt` (new)
- `README.md`
- `engineering/SPEC.md`
- `engineering/ARCHITECTURE.md`
- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
