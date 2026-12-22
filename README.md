# Open Headunit Bike

<p align="center">
    <img src="https://github.com/user-attachments/assets/579b7b03-23e0-4eda-a05d-c51d28a72113"
    alt="Headunit Logo"
    height="200">
</p>

Open Headunit Bike turns an old Android phone into an Android Auto screen for a **motorcycle or scooter**. Mount the old phone on the handlebar; your main phone stays in your pocket and runs Android Auto, Google Maps and your music.

It is a fork of [Open Headunit](https://github.com/andreknieriem/open-headunit) by André Rinas, itself a revived version of Michael Reid's original [headunit](https://github.com/mikereidis/headunit). This fork keeps Android Auto and drops everything that only makes sense in a car.

**Contents:** [What's different](#whats-different-from-open-headunit) · [Two-wheeler routes](#two-wheeler-routes-in-google-maps) · [Install](#install) · [Installing split APKs](#installing-split-apks) · [Backing up Android Auto](#backing-up-android-auto) · [Connecting](#connecting) · [On the ride](#on-the-ride) · [Known issues](#known-issues) · [Building](#building) · [Credits](#credits)

## What's different from Open Headunit

**Added for bikes**
- **Motorcycle by default.** The head unit tells your phone it is a motorcycle, so Google Maps can give two-wheeler routes. Motorcycle is the only vehicle type.
- **Battery badge** on the Android Auto screen: the old phone's own charge. Android Auto only ever shows your main phone's battery. Turns red at 20% and green while charging. Drag it anywhere; it remembers the spot.
- **Touch lock** in the same badge: while locked, no touch registers anywhere on the screen except the lock button itself, so rain, gloves or a bump cannot press anything. Every new session starts unlocked.
- **Volume lock** in the corner beside the notch: holds every volume level where it is. The volume keys do nothing, and any change from elsewhere (Android Auto, the main phone, speed-dependent volume) is put straight back. Every new session starts unlocked.
- **Spare button** in the other notch corner, with no job yet.
- **Disconnect** tile on the home screen, above **All**: stops the search for your phone and switches Wi-Fi and Bluetooth off, to leave the unit idle.

**Removed because they are car-only**
- Apple CarPlay (USB box, native wired and wireless) and the platform switch: the app is Android Auto only.
- Car and Truck vehicle types, the "Car's Bluetooth" setting that switched a session to a car, and the right-hand drive switch.
- Car stereo integration: Device-Specific Settings for car head-unit models, OEM App Conflict Management, Hardware DSP Equalizer and the Rotary Controller.

These settings are gone from Settings and the setup wizard, and pinned off in code, so restoring an old Open Headunit backup cannot turn them back on. **Use as Car Launcher** is kept as **Use as Home Screen**, and a right-hand drive setting already saved keeps its side.

## Two-wheeler routes in Google Maps

Google Maps on your **main phone** chooses the route; the head unit can only say what kind of vehicle it is. Since November 2026, Google has been rolling out two-wheeler directions inside Android Auto, so far only in India. When Maps gets a session from a head unit that says it is a motorcycle, it asks you to restart Maps to "switch to two-wheeler directions", and a motorcycle icon then appears on the arrival-time card.

**This needs an Android Auto beta build on the main phone.** It was tested with Android Auto beta **18.3.665024**. To get the beta:
- Join Google's Android Auto beta from its Play Store page (on the main phone, open Android Auto in the Play Store and tap **Join** under **Join the beta**), then update it from the Play Store. Places in the beta can be full.
- Or, if you have a copy of a beta build as split APKs, install it as described in [Installing split APKs](#installing-split-apks).
- Beta build can be found [here](https://github.com/RahulGorai0206/open-headunit-bike/releases/tag/aa-backup-18.3.665024).

If Maps instead says *"To navigate on Android Auto, switch to driving directions"*, it thinks it is talking to a car:
- Make sure the old phone runs this fork (the official app defaults to Car).
- Check that the main phone has an Android Auto beta build: **Settings → Apps → Android Auto** shows its version.
- Update Google Maps on your main phone.
- Each new connection logs what the head unit announced, for example `CarLink: this session is a motorcycle`. You can read it with `adb logcat -s OPENHU | grep CarLink`.

If the log says motorcycle and Maps still asks for driving directions, Google has not switched two-wheeler mode on for your account yet. Navigation apps with their own motorcycle routing on Android Auto (OsmAnd, Sygic, Waze) are a fallback.

## Install

There are no store builds of this fork: build the APK yourself (see [Building](#building)) and install it on the old phone.

The fork keeps the original package name, `com.andrerinas.headunitrevived`, but is signed with a different key. So if the official Open Headunit is installed:
1. In the official app, export your settings: **Settings → Backup and reset → Export settings**.
2. Uninstall it, then install this build.
3. On the first setup screen, tap **Restore settings from backup**.

Android Auto on your main phone may treat the reinstalled unit as a new head unit. If it keeps trying an old address, forget the unit in Android Auto on the phone and connect again.

Runs on Android 4.1 and newer. Android Auto has to be installed on the **main** phone.

## Installing split APKs

Android Auto, like many Play Store apps, comes as a base APK plus several split APKs (`split_config.arm64_v8a.apk`, `split_config.en.apk`, `split_config.xxhdpi.apk`, and so on). `base.apk` on its own does not install: all the files have to go in together, in one install. The splits must match the phone: its CPU (for example arm64-v8a), screen density (for example xxhdpi) and language.

**From a computer, with adb.** Put all the APK files in one folder, connect the phone with USB debugging on, and run:
```bash
cd path/to/the/apk/folder && adb install-multiple -r -d *.apk
```
`-r` replaces the installed version and keeps its data; `-d` allows installing an older version than the one on the phone. If the phone still refuses a downgrade, uninstall the newer Android Auto updates first (**Settings → Apps → Android Auto → ⋮ → Uninstall updates**) and run it again.

**On the phone, without a computer.** Use a split-APK installer such as [SAI (Split APKs Installer)](https://github.com/Aefyr/SAI): copy the APK files, or an `.apks` file (a zip of them), to the phone, open SAI, tap **Install APKs**, pick all the files, and confirm. Android asks you once to allow installs from SAI.

Either way, the files must be signed by the same key as the version already installed, which is Google's for Android Auto. A file signed by anyone else will not install over it.

## Backing up Android Auto

Android Auto updates (beta builds especially) sometimes break wireless projection. Before an update, keep a copy of the version that works, taken from your own phone. Android Auto comes as a base APK plus split APKs, and all of them are needed to install it again.

With the phone connected over adb:
```bash
mkdir -p ~/android-auto-backup && cd ~/android-auto-backup && adb shell pm path com.google.android.projection.gearhead | sed 's/^package://' | tr -d '\r' | while read f; do adb pull "$f" .; done && shasum -a 256 *.apk > SHA256SUMS.txt
```

To restore it, install all the files together, as in [Installing split APKs](#installing-split-apks):
```bash
cd ~/android-auto-backup && adb install-multiple -r -d *.apk
```

The split APKs match the phone they came from (CPU, screen density, language), so restore them on the same kind of phone. Android Auto is Google's app: keep these files for yourself (for example in a private repository or a draft release, which only you can see) and do not publish them.

## Connecting

The full guides are in the upstream [Wiki](https://github.com/andreknieriem/open-headunit/wiki).

**Wireless, Native Mode (recommended for a bike).** The old phone talks Android Auto's own wireless protocol: it starts over Bluetooth, then moves to Wi-Fi Direct, so no router or hotspot is needed on the road. Pair the two phones over Bluetooth once, then set **Settings → Wireless Connection → Wireless Mode → Native**. See the [Wireless guide](https://github.com/andreknieriem/open-headunit/wiki/Wireless).

**Wired USB.** Connect the main phone to the old phone with a USB cable, tap **USB** and pick your phone. Once a phone is set up, plugging it in connects by itself.

**Headunit Server.** On Android Auto 17.4 and newer, the developer server works without root: open Android Auto's settings on the main phone, tap **Version** 10 times, then **⋮ → Start headunit server**, and tap **WiFi** in the app.

> **Android Auto 17.4 and newer** can block the older wireless triggers (Self-Mode, Wireless Helper). Use Native Mode, a USB wireless dongle or the Headunit Server instead.

Automation tools such as Tasker can start a wireless connection with `headunit://connect?ip=<PHONE_IP>`; see the [Automation guide](https://github.com/andreknieriem/open-headunit/wiki/Automation).

## On the ride

**Battery badge and touch lock.** The pill shows the old phone's battery. Tap the lock to block every touch; tap it again to unlock. Drag the pill by its battery half to move it.

**Notch corner buttons.** On a phone with a notch, held in landscape, the corners beside the notch are empty. The top one is the **volume lock** (yellow when locked); the bottom one is the spare button. They follow the notch to whichever edge it is on, and do not appear on a phone without one.

**Disconnect.** The home-screen tile ends the search and switches Wi-Fi and Bluetooth off. Android 10 and newer do not let apps switch Wi-Fi, and Android 13 and newer not Bluetooth, so it works through root (allow the superuser prompt on the first tap) or the app's own ADB. Without either, it opens the system panel so you can switch them off yourself. If you use wireless debugging, this ends it too.

**Home screen.** With **Settings → More Features → Use as Home Screen** on, the old phone's Home button opens Open Headunit.

## Known issues
- **Volume lock under Do Not Disturb:** Android may refuse to put the ringtone and notification volume back while Do Not Disturb is on. Media, navigation and call volume are not affected.
- **Wireless connection drops:** turn off **Wi-Fi Assistant** or **Switch between networks** on the main phone, and check battery saving for both apps.
- **Google Maps touches in portrait:** if searching or scrolling in Maps does not respond, lower **Pixel density (DPI)** below 200.
- **Stuck on "Android Auto is starting":** set the video codec to H.264 if the old phone's H.265 decoder is unreliable.
- **Reconnect does nothing until Bluetooth is restarted (Native Mode):** make sure the main phone's Bluetooth is on, then use **Settings → Wireless Connection → Re-measure the Bluetooth wake**.

## Building

The `github` flavor is the one to build:
```bash
./gradlew :app:assembleGithubDebug
```
```bash
./gradlew :app:testGithubDebugUnitTest
```

Use JDK 21: Gradle 8.14 does not run on newer JDKs. The APK lands in `app/build/outputs/apk/github/debug/`.

Out of about 7,450 unit tests, 14 fail on a Mac whether or not this fork's changes are in: Conscrypt TLS and the iPhone lockdown client (no Conscrypt native library for macOS), the framework restart watcher, and one CarPlay manager test. Tests for features this fork removed are skipped, with the reason in the code.

For a signed release APK, create a keystore in the project folder:
```bash
keytool -genkey -v -keystore headunit-release-key.jks -alias headunit-revived -keyalg RSA -keysize 2048 -validity 10000
```
and set `HEADUNIT_KEYSTORE_PASSWORD` and `HEADUNIT_KEY_PASSWORD` in your environment.

## Credits

- [Open Headunit](https://github.com/andreknieriem/open-headunit) by André Rinas and its contributors: everything this fork is built on. See [CHANGELOG.md](CHANGELOG.md) for the upstream history.
- The original [headunit](https://github.com/mikereidis/headunit) by Michael Reid.
- The CarPlay code still in the source tree (unused in this fork) is based on [LIVI](https://github.com/f-io/LIVI) by Lasse Heitgres.

Android, Google Play, Google Maps and Android Auto are trademarks of Google LLC. Apple and CarPlay are trademarks of Apple Inc. This project is independent and not affiliated with or endorsed by Google LLC, Apple Inc. or the upstream Open Headunit project.
