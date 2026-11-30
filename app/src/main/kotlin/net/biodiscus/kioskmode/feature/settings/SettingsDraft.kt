package net.biodiscus.kioskmode.feature.settings

import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import net.biodiscus.kioskmode.core.settings.formatTimeOfDay
import net.biodiscus.kioskmode.core.settings.isValidStartUrl
import net.biodiscus.kioskmode.core.settings.parseApiPort
import net.biodiscus.kioskmode.core.settings.parseBrightnessPercent
import net.biodiscus.kioskmode.core.settings.parseDarkDelaySeconds
import net.biodiscus.kioskmode.core.settings.parseTimeOfDay

internal data class SettingsDraft(
    val startUrl: String,
    val orientation: ScreenOrientation,
    val brightnessPercent: String,
    val darkDelaySeconds: String,
    val isPresenceEnabled: Boolean,
    val isNightModeEnabled: Boolean,
    val nightModeStart: String,
    val nightModeEnd: String,
    val nightBrightnessPercent: String,
    val isApiEnabled: Boolean,
    val apiPort: String,
) {
    val isStartUrlValid: Boolean get() = isValidStartUrl(startUrl.trim())
    val isBrightnessPercentValid: Boolean get() = parseBrightnessPercent(brightnessPercent) != null
    val isDarkDelaySecondsValid: Boolean get() = parseDarkDelaySeconds(darkDelaySeconds) != null
    val isNightModeStartValid: Boolean get() = parseTimeOfDay(nightModeStart) != null
    val isNightModeEndValid: Boolean get() = parseTimeOfDay(nightModeEnd) != null
    val isNightBrightnessPercentValid: Boolean get() = parseBrightnessPercent(nightBrightnessPercent) != null
    val isApiPortValid: Boolean get() = parseApiPort(apiPort) != null

    fun toSettingsOrNull(): KioskSettings? {
        val parsedBrightnessPercent = parseBrightnessPercent(brightnessPercent) ?: return null
        val parsedDarkDelaySeconds = parseDarkDelaySeconds(darkDelaySeconds) ?: return null
        val parsedNightModeStart = parseTimeOfDay(nightModeStart) ?: return null
        val parsedNightModeEnd = parseTimeOfDay(nightModeEnd) ?: return null
        val parsedNightBrightnessPercent = parseBrightnessPercent(nightBrightnessPercent) ?: return null
        val parsedApiPort = parseApiPort(apiPort) ?: return null
        if (!isStartUrlValid) return null

        return KioskSettings(
            startUrl = startUrl.trim(),
            orientation = orientation,
            brightnessPercent = parsedBrightnessPercent,
            darkDelaySeconds = parsedDarkDelaySeconds,
            isPresenceEnabled = isPresenceEnabled,
            isNightModeEnabled = isNightModeEnabled,
            nightModeStart = parsedNightModeStart,
            nightModeEnd = parsedNightModeEnd,
            nightBrightnessPercent = parsedNightBrightnessPercent,
            isApiEnabled = isApiEnabled,
            apiPort = parsedApiPort,
        )
    }

    companion object {
        fun from(settings: KioskSettings) = SettingsDraft(
            startUrl = settings.startUrl,
            orientation = settings.orientation,
            brightnessPercent = settings.brightnessPercent.toString(),
            darkDelaySeconds = settings.darkDelaySeconds.toString(),
            isPresenceEnabled = settings.isPresenceEnabled,
            isNightModeEnabled = settings.isNightModeEnabled,
            nightModeStart = formatTimeOfDay(settings.nightModeStart),
            nightModeEnd = formatTimeOfDay(settings.nightModeEnd),
            nightBrightnessPercent = settings.nightBrightnessPercent.toString(),
            isApiEnabled = settings.isApiEnabled,
            apiPort = settings.apiPort.toString(),
        )
    }
}
