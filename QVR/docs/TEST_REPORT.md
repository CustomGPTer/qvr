# QVR 2.4.0-beta1 / 422 — verification

Date: 17 November 2026. Package uk.co.qvr.offline, minSDK 29, targetSDK 37.
Built from the supplied 2.3.0-beta1 / 421 source with the bundled offline SDK/ECJ toolchain.

## Executed checks

- Resource/manifest linking, complete Java compilation and D8: PASS.
- 459 host assertions: 51 capture-policy, 231 settings/widget, 177 recordings/export/help: PASS.
- New host tests cover duration boundaries including hours, duplicate/case-insensitive export names, a multi-buffer copy, missing input, read/write/flush failures, and help data integrity.
- Artwork/interface/compiled camera selection routing: 8 checks PASS.
- Transparent shortcut/direct-widget routing: 6 checks PASS.
- Notification entry points/settings control: 6 checks PASS.
- Manifest/permissions/offline policy, ZIP integrity, duplicate entries, DEX and absence of private keys/native libraries in the app: PASS.
- Actual APK manifest: uk.co.qvr.offline, versionCode 422, versionName 2.4.0-beta1, minSDK 29, targetSDK 37: PASS.
- Cryptographic v1/v2/v3 signatures verified using apksigner with verifier minimum 23: PASS.
- Certificate matches the actual user-supplied 421 APK: PASS.
- 16 KB zip alignment: PASS.
- Device instrumentation updated for settings-help groups and recordings selection. Compiled, DEXed, packaged and signed: PASS. Execution NOT RUN.

APK SHA-256: efc1e76f8c8355503cf47ccc9495f81a4fc51b68fd699aaf9e513169913bf145
Certificate SHA-256: 15916b430e10bc5d67b5926e7d8004a469d88e7a31fc3a4d1572b0547edf4be3

- Complete-tree relocated offline rebuild with unavailable proxy endpoints: PASS, all 459 host assertions and original certificate.

## Limits

No emulator/physical Android device is connected. Rendered layout, real video thumbnail extraction, per-file durations on existing Samsung clips, actual folder picker/bulk export/delete, rotation during jobs, cancellation, provider failures, PIN lifecycle and hardware recording are not newly device-tested. Host checks establish helper behaviour and compiled wiring, not end-to-end phone success. Android lint/Gradle was not run; older lint reports remain historical.

Current evidence: verification/2_4_0. Older verification and docs/evidence refer to earlier releases.

## On-phone acceptance

1. Install over the current app without uninstalling. Verify existing recordings/settings remain.
2. Open Recordings: existing private/shared videos should show a frame and a matching duration. Scroll quickly to check rows retain the correct thumbnail/duration. Check a clip over one hour, an audio file and an unavailable file.
3. Tap Select, choose individual rows, Select all, Deselect all and Done. An empty selection must disable export/delete. Long-press should begin selection.
4. Export several private/shared files to a new subfolder; cancel once, then export successfully. Check all copied files play and originals remain. Export to the same folder again and check existing files are retained with numbered alternatives. Also try limited free space/revoked folder access and verify failed totals/partial-file cleanup reports.
5. Rotate during folder picking and export. Keep the app process alive. Expect one batch, a continuing progress count and one final result. Lock/reopen with PIN enabled and check protected content remains gated.
6. Cancel a bulk delete confirmation first. Then test on disposable clips only: exactly the selected original files should disappear, with exported copies kept. Verify a failed deletion remains listed and is reported.
7. At the bottom of Settings open every help group; check scrolling, readability, dark mode and return position. Recheck recording widgets/shortcuts and the chosen camera/lens after update.

An in-process retained worker supports configuration changes. A force stop/process termination is not a resumable job; check the destination for incomplete copies before retrying. QVR does not claim successful export until all copy streams close successfully.
