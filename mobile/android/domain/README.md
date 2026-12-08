# :domain

Pure Kotlin JVM module. It contains no Android framework types, no Retrofit,
no Room and no Hilt.

## Layout

- `model/` — immutable business models. Add models here only when they are
  owned by a real feature; do not dump API DTOs into domain.
- `repository/` — repository interfaces owned by the domain boundary. The
  initial `ConnectivityRepository` supports the offline-ready foundation.
- `usecase/` — use-case contracts. Feature logic will be expressed as
  `UseCase<Params, Result>` implementations that orchestrate repositories.

`ConnectivityRepository` is used by the app's `HomeViewModel` to demonstrate
MVVM + Flow + repository wiring without implementing a product feature.
