# CAMAI Android — UI Implementation Roadmap

**Evergreen Glass, Photography-First Android Client**

| Field | Value |
|---|---|
| Document | `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md` |
| Version | 1.5 |
| Date | 2026-11-14 |
| Status | **PHASE 1 IN PROGRESS** — P1-01–P1-05 and P1-07–P1-17 done; P1-06 deferred (MD-09) |
| Scope | Native Android client under `mobile/android/` |
| Design authority | `mobile/android/DESIGN.md` v1.0 (2026-11-14), the sole Android visual authority. Supersedes `DESIGN_SYSTEM.md` v1.3, removed 2026-11-14. |
| Product authority | `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` |
| Engineering rules | `AGENTS.md` (repository root) and `mobile/android/AGENTS.md` |
| Current implementation evidence | Verified against source on 2026-11-09; design-direction change recorded 2026-11-14 |
| Approval state | **Phase 0 approved/closed (2026-11-10); Phase 1 authorized 2026-11-21 (MD-01); P1-06 pending MD-09** |

> **Visual-direction update (2026-11-14).** The product owner selected the
> `ignoreAssets/sample.jpg` reference as the main visual direction and approved
> `mobile/android/DESIGN.md` v1.0 as the sole Android design authority.
> `DESIGN_SYSTEM.md` was removed. References to `DESIGN_SYSTEM.md` and its
> section numbers elsewhere in this roadmap are retained as historical planning
> references; use `DESIGN.md` (and its §17.3 legacy section map) as the current
> authority. The Evergreen tokens are the target; `core/designsystem` still
> contains the legacy amber baseline until a scoped migration lands.

> This roadmap is documentation only. Creating it does not approve the design
> system, authorize implementation, change any Kotlin, Gradle, resource,
> backend, or skill file, add a dependency, or authorize a commit. Every phase
> is a separate, explicitly approved task with its own implementation diff,
> verification evidence, visual QA record, and completion report.

---

## 1. Purpose and Scope

### 1.1 Purpose

This document is the official execution roadmap for building the CAMAI Android
user interface. It translates three sources into an ordered, verifiable plan:

1. The product behavior defined by the CAMAI master specification.
2. The Evergreen Glass, photography-first visual authority defined by
   `DESIGN.md`.
3. The actual Android codebase, including its implemented, partial, and missing
   capabilities.

The roadmap exists to prevent four failure modes:

- Implementing polished screens for backend capabilities that do not exist.
- Treating the architectural scaffold as if it were product UI.
- Building visual patterns that conflict with the CAMAI design authority.
- Advancing phases without resolving dependencies or recording evidence.

### 1.2 In scope

- Android UI architecture and screen implementation planning.
- Design-token, theme, and shared-component planning.
- Application shell, navigation, and screen-level information architecture.
- Camera, learning, practice, AI coaching, profile, and settings UI planning.
- Accessibility, English LTR layout, visual QA, performance, and release-readiness gates.
- Backend-capability gating for every screen and feature.
- Explicit approval and evidence requirements for every phase.

### 1.3 Out of scope

This roadmap does **not** authorize or contain:

- Kotlin or Java implementation.
- Gradle, dependency, SDK, or version-catalog changes.
- Android resource, manifest, or theme changes.
- Backend contracts, acts, validators, or database changes.
- Changes to `AGENTS.md`, `DESIGN.md`, or installed skills.
- Fake integrations, fabricated AI results, invented EXIF, placeholder metrics,
  or client-side substitutes for missing backend capabilities.
- Git commits, branches, or pushes.
- Web admin or iOS work.
- Persian localization, Persian fonts, RTL implementation, RTL QA, a language selector, or a promise that future RTL support is already implemented. English-only LTR is the approved initial-release scope (D-03, 2026-11-10). Earlier Persian/RTL planning is historical and does not authorize implementation.

### 1.4 Status vocabulary

Every task and phase uses exactly one of these labels:

| Label | Meaning |
|---|---|
| **NOT STARTED** | No implementation work has begun. |
| **IN PROGRESS** | Work is actively underway; not yet reviewable as complete. |
| **BLOCKED** | A named dependency prevents truthful progress. |
| **READY FOR REVIEW** | Deliverable exists and is awaiting the required review or approval. |
| **COMPLETED** | Deliverable exists, acceptance criteria are met, and verifiable evidence is recorded. |

Rules:

- A task is never marked **COMPLETED** from intent, a plan, a mockup, or a
  partial implementation.
- A phase is never marked **COMPLETED** while any of its blocking acceptance
  criteria are unmet.
- A phase is never started while a declared dependency is unresolved, unless the
  dependency is explicitly waived in writing by the approver.

### 1.5 Evidence standard

A completion claim must include:

- Exact files changed.
- Exact commands run and their observed result.
- Unit, UI, instrumentation, or contract tests run.
- Screenshots or screen recordings for visual changes.
- Accessibility and English LTR layout checks performed.
- Backend capability verification where data is involved.
- Known limitations and anything not verified.

A statement such as "builds successfully" without a recorded command and result
is not evidence.

---

## 2. Mandatory Execution Lifecycle

Every phase follows the same eleven-step lifecycle. No step may be skipped
silently.

| Step | Activity | Required output |
|---:|---|---|
| 1 | Documentation review | Read this roadmap, the relevant `DESIGN.md` sections, both `AGENTS.md` files, and the applicable master-specification sections. Record the exact sections read. |
| 2 | Relevant skill review | Load the applicable installed skills listed in Section 4.4. Read the `SKILL.md` and only the references it directs you to. |
| 3 | Existing source inspection | Inspect the current implementation, module boundaries, navigation, tokens, tests, and backend acts before editing. |
| 4 | Implementation planning | Write a concise, phase-scoped plan with files, API shapes, states, tests, and explicit non-goals. |
| 5 | Implementation | Modify only the files required by the approved phase plan. Do not fold unrelated cleanup into the phase. |
| 6 | Build and tests | Run the narrowest useful tests first, then the relevant module and app build/lint tasks. Record exact commands and outcomes. |
| 7 | Visual inspection | Capture and review screenshots in the required matrix when the phase changes visible UI. Record findings. |
| 8 | Issue resolution | Fix verified defects. Do not hide failures by weakening tests, disabling checks, or faking data. |
| 9 | Independent verification | A reviewer other than the implementer checks the diff, tests, visual QA, accessibility, English LTR layout, and scope. If no second reviewer is available, the implementer must re-verify from a clean state and record that limitation. |
| 10 | Phase completion report | Report deliverables, evidence, deviations, unresolved issues, and blocked items. |
| 11 | Explicit approval before proceeding | The human partner approves the phase. No later phase starts before approval. |

### 2.1 Phase gate protocol

A phase gate has four possible outcomes:

| Gate result | Meaning | Next action |
|---|---|---|
| **Approved** | All blocking criteria pass and approval is recorded. | The next dependent phase may start. |
| **Approved with conditions** | Non-blocking issues remain, with owners and dates. | Record conditions; do not start dependent phases that rely on the unresolved condition. |
| **Returned** | One or more blocking criteria fail. | Fix and re-submit the phase. |
| **Blocked** | An external dependency cannot be resolved in this phase. | Stop; record the dependency and resume only when it is available. |

### 2.2 Never do these things in a phase

- Start a later phase in the same operation.
- Implement a screen against an unverified or missing backend contract.
- Fabricate data to make a screen look complete.
- Change SDK, AGP, Kotlin, Gradle, or dependency baselines as a side effect.
- Modify `DESIGN.md`, `AGENTS.md`, installed skills, or the backend.
- Add a dependency without an explicit, recorded approval.
- Mark a task complete without evidence.
- Commit or push without explicit permission.

---

## 3. Project Architecture Assumptions

This section records the verified state of the Android project on 2026-11-09.
It must be re-verified before implementation because the repository can change.

### 3.1 Build and toolchain

| Item | Verified value | Source |
|---|---|---|
| Project type | Standalone Gradle project at `mobile/android/` | `settings.gradle.kts`, `README.md` |
| Single-activity UI | Compose-hosted `MainActivity` | `MainActivity.kt:11-18` |
| AGP | 9.5.1 | `gradle/libs.versions.toml:2` |
| Kotlin | 2.3.21, AGP built-in Kotlin | `gradle/libs.versions.toml:3` |
| Gradle | 9.9.0 | `README.md:12` |
| KSP | 2.3.13 | `gradle/libs.versions.toml:4` |
| Hilt | 2.60.1 | `gradle/libs.versions.toml:5` |
| Compose BOM | 2026.09.00 | `gradle/libs.versions.toml:10` |
| Navigation Compose | 2.10.2 | `gradle/libs.versions.toml:11` |
| Hilt ViewModel Compose | 1.4.0 | `gradle/libs.versions.toml:12` |
| compileSdk / targetSdk | 37 | `app/build.gradle.kts:10, 15` |
| minSdk | 26 | `app/build.gradle.kts:14` |
| Java/Kotlin JVM target | 17 | `app/build.gradle.kts:36-39`; `domain/build.gradle.kts:8-14`; `core/common/build.gradle.kts:8-14` |
| Edge-to-edge | `enableEdgeToEdge()` present | `MainActivity.kt:14` |
| CameraX | Version declared, not wired | `gradle/libs.versions.toml:28, 74-77` |
| Room / DataStore / WorkManager | Versions declared, not wired | `gradle/libs.versions.toml:24-27` |
| Material icon dependency | `material-icons-core` only | `gradle/libs.versions.toml:45` |

### 3.2 Modules and dependency direction

```text
:app ──> :core:designsystem
  ├──> :core:common
  ├──> :domain
  └──> :data ──> :domain
                ├──> :core:network ──> :core:common
                └──> :core:common
```

Verified rules:

- `:domain` is Android-free and depends only on Kotlin and coroutines.
- Only `:data` and `:core:network` know about HTTP transport.
- UI depends on domain contracts, not Retrofit, OkHttp, or a database.
- `:core:camera` currently contains only `CameraMode`; it has no CameraX
  dependency or runtime pipeline.
- No feature modules exist today. Feature modules are added only when real
  requirements and backend contracts exist.
- `:app` currently wires dependency injection, navigation, and the Compose root.

### 3.3 Verified current UI state

| Area | Current status | Evidence |
|---|---|---|
| Theme | Partial | `CamaiTheme.kt:9-39` defines fixed light and dark schemes; many M3 roles are left at Material defaults; dynamic colour is not used. |
| Colour tokens | Partial | `Color.kt:5-23` contains a small primitive set only; no success/warning/info, surface-container, or inverse roles. |
| Typography | Partial | `Type.kt:8-49` defines 8 of 15 M3 roles; no custom font family or letter spacing. |
| Shapes | Implemented baseline | `Shape.kt:7-12` defines 4/8/12/20/28dp. |
| Spacing | Partial | `Spacing.kt:5-12` defines 2/4/8/16/24/32/48dp; no 12dp or 64dp token. |
| Buttons | Partial | `CamaiButton.kt:12-54` has primary/secondary/text only; no icon slot, loading, destructive, or size variants. |
| Screen frame | Partial | `CamaiScreen.kt:22-62` has a top bar and optional back; no bottom bar, snackbar host, scroll behaviour, or required back label. |
| Home | Partial | `HomeScreen.kt:24-124` shows connectivity status and destination cards built from the current placeholder route list; not the target dashboard. |
| Navigation | Scaffold implemented | `CamaiDestination.kt:11-72` and `CamaiNavHost.kt:21-47` define 8 routes; `home` is the start destination; no bottom navigation; 7 screens are placeholders. |
| Photo Library | Not routed | No `photo_library` route or screen exists. |
| Camera | Boundary only | `CameraMode.kt:3-7`; no CameraX dependency, preview, capture, or `CAMERA` permission. |
| Product screens | Planned | Authentication, lesson, practice, submission, critique, progress, and settings UI do not exist. |
| Motion system | Not implemented | No motion tokens or shared motion facade. |
| Permissions | Minimal | `app/src/main/AndroidManifest.xml:4` declares `INTERNET`; `data/src/main/AndroidManifest.xml:4` declares `ACCESS_NETWORK_STATE`. No camera, storage, or location permission is declared. |
| Tests | Scaffold-level | `CamaiDestinationTest`, `HomeViewModelTest`, `AppResultTest`, `NetworkFoundationTest`, and `PlaceholderScreenTest` exist. |

### 3.4 Last recorded verification baseline

The initial structure report records the following verification on 2026-11-08.
These results are historical evidence, not a guarantee for the current working
tree:

| Check | Recorded result |
|---|---|
| `:app:assembleDebug` | BUILD SUCCESSFUL |
| Unit tests | 10 tests, 0 failures |
| `lintDebug` | 0 errors; 4 warnings |
| `:app:installDebug` on `CAMAI_Pixel` | Installed and launched without runtime crash |
| `PlaceholderScreenTest` | 1 test, 0 failures |

Source: `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md:150-166`.

This roadmap does not re-run those checks because it changes no source code.
Every implementation phase must re-run the relevant checks and report current
results.

### 3.5 Architecture rules that constrain UI work

- Use MVVM/UDF: route composable injects the ViewModel, collects state, and
  forwards events; screen composables are stateless and previewable.
- One ViewModel per screen.
- Expose `StateFlow<UiState>`; do not expose mutable state.
- Use sealed `UiState` variants for distinct loading, empty, content, and error
  states where appropriate.
- Keep business logic and I/O out of composition.
- Keep DTOs in the network/data layers; map to domain models at the boundary.
- Do not add feature-to-feature dependencies.
- Do not turn `:app` into a business-logic dumping ground.

---

## 4. Design Authority and Reference Policy

### 4.1 Design authority

`mobile/android/DESIGN.md` v1.0 is the sole visual authority for the Android
client (owner decision, 2026-11-14; supersedes `DESIGN_SYSTEM.md` v1.3). It
defines:

- Evergreen Glass, photography-first direction.
- The complete primitive and semantic colour model.
- The full Latin/English typography scale; no bilingual or Persian typography rules.
- Spacing, shape, elevation, glass, icon, and motion scales.
- Component, photography-component, navigation, screen, and motion
  specifications.
- Accessibility, English LTR layout, visual QA, and token-governance
  requirements.
- Backend capability dependencies, open decisions, and the migration record.

Conflict rules:

1. An explicit instruction from the human partner wins.
2. Repository and Android `AGENTS.md` rules win over generic skill advice.
3. `DESIGN.md` wins over generic design-skill defaults.
4. The master specification wins over this roadmap on product behavior.
5. If sources conflict, stop and surface the conflict instead of guessing.

### 4.2 Evergreen Glass direction

The target identity is a nocturnal botanical darkroom, not a generic dark app:

- Deep forest-green surfaces, not pure black.
- One sage-lime accent used like a safelight for action and focus.
- Sage and eucalyptus for learning, guidance, progress, and secondary states.
- Mist neutrals for metadata and inactive controls; cream for primary text.
- Photography-first layouts with restrained chrome.
- Tonal surface hierarchy and hairline borders, with glass only over media or
  chrome and at most two glass elements per screen.
- Editorial serif display (≥ 22sp only) with a functional sans body.
- One dominant element and one primary action per screen.
- Motion explains state; it does not decorate.
- Accessibility and honest states are part of the design, not follow-up work.
  The initial release is English-only LTR; no RTL implementation is included.

Dynamic colour (Material You) remains disabled. The fixed CAMAI palette is the
brand.

### 4.3 Reference images

The Leafora reference (`mobile/android/ignoreAssets/sample.jpg`) is now the main
visual reference. The other images remain historical references. All are visual
references, not assets to copy. `DESIGN.md` Section 2 is authoritative for the
current analysis.

| Reference file | Useful pattern to adopt | Pattern to adapt, not copy | Pattern to reject |
|---|---|---|---|
| `ignoreAssets/sample.jpg` (Leafora) | Image-led hero, deep single-hue forest tint, sage-lime CTA, editorial serif display, glass over media, labelled bottom navigation | Limit glass to two layers; scrim behind text; serif display only | Plant-shop content, glass on every surface, low-contrast text over blur |
| `17b8dc07b0845e437e14b49e271c03a7.jpg` (Saturn) | Editorial sectioning, stat rows, large hero, “See All” rhythm | Flat tonal data cards | Purple/blue neon gradients, glowing borders |
| `1e0b278a1061ea848206d046a71a356a.jpg` (LingGuang) | Segmented control, chart card anatomy, grouped settings rows | Simpler chart and settings-container patterns | 3D blobs, glass, inconsistent themes |
| `4133975265de53cd98c68d815a3a4c3a.jpg` (AutoHub) | Search/filter row, category chips, listing-card anatomy, spec row | Recolour to CAMAI forest/sage; remove glossy chrome | Electric-blue glow, gradient CTA |
| `663dcb04b76385793b0b5285c7c9b960.jpg` (Luna) | Large score/progress ring, stat tiles, one dominant number | Ring without aura or decorative starfield | Purple aura, glowing rings |
| `81a883bcdbe7ed3f3045d0f0d0cdaf29.jpg` (Weather) | Photographic hero, oversized numeric focal point, hourly strip | Solid textual numerals without serif; scrim-backed text | Cyan glow, glass panels, decorative artwork behind data |
| `97140e39f47d0f34dfcfb35ec7c98182.jpg` (Moon collections) | Consistent card rhythm, bold CTA | Replace illustrations with real photography | 3D illustration, over-rounded heavy cards |
| `9a035b171cf5d4c3fa49a90488d66597.jpg` (Velora) | Luxury dark restraint, thin borders, numeric hierarchy, list anatomy | Forest replaces emerald/gold; no glow | Green/emerald glow, glass cards, 3D card object |

### 4.4 Reference adoption rules

- Inspect the relevant reference images before designing a major screen.
- Extract layout, hierarchy, spacing, and data-rhythm patterns.
- Do not copy assets, illustrations, text, brand marks, or colour palettes.
- Reinterpret every pattern through CAMAI’s own identity.
- Compare implementation screenshots against the references and record the
  differences and decisions in the phase report.
- If a reference pattern conflicts with `DESIGN.md`, the design system wins.

### 4.5 Skill routing for this roadmap

The following installed skills are relevant. Each phase loads only the skills
needed for its work and follows their routing indexes instead of reading an
entire corpus.

| Work area | Primary skill | Supporting skills |
|---|---|---|
| Product UI direction | `ui-ux-pro-max` (read-only) | `mobile-android-design`, `android-design-guidelines`, `adaptive` |
| Compose implementation | `android-production-ultimate` | `compose-component-design`, `compose-state-and-effects`, `compose-animations` |
| Reusable component APIs | `compose-component-design` | `android-production-ultimate` |
| State and effects | `compose-state-and-effects` | `kotlin-concurrency-and-flow`, `android-production-ultimate` |
| Animation and motion | `compose-animations` | `android-production-ultimate` |
| Navigation (current) | `android-production-ultimate` | `compose-state-and-effects`, `navigation-event`, `testing-setup` |
| Navigation 3 migration | `navigation-3` | Only in a dedicated, approved migration task; not part of this roadmap |
| Adaptive layout | `adaptive` | `edge-to-edge`, `android-design-guidelines` |
| Architecture | `android-clean-architecture` | `kotlin-api-design`, `kotlin-control-flow` |
| Concurrency and Flow | `kotlin-concurrency-and-flow` | `android-production-ultimate` |
| Camera | `camerax` | `android-production-ultimate`, `android-permissions-security` |
| Testing | `testing-setup` | `compose-ui-testing-patterns`, `android-production-ultimate` |
| Accessibility | `android-accessibility` | `android-design-guidelines`, `mobile-android-design` |
| Performance | `jetpack-compose-performance` | `android-profiler`, `anr-audit-and-fix` |
| Security review | `mobile-code-review` | `android-intent-security`, `android-permissions-security` |
| Release hardening | `r8-analyzer`, `gradle-best-practices` | `mobile-code-review`, `testing-setup` |

Skill rules:

- `ui-ux-pro-max` is read-only and must never be modified.
- Do not use `android-jetpack-compose` and `android-production-ultimate` as
  parallel primary guides.
- Do not use `design-system` as Android/Compose routing; it is a web/CSS/slide
  skill.
- Do not load a skill's entire reference corpus; follow its index.
- Project rules and `DESIGN.md` override generic design-skill defaults.

---

## 5. Capability Baseline and Readiness Labels

### 5.1 UI readiness labels

Every feature in this roadmap uses one of these labels:

| Label | Meaning |
|---|---|
| **UI-READY** | The client foundation and backend contract are sufficient to build a truthful UI. |
| **PARTIALLY UNBLOCKED** | Some real contract exists; missing capabilities must be disabled, deferred, or shown as honest empty/error states. |
| **BACKEND-BLOCKED** | A required backend capability is missing or unverified; the UI cannot be delivered truthfully. |
| **DESIGN-BLOCKED** | A Phase 0 or Phase 1 design decision is unresolved. |
| **DEFERRED** | Intentionally out of scope for the current roadmap horizon. |

### 5.2 Feature readiness matrix

| Feature | UI foundation | Backend contract | Readiness | Phase |
|---|---|---|---|---|
| Authentication | No token storage or auth UI; `auth` route is a placeholder | Register, login, forgot/reset, getMe, refresh, logout acts exist; no email verification or rate limiting | **PARTIALLY UNBLOCKED** | 4 |
| Home dashboard | DONE 2026-11-25: dashboard on recommendation/skill/lesson/note acts with honest empty/offline/error | Lesson progress read/resume and recent activity contracts are incomplete | **PARTIALLY UNBLOCKED** (no progress read/resume) | 4 |
| Learning catalog | None | Content CRUD/publish acts exist; seed and latest-version semantics are incomplete | **PARTIALLY UNBLOCKED** | 4, 6 |
| Lesson detail | None | Lesson content acts exist; progress read/resume missing | **PARTIALLY UNBLOCKED**; resume is **BACKEND-BLOCKED** | 4, 6 |
| Photo Library | No route or screen | No photo-library list or delete act | **BACKEND-BLOCKED** | 4 |
| Photo detail | None | No list/delete; signed media URL acts exist | **BACKEND-BLOCKED** | 4 |
| Profile | None | User, skill progress, and achievement reads are partial | **PARTIALLY UNBLOCKED** | 4, 8 |
| Camera preview/capture | `CameraMode` boundary only | No backend required for preview/capture | **UI-READY after a scoped CameraX task** | 5 |
| Smart Camera guidance | None | No live analysis pipeline or guidance contract; client pipeline also missing | **BACKEND-BLOCKED** | 5 |
| Lesson progress/resume | None | `lessonProgress.start/update/complete` exist; no read/resume act | **BACKEND-BLOCKED** for resume | 6 |
| Practice submission | None | `practiceAssignment` and `practiceSubmission` acts exist; media upload path exists; validation gaps remain | **PARTIALLY UNBLOCKED** | 6 |
| AI critique (read-only) | None | `aiReview.gets`, `getForAssignment`, `retry` exist; no Android contract tests | **PARTIALLY UNBLOCKED** | 7 |
| AI conversation | None | No conversation/follow-up acts | **BACKEND-BLOCKED** | 7 |
| Notes | None | Note CRUD acts implemented | **UI-READY** after UI work | 8 |
| Settings | None | `updateSettings` exists; many settings have no backend behavior | **PARTIALLY UNBLOCKED** | 8 |
| Achievements | None | `userAchievement.gets` exists; no seed data | **PARTIALLY UNBLOCKED** | 8 |
| Account export | None | No export act | **BACKEND-BLOCKED** | 8 |
| Photo Library delete | None | No delete act | **BACKEND-BLOCKED** | 4, 8 |

### 5.3 Backend capability register

The current status was verified by listing act directories under `back/src/` on
2026-11-09 and is consistent with the 2026-11-08 status handoff. This is not a
contract test. Re-verify every act, validator, and response shape before
implementing a screen.

| Capability | Verified acts | Verified status | UI implication | Gate |
|---|---|---|---|---|
| Authentication | `user.register`, `user.login`, `user.forgotPassword`, `user.resetPassword`, `user.getMe`, `user.updateMe`, `user.updateSettings`, `session.refresh`, `session.logout` | Partial | Core sign-in UI can be planned; email verification, abuse controls, and token storage are not complete | Partially unblocked |
| Learning content | Generic CRUD for `learningPath`, `course`, `module`, `lesson`, `lab`, `labScene`, `labChallenge`, `achievement`; publish/new-version support | Partial | Catalog and lesson UI can use real reads; archive/latest-version semantics need verification | Partially unblocked |
| Lesson progress | `lessonProgress.start`, `update`, `complete` | Partial | Writes exist; no read/resume act; resume cannot be truthful | Backend-blocked for resume |
| Photo Lab | `labAttempt.add/complete/get/gets`, `labEvent.addBatch`, `labResult.gets` | Partial | Lab attempt UI can be planned; no explicit session state machine | Partially unblocked |
| Practice assignment | `practiceAssignment.createFromLesson/get/gets` | Partial | Assignment UI can be planned | Partially unblocked |
| Practice submission | `practiceSubmission.submit/get/gets`; `file.requestUpload/completeUpload/getSignedUrl/getReviewMediaUrl` | Partial | Submission UI can be planned; media validation and retry states need contract tests | Partially unblocked |
| Photo Library list | No dedicated list act under `practiceSubmission` | Missing | Library grid, filters, and detail cannot be delivered truthfully | Backend-blocked |
| Photo Library delete | No delete/remove act | Missing | Delete must be disabled or hidden with an explanation | Backend-blocked |
| AI review | `aiReview.gets/getForAssignment/retry` | Partial | Read-only critique may be planned after DTO verification; no conversation | Partially unblocked |
| AI conversation | None | Missing | Follow-up composer hidden or disabled | Backend-blocked |
| Reviewer decisions | `reviewAssignment.assign/gets/revoke`; no decision act | Missing | Reviewer/admin flows stay off Android | Backend-blocked |
| Skill catalog | `skill/` contains no acts; `skillProgress.get/gets/getOverview/getHistory` | Partial | Progress UI can be planned; skill-catalog filters cannot | Backend-blocked for catalog |
| Achievements | `userAchievement.gets`; `achievement` CRUD | Partial | Achievement UI can be planned with real data only when seeded | Partially unblocked |
| Notes | `note.add/update/remove/gets` | Implemented CRUD | Notes UI is unblocked after client work; no restore or attachments | UI-ready |
| Sync | `sync.push/pull` | Partial with known correctness issues | Offline sync and queued operations must not be claimed | Deferred |
| Notifications | `notification.gets/markRead/markAllRead` | Partial; no delivery | Notification UI is deferred | Deferred |
| Account export | No export act | Missing | Disable “Export data” with an explanation | Backend-blocked |
| Account deletion | `user.deleteMe` | Partial; deletion data-handling gaps | Confirmation UI only with an honest backend warning | Partially unblocked |

### 5.4 Rules for backend-gated UI

1. Do not invent an act, DTO, field, or response shape.
2. Do not create a client-only substitute for a missing capability.
3. Do not present a mocked, seeded, or fabricated result as product behavior.
4. If a capability is missing, design and implement the honest state:
   disabled action, explanatory copy, or a deferred screen.
5. If a screen cannot be truthful, keep it out of the build or ship a reduced
   read-only variant that is explicitly labelled in the phase report.
6. Contract tests use fixtures verified from backend source, not assumptions.

---

## 6. Phase Overview and Dependency Order

### 6.1 Phase sequence

```text
Phase 0  Design approval and technical decisions
   │
   ▼
Phase 1  Design foundation
   │
   ▼
Phase 2  Reusable component library
   │
   ▼
Phase 3  Application shell and navigation
   │
   ├───────────────┬──────────────────────────┐
   ▼               ▼                          ▼
Phase 4         Phase 5                    Phase 8
Core screens    Photography experience     Profile and personalization
   │               │                          │
   ▼               ▼                          │
Phase 6         (gallery access gated)        │
Learning and practice                         │
   │                                          │
   ▼                                          │
Phase 7  AI photo intelligence                │
   │                                          │
   └──────────────────┬───────────────────────┘
                      ▼
Phase 9  Quality assurance and release readiness
```

### 6.2 Allowed parallel work

Parallel work is permitted only after the named gate is approved:

| Work | May start after | Conditions |
|---|---|---|
| Phase 4 Home/Profile shell | Phase 3 approved | Honest empty/error states; no fabricated progress |
| Phase 5 Camera preview/capture | Phase 2 and Phase 3 approved | Scoped CameraX task; no fake guidance |
| Phase 6 Lesson content rendering | Phase 3 approved and content contract verified | Progress/resume remains blocked; no fake resume |
| Phase 8 Profile/Notes/Settings | Phase 4 Profile shell approved | User/skill/note contracts verified; export remains blocked |
| Phase 7 read-only critique | Phase 6 submission UI and AI review DTO contract verified | No conversation; no invented confidence |
| Phase 9 QA | All included phases approved | Only included scope is audited |

### 6.3 Phase dependency table

| Phase | Depends on | Blocks | Backend dependency |
|---|---|---|---|
| 0 | None | 1 | None |
| 1 | 0 | 2 | None |
| 2 | 1 | 3, 4, 5, 6, 7, 8 | None |
| 3 | 2 | 4, 5, 6, 7, 8 | Auth contract for session-aware navigation; static shell can proceed without it |
| 4 | 3 | 6, 7, 8 | Per-screen capability matrix |
| 5 | 2, 3 | None; gallery access is itself backend-gated | None for preview/capture; library access is backend-gated |
| 6 | 3, 4; 5 for in-app capture | 7 | Content, progress, lab, practice, and media contracts |
| 7 | 6 | 9, when included | AI review read contract; conversation is blocked |
| 8 | 4 | 9 | User, skill, note, achievement, settings, export |
| 9 | All included phases | Release | Contract tests and capability verification |

---

## 7. Phase 0 — Design Approval and Technical Decisions

### 7.1 Objective

Establish an explicit, recorded decision baseline before any UI implementation.
Phase 0 is not coding. It resolves the design authority, visual direction, token
strategy, icon and font approach, backend constraints, navigation decision, and
the approval workflow.

### 7.2 Status

**APPROVED / CLOSED.** Phase 0 is complete for documentation purposes: D-01–D-19 are recorded (approved, deferred, or blocked) with owners, dates, evidence, and scope consequences. Named individuals for role owners are still awaiting assignment. **Phase 1 was authorized on 2026-11-21 (MD-01) and is in progress.**

### 7.3 Entry criteria

- `DESIGN.md` version 1.0 is available (it supersedes `DESIGN_SYSTEM.md` v1.3, removed 2026-11-14).
- This roadmap is available for review.
- Both `AGENTS.md` files and the master specification have been read.
- The current implementation baseline has been inspected.

### 7.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P0-01 | Review the design authority | Recorded approval or requested changes | SUPERSEDED: `DESIGN.md` v1.0 approved 2026-11-14; prior D-01 approval of `DESIGN_SYSTEM.md` v1.3 is historical |
| P0-02 | Approve the design direction | Recorded decision with rejected alternatives | SUPERSEDED: Evergreen Glass approved 2026-11-14 (D-02); prior Premium Dark approval is historical |
| P0-03 | Confirm colour and typography authority | Recorded decision: fixed CAMAI palette, dynamic colour disabled, type-scale authority | APPROVED 2026-11-10 (D-01–D-03) |
| P0-04 | Approve the icon implementation strategy | Recorded decision on Material Symbols Outlined drawables vs alternatives; no dependency added in Phase 0 | APPROVED 2026-11-10 (D-04) |
| P0-05 | Record the approved font strategy | D-03 approved 2026-11-10: platform default for the initial English-only release; a bundled Latin font only in a future scoped task. No Persian font. | APPROVED |
| P0-06 | Confirm language scope | Confirmed 2026-11-10: English-only LTR; no Persian/RTL parity, language selector, or RTL QA owner. | APPROVED |
| P0-07 | Confirm the navigation decision | D-05 approved 2026-11-10: keep Navigation Compose 2.10.2; Navigation 3 only through a separate approved migration | APPROVED |
| P0-08 | Confirm backend capability constraints | Accepted 2026-11-10: capability register accepted; “no fabricated UI” rule recorded with blocked/deferred scope consequences | COMPLETE |
| P0-09 | Decide testing and visual-QA tooling | D-06/D-07 approved 2026-11-10: AGP test suites primary with Roborazzi fallback; Coil 3 with privacy rules; no dependency added yet | APPROVED |
| P0-10 | Decide ownership and review model | Role-based design/Android/reviewer/approver assignments recorded 2026-11-10; named individuals awaiting assignment | COMPLETE |
| P0-11 | Record the approval decision | Approval record in Section 24 of this roadmap | COMPLETE |
| P0-12 | Track all D-01–D-19 decisions | Decision register updated with owner, date, status, evidence, and scope consequence | COMPLETE |

### 7.5 Open decisions requiring approval

These decisions are carried from the retired design system's decision record and
the current project state. D-01–D-04 were approved in their historical form;
D-01 and D-02 are superseded on visual direction by the 2026-11-14 approval of
`DESIGN.md` v1.0.

| ID | Question | Current proposal | Needed from | Impact if unresolved |
|---|---|---|---|---|
| D-01 | Is `DESIGN.md` the approved design authority? | Yes. Owner approved `DESIGN.md` v1.0 on 2026-11-14, replacing `DESIGN_SYSTEM.md` v1.3. | Product owner | **APPROVED 2026-11-14** |
| D-02 | Is Evergreen Glass the approved direction? | Yes: Evergreen Glass primary, Light retained, Dynamic Color prohibited. Supersedes the earlier Premium Dark/amber direction. | Product owner | **APPROVED 2026-11-14** |
| D-03 | Latin/English font strategy | Platform default for the initial English-only release; a bundled Latin font only in a future scoped task. No Persian font. | Product owner | **APPROVED 2026-11-10**; typography stability without a new font dependency |
| D-04 | Material Symbols route: per-icon drawables, variable font, or `material-icons-extended`? | Per-icon Material Symbols Outlined vector drawables; no icon font or new dependency | Product owner | **APPROVED 2026-11-10** |
| D-05 | Is Navigation 3 migration approved? | No; keep Navigation Compose 2.10.2 | Architecture + human partner | **APPROVED 2026-11-10** |
| D-06 | What screenshot-testing framework is approved? | AGP screenshot test suites primary; Roborazzi fallback | Engineering + QA | **APPROVED 2026-11-10** (choice only; wiring later) |
| D-07 | Is an image-loading library approved? | Coil 3, subject to Kotlin/Compose compatibility check and privacy rules before adding | Engineering + performance | **APPROVED 2026-11-10** (choice only; no dependency added) |
| D-08 | Is offline/guest mode in scope for the first UI release? | Not before backend sync exists | Product + backend | **DEFERRED 2026-11-10** |
| D-09 | Photo Library list/delete contract? | Defer the screen until list and delete acts exist | Backend + product | **BLOCKED 2026-11-10** |
| D-10 | Skill catalog exposure? | Progress-only until a catalog act exists | Backend + product | **BLOCKED 2026-11-10** |
| D-11 | Reviewer decision acts? | Defer reviewer flows on Android | Backend + product | **DEFERRED 2026-11-10** |
| D-12 | AI conversation acts? | Read-only critique; hide follow-up until acts exist | Backend + product | **BLOCKED 2026-11-10** |
| D-13 | Account export act? | Disable “Export data” with an explanation | Backend + product | **BLOCKED 2026-11-10** |
| D-14 | Score scale and pass threshold? | Show backend 0–100 `score` as a percentage plus `passed`; no client threshold or invented denominator | Product | **APPROVED 2026-11-10** (contract gap recorded) |
| D-15 | Tablet two-pane rollout order? | Learning first, then Photo Library after D-09 | Product | **APPROVED 2026-11-10** |
| D-16 | In-app reduced-motion override? | System setting only; no in-app toggle | Product + accessibility | **APPROVED 2026-11-10** |
| D-17 | Original-capture local retention? | No automatic originals; explicit save only; practice media allowed | Product + security | **APPROVED 2026-11-10** |
| D-18 | Auth session and token-storage approach? | Keystore-backed encrypted storage, single-flight refresh, redaction, backup exclusion | Security + engineering | **APPROVED 2026-11-10** |
| D-19 | Feature-module timing? | Add feature modules only with real requirements and contracts | Architecture | **APPROVED 2026-11-10** |

### 7.6 Acceptance criteria

- All D-01 through D-19 have a recorded decision, an owner, and a date, or are
  explicitly deferred with a reason.
- The design authority is accepted or returned with specific changes.
- Evergreen Glass and the fixed CAMAI palette are approved or rejected.
- The icon and font routes are decided, including licensing and dependency
  implications.
- Navigation Compose 2.10.2 is explicitly retained, or a separate migration is
  approved.
- The backend capability register is accepted as a gating mechanism.
- No implementation phase has started.

### 7.7 Testing requirements

- Documentation review only.
- No build, test, or runtime verification required for Phase 0.
- If a decision changes a code-facing assumption, record the exact verification
  needed in the phase that implements it.

### 7.8 Visual QA requirements

- None at Phase 0.
- The reference-image policy and the rejected-pattern list are reviewed and
  accepted so later visual QA has a baseline.

### 7.9 Backend dependencies

- No backend changes.
- Accept the capability register in Section 5.3 as the source of truth for
  gating.
- Any disagreement with a verified act status must be resolved before a
  dependent screen is scheduled.

### 7.10 Exit gate

Phase 0 is **APPROVED** only when the approval record in Section 24 is complete.
Phase 1 is **AUTHORIZED and IN PROGRESS**; P1-06 remains deferred pending MD-09.

---

## 8. Phase 1 — Design Foundation

### 8.1 Objective

Complete the token and theme foundation so every component and screen can be
built from a single, consistent styling API. This phase changes
`:core:designsystem` theme files only, unless a specific approved task expands
scope.

### 8.2 Status

**IN PROGRESS.** P1-01–P1-05 and P1-07–P1-17 complete; P1-06 deferred pending MD-09. Existing semantic tokens are still
partial, as verified in Section 3.3.

### 8.3 Entry criteria

- Phase 0 approved.
- `DESIGN.md` sections for color, typography, spacing, shape, glass, motion, and
  implementation accepted.
- The exact token inventory and current values have been re-verified.
- The font and icon decisions from Phase 0 are recorded.

### 8.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P1-01 | Define the token architecture | Documented primitive → semantic → component layers in `:core:designsystem`; no feature-level tokens | DONE 2026-11-21 |
| P1-02 | Complete the dark semantic colour scheme | All M3 roles used by the UI, surface-container roles, inverse roles, outline, scrim, and status roles defined | DONE 2026-11-21 |
| P1-03 | Complete the light semantic colour scheme | Equivalent complete light scheme, including accessible sage/lime text tokens | DONE 2026-11-21 |
| P1-04 | Add extended status colours | `CamaiExtendedColors` for success, warning, and information, with `on*` and container roles | DONE 2026-11-21 |
| P1-05 | Complete the typography scale | All 15 M3 roles plus `caption` and `overline`; line heights and tracking per `DESIGN.md` §4.3, with serif restricted to ≥ 22sp | DONE 2026-11-21 |
| P1-06 | Implement the approved font strategy | Bundle Playfair Display and Inter per `DESIGN.md` §4.1 in a separate approved task; keep the platform fallback until then. | DEFERRED — needs MD-09 approval |
| P1-07 | Complete the spacing scale | Add 20/40/80; keep the 4dp base and 8dp rhythm | DONE 2026-11-21 |
| P1-08 | Audit and document the shape scale | Confirm 4/8/12/16/20/24/28/32/full; document the component-to-shape mapping | DONE 2026-11-21 |
| P1-09 | Add elevation tokens | `none`, `raised`, `floating`, and `modal` tokens | DONE 2026-11-22 |
| P1-10 | Add motion tokens | Duration and easing tokens for fast, standard, medium, slow, and reduced-motion fallback | DONE 2026-11-22 |
| P1-11 | Add icon-size tokens and icon-map scaffolding | Inline, compact, default, camera-secondary, feature, and empty-state sizes; no icon dependency added | DONE 2026-11-22 |
| P1-12 | Implement the theme architecture | `CamaiTheme` with light/dark schemes and composition locals for extended colours, elevation, and motion | DONE 2026-11-22 |
| P1-13 | Prepare English LTR readiness | Start/end layout conventions and string resources; no RTL mirroring, bidi embedding, localization infrastructure, or Persian typography | DONE 2026-11-22 |
| P1-14 | Verify system bars and edge-to-edge | Scaffold inset consumption, status/navigation bar appearance, and no double padding | DONE 2026-11-22 |
| P1-15 | Build preview infrastructure | Light, dark, and 200% font previews for tokens and future components | DONE 2026-11-22 |
| P1-16 | Run a token-consistency audit | No hardcoded colours, spacing, type sizes, radii, or durations in feature code; measured contrast recorded | DONE 2026-11-22 |
| P1-17 | Add glass tokens and fallback | `CamaiGlass` fill/border/blur tokens and the API 26–30 solid fallback per `DESIGN.md` §6.4 | DONE 2026-11-22 |

### 8.5 Detailed requirements

#### 8.5.1 Colour

- Define every M3 role that the app uses in both schemes. Do not rely on
  Material baseline fallbacks for brand or semantic roles.
- Use the values in `DESIGN.md` Sections 3.3 and 3.4.
- Include `surfaceContainerLowest` through `surfaceContainerHighest`,
  `inverseSurface`, `inverseOnSurface`, `surfaceTint`, `outline`,
  `outlineVariant`, and `scrim`.
- Light-mode sage/lime text must use the accessible `#3F5B3A` and `#2F5233`
  roles, not the bright dark-mode accents.
- Dark-mode secondary and tertiary text must use the semantic `Sage300`
  `#A3B79C` and `Eucalyptus300` `#8FB8A4` roles, not the darker primitives.
- Add success, warning, and information through `CamaiExtendedColors`, not
  ad-hoc screen colours.
- Use glass only as `DESIGN.md` §6.4 permits; provide the API 26–30 solid
  fallback.
- Do not sample colours from photographs.
- Do not enable dynamic colour.

#### 8.5.2 Typography

- Complete the full scale from `DESIGN.md` Section 4.3.
- Use `sp` for all text sizes and line heights.
- Use the approved English type scale; do not add Persian/Arabic script rules.
- Use tabular figures for numeric/EXIF content where the font supports them.
- Use serif only at 22sp and above; never for body, labels, controls, metadata,
  or numeric data.
- Keep the platform fallback until Playfair Display and Inter are bundled in a
  separate scoped task; do not add font assets as a side effect.

#### 8.5.3 Spacing, shape, and elevation

- Keep the 4dp base grid and 8dp rhythm.
- Add `Space12` and `Space64` only if approved.
- Confirm the shape scale and nested-corner rule.
- Prefer tonal elevation over shadows; keep content-surface elevation at or
  below 3dp.

#### 8.5.4 Motion

- Define token names and values; do not implement screen motion in this phase.
- Provide a reduced-motion fallback value.
- Do not add decorative looping animation.

#### 8.5.5 Theme and direction

- Keep `CamaiTheme` API stable and non-breaking where practical.
- Ensure every token is reachable through `MaterialTheme` or a documented CAMAI
  composition local.
- Keep `supportsRtl` as declared; it is a platform compatibility flag, not an
  RTL implementation. Do not add RTL mirroring or RTL QA.
- Verify start/end alignment and LTR-isolated numerics; auto-mirrored icons and
  RTL behavior are not required.

### 8.6 Acceptance criteria

1. All required dark and light colour roles are defined; no accidental Material
   baseline fallback remains for a role the UI uses.
2. All 15 M3 type roles plus the agreed extensions are defined.
3. `Space12` and `Space64` are either implemented or explicitly deferred.
4. Shape, elevation, motion, and icon-size tokens exist or are explicitly
   deferred with a reason.
5. A token gallery preview renders in light, dark, and 200% font scale.
6. Measured contrast ratios are recorded for changed tokens.
7. No feature module uses a primitive colour, raw type size, raw radius, or
   raw duration.
8. English LTR layout checks pass for the token gallery.
9. `./gradlew :core:designsystem:assembleDebug` and relevant tests pass.
10. No new dependency is added without Phase 0 approval.

### 8.7 Testing requirements

- Unit tests for token mapping where logic exists.
- Compose previews for light, dark, and 200% font scale.
- Contrast fixtures for changed colour pairs.
- Lint and build for `:core:designsystem`.
- If screenshot testing is approved, add token-gallery baselines; otherwise
  record manual screenshots as evidence.

### 8.8 Visual QA requirements

- Capture light and dark token-gallery screenshots.
- Capture a 200% font-scale screenshot.
- Capture English LTR token-gallery screenshots.
- Verify that lime is not used for body text and that status colours are not
  used decoratively.
- Record any token deviation and its approval.

### 8.9 Backend dependencies

None. Phase 1 is a client-only design-foundation phase.

### 8.10 Exit gate

Phase 1 is complete only when the acceptance criteria pass, the evidence is
attached, and the human partner approves. Phase 2 may then start.

---

## 9. Phase 2 — Reusable Component Library

### 9.1 Objective

Build the shared component vocabulary that every screen composes from. The
component library lives in `:core:designsystem` only when a component has two or
more consumers or a clear semantic reason to be shared.

### 9.2 Status

**IN PROGRESS (2026-11-22).** `P2-01` buttons, `P2-02` inputs, `P2-03` cards, `P2-04` selection controls, `P2-05` navigation, `P2-06` dialogs/sheets, `P2-07` banners/snackbars, `P2-08` progress indicators, `P2-09` state views, `P2-10` image containers, `P2-11` the interaction/accessibility matrix, and `P2-12` the preview/semantics harness are implemented; `CamaiScreen`
and the remaining component families are still pending. P1-06 remains deferred
(MD-09).

### 9.3 Entry criteria

- Phase 1 approved.
- Token API stable enough for component implementation.
- Component inventory and API shapes reviewed.
- Accessibility and interaction-state requirements accepted.

### 9.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P2-01 | Button family | Primary, secondary, text, destructive, icon, and loading variants; sizes; leading/trailing slots | DONE 2026-11-22 |
| P2-02 | Input fields | Text field, search field, password field, multiline field; label, helper, error, focus, disabled | DONE 2026-11-22 |
| P2-03 | Cards | Standard, feature, media, and selectable card variants with correct role and click semantics | DONE 2026-11-22 |
| P2-04 | Chips, tabs, segmented control | Filter/assist chips, tabs with indicator, 2–4 option segmented control | DONE 2026-11-22 |
| P2-05 | Navigation components | Bottom navigation, navigation rail, top app bar, large-title bar, contextual selection bar | DONE 2026-11-22 |
| P2-06 | Dialogs and bottom sheets | Confirmation dialog, destructive confirmation, filter/share/quick-note sheet | DONE 2026-11-22 |
| P2-07 | Snackbar and inline banners | Snackbar, info/warning/error banners, offline banner | DONE 2026-11-22 |
| P2-08 | Progress indicators | Linear, circular, score ring, determinate/indeterminate progress, skeleton | DONE 2026-11-22 |
| P2-09 | State views | Loading, empty, error, offline, permission, and pending states | DONE 2026-11-22 |
| P2-10 | Image containers | Photo tile, gallery tile, image placeholder, full-screen viewer shell, EXIF chip row | DONE 2026-11-22 |
| P2-11 | Interaction and accessibility matrix | Default, pressed, focused, selected, disabled, loading, error, success states | DONE 2026-11-22 |
| P2-12 | Component preview and test harness | Light/dark/font-scale previews; semantics tests; screenshot baselines if approved | NOT STARTED |

### 9.4.1 Interaction and accessibility matrix (P2-11)

Verified 2026-11-22 on `CAMAI_Perf` in dark and light themes. Focus was driven
with hardware `TAB` traversal; focus rings are 2dp `primary` (WCAG 2.4.7).

| Component | Pressed | Focused | Selected | Disabled | Loading | Error | Success |
|---|---|---|---|---|---|---|---|
| `CamaiButton` (all styles) | M3 ripple | 2dp pill ring | — | disabled fill/label | 20dp indicator, width held | — | — |
| `CamaiIconButton` | M3 ripple | 2dp circle ring | — | dimmed icon | — | — | — |
| `CamaiTextField` / password / search | caret + ripple | 1.5dp `primary` border | — | dimmed text, low container | — | `error` border + message | — |
| `CamaiCard` / `CamaiSelectableCard` | 0.98 scale | 2dp `primary` border | checkbox semantics + 2dp border | disabled alpha | — | — | — |
| `CamaiChip` | ripple on 48dp target | 2dp pill ring | `primaryContainer` + semibold | dimmed | — | — | — |
| `CamaiSegmentedControl` | ripple per segment | 2dp segment ring | `primaryContainer` + semibold | dimmed | — | — | — |
| `CamaiTabRow` | ripple per tab | 2dp rounded ring | `primary` label + 2dp underline | dimmed | — | — | — |
| `CamaiBottomBar` / `CamaiNavigationRail` | ripple per item | 2dp rounded ring | `primary` icon/label | dimmed | — | — | — |
| `CamaiPhotoTile` / `CamaiGalleryTile` | ripple | 2dp tile ring | lime check + 2dp border | — | — | — | — |
| `CamaiBanner` / `CamaiSnackbar` | action ripple | — | — | — | — | `error` container | `success` container |
| `CamaiLinearProgress` / `CamaiCircularProgress` | — | — | — | — | determinate/indeterminate | — | — |
| `CamaiEmptyState` / `CamaiErrorState` / `CamaiOfflineState` / `CamaiPermissionState` | action ripple | action ring | — | action disabled | — | `error` icon | — |
| `CamaiPendingState` | — | — | — | — | — | warning badge | info badge |

Touch targets: chips and segmented controls keep a 48dp interactive bound while
drawing 36dp/40dp visuals; icon buttons are 48dp. Error and success are conveyed
by icon plus text, never colour alone.

### 9.5 Detailed requirements

#### 9.5.1 Shared component contract

Every component must:

- Accept `modifier: Modifier = Modifier` as the last optional parameter and apply
  it at the root.
- Receive values and emit events; no ViewModel or repository access.
- Use tokens only; no hardcoded colours, spacing, radii, type sizes, or
  durations.
- Provide the required interaction states.
- Expose a role, label, and state where interactive.
- Meet a 48×48dp touch target.
- Provide light, dark, and font-scaled previews.
- Keep component-specific tokens private to the component file.

#### 9.5.2 Buttons

- One primary button per screen or viewport.
- Primary container uses `primary`; destructive uses `error`.
- Loading preserves label and width; do not collapse to a spinner alone.
- No two filled buttons side by side in a primary flow.
- Use verb-phrase labels.

#### 9.5.3 Inputs

- Labels are always visible; no placeholder-only fields.
- Validate on blur and submit, not every keystroke.
- Error text includes an icon and message; never colour alone.
- Password fields support visibility toggle and correct autofill hints.
- IME padding is applied only where needed.

#### 9.5.4 Cards and lists

- A navigating card is a `Card(onClick = …)`, not a clickable wrapper.
- Do not nest a clickable button inside a clickable card without resolving
  semantics.
- Card media uses the nested-radius rule.
- Lists use stable keys and `contentType`; no sorting/filtering inside item
  blocks.

#### 9.5.5 Navigation components

- Bottom navigation: five destinations maximum, always-visible labels, camera
  action centred, 80dp height plus inset.
- Rail: labels visible; camera action at the top.
- Top app bar: one navigation icon, at most three actions, overflow for the
  rest.
- Contextual selection bar: count as title; select-all and delete actions.

#### 9.5.6 Dialogs and sheets

- One decision per dialog.
- Destructive confirmation names the object and consequence.
- A sheet is for a focused secondary task; a multi-step flow becomes a screen.
- Never stack a sheet on a sheet.

#### 9.5.7 State views

- Loading: skeleton matching the real layout; no spinner-only blank screen.
- Empty: explains why and offers one next action.
- Error: specific cause and retry; no internal error codes.
- Offline: explains what still works and what is disabled.
- Permission: explains why it is needed and the consequence of denial.
- Pending: shows the expected next step.

### 9.6 Acceptance criteria

1. Every component in Section 9.4 exists in the agreed module and is used by at
   least one preview or test.
2. Every interactive component meets 48×48dp and exposes role, label, and state.
3. Every component has default, pressed, focused, disabled, and relevant
   selected/error/loading states.
4. No component hardcodes a colour, radius, spacing, type size, or duration.
5. Light, dark, and 200% font previews exist.
6. Compose UI semantics tests pass for the component contracts.
7. Screenshot baselines exist if the approved tooling is available.
8. A component gallery is screenshot-reviewed in light, dark, and English LTR.
9. No feature-specific component is promoted prematurely.
10. `./gradlew :core:designsystem:assembleDebug`, `./gradlew test`, and
    `./gradlew lintDebug` pass.

### 9.7 Testing requirements

- Compose UI tests with semantics matchers.
- State tests for enabled, loading, selected, error, and disabled variants.
- Touch-target and content-description assertions.
- Screenshot tests only if the tooling is approved in Phase 0.
- Lint and build for `:core:designsystem`.

### 9.8 Visual QA requirements

- Component gallery screenshots in light, dark, and 200% font scale.
- English LTR screenshots for directional components; no RTL variant is required.
- Focused/pressed/disabled state captures where feasible.
- Compare against `DESIGN.md` component specifications, not against unrelated
  reference apps.

### 9.9 Backend dependencies

None. Components are pure UI and design-system work.

### 9.10 Exit gate

Phase 2 is complete only after component APIs, states, accessibility, previews,
and tests are reviewed and approved. Phase 3 may then start.

---

## 10. Phase 3 — Application Shell and Navigation

### 10.1 Objective

Build the navigable application shell and the information architecture that
every screen lives inside. Preserve Navigation Compose 2.10.2 unless a separate,
approved migration is made.

### 10.2 Status

**IMPLEMENTATION COMPLETE 2026-11-22; gate approval pending.** P3-01–P3-11
are done. The shell has a five-tab bottom bar, an adaptive rail, top-bar
patterns, deep-link validation, restoration, and contextual routes. Product
screens remain architectural placeholders until Phase 4–6. Photo Lab nesting
under Learning and auth session restore wait for their owning phases.

### 10.3 Entry criteria

- Phase 2 approved.
- Navigation decision D-05 recorded: keep Navigation Compose 2.10.2.
- Destination model and target information architecture approved.
- Auth-aware navigation behavior agreed, or explicitly deferred.

### 10.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P3-01 | Application scaffold | Shell with top bar, content, optional bottom bar/rail, snackbar host, and correct inset handling | DONE 2026-11-22 |
| P3-02 | Destination model and route registry | Single source of truth for routes; IDs/primitives only; not-found handling | DONE 2026-11-22 |
| P3-03 | Bottom navigation | Five destinations: Home, Learning, Smart Camera (centre), Practice, Profile | DONE 2026-11-22 |
| P3-04 | Adaptive rail | Medium/expanded rail with the camera action at the top; state preserved when switching | DONE 2026-11-22 |
| P3-05 | Top app bar patterns | Standard, large-title, over-photography, and contextual-selection variants | DONE 2026-11-22 |
| P3-06 | Back navigation and predictive back | Consistent toolbar/system back; selection-clear behavior; unsaved-work confirmation; predictive back if approved | DONE 2026-11-22 |
| P3-07 | Route arguments and deep-link validation | Typed IDs/primitives; unknown IDs rejected; safe fallback destination | DONE 2026-11-22 |
| P3-08 | State restoration | Selected tab, scroll state, and ViewModel state survive configuration changes | DONE 2026-11-22 |
| P3-09 | Authentication-aware navigation | Auth outside the shell; session restore; no partial authenticated state; no fake session | DONE 2026-11-22 (shell isolation; session restore deferred to Phase 5) |
| P3-10 | Contextual routes | Photo Lab, AI Teacher, and Photo Library routes; Photo Library remains backend-gated | DONE 2026-11-22 |
| P3-11 | Navigation tests | Route uniqueness, start destination, back behavior, restoration, deep-link rejection | DONE 2026-11-22 |

### 10.5 Detailed requirements

#### 10.5.1 Shell

- Use a single `Scaffold` with correct `PaddingValues` consumption.
- Do not double-apply system-bar or navigation-bar insets.
- Place the bottom navigation in the shell; do not repeat it per screen.
- Keep screen content able to scroll behind translucent/functional scrims only
  where the design explicitly requires it.
- Provide a snackbar host at the shell level.

#### 10.5.2 Navigation structure

- Keep the existing route identities where practical: `auth`, `home`,
  `smart_camera`, `learning`, `practice`, `photo_lab`, `ai_teacher`, `profile`.
- Add `photo_library` as a contextual ninth route only when the screen is
  approved and the backend gate is satisfied.
- `home` remains the start destination for the current scaffold; the final
  authenticated start behavior is decided in Phase 3 and depends on auth.
- Bottom navigation destinations: Home, Learning, Smart Camera, Practice,
  Profile.
- Photo Lab is nested under Learning; AI Teacher is contextual; Photo Library
  is contextual from Profile and the camera gallery.
- Do not add a sixth bottom-navigation tab.

#### 10.5.3 Back behavior

- Returning from a tab restores that tab’s prior state.
- Back from a lesson returns to the catalog with its scroll position.
- Back from the camera restores the prior destination.
- Back from Photo Library returns to its entry point; an active selection is
  cleared first.
- Unsaved notes/submissions prompt Keep editing, Discard, and Save (if saving
  exists).
- A capture in progress is not discarded silently.
- Deep links are validated; never crash on an unknown route.

#### 10.5.4 State preservation

- `rememberSaveable` for small UI state.
- Per-destination lazy-list state.
- ViewModels survive configuration changes; do not refetch solely because of
  rotation.
- Process-death restoration shows skeletons and refetches; do not present stale
  partial data as current.

### 10.6 Acceptance criteria

1. All five bottom-navigation destinations are reachable and labelled.
2. The camera action is centred and does not create a sixth tab.
3. The navigation rail replaces the bottom bar on medium/expanded widths.
4. Back behavior matches Section 10.5.3.
5. Selected-tab and scroll state survive configuration changes.
6. Route arguments are IDs/primitives only.
7. Unknown deep links fail safely.
8. Auth-aware navigation does not show a fake authenticated state.
9. Navigation tests pass.
10. No Navigation 3 dependency, code, or mixed stack is introduced.

### 10.7 Testing requirements

- Unit tests for route uniqueness, start destination, and argument validation.
- Compose UI tests for bottom navigation and rail selection.
- Back-navigation tests, including selection mode and unsaved work.
- State-restoration tests.
- Deep-link rejection tests.
- Instrumentation tests on `CAMAI_Pixel` for shell behavior if required.

### 10.8 Visual QA requirements

- Compact, medium, and expanded shell screenshots.
- Light/dark screenshots.
- English LTR screenshots for navigation order and camera centering.
- 200% font-scale screenshots for navigation labels.
- Compare hierarchy and spacing against the reference-led design system, not
  copied navigation chrome.

### 10.9 Backend dependencies

- Static shell: none.
- Auth-aware navigation: depends on the authentication contract and secure
  session handling. Until those exist, the shell must not pretend a session
  exists.
- Photo Library route: backend-blocked until list/delete acts exist.

### 10.10 Exit gate

Phase 3 is complete only when navigation, state restoration, back behavior,
accessibility, and visual QA pass and are approved. Phase 4 and the permitted
parallel work may then start.

---

## 11. Phase 4 — Core Application Screens

### 11.1 Objective

Deliver the first complete, honest application screens against verified
contracts. A screen is not complete if its data is fabricated, its missing
capabilities are hidden, or its loading/empty/error/offline states are absent.

### 11.2 Status

**IN PROGRESS.** P4-01 Authentication (auth UI, session gate, secure token storage) and P4-02 Home dashboard (greeting, continue-learning, camera prompt, skills, lessons, notes) are implemented; P4-03–P4-08 remain placeholders.

### 11.3 Entry criteria

- Phase 3 approved.
- Per-screen backend contract verified and recorded.
- DTOs, mappers, and repository interfaces planned at the correct boundaries.
- Screen-level state model and navigation arguments agreed.

### 11.4 Tasks and deliverables

| ID | Screen | Readiness | Deliverable | Status |
|---|---|---|---|---|
| P4-01 | Authentication | UNBLOCKED | Welcome/sign-in, sign-up, forgot-password, reset-password, session recovery, validation, inline errors, Keystore-backed token storage | DONE 2026-11-23 |
| P4-02 | Home / Dashboard | PARTIALLY UNBLOCKED | Greeting, continue-learning card, camera prompt, skill progress, recommended lesson, recent note; honest empty/offline states | DONE 2026-11-25 |
| P4-03 | Learning catalog | PARTIALLY UNBLOCKED | Modules, lesson cards, filters, progress summary, locked lessons, search | NOT STARTED |
| P4-04 | Lesson detail | PARTIALLY UNBLOCKED | Hero, reading column, interactive block, prediction, challenge link, practice card, notes entry, footer | NOT STARTED |
| P4-05 | Photo Library | BACKEND-BLOCKED | Adaptive grid, search, filters, selection, delete; do not build until list/delete acts exist | BLOCKED |
| P4-06 | Photo detail | BACKEND-BLOCKED | Full preview, EXIF, context, review entry, notes, status, delete | BLOCKED |
| P4-07 | Profile | PARTIALLY UNBLOCKED | Header, skill summary, stats, achievements, data actions, sign out | NOT STARTED |
| P4-08 | Cross-screen states | PARTIALLY UNBLOCKED | Loading, empty, error, offline, permission, pending states and refresh behavior | NOT STARTED |

### 11.5 Screen requirements

#### 11.5.1 Authentication

- Target layout and copy per `DESIGN.md` Section 12.1 and master specification
  Section 2.2.
- One primary action: Continue or Sign in.
- Inline field errors; form-level banner for network/auth failure.
- Password visibility toggle with a descriptive label.
- Do not show social login unless the backend supports it.
- Do not prefill or log credentials.
- Sessions: restoring, expired, and offline states must be designed.
- Secure token storage is a hard dependency; no plain preferences and no logs.
- Backend acts exist for register/login/forgot/reset/refresh/logout; email
  verification and abuse controls are not complete. Record the gap.

#### 11.5.2 Home dashboard

- Answer three questions: what to continue, what to shoot, how I am progressing.
- The continue-learning card is the only lime-emphasised element.
- Use the local time and display name when available; otherwise “Welcome back”.
- If there is no history, show “Start your first lesson”, not an empty progress
  ring.
- Do not rebuild the old wall of destination cards; navigation owns destinations.
- Cache-friendly refresh: keep content visible and show an inline refresh
  indicator.
- Lesson progress read/resume is incomplete. Until it exists, show an honest
  empty/limited state; do not fabricate progress.

#### 11.5.3 Learning catalog

- Large title, search, filter; resume card when real progress exists.
- Chips: All, In progress, Completed, Saved.
- Modules in curriculum order, not alphabetical.
- Locked lessons remain readable with a prerequisite explanation.
- Search matches title and skill, not unpublished body text.
- Empty state must not invent a catalog.

#### 11.5.4 Lesson detail

- Hero image, title, skill, duration, progress.
- 640dp maximum reading measure; `bodyLarge`; diagrams 12dp.
- Interactive block, prediction, challenge, practice, notes, footer.
- One primary action per viewport; sticky footer may hold Continue.
- Progress reflects resume position, not only scroll position.
- Video does not autoplay with sound; captions and pause are required.
- Deterministic challenge results are separate from AI commentary.
- Resume is backend-blocked until a read/resume contract exists.

#### 11.5.5 Photo Library and Photo detail

- Do not build a fabricated library from client-only data.
- The screen stays **BLOCKED** until a list act exists. Delete stays disabled or
  hidden until a delete act exists.
- If a reduced read-only variant is approved, it must not imply delete, review,
  skill tags, or EXIF that the backend did not return.
- Media is private: signed URLs only; never log signed URLs or storage keys.

#### 11.5.6 Profile

- Header: avatar, display name, role.
- One headline skill ring; remaining skills as rows.
- Stats: lessons completed, challenges, practice submissions, only from real
  data.
- Achievements: icon + label + date; locked achievements visible but muted; no
  fake streak or engagement metric.
- Actions: Photo Library (gated), Settings, Export data (gated), Sign out.
- Account deletion is discoverable and confirmed.

### 11.6 Acceptance criteria

1. Every unblocked screen handles loading, empty, content, error, and offline
   states.
2. No screen displays fabricated progress, EXIF, review status, skill tag, or
   library item.
3. Navigation arguments are IDs/primitives only.
4. Each screen is split into a route composable and a stateless screen
   composable.
5. Each screen has previews for content, empty, and error states.
6. The Auth screen does not store or log credentials insecurely.
7. The Home screen does not regress into a destination-card wall.
8. Photo Library and Photo detail are either omitted, or explicitly
   backend-gated with honest disabled actions.
9. ViewModel tests cover state mapping and error mapping.
10. Compose UI tests cover primary interactions and semantics.
11. 200% font and dark/light screenshots are captured.
12. Build, unit tests, lint, and relevant instrumentation tests pass.

### 11.7 Testing requirements

- Unit tests for ViewModels, mappers, and validation.
- Compose UI tests for forms, primary actions, and error states.
- Navigation tests for screen entry/exit and arguments.
- Contract tests for auth/content/profile DTOs against verified fixtures.
- Accessibility checks for forms, errors, focus order, and labels.
- 200% font checks.
- Instrumentation tests on `CAMAI_Pixel` for auth and navigation-critical flows.

### 11.8 Visual QA requirements

- Capture compact phone screenshots in light and dark.
- Capture English LTR screenshots for each screen.
- Capture 200% font-scale screenshots for forms, cards, and navigation.
- Compare against the relevant reference patterns and record adopted/adapted/
  rejected findings.
- Verify one dominant element and one primary action per screen.
- Record any visual deviation and approval.

### 11.9 Backend dependencies

| Screen | Dependency | Status |
|---|---|---|
| Authentication | Register/login/refresh/logout, token storage, session recovery, error contract | Partial |
| Home | Lesson progress read/resume, recent activity, recommendations | Partial/blocked |
| Learning catalog | Content list, module/lesson reads, version semantics | Partial |
| Lesson detail | Lesson read, progress read/resume, lab/challenge links | Partial/blocked |
| Photo Library | List and delete acts | Missing |
| Photo detail | List/detail read, signed media URL, delete | Missing/partial |
| Profile | User read, skill progress, achievements, settings | Partial |
| Export/delete | Export act; deleteMe exists with gaps | Missing/partial |

### 11.10 Exit gate

Phase 4 is complete only for approved, unblocked screens. Blocked screens remain
listed as **BLOCKED** and are not counted as delivered. Phase 6 and 7 may start
only for the approved scope.

---

## 12. Phase 5 — Photography Experience

### 12.1 Objective

Deliver the real camera experience behind `:core:camera`, with point-of-use
permission, a stable preview, accurate controls, and honest guidance states.

### 12.2 Status

**NOT STARTED.** Only `CameraMode` exists; CameraX is not wired and no `CAMERA`
permission is declared.

### 12.3 Entry criteria

- Phase 2 and Phase 3 approved.
- CameraX wiring approved as a scoped task.
- Permission policy and privacy review accepted.
- Device/emulator test plan agreed (`CAMAI_Pixel` plus at least one physical
  device if available).
- Guidance analysis approach decided: local, unavailable, or explicitly
  deferred. Do not fake guidance.

### 12.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P5-01 | CameraX boundary and dependency wiring | Camera provider/lifecycle boundary behind `:core:camera`; no CameraX types in feature UI | NOT STARTED |
| P5-02 | Camera permission | Point-of-use rationale, denial path, Open settings, usable app without camera | NOT STARTED |
| P5-03 | Camera preview screen | Full-bleed preview, top scrim, control cluster, honest initialising/error states | NOT STARTED |
| P5-04 | Focus and exposure | Tap-to-focus, focus indicator, exposure controls with accessible values | NOT STARTED |
| P5-05 | Grid overlays | Optional thirds/horizon guidance; never decorative | NOT STARTED |
| P5-06 | Zoom | Pinch and accessible zoom control; clamped to device capability | NOT STARTED |
| P5-07 | Flash | Off/auto/on with clear labels; announce state without colour alone | NOT STARTED |
| P5-08 | Timer | Off/3s/10s with countdown announcement and cancel | NOT STARTED |
| P5-09 | Aspect ratio | Supported ratios only; no unsupported control | NOT STARTED |
| P5-10 | Capture controls | 72dp shutter, gallery entry (disabled until D-09), switch camera; haptics; no second filled capture action | NOT STARTED |
| P5-11 | Camera settings | Grid default, guidance on/off only if guidance exists, original-capture retention (D-17 pending), lens preference only where supported and a contract exists; no setting without behavior | NOT STARTED |
| P5-12 | Gallery access | Open the CAMAI Photo Library; backend-gated | BLOCKED (backend) |
| P5-13 | Camera states and privacy | Initialising, active, guidance unavailable, capture, error, offline; no continuous upload | NOT STARTED |

### 12.5 Detailed requirements

- Bind use cases to a lifecycle owner and unbind on disposal.
- Use CameraX, not Camera2 directly; isolate any required Camera2 interop.
- Close image proxies promptly; keep analysis off the main thread.
- Handle rotation, mirroring, aspect ratio, and target rotation explicitly.
- Never leak the camera provider or executor.
- The preview is the only element allowed to reach the true screen edges behind
  the camera cutout.
- Controls sit above the navigation-bar inset with at least 16dp clearance and
  never inside gesture zones.
- At 200% font scale, text-bearing controls move to a tray rather than growing
  over the preview.
- The shutter is never mirrored; grid, reticle, and preview are not mirrored.
- The gallery entry is omitted or explicitly disabled with an explanation until
  D-09 resolves the Photo Library list/delete contract. It must not open a
  fabricated library.
- Do not add a coloured vignette, light leak, decorative grain, or glow.
- No continuous upload and no silent capture/recording.
- If guidance analysis is unavailable, show “No guidance available” and keep the
  shutter and basic controls working.

### 12.6 Acceptance criteria

1. Camera preview renders correctly on the supported test devices.
2. `CAMERA` permission is requested at the point of use, with rationale and
   graceful denial.
3. Capture produces the expected image and orientation.
4. The app remains usable when permission is denied.
5. Focus, exposure, zoom, flash, timer, grid, and aspect ratio work or are
   explicitly disabled as unsupported.
6. No CameraX type leaks into feature UI.
7. No provider/executor leak; lifecycle disposal is verified.
8. No continuous upload or background recording exists.
9. Guidance is either real and explainable or absent; it is never fabricated.
10. Instrumented preview/capture tests pass on `CAMAI_Pixel`.
11. 200% font checks pass for controls.
12. Visual QA confirms one dominant shutter and no decorative chrome.

### 12.7 Testing requirements

- Instrumented preview and capture tests on `CAMAI_Pixel`.
- Permission grant/denial tests.
- Rotation and aspect-ratio tests.
- Lifecycle disposal/leak checks.
- Low-light and error-path checks where the device supports them.
- Accessibility checks for icon-only controls and exposure values.
- Performance check for preview smoothness; do not optimize from debug builds.

### 12.8 Visual QA requirements

- Capture camera screenshots in portrait and landscape.
- Capture permission rationale and denial screens.
- Capture guidance-available and guidance-unavailable states.
- Capture 200% font-scale control layouts.
- Compare against the camera references only for layout honesty; do not copy
  neon/glow or glass chrome.

### 12.9 Backend dependencies

| Capability | Status | Effect |
|---|---|---|
| Preview/capture | No backend required | Can ship after scoped CameraX work |
| Smart Camera guidance | No verified live analysis pipeline | Guidance is absent or explicitly unavailable |
| Gallery/Photo Library | Backend list/delete missing | Gallery control disabled or opens a gated screen |
| Media upload | `file.requestUpload/completeUpload/getSignedUrl` exist | Upload UI is Phase 6, not preview/capture |

### 12.10 Exit gate

Phase 5 is complete only for preview/capture and the verified controls. Smart
Camera guidance and gallery access remain blocked or deferred if their
dependencies are unresolved. Phase 6 may start for the approved scope.

---

## 13. Phase 6 — Learning and Practice

### 13.1 Objective

Deliver the learn-and-practice loop: step-by-step lessons, progress, educational
media, practice submission, challenges, practice history, and photo comparison.

### 13.2 Status

**NOT STARTED.** No lesson, practice, or progress UI exists.

### 13.3 Entry criteria

- Phase 3 and the approved parts of Phase 4 complete.
- Phase 5 complete for in-app capture; the import path may proceed without it.
- Content, lab, practice, and media contracts verified.
- Lesson progress read/resume either available or explicitly deferred.
- Upload and error contracts verified, including `MEDIA_UPLOAD_FAILED`.
- Deterministic scoring boundary confirmed.

### 13.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P6-01 | Step-by-step lesson renderer | Block renderer for explanation, example, demo, prediction, challenge, practice, reflection | NOT STARTED |
| P6-02 | Lesson progress and resume | Start/update/complete UI, resume position, completed-block display | BLOCKED (no read/resume act) |
| P6-03 | Educational media | Images, diagrams, optional video with captions, pause, and no autoplay sound | NOT STARTED |
| P6-04 | Practice submission | Brief, constraints, capture/import, EXIF, note, submit, upload progress, retry | PARTIALLY UNBLOCKED |
| P6-05 | Challenges and deterministic results | Challenge state tracker, prediction, deterministic score, explanation | PARTIALLY UNBLOCKED |
| P6-06 | Practice history | Submitted, pending, scored, needs-retry, completed states; honest pending | BACKEND-BLOCKED (history/list gaps) |
| P6-07 | Photo comparison | Before/after and reference comparison with accessible divider alternative | PARTIALLY UNBLOCKED |
| P6-08 | Error and offline behavior | `MEDIA_UPLOAD_FAILED` distinct retry; draft preservation; no fake sync | NOT STARTED |

### 13.5 Detailed requirements

- The lesson renderer is content-driven and must not hardcode lesson content.
- Prediction requires a choice before reveal; feedback explains why.
- Progress reflects resume position, not only scroll position.
- Viewing a lesson is not mastery; completion and mastery are separate states.
- Practice constraints are a short bulleted list, not a paragraph.
- Capture and import are both valid where the specification allows.
- Show the required evidence count before capture.
- State the privacy destination before upload.
- `MEDIA_UPLOAD_FAILED` is a distinct stable error with its own retry path.
- Upload progress is per-file, cancellable, and does not block the whole screen.
- Drafts are preserved on failure; offline submission is not claimed unless the
  contract exists.
- Do not show a score before the backend returns one; “Pending review” is valid.
- Deterministic Photo Lab scoring is separate from AI commentary.

### 13.6 Acceptance criteria

1. A lesson can be navigated block by block and resumed when the resume contract
   exists.
2. Prediction and challenge states are explicit and accessible.
3. Practice submission validates locally, uploads with per-file progress, and
   preserves drafts on failure.
4. `MEDIA_UPLOAD_FAILED` is mapped distinctly.
5. No score, EXIF, or review status is fabricated.
6. Photo comparison has an accessible non-drag alternative.
7. Loading, empty, content, error, pending, offline, and needs-retry states are
   designed.
8. Lesson/practice tests cover state transitions and error mapping.
9. Contract tests verify content, progress, lab, practice, and media DTOs.
10. Long-text and diagram layouts are checked in English LTR.
11. Build, tests, lint, and instrumentation pass.

### 13.7 Testing requirements

- Unit tests for lesson state, prediction, challenge, and progress mapping.
- Deterministic scoring tests with fixed inputs and expected outputs.
- Contract tests with recorded fixtures verified from `back/`.
- Upload retry and `MEDIA_UPLOAD_FAILED` tests.
- Compose UI tests for lesson blocks, practice form, and error states.
- 200% font checks for lesson and practice layouts.
- Instrumentation tests for capture/import and upload where feasible.

### 13.8 Visual QA requirements

- Lesson, practice, challenge, and comparison screenshots in light/dark.
- English LTR screenshots for diagrams and long-form content.
- 200% font screenshots for long lesson text and forms.
- Compare with reference image rhythm but keep CAMAI’s own identity.
- Verify that the photograph leads and the chrome recedes.

### 13.9 Backend dependencies

| Capability | Verified status | Effect |
|---|---|---|
| Lesson content | Partial | Render content that exists; verify version semantics |
| Lesson progress read/resume | Missing | Resume cannot be honest; show current-block writes only if safe |
| Lab attempts/results | Partial | Challenge and deterministic result UI possible after contract verification |
| Practice assignment | Partial | Brief and constraints UI possible |
| Practice submission | Partial | Submission UI possible; validate retry/error contracts |
| Photo history | Missing/incomplete | Practice history and library-gated views deferred |
| Sync/offline | Partial with known bugs | Do not claim offline submission or sync |

### 13.10 Exit gate

Phase 6 is complete only for approved, unblocked lesson and practice flows.
Resume and history remain **BLOCKED** until their contracts exist. Phase 7 may
start only for read-only critique that has a verified contract.

---

## 14. Phase 7 — AI Photo Intelligence

### 14.1 Objective

Present evidence-based AI critique and coaching without fabricating results,
confidence, or capabilities. AI commentary never overrides deterministic numeric
correctness.

### 14.2 Status

**NOT STARTED.** No AI UI exists. Backend `aiReview.gets/getForAssignment/retry`
acts exist; conversation acts do not.

### 14.3 Entry criteria

- Phase 6 submission UI complete or the critique entry point has a verified
  contract.
- AI review DTO and response schema verified from backend source.
- Truthfulness rules accepted: no invented EXIF, no invented confidence, no
  fabricated category findings.
- Media signed-URL and privacy handling verified.
- AI conversation explicitly deferred unless acts exist.

### 14.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P7-01 | AI Teacher entry and read-only critique | Entry from a submission; header, context, summary | PARTIALLY UNBLOCKED |
| P7-02 | Critique summary and categories | Composition, exposure, focus, depth of field, motion, lighting, colour | PARTIALLY UNBLOCKED |
| P7-03 | Composition analysis cards | Evidence-based findings with severity and recommendation | PARTIALLY UNBLOCKED |
| P7-04 | Lighting analysis cards | Evidence-based findings; no invented measurements | PARTIALLY UNBLOCKED |
| P7-05 | Focus analysis cards | Evidence-based findings; no invented EXIF | PARTIALLY UNBLOCKED |
| P7-06 | Feedback cards and improvement suggestions | Finding card anatomy, strengths first, one actionable next step | PARTIALLY UNBLOCKED |
| P7-07 | Evidence viewer | Tappable crop/diagram viewer with text alternative | PARTIALLY UNBLOCKED |
| P7-08 | AI conversation interface | Message list and composer | BLOCKED (no conversation acts) |
| P7-09 | States and trust | Pending, content, empty result, error, unavailable; no follow-up state | NOT STARTED |

### 14.5 Detailed requirements

- Separate measured facts from model commentary when both exist.
- Show “Based on this photo” context; do not imply broader knowledge.
- If a category has no finding, say “No specific issue found”.
- Do not show a confidence percentage unless the backend contract defines it.
- Do not use AI to decide a deterministic numeric score.
- Empty critique is not success; show an honest retry state.
- The critique is read-only; no follow-up thread, composer, or answer is shown.
- Links are validated internal routes; no arbitrary URLs.
- No avatar illustration for the AI; a small glyph is sufficient.
- Streaming indicators have a static reduced-motion fallback.
- Failed loads preserve the last content and show inline retry.
- Media remains private; never log signed URLs or storage keys.

### 14.6 Acceptance criteria

1. Read-only critique renders only fields the backend actually returned.
2. No fabricated confidence, EXIF, category, or “Great photo!” result exists.
3. Deterministic scores and AI commentary are visually and semantically
   separated.
4. Pending, empty-result, error, and unavailable states exist.
5. Evidence images have text alternatives.
6. AI conversation, follow-up messaging, and the composer are absent (D-12).
7. Contract tests verify the critique DTO and truthfulness mapping.
8. 200% font and TalkBack checks pass for finding cards.
9. Build, tests, and lint pass.

### 14.7 Testing requirements

- Contract tests for critique response fixtures.
- Unit tests for truthfulness mapping and missing-field behavior.
- Compose UI tests for finding cards, evidence viewer, and error states.
- Accessibility tests for long findings and evidence alternatives.
- Font-scale checks.
- No mock-provider result is presented as a real review in tests or demos
  without an explicit label.

### 14.8 Visual QA requirements

- Critique screenshots in light/dark.
- English LTR screenshots for finding cards.
- 200% font screenshots for long findings.
- Compare with reference card rhythm but avoid neon/glow/glass.
- Verify that evidence and the photograph lead; chrome recedes.

### 14.9 Backend dependencies

| Capability | Verified status | Effect |
|---|---|---|
| AI review read | `aiReview.gets/getForAssignment/retry` exist; DTO not verified for Android | Read-only critique can be planned after contract tests |
| AI conversation | Missing | Composer hidden or disabled |
| Reviewer decisions | Missing | Reviewer flows stay off Android |
| Media signed URLs | `file.getSignedUrl/getReviewMediaUrl` exist | Verify privacy and expiry before use |
| AI mock fallback | Risk documented in backend status | Do not present mock output as real product behavior |

### 14.10 Exit gate

Phase 7 is complete only for the read-only critique scope with verified
contracts. Conversation and reviewer flows remain **BLOCKED** and are not
counted as delivered.

---

## 15. Phase 8 — Profile and Personalization

### 15.1 Objective

Deliver identity, learning statistics, achievements, progress, personal notes,
settings, preferences, and account management. Do not invent engagement metrics
or expose settings without behavior.

### 15.2 Status

**NOT STARTED.** The profile route is a placeholder.

### 15.3 Entry criteria

- Phase 3 and the approved Profile shell from Phase 4 complete.
- User, skill, achievement, note, and settings contracts verified.
- Export/delete capability verified.
- Privacy and data-handling review complete for account actions.

### 15.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P8-01 | Profile header | Avatar/initials, display name, role, account context | NOT STARTED |
| P8-02 | Learning statistics | Lessons completed, challenges, practice submissions, real values only | PARTIALLY UNBLOCKED |
| P8-03 | Achievements | Icon + label + date; locked/unlocked states; no fake streak | PARTIALLY UNBLOCKED |
| P8-04 | Progress and mastery | One headline skill ring; compact skill rows; mastery labels | PARTIALLY UNBLOCKED |
| P8-05 | Personal notes | Note list, filters, editor, attachment target, offline honesty | UI-READY after UI work |
| P8-06 | Settings | Account/about; camera/learning/a11y/data rows only when their behavior and decisions exist; gated rows omitted or disabled | PARTIALLY UNBLOCKED |
| P8-07 | Preferences | English display-only; guidance/grid only if camera behavior exists; reduced-motion override only if D-16 is approved; no downloads (D-08 deferred) | PARTIALLY UNBLOCKED |
| P8-08 | Account management | Sign out, delete account, export data | PARTIALLY UNBLOCKED / export BLOCKED |
| P8-09 | Photo Library entry | Contextual entry from Profile; screen backend-gated | BLOCKED |

### 15.5 Detailed requirements

- One headline skill ring; remaining skills use rows.
- Achievements use icon + label + date; locked achievements are visible but
  muted.
- Do not show a fake streak or invented engagement metric.
- Export and account deletion are easy to find, not buried.
- Settings rows use 16dp horizontal and 12dp vertical padding; 1dp dividers.
- Destructive rows use `error` text and confirmation.
- Do not add a setting without a behavior behind it. Gate or omit downloads
  (D-08), reminders (no delivery), original-capture retention (D-17), lens
  preference (no contract), reduced-motion override (D-16), export (D-13), and a
  language selector (out of scope).
- Reduce motion follows the system setting; an in-app override is optional and
  must not contradict the system.
- Note attachment target is always visible; a note without context is an error.
- Note search matches body and target title; sorting is visible.
- Offline notes are readable/editable only if persistence exists; otherwise
  explain the limitation.
- Account export is disabled with an explanation until an export act exists.
- `user.deleteMe` exists but deletion data-handling gaps remain; the UI must
  state the consequence and confirm.

### 15.6 Acceptance criteria

1. Profile renders only real user, skill, achievement, and statistics data.
2. No fake streak, engagement metric, or invented achievement exists.
3. Notes support create/edit/delete/read against the implemented CRUD contract.
4. Settings groups and rows match the design system; no dead setting exists.
5. Destructive actions are confirmed; export is disabled with an explanation if
   the act is missing.
6. Photo Library entry is present only when the screen is approved and the
   backend gate is satisfied.
7. 200% font and TalkBack checks pass for profile, notes, and settings.
8. Tests cover state mapping, validation, and destructive confirmation.
9. Build, tests, and lint pass.

### 15.7 Testing requirements

- Unit tests for profile, statistics, achievement, note, and settings state.
- Contract tests for user, skill, achievement, note, and settings DTOs.
- Compose UI tests for settings rows, note editor, and confirmation dialogs.
- Accessibility tests for toggles, rows, and destructive actions.
- 200% font checks.
- Account delete/export tests only against verified contracts.

### 15.8 Visual QA requirements

- Profile, notes, and settings screenshots in light/dark.
- English LTR screenshots for settings rows and chevrons.
- 200% font screenshots for long labels and rows.
- Compare data-card hierarchy with references; keep CAMAI restraint.

### 15.9 Backend dependencies

| Capability | Verified status | Effect |
|---|---|---|
| Profile read/update | `user.getMe/updateMe/updateSettings` exist | Profile/settings UI can be planned |
| Skills | `skillProgress.get/gets/getOverview/getHistory` exist; no catalog | Progress ring/rows possible; catalog filters not |
| Achievements | `userAchievement.gets`; no seed | Show only real achievements; empty state otherwise |
| Notes | CRUD implemented | Notes UI unblocked |
| Export | Missing | Disable export with explanation |
| Delete account | `user.deleteMe` exists; data-handling gaps | Confirm with honest consequence copy |
| Photo Library | Missing list/delete | Entry disabled or gated |

### 15.10 Exit gate

Phase 8 is complete only for the unblocked profile, notes, settings, and account
scope. Export and Photo Library remain **BLOCKED**. Phase 9 may then audit the
included scope.

---

## 16. Phase 9 — Quality Assurance and Release Readiness

### 16.1 Objective

Verify that the implemented UI is visually consistent, accessible, English
LTR-safe, adaptive, performant, stable, and regression-tested. This is a release
gate, not a polish afterthought.

### 16.2 Status

**NOT STARTED.** No release-readiness audit has been performed.

### 16.3 Entry criteria

- All included implementation phases are approved.
- Known blocked features are documented and excluded from the release scope.
- Test devices and emulator (`CAMAI_Pixel`) are available.
- The release scope and version are frozen for the audit.

### 16.4 Tasks and deliverables

| ID | Task | Deliverable | Status |
|---|---|---|---|
| P9-01 | Visual consistency audit | Screen-by-screen review against `DESIGN.md` and the design quality checklist | NOT STARTED |
| P9-02 | Screenshot-based visual QA | Required screenshot matrix and recorded pass/fail per screen | NOT STARTED |
| P9-03 | Accessibility audit | TalkBack flows, contrast, touch targets, semantics, font scale, reduced motion | NOT STARTED |
| P9-04 | English LTR layout audit | English LTR layouts, start/end conventions, numeric display, and camera preview orientation | NOT STARTED |
| P9-05 | Screen-size and adaptive audit | Compact, medium, expanded; foldable/posture behavior where available | NOT STARTED |
| P9-06 | Performance and Compose stability | Recomposition, list keys, image decoding, no main-thread I/O, jank checks | NOT STARTED |
| P9-07 | Navigation and state-restoration audit | Back behavior, deep links, process death, tab state, unsaved work | NOT STARTED |
| P9-08 | Camera permission and lifecycle audit | Grant/denial, rotation, disposal, no leaks | NOT STARTED |
| P9-09 | Image loading and memory audit | Correct sizing/decoding, cache behavior, no bitmap leaks | NOT STARTED |
| P9-10 | Regression suite | Unit, UI, instrumentation, contract, and screenshot regression results | NOT STARTED |
| P9-11 | Release-readiness report | Evidence, blockers, accepted risks, and sign-off | NOT STARTED |

### 16.5 Required release gates

| Gate | Requirement |
|---|---|
| Build | `./gradlew :app:assembleDebug` passes |
| Unit tests | `./gradlew test` or `./gradlew testDebugUnitTest` passes |
| Lint | `./gradlew lintDebug` has zero errors; new warnings triaged |
| Instrumentation | Relevant `./gradlew :app:connectedDebugAndroidTest` passes on `CAMAI_Pixel` |
| Accessibility | No blocking issues; TalkBack completes primary flows |
| Contrast | Measured ratios meet WCAG AA; recorded |
| Font scale | 200% on every implemented screen without clipping/overlap |
| LTR | Every implemented screen checked in English LTR; no RTL requirement |
| Navigation | Back, deep links, and restoration verified |
| Camera | Permission, preview, capture, and lifecycle verified |
| Visual QA | Required screenshot matrix captured and reviewed |
| Backend honesty | No fabricated data or capability in the release scope |
| Scope | No unrelated changes; blocked features excluded or disabled |

### 16.6 Acceptance criteria

1. Every implemented screen passes the design quality checklist in
   `DESIGN.md` Section 16.
2. No blocking accessibility issue remains.
3. Contrast ratios are recorded and pass for all text and meaningful icons.
4. English LTR layout is verified for every implemented screen; no RTL variant is required.
5. Compact, medium, and expanded layouts are verified where supported.
6. No jank or main-thread I/O regression is accepted without a documented
   decision.
7. Navigation and state restoration pass.
8. Camera permission and lifecycle pass.
9. Image loading and memory behavior are measured, not assumed.
10. Regression tests pass.
11. Blocked features are disabled or excluded with honest messaging.
12. A release-readiness report is signed off.

### 16.7 Testing requirements

- Full unit suite.
- Compose UI tests for primary flows.
- Instrumentation tests on `CAMAI_Pixel`.
- Screenshot tests if the approved tooling exists; otherwise manual matrix.
- Contract tests for all implemented backend boundaries.
- Accessibility scanner and TalkBack.
- Performance trace or macrobenchmark where the tooling exists; do not treat
  debug builds as release evidence.
- R8/ProGuard review only in a separately approved hardening task; do not change
  minification as a side effect of QA.

### 16.8 Visual QA requirements

Capture and retain:

| Dimension | Required states |
|---|---|
| Theme | Light, dark |
| Direction | English LTR only |
| Font scale | 100%, 200% |
| Window | Compact phone, medium tablet/foldable, expanded |
| Motion | Normal, reduced motion |
| Data | Loading, empty, content, error, offline, pending, permission |
| Camera | Rationale, denied, initialising, active, guidance unavailable, capture, error |
| Media | Photo tile, full-screen viewer, missing-image placeholder |

For each screen, record:

- Reference pattern used.
- Adopted, adapted, and rejected elements.
- Visual defects found and fixed.
- Remaining deviations and approval.

### 16.9 Backend dependencies

- Contract tests require the verified backend acts and fixtures.
- Blocked capabilities remain excluded from the release scope.
- Do not mark a blocked feature as QA-complete.

### 16.10 Exit gate

Phase 9 is complete only when the release-readiness report is approved. Release
signing, minification, baseline profiles, and CI are separate hardening tasks
unless explicitly included.

---

## 17. Cross-Phase Testing Strategy

### 17.1 Test layers

| Layer | Scope | Tooling |
|---|---|---|
| Unit | ViewModels, use cases, mappers, validation, token mapping | JUnit 4, MockK, `kotlinx-coroutines-test` |
| Compose UI | Stateless screens and components, semantics, state rendering | Compose UI test, existing `ui-test-junit4` |
| Contract | DTO parsing, error mapping, Lesan envelope once implemented | JUnit + fixtures verified from `back/` |
| Instrumented | Navigation, DI, camera, permission, upload | `androidTest`, `CAMAI_Pixel` |
| Screenshot | Visual regression across theme/direction/font/state | Framework to be approved in Phase 0 |
| Accessibility | TalkBack, scanner, semantics, touch targets, contrast | Manual + accessibility scanner |
| Performance | Recomposition, jank, startup, memory | Profiler/macrobenchmark in a scoped task |

### 17.2 Current test assets

| Test | Purpose |
|---|---|
| `CamaiDestinationTest` | Route uniqueness, count, start route |
| `HomeViewModelTest` | Connectivity state mapping |
| `AppResultTest` | Result success/failure/map behavior |
| `NetworkFoundationTest` | Retrofit base URL and MockWebServer request |
| `PlaceholderScreenTest` | Placeholder screen instrumentation |

These are scaffold-level tests. They do not substitute for screen, component,
contract, accessibility, or camera tests.

### 17.3 Determinism rules

- No real network in unit tests.
- No sleeps or real clock dependence.
- No shared mutable state.
- Use fakes over mocks where practical.
- Use controlled dispatchers.
- Contract fixtures must be recorded from verified backend behavior.
- Documented tests must not depend on the order of execution.

### 17.4 Test commands

Run from `mobile/android/`:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

If the JDK 25 Gradle daemon crashes in the C2 JIT compiler, re-run with
`--no-daemon` and run tasks separately. This is an environment issue, not a
project defect (`mobile/android/AGENTS.md`).

### 17.5 New test dependencies

Do not add a test dependency without:

- A named gap it solves.
- A version-catalog entry.
- Approval recorded in Phase 0 or the phase plan.
- A check that existing tools cannot solve the problem.

---

## 18. Visual QA Protocol

### 18.1 Purpose

Visual QA verifies that the implementation matches the CAMAI design authority
and remains consistent across themes, directions, font scales, window classes,
and states.

### 18.2 Per-screen procedure

1. Re-read the screen specification in `DESIGN.md` Section 12.
2. Inspect the relevant reference images in the external reference collection.
3. Capture the required screenshot matrix.
4. Compare hierarchy, spacing, typography, colour usage, and states.
5. Record adopted, adapted, and rejected reference patterns.
6. List defects with severity and owner.
7. Fix blocking defects and re-capture.
8. Attach the final screenshots and findings to the phase report.

### 18.3 Screenshot matrix

At minimum:

- Light and dark.
- English LTR only; no RTL screenshot is required.
- 100% and 200% font scale.
- Compact and expanded widths.
- Loading, empty, content, error, and offline.
- Permission and pending states where applicable.
- Reduced-motion variant where motion is part of the screen.

### 18.4 Visual red flags

Reject and fix:

- Purple/blue neon gradients, glow, or decorative aura.
- Glass cards or translucent navigation.
- Amber used for body text or large fills.
- Grey-on-grey low-contrast text.
- More than one dominant element or primary action.
- Six equal destination cards on Home.
- Fabricated metrics, sample photos, or invented achievements.
- Over-rounded photographs or pill-shaped image containers.
- Emoji as structural icons.
- Misaligned or double-applied insets.
- Text clipped at 200% font scale.
- Mirrored photographs, shutter, or camera preview in any mode.

### 18.5 Evidence retention

- Store screenshots in the phase’s review attachment location, not in source
  unless the project adopts a screenshot-baseline directory.
- Name screenshots by screen, state, theme, direction, font scale, and window
  class.
- Do not commit large binary screenshots without an approved location and
  policy.

---

## 19. Open Decisions Register

| ID | Decision | Proposal | Owner | Status |
|---|---|---|---|---|
| D-01 | Design authority approval | Accept `DESIGN.md` v1.0 (2026-11-14), superseding `DESIGN_SYSTEM.md` v1.3 (historical approval 2026-11-10) | Product owner | **Approved 2026-11-14** |
| D-02 | Design direction | Accept Evergreen Glass; Light retained; Dynamic Color prohibited; supersedes Premium Dark/amber | Product owner | **Approved 2026-11-14** |
| D-03 | Latin/English font strategy | Platform default for the initial English-only release; a bundled Latin font only in a future scoped task. No Persian font. | Product owner | **Approved 2026-11-10** |
| D-04 | Icon route | Per-icon Material Symbols Outlined vector drawables; no icon font or new dependency | Product owner | **Approved 2026-11-10** |
| D-05 | Navigation system | Keep Navigation Compose 2.10.2 | Architecture | **Approved 2026-11-10** |
| D-06 | Screenshot testing | AGP test suites primary; Roborazzi fallback | Engineering + QA | **Approved 2026-11-10** (choice only) |
| D-07 | Image-loading library | Coil 3, pending compatibility check and privacy rules | Engineering + performance | **Approved 2026-11-10** (choice only) |
| D-08 | Offline/guest mode | Defer until sync contract | Product + backend | **Deferred 2026-11-10** |
| D-09 | Photo Library contract | Defer screen until list/delete acts exist | Backend + product | **Blocked 2026-11-10** |
| D-10 | Skill catalog | Progress-only until catalog acts exist | Backend + product | **Blocked 2026-11-10** |
| D-11 | Reviewer decisions | Defer on Android | Backend + product | **Deferred 2026-11-10** |
| D-12 | AI conversation | Read-only critique; defer follow-up | Backend + product | **Blocked 2026-11-10** |
| D-13 | Account export | Disable until act exists | Backend + product | **Blocked 2026-11-10** |
| D-14 | Score scale/pass threshold | Backend 0–100 `score` + `passed`; no client threshold or invented denominator | Product | **Approved 2026-11-10** (contract gap recorded) |
| D-15 | Tablet rollout order | Learning first, then Photo Library after D-09 | Product | **Approved 2026-11-10** |
| D-16 | Reduced-motion override | System setting only; no in-app toggle | Product + accessibility | **Approved 2026-11-10** |
| D-17 | Original-capture retention | No automatic originals; explicit save only | Product + security | **Approved 2026-11-10** |
| D-18 | Auth token storage | Keystore-backed encrypted storage; single-flight; redaction | Security + engineering | **Approved 2026-11-10** |
| D-19 | Feature-module timing | Add only with real contracts | Architecture | **Approved 2026-11-10** |

All D-01–D-19 decisions are recorded (approved, deferred, or blocked) as of 2026-11-10. Named individuals for role owners are awaiting assignment. **Phase 0 is approved/closed; no later phase is authorized and Phase 1 is NOT STARTED.** The approval record is Section 24.

---

## 20. Risk Register

| ID | Risk | Likelihood | Impact | Mitigation | Owner |
|---|---|---|---|---|---|
| R-01 | Design system not approved | Medium | High | Phase 0 explicit approval; no Phase 1 work before it | Design lead |
| R-02 | Backend capability gaps block screens | High | High | Capability register; honest gating; no fabricated UI | Product + backend |
| R-03 | Auth/session/token storage incomplete | High | High | Treat auth as a gated phase; Keystore-backed storage; no fake session | Android + security |
| R-04 | Lesson progress read/resume missing | High | High | Keep resume blocked; show honest current state | Backend + product |
| R-05 | Photo Library list/delete missing | High | High | Keep Photo Library blocked; disable camera gallery entry | Backend + product |
| R-06 | AI conversation/reviewer acts missing | High | Medium | Read-only critique only; hide follow-up | Backend + product |
| R-07 | CameraX not wired; permission complexity | High | High | Scoped CameraX task; permission tests; no fake guidance | Android |
| R-08 | Guidance analysis unavailable | High | Medium | Show “No guidance available”; ship camera without suggestions | Product + Android |
| R-09 | Icon/font assets missing | Medium | Medium | Decide route in Phase 0; per-icon drawables; platform fallback | Design + engineering |
| R-10 | Visual regressions without screenshot tests | Medium | Medium | Approve screenshot tooling; manual matrix until then | QA + engineering |
| R-11 | Brand typography deferred by the platform-default font | Medium | Low | Record the D-03 outcome; scope a Latin font task only if brand differentiation is required | Design + Android |
| R-12 | AI mock fallback presents fake reviews | Medium | High | Verify backend configuration; label mock/demo data; no fake confidence | Backend + product |
| R-13 | Backend contract drift | High | High | Contract tests with recorded fixtures; re-verify acts per phase | Backend + Android |
| R-14 | Navigation 3 pressure causes churn | Medium | Medium | Keep Nav2; migration only through approved task | Architecture |
| R-15 | Phase skipping causes quality debt | Medium | High | Enforce phase gates and approval record | Human partner |
| R-16 | Compose performance/image-memory regressions | Medium | Medium | Profile release builds; stable keys; sized images; no premature optimization | Android |
| R-17 | Privacy leak through media URLs/logs | Medium | High | Signed URLs only; redact logs; privacy review | Security |
| R-18 | Build environment JDK 25 daemon crash | Medium | Low | Use `--no-daemon`; run tasks separately | Engineering |
| R-19 | Dependency/baseline drift during UI work | Medium | Medium | No baseline changes as side effects; separate approval | Engineering |
| R-20 | Home/shell becomes a dumping ground | Medium | Medium | Enforce module boundaries and route ownership | Architecture |

---

## 21. Progress Tracking

### 21.1 Phase status

| Phase | Status | Delivered | Evidence | Blockers | Approval |
|---|---|---|---|---|---|
| Roadmap authoring | **COMPLETED** | This document | Source inspection and document review | None | Pending review |
| Phase 0 — Design approval | **APPROVED / CLOSED** | D-01–D-19 recorded; P0-07–P0-12 complete | Decision register and approval record | None (P0-10 named individuals awaiting assignment) | Approved 2026-11-10 |
| Phase 1 — Design foundation | **IN PROGRESS** | Evergreen tokens migrated; P1-06 deferred | `Primitive.kt`, `ColorScheme.kt`, `StatusColors.kt`, `Type.kt`, `Spacing.kt`, `Shape.kt`, `Elevation.kt`, `Motion.kt`, `IconSize.kt`, `Glass.kt`, `CamaiTheme.kt` | P1-06 (MD-09) | Authorized 2026-11-21 |
| Phase 2 — Components | **IN PROGRESS** | `P2-01` buttons; `P2-02` inputs; `CamaiScreen` | `CamaiButton.kt`, `CamaiTextField.kt`, `CamaiCard.kt`, `CamaiSelection.kt`, `CamaiNavigation.kt`, `CamaiDialog.kt`, `CamaiBottomSheet.kt`, `CamaiBanner.kt`, `CamaiScreen.kt` | P1-06 deferred; remaining tasks | Authorized in-session 2026-11-22 |
| Phase 3 — Shell/navigation | **NOT STARTED** | Scaffold with 8 routes | `CamaiDestination.kt`, `CamaiNavHost.kt` | Phase 2 | Not approved |
| Phase 4 — Core screens | **NOT STARTED** | Partial Home; placeholders | `HomeScreen.kt`, `PlaceholderScreen.kt` | Phase 3 + backend | Not approved |
| Phase 5 — Photography | **NOT STARTED** | `CameraMode` only | `CameraMode.kt` | Phase 2/3 + CameraX task | Not approved |
| Phase 6 — Learning/practice | **NOT STARTED** | None | None | Phase 3/4/5 + backend | Not approved |
| Phase 7 — AI intelligence | **NOT STARTED** | None | None | Phase 6 + AI contract | Not approved |
| Phase 8 — Profile/personalization | **NOT STARTED** | None | None | Phase 4 + backend | Not approved |
| Phase 9 — QA/release | **NOT STARTED** | None | None | Included phases complete | Not approved |

### 21.2 Task status rule

- The progress table is updated only with verifiable evidence.
- A task with partial implementation remains **IN PROGRESS** or **NOT STARTED**,
  never **COMPLETED**.
- A blocked task records the exact missing dependency and the act or decision
  needed.
- The phase owner is responsible for updating status at phase close, with
  evidence links.

### 21.3 Definition of done for the roadmap

This roadmap is done as a document when:

- All required sections exist.
- Phase ordering and dependencies are coherent.
- Technical statements match the repository.
- The design authority and backend capability registers are accurate.
- No implementation is falsely marked complete.
- Only the requested document was created.

It does not imply that any UI phase is complete.

---

## 22. Change History

| Version | Date | Change |
|---|---|---|
| 1.5 | 2026-11-14 | Visual authority replaced: `DESIGN.md` v1.0 (Evergreen Glass) approved as the sole Android design authority; `DESIGN_SYSTEM.md` v1.3 removed. Updated authority, direction, reference policy, palette/typography requirements, glass token work, decisions, and approval records. Phase 1 remains unauthorized. |
| 1.4 | 2026-11-10 | Phase 0 finalization: recorded D-01–D-19, completion of P0-07–P0-12, and the Phase 0 gate decision. |
| 1.3 | 2026-11-10 | D-01 approval addendum: recorded the product owner's 2026-11-10 approval of `DESIGN_SYSTEM.md` v1.3 as the official Android design authority while preserving the original v1.2 approval. Phase 0 remains incomplete; no phase is authorized. |
| 1.0 | 2026-11-09 | Initial UI implementation roadmap: purpose, architecture baseline, design authority, reference policy, phases 0–9, dependencies, acceptance criteria, testing, visual QA, backend register, open decisions, risk register, progress tracking, and approval record. |
| 1.2 | 2026-11-10 | Phase 0 decision recording: D-01, D-02, D-03, and D-04 recorded as approved by the product owner on 2026-11-10. Phase 0 remains incomplete; no phase is authorized. |
| 1.1 | 2026-11-10 | Phase B P0 correction: recorded D-03 as approved for an English-only LTR initial release; removed active Persian/RTL/Vazirmatn tasks and RTL gates; aligned the Design System version to 1.3; updated D-08–D-13 statuses and R-11; aligned gallery, AI follow-up, and settings language with D-09/D-12; removed machine-specific reference paths. |

### 22.1 Change rules

- Add a row for every material revision.
- Record the phase or section affected.
- Do not rewrite history; correct errors with a new dated row.
- Keep the document version and date aligned with the latest change.

---

## 23. Final Verification Checklist

Before this roadmap is approved for execution:

- [x] Both `AGENTS.md` files were read.
- [x] `DESIGN.md` was read completely; it supersedes the removed `DESIGN_SYSTEM.md` v1.3.
- [x] The Android project structure was inspected.
- [x] The current navigation implementation was inspected.
- [x] Existing tokens, theme, components, and screens were inspected.
- [x] The reference images were reviewed.
- [x] Relevant installed skills were identified and read where applicable.
- [x] Implemented and planned functionality are distinguished.
- [x] Backend limitations are documented.
- [x] Phase ordering and dependencies are coherent.
- [x] No phase is marked complete without evidence.
- [x] Acceptance criteria are actionable.
- [x] Design authority approved (D-01, 2026-11-10; v1.2 approved, v1.3 addendum approved 2026-11-10).
- [x] D-03 English-only/LTR font strategy recorded (approved 2026-11-10).
- [x] D-01, D-02, and D-04 approved (2026-11-10).
- [x] Phase 0 decisions recorded (D-05–D-19 approved/blocked/deferred; 2026-11-10).
- [x] Phase 1 authorized 2026-11-21 (MD-01); implementation in progress.
- [x] Source/configuration untouched by this documentation task (verified in
      the final report).

---

## 24. Approval Record

| Approval | Required approval | Decision | Date | Approver | Notes |
|---|---|---|---|---|---|
| Roadmap document | Human partner | Pending | — | — | Review this file |
| Design authority (`DESIGN.md` v1.0) | Product owner | Approved | 2026-11-14 | Product owner | D-01; replaces `DESIGN_SYSTEM.md` v1.3, removed the same date |
| Evergreen Glass direction | Product owner | Approved | 2026-11-14 | Product owner | D-02; Light retained; Dynamic Color prohibited; supersedes Premium Dark/amber |
| D-03 English-only/LTR font strategy | Product owner | Approved | 2026-11-10 | Product owner | Platform default; no Persian font; no RTL implementation |
| D-04 Material Symbols Outlined drawables | Product owner | Approved | 2026-11-10 | Product owner | Per-icon vector drawables; no icon font or new dependency |
| Phase 0 gate | Human partner | Approved | 2026-11-10 | Human partner (explicit session authorization) | D-01–D-19 recorded; P0-10 named individuals awaiting assignment |
| Phase 1 start | Human partner | 2026-11-21 | — | — | Phase 1 authorized in-session (MD-01) |
| Phase 2 start | Human partner | Pending | — | — | Only after Phase 1 approval |
| Phase 3 start | Human partner | Pending | — | — | Only after Phase 2 approval |
| Phase 4 start | Human partner | Pending | — | — | Only after Phase 3 approval |
| Phase 5 start | Human partner | Pending | — | — | Only after Phase 2/3 approval |
| Phase 6 start | Human partner | Pending | — | — | Only after Phase 3/4/5 approval |
| Phase 7 start | Human partner | Pending | — | — | Only after Phase 6 approval |
| Phase 8 start | Human partner | Pending | — | — | Only after Phase 4 approval |
| Phase 9 start | Human partner | Pending | — | — | Only after included phases complete |

**Current decision:** Phase 0 is approved/closed (2026-11-10). Phase 1 is authorized (2026-11-21) and in progress; P1-06 awaits MD-09. No later phase is approved.

---

## 24.1 Change History

| Version | Date | Change |
|---|---|---|
| 1.4 | 2026-11-10 | Phase 0 finalized: D-05–D-19 recorded, P0-07–P0-12 complete, status set to PHASE 0 APPROVED / CLOSED; Phase 1 not started |
| 1.3 | 2026-11-10 | Design authority v1.3 addendum |
| 1.2 | 2026-11-09 | Initial roadmap |

---

## 25. Final Statement

CAMAI’s Android UI should feel like a professional darkroom: calm, precise,
photography-first, and honest. The sage-lime accent is powerful because it is
rare.
The interface succeeds when the learner can see the photograph, understand the
next action, and trust what the app tells them.

This roadmap is deliberately conservative. It refuses to trade truthfulness for
visual completeness, refuses to fake backend capabilities, and refuses to skip
the evidence and approval gates that keep a premium product coherent.

Phase 1 is authorized and in progress; P1-06 awaits MD-09. The next step is still not code: Phase 1 starts
only after the human partner authorizes it in writing.
