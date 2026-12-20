<p align="center"><img src="screens/qvr-icon.svg" width="96" height="96" alt="QVR icon"></p>

<h1 align="center">QVR</h1>

<p align="center"><b>A quick video recorder.</b><br>A free Android app, in beta. No adverts, no tracking, no internet access.</p>

<p align="center"><a href="https://torusapps.com/qvr/"><b>Download QVR APK</b></a> &nbsp;·&nbsp; <a href="https://torusapps.com/apps/">All Torus apps</a> &nbsp;·&nbsp; <a href="https://torusapps.com/qvr/privacy/">Privacy policy</a></p>

<p align="center"><img src="screens/qvr-1.webp" width="220" alt="QVR screen 1"> <img src="screens/qvr-2.webp" width="220" alt="QVR screen 2"> <img src="screens/qvr-3.webp" width="220" alt="QVR screen 3"></p>

## Open source

QVR is free and open source under the [GNU GPL version 3](LICENSE), with the additional terms in [NOTICE](NOTICE). Anyone can read the code, check what it does and build it themselves.

- **Source code:** the [`QVR/`](QVR/) folder.
- **How it is secured:** [SECURITY.md](SECURITY.md) explains what it protects against and how.
- **Every release is checked:** the [Verify release](../../actions/workflows/verify.yml) workflow builds QVR from this code and confirms the published APK matches it file for file (apart from its signature).
- **Forks are welcome,** but they must keep the credit "Based on QVR by Jonathan Jackson – torusapps.com" in their About screen, use their own name and icon, and stay under GPL-3.0.
- **Questions and ideas:** [Torus Apps community](https://github.com/CustomGPTer/torus-community/discussions).

### Build it yourself

Linux or WSL, Python 3, JDK 21, Android SDK Platform 37.2 and Build Tools 37.0.0:

```
cd QVR
export ANDROID_HOME=/path/to/android-sdk
python3 scripts/build_sdk.py
python3 ../.github/verify_apk.py QVR.apk build-sdk/aligned.apk
```

The last line compares your build with an APK downloaded from torusapps.com or the Releases page.

## About QVR

QVR starts recording in one tap and keeps going with the screen off. The new version, in beta.

### Recording

- **One-tap icons and widgets:** Start and stop from the home screen, with icons from ten built-in designs, your photos or an icon pack.
- **Screen off:** Recording carries on with the screen off or while you use other apps.
- **Camera and lens:** Back, front or a chosen lens, with Camera2 or the older camera system.
- **Quality:** Resolution, frame rate, bitrate and codec, with sound on or off.

### Long recordings

- **Limits and repeat:** Stop or start a new file after a set time or size.
- **Dashcam mode:** Keeps the newest clips in their own folder and removes the oldest.
- **Pause and resume:** From the main screen or the notification.

### Your recordings

- **Recordings list:** Each video with its length. Play, share or export.
- **Select several:** Export copies to a folder you choose, or delete them together.
- **Private storage:** New recordings can be kept inside QVR, out of the gallery.

### Privacy and care

- **PIN lock:** Protects settings and recordings. Quick-start recording still works.
- **No internet permission:** QVR has no way to connect to the internet.
- **Help for every setting:** Seventy-three plain explanations at the bottom of Settings.

## A Kimcy929 Quick Video Recorder alternative

Looking for **Quick Video Recorder by Kimcy929**? QVR is a free **quick video recorder** and **background video recorder** for Android that does the same job: one-tap recording icons, recording with the screen off (a screen-off, hidden video recorder that starts without opening the app), dashcam mode and repeat recording. Kimcy929's app was last updated in 2021 and its Exodus Privacy report lists an advert kit and two trackers. QVR has none, has no internet access, and adds private storage and a PIN lock.

QVR is an independent app. It is not made by, or connected with, Kimcy929.

> **Please read before you download:** Some uses of QVR can break the law. [What the law says](https://torusapps.com/law/#qvr).

## Download the QVR APK

- **Official download:** [torusapps.com/qvr](https://torusapps.com/qvr/), where you confirm you have read the note above before the APK downloads.
- **Needs:** Android 10 or later. **Works on:** phones, tablets, foldables.
- **Updates:** the free [Torus Apps](https://torusapps.com/torusapps/) app installs every Torus app and keeps them up to date.

## Privacy

| Adverts | Trackers | Internet access |
| :---: | :---: | :---: |
| None | None | No |

Full details: [privacy policy](https://torusapps.com/qvr/privacy/) and [terms of use](https://torusapps.com/qvr/terms/).

---

QVR is developed by Jonathan Jackson, is open source under GPL-3.0, and is one of the free Android apps at [Torus Apps](https://torusapps.com/), all with no adverts and no tracking. Questions: [hello@torusapps.com](mailto:hello@torusapps.com).

If it's useful to you, you can [buy me a coffee](https://torusapps.com/coffee?from=github). Even one helps, and nothing is ever locked.
