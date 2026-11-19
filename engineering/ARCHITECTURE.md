# Current architecture

## Project shape

- One Gradle project and one Android application module: `:app` in `Rebuilt/`.
- Package namespace/application ID: `com.reeler.app`.
- Kotlin with Jetpack Compose UI and Android framework components. The inspected build config uses AGP 9.1.0, Compose compiler plugin 2.2.10, Gradle wrapper 9.3.1, compile/target SDK 36, min SDK 29, and Java/Kotlin target 17.
- No navigation framework, database library, or dependency injection framework is configured. JUnit 4 is configured for local JVM unit tests; there is no instrumentation test setup.

## Component responsibilities

| Component | Responsibility |
| --- | --- |
| `MainActivity` | Owns `HomeUiState` through Compose mutable state, reads preferences on resume and after user actions, renders the home screen, and launches Android settings intents. |
| `Prefs` | Singleton-style access to `SharedPreferences`; stores limits, app toggles, theme, service flag, cooldown timestamps, bonuses, and day-keyed counts; computes effective limit and lock state. |
| `DailyLimitPolicy` | Pure count-versus-effective-limit predicate used by `Prefs.isLocked` and local JVM tests. |
| `BonusAllowancePolicy` | Pure same-day bonus visibility, allowance adjustment, and effective-limit calculations used by `Prefs`. |
| `CooldownPolicy` | Pure absolute-expiry and strict-before-expiry rules used by `Prefs`. |
| `TrackedApps` | Lists supported package IDs and maps them to display and lock-screen string resources. |
| `ReelsAccessibilityService` | Receives accessibility events, filters scroll events, updates counts, and coordinates overlay, widget, and blocking UI. |
| `ReelCounterOverlay` | Creates and updates a `WindowManager` overlay view when the user granted overlay permission. |
| `BlockReelsOverlayActivity` | Presents the limit UI, grants the “Scroll More” bonus, or returns the user to the launcher. |
| `CounterWidgetProvider` | Renders widget `RemoteViews` from current preferences and refreshes them when called. |
| `ReelerTheme` / `AppTheme` | Supplies four Material 3 dark color schemes. |

Navigation is Activity/system-intent based. The home screen has no navigation graph. The main Activity directly coordinates UI callbacks and persistence rather than delegating through ViewModel/repository/use-case layers. This describes the current implementation; preserve it unless a task and required human approval authorize broader architectural change.

## Current technical limits to account for

- Local JVM tests cover the test harness and pure daily-count, bonus-allowance, and cooldown rules. They do not exercise Android preference persistence or device behavior; there is no instrumentation test setup.
- Main screen state is refreshed on Activity resume and after local setting actions. The accessibility service refreshes the overlay and widget when it counts a scroll; it does not publish state to a visible `MainActivity`.
- Scroll detection depends on event package names and positive `scrollDeltaX`/`scrollDeltaY`, with one service-wide 700 ms debounce. External app and OS behavior requires device validation.
- `countingEnabled` is persisted by service connect/unbind/destroy lifecycle events. Validate it against actual accessibility settings/service behavior before changing its meaning.
- Daily history is stored as individual preference keys; no cleanup/retention mechanism is present.
- `MainActivity` slider maximum is 120, while `Prefs.MAX_LIMIT` is 200. This is a confirmed configuration difference; product intent is unknown.
- The UI label “Lock reels now” is wired to `Prefs.lockNow()`, which clears `unlockedUntil`. `isLocked()` still requires the count to meet the effective limit. Whether this is a defect depends on intended product behavior and must be investigated before changing it.

These are constraints and investigation leads, not claims that the app is broken.
