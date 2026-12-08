# CAMAI shared contracts

This directory is documentation-only in the initial mobile phase. It is not a
code module and is not compiled by either platform.

## Purpose

Android and iOS are independent native applications. They share:

- Backend API contracts.
- Business terminology.
- Authentication conventions.
- Error semantics.
- Data shapes at the API boundary.
- Product behavior defined by the master specification.

They do not share UI code or a runtime framework. Kotlin Multiplatform, Flutter
and React Native are deliberately not used.

## Backend contract rules

The backend (`back/`) is the source of truth. Before implementing a mobile
integration:

1. Verify the actual act and validator in the backend source.
2. Confirm the `POST /lesan` envelope and the `details { set, get }` shape.
3. Confirm authentication headers and the required `activeRoleId`.
4. Confirm error codes from `utils/errors.ts`.
5. Confirm idempotency requirements (`operationId`) and cursor pagination.

Never infer an endpoint from an old API table alone, and never change the
backend to fit a mobile guess.

## Common conventions

- API style: `POST /lesan` with `service`, `model`, `act` and `details`.
- Authentication: short-lived access token in the request header; rotating
  refresh token stored by the client; `activeRoleId` in authenticated `set`
  payloads.
- Timestamps: ISO-8601.
- Errors: stable codes such as `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`,
  `VALIDATION_FAILED`, `PUBLISHED_IMMUTABLE`, `QUOTA_EXCEEDED`,
  `DUPLICATE_OPERATION` and `AI_UNAVAILABLE`.
- Retryable writes: client-generated `operationId`; the server returns the
  original result for duplicates.
- Pagination: cursor by `_id`, not offsets, for learner-facing lists.
- Media: private by default; access through short-lived signed URLs.
- Offline: local mutations enter an outbox and sync through `sync.push` /
  `sync.pull`; published content remains server-authoritative.

## Shared vocabulary

Use the specification's terms consistently on both platforms:

- Learning path → course → module → lesson → block.
- Photo Lab, lab attempt, scene, controls, deterministic scoring.
- Practice assignment, practice submission, submission evidence.
- AI review, review status, skill evidence, mastery state.
- Note target types: lesson, lab, practice, photo, general.

## Future additions

When the iOS client starts, add platform-neutral documents here for:

- API request and response examples.
- Shared JSON fixtures used by contract tests on both platforms.
- Authentication and refresh sequence diagrams.
- Offline sync and conflict-resolution rules.
- Error and retry matrices.

Do not add generated client code or platform-specific build artifacts here.
