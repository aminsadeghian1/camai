# core:camera

Architectural boundary for CAMAI's CameraX integration. This module currently
contains no CameraX dependency and no runtime behavior on purpose.

## Future responsibilities

- Preview (`PreviewView` / SurfaceProvider)
- Image capture (`ImageCapture`)
- Frame analysis (`ImageAnalysis` + `ImageProxy`)
- Camera controls exposed as an app-level abstraction
- Frame sampler feeding on-device CV/ML
- Image processing pipelines
- Future on-device AI integration

## Integration rules

- CameraX dependencies (`androidx.camera:camera-core`, `camera-camera2`,
  `camera-lifecycle`, `camera-view`) are added here only when the Smart Camera
  phase starts; versions are already centralized in `libs.versions.toml`.
- Do not request camera permissions until the feature phase. The base app
  manifest intentionally omits `CAMERA`.
- Keep the controller free of screen-specific state. Screens depend on a
  module-level contract, not on CameraX types.
- Smart Camera guidance must stay on-device; do not upload the preview stream.
- Scope camera lifecycle to the bound `LifecycleOwner` and release resources
  when the screen leaves composition.
