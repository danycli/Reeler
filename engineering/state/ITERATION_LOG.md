# Iteration log

Append a dated entry after every iteration, including initialization, implementation, blocked work, or a stopped attempt. Preserve earlier entries.

## 2026-11-19 — Engineering workflow initialization

- **Task:** Initialize persistent loop engineering workspace.
- **Outcome:** Created root guidance, product/architecture/acceptance references, initial backlog, current-task record, project state, and reports guidance.
- **Source review:** Rechecked the actual Kotlin components and Gradle configuration in `Rebuilt/` before documenting behavior.
- **Application code/dependencies:** No application source or build configuration changes were made; no feature or test infrastructure was implemented.
- **Verification reference:** Prior audit recorded `testDebugUnitTest assembleDebug --no-daemon` successful for debug build, with test tasks `NO-SOURCE`. This initialization did not rerun the build because it changed documentation only.
- **Open:** Await user selection/authorization of a backlog task.

## 2026-11-19 — REEL-01: Add unit testing infrastructure (Iteration 001)

- **Task:** Establish minimal local JVM unit-testing infrastructure for the `:app` module.
- **Outcome:** Done. Added `testImplementation("junit:junit:4.13.2")` to `Rebuilt/app/build.gradle.kts` and created `Rebuilt/app/src/test/java/com/reeler/app/InfrastructureVerificationTest.kt`.
- **Verification:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` from `Rebuilt/` → `BUILD SUCCESSFUL in 31s`. `testDebugUnitTest` ran 1 test (0 failures); `assembleDebug` succeeded. Report: `engineering/reports/REEL-01-unit-testing-infrastructure.md`.
- **Environment note:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2` (the configured `JAVA_HOME` points to a missing `jdk-25`).
- **Open:** Await user selection of the next backlog item. REEL-02/REEL-03 are natural next steps but require deterministic time seams and/or a testable `Prefs` abstraction.

## 2026-11-19 — REEL-01 verification confirmation

- **Task:** T001 / REEL-01. The implementation and state files were already present in the working tree at the start of this verification turn; reviewed the one-dependency Gradle diff and the `src/test` harness test without changing application source.
- **Commands from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 20s` (`UP-TO-DATE`); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (`UP-TO-DATE`).
- **Fresh test execution:** `.\gradlew.bat testDebugUnitTest --no-daemon --rerun-tasks` → `BUILD SUCCESSFUL in 1m 1s`; JUnit XML reports 1 test, 0 failures, 0 errors, 0 skipped.
- **Environment:** Process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; the configured `jdk-25` path remains invalid.
- **Outcome:** T001 acceptance criteria confirmed. No commit/push and no next task started.

## 2026-11-19 — REEL-02: Test daily limit calculations (Iteration 002)

- **Investigation:** Confirmed from `Prefs.kt` that counts are stored under the current epoch-day key, default to zero, and increment by one; configured limits default to 30 and clamp to 1–200; `effectiveLimit()` adds the current day's bonus; `isLocked()` uses blocking enabled, unlock expiry, and `count >= effectiveLimit`.
- **Test design:** Recorded in `engineering/reports/REEL-02-daily-limit-calculations.md` before production edits. Direct `Prefs` instantiation needs Android `Context`/`SharedPreferences`, unavailable as usable local JVM implementations in the current JUnit-only setup. Extracted only the pure threshold decision; no new test library.
- **Changes:** Added `DailyLimitPolicy` and six policy tests. `Prefs.isLocked` delegates the existing threshold condition. No bonus/cooldown tests, UI edits, dependency upgrades, or storage changes.
- **Verification from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 28s` (6 executed, 18 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 24s` (4 executed, 32 up-to-date). XML reports: 7 tests total, 0 failures/errors/skips.
- **Environment:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; persistent environment unchanged.
- **Outcome:** REEL-02 done. Persistence/date boundaries and bonus/cooldown behavior remain untested and documented. No commit/push; no next task started.

## 2026-11-19 — REEL-03: Test bonus and cooldown logic (Iteration 003)

- **Investigation:** `bonusAllowance()` exposes the stored amount only for today's epoch day; `addBonus()` stores today's day and adds the adjustment with a zero floor; bonus raises `effectiveLimit()` and is not directly decremented. `unlockFor()` stores wall-clock now plus duration; `isUnlocked(now)` is true only strictly before expiry. The current UI passes the 15-minute default, while `cooldownMillis` is not used by that flow.
- **Test design:** Recorded in `engineering/reports/REEL-03-bonus-and-cooldown-tests.md` before implementation. Existing persistence and time calls are Android/system dependent, so pure policy functions accept explicit dates and timestamps.
- **Changes:** Added `BonusAllowancePolicy` and `CooldownPolicy`; `Prefs` delegates existing calculations. Added 5 bonus tests and 4 cooldown tests. No UI edits, dependencies, or REEL-04 changes.
- **Verification from `Rebuilt/`:** `.\gradlew.bat testDebugUnitTest --no-daemon` → `BUILD SUCCESSFUL in 22s` (5 executed, 19 up-to-date); `.\gradlew.bat assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 20s` (3 executed, 33 up-to-date). XML reports: 16 total tests, 0 failures/errors/skips.
- **Environment:** Used process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; persistent environment unchanged.
- **Outcome:** REEL-03 done. Prefs persistence and runtime integration remain untested. No commit/push; stopped after this iteration.

## 2026-11-19 — REEL-04: Investigate “Lock reels now” behavior (Iteration 004)

- **Trace:** `MainActivity`'s `onLockNow` calls `Prefs.lockNow()` (clears `unlockedUntil`), refreshes widget/home state, and does not call the service or launch the block Activity. `Prefs.isLocked()` still requires blocking enabled, no active unlock, and count at/above effective limit.
- **Enforcement:** The accessibility service checks the lock predicate on tracked window events and after accepted scroll counting; its event paths also require the service connected/flag true and per-app enabled. Overlay permission gates only the floating pill.
- **Tests:** Inspected daily-limit and cooldown policy tests; they do not cover the button callback, Prefs integration, or service response. `testDebugUnitTest --no-daemon --rerun-tasks` → `BUILD SUCCESSFUL in 44s`; 16 tests, 0 failures/errors/skips.
- **Runtime:** `adb devices -l` found no attached device, so no on-device reproduction. No app source, tests, UI, or dependency files changed.
- **Outcome:** Confirmed `lockNow()` is not an unconditional lock; below threshold it clears the timestamp but `isLocked()` remains false. Whether this is a defect depends on product intent. REEL-04 marked `Needs decision`; report at `engineering/reports/REEL-04-lock-reels-investigation.md`. REEL-05 not started; no commit/push.

## 2026-11-19 — LOOP-SETUP: Repository-local Codex loop controller

- **Task:** Establish a reusable skill for bounded autonomous execution of eligible backlog tasks.
- **Inspection:** Read the required engineering specification, architecture, acceptance criteria, backlog, current task, project state, iteration log, and `AGENTS.md`; inspected repository layout and Git status. Confirmed REEL-04 remains `Needs decision`, REEL-05 is proposed with a product agreement prerequisite, and later tasks are separately scoped.
- **Changes:** Added `.agents/skills/loop-engineering/SKILL.md`; updated `AGENTS.md` and engineering backlog/current/project state; added `engineering/reports/LOOP-CONTROLLER-SETUP.md`. No app source, tests, dependencies, or behavior changed.
- **Workflow:** Explicit `$loop-engineering` invocation can select up to three proposed/ready independent tasks, skips blocked/dependent tasks, caps repairs at two per task, requires truthful verification, and updates durable state and handoffs. Approval gates and no-commit/no-push rules remain.
- **Validation:** Skill structural validator and `git diff --check` results are recorded in the setup report. No Android build/test was run because the task only changed workflow documentation. The autonomous loop was not run.
- **Outcome:** LOOP-SETUP done. REEL-04 remains `Needs decision`; no feature iteration, commit, or push was started.

## 2026-11-19 — REEL-05: Investigate live counter synchronization (Loop invocation iteration 1)

- **Source trace:** `MainActivity.refresh()` reloads preferences on `onResume()` and local UI callbacks. `ReelsAccessibilityService` increments the count and refreshes the widget/overlay, with no visible-Activity observer, callback, or polling path. Widget refresh rebuilds from preferences when called or through `onUpdate()`.
- **Decision gate:** Backlog acceptance requires agreement on freshness, lifecycle, and battery behavior before implementation. Those expectations are not defined; task marked `Needs decision` after source investigation.
- **Changes:** Updated `CURRENT.md`, `BACKLOG.md`, and `PROJECT_STATE.md`; report: `engineering/reports/REEL-05-live-counter-sync-investigation.md`. No app code, tests, dependencies, or UI changed.
- **Verification:** Source inspection only; no app build/test or runtime measurement because no implementation was made.
- **Outcome:** Continue only with backlog work independent of this decision; no commit/push.

## 2026-11-19 — REEL-06: Evaluate weekly statistics presentation (Loop invocation iteration 2)

- **Source findings:** `Prefs.history(7)` returns today plus six prior local dates; `weekTotal` sums those values. `daysUnderLimit` counts all seven counts in `0 until current effectiveLimit`, including missing/zero-count dates. Visible labels are “Yesterday”, “Last 7 days”, and “Days under limit”.
- **Examples/boundaries:** Report records empty-history behavior (total 0, seven days under a positive limit), a representative arithmetic example, epoch-day/date mapping, and the narrow possibility of refresh reads straddling midnight.
- **Changes:** Updated `CURRENT.md`, `BACKLOG.md`, `PROJECT_STATE.md`; appended this entry; report: `engineering/reports/REEL-06-weekly-statistics-evaluation.md`. No UI or application code changed because displayed labels matched the documented calculations.
- **Verification:** Inspected source, labels, and existing tests. No app build/test run because no code/test changes were made.
- **Outcome:** REEL-06 done; no commit/push.

## 2026-11-19 — REEL-07: Improve README documentation (Loop invocation iteration 3)

- **Changes:** Replaced the root README title-only content with repository setup, versions from Gradle files, wrapper commands, permissions, current features, data handling, and platform-dependent limitations. No app source, tests, dependencies, or Gradle files changed.
- **Verification from `Rebuilt/`:** With process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`, `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 13s` (tasks up-to-date). Then `.\gradlew.bat testDebugUnitTest --no-daemon --rerun-tasks` → `BUILD SUCCESSFUL in 49s`, 24 tasks executed. Summed JUnit XML: 16 tests, 0 failures/errors/skips.
- **Review:** README paths/commands checked against wrapper files, settings, build config, manifest, service XML, strings, and implementation. `git diff --check` found no whitespace errors; LF-to-CRLF warnings were emitted.
- **Outcome:** REEL-07 done. This invocation reached its three-iteration bound. REEL-05 remains `Needs decision`; no commit/push.

## 2026-11-19 — LOOP-MODES: Add user instruction mode to loop controller

- **Request:** Update the existing skill to select between automatic backlog execution and an explicit user-directed task, with bounded improvement cycles and durable state/report updates. Do not execute either mode or change app functionality.
- **Changes:** Updated `.agents/skills/loop-engineering/SKILL.md` with precedence rules, separate mode workflows, requirement handling, visual evidence guidance, five-cycle/two-repair limits, and reporting requirements. Updated `CURRENT.md`, `BACKLOG.md`, `PROJECT_STATE.md`, and this append-only log; updated `engineering/reports/LOOP-CONTROLLER-SETUP.md`.
- **Validation:** Read `AGENTS.md` and the complete old skill; reviewed the complete updated skill; ran the bundled skill validator and `git diff --check`. Results are in the setup report. Neither mode was executed; no Android build/test was run because no app files changed.
- **Outcome:** LOOP-MODES done. Examples: `$loop-engineering` selects Backlog Mode; `$loop-engineering Add a settings export feature` selects User Instruction Mode; `$loop-engineering run backlog mode and ...` selects Backlog Mode. No commit/push.

## 2026-11-19 — REEL-09: Scope counting and overlay to short-video sections (User Instruction Mode)

- **Request:** Bind counting to reels/shorts scrolling and show/update the pill only in the reels/shorts section.
- **Evidence:** Existing service counted any positive X/Y scroll in tracked packages and showed the pill for any active tracked package. `shots/pill-youtube.jpg` shows the pill on YouTube Home. No Android device was attached (`adb devices -l` empty).
- **Changes:** Added pure `ShortVideoFeedPolicy` and tests; service now requires a matching selected/checked section label (“Reels” for Instagram/Facebook, “Shorts” for YouTube, “Spotlight” for Snapchat), a forward-dominant positive vertical delta, and an enabled service/app. Overlay sync/hide and window-triggered enforcement use the recognized context; content/window changes and service connection schedule a check. README, SPEC, ARCHITECTURE, current/backlog/project state, report updated. No dependency added.
- **Verification:** From `Rebuilt/` with process-local JDK 25, final `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 43s`; JUnit XML: 20 tests, 0 failures/errors/skips. Two intermediate compiler errors during focused refinement were corrected within the two-repair bound. A whole-word matching edge case was fixed and reverified. `git diff --check` reported no whitespace errors (line-ending normalization warnings only).
- **Limitation/status:** Unit tests validate the pure label/direction policy, not the accessibility trees of the four external apps. Because no device is attached, real selected/checked labels and runtime transitions remain unverified; REEL-09 is `Blocked` pending on-device validation. Do not claim complete compatibility yet.
- **Outcome:** Local implementation and verification complete; no commit or push.

## 2026-11-19 — REEL-08: Review accessibility service reliability (Backlog Mode iteration 1)

- **Source trace:** Service listens for window-state/content/windows-changed and view-scrolled events; requests view IDs/window content; notification timeout 500 ms. Counting requires one of four package IDs, enabled service/app, matching active root, selected/checked English Reels/Shorts/Spotlight marker, and forward-dominant vertical delta. Selected-node scan is bounded to 500 nodes. Scroll debounce is service-wide 700 ms; overlay/window check delay 250 ms; block delay 350 ms. Service flag is set on connect and cleared on unbind/destroy.
- **Runtime availability:** `adb devices -l` returned no devices; `emulator` command unavailable. Device/OS/app versions and real event hierarchies could not be captured.
- **Changes:** Updated `CURRENT.md`, `BACKLOG.md`, `PROJECT_STATE.md`; added `engineering/reports/REEL-08-accessibility-reliability-review.md`. No app source, tests, dependencies, or runtime settings changed.
- **Verification:** Source/config inspection only; no app build/test or device check, as no implementation was made and no runtime is available.
- **Outcome:** REEL-08 marked `Blocked` pending target-device/app matrix and event observations. No other independent eligible backlog task remains; no commit/push.

## 2026-11-20 — USER-STATS-001: Redesign weekly statistics screen

- **Request:** Add a redesigned statistics screen with interactive weekly charts, consistent Compose styling, loading states, and error handling; continue refining until acceptance criteria pass.
- **Changes:** Added a screen destination in the existing `MainActivity` Compose tree, asynchronous SharedPreferences history loading with loading/retryable-error/content states, two shared-selection seven-day charts, selected-day detail, summary cards, all-zero messaging, and localized resources. Added pure `WeeklyStatisticsPolicy` and three unit tests. Updated SPEC, ARCHITECTURE, backlog, project state, and current task. No dependency or navigation framework change.
- **Improvement/evidence:** First build passed. Device screenshot showed the screen title lacked contrast against the dark background; explicitly applied the existing theme foreground color and localized new copy. Rebuilt and inspected updated screen. Tapping Thursday changed selected-day detail to Thursday / 159 reels; system Back returned to home.
- **Verification:** From `Rebuilt/`, `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 37s`. JUnit XML: 23 tests, 0 failures, 0 errors, 0 skipped. Debug APK installed on the connected Infinix X6812; weekly screen, theme, phone-width chart layout, scrolling, selection, and Back were checked. Error/retry branch was not forced at runtime.
- **Outcome:** Done; measurable acceptance criteria met. Remaining limitations: statistics are a snapshot until reopen/retry; only one device/palette was visually checked; no synthetic data-load failure was induced. Report: `engineering/reports/USER-STATS-001-weekly-statistics-screen.md`. No commit or push.

## 2026-11-22 — Port web-app features back into the Kotlin app + install

- **Request:** Implement the features added in the web Reeler port inside the Kotlin Android app, rebuild, and install to the connected phone.
- **Recovery:** The Android source had been removed by the "port Android app to web" commit; restored `Rebuilt/` from commit `dea7de2` with `git restore --source=dea7de2 -- Rebuilt/`.
- **Changes:** Added pure domain policies `ReelProjectionsPolicy`, `TimeSavedPolicy`, `WeeklyGoalPolicy`, `ReelProblemOptions`, `DailyLimitPolicy.canUpdateDailyLimit`, and `TrackedApps.normalSectionName`. Extended `Prefs` with `estimatedDailyReels`, `problems`, `onboarded`, `pillDisplayMode`, `celebrationEnabled`, and strict `setDailyLimitStrict`/`setInitialLimit`. Added Compose `OnboardingScreen` (4 steps), `TimeSavedCard` and `PreferencesCard` on the home screen, and a `WeeklyGoalChartCard` in the statistics screen.
- **Tests:** Four new test classes (17 tests) for projections, time-saved, weekly-goal, and strict-limit. Full suite: 40 tests, 0 failures/errors.
- **Verification:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL` (process-local `JAVA_HOME=C:\Program Files\Java\jdk-25.0.2`; two compile fixes applied within the repair bound).
- **Install:** `adb install -r app-debug.apk` on Infinix X6812 → `Success`; app launched and `MainActivity` resumed without crash.
- **Limitations:** New UI copy is inlined English (not string resources); the weekly-goal chart is a simplified Compose bar chart; device UI was not visually verified (model cannot read screenshots). Not committed.

## 2026-11-22 — Strict-mode overhaul, dashboard/settings split, animated onboarding

- **Request:** Enforce strict mode (remove bonus/cooldown/toggle/reset/manual lock), fix section-only pill visibility and section-aware blocking, add animated 4-step onboarding, split a dashboard-first home from a dedicated settings screen, and expand unit tests.
- **Strict mode:** Deleted `BonusAllowancePolicy`/`CooldownPolicy` (and tests) and all bonus/cooldown/toggle/reset/lock-now code. `DailyLimitPolicy.shouldBlock(count, dailyLimit)` is now `count >= max(1, dailyLimit)`; `Prefs.incrementTodayStrict()` stops at the limit; `setDailyLimitStrict()` and the slider enforce `canUpdateDailyLimit`. `BlockReelsOverlayActivity` has no "Scroll More" and a single exit action.
- **Section behavior:** Added `SessionPolicy`; `ReelsAccessibilityService` shows the pill only in recognized short-video sections, hides it on normal sections/leaving, and closes only the short-video section at the limit while normal use stays open. `ReelCounterOverlay` supports fraction/remaining formats.
- **UI:** `OnboardingScreen` is an `AnimatedContent` flow with staggered cards and `animateIntAsState` projections. `MainActivity` now routes onboarding → dashboard → settings; new `DashboardScreen` (hero, time-saved, unified daily chart, weekly-goal chart, confetti celebration) and `SettingsScreen` (limit, appearance, platforms, baseline). Added `ic_settings` vector drawable. Removed `StatisticsScreen`.
- **Tests:** Rewrote `DailyLimitPolicyTest`, `TimeSavedPolicyTest`, `WeeklyGoalPolicyTest`; added `SessionPolicyTest`; kept `StrictLimitPolicyTest`. Full suite: 38 tests, 0 failures/errors.
- **Verification:** `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL` (process-local `JAVA_HOME`); one compile fix applied. Installed and launched on Infinix X6812 (PID alive, `MainActivity` resumed, no fatal exceptions); UI dump confirmed the dashboard and both charts render with real data.
- **Limitations:** Short-video detection still depends on English accessibility labels; no instrumentation/device automation tests; celebration requires a non-empty week. Not committed.
