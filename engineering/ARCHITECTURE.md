# Current architecture

## Project shape

- One Gradle project and one Android application module: `:app` in `Rebuilt/`.
- Package namespace/application ID: `com.reeler.app`.
- Kotlin with Jetpack Compose UI and Android framework components. Build config: AGP 9.1.0, Compose compiler plugin 2.2.10, Gradle wrapper 9.3.1, compile/target SDK 36, min SDK 29, Java/Kotlin target 17.
- No navigation framework, database library, dependency-injection framework, or third-party UI/animation library is configured. JUnit 4 covers local JVM unit tests; there is no instrumentation test setup.

## Component responsibilities

| Component | Responsibility |
| --- | --- |
| `MainActivity` | Owns the single `HomeUiState` and routes between onboarding, `DashboardScreen`, and `SettingsScreen`; applies user actions and triggers the once-per-day celebration. |
| `DashboardScreen` | Dashboard-first UI: count hero, time-saved card, unified daily-vs-limit Canvas chart, weekly-goal Canvas chart, and the streak banner/confetti overlay. |
| `SettingsScreen` | Strict daily limit, appearance/display (theme, pill format, celebration), guarded platforms, and habit baseline/strict-commitment sections. |
| `OnboardingScreen` | 4-step animated first-run flow (`AnimatedContent` slide/fade, staggered cards, `animateIntAsState` projections). |
| `Prefs` | `SharedPreferences` store: strict daily limit, day-keyed counts, onboarding, habit baseline, problems, pill format, celebration toggle, last-celebrated epoch day, and service status. |
| `DailyLimitPolicy` | Pure strict `shouldBlock(count, dailyLimit)` and `canUpdateDailyLimit(…)` rules. |
| `SessionPolicy` | Pure section-aware decision: pill only in short-video sections; normal sections preserved at/above the limit. |
| `ShortVideoFeedPolicy` | Pure selected/checked section-label and forward-scroll detection. |
| `WeeklyStatisticsPolicy` | Reverses newest-first seven-day history and computes total / days-under-limit. |
| `WeeklyGoalPolicy` | Weekly-goal progress, chart scale, full-week and celebration rules. |
| `TimeSavedPolicy` | Time-saved metrics at ~40 s per reel, clamped at zero. |
| `ReelProjectionsPolicy` | Weekly/monthly/yearly reel & hour projections and duration formatting. |
| `ReelProblemOptions` | Onboarding focus-problem choices. |
| `TrackedApps` | Supported package IDs, display labels, and normal-section names. |
| `ReelsAccessibilityService` | Counts only in recognized short-video sections, scopes the pill there, and strictly closes only that section at the limit. |
| `ReelCounterOverlay` | `WindowManager` pill supporting fraction and remaining formats. |
| `BlockReelsOverlayActivity` | Strict lock screen with a single exit action; no bonus or unlock. |
| `CounterWidgetProvider` | Widget `RemoteViews` from current preferences. |
| `ReelerTheme` / `AppTheme` | Four Material 3 dark color schemes. |

Navigation remains Activity/system-intent based; the main Activity coordinates UI callbacks and persistence directly rather than adding ViewModel/repository layers.

## Current technical limits

- Local JVM tests cover the pure policies (strict limits, session/section behavior, time saved, projections, weekly goal, statistics) but not `SharedPreferences` persistence, `LocalDate.now()` integration, or device behavior.
- Short-video detection depends on English selected/checked accessibility labels and one service-wide 700 ms debounce; it fails closed when context is unavailable. Validate per app/version/device.
- `countingEnabled` is a service-lifecycle status flag, not a user toggle.
- Daily history is stored as individual preference keys; no retention/cleanup mechanism is present.
- New UI copy is inlined English rather than `strings.xml` resources; colors follow the active `MaterialTheme` palette.
