# Settings

Every setting the kiosk needs, based on [IDEAS.md](IDEAS.md) and [HA_IDEAS.md](HA_IDEAS.md).

**For the proof of concept these are hard coded.** Keep them together in one `KioskSettings` data class with the
defaults below, so the real settings storage and settings screen can replace it later without touching the code
that reads the values.

## Kiosk

| Setting | Type | Default | Notes |
| --- | --- | --- | --- |
| `startUrl` | String | `http://homeassistant.local:8123` | **Replace with your dashboard URL.** Plain HTTP is allowed. Changed later from the settings screen or `PUT /url`. |
| `orientation` | `LANDSCAPE` / `PORTRAIT` | `LANDSCAPE` | Locked, the tablet is wall-mounted. |

## Screen

| Setting | Type | Default | Notes |
| --- | --- | --- | --- |
| `brightnessPercent` | Int, 0-100 | 80 | Brightness while awake during the day. Also `PUT /brightness`. |
| `darkDelaySeconds` | Int | 10 | Seconds after the last touch or last sighting of a face before the screen goes dark. With presence off, counted from the last touch only. |
| `isNightModeEnabled` | Boolean | true | |
| `nightModeStart` | Time of day | 22:00 | |
| `nightModeEnd` | Time of day | 07:00 | The period runs over midnight. |
| `nightBrightnessPercent` | Int, 0-100 | 20 | Brightness while awake during night mode. |

## Presence

| Setting | Type | Default | Notes |
| --- | --- | --- | --- |
| `isPresenceEnabled` | Boolean | true | Camera and face detection, running 24/7. Also `PUT /presence`. |

## Home Assistant control API

Not part of the first proof of concept, listed so the settings storage has room for it.

| Setting | Type | Default | Notes |
| --- | --- | --- | --- |
| `isApiEnabled` | Boolean | false | The server only starts when this is on. |
| `apiPort` | Int | 8080 | |
| `apiToken` | String | generated on the tablet | Secret. See below. |

## Secrets

- `pinHash` is the salted hash of the PIN, chosen on first run.
- `apiToken` is generated on the tablet.

Neither is hard coded, since CLAUDE.md forbids secrets in tracked files. The proof of concept has no PIN and no
API, so it needs neither.

## Fixed values, not settings

These stay named constants in the code. They are not shown in the settings screen.

| Constant | Value | Used for |
| --- | --- | --- |
| Settings gesture | 5 taps in the top-right corner within 3 seconds | Opens the PIN prompt |
| Offline retry, first delay | 2 seconds | Doubles after each failed retry |
| Offline retry, longest delay | 60 seconds | Upper limit for the retry delay |
| Keep screen on | always | The kiosk never lets the tablet sleep |
| Dark brightness | 0 percent | Brightness while the black overlay is shown |
| Night clock check | every minute | How often the app checks if night mode starts or ends |
| Lock screen | off | Switched off by the device owner |
| Presence camera | low resolution, low frame rate | CameraX `ImageAnalysis` |

## Not stored

The state that comes from the running app or tablet and is only reported by `GET /status`: whether the screen is
dark, whether the page is online, whether a face is present, ambient light and Wi-Fi signal.
