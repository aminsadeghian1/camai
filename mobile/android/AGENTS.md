# CAMAI Android — Agent Instructions

This file governs native Android development under `mobile/android/`. Read the
repository-root `AGENTS.md` first; its cross-project rules (security, API and
data consistency, integration boundaries, Git, documentation, skill
orchestration) remain authoritative. This file adds Android-specific detail and
must not weaken those rules.

## 1. Scope and precedence

- Applies to everything under `mobile/android/`.
- The backend and the master specification are the source of truth for product
  behavior and API contracts. Android never connects to MongoDB and never holds
  backend secrets.
- An Android-only task must not modify `back/`. Surface missing backend
  capabilities instead of faking them.
- `mobile/android/DESIGN.md` is the single visual authority for the Android
  client. It supersedes the removed `DESIGN_SYSTEM.md` v1.3 (owner decision,
  2026-11-14). Do not reintroduce the retired document.
- Do not modify skills. Never modify `ui-ux-pro-max`.
- If an Android instruction conflicts with the root file or the specification,
  stop and surface the conflict.

## 2. Project facts (verify against source before changing)

`mobile/android/` is a standalone Gradle project. Open this directory in Android
Studio; the repository root is not a Gradle project.

### Modules and dependency direction

| Module | Type | Responsibility |
|---|---|---|
| `:app` | Android application | `CAMAIApplication`, `MainActivity`, Hilt entry points, Compose root, navigation host, current screens |
| `:core:common` | Kotlin JVM | `AppResult` / `AppError` shared result types |
| `:core:designsystem` | Android library | Colors, typography, shapes, spacing, `CamaiTheme`, `CamaiScreen`, `CamaiButton` |
| `:core:network` | Android library | Retrofit, OkHttp, Kotlin Serialization, base URL, Lesan envelope client (M-02), stable-code error mapping, Hilt providers. Auth/refresh is planned. |
| `:core:camera` | Android library | CameraX boundary and integration notes; CameraX not wired yet |
| `:domain` | Kotlin JVM | Pure models, repository interfaces, use-case contracts; no Android or data dependency |
| `:data` | Android library | Repository implementations and Hilt bindings; DTO mapping is added with real product contracts |

This is a simplified conceptual diagram. Its edges were verified against the
module `build.gradle.kts` files; see those files for the exact declarations.

```text
:app ──> :core:designsystem
  ├──> :core:common
  ├──> :domain
  └──> :data ──> :domain
                ├──> :core:network ──> :core:common
                └──> :core:common
```

`:domain` has no dependency on `:core:common` today. Use `AppResult` at the
data, network, and UI boundaries unless a deliberate domain dependency is
approved.

Rules:

- `:domain` must remain Android-free and depend only on Kotlin and coroutines.
- Only `:data` and `:core:network` know about HTTP transport.
- UI depends on domain contracts, never on Retrofit, OkHttp, or a database.
- No feature-to-feature dependencies. Future `:feature:*` modules depend on
  `:domain`, `:core:designsystem`, and `:core:common`, not on `:data`.
- `:app` wires dependency injection and navigation; it must not become a dumping
  ground for feature business logic.

### Package namespaces

- Application: `com.camai.android`
- Core: `com.camai.core.common`, `com.camai.core.designsystem`,
  `com.camai.core.network`, `com.camai.core.camera`
- Domain: `com.camai.domain`
- Data: `com.camai.data`

### Toolchain baseline

- AGP 9.5.1, Gradle 9.9.0, Kotlin 2.3.21 (AGP built-in Kotlin; do not add the
  `kotlin-android` plugin).
- KSP 2.3.13; use KSP, never kapt.
- Hilt 2.60.1, Compose BOM 2026.09.00, Navigation Compose 2.10.2,
  Hilt ViewModel Compose 1.4.0.
- Coroutines 1.11.0, Kotlin Serialization 1.12.0, Retrofit 3.0.0, OkHttp 5.5.1.
- JUnit 4.13.2, MockK 1.14.12.
- `compileSdk` / `targetSdk` 37, `minSdk` 26, Java/Kotlin JVM target 17.
- Room, DataStore, WorkManager, and CameraX versions are declared in
  `gradle/libs.versions.toml` but intentionally not wired until their feature
  phase.

Do not change SDK, AGP, Kotlin, Gradle, or dependency baselines as a side effect
of an unrelated task.

### Commands

Run from `mobile/android/`:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```

- Emulator: `CAMAI_Pixel`.
- Development API base URL: `http://10.0.2.2:1405/` (host machine from the
  emulator).
- Override per machine:
  `./gradlew :app:assembleDebug -Pcamai.api.baseUrl=http://192.168.1.20:1405/`
- If the JDK 25 Gradle daemon crashes in the C2 JIT compiler, re-run with
  `--no-daemon` and run tasks separately. This is an environment issue, not a
  project defect.

### Current scope

The project currently implements architecture, configuration, bootstrap,
placeholder destinations, and a basic networking foundation (Retrofit/OkHttp
client, JSON configuration, Lesan envelope client, stable-code error mapping,
and connectivity). It does not implement authentication, camera behavior,
learning, practice, Photo Lab, AI review, uploads, local persistence, offline
sync, or real product API calls. Do not claim these exist.

## 3. Kotlin conventions

- Use official Kotlin style, 4-space indentation, and trailing commas.
- Prefer `val`, immutable data, and expression bodies.
- Use sealed interfaces/classes for closed result and UI-state domains, and
  exhaustive `when` expressions without a catch-all `else` for closed domains.
- Use `data class` for value-carrying state and DTOs; use `value class` for
  single-field domain identities when it preserves semantics and interop.
- Avoid `!!`. Use explicit null handling, early returns, `require`, or `check`.
- Keep public API surface minimal. Use `internal` for module internals.
- Place behavior on the type or module that owns it. Avoid speculative
  extension functions and generic utility layers.
- Never swallow `CancellationException`; rethrow it.
- Use `AppResult` / `AppError` for fallible boundaries instead of ad-hoc
  exception types.
- Do not add Java sources unless a platform constraint requires them.
- Keep names meaningful: packages lowercase, types PascalCase, functions and
  properties camelCase, constants UPPER_SNAKE_CASE, composables PascalCase.
- Do not hardcode user-facing strings; use string resources.

## 4. Jetpack Compose standards

- Single-activity Compose app. `MainActivity` calls `enableEdgeToEdge()` and
  hosts the Compose root.
- Separate route and screen layers:
  - A route composable injects the ViewModel, collects state with
    `collectAsStateWithLifecycle`, and forwards events.
  - A screen composable is stateless: immutable state in, event callbacks out.
  - Make screens previewable without Hilt or navigation.
- Hoist state to the lowest responsible owner. Do not keep business state in
  composables.
- Accept `modifier: Modifier = Modifier` as the last optional parameter and
  apply the caller modifier at the component root.
- Use design-system components (`CamaiScreen`, `CamaiButton`, theme tokens)
  before creating new primitives.
- Provide `@Preview` for reusable composables, including light/dark and a
  font-scaled variant where practical.
- Use `LaunchedEffect`, `DisposableEffect`, and `SideEffect` only for
  lifecycle-bound work, with correct keys and cleanup.
- Do not perform I/O or business calculations during composition.
- Use `remember` only for composition-scoped values; use `rememberSaveable` for
  small configuration/process-death-safe UI state, not large objects.
- Read state as late as possible and use `derivedStateOf` inside `remember` for
  derived values.
- For lazy lists, provide stable `key` and `contentType`; never sort or filter
  inside item blocks.
- Mark models crossing composable boundaries `@Immutable` or `@Stable` when
  true, and prefer immutable collections for list parameters.
- Use `Modifier` ordering deliberately: size, padding, background, clip, then
  clickable/interaction.
- Consume Scaffold and system-bar insets correctly; do not double-apply padding
  in edge-to-edge layouts.
- Use semantics for accessibility; a clickable non-button needs an appropriate
  role and label.
- Do not hardcode colors, dimensions, or typography; use CAMAI design tokens.
- Every data-driven screen must handle loading, empty, content, and error
  states. Keep existing content visible during refresh instead of blanking the
  screen.

## 5. Material Design 3 and the CAMAI design system

The established visual direction is **Evergreen Glass — Premium Dark,
Photography-First**, defined by `mobile/android/DESIGN.md` v1.0 (approved
2026-11-14). That document is the sole visual authority and replaces the removed
`DESIGN_SYSTEM.md` v1.3:

- Photography-first, content-led surfaces with restrained chrome.
- Deep forest-green, low-noise backgrounds; sage-lime primary accent; sage and
  eucalyptus secondary tones; warm cream text.
- Editorial serif (Playfair Display) at display and title sizes only; Inter for
  body, labels, data, and controls.
- Frosted glass only over photography or chrome, at most two glass elements per
  screen, always with a strong fill or scrim behind text.
- High-contrast imagery, generous spacing, precise typography, subtle motion.
- Professional, calm, gallery-like, and tool-like; never a generic template,
  plant-shop pastiche, or playful app shell.

### CAMAI design authority

- `mobile/android/DESIGN.md` is authoritative for color, typography,
  spacing, shape, elevation, glass, components, screens, motion, and
  accessibility. It is not a starting point for a generic Material theme.
- `core/designsystem` currently implements the legacy amber/ink baseline.
  `DESIGN.md` defines the target Evergreen tokens. Do not describe Evergreen as
  implemented until a scoped migration lands with tests (see `DESIGN.md` §17).
- Do not enable Material You dynamic color unless an explicit task requests it.
  The current implementation uses fixed CAMAI color schemes.
- Generic design skills (`ui-ux-pro-max`, `mobile-android-design`,
  `android-design-guidelines`, `android-production-ultimate`) are advisory.
  Where they recommend dynamic color, a different palette, or a different visual
  direction, `DESIGN.md` and the master specification win.
- `ui-ux-pro-max` is read-only and must never be modified.

Rules:

- `core/designsystem` is the single source of truth for color, typography,
  shape, and spacing. Extend tokens there; do not hardcode values in features.
- Use Material 3 color roles (`MaterialTheme.colorScheme.*`) and the DESIGN.md
  typography, shape, spacing, elevation, glass, and motion scales.
- Follow the 4dp base unit and 8dp layout grid through `CamaiSpacing`; do not
  invent one-off spacing.
- Use tonal elevation, surface roles, and 1dp hairline borders, not arbitrary
  shadows. Glass is a functional layer, never the default card material.
- Do not enable Material You dynamic color; it would replace the CAMAI brand
  palette. Preserve the defined light scheme, but treat the dark,
  photography-oriented presentation as the primary direction.
- Use serif only at 22sp and above. Never use serif for body copy, labels,
  buttons, inputs, metadata, or numeric data.
- Use the smallest meaningful animation API (`AnimatedVisibility`,
  `animate*AsState`, `rememberTransition`, `AnimatedContent`, `Animatable`) and
  the DESIGN.md motion tokens. Motion must communicate state, not decorate.
- Respect reduced-motion settings and provide instant fallbacks.
- Reusable components belong in `:core:designsystem` once they are shared by
  more than one feature.
- Do not redesign established screens or replace the visual language without an
  explicit task requirement.
- Before shipping the first real screen, audit design-token and composited
  contrast, including text over glass, and record the measured ratios (see
  `DESIGN.md` §13 and section 22).

## 6. Navigation

Current implementation: the scaffold uses **Navigation Compose 2.10.2** with
`CamaiNavHost` and the sealed `CamaiDestination` route list.

Navigation decision rule:

- Continue using Navigation Compose 2.10.2 for all current navigation work.
- **Navigation 3 is a documented migration target, not the current
  implementation.** Do not add Navigation 3 dependencies or code without a
  specific, approved migration task.
- Do not mix Navigation 2 and Navigation 3 in the same flow without an
  approved migration plan.
- Migrate only through a dedicated, scoped navigation task using the
  `navigation-3` skill, with a documented route mapping and tests.
- Until that migration, extend the existing Navigation Compose structure
  consistently.
- When Navigation 3 is adopted, prefer type-safe `@Serializable` routes and
  `NavKey` types.
- Navigation arguments are IDs and primitives, never serialized domain objects
  or ViewModels.
- Keep a single source of truth for destination definitions.
- Handle back consistently; use the `navigation-event` skill for predictive
  back and `compose-focus-navigation` for focus behavior when relevant.
- Deep links are external input: validate and sanitize them.
- Save and restore navigation state deliberately across configuration changes.

## 7. CameraX

- Camera work lives behind `:core:camera`. Features consume a camera boundary,
  not CameraX types directly.
- Use CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`,
  `camera-view`) rather than Camera2 directly. If low-level interop is truly
  required, isolate `Camera2Interop` behind the same boundary.
- Bind use cases to a lifecycle owner and unbind on disposal. Never leak a
  camera provider or executor.
- Use `Preview`, `ImageCapture`, `ImageAnalysis`, and `VideoCapture` as needed;
  keep analysis off the main thread and close image proxies promptly.
- CameraX builders are immutable-style: reassign or chain returned objects.
  Ignoring a returned builder silently drops configuration such as audio.
- Handle rotation, mirroring, aspect ratio, and target rotation explicitly.
- Request camera permission at the point of use with rationale and graceful
  denial. Do not request camera, storage, or location permissions before the
  corresponding feature exists.
- Preserve user privacy: no background capture, no silent recording, and clear
  capture feedback.
- CameraX versions are declared but not wired. Do not add the dependency or
  preview pipeline until a scoped camera task exists.

## 8. Architecture: Clean Architecture + MVVM/UDF

- Follow the actual module graph; do not introduce a parallel architecture.
- `:domain` contains pure models, repository interfaces, and use-case
  contracts. It has no Android, Retrofit, Room, or Hilt dependency.
- `:data` implements domain repositories and binds implementations through
  Hilt. It owns DTOs and mappers as real product contracts are added.
- `:core:network` currently owns the HTTP client and transport error mapping.
  The Lesan envelope client and stable-code mapping are implemented (M-02).
  Auth/refresh and product service interfaces are planned for this module; they
  are not implemented today. Do not describe or
  treat them as existing. It does not contain feature business rules.
- UI/ViewModels depend on domain abstractions. They do not call Retrofit or a
  database directly.
- One ViewModel per screen. ViewModels expose immutable UI state and accept
  events; they do not hold `Context` or Android framework objects.
- Use use cases only when logic is shared, policy-bearing, multi-repository, or
  independently testable. Do not add a pass-through use case for every
  repository call.
- Map DTOs to domain models at the data boundary. Do not leak network DTOs into
  the domain or UI.
- Keep feature modules out until they have real requirements from the
  specification. When adding one, update `settings.gradle.kts`, the version
  catalog if needed, the module graph, docs, and tests.

## 9. State management

- Use unidirectional data flow: state flows down, events flow up.
- Expose `StateFlow<UiState>` from ViewModels. Keep the mutable source private
  and update it atomically.
- For screens with distinct states, prefer a sealed `UiState` with explicit
  `Loading`, `Content`, `Empty`, and `Error` variants. Simple screens may use an
  immutable data class, as `HomeUiState` does.
- Collect only at the route with `collectAsStateWithLifecycle()`.
- Use `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`
  for derived flows.
- Model one-shot effects (navigation, snackbars, toasts) with `Channel` or a
  configured `SharedFlow`, not with consumable boolean state.
- Never expose a `MutableStateFlow` or mutable collection outside the owner.
- Use `SavedStateHandle` for navigation arguments and small recoverable state,
  not for large objects or secrets.
- Validate state transitions; do not let UI code mutate ViewModel state
  directly.

## 10. Coroutines and Flow

- Use `viewModelScope` for ViewModel work and a lifecycle-aware scope for UI
  work.
- Never use `GlobalScope`, `runBlocking` on the main thread, or unstructured
  background launches.
- Use `repeatOnLifecycle`/`flowWithLifecycle` or
  `collectAsStateWithLifecycle()` for UI collection.
- Keep Room and Retrofit calls main-safe; do not wrap them in unnecessary
  `withContext(Dispatchers.IO)`.
- Inject dispatchers when work explicitly needs a non-main dispatcher, so tests
  can replace them.
- Use `callbackFlow` with `awaitClose` for callback APIs and clean up
  registrations.
- Rethrow `CancellationException`; do not convert it to an error state.
- Handle errors at the ViewModel boundary and map them to stable UI state.
- Use `supervisorScope` only when sibling failure isolation is actually needed.
- Avoid `launch` in `init` unless the work is lifecycle-correct and
  intentional.
- Test flows with `runTest` and controlled dispatchers; avoid real delays.

## 11. Dependency injection

- Use Hilt throughout.
- `CAMAIApplication` is annotated `@HiltAndroidApp`; activities use
  `@AndroidEntryPoint`; ViewModels use `@HiltViewModel`.
- Prefer constructor injection. Bind interfaces with `@Binds` and provide
  third-party objects with `@Provides`.
- Keep modules near the owning layer: network providers in `:core:network`,
  repository bindings in `:data`, application wiring in `:app`.
- Use `@Singleton` only for genuinely application-scoped objects. Do not make
  every class a singleton.
- Use qualifiers when multiple bindings share a type.
- Do not introduce a service locator, global static graph, or manual
  `Context`-based singletons.
- Do not inject `Activity`/`Fragment` into application-scoped objects.
- Prefer fakes over mocks in tests; use Hilt test rules only when the DI graph
  itself is under test.

## 12. Testing and quality gates

- Unit tests: JUnit 4, MockK, and `kotlinx-coroutines-test`.
- Test ViewModels, use cases, mappers, repositories, and deterministic
  calculations. Use MockWebServer for transport tests.
- UI tests: Compose UI test with semantics assertions. Prefer testing stateless
  screen composables with controlled state and callbacks; add navigation or DI
  integration only when that is the behavior under test.
- Current examples: `CamaiDestinationTest`, `HomeViewModelTest`, `AppResultTest`,
  `NetworkFoundationTest`, and `PlaceholderScreenTest`. Follow their patterns.
- For screenshot/baseline testing and broader harness setup, use the
  `testing-setup` skill and the `compose-ui-testing-patterns` skill.
- Tests must be deterministic: no real network, no sleeps, no clock
  dependence, no shared mutable state.
- Add contract tests for the Lesan envelope, error mapping, and DTO parsing
  using fixtures verified against backend source.
- Run the narrowest useful test while iterating, then the relevant module and
  app test tasks before reporting completion.
- Do not add a testing library without checking the version catalog and
  justifying the dependency.

## 13. Accessibility

- Every interactive element has at least a 48x48dp touch target.
- Provide meaningful `contentDescription` for meaningful images/icons; use
  `null` for purely decorative ones.
- Describe the action, not the icon. A clickable element needs an appropriate
  semantics role and label.
- Merge semantics for compound rows/cards where the group is one logical item.
- Use `stateDescription` for custom states when standard semantics are
  insufficient.
- Maintain a logical focus order and visible focus indicators.
- Meet WCAG AA contrast: 4.5:1 for normal text, 3:1 for large text and icons.
- Support font scaling without clipping or overlap.
- Do not rely on color alone to convey meaning.
- Respect reduced-motion settings.
- Verify with TalkBack and Android accessibility scanning for significant UI
  changes.
- Before the first real screen ships, measure design-token contrast, especially
  dark secondary/tertiary and light primary roles, and record the ratios and
  accessibility findings (see section 22).
- An inaccessible screen is unfinished.

## 14. Performance

- Measure before optimizing; debug builds do not represent release behavior.
- Keep Compose stable: annotate models correctly, avoid unstable parameters, and
  prefer immutable collections.
- Use stable lazy-list keys and `contentType`; avoid expensive work in item
  composition.
- Defer state reads to layout/draw where possible; use `derivedStateOf` in
  `remember` for derived state.
- Avoid allocations and object creation in hot composition paths.
- Keep business logic and I/O out of composition.
- Use `produceState`/`LaunchedEffect` for async work with correct keys.
- Plan baseline profiles and macrobenchmark coverage before release hardening.
- Use `jetpack-compose-performance` for recomposition diagnosis,
  `android-profiler` for traces, `anr-audit-and-fix` for main-thread/ANR risks,
  and `r8-analyzer` for shrinking and keep-rule analysis.
- Do not enable or disable minification, shrinkers, or baseline profiles as a
  side effect of an unrelated task.
- Images and media must be sized and decoded off the main thread; do not add an
  image-loading library without approval.

## 15. Android security

- The merged manifest currently declares `INTERNET` from the app module and
  `ACCESS_NETWORK_STATE` from the `:data` module for connectivity. Verify the
  current declarations in the module `AndroidManifest.xml` files before changing
  them. Add permissions only with the feature that needs them, at the point of
  use, with rationale and denial handling. `CAMERA`, storage, and location
  permissions remain absent until their features exist.
- `android:exported` must be explicit and minimal for every component. Do not
  export components without a documented reason.
- Cleartext HTTP is debug-only and restricted to `10.0.2.2`, `localhost`, and
  `127.0.0.1` through the debug network security config. Release builds must
  keep cleartext disabled.
- Never place secrets, API keys, tokens, or signing material in source,
  resources, `BuildConfig`, or logs. The API base URL is the only public
  configuration value.
- Store tokens in Keystore-backed encrypted storage (for example DataStore plus
  Android Keystore), never in plain `SharedPreferences`, never in logs, and never
  in crash reports.
- Keep backup and device-transfer exclusion rules intact for sensitive data.
- Validate all external input: deep links, intent extras, file URIs, and
  user-supplied content.
- Use immutable `PendingIntent` flags and explicit intents where possible.
- Avoid `WebView`; if required, harden it and never enable arbitrary JavaScript
  bridges.
- Use scoped storage and FileProvider correctly; do not expose world-readable
  files.
- Redact tokens, personal data, media URLs, and passwords from logs.
- Keep R8/ProGuard rules minimal and justified.
- Follow OWASP MASVS v2.1.0. Use `mobile-code-review`, `android-intent-security`,
  and `android-permissions-security` for security work.
- Before release, verify data-safety declarations and permission usage against
  Google Play policy with `play-policy-insights`.

## 16. Gradle and build standards

- Use the Kotlin DSL and the version catalog at `gradle/libs.versions.toml`.
  Do not hardcode dependency versions in module scripts.
- Keep the AGP 9 built-in Kotlin setup. Do not add the legacy
  `kotlin-android` plugin.
- Use KSP for Hilt and future annotation processors; do not use kapt.
- Enable `buildConfig` only in modules that need it.
- Keep module dependency direction enforced by the graph, not by convention
  alone.
- New modules must be added to `settings.gradle.kts`, documented, and covered by
  the appropriate tests.
- Pin dependencies. Do not use dynamic versions or unvetted repositories.
- Do not add a dependency for a problem the platform or existing libraries
  already solve.
- Never commit `build/`, `.gradle/`, `local.properties`, signing material,
  keystores, or generated caches.
- Release signing uses external configuration, never committed secrets.
- Before reporting completion, run the relevant combination of:
  `./gradlew :app:assembleDebug`, `./gradlew test`, `./gradlew lintDebug`, and
  instrumentation tests for UI/navigation/DI changes.
- Treat lint errors as blocking. Existing warnings may be documented and
  accepted, but do not introduce new warnings silently.

## 17. Backend integration

- Communicate only through the Lesan `POST /lesan` contract. Never connect to
  MongoDB and never assume an act exists without checking `back/`.
- Request shape:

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
- Every protected mutation includes `activeRoleId` from the authenticated
  session.
- Map stable `AppError` codes, not only HTTP status. Use `safeApiCall` and
  `ApiErrorMapper` as the existing error boundary, and extend them deliberately.
- Reuse `operationId` across retries of the same logical mutation. Never
  generate a new ID for a retry.
- Store and send the exact content version used by an attempt; published
  content is immutable.
- Media is private: use signed URLs from the backend, never public static
  paths. Never log signed URLs or storage keys.
- Keep DTOs in the network/data layers and map them to pure domain models.
- Keep Lesan envelope logic in `:core:network`; do not spread it across feature
  UI. The envelope client is implemented (M-02); auth/refresh is planned.
- Add contract tests with recorded fixtures verified from backend source.
- Timestamps use ISO-8601, matching `mobile/shared/README.md`.
- Learner-facing lists use cursor pagination by `_id`, not offsets.
- Treat `MEDIA_UPLOAD_FAILED` as a distinct stable error code; do not collapse it
  into a generic upload or network failure.
- Clearly distinguish implemented contracts from planned ones. The Lesan
  envelope client is implemented and tested (M-02); auth/refresh, product
  service interfaces, offline sync, and media workflows are planned until their
  client-side implementation and contract tests exist.
- The development base URL is configured through `-Pcamai.api.baseUrl`; do not
  hardcode alternate hosts in feature code.
- The latest status audit (2026-11-08) reports missing or incomplete
  capabilities for lesson progress read/resume, photo library list/delete, skill
  catalog, Smart Camera guidance, AI conversation, reviewer decisions, and
  account export. Verify against the current backend before building. Do not
  fabricate a client-side substitute; report the gap.

## 18. Skill routing (Android)

Skills are discovered from `~/.agents/skills/<name>/SKILL.md`,
`~/.config/opencode/skills/<name>/SKILL.md`, and packaged skills exposed by the
active opencode installation (for example `superpowers:*`). This list is not
exhaustive. Use the harness's available-skill list and load skills by name with
the skill tool. Read the full `SKILL.md` before relying on it, and read only the
references it directs you to. The bundles below are recommended combinations.
Every individually applicable skill remains mandatory; do not skip a matching
skill merely because its complete routing bundle is not needed.

CAMAI design authority overrides generic design-skill defaults. `ui-ux-pro-max`
is read-only. Do not enable Material You dynamic color unless an explicit task
requests it. See sections 5 and 22.

| Task | Start with | Combine with | Notes |
|---|---|---|---|
| Product UI/UX direction | `ui-ux-pro-max` (read-only) | `mobile-android-design`, `android-design-guidelines`, `adaptive` | Preserve the Evergreen Glass direction in `mobile/android/DESIGN.md`; CAMAI overrides dynamic-color defaults; never modify `ui-ux-pro-max`. |
| Compose implementation | `android-production-ultimate` | `compose-component-design`, `compose-state-and-effects`, `compose-animations` | Use the skill's routing index; do not load its whole corpus. |
| Reusable component API | `compose-component-design` | `android-production-ultimate` | Modifier placement, slots, content parameters. |
| State and effects | `compose-state-and-effects` | `kotlin-concurrency-and-flow`, `android-production-ultimate` | Ownership, hoisting, lifecycle effects. |
| Animation and motion | `compose-animations` | `android-production-ultimate` | Choose the smallest API; respect reduced motion. |
| Camera | `camerax` | `android-production-ultimate`, `android-permissions-security` | CameraX lifecycle, use cases, permissions. |
| Navigation (current) | `android-production-ultimate` | `compose-state-and-effects`, `navigation-event`, `testing-setup` | Continue Navigation Compose 2.10.2; do not start Navigation 3 without an approved migration task. |
| Navigation 3 migration (scoped only) | `navigation-3` | `android-production-ultimate`, `navigation-event`, `testing-setup` | Only in a dedicated, approved migration task with route mapping and tests; never mix Nav2 and Nav3. |
| Adaptive layout | `adaptive` | `edge-to-edge`, `android-design-guidelines` | Phones, tablets, foldables, desktop, multi-pane; keep the current navigation system. |
| Architecture | `android-clean-architecture` | `kotlin-api-design`, `kotlin-control-flow` | Respect the actual module graph. |
| Kotlin API design | `kotlin-api-design` | `kotlin-control-flow` | Ownership, value classes, sealed results. |
| Concurrency and Flow | `kotlin-concurrency-and-flow` | `android-production-ultimate` | Scope ownership, StateFlow, one-shot events. |
| Performance | `jetpack-compose-performance` | `android-profiler`, `anr-audit-and-fix`, `r8-analyzer` | Measure in release; no premature optimization. |
| Testing | `testing-setup` | `compose-ui-testing-patterns`, `android-production-ultimate` | Unit, UI, screenshot, and contract tests. |
| Security review | `mobile-code-review` | `android-intent-security`, `android-permissions-security`, `play-policy-insights` | OWASP MASVS v2.1.0. |
| Build and toolchain | `gradle-best-practices` | `agp-9-upgrade`, `r8-analyzer` | Do not change baselines as a side effect. |
| Accessibility | `android-accessibility` | `android-design-guidelines`, `mobile-android-design` | Contrast, semantics, touch targets, TalkBack. |
| Edge-to-edge and insets | `edge-to-edge` | `adaptive` | System bars and IME. |
| Focus, keyboard, TV, desktop | `compose-focus-navigation` | `adaptive` | FocusRequester, focus order, key events. |
| Emulator and CLI workflow | `android-cli` | `testing-setup` | Install, run, screenshot, inspect. |
| Play policy compliance | `play-policy-insights` | `mobile-code-review` | Permissions, data safety, account deletion. |
| Full production review | `android-production-ultimate` | `mobile-code-review`, `jetpack-compose-performance`, `testing-setup` | Cross-cutting release audit. |

Not Android implementation skills: `banner-design`, `brand`, `slides`,
`ui-styling`, `design`, and `design-system` are marketing/web/CSS/slide-oriented.
Use them only for explicit non-app deliverables. Do not apply them to Android UI.
For Android design tokens, the source of truth is `core/designsystem`.

Skill disposition:

- `android-jetpack-compose` is a general Compose reference. It is not the
  primary routing target for this project. Use
  `android-production-ultimate` plus the Compose-specific skills above, and load
  `android-jetpack-compose` only as a secondary reference when a basic Compose
  question is not covered.
- `design-system` is retained globally for explicit non-app design-system,
  token, or presentation deliverables. It is not Android/Compose routing.
- Applicable `superpowers:*` skills: `brainstorming` before creative feature
  work, `writing-plans` for multi-step plans, `executing-plans` when executing an
  approved plan, `systematic-debugging` for bugs, `test-driven-development` for
  behavior changes, `requesting-code-review` and `receiving-code-review` for
  review cycles, `using-git-worktrees` for isolated feature work, and
  `verification-before-completion` before claiming success.
- Avoid loading overlapping skills for the same responsibility. In particular,
  do not use `android-jetpack-compose` and `android-production-ultimate` as
  parallel primary guides.

## 19. Development workflow

For every significant Android task:

1. Understand the task, required behavior, and definition of done.
2. Select applicable process and domain skills and read their `SKILL.md` files.
3. Read the applicable master-specification sections, this file, and the root
   `AGENTS.md`.
4. Inspect the existing implementation and module boundaries.
5. Understand dependencies, contracts, and affected modules.
6. Prepare a concise implementation plan.
7. Modify only the files necessary for the task.
8. Run the narrowest useful tests.
9. Run the build and lint when the change can affect them.
10. Reinstall the current build on the running emulator, launch it, and capture
    the changed screen. If the task has no UI surface, say so explicitly.
11. Review the final diff for scope, security, and architecture.
12. Report results honestly, including what was not run.

Definition of done: the requested behavior works, existing behavior is
preserved, module boundaries hold, tests and relevant builds pass, no secrets or
unrelated files are included, and the report is evidence-based.

## 20. Project protection

- Do not delete or weaken existing functionality without explicit
  authorization.
- Do not introduce an unnecessary dependency, module, framework, or abstraction.
- Do not modify `back/` during an Android-only task.
- Do not expose secrets, tokens, personal data, or storage keys.
- Do not commit or push without permission.
- Do not rewrite documentation blindly or restructure it without a task.
- Preserve the existing architecture, module graph, design tokens, and
  established screens unless a justified change is explicitly approved.
- Do not change SDK, AGP, Kotlin, Gradle, or dependency baselines as a side
  effect of an unrelated task.
- Do not add feature modules, camera behavior, persistence, or sync before their
  requirements and backend contracts exist.
- Do not modify skills or `ui-ux-pro-max`.

## 21. Validation and reporting

- Never claim that a test, build, lint, or runtime check passed without running
  it and observing the result.
- Report the exact commands run and their outcome.
- If a command could not run, say why and what remains unverified.
- Review the final diff before reporting completion.
- Report every modified file and any intentional deviation from these rules.

## 22. Current scope and next steps

The current scaffold is verified for `:app:assembleDebug`, unit tests, lint, and
placeholder navigation. Recommended next work, each as a scoped task:

1. Lesan auth layer in `:core:network`: auth interceptor, single-flight refresh,
   contract tests with fixtures verified from `back/` (envelope and stable-code
   mapping are done in M-02).
2. `:feature:auth` with Keystore-backed token storage and session refresh.
3. Feature modules only when real requirements exist: `home`, `smartcamera`,
   `learning`, `practice`, `photolab`, `aiteacher`, `profile`.
4. CameraX wired behind `:core:camera` with point-of-use permissions.
5. `:core:database` (Room) and an operation-ID outbox only when the offline
   contract is implemented.
6. Release hardening: R8, baseline profiles, instrumentation tests on
   `CAMAI_Pixel`, and CI for build, unit tests, and lint.
7. First real screen design verification: audit design-token and composited
   contrast before shipping, including text over glass. Record measured ratios
   for dark secondary/tertiary roles and light primary roles, and document
   accessibility findings and any token changes (see `DESIGN.md` §13 and §17).
8. Source-conformance cleanup (do not implement now): add `@Immutable` where
   models cross composable boundaries, add Compose `contentType` to lazy lists,
   add light/dark/font-scaled preview variants, add semantics and role to
   clickable cards, and remove nullable back-label handling or supply a required
   label.

Do not start these beyond the scope of the current task. Do not implement item
8 as part of an unrelated task; schedule it separately.
