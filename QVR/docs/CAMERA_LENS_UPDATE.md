# Per-icon camera and lens update — signed release

Version2.3.0-beta1/code421 was built and signed on15November2026 with the original qvr-modern identity. The release APK contains this source change; the old420 APK has been replaced. See TEST_REPORT.md for executed checks and phone-testing limits.

## Behaviour

- The shortcut editor shows **CAMERA / LENS** for every recording action.
- Camera2 entries use friendly labels such as rear ultra-wide, rear main, rear telephoto and front, while also showing Android camera/physical IDs and approximate 35 mm-equivalent focal information.
- The automatic logical Camera2 entry remains available because some phones switch physical lenses internally rather than exposing them as independently selectable devices.
- Camera1 remains limited to the camera IDs exposed by the legacy API.
- Each icon stores its own camera ID, side, friendly label and camera API at selection time.
- Widgets and launcher/dynamic shortcuts now pass the saved icon ID all the way to capture instead of reducing it to front/back/current.
- If the saved camera disappears or the API changes, QVR uses the default camera on the same side only. The exact fallback is included in Recording details and the completion result/notification.
- Existing icons remain compatible. Until a specific lens is selected, front and rear icons use their existing automatic side behaviour, while the selected-camera icon follows the main app camera.

