# TODO

## Verify step 3 (device owner and lock task mode) on the tablet

Not tested yet. The code is in `core/admin/KioskLockdown.kt`.

Before you start: a factory reset tablet with no accounts, and install the app from Android Studio (Run), so it is
`testOnly` and you can still remove the device owner with `adb`.

1. Provision: `adb shell dpm set-device-owner net.biodiscus.kioskmode/.core.admin.KioskDeviceAdminReceiver`
2. Open the app. It should lock itself.
3. Check that the status bar, home, recents and notifications are gone.
4. Check that the on-screen keyboard works, so the first Home Assistant login can be typed.
5. Reboot. The kiosk should come up on its own, with no lock screen.
6. Press Home. You should stay in the kiosk.
7. If the app crashes with "The lock screen could not be disabled", remove the screen lock from the tablet.

Way out while testing: `adb shell dpm remove-active-admin net.biodiscus.kioskmode/.core.admin.KioskDeviceAdminReceiver`
(only works for a `testOnly` install, otherwise a factory reset is the only way back until the "exit kiosk" action
exists).

## Verify step 4 (PIN and settings) on the tablet

Not tested yet. The code is in `feature/settings/` and `core/pin/`.

1. First launch shows "Choose a PIN" before the dashboard. Save is only enabled for 4 to 8 matching digits.
2. After saving the PIN the dashboard loads.
3. Tap the bottom-right corner 5 times within a second between taps. The PIN prompt appears.
4. A wrong PIN shows "Wrong PIN". Cancel (and Back) returns to the dashboard, which keeps its state.
5. The right PIN opens the settings. Change the URL or orientation, Save, and check the dashboard reloads or rotates.
6. The on-screen keyboard works in lock task mode and doesn't cover the fields.
7. Restart the app. The PIN is remembered and the settings are kept.

## Verify step 5 (screen control) on the tablet

Not tested yet. The code is in `feature/kiosk/ScreenViewModel.kt`, `DarkOverlay.kt` and `ScreenBrightness.kt`.

1. The screen stays on and never times out by itself.
2. In the settings, set the brightness to 100 and then to 10: the screen follows after Save.
3. Leave "Go dark after" at 10 seconds. After 10 seconds without touching, the screen turns black and dims.
4. The first touch on the dark screen only wakes it: the dashboard underneath does not react to that touch.
5. Set night mode to start a few minutes from now. At that time the brightness drops to the night brightness
   (within a minute). Turn night mode off and check it returns to the normal brightness.
6. Check that the dark screen is really dark at 0 percent. If the tablet's backlight is fully off, check that the
   camera keeps running while it is dark (needed for step 6). If it is still too bright, there is no lower
   brightness to try, the overlay can't do more.
7. Restart the app. The new settings are kept.

## Verify step 6 (presence wake) on the tablet

Not tested yet. The code is in `core/presence/` and `feature/kiosk/ScreenViewModel.kt`.

Before you start: the camera permission. As device owner the app grants it itself. On an install that is not device
owner the app asks with the normal Android dialog at start. Allow it. If the dialog doesn't show (lock task mode may
block it), make the app device owner instead.

1. With "Wake when someone is in front of the tablet" on, the camera indicator dot shows.
2. Let the screen go dark (touch nothing, no face). The camera dot stays on while it is dark.
3. Look at the tablet: the screen wakes without a touch.
4. Keep looking at it: the screen stays awake past "Go dark after". Look away: it goes dark after that delay.
5. Walk past without facing the tablet: the screen should stay dark.
6. Switch the option off and Save: the camera dot goes away and only touch wakes the screen.
7. Check the tablet doesn't get warm and the dashboard stays smooth while the camera runs. If it does, raise
   `ANALYSIS_INTERVAL` in `CameraPresenceDetector.kt`.

## Verify step 7 (Home Assistant control API) on the tablet

Not tested yet. The code is in `core/controlapi/`. `assembleDebug` has not been run either: if the build complains
about duplicate files under `META-INF` (the Ktor jars), add them to `packaging { resources { excludes } }`.

1. Settings: switch on "Home Assistant control API", keep port 8080, Save. The token is shown on that screen.
2. From a computer on the same network:
   `curl -H "Authorization: Bearer <token>" http://<tablet-ip>:8080/status` returns the JSON status.
   Without the header it returns 401.
3. `PUT /screen` with `{"state":"dark"}` blacks the screen, a touch wakes it. `{"state":"on"}` wakes it.
4. `PUT /brightness` with `{"percent":30}` changes the brightness (the day value, or the night value at night).
5. `PUT /url` changes the page. `POST /reload` reloads it.
6. `PUT /presence` with `{"isEnabled":false}` switches the camera dot off.
7. Switch the API off in the settings: the port stops answering. Change the port: the new port answers.
8. `POST /reset`: settings are back to defaults, the PIN setup screen appears, the API still answers with the same
   token.
9. Reboot: the API answers again once the kiosk is up.


## Verify step 10 (side menu) on the tablet

Not tested yet. The code is in `feature/menu/`.

1. Drag from the left edge to the right: the menu follows the finger. Let go past half and it slides open, let go
   before half and it slides shut again.
2. Tapping next to the menu, dragging it to the left, or pressing Back closes it.
3. "Settings" closes the menu and shows the PIN prompt. "Go to start URL" closes the menu and reloads the start URL.
4. Pull to refresh still works everywhere except the 32 dp strip along the left edge, and the Home Assistant sidebar
   can still be opened with its menu button. If the strip gets in the way, lower `EDGE_STRIP_WIDTH` in
   `SideMenu.kt`.
5. The dark screen covers the menu, and a touch on the dark screen only wakes it.
6. Switch the tablet between light and dark mode: the side menu, PIN screens, settings and offline screen follow it.
