# Reeler product and behavior specification

## Purpose

Reeler helps a user monitor short-form video scrolling across selected apps by counting forward feed scroll events, displaying a daily count, and optionally blocking access when the configured daily allowance is reached.

This document records the behavior visible in the current source. It is not a promise that every external app emits events in a way Reeler can count, and it does not assert runtime reliability without device verification.

## Current user-facing functionality

- The Compose home screen shows today's count, an effective limit, a progress bar, yesterday's count, the sum for the last seven calendar days, and the number of those days with a count below the effective limit. “View weekly charts” opens a dedicated statistics screen with selectable daily reel-count and daily-limit-usage charts, selected-day detail, and summary cards. The seven chart points are the current local date and six preceding dates, ordered oldest to newest; missing counts are zero. Loading, retryable error, and all-zero empty-history states are provided.
- A user can configure a daily limit. The UI slider spans 1–120; `Prefs` clamps persisted values to 1–200. The effective limit is the configured limit plus any bonus allowance for the current day.
- Reeler supports Instagram (`com.instagram.android`), Facebook (`com.facebook.katana`), YouTube (`com.google.android.youtube`), and Snapchat (`com.snapchat.android`). Each app can be toggled independently.
- `ReelsAccessibilityService` accepts forward-dominant vertical `TYPE_VIEW_SCROLLED` deltas only when a selected/checked accessibility label identifies the app's configured short-video section (Instagram/Facebook “Reels”, YouTube “Shorts”, Snapchat “Spotlight”). It debounces accepted events globally for 700 ms, increments today's count, refreshes the widget and overlay, and checks the blocking condition. This English-label heuristic fails closed when context is unavailable and requires device validation against third-party app accessibility trees.
- The blocking condition in `Prefs.isLocked()` is: blocking is enabled, the current time is not within an active unlock interval, and today's count is at least the effective limit. When locked during a recognized short-video section, the service attempts a Back global action and schedules the block screen after 350 ms. Window/content events can also schedule the screen while that section is active and the lock condition is already true.
- The block screen offers “Done for now” and “Scroll More”. “Scroll More” adds five reels to the current day's bonus allowance.
- The home screen offers a 15-minute break while locked. When a break is active, it displays the remaining minutes and offers a control to clear the unlock timestamp.
- A floating, non-touchable counter pill can appear over an identified short-video section in an enabled tracked app when overlay permission is granted. The service hides it outside recognized sections and updates it after qualifying scrolls; section recognition depends on third-party accessibility labels.
- A resizable home screen widget shows today's count, effective limit, counting-service status, progress, and a shortcut to the main Activity.
- Four palettes (Purple, Emerald, Midnight, Sunset) can be selected and are used by the app, overlay, and widget.
- The accessibility service must be enabled by the user for counting. Overlay permission is separately required for the floating pill.

## Persistence and date behavior

Settings and count values are stored locally using `SharedPreferences` in `Prefs`. Counts are keyed by `LocalDate` epoch day. Bonus allowance is associated with the current epoch day. No Room database, synchronization, or backup policy specific to this state is implemented in the inspected source.

## Out of scope until specified

Product decisions not established by the current source include supported Android/device matrix, expected behavior when third-party apps change their UI/event behavior, history retention, synchronization, privacy copy beyond current permission messaging, and whether users can manually force a lock below their configured daily limit. Do not invent requirements for these; record questions in the active task and request direction when they affect implementation.
