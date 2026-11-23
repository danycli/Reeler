# Release 1.1.0

**Date:** 2026-11-23
**Tag:** `v1.1.0`
**Artifact:** `Reeler-1.1.0.apk` (release, signed, 18.5 MB)
**versionCode / versionName:** 2 / 1.1.0
**SHA-256:** `40ca1132feb0cac5ef2dceb3841a8f71c0b51d46c066f2b5ae888552d11fb823`
**Signer:** `CN=Reeler, O=Reeler, C=IN` (certificate SHA-256 `f1f0e0ed…a74f1bc`, validity 10000 days, key generated 2026-11-23)

## What shipped

This release packages the UI work from UI-HERO-004, UI-UX-005 and UI-BRAND-006 together with the reliability and honesty fixes from USER-RELIABILITY-002 and USER-DATA-003.

- Dashboard rebuilt around one Daily/Weekly trend chart and a ticked budget dial; notices, time-reclaimed card and celebration states restyled.
- Settings rebuilt with grouped sections, a custom slider, theme tiles, a live floating-counter preview and save buttons that only appear when the draft changed.
- Real platform glyphs (Simple Icons, CC0) for Instagram, Facebook, YouTube and Snapchat on brand-tinted tiles.
- Floating counter pill redesigned: progress ring, Space Grotesk count, accent capsule, unchanged show/update contract.
- Home-screen widget rebuilt: themed opaque background (four themes), type scale, limit chip, status line, slim progress rail.
- Counting state comes from the real service binding, with a battery-optimisation exemption request; a fresh install shows no invented streak or saved figures.

## Build and signing

- `assembleRelease` is signed through `Rebuilt/keystore.properties` (gitignored) or the `REELER_*` environment variables documented in `.env.example`.
- `.\gradlew.bat clean testDebugUnitTest assembleRelease --no-daemon` → `BUILD SUCCESSFUL` (3m 9s), 39 unit tests, 0 failures/errors.
- `apksigner verify --print-certs` passes on `dist/Reeler-1.1.0.apk`; `aapt dump badging` reports `com.reeler.app` versionCode 2, versionName 1.1.0.

## Caveats

- The signing key is new; devices carrying an older (differently signed) build must uninstall it first, which clears local data.
- The APK was signature-verified but not installed over the existing debug build on the test device, to avoid wiping its data.
- Android 11's widget picker shows the app icon instead of a preview; the widget rail stays neutral because RemoteViews cannot tint a ProgressBar drawable before API 31.
