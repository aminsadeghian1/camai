# CAMAI Current Project Status — 2026-11-08

**Repository:** `/home/amin-sadeghian/work/camai`  
**Branch / HEAD:** `main` / `5edf1d3` (`شرح تغییرات`)  
**Report date:** 2026-11-08  
**Mode:** Strict read-only audit. No application source, configuration, database record, Docker service, or Git state was modified. The only file created by this audit is this report.

---

## 0. Evidence Labels

| Label | Meaning |
|---|---|
| **Confirmed** | Directly visible in source, configuration, Git state, or a command executed during this audit. |
| **Historical** | Reported by an earlier audit or document; not re-verified as a runtime result here. |
| **Unverified** | Requires MongoDB, HTTP calls, a Docker build, or production infrastructure to establish. |
| **Recommendation** | Proposed action, not a statement of current behavior. |

Commands that were actually executed are listed in §18. The main limits of this audit:

- No MongoDB connection, migration, query, or index-creation run.
- No HTTP request to the API, media server, or playground.
- No Docker image build, container start, or service stop/start.
- No real AI provider call.
- No Android build or device run.

---

## 1. Executive Summary

### 1.1 Bottom line

CAMAI is **not** a scaffold. The backend is a substantial Deno + Lesan + MongoDB implementation:

- **28 domain models** under `back/models/` (32 files including `mod.ts`, `indexes.ts`, `excludes.ts`, and the shared `content.ts`).
- **59 hand-written act folders**, **118** `*.fn.ts` / `*.val.ts` files, and **88** `mod.ts` files under `back/src/`.
- **8 CRUD-factory domains** plus the hand-written domains, producing approximately **117 registered acts**.
- Authentication, rotating refresh tokens, role gates, ownership checks, learning content, Photo Lab attempts/scoring, practice submissions, AI review jobs, notes, offline sync, notifications, analytics, audit logs, skills, achievements, recommendations, local/S3 storage, and a MongoDB-backed job worker.

The project is nevertheless **not production-ready**, **not contract-complete**, and **not yet a reliable Android MVP backend**. The most important gaps are:

1. **Fresh setup cannot boot from the documented example.** `.env.backend.example` leaves `MEDIA_SECRET` empty; `back/utils/signedUrl.ts` rejects that at import time.
2. **Media is unreachable from Android or another container.** Compose publishes only `1405`, while the media server defaults to `1406` and signed URLs use `http://localhost:1406`.
3. **Content publishing integrity is broken.** `add` can create `Published` content directly, publishing a new version does not archive the old one, multiple `Published` versions can coexist, and no archive act exists.
4. **Offline sync omits `module` and `labScene`.** Both are queried with `status: "Published"` even though neither model has a `status` field; the global cursor can also skip records.
5. **No privileged-role bootstrap or role management.** Every registration creates a `Learner`; a clean deployment cannot create a `Manager`, `Admin`, `ContentEditor`, or `Reviewer` through the API.
6. **AI falls back to a mock provider by default.** The environment example does not expose `AI_PROVIDER_*_URL` or `AI_PROVIDER_*_MODEL`, so real providers are not configured; `AI_MOCK_FALLBACK` defaults to enabled.
7. **Several Android-critical read APIs are missing:** lesson-progress read/resume, photo library, skill catalog, Smart Camera guidance, AI conversation, and account data export.
8. **Operational hardening is absent:** no rate limiting, no email verification, no email/SMS/push delivery, no migration/seed path, no backup runbook, and no integration/e2e tests.

### 1.2 Status by area

| Area | Status | Summary |
|---|---|---|
| Runtime / models / acts | **B** | 28 models, ~117 acts; `check`, `lint`, `fmt --check`, and 59 unit tests pass locally. |
| Authentication | **B** | Register/login/refresh/logout/reset work statically; no verification, rate limits, or delivery. |
| Authorization | **B** | Real role gates and ownership checks; no role management/bootstrap; scope fields mostly unused. |
| Learning content | **C** | CRUD/publish/new-version primitives exist; publish validation inert, archive missing, multiple published versions possible. |
| Lesson progress / resume | **C** | Start/update/complete writes exist; no read act; resume resolver is not wired to any API. |
| Photo Lab | **B** | Attempts, events, deterministic scoring, results; no dedicated session API beyond attempts/events. |
| Smart Camera | **D** | No backend implementation. |
| Practice + AI review | **B** | End-to-end queue/handler exists; quota edge case, mock fallback, no conversation API. |
| Reviewer workflow | **C** | Assign/revoke/scoped reads; no human decision, comment, rubric, or review submission. |
| Notes | **B** | CRUD, pinning, targets, soft delete, operation IDs, ownership checks; no dedicated tests. |
| Offline sync | **C** | Push/pull and idempotency exist; `module`/`labScene` omitted; cursor/limit correctness issue. |
| Notifications | **C** | Inbox and read state only; dispatch handler is effectively a no-op. |
| Analytics / audit | **C** | Event ingest, consent check, daily rollup, raw admin reads; no admin aggregates or canonical event emission. |
| Skills / achievements / recommendations | **C** | Models and engines exist; no skill acts, no seed data, limited lifecycle. |
| Media / storage | **B** | Local/S3 adapters, magic-byte checks, signed URLs; S3 upload size not enforced, completion buffers whole objects, no library/delete act. |
| Jobs / workers | **C** | Atomic lock, retry/backoff, dead state, cron schedules; stale `running` jobs are never reclaimed. |
| Docker / deployment | **C** | `http/` copy is fixed only in the uncommitted working tree; media port not published; no build verification; lockfile excluded. |
| Testing / CI | **B** | 59 unit tests pass; no integration/e2e; one backend-only GitHub Actions workflow. |
| Web admin | **D** | `web/` does not exist. |
| Android | **C** | `mobile/` exists as an untracked scaffold (2856 files); no backend integration verification in this audit. |

### 1.3 Go/no-go recommendation

- **Do not treat the backend as production-ready.**
- **Do not start web admin or client feature work as if the API were frozen.** Content, sync, media, roles, and deletion contracts still need changes.
- Internal demos are possible with a seeded database, local storage, and mock AI, after fixing the boot and media-reachability issues.
- Recommended order:
  1. **Containment:** example env, media port/public URL, Docker build verification, seeded privileged user, Git hygiene.
  2. **Contract correctness:** content publish/archive/versioning, sync completeness/cursor, AI quota, media limits.
  3. **Operational completion:** delivery/notifications, role management, deletion/export, job recovery, migrations/backups.
  4. **Verification:** integration tests, HTTP smoke tests, Android contract tests, CI for mobile.
  5. **Then** web admin and broader client work.

---

## 2. Verified / Unverified Scope

### 2.1 Verified in this audit

- Git branch, HEAD, modified files, untracked files, and diffs.
- Source structure, model definitions, indexes, act inventory, validators, pre-act chains.
- Deno tasks and import map in `back/deno.json`.
- Local Deno version and the following results:
  - `deno task check` — passed.
  - `deno task lint` — passed, 299 files checked.
  - `deno fmt --check` — passed, 299 files checked.
  - `deno task test` — **59 passed, 0 failed**.
- Docker daemon is reachable; no containers are running; `camai-back:latest`, `camai-back:production`, `mongo:7`, and `mongo:8` images exist locally.
- `docker compose -f docker-compose.dev.yml config --quiet` — passed.
- Read-only Docker image inspection and history.

### 2.2 Not verified

- MongoDB connectivity, index creation, migration state, query plans, seed data.
- API startup, Lesan routing, CORS behavior, playground behavior.
- HTTP status mapping for `AppError` (Lesan integration behavior).
- Docker image build with the current working tree.
- Media upload/download across containers or from Android.
- AI provider behavior against a real provider.
- Android build/run or backend integration.
- Production deployment, TLS, reverse proxy, S3 bucket policy, backups.

### 2.3 Historical inputs

The earlier documents `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`, `CAMAI_PROJECT_AUDIT_2026-11-08.md`, and `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` were read as context. Their claims are not presented here as newly verified unless confirmed by source or a command in §18.

---

## 3. Repository and Git State

### 3.1 Git snapshot

| Item | Value |
|---|---|
| Branch | `main` |
| HEAD | `5edf1d3` (`شرح تغییرات`) |
| Remote | `origin` → `git@github.com:aminsadeghian1/camai.git` |
| Tracked files | 348 |
| Modified tracked files | `back/.dockerignore`, `back/Dockerfile`, `docker-compose.dev.yml` |
| Untracked paths | `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`, `CAMAI_PROJECT_AUDIT_2026-11-08.md`, `mobile/`, and this report |
| Deleted tracked files | None |

### 3.2 Pre-existing working-tree changes

These changes existed before this audit and were not made or reverted by it:

| File | Change |
|---|---|
| `back/.dockerignore` | Removed the `http/` ignore line. |
| `back/Dockerfile` | Added `COPY http/ ./http/` to the production stage. |
| `docker-compose.dev.yml` | Changed MongoDB host port from `27017:27017` to `27018:27017`. |

The first two changes address the previously reported production-image boot failure. They are **uncommitted**, so a clean checkout or CI build does not yet contain the fix. The Compose port change is a local conflict-avoidance choice and must be documented for anyone expecting `27017`.

### 3.3 Repository hygiene

- `back/deno.lock` exists locally but is **excluded from Docker** by `back/.dockerignore:6`; builds therefore resolve dependencies without the lockfile.
- `back/declarations/` exists locally but is ignored by Git and Docker; it contains generated Lesan type declarations.
- `mobile/` is entirely untracked.
- `web/` does not exist.
- `README.md:42` and `back/AGENTS.md:14,22,45,263` still describe the project as a scaffold with placeholder domains. That is stale and misleading.
- `ignore-scripts/` is empty except for `.gitkeep`.

---

## 4. Runtime Topology and Configuration

### 4.1 Startup flow

`back/mod.ts`:

1. Reads `MONGO_URI`, `MONGO_DB`, `APP_PORT`, and `ENV` with defaults (`back/mod.ts:38-41`).
2. Opens MongoDB (`back/mod.ts:44-46`).
3. Instantiates 28 models (`back/mod.ts:48-77`).
4. Registers acts via `functionsSetup()` (`back/mod.ts:81`).
5. Runs `createIndexes()` (`back/mod.ts:83`).
6. Starts the job worker and cron schedules (`back/mod.ts:85-86`).
7. Starts the local media server when `STORAGE_DRIVER=local` (`back/mod.ts:88-90`).
8. Runs the Lesan server on `APP_PORT`, with `typeGeneration: true` and playground enabled only when `ENV=development` (`back/mod.ts:97-102`).

### 4.2 Ports

| Service | Port | Source | Published by Compose? |
|---|---|---|---|
| API / Lesan | `1405` | `back/mod.ts:40`, `.env.backend.example` | Yes (`docker-compose.dev.yml:19-20`) |
| Media server | `1406` | `back/http/mediaServer.ts:144`, `.env.backend.example:11` | **No** |
| MongoDB | `27017` in container | `docker-compose.dev.yml` | Host `27018` in the modified working tree |

### 4.3 Configuration keys

`.env.backend.example` declares:

- `ENV`, `APP_PORT`, `MONGO_URI`, `MONGO_DB`
- `TOKEN_KEY`, `ACCESS_TOKEN_TTL_SECONDS`, `REFRESH_TOKEN_TTL_DAYS`
- `STORAGE_DRIVER`, `UPLOAD_DIR`, `MEDIA_PORT`, `MEDIA_PUBLIC_URL`, `MEDIA_SECRET`
- `S3_ENDPOINT`, `S3_REGION`, `S3_BUCKET`, `S3_ACCESS_KEY_ID`, `S3_SECRET_ACCESS_KEY`, `S3_SESSION_TOKEN`, `S3_FORCE_PATH_STYLE`
- `AI_PROVIDER_A_KEY`, `AI_PROVIDER_B_KEY`, `AI_DAILY_QUOTA`

Missing or inconsistent configuration:

| Issue | Evidence | Impact |
|---|---|---|
| `MEDIA_SECRET` is empty in the example | `.env.backend.example:13` | `back/utils/signedUrl.ts:3-8` throws at import; the documented `cp` + `deno task dev` path cannot boot. |
| `MEDIA_PUBLIC_URL` points at `localhost` | `.env.backend.example:12`, `back/utils/storage/local.ts:7-8` | Android emulator/device and other containers cannot reach it. |
| Media port is not published | `docker-compose.dev.yml:19-20` | The media server is unreachable from outside the `back` container even if the URL is correct. |
| No `AI_PROVIDER_*_URL` or `_MODEL` in the example | `.env.backend.example` | `back/utils/ai/providers/index.ts:8-18` only adds a provider when key, URL, and model are all present. |
| `AI_MOCK_FALLBACK` is undocumented and defaults to enabled | `back/utils/ai/providers/index.ts:27-30` | Real deployments can silently return mock AI reviews. |
| `CORS_ORIGINS` is not in the example | `back/mod.ts:92` | Defaults to `http://localhost:3000`; production origins must be supplied externally. |
| No `S3_*` validation at startup | `back/utils/storage/s3.ts` | Misconfiguration fails only when S3 is first used. |

The actual `.env.backend` file exists and has non-empty `TOKEN_KEY` and `MEDIA_SECRET`; values were not printed. Its AI provider keys are empty, so the local environment will use mock AI unless reconfigured.

---

## 5. Data Model and Indexes

### 5.1 Models

28 models are registered in `back/models/mod.ts`:

- Identity and infrastructure: `user`, `session`, `file`, `job`
- Content: `learningPath`, `course`, `module`, `lesson`, `labScene`, `lab`, `labChallenge`
- Progress: `lessonProgress`, `labAttempt`, `labEvent`, `labResult`, `skill`, `skillProgress`, `achievement`, `userAchievement`, `recommendation`
- Practice and review: `practiceAssignment`, `practiceSubmission`, `reviewAssignment`, `aiReview`
- Engagement and operations: `note`, `notification`, `analyticsEvent`, `auditLog`

`contentCommon` in `back/models/content.ts` supplies `version`, `status`, `publishedAt`, and timestamps only to models that opt in.

### 5.2 Relations and exclusions

- Relations are defined on the owning/child model, as required by the project conventions.
- Sensitive fields are excluded:
  - `user`: `password`, reset fields, timestamps, settings (`back/models/excludes.ts`)
  - `session`: `refreshTokenHash`
  - `file`: `storageKey`, metadata, size
- `userProjection.ts` additionally sanitizes projection and response objects, including nested sensitive fields.
- `setUser` reloads the full user and deletes `password` before setting context (`back/utils/setUser.ts`).

### 5.3 Indexes

`back/models/indexes.ts` defines a broad index set, including:

- Unique user email; session TTL; file ownership/status.
- Content status/key/version/createdAt indexes.
- Unique `lessonProgress` per user/lesson.
- Unique `labAttempt` per user/operation and `labEvent` per attempt/operation.
- Unique `practiceSubmission` per assignment/operation.
- Unique active `reviewAssignment` per assignment/reviewer.
- Unique `note` per user/operation; unique `job` idempotency key.
- Unique `skill` key and `achievement` key.
- Unique `syncOperation` per user/operation.
- Unique analytics daily rollup; analytics event TTL (90 days); unique sparse analytics operation ID.
- Notification dedupe index.

**Unverified:** index creation on a real database, duplicate-key failures, TTL behavior, and query performance.

### 5.4 Model inconsistencies relevant to behavior

| Model | Issue |
|---|---|
| `module` | No `status` or `version` fields (`back/models/module.ts`), but sync queries it with `status: "Published"`. |
| `labScene` | No `status` or `version` fields (`back/models/labScene.ts`), but sync queries it with `status: "Published"`. |
| `labScene` | Has no `contentCommon`; it is not publishable, yet it is indexed as if it had content status. |
| `achievement` | CRUD exists, but no seed path populates keys. |
| `skill` | Model exists, but `back/src/skill/` contains only `.gitkeep`; no acts and no seed path. |
| `job` | Status model includes `failed`, but the worker transitions to `queued` or `dead`; `failed` is effectively unused. |

---

## 6. Authentication, Authorization, and Security

### 6.1 Authentication

- **Access token:** HS512 JWT with `_id`, `email`, and expiry (`back/utils/tokens.ts`).
- **Token extraction:** `Authorization: Bearer <token>` or a `token` header (`back/utils/setToken.ts:6-16`).
- **Refresh token:** `<sessionId>.<secret>`; the secret is bcrypt-hashed in `Session` (`back/utils/tokens.ts`, `back/src/session/shared.ts`).
- **Rotation:** refresh revokes the old session and issues a new one (`back/src/session/refresh/refresh.fn.ts`).
- **Reuse detection:** presenting a revoked refresh token revokes all active sessions for that user (`back/src/session/refresh/refresh.fn.ts`).
- **Logout:** owner-only session revocation (`back/src/session/logout/logout.fn.ts`).
- **Password reset:** hashed token, 30-minute expiry, session revocation after reset; the reset token is returned in the response only outside production (`back/src/user/forgotPassword/forgotPassword.fn.ts`).
- **Account deletion:** marks the user suspended, revokes sessions, and enqueues a deletion job (`back/src/user/deleteMe/deleteMe.fn.ts`).

**Gaps:**

- No email verification. `is_verified` is set to `false` at registration (`back/src/user/register/register.fn.ts:26`) and is never enforced at login or on protected acts.
- No rate limiting or lockout for login, registration, refresh, password reset, or uploads. A repository-wide search found no rate-limit implementation.
- No email/SMS/push delivery. In production, `forgotPassword` returns no reset token and there is no delivery channel.
- The access token contains only identity claims; authorization roles are reloaded from the database on each request, which is good for revocation but means every protected act performs a user lookup.
- `TOKEN_KEY` must be at least 32 bytes; the example placeholder is 33 characters. `MEDIA_SECRET` must also be at least 32 bytes and is empty in the example.
- `typeGeneration: true` is always enabled (`back/mod.ts:99`), including production. Declarations are ignored by Git/Docker.

### 6.2 Authorization

- `grantAccess` requires an `activeRoleId` in `details.set` for every protected act (`back/utils/grantAccess.ts:46-58`). Clients must first select one of the user's roles.
- Roles: `Manager`, `Admin`, `ContentEditor`, `Reviewer`, `Learner`.
- `Manager`/`Admin` bypass scope; `Reviewer` scope is derived from active review assignments (`back/utils/reviewScope.ts`, `back/utils/reviewAccess.ts`).
- Ownership checks exist for files, notes, submissions, lab attempts/results, skill progress, and notifications.
- Content reads apply `Published` filtering for non-staff when `publishedOnlyForLearners` is set (`back/utils/crud.ts:146-163`).

**Gaps:**

- No role-management act. `updateMe` explicitly removes `roles` (`back/src/user/updateMe/updateMe.fn.ts:20`); no admin act assigns or changes roles.
- No bootstrap. Registration always creates `Learner` (`back/src/user/register/register.fn.ts:28`). A clean deployment has no privileged user.
- Scoped role fields (`scopeType`, `scopeId`) are stored but are not used for content/practice authorization beyond reviewer access.
- `hardCascade` is client-controllable on `remove` (`back/utils/crud.ts:482,502`). Only `Manager`/`Admin` can call remove, but a mistaken cascade can delete a content tree.
- `getMe` requires a valid active role ID because it calls `grantAccess` (`back/src/user/getMe/mod.ts`).

### 6.3 Positive controls

- Password hashes and refresh-token hashes are excluded from normal projections.
- `sanitizeUserProjection` and `sanitizeUserResponse` recursively remove sensitive fields.
- Refresh-token reuse detection revokes all sessions.
- Media URLs are HMAC-signed with file ID, action, and expiry; comparisons are constant-time (`back/utils/signedUrl.ts`).
- Media type is verified by magic bytes and declared MIME (`back/utils/media.ts`, `back/utils/file.ts`).
- File download is owner/staff/reviewer-scoped (`back/utils/file.ts`).
- Analytics payload sanitization removes image/base64-like keys and long strings (`back/src/analyticsEvent/add/add.fn.ts`).
- Content staff writes are audited.

---

## 7. API Surface and Contract

### 7.1 Transport

- Lesan acts are called as `POST /lesan` with a body shaped like:

```json
{
  "service": "...",
  "model": "...",
  "act": "...",
  "details": {
    "set": {},
    "get": {}
  }
}
```

- Protected acts require `activeRoleId` in `details.set`.
- Errors are `AppError` instances with stable codes and HTTP mappings (`back/utils/throwError.ts`):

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

**Unverified:** Lesan's actual HTTP mapping and error serialization.

### 7.2 Act inventory

**Hand-written acts (59 act folders):**

- User: `register`, `login`, `getMe`, `forgotPassword`, `resetPassword`, `updateMe`, `updateSettings`, `deleteMe`, `gets`, `get`, `setStatus`, `dashboardStatistic`
- Session: `logout`, `refresh`
- File: `requestUpload`, `completeUpload`, `getSignedUrl`, `getReviewMediaUrl`
- Lesson progress: `start`, `update`, `complete`
- Lab attempts: `add`, `complete`, `get`, `gets`
- Lab events: `addBatch`
- Lab results: `gets`
- Practice assignments: `createFromLesson`, `get`, `gets`
- Practice submissions: `submit`, `get`, `gets`
- AI review: `gets`, `retry`, `getForAssignment`
- Review assignments: `assign`, `revoke`, `gets`
- Notes: `add`, `update`, `remove`, `gets`
- Notifications: `gets`, `markRead`, `markAllRead`
- Skills: none (`back/src/skill/` is empty)
- Skill progress: `get`, `gets`, `getHistory`, `getOverview`
- Recommendations: `getNext`
- User achievements: `gets`
- Sync: `push`, `pull`
- Analytics events: `add`, `gets`
- Audit logs: `gets`
- Jobs: `gets`, `retry`

**CRUD-factory acts (8 domains):** `learningPath`, `course`, `module`, `lesson`, `lab`, `labScene`, `labChallenge`, `achievement` register combinations of `get`, `gets`, `add`, `update`, `updateRelations`, `remove`, `count`, `publish`, and `newVersion`.

The factory does not register all nine acts for every domain:

- `learningPath`: 8 (no relations)
- `course`: 9
- `module`: 7 (no publish/newVersion)
- `lesson`: 9
- `lab`: 9
- `labScene`: 7 (no publish/newVersion)
- `labChallenge`: 9
- `achievement`: 6 (no relations/publish/newVersion)

Estimated total: **59 + 58 = 117 registered acts**.

### 7.3 Android-critical API gaps

| Capability | Current state |
|---|---|
| Lesson progress read/resume | No `get`/`resume` act; `resolveResume` exists only as a utility and is not called by any act. |
| Photo library/list/delete | No file library or delete act; only upload, complete, and two signed-URL acts. |
| Skill catalog | No `skill` acts and no seed data. |
| Smart Camera guidance | No backend acts or models found. |
| AI conversation | No conversation act/model; only queued one-shot practice review. |
| Human review decision | No act to submit reviewer score/comments or approve/reject. |
| Account data export | No export act found. |
| Notifications delivery | Only database inbox and read state. |

---

## 8. Domain Status

### 8.1 Learning content

**Implemented:**

- Generic CRUD factory with search, sort, pagination, relation handling, audit, role gates.
- `publish` and `newVersion` acts for publishable, immutable content.
- Published-only filtering for learners.
- `assertContentEditable` / `assertContentRemovable` block edits/removal of published content.

**Defects:**

1. **Direct publish bypass.** `add` copies any submitted pure field, including `status` (`back/utils/crud.ts:282-290`). A staff user can create content already `Published` without `publish` or `validatePublish`.
2. **Publish validation is inert.** `validatePublish` is declared (`back/utils/crud.ts:69`) and called (`back/utils/crud.ts:557`), but no domain supplies it.
3. **No archive act.** `assertContentRemovable` tells users to archive published content, but no archive act exists.
4. **Multiple published versions.** `newVersion` creates a Draft; `publish` marks it Published without demoting the previous Published version (`back/utils/crud.ts:530-576`). Learner reads can return multiple Published versions.
5. **Publish is not transactional.** There is no version-uniqueness constraint or transaction around `publish`/`newVersion`.
6. **`module` and `labScene` are not publishable**, but sync assumes they have a Published status.

### 8.2 Learning progress and resume

- `start`, `update`, and `complete` validate ownership and use idempotency/status transitions.
- There is **no read act** for a single progress record or a resume view.
- `back/utils/resumeResolver.ts` is covered by unit tests but not wired to any act.
- The recommendation act uses in-progress progress records, but that is not a resume API.

### 8.3 Photo Lab

- Models: `lab`, `labScene`, `labChallenge`, `labAttempt`, `labEvent`, `labResult`.
- Acts: create attempt, complete attempt, get/gets attempts, batch events, get results.
- `labScoring.ts` implements deterministic metrics/scoring for multiple lab types and has unit tests.
- No dedicated lab-session state machine, no server-side scene rendering, no smart-camera integration.

### 8.4 Practice assignments and submissions

- `createFromLesson` creates a user-scoped assignment from a lesson.
- `submit` validates ownership, media readiness, consent, idempotency, quota, creates a submission and a queued AI review, and enqueues a job.
- `get`/`gets` enforce owner or reviewer/staff scope through `reviewScope`/`reviewAccess`.
- Media must belong to the submitting user and be `uploaded`.

**Defects:**

- The quota is checked at submission and again in the AI job. Because the review document is created between the two checks, the effective quota is one lower than configured, and retries can fail at the boundary (`back/src/practiceSubmission/submit/submit.fn.ts:72`, `back/utils/ai/gateway.ts:12-28,44`).
- EXIF/technical analysis is best-effort; missing settings fall back to an empty technical analysis.
- The AI job sends a signed image URL to the provider; consent is checked at submit, not re-checked at execution.

### 8.5 AI review

- Providers are OpenAI-compatible adapters behind `back/utils/ai/providers/`.
- Output is schema-validated and sanitized for truthfulness.
- Jobs handle status transitions (`queued` → `running` → `valid`/`failed`) and update submission/assignment state.
- Notifications and achievement/skill evaluation run after success.

**Defects:**

- Mock provider is enabled by default, including when no real provider is configured (`back/utils/ai/providers/index.ts:27-30`).
- The environment example does not expose provider URL/model, so adding only keys is insufficient.
- No conversation/multi-turn critique API.
- No retry UI/feedback loop beyond the admin `retry` act.

### 8.6 Reviewer workflow

- `assign`, `revoke`, and `gets` exist.
- Reviewer access is derived from active assignments and checked by `reviewAccess.ts`.
- No act to submit a human review, score, comment, or rubric result.
- No reviewer queue notification.

### 8.7 Notes

- CRUD with pinning, target validation, soft delete, ownership checks, and operation IDs.
- Targets are validated by `noteTargets.ts`.
- `gets` supports target filtering, search, pinning sort, and cursor/page pagination.
- No dedicated unit tests for notes.

### 8.8 Offline sync

**Implemented:**

- `push` processes up to 50 operations, records `syncOperation` entries, and returns `ack`/`duplicate`/`rejected`.
- `pull` returns user-owned records plus published content and a cursor.
- Notes, lesson progress, lab attempts/events/results, practice assignments/submissions, AI reviews, notifications, recommendations, achievements, and most content types are included.

**Defects:**

1. **`module` and `labScene` are never returned.** Both are queried with `published()` (which adds `status: "Published"`) but neither model has `status` (`back/utils/sync.ts:391,422`; `back/models/module.ts`, `back/models/labScene.ts`).
2. **Global cursor can skip records.** Each collection is limited to `take` without a sort, then the cursor advances to the maximum `updatedAt`/`_id` across returned items (`back/utils/sync.ts:462-482`). If a collection has more than `take` changes, older unreturned changes can be skipped permanently.
3. **No per-collection continuation token.** A single global cursor cannot guarantee complete delivery when multiple collections have independent change streams.
4. **Duplicate-operation side effects.** The idempotency record is written after the operation; concurrent retries can apply side effects more than once before the unique index rejects the record.

### 8.9 Notifications

- Inbox model with dedupe keys, read/mark-read/mark-all-read, and pagination.
- `handleNotification` creates database records.
- `handleNotificationDispatch` only sets `dispatchedAt` (`back/jobs/handlers.ts:323-331`); it does not call email, push, or SMS providers.
- No notification creation act for admins.

### 8.10 Analytics and audit

- `analyticsEvent.add` checks analytics consent, sanitizes payload, and handles idempotency.
- `analyticsEvent.gets` is Manager/Admin-only and returns raw events.
- Daily rollup job aggregates the previous UTC day.
- `auditLog.gets` is Manager/Admin-only; content writes, user status changes, and account deletion write audit entries.
- No admin aggregate analytics endpoint beyond `dashboardStatistic`.
- No canonical event emission across domain writes; events are client-supplied.
- Analytics consent defaults to `true` in the user model.

### 8.11 Skills, achievements, recommendations

- Skill/achievement models and skill/achievement engines exist.
- `skillProgress` read acts and `userAchievement.gets` exist.
- `getNext` chooses a recommendation from in-progress lessons, pending practice, weak skills, and low-scoring labs.
- No skill catalog/seed acts, no achievement seed path, no dismissal/completion lifecycle for recommendations, and no skill/achievement notification beyond the AI-review completion path.

### 8.12 Jobs and workers

- `enqueueJob` uses a unique idempotency key and catches duplicate inserts.
- `lockNextJob` atomically moves a queued job to `running` with `lockedUntil` (`back/utils/jobs.ts:56-72`).
- `markJobFailed` uses exponential backoff, max attempts, and a `dead` state.
- Cron schedules enqueue cleanup, analytics rollup, notification dispatch, and account deletion.
- **Stale `running` jobs are never reclaimed.** `lockNextJob` filters only `status: "queued"`; if a worker crashes, the job stays `running` forever. No reaper checks `lockedUntil`.
- The `failed` job status is effectively unused.
- Notification queue and dispatch are mostly unused by domain flows.

---

## 9. Media and Storage

### 9.1 Local storage and media server

- `back/http/mediaServer.ts` serves:
  - `PUT /upload/:fileId?token=...`
  - `GET|HEAD /files/:fileId?token=...`
- It verifies HMAC tokens, file state, 25 MB limit, empty files, and magic bytes on completion.
- Local adapter signs URLs with `MEDIA_PUBLIC_URL` or `http://localhost:MEDIA_PORT` (`back/utils/storage/local.ts:6-8`).
- The media server starts only when `STORAGE_DRIVER=local` (`back/mod.ts:88-90`).

**Confirmed deployment defects:**

- Compose does not publish `1406`.
- `MEDIA_PUBLIC_URL` points at `localhost`, which is wrong for Android devices/emulators and for containers other than the backend itself.
- Production Dockerfile exposes only `1405`.
- No volume is declared for uploads in production; container-local uploads are lost on replacement.
- `completeUpload` reads the entire object into memory before validating (for both local and S3 paths).

### 9.2 S3 storage

- Uses `aws4fetch` with presigned PUT/GET/HEAD/DELETE.
- `requestUpload` signs the content type but does **not** enforce content length or a size condition.
- An oversized object can be uploaded directly to S3, then rejected by `completeUpload`; the object may remain orphaned.
- `completeUpload` downloads the whole object to verify magic bytes and size.
- No lifecycle policy, bucket policy, or startup validation is in the repository.

### 9.3 File library gaps

Only four file acts exist (`back/src/file/mod.ts:1-11`). There is no list, delete, replace, or cleanup act for users. Cleanup is a scheduled job that soft-deleted files after 30 days.

---

## 10. Docker and Deployment

### 10.1 Dockerfile

- **Development stage:** `denoland/deno:2.1.4`, copies everything, caches, runs `deno task dev`, exposes `1405`.
- **Production stage:** copies `deno.json`, `mod.ts`, `models/`, `src/`, `utils/`, `jobs/`, and (in the working tree) `http/`; runs `deno run --allow-all mod.ts`; exposes `1405`.
- `--allow-all` grants full permissions to application code.
- `deno.lock` is excluded by `back/.dockerignore:6`, so builds are not lockfile-reproducible.
- The base image is Deno `2.1.4`; the local audit toolchain is Deno `2.9.8`, and CI uses `v2.x`. Version skew is unverified.
- Production command does not pass `--env-file`; the orchestrator must supply environment variables.
- No health check, non-root user, read-only filesystem, or resource limits.

### 10.2 Compose

- MongoDB `mongo:7`, backend built from `./back` at the `development` target.
- Backend uses `.env.backend`, overrides `MONGO_URI` to `mongodb://mongo:27017/`.
- Only `1405` is published.
- `./back:/app` bind mount and a named `back_declarations` volume.
- No uploads volume, no media port, no resource limits, no health checks, no profiles.

### 10.3 Deployment readiness

**Not ready.** Blockers and missing runbooks:

- No verified Docker build with the current working tree.
- No executed startup against MongoDB.
- No migrations or seed data (`back/scripts/migrations/` contains only `.gitkeep`).
- No privileged-user bootstrap.
- No backup/restore procedure.
- No TLS/reverse-proxy configuration.
- No production CORS configuration in the example.
- No real notification delivery.
- No observability/metrics/tracing beyond console logs.
- No secret-management guidance beyond environment variables.

---

## 11. Environment, Deno Tasks, CI, and Tests

### 11.1 Deno tasks (`back/deno.json`)

| Task | Command |
|---|---|
| `dev` | `deno run --allow-all --env-file=../.env.backend --watch mod.ts` |
| `start` | `deno run --allow-all --env-file=../.env.backend mod.ts` |
| `check` | `deno check mod.ts` |
| `test` | `deno test --allow-all` |
| `fmt` | `deno fmt` |
| `lint` | `deno lint` |

Imports: `lesan` `jsr:@hemedani/lesan@^0.2.3`, `@da/bcrypt`, `djwt`, `aws4fetch`; aliases `@lib` → `utils/mod.ts`, `@model` → `models/mod.ts`. TypeScript is strict. `unstable` cron is enabled.

### 11.2 Test results

- **59 tests passed, 0 failed** across 11 test files.
- Coverage is concentrated on pure utilities:
  - authz policy, review access, content rules, tokens, signed URLs, media detection, lab scoring, recommendation engine, resume resolver, AI schema, user sensitive fields.
- No tests for:
  - acts or Lesan routing
  - MongoDB queries/indexes
  - auth flows over HTTP
  - sync completeness/cursor behavior
  - jobs/worker recovery
  - media server
  - AI gateway/provider fallback
  - account deletion/cleanup
  - end-to-end Android contracts

### 11.3 CI

- Only `.github/workflows/backend.yml` exists.
- It runs `deno task check`, `deno task lint`, `deno fmt --check`, and `deno task test` on pushes/PRs touching `back/**` or the workflow.
- It does not run Docker build, integration tests, migrations, or mobile builds.
- There is no Android CI.

---

## 12. Web Admin and Mobile

### 12.1 Web admin

- `web/` does not exist.
- Backend admin-related acts are partial:
  - `dashboardStatistic`
  - user `get`/`gets`/`setStatus`
  - audit log `gets`
  - job `gets`/`retry`
  - analytics event `gets`
  - review assignment `assign`/`revoke`/`gets`
- Missing admin capabilities include role management, user detail/edit, notification creation, content seed/import, analytics aggregates, and account export/deletion management.

### 12.2 Mobile

- `mobile/` exists but is **untracked** (2856 files), containing Android Gradle scaffolding, shared docs, and an earlier Android structure report.
- `mobile/README.md` states Android is native Kotlin + Compose + CameraX and iOS is future work.
- No backend integration verification was performed in this audit.
- No Android CI.

---

## 13. Android–Backend Contract Gaps

The following gaps are the most likely to block or distort an Android MVP:

1. **Media reachability:** no published media port and a `localhost` public URL.
2. **Lesson progress read/resume:** no act returns the current progress/resume position; the resolver is unused.
3. **Content completeness in sync:** `module`/`labScene` missing and cursor can skip changes.
4. **Multiple published versions:** clients may receive ambiguous content versions.
5. **Photo library:** no list/delete APIs for user photos.
6. **Skill catalog:** no skill list/read acts or seed data.
7. **Smart Camera:** no backend guidance API.
8. **AI conversation:** no multi-turn or follow-up critique API.
9. **Reviewer decisions:** no human review submission API.
10. **Data export:** no account export API.
11. **Role selection:** every protected call needs `activeRoleId`; clients must obtain/select it from `getMe`/`login`.
12. **Token/session contract:** access JWT + `<sessionId>.<secret>` refresh token, rotation, and reuse-revocation behavior must be implemented exactly.
13. **Error contract:** clients should map stable codes, not HTTP status alone.
14. **Localization/notification settings:** stored on the user but not enforced by delivery (which is absent).

---

## 14. Findings by Severity

### P0 — Must fix before any deployment or client contract freeze

| # | Finding | Evidence |
|---|---|---|
| 1 | Documented fresh setup cannot boot because `MEDIA_SECRET` is empty and required at import. | `.env.backend.example:13`; `back/utils/signedUrl.ts:3-8` |
| 2 | Media server is not reachable from Android/other containers; URL uses `localhost`; port `1406` is not published. | `docker-compose.dev.yml:19-20`; `.env.backend.example:12`; `back/utils/storage/local.ts:6-8`; `back/http/mediaServer.ts:144` |
| 3 | Content publishing can be bypassed and produces multiple Published versions; no archive act. | `back/utils/crud.ts:282-290,530-576`; no archive act |
| 4 | Sync omits `module` and `labScene`; cursor can permanently skip records. | `back/utils/sync.ts:391,422,462-482`; `back/models/module.ts`; `back/models/labScene.ts` |
| 5 | No privileged-role bootstrap or role management; clean deployments have only Learners. | `back/src/user/register/register.fn.ts:28`; no role act |
| 6 | Production Docker fix is uncommitted; build/startup not verified; lockfile excluded. | `git status`; `back/Dockerfile`; `back/.dockerignore:6` |
| 7 | AI mock fallback is enabled by default and real provider URL/model are absent from the example. | `back/utils/ai/providers/index.ts:8-18,27-30`; `.env.backend.example` |

### P1 — High impact before beta

| # | Finding | Evidence |
|---|---|---|
| 8 | No rate limiting on auth, reset, upload, or AI endpoints. | Repository-wide search found none |
| 9 | No email verification; `is_verified` is never enforced. | `back/src/user/register/register.fn.ts:26` |
| 10 | No email/SMS/push delivery; password reset cannot reach users in production. | `back/src/user/forgotPassword/forgotPassword.fn.ts`; `back/jobs/handlers.ts:323-331` |
| 11 | Account deletion is incomplete: leaves submissions, attempts, reviews, analytics; files only soft-deleted. | `back/jobs/handlers.ts:259-285` |
| 12 | AI quota off-by-one/retry boundary; quota is counted from review documents. | `back/src/practiceSubmission/submit/submit.fn.ts:72`; `back/utils/ai/gateway.ts:12-28,44` |
| 13 | S3 upload size not enforced at PUT; completion buffers whole object; orphan risk. | `back/utils/storage/s3.ts`; `back/utils/file.ts`; `back/http/mediaServer.ts:66` |
| 14 | Stale `running` jobs are never reclaimed. | `back/utils/jobs.ts:56-72` |
| 15 | No human reviewer decision/comment/rubric API. | `back/src/reviewAssignment/mod.ts` |
| 16 | Android-critical APIs missing: progress read/resume, photo library, skill catalog, Smart Camera, AI conversation, export. | Act inventory in §7.2 |
| 17 | `validatePublish` is never supplied, so publish has no structural validation. | `back/utils/crud.ts:69,557`; no domain config |
| 18 | Client-controllable `hardCascade` on content removal. | `back/utils/crud.ts:482,502` |

### P2 — Should schedule

| # | Finding | Evidence |
|---|---|---|
| 19 | Docs still describe a scaffold/placeholders. | `README.md:42`; `back/AGENTS.md:14,22,45,263` |
| 20 | No integration/e2e/HTTP/DB tests; unit-only coverage. | Test inventory |
| 21 | No migrations or seed data. | `back/scripts/migrations/.gitkeep` only |
| 22 | No mobile CI and no Docker build in CI. | `.github/workflows/backend.yml` |
| 23 | Analytics lacks admin aggregates and canonical event emission; consent defaults true. | `back/src/analyticsEvent/*`; `back/models/user.ts` |
| 24 | Notifications are database-only. | `back/jobs/handlers.ts:323-331` |
| 25 | No content archive lifecycle. | Act inventory |
| 26 | `typeGeneration: true` in production. | `back/mod.ts:99` |
| 27 | `--allow-all` in production. | `back/Dockerfile:31` |
| 28 | No startup validation for CORS, S3, or AI provider configuration. | `back/mod.ts:92`; `back/utils/storage/s3.ts`; `back/utils/ai/providers/index.ts` |

---

## 15. Production Readiness Checklist

| Requirement | State |
|---|---|
| Application boots from documented example | **No** (`MEDIA_SECRET` empty) |
| Docker build verified with current tree | **Not verified** |
| Media reachable by mobile clients | **No** |
| MongoDB migrations/seeds | **No** |
| Privileged user bootstrap | **No** |
| Content publish/version/archive integrity | **No** |
| Sync completeness and cursor safety | **No** |
| Rate limiting/abuse controls | **No** |
| Email verification and delivery | **No** |
| Push/SMS delivery | **No** |
| Account deletion/export complete | **No** |
| AI production configuration and non-mock enforcement | **No** |
| S3 size enforcement and lifecycle | **No** |
| Job crash recovery | **No** |
| Integration/e2e tests | **No** |
| Health checks/observability | **No** |
| Backup/restore and incident runbooks | **No** |
| TLS/reverse proxy | **No** |
| Web admin | **No** |
| Android integration verification | **No** |

---

## 16. Recommended Roadmap

### Phase 0 — Make the existing system runnable and safe to demo

1. Make `MEDIA_SECRET` required in the example with a clear generation instruction, or fail with a startup diagnostic that names the variable.
2. Publish the media port in Compose and set `MEDIA_PUBLIC_URL` to a host reachable from Android/emulators; document emulator vs device vs Docker host addresses.
3. Commit the Dockerfile/`.dockerignore` fixes and verify `docker build` plus a startup smoke test.
4. Add a documented bootstrap path for the first `Manager` (seed script in `ignore-scripts/` or a guarded migration).
5. Add seed data for skills, achievements, and at least one learning path.

### Phase 1 — Fix contract correctness

1. Prevent `add` from setting `Published`; require `publish`.
2. Implement `validatePublish` for each content type.
3. Add `archive` and enforce exactly one Published version per content key.
4. Make `publish`/`newVersion` transactional or version-constrained.
5. Fix sync: add `status`/`version` to `module`/`labScene` or use an explicit publication flag; add per-collection cursors and deterministic sorting.
6. Fix AI quota accounting and re-check consent at job execution.
7. Enforce S3 content-length/size conditions and stream verification instead of buffering.

### Phase 2 — Complete operational features

1. Add rate limiting for auth/reset/upload/AI.
2. Add email verification and email/SMS/push adapters behind interfaces.
3. Complete account deletion/export and file/blob cleanup.
4. Add role management and scoped-role enforcement.
5. Add human review submission and reviewer notifications.
6. Add job reclamation for stale `running` jobs.
7. Add analytics admin aggregates and canonical event emission.

### Phase 3 — Verification and client readiness

1. Add integration tests with MongoDB and HTTP.
2. Add Docker build/start smoke tests to CI.
3. Add Android contract tests and mobile CI.
4. Freeze the API contract only after §14 P0/P1 items are closed.
5. Then start the web admin and Android feature work.

---

## 17. Exact Next Action

**Fix the boot and media path first, in one small change set:**

1. Make `.env.backend.example` fail-safe for `MEDIA_SECRET` (non-empty placeholder plus generation instructions), or change `back/utils/signedUrl.ts` to emit a clear startup error naming the missing variable.
2. Publish `1406` in `docker-compose.dev.yml` and replace the example `MEDIA_PUBLIC_URL` with a documented host-reachable value.
3. Commit the existing `http/` Dockerfile/`.dockerignore` fix.
4. Run `docker build` and a startup smoke test against MongoDB.

After that, fix content publishing and sync completeness before any client contract work.

---

## 18. Commands Executed and Final Git State

### 18.1 Commands actually executed

Read-only inspection:

- `git status --short`
- `git diff --stat`
- `git diff -- back/.dockerignore back/Dockerfile docker-compose.dev.yml`
- `git log --oneline -5`
- `git rev-parse HEAD`
- `git branch --show-current`
- `git remote -v`
- `git ls-files | wc -l`
- `ls`, `find`, `grep`, `sed`, `cat` over repository files
- `ls -l /var/run/docker.sock`
- `id`
- `timeout 10 docker ps`
- `timeout 10 docker images`
- `timeout 30 docker compose -f docker-compose.dev.yml config --quiet`
- `timeout 15 docker image inspect camai-back:latest ...`
- `timeout 15 docker history camai-back:latest ...`

Verification:

- `deno --version` → `2.9.8`
- `deno task check` → passed
- `deno task lint` → passed, 299 files checked
- `deno fmt --check` → passed, 299 files checked
- `deno task test` → **59 passed, 0 failed**

No MongoDB connection, HTTP request, Docker build, container start/stop, or Git staging/commit was performed.

### 18.2 Final Git status

At the end of this audit, `git status --short` contains:

```text
 M back/.dockerignore
 M back/Dockerfile
 M docker-compose.dev.yml
?? CAMAI_ANDROID_ARCHITECTURE_AUDIT.md
?? CAMAI_CURRENT_PROJECT_STATUS_2026-11-08.md
?? CAMAI_PROJECT_AUDIT_2026-11-08.md
?? mobile/
```

The three modified files and the other untracked paths pre-existed this audit. The **only file added by this audit** is:

```text
CAMAI_CURRENT_PROJECT_STATUS_2026-11-08.md
```

`CAMAI_ANDROID_ARCHITECTURE_AUDIT.md` was not modified.

---

## 19. Key File References

| Topic | Files |
|---|---|
| Bootstrap / routes / ports | `back/mod.ts`, `back/http/mediaServer.ts` |
| Models / indexes | `back/models/*.ts`, especially `module.ts`, `labScene.ts`, `indexes.ts` |
| Acts | `back/src/**/mod.ts`, `back/src/**/*.fn.ts`, `back/src/**/*.val.ts` |
| Auth / tokens | `back/utils/tokens.ts`, `back/utils/setToken.ts`, `back/utils/setUser.ts`, `back/utils/grantAccess.ts` |
| Content CRUD | `back/utils/crud.ts`, `back/utils/content.ts` |
| Sync | `back/utils/sync.ts`, `back/src/sync/push/*`, `back/src/sync/pull/*` |
| AI | `back/utils/ai/*`, `back/jobs/handlers.ts`, `back/src/practiceSubmission/submit/submit.fn.ts` |
| Media / storage | `back/utils/file.ts`, `back/utils/media.ts`, `back/utils/signedUrl.ts`, `back/utils/storage/*` |
| Jobs | `back/utils/jobs.ts`, `back/jobs/worker.ts`, `back/jobs/handlers.ts`, `back/jobs/schedules.ts` |
| Docker / env | `back/Dockerfile`, `back/.dockerignore`, `docker-compose.dev.yml`, `.env.backend.example` |
| CI / tasks | `.github/workflows/backend.yml`, `back/deno.json` |
| Docs | `README.md`, `back/AGENTS.md`, `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` |
