# Reeler

Reeler is an Android app that counts forward short-form video scrolls in the apps you choose — Instagram Reels, Facebook Reels, YouTube Shorts and Snapchat Spotlight — and blocks them once you reach your daily allowance.

## Download

Grab the signed APK from the [latest release](https://github.com/danycli/Reeler/releases/latest): `Reeler-1.1.0.apk`.

1. Download the APK on your phone and open it.
2. Allow installs from your browser/file manager when Android asks.
3. Open Reeler, then enable the accessibility service and (optionally) the overlay permission.

Reeler needs Android 10 (API 29) or newer. The APK is signed with a local release key, so uninstall any older build first if Android reports a signature mismatch.

## Screenshots

| Dashboard | Settings | Floating counter |
| --- | --- | --- |
| ![Dashboard](shots/ui-final-dashboard.png) | ![Settings](shots/ui-final-settings.png) | ![Floating counter](shots/ui-final-pill.jpg) |

| Guarded platforms | Limit reached | Home-screen widget |
| --- | --- | --- |
| ![Brands](shots/ui-final-brands.png) | ![Locked](shots/ui-final-locked.png) | ![Widget](shots/ui-final-widget.jpg) |

## What's inside

- **Live dashboard** — a single daily/weekly trend chart, a budget dial for today's allowance, and honest placeholders on a fresh install.
- **Real platform branding** — Instagram, Facebook, YouTube and Snapchat glyphs on tinted tiles in the platform list.
- **Floating counter pill** — a compact progress ring with the remaining count, shown only while a recognised Reels/Shorts/Spotlight feed is active.
- **Home-screen widget** — themed card with remaining count, limit and status line, in all four app themes.
- **Focused settings** — grouped sections, a custom slider, and save buttons that only appear when something changed.
- **Themes** — Purple, Emerald, Midnight and Sunset, each with its own surface and accent palette.
- **Limit enforcement** — blocking screen with "Done for now" and "Scroll More" (five bonus reels), plus a 15-minute break.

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

If Gradle reports that it is using the wrong Java installation, set `JAVA_HOME` to an installed JDK compatible with AGP 9.1.0 before running the wrapper.

### Release build and signing

Release signing material is never committed. The build reads, in order, these environment variables and then the gitignored `Rebuilt/keystore.properties`:

| Environment variable | `keystore.properties` key |
| --- | --- |
| `REELER_KEYSTORE_PATH` | `storeFile` (relative to `Rebuilt/`) |
| `REELER_KEYSTORE_PASSWORD` | `storePassword` |
| `REELER_KEY_ALIAS` | `keyAlias` |
| `REELER_KEY_PASSWORD` | `keyPassword` |

Copy [`.env.example`](.env.example) to `.env`, fill in the values, and create the keystore once with:

```sh
keytool -genkeypair -v -keystore Rebuilt/release.keystore -alias reeler \
  -keyalg RSA -keysize 2048 -validity 10000
```

Then build the signed APK:

```sh
cd Rebuilt && ./gradlew assembleRelease --no-daemon
# app/build/outputs/apk/release/app-release.apk
```

Without signing secrets the release task still runs but produces an unsigned APK.

## Permissions and first use

1. Install and open Reeler.
2. Enable Reeler's accessibility service in Android Settings. The service observes accessibility events in selected apps to count forward feed scrolls and perform limit enforcement.
3. Optionally grant "Display over other apps" if you want the floating counter pill. This permission is separate from the accessibility service and is not required for the home screen or widget.
4. Choose a daily limit and enable blocking if you want Reeler to attempt to block at that limit. Select which supported apps are tracked in the app.

Android controls accessibility-service and overlay access in system settings; steps and labels can vary by Android version and device manufacturer. Review the requested permissions and Reeler's in-app explanation before enabling them.

## Data and platform limits

The app stores settings and day-keyed counts locally with Android `SharedPreferences`. No account or cloud synchronization is implemented. Android app backup is enabled in the manifest, so device backup behavior may depend on Android and the user's backup settings.

Counting and blocking depend on accessibility events and selected/checked accessibility labels emitted by third-party apps and Android. Current section detection uses English labels ("Reels", "Shorts", "Spotlight") and fails closed when it cannot identify the active section. Labels and accessibility trees may change by app version, language, or device; the supported package list does not guarantee every feed interaction will be counted or recognized. The accessibility service must be enabled for counting and service-driven enforcement. The overlay permission only controls the floating pill.

## Engineering workflow

Repository engineering instructions, architecture notes, task backlog, and iteration history are in [`engineering/`](engineering/). In Codex, invoke `$loop-engineering` to process up to three eligible backlog iterations under the repository's approval, verification, and handoff rules. UI work follows `.agents/skills/mobile-app-ui-design/SKILL.md`.

## Third-party assets

Platform glyphs are from [Simple Icons](https://simpleicons.org) (CC0 1.0); see `Rebuilt/app/src/main/assets/brand/README.txt`. Bundled typefaces are Space Grotesk and Inter under the SIL Open Font License; licences are in `Rebuilt/app/src/main/assets/fonts/`.
