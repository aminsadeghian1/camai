# :data

Android library that implements domain repository interfaces.

## Layout

- `remote/` — future Retrofit-backed remote data sources. DTOs stay here and
  are mapped before crossing into domain.
- `local/` — future Room/DataStore-backed sources. House rules and cached
  content live here, never in ViewModels.
- `repository/` — repository implementations. The initial implementation is
  `ConnectivityRepositoryImpl`, which observes Android connectivity for the
  offline-ready foundation.
- `mapper/` — DTO ↔ domain mapping.
- `di/` — Hilt bindings.

This module depends on `:domain` and `:core:network`. It must not contain UI
logic, Compose code or feature-specific screens.
