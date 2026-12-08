# CAMAI — Project Instructions (Root)

This file governs the whole CAMAI repository. Subtree instruction files add
specialization and must be read after this file:

- `back/AGENTS.md` — backend Deno + Lesan engineering patterns.
- `mobile/android/AGENTS.md` — native Android implementation rules.
- `mobile/shared/README.md` — cross-platform contract documentation.

## 1. Instruction precedence

1. An explicit instruction from the human partner.
2. This root file for cross-project rules: architecture boundaries, API and data
   consistency, security, documentation, Git, and skill orchestration.
3. The nearest subtree `AGENTS.md` for local implementation detail.
4. Skill defaults.

A subtree file may add detail but must not weaken root security, API
consistency, integration-boundary, or Git rules. If instructions appear to
conflict, stop and surface the conflict instead of guessing.

## 2. Product overview and objectives

CAMAI is a photography learning and intelligent shooting platform. It combines a
Smart Camera with structured lessons, interactive Photo Labs, real-world
practice, AI photography critique, personal notes, account synchronization, and
progress tracking.

Product objectives:

- A coherent experience across backend, Android, and the future web admin.
- Trustworthy, resumable learning progress and deterministic Photo Lab scoring.
- Explainable AI critique that never replaces deterministic numeric correctness.
- Offline resilience with idempotent synchronization.
- Strong privacy and security for personal media and account data.
- A premium, photography-first visual language rather than a generic app shell.

The implementation contract is the master specification:

- `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md`

Read the relevant sections before implementing product behavior. Do not invent
product rules that the specification does not define.

The CAMAI design language is authoritative. The Evergreen Glass, photography-first
direction defined in `mobile/android/DESIGN.md` is the default. Do not enable
Material You dynamic color unless an explicit task requests it. When a general
design skill recommends a different palette, theme, or visual direction,
`mobile/android/DESIGN.md` and the master specification take precedence.

## 3. Authoritative references

| Topic | Source of truth |
|---|---|
| Product behavior and terminology | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` |
| Current status and handoff | `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` |
| Backend engineering patterns | `back/AGENTS.md` and the backend source |
| Android foundation and scope | `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md` and `mobile/android/README.md` |
| Android visual language | `mobile/android/DESIGN.md` v1.0 (replaces the removed `DESIGN_SYSTEM.md`) |
| Android implementation rules | `mobile/android/AGENTS.md` |
| Cross-platform contracts | `mobile/shared/README.md` |

Dated audit files at the repository root are evidence snapshots, not contracts.
Verify their claims against the current source before acting on them.

## 4. Overall architecture

- **Backend:** Deno + Lesan (MongoDB ODM and web framework) + strict TypeScript.
- **Database:** MongoDB.
- **Jobs / cache:** MongoDB-backed job collection and Deno workers; Redis is a
  later option behind the same interface.
- **Object storage:** storage adapter with local `back/uploads/` in development
  and private S3-compatible storage in production. Media is never public.
- **Android:** native Kotlin + Jetpack Compose + Clean Architecture, a standalone
  Gradle project at `mobile/android/`.
- **iOS:** future native application at `mobile/ios/`; it does not exist yet.
- **Web admin:** Next.js + TypeScript, planned in `web/`; do not start it until
  explicitly requested.
- **Authentication:** short-lived access JWT plus a rotating refresh token
  stored hashed in the backend `Session` model.
- **Authorization:** role gates plus database-derived ownership and scope
  checks. All protected Lesan calls carry `activeRoleId` in `details.set`.

```text
camai/
├── AGENTS.md
├── docs/                  # master specification and status handoff
├── back/                  # Deno + Lesan backend
├── mobile/
│   ├── android/           # native Android Gradle project
│   ├── ios/               # future, does not exist
│   └── shared/            # cross-platform contract documentation
├── web/                   # future admin portal, does not exist
└── ignore-scripts/        # untracked ad-hoc scripts
```

Backend foundation and domain modules are under active development. Verify the
actual acts and models in `back/` before assuming a capability exists. Never
infer an API from documentation alone.

## 5. Backend and Android integration boundaries

- The backend is the source of truth for API behavior, authorization, data
  ownership, and business rules. Android never connects to MongoDB and never
  contains backend secrets.
- All client/server communication is HTTP through Lesan acts. Android and the
  future iOS app share contracts and terminology, not source code.
- The Android client depends on domain contracts. Networking, DTOs, and
  persistence stay behind `:core:network`, `:data`, and future core modules.
- Contract changes are coordinated, not client-only. When a request or response
  changes, update the backend, the relevant documentation, `mobile/shared/`, and
  the Android DTOs and tests in the same body of work.
- An Android-only task must not modify `back/`. A backend-only task must not
  implement mobile UI. Cross-boundary work must be explicitly authorized.
- The web admin is not started. Do not create `web/` unless asked.
- Do not add a placeholder API, mock endpoint, or hardcoded fixture in Android
  that hides a missing backend capability. Surface the gap.

## 6. API and data consistency

### Lesan request contract

All calls are `POST /lesan`:

```json
{
  "service": "main",
  "model": "user",
  "act": "getMe",
  "details": {
    "set": { "activeRoleId": "<role-uuid>" },
    "get": { "_id": 1, "displayName": 1, "email": 1 }
  }
}
```

- Authenticated requests send the access token in the `token` header or as
  `Authorization: Bearer <token>`.
- Every protected `details.set` includes `activeRoleId`.
- Clients request only the fields they need through `details.get`.

### Errors

The backend returns stable `AppError` codes with HTTP mappings. Clients must map
the stable code, not only the HTTP status. Known codes include `UNAUTHORIZED`,
`FORBIDDEN`, `NOT_FOUND`, `VALIDATION_FAILED`, `PUBLISHED_IMMUTABLE`,
`QUOTA_EXCEEDED`, `DUPLICATE_OPERATION`, `AI_UNAVAILABLE`, and
`MEDIA_UPLOAD_FAILED`.

Verify the current error codes and HTTP mappings in `back/` before adding or
changing client mappings. Do not assume a code exists only because this document
lists it.

### Dates, pagination, and media errors

- Timestamps use ISO-8601.
- Learner-facing lists use cursor pagination by `_id`, not offsets.
- `MEDIA_UPLOAD_FAILED` is a distinct stable error code for failed media
  uploads. Map it explicitly instead of collapsing it into a generic network or
  upload failure.

### Implemented versus planned contracts

- Describe a contract as implemented only after verifying the relevant backend
  act and validator, plus the client DTO, mapper, and tests on the consuming
  platform.
- Label planned contracts clearly. Client-side support for the Lesan envelope
  layer, authentication and refresh, product service interfaces, offline sync,
  and media workflows is planned until it exists and is tested.
- Never present documentation, placeholders, mock endpoints, or fixtures as
  working product behavior.

### Idempotency

Every mutation that can be retried carries a client-generated `operationId`.
On retry, reuse the same `operationId`; never generate a new one for the same
logical operation. A duplicate must return the original result, not create a
second record.

### Content versioning

Published learning content is immutable. An attempt stores the exact content
version it used. Editing published content creates a new version; it must not
change the meaning of historical attempts. If a contract exposes multiple
versions, the client must handle version selection explicitly.

### Offline and sync

- Sync uses push/pull with operation IDs and server-side conflict resolution.
- Local optimistic state must be reconcilable with the server response.
- Do not claim offline support until the backend contract and Android outbox
  exist and are tested.
- Treat sync as an integration feature; never fake it in the UI layer.

### Contract verification

- Add contract tests against recorded fixtures verified from backend source.
- Keep DTOs separate from domain models and map at the data boundary.
- Treat date, ID, pagination, and enum formats as contract details, not
  incidental implementation choices.

## 7. Security requirements

- Never commit secrets. Secrets live only in environment files that are
  git-ignored (`.env.backend`, `local.properties`, signing material).
- AI provider keys exist only in backend environment variables. They must never
  appear in Android, web, logs, or documentation examples with real values.
- Release traffic uses TLS. Cleartext HTTP is allowed only in debug builds for
  local development hosts.
- Access tokens are short-lived. Refresh tokens rotate and are stored hashed on
  the backend; the client stores its refresh token in Keystore-backed storage,
  never in plain preferences and never in logs.
- Authorization is enforced server-side. Never trust a client-supplied role,
  user ID, ownership claim, or scope.
- Apply least privilege to permissions and request them at the point of use,
  with rationale and graceful denial handling.
- Validate and sanitize all external input, file uploads, deep links, and intent
  extras.
- Redact tokens, passwords, personal data, and media URLs from logs and crash
  reports.
- Keep backups of sensitive app data disabled unless a reviewed requirement says
  otherwise.
- Review new dependencies for provenance, maintenance, and license. Pin versions.
- Android security work follows OWASP MASVS v2.1.0 and Google Play policy.

## 8. Documentation standards

- The master specification is the product contract. Read the relevant sections
  before implementing behavior.
- Keep documentation truthful and current. When behavior changes, update the
  affected README, status/handoff document, and `AGENTS.md` in the same change.
- Dated audit documents are historical snapshots. Do not silently rewrite their
  findings; add a clearly dated update or correct the underlying code.
- Do not rewrite documentation blindly or restructure files without a task that
  requires it. Prefer targeted edits.
- Use Markdown headings, tables, fenced code blocks, relative links, and ISO
  dates (`YYYY-MM-DD`).
- Reference code with `path/to/file.ext:line` so readers can navigate precisely.
- Do not create new documentation files unless the task requires them.
- Keep root documentation free of excessive platform-specific implementation
  detail; put that detail in the relevant subtree file.

## 9. Git and version control rules

Commit only when the human partner explicitly says `git commit`. That request is
the permission to stage and commit. Pushing requires its own explicit request.

Before committing:

1. Inspect `git status`, `git diff`, and recent `git log --oneline`.
2. Stage only files that belong to the requested change.
3. Never stage secrets, `.env` files, `local.properties`, keystores, build
   outputs, generated caches, or unrelated untracked files.
4. Group changes into logical atomic commits rather than one large commit.

Commit message format: Gitmoji, type, optional scope, colon, concise imperative
description. Examples: `Add lesson progress resume act`,
`Fix refresh token rotation`, `Extract camera boundary`,
`Update Android base URL property`, each prefixed with the appropriate Gitmoji.

- Use the present tense: `Add feature`, not `Added feature`.
- Mark breaking changes with `!`: `feat!: Remove deprecated endpoint`.
- Add a body when the change needs context, rationale, or configuration notes.
- Reference issues when relevant.
- Update dependency commits with the specific package names.
- Only create new commits on the current branch.
- Never use `git reset`. Do not rebase, squash, amend, force-push, or rewrite
  history unless the human partner explicitly requests it.
- If a hook or verification fails, fix the issue and create a new commit; do not
  amend the failed commit.

## 10. Cross-project development workflow

For every significant task:

1. **Understand** the task, required behavior, and definition of done.
2. **Select** applicable process and domain skills and read their `SKILL.md`
   files.
3. **Read** the applicable specification and subtree documentation.
4. **Inspect** the existing implementation and module boundaries.
5. **Understand** dependencies, contracts, and affected platforms.
6. **Plan** concisely before editing.
7. **Modify only** the files necessary for the task.
8. **Test** the changed behavior at the narrowest useful level.
9. **Build and lint** when the change can affect them.
10. **Review** the final diff for scope, security, and consistency.
11. **Report** results honestly, including what was not run.

Cross-boundary order for contract work:

1. Confirm the product behavior in the master specification.
2. Change the backend contract and authorization.
3. Update backend tests and contract fixtures.
4. Update `mobile/shared/` documentation.
5. Update Android DTOs, mappers, repositories, and UI.
6. Verify end to end against a running backend.

Definition of done: the requested behavior works, existing behavior is
preserved, tests and relevant builds pass, no secrets or unrelated files are
included, and the report is evidence-based.

## 11. Skill orchestration rules

Skills are discovered from:

- `~/.agents/skills/<name>/SKILL.md`
- `~/.config/opencode/skills/<name>/SKILL.md`
- skills bundled by the active opencode package (for example `superpowers:*`)

This list is not exhaustive. Use the harness's available-skill list and load
skills by name with the skill tool.

Rules:

1. **Read before relying.** Open the full `SKILL.md` and only the references the
   skill instructs you to read. Do not rely on a remembered or summarized
   version.
2. **Never modify skills.** Do not install, remove, move, rename, overwrite, or
   edit any existing skill. Never modify `ui-ux-pro-max`.
3. **Route by task.** Choose skills for the actual problem, not a fixed bundle.
   The combinations below are recommended starting points. Every individually
   applicable skill remains mandatory; do not skip a matching skill merely
   because its complete routing bundle is not needed.
4. **Process before implementation.** For feature work, start with
   `superpowers:brainstorming`; for bugs, start with
   `superpowers:systematic-debugging`; for behavior changes, use
   `superpowers:test-driven-development`. Then load domain skills.
5. **Project rules win.** If a skill conflicts with this repository's rules, the
   project rules take precedence; surface the conflict.
6. **Do not over-load.** Skills such as `android-production-ultimate` ship large
   reference corpora; follow their routing index instead of reading everything.
7. **Design authority.** `ui-ux-pro-max` is read-only. The CAMAI Evergreen Glass
   design system (`mobile/android/DESIGN.md`) is authoritative; generic
   design-skill defaults, including Material You dynamic color, do not override
   it unless an explicit task requests otherwise.
8. **No duplicate routing.** Load one primary skill per responsibility. Do not
   use overlapping skills as parallel primary guides. `design-system` is a
   web/CSS/slide-oriented skill; use it only for explicit non-app design-system,
   token, or presentation deliverables, never as Android/Compose routing.
9. **Process skills.** Applicable `superpowers:*` skills also apply:
   `brainstorming` before creative feature work, `writing-plans` for multi-step
   plans, `executing-plans` when executing an approved plan,
   `systematic-debugging` for bugs, `test-driven-development` for behavior
   changes, `requesting-code-review` and `receiving-code-review` for review
   cycles, `using-git-worktrees` for isolated work, and
   `verification-before-completion` before success claims.

Root-level routing (Android-specific routing lives in
`mobile/android/AGENTS.md`):

| Task | Recommended skills |
|---|---|
| Backend implementation | No dedicated backend skill exists; use the master spec, `back/AGENTS.md`, and general engineering discipline. Do not apply Android UI skills. |
| Android implementation | Follow `mobile/android/AGENTS.md`. |
| Product UI/UX direction | `ui-ux-pro-max` (read-only) + `mobile-android-design` + `android-design-guidelines`; `mobile/android/DESIGN.md` (Evergreen Glass) overrides generic dynamic-color defaults |
| Security review | `mobile-code-review` + the relevant platform security skill |
| Performance investigation | `jetpack-compose-performance` + `android-profiler` |
| Build and toolchain | `gradle-best-practices` + `agp-9-upgrade` |
| Testing strategy | `testing-setup` + `compose-ui-testing-patterns` |
| Documentation | No dedicated skill; follow section 8. |
| Non-app design-system and presentation artifacts | `design-system` — web/CSS/slide-oriented; use only for explicit non-app design-system, token, or presentation deliverables, never for Android/Compose UI. |
| Debugging | `superpowers:systematic-debugging` first, then domain skills. |
| Completion claims | `superpowers:verification-before-completion`. |

## 12. Environment and commands

### Docker development

```bash
cp .env.backend.example .env.backend
docker compose -f docker-compose.dev.yml up --build
```

Exposed services (Docker):

- Backend API: `http://localhost:1405`
- Lesan playground: `http://localhost:1405/playground`
- Media server: `http://localhost:1406`
- MongoDB: `localhost:27018` (host mapping of container port `27017`)

### Backend manual development

```bash
cd back/
deno task dev
```

Useful backend tasks: `deno task check`, `deno task fmt`, `deno task lint`,
`deno task test`.

### Android

Open `mobile/android/` as a standalone Gradle project. Never open the repository
root as a Gradle project. See `mobile/android/AGENTS.md` for commands and rules.

### Environment variables

Backend variables live in `.env.backend` at the repository root, starting from
`.env.backend.example`. The example defines `MONGO_URI`, `MONGO_DB`, `ENV`,
`APP_PORT`, `TOKEN_KEY`, `ACCESS_TOKEN_TTL_SECONDS`, `REFRESH_TOKEN_TTL_DAYS`,
`STORAGE_DRIVER`, `UPLOAD_DIR`, `MEDIA_PORT`, `MEDIA_PUBLIC_URL`, `MEDIA_SECRET`,
the `S3_*` variables, `AI_PROVIDER_A_KEY`, `AI_PROVIDER_B_KEY`, and
`AI_DAILY_QUOTA`. `CORS_ORIGINS` is also read by the backend and defaults to
`http://localhost:3000`.

Never commit real values. Never place backend secrets in Android or web code.

## 13. Scripting conventions

Any ad-hoc script (data entry, migration, or automation) must go in
`ignore-scripts/` at the repository root. That folder is git-ignored. Run scripts
from the repository root as documented in the script.

## 14. Project protection

- Do not delete or weaken existing functionality without explicit
  authorization.
- Do not introduce an unnecessary dependency, module, framework, or
  cross-platform abstraction.
- Do not modify backend code during an Android-only task, or Android code during
  a backend-only task.
- Do not expose secrets, tokens, personal data, or storage keys.
- Do not commit or push without permission.
- Do not modify skills or `ui-ux-pro-max`.
- Do not rewrite documentation blindly or restructure it without a task.
- Preserve the existing architecture and module boundaries unless a justified
  change is explicitly approved.
- Do not change SDK, AGP, Kotlin, or Gradle baselines as a side effect of an
  unrelated task.
- Do not add feature modules, camera behavior, persistence, or sync before their
  requirements and backend contracts exist.

## 15. Validation and reporting

- Never claim that a test, build, lint, or runtime check passed without running
  it and observing the result.
- Report the exact commands run and the outcome.
- If a command could not run, say why and what remains unverified.
- Review the final diff before reporting completion.
- Report every modified file and any intentional deviation from these rules.
