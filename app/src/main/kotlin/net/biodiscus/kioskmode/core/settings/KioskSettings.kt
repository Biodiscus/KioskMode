package net.biodiscus.kioskmode.core.settings

internal enum class ScreenOrientation {
    LANDSCAPE,
    PORTRAIT,
}

internal data class KioskSettings(
    val startUrl: String = DEFAULT_START_URL,
    val orientation: ScreenOrientation = ScreenOrientation.LANDSCAPE,
) {
    companion object {
        const val DEFAULT_START_URL = "https://home.tarwelaan.nl/dashboard-kiosk/default_view?kiosk"
    }
}
