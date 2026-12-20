# QVR Offline 2.1.1-beta3 test report

Date: 14 November 2026. Package `uk.co.qvr.offline`, version code 411.

## Notification-permission fix

Removed the notification permission/settings prerequisite from the service start, main recording button, launcher/permission setup, and widget setup. The camera/microphone prerequisites and typed foreground startup remain. A Notifications control in General settings opens Android's app notification settings. Status and completion notification posts tolerate permission being absent or revoked without changing the capture or stop/save path.

## Executed checks

| Check | Result | Evidence |
|---|---|---|
| Application Java/resource compilation, D8 and APK build | PASS | `evidence/build.log` |
| Compiled notification startup regression checks | PASS: all four recording entry points retain camera/microphone checks without notification permission gates; Settings opens the Android notification settings action | `evidence/notification-regression.txt` |
| Pure capture policy checks | PASS: 51 assertions | `evidence/host-tests.txt` |
| Android Gradle Plugin release lint | PASS: no errors/fatal issues; warning counts in release metadata | `evidence/lint-results-release.xml`, `.txt`, `.html` |
| Manifest policy, ZIP/DEX integrity and signing-material exclusion | PASS | `evidence/static-tests.txt` |
| APK cryptographic signature and same certificate as uploaded beta | PASS | `evidence/apksigner.txt`, `evidence/signing-compatibility.txt` |
| Packaged package/version/minimum/target SDK | PASS: `uk.co.qvr.offline`, 411 / 2.1.1-beta3, min 29, target 37 | `evidence/apk-badging.txt` |
| ZIP/page alignment | PASS | SDK zipalign `-c -P 16 4` |
| Updated instrumentation source compiles/signs | PASS (compilation only) | `evidence/validation-build.log` |

The notification regression check inspects compiled bytecode. It does not prove a successful recording on a physical device. Remaining lint warnings concern text localisation, intentional synchronous PIN/icon preference persistence, newer widget attributes on older Android, and external icon-pack lookup.

## Runtime status

**NOT RUN for this patch.** No physical phone is connected. The earlier Android 17 software emulator attempt did not finish booting within 12 minutes; that attempt did not execute QVR. No runtime recording, rendered-UI or Samsung launcher test pass is claimed for 2.1.1-beta3.

The instrumentation has an opt-in notification-denied mode. On a fresh test installation with camera/microphone allowed and POST_NOTIFICATIONS denied, run:

```bash
adb shell am instrument -w -e notifications denied uk.co.qvr.offline.validation/.SmokeInstrumentation
```

This adds actual launcher-activity and widget-style service PendingIntent start/stop checks while notifications are denied, alongside the existing Camera2 recording, pause/resume/background/save, private publication, PIN, retention isolation, repeat and Camera1 checks. The service PendingIntent test is not a real Samsung home-screen widget tap. Run this suite only on a fresh test installation: it changes preferences and creates test media.

## Phone acceptance for this fix

1. Install this APK as an update over the existing modern beta; stop and save before updating.
2. Open Settings → General settings → Notifications and turn app notifications off in Android.
3. Return to QVR and start/stop/save a normal recording. It should not ask for notification permission.
4. Repeat through front/rear home-screen widgets and a pinned launcher shortcut, including a second widget tap to stop/save.
5. Check playback and background/screen-off operation on the intended Samsung. Stop through QVR or the widget while notification controls are hidden.
6. Re-enable notifications and verify recording status, optional notification actions and the separate Recording complete setting.

The build remains a beta pending these physical-device checks. Older reports under `docs/beta1_reference/` and `docs/beta2_reference/` are historical evidence, not runtime validation of this patch.
