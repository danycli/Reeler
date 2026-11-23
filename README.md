<!-- ================================================================= -->
<!-- REELER — ANDROID REEL & SHORTS COUNTER                            -->
<!-- Count the reels you watch. Keep the hours you meant to.           -->
<!-- ================================================================= -->

<div align="center">

<img src="assets/readme/reeler-logo.png" alt="Reeler" width="104" />

<br/><br/>

<img src="assets/readme/hero-banner.svg" alt="Reeler — count the reels you watch, keep the hours you meant to" width="100%" />

<br/><br/>

<a href="https://github.com/danycli/Reeler/releases/latest"><img src="https://img.shields.io/badge/Download-APK_18.5_MB-7c3aed?style=flat-square&logo=android&logoColor=white" alt="Download APK" /></a>
&nbsp;
<img src="https://img.shields.io/badge/Version-1.2.0-1e293b?style=flat-square&logo=git&logoColor=a78bfa" alt="Version 1.2.0" />
&nbsp;
<img src="https://img.shields.io/badge/Platform-Android_10+-3ddc84?style=flat-square&logo=android&logoColor=black" alt="Android 10+" />
&nbsp;
<img src="https://img.shields.io/badge/Language-Kotlin-7f52ff?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
&nbsp;
<img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285f4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
&nbsp;
<img src="https://img.shields.io/badge/Data-Local_Only-10b981?style=flat-square&logo=sqlite&logoColor=white" alt="Local only" />

<br/><br/>

<em>"A limit you can see beats a limit you meant to keep."</em>

<br/><br/>

</div>

<img src="assets/readme/divider.svg" width="100%" />

## ⚡ What Reeler Is

Reeler is a native Android app that **counts the short-form videos you scroll past** — Instagram Reels, Facebook Reels, YouTube Shorts, Snapchat Spotlight — and **stops the feed when you hit your daily allowance**.

It is not a screen-time dashboard that tells you about yesterday. It sits on the gesture itself: one swipe forward is one reel, counted the moment it happens, with a floating counter over the video, a home-screen widget, and a blocking screen that offers five bonus reels or the exit.

No account, no sign-in, no server. Every number lives on your phone.

<br/>

<table>
  <tr>
    <td width="33.3%" valign="top">
      <h4>🎯 Count What Matters</h4>
      <p>Forward scrolls inside recognised Reels, Shorts and Spotlight feeds only. Other screens, stories and messages are ignored, and detection fails closed.</p>
    </td>
    <td width="33.3%" valign="top">
      <h4>🛑 Enforce Gently</h4>
      <p>A strict daily limit with a blocking screen, a 15-minute break, and five bonus reels when you decide the day is not over yet.</p>
    </td>
    <td width="33.3%" valign="top">
      <h4>🔒 Stay Local</h4>
      <p>Settings and day-keyed counts are stored in <code>SharedPreferences</code>. Nothing leaves the device, no analytics, no third-party SDKs.</p>
    </td>
  </tr>
</table>

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 📱 Inside The App

A single design system across every surface: Space Grotesk for numbers and headings, Inter for everything you read, hairline dividers instead of boxes, and four themes — Purple, Emerald, Midnight and Sunset.

<br/>

<table>
  <tr>
    <td width="50%" valign="top" align="center">
      <img src="shots/ui-final-dashboard.png" alt="Dashboard with budget dial and trend chart" width="100%" />
      <br/>
      <b>Dashboard</b>
      <br/>
      <sub>A ticked budget dial for today, one Daily / Weekly trend chart, and time reclaimed from the reels you did not watch.</sub>
    </td>
    <td width="50%" valign="top" align="center">
      <img src="shots/ui-final-settings.png" alt="Settings with grouped sections" width="100%" />
      <br/>
      <b>Settings</b>
      <br/>
      <sub>Grouped sections, a custom limit slider, theme tiles, a live pill preview, and save buttons that appear only when something changed.</sub>
    </td>
  </tr>
</table>

<br/>

<table>
  <tr>
    <td width="33.3%" valign="top" align="center">
      <img src="shots/ui-final-brands.png" alt="Guarded platforms with real app logos" width="100%" />
      <br/>
      <b>Guarded Platforms</b>
      <br/>
      <sub>Real Instagram, Facebook, YouTube and Snapchat marks on brand-tinted tiles.</sub>
    </td>
    <td width="33.3%" valign="top" align="center">
      <img src="shots/ui-final-pill.jpg" alt="Floating counter over a reel" width="100%" />
      <br/>
      <b>Floating Counter</b>
      <br/>
      <sub>A progress ring and the remaining count, shown only while a recognised feed is open.</sub>
    </td>
    <td width="33.3%" valign="top" align="center">
      <img src="shots/ui-final-widget.jpg" alt="Home-screen widget" width="100%" />
      <br/>
      <b>Home-Screen Widget</b>
      <br/>
      <sub>Remaining count, limit and a status line, themed to match the app.</sub>
    </td>
  </tr>
</table>

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🛠️ Built With

<p>
  <img src="https://img.shields.io/badge/Kotlin_2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack_Compose_1.7-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Material_3-6750A4?style=flat-square&logo=materialdesign&logoColor=white" alt="Material 3" />
  <img src="https://img.shields.io/badge/Android_Gradle_Plugin_9.1-3DDC84?style=flat-square&logo=gradle&logoColor=black" alt="AGP" />
  <img src="https://img.shields.io/badge/compileSdk_36-1e293b?style=flat-square&logo=android&logoColor=3DDC84" alt="compileSdk 36" />
  <img src="https://img.shields.io/badge/JUnit_4-25A162?style=flat-square&logo=junit5&logoColor=white" alt="JUnit 4" />
</p>

- **Runtime**: single-module Android app, JDK 17 bytecode, Kotlin 2.2 with the Compose compiler plugin.
- **System integrations**: `AccessibilityService` (counting and enforcement), `SYSTEM_ALERT_WINDOW` overlay (floating pill), `AppWidgetProvider` + `RemoteViews` (home-screen widget).
- **Persistence**: `SharedPreferences` through a typed `Prefs` helper; day-keyed counts (`count_<epochDay>`), effective limit, theme, `tracked_since`.
- **Design system**: bundled OFL typefaces (Space Grotesk, Inter), `ReelerTokens` for depth and rules, shared components in `ui/ReelerComponents.kt`.
- **Assets**: platform glyphs from [Simple Icons](https://simpleicons.org) (CC0 1.0) as vector drawables; no PNG density buckets.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🚀 Install

<br/>

<a href="https://github.com/danycli/Reeler/releases/latest">
  <img src="https://img.shields.io/badge/Download_Reeler_1.2.0-APK-7c3aed?style=for-the-badge&logo=android&logoColor=white" alt="Download Reeler 1.2.0" />
</a>

<br/><br/>

1. Download `Reeler-1.2.0.apk` from the [latest release](https://github.com/danycli/Reeler/releases/latest) on your phone.
2. Allow installs from your browser or file manager when Android asks.
3. Open Reeler and enable the **accessibility service** — counting and blocking depend on it.
4. Optionally grant **Display over other apps** for the floating counter. The home screen and widget work without it.
5. Pick a daily limit (1–120), choose which apps to guard, and enable blocking.

> **Updates:** Reeler checks this repository's releases 20 seconds after launch and every six hours. When a newer version exists it shows the release notes, downloads the APK, verifies the published SHA-256 and that the file is signed with the same key as the installed app, then opens the system installer. Turn checks off in **Settings → App updates**.

> **Signature note:** this build uses a new release key. If Android reports a signature mismatch over an older install, uninstall the old build first — that clears its local counts.

<details>
  <summary><b>🛡️ If Play Protect blocks the install</b></summary>

  <br/>

Reeler declares the **Accessibility service**, **overlay** and **internet** permissions, plus **install-packages** in the sideloaded build so its updater can install a newer APK (the Play build drops that one). Battery-optimisation status is read without any permission — no exemption is requested. It is signed by an independent developer instead of being distributed through Google Play, and Play Protect treats that combination as unverified and can stop the install with *“Unsafe app blocked”* or *“App scan recommended”*.

The APK is not the problem — it is v2-signed, zipaligned, contains no third-party SDKs, and uses the network only to read this repository's GitHub releases. Play Protect is making a trust decision about an unknown signing certificate. Pick whichever route your screen offers:

**A — Allow it once**
1. On the Play Protect dialog tap **More details** (some builds label it **Details** or **Learn more**).
2. Tap **Install anyway**. The dialog then finishes the normal package install.

**B — Pause scanning for the install**
1. Play Store → profile picture → **Play Protect** → ⚙️ **Settings**.
2. Turn off **Scan apps with Play Protect**.
3. Install the APK.
4. Turn scanning back on — Reeler keeps working either way.

**C — Install over USB**
```sh
adb install -r Reeler-1.2.0.apk
```
adb installs bypass Play Protect scanning entirely.

**D — If the button is missing**
Use the `adb install` route above. If the dialog says the app conflicts with an existing package, an older build with a different signature is still installed: `adb uninstall com.reeler.app` first (this clears local counts).

> A Play Protect verdict follows the signing certificate, not the file, so it cannot be removed by re-building the APK. Two things clear it: distributing through Google Play (internal testing is enough), or filing Google's [Play Protect appeal](https://support.google.com/googleplay/android-developer/contact/protectappeals) for the release APK with its SHA-256 and a VirusTotal scan. Every APK built from this repository carries the same local certificate, so the warning can reappear on each new version until one of those is done.

</details>

<details>
  <summary><b>📦 Release integrity</b></summary>

  <br/>

  ```
  File      Reeler-1.2.0.apk
  Size      19,484,090 bytes (18.6 MB)
  SHA-256   a51c95a802a0163f21e00c4ea85d870df80f10616560f62f233363b928d222fa
  Signer    CN=Reeler, O=Reeler, C=IN
  Package   com.reeler.app  •  versionCode 3  •  versionName 1.2.0
  ```

</details>

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🧱 Build From Source

Run everything from `Rebuilt/`. The project opens directly in Android Studio.

```sh
# unit tests + debug build
./gradlew testDebugUnitTest assembleDebug --no-daemon

# signed release APK → app/build/outputs/apk/release/app-release.apk
./gradlew assembleRelease --no-daemon

# Play build for the store → app/build/outputs/bundle/play/app-play.aab
# (same code, but no REQUEST_INSTALL_PACKAGES: updates open the release page)
./gradlew bundlePlay --no-daemon
```

<details>
  <summary><b>🔐 Release signing setup</b></summary>

  <br/>

Signing material is never committed. The build reads these environment variables first, then the gitignored `Rebuilt/keystore.properties`:

| Environment variable | `keystore.properties` key |
| --- | --- |
| `REELER_KEYSTORE_PATH` | `storeFile` (relative to `Rebuilt/`) |
| `REELER_KEYSTORE_PASSWORD` | `storePassword` |
| `REELER_KEY_ALIAS` | `keyAlias` |
| `REELER_KEY_PASSWORD` | `keyPassword` |

```sh
cp .env.example .env      # then fill in the values
keytool -genkeypair -v -keystore Rebuilt/release.keystore -alias reeler \
  -keyalg RSA -keysize 2048 -validity 10000
```

Without signing secrets the release task still runs, but produces an unsigned APK.

</details>

<details>
  <summary><b>📋 Toolchain</b></summary>

  <br/>

  | Component | Version |
  | --- | --- |
  | Android Gradle Plugin | 9.1.0 |
  | Gradle wrapper | 9.3.1 |
  | Compose compiler plugin | 2.2.10 |
  | compileSdk / targetSdk | 36 |
  | minSdk | 29 (Android 10) |
  | Java / Kotlin target | 17 |

</details>

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🔒 Permissions, Data & Limits

Reeler asks for **accessibility**, **overlay** and **internet**; the sideloaded APK also asks for **install packages**, solely so its own updater can install a newer version (the Play build omits it and opens the release page instead). Battery status is read-only: Reeler checks whether it is exempt from battery optimisation, which needs no permission, and when it is not it links to the system battery list rather than requesting the exemption. There is no account, no telemetry, and no third-party SDK: the network is used only to read this repository's public GitHub release and to download the APK you choose to install.

Honest constraints, because they matter:

- Counting depends on accessibility labels (`Reels`, `Shorts`, `Spotlight`). English labels are matched; a third-party app changing its accessibility tree or a non-English device can break detection, and Reeler then counts nothing rather than guessing.
- Blocking works through accessibility events, so it is a strong deterrent rather than an unbreakable lock.
- OEM battery managers can still kill the service; the exemption request reduces that but cannot prevent it.
- Android app backup is enabled, so counts may travel with a device backup. Nothing is ever uploaded by Reeler itself.
- The floating pill and widget reflect the current day only; there is no history screen yet.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 📂 Repository Layout

```
Reeler/
├── Rebuilt/                  Android Gradle project (module :app)
│   └── app/src/main/
│       ├── java/com/reeler/app/
│       │   ├── DashboardScreen.kt      budget dial, trend chart
│       │   ├── SettingsScreen.kt       limits, themes, platforms
│       │   ├── ui/                     design system components + type
│       │   ├── core/domain/            counting, limits, statistics policies
│       │   ├── services/               accessibility service
│       │   ├── feature_overlay/        floating counter
│       │   ├── feature_widget/         home-screen widget
│       │   └── feature_block/          blocking screen
│       └── res/                        layouts, drawables, fonts
├── engineering/              spec, architecture, acceptance, task state
├── assets/readme/            logo, hero banner, dividers
└── shots/                    current UI captures
```

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🧾 Engineering Notes

This project is built with a documented loop: every change records its goal, scope, acceptance criteria and verification evidence before it ships.

- [`engineering/SPEC.md`](engineering/SPEC.md) — what the app must do.
- [`engineering/ARCHITECTURE.md`](engineering/ARCHITECTURE.md) — component boundaries and data flow.
- [`engineering/ACCEPTANCE.md`](engineering/ACCEPTANCE.md) — how a change is judged.
- [`engineering/state/PROJECT_STATE.md`](engineering/state/PROJECT_STATE.md) — current snapshot.
- [`engineering/state/ITERATION_LOG.md`](engineering/state/ITERATION_LOG.md) — dated history, limitations included.
- [`engineering/reports/`](engineering/reports/) — per-iteration reports.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🤝 Connect

Built by **Danial Ahmed** (`@danycli`). Open to feedback, bug reports and ideas about attention, focus tooling and native Android.

<div align="center">

<br/>

<a href="https://github.com/danycli">
  <img src="https://img.shields.io/badge/GitHub-danycli-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub" />
</a>
&nbsp;&nbsp;
<a href="https://github.com/danycli/Reeler/issues">
  <img src="https://img.shields.io/badge/Report-an_Issue-7c3aed?style=for-the-badge&logo=github&logoColor=white" alt="Report an issue" />
</a>
&nbsp;&nbsp;
<a href="https://www.linkedin.com/in/danial-ahmed-92b908376/">
  <img src="https://img.shields.io/badge/LinkedIn-Danial_Ahmed-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white" alt="LinkedIn" />
</a>
&nbsp;&nbsp;
<a href="https://www.instagram.com/un_available_ds/">
  <img src="https://img.shields.io/badge/Instagram-un__available__ds-E4405F?style=for-the-badge&logo=instagram&logoColor=white" alt="Instagram" />
</a>

<br/><br/>

</div>

<a href="https://github.com/danycli/Reeler">
  <img src="assets/readme/footer-banner.svg" alt="Count the scrolls. Keep the hours." width="100%" />
</a>
