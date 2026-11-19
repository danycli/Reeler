# Acceptance and verification

## Definition of done for an iteration

An implementation task is complete only when all applicable criteria below are met and recorded in `PROJECT_STATE.md` and `ITERATION_LOG.md`:

1. The active task's acceptance criteria are measurable and each is marked pass, fail, or not applicable with a reason.
2. Changes are limited to the authorized task. No unrelated refactor, dependency upgrade, or new library is introduced without authorization.
3. Relevant behavior is covered by automated tests when test infrastructure and task scope allow it. Tests assert observable rules and boundary cases rather than implementation details.
4. From `Rebuilt/`, run:

   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
   ```

   Record the full command and outcome. If the test task reports `NO-SOURCE`, record that explicitly; do not describe it as passing coverage. If tests are added, require them to execute and pass.
5. Run relevant instrumentation or manual device checks for changes dependent on accessibility events, overlay permission, widget lifecycle, system settings, or external app behavior when device/emulator access is available. Record unavailable checks rather than implying they passed.
6. Review the final diff and repository status for unintended edits and document any generated build output or environment-specific limitation.
7. Update the current task, backlog status, project snapshot, and append-only iteration log. Provide a handoff summary before stopping.

## Evidence language

- **Verified:** directly demonstrated by a test, build, source/config inspection, or recorded device check; name which one.
- **Observed:** seen in source or tool output, but not confirmed at runtime.
- **Hypothesis / investigate:** plausible concern needing a task and evidence; do not present it as a confirmed bug.
- A successful build verifies compilation/packaging only. It does not prove correctness on a device, accessibility-service reliability, or user acceptance.

## Retry and stop policy

For one failing issue, perform the initial attempt and at most two focused repair attempts. Re-run the relevant verification after each repair. Stop sooner when blocked by unavailable tooling, device access, credentials, missing product decisions, or required approval. At the limit, mark the task `Blocked` or `Needs decision`, capture diagnostics and remaining questions, update state/log, and hand off. Do not start another backlog item automatically.

## Approval gates

Get explicit human approval before significant architectural changes and release-related actions such as signing, publishing, deploying, or distributing a release build. Present a concrete proposal and reviewable result first. Keep ordinary reversible implementation within the explicitly authorized task scope.
