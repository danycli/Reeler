# PERMISSIONS-014 — Trimming Reeler's sensitive permissions

**Date:** 2026-11-24
**Goal:** Decide which of the three sensitive permissions can be dropped or made optional without
breaking a feature, then implement the safe removals so the sideloaded APK carries fewer risk signals.

## Verdict per permission

| Permission | Used by | Drop or keep | Consequence |
| --- | --- | --- | --- |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | `MainActivity.requestBatteryExemption()` → one-tap "ignore battery optimisations" dialog | **Dropped everywhere** | The exemption *state* is read with `PowerManager.isIgnoringBatteryOptimizations()`, which needs no permission. The action now opens the system battery-optimisation list (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`), where the user sets Reeler to unrestricted. One extra tap; no feature lost. |
| `SYSTEM_ALERT_WINDOW` | `ReelCounterOverlay` (floating pill over feeds) | **Kept** | There is no way to draw the floating counter without it. Removing it deletes a shipped feature, not a risk signal. It is already optional at runtime — `Settings.canDrawOverlays()` gates the overlay and the dashboard offers "Show floating counter". |
| `REQUEST_INSTALL_PACKAGES` | `UpdateService.install()` → in-app APK update | **Kept in `release`, already absent in `play`** | The package installer refuses an install triggered by an app that does not declare it, so dropping it removes self-update entirely. The `play` build type already ships without it and turns the update action into "Open release page". |

Ranking of the three as Play Protect signals, highest first: **install-packages**, accessibility
(unavoidable — it is the product), overlay, battery exemption. So the only free removal was the battery
one; install-packages is already available as a no-self-install variant.

## Implemented

1. `AndroidManifest.xml`: removed `<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />`.
2. `MainActivity.requestBatteryExemption()`: no longer sends `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`;
   it opens `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`, falling back to the app's system details page.
3. `DashboardScreen`: the notice action changed from "Allow background" to "Battery settings", and its copy
   now says to set Reeler to unrestricted in battery settings — matching what the tap actually does.
4. README permission sections rewritten: accessibility + overlay + internet, with install-packages called
   out as sideload-only and battery status described as read-only.

## Verification

- `testDebugUnitTest assembleRelease assemblePlay bundlePlay` → `BUILD SUCCESSFUL in 2m 18s`, 53 tests, 0 failures, no warnings.
- `aapt dump permissions`:
  - `app-release.apk` → `SYSTEM_ALERT_WINDOW`, `INTERNET`, `REQUEST_INSTALL_PACKAGES` (+ generated receiver permission).
  - `app-play.apk` → `SYSTEM_ALERT_WINDOW`, `INTERNET` (+ generated receiver permission).
  - `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` is gone from both.
- Artifacts refreshed in `dist/`: `Reeler-1.2.0.apk` (19,484,090 bytes, SHA-256 `a51c95a8…222fa`),
  `Reeler-1.2.0-play.apk`, `Reeler-1.2.0-play.aab`.

## Limits

- Not exercised on a device: the phone was not connected, so the new "Battery settings" action and the
  Play build's "Open release page" update action were not tapped. The intents are the standard system
  actions, but this is compiled-only evidence for the UI change.
- The published `v1.2.0` release asset still carries the battery permission; this build needs a new
  version (or a replaced asset) before the download link matches.
- Play Protect's verdict is still certificate reputation — fewer permissions lower the signal, they do
  not clear the verdict. The appeal route in `PLAY-PROTECT-APPEAL.md` remains the direct fix.
