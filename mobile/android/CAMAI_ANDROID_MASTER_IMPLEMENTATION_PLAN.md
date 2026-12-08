# CAMAI Android — Master Implementation Plan

| Field | Value |
|---|---|
| **Title** | CAMAI Android — Master Implementation Plan |
| **Version** | 1.7 |
| **Date** | 2026-11-14 |
| **Status** | **PHASE 0 APPROVED / CLOSED (2026-11-10), VISUAL AUTHORITY UPDATED (2026-11-14).** D-01–D-19 are recorded in P0-12; P0-01–P0-12 are complete; the Phase 0 gate is approved by the product owner. `DESIGN.md` v1.0 replaces `DESIGN_SYSTEM.md` v1.3. **PHASE 1 IS NOT STARTED** and requires a separate written authorization. |
| **Scope** | Complete Android application: architecture, requirements, design integration, screens, components, backend integration, camera, learning, AI critique, profile, security, accessibility, testing, performance, release readiness, decisions, roadmap, risks. |
| **Platform** | Native Android — Kotlin 2.3.21, Jetpack Compose, Material 3, Hilt, Clean Architecture + MVVM/UDF. |
| **Repository root** | Repository root (current local checkout) |
| **Android project** | `mobile/android/` |
| **Reference images** | `mobile/android/ignoreAssets/sample.jpg` (main visual reference, 2026-11-14); older references remain historical |
| **Task class** | Documentation and planning only. No source, Gradle, resource, backend, skill, or environment change. |
| **Supersedes** | Visual authority: this plan now points to `DESIGN.md` v1.0, which supersedes and replaces `DESIGN_SYSTEM.md` v1.3 (removed 2026-11-14). This remains the central implementation guide; `docs/UI_IMPLEMENTATION_ROADMAP.md` remains the phase/decision source and is preserved. |

> **Visual-direction update (2026-11-14).** The product owner selected
> `ignoreAssets/sample.jpg` as the main visual reference and approved
> `mobile/android/DESIGN.md` v1.0 (Evergreen Glass) as the sole Android visual
> authority. `DESIGN_SYSTEM.md` was removed. References to `DESIGN_SYSTEM.md`
> and its section numbers below are historical planning references; use
> `DESIGN.md` (and its §17.3 legacy section map) as the current authority. The
> Evergreen tokens are the target; `core/designsystem` still contains the
> legacy amber baseline until a scoped migration lands.

## Source Documents

| # | Document | Role | Authority |
|---|---|---|---|
| 1 | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` | Product contract: what CAMAI is and must do | Highest for product behavior |
| 2 | This document (`mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`) | How Android is implemented and in what order | Highest for Android execution |
| 3 | `mobile/android/DESIGN.md` v1.0 | Visual language, tokens, component and screen specifications | Sole Android visual authority (approved 2026-11-14; replaces `DESIGN_SYSTEM.md` v1.3) |
| 4 | `back/` source (`src/**`, `models/**`, `utils/**`) | Actual backend capability and contracts | Highest for API truth |
| 5 | `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md` | Phase structure, decisions D-01–D-19, risks R-01–R-20 | Phase/decision source; Phase B corrected its English-only scope, D-03 state, and R-11 |
| 6 | `AGENTS.md` | Cross-project rules | Mandatory |
| 7 | `mobile/android/AGENTS.md` | Android rules | Mandatory |
| 8 | `mobile/shared/README.md` | Cross-platform contract notes | Contract reference |
| 9 | `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md`, `mobile/android/README.md` | Foundation baseline | Historical evidence |
| 10 | Dated root audits (`CAMAI_*_2026-11-08.md`, `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`) | Evidence snapshots | Historical only; verify against source |

## Change History

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-11-10 | Initial complete master implementation plan: Sections 1–25, decision register D-01–D-19, phase plan 0–9, backend capability verification, reference-image analysis, risks, progress, and implementation rules. |
| 1.1 | 2026-11-10 | Finalization pass: resolved D-03 (Persian font timing vs Phase 1) and D-16 (reduced-motion baseline vs optional override); added P0-12 to track all D-01–D-19; added the Phase 0 decision-coverage matrix and decision-gate rules; defined Phase 1 as design foundation only; added explicit deliverables to every phase; aligned dependencies, task IDs, and verification counts. No decision was approved. |
| 1.2 | 2026-11-10 | Design-documentation remediation. Product language set to English-only; removed Persian/RTL/Vazirmatn requirements. D-03 rewritten as the Latin/English font strategy. Created the authoritative P0-12 register for D-01–D-19; relabelled §20.2.1 as a coverage map. Added the decision crosswalk and phase crosswalk. Aligned Phase 1 scope with `DESIGN_SYSTEM.md` (including the mandatory reduced-motion baseline). No decision was approved. |
| 1.3 | 2026-11-10 | Phase B P0 correction. Recorded D-03 as approved for an English-only LTR initial release with the platform default font. Corrected the header version, P0-12 progress state, R-01–R-20 preservation claim, gallery gating, settings gating, English-only references, and machine-specific repository paths. No phase is approved. |
| 1.4 | 2026-11-10 | Phase 0 decision recording. Recorded D-01–D-04 as approved by the product owner on 2026-11-10, with rationale, scope consequences, dependencies, and evidence. D-01 records the owner's v1.2 approval target while noting the current v1.3 document. Phase 0 remains incomplete and Phase 1 is not authorized. |
| 1.5 | 2026-11-10 | D-01 approval addendum. Recorded the product owner's explicit 2026-11-10 approval of `DESIGN_SYSTEM.md` v1.3 as the official Android design authority, while preserving the original v1.2 approval. Updated the design-authority source row, D-01 evidence/note, P0-12 summary, Q-01, and stale approval wording. Phase 0 remains incomplete and Phase 1 is not authorized. |
| 1.6 | 2026-11-10 | **Phase 0 finalization.** Recorded D-05–D-19 with owner role, approval authority, decision date, evidence, scope consequence, dependencies, and reconsideration conditions. Approved D-05, D-06, D-07, D-14, D-15, D-16, D-17, D-18, and D-19; retained D-08 and D-11 as DEFERRED and D-09, D-10, D-12, and D-13 as BLOCKED. Completed P0-08, P0-09, P0-10, P0-11, and P0-12. **Phase 0 is approved/closed. Phase 1 is not started and is not authorized by this document.** |
| 1.7 | 2026-11-14 | Visual authority replaced. `DESIGN.md` v1.0 (Evergreen Glass) approved as the sole Android visual authority; `DESIGN_SYSTEM.md` v1.3 removed. Updated the source-document register, reference-image source, design-integration section, D-01/D-02 records, and implementation rules. Historical references to the retired document remain only as planning history; no phase is authorized. |

## Evidence and Truthfulness Rules

- Every backend claim in this document was checked against `back/src/`, `back/models/`, and `back/utils/` on 2026-11-10.
- Every Android claim was checked against the working tree on 2026-11-10.
- No build, test, lint, or runtime command was executed for this document. Anything requiring execution is labelled **NOT RUN** or **UNVERIFIED**.
- A capability is **Implemented** only when the act/model/validator exists and the client DTO/mapper/test exist. The Android client currently implements none of the product contracts, so no product feature below is marked Implemented end to end.
- Planned, partially available, blocked, and unverified capabilities are labelled explicitly. Missing APIs are never simulated.

## Status Vocabulary

| Label | Meaning |
|---|---|
| **Implemented** | Verified present in source and tested end to end on the stated platform |
| **Partially implemented** | Some real implementation exists; named gaps remain |
| **Planned** | Required behavior is defined but no implementation exists |
| **Blocked** | A required dependency (usually backend) is missing or unverified |
| **Unverified** | Source exists but the contract has not been validated for Android |
| **Deferred** | Intentionally out of the current horizon |
| **Approved** / **Pending approval** | Decision governance state. Unresolved decisions are **Pending approval** unless explicitly deferred or blocked. |
| **Recorded** | A decision has an owner, date, status, evidence, and scope consequence in the P0-12 register. |
| **Decision gate** | A phase or task may not start until every required decision is APPROVED, or is DEFERRED/BLOCKED with the affected feature explicitly excluded from scope. Phase 1 requires D-01–D-04; all four are APPROVED, but Phase 1 is not authorized. |
| **UI-READY** | Client foundation and backend contract are sufficient for a truthful UI |
| **PARTIALLY UNBLOCKED** | Some real contract exists; missing parts must be disabled or shown honestly |
| **BACKEND-BLOCKED** | Required backend capability is absent; the UI cannot be truthful |
| **DESIGN-BLOCKED** | A Phase 0/1 design decision is unresolved |

---

## Table of Contents

1. [Executive Overview](#1-executive-overview)
2. [Product Requirements](#2-product-requirements)
3. [Application Architecture](#3-application-architecture)
4. [Design System Integration](#4-design-system-integration)
5. [Reference Image Analysis](#5-reference-image-analysis)
6. [Screen Inventory and Navigation](#6-screen-inventory-and-navigation)
7. [Component Inventory](#7-component-inventory)
8. [Backend Integration](#8-backend-integration)
9. [Local Data and Storage](#9-local-data-and-storage)
10. [Camera and Photography Experience](#10-camera-and-photography-experience)
11. [Learning and Practice](#11-learning-and-practice)
12. [AI Photo Intelligence](#12-ai-photo-intelligence)
13. [Profile and Personalization](#13-profile-and-personalization)
14. [Security and Privacy](#14-security-and-privacy)
15. [Accessibility and Localization Readiness](#15-accessibility-and-localization-readiness)
16. [Testing Strategy](#16-testing-strategy)
17. [Performance and Reliability](#17-performance-and-reliability)
18. [Build and Release Readiness](#18-build-and-release-readiness)
19. [Open Decisions D-01 to D-19](#19-open-decisions-d-01-to-d-19)
20. [Complete Implementation Roadmap](#20-complete-implementation-roadmap)
21. [Progress Tracking](#21-progress-tracking)
22. [Risk Register](#22-risk-register)
23. [Open Questions and Deferred Work](#23-open-questions-and-deferred-work)
24. [Final Implementation Rules for OpenCode](#24-final-implementation-rules-for-opencode)
25. [Document Verification](#25-document-verification)

---

# 1. Executive Overview

## 1.1 What CAMAI Is

CAMAI is an AI-assisted photography learning and shooting platform. It teaches photography through an active loop: learn a concept, manipulate photographic variables, predict an outcome, solve a controlled challenge, complete a real-world practice assignment, submit evidence, receive evidence-based AI coaching, and watch skill progress accumulate.

The Android application is the primary learner client. It never connects to MongoDB, never holds backend secrets, and communicates only through the Lesan `POST /lesan` contract.

## 1.2 Main Objectives

| Objective | Product meaning | Android implication |
|---|---|---|
| Teach photography actively | Learning is doing, not passive video | Lesson renderer with interactive blocks, prediction, challenge, practice |
| Guide real shooting | Camera assistance that is understandable and honest | CameraX preview/capture plus locally bounded guidance signals |
| Make practice measurable | Assignments, submissions, EXIF, notes, deterministic scoring | Capture/import, upload, submission, challenge result |
| Coach with evidence | AI critique that separates evidence from interpretation | Read-only critique UI; no invented confidence, scores, or EXIF |
| Preserve progress | Exact resume position, evidence, mastery | Progress reads/resume; blocked until backend read act exists |
| Protect private media | Private by default, signed URLs, no continuous upload | Token/media discipline, no logging of signed URLs |
| Feel premium and photography-first | Adobe Lightroom-inspired Premium Dark, content-led | Fixed CAMAI palette, restrained chrome, photography leads |

## 1.3 Target Users

| User | Primary needs | Constraints |
|---|---|---|
| Beginner photographer | Learn exposure/composition, guided practice, encouraging critique | Needs clarity, low jargon, honest progress |
| Improving hobbyist | Structured curriculum, deliberate practice, skill evidence | Needs depth, history, comparison |
| Mobile-first learner | Short sessions, resume, offline-tolerant reading | Needs fast startup, clear state, no dead ends |
| Privacy-conscious user | Private photos, consent-based AI, deletion/export | Needs explicit consent and truthful data controls |

Reviewers, content editors, managers, and admins exist on the backend, but reviewer/admin workflows are **not** in the Android scope (D-11).

## 1.4 Main User Journeys

1. **First run → account → home.** Welcome → sign up/log in → session established → home with an honest first-lesson prompt.
2. **Learn → practice.** Catalog → lesson blocks → prediction/challenge → practice assignment → capture/import → submit → pending review.
3. **Shoot → learn.** Smart Camera → preview → capture → review → related lesson or practice.
4. **Review → improve.** Submission → AI review pending → critique with evidence → next suggested exercise → skill evidence.
5. **Return → resume.** Open app → home continue card → lesson at saved block (blocked until progress read/resume exists).
6. **Reflect → keep notes.** Any relevant detail screen → add note → note list from profile.
7. **Manage account.** Profile → settings → sign out; delete/export remain gated by backend evidence.

## 1.5 Core Features

| Area | Feature | Readiness |
|---|---|---|
| Identity | Register, login, refresh, logout, profile read/update, settings | PARTIALLY UNBLOCKED |
| Home | Continue learning, camera prompt, progress summary | PARTIALLY UNBLOCKED |
| Smart Camera | Preview, capture, controls, settings | UI-READY after a scoped CameraX task |
| Smart Camera guidance | Live scene signals and suggestions | BACKEND-BLOCKED / client pipeline absent |
| Learning | Paths, courses, modules, lessons, blocks | PARTIALLY UNBLOCKED |
| Progress/resume | Start/update/complete writes | Writes available; read/resume **BACKEND-BLOCKED** |
| Photo Lab | Lab attempts, events, deterministic scoring | PARTIALLY UNBLOCKED |
| Practice | Assignments, submission, media upload | PARTIALLY UNBLOCKED |
| AI Teacher | Read-only critique from verified review data | PARTIALLY UNBLOCKED |
| AI conversation | Follow-up dialogue | BACKEND-BLOCKED |
| Photo Library | List, detail, delete | BACKEND-BLOCKED |
| Notes | Create, read, update, delete, pin | UI-READY after client work |
| Profile | Identity, skills, achievements, stats | PARTIALLY UNBLOCKED |
| Settings | Language, notifications, privacy | PARTIALLY UNBLOCKED |
| Notifications | Read/mark read | Deferred (no delivery) |
| Offline/sync | Outbox, push/pull | Deferred; backend sync has known correctness issues |
| Account deletion | Request deletion | PARTIALLY UNBLOCKED with data-handling gaps |
| Data export | Export account data | BACKEND-BLOCKED |

## 1.6 Expected Application Experience

- **Photography-first:** photography, captured frames, and review evidence dominate; chrome recedes.
- **Premium Dark:** warm near-black surfaces, amber primary accent, restrained teal/slate secondary, generous spacing, precise typography, subtle motion.
- **Calm and tool-like:** one primary action per viewport, no engagement gamification, no decorative neon/glass/glow copied from unrelated apps.
- **Honest:** every empty, error, offline, pending, and blocked state tells the truth. No fabricated progress, scores, confidence, EXIF, or review status.
- **Resumable and predictable:** state survives rotation and process death; back behavior is consistent; unsaved work is protected.

## 1.7 Technical Development Philosophy

1. **Contract first.** Verify the backend act, validator, and response shape before building a screen.
2. **Truthful states.** Loading, empty, content, error, offline, pending, permission, and blocked states are part of the feature, not polish.
3. **Layer discipline.** UI → domain contracts; `:data`/`:core:network` own transport; `:domain` stays Android-free.
4. **Tokens only.** No hardcoded color, spacing, radius, type size, or duration in features.
5. **Small, reversible steps.** One scoped phase task at a time, with tests and an exit gate.
6. **No silent scope expansion.** No new dependency, module, SDK, or backend change without explicit approval.

---

# 2. Product Requirements

Notation: **Backend** = required Lesan acts/models; **Local** = device-side requirement; **States** use the order Loading / Empty / Content / Error / Offline. Acceptance criteria use stable IDs (`AC-<area>-<n>`).

## 2.1 Authentication and Account Access

| Attribute | Requirement |
|---|---|
| Purpose | Establish a secure session and identify the learner. |
| User interaction | Welcome → Sign up / Log in → inline validation → session established. Forgot password → reset. Session recovery on expired access token. |
| Expected behavior | Email/password sign-up and login, rotating refresh, logout, profile read, settings update. No social login (backend not verified). |
| Required data | `displayName`, `email`, `password`, optional `mobile`; access token, refresh token, user with `roles[].roleId`, `settings`. |
| Backend dependencies | `user.register`, `user.login`, `user.forgotPassword`, `user.resetPassword`, `session.refresh`, `session.logout`, `user.getMe`, `user.updateMe`, `user.updateSettings`. |
| Local dependencies | Keystore-backed encrypted token storage (D-18); authenticated HTTP interceptor; Lesan envelope client; session state holder. |
| Loading | Button progress, fields disabled, no layout jump. |
| Empty | Not applicable (forms). |
| Error | Field-level validation; form-level banner for network/auth failure; no raw error codes. |
| Offline | Sign-in requires network. If a valid session exists, allow read-only cached surfaces only where local persistence exists; otherwise show an honest offline gate. |
| Acceptance criteria | `AC-AUTH-1` No credential is logged or stored in plain storage. `AC-AUTH-2` Refresh rotation is handled exactly once per failure. `AC-AUTH-3` Logout clears tokens and authenticated state. `AC-AUTH-4` Expired session routes to sign-in without a fake authenticated screen. `AC-AUTH-5` All user-facing strings come from string resources. |

## 2.2 Onboarding and Welcome

| Attribute | Requirement |
|---|---|
| Purpose | Introduce CAMAI and route to sign-up/sign-in. |
| User interaction | Single primary CTA; secondary sign-in link; optional page indicators. |
| Expected behavior | Premium Dark, photography-led hero, no mocked feature claims. “Continue Offline” is **Deferred** until D-08 and backend sync are approved. |
| Required data | Product name, one-line value proposition, hero image. |
| Backend dependencies | None. |
| Local dependencies | Navigation; no persistence except a first-run flag if approved. |
| Loading / Empty | Instant static; no empty state. |
| Error | Not applicable. |
| Offline | Fully usable (static). |
| Acceptance criteria | `AC-ONB-1` One primary CTA. `AC-ONB-2` No “Continue Offline” unless D-08 approved. `AC-ONB-3` Hero image has a text alternative or is decorative. |

## 2.3 Home Dashboard

| Attribute | Requirement |
|---|---|
| Purpose | Answer: what to continue, what to shoot, how am I progressing. |
| User interaction | Continue card, camera prompt, one recommended lesson, skill summary, recent note. |
| Expected behavior | Real data only. Without history, show “Start your first lesson”, not an empty ring. |
| Required data | Display name/time greeting; lesson progress read/resume; recommendations; skill progress; recent note. |
| Backend dependencies | `lessonProgress.start/update/complete` (writes), resume **missing**; `recommendation.getNext`; `skillProgress.getOverview`; `note.gets`. |
| Local dependencies | Session/profile cache; connectivity state. |
| Loading | Skeletons matching the card layout; keep prior content during refresh. |
| Empty | First-lesson prompt; no fabricated progress. |
| Error | Inline retry per section; sections fail independently. |
| Offline | Show cached identity and honest “unavailable while offline” for remote sections. |
| Acceptance criteria | `AC-HOME-1` Continue card appears only with real progress. `AC-HOME-2` Only one amber-emphasised element. `AC-HOME-3` No destination-card wall. `AC-HOME-4` Partial failures do not blank the screen. |

## 2.4 Smart Camera (Preview and Capture)

| Attribute | Requirement |
|---|---|
| Purpose | Real camera experience for shooting and evidence capture. |
| User interaction | Preview, tap-to-focus, exposure compensation, pinch zoom, flash, timer, grid, aspect ratio, shutter, switch camera, gallery entry (disabled until D-09 resolves). |
| Expected behavior | Stable lifecycle-bound preview; capture with correct orientation; controls limited to device capability. |
| Required data | Camera capability set; captured image; optional EXIF summary; storage destination. |
| Backend dependencies | None for preview/capture. Upload is a separate practice flow. |
| Local dependencies | CameraX, `CAMERA` permission, temp file policy, lifecycle owner, executor discipline. |
| Loading | “Initialising camera” with cancel/back; never a frozen black screen without explanation. |
| Empty | Permission-not-granted state with rationale and Open settings. |
| Error | Camera unavailable, bind failure, capture failure, storage failure — each actionable. |
| Offline | Fully functional; capture is local. Uploads wait for a verified contract. |
| Acceptance criteria | `AC-CAM-1` Permission requested at point of use with graceful denial. `AC-CAM-2` No continuous upload or background capture. `AC-CAM-3` Provider/executor disposed. `AC-CAM-4` Orientation and mirroring correct. `AC-CAM-5` Unsupported controls hidden or disabled. |

## 2.5 Camera Settings

| Attribute | Requirement |
|---|---|
| Purpose | Control only behaviors that exist. |
| User interaction | Grid default, guidance toggle (if guidance exists), original-capture retention (D-17 pending), lens preference only where supported and a contract exists. |
| Expected behavior | No dead setting. Persist locally; server sync only if a contract exists. Retention and lens rows are omitted or disabled until their decisions/contracts exist. |
| Required data | Local preferences; device capability. |
| Backend dependencies | None verified for camera preferences (`user.updateSettings` covers language/notifications/privacy only). |
| Local dependencies | DataStore (declared, not wired). |
| Loading / Empty | Instant; no empty state. |
| Error | Writes fail safely; revert toggle and explain. |
| Offline | Fully functional. |
| Acceptance criteria | `AC-CAMSET-1` Every setting changes behavior. `AC-CAMSET-2` Retention default follows D-17. `AC-CAMSET-3` Guidance toggle shows “No guidance available” honestly. |

## 2.6 Learning Catalog

| Attribute | Requirement |
|---|---|
| Purpose | Discover curriculum by path → course → module → lesson. |
| User interaction | Search, filter chips, module sections, lesson cards, resume card when real. |
| Expected behavior | Curriculum order; locked lessons remain readable with prerequisite explanation. |
| Required data | `learningPath.gets`, `course.gets`, `module.gets`, `lesson.gets`, optional `lab.gets`. |
| Backend dependencies | Content CRUD/publish exists; seed data and latest-version semantics **unverified**. |
| Local dependencies | Pagination by `_id` cursor; cached catalog optional and approval-gated. |
| Loading | Skeleton cards per module. |
| Empty | “No lessons available yet”, no invented catalog. |
| Error | Retry; keep prior content. |
| Offline | Cached catalog only if persistence is approved; otherwise honest unavailable state. |
| Acceptance criteria | `AC-CAT-1` Modules in curriculum order. `AC-CAT-2` Search matches title/skill, not unpublished body. `AC-CAT-3` No fabricated progress. |

## 2.7 Lesson Detail and Lesson Player

| Attribute | Requirement |
|---|---|
| Purpose | Teach a concept through ordered block types and resume. |
| User interaction | Read blocks, interact with demo, make a prediction before reveal, open challenge/lab, create practice, add note, continue. |
| Expected behavior | Content-driven renderer; progress reflects resume position; completion ≠ mastery. |
| Required data | `lesson.get` with blocks; module/prerequisite skills; lab/challenge links; progress writes. |
| Backend dependencies | `lesson.get`, `lab.get`, `labChallenge.get`, `practiceAssignment.createFromLesson`, `lessonProgress.start/update/complete`, `note.add`. Resume read **missing**. |
| Local dependencies | Block renderer state; prediction state; small UI state saveable; no I/O in composition. |
| Loading | Reading-column skeleton. |
| Empty | “Lesson content unavailable” (never invented text). |
| Error | Per-block error isolation; retry. |
| Offline | Only if content persistence is approved; otherwise honest unavailable. |
| Acceptance criteria | `AC-LESSON-1` Block types render from content, not hardcoded. `AC-LESSON-2` Prediction requires choice before reveal. `AC-LESSON-3` Resume is not claimed until the read act exists. `AC-LESSON-4` 640dp max reading measure. |

## 2.8 Photo Lab

| Attribute | Requirement |
|---|---|
| Purpose | Experiment with deterministic photographic variables. |
| User interaction | Adjust shutter/aperture/ISO/focal length/distance; reset; compare; predict; challenge. |
| Expected behavior | Deterministic local simulation; server scoring matches the Android engine for submitted attempts. AI never decides numeric correctness. |
| Required data | `lab.get`, `labScene.get`, `labAttempt.add/get/gets/complete`, `labEvent.addBatch`, `labResult.gets`. |
| Backend dependencies | Acts exist; no explicit session state machine; version semantics need verification. |
| Local dependencies | Deterministic engine + test vectors; controlled state; no server round-trip per slider. |
| Loading | Scene initialization. |
| Empty | Lab has no scene → explain and disable start. |
| Error | Engine/scene failure → retry; never fake a result. |
| Offline | Labs are local-first; completion sync is Deferred until the contract is verified. |
| Acceptance criteria | `AC-LAB-1` Deterministic test vectors pass on client and match backend. `AC-LAB-2` Reset to canonical state. `AC-LAB-3` No fabricated score scale or threshold (D-14). |

## 2.9 Practice Assignments and Submission

| Attribute | Requirement |
|---|---|
| Purpose | Convert lessons into real-world photographic evidence. |
| User interaction | Read brief/constraints, capture or import, review, add note, submit, track upload/review. |
| Expected behavior | Local validation, EXIF extraction where available, private upload, idempotent submission. |
| Required data | Assignment, media file, note, `operationId`, consent. |
| Backend dependencies | `practiceAssignment.gets/get/createFromLesson`, `file.requestUpload/completeUpload`, `practiceSubmission.submit/get/gets`, `aiReview.getForAssignment`. |
| Local dependencies | File picker/capture, image validation, EXIF reader, upload progress, draft preservation. |
| Loading | Per-file upload progress; submit disabled until ready. |
| Empty | No assignments → honest empty state. |
| Error | `MEDIA_UPLOAD_FAILED` distinct retry; other errors mapped by stable code. |
| Offline | Draft preserved; submission not claimed offline unless a verified sync contract exists. |
| Acceptance criteria | `AC-PRAC-1` `operationId` reused across retries. `AC-PRAC-2` Consent required before AI review; explain why. `AC-PRAC-3` Draft survives failure/process death where feasible. `AC-PRAC-4` No score before backend returns one. |

## 2.10 Challenges and Deterministic Results

| Attribute | Requirement |
|---|---|
| Purpose | Test understanding with scored tasks. |
| User interaction | Start, attempt, submit answer, view deterministic result and explanation. |
| Expected behavior | Challenge states: DRAFT → AVAILABLE → IN_PROGRESS → SUBMITTED → SCORED → COMPLETED (or NEEDS_RETRY). |
| Required data | `labChallenge`, `labAttempt`, `labResult`, attempt payload. |
| Backend dependencies | Acts exist; state machine is client-planned and must align with backend scoring. |
| Local dependencies | Deterministic result rendering; explanation text from content. |
| Loading / Empty / Error | Pending result, no challenge, scoring failure with retry. |
| Offline | Local deterministic challenges may run offline; persistence/sync Deferred. |
| Acceptance criteria | `AC-CHAL-1` Explicit states, no skipped state. `AC-CHAL-2` Score denominator shown; threshold backend-defined. `AC-CHAL-3` AI commentary separated from numeric correctness. |

## 2.11 AI Photo Critique (AI Teacher)

| Attribute | Requirement |
|---|---|
| Purpose | Coaching based on submitted evidence and context. |
| User interaction | Open critique from submission; read summary, strengths, issues, evidence, actions, next exercise. |
| Expected behavior | Render only validated backend fields. No conversation, no confidence percentage unless the contract defines it. |
| Required data | `aiReview.getForAssignment` / `aiReview.gets` result: summary, strengths, issues, evidence, actions, nextExercise, confidence (if present), modelVersion, promptVersion. |
| Backend dependencies | Acts exist; Android DTO **UNVERIFIED**; conversation missing; reviewer decisions missing. |
| Local dependencies | Evidence image loading via signed URL; text alternatives. |
| Loading | Queued/running state with honest pending copy; keep the submission context visible. |
| Empty | No review yet or empty result → honest state, not “great photo”. |
| Error | Unavailable (`AI_UNAVAILABLE`), quota (`QUOTA_EXCEEDED`), invalid result, retry. |
| Offline | Critique requires network; do not claim offline AI. |
| Acceptance criteria | `AC-AI-1` No fabricated score/confidence/EXIF. `AC-AI-2` Pending is not success. `AC-AI-3` Retry is explicit and policy-bound. `AC-AI-4` Mock-provider output is never presented as real (R-12). |

## 2.12 Photo Library and Photo Detail

| Attribute | Requirement |
|---|---|
| Purpose | Revisit submitted photographs and their learning context. |
| User interaction | Grid, search/filter, open detail, view EXIF/assignment/review/notes, delete. |
| Expected behavior | **Not buildable truthfully today.** No list or delete act exists for submissions/media by learner. |
| Required data | A learner media list + detail + delete contract. |
| Backend dependencies | **Missing**: list, delete. Signed URLs exist. |
| Local dependencies | Adaptive grid shell; image loader (not approved). |
| Loading / Empty / Error | Grid skeleton; honest empty; error retry. |
| Offline | Not claimed. |
| Acceptance criteria | `AC-LIB-1` Screen stays **BLOCKED** until list/delete acts exist. `AC-LIB-2` If a reduced read-only variant is approved, no delete/review/skill claims. `AC-LIB-3` Signed URLs never logged. |

## 2.13 Profile, Progress, and Achievements

| Attribute | Requirement |
|---|---|
| Purpose | Identity, learning evidence, mastery, achievements, account actions. |
| User interaction | Header, one headline skill ring, skill rows, stats, achievements, notes entry, settings, sign out, delete/export. |
| Expected behavior | Real values only; no streak or engagement metric. |
| Required data | `user.getMe`, `skillProgress.get/getOverview/gets/getHistory`, `userAchievement.gets`, `note.gets`. |
| Backend dependencies | Present; achievements may be unseeded; skill catalog has no act. |
| Local dependencies | Session/profile cache; image loader for avatar. |
| Loading / Empty / Error | Skeleton; no achievements → honest empty; per-section retry. |
| Offline | Cached identity only; progress read requires network. |
| Acceptance criteria | `AC-PROF-1` No invented stats. `AC-PROF-2` One headline ring; rows for the rest. `AC-PROF-3` Mastery labels use backend-provided state. |

## 2.14 Notes

| Attribute | Requirement |
|---|---|
| Purpose | Personal photography notebook attached to learning targets. |
| User interaction | Create, edit, delete, pin, search, filter; add note from detail screens. |
| Expected behavior | Target type/target ID always visible; body preserved; idempotent operation ID. |
| Required data | `targetType`, optional `targetId`, `body`, `isPinned`, `operationId`. |
| Backend dependencies | `note.add/gets/update/remove` implemented. No `note.get`; no restore; no attachments. |
| Local dependencies | Editor state; optional cache only if approved. |
| Loading | List skeleton; save progress. |
| Empty | “No notes yet” with one action. |
| Error | Save failure preserves draft; delete failure restores row. |
| Offline | Readable/editable only if persistence exists; otherwise explain. |
| Acceptance criteria | `AC-NOTE-1` CRUD against the real contract. `AC-NOTE-2` Pin state correct. `AC-NOTE-3` No note without visible context. |

## 2.15 Settings and Account Management

| Attribute | Requirement |
|---|---|
| Purpose | Control real preferences and account lifecycle. |
| User interaction | Language (display-only English; no selector), notifications and privacy consent only where behavior exists, system reduced motion, about, sign out, delete account; export disabled. Camera/learning rows are gated as listed below. |
| Expected behavior | No dead setting. Rows without behavior are omitted or disabled with an explanation. Export is disabled until an act exists. Delete shows honest consequence. |
| Gated settings | Download over Wi-Fi (D-08 deferred), reminder (no delivery implementation), original-capture retention (D-17 pending), lens preference (no camera contract), reduced-motion override (D-16 pending), export (D-13 blocked), language selector (out of scope). |
| Required data | `settings.language`, notifications, privacy (`aiProcessingConsent`, `analyticsConsent`). |
| Backend dependencies | `user.updateSettings`, `user.deleteMe`; export **missing**. |
| Local dependencies | DataStore for local-only settings; sign-out clears secure storage. |
| Loading / Empty / Error | Toggle rollback on failure; delete confirmation; export disabled. |
| Offline | Local-only settings work; server settings require network. |
| Acceptance criteria | `AC-SET-1` Each visible setting has behavior. `AC-SET-2` Export disabled until act exists. `AC-SET-3` Delete confirmation names the consequence and data-handling gaps. |

## 2.16 Notifications and Offline Sync

| Attribute | Requirement |
|---|---|
| Purpose | Surface review readiness, reminders, achievements; synchronize queued work. |
| User interaction | Read/mark read; background sync (future). |
| Expected behavior | Notifications are **Deferred** (no delivery); sync is **Deferred** until correctness is verified. |
| Required data | `notification.gets/markRead/markAllRead`; `sync.push/pull`. |
| Backend dependencies | Present but incomplete; no push delivery; sync known correctness issues. |
| Local dependencies | WorkManager/Room declared but not wired. |
| Loading / Empty / Error / Offline | Deferred scope; do not claim. |
| Acceptance criteria | `AC-SYNC-1` No offline badge, queued-sync claim, or guest mode until a verified contract exists. |

---

# 3. Application Architecture

## 3.1 Verified Current State

| Area | Verified implementation | Status |
|---|---|---|
| Language/toolchain | Kotlin 2.3.21, AGP 9.5.1 (built-in Kotlin), KSP 2.3.13, Gradle 9.9.0 | Implemented |
| UI | Compose BOM 2026.09.00, Material 3, single `MainActivity`, `enableEdgeToEdge()` | Implemented |
| Navigation | Navigation Compose **2.10.2**, `CamaiNavHost`, sealed `CamaiDestination` | Implemented (scaffold) |
| DI | Hilt 2.60.1; `@HiltAndroidApp`; `@HiltViewModel`; `@Binds`/`@Provides` | Implemented (foundation) |
| Networking | Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization 1.12.0, `NetworkClientFactory`, `ApiErrorMapper`, `safeApiCall`, Lesan envelope client | Implemented (foundation) |
| Lesan envelope | `LesanRequest`/`LesanClient` with service/model/act/details, Bearer token, stable `AppError.Api` codes; auth/refresh and fixtures pending | Implemented (client) |
| Auth/token storage | Not implemented | Planned |
| Camera | `:core:camera` contains only `CameraMode`; CameraX declared but not wired; module not in `:app` dependencies | Planned |
| Persistence | Room/DataStore declared, not wired | Deferred |
| Design system | `CamaiTheme`, partial `Color.kt`, partial `Type.kt`, `CamaiSpacing`, `CamaiShapes`, `CamaiScreen`, `CamaiButton` | Partially implemented |
| Screens | Home partial; 7 placeholders | Partially implemented |

## 3.2 Module Graph (Verified)

```text
:app
 ├── :core:common
 ├── :core:designsystem
 ├── :domain
 └── :data
      ├── :domain
      ├── :core:network ──> :core:common
      └── :core:common

:core:camera   (exists; not a dependency of :app)
:domain       (Kotlin JVM; coroutines only)
```

Rules:

- `:domain` is Android-free. `AppResult`/`AppError` live in `:core:common`, not `:domain`.
- Only `:data` and `:core:network` know HTTP.
- Feature UI depends on domain contracts, never Retrofit/OkHttp/Room.
- No feature-to-feature dependencies.
- `:app` wires DI and navigation; it must not accumulate feature business logic.
- `:core:camera` must be wired through an approved scoped task and consumed behind a boundary.

## 3.3 Layering and Responsibilities

| Layer | Owns | Must not own |
|---|---|---|
| UI (routes + screens) | Rendering, events, local UI state | HTTP, persistence, business policy |
| ViewModel | UI state reduction, event handling, one-shot effects | `Context`, Android framework objects, direct Retrofit |
| Domain | Pure models, repository interfaces, use cases | Android, Hilt, Retrosit/Room |
| Data | Repository implementations, DTOs, mappers, Hilt bindings | UI policy |
| Network | Lesan envelope, Retrofit/OkHttp, auth interceptor, error mapping | Feature business rules |
| DI | Wiring near the owning layer | Service locator/globals |

## 3.4 Architecture Patterns

- **MVVM + UDF:** immutable state flows down, events flow up. One ViewModel per screen.
- **Route/screen split:** route injects the ViewModel and collects `StateFlow`; screen is stateless and previewable.
- **Sealed state:** `Loading`, `Content`, `Empty`, `Error` (plus `Offline`/`Pending` where real). Simple screens may use an immutable data class.
- **Use cases:** only for shared, policy-bearing, multi-repository, or independently testable logic. No pass-through use case per repository call.
- **Repository pattern:** domain interface; data implementation; DTO mapping at the data boundary.
- **One-shot effects:** `Channel`/configured `SharedFlow`, never consumable boolean state.

## 3.5 Navigation

- Keep Navigation Compose 2.10.2. Do **not** add Navigation 3 (D-05).
- Single source of truth for destinations. Current routes: `auth`, `home`, `smart_camera`, `learning`, `practice`, `photo_lab`, `ai_teacher`, `profile`; `photo_library` is planned and backend-gated.
- Arguments are IDs/primitives, never serialized domain objects or ViewModels.
- Back behavior, state restoration, and deep-link validation are Phase 3 acceptance criteria.
- Auth lives outside the authenticated shell; no partial authenticated state.

## 3.6 State Management

- `StateFlow<UiState>` from ViewModels; mutable source private; atomic updates.
- Collect only at the route with `collectAsStateWithLifecycle()`.
- `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)` for derived flows.
- `SavedStateHandle` for navigation arguments and small recoverable state only.
- Keep prior content visible during refresh; never blank the screen for a refresh.

## 3.7 Coroutines and Flow

- `viewModelScope` for ViewModel work; lifecycle-aware collection for UI.
- No `GlobalScope`, main-thread `runBlocking`, or unstructured launches.
- Rethrow `CancellationException`.
- Inject dispatchers where non-main work is required.
- Use `callbackFlow` with `awaitClose` for callback APIs (existing connectivity pattern).
- No unnecessary `withContext(Dispatchers.IO)` around already main-safe calls.

## 3.8 Error Handling

Current boundary: `safeApiCall` in `:core:network` maps to `AppError`.

| Current `AppError` variant | Gap |
|---|---|
| `NetworkUnavailable` | No stable-code mapping |
| `Http(code, message)` | Does not parse the backend `AppError` code/message |
| `Serialization` | No envelope validation |
| `Unknown` | No retryability |

Required extension (planned for Phase 4 or a separately approved `:core:network` task before Phase 4; not Phase 1 work):

- Add a Lesan envelope decoder and a stable-code mapper for `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `VALIDATION_FAILED`, `PUBLISHED_IMMUTABLE`, `QUOTA_EXCEEDED`, `DUPLICATE_OPERATION`, `AI_UNAVAILABLE`, `MEDIA_UPLOAD_FAILED`.
- Map by stable code, not only HTTP status.
- `MEDIA_UPLOAD_FAILED` must be distinct and retryable through its own path.
- Never surface internal codes to users.

## 3.9 Logging and Configuration

- Logging: debug-only metadata logging exists in `NetworkClientFactory` via `RedactingHttpLogger` (method, origin, status, duration only; `NONE` in release). Headers, bodies and query parameters are never logged.
- Required: keep `Authorization`, `token`, refresh tokens, signed URLs, storage keys, email/mobile, and note bodies out of any log/crash report.
- Configuration: API base URL via `BuildConfig.API_BASE_URL`, default `http://10.0.2.2:1405/`, override with `-Pcamai.api.baseUrl`.
- No secrets in source, resources, `BuildConfig`, or logs.
- Cleartext is debug-only, restricted to `10.0.2.2`, `localhost`, `127.0.0.1`.

## 3.10 Feature Module Strategy

- Current `:app`-centric structure is acceptable for the scaffold.
- Add `:feature:*` modules only when a real, contracted feature has enough surface to justify isolation (D-19).
- When added: `:feature:auth`, `:feature:home`, `:feature:smartcamera`, `:feature:learning`, `:feature:practice`, `:feature:photolab`, `:feature:aiteacher`, `:feature:profile` are candidate names, not commitments.
- Feature modules depend on `:domain`, `:core:designsystem`, `:core:common`; not on `:data`.
- Update `settings.gradle.kts`, the version catalog if needed, the module graph, docs, and tests in the same change.

---

# 4. Design System Integration

`mobile/android/DESIGN.md` v1.0 is the sole Android visual authority, approved on 2026-11-14 (superseding `DESIGN_SYSTEM.md` v1.3). This section defines how to apply it; it does not replace it. Where this document and `DESIGN.md` differ on visual detail, `DESIGN.md` wins. Where either conflicts with `AGENTS.md` (for example dynamic color), `AGENTS.md` wins.

## 4.1 Evergreen Glass Visual Direction

- Photography-first, content-led surfaces; restrained chrome.
- Deep forest-green, low-noise backgrounds; sage-lime primary; sage and eucalyptus secondary; cream text.
- Editorial serif (Playfair Display) at display/title sizes only; Inter for body, labels, data, and controls.
- Glass only over photography or chrome, at most two layers per screen, always with a strong fill or scrim behind text.
- High-contrast imagery, generous spacing, precise typography, subtle motion.
- Professional, calm, gallery-like, and tool-like; never a generic template, plant-shop pastiche, playful shell, or copied e-commerce/space/banking aesthetic.
- Rejected patterns: neon glow, glass on every surface, purple/blue cosmic gradients, decorative 3D icons, copied bottom-nav chrome, gradient text everywhere.

## 4.2 Token Application (Verified Values)

Primitive tokens in `core/designsystem/.../theme/Color.kt`:

| Token | Value |
|---|---|
| `CamaiAmber` | `#F2A33A` |
| `CamaiAmberSoft` | `#FFE2B8` |
| `CamaiInk` | `#2A1A00` |
| `CamaiSlate` | `#5B6B7A` |
| `CamaiTeal` | `#3D7A73` |
| Light surface / onSurface | `#FFFBF5` / `#1E1B16` |
| Light surfaceVariant / onSurfaceVariant | `#EDE2D6` / `#5B5249` |
| Light outline | `#8A8178` |
| Dark primary amber | `#FFC46B` |
| Dark amberContainer | `#4A3315` |
| Dark surface / onSurface | `#141210` / `#EDE7DF` |
| Dark surfaceVariant / onSurfaceVariant | `#2B2723` / `#C9C0B6` |
| Dark outline | `#948B82` |

Spacing (`CamaiSpacing`): `Xxs 2`, `Xs 4`, `Sm 8`, `Md 16`, `Lg 24`, `Xl 32`, `Xxl 48` dp.
Shapes (`CamaiShapes`): `extraSmall 4`, `small 8`, `medium 12`, `large 20`, `extraLarge 28` dp.
Typography (current, 8 roles): `displaySmall 36/44 SemiBold`, `headlineMedium 28/36 SemiBold`, `titleLarge 22/28 SemiBold`, `titleMedium 18/24 SemiBold`, `bodyLarge 16/24 Normal`, `bodyMedium 14/20 Normal`, `bodySmall 12/16 Normal`, `labelLarge 14/20 Medium`.

## 4.3 Required Design-System Work (Phase 1)

- Complete all M3 color roles used by the UI, including surface containers, inverse roles, scrim, and outline variants.
- Add extended success/warning/information roles via `CamaiExtendedColors`; no ad-hoc screen colors.
- Complete the 15-role type scale plus documented extensions; no raw `sp` in features.
- Add elevation, motion, and icon-size tokens, plus the mandatory reduced-motion baseline defined in `DESIGN_SYSTEM.md` §13.4 (system setting source, `CamaiMotion` API, duration table, static alternatives, and tests).
- Keep the 4dp base grid and 8dp rhythm.
- Add a token gallery with light, dark, and 200% font previews. The product is English LTR only, so no RTL preview is required.
- Record measured contrast ratios for changed tokens.

## 4.4 Material 3 Integration

- Use `MaterialTheme.colorScheme.*`, CAMAI typography, and CAMAI shapes.
- Use tonal elevation and surface roles, not arbitrary shadows.
- Do not enable Material You dynamic color.
- Do not replace the CAMAI palette with M3 baseline defaults.
- Preserve the defined light scheme but treat the dark, photography-oriented presentation as primary.

## 4.5 Iconography

- Per-icon Material Symbols Outlined vector drawables; no `material-icons-extended` dependency (D-04).
- Current dependency provides `material-icons-core` only; `Icons.AutoMirrored.Filled.ArrowBack` is used in `CamaiScreen`.
- Icon sizes, stroke/weight consistency, and the one-family policy follow `DESIGN_SYSTEM.md` §8. Directional icons use explicit glyphs; no RTL mirroring is required.
- Purely decorative icons use `contentDescription = null`; meaningful icons describe the action.

## 4.6 Component Governance

- `:core:designsystem` is the single source of truth for visual primitives.
- Promote a component only when shared by two or more features or semantically justified.
- Every component: `modifier: Modifier = Modifier` last, tokens only, immutable inputs, event callbacks, previews, accessibility semantics.
- No feature-specific component promoted prematurely.

## 4.7 Motion

- Use the smallest API: `animate*AsState`, `AnimatedVisibility`, `AnimatedContent`, `rememberTransition`, `Animatable`.
- Motion communicates state; no decorative loops.
- Respect reduced motion. The system setting is the baseline and is mandatory in Phase 1; an in-app override is omitted unless D-16 is approved. The implementable contract is `DESIGN_SYSTEM.md` §13.4.
- No animation that blocks input or delays critical feedback.

## 4.8 Dynamic Color Policy

Dynamic color is **disabled**. Fixed CAMAI color schemes are authoritative. Any request to enable it requires an explicit design task and approval; it is not a side effect of another change.

## 4.9 Product Language and Localization Readiness

The product language is **English only (LTR)**. Persian localization, RTL implementation, RTL testing, and Persian-specific typography are out of scope and must not be implemented. Layouts use `start`/`end` and string resources so a future localization decision remains possible, but no localization infrastructure is added now. Typography follows the Latin/English font strategy in `DESIGN_SYSTEM.md` §5.2 and decision D-03.

---

# 5. Reference Image Analysis

Official reference directory (permanent, external, not in the repository; path recorded in the original analysis outside this document):

All eight images were opened and visually inspected on 2026-11-10. They are **visual guidance**, not permission to reproduce copyrighted interfaces. Do not move, rename, edit, copy into the repo, or delete them. Future implementation sessions must re-open the relevant image before implementing the mapped screen.

## 5.1 Per-Image Analysis

### 5.1.1 `1137149beec7ae87aa55494f258ed2a2.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | Four-screen plant-commerce concept: welcome, home, product detail, cart. Deep green/near-black, frosted glass panels, soft blur, large radii, elegant serif display headings. |
| Layout | Full-bleed photo backgrounds with gradient scrims; centered glass card; single pill CTA; search pill; hero promo card; horizontal product cards; bottom sheet on detail; quantity steppers. |
| Color usage | Deep forest green surfaces, pale sage/cream text, single soft-green accent; low saturation, high tonal cohesion. |
| Typography | Elegant serif display + clean sans body; generous line height; small utility labels. |
| Component style | Glass cards with thin light borders, pill buttons, circular floating icon buttons, 5-item bottom nav with active pill, icon category chips. |
| Photography elements | Full-bleed plant photography is the hero; chrome sits over imagery with scrims. |
| CAMAI opportunities | Welcome/Onboarding (full-bleed photography + one CTA), Smart Camera over-photography chrome, Photo Detail (immersive viewer + glass metadata sheet), Learning Catalog hero. |
| Adapt, not copy | Keep photography-led immersion and one-CTA discipline; replace green/sage with CAMAI Ink/Amber; reduce glass blur; no commerce/cart patterns. |

### 5.1.2 `17b8dc07b0845e437e14b49e271c03a7.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | “Explore Beyond” Saturn astronomy screen. Deep navy/cosmic gradients, luminous purple/blue accents, glass stat panels, left vertical selector, 5-item bottom nav. |
| Layout | Large hero subject; left rail-style selector; right title/description; 3-up stat cards; wide media card with pill filters; horizontal moon cards; mission highlight; bottom nav. |
| Color usage | Near-black navy, purple/blue glow, cyan highlights, white text; strong accent-on-dark contrast. |
| Typography | Bold geometric sans display; small uppercase labels; compact metadata. |
| Component style | Glass cards with luminous borders, pill chips, circular icons, glowing active nav, stat tiles with icon+value+subtext. |
| Photography elements | Large-scale imagery dominates; text panels float over the scene. |
| CAMAI opportunities | Home dashboard stat tiles, Smart Camera suggestion card, Photo Lab result panels, AI critique evidence cards. |
| Adapt, not copy | Adopt stat-tile hierarchy and evidence-forward cards; reject cosmic gradients, purple glow, and neon borders. Use CAMAI amber/teal at low intensity. |

### 5.1.3 `1e0b278a1061ea848206d046a71a356a.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | 12-screen finance/data-app moodboard (light and dark variants), glowing 3D icon tiles, cyan/blue accents, charts, profile/settings/messages/notifications. |
| Layout | Onboarding, profile header, settings groups, message list, notification list with stat cards, data-insight charts, card carousels, elevated circular center nav action. |
| Color usage | White/ice-blue light mode; deep navy dark mode; cyan/blue accent; soft glows. |
| Typography | Clean sans, bold numeric emphasis, small labels. |
| Component style | Rounded glass tiles, floating 3D icons, segmented controls, chart cards, list rows with trailing chips, center-action bottom nav. |
| Photography elements | Minimal; 3D renders substitute for photography. |
| CAMAI opportunities | Progress/skill stat cards, profile settings rows, notification list structure, chart rhythm for skill history. |
| Adapt, not copy | Adopt stat-card and settings-group organization; reject 3D icons, blue glow, and generic fintech visual language. |

### 5.1.4 `4133975265de53cd98c68d815a3a4c3a.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | Four-screen car marketplace “AutoHub”: welcome, home, car detail, search results. Dark navy, luminous blue accents, glass cards, full-bleed car photography. |
| Layout | Full-bleed hero with glow and gradient CTA; search bar; hero promo; 5-up quick-action icon row; brand circles; category cards; spec tiles (range/top speed/0-100/power); about card with check rows; price + CTA; filter chips + sort + result cards. |
| Color usage | Deep navy/black, electric blue accent, white text, subtle cyan highlights. |
| Typography | Bold sans display, compact labels, large numeric specs. |
| Component style | Glass cards, pill filters, icon tiles, spec grid, check-list rows, bottom nav. |
| Photography elements | Product photography as hero; dark reflective surfaces. |
| CAMAI opportunities | Camera Settings quick-action row, lesson spec/metadata tiles, practice brief cards, search/filter patterns for catalog. |
| Adapt, not copy | Adopt spec-grid clarity and filter chips; replace blue with amber/teal; no automotive glow or chrome. |

### 5.1.5 `663dcb04b76385793b0b5285c7c9b960.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | Single-screen “LUNA” sleep tracker. Deep purple cosmic scene, serif display, glowing gradient score ring, 4 stat tiles, waveform chart, two action cards, 5-item bottom nav. |
| Layout | Hero illustration; pill action; large score card with circular ring and explanation; 4-up stat tiles with deltas; chart card; two half-width action cards; bottom nav. |
| Color usage | Near-black violet, purple/blue glow, gradient ring, white text. |
| Typography | Elegant serif display + clean sans body; large metric numerals. |
| Component style | Glass cards, gradient ring, icon stat tiles, soft glow, rounded pills. |
| Photography elements | Illustrated night scene, not photography. |
| CAMAI opportunities | Skill progress ring, 4-up stat tiles, chart card rhythm, two-up action cards on Profile/Home. |
| Adapt, not copy | Adopt the ring + stat-tile hierarchy; reject cosmic imagery, purple gradient, glow, and gamified score framing. |

### 5.1.6 `81a883bcdbe7ed3f3045d0f0d0cdaf29.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | Weather screen. Full-bleed dramatic sky photograph, big serif greeting, huge temperature, glass alert chip, 4-stat row, hourly carousel, line chart with segmented control, 7-day carousel, floating glass bottom nav. |
| Layout | Immersive hero photo; greeting + quote; alert chip; dominant metric; stat row; horizontal hourly cards (active card emphasized); chart; horizontal forecast cards; floating nav. |
| Color usage | Deep blue-gray photo with white text, translucent dark glass, cyan accent; strong scrim for legibility. |
| Typography | Large serif greeting, oversized numeric, clean sans labels. |
| Component style | Glass chips/cards, active-card emphasis, segmented control, floating pill nav. |
| Photography elements | Photography is the entire background; data floats above it. |
| CAMAI opportunities | Smart Camera over-photography controls and suggestion card; Photo Detail immersive header; Home greeting with hero image. |
| Adapt, not copy | Adopt photo-led immersion, scrim discipline, and active-card emphasis; keep chrome minimal and avoid weather-specific glass density. |

### 5.1.7 `97140e39f47d0f34dfcfb35ec7c98182.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | Four-screen social/creative moodboard. Deep navy/ink surfaces with warm orange accent, profile avatars, stat cards, media grids, list rows, center-action bottom nav. |
| Layout | Profile header with avatar + chip; circular icon row; orange stat cards; media grids; content list rows; center-action nav. |
| Color usage | Ink/navy base, orange accent, muted grays, white text; warm accent on cool dark. |
| Typography | Rounded sans, bold metrics, compact labels. |
| Component style | Rounded cards, circular avatars, orange filled stat cards, media tiles, list rows. |
| Photography elements | Media grids and thumbnails; photography as content. |
| CAMAI opportunities | Profile header, achievement/stat cards, notes list, media grid shell, warm-accent-on-ink validation. |
| Adapt, not copy | Adopt warm accent placement and profile/list structure; avoid social-feed density and playful rounded type. |

### 5.1.8 `9a035b171cf5d4c3fa49a90488d66597.jpg`

| Attribute | Observation |
|---|---|
| Main characteristics | “VELORA” luxury banking screen. Deep emerald/black, floating 3D card over crystal, serif greeting, glass balance card with sparkline, circular action buttons, donut chart + legend, promo card, transaction list, glowing bottom nav. |
| Layout | Hero 3D object; greeting; glass metric card; 4 circular actions; analytics card with donut and legend; promo banner; list; floating nav. |
| Color usage | Emerald/black, cream/gold accents, luminous green highlights. |
| Typography | Elegant serif greeting, large numeric balance, clean sans labels. |
| Component style | Glass metric cards, circular buttons, donut chart, list rows with leading icons, floating nav. |
| Photography elements | 3D rendered luxury object, not photography. |
| CAMAI opportunities | Premium hierarchy for Profile stats, circular quick actions, chart/legend layout for skill breakdown. |
| Adapt, not copy | Adopt premium hierarchy and restrained accent; reject emerald/gold luxury styling, 3D renders, and glow. |

## 5.2 Cross-Reference Synthesis

| Pattern | Adopt for CAMAI | Constraint |
|---|---|---|
| Full-bleed photography + scrim | Welcome, Camera, Photo Detail, Home hero | Scrim must guarantee text contrast; no decorative vignette |
| One dominant CTA | Auth, Lesson footer, Practice submit, Empty states | One filled primary per viewport |
| Glass/frosted cards | Over-photography metadata sheets only | Reduce blur; never stack glass on glass |
| Icon + label stat tiles | Home, Profile, Lab results | Real data only; no delta/trend invention |
| 5-item bottom nav | App shell | Camera centered; labels always visible |
| Horizontal card carousel | Catalog, achievements, media | Stable keys; no sorting inside items |
| Pill filter chips | Catalog, Library, Practice history | Selected state not by color alone |
| Segmented control | Progress ranges, Lab modes | 2–4 options max |
| Skill/progress ring | Profile headline, Home summary | One headline ring; value from backend |
| Circular quick actions | Camera settings, Profile actions | 48dp targets; labels/semantics |
| Lists with leading icon + trailing meta | Notes, achievements, settings | 1dp dividers, 16dp/12dp padding |
| Serif accents | Avoid in product UI | CAMAI type scale is authoritative; no ad-hoc serif |

## 5.3 Reference-to-Screen Mapping

| Screen / component | Primary reference(s) | Adopt | Adapt | Reject |
|---|---|---|---|---|
| Welcome/Onboarding (S-03) | 1137149, 4133975 | Immersive photo, one CTA, page dots | CAMAI amber CTA, restrained scrim | Green/blue palette, commerce copy |
| Auth forms (S-04…S-06) | 1137149, 4133975 | Single card, clear primary | CAMAI fields, inline errors | Glass over busy imagery |
| Home (S-09) | 663dcb, 81a883, 17b8dc | Greeting + one hero + stat row | Real progress only; amber accent | Gamified score, cosmic glow |
| Smart Camera (S-10) | 81a883, 1137149 | Full-bleed preview, floating controls | Minimal scrim, 72dp shutter | Neon/glass chrome, fake guidance |
| Camera Settings (S-11) | 4133975 | Quick-action icon row | CAMAI tiles, real settings only | Automotive styling |
| Learning Catalog (S-14) | 4133975, 1137149 | Search, filter chips, card carousel | Curriculum sections, progress | Commerce cards |
| Lesson Detail/Player (S-15/S-16) | 81a883, 1137149 | Hero + reading column | 640dp measure, calm surfaces | Serif body, glass reading text |
| Photo Lab (S-17) | 17b8dc, 663dcb | Stat tiles + chart card | Deterministic values only | Glow, fake metrics |
| Practice/Submission (S-19/S-20) | 4133975, 1137149 | Brief card, spec rows, one submit | Honest upload states | Checkout patterns |
| AI Critique (S-23/S-24) | 17b8dc, 1e0b278 | Evidence cards, category chips | Findings-first, text alternatives | Confidence fabrication, neon |
| Photo Library (S-25/S-26) | 97140e, 17b8dc | Adaptive grid, media tiles | Backend-gated; honest empty | Fabricated library |
| Profile (S-29) | 97140e, 663dcb, 9a035b | Avatar header, ring + stat tiles, list | One headline ring; real data | Luxury/emerald, fake streak |
| Progress/Skills (S-30) | 663dcb, 1e0b278 | Ring + chart/legend | Backend mastery states | Gamification |
| Achievements (S-31) | 97140e | Icon + label + date rows | Locked states muted | Fake streak/engagement |
| Notes (S-27/S-28) | 97140e, 1137149 | List rows, focused editor | Visible target context | Social-feed styling |
| Settings (S-32) | 1e0b278, 4133975 | Grouped rows, 1dp dividers | Real settings only | Dead toggles |
| Bottom navigation | All | 5 destinations, active emphasis | Camera centered, CAMAI tokens | Copied glow/pill chrome |
| Empty/error states | 1e0b278, 1137149 | Clear explanation + one action | Honest CAMAI copy | Decorative illustrations that hide the cause |

---

# 6. Screen Inventory and Navigation

## 6.1 Navigation Library and Policy

- **Actual:** Navigation Compose **2.10.2** (`androidx.navigation:navigation-compose`).
- **Do not migrate** to Navigation 3 (D-05). Any migration requires a dedicated approved task with route mapping and tests.
- Current start destination: `home` (scaffold). Final authenticated start behavior is a Phase 3 decision.
- Route identities preserved where practical: `auth`, `home`, `smart_camera`, `learning`, `practice`, `photo_lab`, `ai_teacher`, `profile`.
- Planned contextual route: `photo_library` (backend-gated).
- Bottom navigation: Home, Learning, Smart Camera (center), Practice, Profile. Photo Lab nests under Learning; AI Teacher is contextual; Photo Library is contextual from Profile/camera gallery.
- No sixth bottom-navigation tab.
- Deep links are external input: validate IDs, reject unknown routes, never crash.

## 6.2 Screen Inventory

Legend: **Phase** uses the roadmap phase numbers. **AC** IDs are stable and expanded in §6.3.

### 6.2.1 Entry and Authentication

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-01 | Splash / Session Gate | Decide auth vs shell without flashing content | App launch, deep link | S-03 or S-09 | Brand mark, progress | Stored session validity | Continue, retry | Loading, error | Keystore storage, refresh | 4 | PARTIALLY UNBLOCKED |
| S-02 | Onboarding | Introduce product | First run, Settings replay | S-03 | Hero, page indicators, one CTA | Static content | Next, skip | Static | D-08 for offline | 4 | PLANNED |
| S-03 | Welcome / Auth Landing | Route to sign-up/sign-in | S-01, sign-out | S-04, S-05 | Hero, primary CTA, secondary link | Marketing copy | Sign up, log in | Static | None | 4 | PARTIALLY UNBLOCKED |
| S-04 | Sign Up | Create account | S-03 | S-09 | Fields, validation, CTA | displayName, email, password, mobile? | Submit | Loading, field error, form error | `user.register` | 4 | PARTIALLY UNBLOCKED |
| S-05 | Log In | Authenticate | S-03, expired session | S-09 | Fields, CTA, forgot link | email, password, device? | Submit | Loading, error | `user.login` | 4 | PARTIALLY UNBLOCKED |
| S-06 | Forgot / Reset Password | Recover account | S-05, reset deep link | S-05 | Email field, token field, CTA | email / reset token | Request, reset | Loading, sent, error | `user.forgotPassword`, `user.resetPassword` | 4 | PARTIALLY UNBLOCKED |
| S-07 | Verification | Verify email | Sign-up | S-09 | Code field | Verification token | Verify | Pending, error | **No verified act** | — | DEFERRED |
| S-08 | Session Recovery | Silent refresh | Any authenticated call | Same screen | None (state) | Refresh token | Refresh once | Recovering, failed | `session.refresh` | 4 | PARTIALLY UNBLOCKED |

### 6.2.2 Core Shell and Home

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-09 | Home Dashboard | Continue / shoot / progress | Shell tab | S-14/S-15/S-10/S-29 | Greeting, continue card, camera prompt, skill summary, recommended lesson, recent note | Profile, progress, recommendation, notes | Open items, refresh | Loading, empty, content, error, offline | Progress read/resume **missing** | 4 | PARTIALLY UNBLOCKED |
| S-10 | Smart Camera | Live preview + capture | Camera tab, Home prompt, practice | Review or back | Preview, grid, focus reticle, controls, suggestion area | Camera capability | Focus, zoom, flash, timer, shutter, switch | Initializing, active, permission denied, error, guidance unavailable | CameraX task | 5 | UI-READY after scoped task |
| S-11 | Camera Settings | Control real camera behavior | S-10 | S-10 | Setting rows/sheet | Local preferences | Toggle/select | Static, error | DataStore | 5 | PLANNED |
| S-12 | Capture Review / Confirm | Accept or retake | After capture | S-10, submission | Preview, retake, use | Captured image | Retake, use, discard | Preview, processing, error | Temp storage | 5 | PLANNED |

### 6.2.3 Learning

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-13 | Learning Catalog | Discover curriculum | Shell tab, Home | S-14/S-15 | Large title, search, filter chips, module sections, lesson cards | Paths/courses/modules/lessons | Search, filter, open | Loading, empty, content, error, offline | Content reads; seed unverified | 4/6 | PARTIALLY UNBLOCKED |
| S-14 | Lesson Detail | Overview before/while learning | Catalog, Home, Camera “Learn” | S-15/S-17/S-19 | Hero, title, skill, duration, progress, blocks preview, notes, footer | `lesson.get`, relations | Continue, start, add note | Loading, empty, content, error | Content + progress writes | 4/6 | PARTIALLY UNBLOCKED |
| S-15 | Lesson Player | Render blocks and resume | S-14 | Next block, S-17, S-19, S-20 | Block renderer, prediction, challenge link, progress | Blocks, progress | Continue, choose, reveal, complete | Loading, content, error, resume-unavailable | Resume read **missing** | 6 | PARTIALLY UNBLOCKED |
| S-16 | Photo Lab | Deterministic simulation | Lesson, Learning | Result, back | Scene, controls, derived metrics, reset/compare | Lab, scene, attempt | Adjust, reset, predict, complete | Loading, content, error | Lab acts | 6 | PARTIALLY UNBLOCKED |

### 6.2.4 Practice and Evidence

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-17 | Practice List | Assigned work | Shell tab, Home | S-18 | Filter chips, assignment cards | `practiceAssignment.gets` | Open, refresh | Loading, empty, content, error | Assignment acts | 6 | PARTIALLY UNBLOCKED |
| S-18 | Practice Detail | Brief and constraints | S-17, lesson | S-19 | Objective, constraints, requirements, due date, evidence count, CTA | Assignment | Start, capture/import | Loading, content, error | Assignment acts | 6 | PARTIALLY UNBLOCKED |
| S-19 | Photo Submission | Prepare evidence | S-18, S-10 | S-20 | Preview, EXIF chips, note, consent, submit | Media, EXIF, note, operationId | Capture/import, edit note, submit | Loading, validation, uploading, error, draft | Upload + submit acts | 6 | PARTIALLY UNBLOCKED |
| S-20 | Submission Status / Pending Review | Track processing | S-19, S-17 | S-23 | Status, timeline, retry | Submission, review status | Retry, open review | Pending, reviewing, valid, failed | AI review read | 6/7 | PARTIALLY UNBLOCKED |
| S-21 | Submission History | Past evidence | S-17 | S-20/S-23 | List, status filters | Practice submissions | Open | Loading, empty, error | List/history gaps | 6 | BACKEND-BLOCKED |
| S-22 | Photo Comparison | Compare before/after/reference | Lesson, practice, detail | Back | Side-by-side/slider + accessible alternative | Two images | Toggle, slider, labels | Content, missing-image | Image loader approval | 6 | PARTIALLY UNBLOCKED |

### 6.2.5 AI

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-23 | AI Critique Overview | Read coaching | S-20, submission | S-24 | Summary, strengths, issues, actions, next exercise | Verified critique result | Read, retry, next | Loading, pending, empty-result, content, error, unavailable | `aiReview.getForAssignment` / `gets` | 7 | PARTIALLY UNBLOCKED |
| S-24 | AI Review Detail / Evidence | Inspect evidence | S-23 | Back | Evidence image/crop, text alternative, category detail | Evidence fields | Open evidence | Content, missing-evidence, error | Signed URL | 7 | PARTIALLY UNBLOCKED |
| S-25 | AI Conversation | Follow-up dialogue | S-23 | Back | Message list, composer | **No acts** | Send | — | **Missing** | 7 | BACKEND-BLOCKED |

### 6.2.6 Library

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-26 | Photo Library | Browse learner photos | Profile, camera gallery | S-27 | Adaptive grid, search, filters, selection | **No list act** | Open, filter, delete | Blocked | List + delete acts | 4/8 | BACKEND-BLOCKED |
| S-27 | Photo Viewer / Detail | Inspect one photo | S-26, S-20 | Back, S-23 | Full preview, EXIF, assignment, lesson, skills, review, notes, status | Detail + signed URL | Zoom, open review, note, delete | Blocked | List/detail/delete acts | 4 | BACKEND-BLOCKED |

### 6.2.7 Profile and Personalization

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-28 | Profile | Identity and summary | Shell tab, Home | S-29…S-32 | Avatar/initials, name, role, headline skill ring, stats, achievements, actions | `user.getMe`, skills, achievements | Open sections | Loading, empty, content, error | Profile acts | 4/8 | PARTIALLY UNBLOCKED |
| S-29 | Progress and Skills | Mastery detail | S-28, Home | Back | Ring, skill rows, history chart, mastery labels | `skillProgress.*` | Open skill | Loading, empty, content, error | Skill progress acts | 8 | PARTIALLY UNBLOCKED |
| S-30 | Achievements | Earned badges | S-28 | Back | Earned/locked list | `userAchievement.gets` | Open | Loading, empty, content | May be unseeded | 8 | PARTIALLY UNBLOCKED |
| S-31 | Notes | Personal notebook | S-28, detail screens | S-32 | List, search, filters, pinned section | `note.gets` | Open, pin, delete | Loading, empty, content, error | Note CRUD | 8 | UI-READY after client work |
| S-32 | Note Editor | Create/edit a note | S-31, detail screens | S-31/back | Target chip, body, pin, save | Note body + target | Save, delete | Editing, saving, error, unsaved | `note.add/update/remove` | 8 | UI-READY after client work |
| S-33 | Settings | Real preferences | S-28 | Subscreens/back | Grouped rows, toggles, destructive rows | Settings | Toggle, open | Static, saving, error | `user.updateSettings` | 8 | PARTIALLY UNBLOCKED |
| S-34 | Account Management | Sign out / delete / export | S-33 | S-03/back | Rows, confirmations | Account state | Sign out, delete, export | Confirm, processing, error | `user.deleteMe`; export missing | 8 | PARTIALLY UNBLOCKED |

### 6.2.8 System and Deferred

| ID | Screen | Purpose | Entry | Exit | Main components | Data | Actions | States | Dependencies | Phase | Readiness |
|---|---|---|---|---|---|---|---|---|---|---|---|
| S-35 | Notifications | Review/reminder list | Future entry | Detail | List, mark read | `notification.gets` | Mark read/all | Loading, empty, error | No delivery | — | DEFERRED |
| S-36 | Global Offline / Error Surface | Explain connectivity and retry | Any failure | Retry/back | Banner, state view | Connectivity | Retry | Offline, error | Connectivity repo | 4 | PLANNED |
| S-37 | Permission Rationale | Explain camera permission | S-10 | Grant/deny | Rationale, primary/secondary CTA | Permission state | Continue, Open settings | Rationale, denied | CameraX | 5 | PLANNED |

## 6.3 Screen Acceptance Criteria (Expanded)

| Screen | Acceptance criteria |
|---|---|
| S-01 Splash | `AC-S01-1` No authenticated content flashes before validity is known. `AC-S01-2` Expired/invalid session routes to S-03. `AC-S01-3` Refresh failure is recoverable. |
| S-02 Onboarding | `AC-S02-1` Skippable. `AC-S02-2` No offline-login claim. `AC-S02-3` Resumes correctly after process death. |
| S-03 Welcome | `AC-S03-1` One primary CTA. `AC-S03-2` Hero legible at 200% font. `AC-S03-3` No unimplemented social login. |
| S-04 Sign Up | `AC-S04-1` Client validation mirrors the validator (email, password 8–100). `AC-S04-2` Errors are field-scoped. `AC-S04-3` No credential logging. |
| S-05 Log In | `AC-S05-1` Throttle repeated submits. `AC-S05-2` Generic auth failure does not reveal account existence. `AC-S05-3` Successful login stores tokens securely and clears back stack. |
| S-06 Forgot/Reset | `AC-S06-1` Does not reveal whether an email exists. `AC-S06-2` Reset token is not logged. `AC-S06-3` Expired token is explained. |
| S-09 Home | `AC-HOME-1..4` (see §2.3). |
| S-10 Camera | `AC-CAM-1..5` (see §2.4). |
| S-11 Camera Settings | `AC-CAMSET-1..3` (see §2.5). |
| S-12 Capture Review | `AC-S12-1` Retake discards the temp capture. `AC-S12-2` Use preserves orientation/EXIF. `AC-S12-3` Storage failure is explained. |
| S-13 Catalog | `AC-CAT-1..3` (see §2.6). |
| S-14 Lesson Detail | `AC-S14-1` Resume label reflects real progress only. `AC-S14-2` Locked prerequisites explained. `AC-S14-3` Notes entry always visible. |
| S-15 Lesson Player | `AC-LESSON-1..4` (see §2.7). |
| S-16 Photo Lab | `AC-LAB-1..3` (see §2.8). |
| S-17 Practice List | `AC-S17-1` Status chips reflect real states. `AC-S17-2` Empty state offers one action. `AC-S17-3` No invented due dates. |
| S-18 Practice Detail | `AC-S18-1` Constraints are bullets. `AC-S18-2` Required evidence count is visible. `AC-S18-3` Privacy destination stated before upload. |
| S-19 Submission | `AC-PRAC-1..4` (see §2.9). |
| S-20 Submission Status | `AC-S20-1` Pending is not success. `AC-S20-2` Failed shows retry. `AC-S20-3` No AI result before valid. |
| S-21 History | `AC-S21-1` Remains blocked until list contract exists. |
| S-22 Comparison | `AC-S22-1` Non-drag alternative. `AC-S22-2` Labels for both images. `AC-S22-3` Missing image placeholder. |
| S-23 AI Critique | `AC-AI-1..4` (see §2.11). |
| S-24 Evidence | `AC-S24-1` Evidence has a text alternative. `AC-S24-2` Signed URL never logged. `AC-S24-3` Expired URL handled. |
| S-25 Conversation | `AC-S25-1` Composer absent/disabled until acts exist. |
| S-26/27 Library | `AC-LIB-1..3` (see §2.12). |
| S-28 Profile | `AC-PROF-1..3` (see §2.13). |
| S-29 Progress | `AC-S29-1` Mastery labels from backend. `AC-S29-2` No chart without data. `AC-S29-3` One headline ring per screen. |
| S-30 Achievements | `AC-S30-1` Locked visible but muted. `AC-S30-2` Dates real. `AC-S30-3` No fake streak. |
| S-31/32 Notes | `AC-NOTE-1..3` (see §2.14). |
| S-33 Settings | `AC-SET-1..3` (see §2.15). |
| S-34 Account | `AC-S34-1` Sign out clears secure storage. `AC-S34-2` Delete confirmation names consequences and gaps. `AC-S34-3` Export disabled with explanation. |
| S-35 Notifications | `AC-S35-1` Deferred; no UI until delivery exists. |
| S-36 Offline | `AC-S36-1` Explains what still works. `AC-S36-2` Retry is explicit. |
| S-37 Permission | `AC-S37-1` Explains why and the consequence of denial. `AC-S37-2` Open settings path works. |

---

# 7. Component Inventory

Components are grouped by owning layer. “DS” references `DESIGN_SYSTEM.md` sections. A component belongs in `:core:designsystem` only when it has two or more consumers or a clear semantic reason.

## 7.1 Foundation Components

| ID | Component | Variants | Key parameters | Required states | Accessibility | DS ref | Reuse boundary |
|---|---|---|---|---|---|---|---|
| C-01 | Button | Primary, secondary, text, destructive, icon, loading | `text`, `onClick`, `enabled`, `loading`, leading/trailing slot, `modifier` | Default, pressed, focused, disabled, loading, error context | 48dp min; role button; loading not spinner-only | §20.1 | Shared |
| C-02 | Icon button | Standard, tonal, filled, circular | `icon`, `contentDescription`, `onClick`, `enabled` | Default, pressed, focused, disabled | 48dp; action label required | §8, §20.1 | Shared |
| C-03 | Text field | Outlined, filled, error, read-only | `value`, `onValueChange`, `label`, `helper`, `error`, `enabled`, keyboard/IME | Default, focused, filled, error, disabled, read-only | Visible label; error icon+text; autofill | §20.2 | Shared |
| C-04 | Search field | Inline, toolbar | `query`, `onQueryChange`, `onSubmit`, placeholder | Default, focused, active, empty | Clear action labelled; not placeholder-only | §20.2 | Shared |
| C-05 | Password field | With visibility toggle | `value`, `onValueChange`, `error` | Hidden, visible, error | Toggle has descriptive label; autofill hints | §20.2 | Shared |
| C-06 | Multiline / note field | Plain, counter | `value`, `onValueChange`, `maxLength`, `error` | Default, focused, over-limit, disabled | Counter announced; label visible | §10.14 | Feature/shared |
| C-07 | Top app bar | Standard, large title, over-photo, contextual selection | `title`, `navigationIcon`, actions, scroll behavior | Default, scrolled, selection, loading | One nav icon; ≤3 actions; overflow labelled | §11.3, §20.4 | Shared |
| C-08 | Bottom navigation | 3–5 destinations, camera-centered | destinations, selected, onSelect | Default, selected, disabled | Labels always visible; selected state not color-only | §11.2, §20.5 | Shared/shell |
| C-09 | Navigation rail | Medium/expanded, camera top | destinations, selected | Default, selected | Labels visible; focus order | §11.8 | Shared/shell |
| C-10 | Card | Standard, feature, media, selectable | `onClick`, content slot, media slot | Default, pressed, focused, selected, disabled | `Card(onClick)`; merged semantics; no nested clickables | §20.3 | Shared |
| C-11 | Lesson card | Standard, resume, locked | title, skill, duration, progress, locked | Default, progress, locked, loading | Locked explained; state described | §10.7 | Feature (learning) |
| C-12 | Assignment card | Standard, overdue, submitted | title, status, due, evidence count | Default, pending, submitted, reviewed, needs-retry | Status text + icon, not color alone | §12.7 | Feature (practice) |
| C-13 | Photo tile | Square, 4:5, 3:2 | image, contentDescription, badge | Loading, loaded, error, missing | Real content description or decorative | §10.6 | Feature/shared |
| C-14 | Gallery tile | Selectable, multi-select | image, selected, onSelect | Default, selected, disabled | Selection state announced; 48dp | §10.6 | Feature |
| C-15 | Image placeholder | Photo, avatar, evidence | reason, ratio | Loading, missing, error | Text alternative | §10.6 | Shared |
| C-16 | Full-screen media viewer | Zoomable, paged | images, index, onClose | Loading, content, error | Zoom/close labelled; back works | §12.13 | Feature/shared |
| C-17 | EXIF chip row | Horizontal wrap | chips (label/value) | Content, empty | Values announced as pairs; no color-only meaning | §10.12 | Feature/shared |
| C-18 | Filter chip row | Single-select, multi-select | options, selected, onSelect | Default, selected, disabled | Selected announced; 48dp | §20.10 | Shared |
| C-19 | Segmented control | 2–4 options | options, selected, onSelect | Default, selected, disabled | Role tab/radio; labels visible | §20.10 | Shared |
| C-20 | Tabs | Scrollable, fixed | tabs, selected, onSelect | Default, selected | Role tab; indicator not color-only | §20.10 | Shared |
| C-21 | Dialog | Info, confirmation, destructive | title, body, confirm, dismiss | Default, confirm-loading, error | Focus trap; destructive consequence named | §20.6 | Shared |
| C-22 | Bottom sheet | Filter, share, quick note | content, onDismiss | Expanded, collapsed, loading | Drag handle labelled; back dismisses; no nested sheet | §20.7 | Shared |
| C-23 | Snackbar | Info, success, error, action | message, action, duration | Visible, dismissed | Announced politely; action labelled | §20.8 | Shared/shell |
| C-24 | Inline banner | Info, warning, error, offline | message, action, onDismiss | Visible, dismissed | Not color-only; persistent for blockers | §20.8 | Shared |
| C-25 | Progress | Linear, circular, score ring, skeleton | progress, label, indeterminate | Determinate, indeterminate, complete, error | Progress announced; skeleton not announced as content | §20.9 | Shared |
| C-26 | State view | Loading, empty, error, offline, permission, pending | title, body, action | All six | Heading + body + one action; no raw codes | §10.15, §20.12 | Shared |

## 7.2 Photography Components

| ID | Component | Variants | Key parameters | Required states | Accessibility | DS ref | Reuse boundary |
|---|---|---|---|---|---|---|---|
| C-27 | Camera preview frame | Full-bleed, inset | preview, overlays | Initializing, active, error, unavailable | Preview not focusable; controls labelled | §10.2 | Feature (camera) |
| C-28 | Camera control cluster | Bottom cluster, tray at 200% | controls slot | Default, compact, tray | 48dp; ≥16dp above nav inset | §10.3 | Feature (camera) |
| C-29 | Shutter button | Standard, capturing | `onClick`, `enabled`, `capturing` | Idle, pressed, capturing, disabled | 72dp; label “Take photo”; not mirrored | §10.3 | Feature (camera) |
| C-30 | Exposure control | Slider, +/- stepper | value, range, onValueChange | Default, adjusted, disabled | Value announced; haptics optional | §10.5 | Feature (camera) |
| C-31 | Focus reticle | Tap, locked, failed | position, state | Searching, locked, failed | Announced; auto-dismiss | §10.2 | Feature (camera) |
| C-32 | Grid overlay | Thirds, horizon | visible, type | On, off | Decorative; not announced | §10.2 | Feature (camera) |
| C-33 | Suggestion card | One-priority, explainable | title, guidance, actions | Available, unavailable, dismissed | One action at a time; explanation accessible | §10.4 | Feature (camera) |
| C-34 | Photo comparison | Side-by-side, slider | before, after, labels | Content, missing-image | Non-drag alternative required | §10.6 | Feature |

## 7.3 Learning and Progress Components

| ID | Component | Variants | Key parameters | Required states | Accessibility | DS ref | Reuse boundary |
|---|---|---|---|---|---|---|---|
| C-35 | Skill progress ring | Headline, compact | value, label, mastery | Empty, partial, complete, unavailable | Value + label announced; not color-only | §10.8 | Feature/shared |
| C-36 | Stat tile | Metric, delta, action | label, value, icon, trend? | Default, loading, empty | Trend only if real; no invented delta | §10.8 | Shared |
| C-37 | Mastery / skill row | Row, expandable | skill, state, confidence? | Default, locked, updated | State as text; confidence only if backend | §11.2 | Feature |
| C-38 | Critique finding card | Strength, issue, suggestion | category, evidence, action | Content, empty-category, error | Evidence text alternative; severity text | §10.11 | Feature (AI) |
| C-39 | Score badge | Deterministic only | score, denominator, threshold | Available, pending, unavailable | Denominator + threshold source shown | §10.11 | Feature (lab/practice) |
| C-40 | Note composer | Quick, full | target, body, pinned, onSave | Editing, saving, saved, error, unsaved | Target visible; unsaved warning | §10.14 | Feature |
| C-41 | List row / settings row | Standard, toggle, chevron, destructive | leading, title, subtitle, trailing | Default, pressed, selected, disabled, error | Toggle label; destructive announced | §20.11 | Shared |
| C-42 | Avatar | Image, initials | image, name | Loaded, fallback, error | Name announced; decorative avatar allowed | §12.10 | Shared |
| C-43 | Achievement row | Earned, locked | icon, title, date | Earned, locked | Locked state announced | §12.10 | Feature |

## 7.4 Component Rules

- Every component accepts `modifier: Modifier = Modifier` last and applies it at the root.
- Components are stateless: values in, events out; no ViewModel/repository access.
- Tokens only; no raw color, `dp`, `sp`, radius, or duration.
- Provide light, dark, and 200% font previews (English LTR only).
- Meet 48×48dp touch targets.
- Interactive elements expose role, label, and state; decorative icons use `null`.
- Avoid premature abstraction: feature-only components stay in the feature until shared.
- No component hardcodes user-facing English strings.

---

# 8. Backend Integration

## 8.1 Transport Contract

All calls are `POST /lesan`:

```json
{
  "service": "main",
  "model": "lessonProgress",
  "act": "start",
  "details": {
    "set": { "activeRoleId": "<role-uuid>", "lessonId": "<objectId>" },
    "get": { "_id": 1, "status": 1, "currentBlock": 1 }
  }
}
```

- Request body fields: `service`, `model`, `act`, `details.set`, `details.get`.
- Authenticated calls send `Authorization: Bearer <accessToken>` (backend also accepts a `token` header).
- Every authenticated act requires `activeRoleId` in `details.set`; `grantAccess` rejects a missing role even for reads.
- `get` projections select returned fields and relation depth.
- Timestamps are ISO-8601.
- Learner list pagination is cursor-based by `_id` (`limit`, `cursor`), sorted `_id` descending; `skip` is admin-only.

**Android gap:** the Lesan envelope request/response types and stable-code decoder now exist in `:core:network` (M-02). The auth interceptor, role-ID source, and verified contract fixtures remain **Planned**.

## 8.2 Authentication and Authorization

| Concern | Backend behavior (verified) | Android requirement |
|---|---|---|
| Access token | HS512 JWT; `ACCESS_TOKEN_TTL_SECONDS` default 900 | Attach bearer; refresh once on 401 |
| Refresh token | Rotating; stored hashed in `Session`; `REFRESH_TOKEN_TTL_DAYS` default 30 | Store in Keystore-backed storage; never log |
| Reuse detection | Reusing a revoked refresh token revokes the whole session chain | Clear session and route to sign-in |
| `activeRoleId` | Required in `details.set`; must match a role in `user.roles` | Persist the selected role; send on every authenticated act |
| Roles | Manager, Admin, ContentEditor, Reviewer, Learner | Android learner UI; reviewer/admin flows deferred |
| Object ownership | Server-side scope/ownership checks; role gate alone is insufficient | Never trust client-supplied ownership; rely on server errors |
| Password | bcrypt hash server-side | Never store or log |

## 8.3 Error Contract

Verified codes in `back/utils/throwError.ts`:

| Code | HTTP | Retryable | Android mapping requirement |
|---|---|---|---|
| `UNAUTHORIZED` | 401 | No | Refresh once, then sign-in |
| `FORBIDDEN` | 403 | No | Permission/consent message |
| `NOT_FOUND` | 404 | No | Honest missing state |
| `VALIDATION_FAILED` | 400 | No | Field/form errors |
| `PUBLISHED_IMMUTABLE` | 409 | No | Content conflict message |
| `QUOTA_EXCEEDED` | 429 | Yes (backend marks) | Quota message + retry policy |
| `DUPLICATE_OPERATION` | 409 | No | Treat as idempotent success where applicable |
| `AI_UNAVAILABLE` | 503 | Yes (backend marks) | Pending/unavailable + retry |
| `MEDIA_UPLOAD_FAILED` | 400 | Distinct | Dedicated upload retry path |

`AppError.retryable` is true only for `AI_UNAVAILABLE` and `QUOTA_EXCEEDED` in the backend.

**Android gap:** current `ApiErrorMapper` maps `HttpException.code()` only; it does not parse the stable code or message. This must be extended before any product screen relies on error copy.

## 8.4 Capability Register

Status reflects verified source presence, not Android DTO/test completion. Legend: **I** = implemented acts/models; **P** = partial; **U** = unverified for Android; **M** = missing.

### 8.4.1 Identity and Session

| Capability | Acts | Input `set` | Output | Auth | Errors | Ownership | Models | Android integration | Status |
|---|---|---|---|---|---|---|---|---|---|
| Register | `user.register` | `displayName` 1–100, `email`, `password` 8–100, `mobile?` | Sanitized `user` (**no tokens**) | Public | `VALIDATION_FAILED` | New user | `user` | Call `user.login` after register | I (verified) |
| Login | `user.login` | `email`, `password` 8–100, `device?` | `token`, `refreshToken`, `user` (incl. `roles`) | Public | `UNAUTHORIZED`, `FORBIDDEN` | Self | `user`, `session` | Persist tokens securely; select `activeRoleId` | I |
| Refresh | `session.refresh` | `refreshToken`, `device?` | New access + rotated refresh + user | Public (refresh) | `UNAUTHORIZED` | Session | `session` | Single-flight refresh; clear on reuse | I |
| Logout | `session.logout` | `activeRoleId` (authenticated) | `{ success }` | Authenticated | `UNAUTHORIZED` | Session | `session` | Clear local session | I |
| Forgot password | `user.forgotPassword` | `email` | `{ success, resetToken? }` | Public | None disclosed | — | `user` | Do not reveal email existence; `resetToken` is dev-only | I |
| Reset password | `user.resetPassword` | `token`, `password` 8–100 | `{ success }` | Public | `VALIDATION_FAILED` | — | `user` | Never log token | I |
| Get me | `user.getMe` | `activeRoleId` | Sanitized user | Authenticated | `NOT_FOUND` | Self | `user` | Profile/session source | I |
| Update me | `user.updateMe` | `activeRoleId`, `displayName?` 1–100, `mobile?` | Sanitized user | Authenticated | `VALIDATION_FAILED` | Self | `user` | Profile edit | I |
| Update settings | `user.updateSettings` | `activeRoleId`, `settings{ language?, notifications?, privacy? }` | Sanitized user | Authenticated | `VALIDATION_FAILED` | Self | `user` | Settings screen | I |
| Delete me | `user.deleteMe` | `activeRoleId` | `{ success }` | Authenticated | `UNAUTHORIZED` | Self | `user`, job | Confirmation only; data-handling gaps | P |

### 8.4.2 Content and Curriculum

| Capability | Acts | Verified behavior | Android integration | Status |
|---|---|---|---|---|
| Learning paths | `learningPath.get/gets/add/update/remove/count/publish/newVersion` | CRUD; no relations | Catalog root | I |
| Courses | `course.get/gets/add/update/remove/count/publish/newVersion` | CRUD; `learningPath` relation; publishable; immutable when published | Catalog | I |
| Modules | `module.get/gets/...` | CRUD; `course` relation | Catalog | I |
| Lessons | `lesson.get/gets/...` | CRUD; `module` (required), `prerequisiteSkills` (optional); publishable | Lesson detail/player | I |
| Labs | `lab.get/gets/...` | CRUD; `lesson`, `scene` relations | Photo Lab | I |
| Lab scenes | `labScene.get/gets/...` | CRUD | Lab rendering | I |
| Lab challenges | `labChallenge.get/gets/...` | CRUD; `lab` relation | Challenge | I |
| Achievements (content) | `achievement.get/gets/...` | CRUD | Achievement definitions | I |
| Seed content | — | No verified seed | Catalog may be empty; show honest empty | **U** |
| Latest-version semantics | `publish`, `newVersion` | Publish/new-version acts exist; learner filtering is `status = Published` | Must request published only; verify projections | **U** |

### 8.4.3 Progress, Labs, and Practice

| Capability | Acts | Input `set` | Output | Auth | Errors | Ownership | Models | Android integration | Status |
|---|---|---|---|---|---|---|---|---|---|
| Lesson start | `lessonProgress.start` | `activeRoleId`, `lessonId` | Progress | Learner/Manager/Admin | `NOT_FOUND` | Self | `lessonProgress` | Start before update | I |
| Lesson update | `lessonProgress.update` | `activeRoleId`, `lessonId`, `currentBlock?` | Progress | Learner/Manager/Admin | `NOT_FOUND` if not started | Self | `lessonProgress` | Block position writes | I |
| Lesson complete | `lessonProgress.complete` | `activeRoleId`, `lessonId` | Progress | Learner/Manager/Admin | `NOT_FOUND` | Self | `lessonProgress` | Completion marks | I |
| Lesson progress read/resume | — | — | — | — | — | — | — | **No act; `resolveResume` util is unwired** | **M** |
| Lab attempt add | `labAttempt.add` | `labVersion`, `sceneId?`, `controls`, `derivedMetrics`, `prediction?`, `challengeResult?`, `startedAt`, `operationId` | Attempt | Learner | `VALIDATION_FAILED` | Self | `labAttempt` | Deterministic attempt | I |
| Lab attempt read | `labAttempt.get`, `gets` | `activeRoleId`, ids/pagination | Attempt(s) | Learner/staff | `NOT_FOUND` | Scoped | `labAttempt` | History | I |
| Lab attempt complete | `labAttempt.complete` | `activeRoleId`, `_id`, result fields | Attempt/result | Learner | `VALIDATION_FAILED` | Self | `labAttempt`, `labResult` | Deterministic score | I |
| Lab events | `labEvent.addBatch` | Batch of events | Batched events | Learner | `VALIDATION_FAILED` | Self | `labEvent` | Optional telemetry | I |
| Lab results | `labResult.gets` | `activeRoleId`, filters | Results | Learner/staff | — | Scoped | `labResult` | Result display | I |
| Practice assignments | `practiceAssignment.get/get/gets/createFromLesson` | `userId?`, `lessonId?`, `status?`, pagination | Assignment(s) | Learner/staff | `FORBIDDEN` | Scoped | `practiceAssignment` | List/detail | I |
| Submission | `practiceSubmission.submit` | `assignmentId`, `mediaId`, `operationId` 1–100, `note?` 0–4000, `exif?` | `{ submission, review }` | Learner | `FORBIDDEN` (consent), `QUOTA_EXCEEDED`, `AI_UNAVAILABLE` | Self | `practiceSubmission`, `aiReview` | Upload then submit | I |
| Submission reads | `practiceSubmission.get/gets` | `activeRoleId`, ids/pagination | Submission(s) | Learner/staff | `NOT_FOUND` | Scoped | `practiceSubmission` | Status/history | I |
| Practice history list | — | — | — | — | — | — | — | No dedicated learner history act; `practiceSubmission.gets` is submission-scoped | **P/U** |

### 8.4.4 Media

| Capability | Acts | Input `set` | Output | Auth | Errors | Ownership | Models | Android integration | Status |
|---|---|---|---|---|---|---|---|---|---|
| Request upload | `file.requestUpload` | `activeRoleId`, `name` 1–255, `mimeType` 1–255, `size` | `{ file, upload{ uploadUrl, method, headers, expiresIn } }` | Authenticated | `MEDIA_UPLOAD_FAILED` | Self | `file` | Upload binary to returned URL | I |
| Complete upload | `file.completeUpload` | `activeRoleId`, `_id` | File | Authenticated | `MEDIA_UPLOAD_FAILED` | Self | `file` | Verify size/MIME/magic server-side | I |
| Signed URL | `file.getSignedUrl` | `activeRoleId`, `_id` | Short-lived signed URL | Authenticated | `FORBIDDEN`, `NOT_FOUND` | Owner/Admin | `file` | Never log URL/storage key | I |
| Review media URL | `file.getReviewMediaUrl` | `activeRoleId`, `_id` | Review-scoped URL | Authenticated | `FORBIDDEN` | Reviewer/owner | `file` | Sensitive; verify expiry | I |
| Delete media | — | — | — | — | — | — | — | Missing | **M** |

### 8.4.5 AI Review

| Capability | Acts | Input `set` | Output | Auth | Errors | Ownership | Models | Android integration | Status |
|---|---|---|---|---|---|---|---|---|---|
| Get for assignment | `aiReview.getForAssignment` | `activeRoleId`, `assignmentId` | Review (latest submission) | Learner/Reviewer/Admin/Manager | `NOT_FOUND`, `FORBIDDEN` | Owner/reviewer-scope | `aiReview` | Critique screen | I (DTO **U**) |
| List reviews | `aiReview.gets` | `activeRoleId`, `status?`, `userId?`, `submissionId?`, `provider?`, pagination, sort | Review list | Reviewer/Admin/Manager | `FORBIDDEN` | Reviewer-scoped | `aiReview` | Do not use for learner history | I |
| Retry review | `aiReview.retry` | `activeRoleId`, review/submission id | Review/queued | Reviewer/Admin/Manager | `AI_UNAVAILABLE`, `QUOTA_EXCEEDED` | Reviewer | `aiReview`, job | Deferred on Android (D-11) | I |
| Conversation | — | — | — | — | — | — | — | Missing | **M** |
| Reviewer decision | — | — | — | — | — | — | `reviewAssignment` | Missing | **M** |
| Reviewer assignment | `reviewAssignment.assign/revoke/gets` | Reviewer + submission IDs | Assignment | Manager/Admin/Reviewer | `FORBIDDEN` | Reviewer | `reviewAssignment` | Deferred | I |

Verified review output fields (model + schema): `summary`, `strengths[]`, `issues[]`, `evidence[]`, `actions[]`, `nextExercise`, `confidence` 0–1, `modelVersion`, `promptVersion`; review status `queued|running|valid|failed`. **The Android DTO is not verified**; do not assume optionality or exact JSON shape until a contract test exists.

### 8.4.6 Progress, Notes, Achievements, Notifications, Sync

| Capability | Acts | Input `set` | Output | Auth | Errors | Ownership | Models | Android integration | Status |
|---|---|---|---|---|---|---|---|---|---|
| Skill progress | `skillProgress.get/gets/getOverview/getHistory` | `activeRoleId`, `userId?`, ids | Progress/overview | Learner/staff | `FORBIDDEN` | Scoped | `skillProgress` | Profile/progress | I |
| Skill catalog | — | — | — | — | — | — | `skill` | No acts; catalog blocked | **M** |
| Recommendation | `recommendation.getNext` | `activeRoleId` | Next activity + reason | Learner | `NOT_FOUND` | Self | `recommendation` | Home | I |
| Achievements read | `userAchievement.gets` | `activeRoleId`, `userId?`, pagination | Awards | Learner/staff | — | Scoped | `userAchievement` | Profile | I (seed **U**) |
| Notes | `note.add/gets/update/remove` | `targetType`, `targetId?`, `body` 1–10000, `isPinned?`, `operationId` | Note(s) | Learner/Manager/Admin | `VALIDATION_FAILED`, `NOT_FOUND` | Self | `note` | Notes UI | I |
| Notifications | `notification.gets/markRead/markAllRead` | pagination / ids | Notifications | Learner | — | Self | `notification` | Deferred | P |
| Sync push | `sync.push` | `operations[]` max 50 | Per-op ack/duplicate/rejected | Authenticated | — | Self | Multiple | Deferred | P (known issues) |
| Sync pull | `sync.pull` | `cursor?`, `limit?` | Changes since cursor | Authenticated | — | Self | Multiple | Deferred | P |
| Analytics | `analyticsEvent` writes | Event payload | Ack | Authenticated | — | Self | `analyticsEvent` | Optional; no image bytes | P |
| Dashboard stats | `user.dashboardStatistic` | `activeRoleId` | Aggregate stats | Manager/Admin | `FORBIDDEN` | Admin | Multiple | Not Android | I |
| Audit logs | `auditLog.gets` | pagination | Logs | Manager/Admin | `FORBIDDEN` | Admin | `auditLog` | Not Android | I |
| Data export | — | — | — | — | — | — | — | Missing | **M** |

## 8.5 Operation Classification

| Class | Acts | Client rules |
|---|---|---|
| Read | `*.get`, `*.gets`, `getMe`, `getOverview`, `getHistory`, `getNext`, `getForAssignment`, `getSignedUrl`, `getReviewMediaUrl` | Cache only where approved; never mutate local truth optimistically |
| Write (idempotent) | `practiceSubmission.submit`, `labAttempt.add`, `note.add`, `note.update`, `note.remove`, sync ops | Reuse the same `operationId` across retries |
| Write (non-idempotent) | `lessonProgress.start/update/complete`, `user.updateMe`, `user.updateSettings`, `file.requestUpload`, `file.completeUpload` | Guard double-submit; no automatic blind retry without a safe check |
| Retry (explicit) | `aiReview.retry`, upload retry, AI/quota retry | Only through UI action and approved policy |
| Destructive | `user.deleteMe`, `note.remove` | Confirmation naming the object and consequence |

## 8.6 Idempotency and Content Versioning

- Client-generated `operationId` is required for `practiceSubmission.submit`, `note.add` (and note update/remove), `labAttempt.add`, and sync operations.
- Unique indexes enforce idempotency per user/model. On retry, a duplicate must return the original result, not create a second record.
- Published content is immutable server-side (`PUBLISHED_IMMUTABLE`, `newVersion`). Learners must request published versions only.
- An attempt stores the exact content version used (`labVersion`, lesson version where applicable). Do not reinterpret historical attempts with newer content.
- Never generate a new `operationId` for a retry of the same logical mutation.

## 8.7 Media Pipeline

```text
Android capture/import
 → local validation (type, size, decodable)
 → file.requestUpload(activeRoleId, name, mimeType, size)
 → PUT/POST binary to upload.uploadUrl with upload.headers
 → file.completeUpload(activeRoleId, file._id)
 → practiceSubmission.submit(activeRoleId, assignmentId, mediaId, operationId, note?, exif?)
 → backend validates magic bytes, extracts safe EXIF, queues AI review
 → aiReview.getForAssignment(activeRoleId, assignmentId)
```

- Media is private: signed URLs only; no public static paths.
- Never log signed URLs, storage keys, or image bytes.
- `MEDIA_UPLOAD_FAILED` is distinct and has its own retry.
- EXIF is optional; if absent, never invent it (`utils/ai/truthfulness.ts` strips invented settings).

## 8.8 AI Processing

- `practiceSubmission.submit` requires `settings.privacy.aiProcessingConsent === true`; otherwise `FORBIDDEN`.
- Backend quota: `AI_DAILY_QUOTA` default 20 (`utils/ai/gateway.ts`).
- Providers: `AI_PROVIDER_A_*` / `AI_PROVIDER_B_*` env + mock fallback (`AI_MOCK_FALLBACK`); mock output must never be presented as a real review.
- Validation: JSON schema (`utils/ai/schema.ts`) + truthfulness checks before persistence.
- Status: `queued|running|valid|failed`; retries use exponential backoff; failed diagnostics exclude secrets.
- Android must treat `queued`/`running` as pending, not success, and must not display confidence unless the contract returns it.

## 8.9 Contradictions and Gaps Discovered

| # | Contradiction / gap | Evidence | Resolution |
|---|---|---|---|
| B-01 | Spec §16.9 says most models expose add/update/remove; child models do not | `back/src/*/mod.ts`; CRUD only for content models | Treat §16.9 as a guideline, not a contract. Plan only verified acts. |
| B-02 | Spec §15.2 names the curriculum parent relation `parent`; actual names are `course.learningPath`, `module.course`, `lesson.module` | `back/models/{course,module,lesson}.ts` | Use actual relation names in DTOs. |
| B-03 | Spec §16.1 cites `utils/errors.ts`; actual file is `utils/throwError.ts` | `back/utils/throwError.ts` | Documentation path fix; do not change backend. |
| B-04 | Spec lists error codes but omits `MEDIA_UPLOAD_FAILED`; `AGENTS.md` requires it | `back/utils/throwError.ts` | Android must map it distinctly. |
| B-05 | Roadmap says `lessonProgress` has no read/resume; `resolveResume` exists but is unwired | `utils/resumeResolver.ts` (no callers), `src/lessonProgress/mod.ts` | Resume remains **BACKEND-BLOCKED**. |
| B-06 | `user.register` returns no tokens, but auth UI might assume auto-login | `src/user/register/register.fn.ts` | Register then call `user.login`. |
| B-07 | `aiReview.gets` is Reviewer/Admin/Manager only, not a learner history endpoint | `src/aiReview/gets/gets.val.ts` + grantAccess | Do not use it for learner critique history. |
| B-08 | `skill/` has no acts; skill catalog cannot be listed | `back/src/skill/` empty | Profile shows progress only; catalog filters blocked (D-10). |
| B-09 | Sync acts exist but correctness issues are documented | Roadmap, `back/utils/sync.ts` | Offline/sync Deferred (D-08). |
| B-10 | Design-system approval metadata was previously inconsistent with `AGENTS.md`, which treats CAMAI tokens as authoritative | `DESIGN_SYSTEM.md` document control; `AGENTS.md` §5 | Resolved: D-01 approved v1.2 and the 2026-11-10 addendum approved v1.3; tokens govern implementation. |

---

# 9. Local Data and Storage

## 9.1 Storage Policy Matrix

| Data class | Storage | Retention | Encryption | Approval |
|---|---|---|---|---|
| Access token | Memory + Keystore-backed encrypted store | Until expiry/logout | Keystore | D-18 |
| Refresh token | Keystore-backed encrypted store | Until logout/reuse | Keystore | D-18 |
| Selected `activeRoleId` | Keystore-backed/encrypted or non-sensitive DataStore | Until session change | Keystore where sensitive | D-18 |
| User preferences (language, grid, guidance) | DataStore | Until reset | Not sensitive | Phase 5/8 |
| Privacy consent | Server (`user.settings`) + local cache | Account lifetime | Server source | Phase 8 |
| Lesson progress | Server only (read act missing) | Server | Server | Resume blocked |
| Practice drafts | Scoped internal storage | Until submit/discard | App sandbox | Phase 6 |
| Temporary capture | App cache/temp dir | Until review/use/discard | App sandbox | Phase 5 |
| User-owned original photo | MediaStore/app storage **only if D-17 approved** | Policy-defined | App sandbox/MediaStore | D-17 |
| Uploaded photo copy | Private server storage | Backend retention | Server | Phase 6 |
| Image cache | Disk cache (image loader, D-07) | Size/time bounded | App sandbox | D-07 |
| Notes offline cache | Room/DataStore **only if approved** | Until sync | App sandbox | Deferred |
| Analytics queue | Room/DataStore **only if approved** | Bounded | App sandbox | Deferred |

**Hard rule:** capture, user original, uploaded copy, and cache are four distinct policies. Do not conflate them.

## 9.2 DataStore

- `androidx.datastore:datastore-preferences` 1.3.0 is declared but **not wired**.
- Use Preferences DataStore for small non-sensitive settings; use a typed Proto/JSON store only if justified.
- Do not store tokens in plain DataStore.
- Do not store large objects or lists in DataStore.

## 9.3 Authentication Token Storage

- Use Android Keystore-backed encryption (for example an AES/GCM key in Keystore with ciphertext in a private store) or an approved equivalent.
- Never plain `SharedPreferences`; never logs; never crash reports.
- Provide a single `TokenStore` interface in `:data` or a dedicated secure-storage boundary; expose only suspend functions.
- Clear all tokens and user-scoped state on logout, reuse detection, or account deletion completion.

## 9.4 Temporary Capture and Original Retention

| Policy | Behavior | Default |
|---|---|---|
| Temporary capture | Written to app cache for review; deleted on discard or after use | Always |
| User-owned original | Saved to MediaStore/app gallery only after explicit user action | **Off** until D-17 |
| Uploaded copy | Private backend storage via `file.requestUpload` | On submit only |
| Image cache | Bounded disk/memory cache for displayed images | On display only, if D-07 approved |

- Never upload continuously.
- Never retain a capture silently in user-visible storage.
- Clean temp files on failure, cancellation, and app start.

## 9.5 Session Restoration and Process Death

- On cold start, read tokens, validate/refresh once, fetch `user.getMe`, then select the active role.
- No authenticated UI may render before validity is known.
- Process death: restore navigation arguments and small UI state with `rememberSaveable`/`SavedStateHandle`; refetch authoritative data and show skeletons.
- Do not present stale partial data as current.
- Cancel in-flight work on ViewModel clear; never leak scopes.

## 9.6 Offline and Sync

- Offline support is **Deferred** (D-08). Do not claim queued sync, guest mode, or offline submission.
- Room/WorkManager remain unwired until a verified sync contract and an approved offline task exist.
- Network availability is currently exposed by `ConnectivityRepository` (`callbackFlow` + `awaitClose`), which is the correct pattern to extend.

## 9.7 What Must Not Be Introduced Without Approval

- Room or any database.
- DataStore beyond approved settings.
- WorkManager/background sync.
- Image-loading library (D-07).
- Any new storage SDK or cloud cache.
- Plaintext token storage.

---

# 10. Camera and Photography Experience

## 10.1 Current State

- `:core:camera` exists with only `CameraMode { PREVIEW, PHOTO_CAPTURE, FRAME_ANALYSIS }`.
- CameraX 1.6.2 is declared in the version catalog but not wired; the module is not a dependency of `:app`.
- `CAMERA` permission is **not** declared.
- No preview, capture, analysis, or settings implementation exists.

## 10.2 CameraX Implementation Plan

| Area | Requirement |
|---|---|
| Boundary | `:core:camera` exposes a camera boundary (provider/use-case facade), never CameraX types to feature UI |
| Lifecycle | Bind use cases to a `LifecycleOwner`; unbind on disposal; never leak provider/executor |
| Preview | `PreviewView` with correct scale type, target rotation, and mirroring |
| Capture | `ImageCapture` with flash, timer, ratio, and target rotation; save via `OutputFileOptions` |
| Analysis | `ImageAnalysis` off main thread; close `ImageProxy` promptly; backpressure strategy |
| Focus | Tap-to-focus with `FocusMeteringAction`; show reticle and failure state |
| Exposure | `CameraControl` exposure compensation within device range; accessible values |
| Zoom | Pinch + accessible control; clamp to `zoomState` |
| Flash | Off/Auto/On only when supported; text + icon state |
| Timer | Off/3s/10s; countdown announced; cancel |
| Aspect ratio | Supported ratios only; no unsupported control |
| Lens/camera | Front/back switch; lens preference where exposed |
| Hardware capability | Query and hide unsupported controls; explain absence |
| Permissions | Request `CAMERA` at point of use with rationale; graceful denial; Open settings |
| Privacy | No background capture/recording; no continuous upload |

## 10.3 Capability vs AI Distinction

| Capability | Source | Allowed on Android |
|---|---|---|
| Preview, capture, zoom, flash, timer, focus, exposure | CameraX/device | Yes, after scoped task |
| Composition guidance, scene signals, suggestions | No verified backend or client pipeline | **No.** Show “No guidance available” |
| AI photo critique | Backend AI gateway | Yes, read-only, Phase 7 |
| Deterministic lab scoring | Local engine + backend vectors | Yes, Phase 6 |

Never display simulated composition guidance, fake subject detection, or invented scene intelligence.

## 10.4 Storage Policy (Camera)

| Artifact | Location | Lifetime |
|---|---|---|
| Preview frames | Memory/GPU | Transient |
| Captured temp image | App temp/cache | Until review/use/discard |
| User original | MediaStore/app storage | Only with explicit save and D-17 |
| Submission upload | Private server | Backend retention |
| Displayed cache | Image loader cache | Bounded, D-07 |

## 10.5 Acceptance and Testing

- `AC-CAM-1..5` from §2.4.
- Instrumented tests on `CAMAI_Pixel`; physical-device verification required for focus/exposure/zoom/flash/ratio/mirroring.
- Permission grant/denial, rotation, lifecycle disposal, low-light/error paths.
- Mirroring: the shutter, grid, reticle, and preview are not mirrored.
- 200% font: controls move to a tray rather than covering the preview.

---

# 11. Learning and Practice

## 11.1 Learning Model

```text
LearningPath → Course → Module → Lesson → Blocks
                                      ├── explanation
                                      ├── example
                                      ├── interactiveDemo
                                      ├── photoLab
                                      ├── prediction
                                      ├── challenge
                                      ├── practice
                                      └── reflection
```

Verified block enum: `explanation`, `example`, `interactiveDemo`, `photoLab`, `prediction`, `challenge`, `practice`, `reflection`.

## 11.2 Lesson Discovery

- Catalog reads published content only.
- Order: curriculum, not alphabetical.
- Locked lessons remain readable with a prerequisite explanation.
- Search matches title and skill; never unpublished body.
- No invented catalog or seed.

## 11.3 Lesson Detail and Renderer

- Stateless screen receives a content model; route collects state.
- Hero, title, skill, duration, progress, blocks, notes, footer.
- 640dp max reading measure; `bodyLarge`; diagrams aligned to the token grid.
- One primary action per viewport; sticky footer allowed.
- Prediction requires a choice before reveal; feedback explains why.
- Video: no autoplay with sound; captions + pause required.
- Deterministic challenge results are separate from AI commentary.
- Completion ≠ mastery.

## 11.4 Progress and Resume

| Concern | Verified state | Android behavior |
|---|---|---|
| `lessonProgress.start` | Exists | Call before update; idempotent on client guard |
| `lessonProgress.update` | Exists, requires existing progress | Write `currentBlock` on block change with debounce |
| `lessonProgress.complete` | Exists, idempotent if completed | Mark completion once |
| Read/resume | **Missing** | Do not claim resume; show “Resume unavailable” honestly |
| `resolveResume` util | Exists, unwired | Cannot be used by Android |

Local UI state (current block, scroll, prediction draft) is not the same as persisted progress. Distinguish them explicitly in the UI.

## 11.5 Practice Flow

1. Assignment detail: objective, constraints, requirements, required concept, due date, evidence count.
2. Capture or import.
3. Local validation + EXIF extraction (optional).
4. Upload with per-file progress.
5. Submit with `operationId`, note, optional EXIF.
6. Pending review state; no score until returned.
7. Critique when valid.

## 11.6 Challenges

- Explicit states: DRAFT → AVAILABLE → IN_PROGRESS → SUBMITTED → SCORED → COMPLETED, with NEEDS_RETRY branch.
- Deterministic scoring is local/backend formula-based; AI never overrides it.
- Score denominator shown; threshold backend-defined (D-14).
- No invented pass threshold or score scale.

## 11.7 History and Comparison

- Practice history is **PARTIALLY/BACKEND-BLOCKED** until a learner list contract is verified.
- Photo comparison uses two images with labels and a non-drag accessible alternative.
- Missing images show a placeholder, never a fabricated image.

## 11.8 Notes in Learning

- Note target is always visible (lesson/lab/practice/photo).
- Notes are user-owned; server CRUD exists.
- Offline editing only if persistence exists.

---

# 12. AI Photo Intelligence

## 12.1 Verified Backend Output

| Field | Type | Notes |
|---|---|---|
| `summary` | string | Model commentary |
| `strengths` | array | Evidence-based |
| `issues` | array | Evidence-based |
| `evidence` | array | Must be traceable to the submission |
| `actions` | array | Improvement suggestions |
| `nextExercise` | object/value | Next activity |
| `confidence` | 0–1 | Only display if returned |
| `modelVersion` | string | Persist/display for traceability |
| `promptVersion` | string | Persist/display for traceability |

Schema validation and truthfulness checks run before persistence. Do not assume exact item shapes until Android contract tests exist.

## 12.2 User Experience

| State | Copy/behavior |
|---|---|
| Queued | “Review queued” + expected next step; keep submission visible |
| Running | “Reviewing your photo”; reduced-motion static fallback |
| Valid | Render summary, strengths, issues, evidence, actions, next exercise |
| Empty result | “No specific feedback returned” + retry option; not success |
| Failed | Specific cause + retry if policy allows |
| Unavailable | `AI_UNAVAILABLE` explanation; no fake result |
| Quota | `QUOTA_EXCEEDED` explanation; retry later |
| Offline | Critique requires network; no offline AI claim |

## 12.3 Critique Categories

Composition, exposure, focus, depth of field, motion, lighting, color, background, subject separation, visual storytelling, assignment compliance, technical metadata. Render only categories the backend returns; if a category has no finding, say “No specific issue found” rather than inventing one.

## 12.4 Truthfulness Rules

- Never invent EXIF, settings, confidence, scores, or reviewer decisions.
- Separate measured facts from interpretation.
- State uncertainty when evidence is insufficient.
- No professional-certification or objective-art claims.
- Recommendations connect to the current skill/assignment.
- Links are validated internal routes; no arbitrary URLs.

## 12.5 Retry

- `aiReview.retry` exists for Reviewer/Admin/Manager. Learner-triggered retry is not verified; do not expose it until the policy is approved.
- Android retry for failed submission/upload follows the upload/submission contract.
- `AI_UNAVAILABLE`/`QUOTA_EXCEEDED` are retryable at the boundary.

## 12.6 Conversation and Reviewers

- AI conversation: **BACKEND-BLOCKED**; composer absent/disabled.
- Reviewer decisions: **BACKEND-BLOCKED**; no Android reviewer flow (D-11).
- Do not fabricate chat history, reviewer notes, or decisions.

## 12.7 Evidence and Privacy

- Evidence images use signed URLs; never log URLs or storage keys.
- Provide text alternatives for evidence crops/diagrams.
- Respect signed-URL expiry; handle 403/404 with a retry.
- No image bytes in analytics.

---

# 13. Profile and Personalization

## 13.1 Profile Structure

| Section | Content | Source | Readiness |
|---|---|---|---|
| Header | Avatar/initials, display name, role, account context | `user.getMe` | PARTIALLY UNBLOCKED |
| Headline progress | One skill ring with mastery label | `skillProgress.getOverview` | PARTIALLY UNBLOCKED |
| Stats | Lessons completed, challenges, practice submissions | Real backend aggregates only | PARTIALLY UNBLOCKED |
| Skill rows | Remaining skills with state/confidence | `skillProgress.gets` | PARTIALLY UNBLOCKED |
| Achievements | Earned/locked icon + label + date | `userAchievement.gets` | PARTIALLY UNBLOCKED (seed unknown) |
| Notes entry | Personal notebook | `note.gets` | UI-READY after client work |
| Actions | Library (gated), Settings, Export (gated), Sign out | Mixed | PARTIALLY UNBLOCKED / BLOCKED |

## 13.2 Server-Persisted vs Device-Local

| Preference | Storage | Notes |
|---|---|---|
| Language | Server `settings.language` | Default `"en"`; product is English-only |
| Push/email notifications | Server `settings.notifications` | UI only; delivery not implemented |
| AI processing consent | Server `settings.privacy.aiProcessingConsent` | Required before submission |
| Analytics consent | Server `settings.privacy.analyticsConsent` | Default `true` |
| Grid default, guidance toggle, lens preference | Device DataStore | No verified server contract |
| Reduced motion | System setting | In-app override optional (D-16) |
| Original capture retention | Device | D-17 |

## 13.3 Progress and Mastery

- Mastery states from the backend: `unseen`, `learning`, `practicing`, `competent`, `mastered`. The master specification uses a different vocabulary (NOT_STARTED → INTRODUCED → PRACTICING → DEVELOPING → COMPETENT → MASTERED). **Contradiction:** use the backend model for data; use spec language only if a mapping is approved. Do not display a second invented scale.
- Preserve raw evidence; do not derive a mastery value client-side.
- One headline ring per screen; remaining skills as rows.
- No charts without data.

## 13.4 Achievements

- Icon + label + date.
- Locked achievements visible but muted and labelled.
- No fake streak, engagement metric, or invented achievement.
- Empty state if the backend returns none.

## 13.5 Notes

- Note list, filters (target type, pinned), search.
- Target context always visible.
- Editor supports create/edit/pin/delete.
- Offline behavior honest; no fake sync.

## 13.6 Settings and Account

- Grouped rows (Account, Camera, Learning, Accessibility, Language (English only, display-only), Privacy, Data, About).
- Every visible setting has behavior. Rows without behavior or an approved decision are omitted or disabled with an explanation.
- Downloads (D-08), reminders (no delivery), original-capture retention (D-17), lens preference (no contract), reduced-motion override (D-16), export (D-13), and a language selector (out of scope) are gated.
- Destructive rows use `error` color and confirmation.
- Export is disabled with an explanation until an act exists.
- Account deletion remains **partially unblocked**: `user.deleteMe` exists, but cascade deletion, media cleanup, session invalidation, and export completeness are not verified for the client.
- Sign out clears tokens, selected role, user-scoped caches, and authenticated navigation state.

---

# 14. Security and Privacy

## 14.1 Authentication and Token Lifecycle

| Requirement | Rule |
|---|---|
| Access token | Short-lived, attached as bearer; never logged |
| Refresh token | Rotating; Keystore-backed storage; single-flight refresh |
| Reuse detection | Clear all local session state and route to sign-in |
| Session expiry | No authenticated UI until validity is known |
| Logout | Revoke server session where possible; always clear local state |
| Account deletion | Confirm consequence; do not claim full deletion until backend verification |

## 14.2 Secure Storage

- Tokens: Keystore-backed encryption; no plain preferences.
- Sensitive image URLs: memory only; never persisted in logs or analytics.
- Notes and personal data: app sandbox; no world-readable files.
- Backups/device transfer: excluded (`allowBackup=false`, `data_extraction_rules.xml` excludes root).
- `android:exported` explicit and minimal; only `MainActivity` is exported.

## 14.3 Photo Privacy

- Private by default; signed URLs only.
- No continuous upload; no background capture/recording.
- Explicit AI consent before submission.
- No image bytes in analytics.
- Delete/retention policy must be backend-verified before claiming deletion.

## 14.4 Upload Security

- Validate type, size, and decodability locally; server re-validates size, MIME, magic bytes.
- Do not trust client MIME alone.
- Do not expose storage keys.
- Use short-lived upload URLs and headers exactly as returned.
- `MEDIA_UPLOAD_FAILED` is distinct.

## 14.5 Permissions

| Permission | Current | When to add |
|---|---|---|
| `INTERNET` | Declared in `:app` | Already present |
| `ACCESS_NETWORK_STATE` | Declared in `:data` | Already present |
| `CAMERA` | Absent | With the scoped CameraX task, at point of use |
| Storage/media read | Absent | Only with the feature and scoped-storage path |
| Location | Absent | Not needed; do not add |
| Notifications | Absent | Only with delivery implementation |

## 14.6 Network Security

- TLS in release; cleartext disabled in release.
- Debug cleartext restricted to `10.0.2.2`, `localhost`, `127.0.0.1`.
- No certificate pinning without a rotation plan and approval.
- Base URL from `BuildConfig` only; no hardcoded alternate hosts.

## 14.7 Sensitive Data Handling

- Redact `Authorization`, `token`, refresh tokens, signed URLs, storage keys, email/mobile, note bodies.
- Do not include personal data in crash reports.
- Do not log AI prompts or image-derived metadata that could identify a user.
- Disable debug body logging in release (already configured).

## 14.8 Security Requirements Before Implementation

| ID | Requirement | Blocks |
|---|---|---|
| SEC-01 | Keystore-backed token store designed and reviewed | Auth, any authenticated screen |
| SEC-02 | Single-flight refresh + reuse handling | Auth, shell |
| SEC-03 | Stable-code error mapper with redaction | All features |
| SEC-04 | Signed-URL logging policy | Media, AI, Library |
| SEC-05 | Consent gate before submission | Practice, AI |
| SEC-06 | Account-deletion data-handling verification | Delete UI |
| SEC-07 | Permission rationale/denial flows | Camera |
| SEC-08 | No secrets in `BuildConfig`/resources/logs | Release |

## 14.9 OWASP MASVS Alignment

Use `mobile-code-review`, `android-intent-security`, and `android-permissions-security` during implementation. Verify MASVS-STORAGE, MASVS-CRYPTO, MASVS-AUTH, MASVS-NETWORK, MASVS-PLATFORM, and MASVS-CODE concerns before release. Do not claim compliance without evidence.

---

# 15. Accessibility and Localization Readiness

## 15.1 Localization Readiness

- The product language is **English only (LTR)**. Do not add Persian strings, RTL variants, RTL test passes, or localization infrastructure now.
- All user-facing strings still live in string resources; no hardcoded UI text. This is ordinary Android hygiene, not a localization commitment.
- Use `start`/`end` instead of `left`/`right`, and string resources instead of literals, so a future localization decision is not blocked.
- Directional icons use explicit glyphs; no RTL mirroring is required. Do not mirror camera preview, grid, reticle, or shutter.
- Numerics and EXIF values are displayed as-is; no bidi embedding is required for English-only content.
- Language selection: server `settings.language` defaults to `"en"`. No Persian catalog is verified in the backend and none is planned.

## 15.2 English Typography

- Current `Type.kt` has 8 of 15 roles and no bundled font.
- Phase 1 uses the platform default font; no font is bundled. The full strategy and alternatives are in `DESIGN_SYSTEM.md` §5.2.
- D-03 (Latin/English font strategy) is approved: Phase 1 uses the platform default and bundles no font. A bundled Latin font requires a future approved scoped task, not a side effect of Phase 1.
- Verify line height and tracking at 200% font scale for the approved type scale.
- Do not introduce Persian/Arabic fonts or script-specific tracking rules.

## 15.3 Screen Readers

- Meaningful images/icons: descriptive `contentDescription`; decorative: `null`.
- Describe the action, not the icon.
- Merge semantics for compound rows/cards that act as one item.
- Use `stateDescription` for custom states.
- Announce progress, selection, errors, and pending states.
- Test primary flows with TalkBack.

## 15.4 Touch Targets and Contrast

- Minimum 48×48dp for every interactive element.
- WCAG AA: 4.5:1 for normal text, 3:1 for large text and meaningful icons.
- Do not rely on color alone.
- Measure and record contrast for changed tokens.

## 15.5 Font Scaling and Dynamic Text

- Support 200% font scale without clipping/overlap.
- Prefer wrapping and min-height over fixed heights.
- Camera controls move to a tray at large font.
- Long lesson text and findings must remain readable.
- Do not disable font scaling globally.

## 15.6 Keyboard, Focus, and TV/Desktop

- Logical focus order; visible focus indicators.
- Hardware keyboard: Enter/Space activate, Escape dismisses.
- Compose focus properties for multi-pane and camera controls where relevant.
- TV/desktop are not current targets; do not add speculative focus infrastructure.

## 15.7 Reduced Motion

- Follow the system setting by default. This baseline is **mandatory** and is not gated by D-16. The implementable contract (source, `CamaiMotion` API, duration table, static alternatives, tests) is `DESIGN_SYSTEM.md` §13.4.
- Provide static alternatives for progress/streaming indicators.
- No looping decorative animation.
- An in-app override is optional and only with D-16 approval. Without that approval, system-only is the complete behavior.

## 15.8 Accessibility Acceptance

- `AC-A11Y-1` Every implemented screen passes TalkBack primary flow.
- `AC-A11Y-2` Every interactive target ≥48dp.
- `AC-A11Y-3` Every meaningful image/icon has a label.
- `AC-A11Y-4` 200% font has no clipping.
- `AC-A11Y-5` English LTR screens pass at 200% font scale with no clipping.
- `AC-A11Y-6` Contrast ratios recorded and AA-compliant.

---

# 16. Testing Strategy

## 16.1 Test Layers

| Layer | Scope | Tools | Location |
|---|---|---|---|
| Unit | Pure logic, mappers, validators, error mapping, deterministic engine | JUnit 4, MockK | `src/test` |
| ViewModel | State reduction, events, effects, error mapping | JUnit 4, coroutines-test, MockK | `src/test` |
| Repository | DTO mapping, caching, retries | JUnit 4, MockWebServer | `:data`/`:core:network` tests |
| Contract | Lesan envelope, DTO parsing, error codes with verified fixtures | MockWebServer + JSON fixtures | `:core:network`/`:data` |
| Navigation | Route uniqueness, arguments, back, restoration | Compose UI test / unit | `:app` |
| Compose UI | Stateless screens, semantics, states, interactions | `ui-test-junit4` | `androidTest` |
| Integration | Auth→shell, upload→submit, lesson→practice | Compose + fakes | `androidTest` |
| Camera | Permission, preview, capture, lifecycle | CameraX test + instrumentation | Physical/emulator |
| Lifecycle | Rotation, process death, disposal | instrumentation | `androidTest` |
| Offline | Connectivity, honest states | fakes | unit/UI |
| Accessibility | TalkBack, semantics, contrast, font scale | Accessibility Scanner + manual | Manual/instrumentation |
| Screenshot | Visual regression | Tool approved by D-06 | Baselines |

## 16.2 Current Test Assets (Verified)

- `CamaiDestinationTest` — route/destination behavior.
- `HomeViewModelTest` — connectivity-driven state.
- `AppResultTest` — result/error helpers.
- `NetworkFoundationTest` — MockWebServer success/HTTP error.
- `PlaceholderScreenTest` — semantics of the placeholder.

## 16.3 Commands (From `mobile/android/`)

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :core:designsystem:assembleDebug
./gradlew :core:network:test
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

If the JDK 25 Gradle daemon crashes in the C2 JIT compiler, re-run with `--no-daemon` and run tasks separately. This is an environment issue, not a project defect.

**Not run for this document.**

## 16.4 Determinism Rules

- No real network, sleeps, clock dependence, or shared mutable state.
- Controlled dispatchers with `runTest`.
- Fixtures verified from `back/`, never invented.
- No mock-provider AI output presented as real.
- Tests assert stable codes and user-facing state, not internal error strings.

## 16.5 Visual QA Matrix

| Dimension | Required |
|---|---|
| Theme | Light, dark |
| Direction | English LTR only |
| Font scale | 100%, 200% |
| Window | Compact phone, medium tablet/foldable, expanded |
| Motion | Normal, reduced motion |
| Data | Loading, empty, content, error, offline, pending, permission |
| Camera | Rationale, denied, initialising, active, guidance unavailable, capture, error |
| Media | Tile, viewer, missing-image placeholder |

Emulator (`CAMAI_Pixel`) covers layout, states, and navigation. Physical device covers camera hardware, focus/exposure/zoom/flash, orientation, and real-world performance.

## 16.6 Testing Gaps to Close

- Lesan envelope tests exist (`LesanClientTest`, 7 cases); auth/token and DTO contract tests remain open.
- No auth/token tests.
- No DTO/mapper contract tests.
- No screenshot harness (D-06).
- No camera tests (CameraX unwired).
- No accessibility automation.
- No process-death tests.

---

# 17. Performance and Reliability

## 17.1 Startup

- Keep the splash/session gate minimal; no blocking network on the main thread.
- Validate session asynchronously; render a stable loading state.
- Avoid eager initialization of unwired subsystems.
- Proposed target (not approved): cold start under 2s on a mid-range device; measure before optimizing.

## 17.2 UI Responsiveness

- Keep Compose stable: immutable models, stable list keys, `contentType`.
- Avoid allocations and I/O in composition.
- Defer state reads to layout/draw where possible.
- Use `derivedStateOf` inside `remember` for derived values.
- Do not sort/filter inside lazy item blocks.

## 17.3 Image Loading

- No image library until D-07 is approved.
- Decode at display size; never load full-resolution into memory for thumbnails.
- Cache bounded; signed URLs must not be persisted in logs.
- Handle missing/expired images with placeholders.

## 17.4 Memory and Large Images

- Camera captures can be large; use sampled decoding and proper orientation.
- Close streams and image proxies promptly.
- Avoid retaining bitmaps in ViewModels.
- Test with large photos and slow devices.

## 17.5 Camera Lifecycle

- Unbind on disposal; release executor/provider.
- Pause analysis when backgrounded.
- Handle rotation without leaking.
- Do not capture in background.

## 17.6 Background Operations and Cancellation

- Work tied to `viewModelScope` or lifecycle-aware scopes.
- Cancel on screen disposal; rethrow `CancellationException`.
- No unstructured launches.
- No `GlobalScope`/main-thread `runBlocking`.

## 17.7 Error Recovery and Network Failure

- Per-section retry; keep content visible.
- Distinguish offline from server failure.
- Do not auto-retry destructive or non-idempotent writes blindly.
- Preserve drafts on upload/submission failure.

## 17.8 Battery and Process Death

- Avoid continuous camera analysis when not visible.
- Do not poll in the background.
- Restore small state; refetch authoritative data after process death.

## 17.9 Performance Targets Policy

Proposed targets must be labelled **PROPOSED** until approved. Do not present them as requirements. Measure release builds, not debug builds. Do not enable/disable minification or baseline profiles as a side effect of an unrelated task.

---

# 18. Build and Release Readiness

## 18.1 Build Configuration (Verified)

| Item | Value |
|---|---|
| AGP | 9.5.1 (built-in Kotlin; no `kotlin-android` plugin) |
| Kotlin | 2.3.21 |
| KSP | 2.3.13 |
| Gradle | 9.9.0 |
| compileSdk / targetSdk | 37 / 37 |
| minSdk | 26 |
| Java/Kotlin target | 17 |
| Compose BOM | 2026.09.00 |
| Debug suffix | `.debug`; version name suffix `-debug` |
| Release minify | `isMinifyEnabled = false` (current) |
| Signing | Not configured (no secrets committed) |

## 18.2 Build Variants

- `debug`: cleartext network config for local hosts; body logging enabled; no minification.
- `release`: cleartext disabled; logging disabled; minification currently off.
- Base URL override: `-Pcamai.api.baseUrl=http://192.168.1.20:1405/`.

## 18.3 Signing

- Release signing must use external configuration (environment/keystore outside VCS).
- Never commit keystores, passwords, or `local.properties`.
- Do not create signing keys during this documentation task.

## 18.4 R8 / ProGuard

- Current release disables minification.
- Enabling R8 is a separate approved hardening task.
- Keep rules minimal and justified; do not add broad package-wide rules.
- Verify Hilt, serialization, and Retrofit keep rules when R8 is enabled.
- Use `r8-analyzer` when hardening.

## 18.5 Dependency Management

- Version catalog `gradle/libs.versions.toml` is the single source.
- Pin versions; no dynamic versions.
- Justify every new dependency; check provenance, maintenance, license.
- Do not change SDK/AGP/Kotlin/Gradle baselines as a side effect.
- Room/DataStore/WorkManager/CameraX are declared but not wired; wire only in scoped tasks.

## 18.6 Versioning

- `versionCode 1`, `versionName 0.1.0` currently.
- Increment deliberately with release scope; do not bump as a side effect.

## 18.7 Manifest and Permissions

- `INTERNET` (`:app`), `ACCESS_NETWORK_STATE` (`:data`).
- `allowBackup=false`; data extraction excludes root.
- `MainActivity` exported with launcher intent.
- Add `CAMERA` only with the camera task.
- No location permission.
- Debug network security config only in `src/debug`.

## 18.8 App Size and Crash Reporting

- No crash reporting dependency currently; adding one requires approval and privacy review.
- Redact tokens and personal data if added.
- Monitor APK/AAB size after adding fonts/icons/images.
- Baseline profiles are a separate hardening task.

## 18.9 Release Testing

- All required gates in Phase 9.
- Physical-device camera verification.
- English LTR, 200% font, reduced motion.
- Offline/error/pending states.
- No fabricated data in the release scope.
- Blocked features disabled or excluded with honest messaging.

## 18.10 Release Gates

| Gate | Requirement |
|---|---|
| Build | `:app:assembleDebug` passes |
| Unit tests | `test` / `testDebugUnitTest` passes |
| Lint | `lintDebug` zero errors; warnings triaged |
| Instrumentation | Relevant `connectedDebugAndroidTest` on `CAMAI_Pixel` |
| Accessibility | No blocking issues; TalkBack primary flows |
| Contrast | AA ratios recorded |
| Font scale | 200% without clipping |
| Direction | English LTR only; no RTL gate |
| Navigation | Back, deep links, restoration |
| Camera | Permission/preview/capture/lifecycle |
| Honesty | No fabricated capability/data |
| Scope | No unrelated changes |

---

# 19. Open Decisions D-01 to D-19

All decisions are preserved. **D-01–D-04 were approved on 2026-11-10. D-05, D-06, D-07, D-14, D-15, D-16, D-17, D-18, and D-19 are APPROVED on 2026-11-10 during Phase 0 finalization. D-08 and D-11 are DEFERRED; D-09, D-10, D-12, and D-13 are BLOCKED.** Statuses: APPROVED, PENDING APPROVAL, DEFERRED, BLOCKED, VERIFIED. “Last responsible phase” is the latest phase by which the decision must be recorded. Unresolved decisions are Pending Approval unless an owner explicitly records a deferral or block. **Phase 0 is approved/closed; Phase 1 is not started and is not authorized.**

## D-01 — Design Authority

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Evidence | Product owner approval on 2026-11-10 of `DESIGN_SYSTEM.md` v1.2 as the official Android design authority, followed by an explicit 2026-11-10 addendum approving v1.3 as the current official authority. `DESIGN_SYSTEM.md` v1.3 records both approvals and the Phase B P0 corrections in its change log. `AGENTS.md` treats CAMAI tokens as authoritative. |
| Options | (a) Accept `DESIGN_SYSTEM.md` as design authority; (b) accept with changes; (c) reject |
| Recommended | (a) Accept `DESIGN_SYSTEM.md` as the visual authority, with CAMAI palette/direction already binding through `AGENTS.md` |
| Reasoning | Prevents visual drift; provides one source for tokens/components/screens. The product owner selected option (a). |
| Consequences | `DESIGN_SYSTEM.md` is the approved visual authority; Phase 1 token/component work may follow it once Phase 1 is authorized. Substantive changes require a dated design-system revision. |
| Dependencies | None |
| Last responsible phase | Phase 0 (recorded) |
| Required approval | Product owner (approved 2026-11-10) |

**Approval note (2026-11-10):** The product owner approved `DESIGN_SYSTEM.md` v1.2 as the official Android design authority. A separate 2026-11-10 decision then approved v1.3 as the current official Android design authority (D-01 addendum). The v1.2 approval remains part of the record; v1.3 is the current approved revision. This addendum does not authorize Phase 1 or implementation.

## D-02 — Premium Dark Direction

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Evidence | `DESIGN_SYSTEM.md` §1, §3, §4; `AGENTS.md` §5; implemented fixed dark/light schemes in `CamaiTheme`; product-owner approval recorded 2026-11-10 |
| Options | (a) Premium Dark primary with preserved light scheme; (b) system light/dark equal; (c) dynamic color |
| Recommended | (a) |
| Reasoning | Photography-first, brand-coherent; dynamic color would replace CAMAI identity. The product owner selected option (a) and prohibited dynamic color. |
| Consequences | Dark is the primary presentation; light remains supported; dynamic color stays disabled. |
| Dependencies | D-01 (approved 2026-11-10) |
| Last responsible phase | Phase 0 (recorded) |
| Required approval | Product owner (approved 2026-11-10) |

**Approval note (2026-11-10):** The product owner approved Premium Dark as the primary theme, retained Light Mode, and prohibited Dynamic Color. No dynamic-color implementation is authorized.

## D-03 — Latin/English Font Strategy

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Evidence | `Type.kt` defines 8 of 15 roles with no `fontFamily`; there is no `res/font`; `DESIGN_SYSTEM.md` §5.2 defines an English-only font strategy. The product is English-only, so Persian/Arabic fonts are out of scope. Product-owner decision: English-only initial release. |
| Options | (a) Platform default font for Phase 1; decide a bundled Latin font later in a scoped task. (b) Bundle an open-source Latin variable font (for example Inter) in Phase 1. (c) Bundle a different licensed Latin font in Phase 1. |
| Recommended | (a) Platform default in Phase 1, with a scoped bundled-Latin-font task after Phase 1 if brand differentiation is still required. |
| Reasoning | No product requirement currently needs a brand font; bundling adds download size, licensing review, font-loading code, and 200% QA. The platform default is adequate for English and carries the least risk. |
| Consequences | Phase 1 ships the platform default and records that decision. If (b) or (c) is approved, the scoped task adds `res/font`, a `FontFamily`, the license record, measured size impact, and 200% QA. No Persian/Arabic font is added in any option. |
| Dependencies | D-01 (approved 2026-11-10); Phase 1 type-scale foundation |
| Last responsible phase | Phase 0 (recorded). Implementation in Phase 1 only if (b) or (c) is approved; otherwise a separate approved typography task. |
| Phase 1 gate | **Satisfied.** D-03 is approved. Phase 1 records the platform default and bundles no font unless a future task separately approves (b) or (c). Phase 1 itself remains unauthorized. |
| Required approval | Product owner (approved 2026-11-10) |

**Approval note (2026-11-10):** The product owner approved D-03 option (a): English-only initial release, LTR only, platform-default font in Phase 1, no Persian font, no RTL implementation, and no language selector. A bundled Latin font remains a future scoped task requiring its own approval. Do not describe future RTL support as implemented or guaranteed.

**Supersession note (2026-11-10):** This entry replaces the v1.1 "Vazirmatn timing" framing. Persian localization and Persian typography are out of scope; the decision now concerns only whether and when to bundle a Latin/English font.

## D-04 — Icon Strategy

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Evidence | Only `material-icons-core` is a dependency; `CamaiScreen` uses `AutoMirrored.Filled.ArrowBack`; one drawable exists (`ic_launcher.xml`); product-owner approval recorded 2026-11-10 |
| Options | (a) Per-icon Material Symbols Outlined vector drawables; (b) variable icon font; (c) `material-icons-extended` |
| Recommended | (a) |
| Reasoning | Controlled size/weight, no large dependency, precise rendering control, and an explicit drawable inventory (see `DESIGN_SYSTEM.md` §8.4 and §8.10). The product owner selected option (a). |
| Consequences | Each icon is a reviewed Material Symbols Outlined vector asset. No icon font and no `material-icons-extended` dependency are introduced. Legacy `material-icons-core` usage stays frozen until the drawable manifest replaces it. No RTL mirroring requirement. |
| Dependencies | D-01 (approved 2026-11-10) |
| Last responsible phase | Phase 0 (recorded); Phase 1/2 (implementation when authorized) |
| Required approval | Product owner (approved 2026-11-10) |

**Approval note (2026-11-10):** The product owner approved Material Symbols Outlined using per-icon Vector Drawables. This decision introduces no icon font and no additional Gradle dependency.

## D-05 — Navigation System

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Owner | Architecture Reviewer (named individual: awaiting assignment) |
| Approval authority | Architecture Reviewer + Human Partner |
| Decision date | 2026-11-10 |
| Reconsideration | A separate, approved Navigation 3 migration task with route mapping and tests |
| Evidence | Navigation Compose 2.10.2 in `libs.versions.toml`; `CamaiNavHost` uses Nav2 APIs; `AGENTS.md` §6; `DESIGN_SYSTEM.md` §11 |
| Options | (a) Keep Navigation Compose 2.10.2; (b) migrate to Navigation 3 |
| Recommended | (a) |
| Reasoning | Existing implementation is coherent; migration adds churn and mixed-stack risk |
| Consequences | Nav3 remains a documented future migration only |
| Dependencies | None |
| Last responsible phase | Phase 3 (before shell); Phase 0 recording |
| Required approval | Architecture + human partner |

## D-06 — Screenshot Testing

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) — framework choice only; no dependency added |
| Owner | Engineering + QA (named individuals: awaiting assignment) |
| Approval authority | Engineering + QA |
| Decision date | 2026-11-10 |
| Reconsideration | A replacement screenshot framework only via a new dated decision; Roborazzi 1.78.x is the pre-approved fallback |
| Evidence | No screenshot dependency; `README`/roadmap note no framework selected; AGP 9.5.1 meets the official AGP test-suite recommendation; Roborazzi 1.78.0 is AGP 9-compatible since 1.56.0 |
| Options | Roborazzi, Paparazzi, Shot, Compose preview screenshots, manual matrix |
| Recommended | Evaluate Roborazzi or Paparazzi in Phase 0; add via a scoped dependency task |
| Reasoning | Visual regression matters for a design-led app; choice affects CI and Compose compatibility |
| Consequences | Manual matrix until approved; no dependency added now |
| Dependencies | D-01 |
| Last responsible phase | Phase 2 (before screenshot baselines); Phase 0 recording |
| Required approval | Engineering + QA |

## D-07 — Image-Loading Library

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) — architecture choice only; no dependency added |
| Owner | Engineering + Performance + Security (named individuals: awaiting assignment) |
| Approval authority | Engineering + Performance + Security |
| Decision date | 2026-11-10 |
| Reconsideration | A different image loader or cache policy only via a new dated decision and privacy review |
| Evidence | No image-loading dependency; media URLs are signed and private; Coil 3.6.3 is Compose-first and uses OkHttp; Kotlin/Compose compatibility must be verified before adding the dependency |
| Options | Coil 3, Glide, platform/manual decoding |
| Recommended | Coil 3 if approved (Compose-first), with cache/privacy rules; otherwise manual sized decoding |
| Reasoning | Correct sizing/caching/memory is hard to hand-roll; signed URLs need careful cache keys |
| Consequences | No image library until approved; performance risk R-16 |
| Dependencies | D-01, privacy review |
| Last responsible phase | Phase 2 (before image-loading implementation); Phase 0 recording |
| Required approval | Engineering + performance + security |

## D-08 — Offline and Guest Mode

| Field | Value |
|---|---|
| Current status | **DEFERRED** (recorded 2026-11-10) |
| Owner | Product + Backend (named individuals: awaiting assignment) |
| Approval authority | Product + Backend |
| Decision date | 2026-11-10 |
| Reconsideration | Verified `sync.push/pull` conflict behavior, an approved offline task, and a Room/outbox design |
| Evidence | `sync.push/pull` exist but have documented correctness issues; Room/WorkManager unwired |
| Options | (a) Defer; (b) limited local reading; (c) full offline/guest |
| Recommended | (a) Defer until a verified sync contract and an approved offline task |
| Reasoning | Faking offline/sync would violate truthfulness rules |
| Consequences | No guest mode, no queued sync, no offline submission claim |
| Dependencies | Backend sync correctness |
| Last responsible phase | Phase 0 (record deferral); revisit Phase 9 |
| Required approval | Product + backend |

## D-09 — Photo Library Contract

| Field | Value |
|---|---|
| Current status | **BLOCKED** (recorded 2026-11-10) |
| Owner | Backend + Product (named individuals: awaiting assignment) |
| Approval authority | Backend + Product |
| Decision date | 2026-11-10 |
| Reconsideration | A dedicated library list act (lesson/skill/assignment/date/review/mastery, cursor by `_id`) and a delete/soft-delete act, both contract-tested |
| Evidence | No library-shaped list or delete act; `practiceSubmission.get/gets/submit` exist but do not provide the documented library shape; signed URL acts exist |
| Options | (a) Defer screen; (b) reduced read-only variant; (c) build after backend acts |
| Recommended | (a) Defer until list + delete acts are verified |
| Reasoning | A library without list/delete cannot be truthful |
| Consequences | Library and camera gallery entry disabled/gated |
| Dependencies | Backend list/delete |
| Last responsible phase | Phase 0 (record blocked); revisit Phase 4/8 |
| Required approval | Backend + product |

## D-10 — Skill Catalog Exposure

| Field | Value |
|---|---|
| Current status | **BLOCKED** (recorded 2026-11-10) |
| Owner | Backend + Product (named individuals: awaiting assignment) |
| Approval authority | Backend + Product |
| Decision date | 2026-11-10 |
| Reconsideration | Verified skill list/get catalog acts |
| Evidence | `back/src/skill/` contains only `.gitkeep`; `skillProgress` acts exist for progress only |
| Options | (a) Progress-only; (b) wait for catalog act; (c) client-side static catalog |
| Recommended | (a) Progress-only |
| Reasoning | Static catalog would fabricate content; progress reads are real |
| Consequences | No skill-catalog filters; profile depth limited |
| Dependencies | Backend catalog act |
| Last responsible phase | Phase 0 (record blocked); revisit Phase 6/8 |
| Required approval | Backend + product |

## D-11 — Reviewer Decisions

| Field | Value |
|---|---|
| Current status | **DEFERRED** (recorded 2026-11-10) |
| Owner | Product + Backend (named individuals: awaiting assignment) |
| Approval authority | Product + Backend |
| Decision date | 2026-11-10 |
| Reconsideration | A reviewer decision act plus an explicit Android-scope approval |
| Evidence | `reviewAssignment.assign/gets/revoke` exist; no decision act |
| Options | (a) Defer Android reviewer flows; (b) build after a decision act; (c) admin-only web |
| Recommended | (a) Defer Android reviewer flows |
| Reasoning | Learner app scope; decisions are missing |
| Consequences | No reviewer UI on Android |
| Dependencies | Backend decision act |
| Last responsible phase | Phase 0 (record deferral); revisit Phase 7 |
| Required approval | Product + backend |

## D-12 — AI Conversation

| Field | Value |
|---|---|
| Current status | **BLOCKED** (recorded 2026-11-10) |
| Owner | Backend + Product (named individuals: awaiting assignment) |
| Approval authority | Backend + Product |
| Decision date | 2026-11-10 |
| Reconsideration | Conversation/follow-up acts plus consent and prompt-injection controls |
| Evidence | No conversation/follow-up acts; `aiReview` exposes `getForAssignment`, `gets`, and `retry` only |
| Options | (a) Read-only critique, hide follow-up; (b) build after acts; (c) client-side scripted chat |
| Recommended | (a) |
| Reasoning | Scripted chat would fabricate AI capability |
| Consequences | AI Teacher is read-only |
| Dependencies | Backend conversation acts |
| Last responsible phase | Phase 0 (record blocked); revisit Phase 7 |
| Required approval | Product + backend |

## D-13 — Account Export

| Field | Value |
|---|---|
| Current status | **BLOCKED** (recorded 2026-11-10) |
| Owner | Backend + Product (named individuals: awaiting assignment) |
| Approval authority | Backend + Product |
| Decision date | 2026-11-10 |
| Reconsideration | An export act or data-export job plus privacy/legal review |
| Evidence | No export act under `back/src/user/` |
| Options | (a) Disable with explanation; (b) build after act; (c) client-side local export |
| Recommended | (a) |
| Reasoning | Client-side export would miss server data and mislead |
| Consequences | Export row disabled with copy |
| Dependencies | Backend export act |
| Last responsible phase | Phase 0 (record blocked); revisit Phase 8 |
| Required approval | Backend + product |

## D-14 — Score Scale and Pass Threshold

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) — backend-owned score and threshold; contract gap recorded |
| Owner | Product + Backend (named individuals: awaiting assignment) |
| Approval authority | Product + Backend |
| Decision date | 2026-11-10 |
| Reconsideration | A backend contract change that exposes an explicit numeric threshold and denominator |
| Contract gap | The backend returns integer `score` (0–100) and `passed`, plus `challengeResult.{score,passed,matchedControls,expectedControls}`. It does **not** return a numeric `passScore`/`threshold` or an explicit `denominator`/`maxScore` field. Android may display the 0–100 score as a percentage and the `passed` boolean; it must **not** display a numeric pass threshold or invent a points denominator until the backend exposes one. |
| Evidence | `utils/labScoring.ts` clamps `score` to 0–100 and applies `passScore` (default 70) server-side; `completeLabAttempt` stores `challengeResult.score/passed/matchedControls/expectedControls`; no Android scale is approved |
| Options | (a) Show denominator and backend threshold; (b) client-defined scale; (c) hide threshold |
| Recommended | (a) |
| Reasoning | Deterministic correctness is backend-owned; inventing a scale is forbidden |
| Consequences | Score UI depends on backend fields |
| Dependencies | Backend scoring response |
| Last responsible phase | Phase 6 |
| Required approval | Product + backend |

## D-15 — Tablet Rollout Order

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Owner | Product + Design (named individuals: awaiting assignment) |
| Approval authority | Product + Design |
| Decision date | 2026-11-10 |
| Reconsideration | D-09 unblocks Photo Library, or an explicit phone-only decision |
| Evidence | `adaptive` skill available; no adaptive implementation; Learning is the highest-value two-pane surface |
| Options | (a) Learning first, then Library; (b) all screens at once; (c) phones only |
| Recommended | (a) |
| Reasoning | Learning catalog/lesson benefits most from two-pane; Library is blocked |
| Consequences | Tablets phase later |
| Dependencies | D-09, Phase 3 shell |
| Last responsible phase | Phase 3 (decision); Phase 9 (audit) |
| Required approval | Product + design |

## D-16 — Reduced-Motion Override

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) — system setting only; the system reduced-motion baseline remains mandatory |
| Owner | Product + Accessibility (named individuals: awaiting assignment) |
| Approval authority | Product + Accessibility |
| Decision date | 2026-11-10 |
| Reconsideration | A separately approved Phase 8 accessibility/settings task |
| Evidence | No motion tokens or settings; the system reduced-motion baseline is a mandatory Phase 1 requirement and is not gated by D-16 |
| Options | (a) System setting only; (b) in-app override; (c) no reduced-motion support |
| Recommended | (a) System-only first; optional override later |
| Reasoning | Avoids contradicting the system; simpler. System-only is also the accessibility baseline. |
| Consequences | System reduced-motion support is mandatory in Phase 1 motion tokens (P1-10) and is not gated by D-16. D-16 governs only an optional in-app override. If approved, the override is implemented in Phase 8 settings (or Phase 3 only if the shell explicitly proposes an override). |
| Dependencies | Phase 1 motion tokens (system baseline); Phase 8 settings (optional override) |
| Last responsible phase | Phase 8 (override decision). If an in-app override is proposed earlier, record it before that phase; otherwise system-only is the complete behavior. |
| Phase 1 gate | **No.** The system baseline is mandatory; D-16 is not a Phase 1 prerequisite. |
| Required approval | Product + accessibility |

**Resolution note (2026-11-10):** Reduced-motion support has two parts. Respecting the system setting is a mandatory Phase 1 foundation requirement and needs no decision. The optional in-app override is D-16, **approved 2026-11-10 as system-only with no in-app override**; it does not block the mandatory system baseline.

## D-17 — Original-Capture Retention

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) — no automatic original-capture retention to the user gallery; explicit saving only |
| Owner | Product + Security (named individuals: awaiting assignment) |
| Approval authority | Product + Security |
| Decision date | 2026-11-10 |
| Reconsideration | A reviewed storage-policy change |
| Retention categories | (1) **Temporary processing files** (camera/CameraX temp files): ephemeral, deleted on discard, failure, or task end. (2) **AI-uploaded practice media**: uploaded through `file.requestUpload`/`completeUpload` and referenced by a practice submission; private, server-side, retained for the practice/AI-review lifecycle. (3) **Practice submissions**: server-side records and their referenced media; part of the required practice flow, not a user gallery. (4) **User-saved originals**: written to the device gallery/MediaStore only by an explicit user action. D-17 prohibits **automatic** saving of originals; it does **not** prohibit legitimate practice-photo upload/submission persistence. |
| Evidence | No storage policy implemented; `file` and `practiceSubmission` store private server-side media references; no MediaStore save path exists |
| Options | (a) Default off; (b) default save to MediaStore; (c) save after each capture with prompt |
| Recommended | (a) Default off; explicit save; privacy review |
| Reasoning | Avoids silent gallery writes and storage bloat |
| Consequences | Camera settings must expose retention |
| Dependencies | Phase 5 camera task, security review |
| Last responsible phase | Phase 5 |
| Required approval | Product + security |

## D-18 — Authentication Token Storage

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Owner | Security + Engineering (named individuals: awaiting assignment) |
| Approval authority | Security + Engineering |
| Decision date | 2026-11-10 |
| Reconsideration | A security review that refines the Keystore/DataStore mechanism without weakening the storage policy |
| Security policy | Keystore-backed encrypted storage (for example DataStore plus Android Keystore); never plain `SharedPreferences`/DataStore; single-flight refresh so concurrent 401s share one refresh; honor backend refresh-token rotation and reuse detection; redact tokens from logs, crash reports, and analytics; exclude token storage from backup/device transfer; short-lived access tokens only. Implementation is Phase 3/4, not Phase 0. |
| Evidence | No token storage; backend uses short-lived access tokens + rotating refresh tokens stored hashed; `AGENTS.md` §15 |
| Options | (a) Keystore-backed encrypted store; (b) EncryptedSharedPreferences; (c) plain DataStore |
| Recommended | (a), with single-flight refresh |
| Reasoning | Meets MASVS storage/crypto expectations; (c) is unacceptable |
| Consequences | Auth is gated on this design; auth-aware navigation in Phase 3 also depends on the session boundary |
| Dependencies | Phase 3 auth-aware navigation; Phase 4 auth implementation |
| Last responsible phase | Phase 3 (decision for auth-aware navigation); Phase 4 (implementation) |
| Required approval | Security + engineering |

## D-19 — Feature-Module Timing

| Field | Value |
|---|---|
| Current status | **APPROVED** (2026-11-10) |
| Owner | Architecture Reviewer (named individual: awaiting assignment) |
| Approval authority | Architecture Reviewer |
| Decision date | 2026-11-10 |
| Reconsideration | A new module-boundary decision |
| Evidence | Single `:app` UI; modules exist for core/domain/data |
| Options | (a) Add only with real contracts; (b) add all feature modules now; (c) keep everything in `:app` |
| Recommended | (a) |
| Reasoning | Avoids empty modules and dependency churn; preserves boundaries |
| Consequences | `:app` grows until features justify modules |
| Dependencies | Phase 0, real feature contracts |
| Last responsible phase | Phase 0 (approve approach); ongoing application |
| Required approval | Architecture |

## 19.1 Decision Summary

D-01–D-04 are **Approved** (2026-11-10). During Phase 0 finalization on 2026-11-10, D-05, D-06, D-07, D-14, D-15, D-16, D-17, D-18, and D-19 were **Approved**; D-08 and D-11 are **Deferred**; D-09, D-10, D-12, and D-13 are **Blocked**. All D-01–D-19 are recorded in P0-12. Deferred and Blocked decisions permit closure only because the affected feature is explicitly excluded. **Phase 0 is approved/closed; Phase 1 is not started and is not authorized.**

| ID | Subject | Status | Approval |
|---|---|---|---|
| D-01 | Design authority | **APPROVED** (2026-11-10) | Recorded |
| D-02 | Premium Dark | **APPROVED** (2026-11-10) | Recorded |
| D-03 | Latin/English font strategy | **APPROVED** (2026-11-10) | Recorded |
| D-04 | Icon strategy | **APPROVED** (2026-11-10) | Recorded |
| D-05 | Navigation | **APPROVED** (2026-11-10) | Recorded |
| D-06 | Screenshot testing | **APPROVED** (2026-11-10; choice only) | Recorded |
| D-07 | Image loading | **APPROVED** (2026-11-10; choice only) | Recorded |
| D-08 | Offline/guest | **DEFERRED** (2026-11-10) | Recorded |
| D-09 | Photo Library | **BLOCKED** (2026-11-10) | Recorded |
| D-10 | Skill catalog | **BLOCKED** (2026-11-10) | Recorded |
| D-11 | Reviewer decisions | **DEFERRED** (2026-11-10) | Recorded |
| D-12 | AI conversation | **BLOCKED** (2026-11-10) | Recorded |
| D-13 | Account export | **BLOCKED** (2026-11-10) | Recorded |
| D-14 | Score scale/threshold | **APPROVED** (2026-11-10) | Recorded |
| D-15 | Tablet rollout | **APPROVED** (2026-11-10) | Recorded |
| D-16 | Reduced-motion override | **APPROVED** (2026-11-10) | Recorded |
| D-17 | Original-capture retention | **APPROVED** (2026-11-10) | Recorded |
| D-18 | Auth token storage | **APPROVED** (2026-11-10) | Recorded |
| D-19 | Feature-module timing | **APPROVED** (2026-11-10) | Recorded |

### 19.2 Decision Gate Matrix

This matrix is the single cross-check between the decision register and the phase plan. It records decision gates and does not by itself authorize a phase. P0-12 is the authoritative record; this matrix only defines when a recorded decision becomes an implementation gate.

| Decision | Phase 0 recording | First implementation gate | Gate rule |
|---|---|---|---|
| D-01 | P0-01, P0-03, P0-12 | Phase 1 | **Approved 2026-11-10**; Phase 1 remains unauthorized |
| D-02 | P0-02, P0-03, P0-12 | Phase 1 | **Approved 2026-11-10**; Premium Dark primary, Light retained, no dynamic color |
| D-03 | P0-03, P0-05, P0-12 | Phase 1 | **Approved 2026-11-10**: platform default for the initial English-only release; a bundled Latin font only via a future approved task |
| D-04 | P0-04, P0-12 | Phase 1 | **Approved 2026-11-10**: per-icon Material Symbols Outlined drawables; no icon font or new dependency |
| D-05 | P0-07, P0-12 | Phase 3 | **Approved 2026-11-10**: keep Navigation Compose 2.10.2; Nav3 only via a separate approved migration |
| D-06 | P0-09, P0-12 | Phase 2 / Phase 9 | **Approved 2026-11-10** (framework choice only): AGP screenshot testing primary, Roborazzi 1.78.x fallback; wiring and version verification in a scoped Phase 2/9 task; no dependency added in Phase 0 |
| D-07 | P0-09, P0-12 | Phase 2 / Phase 4 / Phase 5 | **Approved 2026-11-10** (architecture choice only): Coil 3, subject to mandatory Kotlin/Compose compatibility verification and privacy rules before the dependency is added |
| D-08 | P0-08, P0-12 | Phase 4 / Phase 6 / Phase 9 | **Recorded Deferred 2026-11-10**; offline/guest scope explicitly excluded |
| D-09 | P0-08, P0-12 | Phase 4 / Phase 5 / Phase 8 | **Recorded Blocked 2026-11-10**; Library and gallery access explicitly excluded |
| D-10 | P0-08, P0-12 | Phase 6 / Phase 8 | **Recorded Blocked 2026-11-10**; skill-catalog filters explicitly excluded |
| D-11 | P0-08, P0-12 | Phase 7 | **Recorded Deferred 2026-11-10**; reviewer flows explicitly excluded |
| D-12 | P0-08, P0-12 | Phase 7 | **Recorded Blocked 2026-11-10**; conversation explicitly excluded |
| D-13 | P0-08, P0-12 | Phase 8 | **Recorded Blocked 2026-11-10**; export row disabled with explanation |
| D-14 | P0-08, P0-12 | Phase 6 | **Approved 2026-11-10**: show the 0–100 `score` as a percentage and the `passed` boolean; no numeric threshold or invented denominator until the backend exposes them |
| D-15 | P0-06, P0-12 | Phase 3 / Phase 9 | **Approved 2026-11-10**: Learning first, then Photo Library once D-09 unblocks; phone-first until the adaptive shell is approved |
| D-16 | P0-12 | Phase 8 (override only) | **Approved 2026-11-10**: system reduced-motion setting only; system baseline is mandatory and not gated |
| D-17 | P0-12 | Phase 5 | **Approved 2026-11-10**: no automatic original-capture retention; explicit user save only; legitimate practice-media upload/submission is not prohibited |
| D-18 | P0-12 | Phase 3 / Phase 4 | **Approved 2026-11-10**: Keystore-backed encrypted storage, single-flight refresh, token redaction, backup exclusion; implementation in Phase 3/4 |
| D-19 | P0-10, P0-12 | Ongoing | **Approved 2026-11-10**: add a `:feature:*` module only with a real requirement and contract |

**Gate rules:**

- A decision is **recorded** only when P0-12 contains its owner, date, status, evidence, and scope consequence.
- A phase may start only when every decision in its "Required decisions" row is **APPROVED**, or is **DEFERRED**/**BLOCKED** with the affected feature explicitly excluded from that phase's scope and report.
- **APPROVED** is mandatory for every decision marked "must be approved" in the matrix. A **DEFERRED** or **BLOCKED** decision cannot substitute for approval unless the dependent feature is explicitly excluded.
- Phase 1 requires D-01, D-02, D-03, and D-04; all four are **APPROVED** (2026-11-10). **Phase 0 is approved/closed (2026-11-10). Phase 1 remains NOT STARTED and is not authorized until the human partner authorizes it in writing.**
- A **PENDING APPROVAL** decision blocks every dependent task. It may not be implemented, partially implemented, or counted as complete.
- The system reduced-motion baseline and the no-fabrication rules are mandatory project requirements, not decisions.

### 19.3 Decision Crosswalk

`DESIGN_SYSTEM.md` §19.6 contains the item-by-item mapping between its §19.1/§19.4 numbering and D-01–D-19. The summary below is the authoritative mapping for the decisions this plan owns; it approves nothing.

| Plan decision | DESIGN_SYSTEM source | Note |
|---|---|---|
| D-01 Design authority | §19.1 #7–#9, #16–#17, #19–#23 | Tokens, components, colour-use policy |
| D-02 Premium Dark | §19.1 #1–#4 | Visual direction and dynamic-colour policy |
| D-03 Latin/English font strategy | §19.1 #5–#6; §19.4 #1 | Supersedes the v1.1 Vazirmatn framing |
| D-04 Icon strategy | §19.1 #10; §19.4 #2 | One-family drawable policy |
| D-05 Navigation | §19.1 #11–#14; §19.4 #7 | Nav system and IA placement; **Approved** |
| D-06 Screenshot testing | — | Plan-only; **Approved (choice only)** |
| D-07 Image loading | — | Plan-only; **Approved (choice only)** |
| D-08 Offline/guest | §19.4 #3 | **Deferred** |
| D-09 Photo Library | §19.4 #9 | **Blocked** |
| D-10 Skill catalog | §19.4 #10 | **Blocked** |
| D-11 Reviewer decisions | §19.4 #11 | **Deferred** |
| D-12 AI conversation | §19.4 #12 | **Blocked** |
| D-13 Account export | §19.4 #13 | **Blocked** |
| D-14 Score scale/threshold | §19.1 #15; §19.4 #5 | **Approved**; backend 0–100 `score` + `passed` |
| D-15 Tablet rollout | §19.4 #6 | **Approved**; Learning first |
| D-16 Reduced-motion override | §19.4 #8 | **Approved**; system only, no override |
| D-17 Original-capture retention | — | **Approved**; no automatic originals |
| D-18 Auth token storage | — | **Approved**; Keystore-backed |
| D-19 Feature-module timing | — | **Approved**; modules only with real contracts |

`DESIGN_SYSTEM.md` §19.1 #18 and §19.4 #4 (AI confidence) have no D-ID; they remain a backend/product question tracked in §23. `DESIGN_SYSTEM.md` §19.1 #24 (bilingual/RTL) is obsolete under the English-only product decision.

---

# 20. Complete Implementation Roadmap

Phase 0–9 structure is preserved from `docs/UI_IMPLEMENTATION_ROADMAP.md`. Existing task IDs are preserved; P0-12 was added for decision tracking. A later phase may not start while a required earlier phase is incomplete. Parallel work is allowed only where explicitly stated.

**Phase crosswalk:** `DESIGN_SYSTEM.md` §17 uses a coarser 8-phase sequence. `DESIGN_SYSTEM.md` §17.10 maps it to this 10-phase plan; this plan is authoritative for sequencing. Phase 1 is identical in both documents: design foundation only, including the mandatory reduced-motion baseline.

## 20.1 Phase Dependency Overview

```text
Phase 0 Review/approval
   → Phase 1 Design foundation
      → Phase 2 Components
         → Phase 3 Shell/navigation
            ├── Phase 4 Core screens
            ├── Phase 5 Photography (needs 2,3)
            └── Phase 8 Profile (needs 4 Profile shell)
Phase 4 + 5 → Phase 6 Learning/practice
Phase 6 → Phase 7 AI critique
Phase 4/5/6/7/8 → Phase 9 QA/release
```

Allowed parallel work (after the named gate): Phase 4 Home/Profile shell after Phase 3; Phase 5 preview/capture after Phase 2/3; Phase 6 content rendering after Phase 3 + verified content contract; Phase 8 Profile/Notes/Settings after Phase 4 Profile shell; Phase 7 read-only critique after Phase 6 submission UI + verified AI DTO.

---

## 20.2 Phase 0 — Review and Approval

| Attribute | Content |
|---|---|
| **1. Objective** | Record an explicit decision baseline before any implementation. No design, UI, or source work happens in Phase 0. |
| **2. Scope** | Documentation review, decision recording, and approval bookkeeping only; no code, Gradle, resource, dependency, or design implementation. |
| **3. Prerequisites** | `DESIGN_SYSTEM.md` v1.3 and the roadmap available; both `AGENTS.md` files and the master specification read; baseline inspected. |
| **4. Required decisions** | D-01…D-19 each recorded in P0-12 with owner, date, status, evidence, and scope consequence. All are recorded (2026-11-10): D-01–D-07 and D-14–D-19 approved; D-08 and D-11 deferred; D-09, D-10, D-12, D-13 blocked. No decision may remain unrecorded. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md`, `DESIGN_SYSTEM.md`, `docs/UI_IMPLEMENTATION_ROADMAP.md`; approval record and P0-12 decision register updated. |
| **7. Deliverables** | Completed P0-12 decision register covering D-01–D-19; recorded approval record; written Phase 1 authorization (only after the human partner approves). |
| **8. Backend dependencies** | None; accept the capability register. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§1–21; this document §§4–6, 19. |
| **10. Testing** | Documentation review only; no build/test. |
| **11. Acceptance criteria** | P0-01–P0-12 complete; all D-01–D-19 recorded; D-01–D-04 recorded as approved (2026-11-10); P0-12 shows no unrecorded or ambiguous decision; design authority accepted or returned; no phase started. |
| **12. Exit gate** | P0-12 register complete; approval record complete; Phase 1 authorized in writing by the human partner. |
| **13. Out of scope** | Any source, Gradle, resource, backend, skill, or dependency change. |
| **14. Risks** | R-01, R-02, R-15, R-19. |
| **15. Required approval before Phase 1** | Human partner (explicit). |

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P0-01 | Review `DESIGN_SYSTEM.md` as design authority | Recorded approval or requested changes | COMPLETE (D-01, 2026-11-10) |
| P0-02 | Approve Premium Dark | Recorded decision + rejected alternatives | COMPLETE (D-02, 2026-11-10) |
| P0-03 | Confirm color/typography authority | Fixed palette; dynamic color disabled; type authority | COMPLETE (D-01–D-03, 2026-11-10) |
| P0-04 | Approve icon strategy | Recorded D-04 | COMPLETE (D-04, 2026-11-10) |
| P0-05 | Approve font strategy | Approved D-03 Latin/English font strategy | COMPLETE (D-03, 2026-11-10) |
| P0-06 | Confirm language scope | English-only LTR confirmed | COMPLETE (2026-11-10) |
| P0-07 | Confirm navigation decision | Keep Nav 2.10.2 (D-05) | COMPLETE (D-05, 2026-11-10) |
| P0-08 | Confirm backend capability constraints | Accept “no fabricated UI” rule and record blocked/deferred scope consequences | COMPLETE (2026-11-10) |
| P0-09 | Decide testing/visual-QA tooling | D-06, D-07, dependency policy | COMPLETE (D-06/D-07, 2026-11-10) |
| P0-10 | Decide ownership/review model | Role-based design/Android/reviewer/approver assignments | COMPLETE (2026-11-10; named individuals awaiting assignment) |
| P0-11 | Record approval | Approval record updated | COMPLETE (2026-11-10) |
| P0-12 | Track all D-01–D-19 decisions | Decision register updated with owner, date, status, evidence, and scope consequence | COMPLETE (2026-11-10) |

### 20.2.1 Phase 0 Decision Coverage Map

This is a coverage map, not the decision register. The authoritative register is §20.2.2 (P0-12). The map ensures every decision is recorded in Phase 0 and shows which decisions gate Phase 1. A "No" in the Phase 1 gate column means the decision is still recorded in Phase 0 but does not block Phase 1.

| Decision | Phase 0 recording tasks | Phase 1 gate? |
|---|---|---|
| D-01 | P0-01, P0-03, P0-12 | Recorded (approved 2026-11-10) |
| D-02 | P0-02, P0-03, P0-12 | Recorded (approved 2026-11-10) |
| D-03 | P0-03, P0-05, P0-12 | Recorded (approved 2026-11-10; platform default) |
| D-04 | P0-04, P0-12 | Recorded (approved 2026-11-10) |
| D-05 | P0-07, P0-12 | No |
| D-06 | P0-09, P0-12 | No |
| D-07 | P0-09, P0-12 | No |
| D-08 | P0-08, P0-12 | No |
| D-09 | P0-08, P0-12 | No |
| D-10 | P0-08, P0-12 | No |
| D-11 | P0-08, P0-12 | No |
| D-12 | P0-08, P0-12 | No |
| D-13 | P0-08, P0-12 | No |
| D-14 | P0-08, P0-12 | No |
| D-15 | P0-06, P0-12 | No |
| D-16 | P0-12 | No (system baseline is mandatory; override is later) |
| D-17 | P0-12 | No |
| D-18 | P0-12 | No |
| D-19 | P0-10, P0-12 | No |

D-01–D-19 are recorded. D-01–D-04 and D-05, D-06, D-07, D-14, D-15, D-16, D-17, D-18, and D-19 are approved (2026-11-10). D-08 and D-11 are deferred; D-09, D-10, D-12, and D-13 are blocked. **Phase 0 is approved/closed; Phase 1 is not started and remains unauthorized.**

### 20.2.2 P0-12 Decision Register (Authoritative)

This is the authoritative register for D-01–D-19. It records governance state only. All nineteen decisions are **Recorded**: owner role, approver, date, status, evidence, rationale, scope consequence, dependencies, and reconsideration conditions are present. Named individuals for role owners are explicitly marked "awaiting assignment"; no unassigned person is represented as having accepted a role. Per-decision technical detail is in §19; this table is the closure record. **Phase 0 is approved/closed; Phase 1 is not started.**

| ID | Subject | Owner (role) | Approver | Date | Status | Evidence | Rationale | Scope consequence | Deps | Reconsideration |
|---|---|---|---|---|---|---|---|---|---|---|
| D-01 | Design authority | Product owner | Product owner | 2026-11-14 | **APPROVED** | Owner approved `DESIGN.md` v1.0 on 2026-11-14, replacing `DESIGN_SYSTEM.md` v1.3 (historical approval 2026-11-10); `AGENTS.md` §5 | One visual authority prevents drift | `DESIGN.md` v1.0 authoritative; dated revision for substantive change | — | New dated revision |
| D-02 | Design direction | Product owner | Product owner | 2026-11-14 | **APPROVED** | `DESIGN.md` §§1–6; owner selected `ignoreAssets/sample.jpg` as the main reference | Evergreen Glass brand coherence | Dark primary; Light retained; dynamic colour prohibited; supersedes Premium Dark/amber | D-01 | New dated decision |
| D-03 | Latin/English font strategy | Product owner | Product owner | 2026-11-10 | **APPROVED** | English-only/LTR decision; `Type.kt` 8/15 roles; no `res/font` | Least risk; no brand-font requirement | Platform default; no font bundle; no Persian/RTL | D-01 | Scoped Latin-font task |
| D-04 | Icon strategy | Product owner | Product owner | 2026-11-10 | **APPROVED** | `material-icons-core` only; `DESIGN_SYSTEM.md` §§8.4, 8.10 | Controlled size/weight; no large dependency | Per-icon Symbols drawables; no icon font/dependency | D-01 | New dated decision |
| D-05 | Navigation system | Architecture Reviewer (individual awaiting assignment) | Architecture Reviewer + Human Partner | 2026-11-10 | **APPROVED** | Navigation Compose 2.10.2; `CamaiNavHost`; `AGENTS.md` §6 | Avoids churn and mixed stacks | Keep Nav2; Nav3 only via separate task | — | Approved Nav3 migration task |
| D-06 | Screenshot testing | Engineering + QA (individuals awaiting assignment) | Engineering + QA | 2026-11-10 | **APPROVED** (choice only) | No screenshot harness; AGP 9.5.1; Roborazzi 1.78.0 | Visual regression for a design-led app | AGP test suites primary; Roborazzi fallback; wiring later | D-01 | New dated tool decision |
| D-07 | Image-loading library | Engineering + Performance + Security (individuals awaiting assignment) | Engineering + Performance + Security | 2026-11-10 | **APPROVED** (choice only) | No image loader; signed private media | Correct sizing/caching/privacy | Coil 3; Kotlin/Compose check + privacy rules before adding | D-01, privacy | New dated decision |
| D-08 | Offline/guest mode | Product + Backend (individuals awaiting assignment) | Product + Backend | 2026-11-10 | **DEFERRED** | `sync.push/pull` partial; cursor defect; Room/WorkManager unwired | Faking offline violates truthfulness | Offline/guest excluded | Sync correctness | Verified sync + approved offline task |
| D-09 | Photo Library contract | Backend + Product (individuals awaiting assignment) | Backend + Product | 2026-11-10 | **BLOCKED** | No library-shaped list/delete; `practiceSubmission.get/gets/submit` only | A library without list/delete cannot be truthful | Library/gallery excluded | List + delete acts | Acts + contract tests |
| D-10 | Skill catalog | Backend + Product (individuals awaiting assignment) | Backend + Product | 2026-11-10 | **BLOCKED** | `back/src/skill/` only `.gitkeep`; progress acts only | Static catalog would fabricate content | Catalog filters excluded | Catalog acts | Skill list/get acts |
| D-11 | Reviewer decisions | Product + Backend (individuals awaiting assignment) | Product + Backend | 2026-11-10 | **DEFERRED** | `reviewAssignment.assign/gets/revoke`; no decision act | Learner app scope | Reviewer UI excluded | Decision act | Decision act + Android scope |
| D-12 | AI conversation | Backend + Product (individuals awaiting assignment) | Backend + Product | 2026-11-10 | **BLOCKED** | `aiReview.getForAssignment/gets/retry` only | Scripted chat would fabricate AI | Follow-up hidden; read-only critique | Conversation acts | Acts + consent controls |
| D-13 | Account export | Backend + Product (individuals awaiting assignment) | Backend + Product | 2026-11-10 | **BLOCKED** | No export act in `user` | Client export would mislead | Export row disabled | Export act | Export act + privacy review |
| D-14 | Score scale/threshold | Product + Backend (individuals awaiting assignment) | Product + Backend | 2026-11-10 | **APPROVED** | `labScoring` score 0–100 + `passed`; no numeric threshold/denominator field | Backend owns correctness | Show 0–100 as percentage + `passed`; no invented threshold/denominator | Backend fields | Backend exposes numeric threshold/denominator |
| D-15 | Tablet rollout | Product + Design (individuals awaiting assignment) | Product + Design | 2026-11-10 | **APPROVED** | `adaptive` available; no adaptive implementation | Learning benefits most | Learning first; Library after D-09 | D-09, shell | D-09 unblocks or phone-only |
| D-16 | Reduced-motion override | Product + Accessibility (individuals awaiting assignment) | Product + Accessibility | 2026-11-10 | **APPROVED** | No motion tokens; system baseline mandatory | Avoids contradicting the system | System setting only; no in-app toggle | Phase 1 tokens | Phase 8 accessibility task |
| D-17 | Original-capture retention | Product + Security (individuals awaiting assignment) | Product + Security | 2026-11-10 | **APPROVED** | No retention policy; private server-side media | Avoids silent gallery writes | No automatic originals; explicit save; practice media allowed | Phase 5 | Reviewed storage-policy change |
| D-18 | Auth token storage | Security + Engineering (individuals awaiting assignment) | Security + Engineering | 2026-11-10 | **APPROVED** | No token storage; short-lived access + rotating refresh | MASVS storage/crypto | Keystore-backed; single-flight; redaction; no backup; Phase 3/4 | Phase 3/4 | Security review |
| D-19 | Feature-module timing | Architecture Reviewer (individual awaiting assignment) | Architecture Reviewer | 2026-11-10 | **APPROVED** | Single `:app` UI; core/domain/data modules | Avoids empty modules and churn | Modules only with a real requirement/contract | Phase 0 | New module-boundary decision |

---

## 20.3 Phase 1 — Design Foundation

| Attribute | Content |
|---|---|
| **1. Objective** | **Design foundation only.** Complete the token/theme foundation so every later component and screen uses one styling API. Phase 1 delivers no components, screens, navigation, camera, networking, auth, persistence, or backend integration. |
| **2. Scope** | `:core:designsystem` theme/token files and the token gallery/preview infrastructure only. |
| **3. Prerequisites** | Phase 0 approved; D-01–D-04 approved (2026-11-10); `DESIGN_SYSTEM.md` §§4–8, 13, 15, 16 accepted; token inventory re-verified; system reduced-motion baseline accepted. |
| **4. Required decisions** | D-01–D-04 approved (2026-11-10). D-16 is **not** required: system reduced-motion support is mandatory and implemented as a baseline. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `core/designsystem/.../theme/{Color,Type,Spacing,Shape,CamaiTheme}.kt`; new token files for elevation/motion/icons/extended colors; preview gallery. |
| **7. Deliverables** | Complete token/theme layer: dark and light color schemes, extended status colors, full type scale and the approved D-03 font outcome, spacing, shape, elevation, motion tokens with mandatory system reduced-motion fallback, icon-size tokens, theme architecture, English LTR token readiness (start/end layout), edge-to-edge/inset verification, preview infrastructure, and token-consistency audit. |
| **8. Backend dependencies** | None. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§4–8, 13, 15, 16, 20; reference images for restraint only. |
| **10. Testing** | Token mapping tests, previews (light/dark/200%), contrast fixtures, `:core:designsystem:assembleDebug`, lint. |
| **11. Acceptance criteria** | All required color/type roles; spacing/shape/elevation/motion/icon tokens; mandatory system reduced-motion fallback; token gallery (light/dark/200%); measured contrast; no hardcoding in features; approved D-03 outcome; no non-foundation work. |
| **12. Exit gate** | Acceptance criteria pass; evidence attached; human approval. |
| **13. Out of scope** | Any component implementation, screen, navigation/shell, camera, networking/auth, persistence, backend integration, feature module, screenshot baseline unless separately approved, font bundling (a future separately approved task only), and all Persian/RTL/localization work. |
| **14. Risks** | R-01, R-09, R-11, R-19. |
| **15. Required approval before Phase 2** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P1-01 | Token architecture | Primitive → semantic → component layers |
| P1-02 | Complete dark scheme | All M3 roles used by UI |
| P1-03 | Complete light scheme | Equivalent light scheme |
| P1-04 | Extended status colors | `CamaiExtendedColors` success/warning/info |
| P1-05 | Complete type scale | 15 M3 roles + agreed extensions |
| P1-06 | Font strategy | Record the approved D-03 outcome: platform default, no font asset. Bundling a Latin font requires a separate future approval; no unapproved bundling |
| P1-07 | Spacing scale | Add `Space12`/`Space64` tokens to complete the target scale |
| P1-08 | Shape audit | 4/8/12/20/28 mapping |
| P1-09 | Elevation tokens | none/raised/floating/modal |
| P1-10 | Motion tokens | Durations/easings + mandatory system reduced-motion fallback (D-16 override not required) |
| P1-11 | Icon-size tokens | Sizes + map scaffolding |
| P1-12 | Theme architecture | `CamaiTheme` + composition locals |
| P1-13 | English LTR readiness | Start/end layout conventions and string resources; no RTL mirroring, bidi embedding, or localization infrastructure |
| P1-14 | System bars/edge-to-edge | Insets verified |
| P1-15 | Preview infrastructure | Light/dark/200% |
| P1-16 | Token-consistency audit | No hardcoding; contrast recorded |

---

## 20.4 Phase 2 — Reusable Component Library

| Attribute | Content |
|---|---|
| **1. Objective** | Build the shared component vocabulary. |
| **2. Scope** | `:core:designsystem` components with two or more consumers or clear semantic reason. |
| **3. Prerequisites** | Phase 1 approved; token API stable; component inventory/API reviewed. |
| **4. Required decisions** | D-04 (approved); D-06 (approved, or deferred with manual QA accepted); D-07 (approved, or images excluded). D-16 is not required; components must honor the Phase 1 system reduced-motion baseline. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `core/designsystem/.../component/*`; previews/tests; screenshot baselines if approved. |
| **7. Deliverables** | Shared component library in `:core:designsystem` with state variants, semantics, 48dp targets, light/dark/200% previews, and tests; screenshot baselines only if D-06 is approved. |
| **8. Backend dependencies** | None. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§9, 10, 13, 14, 20; reference images for card/stat/nav rhythm. |
| **10. Testing** | Compose semantics tests; state tests; touch targets; a11y; previews. |
| **11. Acceptance criteria** | Every component exists and is used by a preview/test; states; 48dp; no hardcoding; light/dark/200% previews; tests/lint/build pass. |
| **12. Exit gate** | Component APIs/states/a11y/previews/tests reviewed and approved. |
| **13. Out of scope** | Feature screens; premature feature-specific components. |
| **14. Risks** | R-09, R-10, R-16, R-19. |
| **15. Required approval before Phase 3** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P2-01 | Button family | Primary/secondary/text/destructive/icon/loading |
| P2-02 | Input fields | Text/search/password/multiline |
| P2-03 | Cards | Standard/feature/media/selectable |
| P2-04 | Chips/tabs/segmented | Filter/assist, tabs, 2–4 segments |
| P2-05 | Navigation components | Bottom nav, rail, top bars, selection bar |
| P2-06 | Dialogs/sheets | Confirmation, destructive, filter/share/note |
| P2-07 | Snackbar/banners | Snackbar, info/warn/error, offline |
| P2-08 | Progress | Linear/circular/score ring/skeleton |
| P2-09 | State views | Loading/empty/error/offline/permission/pending |
| P2-10 | Image containers | Tile/gallery/placeholder/viewer/EXIF chips |
| P2-11 | Interaction/a11y matrix | Default/pressed/focused/selected/disabled/loading/error/success |
| P2-12 | Preview/test harness | Previews, semantics, baselines if approved |

---

## 20.5 Phase 3 — App Shell and Navigation

| Attribute | Content |
|---|---|
| **1. Objective** | Build the navigable shell and information architecture. |
| **2. Scope** | Shell, bottom nav/rail, top bars, back, route registry, state restoration, auth-aware nav. |
| **3. Prerequisites** | Phase 2 approved; D-05 recorded. |
| **4. Required decisions** | D-05 (approved); D-15 (approved, or deferred with phone-only scope); D-18 (approved, or auth-aware navigation excluded). D-16 only if an in-app reduced-motion override is proposed in the shell. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `app/.../navigation/CamaiDestination.kt`, `CamaiNavHost.kt`, new shell composables, route registry. |
| **7. Deliverables** | Navigable shell: app scaffold, single destination registry, bottom navigation/adaptive rail, top-bar patterns, back/predictive back, typed route arguments and deep-link validation, state restoration, auth-aware navigation, contextual gated routes, and navigation tests. |
| **8. Backend dependencies** | Static shell: none. Auth-aware nav: auth contract + secure session (D-18). Photo Library route blocked (D-09). |
| **9. Design references** | `DESIGN_SYSTEM.md` §§11, 12.13, 20.4/20.5; references for nav restraint. |
| **10. Testing** | Route uniqueness, start destination, back, restoration, deep-link rejection, UI tests, instrumentation. |
| **11. Acceptance criteria** | 5 destinations reachable/labelled; camera centered (not a 6th tab); rail on wider widths; back matches spec; state restored; unknown deep links safe; no Nav3. |
| **12. Exit gate** | Nav, restoration, back, a11y, visual QA pass and are approved. |
| **13. Out of scope** | Feature screen content; Navigation 3 migration. |
| **14. Risks** | R-03, R-14, R-20, R-31. |
| **15. Required approval before Phase 4/5/8** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P3-01 | App scaffold | Top bar, content, optional nav, snackbar host, insets |
| P3-02 | Destination model/route registry | Single source; IDs/primitives; not-found |
| P3-03 | Bottom navigation | Home, Learning, Camera (center), Practice, Profile |
| P3-04 | Adaptive rail | Medium/expanded with camera on top |
| P3-05 | Top bar patterns | Standard, large, over-photo, contextual |
| P3-06 | Back/predictive back | Toolbar/system back; selection; unsaved warnings |
| P3-07 | Route args/deep links | Typed IDs; reject unknown; fallback |
| P3-08 | State restoration | Tab/scroll/ViewModel |
| P3-09 | Auth-aware navigation | Auth outside shell; no partial state |
| P3-10 | Contextual routes | Lab, AI Teacher, Library (gated) |
| P3-11 | Navigation tests | Uniqueness, start, back, restoration, deep links |

---

## 20.6 Phase 4 — Core Screens

| Attribute | Content |
|---|---|
| **1. Objective** | Deliver the first complete, honest screens against verified contracts. |
| **2. Scope** | Auth, Home, Catalog, Lesson detail, Profile, cross-screen states; Library/Photo detail stay blocked. |
| **3. Prerequisites** | Phase 3 approved; per-screen contract verified; DTO/mapper/repository planned. |
| **4. Required decisions** | D-07 (approved, or images excluded); D-18 (approved, or auth excluded); D-08/D-09/D-10 recorded as deferred or blocked and explicitly excluded where they gate a screen. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `feature` UI or `app/.../ui/{auth,home,learning,profile}`; DTOs/mappers in `:data`; network services in `:core:network`; route/screen splits. |
| **7. Deliverables** | Approved unblocked core screens (auth, home, catalog, lesson detail, profile) with honest loading/empty/content/error/offline states; DTOs, mappers, repositories; route/screen splits; previews; ViewModel and UI tests. Library and photo detail remain blocked. |
| **8. Backend dependencies** | Auth acts; content reads; profile/skill/achievement reads; progress write + missing resume; recommendation; notes. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§12.1, 12.2, 12.4, 12.5, 12.10; references 1137149, 4133975, 663dcb, 81a883, 97140e. |
| **10. Testing** | Unit/ViewModel/mapper, Compose UI, nav, contract, a11y, 200%, instrumentation. |
| **11. Acceptance criteria** | States for every unblocked screen; no fabricated data; route/screen split; previews; ViewModel/UI tests; build/lint/tests pass. |
| **12. Exit gate** | Approved unblocked screens complete; blocked screens remain blocked and not counted. |
| **13. Out of scope** | Camera, lab, submission, AI, library, export. |
| **14. Risks** | R-02, R-03, R-04, R-05, R-11, R-13. |
| **15. Required approval before Phase 6/7** | Human partner for approved scope. |

| ID | Screen | Readiness | Deliverable |
|---|---|---|---|
| P4-01 | Authentication | PARTIALLY UNBLOCKED | Welcome/sign-in/sign-up/forgot/recovery, validation, token-storage plan |
| P4-02 | Home | PARTIALLY UNBLOCKED | Greeting, continue, camera prompt, skill, recommendation, recent note, honest states |
| P4-03 | Learning catalog | PARTIALLY UNBLOCKED | Modules, cards, filters, progress, locked, search |
| P4-04 | Lesson detail | PARTIALLY UNBLOCKED | Hero, reading column, blocks, prediction, practice, notes, footer |
| P4-05 | Photo Library | BACKEND-BLOCKED | Do not build until list/delete exist |
| P4-06 | Photo detail | BACKEND-BLOCKED | Do not build until contract exists |
| P4-07 | Profile | PARTIALLY UNBLOCKED | Header, skill ring, stats, achievements, actions, sign out |
| P4-08 | Cross-screen states | PARTIALLY UNBLOCKED | Loading/empty/error/offline/permission/pending |

---

## 20.7 Phase 5 — Photography Experience

| Attribute | Content |
|---|---|
| **1. Objective** | Deliver real CameraX preview/capture behind `:core:camera` with honest controls and guidance states. |
| **2. Scope** | CameraX boundary, permission, preview, controls, capture, settings, states. |
| **3. Prerequisites** | Phase 2/3 approved; CameraX scoped task approved; privacy review; device plan. |
| **4. Required decisions** | D-17 (approved, or retention omitted); D-07 (approved, or gallery/image display excluded); D-09 recorded blocked and gallery access excluded. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | `core/camera/**`; `app/.../ui/camera/**`; manifest `CAMERA`; settings DataStore. |
| **7. Deliverables** | CameraX boundary/wiring, point-of-use permission flow, preview/capture, focus/exposure, grid, zoom, flash, timer, aspect ratio, capture controls, camera settings, honest guidance state, privacy/error/offline states, and instrumented tests. |
| **8. Backend dependencies** | None for preview/capture; gallery/library blocked; upload is Phase 6. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§10.2–10.5, 12.3; references 81a883, 1137149. |
| **10. Testing** | Instrumented preview/capture on `CAMAI_Pixel`; permission; rotation; disposal; error; a11y; 200%. |
| **11. Acceptance criteria** | Preview/capture correct; permission graceful; app usable on denial; controls correct or disabled; no CameraX leak; no continuous upload; guidance real or absent. |
| **12. Exit gate** | Preview/capture and verified controls approved; guidance/library remain blocked/deferred. |
| **13. Out of scope** | Fake guidance, continuous analysis upload, cloud library, video recording. |
| **14. Risks** | R-07, R-08, R-17, R-27. |
| **15. Required approval before Phase 6 in-app capture** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P5-01 | CameraX boundary/wiring | Provider/lifecycle behind `:core:camera` |
| P5-02 | Permission | Rationale, denial, Open settings |
| P5-03 | Preview screen | Full-bleed, scrims, control cluster, states |
| P5-04 | Focus/exposure | Tap-to-focus, indicator, exposure values |
| P5-05 | Grid overlays | Thirds/horizon, optional |
| P5-06 | Zoom | Pinch + accessible control, clamped |
| P5-07 | Flash | Off/auto/on |
| P5-08 | Timer | Off/3s/10s, announced |
| P5-09 | Aspect ratio | Supported only |
| P5-10 | Capture controls | 72dp shutter, gallery entry (disabled until D-09), switch, haptics |
| P5-11 | Camera settings | Grid, guidance, retention, lens (each gated by its decision/contract) |
| P5-12 | Gallery access | Disabled entry only; CAMAI Library is backend-gated and blocked |
| P5-13 | States/privacy | Initializing, active, unavailable, capture, error, offline |

---

## 20.8 Phase 6 — Learning and Practice

| Attribute | Content |
|---|---|
| **1. Objective** | Deliver the learn-and-practice loop. |
| **2. Scope** | Lesson renderer, progress writes, media, practice, challenge, history, comparison, errors/offline. |
| **3. Prerequisites** | Phase 3/4 approved scope; Phase 5 for in-app capture; content/lab/practice/media contracts verified; upload/error contract; scoring boundary. |
| **4. Required decisions** | D-14 (approved); D-17 (approved); D-08/D-09/D-10 recorded as deferred or blocked and excluded where the contract is missing. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | Lesson renderer, practice UI, upload pipeline, deterministic scoring, comparison; DTOs/mappers. |
| **7. Deliverables** | Lesson renderer, progress writes with honest resume-unavailable state, educational media, practice submission with upload/EXIF/consent/idempotency, challenges and deterministic results, history where contracted, photo comparison, and distinct error/offline states. |
| **8. Backend dependencies** | Content, lab, practice, submission, media; progress read/resume missing; history gaps. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§10.7, 10.9, 12.5, 12.6, 12.7; references 4133975, 81a883, 17b8dc. |
| **10. Testing** | Unit/state, deterministic vectors, contract, upload retry, UI, 200%, instrumentation. |
| **11. Acceptance criteria** | Blocks navigable; prediction/challenge explicit; submission validates/uploads/retries; `MEDIA_UPLOAD_FAILED` distinct; no fabricated score/EXIF; comparison accessible. |
| **12. Exit gate** | Approved unblocked lesson/practice flows complete; resume/history remain blocked. |
| **13. Out of scope** | Resume claim, offline submission, full practice history, library. |
| **14. Risks** | R-02, R-04, R-12, R-13, R-23, R-28. |
| **15. Required approval before Phase 7** | Human partner for read-only critique scope. |

| ID | Task | Deliverable |
|---|---|---|
| P6-01 | Lesson renderer | Explanation/example/demo/prediction/challenge/practice/reflection |
| P6-02 | Progress/resume | Start/update/complete UI; resume **BLOCKED** |
| P6-03 | Educational media | Images/diagrams/video with captions/pause |
| P6-04 | Practice submission | Brief, capture/import, EXIF, note, submit, progress, retry |
| P6-05 | Challenges/results | State tracker, prediction, deterministic score |
| P6-06 | Practice history | Statuses; **BACKEND-BLOCKED** gaps |
| P6-07 | Photo comparison | Before/after/reference + accessible alternative |
| P6-08 | Error/offline | Distinct upload retry; draft preservation; no fake sync |

---

## 20.9 Phase 7 — AI Photo Intelligence

| Attribute | Content |
|---|---|
| **1. Objective** | Present evidence-based critique without fabricating results. |
| **2. Scope** | Read-only critique: entry, summary, categories, findings, evidence, states, retry policy. |
| **3. Prerequisites** | Phase 6 submission UI or verified critique entry; AI DTO verified; truthfulness rules accepted; signed-URL/privacy verified. |
| **4. Required decisions** | D-14 (approved); D-11/D-12 recorded as deferred or blocked and excluded. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | AI critique UI, finding cards, evidence viewer, DTO/mapper, contract fixtures. |
| **7. Deliverables** | Read-only AI critique: entry, summary/categories, finding cards, evidence viewer, trust/retry states, DTO/mapper, and contract fixtures. Conversation and reviewer flows remain excluded. |
| **8. Backend dependencies** | `aiReview.getForAssignment/get/gets/retry`; conversation missing; reviewer decisions missing. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§10.10–10.13, 12.8; reference 17b8dc (evidence cards), 1e0b278 (stat/chart organization). |
| **10. Testing** | Contract fixtures, truthfulness mapping, UI states, evidence a11y, 200%, no mock output as real. |
| **11. Acceptance criteria** | Only returned fields render; no fabricated confidence/EXIF/result; deterministic vs AI separated; all states; evidence alternatives; conversation hidden. |
| **12. Exit gate** | Read-only critique approved; conversation/reviewer remain blocked. |
| **13. Out of scope** | Conversation, reviewer decisions, fabricated scores, streaming chat. |
| **14. Risks** | R-06, R-12, R-17, R-24. |
| **15. Required approval before Phase 9 inclusion** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P7-01 | Entry + read-only critique | Header, context, summary |
| P7-02 | Summary/categories | Composition, exposure, focus, DoF, motion, lighting, color |
| P7-03 | Composition cards | Evidence + severity + recommendation |
| P7-04 | Lighting cards | Evidence-based; no invented measurements |
| P7-05 | Focus cards | Evidence-based; no invented EXIF |
| P7-06 | Feedback/actions | Finding anatomy; strengths first; one next step |
| P7-07 | Evidence viewer | Tappable crop/diagram + text alternative |
| P7-08 | Conversation | **BLOCKED** |
| P7-09 | States/trust | Pending, content, empty, error, unavailable; no follow-up state |

---

## 20.10 Phase 8 — Profile and Personalization

| Attribute | Content |
|---|---|
| **1. Objective** | Deliver identity, stats, achievements, progress, notes, settings, account actions. |
| **2. Scope** | Profile, progress, achievements, notes, settings, account; library/export gated. |
| **3. Prerequisites** | Phase 3 + Phase 4 Profile shell; user/skill/achievement/note/settings contracts verified; privacy review. |
| **4. Required decisions** | D-18 (approved, or auth excluded); D-15 (approved, or deferred with phone-only scope); D-10/D-13 recorded as blocked and excluded; D-16 only if approved. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | Profile/progress/achievements/notes/settings UI; note DTO/mapper; settings persistence. |
| **7. Deliverables** | Profile, progress/mastery, achievements, notes CRUD, settings, preferences, account management (sign out, honest delete gaps, export disabled with explanation), and a gated library entry. |
| **8. Backend dependencies** | User, skill progress, achievements, notes, settings; export missing; delete gaps. |
| **9. Design references** | `DESIGN_SYSTEM.md` §§12.10–12.12; references 97140e, 663dcb, 9a035b (hierarchy only), 1e0b278. |
| **10. Testing** | Unit/state, contract, UI, a11y, 200%, destructive confirmation. |
| **11. Acceptance criteria** | Real data only; no fake streak; note CRUD; no dead setting; export disabled with explanation; delete confirmed with honest copy. |
| **12. Exit gate** | Unblocked profile/notes/settings/account complete; export/library blocked. |
| **13. Out of scope** | Export, full deletion claim, cloud library, reviewer/admin. |
| **14. Risks** | R-02, R-05, R-11, R-13, R-28. |
| **15. Required approval before Phase 9** | Human partner. |

| ID | Task | Deliverable |
|---|---|---|
| P8-01 | Profile header | Avatar/initials, name, role |
| P8-02 | Statistics | Real values only |
| P8-03 | Achievements | Earned/locked, real dates |
| P8-04 | Progress/mastery | Headline ring + rows |
| P8-05 | Notes | List/filter/editor/target |
| P8-06 | Settings | Account/about; camera/learning/a11y/data rows only when their behavior and decisions exist; gated rows omitted or disabled |
| P8-07 | Preferences | English display-only; guidance/grid only if camera behavior exists; reduced-motion override only if D-16 is approved; no downloads (D-08 deferred) |
| P8-08 | Account management | Sign out, delete (honest), export (disabled) |
| P8-09 | Library entry | Present only when approved/gated |

---

## 20.11 Phase 9 — QA and Release Readiness

| Attribute | Content |
|---|---|
| **1. Objective** | Verify visual consistency, accessibility, adaptivity, performance, stability, regressions. |
| **2. Scope** | Audit of included, approved scope only. |
| **3. Prerequisites** | All included phases approved; blocked features documented/excluded; devices available; scope frozen. |
| **4. Required decisions** | D-06 (approved, or deferred with manual QA accepted); D-15 (approved, or deferred with phone-only scope); D-16 only if approved. |
| **5. Task order** | See table below. |
| **6. Expected files/components** | QA report, screenshot matrix, regression results, release-readiness sign-off. |
| **7. Deliverables** | QA report, visual consistency checklist, screenshot matrix (if D-06 approved), accessibility/adaptive/performance/navigation/camera/image-memory audits, regression results, and release-readiness sign-off. |
| **8. Backend dependencies** | Contract tests use verified fixtures; blocked capabilities excluded. |
| **9. Design references** | `DESIGN_SYSTEM.md` §18 quality checklist, §14 accessibility. |
| **10. Testing** | Full unit/UI/instrumentation, contract, a11y, screenshot (if approved), performance traces where tooling exists. |
| **11. Acceptance criteria** | Design checklist passes; no blocking a11y; contrast recorded; English LTR; adaptive; nav/restoration; camera; image memory; regressions pass; blockers disabled; sign-off. |
| **12. Exit gate** | Release-readiness report approved. Signing/R8/baseline profiles/CI are separate unless included. |
| **13. Out of scope** | Enabling minification, signing setup, CI creation as side effects. |
| **14. Risks** | R-10, R-14, R-16, R-18, R-19, R-29. |
| **15. Required approval after Phase 9** | Human partner release approval. |

| ID | Task | Deliverable |
|---|---|---|
| P9-01 | Visual consistency audit | Screen-by-screen checklist |
| P9-02 | Screenshot QA | Required matrix pass/fail |
| P9-03 | Accessibility audit | TalkBack, contrast, targets, semantics, fonts, motion |
| P9-04 | Language/format audit | English copy, icons, numeric/EXIF formatting |
| P9-05 | Adaptive audit | Compact/medium/expanded, foldable/posture |
| P9-06 | Performance/stability | Recomposition, keys, decoding, no main-thread I/O, jank |
| P9-07 | Navigation/restoration | Back, deep links, process death, tabs, unsaved |
| P9-08 | Camera audit | Grant/denial, rotation, disposal, leaks |
| P9-09 | Image memory audit | Sizing/decoding/cache/bitmaps |
| P9-10 | Regression suite | Unit/UI/instrumentation/contract/screenshot |
| P9-11 | Release report | Evidence, blockers, accepted risks, sign-off |

---

## 20.12 Dependency and Parallelism Rules

- Phase 0 must be approved before Phase 1.
- Phase 1 is **design foundation only**. No component, screen, navigation/shell, camera, networking/auth, persistence, backend integration, or feature-module work may be pulled into Phase 1.
- Phase 1 before Phase 2; Phase 2 before Phase 3.
- Phase 4 and Phase 5 may run in parallel after Phase 3, but Phase 5 depends on Phase 2/3.
- Phase 6 requires Phase 3, approved Phase 4 scope, and Phase 5 for in-app capture; import may proceed without Phase 5.
- Phase 7 requires Phase 6 submission UI and a verified AI DTO.
- Phase 8 requires Phase 4 Profile shell.
- Phase 9 requires all included phases.
- **Decision gate:** a phase may not start until every decision in its "Required decisions" row is APPROVED, or is DEFERRED/BLOCKED with the affected feature explicitly excluded from that phase's scope and report. A PENDING APPROVAL decision blocks the phase.
- **Task gate:** an individual task whose required decision is not approved stays BLOCKED. It may not be started, partially implemented, or counted as complete. Deferral or blocking is valid only when the task's feature is explicitly excluded.
- Phase 1 specifically requires D-01–D-04; all four are APPROVED (2026-11-10) and Phase 0 is approved/closed. Phase 1 is still not authorized until the human partner authorizes it in writing.
- A blocked feature is not a prerequisite for an unrelated unblocked feature, but it must be explicitly excluded from the phase report.
- The system reduced-motion baseline and the no-fabrication rules are mandatory project requirements, not decisions.

---

# 21. Progress Tracking

No completion percentage is invented. “0%” means no phase task has been accepted. “Baseline only” means code exists but does not satisfy the phase.

| Phase | Status | Completion | Prerequisites | Blocking issues | Last verification | Evidence | Approval |
|---|---|---|---|---|---|---|---|
| Document authoring | **COMPLETED (this document)** | 100% of this document | Repository inspection | None | 2026-11-10 | This file | Pending review |
| Phase 0 — Review/approval | **APPROVED / CLOSED** | 100% of Phase 0 tasks | This document | None (P0-10 named individuals awaiting assignment) | 2026-11-10 | `§20.2.2 decision register` | Approved 2026-11-10 (human partner; role owners recorded) |
| Phase 1 — Design foundation | NOT STARTED | 0% | Phase 0 approved/closed; D-01–D-04 approved; Phase 1 not authorized | Partial tokens only | 2026-11-10 | `Color.kt`, `Type.kt`, `Spacing.kt`, `Shape.kt`, `CamaiTheme.kt` | Not approved |
| Phase 2 — Components | NOT STARTED | 0% | Phase 1; D-04/D-06/D-07 approved | Only `CamaiButton`, `CamaiScreen`; dependencies not yet added | 2026-11-10 | Component source | Not approved |
| Phase 3 — Shell/nav | NOT STARTED | 0% | Phase 2; D-05/D-15/D-18 approved | 8 routes, no bottom nav | 2026-11-10 | `CamaiDestination.kt`, `CamaiNavHost.kt` | Not approved |
| Phase 4 — Core screens | NOT STARTED | 0% | Phase 3; D-07/D-18 approved; D-08/D-09/D-10 blocked/deferred and excluded | Home partial; 7 placeholders; progress resume missing | 2026-11-10 | `HomeScreen.kt`, `PlaceholderScreen.kt` | Not approved |
| Phase 5 — Photography | NOT STARTED | 0% | Phase 2/3; D-17/D-07 approved; D-09 blocked and excluded | CameraX unwired; no permission | 2026-11-10 | `CameraMode.kt` | Not approved |
| Phase 6 — Learning/practice | NOT STARTED | 0% | Phase 3/4/5; D-14/D-17 approved; D-08/D-09/D-10 blocked/deferred and excluded | Resume + history gaps | 2026-11-10 | None | Not approved |
| Phase 7 — AI critique | NOT STARTED | 0% | Phase 6; D-14 approved; D-11/D-12 blocked/deferred and excluded | AI DTO unverified; no conversation | 2026-11-10 | None | Not approved |
| Phase 8 — Profile | NOT STARTED | 0% | Phase 4; D-18/D-15/D-16 approved; D-10/D-13 blocked and excluded | Export missing; delete gaps | 2026-11-10 | None | Not approved |
| Phase 9 — QA/release | NOT STARTED | 0% | Included phases; D-06/D-15/D-16 approved | No release audit | 2026-11-10 | None | Not approved |

## 21.1 Status Rules

- Update only with verifiable evidence.
- Partial work stays IN PROGRESS or NOT STARTED; never COMPLETED.
- Blocked tasks record the exact missing act/decision.
- Phase close requires the owner’s evidence and approval.

---

# 22. Risk Register

R-01–R-10 and R-12–R-20 are preserved. R-11 was redefined from the obsolete RTL/Persian-parity risk to brand-typography deferral under the approved English-only D-03 scope. New risks R-21–R-31 were discovered during this inspection.

| ID | Risk | Probability | Impact | Mitigation | Owner | Phase | Status |
|---|---|---|---|---|---|---|---|
| R-01 | Design system not approved | Medium | High | Phase 0 approval; no Phase 1 work before it | Design lead | 0 | Open |
| R-02 | Backend capability gaps block screens | High | High | Capability register; honest gating | Product + backend | All | Open |
| R-03 | Auth/session/token storage incomplete | High | High | Gated auth phase; Keystore; no fake session | Android + security | 4 | Open |
| R-04 | Lesson progress read/resume missing | High | High | Keep resume blocked; honest state | Backend + product | 6 | Open |
| R-05 | Photo Library list/delete missing | High | High | Keep blocked; disable gallery entry | Backend + product | 4/8 | Open |
| R-06 | AI conversation/reviewer acts missing | High | Medium | Read-only critique; hide follow-up | Backend + product | 7 | Open |
| R-07 | CameraX not wired; permission complexity | High | High | Scoped task; permission tests; no fake guidance | Android | 5 | Open |
| R-08 | Guidance analysis unavailable | High | Medium | Show “No guidance available” | Product + Android | 5 | Open |
| R-09 | Icon/font assets missing | Medium | Medium | Decide routes in Phase 0 | Design + engineering | 0/1 | Open |
| R-10 | Visual regressions without screenshot tests | Medium | Medium | Approve tooling; manual matrix | QA + engineering | 2/9 | Open |
| R-11 | Brand typography deferred by the platform-default font | Medium | Low | Record the D-03 outcome; scope a Latin font task only if brand differentiation is required | Design + Android | 1/9 | Open |
| R-12 | AI mock fallback presents fake reviews | Medium | High | Verify backend config; label mock; no fake confidence | Backend + product | 7 | Open |
| R-13 | Backend contract drift | High | High | Contract tests with fixtures; re-verify per phase | Backend + Android | All | Open |
| R-14 | Navigation 3 pressure causes churn | Medium | Medium | Keep Nav2; migration only via approved task | Architecture | 3 | Open |
| R-15 | Phase skipping causes quality debt | Medium | High | Enforce phase gates | Human partner | All | Open |
| R-16 | Compose performance/image memory regressions | Medium | Medium | Profile release; stable keys; sized images | Android | 9 | Open |
| R-17 | Privacy leak through media URLs/logs | Medium | High | Signed URLs; redact logs; privacy review | Security | All | Open |
| R-18 | JDK 25 daemon crash | Medium | Low | `--no-daemon`; separate tasks | Engineering | All | Open |
| R-19 | Dependency/baseline drift | Medium | Medium | No side-effect changes; separate approval | Engineering | All | Open |
| R-20 | Home/shell becomes a dumping ground | Medium | Medium | Enforce module boundaries | Architecture | 3/4 | Open |
| R-21 | Mastery vocabulary mismatch (backend `unseen…mastered` vs spec `NOT_STARTED…MASTERED`) | High | Medium | Use backend data; map only if approved; no second scale | Product + backend | 8 | Open |
| R-22 | Register returns no tokens; auto-login assumed | High | Medium | Explicitly call `user.login` after register | Android | 4 | Open |
| R-23 | `aiReview.gets` misused as learner history | Medium | High | Use `getForAssignment`; `gets` is reviewer/admin | Android + backend | 7 | Open |
| R-24 | Amber used for body text fails contrast | Medium | High | Light mode uses accessible amber; measure contrast | Design + QA | 1/9 | Open |
| R-25 | Signed URL stored in image cache/log | Medium | High | Cache by file ID, not URL; redact | Security | 2/5 | Open |
| R-26 | Process-death restoration shows stale data | Medium | Medium | Refetch authoritative data; skeletons | Android | 3/4 | Open |
| R-27 | Camera temp files leak storage | Medium | Medium | Cleanup on discard/failure/start | Android | 5 | Open |
| R-28 | Unapproved localization/RTL scope creep | Medium | Medium | English-only product decision; reject Persian/RTL work unless a new explicit task changes it | Product + design | All | Open |
| R-29 | Dev AI mock mistaken for real review | Medium | High | Label mock; verify env; never demo as real | Backend + product | 7 | Open |
| R-30 | No contract tests → DTO drift | High | High | Add envelope/DTO fixtures per boundary | Android + backend | 4 | Open |
| R-31 | Camera-centered bottom nav harms 5-tab semantics/a11y | Medium | Medium | Keep 5 destinations; label camera; test focus order | Android + design | 3 | Open |

---

# 23. Open Questions and Deferred Work

## 23.1 Must Resolve Before Phase 1

No open question currently gates Phase 1. D-01–D-04 are approved and Phase 0 is approved/closed (2026-11-10). Phase 1 remains NOT STARTED and still requires explicit written authorization from the human partner.

| ID | Question | Owner | Blocks |
|---|---|---|---|
| Q-01 | Design authority resolved: `DESIGN_SYSTEM.md` v1.3 approved as the official authority (D-01; v1.2 approved 2026-11-10, v1.3 addendum 2026-11-10). | Product owner | Resolved; no gate |
| Q-02 | Premium Dark primary with preserved light scheme resolved (D-02 approved 2026-11-10). | Product owner | Resolved; no gate |
| Q-03 | Latin font strategy resolved: platform default for Phase 1 (D-03 approved 2026-11-10). | Product owner | Resolved; no gate |
| Q-04 | Icon route resolved: per-icon Material Symbols Outlined drawables (D-04 approved 2026-11-10). | Product owner | Resolved; no gate |

## 23.2 Must Resolve Before a Specific Later Phase

| ID | Question | Owner | Phase | State |
|---|---|---|---|---|
| Q-05 | Screenshot framework and dependency approval? | Engineering + QA | Phase 2 (baselines) / Phase 9 | Resolved choice (D-06): AGP test suites primary, Roborazzi fallback; wiring later |
| Q-06 | Image-loading library approval and privacy rules? | Engineering + performance + security | Phase 2/4/5 | Resolved choice (D-07): Coil 3; Kotlin/Compose check + privacy rules before adding |
| Q-07 | Token-storage design approved? | Security + engineering | Phase 3 (auth-aware nav) / Phase 4 | Resolved (D-18): Keystore-backed; single-flight; redaction; no backup |
| Q-08 | Confirm English-only LTR scope and that no localization/RTL work is added? | Product + design | Phase 0 (re-confirm at Phase 9) | Resolved (D-03, 2026-11-10) |
| Q-09 | Lesson progress read/resume act design | Backend + Android | Phase 6 | Open; no resume act in `back/` |
| Q-10 | Score scale and pass-threshold contract | Product + backend | Phase 6 | Resolved (D-14): backend returns 0–100 `score` + `passed`; no client threshold |
| Q-11 | AI review DTO/optionality and evidence shape | Backend + Android | Phase 7 | Open |
| Q-12 | Signed-URL expiry/refresh policy | Backend + security | Phase 5/6 | Open |
| Q-13 | Account-deletion data handling and client copy | Backend + legal + security | Phase 8 | Open |
| Q-14 | Tablet rollout scope and order | Product + design | Phase 3/9 | Resolved (D-15): Learning-first; Library after D-09 |
| Q-15 | Reduced-motion override decision (system baseline is mandatory and not gated) | Product + accessibility | Phase 8; Phase 3 only if the shell proposes an override | Resolved (D-16): system setting only; no in-app toggle |
| Q-16 | Original-capture retention default | Product + security | Phase 5 | Resolved (D-17): no automatic originals; explicit save only |

## 23.3 Can Be Safely Deferred

- AI conversation.
- Reviewer/admin Android flows.
- Notifications UI and delivery.
- Offline/guest mode and sync.
- Screenshot baselines (if manual QA accepted).
- In-app reduced-motion override.
- TV/desktop support.
- Data export client UI until an act exists.

## 23.4 Blocked by Backend Work

| Capability | Needed act/contract |
|---|---|
| Photo Library list | Learner media/submission list |
| Photo Library delete | Delete/soft-delete act |
| Lesson progress read/resume | Read/resume act (wire `resolveResume`) |
| Skill catalog | Skill list/get acts |
| AI conversation | Conversation/follow-up acts |
| Reviewer decisions | Decision act |
| Data export | Export act |
| Notification delivery | Push/scheduling delivery |
| Sync correctness | Verified push/pull conflict behavior |

## 23.5 Requires Product-Owner Approval

- Premium Dark as the primary presentation — **resolved** (D-02).
- Mastery vocabulary shown to learners — still pending.
- Score scale and threshold — **resolved** (D-14; backend-owned 0–100 score + `passed`).
- Whether to ship a reduced Photo Library variant (not recommended) — blocked by D-09.
- Offline/guest scope — **deferred** (D-08).
- Account-deletion UX and legal copy — still pending.
- Future localization timing — out of scope; the product is English-only now (D-03).

---

# 24. Final Implementation Rules for OpenCode

The future implementation agent must:

1. **Read this master plan before coding.** Do not rely on memory or scattered docs.
2. **Read `AGENTS.md` and `mobile/android/AGENTS.md`.** Subtree rules add detail and must not be weakened.
3. **Read `mobile/android/DESIGN.md`.** Use v1.0 as the sole visual authority (approved 2026-11-14; replaces `DESIGN_SYSTEM.md` v1.3).
4. **Inspect the relevant reference images** in the reference collection, starting with `ignoreAssets/sample.jpg`, before implementing mapped UI.
5. **Read the relevant installed skills** by name and follow their `SKILL.md`; do not modify them.
6. **Verify the actual project state before modifying files.** Do not trust stale audits.
7. **Work only on the currently approved phase.** No phase skipping.
8. **Follow the phase task order.** Do not reorder dependent tasks without approval.
9. **Avoid implementing blocked features.** No fake library, resume, conversation, export, or reviewer flows.
10. **Never fabricate backend capabilities.** No invented acts, DTO fields, scores, confidence, EXIF, or reviewer decisions.
11. **Never introduce inconsistent visual styles.** Tokens only; no ad-hoc colors, radii, spacing, or type.
12. **Never add dependencies without justification and required approval.** No baseline changes as a side effect.
13. **Never modify secrets, `.env` files, `local.properties`, keystores, or signing material.**
14. **Never delete unrelated files or weaken existing behavior.**
15. **Never commit or push without explicit permission.**
16. **Run appropriate tests after changes**, starting with the narrowest useful test.
17. **Report all modified files.**
18. **Report test/build/lint results honestly**, including what was not run.
19. **Document deviations from this plan** and get approval before continuing.
20. **Stop at the phase exit gate and wait for explicit approval.**
21. **Check the decision gate before starting any phase or task.** Confirm every required decision is APPROVED, or is DEFERRED/BLOCKED with the affected feature explicitly excluded. Phase 1 requires D-01–D-04; all four are approved and Phase 0 is closed, but Phase 1 is NOT STARTED and not authorized. A PENDING APPROVAL decision blocks the dependent work.
22. **Do not treat a DEFERRED or BLOCKED decision as approval.** Exclude the affected feature and say so in the phase report.

Additional hard rules:

- Do not start Phase 1 or write application code until the human partner authorizes implementation.
- **Phase 1 is design foundation only.** Do not implement components, screens, navigation/shell, camera, networking/auth, persistence, backend integration, or feature modules in Phase 1.
- Do not describe planned, blocked, unverified, or deferred work as implemented.
- Do not modify `back/` during an Android task; surface missing capabilities instead.
- Do not enable Material You dynamic color.
- Do not migrate to Navigation 3.
- Do not claim offline, sync, notifications, export, or full account deletion until verified.
- Do not treat this document as permission to execute every phase at once.

---

# 25. Document Verification

## 25.1 Verification Performed for This Document

| Check | Result |
|---|---|
| Follow-up structural verification pass | Performed after writing (headings, TOC, tables, IDs, decision states) |
| Section references 1–25 present | Verified: 25 top-level numbered sections |
| TOC matches headings | Verified: 25 TOC entries match section titles and anchors |
| D-01–D-19 present; all recorded | Verified: D-01–D-07 and D-14–D-19 approved (2026-11-10); D-08/D-11 deferred; D-09/D-10/D-12/D-13 blocked |
| D-01/D-02/D-04 approvals recorded | Verified: owner, date, rationale, evidence, scope consequence, and dependencies recorded; no other person invented |
| D-03 inconsistency resolved | Verified: D-03 is approved for the platform default; Phase 1 bundles no font; a bundled Latin font is a separate approved task. No Persian font in any option. |
| D-16 inconsistency resolved | Verified: system reduced-motion baseline is mandatory in Phase 1 and not gated; D-16 approved as system-only with no in-app override |
| Phase 0 covers all decisions | Verified: §20.2.1 is the coverage map and §20.2.2 is the authoritative P0-12 register with all D-01–D-19 fields; no owner/date is fabricated |
| Phase 1 scope | Verified: design foundation only; non-foundation work explicitly excluded |
| Phase dependencies/deliverables/acceptance | Verified: every phase 0–9 has prerequisites, required decisions, deliverables, acceptance criteria, and an exit gate |
| Decision gating | Verified: §19.2 and §20.12 require approval before a dependent phase or task starts; deferral/blocking is valid only when the feature is explicitly excluded |
| Task IDs P0-01–P0-12 and P1-01–P9-11 present | Verified: 109 unique phase task IDs, no range gaps |
| Risk IDs R-01–R-31 present | Verified: 31 risks |
| Markdown tables/formatting | Verified: no inconsistent pipe counts; no duplicate headings |
| Backend claims checked against source | Verified (see §8) |
| Reference image filenames exist | Verified: 8 files in the external reference collection (path intentionally not embedded in this repository) |
| Crosswalks present | Verified: §19.3 maps plan decisions to `DESIGN_SYSTEM.md` §19.6; `DESIGN_SYSTEM.md` §17.10 maps its phases to this plan's phases 0–9 |
| English-only consistency | Verified: no Persian/RTL/Vazirmatn requirement remains; remaining mentions are explicit exclusions or historical notes |
| Authorized target files written | Phase 0 finalization verified: this plan, `docs/UI_IMPLEMENTATION_ROADMAP.md`, `DESIGN_SYSTEM.md`, and `CAMAI_CURRENT_PROJECT_STATUS.md` were modified. Application source, backend, `AGENTS.md`, audit reports, and skills were not modified. |
| Phase 0 completion | Claimed and recorded: D-01–D-19 all recorded; P0-07–P0-12 complete; Phase 0 approved/closed. Phase 1 remains NOT STARTED and not authorized. |
| Application source modified | No |
| Dependencies installed | No |
| Commit/push | No |
| Build/test/lint executed | **Not run** (documentation task only; application code untouched) |

## 25.2 Known Unavailable or Unverified Information

- No Android DTOs/mappers exist, so backend response shapes are **UNVERIFIED for Android**.
- No seed data verified for content or achievements.
- No learner media list/delete acts.
- No lesson progress read/resume act.
- No skill catalog acts.
- No AI conversation or reviewer decision acts.
- No data export act.
- No Latin font bundle exists; D-03 is approved for the platform default in Phase 1.
- No screenshot or image-loading tooling selected.
- No physical-device camera test performed (CameraX unwired).
- No build/test/lint results for this document.

## 25.3 Readiness Statement

This document records **Phase 0 as approved/closed** (2026-11-10). D-01–D-19 and P0-01–P0-12 are recorded, with role owners and "awaiting assignment" named individuals where relevant. It is **not** an authorization to implement. Phase 1 is design foundation only; it is **NOT STARTED** and requires explicit written authorization from the human partner.

---

