# Play Console internal testing — Reeler 1.2.0

Play-delivered installs come from a source Android trusts, so the *"Unsafe app blocked"* Play Protect
verdict disappears. Sideloaded builds of the same app keep it — the verdict follows the certificate, not
the code.

Artifacts: `dist/Reeler-1.2.0-play.aab` (upload this to Play), `dist/Reeler-1.2.0.apk` (sideload / GitHub release),
`dist/Reeler-1.2.0-play.apk` (installable copy of the Play build for local testing).

---

## 0. Before you start — two policy items that decide whether review passes

**a) `REQUEST_INSTALL_PACKAGES` is not allowed on Play — SOLVED by the `play` build type.**
Google Play forbids apps distributed through Play from installing APKs themselves (self-update).

The `play` build type (`./gradlew bundlePlay`) now ships without the permission:

- `Rebuilt/app/src/play/AndroidManifest.xml` removes `REQUEST_INSTALL_PACKAGES` from the merged manifest.
- `resValue bool/self_update_install` is `false` for that build type, so `UpdateService.canSelfInstall()`
  returns false and the update dialog's primary action becomes **Open release page** — nothing is
  downloaded or executed.
- The default `release` build keeps the permission and the in-app installer for sideloaded copies.

Verified: `aapt dump permissions` on `app-play.apk` lists only overlay, battery exemption, internet and
`INTERNET`; the permission string is absent from the play AAB manifest as well.

Upload `dist/Reeler-1.2.0-play.aab`, not the release APK, to Play.

**b) Accessibility API declaration is mandatory.** Under *App content → Accessibility API* you must
explain what the service does and why the app cannot work without it. Play restricts this API to apps
whose core function needs it; a screen-time limiter qualifies, but vague answers get rejected and a
short demo video is routinely requested.

Suggested text:

> Reeler's core function is counting and limiting short videos. The accessibility service observes
> view-hierarchy and scroll events inside Instagram, Facebook, YouTube and Snapchat to count Reels,
> Shorts and Spotlight views, and while the daily limit is reached it closes the short-video section of
> that app. It does not read typed text, does not capture passwords, does not perform gestures on the
> user's behalf, and sends nothing off the device. Without it the app cannot count or limit anything.

Record a 30–60 s screen capture: enable the service → open Instagram Reels → counter increments →
limit reached → feed closes. Keep the link ready in the declaration.

---

## 1. Account and app record

1. Create a Play Console account (one-time US$25) and complete identity verification.
2. **Create app** → name `Reeler — Reel Counter`, default language English (US), type **App**, **Free**.
3. Declarations on the first screen: not a game, no ads, app is not aimed at children.

## 2. Play App Signing

Upload the AAB with Play App Signing enabled (default for new apps). Google keeps the *app signing key*
and re-signs what users download; your `CN=Reeler` key becomes the *upload key*.

Consequence to remember: once a phone has the Play build, `adb install` of `dist/Reeler-1.2.0.apk` fails
with a signature mismatch — different signing key. Pick one channel per device, or uninstall between them.

## 3. Store listing — copy

**App name (≤30):** `Reeler — Reel Counter`

**Short description (≤80):** `Count reels, Shorts and Spotlight and stop at your daily limit.`

**Full description (≤4000):**

```
Reeler is a strict, local screen-time guard for short-form video.

Pick a daily limit, choose the apps that pull you in, and Reeler counts every Reel, Short, and
Spotlight view in Instagram, Facebook, YouTube and Snapchat. When the count reaches your limit,
the short-video section closes until tomorrow — the rest of the app stays usable.

WHAT IT DOES
• Counts reels as you scroll, with a floating counter over the feed (optional).
• A budget dial shows today's count, what's left, and when it resets.
• Daily and weekly trends, plus time reclaimed against the habit you started with.
• Home-screen widget with the remaining count and a status line.
• Four themes, one clean design.

STRICT BY DESIGN
• No bonus reels, no cooldowns, no "unlock anyway" button.
• The limit can be lowered at any time, never raised once you have hit it.
• The counter resets only when the calendar day changes.

PRIVATE BY DEFAULT
• No account, no sign-up, no ads, no analytics, no third-party SDKs.
• Counts and settings stay in this device's local storage.
• The only network use is an optional version check against the project's public release page.

PERMISSIONS, EXPLAINED
• Accessibility service — required: it is how short videos are counted and how the feed is closed at
  the limit. It does not read text you type or capture credentials.
• Display over other apps — optional: draws the floating counter over the feed.
• Battery optimisation exemption — optional: keeps counting alive when the screen is off.

Reeler is an independent app, not affiliated with Instagram, Facebook, YouTube or Snapchat.
```

**Category:** Productivity (or Health & Fitness → Digital wellbeing if offered).
**Contact email:** your support address. **Privacy policy URL:** required — publish a short page stating
that no data leaves the device and link it here.

## 4. Graphics to prepare

| Asset | Requirement |
| --- | --- |
| App icon | 512 × 512 PNG, 32-bit, no transparency |
| Feature graphic | 1024 × 500 PNG/JPEG |
| Phone screenshots | 2–8, portrait, ≥1080 px on the long edge |

Ready-made screenshots live in `shots/`: `ui-final-dashboard.png`, `ui-final-settings.png`,
`ui-final-brands.png`, `ui-final-pill.jpg`, `ui-final-widget.jpg`, plus the four new onboarding captures
`onboarding-1-platforms.png` … `onboarding-4-trade.png`.

## 5. App content forms

- **Privacy policy:** your URL.
- **Data safety:** *No data collected, no data shared.* Nothing is transmitted except the optional
  release-version request, which carries no identifiers.
- **Ads:** No ads.
- **Content rating:** complete the questionnaire — no user content, no violence, no purchases → likely
  Everyone / 3+.
- **Target audience:** 13+ (keeps the app out of the Families programme).
- **News app:** No. **COVID:** No. **Data deletion:** not applicable (no accounts).
- **Accessibility API:** the declaration from section 0b.

## 6. Internal testing track

1. **Testing → Internal testing → Create new release.**
2. Upload `dist/Reeler-1.2.0-play.aab`. Accept Play App Signing if prompted.
3. Release name `1.2.0 (3)`; release notes:

```
First Play build.
• Redesigned first-run setup: pick platforms, baseline, goals, then your limit.
• In-app update checks against the project's GitHub releases.
• Dashboard, widget and floating counter refresh.
```

4. **Save → Review release → Start rollout to Internal testing.**
5. **Testers** tab → *Create email list* → add your Google account → copy the **opt-in URL**.
6. On the phone, open the opt-in URL → **Become a tester** → **Download it on Google Play** → Install.
   The Play Protect warning does not appear for Play-installed builds.
7. Repeat from step 1 for each new version; internal testing has no review queue in practice, though the
   first upload still passes an automated scan.

## 7. Verification checklist

- [ ] `aapt dump badging dist/Reeler-1.2.0.apk` → `com.reeler.app`, versionCode 3, versionName 1.2.0
- [ ] Play-installed build launches, onboarding completes, counting works with the accessibility service
- [ ] No Play Protect dialog on install
- [ ] Accessibility declaration accepted (watch for a policy email)
- [ ] `REQUEST_INSTALL_PACKAGES` resolved per section 0a before promoting beyond internal testing
