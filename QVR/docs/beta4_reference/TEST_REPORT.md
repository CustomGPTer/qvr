# QVR Offline 2.1.2-beta4 test report

Date: 14 November 2026. Package `uk.co.qvr.offline`, version code 412.

## Shortcut/control-screen change

The user's screenshots showed QuickStartActivity's white Recording control/Preparing recording controls page. That activity now uses a transparent manifest theme and never creates a content view. It starts from onResume and finishes after service handoff, rather than waiting on the camera. Its old component name is retained, fixing current pinned recording shortcuts on upgrade. Recording widgets still target the foreground service directly. Deliberate permission setup has moved into the unexported RecordingSetupActivity, reached from app controls.

## Executed checks

| Check | Result | Evidence |
|---|---|---|
| Application Java/resources, D8 and signed APK build | PASS | `evidence/build.log` |
| Compiled quick-action UI/route regression | PASS: 6 checks for transparent/non-dimming/no-preview/no-animation theme; no shortcut page or permission dialog; service handoff order; direct widget route; separate setup; flashlight theme | `evidence/quick-actions-regression.txt` |
| Notification-permission regression | PASS: 5 camera/microphone start/setup paths have no notification permission gate; Notifications control still opens Android settings | `evidence/notification-regression.txt` |
| Capture policy | PASS: 51 assertions | `evidence/host-tests.txt` |
| Release Android lint | PASS: no errors/fatal issues; warning counts in metadata | `evidence/lint-results-release.xml`, `.txt`, `.html` |
| Manifest/ZIP/DEX/secret/native-library structural checks | PASS | `evidence/static-tests.txt` |
| Cryptographic signature and same signing certificate as uploaded beta | PASS | `evidence/apksigner.txt`, `evidence/signing-compatibility.txt` |
| Packaged identity/SDK/version | PASS: `uk.co.qvr.offline`, 412 / 2.1.2-beta4, min 29 / target 37 | `evidence/apk-badging.txt` |
| ZIP alignment | PASS | SDK zipalign `-c -P 16 4` |
| Updated instrumentation compilation/signing | PASS (compilation only) | `evidence/validation-build.log` |

Static checks demonstrate that the former QVR control page is not created and that the specified theme/routes are packaged. They do not demonstrate a zero-animation launch on Samsung or successful camera access through the new transparent handoff on Android 17.

## Runtime/visual status

**NOT RUN for this patch.** No phone is connected. An earlier Android 17 software emulator failed to complete startup; it did not execute these application tests. No physical-device UI/capture pass is claimed.

The notification-denied instrumentation was updated to start the transparent shortcut without expecting a visible control activity, and to check foreground-service acknowledgement before capture. It also includes service-style widget intents and the existing Camera2/Camera1, private files, PIN, retention, repeat and background checks. The instrumented suite is intended for a fresh test installation because it changes preferences and creates test media.

## Physical Samsung acceptance

1. Stop/save, then update the APK over the existing beta; do not clear app data.
2. With camera/microphone access already granted, tap an existing recording launcher shortcut: the former toolbar/white page/Preparing controls text should not appear. Confirm a playable saved recording after a second tap.
3. Add front/rear widgets using MAKE A NEW SHORTCUT and verify start/stop without an activity launch. Test while notifications are disabled too.
4. Check whether the Samsung launcher adds its own cross-task animation to standard launcher shortcuts. Prefer the direct widget if a launcher animation remains.
5. After deliberately revoking camera/microphone access on a test install, verify a shortcut reports the missing permission without opening QVR. Open QVR to grant access explicitly, then retest recording.
6. Check background/screen-off recording, audio playback, settings/PIN access and optional notification actions on the intended phone.

Android system recording/privacy indicators remain in effect. Historical beta reports under the reference folders do not validate this release.
