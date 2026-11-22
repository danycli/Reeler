# REEL-05 — Live counter synchronization investigation

**Date:** 2026-11-19  
**Loop invocation:** Iteration 1 of at most 3  
**Outcome:** Source investigation complete; implementation needs product direction.

## Source-confirmed update paths

- `MainActivity` owns Compose `HomeUiState`. `refresh()` reads current `Prefs` values and is called from `onResume()` and local UI callbacks. No listener, Flow, observer, service callback, or periodic refresh updates that state while the Activity remains visible.
- `ReelsAccessibilityService.onScrolled()` increments the stored daily count, calls `CounterWidgetProvider.refresh()`, and updates the service-held overlay. It does not message or otherwise publish state into `MainActivity`.
- `CounterWidgetProvider.refresh()` rebuilds widget views from `Prefs` and updates existing widget IDs. `onUpdate()` also builds views from the current preferences. The widget is separately refreshed by service connection, service unbind, and local UI paths visible in the inspected source.
- `ReelCounterOverlay` is directly updated by the accessibility service for accepted scrolls. Its visibility is synchronized after window events with a delayed check; it reads the current count and limit when shown.
- On return from another Activity/app, `MainActivity.onResume()` reloads preferences. If the Activity remains resumed/visible without resuming (for example, a multi-window situation), the inspected source has no explicit external-update path.

## Implications and limits

The source establishes that the Activity can be stale while it remains active as the service changes preferences. It does not establish a user-accepted maximum staleness or prove a user-visible defect; no target freshness has been specified and no device measurement was performed. Choosing polling, lifecycle-aware polling, a local event mechanism, or another approach affects battery use and implementation scope.

## Decision needed before implementation

Define:

1. Maximum acceptable delay for the open home screen to reflect a counted scroll.
2. Whether synchronization is required only while the Activity is foreground/resumed or also while it is visible in multi-window.
3. Acceptable battery/refresh trade-off and whether a timer/polling interval is acceptable.
4. Expected behavior for the final partial day-boundary or changes made by other app components, if relevant to the chosen freshness target.

## Verification

- Inspected `MainActivity.kt`, `ReelsAccessibilityService.kt`, `CounterWidgetProvider.kt`, `ReelCounterOverlay.kt`, and `Prefs.kt`.
- No app build/test was run; this iteration made no implementation or test changes.
- Runtime synchronization while visible/after app return was not measured on a device.

## Files changed for this iteration

- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-05-live-counter-sync-investigation.md`

No app source, tests, UI, dependencies, or build files were changed.
