# Play Protect block — why it happens and the official way out

## Why an APK cannot be "built" to avoid it

Play Protect is a Google-side reputation and safety verdict, not a property of the file. Reeler requests
three sensitive capabilities — accessibility service, overlay, and battery-exemption — and is signed with
a certificate that has no install history. Play Protect treats "unknown certificate + high-risk
permissions, delivered outside Play" as unverified and blocks or warns. Nothing about APK size,
compression, signature scheme version, or minification changes that: a 2 MB build and a 200 MB build are
judged the same way. This is also why debug-signed test builds often install without a warning while the
release build does not — the debug key is one Android has already seen installed many times on that
device.

## Which dialog you are looking at

| Wording | Meaning | Fix |
| --- | --- | --- |
| *Play Protect doesn't recognize this app's developer* / *Unsafe app blocked* | Unknown signing certificate, no install base | Appeal (below), Play distribution, or install anyway |
| *App scan recommended* | Softer warning, install can continue | *Install anyway* |
| Blocked only on a file-manager install, while `adb install` works | Installer path, not the APK | Install through a browser the OS trusts, or adb |
| Blocked on *every* path including adb | Device policy / developer verification | Check the dialog wording; see the last section |

## The appeal — no Play Store account needed

Google publishes an appeal route for apps blocked by Play Protect:
<https://developers.google.com/android/play-protect/warning-dev-guidance>
→ **File a Play Protect appeal**: <https://support.google.com/googleplay/android-developer/contact/protectappeals>

The form is for apps that are *not* on Play (if the app is on Play, use the removal appeal instead).

### Pre-filled submission data

| Field | Value |
| --- | --- |
| Developer name | `danycli` |
| Package name | `com.reeler.app` |
| App name | Reeler — Reel Counter |
| APK to appeal | `dist/Reeler-1.2.0.apk` (the GitHub release asset) |
| Size | 19,484,134 bytes |
| SHA-256 | `09f684a50c979d7f66e8f8834c1b676fe1b129944f2c28e5349f56adaa694e4a` |
| Signing certificate | `CN=Reeler, O=Reeler, C=IN`, cert SHA-256 `f1f0e0ed204b9f5b5868ccf6806a511d86a8a4a9cc036f041923a60a4a74f1bc` |
| Source | <https://github.com/danycli/Reeler> |

### Step 1 — build the exact APK users install

Appeal the release asset, not a local rebuild. If you rebuild, update the SHA-256 here first:

```sh
sha256sum dist/Reeler-1.2.0.apk
```

### Step 2 — scan it on VirusTotal

Upload `dist/Reeler-1.2.0.apk` at <https://www.virustotal.com> (a free account is enough). The form asks
for the **"SHA256 Hash of the apk of the uploaded file on Virus Total"** — copy the hash exactly as
VirusTotal reports it and keep the report URL.

### Step 3 — justification text

```
Reeler (com.reeler.app) is a local screen-time limiter published as an open-source APK from
github.com/danycli/Reeler. It counts short-form videos (Reels, Shorts, Spotlight) and closes the
short-video feed when the user's own daily limit is reached.

Permissions and why they are needed:
- BIND_ACCESSIBILITY_SERVICE: the only way Android exposes view-hierarchy and scroll events used to
  count a reel and to close the feed. The service reads no text, captures no credentials, performs no
  gestures for the user and transmits nothing.
- SYSTEM_ALERT_WINDOW: optional floating counter drawn over the feed.
- REQUEST_IGNORE_BATTERY_OPTIMIZATIONS: keeps counting alive with the screen off; optional.
- REQUEST_INSTALL_PACKAGES: used only by the app's own updater to install a newer version of itself
  from this project's GitHub releases. The Play build of the same app omits this permission entirely.

The app has no network destination other than an optional GET to the GitHub releases API, no account
system, no analytics, no advertising and no third-party SDKs. Counts and settings are stored on the
device. Source is public and can be reviewed.

The block appears to be a false positive based on the absence of install history for a new signing
certificate. Requesting re-classification.
```

### Step 4 — send and wait

Google replies by email; a decision can take days to weeks. Keep the release asset unchanged while the
appeal is open — a different binary means a different hash and the appeal no longer describes what users
download.

## Faster paths that already work today

- **Play internal testing** — `dist/Reeler-1.2.0-play.aab`; Play-signed installs carry no warning.
- **`dist/install-reeler.bat`** or `adb install -r dist/Reeler-1.2.0.apk` — adb bypasses the scanner.
- **On the phone** — *More details → Install anyway*, or turn off *Scan apps with Play Protect* for the
  install and turn it back on afterwards.
- **Play build variant** — `dist/Reeler-1.2.0-play.apk` has no `REQUEST_INSTALL_PACKAGES`, one fewer
  high-risk signal, if you want to try a sideload that looks less capable.

## If every path is blocked

Since 2025 Google has been rolling out **Android developer verification**: on certified devices in
enrolled countries, sideloaded apps must come from a verified developer identity, and the block is a
different system from Play Protect. If the dialog mentions developer verification or "unknown developer"
even over adb, register the identity through Play Console (it does not require publishing the app).
Check the exact wording before filing a Play Protect appeal — they are separate queues.
