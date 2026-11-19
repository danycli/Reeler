# Initial backlog

This is the ordered record of proposed, active, completed, or blocked work. Select a proposed task explicitly before implementation. Priority is an initial suggested order and can be changed by the user.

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

**Status:** Proposed
**Goal:** Determine the intended meaning and actual result of the home-screen action wired to `Prefs.lockNow()`.

**Acceptance criteria:**

- Trace UI visibility, callback, preference mutation, and lock condition from source.
- Reproduce or otherwise validate below-limit and active-break cases if a suitable device is available.
- Record the expected product behavior and evidence. Propose a fix separately if intent and observed behavior differ; do not change code as part of investigation without authorization.

### REEL-05 — Improve live counter synchronization

**Status:** Proposed
**Goal:** Assess whether and how the open home screen should reflect service-driven count changes.

**Acceptance criteria:**

- Document current update paths for home screen, overlay, and widget.
- Agree on expected freshness, lifecycle, and battery behavior before implementation.
- If selected as an implementation task, verify updates while the home screen is visible and after returning from another app.

### REEL-06 — Evaluate weekly statistics presentation

**Status:** Proposed
**Goal:** Review labels and calculations for yesterday, last-seven-day total, and under-limit-day count.

**Acceptance criteria:**

- Confirm the date range and meaning of each displayed metric against `Prefs.history(7)` and UI labels.
- Capture a representative calculation or test for empty history and date boundaries.
- Make visual/content changes only after the metric definitions are agreed.

### REEL-07 — Improve README documentation

**Status:** Proposed
**Goal:** Replace the minimal root README with project setup and usage guidance.

**Acceptance criteria:**

- Document project location/module, JDK/Gradle invocation, build/test commands, required permissions, and the current feature set.
- Keep statements consistent with source and label platform-dependent behavior accurately.
- Verify all commands and paths against the checked-in project layout.

### REEL-08 — Review accessibility service reliability

**Status:** Proposed
**Goal:** Evaluate counting and blocking behavior across supported apps and relevant Android versions.

**Acceptance criteria:**

- Define test devices/OS versions and app versions before making reliability claims.
- Record event observations for each supported app, including scroll direction, event package, debounce effects, service lifecycle, and blocking flow.
- Separate verified findings from hypotheses; propose code changes only as a separately authorized implementation scope.

## Status vocabulary

`Proposed` → `Ready` → `In progress` → `Done`, or `Blocked` / `Needs decision`. Keep one task at most `In progress`; mirror it in `CURRENT.md`.
