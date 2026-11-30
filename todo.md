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
