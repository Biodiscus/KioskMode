package net.biodiscus.kioskmode.core.settings

import java.time.LocalTime

internal enum class ScreenOrientation {
    LANDSCAPE,
    PORTRAIT,
}

internal data class KioskSettings(
    val startUrl: String = DEFAULT_START_URL,
    val orientation: ScreenOrientation = ScreenOrientation.LANDSCAPE,
    val brightnessPercent: Int = 80,
    val darkDelaySeconds: Int = 10,
    val isPresenceEnabled: Boolean = true,
    val isNightModeEnabled: Boolean = true,
    val nightModeStart: LocalTime = LocalTime.of(22, 0),
    val nightModeEnd: LocalTime = LocalTime.of(7, 0),
    val nightBrightnessPercent: Int = 20,
    val isApiEnabled: Boolean = false,
    val apiPort: Int = DEFAULT_API_PORT,
) {
    companion object {
        const val DEFAULT_API_PORT = 8080
        const val DEFAULT_START_URL = "https://home.tarwelaan.nl/dashboard-kiosk/default_view?kiosk"
    }
}
