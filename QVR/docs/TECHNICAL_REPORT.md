# QVR Offline 2.2.0-beta5 technical report

## Scope and identity

This changes the supplied independent Java reconstruction, not the proprietary original Quick Video Recorder. Package `uk.co.qvr.offline`, version code 420, API 29 minimum, API 37 target. The distributed APK uses the supplied modern-beta key, allowing an in-place update of version codes 400, 410, 411 and 412. Original proprietary-app settings/data are not imported.

## Components

- `AppSettings`: one-time migration, agreed defaults, typed preference snapshot and camera selection for each user-triggered start. PIN material/media index/icon paths are excluded from capture intents. It also tracks torch callbacks and recovers QVR's Do Not Disturb rule after a previous process died.
- `UiActivity`, `ProtectedActivity`, `SettingsActivity`: flat sectioned settings layout, green accents and dark mode. Protected pages do not initially inflate recordings/settings until their PIN gate succeeds, and relock on leaving. Setting changes are blocked during active capture.
- `MainActivity`: capture controls, optional live TextureView preview, timer, details, gallery/settings links, manual reminders and recovery. Starts the service directly when permissions are already available; otherwise uses the permission setup screen.
- `QuickStartActivity`: transparent launcher shortcut entry with no content view, control page or permission request. Its component name is retained for already-pinned shortcuts. It begins the service from onResume and finishes after the service acknowledges typed foreground startup (or failure), without waiting for camera preparation. `RecordingSetupActivity` is a separate unexported, visible permission setup opened deliberately from the app. Icon-sized widgets bypass both activities.
- `RecordingService`: typed camera/microphone foreground service, serial handler-thread ownership, Camera2 sessions and legacy Camera1, codec/camera negotiation, explicit adjustment reports, bounded wake lock renewals and low-storage stop. A startup failure has one conservative retry. Camera2 physical IDs are used through logical-camera OutputConfigurations, rather than assuming hidden lenses can be opened directly.
- `CapturePolicy`, `CaptureOptions`, `CameraCatalog`: orientation/size/rate policy, option translations and camera enumeration.
- `MediaFiles`: staged recording, journal, track/container validation, private or MediaStore/SAF publication, index and interrupted-file recovery. Publication destinations are snapshotted when a clip is created.
- `RecordingProvider`: unexported, read-only private recording provider. Paths are canonicalised and constrained to the private recordings root; external playback/share requires explicit read URI grants. It does not offer external write/delete access.
- `GalleryActivity`: protected media listing, explicit open/share/export and confirmed deletion.
- `IconStore`, `ShortcutEditorActivity`, `ShortcutManagerActivity`, `WidgetConfigureActivity`, `RecorderWidget`: saved label/image/action configurations, bounded gallery image decoding, compatible icon-pack drawable selection, direct-start widget PendingIntents, pinned launcher alternatives and dynamic shortcuts. Widget pin-success callback alone is mutable to receive the system-supplied widget ID; recording intents are immutable.
- `Flashlight`, `FlashlightActivity`: explicit user-controlled torch operation, or service torch control while recording.
- `RecorderTile`, `ReminderReceiver`: existing opening Quick Settings tile and manual-start reminder.

## Built-in icons, sizing and Settings visits

BuiltInIcons maps ten original SVG-based designs to packaged 512px drawable-nodpi PNGs. IconStore renders a 384px bitmap, preserving supplied artwork/alpha without adding the earlier green circle/crop. A built-in selection is saved independently as the builtin key; choosing Gallery or an external pack clears it. Appearance changes retain the label, recording action and size preference.

The normal widget is 72dp (formerly 52dp), with no outer layout padding and a 14sp single-line label. A per-icon widget_scale value controls 75–135%. WidgetSizing constrains the image to the available host width/height after a label allowance. API 31+ uses RemoteViews.setViewLayoutWidth/Height with DIP units. API 29–30 choose the nearest 56/72/88dp layout. onAppWidgetOptionsChanged recalculates sizing, and MY_PACKAGE_REPLACED refreshes existing widgets without starting capture.

SettingsScrollState keeps a non-persistent position keyed to a per-process foreground-visit token. SettingsActivity captures before onPause (before PIN onStop wipes its view), and restores after global layout so the scroll range exists. A restore-pending flag prevents an unmeasured replacement view from overwriting the saved position with zero. Configuration state is accepted only within the same visit; a new process or visit resets it.

UiActivity marks deliberate child/picker intents FLAG_ACTIVITY_NO_USER_ACTION. Genuine Home/user-leave hints advance the visit token; programmatic HOME intents are not exempted. Normal Back/finish and configuration changes do not begin a new visit. System pin prompts have an explicit prompt guard. This allows subpage round trips while resetting after Home, without persisting the user's old position across app restarts. Protected screens retain their PIN gate and secure-window behaviour.

## Quick-action control-screen fix

QuickStartActivity extends Activity directly instead of UiActivity. It does not inflate any controls, set an app theme at runtime, request camera/microphone permissions, or wait for full camera preparation. The manifest selects a translucent, transparent, non-dimming QuickActionTheme with windowDisablePreview and no window animations. API-guarded opening/closing transition overrides and no-animation flags on newly created shortcut intents further suppress QVR transitions. The flashlight activity shares the same theme.

Normal starts happen from onResume. The transparent activity waits for startRequestsHandled to change after startForeground succeeds, or after a failure is reported, then finishes. This keeps the permission-eligible handoff from being abandoned before foreground-service startup. It is a resumed translucent activity, not a NoDisplay activity. Widgets still use a direct foreground-service PendingIntent. No additional permission or privacy-indicator bypass is introduced.

Camera/microphone permission setup is deliberately separate. Missing permissions in a recording shortcut produce a toast and finish; MainActivity/ShortcutEditorActivity can explicitly open RecordingSetupActivity for permission setup. The old setup_only extra redirects there only for compatibility with deliberate setup callers.

This removes the app-rendered white control page. Launcher/system-controlled cross-task animations cannot be guaranteed absent across OEM launchers and need physical testing. Android's shortcut API uses activity intents, whereas a recording widget directly targets the service.

## Notification permission fix

Notification permission is no longer a startup prerequisite in RecordingService, MainActivity, QuickStartActivity or ShortcutEditorActivity. Camera/microphone checks remain. Recording does not request notification permission implicitly. Settings → Notifications opens Android’s app notification settings and shows the current app-level state.

The service still calls startForeground with the required notification and declared camera/microphone types. Alert visibility is controlled by Android. Status updates skip ordinary notification posts when permission is absent, and a permission-revocation race cannot stop capture or prevent stop/save cleanup. Completion posting is similarly guarded. With alerts disabled, the widget toggle and main Stop & save controls remain available.

## Capture and fallback

Settings become an immutable per-session Bundle. Camera output dimensions are selected from supported even sizes; aspect preference is optional. Frame rates are negotiated against regular-session camera ranges and codec capabilities. Bitrate is clamped to codec limits. Focus, white balance, effects, noise reduction, stabilisation, zoom and exposure check the relevant camera characteristics. Unsupported controls produce notes. Legacy Camera1 reports controls for which it has no standard equivalent.

A failed start is retried once with 720p, 30 fps, H.264, default audio and conservative camera controls. This retry is not a guarantee that a busy/blocked camera will become available. The actual negotiated configuration and notes are saved under Recording details. Unsupported requests never become dummy successful toggles.

Preview joins Camera2 capture sessions as an additional output. Camera1 preview is best started from the visible main recorder and may require a new recording after returning from background. Low-light mode uses a supported scene or exposure compensation, not infrared. GPS tagging uses an available fix younger than ten minutes; missing/revoked location access does not prevent video recording.

## Clip rotation and retention

A time/file limit finalises the current clip. Repeat and dashcam modes can open the next clip while preserving the foreground service. Files are finalised and published before proceeding; gaps are possible. Repeats can be unlimited or bounded by a total number of successfully started clips. A failed save prevents automatic continuation.

The ‘Fix repeat’ switch uses a one-second size watchdog and rolls at approximately 95% of the selected size threshold if the device does not reliably issue its recorder callback. It applies only when a file-size limit is enabled.

Dashcam clips are marked in the index and saved in the separate Dashcam subfolder for private, MediaStore and chosen SAF destinations. Retention sorts only marked dashcam entries by creation time, deleting the oldest until the chosen count is met. It never selects ordinary recordings. A failed deletion stops automatic continuation and reports the retention failure.

## Storage and protection

Private mode copies validated final files into the internal app recordings directory and serves explicitly selected media through the private provider. Default shared output is DCIM/QVR Offline or Music/QVR Offline. A selected SAF destination is retained with read/write URI access. Old shared recordings are not moved when private mode is enabled. Export creates a separate user-selected copy; the original is retained.

The PIN is stored as PBKDF2-HMAC-SHA256 (120,000 iterations, 256-bit hash, random 24-byte salt), checked using a constant-time hash comparison. Wrong attempts have delays, including a 30-second delay after five failures. This is access control, not encryption. Screen capture is blocked on protected pages while PIN protection is active. Explicitly shared/exported files are outside that access gate.

No internet, Accessibility, global volume-key, broad package-visibility or broad storage permission is present. Camera, microphone, notification, wake lock, vibration, optional DND and optional location permissions are declared. DND is applied only with user-granted access and released on stop; persisted cleanup information permits recovery on a later process start after a crash. An abrupt kill can leave DND active until QVR is reopened or the user changes Android settings.

## Build and validation boundaries

Sources compile against the official Android 37.2 SDK stubs with ECJ 3.42.0 and are desugared by D8, packaged with AAPT2, aligned with zipalign and signed with apksigner from Build Tools 37.0.0. Android Gradle Plugin lint runs separately against the same sources. No native libraries are bundled. The private signing material is excluded from the source package and APK.

See TEST_REPORT.md for actual test outcomes. Hardware behaviours still requiring Samsung validation include camera/lens exposure, recording start from the Samsung launcher widget, screen-off survival, torch changes, high rates/resolutions, legacy capture, audio routes and OEM battery policy. An emulator result is not physical-device qualification.

## Android references

- Foreground-service/widget camera start exceptions: https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start
- MediaRecorder: https://developer.android.com/reference/android/media/MediaRecorder
- Logical/physical camera access: https://developer.android.com/reference/android/hardware/camera2/CameraManager
- Widget pinning: https://developer.android.com/reference/android/appwidget/AppWidgetManager
- Legacy camera API: https://developer.android.com/media/camera/camera-deprecated/camera-api
