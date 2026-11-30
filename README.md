# KioskMode

An Android kiosk for a wall-mounted tablet. See [IDEAS.md](IDEAS.md) for the design.

## Home Assistant control

The tablet runs a small HTTP API that Home Assistant calls. No custom integration or add-on is needed: Home Assistant's
built-in `rest_command` (for actions) and `rest` (for the status) are enough.

### 1. Switch the API on, on the tablet

1. Open the settings: tap the bottom-right corner 5 times, then enter the PIN.
2. Switch on "Home Assistant control API". Keep port 8080 or pick another one from 1024 to 65535.
3. Note the API token at the bottom of the settings screen, then press Save.
4. Find the tablet's IP address (Android settings, Wi-Fi, the network's details). Give the tablet a fixed address in
   your router (a DHCP reservation), otherwise the address can change and Home Assistant loses the tablet.

### 2. Add the token to Home Assistant

Open `secrets.yaml` and add one line. The value includes the word `Bearer`, a space and then the token:

```yaml
kiosk_authorization: "Bearer 0123456789abcdef0123456789abcdef"
```

### 3. Add the commands and the status sensors

Add this to `configuration.yaml`. Replace `192.168.1.50:8080` with the address and port of the tablet. If you already
have a `rest_command:` or `rest:` section, add the entries below to it instead of repeating the key.

```yaml
rest_command:
  kiosk_dark:
    url: http://192.168.1.50:8080/screen
    method: put
    headers:
      Authorization: !secret kiosk_authorization
    content_type: application/json
    payload: '{"state": "dark"}'
  kiosk_wake:
    url: http://192.168.1.50:8080/screen
    method: put
    headers:
      Authorization: !secret kiosk_authorization
    content_type: application/json
    payload: '{"state": "on"}'
  kiosk_brightness:
    url: http://192.168.1.50:8080/brightness
    method: put
    headers:
      Authorization: !secret kiosk_authorization
    content_type: application/json
    payload: '{"percent": {{ percent }}}'
  kiosk_presence:
    url: http://192.168.1.50:8080/presence
    method: put
    headers:
      Authorization: !secret kiosk_authorization
    content_type: application/json
    payload: '{"isEnabled": {{ is_enabled | lower }}}'
  kiosk_url:
    url: http://192.168.1.50:8080/url
    method: put
    headers:
      Authorization: !secret kiosk_authorization
    content_type: application/json
    payload: '{"url": "{{ url }}"}'
  kiosk_reload:
    url: http://192.168.1.50:8080/reload
    method: post
    headers:
      Authorization: !secret kiosk_authorization

rest:
  - resource: http://192.168.1.50:8080/status
    scan_interval: 30
    headers:
      Authorization: !secret kiosk_authorization
    sensor:
      - name: Kiosk screen
        value_template: "{{ value_json.screen }}"
        json_attributes:
          - brightnessPercent
          - url
          - isPresenceEnabled
    binary_sensor:
      - name: Kiosk page online
        value_template: "{{ value_json.isOnline }}"
```

`POST /reset` is left out on purpose, it clears the PIN. Add it only if you want it.

### 4. Check and restart

1. In Home Assistant open Developer tools, YAML, and press "Check configuration".
2. Restart Home Assistant (a restart is needed for `rest:` and `rest_command:`).
3. Under Developer tools, States, look for `sensor.kiosk_screen` and `binary_sensor.kiosk_page_online`.

### 5. Use it

Call the actions from Developer tools, Actions, or from automations and scripts. For example, darken the tablet when
everyone leaves and set a brightness from a dashboard slider:

```yaml
automation:
  - alias: Kiosk dark when nobody is home
    triggers:
      - trigger: state
        entity_id: zone.home
        to: "0"
    actions:
      - action: rest_command.kiosk_dark

script:
  kiosk_dim:
    sequence:
      - action: rest_command.kiosk_brightness
        data:
          percent: 30
```

### Test without Home Assistant

From a computer on the same network:

```sh
curl -H "Authorization: Bearer <token>" http://192.168.1.50:8080/status
curl -X PUT -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"state": "dark"}' http://192.168.1.50:8080/screen
```

### Troubleshooting

| Symptom | Likely cause |
| --- | --- |
| `401 Unauthorized` | The token is wrong, or `secrets.yaml` is missing `Bearer ` before the token |
| `400 Bad Request` | The body is not the JSON shown in the table below, or a value is out of range |
| Connection refused or timeout | The API is switched off, the port or IP address is wrong, or the tablet is not on the same network |
| `sensor.kiosk_screen` is `unavailable` | The tablet is off or unreachable. The sensor recovers by itself. |
| `kiosk_url` fails with a quoting error | The URL contains a double quote, which JSON doesn't allow |

### API reference

| Request | Body | Effect |
| --- | --- | --- |
| `GET /status` | | Screen (`on` or `dark`), brightness, URL, online state, presence on or off |
| `PUT /screen` | `{"state": "on"}` or `{"state": "dark"}` | Wake the screen or go dark |
| `PUT /brightness` | `{"percent": 1-100}` | Sets the day brightness, or the night brightness while night mode is active |
| `PUT /presence` | `{"isEnabled": true}` | Switch the camera on or off |
| `PUT /url` | `{"url": "http://..."}` | Change the start URL |
| `POST /reload` | | Reload the page |
| `POST /reset` | | Settings back to defaults and PIN cleared. The API settings and token stay. |

Every request needs the header `Authorization: Bearer <token>`. The API uses plain HTTP, so only use it on a network
you trust, and treat the token like a password: it can also clear the PIN through `POST /reset`.
