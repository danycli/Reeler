# Loop Controller Setup

**Date:** 2026-11-19  
**Task:** LOOP-SETUP  
**Outcome:** Repository-local Codex skill created, extended with two execution modes, and validated. Neither mode was run during the setup/update tasks.

## Files created or updated

- Created `.agents/skills/loop-engineering/SKILL.md`.
- Updated `AGENTS.md` with `$loop-engineering` invocation and a scoped authorization rule.
- Updated `engineering/tasks/CURRENT.md`, `engineering/tasks/BACKLOG.md`, `engineering/state/PROJECT_STATE.md`, and appended this setup to `engineering/state/ITERATION_LOG.md`.
- Updated this report with mode selection, bounded user-directed improvement guidance, and final validation results.

No application source, tests, dependencies, build configuration, or runtime behavior changed. No commit or push was made.

## Workflow established

The skill reads the repository instructions and durable engineering state plus Git status, resumes one active task or selects the earliest eligible independent `Proposed`/`Ready` backlog task, inspects relevant source, defines measurable criteria, implements the smallest in-scope change, and verifies it. Each invocation handles at most three task iterations; each task permits an initial attempt plus at most two focused repairs. It reviews the complete task diff, updates all required state documents, appends the iteration log, creates a report, and hands off with the result and next decision.

Blocked and `Needs decision` tasks are skipped. Later tasks may be considered only when independent of a blocker. Significant architecture changes and release-related operations retain human approval gates. The workflow never commits, pushes, or performs destructive Git operations. It does not ask the user to select a task when an eligible ordered backlog item exists.

## Backlog implications

- REEL-04 remains `Needs decision` about whether “Lock reels now” should force a lock below the daily limit.
- REEL-05 requires agreement on freshness, lifecycle, and battery behavior before implementation. The skill may investigate it, but must stop before implementation if those product expectations remain unresolved.
- Later backlog tasks can proceed only when they do not depend on these unresolved decisions.

## Validation

- Read the requested engineering instructions, backlog, current task, project state, and iteration log, plus `AGENTS.md`.
- Inspected repository files and `git status --short`. Before setup edits, the working tree already contained REEL-04 engineering-document changes and untracked `screenshots/` and `shots/` directories. Those directories were preserved and not accessed for modification.
- Ran `python 'C:\Users\sahib\.codex\skills\.system\skill-creator\scripts\quick_validate.py' '.agents/skills/loop-engineering'` → `Skill is valid!`
- Ran `git diff --check` → no whitespace errors. Git emitted line-ending normalization warnings for modified Markdown files (LF will become CRLF on a future Git touch); no content error was reported.
- Did not run Android tests or a build: this setup task changed workflow documentation only and explicitly required not to execute the autonomous loop.
- Reviewed the complete tracked documentation diff and status. No app source, tests, Gradle files, screenshots, or shots were changed by this setup.

## Invocation

From this repository in Codex, invoke:

```text
$loop-engineering
```

The invocation is the authorization to process work under the selected mode's boundaries; no additional task-selection prompt is needed when the mode is clear.

## Two-mode update

Mode precedence is explicit: an explicit request for backlog execution selects Backlog Mode; otherwise a concrete task accompanying `$loop-engineering` selects User Instruction Mode; a bare invocation selects Backlog Mode. User Instruction Mode records the original request and criteria, preserves that task as primary, uses at most five evidence-driven implementation/improvement cycles, and does not roll into backlog work. Backlog Mode retains automatic ordered selection and the three-task-iteration limit. Both modes preserve approval gates, two focused repair attempts per failing verification stage, diff/state/report review, and no-commit/no-push/destructive-operation rules.

Examples:

- `$loop-engineering` → Backlog Mode.
- `$loop-engineering Add a settings export feature` → User Instruction Mode.
- `$loop-engineering Run backlog mode; use a connected device only if available` → Backlog Mode.

## Update validation

- Read `AGENTS.md` and the complete previous `SKILL.md`, plus current engineering state and Git status.
- Reviewed the complete updated `SKILL.md`; mode selection and boundaries are not duplicated or contradictory with `AGENTS.md` approval/safety rules.
- Ran `python 'C:\Users\sahib\.codex\skills\.system\skill-creator\scripts\quick_validate.py' '.agents/skills/loop-engineering'` → `Skill is valid!`
- Ran `git diff --check` → no whitespace errors. Git emitted LF-to-CRLF normalization warnings for modified Markdown; no content error was reported.
- Did not execute either mode or run Android tests/build; only Codex workflow instructions and engineering state/report files changed.
- No commit or push was made.
