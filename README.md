# Reeler

Reeler is an Android app for counting forward short-form video feed scrolls in selected apps and optionally blocking them when a daily allowance is reached.

## Project layout and toolchain

- Open the Android Gradle project in [`Rebuilt/`](Rebuilt/); the application module is `:app`.
- Android Gradle Plugin: 9.1.0.
- Gradle wrapper: 9.3.1 (`Rebuilt/gradle/wrapper/gradle-wrapper.properties`).
- Compose compiler plugin: 2.2.10.
- Android SDK: compile/target 36; minimum supported API level 29.
- Java and Kotlin bytecode target: 17. Use an installed JDK compatible with the configured Android Gradle Plugin and an Android SDK with the required platforms/build tools.

You can open `Rebuilt/` directly in Android Studio and allow Gradle sync to complete. No separate project-level build is needed from the repository root.

## Build and test

Run commands from `Rebuilt/`.

Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

macOS/Linux:

```sh
./gradlew testDebugUnitTest assembleDebug --no-daemon
```

To run only the local JVM unit tests, use `testDebugUnitTest` in place of the combined tasks. Tests use JUnit 4. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` after a successful `assembleDebug`.

If Gradle reports that it is using the wrong Java installation, set `JAVA_HOME` to an installed JDK compatible with AGP 9.1.0 before running the wrapper. For example, in PowerShell:

```powershell
$env:JAVA_HOME = 'C:\Path\To\JDK'
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

## Permissions and first use

1. Install and open Reeler.
2. Enable Reeler's accessibility service in Android Settings. The service observes accessibility events in selected apps to count forward feed scrolls and perform limit enforcement.
3. Optionally grant “Display over other apps” if you want the floating counter pill. This permission is separate from the accessibility service and is not required for the home screen or widget.
4. Choose a daily limit and enable blocking if you want Reeler to attempt to block at that limit. Select which supported apps are tracked in the app.

Android controls accessibility-service and overlay access in system settings; steps and labels can vary by Android version and device manufacturer. Review the requested permissions and Reeler's in-app explanation before enabling them.

## Current functionality

- Counts forward-dominant vertical scroll events only when a selected accessibility label identifies Instagram/Facebook Reels, YouTube Shorts, or Snapchat Spotlight in an enabled tracked app. The floating counter is shown and refreshed only while that recognized section is active; it is hidden for other or unrecognized app screens.
- Shows today's count, the effective daily limit, yesterday's count, a seven-calendar-day total, and the number of those days below the current effective limit.
- Lets the user set a daily limit through the UI (1–120) and toggle counting for each supported app. The effective limit can include same-day bonus reels.
- When blocking is enabled and the effective daily limit is reached, the accessibility service attempts to show a blocking screen after relevant events in an enabled tracked app. The blocking screen offers “Done for now” and “Scroll More” (five bonus reels).
- Offers a 15-minute break while locked. “Lock again now” clears the break and returns to ordinary limit-based enforcement; it does not force a lock below the effective limit.
- Provides an optional floating count pill, a resizable home-screen counter widget, and four themes: Purple, Emerald, Midnight, and Sunset.

## Data and platform limits

The inspected app stores settings and day-keyed counts locally with Android `SharedPreferences`. No account or cloud synchronization is implemented in this rebuild. Android app backup is enabled in the manifest, so device backup behavior may depend on Android and the user's backup settings.

Counting and blocking depend on accessibility events and selected/checked accessibility labels emitted by third-party apps and Android. Current section detection uses English labels (“Reels”, “Shorts”, “Spotlight”) and fails closed when it cannot identify the active section. Labels and accessibility trees may change by app version, language, or device; the supported package list does not guarantee every feed interaction will be counted or recognized. The accessibility service must be enabled for counting and service-driven enforcement. The overlay permission only controls the floating pill. Runtime reliability should be checked on target devices.

## Engineering workflow

Repository engineering instructions, architecture notes, task backlog, and iteration history are in [`engineering/`](engineering/). In Codex, invoke `$loop-engineering` to process up to three eligible backlog iterations under the repository's approval, verification, and handoff rules.
