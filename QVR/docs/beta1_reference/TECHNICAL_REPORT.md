# QVR Offline reconstruction — technical report

Date: 14 November 2026. Release: 2.0.0-beta1. Status: **incomplete independent beta**.

The delivered APK implements a new capture core and a maintainable Java project. It is not a source recovery of every original feature. Full feature parity, physical Samsung qualification and production reliability have not been demonstrated. The original inputs were preserved unchanged.

## Inputs and comparisons

All supplied items were inspected. Exact sizes and SHA-256 digests are in `evidence/input-files.json`; manifests, component lists, native dependencies and certificate digests are supplied as machine-readable evidence.

| Property | Supplied OFFLINE baseline | Supplied compatibility v2 beta | New modern beta |
|---|---|---|---|
| Uploaded filename | Quick_Video_Recorder_OFFLINE(1).apk | QVR_Android_Compatibility_Beta_v2(1).apk | QVR_Offline_Modern_Beta.apk |
| Package | com.kimcy929.secretvideorecorder | Same | uk.co.qvr.offline |
| Label | Quick Video Recorder | Same | QVR Offline Beta |
| Version / code | 1.3.6.3 / 307 | Same | 2.0.0-beta1 / 400 |
| Minimum SDK | 23 | 23 | 29 |
| Target SDK | 30 | 30 | 37 |
| APK size | 7,446,895 bytes | 7,453,618 bytes | See final release metadata |
| DEX | 3 files | All byte-identical to baseline | Newly compiled, no original DEX retained |
| Native code | YUV converter, 4 ABIs | 64-bit replacements; 32-bit unchanged | None |
| Signing | Android Debug, RSA-2048 | Independent compatibility, RSA-3072 | New independent RSA-3072 |
| Signature verification | v1/v2/v3 PASS | v1/v2 PASS; no v3 | v1/v2/v3 PASS with explicit minimum-23 verification |
| INTERNET permission | Absent | Absent | Absent |

Baseline SHA-256: `986e135d7d7d572f1503042d81033a7d1d9f316dd31ee975912b18f1f5e6d7db`.

Old beta SHA-256: `797f0ddb048af8d228eef7ef0bf7cb7b0e34f6828f9b4c249ec8d7b1eae0ce7f`.

The ZIP contains a byte-identical copy of the uploaded compatibility beta and the same compatibility notes. It contains no original source project. The supplied prompt and instructions were read. The PKCS#12 key is password-protected and the password was not in the supplied files; it was not altered or brute-forced. Its previous certificate association is not independently proven without opening it.

The Android 17 experimental APK mentioned in the handover was **not supplied**. Its contents and claims could not be checked.

Exactly two non-signature payload entries differ between the supplied APKs: the ARM64 and x86-64 YUV JNI libraries. Their manifests, resources, assets and executable DEX payloads are unchanged. Of the 1,317 baseline ZIP entries, 1,312 are byte-identical and retained; the remaining differences are those two libraries and signature metadata. Thus the supplied v2 beta did not modernise recording, storage or permissions.

Both APK manifests declare compile SDK 23 / Android 6 metadata despite targeting API 30 and containing newer libraries/code. This proves only their declared manifest fields, not the actual original build toolchain. The OFFLINE baseline carries an Android Debug certificate; it is a supplied behavioural reference, not independently authenticated as the publisher's original release.

## Original architecture recovered

JADX 1.5.6 recovered 6,993 top-level decompilation units with obfuscated packages and 33 reported decompilation errors. Readable class names, Kotlin coroutine metadata, Android API calls and resources allow architecture tracing, but the output is not a clean, recompilable original project. No complete original-source equivalence is claimed.

| Area | Evidence / original path |
|---|---|
| Application setup | `MyApplication`, locale/preferences and WorkManager configuration |
| Launcher | LoginActivity through enabled launcher aliases; additional video/photo aliases |
| Main UI | taskrecording/MainActivity; VideoRecorderActivity; settings, gallery, trim and support activities |
| Video service | service/QuickRecordVideoService, private service typed camera + microphone |
| Controller selection | `p8.f.a(boolean)` chooses `q8.b` (Camera1) or `r8.a` (Camera2) based on preference |
| Common recorder | `p8.c`: MediaRecorder, output paths, duration/file size, notifications, pause/resume, metadata, cleanup |
| Camera1 | `q8.b`: legacy Camera, CamcorderProfile, MediaRecorder CAMERA video source, preview/output and start/stop |
| Camera2 | `r8.a`: CameraManager/openCamera, HandlerThread, capture sessions and MediaRecorder SURFACE source |
| Size options | `p8.i`: Camera1 and Camera2 supported sizes |
| Original storage | File paths, MediaStore content URIs, ParcelFileDescriptor, document providers / SAF, and next-output-file handling |
| Notifications | `p8.g`; pause/resume broadcast actions and customised recording notifications |
| Screen-off intent | Foreground service lifetime and partial wake lock; optional black-screen keep-awake workaround described in resources |
| Scheduling | ScheduleWorker starts recording service directly and can reschedule daily; alarm/boot receivers |
| Other capture | TakePhotoService/TakePhotoActivity; SoundService/SoundServiceActivity |
| Management | GalleryActivity; mp4parser-based trim activity; FileProvider |
| Quick entry | Widgets, camera shortcuts and Quick Settings tile services |

Original lifecycle: user/shortcut/widget/alarm triggers a recording entry point → QuickRecordVideoService publishes its notification, registers low-storage/battery handling and acquires a partial wake lock → controller factory selects Camera1/Camera2 → common recorder establishes output and MediaRecorder settings → camera opens and configures recording surface/session → MediaRecorder starts → notification stop, timer, size limit or another interruption stops/releases recorder and camera → output is finalised/managed. The common controller also supports pause/resume and output switching. Exact error handling across all decompiled branches could not be proven correct.

The original direct scheduled/boot/background start path is not made valid on current Android simply by adding foreground-service declarations. The modern implementation starts the camera/microphone service only after explicit interaction with a visible activity and granted while-in-use permissions. Scheduling becomes a notification reminder requiring user action. A service already started correctly can retain capture ownership while the activity is backgrounded; OEM termination and camera availability still require device tests.

## Native libraries

Each input contains only `libyuv_to_rgb_jni.so` in armeabi-v7a, arm64-v8a, x86 and x86_64. The ARM64 symbol table exposes `Java_androidx_camera_core_ImageYuvToRgbConverter_convertAndroid420ToABGR`, identifying a CameraX Android420-to-ABGR conversion interface. It is not evidence of an FFmpeg video transcoder. No other native transcoder was present.

Original native PT_LOAD alignments are 4096 bytes on all four ABIs. Original DT_NEEDED entries include Android/log/libm/libdl/libc. The old beta's 64-bit replacements have 16384-byte LOAD alignment and depend on libandroid; 32-bit libraries remain the originals. Alignment and ABI inspection are static observations, not proof of converter memory safety, colour accuracy, stride/chroma correctness or on-device performance. The earlier claimed 250 synthetic tests were not rerun here and are not counted as this release's test evidence.

The new recorder uses Camera2 surfaces directly with platform MediaRecorder, so none of these converters is needed or included. There is no app-provided ELF segment or JNI interface to replace, align or qualify. Native 16 KB library checks are consequently not applicable; actual operation on 16 KB hardware is still untested. A no-native-library package does not prove camera/device compatibility.

## Dependencies, network and security observations

Original DEX/resources include AndroidX Camera/Room/WorkManager, Kotlin/coroutines/desugaring, Material components, Google Mobile Ads/consent classes, Glide, ExoPlayer and mp4parser-related namespaces. Exact original versions/licence provenance cannot be reliably recovered from the stripped/obfuscated package. Google ads/consent code and privacy/Play URLs remain even though INTERNET permission is absent. Ordinary direct network access is unavailable to the app without that permission; browser intents can still open external web content. No exhaustive original telemetry or anti-tampering audit was completed. No app-level integrity/publisher-license check was identified in the reviewed recording/application paths; absence everywhere is not established.

The original has 22 activities, 12 services, 18 receivers and one provider (plus aliases). Several exported entry points and pending-intent/broadcast patterns predate current restrictions. All original permissions/components are recorded in the inventory rather than silently omitted from the analysis.

The new APK packages only new app DEX and resources. There are no third-party runtime dependencies, original proprietary assets or advertising/cloud libraries. Build dependencies are separate: Android SDK tools/AGP/D8 (Android toolchain licences), Gradle (Apache-2.0), ECJ (EPL-2.0) and a JDK (its vendor/OpenJDK licence). These tools are not bundled in the APK. Exact original third-party licences remain unresolved; the corresponding libraries were not copied into the reconstruction.

The new app requests only CAMERA, RECORD_AUDIO, POST_NOTIFICATIONS, FOREGROUND_SERVICE, FOREGROUND_SERVICE_CAMERA, FOREGROUND_SERVICE_MICROPHONE and WAKE_LOCK. It does not request INTERNET, location, overlays, broad storage/media reads, package deletion, DND access, system-setting writes, boot start or battery-optimisation exemption. It reads its own MediaStore files through returned URIs and accesses a selected folder using SAF grants.

Only the launcher and the BIND_QUICK_SETTINGS_TILE-protected tile service are exported. The recording service, gallery, widget receiver and reminder receiver are private. Static shortcuts open the visible launcher rather than accepting remote start commands. PendingIntents are immutable. Backup is disabled for private settings/staging. The source/APK contains no signing key/password.

## New architecture and data handling

MainActivity supplies a visible explicit start with runtime permissions. A typed foreground service owns Camera2 and MediaRecorder on one HandlerThread; destroying the activity does not release capture. Camera type and microphone type are enabled only as needed. Error/disconnect callbacks and recorder limits close resources. A bounded wake lock is renewed during an active operation. No sticky restart or unattended resume is attempted after process death.

A recording is written into app-specific staging alongside an atomic JSON journal. On a successful stop, Android's media parser verifies tracks/duration (or image dimensions), then the file is copied to pending MediaStore output and published, or copied to the user-selected SAF destination. A private index records completed URIs. Staging is removed only after successful publication/indexing. A shared atomic operation gate prevents recovery racing an active capture/save. Empty failed attempts are removed; nonempty incomplete files are retained. Recovery retries parseable staged files and reconciles publication journals.

There are practical limits: copies need free space at both staging/destination and may be slow; a power-loss window can leave a retained file and published duplicate; an interrupted MP4 may be structurally unrepairable; the app media index does not survive uninstall/data clear; no long recording/low-storage/SAF stress test has proved the full recovery model. Recover is a best-effort mechanism, not a guarantee against data loss.

## Feature inventory and parity

“Implemented” below means code exists and compiled. Runtime verification must be read from the test report, not inferred from this table.

| Confirmed original capability | Original evidence | Modern beta / compatibility decision | Verification required |
|---|---|---|---|
| Video recording | q8.b/r8.a + MediaRecorder | Implemented anew with Camera2 + H.264 MP4 | Actual front/rear clips and playback |
| Front/back camera | Camera2/Camera1 settings + shortcuts | Implemented via accessible camera IDs | Physical lens selection |
| Wide/extra camera | Wide-lens shortcut/tile and settings | Exposed only if CameraManager lists it | Vendor lens availability |
| Audio with video / no-audio | Common recorder/audio settings | Implemented, permission requested only when used | A/V synchronisation, silent clip |
| Audio-only recording | SoundService + activity | Implemented AAC M4A foreground service | Actual microphone and playback |
| Photos | TakePhotoService + activity | Implemented JPEG capture | Front/rear images and exposure |
| Resolution | Camera size enumeration | Implemented supported sizes, UI cap 4K | Device encoder/session compatibility |
| FPS/bitrate | Camera2 settings/MediaRecorder | Implemented requests with capability negotiation | Measured output fps/bitrate |
| Encoder/audio fine tuning | Original settings | Fixed H.264 / AAC mono 48kHz 128kbps; custom legacy controls not restored | Documented gap |
| Duration/file limits | MediaRecorder limits | Implemented; default 3.8 GB safety cap | Real limit transitions |
| Pause/resume | Notification broadcast/controller | Implemented controls and notification actions | Actual output continuity |
| Torch/zoom/stabilisation | Settings and Camera2 controls | Implemented when camera reports support | Physical-camera behaviour |
| Background/screen-off intent | Service + wake lock + workaround | Typed FGS with visible user start; no workaround that changes system brightness | Lock/screen-off/OEM tests |
| Live/floating preview | WindowPreview and preferences | NOT RESTORED; preview-free capture | Documented gap |
| Output location / SD card | File/MediaStore/SAF paths | Implemented staging → MediaStore or SAF copy | Revocation/full-disk tests |
| Naming and gallery | Common recorder + GalleryActivity | Timestamp/unique names, open/share/delete; independent new index | File access/playback |
| Automatic schedules/repeat daily | ScheduleWorker/AlarmRecordReceiver | Changed to inexact manual-start reminder; not restored as unattended capture | Reminder and reboot behaviour (reminders do not persist reboot) |
| Widgets/tiles/shortcuts | Manifest and entry classes | New opening widget/tile/front-back shortcuts; manual start required; original per-camera widgets not restored | Launcher/System UI tests |
| Repeat/continuous/dashcam | next-output file + settings | NOT RESTORED; recording stops at limit | Documented gap |
| GPS metadata | setLocation + settings | NOT RESTORED; no location permission | Documented gap |
| Trimming | TrimVideoActivity + mp4parser | NOT RESTORED | Documented gap |
| App password | LoginActivity/password settings | NOT RESTORED | Documented gap |
| Disguise icons/notification styling/hidden extensions | Aliases + settings | NOT RESTORED; transparent named capture notification | Documented gap |
| Volume/hotkey, DND and OEM workarounds | Settings/hotkey tile | NOT RESTORED | Documented gap |
| Localisation/photo advanced/burst controls | Resources/settings | English UI; only basic single-photo capture restored | Documented gap |
| Original settings/data | Existing package/preferences | NOT IMPORTED; package intentionally separate | No in-place migration attempted |
| Android 6–9 | Original minimum 23 | Minimum raised to 29 for scoped-storage-only implementation | Older versions unsupported |

## Release notes

New code-based capture core, explicit current permissions/service types, optional microphone, MediaStore/SAF publication, recovery journal, notification controls, settings and media management. No original executable payload or replacement JNI converter was retained. New package/name/signing identity permits side-by-side testing. This changes much more than the manifest, but does not meet the original request for complete parity. No untested behaviour is described as a confirmed compatibility fix.

## Official documentation consulted

- Android 17 release: https://developer.android.com/blog/posts/android-17-is-here
- Android SDK levels: https://developer.android.com/guide/topics/manifest/uses-sdk-element
- Foreground-service types and prerequisites: https://developer.android.com/develop/background-work/services/fgs/service-types
- Background / while-in-use start restrictions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- Runtime permissions: https://developer.android.com/training/permissions/requesting
- MediaRecorder reference: https://developer.android.com/reference/android/media/MediaRecorder
- MediaRecorder overview: https://developer.android.com/media/platform/mediarecorder
- Android Gradle Plugin 9.3 compatibility: https://developer.android.com/build/releases/agp-9-3-0-release-notes

The official release material identifies Android 17/API 37 as released. SDK repository metadata supplied stable 37.2 revision 2 (preview field 0). The app targets base API 37 and does not claim to require a newer minor API. Current Android guidance requires a visible permitted start for the camera/microphone service unless a defined exemption applies; this reconstruction uses the visible-start route.

## Distributed APK identity

File: `QVR_Offline_Modern_Beta.apk` (45741 bytes).

SHA-256: `59e47c7eea0d74063356e178931de96ac9e8c6229e99f5ea6eb35aed24186054`.

Certificate SHA-256: `15916b430e10bc5d67b5926e7d8004a469d88e7a31fc3a4d1572b0547edf4be3`.
