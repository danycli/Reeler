# Reeler product and behavior specification

## Purpose

Reeler helps a user monitor short-form video scrolling across selected apps by counting forward feed scroll events, showing a daily count, and strictly blocking short-video access once the configured daily limit is reached. Normal app usage is never blocked.

This document records the behavior visible in the current source. It is not a promise that every external app emits events in a way Reeler can count, and it does not assert runtime reliability without device verification.

## Strict mode

- There is no bonus allowance, cooldown/break unlock, blocking or counting shutoff toggle, daily counter reset, or manual "Lock reels now" action.
- `DailyLimitPolicy.shouldBlock(count, dailyLimit)` is strictly `count >= max(1, dailyLimit)`.
- Counting stops at the limit: `Prefs.incrementTodayStrict()` never increments past `dailyLimit`.
- Once today's count reaches the current limit, the user cannot raise the limit until the next local day; lowering is allowed (`DailyLimitPolicy.canUpdateDailyLimit`). The limit slider enforces this.

## User-facing functionality

- On first launch (`!Prefs.onboarded`) a 4-step animated onboarding runs: platform multi-select (showing normal-use areas that stay open), current daily consumption (presets 15/35/75/140 plus a 5–200 slider), problems faced (multi-select), and impact projection (weekly/monthly/yearly reels and hours at ~40 s/reel) followed by a strict daily limit slider (1–120, pre-suggested ~35% of baseline clamped to 5–40) and a "Lock In Strict Plan" action. Completion persists selections and opens the Dashboard.
- The Dashboard opens directly (no tab switcher) with a Settings gear in the top-right. It shows:
  - Today's count hero card: count, `/ dailyLimit`, progress bar, remaining reels or "Locked until tomorrow", and 7-day average.
  - Time saved card: today, 7-day and yearly reclaimed time vs `estimatedDailyReels` (~40 s per reel), plus concrete equivalents (pages read, workouts, 25-minute focus blocks).
  - Unified "Daily activity vs. limit" Canvas bar chart: even-integer Y-axis ticks (`0`, mid, max) via `computeChartScale` with ~15% headroom, dashed horizontal gridlines, a dashed daily-limit threshold line, semantic bar colors (`primary` when `< limit`, `error` when `>= limit`), a legend, a Yesterday/Avg/Under-limit summary, and a selected-day inspector (exact count and cap delta).
  - "Weekly goal progress" Canvas chart of cumulative totals against `weeklyGoal = dailyLimit * 7`, sharing the selected weekday with the daily chart, with the same tick/gridline treatment, a dashed weekly-goal line, legend, remaining budget, and on/above-pace status.
  - 7-day streak celebration: banner plus theme-matched confetti when all 7 days stay strictly under the limit, at most once per local day, respecting reduced-motion settings and the Settings celebration toggle.
- Settings screen:
  - Strict daily limit (1–120) with live weekly ceiling, a lock warning once today's count reaches the limit, and save.
  - Appearance & display: theme palette (Purple/Emerald/Midnight/Sunset), floating-counter format (Watched/Limit vs Reels left), and the 7-day celebration toggle.
  - Guarded short-video platforms: per-app switches with normal-use labels and enforcement that at least one platform stays enabled.
  - Habit baseline (5–200, step 5) with live annual hours reclaimed, a read-only strict-rules summary, and the onboarding focus reminders.
- Reeler supports Instagram (`com.instagram.android`), Facebook (`com.facebook.katana`), YouTube (`com.google.android.youtube`), and Snapchat (`com.snapchat.android`).
- `ReelsAccessibilityService` accepts forward-dominant vertical `TYPE_VIEW_SCROLLED` deltas only while a selected/checked accessibility label identifies the app's short-video section (Instagram/Facebook "Reels", YouTube "Shorts", Snapchat "Spotlight"). It debounces accepted events globally for 700 ms, increments today's count, and refreshes the widget and overlay.
- The floating pill is shown only in a recognized short-video section and hidden immediately on normal sections or when the app leaves the foreground.
- At/above the limit, normal app sections (Home feed, DMs, Search, Chats, Subscriptions) remain usable. Entering or scrolling in a short-video section is immediately dismissed (Back global action plus the strict block screen) and the pill is hidden.
- The strict block screen shows the limit, today's watched count, and that normal sections remain open. It has a single primary action that returns the user to their launcher without unlocking the short-video feed.
- A resizable widget shows today's count, limit, counting-service status, progress, and a shortcut to the app.
- Four palettes are used by the app, overlay, and widget.
- The accessibility service must be enabled by the user for counting; overlay permission is separately required for the floating pill.

## Persistence and date behavior

Settings and count values are stored locally using `SharedPreferences` in `Prefs`. Counts are keyed by `LocalDate` epoch day. Strict mode removes all bonus/cooldown/toggle state. Onboarding (`onboarded`, `estimatedDailyReels`, `problems`), pill format, celebration toggle, and `lastCelebratedEpochDay` are persisted. No Room database, synchronization, or backup policy specific to this state is implemented.

## Out of scope until specified

Supported Android/device matrix, expected behavior when third-party apps change their UI/event behavior, history retention, synchronization, privacy copy beyond current messaging, and platform-specific accessibility-tree compatibility. Do not invent requirements for these.
