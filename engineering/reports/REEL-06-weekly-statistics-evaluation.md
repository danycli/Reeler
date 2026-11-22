# REEL-06 — Weekly statistics evaluation

**Date:** 2026-11-19  
**Loop invocation:** Iteration 2 of at most 3  
**Outcome:** Existing metric calculations and displayed labels were source-verified; no UI/content change was needed for the stated definitions.

## Source-confirmed metrics

- `Prefs.history(7)` captures `LocalDate.now()` and returns the current local calendar date plus the previous six dates, in newest-to-oldest order. Each missing count preference defaults to zero.
- `MainActivity.refresh()` calculates `yesterday` separately as `countFor(Prefs.today() - 1)`.
- `weekTotal` is the sum of the seven values from `history(7)`, so “Last 7 days” includes today and the previous six calendar dates.
- `daysUnderLimit` counts each of those seven entries whose count is in `0 until effectiveLimit`. It includes zero-count days, excludes days exactly at the limit, and compares past dates to the effective limit read now (configured limit plus today's bonus), rather than a historical per-day limit.
- Displayed strings in `strings.xml` are “Yesterday”, “Last 7 days”, and “Days under limit”. These match the computed meanings; the resource identifier `stats_streak` is not user-visible wording.

## Representative calculations

With a positive effective limit of 30 and no stored counts for any of the seven dates: `weekTotal = 0`, `daysUnderLimit = 7`, and `yesterday = 0`. This follows from missing keys defaulting to zero and the `0 until 30` comparison.

For an illustrative fixed seven-day sequence `[0, 2, 30, 31, 10, 0, 30]` (today first) at effective limit 30: `weekTotal = 103`; four days are below the limit (0, 2, 10, 0); yesterday is 2. This is arithmetic derived from the inspected source, not a runtime test.

At a calendar boundary, the history dates are derived with `today.minusDays(0..6)` and converted to epoch-day preference keys. `LocalDate.now()` uses the device default time zone. The history call and subsequent `Prefs.today()` calls are separate clock reads in `refresh()`; in the narrow case that a refresh straddles local midnight, displayed values could come from adjacent date snapshots. No runtime reproduction was performed; this is a source-derived edge observation, not a confirmed user-visible bug.

## Test and presentation notes

There are no tests for `Prefs.history()` or the `MainActivity` aggregate because `Prefs` is Android `Context`/`SharedPreferences` backed and the local JVM setup has no Android storage harness. The task requested a representative calculation or test; the calculations above provide the requested source-based example. No visual/content edit is warranted by the current documented definitions. A future product decision could clarify whether the seven-day range should be described as including today, but current arithmetic and labels are consistent.

## Verification and changes

- Inspected `Prefs.kt`, `MainActivity.kt`, the three statistic strings, and existing daily-limit tests.
- No app build/test was run because no application or test code changed.
- Updated `CURRENT.md`, `BACKLOG.md`, `PROJECT_STATE.md`, and appended `ITERATION_LOG.md`.
- No app source, UI, tests, dependencies, or build files changed.
