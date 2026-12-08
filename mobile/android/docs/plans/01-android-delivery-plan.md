# CAMAI Android — Comprehensive Delivery Plan

**Document:** `mobile/android/docs/plans/01-android-delivery-plan.md`
**Owner:** Android delivery
**Status:** Active, living plan
**Last updated:** 2026-11-21
**Companion documents:** `../summary.md`,
`../prompts/01-android-delivery-prompt.md`

> **Update rule.** Every task — including a one-line fix, an investigation, a
> doc correction, or a failed attempt — updates the relevant task row and the
> evidence log in §19 before the session ends. Silent work is not allowed.

---

## 1. What this plan is

This is the single Android implementation plan and execution tracker. It covers
everything currently known about the CAMAI Android client:

- product scope and user journeys;
- verified current state;
- architecture, modules, and boundaries;
- the Evergreen Glass design-system migration;
- each feature area and its backend contract needs;
- phases, tasks, dependencies, and gates;
- testing, security, accessibility, performance, and release;
- decisions, risks, and evidence.

It is comprehensive at the delivery level. The detailed acceptance criteria for
phase tasks remain in `../UI_IMPLEMENTATION_ROADMAP.md`; this plan references
them and tracks their state.

### 1.1 What this plan does not do

- It does not replace the product specification, `DESIGN.md`, the Android master
  plan, or the UI roadmap.
- It does not authorize work. The human partner authorizes a phase or task.
- It does not permit Android work to modify `back/`.

---

## 2. Authority and precedence

1. Explicit instruction from the human partner.
2. Repository root `AGENTS.md`.
3. `mobile/android/AGENTS.md`.
4. `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md`.
5. `mobile/android/DESIGN.md` for all Android visual decisions.
6. `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`.
7. `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md`.
8. This plan.
9. Generic skills and external guidance.

If documents conflict, stop and surface the conflict instead of guessing.

---

## 3. Product scope

### 3.1 Product

CAMAI is a photography learning and intelligent shooting platform. The learner
loop is:

```text
Learn → Experiment → Predict → Practice → Submit → Critique → Progress → Continue
```

The Android client is the primary learner experience: Smart Camera, structured
lessons, Photo Lab simulation, real-world practice, deterministic challenge
results, AI critique, notes, progress, achievements, notifications, and account
settings.

### 3.2 Android responsibilities

- Native Kotlin + Jetpack Compose client.
- Camera capture and on-device deterministic lab simulation.
- Learning content rendering and progress writes.
- Practice submission and private media upload.
- Read-only AI critique rendering.
- Notes, profile, progress, achievements, settings.
- Honest offline behavior only where a verified local and backend contract
  exists.

### 3.3 Non-goals

- Android never connects to MongoDB and never holds backend or AI secrets.
- Android does not implement web admin behavior.
- Android does not invent product rules, scoring thresholds, progress, AI
  findings, or missing backend capabilities.
- Android does not implement push delivery, export, AI conversation, or the
  Photo Library until their contracts exist.

### 3.4 Success criteria

- The learner can complete the full loop on a supported phone without fabricated
  data.
- Every screen renders loading, empty, content, error, and offline states
  honestly.
- Session and media handling meet the security requirements.
- The visual result matches `DESIGN.md`, not a generic Material template.
- All included behavior is covered by tests and observed evidence.

---

## 4. Verified current state

Snapshot 2026-11-21. Re-verify before acting.

| Area | Verified state | Evidence |
|---|---|---|
| Phase 0 | APPROVED / CLOSED; D-01–D-19 recorded | `../UI_IMPLEMENTATION_ROADMAP.md` §7.2 |
| Phase 1 | AUTHORIZED 2026-11-21; P1-01–P1-05, P1-07–P1-17 DONE; P1-06 deferred (MD-09) | `../UI_IMPLEMENTATION_ROADMAP.md` §8.2 |
| Phases 2–9 | NOT STARTED / BLOCKED by gates | `../UI_IMPLEMENTATION_ROADMAP.md` §§9–16 |
| Modules | 7: `:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:camera`, `:domain`, `:data` | `settings.gradle.kts` |
| Kotlin sources | 59 files (main, test, androidTest) | source tree |
| Tests | 15 test files, 45 `@Test` annotations (44 unit + 1 androidTest) | source tree |
| Toolchain | AGP 9.5.1, Gradle 9.9.0, Kotlin 2.3.21, KSP 2.3.13, Hilt 2.60.1, Compose BOM 2026.09.00, Navigation Compose 2.10.2 | `gradle/libs.versions.toml` |
| SDK | compile/target 37, min 26, JVM 17 | module build files |
| Design system | Partial legacy amber/ink baseline; color, typography, shape, spacing, elevation, icon-size, motion, reduced-motion and extended status tokens exist; only `CamaiButton` and `CamaiScreen` components | `core/designsystem/src/main` |
| Evergreen Glass | Target only; migration NOT DONE | `AGENTS.md` §5, `DESIGN.md` §17 |
| Navigation | 8 routes, `home` start, 7 placeholders, no bottom navigation | `app/src/main/.../navigation` |
| Camera | Boundary only (`CameraMode`); CameraX declared but not wired; no `CAMERA` permission | `core/camera`, manifests |
| Network | Retrofit/OkHttp/Json, `safeApiCall`; Lesan envelope client (`LesanRequest`/`LesanClient`) with service/model/act/details, Bearer token, stable-code `AppError.Api` parsing and `MEDIA_UPLOAD_FAILED`; auth/refresh still absent; debug logging is metadata-only (method/origin/status/time) with headers, bodies and queries never logged | `core/network/src/main` |
| Manifest | `INTERNET` and `ACCESS_NETWORK_STATE`; `allowBackup=false` | app and `data` manifests |
| Auth | Not implemented; no token storage | source tree |
| Persistence / sync | Not implemented | source tree |
| Product screens | Not implemented | source tree |
| Backend static checks | check, lint, fmt, 59 tests passed 2026-11-18 | recorded repository evidence |
| Backend runtime | NOT VERIFIED | not run |
| Gradle build/tests/lint | PASS 2026-11-21: `assembleDebug`, 31 unit tests (0 failures/0 errors), `lintDebug` 0 errors (app 15 version-availability warnings, designsystem 1 library-check warning) | plan §19 evidence 2026-11-21 |
| Design screens | 24 at 393 × 852 | `ignoreAssets/CAMAI_Evergreen_Glass_Screens.figcraft` |
| Repository | `mobile/` fully untracked; root `AGENTS.md` modified (+407/−129); 4 untracked root audit/status docs; `back/` clean in working tree | `git status` 2026-11-21 |

Historical 2026-11-08 baseline, not a current guarantee: assemble succeeded,
10 unit tests passed, lint 0 errors / 4 warnings, installed on `CAMAI_Pixel`.

Important: partial design tokens exist, but the roadmap still marks Phase 1
tasks `NOT STARTED`. Do not claim Evergreen Glass or P1 completion until the
migration is scoped, implemented, tested, and accepted.

---

## 5. Architecture plan

### 5.1 Modules

```text
:app ──> :core:designsystem
  ├──> :core:common
  ├──> :domain
  └──> :data ──> :domain
                ├──> :core:network ──> :core:common
                └──> :core:common
```

| Module | Responsibility |
|---|---|
| `:app` | Application, activity, Hilt entry, Compose root, navigation, route composables |
| `:core:common` | `AppResult` / `AppError` |
| `:core:designsystem` | Tokens, theme, shared components |
| `:core:network` | Transport, Lesan envelope, error mapping |
| `:core:camera` | CameraX boundary |
| `:domain` | Pure models, repository interfaces, use cases |
| `:data` | Repository implementations, DTOs, mappers, Hilt bindings |

### 5.2 Boundaries

- `:domain` stays Android-free.
- Only `:data` and `:core:network` know HTTP.
- UI depends on domain contracts, never Retrofit or a database.
- No feature-to-feature dependencies.
- `:app` wires DI and navigation; it is not a business-logic dumping ground.

### 5.3 Feature-module strategy

Create `:feature:*` modules only when their phase starts and real requirements
exist. Planned names: `auth`, `home`, `smartcamera`, `learning`, `practice`,
`photolab`, `aiteacher`, `profile`. Each new module updates
`settings.gradle.kts`, the version catalog if needed, docs, and tests.

### 5.4 Patterns

- MVVM/UDF; one ViewModel per screen.
- Route composable injects ViewModel and collects state; screen composable is
  stateless and previewable.
- `StateFlow<UiState>`; sealed loading/empty/content/error/offline states.
- One-shot effects via `Channel` or configured `SharedFlow`.
- Constructor injection with Hilt; KSP only.
- Coroutines/Flow; rethrow `CancellationException`; no `GlobalScope`.

### 5.5 Networking and contracts

- `POST /lesan` envelope with `service`, `model`, `act`, `details`.
- `token` header or `Authorization: Bearer`.
- Protected `details.set` includes `activeRoleId`.
- Stable `AppError` code mapping, not HTTP status alone.
- `operationId` reuse for retries.
- Cursor pagination by `_id`.
- ISO-8601 dates.
- Private signed media URLs.
- DTOs and mappers at the data boundary; contract fixtures verified from
  `back/src/`.

---

## 6. Design-system plan

### 6.1 Target

`DESIGN.md` v1.0 Evergreen Glass: Premium Dark, Photography-First.

- Deep forest-green low-noise backgrounds.
- Sage-lime primary accent; sage/eucalyptus secondary; warm cream text.
- Playfair Display at display/title sizes only; Inter for body, labels, data.
- Frosted glass only over photography or chrome; at most two glass elements per
  screen, with readable contrast.
- Restrained chrome, generous spacing, subtle motion.
- No Material You dynamic color.

### 6.2 Migration from the legacy baseline

The current implementation is amber/ink. Phase 1 migrates:

1. Token architecture: primitive → semantic → component.
2. Complete dark and light semantic color schemes, including M3 surface,
   inverse, outline, scrim, and status roles.
3. Typography scale for all M3 roles plus caption/overline; font strategy
   decision.
4. Spacing, shape, elevation, icon-size, glass, and motion tokens.
5. `CamaiTheme` composition locals.
6. Edge-to-edge and system-bar behavior.
7. Light/dark/200% font previews.
8. Token-consistency and contrast audit.

### 6.3 Component plan

Phase 1 and 2 build the component library: buttons, fields, cards, chips, tabs,
navigation, dialogs, sheets, banners, progress, state views, photo tiles, and
domain components (score ring, criterion row, critique card, lesson card, path
node). Component APIs accept a `Modifier`, optional caller content, and no
boolean shape flags.

### 6.4 Visual QA

- Compare against the 24 FigCraft screens and `ignoreAssets/sample.jpg`.
- Capture light and dark, English LTR, and 200% font-scale evidence.
- Record adopted/adapted/deviated patterns.
- One dominant element and one primary action per screen.
- No generic Material template look.

---

## 7. Feature implementation plan

This section states what each feature must do and which tasks own it. Detailed
acceptance criteria use the master plan `AC-*` IDs and roadmap task rows.

### 7.1 Welcome, authentication, and session

**Screens:** 01 Welcome/Auth, 07 Sign Up, 08 Log In, 09 Forgot Password,
10 Language and Preferences.

**Requirements:**

- Welcome hero with one primary CTA; no mocked feature claims, no “Continue
  Offline” until approved.
- Email/password sign-up and login, inline validation, forgot/reset.
- Rotating refresh, logout, expired-session routing.
- Keystore-backed token storage; no plaintext or logs.
- No social login (backend unverified).

**Contracts:** `user.register`, `login`, `forgotPassword`, `resetPassword`,
`getMe`, `updateMe`, `updateSettings`; `session.refresh`, `logout`.

**Tasks:** P3-09, P4-01, P4-08, P8-07; M-02, M-03, M-04, M-05.

**Blockers:** M-03 not built; reset-hash exposure and rate limits are release
risks.

### 7.2 Onboarding and home

**Screens:** 01 Welcome (onboarding), 02 Home Dashboard, 12 Notifications.

**Requirements:**

- Home answers: what to continue, what to shoot, how I am progressing.
- Continue card only with real progress; otherwise “Start your first lesson”.
- Camera prompt, one recommended lesson, skill summary, recent note.
- Sections fail independently; keep prior content during refresh.
- Notification summary with unread state; no push claim.

**Contracts:** dashboard statistic, recommendation, skill overview, note gets,
notification gets/reads. Lesson resume is missing.

**Tasks:** P4-02, P4-08, M-15, G-01.

### 7.3 Learning

**Screens:** 03 Lesson Detail, 11 Discover, 13 Learning Path, 14 Course Overview,
15 Prediction Block, 16 Challenge, 17 Lesson Reflection.

**Requirements:**

- Curriculum order path → course → module → lesson.
- Search matches title/skill, not unpublished body.
- Locked lessons remain readable with prerequisite explanation.
- Content-driven block renderer: explanation, example, demo, prediction,
  challenge, practice, reflection.
- Prediction requires a choice before reveal.
- 640dp maximum reading measure; serif only at display/title sizes.
- Progress reflects resume position; resume is blocked until a read act exists.
- Educational media: captions, pause, no autoplay with sound.

**Contracts:** content catalog reads; `lessonProgress.start/update/complete`;
`practiceAssignment.createFromLesson`; `note.add`; AI/lab links. Resume read
missing.

**Tasks:** P4-03, P4-04, P6-01, P6-02, P6-03, P6-05, P6-07, P6-08.

### 7.4 Smart Camera

**Screen:** 04 Smart Camera.

**Requirements:**

- CameraX behind `:core:camera`; no CameraX types in feature UI.
- Point-of-use `CAMERA` permission with rationale and Open Settings.
- Lifecycle-bound preview; correct orientation and mirroring.
- Tap-to-focus, exposure, pinch zoom, flash, timer, grid, aspect ratio, shutter,
  switch camera.
- Unsupported controls hidden or disabled; no dead setting.
- No background capture, continuous upload, or silent recording.
- Gallery entry disabled until the Photo Library contract exists.

**Contracts:** none for preview/capture. Upload belongs to practice submission.

**Tasks:** P5-01…P5-13; M-07 for gallery.

### 7.5 Photo Lab

**Screens:** 18 Photo Lab Hub, 19 Lab Simulator, 20 Lab Result.

**Requirements:**

- Adjust shutter, aperture, ISO, focal length, distance; reset; compare;
  predict; challenge.
- Deterministic local simulation; server scoring must match the Android engine.
- AI never decides numeric correctness.
- Explicit challenge/attempt states; no skipped state.
- No fabricated score scale or threshold (D-14).

**Contracts:** `labScene`, `lab`, `labChallenge` reads; `labAttempt`,
`labEvent.addBatch`, `labResult.gets`. State machine and batch limits
unverified.

**Tasks:** G-02, G-03, G-04; P6-05 where challenge scoring overlaps.

### 7.6 Practice and submissions

**Screens:** 06 Practice Challenge, 22 Practice Result.

**Requirements:**

- Read brief and constraints; capture or import; review; EXIF where available;
  note; consent; submit; upload progress; retry.
- `operationId` reused across retries; no duplicate submission.
- `MEDIA_UPLOAD_FAILED` distinct from generic network/upload errors.
- Draft survives failure and process death where feasible.
- No score before the backend returns one; deterministic result separated from
  AI commentary.

**Contracts:** `practiceAssignment.createFromLesson/get/gets`,
`file.requestUpload/completeUpload/getSignedUrl`,
`practiceSubmission.submit/get/gets`, `aiReview.getForAssignment`.

**Tasks:** P6-04, P6-05, P6-06, P6-08; M-06, M-07.

### 7.7 AI critique

**Screen:** 21 AI Critique.

**Requirements:**

- Read-only critique from a submission: summary, strengths, issues, evidence,
  actions, next exercise.
- Render only validated backend fields; no invented confidence, score, or EXIF.
- Pending is not success; queued/running copy is honest.
- Handle `AI_UNAVAILABLE` and `QUOTA_EXCEEDED`, retry policy, invalid result.
- No conversation UI until conversation acts exist.
- Never present mock-provider output as real.

**Contracts:** `aiReview.gets`, `getForAssignment`, `retry`. Quota, consent, and
mock fallback are risks.

**Tasks:** P7-01…P7-07, P7-09; P7-08 blocked.

### 7.8 Photo Library

**Screens:** library grid/detail, contextual entry from Profile and Camera.

**Requirements:**

- Grid, search/filter, open detail, EXIF, assignment/review/notes, delete.
- Private signed URLs; never log them.
- **Do not build** until learner media list and delete acts exist.
- A read-only variant is allowed only with explicit approval and must not imply
  delete, review, or skill claims.

**Contracts:** list, detail, delete are MISSING. Signed URLs exist.

**Tasks:** P4-05, P4-06, P5-12, P8-09; all blocked.

### 7.9 Profile, notes, settings, account

**Screens:** 05 Profile and Progress, 23 Notes, 24 Settings.

**Requirements:**

- Header, one headline skill ring, compact skill rows, real stats,
  achievements, notes entry, settings, sign out, delete, export.
- No invented streak or engagement metric.
- Notes: create/edit/delete/pin/search/filter; target context always visible;
  save failure preserves draft.
- Settings: every visible setting changes behavior; no dead rows; export
  disabled until an act exists; delete confirmation names consequences.
- English display-only; no language selector.

**Contracts:** `user.getMe`, `skillProgress.*`, `userAchievement.gets`,
`note.*`, `user.updateSettings`, `user.deleteMe`. Skill catalog, achievement
seed, export are gaps.

**Tasks:** P4-07, P8-01…P8-08.

### 7.10 Notifications and offline sync

**Requirements:**

- Notifications: in-app list and read state only; no push claim.
- Offline: cached reads only where persistence is approved; no outbox, queued
  badge, guest mode, or “offline supported” claim until the sync contract is
  corrected and verified.
- Do not add Room, DataStore, or WorkManager until their task is authorized.

**Tasks:** M-08, M-15, G-01.

### 7.11 Cross-cutting behavior

- Every data-driven screen handles loading, empty, content, error, offline.
- Stable error-code mapping with user-facing strings from resources.
- No raw error codes, stack traces, tokens, or URLs in UI.
- Accessibility and reduced motion from the first screen.
- Analytics only with consent and an approved taxonomy; no PII.
- English LTR only; start/end conventions; no RTL infrastructure yet.

---

## 8. Phase plan

Phase definitions, entry criteria, and acceptance details are owned by
`../UI_IMPLEMENTATION_ROADMAP.md`. This section is the execution index.

### 8.1 Phase 0 — Design approval and decisions

**State:** APPROVED / CLOSED.
**Evidence:** D-01–D-19 recorded in roadmap §7.5.

### 8.2 Phase 1 — Design foundation

**State:** IN PROGRESS; `MD-01` authorized 2026-11-21; P1-01–P1-05 and P1-07–P1-17 done; P1-06 deferred pending MD-09.
**Entry:** written authorization; baseline build evidence.

| ID | Task | Status |
|---|---|---|
| P1-01 | Token architecture | DONE 2026-11-21 |
| P1-02 | Dark semantic colors | DONE 2026-11-21 |
| P1-03 | Light semantic colors | DONE 2026-11-21 |
| P1-04 | Extended status colors | DONE 2026-11-21 |
| P1-05 | Typography scale | DONE 2026-11-21 |
| P1-06 | Font strategy | DEFERRED — MD-09 |
| P1-07 | Spacing scale | DONE 2026-11-21 |
| P1-08 | Shape scale audit | DONE 2026-11-21 |
| P1-09 | Elevation tokens | DONE 2026-11-22 |
| P1-10 | Motion tokens | DONE 2026-11-22 |
| P1-11 | Icon sizes and map | DONE 2026-11-22 |
| P1-12 | Theme architecture | DONE 2026-11-22 |
| P1-13 | English LTR readiness | DONE 2026-11-22 |
| P1-14 | Edge-to-edge and system bars | DONE 2026-11-22 |
| P1-15 | Preview infrastructure | DONE 2026-11-22 |
| P1-16 | Token-consistency audit | DONE 2026-11-22 |
| P1-17 | Glass tokens and fallback | DONE 2026-11-22 |

**Exit:** token audit and contrast recorded; light/dark previews; no hardcoded
feature values; Phase 1 gate approved.

### 8.3 Phase 2 — Component library

**State:** IMPLEMENTATION COMPLETE 2026-11-22; P2-01 through P2-12 done; Phase 2 gate approval pending under the human partner's explicit `Proceed and do the best` instruction while P1-06 remains deferred (MD-09).

| ID | Task | Status |
|---|---|---|
| P2-01 | Button family | DONE 2026-11-22 |
| P2-02 | Input fields | DONE 2026-11-22 |
| P2-03 | Cards | DONE 2026-11-22 |
| P2-04 | Chips, tabs, segmented control | DONE 2026-11-22 |
| P2-05 | Navigation components | DONE 2026-11-22 |
| P2-06 | Dialogs and sheets | DONE 2026-11-22 |
| P2-07 | Snackbar and banners | DONE 2026-11-22 |
| P2-08 | Progress indicators | DONE 2026-11-22 |
| P2-09 | State views | DONE 2026-11-22 |
| P2-10 | Image containers | DONE 2026-11-22 |
| P2-11 | Interaction/accessibility matrix | DONE 2026-11-22 |
| P2-12 | Preview and test harness | DONE 2026-11-22 |

**Exit:** components used in previews and tests; semantics and font-scale pass.

### 8.4 Phase 3 — Shell and navigation

**State:** IMPLEMENTATION COMPLETE 2026-11-22; P3-01 through P3-11 done; gate approval pending.

| ID | Task | Status |
|---|---|---|
| P3-01 | Application scaffold | DONE 2026-11-22 |
| P3-02 | Destination model and registry | DONE 2026-11-22 |
| P3-03 | Bottom navigation | DONE 2026-11-22 |
| P3-04 | Adaptive rail | DONE 2026-11-22 |
| P3-05 | Top app bar patterns | DONE 2026-11-22 |
| P3-06 | Back and predictive back | DONE 2026-11-22 |
| P3-07 | Route arguments and deep links | DONE 2026-11-22 |
| P3-08 | State restoration | DONE 2026-11-22 |
| P3-09 | Auth-aware navigation | DONE 2026-11-22 (shell isolation; session restore deferred to Phase 5) |
| P3-10 | Contextual routes | DONE 2026-11-22 |
| P3-11 | Navigation tests | DONE 2026-11-22 |

**Exit:** five destinations, restoration and back tests pass; placeholder screens remain until Phase 4–6 deliver real content.

### 8.5 Phase 4 — Core screens

**State:** IN PROGRESS 2026-11-23; P4-01 and P4-02 DONE; P4-03–P4-08 pending.

| ID | Task | Status |
|---|---|---|
| P4-01 | Authentication | DONE 2026-11-23 |
| P4-02 | Home dashboard | DONE 2026-11-25 |
| P4-03 | Learning catalog | TODO |
| P4-04 | Lesson detail | TODO |
| P4-05 | Photo Library | BLOCKED |
| P4-06 | Photo detail | BLOCKED |
| P4-07 | Profile | TODO |
| P4-08 | Cross-screen states | TODO |

**Exit:** core screens render real contracts; blocked screens stay blocked.

### 8.6 Phase 5 — Photography

**State:** BLOCKED by Phases 2–3 and library contract.

| ID | Task | Status |
|---|---|---|
| P5-01 | CameraX boundary | TODO |
| P5-02 | Camera permission | TODO |
| P5-03 | Preview screen | TODO |
| P5-04 | Focus and exposure | TODO |
| P5-05 | Grid overlays | TODO |
| P5-06 | Zoom | TODO |
| P5-07 | Flash | TODO |
| P5-08 | Timer | TODO |
| P5-09 | Aspect ratio | TODO |
| P5-10 | Capture controls | TODO |
| P5-11 | Camera settings | TODO |
| P5-12 | Gallery access | BLOCKED |
| P5-13 | States and privacy | TODO |

**Exit:** preview/capture lifecycle tested; no background capture; unsupported
controls hidden.

### 8.7 Phase 6 — Learning and practice

**State:** BLOCKED by Phases 3–4 and content/progress/lab contracts.

| ID | Task | Status |
|---|---|---|
| P6-01 | Step-by-step lesson renderer | TODO |
| P6-02 | Lesson progress and resume | BLOCKED |
| P6-03 | Educational media | TODO |
| P6-04 | Practice submission | TODO |
| P6-05 | Challenges and deterministic results | TODO |
| P6-06 | Practice history | BLOCKED |
| P6-07 | Photo comparison | TODO |
| P6-08 | Error and offline behavior | TODO |

**Gap tasks:** G-02 Photo Lab hub, G-03 Lab simulator, G-04 Lab result.

**Exit:** content renders from contract; submissions idempotent; no fabricated
progress or score.

### 8.8 Phase 7 — AI intelligence

**State:** BLOCKED by Phase 6 and AI read contract.

| ID | Task | Status |
|---|---|---|
| P7-01 | AI entry and read-only critique | TODO |
| P7-02 | Summary and categories | TODO |
| P7-03 | Composition cards | TODO |
| P7-04 | Lighting cards | TODO |
| P7-05 | Focus cards | TODO |
| P7-06 | Feedback and next step | TODO |
| P7-07 | Evidence viewer | TODO |
| P7-08 | Conversation | BLOCKED |
| P7-09 | States and trust | TODO |

**Exit:** only validated fields; pending/error/quota honest; no mock output.

### 8.9 Phase 8 — Profile and personalization

**State:** BLOCKED by Phase 4 and user/skill/note contracts.

| ID | Task | Status |
|---|---|---|
| P8-01 | Profile header | TODO |
| P8-02 | Learning statistics | TODO |
| P8-03 | Achievements | TODO |
| P8-04 | Progress and mastery | TODO |
| P8-05 | Personal notes | TODO |
| P8-06 | Settings | TODO |
| P8-07 | Preferences | TODO |
| P8-08 | Account management | TODO |
| P8-09 | Photo Library entry | BLOCKED |

**Exit:** real stats only; notes CRUD; every setting has behavior; export
disabled.

### 8.10 Phase 9 — QA and release

**State:** BLOCKED by all included phases.

| ID | Task | Status |
|---|---|---|
| P9-01 | Visual consistency audit | TODO |
| P9-02 | Screenshot visual QA | TODO |
| P9-03 | Accessibility audit | TODO |
| P9-04 | English LTR layout audit | TODO |
| P9-05 | Screen-size and adaptive audit | TODO |
| P9-06 | Performance and Compose stability | TODO |
| P9-07 | Navigation and state restoration | TODO |
| P9-08 | Camera permission and lifecycle | TODO |
| P9-09 | Image loading and memory | TODO |
| P9-10 | Regression suite | TODO |
| P9-11 | Release-readiness report | TODO |

**Exit:** evidence complete; blockers accepted or closed; signed artifact.

---

## 9. Cross-cutting mobile tasks

These are Android tasks no single phase owns. They must not implement product
screens.

| ID | Task | Depends on | Acceptance | Status |
|---|---|---|---|---|
| M-01 | Workspace and baseline verification | None | Working tree classified; build, tests, lint run on current tree; no source changes; evidence recorded | DONE |
| M-02 | Lesan envelope client | M-01 | Envelope models; service/model/act/details; token or Bearer; stable `AppError` parsing; MockWebServer tests | DONE |
| M-03 | Auth and session transport | M-02, MD-02, MD-03 | Access-token injection; single-flight refresh; 401 recovery; logout; Keystore storage; no token logs; tests | DONE 2026-11-23 |
| M-04 | Network log redaction | M-01 | No auth header, password, token, signed URL, or auth/media body in logs; interceptor policy tested | DONE |
| M-05 | Contract fixtures and DTO pattern | M-02 | One verified fixture per consumed act; DTO/domain mapping; date, ID, enum, error, pagination tests | TODO |
| M-06 | Media upload pipeline | M-02, M-05, upload contract | requestUpload → upload → completeUpload → signed read; `operationId`; `MEDIA_UPLOAD_FAILED`; retry/cancel tests | TODO |
| M-07 | Image loading and decoding | MD-04 | Approved loader or platform decoder; size-aware; cache policy; private URL handling | TODO |
| M-08 | Offline foundation | MD-06, sync contract | Read-only cache scope defined and tested; no outbox before sync fix; honest UI | TODO |
| M-09 | Test harness | M-01 | Unit, Compose UI, contract, optional screenshot harness; deterministic; documented command | TODO |
| M-10 | Accessibility harness | M-09 | Semantics, targets, contrast, font scale, reduced motion checks; first-screen audit | TODO |
| M-11 | Performance baseline | M-09 | Startup/screen baseline on release-like build; stability review; baseline-profile decision | TODO |
| M-12 | Release configuration | M-03, M-04, M-09 | R8/shrinking; external signing; cleartext off; data-safety draft; versioning; reproducible evidence | TODO |
| M-13 | Documentation and contract sync | Continuous | `mobile/shared/README.md`, DTO notes, plan, summary updated per contract change | TODO |
| M-14 | Design QA workflow | Phase 1 gate | Screenshot matrix, reference comparison, deviation log, approval path | TODO |
| M-15 | Home notification summary | notification contract | Compact unread summary; read state; no push claim; honest empty | TODO |

### 9.1 Priority

1. `M-01` is the only safe next step without new authorization.
2. `M-04` is a security defect and must precede the first auth call.
3. `M-02` → `M-03` unblock authentication.
4. `M-05` precedes every product DTO.
5. `M-06` precedes practice submission and AI critique.
6. `M-07` precedes media-heavy screens.
7. `M-08` stays late; the backend sync contract is not ready.

### 9.2 Explicitly deferred

- AI conversation (P7-08).
- Photo Library list/detail/delete (P4-05, P4-06, P5-12, P8-09).
- Export data (P8-08).
- Push notifications.
- Navigation 3 migration.
- Offline outbox and guest mode.

---

## 10. Gap tasks

Screens in the 24-screen design set without a matching roadmap task.

| ID | Screen | Frame | Contract dependency | Status |
|---|---|---|---|---|
| G-01 | Notifications | 639 | notification gets/reads; delivery absent | TODO |
| G-02 | Photo Lab hub | 966 | lab content reads; attempt gaps | TODO |
| G-03 | Lab simulator | 1036 | labAttempt, labEvent batch | TODO |
| G-04 | Lab result | 1107 | labResult breakdown | TODO |

These are not authorized work. They are recorded so the gap is visible and can
be scheduled into Phase 6 or 8.

---

## 11. Backend contract register

Static review only, 2026-11-18. Runtime, Mongo, media, and AI were not verified.
Re-verify in `back/src/` before consuming.

| Capability | Acts | Used by | State | Gate |
|---|---|---|---|---|
| Registration/login | `user.register`, `login` | P4-01 | EXISTS; no rate limit/email verification | Release review |
| Password reset | `user.forgotPassword`, `resetPassword` | P4-01 | EXISTS; reset-hash exposure | Release blocked |
| Session | `session.refresh`, `logout` | P3-09, P4-01 | EXISTS; reuse/revocation gaps | M-03 review |
| Current user | `user.getMe`, `updateMe`, `updateSettings` | P4-02, P8-06 | EXISTS | Fixture |
| Dashboard | `user.dashboardStatistic` | P4-02 | EXISTS | Verify fields |
| Content catalog | learningPath/course/module/lesson reads | P4-03, P4-04 | EXISTS; version/publish gaps | Read paths |
| Lesson progress | `lessonProgress.start/update/complete` | P6-02 | PARTIAL; no resume read | BLOCKED |
| Lab content | `labScene`, `lab`, `labChallenge` CRUD | G-02 | EXISTS | Verify |
| Lab attempts | `labAttempt.add/complete/get/gets` | G-03 | PARTIAL; state/uniqueness gaps | At risk |
| Lab events | `labEvent.addBatch` | G-03 | PARTIAL; caps unverified | Add caps |
| Lab results | `labResult.gets` | G-04 | PARTIAL; breakdown incomplete | At risk |
| Practice assignment | `practiceAssignment.createFromLesson/get/gets` | P6-04, P6-05 | EXISTS | Verify trusted fields |
| Practice submission | `practiceSubmission.submit/get/gets` | P6-04, P6-06 | PARTIAL; history/retry gaps | P6-06 blocked |
| Deterministic result | lesson/challenge path | P6-05 | PARTIAL; verify exact act | Do not invent |
| AI review | `aiReview.gets`, `getForAssignment`, `retry` | P7-01…P7-07 | PARTIAL; quota/consent/mock risk | Read-only after fixture |
| AI conversation | none | P7-08 | MISSING | BLOCKED |
| Media upload | `file.requestUpload`, `completeUpload`, `getSignedUrl` | P6-04, P7-01 | EXISTS; hardening unverified | M-06 |
| Media library | none | P4-05, P4-06, P5-12, P8-09 | MISSING | BLOCKED |
| Notes | `note.add/update/remove/gets` | P8-05 | EXISTS; no restore/conflict | UI-ready |
| Skills | `skillProgress.*`; no `skill` CRUD | P8-04 | PARTIAL; no catalog/seed | At risk |
| Achievements | `achievement` CRUD, `userAchievement.gets` | P8-03 | PARTIAL; seed/unlock gaps | At risk |
| Recommendations | `recommendation.getNext` | P4-02, P6 | EXISTS; no feedback | Read-only |
| Notifications | `notification.gets/markRead/markAllRead` | G-01, M-15 | PARTIAL; no delivery/admin create | In-app only |
| Sync | `sync.push`, `pull` | M-08 | PARTIAL; modules/scenes/cursor gaps | Outbox blocked |
| Account deletion | `user.deleteMe` | P8-08 | EXISTS; grace/export gaps | Release review |
| Export | none | P8-08 | MISSING | BLOCKED |

### 11.1 Contract checklist

- [ ] Act exists and is registered in `back/src/mod.ts`.
- [ ] Validator enforces ownership, role, input shape.
- [ ] Response fields stable; no secrets or hashes.
- [ ] Stable `AppError` codes known and mapped.
- [ ] `operationId` for retryable mutations.
- [ ] Cursor pagination by `_id`.
- [ ] ISO-8601 dates.
- [ ] Private signed media URL.
- [ ] Content version stored with attempts.
- [ ] Fixture and contract test exist.
- [ ] `mobile/shared/README.md` updated.

Any unchecked item means `BLOCKED`.

---

## 12. Screen traceability

All screens are 393 × 852 in
`ignoreAssets/CAMAI_Evergreen_Glass_Screens.figcraft`.

| # | Screen | Frame | Task | Contract | Status |
|---|---|---|---|---|---|
| 01 | Welcome and Auth | 9 | P4-01 | user, session | BLOCKED (phase) |
| 02 | Home Dashboard | 12 | P4-02, M-15 | dashboard, recommendation, notification | BLOCKED (phase) |
| 03 | Lesson Detail | 15 | P4-04 | content, progress | BLOCKED (contract) |
| 04 | Smart Camera | 18 | P5-03 | none for preview | BLOCKED (phase) |
| 05 | Profile and Progress | 21 | P4-07, P8-01…P8-04 | user, skill, achievement | BLOCKED (phase) |
| 06 | Practice Challenge | 328 | P6-05 | assignment, result | BLOCKED (contract) |
| 07 | Sign Up | 410 | P4-01 | user.register | BLOCKED (phase) |
| 08 | Log In | 456 | P4-01 | user.login | BLOCKED (phase) |
| 09 | Forgot Password | 496 | P4-01 | user.forgotPassword | BLOCKED (phase) |
| 10 | Language and Preferences | 527 | P8-07 | user.updateSettings | BLOCKED (phase) |
| 11 | Discover | 579 | P4-03 | content catalog | BLOCKED (contract) |
| 12 | Notifications | 639 | G-01 | notification | BLOCKED (contract) |
| 13 | Learning Path | 694 | P4-03 | content, progress | BLOCKED (contract) |
| 14 | Course Overview | 754 | P4-03, P4-04 | content | BLOCKED (contract) |
| 15 | Prediction Block | 812 | P6-01 | lesson block | BLOCKED (contract) |
| 16 | Challenge | 857 | P6-05 | challenge, result | BLOCKED (contract) |
| 17 | Lesson Reflection | 924 | P6-01 | lesson block | BLOCKED (contract) |
| 18 | Photo Lab Hub | 966 | G-02 | lab content | BLOCKED (contract) |
| 19 | Lab Simulator | 1036 | G-03 | labAttempt/event | BLOCKED (contract) |
| 20 | Lab Result | 1107 | G-04 | labResult | BLOCKED (contract) |
| 21 | AI Critique | 1174 | P7-01…P7-07 | aiReview | BLOCKED (contract) |
| 22 | Practice Result | 1237 | P6-05, P6-06 | submission/result | BLOCKED (contract) |
| 23 | Notes | 1302 | P8-05 | note | BLOCKED (phase) |
| 24 | Settings | 1358 | P8-06…P8-08 | user, deleteMe | BLOCKED (phase) |

No screen may be built with local-only data while its contract is blocked.

---

## 13. Decisions

### 13.1 Inherited

D-01–D-19 are owned by
`CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` and recorded in
`../UI_IMPLEMENTATION_ROADMAP.md` §7.5. Do not reopen without a task.

### 13.2 Delivery decisions

| ID | Decision | Needed by | State | Notes |
|---|---|---|---|---|
| MD-01 | Phase 1 authorization date and approver | P1-01 | APPROVED 2026-11-21 | Human partner (owner) authorized Phase 1 UI in-session |
| MD-02 | Token storage implementation | M-03 | APPROVED 2026-11-22 | Android Keystore AES-GCM key encrypts a no-backup session file; no new dependency |
| MD-03 | Refresh single-flight and logout policy | M-03 | APPROVED 2026-11-22 | Single-flight refresh with rotation; hard logout on reuse/expired/revoked; logout revokes server-side then clears locally |
| MD-04 | Image loader or platform decoder | M-07 | PENDING | No dependency without approval |
| MD-05 | Screenshot test tool and baseline policy | M-09 | PENDING | Roborazzi, Paparazzi, or approved alternative |
| MD-06 | Offline scope: read cache or outbox | M-08 | PENDING | Outbox requires sync fix |
| MD-07 | Pagination UI contract | P4-03, P6-06 | PENDING | Cursor by `_id` |
| MD-08 | Camera capture retention and format | P5-01 | PENDING | Align with D-17 |
| MD-09 | Font bundling approval (Playfair Display + Inter assets/licenses) | P1-06 | PENDING | Platform fallback until approved; separate scoped task |

A task depending on a `PENDING` decision is not ready.

---

## 14. Testing and quality gates

### 14.1 Test layers

| Layer | Scope | Tooling |
|---|---|---|
| Unit | ViewModels, use cases, mappers, validators, deterministic lab math | JUnit 4, MockK, coroutines-test |
| Transport | Lesan envelope, headers, error codes, retries | MockWebServer |
| Contract | DTO parsing and stable error mapping from backend fixtures | JUnit + fixtures |
| Compose UI | States, semantics, interactions, accessibility | Compose UI test |
| Screenshot | Component and screen baselines where approved | MD-05 decision |
| Instrumentation | Navigation, session, camera lifecycle, process death | AndroidX test |
| End-to-end | Critical journeys against a disposable backend | Instrumentation |

### 14.2 Per-task gates

1. Acceptance met with evidence.
2. Logic tests and UI tests where applicable.
3. Contract test for every consumed act.
4. Accessibility: semantics, 48dp targets, contrast, font scale.
5. Loading, empty, content, error, offline states.
6. No secret, token, password hash, signed URL, or storage key in code or logs.
7. No fabricated data or placeholder endpoint.
8. Diff contains only intended files.
9. Plan, summary, and contract docs updated.

### 14.3 Commands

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

Read-only backend contract checks from `back/`:

```bash
deno task check
deno task lint
deno task test
```

Android tasks must not modify `back/`.

### 14.4 Evidence rule

Record command, date, result, and warnings. Historical results do not prove the
current tree. A skipped test is not evidence.

---

## 15. Security and privacy

- Tokens only in Keystore-backed storage; never plaintext, `BuildConfig`, logs,
  or crash reports.
- Redact authorization headers, passwords, tokens, signed URLs, storage keys,
  and personal data.
- Cleartext HTTP is debug-only, limited to `10.0.2.2`, `localhost`, `127.0.0.1`.
- Permissions at point of use with rationale and denial handling.
- Validate deep links, intent extras, and file URIs.
- Private media via signed URLs only.
- `operationId` prevents duplicate mutations.
- Store exact content version with attempts.
- No backup or device-transfer of sensitive data.
- Follow OWASP MASVS v2.1.0 and Google Play policy.
- Resolved 2026-11-21 by M-04: debug logging is metadata-only (method, origin,
  status, duration); headers, bodies, query parameters, signed-URL parameters
  and storage keys are never logged.

---

## 16. Accessibility and performance

### 16.1 Accessibility

- 48 × 48dp minimum targets.
- Meaningful descriptions; decorative images `null`.
- Action-oriented labels and correct roles.
- Logical focus order; visible focus.
- WCAG AA contrast; measure text over glass.
- Font scaling without clipping; reduced motion respected.
- TalkBack verification for significant UI.
- An inaccessible screen is unfinished.

### 16.2 Performance

- Measure release-like builds, not debug.
- Stable Compose models, immutable collections, stable lazy keys/content types.
- No I/O or business logic in composition.
- Size-aware image decoding off the main thread.
- Baseline profile and macrobenchmark decision before release.
- No ANR-risk main-thread work.
- Use profiling skills for evidence, not guesses.

---

## 17. Release readiness

Required before release:

- All 24 screens shipped or explicitly out of scope.
- Backend contracts verified at runtime.
- Auth, session, media, and deletion security reviewed.
- R8/shrinking, signing, and reproducible build.
- Release cleartext disabled; base URL production-safe.
- Data Safety and privacy policy match behavior.
- Accessibility and performance audits passed.
- Regression suite green.
- Signed artifact and release-readiness report.

Not release-ready today: no auth, no camera, no lessons, no labs, no AI, no
library, no offline sync, and the current tree is unverified.

---

## 18. Risks

| ID | Risk | Impact | Mitigation |
|---|---|---|---|
| AR-01 | Phase 1 starts without authorization | Process | MD-01 gate |
| AR-02 | Debug HTTP logging leaks credentials/tokens | Critical | Resolved by M-04 (2026-11-21): metadata-only logger; headers, bodies and queries never logged |
| AR-03 | HTTP-status-only error mapping | High | Resolved by M-02 (2026-11-21) for Lesan calls: stable `AppError.Api` codes parsed from `CODE: message`; `safeApiCall` remains HTTP-status-based for non-Lesan endpoints |
| AR-04 | Fake data hides backend gaps | Critical | §11 register; gap protocol |
| AR-05 | Evergreen claimed while legacy tokens remain | High | Phase 1 migration; design QA |
| AR-06 | Untracked `mobile/` work lost or diverged | Critical | M-01; commit only with authorization |
| AR-07 | Stale 2026-11-08 green baseline assumed | High | Re-run before claims |
| AR-08 | `MEDIA_UPLOAD_FAILED` collapsed into generic error | Medium | M-06 |
| AR-09 | Offline sync loses data | High | M-08 after contract fix |
| AR-10 | Cleartext or emulator host in release | High | M-12 audit |
| AR-11 | Scope explosion across 24 screens | Medium | One task; append IDs |
| AR-12 | Design drift from `DESIGN.md` | Medium | M-14; visual QA |
| AR-13 | Deterministic lab engine diverges from backend | High | Shared test vectors; verify scoring contract |

---

## 19. Update protocol and evidence log

### 19.1 Every-task update

After every task, including small ones:

1. Set the task status (`TODO`, `IN PROGRESS`, `VERIFY`, `DONE`, `BLOCKED`,
   `DEFERRED`, `CUT`).
2. Append one evidence-log row.
3. Update the summary if the project state, phase gate, architecture, toolchain,
   design authority, or document map changed.
4. Update `mobile/shared/README.md` if a contract changed.
5. Update the changelog only when the plan's structure or scope changes.
6. Reinstall the current build on the running emulator and launch it; capture
   the changed screen for the human partner. If the task has no UI surface,
   state that explicitly instead of implying a visible change.

No task is complete while its evidence row is missing.

### 19.2 Evidence log

| Date | Task | Change | Commands / evidence | Result | Remaining |
|---|---|---|---|---|---|
| 2026-11-23 | M-03 | Auth/session transport: `AuthRepository`/`AuthResult` domain contracts; Lesan auth remote for register, login, forgot, reset; `AuthInterceptor` bearer injection; `TokenAuthenticator` single-flight refresh with rotation and hard logout; `KeystoreSessionStore` (AES-GCM key `camai.session.v1`, no-backup file) behind `TokenStore`; DI bindings | `:core:network`/`:data` unit tests (`LesanAuthRemoteTest`, cipher/store, token refresh) GREEN; E2E on `CAMAI_Perf`: register → login → relaunch restores the session (encrypted file 543 B) | DONE | Reset token is dev-only exposure; no release email delivery |
| 2026-11-23 | P4-01 | Auth UI (welcome, sign up, sign in, forgot, reset) on the domain `AuthRepository`, with a neutral reset confirmation; root `SessionGate` (`Loading`/`Unauthenticated`/`Authenticated`) so cold start shows auth when signed out and the shell only when signed in; Auth removed from the placeholder area cards | `AuthViewModelTest` (14), `SessionGateViewModelTest` (4), `AuthScreenTest` (4), and `SessionRule`-seeded navigation tests GREEN; `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` (34/34), `:app:assembleDebug`, `:app:lintDebug` (0 errors) BUILD SUCCESSFUL; E2E forgot → reset → sign-in verified; screenshots `/tmp/opencode/p4_gate_welcome_after_tests.png`, `/tmp/opencode/p4_home_no_auth_card.png` | DONE | Logout UI, session-expiry banner, and profile are P4-07; no screenshot-baseline tooling added |
| 2026-11-25 | P4-02 | Home dashboard on verified contracts (`recommendation.getNext`, `skillProgress.getOverview`, `lesson.gets`, `note.gets`): domain `HomeContent`/`HomeResult`/`HomeRepository`; data `HomeRemote`/`LesanHomeRemote`/`HomeRepositoryImpl` (session `activeRoleId`, `AppError`→`HomeFailure`); `HomeViewModel` (Loading/Content/Error, keep-content refresh, connectivity) and stateless `HomeScreen` (greeting, continue-learning hero, camera prompt, skill rail, lessons, notes, honest empty/offline/error); `HomeRoute` wired in `CamaiNavHost` | `HomeViewModelTest` (4), `HomeContentHelpersTest` (5), rewritten navigation tests; `:app:testDebugUnitTest` 121 tests (0 failures/0 errors), `:app:connectedDebugAndroidTest` 35/35 PASS (hermetic `-Pcamai.api.baseUrl=http://127.0.0.1:9/`), `:app:lintDebug` 0 errors; live E2E on `CAMAI_Perf` as `demo@camai.dev`; screenshot `/tmp/home_live2.png` | DONE | `user.dashboardStatistic` is admin-only, so Home uses learner-safe acts; lesson progress read/resume incomplete → honest empty lessons |
| 2026-11-21 | Plan 01 created | Android-specific comprehensive plan authored | Working-tree inspection; roadmap and master plan review; `back/src/` static review | Plan active | Android build not run |
| 2026-11-21 | Docs restructured | Moved to `docs/plans/01-…`, `docs/prompts/01-…`, `docs/summary.md`; README document map added | File inspection; table and path checks | Done | Build still unverified |
| 2026-11-21 | Android docs finalized | Rewrote `prompts/01-android-delivery-prompt.md` (complete reading set, start/resume, every-task update, verification) and `summary.md`; fixed README and evidence paths | `grep` stale-name check (none); Markdown table column check (all OK); relative-path resolution check | Done | Android build/test/lint still not run on current tree |
| 2026-11-21 | M-01 | Classified working tree and re-verified the baseline on the current tree; no source changes | `./gradlew :app:assembleDebug --no-daemon` (BUILD SUCCESSFUL, 19s); `./gradlew test --rerun-tasks --no-daemon` (BUILD SUCCESSFUL, 22 tests, 0 failures, 0 errors; the 23rd `@Test` is the androidTest placeholder); `./gradlew lintDebug --no-daemon` (BUILD SUCCESSFUL, app 0 errors/5 warnings, designsystem 0 errors/1 library-check warning); `git status` | PASS | `connectedDebugAndroidTest` not run (no device attached); AR-06 untracked `mobile/` remains |
| 2026-11-21 | M-04 | Replaced `HttpLoggingInterceptor.Level.BODY` with a metadata-only `RedactingHttpLogger`; debug logs carry method/origin/status/time only; removed the now-unused logging-interceptor dependency | `:core:network:testDebugUnitTest --tests NetworkLoggingPolicyTest` RED (missing injectable logger API) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 24 unit tests, 0 failures/0 errors, lint 0 errors); `grep` confirms no `HttpLoggingInterceptor`/`Level.BODY` in source | DONE | `connectedDebugAndroidTest` not run (no device attached) |

| 2026-11-21 | M-02 | Added the Lesan envelope client: `LesanRequest` (service/model/act/details), `LesanClient.execute` with Bearer token, `AppError.Api` stable-code parsing, `MEDIA_UPLOAD_FAILED` preserved, and non-envelope error-body fallback to `AppError.Http`; envelope defaults (`service`, `details`) always encoded | `:core:network:testDebugUnitTest --tests LesanClientTest` RED (missing API; then missing `service`; then non-envelope body mapped to `Serialization`) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 31 unit tests, 0 failures/0 errors, lint 0 errors) | DONE | `connectedDebugAndroidTest` not run (no device attached); auth/refresh (M-03) and contract fixtures (M-05) remain |
| 2026-11-21 | P1-01 | Added the `CamaiPrimitives` layer-1 Evergreen palette (Forest/Sage/Lime/Cream/Mist/Eucalyptus) and documented the primitive → semantic → component contract; legacy amber/ink values retained until P1-02–P1-04; no visual change | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved `CamaiPrimitives`) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 32 unit tests, 0 failures/0 errors, lint 0 errors, 15 app + 1 designsystem warnings); `:app:installDebug` on `CAMAI_Perf`; launched and captured `/tmp/opencode/camai_p1_01.png` (unchanged legacy UI, expected) | DONE | Semantic schemes still legacy; P1-02–P1-04 migrate them |

| 2026-11-21 | P1-02 | Replaced the dark M3 scheme with DESIGN.md §3.3 Evergreen roles (lime primary, sage secondary, eucalyptus tertiary, forest surfaces, 60% scrim, full container/inverse/fixed roles) and updated dark success/warning/info to §3.5 so contrast holds on the new background; light scheme still legacy | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (2 failures) then GREEN after role/contrast fixes; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 32 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf`, dark mode enabled, launched and captured `/tmp/opencode/camai_p1_02_dark.png` | DONE | Light scheme and extended-role completion remain (P1-03, P1-04) |

| 2026-11-21 | P1-03 | Replaced the light M3 scheme with DESIGN.md §3.4 Evergreen roles (forest-green primary, sage secondary, eucalyptus tertiary, warm neutral surfaces) and full container/inverse/fixed roles; adjusted light success to §3.5 | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (2 failures, then a compile error and contrast fix) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 32 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf`, light mode captured `/tmp/opencode/camai_p1_03_light.png`; device returned to dark | DONE | Extended status roles still need exact-value/contrast tests (P1-04) |

| 2026-11-21 | P1-04 | Added `CamaiStatusPrimitives` (DESIGN.md §3.5 dark/light) and wired `CamaiExtendedColors` to it; added exact-value tests for all 24 status roles; deleted the retired amber/ink primitive file | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved `CamaiStatusPrimitives`) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 34 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf`, launched and captured `/tmp/opencode/camai_p1_04_dark.png` (no visible status surface on Home, expected) | DONE | Typography migration next (P1-05) |

| 2026-11-21 | P1-05 | Updated all 15 M3 type roles to DESIGN.md §4.3 (Playfair-weight display/headline roles, Inter body/label metrics) and kept `caption`/`overline`; platform font fallback retained | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (type assertions) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 34 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf`, launched and captured `/tmp/opencode/camai_p1_05_dark.png` (smaller editorial display metrics visible) | DONE | Font assets need MD-09 approval (P1-06 deferred) |

| 2026-11-21 | P1-07 | Added `CamaiSpacing.Space20`, `Space40`, and `Space80`; existing 4dp-base tokens unchanged | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved tokens) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 34 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf` and launch (no visual change, expected) | DONE | — |
| 2026-11-21 | P1-08 | Added `CamaiRadii` (4/8/12/16/20/24/28/32/999dp), mapped the five M3 shape slots, added `CamaiPillShape`, and documented the component-to-shape mapping | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved `CamaiRadii`) then GREEN; `./gradlew test :app:assembleDebug lintDebug --no-daemon` (BUILD SUCCESSFUL, 36 unit tests, 0 failures/0 errors, lint 0 errors); `:app:installDebug` on `CAMAI_Perf` and launch (no visual change, expected) | DONE | — |
| 2026-11-22 | P1-09 | Remapped `CamaiElevation` to DESIGN.md §6.3 levels: none 0, raised 1, floating 2, modal 4; glass stays a separate functional layer | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (expected 2/4) then GREEN; full gate below | DONE | — |
| 2026-11-22 | P1-10 | Added `exit` 160ms, `emphasized` easing, sheet spring 420/42, and reduced-motion collapse coverage | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved tokens) then GREEN; full gate below | DONE | — |
| 2026-11-22 | P1-11 | Aligned `emptyState` to the 32dp DESIGN.md §7.2 accent and added the 48dp `touchTarget`; icon map remains DESIGN.md §7.3 authority, no icon dependency added | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved `touchTarget`) then GREEN; full gate below | DONE | — |
| 2026-11-22 | P1-12 | Theme architecture verified: light/dark schemes, extended colours, elevation, motion, icon sizes, typography extensions, and glass composition locals | Full gate below | DONE | — |
| 2026-11-22 | P1-13 | Audited English LTR readiness: string resources for all user-facing text, symmetric `horizontal` padding, auto-mirrored back icon; no RTL/localization work added | Source audit; full gate below | DONE | — |
| 2026-11-22 | P1-14 | Verified edge-to-edge: `enableEdgeToEdge()`, Scaffold inset consumption, correct status/nav bar icon contrast in dark and light, no double padding | Dark/light emulator captures `/tmp/opencode/camai_p1_17_dark.png`, `/tmp/opencode/camai_p1_17_light.png` | DONE | — |
| 2026-11-22 | P1-15 | Expanded token gallery with 20/40/80 spacing, 16/24/32/full radii, icon sizes, motion, and glass; retained light, dark, and 200% font previews | `:core:designsystem:compileDebugKotlin`; full gate below | DONE | — |
| 2026-11-22 | P1-16 | Audit found no hardcoded colours/spacing/type/radii/durations outside the theme; fixed the Home card to token shape (`shapes.large`) and tonal `surfaceContainer` | Source grep; full gate below; capture `/tmp/opencode/camai_p1_16_dark.png` | DONE | — |
| 2026-11-22 | P1-17 | Added `CamaiGlass` fill/strong/border/highlight/blur tokens for dark/light, `panelFill` fallback, and `forSdk` (blur only on API 31+) | `:core:designsystem:testDebugUnitTest --tests '*CamaiTokensTest*'` RED (unresolved `CamaiGlassDefaults`) then GREEN; full gate below | DONE | — |
| 2026-11-22 | P1-09–P1-17 gate | Phase 1 token work except P1-06 | `./gradlew test :app:assembleDebug lintDebug --no-daemon` BUILD SUCCESSFUL; 36 unit tests, 0 failures/0 errors; lint 0 errors; `:app:installDebug` and launch on `CAMAI_Perf` | DONE | P1-06 pending MD-09 |
| 2026-11-22 | P2-11 | Added shared 2dp `primary` focus ring (`camaiFocusRing`) to buttons, icon buttons, chips, segmented controls, tabs, nav items, and photo tiles; gave chips/segmented controls 48dp interactive bounds; fixed light-theme contrast for unselected chips, inactive tabs, and field icons/placeholders; documented the full interaction matrix | Unit test for focus-ring metric GREEN; gallery captured dark/light plus TAB-driven focus `/tmp/opencode/camai_p2_11_states_dark.png`, `_focus_dark.png`, `_states_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (48 unit, 1 instrumentation, lint 0 errors) | DONE | Pressed state relies on the M3 ripple; a held-press screenshot was inconclusive |
| 2026-11-22 | P2-12 | Added `ComponentPreviews.kt` (light, dark, and 200% font-scale previews for buttons, inputs, cards, selection, feedback, state views, and images) and `ComponentSemanticsTest` (6 device tests: disabled button, chip toggle, field error, photo-tile checkbox role, progress range info, bottom-bar selection) | `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL; 48 unit tests, 7 instrumentation tests (0 failures), lint 0 errors | DONE | Previews are compile-verified only; no screenshot-baseline tooling added |
| 2026-11-22 | P3-01 | Added `CamaiAppShell` (single Scaffold: title/back top bar, optional bottom bar, `CamaiSnackbarHost`, content padding) and made `CAMAIApp` derive the title/back state from the nav back stack; screens (`HomeScreen`, `PlaceholderScreen`) now render content only, avoiding nested Scaffolds | `CamaiAppShellTest` (4 device tests: title+content, back hidden/enabled, snackbar) plus updated `PlaceholderScreenTest` GREEN; full gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (48 unit, 11 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_01_shell_dark.png` | DONE | Bottom bar/rail and adaptive behavior are P3-03/P3-04 |
| 2026-11-22 | P3-02 | Added a route registry to `CamaiDestination` (`fromRoute`, unique-route invariant) and a real `NotFound` destination with `NotFoundScreen`; `CAMAIApp` resolves titles through the registry and falls back to not-found for unknown routes | `CamaiDestinationTest` (6 unit tests) and `NotFoundScreenTest` (device) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (51 unit, 12 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_02_registry_dark.png` | DONE | Typed route arguments and deep-link validation are P3-07 |
| 2026-11-22 | P3-03 | Added the five-tab top-level registry (Home, Learning, Smart Camera, Practice, Profile), a custom camera icon (`CamaiIcons.Camera`), destination-to-icon mapping, and `CamaiBottomBar` wiring in `CAMAIApp` with save/restore state and single-top navigation | `CamaiDestinationTest` top-level test and `BottomNavigationTest` (device: initial selection, tab switching, selected state) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (52 unit, 14 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_03_bottomnav_dark.png` | DONE | Bottom bar stays visible on non-tab routes until P3-09/P3-10 gate it |
| 2026-11-22 | P3-04 | Added `CamaiWindowLayout` (600dp rail breakpoint) and an adaptive shell: phones keep the five-tab bottom bar, medium/expanded widths show `CamaiNavigationRail` with a 56dp camera action header and four tabs; fixed double content padding in `CamaiAppShell` found during visual review; same `NavController` state survives the layout switch | `CamaiWindowLayoutTest` (2 unit tests) GREEN; rail verified on a 1600×2560 window (`/tmp/opencode/camai_p3_04_rail_dark.png`); gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (54 unit, 14 instrumentation, lint 0) | DONE | Rail/tab state restoration is verified again in P3-08 |
| 2026-11-22 | P3-05 | `CamaiAppShell` now takes a top-bar slot; `CAMAIApp` maps Home to the centered root wordmark, Learning/Practice/Profile to `CamaiLargeTitleBar`, Smart Camera to the over-media root bar, and detail/not-found routes to the back-arrow detail bar | `CamaiAppShellTest` reworked for slots; new `TopBarPatternsTest` (device: wordmark, large title, over-media title) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (54 unit, 16 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_05_topbar_home_dark.png` | DONE | Contextual-selection bar is built and tested in `:core:designsystem` but has no selection state to bind until Photo Library lands |
| 2026-11-22 | P3-06 | Enabled `android:enableOnBackInvokedCallback` and verified consistent system/toolbar back: top-level tabs pop to Home, detail routes pop from the toolbar arrow; documented that selection-clear and unsaved-work interception wait for real selection/editor state | `BackNavigationTest` (2 device tests: dispatcher back, toolbar back) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (54 unit, 18 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_06_back_dark.png` | DONE | Predictive-back animation not visually asserted; selection/unsaved guards deferred until those states exist |
| 2026-11-22 | P3-07 | Added `CamaiDeepLink` (custom `camai://open/<route>` scheme, strict validation: known route only, single path segment, no query/fragment, `not_found` rejected) and a `VIEW` intent filter on `MainActivity` (`singleTop`); the activity forwards the URI to `CAMAIApp`, which waits for the graph, navigates once, and falls back to `NotFound` for rejected links. Argument slots remain closed until detail routes have backend contracts | `CamaiDeepLinkTest` (6 unit tests) and `DeepLinkNavigationTest` (2 device tests: valid link opens Learning, unknown link shows not-found) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (60 unit, 20 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_07_deeplink_dark.png` | DONE | The `camai://` scheme is a client convention until `mobile/shared` defines public links; typed ID arguments ship with the Phase 4 detail routes |
| 2026-11-22 | P3-08 | Verified restoration through the navigation back stack and configuration changes: selected tab, nested route, list scroll, and the handled deep link all survive; no screen-specific restoration code was needed because `rememberNavController` and Compose saveable state already own it | `StateRestorationTest` (3 device tests: tab, scroll via rotation, nested route) and an added deep-link recreation test GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (60 unit, 24 instrumentation, lint 0); screenshots `/tmp/opencode/scroll_rotated.png`, `/tmp/opencode/camai_p3_08_scroll_dark.png` | DONE | `ActivityScenario.recreate()` does not restore destination-level scroll (it clears the entry view model store), so the scroll test rotates the real activity instead; process-death restoration remains part of P9-07 |
| 2026-11-22 | P3-09 | Auth now renders outside the shell: when the current destination is `Auth`, `CAMAIApp` shows the nav host full-screen with no top bar, bottom bar, or rail, so the future auth flow cannot show partial chrome. Session restore and authenticated gating stay unimplemented because the auth contract is Phase 5 (M-03); no fake session was added | `AuthNavigationTest` (device: auth screen has zero tab nodes, system back restores Home with five tabs) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (60 unit, 25 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_09_auth_dark.png` | DONE | Session restore, token storage, and route gating wait for Phase 5; the auth destination is reachable only as a placeholder |
| 2026-11-22 | P3-10 | Added the backend-gated `PhotoLibrary` destination (`photo_library`) beside `PhotoLab` and `AiTeacher`; all three are contextual routes reachable from Home and rendered inside the shell with a detail top bar, never as tabs. The library screen states the backend media contract gap instead of inventing content | `ContextualRoutesTest` (2 device tests: gated library keeps five tabs, Photo Lab and AI Teacher open and back) and updated `CamaiDestinationTest` GREEN; gate BUILD SUCCESSFUL (60 unit, 27 instrumentation, lint 0); screenshot `/tmp/opencode/camai_p3_10_photo_library_dark.png` | DONE | Photo Library content, media listing, and signed URLs remain blocked on the backend contract (Phase 4/6) |
| 2026-11-22 | P3-11 | Consolidated navigation coverage: route uniqueness, start destination, top-level/contextual separation, label uniqueness, deep-link rejection, system/toolbar back, configuration-change restoration, and auth shell isolation | `CamaiDestinationTest` (8 unit tests), `CamaiDeepLinkTest` (6 unit), `BackNavigationTest` (2), `BottomNavigationTest` (2), `TopBarPatternsTest` (3), `StateRestorationTest` (3), `DeepLinkNavigationTest` (3), `AuthNavigationTest` (1), `ContextualRoutesTest` (2), `NotFoundScreenTest`, `CamaiAppShellTest` (4) GREEN; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (60 unit, 27 instrumentation, lint 0) | DONE | Predictive-back animation frames are not screenshot-asserted; process-death restoration is P9-07 |
| 2026-11-22 | P2-10 | Added `CamaiPhotoTile` (8dp radius, 3:4, lime selection check, checkbox role), `CamaiGalleryTile` (1:1 + caption), `CamaiImagePlaceholder` (caller icon + label), `CamaiFullScreenViewerShell` (Forest950, close/share chrome, metadata slot), and `CamaiExifChipRow` (28dp labelSmall chips, tabular figures, horizontal scroll) | Unit test for image metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_10_images_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (47 unit, 1 instrumentation, lint 0 errors) | DONE | Containers take an image slot; no image-loading library added, so callers supply decoded content |
| 2026-11-22 | P2-09 | Added `CamaiEmptyState`, `CamaiLoadingState`, `CamaiErrorState`, `CamaiOfflineState`, `CamaiPermissionState`, and `CamaiPendingState` (48dp icon, `titleLarge`, `bodyMedium`, one primary action, 24dp loading indicator, warning/info pending badge) | Unit test for state-view metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_09_states_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (46 unit, 1 instrumentation, lint 0 errors) | DONE | Empty-state icon is caller-supplied; only core icon set used, so icons are filled rather than outline |
| 2026-11-22 | P2-08 | Added `CamaiLinearProgress` (6dp pill, determinate/indeterminate), `CamaiCircularProgress` (4dp stroke), `CamaiScoreRing` (4dp stroke, centred value), and `CamaiSkeleton` (1.2s shimmer, static under reduced motion) | Unit test for progress metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_08_progress_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (45 unit, 1 instrumentation, lint 0 errors) | DONE | Score ring value uses `displaySmall`; skeleton is a linear-gradient shimmer rather than a moving highlight sweep |
| 2026-11-22 | P2-07 | Added `CamaiBanner` (info/success/warning/error/offline, status containers, icon+text+action+dismiss) and `CamaiSnackbar`/`CamaiSnackbarHost` (12dp radius, inverse surface, 2-line cap) | Unit test for banner/snackbar metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_07_banners_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (44 unit, 1 instrumentation, lint 0 errors) | DONE | Snackbar action uses `inverseOnSurface` instead of lime to meet AA contrast on the cream inverse surface |
| 2026-11-22 | P2-06 | Added `CamaiDialog` (28dp radius, 24dp padding, 280–560dp width, destructive confirm) and `CamaiBottomSheet` (32dp top radius, 32×4 handle, glass-strong over media, inset-aware, pinned action slot) | Unit test for dialog/sheet metrics GREEN; temporary gallery captured dialog and sheet dark/light `/tmp/opencode/camai_p2_06_dialog_dark.png`, `_light.png`, `camai_p2_06_sheet_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (43 unit, 1 instrumentation, lint 0 errors) | DONE | Destructive dialog uses the outline destructive button style |
| 2026-11-22 | P2-05 | Added `CamaiBottomBar` (64dp floating pill, 5-item cap, labels always visible, tab semantics, inset-aware), `CamaiNavigationRail` (96dp), `CamaiTopAppBar` root/detail/modal (56dp, centered titles, circular glass back over media), `CamaiLargeTitleBar`, and `CamaiSelectionTopBar` | Unit test for navigation metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_05_nav_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (42 unit, 1 instrumentation, lint 0 errors) | DONE | Stacked demo repeats status-bar inset per bar; production uses one bar |
| 2026-11-22 | P2-04 | Added `CamaiChip` (36dp pill, checkbox semantics, fill+weight selection), `CamaiSegmentedControl` (40dp track, 2–4 radio options, primaryContainer selection), and `CamaiTabRow` (text tabs, 2dp lime underline, tab semantics) | Unit test for selection metrics GREEN; temporary gallery captured dark/light `/tmp/opencode/camai_p2_04_selection_dark.png`, `_light.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (41 unit, 1 instrumentation, lint 0 errors) | DONE | Tab underline spans its weighted slot |
| 2026-11-22 | P2-03 | Added `CamaiCard` (standard/feature, press scale 0.98, focus border), `CamaiSelectableCard` (checkbox semantics, selected lime border), and `CamaiMediaCard` (4:3 clipped media, 12dp body, 2-line title, metadata); metrics in `CamaiCardDefaults` | Unit test for card metrics GREEN; temporary gallery captured dark/light plus selected state `/tmp/opencode/camai_p2_03_cards_dark.png`, `_light.png`, `_selected.png`; gallery removed; gate `test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (40 unit, 1 instrumentation, lint 0 errors) | DONE | Standard card width follows the caller modifier |
| 2026-11-22 | P2-02 | Added `CamaiTextField` (label above, helper/error, focus border, disabled, multiline), `CamaiPasswordField` with accessible show/hide, and `CamaiSearchField` (48dp pill, leading search, clear action); metrics exposed via `CamaiTextFieldDefaults` | Unit test for input metrics GREEN; temporary debug gallery captured dark/light `/tmp/opencode/camai_p2_02_fields_dark.png`, `camai_p2_02_fields_light.png`; gallery removed; `./gradlew test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest --no-daemon` BUILD SUCCESSFUL (39 unit, 1 instrumentation, lint 0 errors) | DONE | Password toggle uses a labelled text action instead of an unverified icon dependency |
| 2026-11-22 | P2-01 | Added the button family: primary gradient, secondary glass, tertiary text, destructive, icon-only, loading with preserved width, leading/trailing 20dp icon slots, and Default/Compact/Small sizes; tokens only | `:core:designsystem:testDebugUnitTest` GREEN (2 new size/style tests); temporary debug gallery captured dark/light `/tmp/opencode/camai_p2_01_buttons_dark.png`, `camai_p2_01_buttons_light.png`; gallery removed; `./gradlew test :app:assembleDebug lintDebug :app:connectedDebugAndroidTest --no-daemon` BUILD SUCCESSFUL (38 unit, 1 instrumentation, lint 0 errors) | DONE | Semantics/screenshot harness is P2-12; P1-06 still deferred |
| 2026-11-22 | Phase 1 verification | Instrumentation and visual gate on `CAMAI_Perf` (API 36) | `./gradlew :app:connectedDebugAndroidTest --no-daemon` BUILD SUCCESSFUL (1/1 test); dark/light launches verified edge-to-edge and bar contrast; `/tmp/opencode/camai_p1_16_dark.png`, `camai_p1_16_light.png` | DONE | P1-06 remains deferred |

Append rows; do not rewrite history.

---

## 20. Definition of done

### 20.1 Per task

- Acceptance met and evidence recorded.
- Tests added or updated and observed passing.
- Build and lint run for affected modules.
- Accessibility checked for UI.
- No secrets or unrelated files.
- Plan, summary, and contract docs updated.

### 20.2 Per phase

- Roadmap exit gate met.
- All included tasks `DONE` or explicitly deferred/cut.
- No open P0/P1 finding in scope.
- Accessibility and visual QA recorded.
- Regression suite green.

### 20.3 Project

- Every known requirement implemented or explicitly out of scope.
- Backend contracts verified at runtime.
- Security, privacy, accessibility, and performance gates pass.
- Signed reproducible artifact; Play declarations match behavior.
- Documentation matches shipped behavior.

---

## 21. Changelog

| Date | Change | Evidence |
|---|---|---|
| 2026-11-21 | Comprehensive Android plan created at `docs/plans/01-android-delivery-plan.md`. Absorbed product scope, feature plans, phases P0–P9, M-01…M-15, G-01…G-04, contract register, screen traceability, decisions, quality gates, risks, and every-task update protocol. | Working-tree inspection; `CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`; `docs/UI_IMPLEMENTATION_ROADMAP.md`; `back/src/` static review |

---

## 22. Maintenance

- Keep task IDs stable; add IDs instead of renumbering.
- Keep status and evidence current; an outdated plan is a defect.
- Re-verify inherited findings against source before acting.
- Never include secrets or real environment values.
- If this plan conflicts with a higher authority, stop and surface the conflict.
- Keep this plan comprehensive; do not reduce it to a status board.
