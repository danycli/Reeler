# USER-STATS-001 — Weekly statistics screen

**Date:** 2026-11-20  
**Mode:** User Instruction Mode  
**Status:** Done

## Original request

> Implement a redesigned statistics screen with interactive weekly charts, consistent Compose styling, loading states and error handling. Keep improving it until the acceptance criteria pass.

## Acceptance criteria and evidence

- **Functional — Pass:** Home opens a separate statistics destination; visible and system Back return home. Two weekly charts share a selected day and detail panel. A device tap on Thursday changed the detail to “Thursday, 19 November” and 159 reels.
- **Functional — Pass:** Chart points cover today and six preceding local dates, ordered oldest to newest. The total and days-under-limit values preserve `Prefs.history(7)` / the previous home calculation. The all-zero state retains seven points and explains the empty data.
- **UI/UX — Pass:** Material 3 theme tokens, theme typography, localized strings, scrolling, selected-day highlight, and accessible clickable day descriptions are used. The connected 1080×2460 Infinix X6812 screen was inspected. First-pass screenshot found a black title against the dark surface; explicit `onBackground` color corrected it and the updated screenshot showed readable contrast. Charts fit the tested phone width.
- **Reliability — Pass with runtime limit:** Data reads run on `Dispatchers.IO`. Loading is explicit. Read exceptions render an explanatory retry state; coroutine cancellation is rethrown. The normal read completed too quickly to hold loading visibly, and no synthetic error was induced on-device. Error handling was source-inspected and compile-verified, not runtime-failure tested.
- **Testing — Pass:** Three `WeeklyStatisticsPolicyTest` tests cover ordering, daily counts, total, under-limit boundary including zero, seven-day truncation, empty history, and invalid selection. Existing tests remain present.
- **Constraints — Pass:** No libraries/dependencies changed; no navigation framework or ViewModel layer introduced; no app behavior outside statistics changed; no commit or push.

## Implementation

- Added `StatisticsScreen` states for loading, content, and retryable error.
- Added two selectable column charts: daily reel counts and daily usage against the current effective limit. Both update a common day selection and detail card.
- Added weekly total and under-limit summary cards plus an all-zero message.
- Added `WeeklyStatisticsPolicy` as a pure projection over the existing SharedPreferences history. It limits to seven newest-first records, reverses them for chronological chart reading, and preserves zero-count-as-under-limit semantics.
- Kept home summary and added a button to open charts. Screen state remains in `MainActivity`.

## Verification

Command (from `Rebuilt/`, with process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`):

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
```

Final result after the last code refinement: `BUILD SUCCESSFUL in 37s`. The test task executed; JUnit XML suite totals were **23 tests, 0 failures, 0 errors, 0 skipped**. `assembleDebug` succeeded. The debug APK was installed on the connected Infinix X6812 and opened; chart interaction and system Back were checked. Screenshots were stored in the OS temp directory, not the repository.

## Improvement cycles

1. Inspected home statistics and existing theme; implemented screen, charts, states, policy, and tests.
2. Build passed; device screenshot exposed title contrast defect. Added explicit foreground color and Android string resources; rebuilt successfully.
3. Device interaction verified day selection and Back navigation. Preserved coroutine cancellation in loader; final tests/build succeeded.

## Files changed

- `Rebuilt/app/src/main/java/com/reeler/app/MainActivity.kt`
- `Rebuilt/app/src/main/java/com/reeler/app/StatisticsScreen.kt`
- `Rebuilt/app/src/main/java/com/reeler/app/core/domain/WeeklyStatisticsPolicy.kt`
- `Rebuilt/app/src/main/res/values/strings.xml`
- `Rebuilt/app/src/test/java/com/reeler/app/core/domain/WeeklyStatisticsPolicyTest.kt`
- `engineering/SPEC.md`
- `engineering/ARCHITECTURE.md`
- `engineering/tasks/CURRENT.md`
- `engineering/tasks/BACKLOG.md`
- `engineering/state/PROJECT_STATE.md`
- `engineering/state/ITERATION_LOG.md`

## Limitations

The screen loads a snapshot each time it opens or retries; it does not live-observe counts. Error/retry was not forced at runtime. Only one phone size and the saved Emerald palette were inspected. Existing unrelated repository changes and untracked screenshots/shots directories were left intact.
