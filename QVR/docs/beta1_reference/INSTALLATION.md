# Install and test QVR Offline Beta

1. Download `QVR_Offline_Modern_Beta.apk` onto an Android 10+ phone.
2. Keep your existing Quick Video Recorder installed. This beta has the separate name **QVR Offline Beta** and application ID `uk.co.qvr.offline`.
3. Open the APK in your file manager and follow Android's installation prompt. If required, allow that file manager to install this APK, then turn that allowance off afterwards. Do not disable Play Protect or privacy indicators.
4. Open **QVR Offline Beta**, choose Video and a camera, and tap Start. Grant Camera, Microphone if audio is selected, and Notifications. Then tap Start again when ready.
5. For an initial test use 1280×720 / 30 fps, torch off, default output folder. Record at least 10 seconds, then tap **Stop & save** and wait until the status names the saved file.
6. Open **Recordings** and play the file. Check picture, sound, orientation and synchronisation. Default video/photo output is `DCIM/QVR Offline`; audio output is `Music/QVR Offline`.
7. Test front and rear cameras, no-audio video and audio-only recording separately. Test pause/resume, app switching and locking the screen on short recordings before relying on longer captures. Confirm the recording notification and Stop & save action remain available.
8. A chosen output folder or SD-card document provider receives finalised copies. If access is revoked or storage is full, staging is retained. Use **Recording settings → Recover interrupted / unsaved files** after stopping capture.

The beta renders no live camera preview. A supported recording foreground service keeps camera/microphone access after a visible user start; the device may still interrupt it. There is no claim of verified Samsung or screen-off compatibility until tested on that device.

## Updates and signing

The supplied offline baseline is signed with an Android Debug certificate (`1e08a903…`), while the older beta uses the independent compatibility certificate (`6e580835…`). Neither is the new certificate. The new beta's certificate digest is listed in the technical report and signing evidence.

The old compatibility PKCS#12 key was supplied without its password, so a separate RSA-3072 key was generated for the new package. The private signing backup contains that key and its password. Keep it private and backed up: future updates of `uk.co.qvr.offline` need this exact key. The key/password are not included in the APK or source project.

A package/signature change does not transfer the old app's settings or private files. This build intentionally leaves the old app installed under its existing ID; there is no migration or automatic import.

## Revert

Stop and save any active recording, verify completed output in Gallery/Files, and continue using the original app. You can uninstall only **QVR Offline Beta** to remove the new app. Uninstall/data clear deletes its settings, media index and staging, including incomplete or unsaved captures. Export anything important first. Completed default MediaStore output normally remains in Gallery/Files; independently check your chosen folder provider's behaviour.

## Report a problem

Record the phone model, Android and One UI versions, selected camera/size/fps, audio setting, free storage, exact action, displayed status, and whether the saved file plays. A useful first check is 720p/30 fps with the default destination. Include the exact installation error if Android refuses the APK. Do not send the signing key.
