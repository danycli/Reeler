# Initial backlog

This is the ordered record of proposed, active, completed, or blocked work. Select a proposed task explicitly before implementation. Priority is an initial suggested order and can be changed by the user.

> When `$loop-engineering` is explicitly invoked, it may select the earliest eligible `Proposed` or `Ready` task automatically, following `.agents/skills/loop-engineering/SKILL.md`. Tasks marked `Blocked` or `Needs decision`, and tasks dependent on them, are skipped until unblocked. Invocation does not authorize commits, pushes, releases, or bypassing approval gates.

## Proposed order

### REEL-01 — Add unit testing infrastructure

**Status:** Done
**Goal:** Establish a minimal local unit-test setup that works with this Android module and its current Gradle/AGP configuration.

**Acceptance criteria:**

- A documented command runs the app module's unit tests.
- At least one small test compiles and executes, demonstrating the harness works.
- Existing app debug build remains successful.
- Any required test dependency is identified and reviewed within the authorized task scope; do not upgrade unrelated dependencies.

### REEL-02 — Test daily limit calculations

**Status:** Done (Iteration 002)
**Goal:** Specify and test the existing daily/effective-limit and lock-boundary rules.

**Acceptance criteria:**

- Tests cover zero, below-limit, exactly-at-limit, above-limit, varied limit values, and disabled enforcement.
- Source-derived expected behavior and test design are documented; tests preserve the existing `>=` threshold.
- Current-day bonus impact and stale-day bonus exclusion are deferred to REEL-03, consistent with Iteration 002 scope.

### REEL-03 — Test bonus and cooldown logic

**Status:** Done (Iteration 003)
**Goal:** Verify current bonus allowance and unlock timestamp behavior.

**Acceptance criteria:**

- Tests cover same-day/zero/stale bonus allowance, accumulation and zero clamp, bonus headroom at the effective-limit boundary, and cooldown inactive/active/exact-expiry/after-expiry/zero-duration cases.
- Time-dependent cases use explicit epoch-day and timestamp inputs to pure policy functions.
- Any production change is limited to delegating the existing rules; no new behavior or dependency is introduced.

### REEL-04 — Investigate “Lock reels now” behavior

**Status:** Needs decision (Iteration 004)
**Goal:** Determine the intended meaning and actual result of the home-screen action wired to `Prefs.lockNow()`.

**Acceptance criteria:**

- Trace UI visibility, callback, preference mutation, and lock condition from source.
- Validate below-limit and active-break cases on a device if available; otherwise record source/test evidence and unavailable runtime validation.
- Record observed behavior and clarify whether the action should end a break or force a lock below the limit. Propose any fix separately; do not change code as part of investigation without authorization.

### REEL-05 — Improve live counter synchronization

**Status:** Needs decision (Loop invocation iteration 1)
**Goal:** Assess whether and how the open home screen should reflect service-driven count changes.

**Acceptance criteria:**

- Document current update paths for home screen, overlay, and widget.
- Agree on expected freshness, lifecycle, and battery behavior before implementation.
- If selected as an implementation task, verify updates while the home screen is visible and after returning from another app.

**Decision needed:** Define acceptable home-screen update latency, required lifecycle visibility (foreground only vs multi-window), and acceptable battery/refresh trade-off before selecting an implementation approach. Source trace: `engineering/reports/REEL-05-live-counter-sync-investigation.md`.

### REEL-06 — Evaluate weekly statistics presentation

**Status:** Done (Loop invocation iteration 2)
**Goal:** Review labels and calculations for yesterday, last-seven-day total, and under-limit-day count.

**Acceptance criteria:**

- Confirm the date range and meaning of each displayed metric against `Prefs.history(7)` and UI labels.
- Capture a representative calculation or test for empty history and date boundaries.
- Make visual/content changes only after the metric definitions are agreed.

**Result:** Source-verified in `engineering/reports/REEL-06-weekly-statistics-evaluation.md`. “Last 7 days” includes today plus six prior local calendar days; “Days under limit” counts all seven values below the current effective limit, including zero-count days. No UI change was needed for the documented definition.

### REEL-07 — Improve README documentation

**Status:** Done (Loop invocation iteration 3)
**Goal:** Replace the minimal root README with project setup and usage guidance.

**Acceptance criteria:**

- Document project location/module, JDK/Gradle invocation, build/test commands, required permissions, and the current feature set.
- Keep statements consistent with source and label platform-dependent behavior accurately.
- Verify all commands and paths against the checked-in project layout.

**Result:** Updated the root README with setup, wrapper commands, permissions, features, and platform limitations. Combined test/debug build command succeeded; a forced test rerun executed 16 tests with no failures. Details: `engineering/reports/REEL-07-readme-documentation.md`.

### REEL-08 — Review accessibility service reliability

**Status:** Blocked (Backlog Mode iteration 1; no target runtime available)
**Goal:** Evaluate counting and blocking behavior across supported apps and relevant Android versions.

**Acceptance criteria:**

- Define test devices/OS versions and app versions before making reliability claims.
- Record event observations for each supported app, including scroll direction, event package, debounce effects, service lifecycle, and blocking flow.
- Separate verified findings from hypotheses; propose code changes only as a separately authorized implementation scope.

**Blocker:** `adb devices -l` returned no device and the Android `emulator` command is unavailable. Device/OS and third-party app versions therefore cannot be defined or observed. Source trace and proposed runtime matrix: `engineering/reports/REEL-08-accessibility-reliability-review.md`.

### REEL-09 — Scope counting and overlay to short-video sections

**Status:** Blocked (User Instruction Mode, 2026-11-19; device validation unavailable)
**Goal:** Count forward reels/shorts scrolling and show the floating counter only while a recognized short-video section is active in a tracked app.

**Acceptance criteria:**

- [x] Count only forward-dominant vertical scrolls when an app-specific selected/checked section marker identifies Reels, Shorts, or Spotlight.
- [x] Do not count or show the pill in other tracked-app sections or when section context is unavailable.
- [x] Re-evaluate overlay visibility on relevant window/content/scroll events; preserve qualifying count, widget, and blocking behavior.
- [x] Cover classifier and count gating with local unit tests; run unit tests and debug build.
- [ ] Inspect real app accessibility trees and verify behavior in all four tracked apps; blocked because no device is attached.
- Report: `engineering/reports/REEL-09-short-video-section-filtering.md`.

### LOOP-SETUP — Repository-local Codex loop controller

**Status:** Done (2026-11-19)
**Goal:** Establish a reusable skill that processes eligible backlog tasks in bounded iterations.

**Acceptance criteria:**

- `.agents/skills/loop-engineering/SKILL.md` defines state inspection, task selection, implementation, verification, repair limits, diff review, reporting, and continuation rules.
- `AGENTS.md` documents `$loop-engineering` invocation and preserves approval and safety boundaries.
- The skill is validated without starting the autonomous backlog loop.

### LOOP-MODES — Add user instruction mode to loop controller

**Status:** Done (2026-11-19)
**Goal:** Support automatic backlog execution and explicit user-directed tasks under the same skill invocation.

**Acceptance criteria:**

- Mode selection distinguishes bare, task-directed, and explicit backlog invocations with backlog intent taking precedence.
- Backlog iteration and safety limits remain intact; user-directed work has its own bounded improvement and verification workflow.
- The updated skill is validated without executing either mode.

## User-directed completed iterations

- **USER-DATA-003 — Remove fresh-install placeholder statistics:** Done (2026-11-23). A new install showed a 7/7 under-limit streak and ~3h 51m of "reels saved this week" because the seven zero-filled history days were treated as real data. Added a persisted `tracked_since` first-use date, filtered earlier days out of `WeeklyStatisticsPolicy.summarize`, and zeroed the dashboard's streak/time-saved presentation until data exists. Verified with a cleared install on device; 39 unit tests pass. Report: `engineering/reports/USER-DATA-003-fresh-install-placeholder-statistics.md`.
- **USER-RELIABILITY-002 — Service recovery + battery exemption:** Done (2026-11-23). The accessibility service was being killed and disabled by the system, which the settings-based status check could not see. Added a process-local bound-state flag, a "Counting is off" notice with re-enable and "Allow background" actions, a reliability card while the app is not battery-exempt, and the `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` request. Verified on device (notice appears/clears, exemption whitelisted, pill unaffected). Report: `engineering/reports/USER-RELIABILITY-002-service-recovery.md`.
- **USER-STATS-001 — Redesign weekly statistics screen:** Done (2026-11-20). Added a separate theme-aware statistics destination, two selectable seven-day charts, selected-day detail, asynchronous loading/error/retry/empty states, and pure aggregation tests. No dependencies changed. Report: `engineering/reports/USER-STATS-001-weekly-statistics-screen.md`.

## Status vocabulary

`Proposed` → `Ready` → `In progress` → `Done`, or `Blocked` / `Needs decision`. Keep one task at most `In progress`; mirror it in `CURRENT.md`.
