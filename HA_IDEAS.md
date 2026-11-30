# Home Assistant control

How Home Assistant controls the kiosk tablet. The kiosk itself (WebView, lockdown, screen, presence) is described
in [IDEAS.md](IDEAS.md). This part is built last, on top of the screen and page actions the kiosk already has.

## Decisions

| Topic | Choice |
| --- | --- |
| Direction | Server to tablet: Home Assistant calls an HTTP API on the tablet |
| Transport | Plain HTTP on the local network, no TLS |
| Style | REST layout with JSON bodies |
| Server library | Ktor |

## Control API

A REST layout with JSON bodies over plain HTTP. Paths are a sketch and get finalised when we build it.

| Request | Effect |
| --- | --- |
| `GET /status` | Screen state, brightness, current URL, online state, presence, ambient light, Wi-Fi signal |
| `GET /screenshot` | A PNG picture of the page, handy for debugging |
| `PUT /screen` | Wake the screen, or go dark (the same black overlay as presence wake) |
| `PUT /brightness` | 0-100 percent |
| `PUT /presence` | Pause or resume the camera, for example while you are away |
| `PUT /url` | Change the start URL |
| `POST /reload` | Reload the current page |
| `POST /reset` | Escape hatch: put the stored settings (URL, screen and presence options) back to their defaults and clear the PIN, so the next launch asks for a new one |

- **Auth**: every request needs a token. The token is generated on the tablet, shown only in the PIN-protected
  settings screen and pasted into Home Assistant's `secrets.yaml`. It is never logged and never stored in this repo.
  The token survives `POST /reset`, otherwise the reset would lock Home Assistant out.
- **No encryption**: the token travels in plain text on the LAN, which is accepted for a home network.
  Anyone holding the token can also clear the PIN through `POST /reset`, so treat it like a password.
- **Home Assistant side**: `rest_command` for actions and a `rest` sensor for the status, with a short YAML
  example shipped in the README. A custom integration is out of scope.
- **Network**: the server only listens on the local network. It is never exposed to the internet.
- **Lifetime**: the server lives as long as the kiosk app, which is always running in lock task mode.
  It is started by the kiosk and stopped with it.

## How it fits together

- **Control API**: the Ktor routes only parse and authenticate requests, then call the same screen and page
  actions the UI uses, through a small interface. That keeps the commands unit-testable without a server or device.
- **Token storage**: the token lives with the other stored settings, and the settings screen shows it.

## Package layout

```
net.biodiscus.kioskmode
└── core/
    └── controlapi      Ktor server, token check, command routing
```

The token is one more entry in `core/settings`, shown by `feature/settings`.

## Not in the first version

- MQTT with Home Assistant auto-discovery, so the tablet shows up as a device with entities.

## Build step

Control API with token auth, calling the same screen and page actions, plus the Home Assistant YAML example.
This is step 7 in the build order of [IDEAS.md](IDEAS.md).
