# Idea

A small, tablet-only replacement for the important parts of Fully Kiosk Browser. The device opens one URL and
stays on it. Built for my own tablet(s), for example a wall-mounted Home Assistant dashboard.

## Decisions

| Topic | Choice |
| --- | --- |
| Lockdown | Device owner + lock task mode |
| Configuration | On-device settings screen behind a PIN |
| PIN | Chosen by the user on first run, stored on the device as a salted hash |
| Audience | My own tablet(s), no fleet management, no Play Store |
| Home Assistant control | A REST API on the tablet, see [HA_IDEAS.md](HA_IDEAS.md) |
| Dashboard URL | Plain HTTP is fine (local network), so cleartext traffic is allowed |
| Presence detection | Face detection (ML Kit) behind a `PresenceDetector` interface |
| Dependency injection | Hilt |
| Minimum Android version | Android 12 (API 31), the version the tablet (Lenovo TB328FU) runs |

## v1 scope

1. **Kiosk screen**: a full-screen immersive `WebView` showing the configured URL, locked to one orientation, that
   keeps the Home Assistant login across restarts.
2. **Lockdown**: the app is the device owner, runs in lock task mode, is the persistent Home app and starts on boot.
   The lock screen is switched off, so a reboot never ends on a screen the kiosk can't get past.
3. **Settings behind a PIN**: start URL, screen options, presence options. Opened by a hidden gesture (for example 5 taps in a corner).
   The first launch asks for a new PIN before anything else.
4. **Offline screen and pull to refresh**: when the page fails to load, show a simple "offline" screen. Pulling
   down reloads the page, on the dashboard and on the offline screen. There is no automatic retry.
5. **Screen control**: keep the screen on, set brightness, dim or blank after N minutes idle and wake on touch,
   plus a night mode on a daily schedule (lower brightness).
6. **Presence wake**: the front camera looks for a face in front of the tablet. The screen goes dark when
   nobody has been there for a while and wakes as soon as someone shows up.
7. **Home Assistant control API**: Home Assistant can control the kiosk through an API on the tablet.
   Described in [HA_IDEAS.md](HA_IDEAS.md).

## Keeping the Home Assistant login

The kiosk logs in once, with the kiosk account (an LDAP user that Home Assistant authenticates against), and
then stays logged in.

- Home Assistant keeps its tokens in the page's local storage, so the `WebView` needs JavaScript and DOM storage
  enabled.
- Cookies and web storage are persistent. The app never clears them on start, on reload or on the offline retry.
  Cookies are flushed to disk when the app goes to the background, so a reboot doesn't lose them.
- The first login is typed on the tablet with the on-screen keyboard. That has to work inside lock task mode.
- If the renderer process dies (`onRenderProcessGone`), the app creates a new `WebView` and reloads the URL.
  Storage lives on disk, so the session survives.
- **Orientation**: locked to one orientation, chosen in the settings (default landscape).

## Screen schedule

- Two times in the settings: when night mode starts in the evening and when it ends in the morning.
- Presence detection runs 24/7. At night someone walking up to the tablet still wakes the screen, and it goes
  dark again when they leave, exactly like during the day.
- Night mode changes how the screen looks when it is awake: its own, lower brightness setting.
- Night mode also keeps the screen dark when presence detection is switched off (for example paused from Home
  Assistant), because then nothing else would darken it.
- The schedule reads the time through an injected clock, so it can be tested without waiting.

## Presence wake

- **"Screen off" is a black overlay, not a real screen-off.** Android closes the camera for an app once the display
  turns off, so a real screen-off (or `lockNow()`) would stop the detection that has to wake it again. The kiosk
  stays in the foreground, covers the page with black and drops brightness to the minimum. This replaces the idle
  dimming from item 5: both are the same "dark mode", started by an idle timer or by no presence. Needs verifying
  on the real tablet.
- **Detection**: CameraX `ImageAnalysis` at a very low resolution and frame rate, with on-device face detection
  (ML Kit). It reacts to someone facing the tablet and ignores pets and people walking past. The detector sits
  behind a small `PresenceDetector` interface, so the screen logic and its tests don't depend on ML Kit.
- **ML Kit variant**: use the bundled model, so detection works without Google Play services.
- **Privacy**: frames are analysed in memory and thrown away. They are never stored, logged or sent anywhere.
  Android 12+ shows the camera indicator dot while the camera runs, and device owner can't hide it.
- **Permission**: as device owner the app grants itself the camera permission, so there is no dialog on the
  kiosk.
- **Settings**: presence on/off and how many minutes without presence before going dark.

## Not in v1 (can be added later)

- Reset to start URL after idle, and periodic reload.
- URL allowlist.
- Multiple tabs, fleet management.

### Possibly later

Fully Kiosk features I left out on purpose. Each one is small enough to add when I miss it.

- **Audio-level wake**: wake the screen on a loud sound, as a second trigger next to the camera.
- **Proximity sensor wake**: wake when a hand comes close, on tablets that have the sensor.
- **Silent self-update**: install a new APK without a dialog, which device owner allows.
- **JavaScript bridge**: let dashboard buttons call the tablet directly, without going through Home Assistant.
- **WebView user agent override**: pretend to be another browser for pages that refuse the default one.
- **Auto-grant page permissions**: let the page use the microphone or location without asking.
- **Launch other apps**: open an allowed second app from the kiosk and come back.
- **Remote logging**: send the app's logs to another machine to debug a tablet on the wall.

## How it fits together

- **Device owner**: provisioned once with `adb shell dpm set-device-owner <package>/<DeviceAdminReceiver>`.
  This only works on a device with no accounts, so a freshly reset tablet is the easy path.
  It enables `setLockTaskPackages`, `setLockTaskFeatures` (hide status bar, home, recents) and
  `addPersistentPreferredActivity` so the kiosk is the Home screen.
- **Boot**: as the Home app inside lock task mode, the kiosk comes up after a reboot with no extra boot receiver.
  There is no extra crash handling: the system restarts the Home app. I'll check that once on the tablet.
- **Settings entry**: gesture, then PIN, then settings. This stays inside the app, so lock task mode doesn't need
  to be left to change the URL. A separate "exit kiosk" action calls `stopLockTask` for maintenance.
- **Offline handling**: `WebViewClient.onReceivedError` for the main frame shows the offline screen. Pull to
  refresh recreates the `WebView` and loads the page again.
- **Screen**: `FLAG_KEEP_SCREEN_ON`, brightness through window attributes, and a dark overlay. The overlay is
  shown by the idle timer or when presence is lost, and removed by a touch or when presence returns.
- **Screen and page actions**: the UI is not the only caller. Wake, go dark, set brightness, reload and load URL
  are small actions behind an interface, so the control API in [HA_IDEAS.md](HA_IDEAS.md) can call them later.
- **Dependency injection**: Hilt wires everything. Hilt and its compiler are added to
  `gradle/libs.versions.toml` when we start building.

## Package layout (single module, split-ready)

```
net.biodiscus.kioskmode
├── feature/kiosk       WebView screen, offline screen, dark overlay
├── feature/settings    PIN prompt, settings screen
└── core/
    ├── admin           DeviceAdminReceiver, lock task setup
    ├── settings        stored settings (URL, screen and presence options)
    ├── presence        camera frames, PresenceDetector, ML Kit face detector
    └── di              Hilt modules
```

The control API adds `core/controlapi`, see [HA_IDEAS.md](HA_IDEAS.md).

## Suggested build order

1. Hilt, settings storage, and a kiosk screen that loads the URL full screen and keeps the login (storage,
   cookies, orientation, renderer recovery).
2. Offline screen and pull to refresh.
3. Device admin receiver and lock task mode (needs verifying on the real tablet).
4. PIN setup on first run, and the PIN-protected settings screen with the hidden gesture.
5. Keep-awake, brightness, the dark overlay with idle timer, and the night schedule.
6. Face detection with the camera, driving the same overlay (verify on the tablet that the camera keeps
   running while it is dark).
7. The Home Assistant control API, see [HA_IDEAS.md](HA_IDEAS.md).
8. Check why Home Assistant shows as white while it's night
9. Decompile Fully Kiosk Browser on my own machine to see how its screensaver and screen-off mode darken the
   screen (brightness value, overlay or real screen-off, how it keeps the camera running). Only to learn how it
   behaves: Fully is proprietary, so nothing is copied into this project.
10. Side menu: pulling from the left edge opens a menu with two actions: "Settings" (through the PIN prompt) and
    "Go to start URL". The edge swipe gets a narrow strip (32 dp) along the left edge, so it works next to the pull
    to refresh and the Home Assistant dashboard's own gestures.
