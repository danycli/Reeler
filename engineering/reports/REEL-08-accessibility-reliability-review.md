# REEL-08 — Accessibility service reliability review

**Date:** 2026-11-19  
**Mode:** Backlog Mode, iteration 1  
**Status:** Blocked pending target-device/runtime observations

## Source-confirmed behavior

- Manifest binds `ReelsAccessibilityService` as an Android accessibility service. Its service XML requests `TYPE_VIEW_SCROLLED`, `TYPE_WINDOW_STATE_CHANGED`, `TYPE_WINDOWS_CHANGED`, and `TYPE_WINDOW_CONTENT_CHANGED`, with a 500 ms notification timeout and access to window content/view IDs.
- The only package IDs watched are Instagram (`com.instagram.android`), Facebook (`com.facebook.katana`), YouTube (`com.google.android.youtube`), and Snapchat (`com.snapchat.android`).
- For scroll counting, the event package must be tracked and enabled, the service flag must be true, and `rootInActiveWindow` must belong to the same package. Current section filtering requires a selected/checked English label: “Reels” for Instagram/Facebook, “Shorts” for YouTube, or “Spotlight” for Snapchat. The selected-label traversal is breadth-first and capped at 500 nodes; missing/unknown context fails closed.
- Count policy accepts only positive vertical deltas that are at least the absolute horizontal delta. A single service-wide timestamp applies a 700 ms debounce across all tracked apps. A qualifying scroll increments today's preference count and refreshes the widget and overlay.
- Window/content events schedule a context reevaluation after 250 ms. If the section is recognized and the existing daily lock predicate passes, the service attempts Back and schedules the block activity after a further 350 ms.
- `countingEnabled` is set true in `onServiceConnected()` and false in `onUnbind()`/`onDestroy()`. The floating pill separately requires overlay permission. These are source facts; no lifecycle/reliability result is implied.

## Runtime validation protocol

For each of the four target apps, capture:

1. Device model, Android version/API, third-party app version, locale, and accessibility/overlay permission state.
2. The selected/checked labels and accessibility package on the ordinary home/browse screen and on the reels/shorts/Spotlight screen.
3. Event type/package and `scrollDeltaX`/`scrollDeltaY` for a feed advance, reverse movement, horizontal gesture, and a scrollable non-feed panel if available.
4. Whether the count increments exactly as intended, including repeated swipes inside/outside the 700 ms debounce interval.
5. Pill visibility while entering/leaving the section and after returning from another app; service reconnect behavior.
6. Limit enforcement when entering the short-video section already at the limit and after a qualifying scroll reaches the limit.

Do not infer successful recognition for an app from another app's observation. Repeat on every target OS/app version before making compatibility claims.

## Environment and blocker

- `adb devices -l` output: `List of devices attached` with no devices listed.
- PowerShell `Get-Command emulator -ErrorAction SilentlyContinue` found no `emulator` command, so no configured emulator could be queried or run from this environment.
- `adb version` reports Android Debug Bridge 1.0.41 (platform-tools 37.0.1-15733141); this does not provide a device or app-version evidence.
- No target device/OS/app-version matrix was supplied. No per-app events, service lifecycle, overlay, or blocking behavior could be measured.

## Outcome

Source review and a repeatable data-collection matrix are complete. The backlog acceptance criteria requiring device/app version definitions and real event observations are unmet, so REEL-08 is marked **Blocked**. There is no independent eligible backlog task after REEL-08; stop until runtime access and target versions are available. No app code/tests were changed and no build/test was run.

## Files changed for this iteration

- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-08-accessibility-reliability-review.md`
