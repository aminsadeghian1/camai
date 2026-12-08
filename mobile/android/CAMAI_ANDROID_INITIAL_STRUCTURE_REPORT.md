# CAMAI Android — Initial Structure Report

Date: 2026-11-08
Status: Initial scaffold complete; verified by build, unit tests and lint.

## 1. Scope

This phase delivered the architecture, build configuration, bootstrap and
placeholder navigation for the native Android client only. It intentionally does
**not** implement authentication, camera behavior, learning, practice, Photo Lab,
AI review, uploads, local persistence, offline sync or real API calls.

The existing backend in `back/` (Deno + Lesan) was not modified. No MongoDB,
secret or environment file was touched.

## 2. Deliverables

```text
mobile/
├── README.md                 # platform strategy (Android / iOS / shared)
├── shared/README.md          # documentation-only cross-platform contracts
└── android/
    ├── CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md
    ├── README.md
    ├── settings.gradle.kts
    ├── build.gradle.kts
    ├── gradle.properties
    ├── gradle/libs.versions.toml
    ├── gradle/wrapper/       # Gradle 9.9.0 wrapper
    ├── gradlew, gradlew.bat
    ├── app/
    ├── core/common/
    ├── core/designsystem/
    ├── core/network/
    ├── core/camera/
    ├── domain/
    └── data/
```

`mobile/ios/` was deliberately not created. No cross-platform framework
(Kotlin Multiplatform, Flutter, React Native) was introduced.

## 3. Module responsibilities and dependency rules

| Module | Type | Responsibility |
|---|---|---|
| `:app` | Android application | `CAMAIApplication`, `MainActivity`, Compose root, navigation host, Home screen and placeholder destinations, resources, debug-only network security config |
| `:core:common` | Kotlin JVM | `AppResult` / `AppError` shared result types |
| `:core:designsystem` | Android library | Colors, typography, shapes, spacing, `CamaiTheme`, `CamaiScreen`, `CamaiButton` |
| `:core:network` | Android library | Retrofit + OkHttp + Kotlin Serialization client, base URL, error mapping, Hilt providers; no endpoints yet |
| `:core:camera` | Android library | Camera boundary placeholder (`CameraMode`) and integration notes; CameraX not wired |
| `:domain` | Kotlin JVM | Pure repository/use-case contracts; no Android or data dependencies |
| `:data` | Android library | Repository implementations and Hilt bindings |

Dependency direction:

```text
:app ──> :domain <── :data ──> :core:network ──> :core:common
  │                      │
  └──> :core:designsystem
```

Rules enforced by the module graph:

- `:domain` is Android-free and depends only on `kotlinx-coroutines-core`.
- Feature/UI code depends on domain contracts, never directly on Retrofit,
  OkHttp or a future database.
- Only `:data` and `:core:network` know about HTTP transport.
- `:core:common` is a plain Kotlin JVM module and stays framework-light.

## 4. Key architecture decisions

- **Single-activity Compose app.** `MainActivity` hosts `CAMAIApp` and
  `CamaiNavHost`.
- **Sealed navigation destinations.** `CamaiDestination` defines eight routes:
  `auth`, `home`, `smart_camera`, `learning`, `practice`, `photo_lab`,
  `ai_teacher`, `profile`. `home` is the start destination; the other seven render
  `PlaceholderScreen`.
- **MVVM with Hilt.** `HomeViewModel` is injected with
  `ConnectivityRepository`, exposes a `StateFlow<HomeUiState>` via
  `stateIn`, and is collected with `collectAsStateWithLifecycle`.
- **Repository boundary demonstrated end-to-end.** `ConnectivityRepository`
  (domain) → `ConnectivityRepositoryImpl` (data) → Hilt `DataModule`. This
  proves the wiring without adding real product behavior.
- **Network foundation only.** `NetworkClientFactory` builds `Json`, `OkHttp`
  and Retrofit with timeouts and a debug-only body logger. `ApiErrorMapper`
  plus `safeApiCall` define the error boundary. No API service is implemented;
  `core/network/.../service/README.md` explains the contract to follow.
- **Configuration via Gradle property.** `camai.api.baseUrl` defaults to
  `http://10.0.2.2:1405/` and is exposed as `BuildConfig.API_BASE_URL` in
  `:core:network`. It can be overridden per machine with
  `-Pcamai.api.baseUrl=...`.
- **Debug-only cleartext.** `app/src/debug/` allows cleartext to `10.0.2.2`,
  `localhost` and `127.0.0.1`; release builds keep cleartext disabled.
- **Backup disabled.** `allowBackup=false`, `fullBackupContent=false` and
  `data_extraction_rules.xml` exclude app data from cloud backup and device
  transfer.
- **No product permissions yet.** Only `INTERNET` is declared. Camera,
  location and storage permissions will be added with their features.

## 5. Versions and SDK requirements

| Item | Version |
|---|---|
| Android Gradle Plugin | 9.5.1 |
| Gradle | 9.9.0 |
| Kotlin | 2.3.21 (AGP built-in Kotlin; no `kotlin-android` plugin) |
| KSP | 2.3.13 |
| Hilt | 2.60.1 |
| Compose BOM | 2026.09.00 |
| Navigation Compose | 2.10.2 |
| Hilt ViewModel Compose | 1.4.0 |
| Coroutines | 1.11.0 |
| Kotlin Serialization | 1.12.0 |
| Retrofit | 3.0.0 |
| OkHttp | 5.5.1 |
| JUnit / MockK | 4.13.2 / 1.14.12 |
| compileSdk / targetSdk | 37 |
| minSdk | 26 |
| Java/Kotlin JVM target | 17 |
| Build Tools | 36.0.0 |
| JDK used | Android Studio bundled JDK 25 (JVM target stays 17) |

Room, DataStore, WorkManager and CameraX versions are declared in
`gradle/libs.versions.toml` for the next phase but are **not** on any module
classpath yet.

## 6. How to open, build and run

Open `mobile/android/` directly in Android Studio. The repository root is not a
Gradle project and must not be opened as one.

```bash
cd mobile/android
./gradlew :app:assembleDebug
./gradlew test
./gradlew lintDebug
./gradlew :app:installDebug
```

Emulator: `CAMAI_Pixel` (x86_64). Start the backend on port 1405 first; the
emulator reaches it at `10.0.2.2:1405`.

Override the API base URL when needed:

```bash
./gradlew :app:assembleDebug -Pcamai.api.baseUrl=http://192.168.1.20:1405/
```

## 7. Verification results

| Check | Result |
|---|---|
| `:app:assembleDebug` | BUILD SUCCESSFUL |
| `test` (unit tests) | 10 tests, 0 failures |
| `lintDebug` | 0 errors; 4 warnings (3 intentional version pins, 1 library lint-jar warning) |
| `:app:installDebug` + cold launch on `CAMAI_Pixel` | Installed and launched; process alive; no `AndroidRuntime` crash |
| Instrumentation test (`PlaceholderScreenTest`) | 1 test, 0 failures, 0 errors |

Unit tests:

- `CamaiDestinationTest` — 3 tests (unique routes, expected count, start route).
- `HomeViewModelTest` — 2 tests (initial/online/offline state mapping).
- `AppResultTest` — 3 tests (`Success`, `Failure`, `map` behavior).
- `NetworkFoundationTest` — 2 tests (Retrofit base URL validation, MockWebServer request).

Lint warnings are non-blocking:

- `NewerVersionAvailable` for Kotlin 2.4.21 vs the pinned 2.3.21 — intentional;
  upgrade only after verifying AGP/KSP/Hilt compatibility.
- `lifecycle-runtime` lint jar references invalid APIs — originates from a
  transitive AndroidX library, not this codebase.

Environment notes:

- One combined `assemble + test + lint` run crashed the Gradle daemon inside the
  JDK 25 C2 JIT compiler (`PhaseIterGVN`,
  `KaFirJavaInteroperabilityComponent`). Re-running with `--no-daemon` and
  running the tasks separately succeeded. This is a JDK/JIT issue, not a project
  defect; if it recurs, use `--no-daemon` or a different JDK for the build.
- The first `connectedDebugAndroidTest` attempt failed while resolving a UTP
  artifact from the Aliyun mirror (temporary DNS failure). An immediate retry
  succeeded; no build configuration change was needed.

## 8. Known limitations

- Every destination except Home is a placeholder.
- No authentication, token storage, refresh flow or `activeRoleId` handling.
- No real Lesan `POST /lesan` service or DTOs; envelope mapping is not built.
- No local database, DataStore, WorkManager or offline outbox.
- `:core:camera` has no CameraX dependency or preview pipeline.
- Release build has minification disabled and no signing configuration.
- iOS and shared code modules do not exist.
- `:core:designsystem` is minimal; the full visual language follows the master
  specification in the design phase.

## 9. Recommended next phase

1. **Backend contract layer:** implement the Lesan envelope, error codes and
   auth/refresh in `:core:network`, with contract tests against recorded
   fixtures verified from `back/` source.
2. **Authentication feature:** `:feature:auth` plus secure token storage
   (DataStore + Android Keystore), session refresh and logout, wired to the
   backend's access/refresh tokens.
3. **Feature modules:** introduce `:feature:home`, `:feature:smartcamera`,
   `:feature:learning`, `:feature:practice`, `:feature:photolab`,
   `:feature:aiteacher` and `:feature:profile` only when each has real
   requirements from the master specification.
4. **Camera foundation:** wire CameraX behind `:core:camera` and request camera
   permission at the point of use.
5. **Persistence and sync:** add `:core:database` (Room) and the operation-ID
   outbox only when the offline contract is implemented.
6. **Quality gates:** run instrumentation tests on `CAMAI_Pixel`, add CI for
   `assembleDebug`, unit tests and lint, and pin the JDK used by CI.
