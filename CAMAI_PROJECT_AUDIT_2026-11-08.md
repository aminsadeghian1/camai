# CAMAI Project Audit — 2026-11-08

**Repository:** `/home/amin-sadeghian/work/camai`  
**Branch / HEAD:** `main` / `5edf1d3` (`شرح تغییرات`)  
**Audit date:** 2026-11-08  
**Mode:** Strict read-only investigation. No application source, configuration, database record, or Git state was modified. The only file created is this report.

---

## 0. Document Control and Evidence Rules

This report is based on direct source inspection of the repository at the commit above. Where a conclusion depends on a dynamic test, the test command and observed result are recorded. Where a conclusion is inferred, it is marked as unverified. Historical results from the prior audit (`CAMAI_COMPLETE_PROJECT_AUDIT.md`) are not presented as newly verified.

Status labels used throughout:

| Label | Meaning |
|---|---|
| **A** | Implemented and adequately verified |
| **B** | Implemented but insufficiently tested |
| **C** | Partially implemented |
| **D** | Not implemented |
| **E** | Blocked by external configuration or infrastructure |

Severity labels:

| Label | Meaning |
|---|---|
| **P0** | Blocks a first usable Android release, blocks deployment, or breaks data integrity/security in a fundamental way |
| **P1** | High-impact functional, security, or reliability defect that must be fixed before beta |
| **P2** | Medium-impact defect or missing capability that should be scheduled |
| **P3** | Low-impact hardening, contract clarity, or documentation issue |

---

## 1. Executive Summary

### 1.1 Bottom line

CAMAI has a substantial and coherent Deno + Lesan + MongoDB backend. It is **materially more complete than the repository documentation states**, but it is **not production-ready** and it **cannot yet support a functional Android MVP without additional backend work**.

The current repository contains:

- 28 Lesan models and 28 registered domain modules.
- 59 hand-written act folders and 8 CRUD factory domains producing approximately 64 generated acts, for roughly **123 registered API acts**.
- Authentication with HS512 access JWT, bcrypt-hashed rotating refresh tokens, refresh-token reuse detection, password reset, and account deletion.
- Role gates plus database-derived ownership and reviewer-scope checks on user-owned records.
- Learning-content hierarchy, publishing/versioning primitives, deterministic Photo Lab scoring for eight lab types, practice submissions, AI review jobs, notes, skills, achievements, recommendations, notifications, analytics, audit logs, and offline sync endpoints.
- A MongoDB-backed job worker, cron schedules, local and S3 storage adapters, and a separate media server.

However, the repository also has **fundamental blockers**:

- The Docker build excludes the `http/` directory in both development and production, so the image cannot boot.
- The environment example cannot start the application because `MEDIA_SECRET` is empty and is required at import time.
- There is no privileged-role bootstrap: every registered user is a `Learner`, so no `Manager`/`Admin` can exist in a clean deployment.
- Content publishing can be bypassed by direct `add`; multiple `Published` versions can coexist; there is no archive act; learner reads can return multiple published versions.
- Offline sync filters `module` and `labScene` by a `status` field those models do not have, and its global cursor can permanently skip records.
- The local media URL is not reachable from Android/Docker clients because port 1406 is not published and the URL points at `localhost`.
- Essential Android-facing read APIs are missing: lesson-progress read/resume, photo library, skill catalog, AI conversation, Smart Camera guidance, and data export.

**Verdict:** credible **backend beta foundation**, not a shippable product. **No-go for production.** The next work should stabilize the runnable foundation, close content/sync integrity defects, and add the Android-critical API surface.

### 1.2 Status by major area

| Area | Status | Summary |
|---|---|---|
| Runtime, models, acts | B | 28 models, 28 modules, ~123 acts; check/lint/fmt pass |
| Authentication | B | Register/login/refresh/logout/reset implemented; no verification, rate limiting, or delivery |
| Authorization | B | Ownership and reviewer scope are real; scoped-role fields are unused; no role management |
| Learning content | C | CRUD/publish/version primitives; integrity, archive, and validation gaps |
| Lesson progress and resume | C | Writes only; no read act; resume resolver not wired |
| Photo Lab | B | Eight lab types and deterministic scoring; pure scorer tests pass; end-to-end untested |
| Smart Camera | D | No backend or client implementation |
| Practice and AI review | B | Submission, consent, queue, schema validation; mock fallback and EXIF gaps |
| Reviewer workflow | C | Assign/revoke/scoped reads; no human decision/comment/rubric |
| Notes | B | Ownership, soft delete, idempotency; no automated tests |
| Skills, achievements, recommendations | C | Engines and read acts; no seeding, lifecycle, or complete coverage |
| Notifications | C | Database records only; no push/email/SMS delivery |
| Analytics and audit | C | Ingest and raw reads; no canonical event emission or aggregate admin reads |
| Media and storage | B | Signed tokens, magic-byte validation, local/S3 adapters; library APIs and cleanup gaps |
| Offline sync | C | Push/pull exist; content sync and cursor defects |
| Android app | D | Not present |
| Web admin portal | D | Not present |
| Testing | C | 58 pure tests pass; integration is conditional; no E2E/load/security tests |
| Deployment | D/E | Docker and production packaging are broken; no observability, backups, or TLS |

### 1.3 What was verified in this session

All commands were run from `back/` unless noted. They were read-only.

| Check | Result |
|---|---|
| Deno version | `deno 2.9.8 (stable)` |
| `deno task check` | PASS (exit 0) |
| `deno task lint` | PASS, 299 files checked |
| `deno fmt --check` | PASS, 299 files checked |
| Pure unit tests (10 files) | `58 passed | 0 failed` in 470 ms |
| Git working tree | Clean; branch `main`; HEAD `5edf1d3`; 7 commits |

Not run, deliberately:

- `deno task test` in full. The suite includes a Mongo-backed integration test that creates and removes a temporary database. Running it would violate the read-only database restriction.
- Application startup and live HTTP probes. Startup calls `createIndexes()` and would mutate the database.
- Any command that reads `.env.backend` or prints environment values.

---

## 2. Current Project Status

### 2.1 What exists

| Layer | Implementation |
|---|---|
| HTTP/API | Lesan single-endpoint API with generated declarations and playground |
| Domain modules | 28 modules registered in `back/src/mod.ts` |
| Models | 28 Lesan models registered in `back/mod.ts` |
| Acts | 59 hand-written act folders + 8 CRUD domains |
| Persistence | MongoDB, startup index bootstrap |
| Jobs | MongoDB-backed queue, worker loop, cron schedules |
| Media | Local and S3 adapters, separate HTTP media server |
| AI | Provider adapter interface, OpenAI-compatible provider, deterministic mock, schema validation, job pipeline |
| Tests | 11 test files; 58 pure tests currently pass |
| CI | GitHub Actions: check, lint, fmt, test |
| Client applications | None (`web/` and `mobile/` do not exist) |

### 2.2 What does not exist

- Android application.
- Web admin portal.
- Smart Camera guidance engine.
- AI conversation/teacher chat.
- Email/SMS/push delivery.
- Role bootstrap or role management acts.
- Data export.
- Photo-library APIs.
- Content archive/restore.
- Human reviewer decision/comment model.
- Production deployment manifests, TLS, observability, backups, or migrations.
- End-to-end or load tests.

### 2.3 Reconciliation with the prior audit

The prior audit (`CAMAI_COMPLETE_PROJECT_AUDIT.md`) was written against `3b4b352` and reported a large uncommitted working tree. That is no longer the case:

- The working tree is clean at `5edf1d3`.
- The previously uncommitted domain implementation is now committed.
- The prior secret-fallback findings (S-01 and S-02) are closed: `back/utils/tokens.ts:8-13` and `back/utils/signedUrl.ts:5-9` now throw when the relevant secret is missing or shorter than 32 bytes.
- The prior "untracked CI" concern is resolved; `.github/workflows/backend.yml` is tracked.

Several prior findings remain valid, notably content versioning, sync correctness, job reclamation, AI mock fallback, missing delivery channels, and deployment packaging. They are re-evaluated independently below and are not copied blindly.

### 2.4 Documentation drift

`README.md` still describes the repository as a scaffold and says learning, Photo Lab, practice, AI, progress, and sync "come next". That is inaccurate at `5edf1d3`. `AGENTS.md` has the same stale "Current Status" section. This is a P3 documentation issue, but it will mislead new contributors and should be corrected.

---

## 3. System Architecture Assessment

### 3.1 Runtime topology

```text
Android / Web Admin / Playground
              |
              | HTTPS (planned)
              v
     Deno + Lesan API :1405
       - setTokens -> setUser -> grantAccess -> act
       - domain logic in utils/
       - MongoDB ODM
              |
      +-------+-------------------+
      |                           |
      v                           v
  MongoDB :27017          Media server :1406 (local driver only)
  - domain data            - PUT /upload/:id?token=
  - job queue              - GET /files/:id?token=
  - analytics              - HMAC token verification
  - audit
              |
              v
      Local uploads/ or S3-compatible storage
```

The job worker and cron schedules run in the same process as the API. There is no separate worker deployment, no queue broker, and no distributed lock beyond MongoDB document locking.

### 3.2 Startup sequence

Source: `back/mod.ts`.

1. Read `MONGO_URI`, `MONGO_DB`, `APP_PORT`, and `ENV` with defaults.
2. Create the Lesan app and connect to MongoDB.
3. Bind 28 models.
4. Register all domain acts through `functionsSetup()`.
5. `await createIndexes()` — index creation is a startup side effect.
6. Start the job worker.
7. Start cron schedules.
8. Start the media server when `STORAGE_DRIVER=local`.
9. Configure CORS from `CORS_ORIGINS` (default `http://localhost:3000`).
10. Start the HTTP server with `typeGeneration: true` and playground enabled only in development.

**Assessment:** straightforward and easy to run manually. The startup side effects are a production risk: index creation is not versioned, there is no migration framework, and a failure in `createIndexes()` prevents the API from starting.

### 3.3 Layering

| Layer | Location | Responsibility |
|---|---|---|
| Bootstrap | `back/mod.ts` | App, DB, models, worker, schedules, media server |
| Domain registration | `back/src/mod.ts` | Registers 28 domain setups |
| Acts | `back/src/<domain>/<act>/` | Validator, function, registration |
| Domain logic | `back/utils/` | Auth, content, media, scoring, skills, notes, jobs, sync |
| CRUD factory | `back/utils/crud.ts` | Generates get/gets/add/update/updateRelations/remove/count/publish/newVersion |
| Jobs | `back/jobs/` | Worker, handlers, schedules |
| Media HTTP | `back/http/mediaServer.ts` | Signed upload/download server |
| Storage | `back/utils/storage/` | Local and S3 adapters |

This is a clean separation for a Lesan application. Acts are thin; most business logic is in `utils/`, which is the project convention.

### 3.4 Request pipeline

Every authenticated act uses some subset of:

```text
setRequestId (only user/session/file acts)
  -> setTokens (Bearer JWT or token header)
  -> setUser (reload user from DB, reject non-active)
  -> grantAccess (role gate; ghost bypass)
  -> act function (getAuth -> object ownership/scope checks)
```

Strengths:

- `setUser` reloads the account on every request, so status changes take effect immediately.
- `activeRoleId` must match a role on the account.
- Object ownership is checked in custom reads, not only in act registration.
- Reviewer access is derived from active `reviewAssignment` rows.
- Media access is checked again at signed-URL issue time.

Weaknesses:

- There is no global error handler; `AppError.status` is not mapped to HTTP responses.
- There is no rate limiter, lockout, or abuse control.
- Request IDs are only set for user/session/file acts, and no structured logging consumes them.
- There is no request-size limit at the application level.
- There is no health endpoint.

### 3.5 Architectural strengths

- Consistent authentication and role enforcement.
- Idempotency via `operationId` on notes, lab attempts/events, submissions, analytics, and sync.
- Deterministic scoring isolated in a pure module with tests.
- AI output schema validation and truthfulness sanitization.
- Sensitive user-field projection allowlist and recursive response sanitization.
- Signed media tokens bound to file ID, action, and expiry.
- Storage adapters isolate local and S3 behavior.

### 3.6 Architectural risks

- Single-process worker and API: a crash interrupts jobs; no graceful shutdown.
- Startup index creation is not a migration system.
- No dead-letter inspection/repair API beyond job retry.
- No tenant or environment isolation.
- No canonical domain-event bus; analytics depends on clients.
- No feature flags; production behavior depends on environment variables only.
- No backup/restore or disaster-recovery design in the repository.

---

## 4. Backend Implementation Audit

### 4.1 Implementation pattern

Each act has a folder containing:

- `mod.ts` — `coreApp.acts.setAct` with `preAct` and validator.
- `<act>.fn.ts` — function.
- `<act>.val.ts` — Lesan validator.

This matches the project convention in `back/AGENTS.md`. The CRUD factory centralizes standard acts and role gates. Domain logic is in `utils/`.

### 4.2 Domain map

| Domain | Kind | Acts |
|---|---|---|
| user | hand-written | register, login, forgotPassword, resetPassword, getMe, updateMe, updateSettings, deleteMe, gets, get, setStatus, dashboardStatistic |
| session | hand-written | refresh, logout |
| file | hand-written | requestUpload, completeUpload, getSignedUrl, getReviewMediaUrl |
| note | hand-written | add, gets, update, remove |
| lessonProgress | hand-written | start, update, complete |
| labAttempt | hand-written | add, complete, get, gets |
| labEvent | hand-written | addBatch |
| labResult | hand-written | gets |
| practiceAssignment | hand-written | createFromLesson, get, gets |
| practiceSubmission | hand-written | submit, get, gets |
| reviewAssignment | hand-written | assign, revoke, gets |
| aiReview | hand-written | gets, getForAssignment, retry |
| skillProgress | hand-written | get, gets, getOverview, getHistory |
| recommendation | hand-written | getNext |
| userAchievement | hand-written | gets |
| notification | hand-written | gets, markRead, markAllRead |
| sync | hand-written | push, pull |
| analyticsEvent | hand-written | add, gets |
| auditLog | hand-written | gets |
| job | hand-written | gets, retry |
| learningPath | CRUD | get, gets, add, update, remove, count, publish, newVersion |
| course | CRUD | get, gets, add, update, updateRelations, remove, count, publish, newVersion |
| module | CRUD | get, gets, add, update, updateRelations, remove, count |
| lesson | CRUD | get, gets, add, update, updateRelations, remove, count, publish, newVersion |
| labScene | CRUD | get, gets, add, update, updateRelations, remove, count |
| lab | CRUD | get, gets, add, update, updateRelations, remove, count, publish, newVersion |
| labChallenge | CRUD | get, gets, add, update, updateRelations, remove, count, publish, newVersion |
| achievement | CRUD | get, gets, add, update, remove, count |

### 4.3 Code quality

| Check | Result |
|---|---|
| TypeScript strict mode | Enabled in `back/deno.json` |
| `deno check mod.ts` | PASS |
| `deno lint` | PASS, 299 files |
| `deno fmt --check` | PASS, 299 files |
| Non-trivial logic tests | 58 pure tests pass |
| External dependency pinning | JSR ranges and a pinned `djwt` URL; `deno.lock` exists but is excluded from Docker context |

No `TODO`/`FIXME` markers were found, which suggests the code was written as an intended implementation rather than a skeleton. That does not remove the behavioral gaps documented below.

### 4.4 Error handling

`back/utils/throwError.ts` defines `AppError` with `code`, `status`, and `retryable`. The status map is sensible.

However, `back/mod.ts` registers no error handler. Prior live probing (historical, not re-run here) observed Lesan returning HTTP 501 for validator failures rather than the documented `{code,message,requestId,retryable}` envelope. Treat the documented envelope as **not implemented at the HTTP boundary**.

### 4.5 Logging and observability

- `back/utils/requestId.ts` exists and is wired into user, session, and file acts only.
- No domain act logs request IDs.
- The worker logs a single error line.
- The media server logs its listening address.
- There are no structured logs, metrics, traces, or health checks.

### 4.6 Background jobs

The job model and worker are real:

- `queue`, `payload`, `status`, `attempts`, `maxAttempts`, `runAt`, `lockedUntil`, `lastError`, `idempotencyKey`.
- Worker interval: 5 seconds; up to 5 jobs per tick.
- `lockNextJob` atomically moves a queued due job to running and increments attempts.
- Failures are retried with exponential backoff and become dead after `maxAttempts`.
- Handlers: AI review, notification creation, notification dispatch, account deletion, cleanup, analytics rollup.
- Schedules: daily cleanup, hourly analytics rollup, 10-minute notification dispatch, daily account deletion.

Known reliability gaps are documented in P1-05 and P2-04.

---

## 5. Database and Data Model Assessment

### 5.1 Model inventory (28)

| Group | Models |
|---|---|
| Identity | `user`, `session`, `file` |
| Learning | `learningPath`, `course`, `module`, `lesson`, `lessonProgress`, `labScene`, `lab`, `labChallenge`, `labAttempt`, `labEvent`, `labResult` |
| Practice/AI | `practiceAssignment`, `practiceSubmission`, `reviewAssignment`, `aiReview` |
| Personalization | `skill`, `skillProgress`, `recommendation`, `achievement`, `userAchievement`, `note` |
| Platform | `notification`, `analyticsEvent`, `auditLog`, `job` |

### 5.2 Relationship and ownership map

```text
User 1---* Session
User 1---* File
User 1---* Note
User 1---* LessonProgress
User 1---* LabAttempt
User 1---* PracticeAssignment
User 1---* AiReview
User 1---* SkillProgress
User 1---* Recommendation
User 1---* UserAchievement
User 1---* Notification

LearningPath 1---* Course 1---* Module 1---* Lesson 1---* Lab 1---* LabChallenge
LabScene 1---* Lab
LabAttempt 1---* LabEvent
LabAttempt 1---* LabResult
PracticeAssignment 1---* PracticeSubmission 1---* AiReview
PracticeAssignment 1---* ReviewAssignment *---1 User (reviewer)
Lesson 1---* PracticeAssignment
Skill 1---* SkillProgress
Achievement 1---* UserAchievement
```

Relations are one-directional and defined on the owning child, matching the project convention. Ownership is embedded as a `user._id` relation and enforced in queries.

### 5.3 Indexes

`createIndexes()` in `back/models/indexes.ts` runs on startup and covers the main paths:

- Unique: user email; skill key; achievement key; job idempotency key; `(user,lesson)` progress; `(user,operationId)` lab attempt; `(attempt,operationId)` lab event; `(assignment,operationId)` submission; `(user,operationId)` note; `(user,skill)` skill progress; `(user,achievement)` award; `(user,dedupeKey)` notification.
- Partial unique: active `(assignment,reviewer)` review assignment; notification dedupe when the field is a string; analytics `operationId` sparse.
- TTL: sessions on `expiresAt`; analytics events after 90 days.
- Query indexes: content status/createdAt, content key/version, relation IDs, user/status, user/updatedAt.

### 5.4 Database findings

| ID | Severity | Finding | Evidence |
|---|---|---|---|
| DB-01 | P0 | Content version uniqueness and "one Published per key" are not enforced. `(key, version)` is a non-unique index. Multiple published versions can coexist. | `back/models/indexes.ts:29-31`, `back/utils/crud.ts:538-596` |
| DB-02 | P1 | `module` and `labScene` have no `status` or `version` fields, yet sync filters them by `status: "Published"`. | `back/models/module.ts`, `back/models/labScene.ts`, `back/utils/sync.ts:245`, `:391`, `:422` |
| DB-03 | P2 | `labResult` has no unique constraint per attempt; concurrent completion can duplicate results. | `back/models/labResult.ts`, `back/models/indexes.ts:62` |
| DB-04 | P2 | No unique scoped-role constraint; `roleId` is generated randomly per role and duplicates are possible. | `back/models/user.ts:28-37`, `back/src/user/register/register.fn.ts:28` |
| DB-05 | P2 | `syncOperation` and `analyticsDaily` have no retention policy. | `back/models/indexes.ts:140-149` |
| DB-06 | P3 | `labEvent.eventType` and `payload` are untyped strings/objects; no taxonomy enforcement. | `back/models/labEvent.ts` |
| DB-07 | P2 | `createIndexes()` is the only schema management; no migration or seed scripts exist. | `back/mod.ts:83`, empty `back/scripts/migrations/` |
| DB-08 | P2 | Email uniqueness is case-sensitive; `user@example.com` and `User@Example.com` can be separate accounts. | `back/models/user.ts:8-13`, `back/src/user/register/register.fn.ts:13-18` |

---

## 6. API Inventory and Contract Assessment

### 6.1 Counts

| Metric | Count |
|---|---|
| Lesan models | 28 |
| Registered domain modules | 28 |
| Hand-written act folders | 59 |
| CRUD factory domains | 8 |
| Generated CRUD acts | ~64 |
| Approximate total acts | ~123 |

### 6.2 Protocol

- Single API endpoint: `POST /lesan` (Lesan default).
- Request body: `{ model, act, details: { set, get } }`.
- Authentication: Bearer access JWT in `Authorization`, or `token` header.
- Every authenticated act requires `activeRoleId` in `set`, matching a role on the account.
- Projection: client-controlled via `get`, validated by `selectStruct`; user projections are additionally sanitized.
- Errors: thrown as `CODE: message`.
- Idempotency: `operationId` on supported writes.

### 6.3 Missing act families

- `file.gets` (photo library list/search), file delete/restore.
- `lessonProgress.gets` / resume read.
- `skill` catalog read.
- Role/permission management.
- Data export.
- Content archive/restore.
- Admin user session management.
- Admin aggregate analytics/top-content/weak-skill reads.
- Reviewer decision/comment/rubric.
- Notification creation/admin dispatch.
- Email verification.
- Account deletion cancel.
- AI conversation.
- Smart Camera guidance.
- Recommendation dismiss/complete.

### 6.4 Contract issues

| ID | Severity | Finding |
|---|---|---|
| API-01 | P2 | Documented error envelope is not mapped at the HTTP layer; Lesan's default error shape leaks through. |
| API-02 | P2 | Pagination is inconsistent: some acts use `cursor` as `_id < cursor`, others use `page`/`limit`; sort semantics differ. |
| API-03 | P2 | No OpenAPI/JSON Schema artifact for Android; clients must consume Lesan declarations or hand-write a client. |
| API-04 | P3 | `get` projections are powerful and client-controlled; while user fields are sanitized, other models rely on model-level `excludes`. |
| API-05 | P2 | No API versioning or deprecation strategy. |

---

## 7. Authentication and Security Audit

### 7.1 Authentication flow

```text
POST user.register
  -> validate displayName/email/password
  -> reject duplicate email
  -> bcrypt hash
  -> insert user with Learner role
  -> return sanitized user (no tokens)

POST user.login
  -> find by email
  -> bcrypt compare
  -> reject non-active status
  -> create Session with bcrypt-hashed refresh secret, 30-day expiry
  -> return HS512 access JWT + refresh token "sessionId.secret" + user

POST session.refresh
  -> parse sessionId.secret
  -> load session
  -> if revoked: revoke all active sessions for the owner (reuse detection)
  -> verify expiry and bcrypt secret
  -> reject non-active user
  -> revoke current session
  -> issue new session and tokens

POST session.logout
  -> require access token and activeRoleId
  -> verify refresh token belongs to the access-token user
  -> revoke session
```

Positive controls verified by inspection:

- Access tokens are HS512 and expire (default 900 seconds).
- Refresh secrets are random and bcrypt-hashed at rest.
- Refresh rotation revokes the old session.
- Reuse of a revoked refresh token revokes all active sessions for that user.
- `setUser` reloads the user and rejects non-active accounts.
- Sensitive user fields are excluded by the model and sanitized in responses.
- Media tokens are HMAC-SHA256 and bound to file ID, action, and expiry.
- `TOKEN_KEY` and `MEDIA_SECRET` must be at least 32 bytes; missing values fail startup.

### 7.2 Authorization model

- `grantAccess` enforces role allowlists.
- `existingRole` must match `activeRoleId`.
- Custom acts add object ownership checks.
- Reviewers need an active `reviewAssignment` for the assignment/submission/file.
- Managers/Admins have broad staff access.
- ContentEditor can write/publish content but not remove it.
- Learners are restricted to published content for `learningPath`, `course`, `lesson`, `lab`, and `labChallenge`.

### 7.3 Security findings (summary)

Detailed issue blocks are in Section 16. The most important are:

- P0-02: insecure/default startup configuration.
- P0-03: no privileged-role bootstrap.
- P1-01: no rate limiting or lockout.
- P1-02: password reset has no delivery channel and can expose the token when `ENV` is not `production`.
- P1-09: scoped roles are not enforced.
- P1-13: case-sensitive email identity.
- P2-06: account deletion is soft and incomplete.
- P2-07: reset-token fields remain in the request context.
- P2-14: no last-admin protection, no email verification.
- P3-01: JWT lacks `iat`, `iss`, `aud`, and `jti`.

### 7.4 Authorization matrix (actual behavior)

| Capability | Learner | Reviewer | ContentEditor | Manager | Admin |
|---|---|---|---|---|---|
| Own profile/progress/notes/labs/practice | Yes | Yes | Yes | Yes | Yes |
| Read published content | Yes | Yes | Yes | Yes | Yes |
| Read drafts | No | No | Yes | Yes | Yes |
| Create/update content | No | No | Yes | Yes | Yes |
| Publish content | No | No | Yes | Yes | Yes |
| Remove content | No | No | No | Yes | Yes |
| Review assigned submissions | No | Yes (scoped) | No | Yes | Yes |
| Admin dashboard/audit/jobs/users | No | No | No | Yes | Yes |
| Manage roles | No | No | No | No | No (no act) |
| Change user status | No | No | No | Yes | Yes |

### 7.5 Privacy

Implemented:

- Photos are private and served through short-lived signed URLs.
- AI submission requires `settings.privacy.aiProcessingConsent === true`.
- Analytics ingestion returns success without storing when `analyticsConsent === false`.
- Account deletion revokes sessions and soft-deletes notes/files.
- Sensitive fields are excluded/sanitized.

Gaps:

- No data export.
- Consent is not re-checked at AI processing or retry time.
- Account deletion does not purge submissions, AI reviews, skill/analytics history, or audit metadata.
- Analytics redaction is a shallow key blocklist.
- EXIF GPS is not parsed (good for privacy) but no explicit policy or stripping guarantee is documented.

---

## 8. Photography and Learning Features

### 8.1 Learning content lifecycle

```text
Draft --update--> Draft
Draft --publish--> Published
Published --newVersion--> Draft copy (version + 1)
Published --remove--> blocked (must archive)
```

Implemented:

- CRUD for learningPath, course, module, lesson, labScene, lab, labChallenge.
- Publish and newVersion for learningPath, course, lesson, lab, labChallenge.
- Immutability guard on update/updateRelations for published content.
- Published-only reads for learners on learningPath, course, lesson, lab, labChallenge.
- Audit records for content mutations.

Gaps:

- `add` accepts `status`, `version`, and `publishedAt`; a ContentEditor can create a `Published` document directly, bypassing `publish` and its audit.
- Publishing a new version does not archive or supersede the old published version.
- No archive act exists, even though remove tells operators to archive.
- Learner `gets` returns every `Published` version, not the latest.
- `validatePublish` exists in the factory but no domain configures it.
- No parent/child publish validation (lesson->module, lab->lesson/scene, challenge->lab).
- Relations are converted to ObjectIds without existence checks.
- Module and labScene are not publishable and have no status.
- Audit is written after the mutation; a failed audit leaves the mutation committed.

### 8.2 Lesson progress and resume

Implemented:

- `start`, `update`, `complete` write acts.
- `currentBlock`, `status`, `lastOpenedAt`, `completedAt`.
- `publishedLesson` ensures the lesson is published.
- `currentBlock` is clamped to the lesson block count.

Gaps:

- No `lessonProgress.get` or `gets`; Android cannot read progress or resume.
- No completed-block IDs; only a single numeric `currentBlock`.
- `resolveResume` is implemented and tested but never imported by production code.
- No progress event or analytics emission.

### 8.3 Notes

Implemented:

- Add/update/remove/gets.
- Ownership checks.
- Soft delete.
- Idempotency by `operationId`.
- Target validation for lesson, lab, practice, photo, and general notes.
- Body length 1..10000.

Gaps:

- No automated tests for notes.
- No conflict/version precondition.
- Sync note updates bypass act validators.

### 8.4 Photo Lab

Implemented:

- Eight lab types: shutter, aperture, ISO, depth of field, focal length, camera distance, exposure triangle, free experiment.
- Deterministic metrics and scoring in `back/utils/labScoring.ts`.
- Lab attempts with idempotency.
- Lab events with idempotency.
- Lab results persisted.
- Challenge validation ensures the challenge belongs to the lab.
- Skill evidence and achievement evaluation on completion.

Verified: 12 pure scoring tests pass.

Gaps:

- No end-to-end test of create -> event batch -> complete -> result.
- `labResult` can duplicate under concurrent completion.
- No server-side lab rendering or Smart Camera guidance.
- `labEvidence` passed to AI is always `{}`.
- Challenge pass conditions are not validated at publish time.

### 8.5 Practice and reviewer workflow

Implemented:

- Assignment creation from a published lesson.
- Submission with ownership, media ownership, upload readiness, consent, quota check, and idempotency.
- AI review queued.
- Reviewer assignment/revoke and scoped reads.
- Review media URL for assigned reviewers.

Gaps:

- No human reviewer decision, comment, rubric, or approval act.
- Assignment creation accepts client-provided title/objective/constraints.
- EXIF is client-supplied and not reconciled with server-detected metadata.
- No practice history aggregation beyond list endpoints.

### 8.6 Skills, achievements, recommendations

Implemented:

- Skill catalog constants and skill-key mapping.
- Weighted, recency-adjusted mastery engine with five states.
- Evidence capped at 50 entries.
- Achievement evaluation from definitions.
- Recommendation engine with priority rules and explanations.
- `getNext` persists/shows a recommendation.

Gaps:

- No skill catalog read act.
- No achievement seed/migration; clean databases have no definitions.
- Achievement evaluation is triggered only after lab completion and AI success, not after lessons or practice alone.
- No streak implementation.
- Recommendation inputs are a subset of the specification; no prediction-accuracy input.
- No dismiss/complete lifecycle acts.
- `getHistory` exists for skills, but no unified learning history.

### 8.7 Feature status table

| Feature | Status | Notes |
|---|---|---|
| Curriculum hierarchy | B | CRUD works; module lifecycle incomplete |
| Publishing/versioning | C | Integrity gaps |
| Content validation | D | No validator configured |
| Lesson progress writes | B | Start/update/complete |
| Lesson progress reads/resume | D | No read act; resolver unused |
| Notes | B | Implemented; untested |
| Photo Lab scoring | A (pure logic) | 12 tests pass |
| Photo Lab end-to-end | B | No integration test |
| Smart Camera | D | Absent |
| Practice assignments | B | Implemented |
| Practice submissions | B | Consent/idempotency present |
| EXIF pipeline | C | Incomplete extraction |
| Reviewer workflow | C | No decision/comment |
| Skills | B | Engine and reads |
| Achievements | C | No seed; partial triggers |
| Recommendations | B | Engine and getNext |
| Streak | D | Absent |
| Learning history | C | Partial |
| Data export | D | Absent |

---

## 9. AI Teacher Assessment

### 9.1 Pipeline

```text
practiceSubmission.submit
  -> check aiProcessingConsent
  -> check daily quota
  -> insert practiceSubmission
  -> insert aiReview(status=queued)
  -> enqueue job aiReview:{reviewId}

worker
  -> handleAiReview sets status=running
  -> processAiReview loads submission, assignment, media
  -> build signed download URL
  -> build AiReviewInput
  -> runAiReview (provider loop, schema validation, sanitization)
  -> persist result, status=valid
  -> mark submission/assignment reviewed
  -> apply skill evidence
  -> evaluate achievements
  -> create aiReviewReady notification
```

### 9.2 Providers and configuration

- `configuredProviders()` supports provider A and B, each requiring KEY, URL, and MODEL.
- It appends the deterministic mock when `AI_MOCK_FALLBACK !== "false"` **or** when no real providers are configured.
- The default is therefore mock-enabled.
- `.env.backend.example` exposes `AI_PROVIDER_A_KEY` and `AI_PROVIDER_B_KEY` but not `AI_PROVIDER_A_URL`, `AI_PROVIDER_A_MODEL`, or the B equivalents. A clean setup cannot configure a real provider from the example.

### 9.3 Schema and truthfulness

- `validateAiOutput` requires an object with non-empty `summary`, confidence in 0..1, and `nextExercise`.
- Arrays default to empty if absent.
- `sanitizeAiOutput` removes fabricated camera-setting claims when no EXIF is supplied.
- The prompt explicitly forbids inventing EXIF.

### 9.4 Findings

| ID | Severity | Finding |
|---|---|---|
| AI-01 | P1 | Mock fallback is enabled by default. A production deployment without provider keys returns deterministic mock reviews as if they were AI reviews. |
| AI-02 | P1 | Real-provider configuration is incomplete in the example environment; URL and MODEL are required by code but absent from the example. |
| AI-03 | P1 | EXIF extraction only returns `capturedAt`; aperture, shutter, ISO, and focal length are never parsed from JPEG EXIF. The worker therefore cannot build real technical analysis. |
| AI-04 | P1 | `imageReference` is a signed local URL when `STORAGE_DRIVER=local`; external AI providers cannot reach `localhost:1406`. |
| AI-05 | P2 | Consent is checked only at submit time, not when the worker processes or retries the review. |
| AI-06 | P2 | Quota counts queued/failed reviews, and retry paths bypass or re-consume quota unpredictably. |
| AI-07 | P2 | `labEvidence` is always `{}`; lab context is not passed to the AI teacher. |
| AI-08 | P2 | No AI conversation/teacher chat acts exist. |
| AI-09 | P3 | `sanitizeAiOutput` uses a global regex with `.test` then `.replace`, so `lastIndex` state can make sanitization inconsistent. |
| AI-10 | P2 | No provider-level cost/token accounting, no per-provider health metrics, no prompt/version registry beyond constants. |

### 9.5 AI feature status

| Feature | Status |
|---|---|
| Structured AI review | B |
| Provider adapter architecture | A |
| Real provider integration | E (blocked by configuration) |
| Mock provider | A (deterministic) |
| Quota | B |
| Consent enforcement | C |
| Truthfulness guard | B |
| AI conversation | D |
| Lab-aware AI context | C |
| AI review observability | C |

---

## 10. Media and Storage Assessment

### 10.1 Flow

```text
requestUpload
  -> validate declared size/name
  -> create file(status=pending) owned by caller
  -> storage.requestUpload returns signed URL

client PUT
  -> local media server verifies upload token
  -> writes bytes
  -> client calls completeUpload

completeUpload
  -> ownership check
  -> read object
  -> size check
  -> magic-byte detection
  -> declared MIME verification
  -> file(status=uploaded) with safe metadata

getSignedUrl / getReviewMediaUrl
  -> ownership or staff/reviewer check
  -> storage.requestDownload returns signed URL
```

### 10.2 Protections implemented

- 25 MB limit enforced on declared size, upload body, and final object.
- Magic-byte detection for JPEG, PNG, WebP, GIF, PDF, and MP4.
- Declared MIME must match detected MIME.
- Local adapter rejects path separators and `..`.
- Upload/download tokens are HMAC-SHA256, bound to file ID, action, and expiry.
- Media HTTP server uses PUT only for upload, GET/HEAD for download, `private, no-store`, and `nosniff`.
- `storageKey` is excluded from model output and user relation projections.
- Reviewers can access media only through an active review assignment.

### 10.3 Findings

| ID | Severity | Finding |
|---|---|---|
| MED-01 | P1 | Local media is unreachable in Docker: compose publishes only 1405, not 1406; `MEDIA_PUBLIC_URL` defaults to `localhost:1406`. |
| MED-02 | P1 | No photo-library API: no `file.gets`, search, delete, restore, or bulk management. |
| MED-03 | P1 | No pending-upload cleanup; `status=pending` files can accumulate indefinitely. |
| MED-04 | P2 | S3 upload size is enforced only after the fact by `completeUpload`; the presigned PUT itself has no robust size constraint. |
| MED-05 | P2 | The media server buffers the entire request body in memory up to 25 MB. |
| MED-06 | P2 | Upload/download tokens are replayable until expiry; no nonce or single-use enforcement. |
| MED-07 | P2 | EXIF extraction is incomplete (see AI-03); only capturedAt is retained. |
| MED-08 | P3 | No `content-disposition` header; inline PDF rendering depends on the client. |
| MED-09 | P2 | Deleted-file object cleanup happens only after 30 days and depends on the cleanup job succeeding. |
| MED-10 | P2 | Local storage is not suitable for multi-instance deployment; S3 is the only viable production driver, but it is not covered by tests. |

### 10.4 Media feature status

| Feature | Status |
|---|---|
| Two-step upload | B |
| Magic-byte validation | A (pure tests) |
| Local storage | B |
| S3 storage | B/E (requires configuration; untested) |
| Signed URLs | A (pure tests) |
| Media HTTP server | B |
| Photo library | D |
| Pending-upload cleanup | D |
| EXIF extraction | C |
| Media moderation | D |

---

## 11. Offline and Synchronization Assessment

### 11.1 Implemented

- `sync.push` accepts up to 50 operations per request at runtime.
- Operations are deduplicated by `(userId, operationId)` in `syncOperation`.
- Supported operations: note create/update/remove; lessonProgress start/update/complete; labAttempt create/complete; labEvent addBatch.
- `sync.pull` returns owned notes, progress, attempts, results, assignments, submissions, AI reviews, notifications, recommendations, achievements, and published content.
- A cursor is returned for incremental pulls.

### 11.2 Findings

| ID | Severity | Finding | Evidence |
|---|---|---|---|
| SY-01 | P0 | `module` and `labScene` are queried with `status: "Published"`, but those models have no `status` field. Sync therefore returns empty arrays for the hierarchy levels needed to reconstruct courses offline. | `back/utils/sync.ts:245`, `:391`, `:422`; `back/models/module.ts`; `back/models/labScene.ts` |
| SY-02 | P0 | One global cursor is computed from per-collection results that are each limited independently. If any collection has more than `take` rows, older rows can be permanently skipped. | `back/utils/sync.ts:462-482` |
| SY-03 | P1 | Two different `take` limits are used: page limit up to 500, but final slice may be 200. Inconsistent. | `back/utils/sync.ts` |
| SY-04 | P2 | `sync.push` bypasses act validators; note body length, lab event batch size, and payload shapes are less constrained than the normal acts. | `back/src/sync/push/push.fn.ts`, `back/utils/sync.ts` |
| SY-05 | P2 | No conflict detection or version precondition; last write wins silently. | `back/utils/sync.ts` |
| SY-06 | P2 | `syncOperation` has no TTL or cleanup. | `back/models/indexes.ts:140-144` |
| SY-07 | P2 | `pull` can return many collections times up to the limit with no aggregate response-size bound. | `back/utils/sync.ts` |
| SY-08 | P2 | No offline content manifest or download registry; Android must infer offline availability from pull results. | API inventory |
| SY-09 | P2 | No push notification for sync completion or review readiness beyond an in-app record. | notification implementation |

**Verdict:** sync is a real implementation but is **not correct enough for Android offline-first use**. Modules and lab scenes cannot be reconstructed, and the cursor can lose data.

---

## 12. Android Application Readiness

### 12.1 What Android needs from the backend

| Need | Current state | Status |
|---|---|---|
| Register/login/refresh/logout | Present | B |
| Active-role selection | Required `activeRoleId`; roles returned at login | B |
| Password reset | No email delivery | E |
| Profile/settings | Present | B |
| Learning hierarchy | CRUD reads; module lifecycle inconsistent | B |
| Lesson progress read/resume | Missing read act; resume resolver unused | D |
| Notes | Present | B |
| Photo Lab attempts/events/results | Present | B |
| Deterministic scoring | Present | A (logic) |
| Practice submission | Present | B |
| AI review result read | Present via `aiReview.getForAssignment` and `gets` (staff/reviewer) | C |
| Recommendation | Present | B |
| Skills | Read acts present; no catalog | C |
| Achievements | Read awards; no definitions seed | C |
| Notifications | In-app reads; no push delivery | C |
| Photo library | Missing | D |
| Media upload/download | Present but local URL unreachable in Docker | C |
| Offline sync | Present but content/cursor defects | C |
| Smart Camera guidance | Missing | D |
| AI conversation | Missing | D |
| Data export | Missing | D |

### 12.2 Android blockers

1. **No resume read API.** The client cannot fetch saved progress or completed blocks.
2. **No photo-library API.** The client cannot list, search, or manage its photos.
3. **No skill catalog / achievement definitions API.** The client cannot render complete progress screens.
4. **Sync cannot reconstruct modules and lab scenes.**
5. **Local media URLs are not reachable from the Android emulator/device in the documented Docker setup.**
6. **Error contract is not stable.** The client cannot rely on the documented envelope.
7. **No push notifications.** The client must poll.
8. **No OpenAPI/typed client artifact.** The client must integrate with Lesan's protocol or generated declarations.
9. **No guest/offline account mode.**
10. **No AI conversation or Smart Camera endpoints.**

### 12.3 Android readiness verdict

**Not ready for a first usable release.** The backend can support authentication, content browsing, labs, notes, and practice uploads in a controlled environment, but it cannot support the full learning loop, offline use, photo library, or Smart Camera.

---

## 13. Web Administration Panel Readiness

### 13.1 Implemented admin APIs

- Dashboard statistics (`user.dashboardStatistic`).
- User list/detail/status (`user.gets`, `user.get`, `user.setStatus`).
- Content CRUD, publish, newVersion for supported content domains.
- Review assignment/revoke/list.
- AI review list/retry.
- Audit log list.
- Job list/retry.
- Analytics raw event list.
- Achievement definitions CRUD.

### 13.2 Missing admin capabilities

- Role/permission management.
- User session management.
- User progress/practice/review detail beyond specific list acts.
- Content archive/restore.
- Publish validation and content preview.
- Media moderation and photo library.
- Notification creation and delivery status.
- Aggregate analytics (daily rollup reads, weak skills, top content).
- Data export.
- Backup/restore operations.
- System health and queue metrics.

### 13.3 Web readiness verdict

**Not ready.** The API surface is a useful foundation for an admin panel, but the portal does not exist and the missing capabilities above are required for day-to-day operations.

---

## 14. Testing and Quality Assurance

### 14.1 Test inventory

| Test file | Tests | Scope |
|---|---|---|
| `utils/ai/schema.test.ts` | 6 | AI output validation |
| `utils/authzPolicy.test.ts` | 4 | Role/scope policy |
| `utils/content.test.ts` | 4 | Content state guards |
| `utils/labScoring.test.ts` | 12 | Deterministic lab scoring |
| `utils/media.test.ts` | 5 | Magic-byte detection |
| `utils/recommendationEngine.test.ts` | 5 | Recommendation priority |
| `utils/resumeResolver.test.ts` | 6 | Resume calculation |
| `utils/reviewAccess.test.ts` | 9 | Reviewer scope rules |
| `utils/signedUrl.test.ts` | 4 | Media token signing |
| `utils/tokens.test.ts` | 3 | Password reset token parsing |
| `src/user/userSensitiveFields.test.ts` | conditional | Mongo-backed sensitive-field integration |

### 14.2 Current verified results

```text
deno test --allow-env \
  utils/authzPolicy.test.ts utils/content.test.ts utils/labScoring.test.ts \
  utils/media.test.ts utils/recommendationEngine.test.ts utils/resumeResolver.test.ts \
  utils/reviewAccess.test.ts utils/signedUrl.test.ts utils/tokens.test.ts \
  utils/ai/schema.test.ts

ok | 58 passed | 0 failed (470ms)
```

`deno task check`, `deno task lint` (299 files), and `deno fmt --check` (299 files) all pass.

### 14.3 Not verified in this session

- The Mongo-backed integration test in `src/user/userSensitiveFields.test.ts` was not executed because it creates and deletes a temporary database.
- No live API request was made; starting the server would run `createIndexes()` and touch MongoDB.
- No Android, web admin, load, security, or penetration test exists.

### 14.4 Gaps

| ID | Severity | Gap |
|---|---|---|
| QA-01 | P1 | No integration test for the core learning loop (register -> lesson -> lab -> practice -> AI review). |
| QA-02 | P1 | No integration test for sync push/pull correctness or offline replay. |
| QA-03 | P1 | No tests for content publish/version integrity. |
| QA-04 | P1 | No tests for authorization across every custom act. |
| QA-05 | P2 | CI has no MongoDB service; the only integration test auto-skips when Mongo is absent. |
| QA-06 | P2 | CI does not run Docker build, security scan, dependency audit, or coverage. |
| QA-07 | P2 | No test for media upload/download through the HTTP server. |
| QA-08 | P2 | No test for AI job retry/failure/recovery. |
| QA-09 | P2 | No test for account deletion completeness. |
| QA-10 | P3 | No coverage report or minimum threshold. |

---

## 15. Deployment and Production Readiness

### 15.1 Docker and Compose

Source: `back/Dockerfile`, `back/.dockerignore`, `docker-compose.dev.yml`.

Findings:

- `back/.dockerignore:3` excludes `http/`.
- The development stage runs `COPY . .`, so `http/` is absent, then `deno cache mod.ts` fails because `mod.ts` imports `./http/mediaServer.ts`.
- The production stage copies only `deno.json`, `mod.ts`, `models/`, `src/`, `utils/`, and `jobs/`; `http/` is not copied. The production image also cannot start.
- Compose publishes `1405` only; `MEDIA_PORT=1406` is not published.
- Compose has no healthcheck and no `depends_on` readiness condition.
- The development bind mount persists `back/uploads`; production has no uploads volume.
- No non-root user, read-only filesystem, resource limits, or restart policy in the production stage.

### 15.2 Environment example

Source: `.env.backend.example`.

Findings:

- `MEDIA_SECRET=` is empty. `back/utils/signedUrl.ts` throws at import when the secret is missing or shorter than 32 bytes. A clean `cp .env.backend.example .env.backend` then `deno task dev` fails at startup.
- `TOKEN_KEY=replace-with-a-long-random-secret` is a public placeholder. It satisfies the 32-byte check but is not a secret.
- AI provider URL and MODEL variables are missing, so real AI cannot be configured from the example.
- `CORS_ORIGINS` and `AI_MOCK_FALLBACK` are not documented in the example.
- `STORAGE_DRIVER=local` and `MEDIA_PUBLIC_URL=http://localhost:1406` are development-only defaults.

### 15.3 Observability and operations

Missing:

- Health/readiness endpoints.
- Structured request logs with request IDs across all acts.
- Metrics (latency, error rate, queue depth, AI latency, media failures).
- Tracing.
- Alerting.
- Backup/restore procedure.
- Log retention policy.
- Graceful shutdown.
- Process supervision beyond Docker restart policy.

### 15.4 Production readiness verdict

**No-go.** The documented Docker path cannot build or boot. A production deployment requires, at minimum:

1. Fix Docker context and Dockerfile to include `http/`.
2. Provide a valid environment template and secret injection.
3. Add health checks and graceful shutdown.
4. Add observability and backups.
5. Publish media correctly or move media to S3.
6. Add rate limiting and security headers.
7. Add a privileged-role bootstrap.

---

## 16. Technical Risks and Outstanding Issues

This section is the authoritative issue register. Each issue includes severity, files, explanation, evidence, recommended solution, dependencies/risks, and a verification test.

### 16.1 P0 issues

#### P0-01 — Docker build omits `http/`, so the application cannot start

- **Severity:** P0
- **Files:** `back/.dockerignore:3`, `back/Dockerfile:5-22`, `back/mod.ts:20`
- **Explanation:** `mod.ts` imports `./http/mediaServer.ts`. The Docker context excludes `http/`, and the production stage does not copy it. Both development and production images fail at `deno cache mod.ts` or at runtime.
- **Evidence:** `.dockerignore` contains `http/`; production `COPY` lines list `models/`, `src/`, `utils/`, `jobs/` but not `http/`.
- **Recommended solution:** Remove `http/` from `.dockerignore`; add `COPY http/ ./http/` to the production stage; add a CI job that builds the image and runs `deno check` inside it.
- **Dependencies/risks:** None. This is a prerequisite for any Docker-based verification.
- **Verification test:** `docker build -f back/Dockerfile --target production back` succeeds; container starts and serves `/playground` in development.

#### P0-02 — Clean environment cannot start; example secrets are invalid or public

- **Severity:** P0
- **Files:** `.env.backend.example:7-13`, `back/utils/signedUrl.ts:3-9`, `back/utils/tokens.ts:6-13`
- **Explanation:** `MEDIA_SECRET` is empty in the example, but `signedUrl.ts` throws at module import when it is missing or short. `TOKEN_KEY` is a public placeholder that passes the length check. A fresh setup therefore either fails immediately or runs with a known signing key.
- **Evidence:** `MEDIA_SECRET=` in the example; `throw new Error("MEDIA_SECRET must be...")`; `throw new Error("TOKEN_KEY must be...")`; `TOKEN_KEY=replace-with-a-long-random-secret`.
- **Recommended solution:** Generate strong secrets in a bootstrap script or document `openssl rand -base64 48`; make the example fail fast with a clear message until replaced; add a startup config validator that rejects known placeholders in production.
- **Dependencies/risks:** P0-03 bootstrap can generate and persist secrets.
- **Verification test:** Copy the example, run the bootstrap, start the API; a second run with the placeholder must fail with a clear configuration error in production mode.

#### P0-03 — No privileged-role bootstrap or role management

- **Severity:** P0
- **Files:** `back/src/user/register/register.fn.ts:28`, `back/src/user/mod.ts`, `back/scripts/migrations/` (empty)
- **Explanation:** Registration always assigns `Learner`. Admin-only acts require `Manager` or `Admin`. A clean deployment has no way to create the first privileged account and no role-management act.
- **Evidence:** `roles: [{ roleId: crypto.randomUUID(), name: "Learner" as const }]`; no role acts in the inventory; migrations directory is empty.
- **Recommended solution:** Add a one-time bootstrap command/script that creates or promotes the first Manager using an out-of-band secret; add admin role-management acts with audit; enforce last-admin protection.
- **Dependencies/risks:** Needs P0-02 secret handling; role changes must be audited and tested.
- **Verification test:** Fresh database + bootstrap creates exactly one Manager; login as Manager can access `dashboardStatistic`; a second bootstrap is idempotent.

#### P0-04 — Content publishing and version integrity can be bypassed

- **Severity:** P0
- **Files:** `back/utils/crud.ts:282-306`, `:538-596`, `back/src/*/mod.ts`, `back/utils/content.ts`
- **Explanation:** `add` copies all non-timestamp fields, including `status`, `version`, and `publishedAt`, so a ContentEditor can create published content without the publish act. Publishing a new version does not archive the old one, learner `gets` returns all published versions, and there is no archive act. `validatePublish` is never configured.
- **Evidence:** `allowedFields = withoutTimestamps(config.pure)`; `doc[key] = raw[key]`; publish only sets status; no archive; `readMatch` filters `status=Published` without latest-version selection.
- **Recommended solution:** Strip privileged fields (`status`, `version`, `publishedAt`) from `add`; require `publish` for publication; archive the previous published version atomically on publish; add archive/restore acts; enforce a unique partial index for one published version per key; configure publish validation.
- **Dependencies/risks:** Data migration may be needed if duplicate published versions already exist. Publishing must be transactional or use a guarded update.
- **Verification test:** Attempt `add` with `status=Published` and expect rejection; publish version 2 and assert version 1 becomes Archived; learner `gets` returns exactly one version per key.

#### P0-05 — Offline content sync is broken for modules/lab scenes and can skip data

- **Severity:** P0
- **Files:** `back/utils/sync.ts:245`, `:284-439`, `:462-482`, `back/models/module.ts`, `back/models/labScene.ts`
- **Explanation:** `published()` adds `status: "Published"`, but `module` and `labScene` have no `status` field, so those collections return no rows. The global cursor is derived from each collection's independently limited results, so a collection with more rows than the limit can permanently skip older rows.
- **Evidence:** `published()` at line 245; module/labScene queries at 391 and 422; per-collection `.limit(take)`; cursor computed from fetched rows at 462-482.
- **Recommended solution:** Add status/version to module and labScene (or remove the status filter for them); implement per-collection cursors; enforce a stable sort and a single page size; add an offline manifest endpoint.
- **Dependencies/risks:** Content model migration; Android sync contract change; backward compatibility for existing clients.
- **Verification test:** Seed >limit modules and sync repeatedly; assert all modules arrive exactly once; assert a full hierarchy can be reconstructed offline.

#### P0-06 — Android-critical API surface is incomplete

- **Severity:** P0
- **Files:** act inventory; `back/src/lessonProgress`, `back/src/file`, `back/src/skillProgress`, `back/src/recommendation`
- **Explanation:** The backend lacks read APIs required for the Android learning loop: lesson progress/resume, photo library, skill catalog, AI conversation, Smart Camera guidance, and data export. Without these, a functional Android MVP cannot be built.
- **Evidence:** No `lessonProgress.get/gets`; no `file.gets`; no `skill` acts; no conversation or camera acts; no export act.
- **Recommended solution:** Add the missing acts with ownership/scope checks and pagination; define the Android contract in one document; add integration tests for each.
- **Dependencies/risks:** P0-05 sync correctness; P0-04 content integrity; API versioning.
- **Verification test:** An Android contract test exercises every MVP screen against the API.

#### P0-07 — Local media is unreachable in the documented Docker setup

- **Severity:** P0
- **Files:** `docker-compose.dev.yml:19-20`, `.env.backend.example:11-12`, `back/utils/storage/local.ts:6-7`
- **Explanation:** Compose publishes only 1405. The media server listens on 1406 and returns `MEDIA_PUBLIC_URL` (default `http://localhost:1406`) to clients. From a host or Android device, that URL is unreachable.
- **Evidence:** Only `"1405:1405"` is published; `MEDIA_PORT=1406`; `MEDIA_PUBLIC_URL=http://localhost:1406`.
- **Recommended solution:** Publish `1406:1406` in development; set `MEDIA_PUBLIC_URL` to a host-reachable address; document the Android emulator host mapping; use S3 in production.
- **Dependencies/risks:** P0-01; AI-04 (external provider reachability).
- **Verification test:** Upload and download a file from a host process through the returned URL in Docker Compose.

### 16.2 P1 issues

#### P1-01 — No rate limiting, lockout, or abuse controls

- **Severity:** P1
- **Files:** `back/src/user/login`, `register`, `forgotPassword`, `resetPassword`, `back/src/file/requestUpload`, `back/src/practiceSubmission/submit`
- **Explanation:** Authentication, registration, reset, upload, and AI submission endpoints have no per-IP or per-account throttling. Brute force, credential stuffing, quota exhaustion, and storage abuse are possible.
- **Evidence:** No middleware or counter; acts call functions directly.
- **Recommended solution:** Add a Mongo/Redis-backed rate limiter with endpoint-specific buckets and progressive lockout; return 429 with `Retry-After`; audit lockouts.
- **Dependencies/risks:** Needs a shared store for multi-instance; must not leak whether an email exists.
- **Verification test:** Exceed the login limit and assert 429; assert a legitimate user is not permanently locked.

#### P1-02 — Password reset has no delivery channel and can expose the token

- **Severity:** P1
- **Files:** `back/src/user/forgotPassword/forgotPassword.fn.ts:48`, `.env.backend.example`
- **Explanation:** No email/SMS adapter exists. In non-production, the endpoint returns the raw reset token. If `ENV` is unset in production, the default is `development`, so the token is returned to the caller.
- **Evidence:** `...(ENV === "production" ? {} : { resetToken })`; no mailer.
- **Recommended solution:** Add an email adapter and a queued reset-email job; never return tokens in API responses; require `ENV=production` explicitly; add a reset-token single-use nonce.
- **Dependencies/risks:** Email infrastructure; P1-04 delivery.
- **Verification test:** Production-mode reset returns only success; the email job contains a working single-use link; the token cannot be reused.

#### P1-03 — AI mock fallback is enabled by default and real provider config is incomplete

- **Severity:** P1
- **Files:** `back/utils/ai/providers/index.ts:27-30`, `.env.backend.example`
- **Explanation:** The mock provider is appended unless `AI_MOCK_FALLBACK=false` or no real providers exist. The example does not define provider URL/MODEL, so a clean setup always uses mock. Mock reviews do not inspect the image.
- **Evidence:** `const allowMock = Deno.env.get("AI_MOCK_FALLBACK") !== "false" || providers.length === 0`.
- **Recommended solution:** Default mock off in production; fail startup if no real provider is configured in production; add provider URL/MODEL to the example; label mock results explicitly in the API.
- **Dependencies/risks:** AI-04; provider contracts.
- **Verification test:** Production startup without keys fails; a configured provider is used; mock is only available with an explicit development flag.

#### P1-04 — No push, email, or SMS delivery

- **Severity:** P1
- **Files:** `back/jobs/handlers.ts`, `back/models/notification.ts`, `back/jobs/schedules.ts`
- **Explanation:** Notifications are database rows. `notificationDispatch` only stamps `dispatchedAt`. No FCM/APNs, email, or SMS integration exists.
- **Evidence:** `handleNotificationDispatch` updates timestamps only; no delivery adapter; no device-token model.
- **Recommended solution:** Add a delivery adapter interface and a device-token model; implement FCM for Android; queue delivery jobs; track per-channel status and retries.
- **Dependencies/risks:** P1-02 email infrastructure; mobile app registration.
- **Verification test:** A queued notification produces a delivered push in a test device; failures retry and dead-letter.

#### P1-05 — Stale `running` jobs are never reclaimed

- **Severity:** P1
- **Files:** `back/utils/jobs.ts:56-68`, `back/jobs/worker.ts`
- **Explanation:** `lockNextJob` selects only `status: "queued"`. If a worker crashes after setting `running` and `lockedUntil`, the job remains running forever. There is no reclaim of expired locks.
- **Evidence:** Query filter excludes `running`; `lockedUntil` is written but never read for recovery.
- **Recommended solution:** Before selecting, requeue `running` jobs whose `lockedUntil < now`; add a heartbeat; add a `failed`/dead transition after max attempts; expose job metrics.
- **Dependencies/risks:** At-least-once semantics; handlers must remain idempotent.
- **Verification test:** Kill a worker mid-job; restart; assert the job is retried and eventually completes or dead-letters.

#### P1-06 — EXIF extraction is incomplete, so AI technical analysis is effectively dead

- **Severity:** P1
- **Files:** `back/utils/media.ts:76-132`, `back/jobs/handlers.ts:136-152`
- **Explanation:** `parseExif` reads only width/height/DateTimeOriginal and returns `exif: { capturedAt }`. It never extracts aperture, shutter, ISO, or focal length. The worker therefore cannot build `controls`, so `deriveLabMetrics` is never called with real settings.
- **Evidence:** `exif: capturedAt ? { capturedAt } : undefined`; worker maps `exif.fNumber`, `exif.exposureTime`, `exif.iso`, `exif.focalLength`.
- **Recommended solution:** Parse the standard EXIF IFD tags for FNumber, ExposureTime, ISO, FocalLength, and orientation; store a normalized metadata object; add unit tests with sample images; do not trust client EXIF.
- **Dependencies/risks:** Image fixtures; privacy policy for GPS (do not extract or strip explicitly).
- **Verification test:** Upload a JPEG with known EXIF and assert the stored metadata and AI input contain the expected values.

#### P1-07 — Client-supplied EXIF is trusted for media without EXIF

- **Severity:** P1
- **Files:** `back/src/practiceSubmission/submit/submit.fn.ts:80`, `back/jobs/handlers.ts:136-138`
- **Explanation:** The submission accepts arbitrary client `exif`. The worker uses media metadata first, but falls back to client EXIF when media has none (e.g., PNG). A client can feed fabricated camera settings to the AI.
- **Evidence:** `...(set.exif ? { exif: set.exif } : {})`; `media.metadata.exif ?? submission.exif`.
- **Recommended solution:** Ignore client EXIF for AI; derive settings only from server-side extraction; store client notes separately; validate against detected metadata.
- **Dependencies/risks:** P1-06.
- **Verification test:** Submit a PNG with fake `fNumber`/`iso`; assert the AI input does not contain them.

#### P1-08 — AI consent is not re-checked at processing time

- **Severity:** P1
- **Files:** `back/jobs/handlers.ts`, `back/utils/ai/gateway.ts`, `back/src/practiceSubmission/submit/submit.fn.ts:38`
- **Explanation:** Consent is checked at submit. If the user withdraws consent before the worker processes or retries the review, the image is still sent to the provider.
- **Evidence:** No consent lookup in `processAiReview` or `runAiReview`.
- **Recommended solution:** Re-read `settings.privacy.aiProcessingConsent` in the worker; fail/skip processing if false; add an audit event.
- **Dependencies/risks:** None.
- **Verification test:** Withdraw consent after submit; assert the job does not call a provider and the review is marked cancelled/failed with a clear reason.

#### P1-09 — Scoped roles are defined but not enforced

- **Severity:** P1
- **Files:** `back/utils/authzPolicy.ts:39-44`, role records in `back/models/user.ts`
- **Explanation:** `scopeMatches` is never used in production code. ContentEditor/Reviewer scopes (`scopeType`, `scopeId`) are ignored, so a scoped role behaves like a global role.
- **Evidence:** `scopeMatches` appears only in its definition; no call sites outside tests.
- **Recommended solution:** Apply scope checks to content and review operations; add tests for each scoped capability; reject unscoped privileged writes where scope is required.
- **Dependencies/risks:** Content ownership model; admin UI.
- **Verification test:** A scoped ContentEditor cannot modify content outside its scope.

#### P1-10 — Content validation and parent publish invariants are absent

- **Severity:** P1
- **Files:** `back/utils/crud.ts:69`, `:557`, `back/src/*/mod.ts`
- **Explanation:** `validatePublish` is optional and never configured. There is no check that referenced IDs exist, that prerequisites resolve, that scoring weights/ranges are valid, that a challenge has a pass condition, or that a lesson's module is published.
- **Evidence:** `await config.validatePublish?.(existing)`; no `validatePublish` in any domain `mod.ts`.
- **Recommended solution:** Add per-domain validators; check parent status and relation existence; validate lab configuration/ranges and challenge pass conditions; block publish on failure with a clear error.
- **Dependencies/risks:** P0-04; content fixtures.
- **Verification test:** Publishing an invalid lab/challenge/lesson fails with a specific validation code.

#### P1-11 — Reviewer workflow is incomplete

- **Severity:** P1
- **Files:** `back/src/reviewAssignment`, `back/src/aiReview`, act inventory
- **Explanation:** Reviewers can be assigned and can read/retry AI reviews, but there is no act to submit a human decision, rubric score, or comment. The model has no reviewer-feedback entity.
- **Evidence:** Only assign/revoke/gets; no decision/comment act or model.
- **Recommended solution:** Add a review decision model and acts (approve/request changes/comment); scope by active assignment; audit; notify the learner.
- **Dependencies/risks:** P1-04 delivery.
- **Verification test:** An assigned reviewer submits a decision; the learner sees it; an unassigned reviewer is rejected.

#### P1-12 — No data export and account deletion is incomplete

- **Severity:** P1
- **Files:** `back/jobs/handlers.ts:250-300`, `back/src/user/deleteMe/deleteMe.fn.ts`, act inventory
- **Explanation:** Users cannot export their data. Deletion soft-deletes the user, notes, and files but leaves submissions, AI reviews, skill progress, achievements, analytics, and audit metadata. Media objects are removed only after 30 days.
- **Evidence:** Account deletion updates only user/session/note/file collections.
- **Recommended solution:** Add an export job producing a JSON/ZIP archive; define a retention matrix; purge or anonymize derived data; add deletion status/cancel; document the policy.
- **Dependencies/risks:** Privacy/legal review; storage lifecycle.
- **Verification test:** Export contains all user-owned data; deletion removes or anonymizes every documented category.

#### P1-13 — Email identity is case-sensitive

- **Severity:** P1
- **Files:** `back/models/user.ts:8-13`, `back/src/user/register/register.fn.ts:13-18`, `back/src/user/login/login.fn.ts:13-22`
- **Explanation:** `emailPattern` does not normalize case and the unique index is case-sensitive. Duplicate accounts with different casing are possible; login behavior depends on exact casing.
- **Evidence:** No `toLowerCase()` normalization on register/login/forgot.
- **Recommended solution:** Normalize emails to lowercase (or use a case-insensitive collation), migrate existing data, and update unique indexes.
- **Dependencies/risks:** Data migration.
- **Verification test:** Register `User@Example.com` then `user@example.com`; the second is rejected; login is case-insensitive.

#### P1-14 — S3 upload size is not enforced at the presigned PUT boundary

- **Severity:** P1
- **Files:** `back/utils/storage/s3.ts:64-82`, `back/utils/file.ts:91-127`
- **Explanation:** The client receives a presigned PUT. The server validates size only when `completeUpload` reads the object. A malicious client can upload an object larger than 25 MB, consuming storage before rejection.
- **Evidence:** `requestUpload` only validates declared size; `completeUpload` calls `validateMediaSize(bytes.length)` after download.
- **Recommended solution:** Use a presigned POST policy with `content-length-range`; or validate `Content-Length` and object metadata before accepting; add bucket lifecycle rules.
- **Dependencies/risks:** S3 provider capabilities.
- **Verification test:** Attempt a 30 MB PUT and assert rejection before storage cost is incurred.

#### P1-15 — No file library, file delete, or pending-upload cleanup

- **Severity:** P1
- **Files:** `back/src/file/mod.ts`, `back/jobs/handlers.ts:300-320`
- **Explanation:** Users cannot list their photos, delete them, or restore them. Pending uploads are never cleaned up.
- **Evidence:** Only requestUpload, completeUpload, getSignedUrl, getReviewMediaUrl; cleanup handles only soft-deleted files older than 30 days.
- **Recommended solution:** Add `file.gets` with owner scoping, search, cursor pagination, and type filters; add soft delete/restore; add a pending-upload expiry job (e.g., 24 hours); enforce storage quotas.
- **Dependencies/risks:** Media library UX; storage cost.
- **Verification test:** List only own files; delete removes access; pending upload expires.

### 16.3 P2 issues

#### P2-01 — `labResult` can duplicate per attempt

- **Severity:** P2
- **Files:** `back/models/labResult.ts`, `back/utils/learning.ts:288-360`
- **Explanation:** Completion checks `completedAt`, but two concurrent requests can both pass the check and insert results.
- **Evidence:** No unique index on `attempt._id`; no transaction/conditional update.
- **Recommended solution:** Add a unique index on `attempt`, or perform an atomic `findOneAndUpdate` guard before inserting the result.
- **Dependencies/risks:** Existing duplicate data.
- **Verification test:** Fire two concurrent completions; exactly one result exists.

#### P2-02 — Media tokens are replayable until expiry

- **Severity:** P2
- **Files:** `back/utils/signedUrl.ts`
- **Explanation:** Tokens have no nonce or single-use store. A leaked upload/download URL works until expiry.
- **Evidence:** Payload is `fileId.action.expiresAt` only.
- **Recommended solution:** Add a nonce and a short-lived token record, or accept the risk and shorten TTLs; bind upload tokens to the owner.
- **Dependencies/risks:** Storage overhead.
- **Verification test:** Reuse a token twice; the second use is rejected if single-use is enabled.

#### P2-03 — Sync push bypasses validators and has no conflict policy

- **Severity:** P2
- **Files:** `back/src/sync/push/push.fn.ts`, `back/utils/sync.ts`
- **Explanation:** Sync operations call domain functions directly. Note body length, event batch size, and payload shapes are less constrained than the corresponding acts. There is no version precondition; last write wins.
- **Evidence:** `applyOperation` casts payloads; no validator for note body/event count.
- **Recommended solution:** Reuse act validators or shared schemas; cap batch sizes; add `updatedAt`/version preconditions and a documented conflict policy.
- **Dependencies/risks:** P0-05.
- **Verification test:** Push an oversized note body and a huge event batch; both are rejected consistently with the normal acts.

#### P2-04 — Job enqueue swallows errors; no graceful shutdown or metrics

- **Severity:** P2
- **Files:** `back/utils/jobs.ts:35-53`, `back/jobs/worker.ts`
- **Explanation:** `enqueueJob` catches all insert errors and returns a lookup that may be null. Callers do not check. The worker has no shutdown hook and no metrics.
- **Evidence:** `catch { return await job.findOne(...) }`; no signal handling.
- **Recommended solution:** Only swallow duplicate-key errors; rethrow others; make callers assert enqueue success; add graceful shutdown and queue metrics.
- **Dependencies/risks:** P1-05.
- **Verification test:** Simulate a non-duplicate insert failure; the act returns an error rather than silently proceeding.

#### P2-05 — Error envelope is not mapped at the HTTP layer

- **Severity:** P2
- **Files:** `back/utils/throwError.ts`, `back/mod.ts`
- **Explanation:** `AppError.status` is defined but never used by a server error handler. Historical probing observed HTTP 501 for validator failures.
- **Evidence:** No error handler registration in `mod.ts`.
- **Recommended solution:** Register a Lesan error handler that maps `AppError` to status/body with `requestId`; keep validator errors as 400.
- **Dependencies/risks:** Client contract.
- **Verification test:** Invalid input returns 400 with `{code,message,requestId,retryable}`.

#### P2-06 — Account deletion lacks re-authentication and cancellation

- **Severity:** P2
- **Files:** `back/src/user/deleteMe/deleteMe.fn.ts`
- **Explanation:** A stolen access token can request deletion. There is no password confirmation, grace period, or cancel act.
- **Evidence:** `deleteMe` only requires an authenticated user.
- **Recommended solution:** Require password re-authentication; add a grace period and cancel act; notify the user.
- **Dependencies/risks:** P1-12.
- **Verification test:** Deletion without password fails; cancel restores the account during the grace period.

#### P2-07 — Reset-token fields remain in the request context

- **Severity:** P2
- **Files:** `back/utils/setUser.ts:14-29`
- **Explanation:** `setUser` loads the full pure user projection and deletes only `password`; reset-token hash and expiry remain in context. They are not exposed by current responses, but the blast radius of a future projection bug increases.
- **Evidence:** `delete foundedUser.password` only.
- **Recommended solution:** Project only safe fields or delete all sensitive fields before `setContext`.
- **Dependencies/risks:** None.
- **Verification test:** A test asserts context never contains reset-token fields.

#### P2-08 — No migration or seed framework; startup index side effects

- **Severity:** P2
- **Files:** `back/mod.ts:83`, `back/models/indexes.ts`, empty `back/scripts/migrations/`
- **Explanation:** Schema changes are implicit. `createIndexes()` runs on every boot. There are no seeds for skills/achievements.
- **Evidence:** Empty migrations directory; no seed script.
- **Recommended solution:** Add versioned migration scripts and seed fixtures; move index creation to a migration; make startup read-only where possible.
- **Dependencies/risks:** Deployment ordering.
- **Verification test:** A fresh database can be migrated and seeded deterministically.

#### P2-09 — CI lacks integration infrastructure and broader checks

- **Severity:** P2
- **Files:** `.github/workflows/backend.yml`
- **Explanation:** CI runs check/lint/fmt/test but has no MongoDB service, so the only integration test skips. It does not build Docker, scan dependencies, or measure coverage.
- **Evidence:** Workflow has no `services:` block and no Docker step.
- **Recommended solution:** Add a Mongo service, run integration tests, build the image, add dependency/security scans and coverage thresholds.
- **Dependencies/risks:** P0-01.
- **Verification test:** CI fails on a broken Docker build and on integration regressions.

#### P2-10 — No structured logging, health checks, or request IDs across acts

- **Severity:** P2
- **Files:** `back/utils/requestId.ts`, `back/mod.ts`, `back/jobs/worker.ts`
- **Explanation:** Request IDs are set only in user/session/file acts and are not logged. There is no `/health` or `/ready`.
- **Evidence:** `setRequestId` in 14 mod files; no logger.
- **Recommended solution:** Add structured JSON logs with request/job IDs, a health endpoint, and basic metrics; propagate context to jobs.
- **Dependencies/risks:** Production operations.
- **Verification test:** Every request log line contains a request ID and no secrets; health endpoint reflects DB/worker status.

#### P2-11 — `hardCascade` is client-controlled and there is no archive act

- **Severity:** P2
- **Files:** `back/utils/crud.ts:480-510`, `back/utils/content.ts:41`
- **Explanation:** A Manager/Admin can pass `hardCascade: true` and delete a content tree. The remove guard tells operators to archive, but no archive act exists.
- **Evidence:** `hardCascade: set.hardCascade || false`; no archive act.
- **Recommended solution:** Remove client control of cascade or require a separate privileged act; implement archive/restore.
- **Dependencies/risks:** Data loss.
- **Verification test:** Normal remove is soft/guarded; hard cascade requires an explicit privileged operation and audit.

#### P2-12 — Module and labScene lack lifecycle and are visible to learners

- **Severity:** P2
- **Files:** `back/models/module.ts`, `back/models/labScene.ts`, `back/src/module/mod.ts`, `back/src/labScene/mod.ts`
- **Explanation:** These models have no status/version and their CRUD reads are open to all roles without a published filter. Draft structure can be exposed.
- **Evidence:** No `contentCommon` in either model; no `publishedOnlyForLearners`.
- **Recommended solution:** Add content lifecycle fields and filters; migrate existing rows; align sync.
- **Dependencies/risks:** P0-05.
- **Verification test:** Learners cannot see draft modules/scenes.

#### P2-13 — Notification dispatch and analytics rollup are incomplete

- **Severity:** P2
- **Files:** `back/jobs/handlers.ts`, `back/jobs/schedules.ts`, `back/models/analyticsEvent.ts`
- **Explanation:** `notificationDispatch` only stamps a timestamp. Analytics rollup stores only counts by event type. No canonical server-side events are emitted for learning/lab/practice milestones.
- **Evidence:** Handlers above; analytics add is client-driven.
- **Recommended solution:** Implement delivery adapters; emit canonical server events; add aggregate read APIs.
- **Dependencies/risks:** P1-04.
- **Verification test:** Completing a lesson emits the expected analytics event without client involvement.

#### P2-14 — No last-admin protection, email verification, or login timestamp

- **Severity:** P2
- **Files:** `back/src/user/setStatus/setStatus.fn.ts`, `back/src/user/login/login.fn.ts`, `back/models/user.ts`
- **Explanation:** A Manager/Admin can suspend the last other privileged account. `is_verified` is never set. `lastLoginAt` is defined but never updated.
- **Evidence:** `setStatus` has no role-count guard; no verification act; no `lastLoginAt` write.
- **Recommended solution:** Prevent removing the last Manager/Admin; add verification flow; update `lastLoginAt` on login/refresh; audit.
- **Dependencies/risks:** P0-03.
- **Verification test:** Suspending the last admin is rejected; login updates `lastLoginAt`.

#### P2-15 — API pagination and client contract are inconsistent

- **Severity:** P2
- **Files:** `back/utils/crud.ts`, custom `gets` acts, `back/src/sync/pull`
- **Explanation:** Some lists use `cursor` as `_id < cursor`; others use `page`/`limit`; sort fields vary. There is no OpenAPI artifact.
- **Evidence:** `registerGets` vs custom pipelines; `pageSkip`.
- **Recommended solution:** Standardize on cursor pagination with a documented sort key; publish an OpenAPI or typed client contract; add contract tests.
- **Dependencies/risks:** Android client.
- **Verification test:** Contract tests validate every list endpoint's pagination behavior.

### 16.4 P3 issues

#### P3-01 — Access JWT lacks standard claims

- **Severity:** P3
- **Files:** `back/utils/tokens.ts:31-40`
- **Explanation:** Tokens contain `_id`, `email`, and `exp` only. No `iat`, `iss`, `aud`, or `jti`, limiting auditability and audience validation.
- **Recommended solution:** Add claims and validate them; consider short-lived token + session binding.
- **Verification test:** Token decode contains the expected claims.

#### P3-02 — Refresh rotation has a concurrency race

- **Severity:** P3
- **Files:** `back/src/session/refresh/refresh.fn.ts`
- **Explanation:** Two concurrent refreshes with the same token can both pass the revoked check and issue sessions.
- **Recommended solution:** Use an atomic conditional update on `revokedAt` before issuing.
- **Verification test:** Concurrent refresh requests yield exactly one new session.

#### P3-03 — Analytics redaction is a shallow key blocklist

- **Severity:** P3
- **Files:** `back/src/analyticsEvent/add/add.fn.ts:5-16`
- **Explanation:** Only top-level keys `image`, `imageBytes`, `base64`, `photo`, and `file` are removed. Nested image data can pass.
- **Recommended solution:** Use recursive redaction and a payload schema allowlist.
- **Verification test:** Nested base64 data is rejected/stripped.

#### P3-04 — Media responses lack `content-disposition`

- **Severity:** P3
- **Files:** `back/http/mediaServer.ts:120-140`
- **Explanation:** Inline PDFs/images rely on client behavior.
- **Recommended solution:** Add a safe `content-disposition` (inline for images, attachment for documents) and a filename.
- **Verification test:** Response headers match the policy.

#### P3-05 — Truthfulness regex uses global state

- **Severity:** P3
- **Files:** `back/utils/ai/truthfulness.ts:1-12`
- **Explanation:** `settingPattern` has the `g` flag; `.test` mutates `lastIndex`, so subsequent `.replace` calls can behave inconsistently.
- **Recommended solution:** Use a non-global regex for `.test` or reset `lastIndex`.
- **Verification test:** Sanitization is deterministic across repeated calls.

#### P3-06 — Documentation and commit hygiene

- **Severity:** P3
- **Files:** `README.md`, `AGENTS.md`, Git history
- **Explanation:** README and AGENTS describe a scaffold; the last commit subject is not conventional. This slows onboarding and changelog generation.
- **Recommended solution:** Update status sections; follow the Gitmoji/conventional commit convention already documented.
- **Verification test:** Docs match the act/model inventory; commit lint (if adopted) passes.

---

## 17. Prioritized Development Roadmap

The roadmap is dependency-aware. Do not start Android UI work before Phase 1 and Phase 2 exit criteria are met.

### Phase 0 — Make the backend runnable and verifiable (P0)

Goal: a clean checkout can build, start, seed an admin, run tests, and serve media.

| Step | Work | Depends on | Exit criteria |
|---|---|---|---|
| 0.1 | Fix Docker context/Dockerfile to include `http/` | None | `docker build` succeeds for dev and prod |
| 0.2 | Fix `.env.backend.example`; add secret bootstrap | 0.1 | Clean setup starts without manual edits |
| 0.3 | Add admin bootstrap/seed and role management | 0.2 | Fresh DB has a Manager; admin acts work |
| 0.4 | Add health/readiness and graceful shutdown | 0.1 | Container health check passes |
| 0.5 | Add Mongo service and Docker build to CI | 0.1 | CI runs integration tests and image build |
| 0.6 | Publish media port or switch dev to S3 | 0.1 | Host/Android can upload and download |

### Phase 1 — Enforce content and cache integrity (P0/P1)

Goal: published learning content is trustworthy and syncable.

| Step | Work | Depends on | Exit criteria |
|---|---|---|---|
| 1.1 | Strip privileged fields from content `add`; force publish act | Phase 0 | Direct Published creation rejected |
| 1.2 | Archive previous version on publish; one published per key | 1.1 | Learner reads one version per key |
| 1.3 | Add archive/restore acts | 1.2 | Operators can retire content safely |
| 1.4 | Add content validation (parents, ranges, prerequisites, pass conditions) | 1.1 | Invalid publish rejected |
| 1.5 | Add status/version to module and labScene | 1.1 | Sync can reconstruct hierarchy |
| 1.6 | Replace global sync cursor with per-collection cursors | 1.5 | Repeated sync loses no rows |
| 1.7 | Add offline content manifest endpoint | 1.6 | Android can download a complete course |

### Phase 2 — Android MVP API surface (P0)

Goal: every Android MVP screen has a stable, tested API.

| Step | Work | Depends on | Exit criteria |
|---|---|---|---|
| 2.1 | Add `lessonProgress.get/gets` and resume payload | Phase 1 | Client can resume at the right block |
| 2.2 | Add photo library (`file.gets`, delete/restore, filters) | Phase 0 | Client can manage photos |
| 2.3 | Add skill catalog and achievement definitions reads | Phase 1 | Progress screens render fully |
| 2.4 | Add recommendation dismiss/complete | Phase 1 | Recommendation lifecycle works |
| 2.5 | Standardize pagination and publish the client contract | Phase 1 | Contract tests pass |
| 2.6 | Add integration tests for register -> lesson -> lab -> practice -> AI -> progress | 2.1-2.5 | End-to-end test passes in CI |

### Phase 3 — AI, media, and privacy hardening (P1)

Goal: AI reviews are real, consented, and observable; media is safe.

| Step | Work | Depends on | Exit criteria |
|---|---|---|---|
| 3.1 | Complete EXIF extraction and normalized metadata | Phase 0 | Uploaded JPEG yields settings |
| 3.2 | Ignore client EXIF for AI; add consent re-check | 3.1 | Fabricated settings cannot reach AI |
| 3.3 | Require a real provider in production; mock off by default | 3.2 | Production uses a real provider or fails |
| 3.4 | Make media URLs reachable by providers (S3/public gateway) | 3.1 | AI provider can fetch the image |
| 3.5 | Add push/email delivery adapters | Phase 0 | Review-ready notification is delivered |
| 3.6 | Add data export and complete deletion | Phase 1 | Export/deletion policy verified |
| 3.7 | Add rate limiting and abuse controls | Phase 0 | Login/upload/reset throttled |

### Phase 4 — Admin, operations, and production (P2/P1)

Goal: operable, monitored, recoverable production service.

| Step | Work | Depends on | Exit criteria |
|---|---|---|---|
| 4.1 | Role management and last-admin protection | Phase 0 | Admin lifecycle safe |
| 4.2 | Admin analytics aggregates, media moderation, content preview | Phase 2 | Day-to-day admin tasks possible |
| 4.3 | Structured logs, metrics, tracing, alerts | Phase 0 | Dashboards and alerts live |
| 4.4 | Backups/restore, retention jobs, migration framework | Phase 1 | Restore drill passes |
| 4.5 | Security headers, TLS, dependency scanning | Phase 1 | Security checklist passes |
| 4.6 | Load/security testing | 4.3 | Budgets and findings addressed |

---

## 18. Recommended Next Development Task

**Single next task:** *Restore a clean-environment, production-shaped backend bootstrap.*

Why this task first:

- It is a hard prerequisite for verifying any other fix.
- The documented Docker path cannot build because `http/` is excluded.
- A clean `.env.backend` cannot start because `MEDIA_SECRET` is empty.
- A clean database has no Manager/Admin, so admin and content workflows cannot be exercised.
- Without a runnable, seeded environment, integration tests, sync tests, and Android contract tests cannot be trusted.

Concrete scope:

1. Remove `http/` from `back/.dockerignore`; add `COPY http/ ./http/` to the production stage.
2. Replace the example secrets with a documented bootstrap: generate strong `TOKEN_KEY` and `MEDIA_SECRET`; reject known placeholders in production.
3. Add an idempotent `ignore-scripts/bootstrap_admin.ts` (per project convention) or a migration script that creates/promotes the first Manager using an out-of-band secret.
4. Add a `createIndexes`/seed migration entry point and a `scripts/migrations` convention.
5. Publish the media port in `docker-compose.dev.yml` and document the Android emulator host mapping.
6. Add `/health` and `/ready` endpoints and graceful shutdown.
7. Add a CI job that builds the Docker image and starts it against a Mongo service.
8. Verify with: `docker compose -f docker-compose.dev.yml up --build`, login as the bootstrapped Manager, create a draft lesson, publish it, and upload/download a media file.

Definition of done:

- A clean clone plus documented commands produces a running API, a Manager account, a reachable media endpoint, and a green CI pipeline.
- No manual database edits and no source changes outside the allowed bootstrap/migration scripts are required.

---

## Appendix A — Verification Log

| Command | Working directory | Result | Notes |
|---|---|---|---|
| `deno --version` | repository root | `deno 2.9.8` | Verified |
| `deno task check` | `back/` | PASS | No output, exit 0 |
| `deno task lint` | `back/` | PASS | 299 files checked |
| `deno fmt --check` | `back/` | PASS | 299 files checked |
| Pure unit test command (10 files) | `back/` | `58 passed | 0 failed` | Verified this session |
| `git status --porcelain` | repository root | empty | Clean tree |
| `git rev-parse --short HEAD` | repository root | `5edf1d3` | Verified |

Not executed:

- Full `deno task test` (includes a Mongo-backed integration test that creates a temporary DB).
- Live API probes (would run `createIndexes()` and mutate MongoDB).
- Docker build (would not modify the repository, but the conclusion is already established statically; it can be run once the P0-01 fix is applied).
- Any command reading `.env.backend` or printing environment values.

## Appendix B — Evidence Limits

1. **Dynamic HTTP behavior was not re-tested this session.** The error-envelope finding (P2-05) is based on the absence of a registered error handler plus a historical probe. It should be re-verified after the handler is added.
2. **MongoDB state was not inspected.** No database records, indexes, or migrations were read or changed.
3. **The integration test was not re-run.** Its historical pass result is not presented as current evidence.
4. **S3 behavior is unverified at runtime.** The adapter is inspected statically.
5. **Android and web clients do not exist.** Readiness conclusions are based on the backend contract and the master specification.
6. **Some line numbers refer to the current commit only.** They may shift after edits.

## Appendix C — Read-Only Compliance Statement

- No application source file was modified, created, or deleted.
- No configuration file was modified.
- No dependency was installed, upgraded, or removed.
- No MongoDB record, collection, index, or configuration was modified.
- No database migration or destructive command was run.
- No Git history, branch, commit, remote, or working-tree state was altered. `git status` remains clean.
- No secret, password, token, API key, private key, or `.env` content was read or included in this report.
- The only file written is `/home/amin-sadeghian/work/camai/CAMAI_PROJECT_AUDIT_2026-11-08.md`.
