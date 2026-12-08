# CAMAI Android

Native Android foundation for CAMAI: Kotlin, Jetpack Compose, Material 3,
Navigation Compose, Hilt, Retrofit/OkHttp/Kotlin Serialization, Coroutines/Flow
and Clean Architecture boundaries.

## Requirements

- Android Studio 2026.2.2 (Rabbit 2) or a compatible version.
- JDK 17 minimum; this machine uses the Android Studio bundled JDK 25.
- Android SDK Platform 37 (`android-37.0`), Build Tools 36.0.0.
- Gradle 9.9.0 via the included wrapper.

The project is standalone. Open `mobile/android/` in Android Studio, not the
repository root.

## Modules

| Module | Type | Responsibility |
|---|---|---|
| `:app` | Android application | Bootstrap, Hilt entry points, Compose root, navigation, placeholder screens |
| `:core:common` | Kotlin JVM | `AppResult` / `AppError` shared result types |
| `:core:designsystem` | Android library | Colors, typography, shapes, spacing, theme, `CamaiScreen`, `CamaiButton` |
| `:core:network` | Android library | Retrofit, OkHttp, Kotlin Serialization, base URL, error mapping, Hilt providers |
| `:core:camera` | Android library | CameraX boundary and integration documentation only |
| `:domain` | Kotlin JVM | Pure models, repository interfaces, use-case contracts |
| `:data` | Android library | Repository implementations and Hilt bindings |

Dependency direction:

```text
:app ──> :domain <── :data ──> :core:network ──> :core:common
  │                      │
  └──> :core:designsystem
```

`:domain` has no Android or data dependency. Feature UI must depend on domain
contracts, never on the network client or a database.

## Documentation

| Document | Purpose |
|---|---|
| `DESIGN.md` | Visual authority: Evergreen Glass v1.0 |
| `CAMAI_ANDROID_MASTER_IMPLEMENTATION_PLAN.md` | Product requirements, architecture, screen intent |
| `docs/UI_IMPLEMENTATION_ROADMAP.md` | Phases, per-task acceptance, decisions |
| `docs/plans/01-android-delivery-plan.md` | Live execution tracker, mobile and gap tasks, backend contract register, risks |
| `docs/prompts/01-android-delivery-prompt.md` | Start/resume prompt and complete reading set |
| `docs/summary.md` | Current state and handoff |
| `CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md` | Dated 2026-11-08 baseline; historical only |
| `../shared/README.md` | Cross-platform API conventions |

## Build and run

```bash
cd mobile/android
./gradlew :app:assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew :app:installDebug
```

Run from Android Studio with the `app` configuration. The available AVD on this
machine is `CAMAI_Pixel`.

The development API base URL defaults to `http://10.0.2.2:1405/` (the host
machine from the Android Emulator; the backend listens on port 1405). Override
it per machine:

```bash
./gradlew :app:assembleDebug -Pcamai.api.baseUrl=http://192.168.1.20:1405/
```

Cleartext HTTP is allowed only for `10.0.2.2`, `localhost` and `127.0.0.1` in
the debug manifest. Release builds keep cleartext disabled.

## Current scope

This phase contains architecture, configuration, bootstrap and placeholder
destinations only. It does not implement authentication, camera behavior,
learning, practice, Photo Lab, AI review, uploads, persistence or real API
endpoints.

## Future modules

Add these only when their feature phase starts, each with real code:

- `:core:database` (Room), `:core:datastore` (DataStore preferences),
  `:core:testing` (shared test utilities), `:core:ui` (shared composables).
- `:feature:auth`, `:feature:home`, `:feature:smartcamera`,
  `:feature:learning`, `:feature:practice`, `:feature:photolab`,
  `:feature:aiteacher`, `:feature:profile`.
- Background sync and WorkManager infrastructure behind `:core:common` /
  `:data` boundaries.

Room, DataStore, WorkManager and CameraX versions are already declared in
`gradle/libs.versions.toml` but deliberately not wired into the build.
