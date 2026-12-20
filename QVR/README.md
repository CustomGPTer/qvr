# QVR Offline 2.4.6-beta1 signed beta

## Languages (from this version)

All on-screen text is in `app/src/main/res/values/strings.xml` (English), with
translations in `values-zh-rCN` (Simplified Chinese), `values-de` (German),
`values-es` (Spanish), `values-fr` (French), `values-pt` (Portuguese, Brazilian
wording), `values-ru` (Russian) and `values-hi` (Hindi). Code reads it through
`Str.t(R.string.name)` or `Str.f(R.string.name, args)`, never as text in the
code. The app follows the phone's language, or the choice in Settings > Theme
settings > Language (Automatic, then each language in its own name); Android 13
and later also list it under the phone's own per-app language setting
(`res/xml/locales_config.xml`). To add a language, copy `values/strings.xml` to
`values-<language>/strings.xml`, translate the text only, keep every name and
every `%1$s` placeholder, then add the language tag and its own-language name to
`Str.LANGUAGES` / `Str.LANGUAGE_NAMES` and the tag to `locales_config.xml`.


An expanded, independent Android recorder built from the supplied modern beta source and the user's five settings screenshots. This is a beta build. Device-specific camera, launcher, lock-screen and background reliability still need physical Samsung testing.

- Package: `uk.co.qvr.offline` · source version code **428** · min Android 10 (API 29) · target Android 17 (API 37).
- The bundled APK is now built and signed as 2.4.1-beta1/code 423 with the original modern-beta identity, including per-icon lenses, video thumbnails/durations, bulk recordings actions and full settings help. See docs/RECORDINGS_SETTINGS_UPDATE.md. See `docs/CAMERA_LENS_UPDATE.md` and the current test report.
- Offline: no internet permission, advertisements, telemetry, Accessibility service or volume-key interception.

## Agreed behaviour

- The screenshots' sectioned settings layout, with green accents and system/light/dark themes.
- Recording icons share main quality, audio, storage and limit settings; every recording widget or launcher shortcut can remember its own exposed camera/lens. Friendly labels retain the Android camera ID. If a saved lens disappears, fallback is restricted to the default camera on the same side and is reported.
- An icon-sized home-screen **widget** starts recording directly without opening the main screen. A second tap stops and saves the active recording. Recording works with Android notifications denied or switched off. Android still receives the required foreground-service notification and controls its visibility; system recording/privacy indicators remain active.
- Recording launcher shortcuts no longer render the white Recording control/Preparing controls page. Their existing component uses a transparent, non-dimming theme with its starting preview and app transitions disabled. It finishes after foreground-service handoff rather than waiting for camera startup. Widgets continue to call the service directly. The launcher/system can control its own cross-task animation; complete absence of that animation needs physical-phone testing.
- Dashcam retention is adjustable, defaults to five, and uses a separate Dashcam folder. Only recordings indexed as dashcam clips are eligible for automatic retention deletion.
- PIN protection covers Settings, recordings and icon management. Quick-start recording remains available without entering a PIN. There is no default PIN.
- New recordings use private app storage when ‘Hide video from system’ is enabled. Existing shared files are not moved. Private recordings can be explicitly played, shared or exported. Uninstall/data clear deletes private originals.
- Default video: 1080p, 30 fps, H.264, microphone audio. Completion notification, start vibration and main timer are on; other optional switches default off. Existing compatible preferences and the media index are retained, with the agreed capture defaults applied once during migration.
- Camera2 is the default. Legacy Camera1 is selectable. Unsupported settings use supported alternatives and are reported in **Recording details**; a failed start gets one conservative 720p/H.264 retry.
- **Larger home-screen icons:** the normal widget image is 72dp instead of 52dp, with outer padding removed and 14sp labels. Selected artwork is no longer shrunk inside a forced green circular frame. Each saved icon has a 75–135% size adjustment; available launcher space may limit the result. Existing widgets refresh after update.
- **Ten built-in original icons:** Shopping, Car, Clock, House, Electricity, Calculator, Calendar, Notes, Music and Weather. Open SELECT ICON FROM ICON PACK; the built-in collection is always available without another icon-pack app. Designs use colourful rounded squares. Choosing artwork does not change the recording action.
- **Settings position:** returning from subpages preserves the Settings position. Pressing Home/leaving QVR starts a new settings visit, which resets the position. The position is not stored in preferences; app/process restarts reset it. Theme/configuration recreation within the same visit can preserve it.
- **Volume-key operation is removed.**
- **Notifications are optional:** use Settings → General settings → Notifications to turn app notifications on/off in Android. This never blocks camera/microphone recording. When alerts are off, stop via the widget or QVR’s Stop & save button.

## Screenshot feature coverage

| Section | Implemented controls |
|---|---|
| General | Notifications control (opens Android settings); optional completion notification; separate start/stop vibration; optional Do Not Disturb access; start/stop sounds; optional notification pause/resume and torch buttons; output folder/SD-card picker; battery-optimisation settings link |
| View | Camera2/Camera1; front/rear and exposed physical lenses; wide-lens compatibility enumeration; recording torch; focus modes; capability-checked noise reduction; supported stabilisation; live preview; main timer; notification title |
| Video | Filename date format/custom pattern, prefix and extension; optional recent GPS metadata; fixed/automatic orientation; camera resolution; aspect-aware size selection; requested frame rate/bitrate; H.264/HEVC/MPEG-4/H.263; audio source/bitrate/sample rate; no-audio video; zoom; white balance; colour effects; low-light scene/compensation; exposure |
| Repeat | Time and file-size limits; automatic repeat with unlimited or total-clip count; early-size watchdog compatibility switch; dashcam rolling retention with adjustable count |
| Shortcuts | Editable labels; Gallery images; ten built-in icons and compatible installed icon packs; per-icon size slider; default icons; front/rear/selected-camera/open-app/flashlight actions; custom widget creation; alternative pinned launcher shortcuts; dynamic shortcut manager |
| Widgets | Configurable front/rear recording and flashlight controls; tap active recording icon to stop and save; recording badge |
| Security | Hide the in-app recordings list; private storage for new recordings; explicit export/share/play; salted PIN hash and retry delay; protected screens relock on leaving |
| Theme | Follow system, light or dark |

The existing photo, audio-only, file recovery and manual recording-reminder functions are retained.

## Quick start

1. Install the signed version-code 423 APK with the original identity over the existing Modern app. The bundled release contains the per-icon lens update.
2. Open QVR and grant camera/microphone permissions when asked. Notification permission is optional. Test a short normal recording and playback.
3. Open **Settings → Back Camera Recorder** or **Front Camera Recorder**.
4. Set a name and choose an image, compatible icon-pack image, or default icon.
5. Tap **MAKE A NEW SHORTCUT**, then confirm adding the widget on the home screen. If your launcher cannot pin from the app, use its **Widgets → QVR** picker and select the saved icon.
6. Tap the home-screen recording icon to start; tap again to stop and save. No main recorder page is needed for the widget path.

## Practical limits

- Camera controls are hardware dependent. Samsung may restrict ultrawide/telephoto access; the app cannot invent camera IDs or bypass the manufacturer's camera service.
- ‘Night vision’ uses a supported low-light scene or exposure compensation. It does not add infrared hardware.
- Frame rates are for regular camera sessions. A separate constrained high-speed capture engine is not included; unsupported high rates fall back.
- Repeat files are finalised and recording restarts between them. Small gaps are possible. The watchdog is an alternative file-size trigger, not a promise of gapless recording.
- Camera1 preview works best when starting from the open recorder screen. Reattaching a legacy preview after leaving that screen can require stopping and starting again. Camera2 is recommended for preview.
- GPS metadata uses a last-known fix less than ten minutes old. No fix means no GPS tag, with a report. There is no continuous background location tracking.
- Different filename extensions do not convert or encrypt MP4 content. A custom extension can stop other players or galleries recognising the file.
- PIN protection is an application access gate, not file encryption. Shared/exported copies can be accessed outside QVR. Private files are exposed to external players only through explicit per-file read grants.
- Hiding applies to **new** recordings; an existing public recording remains where it was saved.
- Abrupt power loss/process termination can leave unplayable MP4 staging files. Recovery retains non-empty incomplete files; it does not reconstruct a missing MP4 index.
- No unattended scheduled camera capture or automatic start at boot is added. The reminder still asks the user to start manually.

## Build

Android Studio / Gradle: JDK 17+ (validated with JDK 21), AGP 9.3.3, Gradle 9.5.0, SDK Platform 37, Build Tools 37.0.0. Set `local.properties` to your installed SDK, then:

```bash
./gradlew :app:assembleRelease :app:lintRelease
```

The Gradle release is unsigned. The distributed build uses the existing SDK/ECJ route with the same Java sources:

```bash
export ANDROID_HOME=/absolute/path/to/android-sdk
export ANDROID_PLATFORM_JAR="$ANDROID_HOME/platforms/android-37.2/android.jar"
export QVR_KEYSTORE=/private/path/QVR_Modern_Signing_Key.p12
export QVR_PASSWORD_FILE=/private/path/signing-password.txt
python3 scripts/build_sdk.py
python3 scripts/test_host.py
python3 scripts/validate_apk.py build-sdk/QVR_Offline_Modern_Beta.apk
```

The signing key/password are **not included** in the project folder or the APK. The enclosing PRIVATE recovery bundle supplies them separately under signing/; keep that bundle private. `ECJ_JAR` is optional; without it the raw build uses the JDK compiler main class.

Official sources for dependency installation:

- Android SDK: https://developer.android.com/studio
- Compiler: https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.42.0/ecj-3.42.0.jar (SHA-256 `29f6d3918ee02db4400c103bc25dd90a22491c3a395867d9393070cb96a7dd29`)

## Validation

See `docs/TEST_REPORT.md` for tests actually executed and `docs/TECHNICAL_REPORT.md` for design and constraints. `validation/SmokeInstrumentation.java` exercises screen coverage, private publication, retention isolation, PIN checks, camera selection, Camera2 start/pause/resume/background/save, timed repeat and Camera1 capture when an Android device/emulator is available. Merely supplying a test does not mean it passed.

`docs/beta1_reference/` is historical evidence for version 2.0.0-beta1, not a description or test result for this release. Later historical reports are in `docs/beta2_reference/` and `docs/beta3_reference/`.

### Notification-denial regression checks

`python3 scripts/test_notification_entrypoints.py` inspects the compiled service, main screen, launcher setup and widget-setup entry points for notification-permission gates, while retaining camera/microphone checks and typed foreground startup. A JDK providing `javap` is required. This is static validation.

For on-device regression testing on a fresh test installation with camera/microphone already allowed, deny POST_NOTIFICATIONS before running the instrumentation. Run `adb shell am instrument -w -e notifications denied uk.co.qvr.offline.validation/.SmokeInstrumentation`. The instrumented suite then checks camera and shortcut/service-intent start/stop with notification alerts denied. No on-device success is claimed for this release.

### Quick-action UI regression checks

`python3 scripts/test_quick_actions.py` validates the compiled no-content shortcut, transparent/no-preview/no-animation theme, direct widget service route, separate explicit permission setup and foreground-service acknowledgement order. These are static checks, not a physical Samsung animation/capture test.

If a camera or microphone permission is revoked, recording icons show an error toast and do not open setup or request permissions. Open QVR and grant access deliberately, then use the icon again. Existing recording shortcuts target the same component and therefore pick up the no-control-page implementation on update. The primary app icon and an explicitly chosen Open QVR action still open the main app.

### Interface update checks

The host suite now also exercises SettingsScrollState and WidgetSizing, including the Home-before-pause race, same-visit return/recreation, fresh-visit reset, scaling and host-size limits. `scripts/test_interface_assets.py` checks the ten assets, packaged resources and compiled interface wiring. The editable SVG sources and rendered Android PNGs are included. `scripts/create_builtin_icons.py` and `scripts/render_builtin_icons.cjs` regenerate the original artwork; Sharp is only needed to regenerate PNGs, not to build the APK from the supplied assets.
