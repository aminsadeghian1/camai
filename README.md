# CAMAI

**CAMAI** is a photography learning and intelligent shooting platform designed to help photographers improve their technical knowledge, develop practical skills, and make better creative decisions.

The platform brings together structured photography education, intelligent camera guidance, practical exercises, interactive Photo Labs, AI-assisted image critique, personal notes, and learning progress tracking.

CAMAI is being developed as a multi-platform product, with the backend and native Android application as its current development priorities.

---

## 1. Project Overview

CAMAI aims to provide an integrated photography learning experience through the following capabilities:

- Structured photography courses and lessons.
- Intelligent shooting guidance.
- Practical photography exercises.
- Interactive Photo Labs.
- AI-assisted photo analysis and critique.
- Personal notes and learning resources.
- User profiles and learning progress tracking.
- A scalable backend architecture supporting future platform expansion.

The project is under active development. Not all planned features are currently implemented.

---

## 2. Technology Stack

### Backend

| Component | Technology |
|---|---|
| Runtime | Deno |
| Language | TypeScript |
| Backend Framework | Lesan |
| Database | MongoDB |
| Authentication | Token-based authentication |
| Password Security | bcrypt |
| API Documentation / Playground | Lesan Playground |

### Android Application

| Component | Technology |
|---|---|
| Platform | Android |
| Language | Kotlin |
| UI Framework | Jetpack Compose |
| Architecture | Modular architecture |
| Dependency Injection / State Management | Current project architecture |
| Navigation | Navigation architecture |
| Networking | Retrofit / OkHttp |
| Serialization | Kotlin Serialization |
| Local Session Security | Android Keystore |
| Build System | Gradle |

### Planned Platforms

- iOS application.
- Web administration panel.

These platforms are future development targets and are not currently presented as completed products.

---

## 3. Repository Structure

```text
CAMAI/
├── back/                       # Deno and TypeScript backend
│   ├── deno.json
│   ├── deno.lock
│   ├── Dockerfile
│   └── ...
│
├── mobile/
│   ├── android/                # Native Android application
│   │   ├── app/
│   │   ├── core/
│   │   ├── data/
│   │   ├── domain/
│   │   ├── docs/
│   │   ├── gradle/
│   │   ├── build.gradle.kts
│   │   └── settings.gradle.kts
│   │
│   └── shared/                 # Shared mobile API conventions
│
├── docs/                       # Main product specifications
│
├── ignore-scripts/             # Repository maintenance resources
│
├── .env.backend.example        # Backend environment template
├── .gitignore
├── AGENTS.md                   # Repository development instructions
├── docker-compose.dev.yml
└── README.md
```

The repository also contains project audits, architecture documents, implementation plans, and development reports.

---

## 4. Backend

The CAMAI backend is implemented using Deno, TypeScript, Lesan, and MongoDB.

It provides the server-side foundation for authentication, user-related functionality, API communication, and future photography-learning features.

### Backend Capabilities

The backend includes:

- Structured API architecture.
- User and session-related domain functionality.
- Authentication utilities.
- Password hashing.
- Token-related security functionality.
- Environment-based configuration.
- MongoDB integration.
- API validation and error handling.
- Automated tests.
- Docker development configuration.

### Requirements

Install the following tools before running the backend:

- Deno 2.x
- MongoDB
- Git

### Environment Configuration

Create your local environment file from the provided example:

```bash
cp .env.backend.example .env.backend
```

Configure the required environment variables in `.env.backend`.

**Important:** Never commit `.env.backend` or other files containing credentials, private keys, tokens, or production secrets.

### Run the Backend

From the repository root:

```bash
cd back
deno task dev
```

The development server is configured to use port `1405`.

When running successfully, the API is available at:

```text
http://localhost:1405
```

The development API playground is available at:

```text
http://localhost:1405/playground
```

### Backend Commands

Run these commands from the `back/` directory.

Type checking:

```bash
deno task check
```

Run tests:

```bash
deno task test
```

Lint:

```bash
deno task lint
```

Formatting:

```bash
deno task fmt
```

Check formatting without modifying files:

```bash
deno fmt --check
```

### Current Backend Test Status

The latest verified backend test run completed successfully:

- **59 tests passed**
- **0 tests failed**

Type checking, linting, and formatting checks have also completed successfully in the verified development environment.

These results represent the current automated test status and do not, by themselves, establish production readiness or complete end-to-end verification against a live deployment.

---

## 5. Android Application

The Android client is a native application built with Kotlin and Jetpack Compose.

Its architecture is modular, separating application presentation, domain logic, data access, networking, and shared core functionality.

### Android Modules

The current Android project includes:

| Module | Responsibility |
|---|---|
| `:app` | Main Android application |
| `:core:common` | Shared core utilities |
| `:core:designsystem` | Design system and UI components |
| `:core:network` | Networking infrastructure |
| `:core:camera` | Camera integration boundary and documentation |
| `:domain` | Domain models and business logic |
| `:data` | Data sources and repository implementations |

### Implemented Functionality

The current Android implementation includes:

- Native application foundation.
- Modular project architecture.
- Jetpack Compose UI.
- Theme and design-system infrastructure.
- Navigation infrastructure.
- Authentication screens and flows.
- Welcome screen.
- Sign-up screen.
- Sign-in screen.
- Forgot-password flow.
- Reset-password flow.
- Application session handling.
- Secure session storage using Android Keystore and AES-GCM.
- Home dashboard foundation.
- Backend networking infrastructure.
- API response and error handling.
- Bearer-token authentication support.
- Session refresh infrastructure.
- Localization infrastructure.
- Persian RTL and English LTR support.

### Current Development Limitations

The Android application is still under active development.

The following areas should not be considered completed:

- Full photography learning experience.
- Complete lesson catalog and lesson workflows.
- Complete camera functionality.
- CameraX integration.
- Full Photo Lab functionality.
- AI-powered image analysis.
- Complete offline persistence and synchronization.
- All planned product screens and workflows.

The `:core:camera` module currently establishes the camera architecture boundary; it does not mean that the complete camera implementation is available.

### Android Development Requirements

The Android project requires a compatible development environment, including:

- Android Studio 2026.2.2 or a compatible version.
- JDK 17 or newer.
- Android SDK Platform 37.
- Android Build Tools 36.0.0.
- Gradle Wrapper 9.9.0.

Open the following directory in Android Studio:

```text
mobile/android/
```

### Android Build Commands

Run the following commands from `mobile/android/`.

Build the debug APK:

```bash
./gradlew :app:assembleDebug
```

Run unit tests:

```bash
./gradlew testDebugUnitTest
```

Run Android lint:

```bash
./gradlew lintDebug
```

Install the debug application on a connected device or emulator:

```bash
./gradlew :app:installDebug
```

The generated debug APK is normally located at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Android Backend Connection

For Android Emulator development, the backend base URL is configured to use:

```text
http://10.0.2.2:1405/
```

This address allows the Android Emulator to communicate with a backend running on the development host.

Production networking must use secure HTTPS connections.

---

## 6. Documentation

CAMAI includes technical and product documentation covering the overall system and individual implementation areas.

Important documentation locations include:

```text
docs/
mobile/android/docs/
mobile/android/DESIGN.md
mobile/android/AGENTS.md
AGENTS.md
```

The documentation covers:

- Product specifications.
- Software architecture.
- Backend design.
- Android architecture.
- UI/UX guidelines.
- Design system.
- API conventions.
- Security requirements.
- Testing strategy.
- Development roadmap.
- Implementation plans.
- Architecture decisions.
- Project audits and status reports.

Some documentation files are historical snapshots. When multiple documents describe different implementation stages, prefer the latest verified implementation status and the most recently updated authoritative project documentation.

---

## 7. Security

Security is an important part of the CAMAI architecture.

Current security-related practices include:

- Environment-based secret configuration.
- Ignoring local environment files.
- Password hashing.
- Token-based authentication infrastructure.
- Secure Android session storage.
- Android Keystore integration.
- AES-GCM encryption for locally stored session data.
- Redacted network logging.
- Release cleartext traffic restrictions.
- Separation of development and production configuration.

### Important Security Rules

- Never commit `.env.backend`.
- Never commit signing keys or private credentials.
- Never store production secrets in source code.
- Do not expose authentication tokens in logs.
- Do not disable production HTTPS requirements.
- Use `.env.backend.example` as the environment configuration template.
- Review environment and deployment settings before any production release.

Security infrastructure is under continued development and must be reviewed before production deployment.

---

## 8. Development Status

CAMAI is an actively developed project.

The current implementation status can be summarized as follows:

| Area | Status |
|---|---|
| Product specification | Established |
| Backend architecture | Implemented and under development |
| Backend authentication infrastructure | Implemented |
| Backend automated tests | 59 passing |
| Backend type checking | Passing |
| Backend lint | Passing |
| Backend formatting check | Passing |
| Android project foundation | Implemented |
| Android modular architecture | Implemented |
| Android authentication flows | Implemented |
| Android Home dashboard foundation | Implemented |
| Android networking infrastructure | Implemented |
| Android design system | Under development |
| CameraX integration | Not yet implemented |
| Complete photography learning workflows | In progress |
| Photo Labs | Planned / under development |
| AI image critique | Planned |
| Offline synchronization | Not yet implemented |
| Web administration panel | Planned |
| iOS application | Planned |

This table describes the known development state and should be updated as implementation progresses.

---

## 9. Development Principles

The project follows these development principles:

1. Maintain a clear separation between architecture, domain logic, data access, and presentation.
2. Keep backend and mobile API contracts consistent.
3. Prioritize security and maintainability.
4. Use automated tests to validate important functionality.
5. Keep project documentation synchronized with implementation.
6. Avoid introducing unnecessary dependencies.
7. Do not mark planned features as completed.
8. Preserve existing functionality when extending the architecture.
9. Validate changes before committing them.
10. Keep the application modular and extensible for future platform development.

---

## 10. Project Direction

The long-term objective is to develop CAMAI into a comprehensive photography learning and intelligent shooting ecosystem.

The planned product direction includes:

- A complete Android photography learning application.
- Intelligent camera assistance.
- Structured learning paths.
- Interactive photography exercises.
- Advanced Photo Labs.
- AI-assisted image critique.
- User learning profiles and progress tracking.
- A web-based administration system.
- Future iOS support.

Development will continue incrementally, with the backend and Android application forming the foundation for future capabilities.

---

## License

The project's licensing and distribution terms should be determined before public redistribution.

---

**CAMAI — Learn Photography. Shoot Smarter.**
