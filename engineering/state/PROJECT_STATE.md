# Project state

**Last updated:** 2026-12-25
**Project:** Reeler (`Rebuilt/`)
**Active task:** COUNT-015 (counting and logo done; Play Protect open)

> COUNT-015 replaced the detection, dashboard and design-system parts described below. Until this file is rewritten at the end of that task, `SPEC.md`, `ARCHITECTURE.md` and the COUNT-015 report are current.

## Baseline

- One Android application module: `:app`.
- Kotlin / Jetpack Compose; a single `MainActivity` routes onboarding, the dashboard, and the settings screen.
- Build configuration: AGP 9.1.0; Compose compiler plugin 2.2.10; Gradle wrapper 9.3.1; compile/target SDK 36; min SDK 29; Java/Kotlin 17; app version 1.2.0 (versionCode 3).
- Build variants: `release` (sideload, keeps `REQUEST_INSTALL_PACKAGES` and the in-app installer) and `play` (`bundlePlay`, drops the permission via `src/play/AndroidManifest.xml` and sets `bool/self_update_install=false`, so the update dialog's primary action is "Open release page"). Both are signed with the same release key.
- Published: GitHub release `v1.2.0` (id 455965487) on `main` commit `5e51416`, with `Reeler-1.2.0.apk` attached.
- Release artifacts: `dist/Reeler-1.2.0.apk` (v2-signed with `CN=Reeler`, zipaligned, SHA-256 `cd20d0cb5667ac12f603426808ba2f1afb16a2f62f68842accb5caa9cf581527`), `dist/Reeler-1.2.0-play.aab` for Play internal testing, and `dist/install-reeler.bat` for adb installs. `dist/` is gitignored.
- Local-only `SharedPreferences` (`Prefs`); no database, navigation framework, DI, or third-party UI libraries.

## Strict mode

- No bonus allowance, cooldown/break, blocking or counting shutoff toggle, daily counter reset, or manual "Lock reels now".
- `DailyLimitPolicy.shouldBlock(count, dailyLimit) = count >= max(1, dailyLimit)`; `Prefs.incrementTodayStrict()` stops at the limit; `canUpdateDailyLimit` blocks raising the limit once reached.
- Section-aware: the floating pill appears only in recognized short-video sections; at/above the limit only the short-video section closes, while normal app sections stay open.

## Dashboard & settings

- Fresh-install data: `Prefs.trackedSince()` records the first tracked local date and `WeeklyStatisticsPolicy.summarize` drops earlier days, so a new install has one day rather than seven zero-filled ones; "Under limit" shows `—` below two tracked days and the time-saved card stays at zero until a reel is counted.
- Dashboard-first: wordmark + date header, ticked budget-dial hero (count, remaining reels, reset line, hairline metric footer; live/paused/locked variants), one chart with a Daily/Weekly segmented control (shared selected weekday, bar value labels, dashed limit line), time-reclaimed card with state-aware explainer, and a once-per-day streak celebration (reduced-motion aware).

## Design system

- `ui/theme/Type.kt`: Space Grotesk (wordmark, headings, metrics) + Inter (copy, labels) as bundled OFL fonts; full Material type scale with tabular figures, plus `ReelerTextStyles.eyebrow`/`.numeral`.
- `ReelerTokens` (in `Theme.kt`): `hairline`, `hairlineStrong`, `muted`, `subtleFill`, `heroWash(accent)` derived from the active palette, so all four themes share one depth language.
- `ui/ReelerComponents.kt`: `Hairline`, `SectionLabel`, `ReelerCard`, `MetricCell`, `MetricDivider`, `SegmentedControl`, `StatusPill`, `CircleIconButton`, `PrimaryButton`, `Caption`, and `ReelerSlider` (rail + round thumb, tap/drag, progress semantics) which replaces the M3 slider.
- Settings is fully designed: labelled sections, limit card with app-styled slider and conditional save, theme tiles, live floating-counter preview, brand-badged platform rows, habit-baseline card, trust footer.
- Guarded platforms use the real brand glyphs (Simple Icons, CC0) tinted with each platform's colour on rounded badges.
- Floating counter: capsule with a 30 dp progress ring, Space Grotesk count and `/ limit` (or `left`), accent border, in-place updates.
- Widget: app-type-scale layout with REELER wordmark, LIMIT chip, tabular count, status line and slim rail; four theme-aware backgrounds selected by the provider; status reflects `left today` / `limit reached` / `counting is off`.
- Onboarding (UI-ONBOARD-011): fixed header with `REELER` kicker, `01 / 04` numeral counter and a three-state step rail (current / done / upcoming); scrolling content between the header and the action bar; hydration using the real brand glyph tiles, the shared `ReelerCard` border language, `ReelerSlider` for both sliders, `MetricCell` + `MetricDivider` for the weekly/monthly/yearly projection; and a bottom action bar (hairline, `PrimaryButton`, optional `Back`, `navigationBarsPadding`) that keeps the CTA in the thumb zone. Brand labels/glyphs/colours now live in `ui/BrandMarks.kt`, shared with Settings. All four steps walked on device; captures in `shots/onboarding-*.png`. The run exposed a projection bug — `ReelProjectionsPolicy.calculate()` was fed weekly/monthly/yearly totals instead of the daily count, so step 4 read 111,020 hrs a year for 75 reels/day; it now computes from the daily estimate once and reads ~5.8 / ~25 / ~304.2 hrs.
- Settings screen: strict limit, theme, pill format, celebration toggle, guarded platforms (min 1), habit baseline, strict-rule summary, and focus reminders.

## Service reliability

- `ReelsAccessibilityService.isConnected` is process-local bound state, set in `onServiceConnected()` and cleared in `onUnbind()`/`onDestroy()`; `HomeUiState.countingOn` requires it *and* the secure-settings entry, so a service that Android killed and disabled is detected.
- Dashboard shows "Counting is off" (re-enable action) when counting is not live, and "Keep counting reliable" with a "Battery settings" action while the app is not battery-exempt. `MainActivity` opens `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` (fallback: the app's system details page) and refreshes 800 ms after resume so a just-enabled service is picked up.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` was removed in PERMISSIONS-014: the exemption state is read with `PowerManager.isIgnoringBatteryOptimizations()` (no permission) and the user sets it from the system list. The remaining declared permissions are `SYSTEM_ALERT_WINDOW` (floating counter, optional at runtime), `INTERNET` (release check) and, in the sideload build only, `REQUEST_INSTALL_PACKAGES`.

## In-app updates

- `core/update/UpdateService` reads `https://api.github.com/repos/danycli/Reeler/releases/latest`, ignores drafts/prereleases, compares the tag with the installed `versionName` (`UpdateVersion`), and picks the APK asset by name (`*release*` > `*universal*` > any `.apk`).
- `ReleaseNotesParser` produces up to four bullets (structured `<!-- update ... -->` block, else cleaned markdown bullets) for `feature_update/UpdateDialog`.
- Download: HTTPS only, `.part` file with 0–100 progress, byte-count validation, SHA-256 against the release's checksum asset when present, and an APK signing-certificate match against the installed package before the `FileProvider` install intent.
- Cadence: first check 20 s after launch, then every 6 h, gated by `Prefs.autoCheckUpdates`; `lastUpdateCheckMs` throttles and `lastDismissedUpdateVersion` suppresses repeat notices for a version the user deferred.
- Settings → App updates shows the running version, an up-to-date / `vX ready` pill, the auto-check switch, a check/install action and the last result message.
- The installer needs `REQUEST_INSTALL_PACKAGES`; without the grant the dialog explains it and opens `ACTION_MANAGE_UNKNOWN_APP_SOURCES`.
- The repository is private, so anonymous release reads return 404 and every check currently ends in "No public releases published on GitHub yet." `UpdateService.API_URL` is the single place to repoint at a public manifest.
- Device-tested against a public fixture (`markusfisch/ShaderEditor` 2.36.3 + 3.5 MB APK): notice, release-note bullet, card state, download, package/signature refusal (`The downloaded app does not match Reeler.`), `Later` persistence, 20 s background check, 6 h throttle, and the 404 message all behave as intended.
- Untested end to end: handing a valid APK to the system installer (needs a newer Reeler-signed APK), a visible download percentage, and the checksum-mismatch branch on device.
- Fixed during the run: `DashboardScreen` printed a hardcoded `Reeler 1.0.0`; it now reads `state.appVersion`.

## Testing

- JUnit 4 local tests: `DailyLimitPolicy`, `StrictLimitPolicy` (canUpdateDailyLimit), `SessionPolicy`, `ShortVideoFeedPolicy`, `TimeSavedPolicy`, `ReelProjectionsPolicy`, `WeeklyGoalPolicy`, `WeeklyStatisticsPolicy`, and the harness test.
- Unit-test command from `Rebuilt/`: `.\gradlew.bat testDebugUnitTest`.
- `UpdateVersion` (tag parsing, newer-than, normalization) and `ReleaseNotesParser` (structured block, markdown cleaning, filtering).
- `UpdateService` asset rules (`apkPriority`, `isChecksumAsset`, `parseChecksum`) — added during the device test run.
- 53 tests, 0 failures (includes the fresh-install `trackedSince` regression case).

## Verification baseline

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`; JUnit XML reports 38 tests, 0 failures, 0 errors, 0 skipped.
- USER-RELIABILITY-002 device checks: "Counting is off" shown with the service disabled; exemption action added `user,com.reeler.app` to `dumpsys deviceidle whitelist`; re-enable action opened accessibility settings and the notice cleared once the service bound; force-stop re-crashed the service and the notice returned; pill still shown over Shorts and cleared on Home.
- The installed build is now the debug APK; the previous release-signed package was removed by uninstall (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).
- Debug APK installed and launched on the connected Infinix X6812: process alive, `MainActivity` resumed, no fatal exceptions; the UI hierarchy dump confirmed the dashboard and both charts render with real data.
- The shell's configured `JAVA_HOME` points to a missing `jdk-25` path; builds use a process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`.

## Known constraints / open questions

- Short-video detection depends on English selected/checked accessibility labels; validate per app/version/device.
- No instrumentation or device-automation tests; accessibility, overlay, and widget flows remain unverified by automation.
- `isConnected` can stay `true` if the service is unbound without `onUnbind`; late service binding after the 800 ms post-resume refresh can briefly show a false "Counting is off".
- The battery exemption reduces but cannot prevent OEM task killing.
- Celebration requires a non-empty week (guard against confetti on a fresh install).
- `tracked_since` is written on first use, not at install time; when the key is absent (upgrading from an older build) it is seeded from the earliest of the last seven days with a non-zero count so existing history is not hidden. The "7-day" label still implies seven days when fewer are tracked.
- "Time saved" is `(onboarding baseline − counted reels) × ~40 s` summed over tracked days, so it is an estimate relative to the stated habit, not to the daily limit; the yearly figure uses `baseline − daily limit` and reads 0 when the limit exceeds the baseline.
- New UI copy is inlined English rather than `strings.xml` resources.
- Supported device/app matrix, history retention, and sync behavior remain unspecified.

## Working tree note

`shots/` holds the final UI captures referenced by the README; the older `screenshots/` set was removed in REL-007. UPDATE-010 added `core/update/`, `feature_update/UpdateDialog.kt`, `res/xml/update_file_paths.xml`, two test classes, manifest permissions/provider and the README permission wording; these are uncommitted with no version bump. The test phone currently holds the debug build; the finished release APK is at `Rebuilt/app/build/outputs/apk/release/app-release.apk` and was not installed because the device disconnected. Release signing material (`Rebuilt/release.keystore`, `Rebuilt/keystore.properties`, `.env`) is local-only and must never be committed.
