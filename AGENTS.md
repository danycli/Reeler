# Reeler engineering workflow

This repository contains the Reeler Android application in `Rebuilt/`. Use this file and the documents in `engineering/` as the persistent workflow for future iterations.

## Scope and working rules

- Treat `engineering/SPEC.md`, `engineering/ARCHITECTURE.md`, `engineering/ACCEPTANCE.md`, the selected task in `engineering/tasks/CURRENT.md`, and the latest state documents as the working project reference. Inspect the relevant source before relying on or changing a behavior.
- Work on one bounded task at a time. Outside the repository-local `$loop-engineering` workflow, do not select backlog items and implement them automatically; a task must be explicitly selected or otherwise authorized. Explicitly invoking `$loop-engineering` authorizes bounded selection and implementation of eligible backlog tasks under `.agents/skills/loop-engineering/SKILL.md`, but does not override task dependencies, approval gates, product decisions, or the limits below.
- Preserve the existing single-module Android application and its component responsibilities. Do not introduce libraries, upgrade dependencies, or refactor unrelated code unless the user authorizes that scope.
- Ask for human approval before a significant architecture change or any release-related operation (signing, publishing, deployment, or release build distribution). Prepare a concrete proposal and reviewable changes before requesting approval.
- Keep changes limited to the authorized task. Do not infer that an item marked “investigate” is a confirmed defect. Verify behavior and record evidence before proposing a fix.
- Do not edit generated build output or user-provided screenshots as part of application work.

## Iteration procedure

1. Read this file and the current spec, architecture, acceptance criteria, project state, iteration log, backlog, and current task.
2. Inspect actual source and configuration relevant to the task. Record the task ID, goal, scope, and measurable acceptance criteria in `engineering/tasks/CURRENT.md` before implementation. Keep unrelated backlog entries untouched.
3. Implement only the authorized task. Add or update tests when applicable. Do not claim a task is complete based only on source inspection.
4. For every implementation iteration, run the existing unit-test task and debug build from `Rebuilt/`:

   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
   ```

   Also run relevant instrumentation/device checks when the task requires them and a suitable device or emulator is available. If there are no test sources, record `NO-SOURCE`; this is not evidence that behavior is tested. Do not add tests or test infrastructure implicitly when the selected task does not authorize it.
5. Review the diff and repository status. Confirm no unrelated changes, dependency upgrades, or generated artifacts are being treated as source changes. Record exact commands, results, and limitations.
6. After each iteration, update `engineering/state/PROJECT_STATE.md`, append a dated entry to `engineering/state/ITERATION_LOG.md`, and update `engineering/tasks/CURRENT.md` and `engineering/tasks/BACKLOG.md` as appropriate.
7. Stop with a handoff summary stating task outcome, changed files, verification, known limitations, remaining work, and the next decision needed. Do not silently roll into another backlog item.

## Bounded retries and stop conditions

- For a failing verification or implementation issue, diagnose it and make at most **two focused repair attempts** after the first failing attempt (three attempts total for that issue). Re-run the relevant verification after each repair.
- Stop earlier if the issue is clearly blocked by unavailable tooling, credentials, device access, missing product requirements, a destructive/release action, or a need for broader authorization. Do not loop retries without new evidence.
- At the retry limit, or when blocked, leave the task marked `Blocked` or `Needs decision`, preserve useful diagnostic output in the handoff, update project state and the iteration log, and wait for direction.
- A task is `Done` only when its acceptance criteria are met and required verification results are recorded. A successful build alone does not establish runtime correctness.

## State and reporting

- `engineering/tasks/BACKLOG.md` is the ordered list of proposed work and its status; `engineering/tasks/CURRENT.md` is the single active task record.
- `engineering/state/PROJECT_STATE.md` is the concise current snapshot. `engineering/state/ITERATION_LOG.md` is append-only; never rewrite earlier outcomes to hide a failure or limitation.
- Put durable task reports in `engineering/reports/` and link them from the relevant task or log entry. Keep reports factual and distinguish observations, hypotheses, and recommendations.
- Before stopping for any reason, update state and provide a self-contained handoff. If no task is active, state that explicitly.

## Repository-local Codex workflow

- Invoke the bounded autonomous backlog workflow with `$loop-engineering`. Follow `.agents/skills/loop-engineering/SKILL.md`; it does not authorize commits, pushes, releases, or bypassing human approval gates.

## Mobile App UI/UX Design skill

- For mobile screen design, UI/UX improvements, onboarding flows, visual polish, and layout changes in Reeler, follow `.agents/skills/mobile-app-ui-design/SKILL.md`. It provides the 60/30/10 color rules, 8-point grid, thumb-zone ergonomics, peak-end emotional design, and Jetpack Compose / Material 3 conventions in `references/android-compose-conventions.md`.

