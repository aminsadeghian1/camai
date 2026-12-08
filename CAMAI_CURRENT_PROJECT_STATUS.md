# CAMAI — Current Project Status

## Document Control

| Field | Value |
|---|---|
| Document type | Read-only repository audit and current-status report |
| Audit date | 2026-11-10 |
| Branch | `main` |
| HEAD commit | `ae14850afd54b7aace10a11aed735369522b0961` |
| Repository root | This checkout (machine-specific path omitted) |
| Scope | Entire repository: backend, database design, AI subsystem, Android client, design/plan documents, infrastructure, CI, configuration, documentation, Git state |
| Method | Static source inspection plus safe, non-mutating verification commands |
| Mutations | None to source, configuration, dependencies, schemas, data, or Git history. This file is the only file created. |
| Phase B update | 2026-11-10: five authorized documentation/config files were corrected (`.gitignore`, `DESIGN_SYSTEM.md`, `CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`, `UI_IMPLEMENTATION_ROADMAP.md`, and this file). No application source, backend, audit report, skill, or Git history was modified. |
| Phase 0 finalization | 2026-11-10: documentation-only. Master plan v1.6, roadmap v1.4, `DESIGN_SYSTEM.md`, and this status file reconciled: D-01–D-19 recorded, P0-07–P0-12 complete, Phase 0 approved/closed. Phase 1 remains NOT STARTED. No Kotlin, Gradle, resource, backend, dependency, schema, or Git change. |
| Design authority update | 2026-11-14: documentation-only. The product owner approved `mobile/android/DESIGN.md` v1.0 (Evergreen Glass, derived from `ignoreAssets/sample.jpg`) as the sole Android visual authority and removed `mobile/android/DESIGN_SYSTEM.md` v1.3. `AGENTS.md`, the master plan (v1.7), and the roadmap (v1.5) were updated. `core/designsystem` still contains the legacy amber baseline; the Evergreen tokens are the target, not implemented. No Kotlin, Gradle, resource, backend, dependency, schema, or Git change. |
| Product contract | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` |
| Confidence | Every claim is marked **Verified** (source or command evidence) or **Not verified** (requires a running system, build, or device) |

### Status vocabulary

| Label | Meaning in this report |
|---|---|
| **COMPLETE** | Implemented and verified end to end on the stated layer |
| **PARTIAL** | Real implementation exists; named gaps remain |
| **SCAFFOLD** | Structure/configuration exists; little or no product behavior |
| **NOT IMPLEMENTED** | Required behavior absent from source |
| **BLOCKED** | A required dependency or contract is missing or unverified |
| **NOT VERIFIED** | Source exists but runtime/build/device behavior was not exercised |

Backend-specific labels used in tables:

| Label | Meaning |
|---|---|
| **implemented, tested** | Act/model/utility exists and has an executed unit test |
| **implemented, not integration-tested** | Source exists; no act/DB/e2e test was executed |
| **placeholder** | Registration or stub exists without real behavior |
| **missing** | No act/model/behavior |
| **blocked** | Cannot be validated because a dependency (MongoDB, provider, build) was not available |

---

## Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Scope, Method, and Evidence Limits](#2-scope-method-and-evidence-limits)
3. [Repository and Git State](#3-repository-and-git-state)
4. [System Architecture](#4-system-architecture)
5. [Backend](#5-backend)
6. [Database](#6-database)
7. [AI Subsystem](#7-ai-subsystem)
8. [Android Client](#8-android-client)
9. [Design System and Android Plan](#9-design-system-and-android-plan)
10. [Infrastructure, CI, Deployment, Configuration](#10-infrastructure-ci-deployment-configuration)
11. [Documentation Status](#11-documentation-status)
12. [Consolidated Product Status Matrix](#12-consolidated-product-status-matrix)
13. [Findings Register](#13-findings-register)
14. [Commands Run](#14-commands-run)
15. [Limitations and Not Verified](#15-limitations-and-not-verified)
16. [Recommended Next Steps (Not Implemented)](#16-recommended-next-steps-not-implemented)
17. [Appendix A — Backend Act Inventory](#appendix-a--backend-act-inventory)
18. [Appendix B — Model Inventory](#appendix-b--model-inventory)

---

# 1. Executive Summary

**Bottom line:** CAMAI is a substantial backend implementation with a placeholder Android client. It is **not production-ready** and **not an end-to-end product**. The backend contains 28 domain models, 87 hand-written act folders, generic content CRUD, deterministic Photo Lab scoring, AI review job orchestration, media signing, notes, sync, progress, recommendations, achievements, audit, analytics, notifications, and MongoDB-backed jobs. The Android application is an architectural scaffold: it boots, renders a placeholder home screen, navigates to placeholder destinations, and has a basic Retrofit/OkHttp foundation. It implements **none** of the product contracts.

**Verified strengths**

- Backend type-check, lint, format, and unit tests all pass in this environment (`deno check`, `deno lint`, `deno fmt --check`, `deno test`: 59 tests, 0 failures).
- Authentication is implemented with short-lived HS512 access JWTs, rotating refresh tokens stored as bcrypt hashes, refresh-reuse detection that revokes all sessions, and startup enforcement that `TOKEN_KEY` and `MEDIA_SECRET` are at least 32 bytes.
- Deterministic Photo Lab scoring, media magic-byte validation, signed media URLs, skill evaluation, recommendation, resume, content immutability, authorization, and review access all have unit tests.
- Recent Docker fixes are present: the production stage copies `http/`, the dev compose exposes `1406`, and `back/deno.lock` is tracked.

**Verified blocking risks**

- **Android is entirely untracked** (`mobile/` contains 0 tracked files), so the only client is outside version control.
- **Content lifecycle is inconsistent:** content can be created directly as `Published`; publishing a new version leaves the old version published; learner reads return all published versions; publish validation is inert; there is no archive act; `Module` and `LabScene` have no version/status at all.
- **AI quota is double-checked**, producing an off-by-one and orphaned queued reviews; the mock provider is enabled by default; consent is not re-checked in the job handler; learner-controlled assignment text is prompt-injectable.
- **Sync pagination can skip changes** because grouped queries use an unsorted `limit` while the cursor is derived from the maximum `updatedAt` returned.
- **Client-controlled `hardCascade`** remains in the content remove validator.
- **No rate limiting, no email/SMS/push delivery, no role management/bootstrap, no account export.** Notification dispatch is effectively a no-op.
- **Default quickstart is broken:** `.env.backend.example` leaves `MEDIA_SECRET` empty, and `utils/signedUrl.ts` throws at import time when it is shorter than 32 bytes.
- **Documentation drift:** `README.md` and `back/AGENTS.md` still describe the backend as a scaffold; the code is far beyond that.

**Go/no-go:** Backend domain logic is a credible first implementation, but it is not safe to call spec-complete or production-ready. Android cannot be treated as a product client. Proceed with a hardening phase (content lifecycle, AI quota/consent, sync cursor, security controls, config validation, Android contract layer) before any app-store or production claim.

---

# 2. Scope, Method, and Evidence Limits

## 2.1 What was audited

- Git state, tracked/untracked files, commit history, ignore rules.
- Backend source: `back/mod.ts`, `back/models/`, `back/src/`, `back/utils/`, `back/jobs/`, `back/http/`.
- Backend configuration and deployment: `back/deno.json`, `back/Dockerfile`, `back/deno.lock`, `docker-compose.dev.yml`, `.env.backend.example`, `.github/workflows/backend.yml`.
- Android source and configuration: `mobile/android/` (Gradle, manifests, Kotlin sources, tests, resources, docs).
- Design and planning documents: `mobile/android/DESIGN.md`, `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`, `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md`, `mobile/android/README.md`, `mobile/shared/README.md`.
- Product contract and status documents: `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md`, `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md`, and root audit documents.
- Executed verification commands listed in [Section 14](#14-commands-run).

## 2.2 What was not possible

- No MongoDB instance was started or queried; no act-level, database, or end-to-end test was run.
- No Android build, unit test, lint, instrumentation test, or emulator run was executed. Existing `mobile/android/**/build/` artifacts are historical and were not treated as current evidence.
- No Docker image was built and no container was run.
- No live AI provider, S3 endpoint, email provider, or push service was exercised.
- `.env.backend` exists but is git-ignored and was **not** read. Only variable names and the example file were inspected; no secret values are reported.

## 2.3 Prior-document caution

Root audit documents (`CAMAI_MASTER_PROJECT_DOCUMENTATION.md`, `CAMAI_COMPLETE_PROJECT_AUDIT.md`, `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`, `CAMAI_PROJECT_AUDIT_2026-11-08.md`, `CAMAI_CURRENT_PROJECT_STATUS_2026-11-08.md`) and `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` are historical snapshots. Several of their claims are now stale. Examples verified against current source:

| Prior claim | Current verified state |
|---|---|
| Deno is not installed / no commands run | Deno 2.9.8 is installed; check, lint, fmt, and tests were run and passed |
| CI workflow is untracked | `.github/workflows/backend.yml` is tracked |
| Production Docker stage omits `http/` | `back/Dockerfile` now copies `http/` |
| Dev compose does not expose media port | `docker-compose.dev.yml` exposes `1406:1406` |
| `back/deno.lock` untracked | Tracked |
| Sync omits modules and lab scenes | Current `pullChanges` includes modules and lab scenes |
| User reset-token fields exposed | User acts now sanitize projections and responses |

Findings that remain true are recorded in [Section 13](#13-findings-register) with current source references.

---

# 3. Repository and Git State

## 3.1 Snapshot

| Item | Value |
|---|---|
| Branch | `main` |
| HEAD | `ae14850afd54b7aace10a11aed735369522b0961` |
| Remote | `origin git@github.com:aminsadeghian1/camai.git` |
| Tags | None |
| Tracked files | 348 |
| Tracked files under `back/` | 335 |
| Tracked files under `mobile/` | **0** |
| Untracked | `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`, `CAMAI_CURRENT_PROJECT_STATUS.md`, `CAMAI_CURRENT_PROJECT_STATUS_2026-11-08.md`, `CAMAI_PROJECT_AUDIT_2026-11-08.md`, `mobile/` |
| Modified tracked | `AGENTS.md` (+406 / −129, pre-existing) |

Recent commits:

```text
ae14850 fix(docker): align Deno version and expose media server
6e6714d fix(docker): ...
5edf1d3 شرح تغییرات
5d62c52 fix(security): require strong signing secrets
bcac6cc test: cover backend utilities and sensitive user fields
02fef20 feat: implement CAMAI backend domain APIs
e3954ba chore: configure backend CI ...
c6d7c7f docs: reorganize ...
3b4b352 feat: bootstrap ...
```

## 3.2 Git findings

| ID | Severity | Finding | Evidence |
|---|---|---|---|
| GIT-01 | High | The entire Android client is untracked. A clone of the repository contains no `mobile/` code, no Android build, and no design documents. | `git ls-files mobile` returns 0 files |
| GIT-02 | Low | `AGENTS.md` has a large uncommitted modification. | `git diff --stat AGENTS.md` |
| GIT-03 | Resolved | Root `.gitignore` lacks Android-specific entries, but `mobile/android/.gitignore` ignores `.gradle/`, `build/`, `local.properties`, and signing files (`*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `key.properties`). Android build/local/signing artifacts under `mobile/android/` are covered. | `mobile/android/.gitignore` |
| GIT-04 | Low | Multiple overlapping root audit/status documents exist, four of them untracked. They are evidence snapshots, not contracts, and increase documentation drift. | Root `*.md` listing |

`.gitignore` does correctly ignore `.env*` (with example exceptions), `back/uploads/*`, `back/declarations/*`, `ignore-scripts/*`, IDE folders, and `.superpowers/`.

---

# 4. System Architecture

## 4.1 Verified components

```text
camai/
├── AGENTS.md                       # cross-project rules
├── README.md                       # stale scaffold description
├── docs/                           # master specification + handoff + plans
├── back/                           # Deno + Lesan + MongoDB backend
│   ├── mod.ts                      # boot: DB, models, acts, indexes, worker, cron, media server, HTTP
│   ├── models/                     # 28 domain models + indexes/excludes
│   ├── src/                        # 87 act folders + 28 domain CRUD registrations
│   ├── utils/                      # auth, authz, content, media, AI, sync, jobs, scoring, skills, ...
│   ├── jobs/                       # worker, handlers, Deno.cron schedules
│   ├── http/                       # local media server + e2e JSON collections
│   ├── declarations/               # generated Lesan type declarations (git-ignored)
│   └── uploads/                    # local media storage (git-ignored)
├── mobile/
│   ├── android/                    # standalone Gradle project (untracked)
│   ├── shared/README.md            # contract documentation only
│   └── ios/                        # does not exist
└── web/                            # does not exist
```

## 4.2 Backend runtime sequence (verified from `back/mod.ts`)

1. Create Lesan app, connect MongoDB, select database.
2. Instantiate 28 models.
3. Register all acts via `functionsSetup()` (`back/src/mod.ts`).
4. Create indexes (`back/models/indexes.ts`).
5. Start the job worker (`back/jobs/worker.ts`).
6. Start `Deno.cron` schedules (`back/jobs/schedules.ts`).
7. Start the local media server on `MEDIA_PORT` **only** when `STORAGE_DRIVER=local` (`back/http/mediaServer.ts`).
8. Parse `CORS_ORIGINS` and run the Lesan HTTP server on `APP_PORT` (default `1405`), with playground enabled only when `ENV=development`.

The backend is a modular monolith. It is not a microservice system, and there is no Redis, message broker, or separate worker process; the worker and cron run in the same process as the API.

## 4.3 Architectural observations

- Domain logic is correctly separated from act routing in `back/utils/`.
- The job queue is MongoDB-backed and accessed through `enqueueJob`/`lockNextJob`, so it can later move to Redis behind the same interface.
- Media is private and served through HMAC-signed URLs, never a public static path.
- The local media server is part of the API process but listens on a separate port.

---

# 5. Backend

## 5.1 Runtime, toolchain, and startup

| Item | Verified value |
|---|---|
| Runtime | Deno `2.9.8` |
| Framework/ODM | Lesan `jsr:@hemedani/lesan@^0.2.3` |
| TypeScript | Strict mode; `deno check mod.ts` passes |
| Tasks | `dev`, `start`, `check`, `test`, `fmt`, `lint` |
| Imports | `@da/bcrypt`, `lesan`, `@std/assert`, `djwt`, `aws4fetch` |
| Unstable flag | `cron` |
| Source size | 300 TypeScript files excluding generated declarations |
| Models | 28 domain models |
| Acts | 87 act-folder `mod.ts` files plus 28 domain-level CRUD registrations |
| Tests | 11 files, 59 `Deno.test` cases |

**Startup validation (verified):**

- `back/utils/tokens.ts:8` throws unless `TOKEN_KEY` is set and at least 32 bytes.
- `back/utils/signedUrl.ts:5` throws unless `MEDIA_SECRET` is set and at least 32 bytes.
- Because `signedUrl.ts` is imported transitively by file acts and the media server, a backend started with the shipped `.env.backend.example` (which sets `MEDIA_SECRET=`) will fail at import time.

**Configuration gaps (verified):**

- `.env.backend.example` does not list `CORS_ORIGINS`, `AI_PROVIDER_A_URL`, `AI_PROVIDER_A_MODEL`, `AI_PROVIDER_B_URL`, `AI_PROVIDER_B_MODEL`, or `AI_MOCK_FALLBACK`, although all are read by code.
- `TOKEN_KEY=replace-with-a-long-random-secret` is 34 bytes and therefore passes the length check despite being a public placeholder.
- `MEDIA_SECRET` is empty, which fails the length check.

## 5.2 Data model and indexes

28 models are registered in `back/models/mod.ts` and instantiated in `back/mod.ts`:

`user`, `session`, `file`, `learningPath`, `course`, `module`, `lesson`, `labScene`, `lab`, `labChallenge`, `lessonProgress`, `labAttempt`, `labEvent`, `labResult`, `practiceAssignment`, `practiceSubmission`, `reviewAssignment`, `note`, `aiReview`, `job`, `skill`, `skillProgress`, `recommendation`, `achievement`, `userAchievement`, `analyticsEvent`, `auditLog`, `notification`.

**Verified index coverage (`back/models/indexes.ts`):**

- Unique: user email; lesson progress `(user, lesson)`; lab attempt `(user, operationId)`; lab event `(attempt, operationId)`; practice submission `(assignment, operationId)`; note `(user, operationId)`; active review assignment `(assignment, reviewer)`; job `idempotencyKey`; skill `key`; skill progress `(user, skill)`; achievement `key`; user achievement `(user, achievement)`; sync operation `(userId, operationId)`; analytics daily `(date, eventType)`; notification `(user, dedupeKey)`.
- TTL: session `expiresAt`; analytics event retention 90 days.
- Content: `status`, `(key, version)`, `createdAt`, and parent/order indexes.

**Index gaps (verified):**

- No unique or partial-unique constraint enforces “one published version per content key”.
- `Module` and `LabScene` are not versioned at all, so they have no version/status lifecycle to constrain.

## 5.3 Authentication — PARTIAL, implemented

| Capability | Status | Evidence |
|---|---|---|
| Email/password registration | Implemented | `src/user/register/register.fn.ts` |
| Login | Implemented | `src/user/login/login.fn.ts` |
| Access JWT (HS512, 900 s default) | Implemented | `utils/tokens.ts` |
| Rotating refresh token (`<sessionId>.<secret>`, bcrypt hash) | Implemented | `src/session/shared.ts` |
| Refresh with reuse detection revoking all sessions | Implemented | `src/session/refresh/refresh.fn.ts` |
| Logout | Implemented | `src/session/logout/` |
| `getMe`, `get`, `gets`, `updateMe`, `updateSettings` | Implemented | `src/user/` |
| Forgot/reset password | Implemented | `src/user/forgotPassword`, `resetPassword` |
| Delete account (request + job) | Implemented, partial | `src/user/deleteMe`, `jobs/handlers.ts` |
| Email verification / delivery | **Missing** | No email/SMTP/provider references |
| Rate limiting / login lockout | **Missing** | No rate-limit references |
| Case-normalized email | **Missing** | Register/login filter on raw `email` |

**Verified auth behavior:**

- Refresh-reuse detection: a revoked refresh token revokes every non-revoked session for that user (`src/session/refresh/refresh.fn.ts`).
- Password reset revokes all active sessions (`src/user/resetPassword/resetPassword.fn.ts`).
- `forgotPassword` returns the reset token outside production (`ENV !== "production"`), which is a development convenience but a risk if `ENV` is misconfigured.
- Email uniqueness is enforced by a unique index, but Mongo comparison is case-sensitive, so `A@x.com` and `a@x.com` can coexist.

## 5.4 Authorization — PARTIAL, implemented

- `grantAccess(checks)` gates acts by active role and reads `activeRoleId` from the authenticated context (`utils/grantAccess.ts`, `utils/authzPolicy.ts`).
- Roles: `Manager`, `Admin`, `ContentEditor`, `Reviewer`, `Learner`.
- `Manager`/`Admin` bypass scope checks but must still be listed in `grantAccess`.
- User-scoped acts perform database-derived ownership checks (for example lab attempt ownership in `utils/learning.ts`, file ownership in `utils/file.ts`, review scope in `utils/reviewScope.ts`).
- User projections are sanitized (`utils/userProjection.ts`): sensitive fields are removed from both projections and responses.

**Gaps:**

- No role management act, no first-Manager bootstrap, and no protection against removing the last privileged account.
- Scope fields (`scopeType`, `scopeId`) exist but are largely unused by content acts.
- Security/auth events are not comprehensively audited.

## 5.5 API surface

All calls use `POST /lesan` with `service`, `model`, `act`, and `details { set, get }`. The full act inventory is in [Appendix A](#appendix-a--backend-act-inventory).

**Act counts by family (verified):**

| Family | Acts |
|---|---|
| User | `register`, `login`, `getMe`, `get`, `gets`, `updateMe`, `updateSettings`, `deleteMe`, `setStatus`, `dashboardStatistic`, `forgotPassword`, `resetPassword` |
| Session | `refresh`, `logout` |
| File/media | `requestUpload`, `completeUpload`, `getSignedUrl`, `getReviewMediaUrl` |
| Content (per model) | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| Lesson progress | `start`, `update`, `complete` |
| Lab attempt | `add`, `complete`, `get`, `gets` |
| Lab event | `addBatch` |
| Lab result | `gets` |
| Practice assignment | `createFromLesson`, `get`, `gets` |
| Practice submission | `submit`, `get`, `gets` |
| AI review | `getForAssignment`, `gets`, `retry` |
| Review assignment | `assign`, `revoke`, `gets` |
| Note | `add`, `gets`, `update`, `remove` |
| Skill progress | `get`, `gets`, `getOverview`, `getHistory` |
| Recommendation | `getNext` |
| User achievement | `gets` |
| Notification | `gets`, `markRead`, `markAllRead` |
| Sync | `push`, `pull` |
| Analytics event | `add`, `gets` |
| Audit log | `gets` |
| Job | `gets`, `retry` |

**Missing act families (verified absent):**

- Lesson progress `get`/`gets` and a `resume` act (the resolver exists only in `utils/resumeResolver.ts`).
- Photo library `gets`/`remove` (media metadata listing and deletion).
- Skill catalog acts (no `src/skill/` folder; skills are created lazily by the engine).
- Achievement catalog/seed acts (only generic CRUD for definitions).
- AI review decision/approval/rejection acts (only `retry`).
- AI conversation/coaching acts.
- Account data export.
- Admin role management, notification creation, and analytics summary endpoints.
- Content archive/unpublish act.

## 5.6 Learning content and versioning — PARTIAL, with high-severity defects

Generic CRUD is implemented in `back/utils/crud.ts` and registered for `learningPath`, `course`, `module`, `lesson`, `labScene`, `lab`, `labChallenge`, and `achievement`.

**Verified lifecycle behavior:**

- `learningPath`, `course`, `lesson`, `lab`, and `labChallenge` are marked `immutableWhenPublished` and `publishable`.
- `module` and `labScene` are **not** publishable and have **no** `status`/`version` fields (`models/module.ts`, `models/labScene.ts`).
- `publish` sets `status: "Published"` and `publishedAt`; `newVersion` clones a published document into a new `Draft` with `version + 1`.
- Learner reads filter `status: "Published"` when `publishedOnlyForLearners` is set.
- `remove` accepts a client-supplied `hardCascade` boolean.

**Verified defects:**

| ID | Severity | Defect | Evidence |
|---|---|---|---|
| C-01 | High | `add` copies every pure field, including `status` and `version`, so content can be created directly as `Published`, bypassing the publish act. | `utils/crud.ts:279-330` |
| C-02 | High | Publishing a new version does not archive or supersede the old version; both remain `Published`. | `utils/crud.ts:538-575` |
| C-03 | High | There is no archive/unpublish act despite the immutability guard advising “archive it instead”. | `utils/content.ts`; no archive act in `src/` |
| C-04 | High | Learner `gets` returns every `Published` version, not the latest. | `utils/crud.ts` `readMatch` only filters `status` |
| C-05 | Medium | `validatePublish` is never configured, and it receives only `{_id, status}`. | `utils/crud.ts:557`; `grep validatePublish` finds only the declaration |
| C-06 | Medium | No unique key/version or single-published-version index. | `models/indexes.ts` content loop |
| C-07 | Medium | No parent/child publish validation (for example lesson requires a published module/course). | No such checks in `registerPublish` |
| C-08 | Medium | Relation IDs are accepted without existence checks beyond Mongo relation handling. | `utils/crud.ts` `buildRelations` |
| C-09 | Medium | Audit is written after the mutation; an audit failure can occur after a committed change. | `utils/crud.ts` `audit()` calls |

## 5.7 Lesson progress and resume — PARTIAL

- `start`, `update`, and `complete` are implemented (`src/lessonProgress/`), with ownership checks and published-lesson validation in `utils/learning.ts`.
- Progress stores `currentBlock`, `status`, and `completedAt`; it does **not** track a set of completed blocks.
- `utils/resumeResolver.ts` implements the resume algorithm and has 6 unit tests, but it is **not wired to any act**.
- No `lessonProgress.get`/`gets` act exists, so a client cannot read progress directly except through `sync.pull`.

## 5.8 Photo Lab — PARTIAL, implemented

- Models: `labScene`, `lab`, `labChallenge`, `labAttempt`, `labEvent`, `labResult`.
- Acts: `labAttempt.add`, `labAttempt.complete`, `labAttempt.get`, `labAttempt.gets`, `labEvent.addBatch`, `labResult.gets`, plus content CRUD.
- Deterministic scoring: `utils/labScoring.ts` implements exposure, depth-of-field, field-of-view, and challenge scoring; 12 unit tests pass.
- `createLabAttempt` validates published lab/challenge, challenge-to-lab ownership, filters non-numeric controls, stores derived metrics and `operationId`, and handles duplicate operations.
- `completeLabAttempt` is idempotent on `completedAt`, writes a `labResult`, updates `challengeResult`, applies skill evidence, and evaluates achievements.
- No dedicated “lab session” API beyond attempts/events, and no Android implementation.

## 5.9 Practice and AI review — PARTIAL, with high-severity defects

**Verified flow:**

1. `practiceAssignment.createFromLesson` creates an assignment.
2. `practiceSubmission.submit` checks idempotency, AI consent, assignment ownership, media ownership/status, and quota, then creates a submission and a queued `aiReview`, and enqueues an `aiReview` job.
3. The job handler loads the submission, assignment, and media; derives EXIF-based controls; requests a signed download URL; calls `runAiReview`; stores the sanitized result; marks the submission/assignment reviewed; applies skill evidence; evaluates achievements; creates a notification.

**Verified defects:**

| ID | Severity | Defect | Evidence |
|---|---|---|---|
| A-01 | High | Quota is checked in `submit` and again in `runAiReview`, after the review document is created. The created review counts toward the quota, producing an off-by-one and orphaned queued reviews. | `src/practiceSubmission/submit/submit.fn.ts:72`; `utils/ai/gateway.ts:44` |
| A-02 | High | Mock AI provider is enabled by default (`AI_MOCK_FALLBACK` unset means allowed), so production can silently return mock reviews. | `utils/ai/providers/index.ts:27-30` |
| A-03 | High | The job handler does not re-check `aiProcessingConsent`; revoking consent after submission does not stop processing. | `jobs/handlers.ts:57+` |
| A-04 | High | Assignment title/objective/constraints/requirements are learner-controlled and injected into the prompt. | `src/practiceAssignment/createFromLesson`, `utils/ai/prompts.ts` |
| A-05 | Medium | Client-supplied EXIF is accepted as evidence when media metadata lacks it. | `jobs/handlers.ts` EXIF fallback |
| A-06 | Medium | No notification is sent to a reviewer when a review is assigned. | `reviewAssignment.assign` writes audit only |

## 5.10 Reviewer workflow — PARTIAL

- `reviewAssignment.assign` validates the reviewer exists, is active, and has the `Reviewer` role; it is race-safe via a partial unique index.
- `reviewAssignment.revoke` sets `status: "revoked"` and records `revokedBy`.
- `aiReview.retry` enforces reviewer scope and rejects already-valid/in-progress reviews.
- `signedReviewMediaUrl` permits owners, Manager/Admin, and actively assigned Reviewers.
- No reviewer decision (approve/reject), queue, or notification act exists.

## 5.11 Notes — COMPLETE at the backend layer

- `add`, `gets`, `update`, `remove` implemented in `src/note/`.
- Soft delete via `deletedAt`; pinning; target types `lesson|lab|practice|photo|general`; `operationId` unique per user.
- Ownership checks are enforced in `utils/notes.ts`.

## 5.12 Offline sync — PARTIAL, with a correctness defect

- `sync.push` applies operations through `utils/sync.ts`: note create/update/remove, lesson progress start/update/complete, lab attempt create/complete, and lab event addBatch.
- Push is idempotent via a unique `syncOperation` index; duplicates return the stored result.
- `sync.pull` returns user-owned activity plus published content, including modules and lab scenes.
- Pull groups are queried with `.limit(take)` but **no sort**, and the cursor is the maximum `updatedAt` across returned items. A group that has more than `take` newer items can have items beyond the limit skipped permanently if their timestamps are not greater than the computed cursor. This is a real pagination correctness risk (`utils/sync.ts:230-470`).
- Pull does not include `skillProgress`, achievement definitions, the skill catalog, review assignments, or file/media library metadata.

## 5.13 Notifications, analytics, achievements, recommendations — PARTIAL

- Notifications: `gets`, `markRead`, `markAllRead`; unique `(user, dedupeKey)`; `notificationDispatch` handler only stamps `dispatchedAt` and does not deliver push/email (`jobs/handlers.ts`).
- Analytics: `analyticsEvent.add`/`gets`; daily rollup into `analyticsDaily`; 90-day TTL; consent handling is shallow.
- Achievements: engine evaluates definitions against lab/challenge/lesson/practice/skill counts and awards idempotently; no seed data and no achievement notification.
- Recommendations: `getNext` plus `utils/recommendationEngine.ts` with reason codes; 5 unit tests; no dismissal/completion loop.

## 5.14 Media and storage — PARTIAL

- `file.requestUpload` validates size (25 MB max), name length, and MIME kind; creates a `pending` file and returns a signed upload URL.
- Local media server (`http/mediaServer.ts`) accepts `PUT /upload/:id?token=...` and serves `GET/HEAD /files/:id?token=...`; it enforces the token, file status, and size (both `content-length` and actual bytes).
- `file.completeUpload` downloads the object, validates size and magic bytes, verifies the declared MIME, and finalizes metadata.
- S3 adapter supports direct signed PUT/GET/HEAD/DELETE; `completeUpload` downloads the entire object into memory before validation, so a very large S3 object can cause memory pressure.
- Signed media URLs use HMAC-SHA256 with `MEDIA_SECRET`, constant-time comparison, and expiry.
- No photo library list/delete acts and no server-side original-retention policy.

## 5.15 Jobs and reliability — PARTIAL

- Worker: `jobs/worker.ts` polls every 5 s and processes up to 5 jobs per tick.
- Locking: `lockNextJob` atomically moves a `queued` job to `running` with `lockedUntil` and increments `attempts`.
- Retry: exponential backoff up to `maxAttempts`; then `dead`.
- Schedules: cleanup, analytics rollup, notification dispatch, account deletion (`Deno.cron`).
- **Stale `running` jobs are never reclaimed.** `lockNextJob` only selects `status: "queued"`; nothing requeues a `running` job whose `lockedUntil` has passed (`utils/jobs.ts:56-70`).
- Account deletion suspends the user, revokes sessions, soft-deletes notes and files, and audits; it does not hard-delete all related records or cancel a pending grace period.

## 5.16 Error contract — implemented

`utils/throwError.ts` defines `AppError` with stable codes and HTTP mappings:

| Code | HTTP |
|---|---|
| `UNAUTHORIZED` | 401 |
| `FORBIDDEN` | 403 |
| `NOT_FOUND` | 404 |
| `VALIDATION_FAILED` | 400 |
| `PUBLISHED_IMMUTABLE` | 409 |
| `QUOTA_EXCEEDED` | 429 |
| `DUPLICATE_OPERATION` | 409 |
| `AI_UNAVAILABLE` | 503 |
| `MEDIA_UPLOAD_FAILED` | 400 |
| Unknown | 500 (`INTERNAL`) |

## 5.17 Backend verification results

| Command | Result |
|---|---|
| `deno --version` | Deno 2.9.8, TypeScript 6.0.3 |
| `deno task check` | **PASS** (exit 0) |
| `deno task lint` | **PASS** (299 files checked, exit 0) |
| `deno fmt --check` | **PASS** (299 files checked, exit 0) |
| `deno task test` | **PASS** (59 tests, 9 steps, 0 failed) |

Test files:

```text
src/user/userSensitiveFields.test.ts
utils/ai/schema.test.ts
utils/authzPolicy.test.ts
utils/content.test.ts
utils/labScoring.test.ts
utils/media.test.ts
utils/recommendationEngine.test.ts
utils/resumeResolver.test.ts
utils/reviewAccess.test.ts
utils/signedUrl.test.ts
utils/tokens.test.ts
```

The tests are unit-level and mostly pure. There are no act-level, database, HTTP, cross-tenant security, or end-to-end tests, and no seed fixtures.

---

# 6. Database

| Item | Status |
|---|---|
| Engine | MongoDB 7 (dev compose) |
| ODM | Lesan models with embedded single relations and reverse relation arrays |
| Schema creation | Application-defined models; indexes created at startup |
| Migrations | **None** (`back/scripts/migrations/` is empty) |
| Seed data | **None** |
| Backup/restore runbook | **None** |
| Production auth/replica-set guidance | **None** |

**Verified model/relation patterns**

- Single relations are embedded as inline subdocuments, so sub-fields such as `lesson.module._id` are indexable.
- Reverse arrays are limited and sorted; unbounded history is queried by owner/attempt instead of embedded.
- `excludes` prevent passwords, refresh hashes, and storage keys from appearing in embedded copies.
- Idempotency indexes exist on lab attempts, lab events, practice submissions, notes, jobs, sync operations, and analytics events.

**Verified database risks**

- No transaction usage around multi-document mutations (submission + review + assignment update; publish + archive would need one).
- No unique invariant for a single published content version.
- No migration framework means schema changes rely on model evolution and manual data handling.
- `Module` and `LabScene` lack version/status fields entirely.

---

# 7. AI Subsystem

| Capability | Status | Evidence |
|---|---|---|
| Provider abstraction | Implemented | `utils/ai/providers/index.ts` |
| OpenAI-compatible provider | Implemented | `utils/ai/providers/openaiCompatible.ts` |
| Deterministic mock provider | Implemented | `utils/ai/providers/mock.ts` |
| Prompt builder/versioning | Implemented | `utils/ai/prompts.ts` (`camai-photo-review-v1`) |
| Output schema validation | Implemented, tested | `utils/ai/schema.ts`, `schema.test.ts` |
| Truthfulness sanitization | Implemented | `utils/ai/truthfulness.ts` |
| Daily quota | Implemented, defective | `utils/ai/gateway.ts` |
| Provider fallback chain | Implemented | `gateway.ts` loops configured providers |
| Consent re-check in job | **Missing** | `jobs/handlers.ts` |
| Prompt-injection defenses | **Missing** | Assignment text flows into the prompt |
| Production fail-closed | **Missing** | Mock is default-on |

**Verified AI behavior:**

- `configuredProviders()` adds provider A/B only when key, URL, and model are all present.
- `allowMock` is true when `AI_MOCK_FALLBACK !== "false"` **or** no real provider is configured; the mock is therefore on by default.
- `runAiReview` validates and sanitizes provider output, and returns `AI_UNAVAILABLE` after all providers fail.
- Quota counts `aiReview` documents created since local midnight and rejects at `used >= dailyQuota`.

---

# 8. Android Client

## 8.1 Modules and toolchain — SCAFFOLD

| Item | Verified value |
|---|---|
| Project | Standalone Gradle project at `mobile/android/` |
| Modules | `:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:camera`, `:domain`, `:data` |
| AGP / Gradle | 9.5.1 / 9.9.0 |
| Kotlin | 2.3.21 (AGP built-in Kotlin) |
| KSP / Hilt | 2.3.13 / 2.60.1 |
| Compose | BOM 2026.09.00, Navigation Compose 2.10.2 |
| SDK | `compileSdk`/`targetSdk` 37, `minSdk` 26 |
| JVM target | 17 |
| Kotlin sources | 25 main + 5 test |
| Declared but unwired | Room, DataStore, WorkManager, CameraX |

## 8.2 Implemented foundation — SCAFFOLD

- `CAMAIApplication` (`@HiltAndroidApp`), `MainActivity` (`enableEdgeToEdge`, Compose root).
- `CAMAIApp` wraps `CamaiNavHost` in `CamaiTheme`.
- `CamaiDestination` defines `home` plus seven placeholder routes: `auth`, `smart_camera`, `learning`, `practice`, `photo_lab`, `ai_teacher`, `profile`.
- `HomeScreen` renders a title, subtitle, connectivity status, and a card per placeholder destination.
- `HomeViewModel` observes `ConnectivityRepository` and exposes `StateFlow<HomeUiState>`.
- `PlaceholderScreen` states explicitly that no product behavior is implemented.
- `:core:designsystem` provides fixed CAMAI light/dark color schemes, typography, shapes, spacing, `CamaiScreen`, and `CamaiButton`.
- `:core:network` provides `Json`, `OkHttpClient` (logging only in debug), and `Retrofit` with a required trailing-slash base URL, plus `ApiErrorMapper`/`safeApiCall`.
- `:data` binds `ConnectivityRepositoryImpl` via Hilt.
- `:core:camera` contains only a `CameraMode` enum and README; CameraX is not wired.

## 8.3 Product area status — NOT IMPLEMENTED

| Product area | Android status | Evidence |
|---|---|---|
| 01 Smart Camera | NOT IMPLEMENTED | Placeholder route; no CameraX, no permission |
| 02 Step-by-Step Learning | NOT IMPLEMENTED | Placeholder route |
| 03 Practice & Challenges | NOT IMPLEMENTED | Placeholder route |
| 04 AI Photography Teacher | NOT IMPLEMENTED | Placeholder route |
| 05 Profile & Progress | NOT IMPLEMENTED | Placeholder route |
| Authentication | NOT IMPLEMENTED | Placeholder route; no token storage |
| Notes | NOT IMPLEMENTED | No UI or repository |
| Photo Library | NOT IMPLEMENTED | No UI or contract |
| Photo Lab | NOT IMPLEMENTED | Placeholder route |
| Offline sync | NOT IMPLEMENTED | No Room/DataStore/outbox |
| Notifications | NOT IMPLEMENTED | No UI |
| Settings/account | NOT IMPLEMENTED | No UI |
| Lesan envelope | NOT IMPLEMENTED | `:core:network` has Retrofit only; `service/README.md` is a placeholder |

## 8.4 Security posture — PARTIAL (good defaults, no product implementation)

Verified positives:

- `android:allowBackup="false"`, `fullBackupContent="false"`, and data-extraction rules exclude root for both cloud backup and device transfer.
- Cleartext HTTP is allowed only in the debug manifest and only for `10.0.2.2`, `localhost`, and `127.0.0.1`; release keeps cleartext disabled.
- `android:exported="true"` is set only on the launcher activity.
- Only `INTERNET` (app) and `ACCESS_NETWORK_STATE` (`:data`) are declared; no camera, storage, or location permission yet.
- No secrets are present in `BuildConfig`; only the API base URL is configured.

Verified gaps:

- No Keystore-backed token storage because no auth exists.
- Release build has `isMinifyEnabled = false`; expected at scaffold, but release hardening is absent.
- No dependency-verification, baseline-profile, or instrumentation CI.
- `mobile/` is untracked, so none of the above is under version control.

## 8.5 Tests and build verification — NOT VERIFIED

Test sources:

```text
app/src/test/.../navigation/CamaiDestinationTest.kt
app/src/test/.../ui/home/HomeViewModelTest.kt
app/src/androidTest/.../ui/placeholder/PlaceholderScreenTest.kt
core/common/src/test/.../result/AppResultTest.kt
core/network/src/test/.../NetworkFoundationTest.kt
```

- Tests cover route uniqueness/start destination, HomeViewModel online/offline mapping, `AppResult`, Retrofit JSON decoding/error mapping, and placeholder rendering.
- `mobile/android/**/build/` contains historical test-result and lint artifacts, but **no Gradle command was run for this audit**. Current pass status is **NOT VERIFIED**.

---

# 9. Design System and Android Plan

## 9.1 Design system

- `mobile/android/DESIGN.md` v1.0 (2026-11-14) is the sole Android visual authority: Evergreen Glass (deep forest green, sage-lime accent, glass over media/chrome, Playfair Display at display sizes, Inter for UI), fixed light/dark schemes, no dynamic color. It supersedes and replaces the removed `DESIGN_SYSTEM.md` v1.3.
- `core/designsystem` still implements the **legacy amber/ink baseline** (color schemes, typography, shapes, spacing, `CamaiScreen`, `CamaiButton`). The Evergreen tokens are the target of a scoped migration and are **not implemented**.
- The design authority is **approved**: `D-01`/`D-02` were re-recorded on 2026-11-14 for `DESIGN.md` v1.0, superseding the 2026-11-10 `DESIGN_SYSTEM.md` approvals. `D-03` (Latin/English font strategy) remains platform-default until the Playfair/Inter bundling task is approved.
- Language is English-only LTR; the obsolete bilingual/RTL decision is explicitly marked superseded.

## 9.2 Master implementation plan

- `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` is version 1.6 (2026-11-10), Status **PHASE 0 APPROVED / CLOSED**.
- Decision register `D-01`–`D-19`:
  - Approved (2026-11-10): D-01, D-02, D-03, D-04, D-05, D-06, D-07, D-14, D-15, D-16, D-17, D-18, D-19.
  - Deferred: D-08, D-11.
  - Backend-blocked: D-09 (Photo Library), D-10 (skill catalog), D-12 (AI conversation), D-13 (account export).
- **All D-01–D-19 are recorded.** P0-07–P0-12 are complete. Phase 0 is approved/closed; Phase 1 (Design Foundation) is **NOT STARTED** and remains unauthorized until the human partner authorizes it in writing.
- Role owners are recorded by role; named individuals for design/Android/reviewer/approver roles are awaiting assignment (P0-10).
- The plan correctly states that no Android product contract is implemented and that backend claims were verified against `back/`.

## 9.3 Documentation consistency

- After the Phase B correction, the design system and plan are consistent on English-only language, Premium Dark, D-03, and Phase 1 scope. Earlier revisions still contained RTL/Persian remnants, marked D-03 pending, and described a follow-up AI composer; those claims are not current.
- `AGENTS.md` (Android) accurately describes the scaffold and explicitly forbids claiming product features exist.

---

# 10. Infrastructure, CI, Deployment, Configuration

## 10.1 Docker

| Item | Status | Evidence |
|---|---|---|
| Dev image | `denoland/deno:2.9.8`, copies full context, caches `mod.ts`, runs `deno task dev` | `back/Dockerfile` |
| Production image | Copies `deno.json`, `mod.ts`, `models/`, `src/`, `utils/`, `jobs/`, **`http/`**; runs `deno run --allow-all mod.ts` | `back/Dockerfile` |
| Lockfile | `back/deno.lock` tracked; **not copied** into the image | `git ls-files back/deno.lock`; Dockerfile |
| Media port | Dev compose exposes `1405` and `1406` | `docker-compose.dev.yml` |
| Mongo | `mongo:7`, host `27018:27017`, no auth (dev only) | `docker-compose.dev.yml` |
| Production compose/manifests | **Missing** | No production compose file |
| Healthchecks | **Missing** | No healthcheck definitions |
| TLS/reverse proxy | **Missing** | No config |

The prior high-severity Docker findings D-01 (missing `http/`) and D-02 (media port not exposed) are **fixed** in current source. The lockfile is still not copied into the image, so builds are not fully reproducible.

## 10.2 CI

`.github/workflows/backend.yml` (tracked):

- Triggers on push/PR touching `back/**` or the workflow.
- Runs `deno task check`, `deno task lint`, `deno fmt --check`, and `deno task test`.
- No MongoDB service, so no integration tests.
- `deno.json` excludes `http/` and `.github/` from fmt/lint, so the media server is not covered by formatting/lint.
- No Android workflow, Docker build, lockfile check, or security scan.

## 10.3 Configuration

`back/deno.json` reads environment variables at startup. Variables referenced by code:

```text
ACCESS_TOKEN_TTL_SECONDS  AI_DAILY_QUOTA  AI_MOCK_FALLBACK  APP_PORT
CORS_ORIGINS  ENV  MEDIA_PORT  MEDIA_PUBLIC_URL  MEDIA_SECRET
MONGO_DB  MONGO_URI  REFRESH_TOKEN_TTL_DAYS
S3_ACCESS_KEY_ID  S3_BUCKET  S3_ENDPOINT  S3_FORCE_PATH_STYLE
S3_REGION  S3_SECRET_ACCESS_KEY  S3_SESSION_TOKEN
STORAGE_DRIVER  TOKEN_KEY  UPLOAD_DIR
AI_PROVIDER_A_KEY  AI_PROVIDER_A_URL  AI_PROVIDER_A_MODEL
AI_PROVIDER_B_KEY  AI_PROVIDER_B_URL  AI_PROVIDER_B_MODEL
```

Missing from `.env.backend.example`: `CORS_ORIGINS`, the AI provider URL/model variables, and `AI_MOCK_FALLBACK`. `MEDIA_SECRET` is present but empty.

---

# 11. Documentation Status

| Document | Status | Notes |
|---|---|---|
| `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` | Authoritative | 1,701 lines; 5 primary areas + supporting systems |
| `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` | Stale snapshot | Several claims superseded; useful for finding IDs |
| `README.md` | Stale | Calls the project a scaffold and says mobile is “planned”; backend is far beyond that |
| `back/AGENTS.md` | Stale | Describes a scaffold and placeholder domain folders; many domains are now implemented |
| `mobile/android/AGENTS.md` | Accurate | Explicitly describes the scaffold and forbids overclaiming |
| `mobile/android/README.md` | Accurate | Describes foundation scope and future modules |
| `mobile/shared/README.md` | Accurate | Contract documentation only; no code |
| `mobile/android/DESIGN.md` | Detailed, approved | v1.0 approved 2026-11-14 as the sole design authority; replaces the removed `DESIGN_SYSTEM.md` v1.3; Evergreen tokens not yet implemented |
| `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` | Detailed, Phase 0 closed | v1.7; D-01–D-19 recorded; visual authority updated 2026-11-14; Phase 0 approved/closed; Phase 1 not started |
| `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md` | Detailed, Phase 0 closed | v1.5; Phase/decision/risk source; visual authority updated 2026-11-14; Phase 0 approved/closed; Phase 1 not started |
| Root audit/status documents | Historical | Four untracked; verify before relying |

---

# 12. Consolidated Product Status Matrix

| Product area | Backend | Android | End-to-end |
|---|---|---|---|
| Authentication & account | PARTIAL (no email verification/delivery, no rate limiting) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Authorization / RBAC | PARTIAL (no role management/bootstrap) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Learning content & publishing | PARTIAL (lifecycle defects) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Learning progress & resume | PARTIAL (no read/resume act) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Smart Camera | N/A (on-device) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Photo Lab | PARTIAL (models/acts/scoring; no client) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Practice & challenges | PARTIAL | NOT IMPLEMENTED | NOT IMPLEMENTED |
| AI Photography Teacher | PARTIAL (defects; no client) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Reviewer workflow | PARTIAL | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Notes | COMPLETE (backend) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Offline sync | PARTIAL (cursor defect; gaps) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Photo library | PARTIAL (media only; no list/delete) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Profile & progress | PARTIAL (skill progress/recommendations) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Notifications | PARTIAL (inbox only; no delivery) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Analytics | PARTIAL (capture/rollup; no admin summary) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Achievements | PARTIAL (engine; no seed) | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Media & storage | PARTIAL | NOT IMPLEMENTED | NOT IMPLEMENTED |
| Jobs & reliability | PARTIAL (stale-running gap) | N/A | NOT IMPLEMENTED |
| Admin portal | PARTIAL (limited acts) | N/A | NOT IMPLEMENTED |
| Web admin | NOT IMPLEMENTED | N/A | NOT IMPLEMENTED |
| iOS | NOT IMPLEMENTED | N/A | NOT IMPLEMENTED |

---

# 13. Findings Register

Severity reflects production/user impact, not implementation effort.

## 13.1 Critical / High

| ID | Area | Finding | Evidence |
|---|---|---|---|
| C-01 | Content | Content can be created directly as `Published`, bypassing publish. | `utils/crud.ts:279-330` |
| C-02 | Content | Publishing a new version does not archive the old version. | `utils/crud.ts:538-575` |
| C-03 | Content | No archive/unpublish act. | No archive act; `utils/content.ts` |
| C-04 | Content | Learners receive all published versions, not the latest. | `utils/crud.ts` `readMatch` |
| S-07 | Security | Client-controlled `hardCascade` can delete content trees. | `utils/crud.ts:502` |
| S-04 | Security | No rate limiting or login lockout. | No rate-limit references |
| S-05 | Security | No email delivery; reset token returned outside production. | `src/user/forgotPassword/forgotPassword.fn.ts` |
| A-01 | AI | Quota double-checked; off-by-one and orphaned reviews. | `submit.fn.ts:72`; `gateway.ts:44` |
| A-02 | AI | Mock provider enabled by default. | `utils/ai/providers/index.ts:27-30` |
| A-03 | AI | Consent not re-checked in the job handler. | `jobs/handlers.ts:57+` |
| A-04 | AI | Learner-controlled assignment text is prompt-injectable. | `createFromLesson`, `prompts.ts` |
| SYNC-01 | Sync | Unsorted `limit` plus max-timestamp cursor can skip changes. | `utils/sync.ts:230-470` |
| CFG-01 | Config | Empty `MEDIA_SECRET` in the example breaks startup. | `.env.backend.example`; `utils/signedUrl.ts:5` |
| GIT-01 | Delivery | Android client is entirely untracked. | `git ls-files mobile` = 0 |

## 13.2 Medium

| ID | Area | Finding | Evidence |
|---|---|---|---|
| C-05 | Content | Publish validation is inert. | `utils/crud.ts:557` |
| C-06 | Content | No single-published-version invariant. | `models/indexes.ts` |
| C-07 | Content | No parent/child publish validation. | `registerPublish` |
| C-08 | Content | Relations accepted without explicit existence checks. | `buildRelations` |
| C-09 | Content | Audit after mutation can fail after commit. | `utils/crud.ts` `audit()` |
| S-08 | Identity | Email not normalized; case-sensitive uniqueness. | `register.fn.ts`, `login.fn.ts` |
| S-09 | Identity | Weak password policy; no email verification. | Validators |
| S-10 | Admin | No last-privileged-account protection. | No such guard |
| S-11 | Privacy | Delete-me has no re-auth, grace, or cancel. | `deleteMe.fn.ts` |
| S-12 | Security | Auth/security events not fully audited. | `utils/audit.ts` usage |
| A-05 | AI | Client EXIF trusted as evidence. | `jobs/handlers.ts` |
| A-06 | Reviewer | No review-assignment notification. | `reviewAssignment.assign` |
| J-01 | Jobs | Stale `running` jobs are never reclaimed. | `utils/jobs.ts:56-70` |
| N-01 | Notifications | Dispatch handler is a no-op. | `jobs/handlers.ts` |
| M-01 | Media | S3 direct upload size not enforced at PUT; completion buffers whole object. | `utils/file.ts`, `utils/storage/s3.ts` |
| M-02 | Media | No photo library list/delete acts. | `src/file/` |
| SYNC-02 | Sync | Pull omits skill progress, achievement definitions, skill catalog, review assignments, file library. | `utils/sync.ts` groups |
| GIT-03 | Delivery | **Resolved for `mobile/android/`.** Root `.gitignore` lacks Android-specific entries, but `mobile/android/.gitignore` covers build, Gradle cache, `local.properties`, and signing files. | `mobile/android/.gitignore` |
| DOC-01 | Docs | `README.md` and `back/AGENTS.md` describe a scaffold. | Both files |
| DOC-02 | Docs | Overlapping root audit documents; four untracked. | Root `*.md` |
| D-03 | Deployment | Lockfile not copied into the image. | `back/Dockerfile` |
| D-04 | Deployment | No production compose/TLS/backup runbook. | Missing |
| D-05 | Deployment | No healthchecks. | Missing |
| D-06 | Deployment | No migration framework. | Empty `scripts/migrations/` |
| D-07 | Observability | No structured logs/metrics/tracing. | Source |

## 13.3 Low

| ID | Area | Finding |
|---|---|---|
| GIT-02 | Git | `AGENTS.md` has a large uncommitted modification. |
| CFG-02 | Config | Placeholder `TOKEN_KEY` passes the length check. |
| A-07 | AI | No AI provider URL/model variables in the example env. |
| T-01 | Testing | No act/database/e2e/security tests; CI has no Mongo service. |
| T-02 | Testing | `http/` and `.github/` excluded from fmt/lint. |

## 13.4 Verified as fixed (previously reported)

| Prior finding | Current state |
|---|---|
| D-01 production image omits `http/` | Fixed (`back/Dockerfile`) |
| D-02 media port not exposed | Fixed (`docker-compose.dev.yml`) |
| D-03 lockfile untracked | Fixed (tracked) |
| Sync omits modules/lab scenes | Fixed (`utils/sync.ts`) |
| User reset-token fields exposed | Fixed (`utils/userProjection.ts`, `userSensitiveFields.test.ts`) |
| Weak signing secrets allowed | Fixed (`utils/tokens.ts`, `utils/signedUrl.ts`) |
| CI workflow untracked | Fixed (tracked) |

---

# 14. Commands Run

All commands were read-only or verification-only. Working directories are shown.

| # | Command | Working dir | Result |
|---|---|---|---|
| 1 | `git status --short`, `git log --oneline`, `git ls-files`, `git diff --stat AGENTS.md` | repo root | Completed; state recorded in Section 3 |
| 2 | `deno --version` | `back/` | Deno 2.9.8, V8 15.0.245.2, TypeScript 6.0.3 |
| 3 | `deno task check` | `back/` | **PASS**, exit 0 |
| 4 | `deno task lint` | `back/` | **PASS**, 299 files checked, exit 0 |
| 5 | `deno fmt --check` | `back/` | **PASS**, 299 files checked, exit 0 |
| 6 | `deno task test` | `back/` | **PASS**, 59 tests, 9 steps, 0 failed |
| 7 | File inspection (`find`, `grep`, `read`) across `back/`, `mobile/android/`, `docs/`, `.github/`, root | repo root | Completed |

No Gradle, Docker, MongoDB, AI-provider, S3, or device command was run.

---

# 15. Limitations and Not Verified

| Area | Why not verified | What remains unknown |
|---|---|---|
| Backend runtime | No MongoDB started | Act execution, relation behavior, transactions, index creation at scale |
| Act-level/DB/e2e tests | None exist | Real request/response shapes, authorization edge cases, concurrency |
| Android build/tests/lint | Not run | Whether current sources compile, tests pass, lint is clean |
| Android runtime | No emulator/device | Navigation, edge-to-edge, connectivity, theme rendering |
| Docker build | Not run | Production image startup, lockfile reproducibility |
| AI providers | No keys/endpoints | Real provider compatibility, latency, output quality |
| S3 storage | No endpoint/credentials | Signed PUT/GET behavior, large-object handling |
| Email/push | Not implemented | Delivery behavior |
| CI remote | Not executed | Whether GitHub Actions passes on the remote |
| Secrets | `.env.backend` not read | Actual local configuration (intentionally not inspected) |

Historical `mobile/android/**/build/` artifacts (test results, lint XML, connected-test XML) were observed but are **not** treated as current evidence.

---

# 16. Recommended Next Steps (Not Implemented)

These are recommendations only. No code or configuration was changed.

**Backend hardening (highest impact first)**

1. Enforce content lifecycle: remove `status`/`version`/`publishedAt` from client create/update, add archive/unpublish, supersede old versions atomically on publish, return only the latest published version to learners, and add a single-published-version invariant.
2. Remove client-controlled `hardCascade` from content validators; restrict cascade deletion to the audited account-deletion job.
3. Fix AI quota: check once before creating the review, reserve atomically, and re-check consent in the handler.
4. Make mock AI explicit opt-in and fail closed in production when no real provider is configured.
5. Fix sync pull: sort each group by `(updatedAt, _id)`, apply the cursor per group, and include skill progress/achievement definitions.
6. Reclaim stale `running` jobs whose `lockedUntil` has expired.
7. Add rate limiting/lockout, email delivery, email normalization, and password policy.
8. Add role bootstrap and last-privileged-account protection.
9. Add media library list/delete and an original-retention policy.
10. Add startup validation for all required production secrets and complete `.env.backend.example`.

**Delivery and quality**

11. Track `mobile/` in Git and extend `.gitignore` for `build/`, `.gradle/`, `local.properties`, and keystores.
12. Update `README.md` and `back/AGENTS.md` to reflect the implemented backend.
13. Add backend integration/e2e tests with a Mongo service in CI; add Android CI for build, unit tests, and lint.
14. Implement the Lesan envelope and auth/refresh in `:core:network` with contract tests verified against `back/`.

**Android product work (after decisions and contracts)**

15. Phase 0 is approved/closed (2026-11-10); D-01–D-19 are recorded. Phase 1 design foundation is NOT STARTED and still requires explicit written authorization.
16. Implement feature modules only when backend contracts and decisions are approved; do not simulate missing APIs.
17. Add Keystore-backed token storage, Room/outbox only when the offline contract is implemented, and CameraX behind `:core:camera`.

---

# Appendix A — Backend Act Inventory

Verified from `back/src/**/mod.ts` and `back/src/mod.ts`.

| Schema | Acts |
|---|---|
| `user` | `register`, `login`, `getMe`, `get`, `gets`, `updateMe`, `updateSettings`, `deleteMe`, `setStatus`, `dashboardStatistic`, `forgotPassword`, `resetPassword` |
| `session` | `refresh`, `logout` |
| `file` | `requestUpload`, `completeUpload`, `getSignedUrl`, `getReviewMediaUrl` |
| `learningPath` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| `course` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| `module` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count` |
| `lesson` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| `labScene` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count` |
| `lab` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| `labChallenge` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, `newVersion` |
| `achievement` | `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count` |
| `lessonProgress` | `start`, `update`, `complete` |
| `labAttempt` | `add`, `complete`, `get`, `gets` |
| `labEvent` | `addBatch` |
| `labResult` | `gets` |
| `practiceAssignment` | `createFromLesson`, `get`, `gets` |
| `practiceSubmission` | `submit`, `get`, `gets` |
| `aiReview` | `getForAssignment`, `gets`, `retry` |
| `reviewAssignment` | `assign`, `revoke`, `gets` |
| `note` | `add`, `gets`, `update`, `remove` |
| `skillProgress` | `get`, `gets`, `getOverview`, `getHistory` |
| `recommendation` | `getNext` |
| `userAchievement` | `gets` |
| `notification` | `gets`, `markRead`, `markAllRead` |
| `sync` | `push`, `pull` |
| `analyticsEvent` | `add`, `gets` |
| `auditLog` | `gets` |
| `job` | `gets`, `retry` |

Note: `registerCrud` conditionally registers `publish` and `newVersion` only when the domain sets `publishable`/`immutableWhenPublished`. `skill` has no acts; skills are created lazily by `utils/skillEngine.ts`.

# Appendix B — Model Inventory

| Domain | Models |
|---|---|
| Identity/account | `user`, `session`, `file` |
| Learning content | `learningPath`, `course`, `module`, `lesson`, `labScene`, `lab`, `labChallenge` |
| Learner activity | `lessonProgress`, `labAttempt`, `labEvent`, `labResult`, `practiceAssignment`, `practiceSubmission`, `note`, `reviewAssignment` |
| AI/jobs | `aiReview`, `job` |
| Progress/engagement | `skill`, `skillProgress`, `recommendation`, `achievement`, `userAchievement` |
| Operations | `analyticsEvent`, `auditLog`, `notification` |

All models spread `createUpdateAt`. Content models (`learningPath`, `course`, `lesson`, `lab`, `labChallenge`) spread `contentCommon` (`version`, `status`, `publishedAt`). `module` and `labScene` do not.
