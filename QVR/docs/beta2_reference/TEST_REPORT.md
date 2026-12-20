# QVR Offline 2.1.0-beta2 test report

Date: 14 November 2026. Package `uk.co.qvr.offline`, version code 410.

## Executed checks

| Check | Result | Evidence |
|---|---|---|
| Compile all application Java and resources against Android API 37 | PASS | `evidence/build.log` |
| D8 conversion and APK packaging | PASS | `evidence/build.log` |
| Android Gradle Plugin release lint, final sources | PASS: 0 errors, 0 fatal issues; 13 warnings remain | `evidence/lint-results-release.xml`, `.txt`, `.html` |
| Pure capture policy checks | PASS: 51 assertions, including sensor/display orientation, even size selection, aspect preference, highest resolution, frame-rate ranges and limits | `evidence/host-tests.txt` |
| Manifest policy, permissions, ZIP integrity, DEX and absence of bundled signing keys/native libraries | PASS | `evidence/static-tests.txt` |
| APK cryptographic signature validation, minimum API 29 | PASS | `evidence/apksigner.txt` |
| Same certificate as the user's uploaded modern beta | PASS | `evidence/signing-compatibility.txt` |
| Package/version/minimum/target SDK inspection in packaged APK | PASS: package matches, version 410 / 2.1.0-beta2, min 29, target 37 | `evidence/apk-badging.txt` |
| ZIP/page alignment | PASS | SDK zipalign `-c -P 16 4` |
| Updated instrumentation source compiles and signs | PASS | Instrumentation build performed; this is not a runtime pass |

Remaining lint warnings concern English-only text construction, intentional synchronous preference persistence for PIN/icon settings, newer widget sizing attributes ignored by older Android versions, and external icon-pack resource lookup. There are no lint permission errors or SDK-call errors in the final sources. Lint success does not demonstrate successful hardware capture.

## Runtime and visual checks

**NOT RUN.** No physical Samsung was connected. The Android 17 x86_64 emulator lacked hardware acceleration and did not finish booting within the final 12-minute software-emulation window. An earlier command attempted instrumentation before Android services were ready; that was an environment start failure and did not execute QVR tests. No camera recording, on-device UI rendering, widget tap, PIN interaction, repeat recording or private export runtime pass is claimed.

Evidence: `evidence/runtime-results.txt`, `evidence/emulator-progress.log`, `evidence/emulator-validation.log` and `evidence/boot-logcat.txt`. The latter shows slow Android system-server processing during startup. The supplied application was not the source of a running-app failure in that attempt, because it was not launched.

`validation/SmokeInstrumentation.java` contains integration checks for settings row coverage and removed volume controls, private photo publication, unexported read-only provider access, dashcam retention preserving normal recordings, PIN hash verification, shared icon quality settings, separate front/rear selection, Camera2 capture/pause/resume/background/save, two-clip timed repeat and legacy Camera1 recording. They need a booted emulator or physical test device. Run on a fresh test installation: the test changes preferences and creates test media.

## Required physical-device acceptance

On the intended Samsung / Android 17 phone, confirm:

1. Install as an update, then record and play a normal rear-camera video with audio. Verify actual negotiated settings under Recording details.
2. Review the complete Settings page in light/dark modes and with your normal font size.
3. Add custom front/rear icon widgets, start with one tap, stop/save with the next, and confirm that the main recorder screen stays closed for the widget path.
4. Test Home/background and screen-off continuation, the permanent recording status, Stop & save, and optional pause/torch actions.
5. Test private output, PIN gating and export/playback. Confirm uninstall/data-clear behaviour only after exporting any important files.
6. Test short duration/size limits, bounded repeat and dashcam retention. Confirm normal recordings remain untouched when old dashcam clips are removed.
7. Test Camera1 separately and note any limitations in preview, torch, audio, resolution/rate or manufacturer lens exposure.
8. Test enabled optional features such as Do Not Disturb and recent GPS tagging, including restoration on stop and clear adjustment reports.

The APK remains a beta pending these checks. The historical beta1 evidence under `docs/beta1_reference/` is not validation of this build.
