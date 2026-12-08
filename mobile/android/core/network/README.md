# :core:network

Shared HTTP foundation.

- `NetworkClientFactory` builds the `Json`, `OkHttpClient` and `Retrofit`
  instances with a safe default configuration.
- Debug HTTP logging is metadata-only: method, origin, status and duration.
  Headers, bodies and query parameters are never logged, so tokens, passwords,
  signed-URL parameters and storage keys cannot leak. Logging is off unless
  `debug` is true and a sink is supplied; `di/NetworkModule` supplies the
  logcat sink.
- `di/NetworkModule` exposes those instances through Hilt.
- `lesan/` implements the `POST /lesan` envelope client. `LesanClient.execute`
  sends `service` (default `main`), `model`, `act` and `details`, adds
  `Authorization: Bearer <token>` when a token is supplied, decodes
  `{"success":…,"body":…}`, and maps backend `CODE: message` errors to
  `AppError.Api` (so `MEDIA_UPLOAD_FAILED` stays distinct). Non-envelope error
  bodies fall back to `AppError.Http` with the original status.
- `error/` maps transport, HTTP and serialization failures to `AppResult` /
  `AppError`.
- `service/` is the package for future Retrofit service interfaces.

The base URL comes from `BuildConfig.API_BASE_URL`, which is generated from the
`camai.api.baseUrl` Gradle property (default `http://10.0.2.2:1405/`). Never
embed production credentials or secrets in this module.
