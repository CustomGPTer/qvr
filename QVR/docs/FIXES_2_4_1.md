# QVR 2.4.1-beta1 (versionCode 423)

Fixes
- Widget and icon starts that cannot record (camera/microphone permission missing, recovery running, no camera) now show "QVR could not start" and close cleanly instead of ending the app. The service enters the foreground briefly as a permission-free short service before stopping.
- Recordings deleted outside QVR (for example in Gallery) are dropped from the Recordings list automatically. Dashcam retention no longer stops when an old clip is already gone.
- Home-screen icons now carry a private per-install launch key. QuickStartActivity and FlashlightActivity ignore launches without it, so other apps cannot start or stop recordings. Icons pinned by earlier versions are updated with the key automatically.
- Photo mode lets focus and exposure settle for about one second before taking the photo (Camera2 hidden warm-up preview; Camera1 delay before takePicture).
- The main screen reads the version from the installed app.
- During a Camera1 recording the torch control is greyed out with an explanation; Camera1 cannot change the torch while recording on any phone.

Removed
- GPS tagging (location permissions removed from the manifest).
- Recording reminders. Any reminder alarm left by an earlier version is cancelled on first start and its notification channel removed.

TorusApps.com
- 2.5-second animated opening screen on a fresh open (skipped while a recording is running or on rotation). Recording icons and widgets start recording without it.
- Android 12+ start-up screen shows the icon on the app's own light or dark background.
- Settings > About QVR: Website and Check for updates (torusapps.com/qvr/), More apps (torusapps.com), Privacy policy (torusapps.com/privacy/), Email (hello@torusapps.com), version and © 2026 Jonathan Jackson. The main screen's More list has More apps. QVR still has no internet permission; links open in the browser.
