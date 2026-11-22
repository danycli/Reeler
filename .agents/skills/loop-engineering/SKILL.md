---
name: loop-engineering
description: Execute bounded Reeler backlog work or improve an explicitly requested feature, fix, UI, or refactor with tests, review, and durable project-state handoff. Use when invoked with $loop-engineering.
---

# Reeler Loop Engineering

Support two execution modes under `$loop-engineering`. Read repository guidance and durable state before work. Explicit invocation authorizes only the selected mode's bounded scope; it never overrides approval gates or authorizes commits, pushes, releases, or destructive Git operations.

## Select the execution mode

Apply these rules in order:

1. If the user explicitly requests backlog execution, use **Backlog Mode**, even if the message also includes context or details.
2. Otherwise, if the user provides an explicit feature, bug fix, UI improvement, refactoring, investigation, or other implementation instruction with `$loop-engineering`, use **User Instruction Mode**. The latest user instruction is the primary task; do not substitute a backlog item.
3. If `$loop-engineering` is invoked without a separate task instruction, use **Backlog Mode**.

Do not ask the user to pick a backlog task when one is eligible. In either mode ask only when an essential product decision or authorization cannot safely be inferred from source, project conventions, or the request.

## Shared preparation and constraints

1. Read `AGENTS.md`, `engineering/SPEC.md`, `engineering/ARCHITECTURE.md`, `engineering/ACCEPTANCE.md`, `engineering/tasks/BACKLOG.md`, `engineering/tasks/CURRENT.md`, `engineering/state/PROJECT_STATE.md`, and `engineering/state/ITERATION_LOG.md`.
2. Inspect `git status --short` and relevant diffs before editing. Preserve unrelated modifications, ignored/untracked user files, `screenshots/`, and `shots/`. Never stage, discard, clean, reset, or otherwise rewrite unrelated work.
3. Inspect actual relevant implementation, configuration, tests, and call paths. Preserve the existing single-module Android, Kotlin, Compose, Activity/service-based architecture. Do not upgrade dependencies, add libraries, refactor unrelated components, or silently change product requirements.
4. Significant architecture changes and release-related actions (signing, publishing, deployment, or release distribution) require explicit human approval. Prepare a concrete proposal and stop before that gated action.
5. Never commit, push, publish, sign, deploy, distribute a release, or modify user screenshots. Never present an unrun, skipped, `NO-SOURCE`, or merely cached test task as fresh test coverage.

## Backlog Mode

Use this mode only when selected by the mode rules above.

1. Identify the single active task. Resume it if `CURRENT.md` marks it `In progress` and its scope remains authorized. Otherwise choose the earliest eligible task in backlog order. `Proposed` and `Ready` tasks may be selected automatically; `Done` tasks are ineligible. `Blocked` and `Needs decision` tasks are skipped until their blockers are resolved.
2. Check dependencies and approval requirements. Record blockers and consider later tasks only when they are clearly independent. Do not treat an investigation item or test gap as a confirmed defect.
3. For each task, set it as the only `In progress` task and record its ID, bounded scope, and measurable acceptance criteria in `CURRENT.md` before implementation. Inspect source, derive expected behavior, implement the smallest appropriate change, and add/update tests when feasible and in scope.
4. For implementation tasks, run from `Rebuilt/`:

   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
   ```

   Run task-specific checks too. For documentation-only or investigation-only tasks, perform relevant checks and state why an app build is not applicable. Run device checks when relevant and hardware is available; report unavailable checks honestly.
5. Diagnose failures from actual output. Attempt no more than two focused repairs per failing verification stage, rerunning the affected verification after each repair. Stop sooner for an external blocker, unresolved product decision, unsafe scope, or approval gate.
6. Review the complete task diff and Git status. Confirm no unrelated or pre-existing files were altered and no generated output is being treated as source.
7. After every task, update `CURRENT.md`, `BACKLOG.md`, `PROJECT_STATE.md`, append to `ITERATION_LOG.md`, create a factual report in `engineering/reports/`, and hand off outcome, changed files, verification, limitations, and any decision needed. Mark `Done` only when measurable acceptance criteria and required checks are met; otherwise use `Blocked` or `Needs decision` with evidence.
8. Handle no more than **three task iterations per invocation**; a blocked task counts when investigated and documented. After each completed or blocked task, reread backlog/state and continue automatically to the next earliest eligible independent task while below the limit. Do not stop merely because one task completed. Stop at the limit, when no eligible independent task remains, or when an approval/safety boundary prevents further progress. Summarize the next task or decision.

## User Instruction Mode

Treat the user's latest explicit request as the task. Do not pick or implement a different backlog task during this mode.

1. Record the user's original request in `CURRENT.md` and create a task ID for this iteration if needed. Derive measurable acceptance criteria and classify them as functional, UI/UX, performance, reliability, and technical constraints as applicable. Mark the task `In progress` before implementation.
2. Inspect the relevant implementation and existing architecture. Resolve minor ambiguities from source and established project conventions. Ask only when an essential product decision cannot safely be inferred; while blocked, record the exact question and do independent work only if it remains within the user's request.
3. Implement the requested change while preserving existing functionality and avoiding unrelated refactors. Test normal behavior, important edge cases, and failure paths where applicable.
4. For visual work, use screenshots or available visual inspection tools where possible. Evaluate layout, consistency, spacing, responsiveness, and interaction states as applicable. Do not claim visual verification if no visual inspection occurred.
5. Run relevant automated tests and build verification. For Android implementation changes, run the required test and debug build command from `Rebuilt/` as specified in Backlog Mode. For other tasks, select relevant verification and explain any inapplicable checks.
6. Inspect the implementation and complete diff against the acceptance criteria. Identify unmet criteria and concrete defects; do not stop just because the first implementation builds.
7. Use the improvement cycle **INSPECT → IMPLEMENT → TEST → EVALUATE → IMPROVE → VERIFY**. Every improvement cycle must address a specific observed deficiency or unmet criterion; avoid changes made only to prolong the loop. Re-run relevant verification after changes.
8. Allow no more than **five implementation/improvement cycles per invocation** and no more than **two focused repair attempts per failing verification stage**. If requirements remain unmet at the limit, document remaining work and continue in a future invocation. Stop earlier for an approval gate, unsafe scope, or blocker.
9. Update `CURRENT.md`, `PROJECT_STATE.md`, and append to `ITERATION_LOG.md`; update `BACKLOG.md` when relevant. Create a descriptive report in `engineering/reports/` with original request, derived criteria, implementation and verification status, unmet criteria, defects/limitations, and files changed. Mark complete only when acceptance criteria are met or report the precise blocker and remaining work.
10. Stop when acceptance criteria are met and no meaningful evidence-based improvement remains, a defined blocker is reached, or the cycle limit is reached. Provide a self-contained handoff. Do not roll into backlog work after finishing the user-directed request.

## Verification and evidence language

- State the exact commands and actual results. A successful build verifies compilation/packaging, not runtime correctness or user acceptance.
- Distinguish verified facts, source observations, assumptions, hypotheses, and unresolved product decisions.
- For performance or reliability requirements, measure on relevant hardware when available; otherwise state the evidence limit and do not claim the requirement is met.
- Before stopping, ensure engineering state reflects the result and give a self-contained handoff.
