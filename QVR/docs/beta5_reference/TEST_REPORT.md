# QVR Offline 2.2.0-beta5 test report

Date: 14 November 2026. Package `uk.co.qvr.offline`, version code 420.

## Requested changes

- Larger home-screen widget artwork: 72dp normal image instead of 52dp, removed outer padding, 14sp label and per-saved-icon 75–135% size slider. Available launcher space is respected. Existing widgets refresh after APK update.
- Ten original colourful rounded-square built-in choices: Shopping, Car, Clock, House, Electricity, Calculator, Calendar, Notes, Music and Weather. They are packaged and available from SELECT ICON FROM ICON PACK without installing an external pack. Appearance does not change the recording action.
- Settings retains its position when returning from widget/shortcut subpages. Pressing Home/leaving QVR begins a new visit and resets the position, including the race where Home is reported before onPause. Closing/restarting the app also resets it.

## Executed checks

| Check | Result | Evidence |
|---|---|---|
| Java/resource compilation, D8, APK packaging/signing | PASS | `evidence/build.log` |
| Existing capture policy | PASS: 51 assertions | `evidence/host-tests.txt` |
| Settings visit and widget-size policy | PASS: 231 assertions, including child returns, same-visit recreation, Home-before-pause, fresh-process/visit reset, scaling and host-space constraints | `evidence/host-tests.txt` |
| Artwork, packaged assets and interface wiring | PASS: seven checks, including ten distinct 512px icons with editable SVGs, nearly full-size artwork, APK asset inclusion, larger layout, no forced circle/green frame, slider/resize/update wiring and Settings pause/restore hooks | `evidence/interface-regression.txt` |
| No-control-page quick actions | PASS: six compiled route/theme checks | `evidence/quick-actions-regression.txt` |
| Optional notification behaviour | PASS: six compiled entry/control checks | `evidence/notification-regression.txt` |
| Android release lint | PASS: no errors/fatal issues; counts in release metadata | `evidence/lint-results-release.xml`, `.txt`, `.html` |
| APK manifest/ZIP/DEX/secret/native-library checks | PASS | `evidence/static-tests.txt` |
| Signing certificate matches uploaded modern beta | PASS | `evidence/apksigner.txt`, `evidence/signing-compatibility.txt` |
| APK package/version/SDK inspection | PASS: `uk.co.qvr.offline`, 420 / 2.2.0-beta5, min 29 / target 37 | `evidence/apk-badging.txt` |
| ZIP/page alignment | PASS | SDK zipalign `-c -P 16 4` |
| Updated device instrumentation compiles/signs | PASS (compilation only) | `evidence/validation-build.log` |
| Icon artwork visual inspection | PASS: contact sheet reviewed; ten consistent rounded-square designs, distinct symbols and colours | `evidence/builtin-icon-preview.png` |

Widget sizing uses precise DIP dimensions on Android 12+. Android 10–11 use the nearby 56/72/88dp layout presets. Host grid dimensions can limit enlargement. The larger default and slider do not guarantee pixel-identical dimensions to every OEM launcher icon.

## Runtime/phone status

**NOT RUN on a phone.** No Samsung is connected. The earlier Android 17 software-emulator startup did not execute these application tests. Host policy and compiled-wiring checks do not prove Samsung lifecycle/rendering behaviour.

The supplied instrumentation now includes an actual Settings → shortcut editor → Back round trip and a foreground-visit reset check, plus decoding every built-in asset. Its existing camera, repeat, privacy/PIN, notification-denied and transparent shortcut checks remain. It is intended for a fresh test installation because it changes preferences and creates test media. The visit-boundary check is a controlled lifecycle check, not a physical Samsung Home-button test.

## Physical acceptance

1. Stop/save and install over the existing beta. Confirm existing widget icons refresh and remain one-tap record/second-tap stop controls without opening the recorder page.
2. Compare a widget with adjacent Samsung app icons. In the icon editor, use HOME-SCREEN ICON SIZE if needed. Check labels and a resized widget.
3. Open SELECT ICON FROM ICON PACK and choose each built-in design. Check its preview and the resulting home-screen widget/launcher shortcut. Confirm label/camera action are retained and Gallery/external/default selections still work.
4. Scroll Settings to widget/shortcut options, open each subpage, press Back and confirm the previous position. Repeat with PIN protection enabled and unlock on return.
5. Press Home from Settings, reopen QVR, and confirm Settings starts at the top. Repeat after Home from a shortcut editor, and after closing/restarting QVR. Deliberate child/picker flows should preserve the current visit.
6. Check capture, audio playback, notification-disabled recording, background/screen-off operation and transparent launcher shortcuts on the intended phone.

The build remains a beta pending device checks. Historical reports under beta reference folders are not validation of this release.
