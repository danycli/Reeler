# UPDATE-010 — In-app updates from GitHub Releases

**Date:** 2026-11-23
**Status:** Implemented and built; live update flow blocked by repository visibility

## Source behaviour (danycli/KanbanCards, WPF)

Inspected `Services/UpdateService.cs`, `Services/IUpdateService.cs`, `Models/UpdateInfo.cs`,
`Services/ReleaseNotesParser.cs`, `ViewModels/UpdateNoticeViewModel.cs` and the notice windows.

- Background cadence: `FirstCheckDelay` 20 s, `PeriodicCheckInterval` 6 h, gated by `AutoCheckForUpdates`.
- Check: `GET /repos/{owner}/{repo}/releases/latest`, skip drafts and prereleases, parse `tag_name`,
  compare with the running version, keep `name`/`html_url`/`body`/`published_at`.
- Release-note summary: structured `<!-- update ... -->` block first, else markdown bullets with links,
  `(#123)` and `by @user` stripped, max 4 items, generic fallback line.
- Assets: installer ranked by name; a `SHA256SUMS` / `checksums.txt` / `*.sha256` asset is used for checksums.
- Download: HTTPS only, `.part` file, per-percent progress, 30 s stall timeout, byte-count validation,
  SHA-256 verification, Authenticode signer must equal the running binary's signer, then silent install.
- Duplicate suppression: `LastDismissedUpdateVersion` + `LastUpdateCheckTime` in settings.

## Android port

| Desktop | Reeler |
| --- | --- |
| `System.Version` compare | `UpdateVersion.parse/isNewer` (pads to major.minor.patch) |
| `ReleaseNotesParser` | `core/update/ReleaseNotesParser.kt` (same rules, same fallback) |
| `UpdateService.CheckForUpdatesAsync` | `UpdateService.check(currentVersion)` via `HttpURLConnection` + `org.json` |
| installer ranking | `apkPriority`: `*release*.apk` > `*universal*.apk` > other `.apk` |
| Authenticode publisher check | APK signing-certificate comparison against the installed package |
| silent Inno Setup install | `FileProvider` URI + `ACTION_VIEW` (`application/vnd.android.package-archive`) |
| `UpdateNoticeWindow` | `feature_update/UpdateDialog.kt` on the app design system |
| registry/settings flags | `Prefs.autoCheckUpdates`, `lastUpdateCheckMs`, `lastDismissedUpdateVersion` |

Behaviour that deliberately differs:

- The installer needs the user's `REQUEST_INSTALL_PACKAGES` grant; if it is missing the dialog says so and
  opens `ACTION_MANAGE_UNKNOWN_APP_SOURCES` instead of failing silently.
- Signature verification compares against the *installed* app, so a debug build rejects a release APK and
  vice versa — exactly the guard the desktop version applies to a differently-signed installer.
- Installation replaces the app in place; counts live in `SharedPreferences` and survive the update.

## Verification

- `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL`, 49 tests / 0 failures
  (10 new: `UpdateVersionTest`, `ReleaseNotesParserTest`); compile clean, no warnings.
- `aapt dump permissions` on the debug APK shows `INTERNET` and `REQUEST_INSTALL_PACKAGES`.
- Anonymous `GET .../releases/latest` for the private repo returns 404 → the UI path shows
  "No public releases published on GitHub yet."
- Device run not performed: the phone currently holds the release-signed 1.1.0, and installing the debug
  build requires uninstalling it, which deletes the local counts.

## Device verification (2026-11-24)

Run on the Infinix X6812 (Android 11) with a debug build whose `API_URL` pointed at a public fixture —
`markusfisch/ShaderEditor` latest (`2.36.3`, 3.5 MB `app-release.apk`). Steps driven over adb with
`uiautomator dump` lookups, then verified against prefs and the package list.

| Step | Observed |
| --- | --- |
| Settings → App updates card | `Reeler v1.1.0`, `Up to date` pill, auto-check switch on, `Check for updates` |
| Manual check | Notice: `UPDATE AVAILABLE`, `Reeler 2.36.3`, `A new version of Reeler is ready to install.`, `WHAT'S NEW` → `Add persistent runtime uniform for wallpapers`, buttons `Update now` / `Release notes` / `Later` |
| Card after check | pill `v2.36.3 ready`, button `Install v2.36.3`, status `Update available: v2.36.3` |
| Update now, no install grant | Android *Install unknown apps → Reeler* screen opened (expected path) |
| Update now, grant given | APK downloaded, gate refused it: `The downloaded app does not match Reeler.`; `cache/updates` empty afterwards; no foreign package installed |
| Later | `dismissed_update_version=2.36.3` persisted |
| Relaunch with aged check timestamp | Automatic check ran at the 20 s mark (`last_update_check_ms` advanced), no notice shown for a dismissed version |
| Relaunch within 6 h | Check correctly throttled, timestamp unchanged |
| Real API URL restored | `No public releases published on GitHub yet.`, no notice |

Defect found and fixed: the dashboard footer printed a hardcoded `Reeler 1.0.0`;
it now reads `state.appVersion` and shows `Reeler 1.1.0` on device.

Not proven on device: the final hand-off to the system installer (needs a newer APK signed with this
app key), a visible download percentage (the 3.5 MB fixture finished in under a second), the
checksum-mismatch branch (the fixture publishes no checksums; `parseChecksum` is unit-tested), and a
four-bullet notice (the fixture body carried one paragraph).

Note: the notice disappeared once during the session after the app returned from the system permission
screen; that coincided with a `KEYCODE_BACK` sent from the test script, i.e. the normal "Back dismisses"
behaviour, not a defect.

## Blocking issue

`danycli/Reeler` is private. GitHub answers anonymous release requests with 404, so the feature can only
report "no public releases" until either:

1. the repository is made public (simplest — the existing `v1.1.0` release and future ones become readable), or
2. `UpdateService.API_URL` is repointed at a public manifest (gist/raw file) that lists version, notes and
   APK URL.

A release newer than the installed build is also needed before the dialog can be demonstrated.
