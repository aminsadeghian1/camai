# CAMAI Android Architecture Audit

**Audit date:** 2026-11-08  
**Audit type:** Read-only source and configuration audit  
**Auditor role:** Senior Android Architect / Kotlin Engineering Auditor  
**Repository:** `/home/amin-sadeghian/work/camai`  
**Branch:** `main`  
**Android project:** `/home/amin-sadeghian/work/camai/mobile/android`

---

## Evidence Legend

| Label | Meaning |
|---|---|
| **Verified** | Read directly from the current source/configuration file at audit time. |
| **Historical artifact** | Read from an existing generated build output, test result, or lint report. It was **not** produced or re-run by this audit. |
| **Assumption** | An inference that was not directly verified. It is explicitly marked. |
| **Recommendation** | A proposed change. Nothing in this report was implemented. |

This audit did **not** run Gradle, tests, lint, Android Studio, an emulator, the backend, MongoDB, or any network call. Historical build artifacts were inspected only as supporting evidence.

---

## 1. Executive Summary

The CAMAI Android application is a **well-structured, intentionally incomplete scaffold**. Its strongest qualities are the module separation, the Android-free `:domain` module, the Hilt entry-point wiring, the centralized Gradle version catalog, and the clear placeholder/implemented-code separation.

It is **not a functional CAMAI client**. Authentication, backend API access, token storage/refresh, local persistence, offline sync, CameraX, learning, Photo Lab, practice, AI critique, notes, progress, and notifications are all absent or represented only by placeholders. The network layer is a generic Retrofit/OkHttp/Serialization foundation, not a Lesan client.

**Overall verdict:** `PASS` as an architecture bootstrap; `NOT READY` as a product client and `NOT READY` for backend integration.

### Scorecard

| Area | Verdict |
|---|---|
| Project structure | PASS with minor hygiene issues |
| Gradle/toolchain | PASS with warnings; compatibility not independently re-verified |
| Clean Architecture boundaries | PASS for the implemented slice |
| Hilt/DI | PASS statically; no runtime or DI test evidence |
| Navigation/UI | PASS for the scaffold; not scalable yet |
| Network foundation | PARTIAL; no Lesan service layer |
| Security baseline | PASS with warnings; release configuration incomplete |
| Camera | NOT IMPLEMENTED (boundary only) |
| Testing | WARNING; important boundaries are untested |
| Backend integration | NOT READY |
| iOS independence | PASS at repository/documentation level |
| Production readiness | NOT READY |

### Highest-Risk Findings

1. The entire `mobile/` tree is **untracked in Git** (`git status` shows `?? mobile/`; `git ls-files mobile` returns nothing). This is a source-loss risk.
2. There is **no Lesan-aware network layer**: no `POST /lesan` envelope, no service interfaces, no DTOs, no auth interceptor, no `activeRoleId`, no `operationId`, and no refresh flow.
3. The release variant embeds the **development HTTP base URL** while release cleartext traffic is not permitted by default. Release networking will fail when real API calls are added.
4. The app has **no authentication or token lifecycle**. The `Auth` destination is a placeholder and the app starts at `Home`.
5. The **offline-first persistence/outbox requirement** is entirely unimplemented.
6. `ApiErrorMapper` cannot surface the backend's stable error codes (`UNAUTHORIZED`, `VALIDATION_FAILED`, `QUOTA_EXCEEDED`, etc.).
7. The **camera module is only an enum plus documentation**; no CameraX, controller, analyzer, lifecycle binding, or permission exists.

**Most important next step:** put `mobile/` under version control, add Android CI, then implement the Lesan envelope plus authentication/token-refresh and structured error mapping with contract tests before building any product feature.

---

## 2. Audit Scope and Methodology

### Scope

- `mobile/README.md`, `mobile/shared/README.md`
- `mobile/android/` Gradle configuration, wrapper, version catalog, and properties
- All Android/Kotlin/JVM source, test, manifest, resource, ProGuard, and documentation files outside generated build directories
- The actual module dependency graph and Hilt wiring
- Relevant backend contract files needed to assess integration readiness
- Relevant sections of the master specification
- Existing Git status
- Existing generated artifacts only as historical evidence

### Method

1. Enumerated all non-generated files under `mobile/`.
2. Read every Gradle file, manifest, resource, Kotlin source, test, and README listed in Section 19.
3. Traced declared dependencies from module build files and checked for cycles and boundary violations.
4. Inspected generated Hilt component sources to confirm whether `:data` and `:core:network` modules are actually aggregated into `:app`.
5. Inspected merged manifests and generated `BuildConfig` files as historical artifacts.
6. Inspected historical test-result XML and lint reports; these were not re-run.
7. Compared Android capabilities with verified backend conventions in `back/` and the master specification.
8. Recorded Git status before and after the audit.

### Explicit Exclusions

- No source, Gradle, manifest, resource, test, backend, or environment file was modified.
- No dependency was installed, removed, or upgraded.
- No build, test, lint, emulator, backend, or database operation was performed.
- No secret or environment file was read.
- No commit, branch, rebase, reset, or other Git change was made.
- No recommendation was implemented.

---

## 3. Actual Project Structure

### Non-Generated Tree

```text
mobile/
├── README.md
├── shared/
│   └── README.md                         # documentation-only; not a Gradle module
└── android/
    ├── README.md
    ├── CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md
    ├── settings.gradle.kts
    ├── build.gradle.kts
    ├── gradle.properties
    ├── gradlew
    ├── gradlew.bat
    ├── gradle/
    │   ├── libs.versions.toml
    │   └── wrapper/
    │       ├── gradle-wrapper.jar
    │       └── gradle-wrapper.properties
    ├── app/
    │   ├── build.gradle.kts
    │   ├── proguard-rules.pro
    │   └── src/
    │       ├── main/
    │       │   ├── AndroidManifest.xml
    │       │   ├── java/com/camai/android/
    │       │   │   ├── CAMAIApplication.kt
    │       │   │   ├── MainActivity.kt
    │       │   │   ├── navigation/
    │       │   │   │   ├── CamaiDestination.kt
    │       │   │   │   └── CamaiNavHost.kt
    │       │   │   └── ui/
    │       │   │       ├── CAMAIApp.kt
    │       │   │       ├── home/
    │       │   │       │   ├── HomeScreen.kt
    │       │   │       │   ├── HomeUiState.kt
    │       │   │       │   └── HomeViewModel.kt
    │       │   │       └── placeholder/
    │       │   │           └── PlaceholderScreen.kt
    │       │   └── res/
    │       │       ├── drawable/ic_launcher.xml
    │       │       ├── values/{colors,themes,strings}.xml
    │       │       ├── values-night/{colors,themes}.xml
    │       │       └── xml/data_extraction_rules.xml
    │       ├── debug/
    │       │   ├── AndroidManifest.xml
    │       │   └── res/xml/network_security_config.xml
    │       ├── test/java/com/camai/android/
    │       │   ├── navigation/CamaiDestinationTest.kt
    │       │   └── ui/home/HomeViewModelTest.kt
    │       └── androidTest/java/com/camai/android/
    │           └── ui/placeholder/PlaceholderScreenTest.kt
    ├── core/
    │   ├── common/
    │   │   ├── build.gradle.kts
    │   │   └── src/
    │   │       ├── main/kotlin/com/camai/core/common/result/AppResult.kt
    │   │       └── test/kotlin/com/camai/core/common/result/AppResultTest.kt
    │   ├── designsystem/
    │   │   ├── build.gradle.kts
    │   │   └── src/main/
    │   │       ├── AndroidManifest.xml
    │   │       └── java/com/camai/core/designsystem/
    │   │           ├── component/{CamaiButton,CamaiScreen}.kt
    │   │           └── theme/{CamaiTheme,Color,Shape,Spacing,Type}.kt
    │   ├── network/
    │   │   ├── build.gradle.kts
    │   │   ├── README.md
    │   │   └── src/
    │   │       ├── main/
    │   │       │   ├── AndroidManifest.xml
    │   │       │   └── java/com/camai/core/network/
    │   │       │       ├── NetworkClientFactory.kt
    │   │       │       ├── di/NetworkModule.kt
    │   │       │       ├── error/ApiErrorMapper.kt
    │   │       │       └── service/README.md
    │   │       └── test/java/com/camai/core/network/NetworkFoundationTest.kt
    │   └── camera/
    │       ├── build.gradle.kts
    │       ├── README.md
    │       └── src/main/
    │           ├── AndroidManifest.xml
    │           └── java/com/camai/core/camera/CameraMode.kt
    ├── domain/
    │   ├── build.gradle.kts
    │   ├── README.md
    │   └── src/main/kotlin/com/camai/domain/
    │       ├── repository/ConnectivityRepository.kt
    │       └── usecase/UseCase.kt
    └── data/
        ├── build.gradle.kts
        ├── README.md
        └── src/main/
            ├── AndroidManifest.xml
            └── java/com/camai/data/
                ├── di/DataModule.kt
                └── repository/ConnectivityRepositoryImpl.kt
```

### Actual Gradle Modules

| Module | Type | Responsibility | Key Source |
|---|---|---|---|
| `:app` | Android application | Application class, activity, Compose root, nav host, Home UI, placeholders, resources | `app/src/main/java/com/camai/android/` |
| `:core:common` | Kotlin JVM | `AppResult`, `AppError` | `core/common/src/main/kotlin/` |
| `:core:designsystem` | Android library | Theme, colors, type, shapes, spacing, `CamaiScreen`, `CamaiButton` | `core/designsystem/src/main/java/` |
| `:core:network` | Android library | Retrofit/OkHttp/Json factory, Hilt providers, error mapping, base URL | `core/network/src/main/java/` |
| `:core:camera` | Android library | Camera boundary placeholder (`CameraMode`) and documentation | `core/camera/src/main/java/` |
| `:domain` | Kotlin JVM | Pure repository and use-case contracts | `domain/src/main/kotlin/` |
| `:data` | Android library | Repository implementations and Hilt bindings | `data/src/main/java/` |

`mobile/shared/` is **not** a Gradle module. `mobile/ios/` does **not** exist.

### Structure Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| S-01 | High | WARNING | The entire `mobile/` tree is untracked in Git. | `git status --porcelain` shows `?? mobile/`; `git ls-files mobile` returns nothing. | Add the Android project to version control in a dedicated commit before further work. Do not combine it with unrelated backend changes. |
| S-02 | High | NOT IMPLEMENTED | `:core:camera` is included in `settings.gradle.kts` but is an empty boundary: one enum and a README, no CameraX, no controller contract, no analysis abstraction. | `core/camera/src/main/java/com/camai/core/camera/CameraMode.kt`; `core/camera/build.gradle.kts`; `core/camera/README.md`. | Keep the module, but define contracts before implementation: camera controller, preview/capture/analysis boundaries, lifecycle owner, frame analyzer. |
| S-03 | Low | WARNING | Stray literal brace directories exist and are empty. | `mobile/android/core/camera/src/{main`, `mobile/android/core/designsystem/src/main/{java`, `mobile/android/data/src/main/{java`. | Remove the stray empty directories when safe; they are repository noise and can confuse tooling/IDE import. |
| S-04 | Low | WARNING | `data/README.md` documents `remote/`, `local/`, and `mapper/` packages that do not exist. | `data/README.md`; actual source only contains `di/` and `repository/`. | Update the README to describe only implemented packages, or create the packages when the corresponding code exists. |
| S-05 | Informational | PASS | Placeholder screens are clearly separated from the implemented Home screen. | `app/.../ui/placeholder/PlaceholderScreen.kt` vs `app/.../ui/home/`; `CamaiDestination.placeholders`. | Preserve this separation when feature modules are introduced. |
| S-06 | Informational | PASS | `mobile/ios/` is absent and no cross-platform UI framework is present. | `mobile/README.md`; no `mobile/ios` directory. | Keep iOS native and separate; add it only when explicitly requested. |
| S-07 | Medium | WARNING | No feature modules exist; all UI and navigation live in `:app`. | `settings.gradle.kts` includes only `:app`, core modules, `:domain`, `:data`. | Introduce `:feature:*` modules only when each feature has real requirements; see Section 17. |

---

## 4. Actual Gradle Dependency Graph

### Declared Graph

```text
:app
├── :core:common
├── :core:designsystem
├── :domain
├── :data
│   ├── :domain
│   ├── :core:network
│   │   └── :core:common
│   └── :core:common
└── (AndroidX, Compose, Navigation, Lifecycle, Hilt, test libraries)

:core:designsystem
└── (Compose BOM, Compose UI, Material 3, material-icons-core, tooling-preview)

:core:network
├── :core:common
├── Retrofit (api)
├── OkHttp (api)
├── Retrofit Kotlin Serialization converter
├── Kotlin Serialization JSON
├── OkHttp logging interceptor
└── Hilt

:core:common
└── (no project dependencies)

:domain
└── kotlinx-coroutines-core (api)

:core:camera
└── (no project or third-party dependencies)
```

### Module-by-Module Evidence

| Module | Declared Project Dependencies | Declared External Dependencies | Evidence |
|---|---|---|---|
| `:app` | `:core:common`, `:core:designsystem`, `:domain`, `:data` | AndroidX core/lifecycle/activity/navigation, Compose BOM/UI/Material 3/icons, Hilt, JUnit, MockK, coroutines-test, AndroidX test, Espresso, Compose UI test | `app/build.gradle.kts:53-86` |
| `:core:common` | none | JUnit (test) | `core/common/build.gradle.kts` |
| `:core:designsystem` | none | Compose BOM/UI/Material 3/icons/tooling-preview (`api`), tooling (debug) | `core/designsystem/build.gradle.kts` |
| `:core:network` | `:core:common` | Retrofit/OkHttp (`api`), serialization converter, serialization JSON, logging interceptor, Hilt, test libraries | `core/network/build.gradle.kts:32-46` |
| `:core:camera` | none | none | `core/camera/build.gradle.kts` |
| `:domain` | none | coroutines-core (`api`), JUnit/coroutines-test (test) | `domain/build.gradle.kts` |
| `:data` | `:domain`, `:core:network`, `:core:common` | coroutines-android, Hilt, test libraries | `data/build.gradle.kts:22-33` |

### Direction and Cycles

- **Verified:** `:domain` has no Android, Retrofit, Room, Hilt, or data dependency. It is a pure Kotlin JVM module.
- **Verified:** `:data` depends on `:domain` and implements `ConnectivityRepository`.
- **Verified:** `:app` does not directly depend on `:core:network`. UI therefore cannot import Retrofit/OkHttp through the declared graph.
- **Verified:** `:app` does not depend on `:core:camera`; the camera module is currently unreachable from the app.
- **Verified:** No circular project dependency was found in the declared graph.
- **Verified:** `:data` uses `implementation(project(":core:network"))`, not `api`, so network classes are not exposed to `:app`'s compile classpath.
- **Historical artifact:** The generated Hilt component tree nevertheless includes `NetworkModule` and `DataModule`, and the generated singleton component contains a `ConnectivityRepositoryImpl` provider. See Section 6.

### Dependency Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| G-01 | Informational | PASS | Dependency direction is clean for the implemented slice: `app -> data -> network -> common`; `app -> domain`; `data -> domain`; no cycles. | Gradle files listed above. | Preserve this direction. |
| G-02 | Informational | PASS | `:domain` is framework-free. | `domain/build.gradle.kts`; `ConnectivityRepository.kt`; `UseCase.kt`. | Keep it Android-free; do not add Hilt/Retrofit/Room there. |
| G-03 | Medium | WARNING | `:core:camera` has no consumer and no contract. | `settings.gradle.kts`; `app/build.gradle.kts`; `core/camera/`. | Wire it only when the Smart Camera phase starts, behind a stable contract. |
| G-04 | Low | WARNING | The version catalog declares Room, DataStore, WorkManager, and CameraX entries that are not used by any module. | `gradle/libs.versions.toml:25-28,69-77`; `README.md` says intentionally unwired. | Acceptable for planning; remove if the plan changes, or keep with an explicit comment. |
| G-05 | Low | WARNING | `:data` declares test dependencies but has no test source set; `:app` declares Espresso and AndroidX test JUnit but the tests do not use Espresso APIs directly. | `data/build.gradle.kts:31-33`; `app/build.gradle.kts:83-84`; test files in Section 12. | Add tests or remove unused declarations to keep the graph honest. |
| G-06 | Informational | PASS | No duplicate dependency versions were found; versions are centralized in the catalog. | `gradle/libs.versions.toml`; module files use `libs.*`. | Continue using the catalog. |

---

## 5. Clean Architecture Assessment

### Boundary Evaluation

| Rule | Result | Evidence |
|---|---|---|
| Domain must not depend on Android/framework libraries | PASS | `domain/build.gradle.kts` is a `kotlin.jvm` module with only `kotlinx-coroutines-core` (api) and test libraries. |
| Data implements domain contracts | PASS | `ConnectivityRepositoryImpl : ConnectivityRepository`; `DataModule` binds the implementation. |
| UI must not depend directly on Retrofit/OkHttp/database implementations | PASS | `:app` depends on `:data` and `:domain`, not `:core:network`; no Retrofit/OkHttp imports in `app/src/main`. |
| Dependency direction must be inward | PASS | `app -> data -> network -> common`; `data -> domain`; `app -> domain`; no cycles. |
| Business logic must not live in Composables | PASS for the implemented slice | `HomeViewModel` owns connectivity mapping; `HomeScreen` renders `HomeUiState`. |
| Feature boundaries must be explicit | FAIL / NOT IMPLEMENTED | No `:feature:*` modules; all screens/navigation remain in `:app`. This is acceptable for a scaffold but not for the full product. |
| Domain models and use cases must exist | WARNING | Only `ConnectivityRepository` and generic `UseCase`/`NoParamsUseCase` interfaces exist. No product models, no learning/practice/camera/AI contracts. |
| Repository/data-source coordination must exist | NOT IMPLEMENTED | `:data` has only the connectivity repository; no `remote/`, `local/`, or `mapper/` code, despite README claims. |

### Assessment

The implemented slice is architecturally honest: the domain is pure, the data implementation is behind a domain interface, Hilt provides the binding, and the UI consumes an immutable `HomeUiState` from a ViewModel. That is a good foundation.

The architecture is **not yet proven at product scale**. The app has one real feature (connectivity observation), no feature modules, no product domain models, no remote/local data sources, and no offline boundary. The current structure can accept future feature modules, but it will not scale if learning, Photo Lab, practice, AI, camera, and profile screens are all added directly to `:app`.

### Clean Architecture Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| CA-01 | Informational | PASS | The domain/data/UI boundary is correct for the implemented connectivity slice. | `ConnectivityRepository.kt`, `ConnectivityRepositoryImpl.kt`, `DataModule.kt`, `HomeViewModel.kt`. | Use this as the reference pattern for all future repositories. |
| CA-02 | High | NOT IMPLEMENTED | No product domain models or repository contracts exist for auth, learning, Photo Lab, practice, AI, notes, progress, or camera. | `domain/src/main/kotlin/com/camai/domain/` contains only connectivity and generic use-case interfaces. | Add contracts only with real feature requirements; keep them independent of Retrofit/Room. |
| CA-03 | Medium | WARNING | No feature modules exist; adding all features to `:app` would violate the intended separation. | `settings.gradle.kts`; `app/src/main/java/com/camai/android/ui/`. | Introduce `:feature:*` modules per feature phase; keep `:app` as composition/navigation only. |
| CA-04 | Medium | WARNING | `:data` is missing the documented `remote/`, `local/`, and `mapper/` boundaries. | `data/README.md` vs actual `data/src/main/java/com/camai/data/`. | Create these packages only when remote/local implementations exist, and update the README to match reality. |

---

## 6. Hilt and Dependency Injection Assessment

### Required Checks

| Check | Result | Evidence |
|---|---|---|
| 1. Application class has `@HiltAndroidApp` | PASS | `app/src/main/java/com/camai/android/CAMAIApplication.kt:6`. |
| 2. Activity is configured for Hilt | PASS | `MainActivity` has `@AndroidEntryPoint`; `app/src/main/java/com/camai/android/MainActivity.kt:10`. |
| 3. Injected ViewModels are configured correctly | PASS | `HomeViewModel` has `@HiltViewModel` and `@Inject constructor`; `CamaiNavHost` uses `hiltViewModel()`; `app/.../HomeViewModel.kt:13`, `CamaiNavHost.kt:26`. |
| 4. Hilt modules are installed in appropriate components | PASS | `DataModule` and `NetworkModule` are `@InstallIn(SingletonComponent::class)`. |
| 5. App module can access data module bindings | PASS (static/generated evidence) | `:app` depends on `:data`; generated Hilt component contains `ConnectivityRepositoryImpl`. |
| 6. App-to-data Gradle dependency exists | PASS | `app/build.gradle.kts:56`. |
| 7. Missing or duplicate bindings | PASS (none found) | `DataModule` binds `ConnectivityRepositoryImpl` to `ConnectivityRepository`; no duplicate binding found in source. |
| 8. Potential runtime injection failures | NOT VERIFIED | No runtime, instrumentation, or Hilt test was run. Static graph appears complete for `HomeViewModel`. |

### Generated Artifact Evidence

The following generated files were inspected as **historical artifacts**:

- `mobile/android/app/build/generated/hilt/component_trees/debug/com/camai/android/CAMAIApplication_ComponentTreeDeps.java` includes:
  - `_com_camai_core_network_di_NetworkModule`
  - `_com_camai_data_di_DataModule`
- `mobile/android/app/build/generated/hilt/component_sources/debug/com/camai/android/CAMAIApplication_HiltComponents.java` lists both `DataModule` and `NetworkModule` in the singleton component.
- `mobile/android/app/build/generated/hilt/component_sources/debug/com/camai/android/DaggerCAMAIApplication_HiltComponents_SingletonC.java` contains a `ConnectivityRepositoryImpl` provider and injects `ApplicationContext`.

This confirms that, at the time those artifacts were generated, Hilt aggregation saw both modules and the data binding. It does **not** prove that a fresh build or runtime injection succeeds today.

### Hilt Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| H-01 | Informational | PASS | Application, activity, ViewModel, and module installation are correctly annotated. | `CAMAIApplication.kt:6`; `MainActivity.kt:10`; `HomeViewModel.kt:13`; `DataModule.kt:12`; `NetworkModule.kt:15`. | Keep this pattern. |
| H-02 | Informational | PASS | `:app -> :data` dependency is present, and generated Hilt output contains the data binding. | `app/build.gradle.kts:56`; generated `ComponentTreeDeps` and `Dagger...SingletonC`. | Keep the app-to-data dependency; do not let UI modules depend on `:core:network` directly. |
| H-03 | Medium | WARNING | `:core:network` is only an indirect dependency of `:app` (`:data` uses `implementation`). Hilt aggregation currently includes it, but direct injection of `Retrofit`/`OkHttp` into `:app` would not compile without an explicit dependency. | `data/build.gradle.kts:23`; `app/build.gradle.kts` does not list `:core:network`; generated Hilt component includes `NetworkModule`. | Keep network access inside `:data` and future feature data layers. If `:app` ever needs a network type, add an explicit dependency or a narrow domain port, not a direct Retrofit dependency. |
| H-04 | Medium | WARNING | No Hilt/DI test exists. The graph is only confirmed by generated code, not by a runtime test. | No `@HiltAndroidTest`; no DI test in `app/src/test` or `app/src/androidTest`. | Add a minimal Hilt test or instrumentation smoke test that launches the app and resolves `HomeViewModel`. |
| H-05 | Low | WARNING | `ConnectivityRepositoryImpl` is annotated `@Singleton` and also bound with `@Singleton` in `DataModule`. This is redundant, not harmful. | `ConnectivityRepositoryImpl.kt`; `DataModule.kt:16`. | Pick one scope location for clarity. |

---

## 7. Gradle and Toolchain Assessment

### Declared Versions

| Item | Version | Evidence |
|---|---|---|
| AGP | 9.5.1 | `gradle/libs.versions.toml:2` |
| Kotlin | 2.3.21 | `gradle/libs.versions.toml:3` |
| KSP | 2.3.13 | `gradle/libs.versions.toml:4` |
| Hilt | 2.60.1 | `gradle/libs.versions.toml:5` |
| Compose BOM | 2026.09.00 | `gradle/libs.versions.toml:10` |
| Navigation Compose | 2.10.2 | `gradle/libs.versions.toml:11` |
| Hilt ViewModel Compose | 1.4.0 | `gradle/libs.versions.toml:12` |
| Coroutines | 1.11.0 | `gradle/libs.versions.toml:14` |
| Kotlin Serialization | 1.12.0 | `gradle/libs.versions.toml:15` |
| Retrofit | 3.0.0 | `gradle/libs.versions.toml:16` |
| OkHttp | 5.5.1 | `gradle/libs.versions.toml:17` |
| JUnit / MockK | 4.13.2 / 1.14.12 | `gradle/libs.versions.toml:19-20` |
| Gradle wrapper | 9.9.0 | `gradle/wrapper/gradle-wrapper.properties` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 | `app/build.gradle.kts:10,14,15`; repeated consistently in library modules |
| Java compatibility | 17 | `app/build.gradle.kts:35-38`; library modules |
| Kotlin JVM target (JVM modules) | 17 | `core/common/build.gradle.kts`; `domain/build.gradle.kts` |

### Plugin Assessment

- Root `build.gradle.kts` declares all plugins with `apply false`.
- `:app` applies `android.application`, `kotlin.compose`, `ksp`, and `hilt`.
- `:core:designsystem` applies `android.library` and `kotlin.compose`.
- `:core:network`, `:data` apply `android.library`, `ksp`, and `hilt`; `:core:network` also applies `kotlin.serialization`.
- `:core:common` and `:domain` apply `kotlin.jvm`.
- No `org.jetbrains.kotlin.android` plugin is applied. The project documentation states this is intentional because AGP 9 provides built-in Kotlin support. **Assumption:** the AGP built-in Kotlin path is what produced the historical artifacts; this audit did not run Gradle to re-confirm it.

### Compatibility and Configuration Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| T-01 | Medium | WARNING | Toolchain compatibility (AGP 9.5.1 + Gradle 9.9.0 + JDK + Kotlin 2.3.21 + KSP 2.3.13 + Hilt 2.60.1) is not independently re-verified. Historical artifacts exist, but that is not proof of a fresh reproducible build. | Version catalog, wrapper, historical build outputs. | Add CI that runs `:app:assembleDebug`, unit tests, and lint with a pinned JDK; treat the version matrix as a tested contract. |
| T-02 | Medium | WARNING | No Java toolchain is declared for Android modules, and the README says the local build uses JDK 25 while targets are 17. Builds depend on the machine JDK. | `app/build.gradle.kts`; `README.md`; no `kotlin { jvmToolchain(...) }` in Android modules. | Pin a JDK 17 toolchain (or the approved JDK) in Gradle and CI; keep `compileOptions` and Kotlin JVM target aligned. |
| T-03 | Medium | WARNING | Historical lint reports warn that Kotlin 2.4.21 is available; the project intentionally pins 2.3.21. Do not upgrade blindly before verifying AGP/KSP/Hilt. | `mobile/android/app/build/reports/lint-results-debug.txt` (historical). | Establish an upgrade test matrix before bumping Kotlin. |
| T-04 | Low | WARNING | The Gradle wrapper has no `distributionSha256Sum`. | `gradle/wrapper/gradle-wrapper.properties`. | Add a checksum when the wrapper is updated. |
| T-05 | Low | WARNING | The project configures Aliyun Maven mirrors as fallbacks in both plugin and dependency repositories. | `settings.gradle.kts`. | Keep official repositories first (they are), or remove mirrors in CI to reduce supply-chain ambiguity. |
| T-06 | Low | WARNING | The wrapper sets `networkTimeout=10000` and `retries=0`. Flaky networks can fail the build. | `gradle/wrapper/gradle-wrapper.properties`. | Increase retries/timeout or rely on a populated CI cache. |
| T-07 | Low | WARNING | `buildToolsVersion` is not declared; README states Build Tools 36.0.0, but the build files do not pin it. | `app/build.gradle.kts`; `README.md`. | Pin build tools if reproducibility matters. |
| T-08 | Informational | PASS | Version catalog centralizes versions, and no duplicate hardcoded dependency versions were found. | `gradle/libs.versions.toml`; module build files. | Continue using the catalog. |
| T-09 | Informational | PASS | `RepositoriesMode.FAIL_ON_PROJECT_REPOS` is enabled. | `settings.gradle.kts`. | Keep it. |
| T-10 | Informational | PASS | `android.nonTransitiveRClass=true`, AndroidX enabled. | `gradle.properties`. | Keep. |

### Declared-but-Unused Dependencies

| Entry | Evidence | Assessment |
|---|---|---|
| Room (`room-runtime`, `room-ktx`, `room-compiler`) | `libs.versions.toml:25,69-71` | Intentionally future-phase; not wired into any module. |
| DataStore | `libs.versions.toml:26,72` | Intentionally future-phase. |
| WorkManager | `libs.versions.toml:27,73` | Intentionally future-phase. |
| CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) | `libs.versions.toml:28,74-77` | Intentionally future-phase; `:core:camera` has no dependencies. |
| Espresso | `libs.versions.toml:22,66`; `app/build.gradle.kts:84` | Declared in `androidTest` but no Espresso API is used directly. |
| AndroidX test JUnit | `libs.versions.toml:21,65`; `app/build.gradle.kts:83` | Not directly imported by the current instrumentation test. |
| Data module test libraries | `data/build.gradle.kts:31-33` | No `data/src/test` source set exists. |

---

## 8. Navigation and UI Assessment

### Routes and Start Destination

| Destination | Route | State | Evidence |
|---|---|---|---|
| Auth | `auth` | Placeholder | `CamaiDestination.kt` |
| Home | `home` | Implemented foundation (connectivity only) | `CamaiDestination.kt`; `HomeScreen.kt` |
| Smart Camera | `smart_camera` | Placeholder | `CamaiDestination.kt` |
| Learning | `learning` | Placeholder | `CamaiDestination.kt` |
| Practice | `practice` | Placeholder | `CamaiDestination.kt` |
| Photo Lab | `photo_lab` | Placeholder | `CamaiDestination.kt` |
| AI Teacher | `ai_teacher` | Placeholder | `CamaiDestination.kt` |
| Profile | `profile` | Placeholder | `CamaiDestination.kt` |

- Start destination: `Home` (`CamaiDestination.start`; `CamaiNavHost.kt:23`).
- Navigation host: single flat `NavHost` in `CamaiNavHost.kt`.
- Placeholders are generated by iterating `CamaiDestination.placeholders` (`CamaiNavHost.kt:37`).
- Back navigation on placeholders uses `popBackStack()`.

### UI Responsibilities and State

| Check | Result | Evidence |
|---|---|---|
| ViewModel owns screen state | PASS | `HomeViewModel` maps `ConnectivityRepository.observeOnline()` to `HomeUiState` via `stateIn`. |
| Lifecycle-aware collection | PASS | `collectAsStateWithLifecycle()` in `CamaiNavHost.kt:27`. |
| Business logic outside Composables | PASS for current slice | `HomeScreen` only renders state and emits destination callbacks. |
| Stable UI state model | PASS | `HomeUiState` is an immutable `data class`. |
| Loading/empty/error/offline states | PARTIAL | Only `isOnline: Boolean?` with unknown/online/offline text. No data loading/error model. |
| Placeholder separation | PASS | `ui/placeholder` vs `ui/home`. |
| Design system usage | PASS | `CamaiTheme`, `CamaiScreen`, `CamaiButton`, spacing, typography. |
| UI direct network/database access | PASS | No Retrofit/OkHttp/Room imports in `app/src/main`. |

### Navigation and UI Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| N-01 | Medium | WARNING | Routes are raw strings in a sealed class. This is safe today because routes are centralized and tested, but it is not type-safe navigation and can drift as arguments are added. | `CamaiDestination.kt`; `CamaiNavHost.kt`. | Migrate to Navigation type-safe routes or a route factory when arguments/deep links are introduced. |
| N-02 | Medium | WARNING | Single flat `NavHost` with all destinations; no nested graphs or feature-owned navigation. | `CamaiNavHost.kt:21-46`. | Introduce nested/feature nav graphs when feature modules arrive. |
| N-03 | High | NOT IMPLEMENTED | There is no auth gate. The app starts at `Home`; `Auth` is an ordinary placeholder card. | `CamaiDestination.kt:60`; `CamaiNavHost.kt:23`; `strings.xml`. | Decide guest vs authenticated start state and implement session-aware start destination before shipping account features. |
| N-04 | Low | WARNING | No deep links, saved-state contracts, or predictive-back handling. | `CamaiNavHost.kt`; `MainActivity.kt`. | Add when feature flows require them; test process death and back-stack restoration. |
| N-05 | Low | WARNING | Only one navigation/UI test exists (placeholder screen rendering). No test asserts the route table through the actual `NavHost`. | `PlaceholderScreenTest.kt`; `CamaiDestinationTest.kt`. | Add Compose navigation tests for start destination, each route, and back behavior. |
| N-06 | Low | WARNING | Design system omits several Material color roles and typography styles, so some components fall back to Material defaults. | `core/designsystem/.../theme/CamaiTheme.kt`; `Color.kt`; `Type.kt`. | Complete the design token set before visual QA. |

---

## 9. Network Architecture Assessment

### Implemented Foundation

- `NetworkClientFactory.createJson()` uses `ignoreUnknownKeys = true`, `explicitNulls = false`, `coerceInputValues = true`.
- `NetworkClientFactory.createOkHttpClient(debug)` adds `HttpLoggingInterceptor`:
  - debug: `Level.BODY`
  - release: `Level.NONE`
  - timeouts: connect 15s, read 30s, write 30s, call 60s.
- `NetworkClientFactory.createRetrofit()` requires a trailing `/` on the base URL and uses the Kotlin Serialization converter.
- `NetworkModule` provides singleton `Json`, `OkHttpClient`, and `Retrofit`.
- `ApiErrorMapper` maps `HttpException` to `AppError.Http`, `SerializationException` to `AppError.Serialization`, `IOException` to `AppError.NetworkUnavailable`, and everything else to `AppError.Unknown`.
- `safeApiCall` wraps suspend calls and rethrows cancellation.
- Base URL is generated into `core:network` `BuildConfig.API_BASE_URL` from the `camai.api.baseUrl` Gradle property.

### Not Implemented

- No `POST /lesan` request envelope.
- No Retrofit service interfaces (the `service/` package contains only a README).
- No DTOs for backend models.
- No `Authorization: Bearer` or `token` header interceptor.
- No refresh-token request, rotation handling, or authenticator.
- No `activeRoleId` injection.
- No `operationId` idempotency support.
- No cursor pagination support.
- No signed-URL/media upload support.
- No retry/backoff policy.
- No contract tests against backend fixtures.
- No Lesan structured error-code parsing.
- No use of `safeApiCall`/`AppResult` in app or data code (only tests/future infrastructure).

### Network Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| NET-01 | High | NOT IMPLEMENTED | There is no Lesan service layer, envelope, DTOs, or endpoint. The Android client cannot call the backend. | `core/network/src/main/java/com/camai/core/network/service/README.md`; `NetworkModule.kt`; no service interfaces. | Implement a Lesan envelope client and contract-driven service interfaces in `:core:network`, then map DTOs in `:data`. |
| NET-02 | High | NOT IMPLEMENTED | Authentication, token refresh, and role handling are absent. | No auth interceptor, token store, or authenticator; backend requires `Authorization`/`token` and `activeRoleId`. | Add an auth interceptor, token store, refresh authenticator, and active-role handling before authenticated features. |
| NET-03 | High | FAIL / WARNING | `ApiErrorMapper` preserves only HTTP status and a generic message; it does not parse the backend's stable error codes. | `core/network/src/main/java/com/camai/core/network/error/ApiErrorMapper.kt:12-19`; backend codes in `back/utils/throwError.ts`. | Parse the backend error envelope and map `UNAUTHORIZED`, `FORBIDDEN`, `VALIDATION_FAILED`, `QUOTA_EXCEEDED`, `DUPLICATE_OPERATION`, `AI_UNAVAILABLE`, etc. into typed `AppError` cases. |
| NET-04 | High | FAIL / WARNING | The release variant embeds the development HTTP base URL, while release builds have no cleartext exception. | `gradle.properties:15`; `core/network/build.gradle.kts:8-18`; `app/src/debug/AndroidManifest.xml:4`; no `main` network security config. | Provide build-type/environment-specific base URLs, use HTTPS for non-debug, and verify release networking with a release build. |
| NET-05 | Medium | WARNING | Debug logging uses `HttpLoggingInterceptor.Level.BODY`, which logs headers and bodies. Once auth exists, tokens and credentials can appear in Logcat. | `core/network/src/main/java/com/camai/core/network/NetworkClientFactory.kt:20-25`. | Use `BASIC`/`HEADERS` with a redacting interceptor, or a custom logger that masks `Authorization`, `token`, `refreshToken`, passwords, and signed URLs. |
| NET-06 | Medium | WARNING | `coerceInputValues = true` silently coerces invalid values (e.g., unknown enums) to defaults, which can hide backend contract drift. | `NetworkClientFactory.kt` `createJson()`. | Consider `false` for contract-sensitive DTOs, or add explicit contract tests that fail fast. |
| NET-07 | Medium | WARNING | The network foundation is generic, not Lesan-specific; it does not encode `service`/`model`/`act`/`details { set, get }`. | `NetworkClientFactory.kt`; `service/README.md`. | Add a typed envelope layer and contract tests; do not let feature code build raw maps. |
| NET-08 | Low | WARNING | No retry/backoff, no idempotency, no cursor pagination, no signed-URL strategy. | No corresponding code. | Implement these with the features that need them; follow the backend's `operationId` and sync contracts. |
| NET-09 | Informational | PASS | Timeouts and a trailing-slash base URL guard are present. | `NetworkClientFactory.kt:29-33`; `createRetrofit()`. | Keep. |
| NET-10 | Informational | PASS | Debug/release logging level is gated by `BuildConfig.DEBUG`. | `NetworkModule.kt`; `NetworkClientFactory.kt`. | Keep, but redact sensitive fields in debug. |

---

## 10. Security Assessment

### Manifest and Permissions

| Item | Result | Evidence |
|---|---|---|
| `INTERNET` permission | PASS | `app/src/main/AndroidManifest.xml:4`. |
| `ACCESS_NETWORK_STATE` permission | PASS | Declared in `data/src/main/AndroidManifest.xml:4` and merged into the app manifest. |
| Camera permission | NOT IMPLEMENTED (intentional) | No `CAMERA` permission; `core/camera/README.md` says to add it with the feature. |
| Exported activity | PASS | Only `MainActivity` is exported, as required for the launcher. |
| Backup disabled | PASS | `allowBackup=false`, `fullBackupContent=false`, `dataExtractionRules`. |
| Debug-only cleartext | PASS | `app/src/debug/res/xml/network_security_config.xml` allows only `10.0.2.2`, `localhost`, `127.0.0.1`. |
| Release cleartext | PASS by platform default | No release `networkSecurityConfig`; with `targetSdk 37`, cleartext is disabled by default. **Assumption:** platform default behavior; no release build was produced. |
| BuildConfig secrets | PASS | `BuildConfig.API_BASE_URL` only; no keys observed in Android files. |
| Debug logging of sensitive data | WARNING | `Level.BODY` in debug; see NET-05. |
| Release minification | WARNING | `isMinifyEnabled=false` in `app/build.gradle.kts:28`; ProGuard file is effectively empty. |
| Release signing | WARNING / NOT IMPLEMENTED | No signing config in `app/build.gradle.kts`. |
| ProGuard/R8 rules | WARNING | `app/proguard-rules.pro` contains only comments. |
| Certificate pinning | NOT IMPLEMENTED | No pinning configuration. |
| Secret files read | PASS | No `.env` or secret file was read during this audit. |

### Risk Classification

| Classification | Finding | Severity | Status | Recommendation |
|---|---|---|---|---|
| Current vulnerability | Debug `BODY` logging can expose credentials/tokens once auth is added. | Medium | WARNING | Redact sensitive headers/fields, or lower the debug level. |
| Current misconfiguration | Release variant uses the development HTTP base URL. | High | FAIL / WARNING | Use build-type-specific HTTPS base URLs and verify release. |
| Current hardening gap | R8/minification disabled; no signing config. | Medium | WARNING | Enable R8 and a release signing config before distributing. |
| Acceptable temporary choice | Cleartext exception for emulator/localhost in debug. | Informational | PASS | Keep it debug-only. |
| Acceptable temporary choice | No camera permission yet. | Informational | PASS | Add at point of use in the Smart Camera phase. |
| Future requirement | Secure token storage (DataStore + Android Keystore), refresh rotation, logout revocation. | High | NOT IMPLEMENTED | Implement with the auth feature. |
| Future requirement | Redaction policy for network/application logs. | Medium | NOT IMPLEMENTED | Add before auth ships. |
| Future requirement | Release R8 rules for Hilt/Retrofit/Serialization. | Medium | NOT IMPLEMENTED | Add and test release builds when minification is enabled. |
| Future requirement | Certificate pinning if required by the product security model. | Low / product decision | NOT IMPLEMENTED | Evaluate before production; do not add blindly. |

### Security Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| SEC-01 | High | FAIL / WARNING | Release base URL is the development HTTP endpoint. | `gradle.properties:15`; `core/network/build.gradle.kts:8-18`. | Introduce environment/build-type-specific base URLs and HTTPS for release. |
| SEC-02 | Medium | WARNING | Debug HTTP body logging can expose tokens and passwords. | `NetworkClientFactory.kt:20-25`. | Redact sensitive data or use a safer log level. |
| SEC-03 | Medium | WARNING | Release minification is disabled and no release signing config exists. | `app/build.gradle.kts:28-32`; `app/proguard-rules.pro`. | Enable R8/resource shrinking and configure release signing before distribution. |
| SEC-04 | Informational | PASS | Backup and data extraction are disabled/excluded. | `AndroidManifest.xml:8-9`; `res/xml/data_extraction_rules.xml`. | Keep. |
| SEC-05 | Informational | PASS | Debug cleartext is restricted to emulator/localhost domains. | `app/src/debug/res/xml/network_security_config.xml`. | Keep; add release HTTPS configuration. |
| SEC-06 | High | NOT IMPLEMENTED | No secure token storage or session revocation exists. | No token store; no auth feature. | Implement Keystore-backed token storage and refresh/logout with the auth feature. |

---

## 11. Camera Architecture Assessment

### Current State

- `:core:camera` exists in `settings.gradle.kts`.
- Its build file applies only `android.library`; it declares **no CameraX dependencies**.
- Its only Kotlin code is `CameraMode` with `PREVIEW`, `PHOTO_CAPTURE`, and `FRAME_ANALYSIS`.
- Its manifest is empty.
- The app does not depend on `:core:camera`.
- No camera permission is declared.
- `core/camera/README.md` documents future responsibilities and integration rules.

### Capability Matrix

| Capability | Status | Evidence / Explanation |
|---|---|---|
| CameraX preview | NOT IMPLEMENTED | No CameraX dependency; no `Preview`/`PreviewView`/`SurfaceProvider`. |
| Photo capture | NOT IMPLEMENTED | No `ImageCapture`; no capture contract. |
| Image analysis | NOT IMPLEMENTED | No `ImageAnalysis`; no `ImageProxy` handling. |
| Frame processing | NOT IMPLEMENTED | No frame sampler or processing pipeline. |
| Composition guidance | NOT IMPLEMENTED | No analyzer or guidance model. |
| AI-assisted recommendations | NOT IMPLEMENTED | No on-device inference or backend AI integration. |
| Camera lifecycle management | NOT IMPLEMENTED | No `LifecycleOwner` binding; no release/cleanup logic. |
| Separation between camera infrastructure and UI | PARTIAL | A module boundary exists, but there is no controller/analyzer contract and no consumer. |
| Camera permission handling | NOT IMPLEMENTED | No `CAMERA` permission; intentional per README. |
| Device capability handling | NOT IMPLEMENTED | No capability checks or fallbacks. |

### Camera Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| CAM-01 | High | NOT IMPLEMENTED | The camera feature is a placeholder, not an implementation. The core product capability is absent. | `core/camera/src/main/java/com/camai/core/camera/CameraMode.kt`; `core/camera/build.gradle.kts`; `app/build.gradle.kts` (no `:core:camera` dependency). | Define a camera controller/analyzer contract in `:core:camera`, then add CameraX behind it when the Smart Camera phase starts. |
| CAM-02 | Medium | WARNING | `CameraMode` alone does not define lifecycle, threading, backpressure, or frame ownership. | `CameraMode.kt`. | Add contracts for lifecycle binding, executor/analyzer backpressure, and frame disposal before implementation. |
| CAM-03 | Informational | PASS | The README already states that preview analysis should stay on-device and preview should not be uploaded. | `core/camera/README.md`. | Keep this privacy rule; enforce it in code review. |
| CAM-04 | Informational | PASS | CameraX versions are centralized in the catalog but not wired. | `libs.versions.toml:28,74-77`. | Add them only in `:core:camera` when implementing. |
| CAM-05 | Medium | NOT IMPLEMENTED | `:app` has no dependency on `:core:camera`, so no screen can use the module yet. | `app/build.gradle.kts:53-56`. | Add the dependency through a feature module, not directly through UI code that depends on CameraX types. |

---

## 12. Testing Assessment

### Test Inventory

| Test File | Module | Type | Count | What It Covers |
|---|---|---|---|---|
| `core/common/src/test/.../AppResultTest.kt` | `:core:common` | Unit | 3 | `AppResult.Success`, `Failure`, `AppError.Http` |
| `core/network/src/test/.../NetworkFoundationTest.kt` | `:core:network` | Unit | 2 | Retrofit decoding via MockWebServer; HTTP 500 mapping through `safeApiCall` |
| `app/src/test/.../HomeViewModelTest.kt` | `:app` | Unit | 2 | Online/offline state mapping from `ConnectivityRepository` |
| `app/src/test/.../CamaiDestinationTest.kt` | `:app` | Unit | 3 | Unique routes, start destination, expected route set |
| `app/src/androidTest/.../PlaceholderScreenTest.kt` | `:app` | Instrumentation | 1 | Placeholder title/description rendering |

### Historical Results

| Artifact | Historical Result | Status |
|---|---|---|
| `mobile/android/*/build/test-results/**/*.xml` | 10 unit tests, 0 failures, 0 errors | Historical artifact only; not re-run. |
| `mobile/android/app/build/outputs/androidTest-results/connected/debug/TEST-CAMAI_Pixel(AVD) - 16.xml` | 1 instrumentation test, 0 failures, 0 errors | Historical artifact only; not re-run. |

The initial structure report claims successful `assembleDebug`, tests, lint, install, and launch. This audit **did not** reproduce those results and does not present them as freshly verified.

### Coverage Assessment

| Architectural Boundary | Coverage | Assessment |
|---|---|---|
| Pure result types | Good | `AppResultTest`. |
| Network decoding/HTTP error mapping | Partial | MockWebServer success/HTTP 500 only; no structured error body, timeout, or serialization-failure test. |
| ViewModel state mapping | Good for connectivity | `HomeViewModelTest`. |
| Navigation route table | Good | `CamaiDestinationTest`. |
| Compose placeholder UI | Minimal | One instrumentation test. |
| Repository implementation | None | No test for `ConnectivityRepositoryImpl`. |
| Hilt graph | None | No `@HiltAndroidTest` or DI smoke test. |
| Lesan envelope/contract | None | No service layer exists. |
| Auth/token refresh | None | Not implemented. |
| Camera | None | Not implemented. |
| Offline/outbox/sync | None | Not implemented. |
| Security/manifest/release config | None | No tests. |
| Navigation integration | None | No `NavHost` test. |

### Testing Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| TEST-01 | Medium | WARNING | The two most important new architectural boundaries for the next phase — Hilt graph and Lesan contract — have no tests. | Test inventory above. | Add a Hilt smoke test and contract tests with fixtures verified from `back/`. |
| TEST-02 | Medium | WARNING | `:data` has no test source set despite declaring JUnit/MockK/coroutines-test. | `data/build.gradle.kts:31-33`; no `data/src/test`. | Add repository tests, especially for connectivity and future remote/local data sources. |
| TEST-03 | Medium | WARNING | No error-body/error-code test. The network test only covers HTTP 500. | `NetworkFoundationTest.kt`. | Add tests for the Lesan error envelope and each stable backend error code. |
| TEST-04 | Low | WARNING | No navigation integration test and no UI test beyond the placeholder. | Test inventory. | Add Compose navigation tests and a Home screen test with a fake repository. |
| TEST-05 | Medium | WARNING | No Android CI workflow. Only the backend has CI. | `.github/workflows/backend.yml`; no Android workflow. | Add an Android workflow for assemble, unit tests, and lint; add instrumentation on an emulator later. |
| TEST-06 | Low | WARNING | Unused test dependencies remain in modules without tests. | `data/build.gradle.kts`; `app/build.gradle.kts:83-84`. | Clean up when tests are added or dependencies are pruned. |

---

## 13. Backend Integration Readiness

### Verified Backend Contract Facts

The following facts were verified in backend source/documentation and are relevant to the Android client:

| Backend Fact | Evidence |
|---|---|
| API runs on port `1405` by default. | `back/mod.ts` (`APP_PORT` default `1405`). |
| Calls are `POST /lesan` with `service`, `model`, `act`, and `details { set, get }`. | `back/AGENTS.md`; master specification section 14.5. |
| Access token can be sent as `Authorization: Bearer <token>` or the `token` header. | `back/utils/setToken.ts`. |
| Protected acts require `activeRoleId` in `details.set`. | `back/utils/grantAccess.ts`; `back/utils/activeRole.ts`. |
| Login returns `token`, `refreshToken`, and `user`. | `back/src/user/login/login.fn.ts`. |
| Refresh token format is `<sessionId>.<secret>`; refresh rotates the session and reuse revokes the user's sessions. | `back/src/session/shared.ts`; `back/src/session/refresh/refresh.fn.ts`. |
| Stable error codes exist with status mapping. | `back/utils/throwError.ts` (`UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `VALIDATION_FAILED`, `PUBLISHED_IMMUTABLE`, `QUOTA_EXCEEDED`, `DUPLICATE_OPERATION`, `AI_UNAVAILABLE`, `MEDIA_UPLOAD_FAILED`). |
| Idempotent writes use `operationId` in note acts. | `back/AGENTS.md` act example. |
| Cursor pagination and signed media URLs exist. | `back/utils/pagination.ts`; `back/utils/signedUrl.ts`; `mobile/shared/README.md`. |
| Sync endpoints `sync.push` and `sync.pull` exist. | `back/src/sync/`; `back/src/mod.ts`. |
| `getMe` requires an authenticated user and `activeRoleId`. | `back/src/user/getMe/getMe.fn.ts`; `getMe.val.ts`. |

### Android Readiness Gap

| Contract Area | Android Status | Evidence |
|---|---|---|
| `POST /lesan` envelope | NOT IMPLEMENTED | `core/network/.../service/README.md` only. |
| Service interfaces per backend domain | NOT IMPLEMENTED | No `service/*.kt`. |
| Request/response DTOs | NOT IMPLEMENTED | No DTO packages. |
| `Authorization`/`token` header | NOT IMPLEMENTED | No interceptor. |
| Access-token expiry handling | NOT IMPLEMENTED | No authenticator/refresh flow. |
| Refresh-token rotation | NOT IMPLEMENTED | No token store or refresh call. |
| `activeRoleId` | NOT IMPLEMENTED | No auth/session model. |
| `operationId` idempotency | NOT IMPLEMENTED | No request builder or outbox. |
| Cursor pagination | NOT IMPLEMENTED | No pagination models. |
| Signed media URLs | NOT IMPLEMENTED | No media client. |
| `sync.push`/`sync.pull` | NOT IMPLEMENTED | No sync client/outbox. |
| Structured error codes | PARTIAL / FAIL | `ApiErrorMapper` maps HTTP status only. |
| Contract fixtures | NOT IMPLEMENTED | `mobile/shared` has only a README. |
| Integration tests against backend | NOT IMPLEMENTED | No backend contract tests on Android. |

### Backend Integration Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| BE-01 | High | NOT IMPLEMENTED | The Android client cannot call the backend. There is no Lesan service/envelope/DTO layer. | Backend contract facts above; Android `service/` README only. | Implement the Lesan envelope and auth-aware service layer first. |
| BE-02 | High | NOT IMPLEMENTED | The client cannot authenticate or refresh sessions, so no protected act can succeed. | No auth feature; no token store; no interceptor; backend requires token + `activeRoleId`. | Implement login, token storage, refresh rotation, logout, and active-role selection. |
| BE-03 | High | FAIL / WARNING | Backend error codes are not mapped to Android error types. | `ApiErrorMapper.kt`; `back/utils/throwError.ts`. | Add typed error mapping and tests for each code. |
| BE-04 | Medium | WARNING | `mobile/shared/` contains only a README; there are no API examples, JSON fixtures, or contract tests. | `mobile/shared/README.md`. | Add verified request/response examples and shared fixtures before feature work. |
| BE-05 | Low | WARNING | The backend `AGENTS.md` still says the mobile client has not started, while `mobile/` now exists. | `back/AGENTS.md`; `mobile/`. | Update backend documentation when mobile work is explicitly approved; do not change backend code as part of this audit. |
| BE-06 | Informational | PASS | The default base URL port (`1405`) matches the backend default. | `gradle.properties:15`; `back/mod.ts`. | Keep, but make it build-type-specific. |

---

## 14. iOS Independence Assessment

### Current Strategy

- `mobile/README.md` states that Android and iOS are independent native applications.
- No Kotlin Multiplatform, Flutter, React Native, or shared UI framework is present.
- `mobile/shared/` is documentation-only and is not a Gradle module.
- `mobile/ios/` does not exist, as required by the current phase.

### Assessment

| Check | Result | Evidence |
|---|---|---|
| No cross-platform UI framework | PASS | `mobile/README.md`; Gradle settings contain only Android/JVM modules. |
| Android does not contain iOS-specific code | PASS | No iOS source or Xcode project. |
| Shared area is documentation-only | PASS | `mobile/shared/README.md`; not included in `settings.gradle.kts`. |
| Shared contracts are machine-readable | FAIL / NOT IMPLEMENTED | No OpenAPI/JSON schema/fixtures; only prose in README. |
| Domain code is portable to iOS | PARTIAL | `:domain` is JVM Kotlin, not Kotlin Multiplatform. It is conceptually portable but not source-shared. This is consistent with the stated strategy. |
| Backend remains the source of truth | PASS | `mobile/README.md`; `mobile/shared/README.md`. |

### iOS Findings

| ID | Severity | Status | Finding | Evidence | Recommendation |
|---|---|---|---|---|---|
| IOS-01 | Informational | PASS | The repository-level independence strategy is sound: no shared UI framework, no iOS project, documentation-only shared area. | `mobile/README.md`; `mobile/shared/README.md`. | Keep native iOS independent. |
| IOS-02 | Medium | WARNING | There are no shared API contracts or fixtures, so Android and future iOS can drift. | `mobile/shared/README.md` only. | Add OpenAPI/JSON schema/fixtures, auth sequence diagrams, and sync/error matrices before iOS starts. |
| IOS-03 | Informational | PASS | `mobile/ios/` is absent as required. | Directory listing. | Create it only when explicitly requested. |

---

## 15. Critical Findings

### Critical Severity

**No Critical (P0) code-level defect was confirmed.** The Hilt graph, module direction, manifest merge, and current app bootstrap are structurally sound. The highest-risk issues are High severity because they block the product or create serious operational risk.

### High-Severity Findings

| ID | Status | Finding | Exact Evidence | Explanation | Recommendation |
|---|---|---|---|---|---|
| H-01 | WARNING | The Android source tree is entirely untracked in Git. | `git status --porcelain` shows `?? mobile/`; `git ls-files mobile` is empty. | A lost working copy or `git clean` could destroy all Android work. There is no reviewable baseline. | Add `mobile/` to version control in a dedicated commit. Do not bundle it with unrelated backend changes. |
| H-02 | NOT IMPLEMENTED | No Lesan-aware backend client exists. | `core/network/src/main/java/com/camai/core/network/service/README.md`; no service interfaces or DTOs. | The app cannot call `POST /lesan`, so no product feature can use the backend. | Implement the envelope, service interfaces, DTOs, and contract tests in `:core:network`/`:data`. |
| H-03 | NOT IMPLEMENTED | No authentication, token storage, or refresh flow. | `CamaiDestination.Auth` is a placeholder; no token store; no interceptor; backend requires token + `activeRoleId`. | No authenticated act can succeed; session recovery is impossible. | Implement auth, Keystore-backed token storage, refresh rotation, logout, and active-role handling. |
| H-04 | FAIL / WARNING | Release builds embed the development HTTP base URL while release cleartext is disabled. | `gradle.properties:15`; `core/network/build.gradle.kts:8-18`; `app/src/debug/AndroidManifest.xml:4`; no release network security config. | When real networking is added, release builds will fail to connect. | Add build-type/environment base URLs, HTTPS for release, and a verified release network security policy. |
| H-05 | NOT IMPLEMENTED | Offline-first persistence and outbox sync are absent. | No Room/DataStore usage; catalog entries only; `:data` has only connectivity. | The master specification requires offline content, progress, notes, and sync. | Add Room/DataStore, an outbox, WorkManager, and `sync.push`/`sync.pull` integration in the appropriate phase. |
| H-06 | FAIL / WARNING | Backend error codes are lost in Android error mapping. | `ApiErrorMapper.kt:12-19`; `back/utils/throwError.ts`. | The app cannot distinguish auth failure, validation failure, quota, duplicate operation, or AI unavailability. | Parse the Lesan error envelope into typed `AppError` cases and test each code. |
| H-07 | NOT IMPLEMENTED | CameraX is not implemented; the camera module is an enum plus README. | `CameraMode.kt`; `core/camera/build.gradle.kts`; no camera permission; app does not depend on `:core:camera`. | Smart Camera, a core CAMAI capability, cannot function. | Define camera contracts now; add CameraX behind them in the Smart Camera phase. |

### Medium-Severity Findings

| ID | Status | Finding | Exact Evidence | Explanation | Recommendation |
|---|---|---|---|---|---|
| M-01 | WARNING | No Android CI workflow. | `.github/workflows/backend.yml` exists; no Android workflow. | Regressions in build/test/lint are not gated. | Add assemble, unit test, and lint jobs; add instrumentation later. |
| M-02 | WARNING | Debug network logging uses `BODY` and can expose credentials. | `NetworkClientFactory.kt:20-25`. | Tokens/passwords in request bodies and headers can appear in Logcat after auth is added. | Redact sensitive fields or use a safer logging level. |
| M-03 | WARNING | Release minification and signing are not configured. | `app/build.gradle.kts:28-32`; `app/proguard-rules.pro`. | The release artifact is not production-ready or hardened. | Enable R8/resource shrinking and configure release signing before distribution. |
| M-04 | WARNING | Toolchain is not pinned and compatibility is not re-verified. | Version catalog; wrapper; README; no Java toolchain. | Build reproducibility depends on the machine JDK and an unverified version matrix. | Pin JDK 17 (or approved JDK), run CI on the pinned toolchain, and verify AGP/Kotlin/KSP/Hilt together. |
| M-05 | WARNING | Important architectural boundaries are untested. | Test inventory in Section 12. | Hilt, data repository, Lesan contract, auth, camera, offline, and release config have no tests. | Add boundary-focused tests before each feature. |
| M-06 | WARNING | Navigation is a single flat string-route host. | `CamaiDestination.kt`; `CamaiNavHost.kt`. | It will be hard to scale to feature modules, nested flows, and arguments. | Introduce feature nav graphs and typed routes when arguments appear. |
| M-07 | WARNING | `mobile/shared` has no machine-readable contracts or fixtures. | `mobile/shared/README.md`. | Android and future iOS can diverge from the backend. | Add verified request/response examples, JSON fixtures, and error/auth matrices. |
| M-08 | WARNING | No Hilt/DI test or runtime injection proof. | No `@HiltAndroidTest`; generated artifacts only. | A future binding change could fail at runtime. | Add a Hilt smoke test and a repository binding test. |

### Low-Severity Findings

| ID | Status | Finding | Exact Evidence | Recommendation |
|---|---|---|---|---|
| L-01 | WARNING | `data/README.md` documents packages that do not exist. | `data/README.md`; actual `data/src/main/java/com/camai/data/`. | Update the README to match implemented packages. |
| L-02 | WARNING | Empty literal brace directories exist. | `core/camera/src/{main`; `core/designsystem/src/main/{java`; `data/src/main/{java`. | Remove them when safe. |
| L-03 | WARNING | Several future/test dependencies are declared but unused. | `libs.versions.toml`; `data/build.gradle.kts`; `app/build.gradle.kts:83-84`. | Remove or document them. |
| L-04 | WARNING | Gradle wrapper has no checksum; mirrors are configured. | `gradle-wrapper.properties`; `settings.gradle.kts`. | Add a checksum; keep official repositories first in CI. |
| L-05 | WARNING | Design system token coverage is incomplete. | `CamaiTheme.kt`; `Color.kt`; `Type.kt`. | Complete the token set before visual QA. |
| L-06 | WARNING | Home UI has no loading/error state beyond connectivity. | `HomeUiState.kt`; `HomeScreen.kt`. | Add a state model when real data loading begins. |

---

## 16. Recommended Improvements

The following are recommendations only. Nothing was implemented.

### P0 — Repository and Build Safety (before any feature work)

1. **Put `mobile/` under version control.** The entire Android project is untracked. Create a baseline commit so changes are reviewable and recoverable.
2. **Add Android CI.** Run `:app:assembleDebug`, unit tests, and lint on every push/PR touching `mobile/android/**`.
3. **Pin the toolchain.** Declare a JDK toolchain (17 or the approved version), verify AGP/Gradle/Kotlin/KSP/Hilt compatibility in CI, and add a wrapper checksum.
4. **Fix release configuration.** Add build-type/environment-specific base URLs; require HTTPS outside debug; verify release networking and cleartext policy.
5. **Harden debug logging.** Redact `Authorization`, `token`, `refreshToken`, passwords, and signed URLs before auth is implemented.

### P1 — Backend Contract and Authentication

6. **Implement the Lesan envelope.** Add a typed `LesanRequest`/`LesanResponse` layer in `:core:network` using `service`, `model`, `act`, and `details { set, get }`.
7. **Add service interfaces and DTOs.** Keep DTOs in `:data` (or a dedicated remote package), map them to domain models before crossing into `:domain`.
8. **Implement auth and token lifecycle.** Login, register, refresh rotation, logout, secure token storage (DataStore + Android Keystore), and `activeRoleId` handling.
9. **Map structured backend errors.** Parse the backend error body and expose typed `AppError` cases for `UNAUTHORIZED`, `FORBIDDEN`, `VALIDATION_FAILED`, `PUBLISHED_IMMUTABLE`, `QUOTA_EXCEEDED`, `DUPLICATE_OPERATION`, and `AI_UNAVAILABLE`.
10. **Add contract tests.** Use fixtures verified from `back/`; do not invent endpoint shapes. Put shared examples in `mobile/shared/`.
11. **Add a Hilt smoke test.** Verify the application component and `HomeViewModel` resolve at runtime.

### P2 — Product Foundation

12. **Add Room and DataStore** with a clear ownership boundary in `:data`/`:core:database`/`:core:datastore`.
13. **Add an offline outbox and WorkManager sync** for notes, progress, and practice evidence; follow `operationId` idempotency and `sync.push`/`sync.pull`.
14. **Introduce feature modules** (`:feature:auth`, `:feature:home`, `:feature:smartcamera`, `:feature:learning`, `:feature:practice`, `:feature:photolab`, `:feature:aiteacher`, `:feature:profile`) only when each has real requirements.
15. **Define camera contracts** in `:core:camera` before adding CameraX: controller, preview/capture/analysis boundaries, lifecycle binding, frame analyzer, backpressure, and capability checks.
16. **Complete the design system** token set and add component tests.

### P3 — Quality and Release

17. **Add navigation and UI tests**, including start destination, route rendering, back behavior, and Home screen states.
18. **Add security/release tests**: manifest permission assertions, cleartext policy, release base URL, log redaction, and R8 release smoke tests.
19. **Clean up repository hygiene**: remove empty brace directories, align READMEs with actual packages, and remove or document unused dependencies.
20. **Plan iOS only after the backend contract is frozen** and shared fixtures exist.

---

## 17. Prioritized Development Roadmap

This sequence respects the master specification's recommended order while accounting for the current state.

| Phase | Goal | Key Work | Exit Criteria |
|---|---|---|---|
| 0. Repository and build safety | Make the Android project safe to change | Track `mobile/`; add CI; pin JDK/toolchain; add wrapper checksum; fix release base URL; redact debug logs | CI is green on a clean checkout; release URL policy is explicit; `mobile/` is tracked. |
| 1. Backend contract foundation | Make Lesan callable | Envelope, service interfaces, DTOs, auth interceptor, structured error mapping, contract tests, shared fixtures | A contract test can call a recorded/fixture Lesan endpoint and map success/error correctly. |
| 2. Account and session | Authenticated app | Register/login, token storage, refresh rotation, logout, active role, auth gate | Login → refresh → logout works against a verified contract; tokens are not logged or backed up. |
| 3. Learning read-only | First real content flow | Learning path/course/module/lesson contracts, remote data source, local cache, resume state | Cached lessons can be opened offline; resume state is persisted and restored. |
| 4. Photo Lab engine | Core learning interaction | Deterministic lab engine and scene models; exposure/DOF/focal-length behavior | Lab state changes produce deterministic, testable outcomes matching the specification. |
| 5. Practice and media | Real-world loop | Practice assignment/submission, image upload, signed URLs, retry/outbox | A submission uploads, retries safely, and is visible in progress/history. |
| 6. Notes and progress | Learner continuity | Notes, progress, skill evidence, achievements, recommendations | Notes and progress survive offline/online transitions and are idempotent. |
| 7. AI review | Asynchronous critique | AI review request/status, polling or sync, quota/error UX, signed media access | AI review states are represented and recover from `AI_UNAVAILABLE`/`QUOTA_EXCEEDED`. |
| 8. Offline synchronization | Full offline-first behavior | Outbox, conflict rules, `sync.push`/`sync.pull`, WorkManager, retry/backoff | Duplicate push is idempotent; offline notes/progress merge correctly. |
| 9. Smart Camera | Core camera experience | CameraX behind `:core:camera`, permission, preview/capture/analysis, on-device guidance, lifecycle | Camera preview works on supported devices; analysis stays on-device; lifecycle releases resources. |
| 10. Hardening and release | Production readiness | R8/signing, security review, performance, accessibility, device QA, release smoke tests | Release build passes security/QA gates; no cleartext or token leakage. |
| 11. Native iOS | Independent client | Swift/SwiftUI/AVFoundation, shared contracts/fixtures | Only after explicit approval and a frozen backend contract. |

---

## 18. Final Architecture Verdict

**Verdict: a sound scaffold, not a product-ready application.**

The Android project gets the foundational architecture right:

- `:domain` is genuinely Android-free.
- `:data` implements a domain contract and is wired through Hilt.
- `:app` does not depend directly on Retrofit/OkHttp.
- Hilt entry points and bindings are correctly annotated, and generated artifacts show the data/network modules were aggregated.
- The version catalog is centralized.
- Placeholders are clearly separated from implemented code.
- The debug/release cleartext split is a good baseline.
- The iOS independence strategy is coherent: native clients, documentation-only shared area, no shared UI framework.

The project is not ready for:

- Backend integration (no Lesan client, auth, refresh, or error-code mapping).
- Offline-first product behavior (no Room/DataStore/outbox/sync).
- Camera (only an enum).
- Production release (HTTP dev URL, no R8, no signing).
- Confident regression protection (no Android CI, no Hilt/contract/repository tests).

If the next phase starts with the backend contract and auth layer, the existing structure is a reasonable base. If feature work starts before that, the project will accumulate UI and data code without a verified API contract, and the clean boundaries will erode.

**Most important next step:** track `mobile/` in Git and add Android CI, then implement the Lesan envelope plus auth/token-refresh and typed error mapping with contract tests.

---

## 19. Files Inspected

### Android Project Configuration and Documentation

- `mobile/README.md`
- `mobile/shared/README.md`
- `mobile/android/README.md`
- `mobile/android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md`
- `mobile/android/settings.gradle.kts`
- `mobile/android/build.gradle.kts`
- `mobile/android/gradle.properties`
- `mobile/android/gradle/libs.versions.toml`
- `mobile/android/gradle/wrapper/gradle-wrapper.properties`
- `mobile/android/gradlew` (permissions inspected)
- `mobile/android/gradlew.bat`
- `mobile/android/.gitignore`

### App Module

- `mobile/android/app/build.gradle.kts`
- `mobile/android/app/proguard-rules.pro`
- `mobile/android/app/src/main/AndroidManifest.xml`
- `mobile/android/app/src/debug/AndroidManifest.xml`
- `mobile/android/app/src/debug/res/xml/network_security_config.xml`
- `mobile/android/app/src/main/res/xml/data_extraction_rules.xml`
- `mobile/android/app/src/main/res/values/strings.xml`
- `mobile/android/app/src/main/res/values/themes.xml`
- `mobile/android/app/src/main/res/values-night/themes.xml`
- `mobile/android/app/src/main/res/values/colors.xml`
- `mobile/android/app/src/main/res/values-night/colors.xml`
- `mobile/android/app/src/main/res/drawable/ic_launcher.xml`
- `mobile/android/app/src/main/java/com/camai/android/CAMAIApplication.kt`
- `mobile/android/app/src/main/java/com/camai/android/MainActivity.kt`
- `mobile/android/app/src/main/java/com/camai/android/navigation/CamaiDestination.kt`
- `mobile/android/app/src/main/java/com/camai/android/navigation/CamaiNavHost.kt`
- `mobile/android/app/src/main/java/com/camai/android/ui/CAMAIApp.kt`
- `mobile/android/app/src/main/java/com/camai/android/ui/home/HomeScreen.kt`
- `mobile/android/app/src/main/java/com/camai/android/ui/home/HomeUiState.kt`
- `mobile/android/app/src/main/java/com/camai/android/ui/home/HomeViewModel.kt`
- `mobile/android/app/src/main/java/com/camai/android/ui/placeholder/PlaceholderScreen.kt`
- `mobile/android/app/src/test/java/com/camai/android/navigation/CamaiDestinationTest.kt`
- `mobile/android/app/src/test/java/com/camai/android/ui/home/HomeViewModelTest.kt`
- `mobile/android/app/src/androidTest/java/com/camai/android/ui/placeholder/PlaceholderScreenTest.kt`

### Core Modules

- `mobile/android/core/common/build.gradle.kts`
- `mobile/android/core/common/src/main/kotlin/com/camai/core/common/result/AppResult.kt`
- `mobile/android/core/common/src/test/kotlin/com/camai/core/common/result/AppResultTest.kt`
- `mobile/android/core/designsystem/build.gradle.kts`
- `mobile/android/core/designsystem/src/main/AndroidManifest.xml`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/component/CamaiButton.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/component/CamaiScreen.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/theme/CamaiTheme.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/theme/Color.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/theme/Shape.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/theme/Spacing.kt`
- `mobile/android/core/designsystem/src/main/java/com/camai/core/designsystem/theme/Type.kt`
- `mobile/android/core/network/build.gradle.kts`
- `mobile/android/core/network/README.md`
- `mobile/android/core/network/src/main/AndroidManifest.xml`
- `mobile/android/core/network/src/main/java/com/camai/core/network/NetworkClientFactory.kt`
- `mobile/android/core/network/src/main/java/com/camai/core/network/di/NetworkModule.kt`
- `mobile/android/core/network/src/main/java/com/camai/core/network/error/ApiErrorMapper.kt`
- `mobile/android/core/network/src/main/java/com/camai/core/network/service/README.md`
- `mobile/android/core/network/src/test/java/com/camai/core/network/NetworkFoundationTest.kt`
- `mobile/android/core/camera/build.gradle.kts`
- `mobile/android/core/camera/README.md`
- `mobile/android/core/camera/src/main/AndroidManifest.xml`
- `mobile/android/core/camera/src/main/java/com/camai/core/camera/CameraMode.kt`

### Domain and Data Modules

- `mobile/android/domain/build.gradle.kts`
- `mobile/android/domain/README.md`
- `mobile/android/domain/src/main/kotlin/com/camai/domain/repository/ConnectivityRepository.kt`
- `mobile/android/domain/src/main/kotlin/com/camai/domain/usecase/UseCase.kt`
- `mobile/android/data/build.gradle.kts`
- `mobile/android/data/README.md`
- `mobile/android/data/src/main/AndroidManifest.xml`
- `mobile/android/data/src/main/java/com/camai/data/di/DataModule.kt`
- `mobile/android/data/src/main/java/com/camai/data/repository/ConnectivityRepositoryImpl.kt`

### Generated Artifacts Inspected as Historical Evidence

- `mobile/android/app/build/generated/hilt/component_trees/debug/com/camai/android/CAMAIApplication_ComponentTreeDeps.java`
- `mobile/android/app/build/generated/hilt/component_sources/debug/com/camai/android/CAMAIApplication_HiltComponents.java`
- `mobile/android/app/build/generated/hilt/component_sources/debug/com/camai/android/DaggerCAMAIApplication_HiltComponents_SingletonC.java`
- `mobile/android/app/build/generated/ksp/debug/java/...` (Hilt ViewModel/activity generated files, as needed)
- `mobile/android/core/network/build/generated/source/buildConfig/debug/com/camai/core/network/BuildConfig.java`
- `mobile/android/app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml`
- `mobile/android/app/build/intermediates/merged_manifests/debug/processDebugManifest/AndroidManifest.xml`
- `mobile/android/app/build/reports/lint-results-debug.txt`
- `mobile/android/core/network/build/reports/lint-results-debug.txt`
- `mobile/android/core/camera/build/reports/lint-results-debug.txt`
- `mobile/android/core/designsystem/build/reports/lint-results-debug.txt`
- `mobile/android/app/build/test-results/testDebugUnitTest/*.xml`
- `mobile/android/core/common/build/test-results/test/*.xml`
- `mobile/android/core/network/build/test-results/testDebugUnitTest/*.xml`
- `mobile/android/app/build/outputs/androidTest-results/connected/debug/TEST-CAMAI_Pixel(AVD) - 16.xml`

### Backend and Specification Files Inspected for Integration Assessment

- `back/AGENTS.md`
- `back/mod.ts`
- `back/src/mod.ts`
- `back/utils/setToken.ts`
- `back/utils/setUser.ts`
- `back/utils/throwError.ts`
- `back/utils/grantAccess.ts`
- `back/utils/activeRole.ts`
- `back/utils/requestId.ts`
- `back/src/user/login/login.fn.ts`
- `back/src/user/login/login.val.ts`
- `back/src/user/getMe/getMe.fn.ts`
- `back/src/user/getMe/getMe.val.ts`
- `back/src/session/mod.ts`
- `back/src/session/shared.ts`
- `back/src/session/refresh/refresh.fn.ts`
- `back/src/session/refresh/refresh.val.ts`
- `back/src/session/logout/logout.fn.ts`
- `back/src/session/logout/logout.val.ts`
- `back/models/user.ts`
- `back/models/session.ts`
- `docs/CAMAI_Complete_Master_Specification_v4_1_Lesan_EN.md` (relevant sections)
- `docs/CAMAI_Current_Project_Status_and_Development_Handoff.md` (relevant sections)
- `.github/workflows/backend.yml`
- `.gitignore`

---

## 20. Audit Limitations

- **No fresh build or test execution.** No Gradle build, unit test, instrumentation test, lint run, or Android Studio sync was performed. Historical build artifacts and test/lint reports were inspected but are not presented as newly verified results.
- **No runtime verification.** The app was not launched; no emulator or physical device was used. Hilt correctness is based on source and generated artifacts, not runtime proof.
- **No backend or database interaction.** The backend was not run, MongoDB was not accessed, and no API call was made.
- **No iOS inspection.** `mobile/ios/` does not exist; the iOS strategy was assessed from documentation only.
- **Toolchain compatibility was not independently verified.** AGP 9.5.1, Gradle 9.9.0, Kotlin 2.3.21, KSP 2.3.13, Hilt 2.60.1, Compose BOM 2026.09.00, and the local JDK were not exercised together. Historical artifacts suggest a successful build at some point, but that is not proof of current reproducibility.
- **No dependency source inspection.** Third-party libraries were assessed from declarations and usage, not by reading their artifacts.
- **No security penetration test.** The security section is a configuration and code review, not a dynamic assessment.
- **Some platform behavior is an assumption.** For example, release cleartext being disabled is based on `targetSdk 37` platform behavior; no release APK was built or tested.
- **Backend inspection was targeted.** Only contract-relevant backend files were read; this was not a full backend audit.
- **No secrets were read.** `.env`/`.env.backend` and secret values were not inspected.
- **Git status is point-in-time.** At audit time, the worktree already contained pre-existing changes: modified `back/.dockerignore`, `back/Dockerfile`, `docker-compose.dev.yml`, and untracked `CAMAI_PROJECT_AUDIT_2026-11-08.md` and `mobile/`. This audit did not modify or discard them.
- **The report itself adds one new untracked file:** `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`. This is the only repository change made by the audit task.

---

## Final Verification Note

This report was created at the repository root as `CAMAI_ANDROID_ARCHITECTURE_AUDIT.md`. The only repository change made by this task is the addition of this report. Pre-existing modified and untracked files were left untouched. No Android source, Gradle file, manifest, resource, test, backend file, database, environment file, or Git history was modified.
