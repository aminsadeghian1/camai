# CAMAI mobile

Native mobile applications for CAMAI, separated by platform.

```text
mobile/
├── android/     Native Android application (Kotlin + Jetpack Compose + CameraX)
├── ios/         Future native iOS application (Swift + SwiftUI + AVFoundation)
└── shared/      Platform-independent API contracts and documentation
```

## Platform strategy

CAMAI does not use a cross-platform UI framework. Android and iOS are independent
native applications that share contracts, terminology and backend behavior, not
source code.

- **Android** lives at `mobile/android/` and is a standalone Gradle project.
  Open that directory in Android Studio; the repository root is not a Gradle
  project.
- **iOS** will live at `mobile/ios/`. It does not exist yet. No Xcode project is
  created in this phase.
- **Shared** is documentation-only for now. It defines how both clients talk to
  the same backend and how they stay consistent.

The existing backend at `back/` is the source of truth for API behavior. Mobile
clients communicate with it only through HTTP APIs; they never connect to
MongoDB and never contain backend secrets.

## Consistency without shared code

Android and iOS will stay aligned through:

- The same backend API contracts and Lesan envelope.
- Shared request/response definitions and error semantics.
- Shared authentication conventions (access token + rotating refresh token).
- Shared business terminology (lesson, block, Photo Lab, practice assignment,
  skill evidence, mastery state).
- Shared documentation in `mobile/shared/`.
- Independent native designs that respect each platform's conventions.

See `android/CAMAI_ANDROID_INITIAL_STRUCTURE_REPORT.md` for the Android
foundation report and `shared/README.md` for cross-platform conventions.
