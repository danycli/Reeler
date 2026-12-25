# Putting Reeler on Google Play

Apps installed from Google Play are not subject to the Play Protect block on sideloaded apps that use an accessibility service. Start with **internal testing** (up to 100 people by email); it needs the least paperwork.

Policy points below were read from Google's help pages on 2026-12-25. Check the linked page if a form looks different.

## Before you upload

- [x] **Privacy policy address:** <https://github.com/danycli/Reeler/blob/main/PRIVACY.md>. The app links to it too.
- [x] **Bundle:** `dist/Reeler-1.3.0-play.aab` (versionCode 4). Do not upload the older `Reeler-1.2.0-play.aab`: it has the old design, the overlay permission and no consent screen. For a later version raise `versionCode` and `versionName` in `Rebuilt/app/build.gradle.kts`, then from `Rebuilt/`:

  ```powershell
  .\gradlew.bat bundlePlay --no-daemon
  ```

  The new file is `Rebuilt/app/build/outputs/bundle/play/app-play.aab`.
- [ ] **A Play developer account** (one-time US$25 and identity check).

## Upload to internal testing

1. Play Console → **Create app**. Name `Reeler: Reel Counter`, English (US), App, Free.
2. **Testing → Internal testing → Create new release**. Accept Play App Signing. Upload the bundle.
3. Release name `1.3.0 (4)`. Release notes:

   ```
   A new Reeler.
   • Stricter counting: a reel counts once, after a second on screen.
   • Works wherever a reel is opened, not only in the Reels tab.
   • New look, with Today, Insights and Settings.
   • No internet access and no extra permissions.
   ```
4. **Review release → Start rollout to Internal testing**.
5. **Testers** → make an email list, add your Google account, copy the opt-in link.
6. On the phone, **uninstall the GitHub version first** (Google signs the Play version with a different key, so it cannot update it; this clears its counts). Open the link → become a tester → install from Play.

## Accessibility declaration

**App content → Sensitive app permissions / Accessibility API.** Google requires this for an app that uses the service and is not a disability aid. Reeler does not set `isAccessibilityTool`, and must not.

- **Why is the API used?** App functionality.
- **Is personal or sensitive data collected or shared through it?** No. What it reads stays in the phone's memory and is not stored or sent.

Description to paste:

```
Reeler helps people limit short-form video. Its core function is counting the reels a person watches in Instagram, Facebook, YouTube and Snapchat, and closing the feed at a daily limit they set.

The accessibility service is the only way to do this. While one of those four apps is open, it reads the on-screen layout and labels to recognise that a short video is playing and whether it was already counted. At the limit it performs one Back action to leave the feed and shows Reeler's own lock screen. This is a fixed rule chosen by the user; nothing is decided or carried out autonomously.

Screen content is processed in memory on the device. It is never stored, transmitted or shared. The Play version of the app does not have the INTERNET permission. The service does nothing until the user taps Agree on an in-app disclosure screen.
```

### The video Google asks for

A screen recording, 1–2 minutes, uploaded to YouTube as **unlisted**. Start from a fresh install.

1. Open Reeler from the launcher and go through setup.
2. The consent screen appears. **Pause, then scroll slowly so all of it can be read.**
3. Tap **No thanks**. Show that Today says counting is off.
4. Tap **Turn on**. The consent screen appears again. Tap **Agree**.
5. In Android's settings, choose Reeler and switch it on.
6. Open Instagram Reels and swipe through a few. Show the floating counter going up.
7. With a low limit set, reach it and show the lock screen.

Source: [Use of the AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491), [prominent disclosure](https://support.google.com/googleplay/android-developer/answer/11150561).

## Store listing

**App name (max 30):** `Reeler: Reel Counter`

**Short description (max 80):** `Count the reels you watch. Stop at a daily limit you can't talk your way past.`

**Full description (max 4000):**

```
Reeler counts the short videos you actually watch, and closes the feed when you reach the limit you set.

COUNTS WHAT YOU WATCH
• A reel counts once, after it has been on screen for a second.
• Going back, looping, half-swiping and flicking past are free.
• Works in the Reels tab and wherever else a reel is opened.
• Instagram Reels, Facebook Reels, YouTube Shorts and Snapchat Spotlight.

HOLDS THE LINE
• At your limit, only the short-video feed closes. Messages, search and everything else stay open.
• The limit can go down at any time, but not up once you have reached it.
• Guarded apps can't be switched off until the next day.
• Everything resets at midnight.

SHOWS WHERE IT WENT
• Today's count, split by app.
• Your week as a chart, with your average and days under the limit.
• An estimate of the time you got back.
• A home-screen widget and an optional floating counter.
• Four colour finishes.

STAYS ON YOUR PHONE
• No account, no ads, no analytics.
• No internet access: this version cannot send anything anywhere.

ACCESSIBILITY SERVICE
Reeler uses Android's AccessibilityService API to recognise when a short video is playing in Instagram, Facebook, YouTube or Snapchat, to count it, and to leave the feed at your limit. It reads what is on those apps' screens for this purpose only. Nothing it reads is stored or shared. Reeler asks for your agreement first and does nothing without it.

Reeler is independent and not affiliated with Instagram, Facebook, YouTube or Snapchat.
```

> Snapchat Spotlight has not been tested on a real phone yet. Test it, or remove it from the description, before going beyond internal testing.

**Category:** Productivity. **Contact email:** yours; Google shows it publicly. **Privacy policy:** the address above.

**Images**, in `assets/play/` and `assets/brand/`:

| Slot | File |
| --- | --- |
| App icon, 512 × 512 | `assets/brand/play-icon-512.png` |
| Feature graphic, 1024 × 500 | `assets/play/feature-graphic.png` |
| Phone screenshots, 1080 × 1920 | `assets/play/screenshot-1.png` to `-4.png` |

## Going beyond internal testing

- **Data safety form:** not needed while the app is only on the internal track. For closed testing or production, answer **No** to collecting or sharing data: Google does not count data processed only on the device.
- **Content rating, target audience (13+), ads (none), news (no):** needed before production.
- **Production on a personal account** made after 13 November 2023: first a **closed test with at least 12 testers for 14 days in a row**, then apply. ([Google's page](https://support.google.com/googleplay/android-developer/answer/14151465))
- Google may still reject the accessibility use. Its page neither names nor rules out screen-time limiters, so approval is likely to depend on the declaration and the video.
