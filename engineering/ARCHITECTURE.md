# Current architecture

## Project shape

- One Gradle project and one Android application module: `:app` in `Rebuilt/`.
- Package namespace/application ID: `com.reeler.app`.
- Kotlin with Jetpack Compose UI and Android framework components. Build config: AGP 9.1.0, Compose compiler plugin 2.2.10, Gradle wrapper 9.3.1, compile/target SDK 36, min SDK 29, Java/Kotlin target 17.
- No navigation framework, database library, dependency-injection framework, or third-party UI/animation library is configured. JUnit 4 covers local JVM unit tests; there is no instrumentation test setup.

## Component responsibilities

| Component | Responsibility |
| --- | --- |
| `MainActivity` | Owns the single `HomeUiState`; shows onboarding or the three tabs behind `HomeBar`; applies user actions; refreshes when a reel is counted or the date changes. |
| `TodayScreen` / `InsightsScreen` | Today's counter and per-app split; week chart, averages and time reclaimed. |
| `SettingsScreen` | Daily limit, guarded apps, floating counter, finish, celebration, old habit, updates. |
| `OnboardingScreen` | 4-step animated first-run flow (`AnimatedContent` slide/fade, staggered cards, `animateIntAsState` projections). |
| `Prefs` | `SharedPreferences` store: strict daily limit, day-keyed counts, onboarding, habit baseline, problems, pill format, celebration toggle, last-celebrated epoch day, and service status. |
| `DailyLimitPolicy` | Pure strict `shouldBlock(count, dailyLimit)` and `canUpdateDailyLimit(…)` rules. |
| `ReelWatchTracker` | Pure: decides when a reel has been watched, from what is resting on screen and since when. Compares reels by hashed labels, kept in memory only. |
| `ActionRail` | Pure: recognises the column of action buttons that marks a short-video player. |
| `FeedReader` | Finds the player in a window (by id on Instagram and YouTube, by shape on Facebook and Snapchat) and describes the reel resting in it. |
| `WeeklyStatisticsPolicy` | Reverses newest-first seven-day history and computes total / days-under-limit. |
| `WeeklyGoalPolicy` | Weekly-goal progress, chart scale, full-week and celebration rules. |
| `TimeSavedPolicy` | Time-saved metrics at ~40 s per reel, clamped at zero. |
| `ReelProjectionsPolicy` | Weekly/monthly/yearly reel & hour projections and duration formatting. |
| `ReelProblemOptions` | Onboarding focus-problem choices. |
| `TrackedApps` | Supported package IDs, display labels, and normal-section names. |
| `ReelsAccessibilityService` | Looks at the app windows on scroll/window events and on a timer while a player is open; feeds `FeedReader` into `ReelWatchTracker`; shows the counter; closes the player at the limit. |
| `ReelCounterOverlay` | Floating counter as a `TYPE_ACCESSIBILITY_OVERLAY` window; watched/limit or reels left. |
| `BlockReelsOverlayActivity` | Strict lock screen with a single exit action; no bonus or unlock. |
| `CounterWidgetProvider` | Widget `RemoteViews` from current preferences. |
| `ReelerTheme` / `AppTheme` | Four finishes. `ui/Depth.kt` holds the raised/recessed surfaces, `ui/ReelCounter.kt` the 3D counter, `ui/PrismChart.kt` the chart. |

Navigation remains Activity/system-intent based; the main Activity coordinates UI callbacks and persistence directly rather than adding ViewModel/repository layers.

## Current technical limits

- Local JVM tests cover the pure policies (strict limits, watched-reel decisions, player shape, time saved, projections, weekly goal, statistics) but not `SharedPreferences` persistence, `LocalDate.now()` integration, or device behavior.
- Detection depends on how each app builds its player: view ids on Instagram and YouTube, layout shape on Facebook and Snapchat. When neither matches, nothing is counted. Validate per app version.
- Daily history is stored as individual preference keys; no retention/cleanup mechanism is present.
- New UI copy is inlined English rather than `strings.xml` resources; colors follow the active `MaterialTheme` palette.
