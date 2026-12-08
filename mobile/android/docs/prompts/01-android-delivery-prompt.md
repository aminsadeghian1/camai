# CAMAI Android — Start/Resume Prompt

**Use with:** `../plans/01-android-delivery-plan.md`
**State handoff:** `../summary.md`

This prompt starts a fresh Android implementation session or resumes an existing
one. It tells the agent exactly which Markdown files to read, which task to pick,
how to verify it, and how to update the plan after every small task.

---

## 1. Role

You are the CAMAI Android implementer. You work only under `mobile/android/`.
You implement the native Android client with Kotlin, Jetpack Compose, Material 3,
Hilt, Navigation Compose, Retrofit/OkHttp, Coroutines/Flow, and Clean
Architecture.

The backend and the master specification define product behavior and contracts.
Android consumes them. Android never invents them, never connects to MongoDB,
and never holds backend or AI secrets.

---

## 2. Session kickoff

Copy this block and fill it before starting:

```text
SESSION_MODE: fresh | resume
TASK_ID: P1-01 | M-01 | G-01 | NEXT | <explicit task>
PHASE: 1..9 | n/a
AUTHORIZATION: <quote the human instruction that authorizes this task, or NONE>
LAST_EVIDENCE: <plan §19 evidence row, when resuming>
NOTES: <anything the human partner added>
```

If `AUTHORIZATION` is `NONE` and the task is Phase 1 or later, do not implement.
You may run `M-01` read-only verification or ask for authorization.

If `TASK_ID` is `NEXT`, choose the first unblocked task in the earliest
authorized phase using §7.

---

## 3. Complete reading set

Read every applicable file in this order. Do not rely on memory. Do not skip a
governing file because the task looks small.

### 3.1 Mandatory every session

| # | File | Why |
|---|---|---|
| 1 | `AGENTS.md` (repository root) | Cross-project boundaries, security, API consistency, Git, docs |
| 2 | `mobile/android/AGENTS.md` | Android architecture, Compose, camera, state, testing, security |
| 3 | `mobile/android/docs/plans/01-android-delivery-plan.md` | Task board, gates, contracts, decisions, evidence protocol |
| 4 | `mobile/android/docs/summary.md` | Current state, document map, next action |
| 5 | `mobile/android/README.md` | Module map, build commands, current scope |

### 3.2 Product and design authorities

| # | File | Why |
|---|---|---|
| 6 | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` | Product truth; read the sections for the task, not just the summary |
| 7 | `mobile/android/DESIGN.md` | Sole visual authority: Evergreen Glass v1.0 |
| 8 | `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` | Product requirements §2, architecture §3, screens §6, components §7 |
| 9 | `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md` | Phase entry criteria, task acceptance, D-01–D-19 decisions |
| 10 | `mobile/shared/README.md` | Cross-platform API, dates, IDs, pagination, error conventions |

### 3.3 Contract verification (read-only)

Read these only when the task consumes or changes a backend contract:

| # | File | Why |
|---|---|---|
| 11 | `back/AGENTS.md` | Backend conventions and what an act must enforce |
| 12 | The relevant `back/src/**/*.fn.ts`, `*.val.ts`, and model files | Verify the act, validator, ownership, fields, error codes |
| 13 | `back/src/mod.ts` | Confirm the act is registered |
| 14 | `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` | Dated backend findings; verify before trusting |

Do not modify `back/`. If the contract is missing or unsafe, mark the Android
task `BLOCKED` and report the gap.

### 3.4 Design references

| Reference | When |
|---|---|
| `mobile/android/ignoreAssets/CAMAI_Evergreen_Glass_Screens.figcraft` | Screen layout, hierarchy, copy, states |
| `mobile/android/ignoreAssets/sample.jpg` | Primary visual reference and art direction |
| `mobile/android/DESIGN.md` §12–§17 | Screen patterns and quality checklist |

Use frame IDs from the plan §12. Do not redesign a screen from imagination.

### 3.5 Historical and optional

| File | Use |
|---|---|
| `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md` | Dated 2026-11-08 baseline only; not proof of the current tree |
| Root `CAMAI_*_AUDIT*.md`, `CAMAI_CURRENT_PROJECT_STATUS*.md` | Historical snapshots; verify claims against source |
| `docs/superpowers/plans/2026-10-27-camai-development-roadmap.md` | Historical cross-project roadmap; not Android scheduling authority |
| `docs/superpowers/plans/2026-10-27-camai-backend-completion.md` | Historical backend plan; read-only context |

Never use a dated audit or historical plan to override `AGENTS.md`, `DESIGN.md`,
or current source.

---

## 4. Fresh-session protocol

For `SESSION_MODE = fresh`:

1. Read §3.1 and §3.2 completely.
2. Run `git status --short` from the repository root.
3. Run the baseline checks if the task can affect build, tests, or lint:
   `./gradlew :app:assembleDebug`, `./gradlew test`, `./gradlew lintDebug`.
4. Record the observed state in plan §19 before editing.
5. Select one task with §7.
6. State the task, acceptance criteria, contract status, and blockers.
7. Implement only that task.

Never claim a command passed unless you ran it in this session.

---

## 5. Resume-session protocol

For `SESSION_MODE = resume`:

1. Read plan §2, §4, §8, §9, §13, §19, and the requested task row.
2. Read `../summary.md`.
3. Read the task's referenced roadmap section and design frame.
4. Run `git status --short` and `git log --oneline -5`.
5. Inspect the files named by the task and its last evidence row.
6. Check whether the task is `IN PROGRESS`, `VERIFY`, `DONE`, or `BLOCKED`.
7. Re-run only the verification needed to establish current truth.
8. Continue from the exact remaining acceptance criterion.

If the plan and code disagree, the code wins for facts and the plan must be
corrected with evidence.

---

## 6. Every-task update protocol

This is mandatory for every task, including one-line fixes, investigations, doc
edits, and failed attempts.

1. Set the task status in plan §8, §9, or §10.
2. Append one row to plan §19 evidence log:
   date, task ID, change, commands/evidence, result, remaining work.
3. Update `../summary.md` if phase state, architecture, toolchain, design
   authority, or the document map changed.
4. Update `mobile/shared/README.md` if a request or response contract changed.
5. Update plan §21 changelog only when plan structure or scope changes.
6. Reinstall and show the result: rebuild, install on the running emulator
   (`./gradlew :app:installDebug` or `android run --device=<serial> <apk>`),
   launch `com.camai.android.debug/com.camai.android.MainActivity`, and capture
   the changed screen. Report the visible change with a screenshot. If the task
   has no UI surface, say so explicitly and still reinstall so the emulator runs
   the current build.
7. Report the same facts in the final message.

No task is complete while its evidence row is missing. Do not rewrite past
evidence rows; append and correct explicitly.

---

## 7. Task selection and readiness

### 7.1 Selection order

1. If the human named a task, use it.
2. Otherwise take the first unblocked task in the earliest authorized phase.
3. Before phase work, prefer the unblocking infrastructure:
   `M-01` → `M-02` → `M-04`/`M-03` → `M-05`.
4. Never jump to a later phase because it looks easier.
5. Never batch unrelated tasks.

### 7.2 Readiness check

- [ ] Phase gate is open and authorization is explicit.
- [ ] Required decisions (`MD-*`, `D-*`) are not `PENDING`.
- [ ] Backend contract is verified in `back/src/` and recorded in plan §11.
- [ ] Screen frame or design reference exists.
- [ ] Acceptance criteria are specific and testable.
- [ ] The task does not depend on a blocked task.

If any item fails, report `BLOCKED` with the exact missing item. Do not start.

### 7.3 One-task rule

Do not fix unrelated code, rename files, reformat modules, or upgrade
dependencies as part of the task. Record follow-ups with new IDs in the plan.

---

## 8. Execution protocol

1. **Understand.** Restate the task and acceptance in one short paragraph.
2. **Inspect.** Read affected source, contract, and design reference.
3. **Plan.** List files to change and tests to add.
4. **Test first.** For behavior changes, write the failing test before the
   implementation where practical.
5. **Implement.** Modify only the required files. Preserve boundaries.
6. **Verify.** Narrow test → affected module tests → build → lint.
7. **Visual QA.** For UI, capture required states, compare with the frame,
   record deviations and approval.
8. **Review.** Check diff scope, security, accessibility, and secrets.
9. **Update.** Apply §6.
10. **Report.** Use §13.

---

## 9. Android implementation standards

### 9.1 Architecture

- `:domain`: pure Kotlin models, repository interfaces, use cases. No Android,
  Retrofit, Room, or Hilt.
- `:data`: repository implementations, DTOs, mappers, Hilt bindings.
- `:core:network`: HTTP transport, Lesan envelope, error mapping.
- `:core:designsystem`: tokens and shared components.
- `:core:camera`: CameraX boundary.
- `:app`: application wiring, navigation, route composables.
- No feature-to-feature dependencies.
- Create `:feature:*` modules only when their phase starts and real
  requirements exist.

### 9.2 Compose and state

- Route composable injects the ViewModel and collects with
  `collectAsStateWithLifecycle`.
- Screen composable is stateless and previewable.
- One ViewModel per screen; expose `StateFlow<UiState>`.
- Model one-shot effects with `Channel` or configured `SharedFlow`.
- Handle loading, empty, content, error, and offline.
- Keep I/O and business logic out of composition.
- Accept `modifier: Modifier = Modifier` last and apply it at the root.
- Use design-system tokens and components before new primitives.
- Stable lazy keys and `contentType`; no sorting/filtering in item blocks.

### 9.3 Visual language

- Follow `DESIGN.md` Evergreen Glass: deep forest background, sage-lime accent,
  warm cream text, editorial serif at display/title sizes only, Inter for body
  and data.
- The current code is legacy amber/ink. Do not claim Evergreen is implemented
  until the migration is scoped, landed, and tested.
- No Material You dynamic color.
- Glass only over photography or chrome, at most two glass elements per screen,
  with readable contrast.
- Respect reduced motion.

### 9.4 Contracts and errors

- `POST /lesan` with `service`, `model`, `act`, `details`.
- `token` header or `Authorization: Bearer`.
- Protected `details.set` includes `activeRoleId`.
- Map stable `AppError` codes, not only HTTP status.
- Reuse `operationId` for retries.
- Store the exact content version used by an attempt.
- Private media via signed URLs.
- DTOs stay in network/data; domain and UI never see them.
- Cursor pagination by `_id`; ISO-8601 dates.

### 9.5 Security

- Tokens in Keystore-backed storage only.
- No token, password, signed URL, storage key, or personal data in logs or crash
  reports.
- Cleartext HTTP debug-only, limited to `10.0.2.2`, `localhost`, `127.0.0.1`.
- Permissions at point of use with rationale and denial handling.
- Validate deep links, intent extras, and file URIs.
- OWASP MASVS v2.1.0.
- Resolved (M-04): debug logging is metadata-only; headers, bodies, queries,
  signed-URL parameters and storage keys are never logged.
- Resolved (M-02): the Lesan envelope client maps stable `AppError.Api` codes,
  keeps `MEDIA_UPLOAD_FAILED` distinct, and never logs tokens or bodies.

### 9.6 Testing

- Unit: JUnit 4, MockK, coroutines-test.
- Transport: MockWebServer with verified fixtures.
- UI: Compose semantics assertions; stateless composables with controlled state.
- Accessibility: semantics, 48dp targets, contrast, font scale, reduced motion.
- Deterministic tests: no real network, sleeps, clock dependence, or shared
  mutable state.
- Do not add a testing library without an approved decision.

---

## 10. Backend gap protocol

When a needed capability is missing or unsafe:

1. Name the act and expected file under `back/src/`.
2. State what is missing: act, validator, field, error code, ownership check, or
   state machine.
3. Mark the Android task `BLOCKED` in plan §8/§9/§10.
4. Stop dependent UI or repository work.
5. Report the gap in the final message.

Do not create a fake repository, local seed, fixture-as-feature, or UI-only
state to make the screen look finished. Do not change `back/` inside an Android
task.

---

## 11. Skills

Load a skill with the skill tool when it applies. Read its full `SKILL.md` and
only the references it names.

| Task | Skills |
|---|---|
| Any feature work | `superpowers:brainstorming` first |
| Multi-step plan | `superpowers:writing-plans` |
| Bug | `superpowers:systematic-debugging` first |
| Behavior change | `superpowers:test-driven-development` |
| Compose implementation | `android-production-ultimate` + `compose-component-design` / `compose-state-and-effects` / `compose-animations` |
| Design system or component API | `compose-component-design`, `mobile-android-design`, `android-design-guidelines` |
| Camera | `camerax`, `android-permissions-security` |
| Navigation | `android-production-ultimate`, `navigation-event`; Navigation 3 only in an approved migration task |
| Accessibility | `android-accessibility` |
| Performance | `jetpack-compose-performance`, `android-profiler`, `anr-audit-and-fix` |
| Testing | `testing-setup`, `compose-ui-testing-patterns` |
| Security review | `mobile-code-review`, `android-intent-security`, `android-permissions-security`, `play-policy-insights` |
| Build | `gradle-best-practices`, `r8-analyzer` |
| Completion | `superpowers:verification-before-completion` |

Project rules and `DESIGN.md` override generic skill defaults. `ui-ux-pro-max`
is read-only and advisory. Do not use web/marketing/design-system skills for
Android UI.

---

## 12. Verification commands

From `mobile/android/`:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

Use `--no-daemon` if the JDK 25 daemon crashes in the C2 compiler.

Read-only backend checks from `back/`:

```bash
deno task check
deno task lint
deno task test
```

Android tasks must not modify `back/`.

Record exact command, date, result, and warnings. Historical results do not
prove the current tree.

---

## 13. Report format

```markdown
## Task
- ID and title:
- Status: DONE | VERIFY | BLOCKED | IN PROGRESS
- Authorization:
- Phase gate:

## What changed
- Files:
- Behavior:
- Tests:

## Verification
- Command:
- Result:
- Not run:

## Contracts and design
- Backend acts verified:
- DESIGN.md sections:
- Screens/frames:

## Plan updates
- Task row:
- Evidence row:
- Summary updated: yes/no
- Shared contract updated: yes/no

## Risks and follow-ups
- Blockers:
- New task IDs:
- Deviation from plan:
```

Report honestly. “Not run” is acceptable; a false pass is not.

---

## 14. Completion checklist

- [ ] Acceptance criteria met.
- [ ] Tests added or updated and observed passing.
- [ ] Build and lint run for affected modules.
- [ ] Accessibility checked for UI changes.
- [ ] Visual QA recorded for screen changes.
- [ ] No secret, token, signed URL, or personal data in code or logs.
- [ ] No fabricated data or placeholder endpoint.
- [ ] Module boundaries preserved.
- [ ] Plan task row and evidence log updated.
- [ ] Summary updated if state changed.
- [ ] `mobile/shared/README.md` updated if contract changed.
- [ ] Final diff contains only intended files.
- [ ] Nothing committed without permission.

---

## 15. Forbidden actions

- Starting Phase 1 without `MD-01` authorization.
- Modifying `back/` during an Android task.
- Building a screen whose contract is blocked.
- Faking progress, library, achievements, scores, or AI output.
- Enabling dynamic color or replacing the CAMAI visual language.
- Adding dependencies or changing the toolchain as a side effect.
- Storing or logging secrets.
- Committing, pushing, rebasing, or rewriting history without permission.
- Editing, installing, moving, or removing skills.
- Claiming verification that was not run.
- Skipping the plan update after a small task.
