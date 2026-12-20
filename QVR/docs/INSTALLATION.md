# Install and use QVR Offline 2.2 beta

Stop and save any current recording, then install `release/QVR_Offline_Modern_Beta.apk` over the existing modern beta. The package and signing certificate are unchanged. Back up any important private recordings before uninstalling or clearing app data; neither is required for this update.

Open QVR, make a short recording, and grant camera/microphone access in the separate setup screen, stop and check playback. Recording settings are in the separate **Settings** page.

## Add your recording icon

Open **Settings → Back Camera Recorder / Front Camera Recorder**. Change its name and choose an icon from Gallery, the ten built-in icons under SELECT ICON FROM ICON PACK, a compatible installed icon pack, or the default. Select **MAKE A NEW SHORTCUT** and accept the home-screen widget prompt.

This creates an icon-sized widget. Tap once to start recording directly; tap again to stop and save. All recording icons stop the currently active QVR recording if one is running. The camera comes from the icon; quality, audio, destination and limits come from main settings.

If direct widget pinning is unavailable, hold an empty space on the home screen, open Widgets, add QVR, and choose your saved icon. Recording launcher shortcuts now use a transparent hand-off and do not render QVR’s recording control page. Existing recording shortcuts that opened that page are fixed by the update because their component name is retained. The app suppresses its starting preview and transitions; a launcher-controlled cross-task animation may still occur. For a control that never launches an activity, use the icon-sized widget made by MAKE A NEW SHORTCUT. Recreate much older shortcuts that directly opened the main app if needed.

**Notifications are optional.** Open **Settings → General settings → Notifications** to turn them off/on in Android. Recording still starts with notifications denied or disabled. When notifications are off, use the same home-screen widget again or open QVR and tap **Stop & save**. Android’s system active-app/recording indicators remain. The separate **Recording complete** switch controls end-of-recording alerts when Android notifications are allowed. Optional notification Pause/Resume and Torch buttons only appear when the recording notification is visible.

## Privacy and PIN

‘Verify user’ asks you to set a 4–12 digit PIN. It protects Settings, recordings and shortcut management. Recording icons work without the PIN. No default password is provided. There is no PIN reset that preserves inaccessible private data.

‘Hide video from system’ changes where **new** recordings are saved: private QVR storage. To keep a recording outside QVR, use **Recordings → file → Export a copy** or Share. App-private recordings are deleted by uninstall/data clear. Existing videos already in Gallery remain there.

‘Hide video in gallery’ hides the list inside QVR. Turn it off in Settings to show the list again. A custom extension is not encryption.

## Dashcam

Tap the Dash cam mode row to choose how many clips to keep (default five), and enable its switch. Clips go to a separate Dashcam folder. Set a time or size limit; otherwise dashcam uses ten-minute clips. Only dashcam clips are automatically deleted. Normal recordings are retained. Small gaps between clips are possible.

## Device checks

Before relying on this beta, check normal start/stop, your custom front/rear widgets, background and screen-off capture, microphone playback, private export, timed repeat and dashcam retention on the intended Samsung device. Use the battery-settings link to choose an appropriate background allowance. Camera2 is recommended; Camera1 is a compatibility option with fewer standard controls.

## No control screen when tapping a recording icon

Widgets directly start/stop the service. Recording launcher shortcuts use a transparent entry point and finish after service handoff; no toolbar, white page or Preparing recording controls message is created. Set up permissions once inside QVR. If permission is missing later, the icon reports it with a toast and asks you to open QVR; it does not launch a setup page automatically. Android’s required recording/privacy indicators are unchanged.

## Match your other home-screen icons

The widget's normal image is larger, with reduced padding and larger label text. Open its shortcut/widget editor and tap HOME-SCREEN ICON SIZE to adjust 75–135%; 100% is the new normal size. Changes update widgets using that saved icon. Home-screen cell size can limit enlargement. Android 10–11 use nearby 56/72/88dp presets; Android 12+ supports the precise size. The artwork itself has no extra QVR green ring or circular clipping.

## Built-in icons

SELECT ICON FROM ICON PACK offers Shopping, Car, Clock, House, Electricity, Calculator, Calendar, Notes, Music and Weather. If there are no external compatible packs, the built-in grid opens directly. Icon appearance and recording action are independent. Labels and front/back camera choices are retained when artwork changes.

## Settings position

Back from a widget/shortcut subpage returns to the prior Settings position. Pressing Home and reopening QVR resets Settings to the top, including when Home was pressed from one of its app subpages. Closing/restarting QVR also starts at the top. Explicit picker/subpage flows preserve the current visit. PIN protection still relocks when leaving protected screens, with the Settings position restored after unlocking within the same visit.
