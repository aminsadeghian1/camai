# CAMAI Android — Development Summary

**Path:** `mobile/android/docs/summary.md`
**Last updated:** 2026-11-23
**Scope:** native Android client only

This is the short handoff for the Android app. The full plan is
`plans/01-android-delivery-plan.md`; the session prompt is
`prompts/01-android-delivery-prompt.md`.

> **Maintenance rule.** Update this summary whenever phase state, architecture,
> toolchain, design authority, or the document map changes. Task-level detail
> belongs in the plan's task rows and evidence log.

---

## 1. What CAMAI is

CAMAI is a photography learning and intelligent shooting platform. The learner
loop is:

```text
Learn → Experiment → Predict → Practice → Submit → Critique → Progress → Continue
```

The Android client is the main learner experience: Smart Camera, structured
lessons, Photo Lab, real-world practice, deterministic challenge results, AI
critique, notes, progress, achievements, notifications, and account settings.

Product truth:
`docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md`.

---

## 2. Current Android state

Snapshot 2026-11-23. Re-verify before acting.

| Area | State |
|---|---|
| Phase 0 | APPROVED / CLOSED; D-01–D-19 recorded |
| Phase 1 | AUTHORIZED 2026-11-21; P1-01–P1-05, P1-07–P1-17 DONE; P1-06 deferred (MD-09) |
| Phase 2 | DONE 2026-11-22; P2-01–P2-12 complete |
| Phase 3 | COMPLETE 2026-11-22 (gate APPROVED); P3-01 app shell, P3-02 route registry/not-found, P3-03 bottom navigation, P3-04 adaptive rail, P3-05 top app bar patterns, P3-06 back navigation, P3-07 deep links, P3-08 state restoration, P3-09 auth shell isolation, P3-10 contextual routes, P3-11 navigation tests DONE |
| Phase 4 | IN PROGRESS 2026-11-25; P4-01 authentication (auth UI, session gate, Keystore session store) and P4-02 Home dashboard DONE; P4-03–P4-08 pending |
| Phases 5–9 | NOT STARTED / BLOCKED by gates |
| Modules | `:app`, `:core:common`, `:core:designsystem`, `:core:network`, `:core:camera`, `:domain`, `:data` |
| Kotlin sources | 70 files |
| Tests | 45 test files, 156 `@Test` annotations (121 unit + 35 androidTest) |
| Navigation | 10 routes (Home, Auth, 7 placeholders, NotFound); five-tab bottom bar on phones, rail at ≥600dp |
| Design system | `CamaiPrimitives` Evergreen layer-1; dark/light schemes and status roles migrated (P1-02–P1-04); type scale (P1-05), spacing (P1-07), radii (P1-08), elevation (P1-09), motion (P1-10), icon sizes (P1-11), and glass (P1-17) migrated; platform font fallback |
| Components | `CamaiButton` family; `CamaiTextField`/`CamaiPasswordField`/`CamaiSearchField`; `CamaiCard`/`CamaiSelectableCard`/`CamaiMediaCard`; `CamaiChip`/`CamaiSegmentedControl`/`CamaiTabRow`; bottom bar/rail/top bars/selection bar; `CamaiDialog`/`CamaiBottomSheet`; `CamaiBanner`/`CamaiSnackbar`; `CamaiLinearProgress`/`CamaiCircularProgress`/`CamaiScoreRing`/`CamaiSkeleton`; empty/loading/error/offline/permission/pending state views; photo/gallery tiles, placeholder, viewer shell, EXIF row; shared 2dp focus ring; `CamaiScreen` |
| Camera | Boundary only; CameraX not wired; no `CAMERA` permission |
| Network | Retrofit/OkHttp/Json foundation; Lesan envelope client with service/model/act/details, Bearer token, stable-code `AppError.Api` parsing and `MEDIA_UPLOAD_FAILED`; metadata-only redacted debug logging; auth/session transport (M-03) with single-flight refresh and rotation |
| Auth | Implemented 2026-11-23: welcome/sign-up/sign-in/forgot/reset on the domain `AuthRepository`; root session gate; Keystore AES-GCM session file in no-backup storage |
| Persistence / sync | Not implemented |
| Product screens | P4-01 auth flow and P4-02 Home dashboard implemented; other destinations still placeholders |
| Last recorded build | 2026-11-08: assemble succeeded, 10 unit tests passed, lint 0 errors / 4 warnings |
| Current-tree build | PASS 2026-11-25 (P4-02): `assembleDebug`; 121 unit tests, 0 failures/0 errors; `lintDebug` 0 errors; `:app:connectedDebugAndroidTest` PASS (35/35, hermetic base URL); installed and launched on `CAMAI_Perf` |
| Design screens | 24 at 393 × 852 in `ignoreAssets/CAMAI_Evergreen_Glass_Screens.figcraft` |
| Repository | `mobile/` untracked; `AGENTS.md` modified; backend work uncommitted |

The app is a foundation and scaffold with real authentication, not a working
product client. Do not describe camera, lessons, labs, AI, uploads, or offline
sync as implemented.

---

## 3. Architecture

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
| `:core:network` | HTTP transport, Lesan envelope client, stable-code error mapping |
| `:core:camera` | CameraX boundary (planned) |
| `:domain` | Pure models, repository interfaces, use cases |
| `:data` | Repository implementations, DTOs, mappers, Hilt bindings |

Rules:

- `:domain` stays Android-free.
- Only `:data` and `:core:network` know HTTP.
- UI depends on domain contracts, not Retrofit or a database.
- No feature-to-feature dependencies.
- MVVM/UDF; one ViewModel per screen; stateless screen composables.
- `StateFlow<UiState>` with loading, empty, content, error, offline states.
- DTOs map to domain at the data boundary.

Toolchain: AGP 9.5.1, Gradle 9.9.0, Kotlin 2.3.21, KSP 2.3.13, Hilt 2.60.1,
Compose BOM 2026.09.00, Navigation Compose 2.10.2, Coroutines 1.11.0,
Serialization 1.12.0, Retrofit 3.0.0, OkHttp 5.5.1, minSdk 26, compile/target
SDK 37, JVM 17.

---

## 4. Design authority

`mobile/android/DESIGN.md` v1.0 — **Evergreen Glass: Premium Dark,
Photography-First** — is the sole visual authority.

- Deep forest-green, low-noise backgrounds.
- Sage-lime primary; sage/eucalyptus secondary; warm cream text.
- Playfair Display at display/title sizes only; Inter for body, labels, data.
- Frosted glass only over photography or chrome; at most two glass elements per
  screen, with readable contrast.
- Generous spacing, restrained chrome, subtle motion.
- No Material You dynamic color.

Current code is legacy amber/ink. Evergreen is the target, not an implemented
fact. Phase 1 owns the migration.

---

## 5. Screens

24 screens, all 393 × 852.

| # | Screen | # | Screen |
|---|---|---|---|
| 01 | Welcome and Auth | 13 | Learning Path |
| 02 | Home Dashboard | 14 | Course Overview |
| 03 | Lesson Detail | 15 | Prediction Block |
| 04 | Smart Camera | 16 | Challenge |
| 05 | Profile and Progress | 17 | Lesson Reflection |
| 06 | Practice Challenge | 18 | Photo Lab Hub |
| 07 | Sign Up | 19 | Lab Simulator |
| 08 | Log In | 20 | Lab Result |
| 09 | Forgot Password | 21 | AI Critique |
| 10 | Language and Preferences | 22 | Practice Result |
| 11 | Discover | 23 | Notes |
| 12 | Notifications | 24 | Settings |

Exact frame IDs, tasks, and contract dependencies are in the plan §12.

---

## 6. Delivery phases

| Phase | Scope | State |
|---|---|---|
| 0 | Design approval and decisions | CLOSED |
| 1 | Design foundation | DONE 2026-11-21; P1-06 deferred (`MD-09`) |
| 2 | Component library | DONE 2026-11-22; P2-01–P2-12 complete |
| 3 | Shell and navigation | IMPLEMENTATION COMPLETE 2026-11-22; P3-01–P3-11 done; gate approval pending |
| 4 | Core screens | BLOCKED |
| 5 | Photography | BLOCKED |
| 6 | Learning and practice | BLOCKED |
| 7 | AI intelligence | BLOCKED |
| 8 | Profile and personalization | BLOCKED |
| 9 | QA and release | BLOCKED |

Phase definitions and acceptance:
`docs/UI_IMPLEMENTATION_ROADMAP.md`.

Cross-cutting tasks `M-01`…`M-15` and gap tasks `G-01`…`G-04`:
plan §9 and §10.

---

## 7. Backend dependencies

The backend is a dependency, not part of Android work. Static review on
2026-11-18 found acts present but several unsafe or incomplete. Runtime behavior
was not verified.

Present at contract level, usable with the release risks below:

- Registration, login, reset, session, current user, dashboard.
- Content catalog reads.
- Notes.
- Recommendations (read-only).
- Media upload acts (hardening unverified).

Blocked or at risk:

- Lesson progress resume: no read act.
- Photo Library list/search/delete: missing.
- AI conversation: missing.
- Practice history and lab result breakdown: incomplete.
- Skills catalog and achievement seed: incomplete.
- Sync: modules/scenes and cursor gaps; no outbox.
- Account export: missing.
- Auth and reset security: rate limit, reset-hash exposure, token reuse.
- AI quota, consent, and mock fallback.

Full register: plan §11.

If a contract is missing, stop and report the gap. Do not fake it.

---

## 8. Top risks

1. **Phase 1 scope control.** Authorized 2026-11-21; execute P1 tasks in order
   and keep each change inside `:core:designsystem` unless the task expands it.
2. **Credential leakage in logs.** Resolved 2026-11-21 by M-04: debug logging
   is metadata-only and never records headers, bodies, queries or storage keys.
3. **Unstable error mapping.** Resolved 2026-11-21 by M-02 for Lesan calls:
   `AppError.Api` carries the stable backend code; `safeApiCall` remains
   HTTP-status-based for non-Lesan endpoints.
4. **Fabricated data.** Backend gaps invite fake progress, library, or AI
   content. Do not.
5. **Design drift.** Legacy amber/ink tokens are not Evergreen Glass.
6. **Stale green baseline.** Mitigated 2026-11-21 by M-01: current tree builds,
   passes 31 unit tests, and lints clean (0 errors). Re-run before future claims.
7. **Untracked work.** `mobile/` is untracked; loss or divergence is a real
   risk.
8. **Offline overclaim.** No outbox exists; do not claim offline support.
9. **Lab divergence.** The deterministic Android engine must match backend
   scoring; verify with shared test vectors.

---

## 9. Document map

| Document | Role |
|---|---|
| `AGENTS.md` (root) | Cross-project rules |
| `mobile/android/AGENTS.md` | Android rules |
| `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` | Product truth |
| `mobile/android/DESIGN.md` | Visual authority |
| `mobile/android/CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` | Product requirements, architecture, screen intent |
| `mobile/android/docs/UI_IMPLEMENTATION_ROADMAP.md` | Phase gates, task acceptance, inherited decisions |
| `mobile/android/docs/plans/01-android-delivery-plan.md` | Comprehensive plan and live tracker |
| `mobile/android/docs/prompts/01-android-delivery-prompt.md` | Start/resume prompt and reading set |
| `mobile/android/docs/summary.md` | This handoff |
| `mobile/shared/README.md` | Cross-platform API conventions |
| `mobile/android/README.md` | Modules, build, current scope |
| `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md` | Dated 2026-11-08 baseline; historical only |

---

## 10. How to start or resume

### 10.1 Start

1. Open `prompts/01-android-delivery-prompt.md`.
2. Fill the session kickoff block.
3. Follow the complete reading set in §3.
4. Run baseline checks if the task affects build or tests.
5. Confirm the task is unblocked.
6. Implement one task.

### 10.2 Resume

1. Read plan §19 evidence log and the requested task row.
2. Read this summary.
3. Inspect the current diff and last evidence.
4. Re-run only the verification needed to establish truth.
5. Continue from the remaining acceptance criterion.

### 10.3 Safe next step

Phase 4 is in progress and green (`121` unit, `35` instrumentation, lint `0`).
`P4-01` authentication and `P4-02` Home dashboard are DONE. The next step is
**`P4-03` Learning catalog** against the verified `lesson.gets` contract, keeping
honest empty/offline states.

### 10.4 Next implementation step

1. Verify the `lesson.gets` act and its `get` projection in `back/`; confirm
   content-version and cursor semantics before building.
2. Build `P4-03` Learning catalog: path/level filtering, lesson cards with
   honest progress placeholders (progress read/resume is still incomplete),
   and loading/empty/error/offline states.
3. Keep every screen honest: no fabricated data, explicit loading/empty/error
   states, and a verified backend contract before any real content.
4. `M-04` redacted logging is already DONE; keep it that way for auth calls.

### 10.5 Do not start

- Any phase task without authorization.
- Any screen without a verified contract.
- Any commit without an explicit instruction.
- Any change under `back/`.

---

## 11. Commands

From `mobile/android/`:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

Read-only backend checks from the repository root:

```bash
cd back
deno task check
deno task lint
deno task test
```

Android tasks must not modify `back/`.

---

## 12. Definition of done

An Android task is done when the requested behavior works, existing behavior is
preserved, module boundaries hold, tests and build/lint pass with observed
evidence, design and accessibility gates pass for UI work, no secrets or
unrelated files are included, and the plan's task row and evidence log are
updated.

---

## 13. Maintenance

- Keep this summary short and current.
- Do not duplicate task tables; link to the plan.
- Update when phase state, architecture, toolchain, design authority, or the
  document map changes.
- If this summary and the plan disagree, verify the code and correct both.
