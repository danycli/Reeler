# REEL-04 — “Lock reels now” investigation

**Iteration:** 004
**Date:** 2026-11-19
**Outcome:** Source investigation complete; intended product behavior needs clarification

## Trace of the current behavior

### 1. Button and callback

In `MainActivity`, `HomeScreen` shows the blocking card based on `HomeUiState.locked` and `breakMinutesLeft`:

- If locked, it shows “Take a 15-min break”.
- If not locked but `breakMinutesLeft > 0`, it shows “Lock again now”.
- Otherwise it shows “Lock reels now”.

Both “Lock again now” and “Lock reels now” call the same `onLockNow` callback. The `MainActivity` callback calls `Prefs.lockNow()`, refreshes the widget, and refreshes the home state. It does not call the accessibility service or start the block Activity directly.

`breakMinutesLeft` uses integer milliseconds-to-minutes division and is clamped at zero. A cooldown with less than one full minute remaining therefore displays as zero and selects the “Lock reels now” branch even though `isUnlocked()` may remain true until the exact expiry timestamp. Pressing the button clears that partial-minute cooldown. The value is refreshed on Activity resume and after local actions; there is no per-minute timer in this Activity.

### 2. What `lockNow()` does

`Prefs.lockNow()` only sets `unlockedUntil = 0L`. It does not change today's count, daily/effective limit, blocking toggle, per-app toggles, accessibility-service state, or a separate manual-lock flag.

### 3. How locked state is computed

`Prefs.isLocked(now)` delegates to `DailyLimitPolicy.shouldBlock` with:

- count = `todayCount()`;
- limit = `effectiveLimit()` (configured daily limit plus today's bonus);
- enforcement enabled = `blockingEnabled && !isUnlocked(now)`.

`CooldownPolicy.isUnlocked` uses strict `now < unlockedUntil`. Clearing the timestamp removes the cooldown exemption, but the count must still be at least the effective limit and blocking must be enabled for `isLocked()` to return true.

### 4. Accessibility-service enforcement

The service does not observe `lockNow()` directly. It checks the computed lock state when it receives a tracked-app window-state/windows-changed event, and after it accepts and counts a positive tracked-app scroll event.

- For a tracked app window event, it schedules the block screen only when `isLocked()`, `countingEnabled`, and that app's toggle are all true.
- For scroll events, it first requires the app to be tracked, `countingEnabled`, and the app toggle enabled. It increments the daily count, then performs Back and schedules the block screen if `isLocked()` is true.
- The block Activity is started by the service after a 350 ms delay. There is no direct launch from the home-screen button.

## Exact conditions and outcomes

| Conditions after tapping | Result from current code |
| --- | --- |
| An active break exists, blocking is on, count is at/above effective limit | The unlock timestamp is cleared; refreshed home state becomes locked. Enforcement occurs on a subsequent relevant tracked-app accessibility event. |
| Count is below effective limit | `isLocked()` remains false. Clearing the timestamp does not force a lock and does not change the count. |
| Blocking toggle is off | `isLocked()` is false regardless of count/unlock timestamp; the button cannot override the toggle. |
| Accessibility service is disabled/disconnected | No service events are processed, so no block Activity is launched. `lockNow()` itself does not enforce. |
| Accessibility service is active, but the current tracked app's toggle is off | The service's window/scroll enforcement guards skip that app. Other enabled tracked apps may still be subject to the threshold. |
| Overlay permission is missing | The floating counter's `show()` returns without adding a window. This permission does not appear in `isLocked()` or the block-Activity launch conditions, so source indicates the block flow is independent of overlay permission. |
| Blocking is enabled and threshold reached, but no relevant service event occurs after the tap | Home state can show locked, but the service has no direct callback from this button to launch the block screen. Enforcement awaits an applicable event. |
| Cooldown has less than one minute remaining | UI shows zero minutes and “Lock reels now”; `isUnlocked()` may still be true. Pressing it clears the remaining cooldown, but blocking still requires the threshold and enabled gates. |

The effective limit includes same-day bonus allowance. Therefore reaching the configured base limit is insufficient when a positive bonus raises the effective limit.

## Verification evidence

- Source inspected: `MainActivity.kt`, `Prefs.kt`, `ReelsAccessibilityService.kt`, `BlockReelsOverlayActivity.kt`, `AndroidManifest.xml`, accessibility-service XML, overlay permission check, and UI strings.
- Existing `DailyLimitPolicyTest` checks the pure threshold and disabled-enforcement predicate. Existing `CooldownPolicyTest` checks timestamp expiry semantics. Neither covers the `MainActivity` callback, minute rounding/refresh behavior, actual `Prefs` storage integration, or service event response after `lockNow()`.
- `testDebugUnitTest --no-daemon` reported `BUILD SUCCESSFUL in 13s` with tasks up-to-date.
- `testDebugUnitTest --no-daemon --rerun-tasks` freshly ran: 5 bonus tests, 4 cooldown tests, 6 daily-limit tests, and 1 infrastructure test; 16 total, 0 failures, 0 errors, 0 skipped. Build reported `BUILD SUCCESSFUL in 44s`.
- `adb devices -l` returned no attached devices. The below-limit and active-break paths were not reproduced on-device.
- No production code, tests, UI, or dependencies were changed. No build task beyond the unit-test task was run.

## Confirmed behavior versus defect status

**Confirmed:** The button clears the break timestamp. It does not set an unconditional/manual lock. The existing threshold, blocking toggle, app toggle, service-connection, and accessibility-event conditions still control enforcement.

**Not confirmed as a defect:** Whether this mismatches the intended product behavior. “Lock reels now” can be read as a forced lock, but the code does not establish whether the product intended that or only intended to end a break and resume normal limit enforcement. No implementation change should be made until that contract is decided.

## Recommendation and product decision

Clarify whether the action should:

1. end an active break and resume ordinary threshold enforcement; or
2. force a lock immediately even when today's count is below the effective limit.

If option 1 is intended, the implementation already clears the break; the remaining question is whether the no-break state should display an action with this label when tapping it has no effect below threshold. If option 2 is intended, use a separate explicit manual-lock state and define its reset duration/scope; do not simulate it by incrementing the user's reel count.

Also decide whether a forced lock should respect the global blocking toggle, per-app toggles, and accessibility-service availability. Those choices affect what “lock now” means operationally.

## Files changed for REEL-04

- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`
- `engineering/reports/REEL-04-lock-reels-investigation.md`

No source or test files were modified. REEL-05 was not started; no commit or push was made.
