# USER-RELIABILITY-002 — Service recovery and battery exemption

**Date:** 2026-11-23
**Status:** Done
**Author:** implementation iteration (user-directed)

## Problem

On 2026-11-23 the floating counter stopped appearing and no reels were counted. Diagnosis on the
attached Infinix X6812 showed:

- `dumpsys accessibility` → `Crashed services:{com.reeler.app/...ReelsAccessibilityService}` and
  `Bound services:{}` (the app process was not running at all).
- `settings get secure enabled_accessibility_services` still listed the service, so the existing
  `countingOn` check (`MainActivity.isAccessibilityServiceEnabled()`) reported `true`.

Root cause: the system killed the app process (OEM task killer), which also disables the
accessibility service until it is re-enabled. The secure-settings list is therefore not evidence
that the service is running, and the UI had no way to notice the difference.

No crash record existed for `com.reeler.app` in `logcat -b crash` or `dumpsys dropbox
data_app_crash`, supporting kill-on-background rather than an application exception.

## Change

1. `ReelsAccessibilityService` companion exposes `isConnected`, set in `onServiceConnected()` and
   cleared in `onUnbind()`/`onDestroy()`. Because it is process-local static state, it is `false`
   after a process kill even when the secure-settings list still lists the service.
2. `MainActivity` now derives `countingOn` from `isAccessibilityServiceEnabled() &&
   ReelsAccessibilityService.isConnected`, and refreshes again 800 ms after `onResume()` because
   the service binds shortly after it is enabled in system settings.
3. `AndroidManifest.xml` declares `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`; `MainActivity` requests
   the exemption with `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` for its own package
   and falls back to `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`. `HomeUiState.batteryExempt`
   comes from `PowerManager.isIgnoringBatteryOptimizations`.
4. `DashboardScreen`: the "Counting is off" notice is reworded and gains a secondary
   "Allow background" action; when the service is running but the app is not exempt, a compact
   "Keep counting reliable" card offers the same action. `InfoPrompt` accepts an optional
   secondary action.

## Scope

Four source files plus one manifest line. No dependency, Gradle, navigation, policy, counting,
widget, or overlay-behavior change.

## Verification

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` from `Rebuilt/` → `BUILD SUCCESSFUL in
  2m 13s`; JUnit XML totals 38 tests, 0 failures, 0 errors, 0 skipped.
- Manual device checks on the connected Infinix X6812 (debug APK, reinstalled):
  - Service disabled (`enabled_accessibility_services` null): dashboard showed "Counting is off"
    with "Re-enable counting" and "Allow background".
  - "Allow background" opened the system exemption dialog; afterwards
    `dumpsys deviceidle whitelist` contained `user,com.reeler.app,10312` and the secondary action
    disappeared (exemption detected).
  - "Re-enable counting" opened `Settings$AccessibilitySettingsActivity`; after enabling the
    service and returning, the notice cleared (service bound, `Crashed services:{}`).
  - Re-running `am force-stop com.reeler.app` re-crashed the service and the notice correctly
    reappeared, confirming the detection is not a one-way latch.
  - Floating pill still appeared over YouTube Shorts and cleared when returning to Home.
- Backup/restore: the previously installed build was release-signed, so `adb install -r` failed
  with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. The app was uninstalled and the debug build
  installed; the user's settings (limit 62, Emerald theme, 3 reels counted today on epoch day
  20780) were restored by writing `shared_prefs/reeler_prefs.xml` through `run-as`. The old
  release-signed APK is no longer installed.

## Limitations

- Detection is process-local: if Android keeps the process alive but unbinds the service without
  calling `onUnbind`, the flag could stay `true` until the next resume.
- The `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` permission is restricted on Google Play; acceptable
  for this locally distributed build, not for Play publication without a policy decision.
- The exemption reduces but cannot prevent OEM task killing; no runtime kill/recovery loop was
  exercised beyond force-stop.
- Only YouTube was used for the pill sanity check; Instagram, Facebook and Snapchat were not
  re-exercised.

## Recommendation

If false "off" notices appear when the service binds late, add a service→UI connected callback
instead of lengthening the fixed 800 ms grace period.
