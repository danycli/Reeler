<!-- ================================================================= -->
<!-- REELER — ANDROID REEL & SHORTS COUNTER                            -->
<!-- Count the reels you watch. Keep the hours you meant to.           -->
<!-- ================================================================= -->

<div align="center">

<img src="assets/readme/reeler-logo.png" alt="Reeler logo" width="112" />

# Reeler

### How many reels did you watch today?

**Reeler counts every Reel, Short and Spotlight you watch on Android, then closes the feed at your daily limit.**<br/>
Only the feed. Your DMs stay open.

<a href="https://github.com/danycli/Reeler/releases/latest"><img src="https://img.shields.io/badge/Download_for_Android-APK-7c3aed?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK" /></a>

<a href="https://github.com/danycli/Reeler/actions/workflows/build.yml"><img src="https://github.com/danycli/Reeler/actions/workflows/build.yml/badge.svg" alt="Build status" /></a>
<img src="https://img.shields.io/github/v/release/danycli/Reeler?style=flat-square&label=Version&color=7c3aed" alt="Latest version" />
<img src="https://img.shields.io/badge/Android-10+-3ddc84?style=flat-square&logo=android&logoColor=black" alt="Android 10 or newer" />
<img src="https://img.shields.io/badge/Tracking-none-10b981?style=flat-square" alt="No tracking" />
<a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-1e293b?style=flat-square" alt="GPL-3.0 license" /></a>

<img src="docs/img/demo.gif" alt="Illustration: the counter goes from 23 to 26 as reels are swiped, then the feed closes at the limit of 26" width="800" />

[Install](#-install) · [Screenshots](#-inside-the-app) · [FAQ](#-faq) · [Privacy](PRIVACY.md) · [Contribute](CONTRIBUTING.md)

</div>

<img src="assets/readme/divider.svg" width="100%" />

## ⚡ Why Reeler

"2 hours on Instagram" is easy to shrug off. "94 reels" is not.

| | Ordinary app timer | Reeler |
| --- | --- | --- |
| **Measures** | Minutes in the whole app | Each reel you actually watched |
| **At the limit** | Closes the whole app, DMs included | Closes only the short-video feed |
| **Changing your mind** | Raise the limit any time | Once you hit it, it cannot be raised until midnight |
| **While you scroll** | Little or nothing until time runs out | A live counter over the video |

- 🎯 **Honest counting.** A reel counts once, after a second on screen. Half-swipes, replays, going back and flicking past do not count. Home feeds, stories and messages are ignored.
- 📊 **Your week at a glance.** See each day against its limit, which app the reels went to, and the time you got back.
- 🧩 **A home-screen widget**, and four colour finishes across the app.
- 🔒 **Private by design.** No account, no ads, no analytics, no third-party SDKs. Your counts are stored on your phone.

> ⭐ **If Reeler saves you an evening, [star the repo](https://github.com/danycli/Reeler).** It is how other people find it.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 📱 Inside The App

<table>
  <tr>
    <td width="25%" valign="top" align="center">
      <img src="assets/play/screenshot-1.png" alt="Today: 14 reels counted, 12 left, split by app" width="100%" />
      <br/>
      <b>Today</b>
      <br/>
      <sub>A film-reel counter, what is left, and which app it went to.</sub>
    </td>
    <td width="25%" valign="top" align="center">
      <img src="assets/play/screenshot-2.png" alt="Lock screen at the daily limit of 26 reels" width="100%" />
      <br/>
      <b>At The Limit</b>
      <br/>
      <sub>Only the feed closes. Messages and search stay open.</sub>
    </td>
    <td width="25%" valign="top" align="center">
      <img src="assets/play/screenshot-3.png" alt="Insights: seven days as a 3D bar chart against the limit" width="100%" />
      <br/>
      <b>Insights</b>
      <br/>
      <sub>Your week against the limit each day had, and the time you got back.</sub>
    </td>
    <td width="25%" valign="top" align="center">
      <img src="assets/play/screenshot-4.png" alt="Settings: daily limit slider and guarded apps" width="100%" />
      <br/>
      <b>Settings</b>
      <br/>
      <sub>Your limit, the apps to guard, the floating counter and the finish.</sub>
    </td>
  </tr>
</table>

<br/>

<img src="assets/readme/finishes.png" alt="The counter in four finishes: Royal, Emerald, Midnight and Sunset" width="100%" />

<div align="center"><b>Four Finishes</b><br/><sub>Royal, Emerald, Midnight and Sunset, across the app, the widget and the floating counter.</sub></div>

<br/>

<table>
  <tr>
    <td width="50%" valign="top" align="center">
      <img src="assets/readme/widget.png" alt="Home-screen widget in four finishes, one showing Limit reached" width="100%" />
      <br/>
      <b>Home-Screen Widget</b>
      <br/>
      <sub>Today's count, what is left and a progress bar. It starts again at midnight.</sub>
    </td>
    <td width="50%" valign="top" align="center">
      <img src="assets/readme/counter.png" alt="Floating counter showing 2 of 26" width="100%" />
      <br/>
      <b>Floating Counter</b>
      <br/>
      <sub>Sits over the feed while a reel is open, and nowhere else. You can switch it off.</sub>
    </td>
  </tr>
</table>

<sub>Screenshots show sample numbers.</sub>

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
- **System integrations**: `AccessibilityService` (counting, enforcement and the floating counter), `AppWidgetProvider` + `RemoteViews` (home-screen widget).
- **Persistence**: `SharedPreferences` through a typed `Prefs` helper; day-keyed counts (`count_<epochDay>`, per platform too), the limit each day had, theme, `tracked_since`.
- **Design system**: bundled OFL typefaces (Space Grotesk, Inter), `ReelerTokens` for depth and rules, shared components in `ui/ReelerComponents.kt`.
- **Logo**: drawn by [`assets/brand/make_logo.py`](assets/brand/make_logo.py), which writes the app vectors, the SVG and the PNGs from one set of coordinates.
- **Assets**: platform glyphs from [Simple Icons](https://simpleicons.org) (CC0 1.0) as vector drawables; no PNG density buckets.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🚀 Install

<br/>

<a href="https://github.com/danycli/Reeler/releases/latest">
  <img src="https://img.shields.io/badge/Download_Reeler_1.3.0-APK-7c3aed?style=for-the-badge&logo=android&logoColor=white" alt="Download Reeler 1.3.0" />
</a>

<br/><br/>

1. Download `Reeler-1.3.0.apk` from the [latest release](https://github.com/danycli/Reeler/releases/latest) on your phone.
2. Allow installs from your browser or file manager when Android asks.
3. Open Reeler. It explains what the **accessibility service** reads; if you agree, switch it on. Counting and blocking depend on it.
   On Android 13 or newer the switch can be greyed out for apps installed outside a store. Open Reeler in Android's app settings, tap ⋮, choose **Allow restricted settings**, then try again.
4. Pick a daily limit (1–120) and choose which apps to guard.

> **Updates:** Reeler checks this repository's releases 20 seconds after launch and every six hours. When a newer version exists it shows the release notes, downloads the APK, verifies the published SHA-256 and that the file is signed with the same key as the installed app, then opens the system installer. Turn checks off in **Settings → Updates**.

> **Updating from 1.2.0:** your limit, settings and history carry over. Reeler asks once for your agreement to use the accessibility service. If Android reports a signature mismatch, the installed copy came from somewhere else, such as Google Play: uninstall it first, which clears its counts.

<details>
  <summary><b>🛡️ If Play Protect blocks the install</b></summary>

  <br/>

Play Protect [automatically blocks](https://developers.google.com/android/play-protect/warning-dev-guidance) apps that use an accessibility service when they are installed from a browser, a chat app or a file manager. Reeler needs that service to count reels, so no build of it can avoid the block. The APK is signed, contains no third-party SDKs, and uses the network only to read this repository's GitHub releases.

Do not turn Play Protect off for this. Use whichever route your phone offers:

**A — Allow it once**, where the dialog offers it: tap **More details** (or **Details**), then **Install anyway**.

**B — Install over USB**
```sh
adb install -r Reeler-1.3.0.apk
```

If the dialog says the app conflicts with an existing package, a copy with a different signature is installed: uninstall it first, which clears its counts.

</details>

<details>
  <summary><b>📦 Release integrity</b></summary>

  <br/>

  ```
  File      Reeler-1.3.0.apk
  Size      18,697,554 bytes (17.8 MB)
  SHA-256   5a7847e847e3380a8d1b85d97a48c795a6983558d3801d236b3d617df330ab95
  Signer    CN=Reeler, O=Reeler, C=IN
  Package   com.reeler.app  •  versionCode 4  •  versionName 1.3.0
  ```

</details>

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## ❓ FAQ

**Which apps does it count?** Instagram Reels, YouTube Shorts and Facebook Reels, all tested on a real phone. Snapchat Spotlight is supported but [needs testers](https://github.com/danycli/Reeler/issues).

**Why does it need the accessibility service?** Android has no other way to tell that a reel is playing. It does nothing until you agree in the app, and what it reads is never stored or sent. [`PRIVACY.md`](PRIVACY.md) has the details.

**Why does Play Protect warn me?** It blocks apps that use accessibility when they are installed from a browser. See [Install](#-install) for what to do, and keep Play Protect on.

**Can I cheat?** You can switch the service off in Android's settings. Reeler makes scrolling on a decision instead of a reflex; it is not a jail.

**Is there an iPhone version?** No, Android only.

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
# (same code without the updater: no internet access, no install permission)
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

Reeler asks for **accessibility** and **internet**; the sideloaded APK also asks for **install packages**, solely so its own updater can install a newer version (the Play build has neither this nor internet access; Google Play updates it). Battery status is read-only: Reeler checks whether it is exempt from battery optimisation, which needs no permission, and when it is not it links to the system battery list rather than requesting the exemption. The accessibility service does nothing until you agree in the app; [`PRIVACY.md`](PRIVACY.md) says exactly what it reads. There is no account, no telemetry, and no third-party SDK: the network is used only to read this repository's public GitHub release and to download the APK you choose to install.

Honest constraints, because they matter:

- Counting depends on how each app builds its player. Instagram and YouTube are recognised by the player's id, Facebook and Snapchat by its shape, in any language. An app redesign can still break detection, and Reeler then counts nothing rather than guessing.
- Tested on a phone with Instagram, YouTube and Facebook. Snapchat Spotlight uses the same shape rule but has not been tested against the real app yet.
- Blocking works through accessibility events, so it is a strong deterrent rather than an unbreakable lock.
- OEM battery managers can still kill the service; allowing Reeler to run in the background reduces that but cannot prevent it.
- Android app backup is enabled, so counts may travel with a device backup. Nothing is ever uploaded by Reeler itself.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 📂 Repository Layout

```
Reeler/
├── Rebuilt/                  Android Gradle project (module :app)
│   └── app/src/main/
│       ├── java/com/reeler/app/
│       │   ├── TodayScreen.kt          today's counter and per-app split
│       │   ├── InsightsScreen.kt       week chart, time reclaimed
│       │   ├── SettingsScreen.kt       limits, themes, platforms
│       │   ├── ui/                     design system components + type
│       │   ├── core/domain/            counting, limits, statistics policies
│       │   ├── services/               player detection, accessibility service
│       │   ├── feature_overlay/        floating counter
│       │   ├── feature_widget/         home-screen widget
│       │   └── feature_block/          blocking screen
│       └── res/                        layouts, drawables, fonts
├── engineering/              spec, architecture, acceptance, task state
├── assets/readme/            logo, hero banner, dividers
├── assets/brand/             logo source (make_logo.py), SVG, Play icon
├── docs/                     landing page (GitHub Pages) and its images
├── assets/promo/             script that draws the demo and social card
├── assets/play/              store images and the script that frames them
└── shots/                    captures of the design before 1.3.0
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

## 📄 License

Reeler is free software under the [GNU General Public License v3.0](LICENSE). You may use, study, change and share it; if you distribute a modified version, share its source under the same license. The bundled fonts keep their own [OFL licenses](Rebuilt/app/src/main/assets/fonts/), and the platform icons are from Simple Icons (CC0). Instagram, YouTube, Facebook and Snapchat are trademarks of their owners, who are not affiliated with Reeler.

<br/>

<img src="assets/readme/divider.svg" width="100%" />

## 🤝 Connect

Built by **Danial Ahmed** (`@danycli`). Bug reports, ideas and pull requests are welcome: start with [CONTRIBUTING.md](CONTRIBUTING.md).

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
