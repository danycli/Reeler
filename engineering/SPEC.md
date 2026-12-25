# Reeler product and behavior specification

## Purpose

Reeler helps a user monitor short-form video scrolling across selected apps by counting the reels they actually watch, showing a daily count, and strictly blocking short-video access once the configured daily limit is reached. Normal app usage is never blocked.

This document records the behavior visible in the current source. It is not a promise that every external app emits events in a way Reeler can count, and it does not assert runtime reliability without device verification.

## Strict mode

- There is no bonus allowance, cooldown/break unlock, blocking or counting shutoff toggle, daily counter reset, or manual "Lock reels now" action.
- `DailyLimitPolicy.shouldBlock(count, dailyLimit)` is strictly `count >= max(1, dailyLimit)`.
- Counting stops at the limit: `Prefs.incrementTodayStrict()` never increments past `dailyLimit`.
- Once today's count reaches the current limit, the user cannot raise the limit until the next local day; lowering is allowed (`DailyLimitPolicy.canUpdateDailyLimit`). The limit slider enforces this.
- While the day is locked a platform cannot be switched off either (`Prefs.setAppEnabledStrict`); that would reopen its feed.

## User-facing functionality

- On first launch (`!Prefs.onboarded`) a 4-step animated onboarding runs: platform multi-select (showing normal-use areas that stay open), current daily consumption (presets 15/35/75/140 plus a 5–200 slider), problems faced (multi-select), and impact projection (weekly/monthly/yearly reels and hours at ~40 s/reel) followed by a strict daily limit slider (1–120, pre-suggested ~35% of baseline clamped to 5–40) and a "Lock In Strict Plan" action. Completion persists selections and opens the Dashboard.
- A bottom bar switches between Today, Insights and Settings; Back returns to Today first.
- **Today:** the film-reel counter, reels left or the locked state, a budget track, and today's count per guarded app. When counting is off it opens with the action that turns it on.
- **Insights:** the week as a chart (each day, or the running total against seven days of the limit), average, days under the limit, and time reclaimed against the stated habit. A past day is judged by the limit it had, not by today's.
- **Settings:** daily limit (1–120), guarded apps (at least one stays on; says when an app is not installed), floating counter on/off and format, finish (Royal/Emerald/Midnight/Sunset), weekly celebration, old habit (5–200), and updates.
- The weekly celebration runs when all 7 days stay strictly under the limit, at most once per local day, and respects reduced motion and its switch.
- Reeler supports Instagram (`com.instagram.android`), Facebook (`com.facebook.katana`), YouTube (`com.google.android.youtube`, plus the Morphe and ReVanced builds, which count as YouTube), and Snapchat (`com.snapchat.android`).
- **What counts as a reel:** a reel counts once, after it has rested on screen for one second. The first reel counts. Half-swipes, going back to a watched reel, looping, opening comments and flicking past do not (`ReelWatchTracker`).
- **Where it counts:** wherever the app's short-video player is open: its own tab, or from the home feed, a profile, search or a message. Home feeds, stories, chats and picture-in-picture do not count (`FeedReader`).
- The floating counter is shown only while such a player is on screen and hidden otherwise.
- At the limit, the reel that used up the budget may be finished. The next reel, or reopening the feed, closes the player (one Back) and shows the lock screen. The rest of the app stays usable.
- The lock screen shows today's count, the time kept, and what stays open. It has a single primary action that returns the user to their launcher without unlocking the short-video feed.
- A resizable widget shows today's count, limit, counting-service status, progress, and a shortcut to the app. It rolls over at midnight.
- Four palettes are used by the app, overlay, and widget.
- After setup, a consent screen says what the accessibility service reads, does and keeps. Only its Agree button is consent; Back and "No thanks" refuse. Until someone agrees the service ignores everything, even if it is switched on in Android (`ConsentPolicy`). People who set Reeler up before this screen existed keep counting and are asked the next time they open it.
- The Play build has no updater, no internet access and no install permission.
- The accessibility service must be enabled by the user for counting. No overlay permission is needed: the floating counter is an accessibility overlay.

## Persistence and date behavior

Settings and count values are stored locally using `SharedPreferences` in `Prefs`. Counts are keyed by `LocalDate` epoch day, in total and per platform, together with the limit in force that day. Strict mode removes all bonus/cooldown/toggle state. Onboarding (`onboarded`, `estimatedDailyReels`, `problems`), pill format, celebration toggle, and `lastCelebratedEpochDay` are persisted. No Room database, synchronization, or backup policy specific to this state is implemented.

## Out of scope until specified

Supported Android/device matrix, expected behavior when third-party apps change their UI/event behavior, history retention, synchronization, privacy copy beyond current messaging, and platform-specific accessibility-tree compatibility. Do not invent requirements for these.
