# QVR Offline Modern Beta — test report

14 November 2026. Scope: independently reconstructed 2.0.0-beta1 / API 37 beta. **No physical-device test passed or was attempted; no camera recording has been demonstrated in this environment.**

Statuses distinguish completed checks from code that merely compiles. A successful build/signature/static check does not establish an installable runtime on every device or functional video recording.

## Environment

Linux x86_64 managed workspace; OpenJDK 21 / Temurin 21.0.13; Eclipse ECJ 3.42.0; Android SDK Platform 37.2 revision 2 for the distributed SDK-build APK; SDK Platform 37.0 revision 2 for the separate IDE build; Build Tools 37.0.0; Android Gradle Plugin 9.3.3; Gradle 9.5.0; JADX 1.5.6; Androguard 4.1.4; pyelftools. No physical Android/Samsung device or KVM was available.

An Android Emulator 37.3.9 x86_64 default API 37.0 revision 6 image was downloaded and run with software CPU/graphics emulation. It reached ADB, but `sys.boot_completed` never became `1`; kernel/init logs show Android system_server/zygote failures before application installation. The attempt was stopped. This is an environment/OS-startup block, not an observed failure of the recorder. Installation, launch and camera tests cannot be counted as passed. A smoke instrumentation test was authored and compiled but did not execute.

## Completed checks

| Check | Status | Evidence / practical limit |
|---|---|---|
| Supplied file hashes and archive inspection | PASS | input-files.json; ZIP contains duplicate beta and instructions |
| Baseline/beta manifest, components and permissions | PASS | apk-inventory.json and decoded XML |
| Old payload comparison | PASS | Two non-signature changed native entries; original DEX/resources identical |
| Input signature verification | PASS | Official SDK apksigner; original v1/v2/v3, beta v1/v2 |
| Native ABI/ELF alignment inspection | PASS | Original 4 KB, beta 64-bit 16 KB; static only |
| Original source recovery attempt | PASS (partial output) | JADX ran to completion with 33 reported errors; exact source recovery NOT achieved |
| New APK AAPT2 resource/manifest linking | PASS | Build Tools 37.0.0 |
| New Java source compilation | PASS | ECJ Java 8 target |
| D8 compilation/desugaring | PASS | Official D8, minimum API 29 |
| Separate Gradle/Android Studio release build | PASS | AGP 9.3.3 + Gradle 9.5.0; unsigned release assembled |
| Android Lint | PASS with warnings | Zero errors; remaining warnings concern English UI strings. Exact report included in evidence |
| Configuration tests | PASS | 45 host assertions; sensor/display rotation combinations, size selection, odd/invalid dimensions, fps ranges and bounds |
| APK ZIP/CRC integrity | PASS | All ZIP entries decompress correctly |
| APK duplicate-entry check | PASS | No repeated ZIP paths |
| Packaged DEX parses | PASS | Independently read using Androguard |
| Binary manifest min/target/version/components | PASS | Independent APK decoding; API 29/37, version 2.0.0-beta1/400 |
| Offline permission/dependency review | PASS | INTERNET absent; no original/third-party runtime DEX/library payload retained |
| Component export policy | PASS | Private capture/storage entry points; tile protected by BIND_QUICK_SETTINGS_TILE |
| APK signing verification | PASS | Official apksigner with explicit --min-sdk-version 23 verifies v1/v2/v3 |
| APK alignment | PASS | zipalign -c -P 16 -v 4 |
| App native-library 16 KB segment checks | NOT APPLICABLE | No native .so files included |
| Private signing material absent from APK/source | PASS | Archive/source packaging inspection |
| Original inputs remain unchanged | PASS | Rechecked SHA-256 against initial input inventory |

The signature verifier's default API-29 minimum can report only the preferred v3 scheme as verified. Explicit minimum-23 verification exercised v1, v2 and v3 successfully; this does not change the app's actual minimum SDK, which remains 29.

## Runtime and device matrix

| Test | Status | Next verification |
|---|---|---|
| Emulator fresh install / first launch | BLOCKED | OS startup failed before APK install |
| Reopen and same-certificate upgrade | BLOCKED | No working emulator/device |
| Runtime permission grant/denial/one-time/revocation | NOT TESTED | Physical phone or functioning emulator |
| Front/rear video start → stop → saved playback | NOT TESTED | At least 10 seconds per clip; inspect audio/video |
| Extra/wide camera selection | NOT TESTED | Samsung CameraManager/vendor exposure |
| Consecutive recordings | NOT TESTED | Repeated start/stop on actual phone |
| Microphone enabled/disabled | NOT TESTED | Listen to clips and inspect tracks |
| Audio-only capture/playback | NOT TESTED | Actual microphone needed |
| Photo capture/front/rear/exposure | NOT TESTED | Actual camera needed |
| Different resolutions/fps/bitrate | NOT TESTED | Output metadata and frame timing |
| A/V sync and rotation | NOT TESTED | Physical clips, front/back and orientations |
| Pause/resume file continuity | NOT TESTED | Play across pause boundaries |
| Duration/max-file-size limits | NOT TESTED | Actual encoder notifications and output |
| Long recording/thermal/battery | NOT TESTED | Physical phone under representative conditions |
| Home/app switching | NOT TESTED | Smoke test provided; not executed |
| Display off/lock/screen-on transitions | NOT TESTED | Physical Samsung required |
| Recording notification Stop/Pause/Resume | NOT TESTED | Android notification UI |
| Incoming call/another camera app/privacy toggles | NOT TESTED | Physical device interruption matrix |
| Service termination/process death/recreation | NOT TESTED | Validate journal recovery and corrupted-file retention |
| Low staging/destination storage | NOT TESTED | Controlled storage failure tests |
| SAF/SD card access and revocation | NOT TESTED | Real document provider/card |
| Gallery open/share/delete/missing external file | NOT TESTED | Real player and content-provider grants |
| Widget/tile/front-back launcher shortcuts | NOT TESTED | Launcher/System UI interaction |
| Reminder, idle delay and cancellation | NOT TESTED | Inexact alarm test; reminders intentionally do not persist reboot |
| Battery optimisation/force stop | NOT TESTED | OEM behaviour |
| Android 15 / 16 / 17 physical compatibility | NOT TESTED | Separate real device/version checks |
| Samsung S23/S24/S25/S26 | NOT TESTED | No hardware connected |
| 16 KB memory-page hardware | NOT TESTED | No app JNI alignment issue; runtime still needs testing |
| Original converter synthetic/native image tests | NOT TESTED / not used | No converter included in new APK |
| Trim/password/repeat/dashcam/GPS/disguises/import | NOT IMPLEMENTED | Explicit feature gaps in technical report |

## Release decision

Suitable only as an **unverified sideload beta for user testing**. Build, static security checks, signing and host configuration tests passed. Runtime reliability, Samsung compatibility, screen-off continuation and complete original-feature preservation remain unproven. Keep the original app installed and use short, disposable test recordings first. No production approval or successful camera test is claimed.

## Distributed APK identity

File: `QVR_Offline_Modern_Beta.apk` (45741 bytes).

SHA-256: `59e47c7eea0d74063356e178931de96ac9e8c6229e99f5ea6eb35aed24186054`.

Certificate SHA-256: `15916b430e10bc5d67b5926e7d8004a469d88e7a31fc3a4d1572b0547edf4be3`.
