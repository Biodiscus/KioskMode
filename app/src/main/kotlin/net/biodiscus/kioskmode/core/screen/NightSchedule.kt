package net.biodiscus.kioskmode.core.screen

import java.time.LocalTime
import net.biodiscus.kioskmode.core.settings.KioskSettings

internal fun isNightTime(now: LocalTime, nightStart: LocalTime, nightEnd: LocalTime): Boolean {
    val isPeriodWithinOneDay = nightStart <= nightEnd
    return if (isPeriodWithinOneDay) {
        now >= nightStart && now < nightEnd
    } else {
        now >= nightStart || now < nightEnd
    }
}

internal fun isNightModeActive(settings: KioskSettings, now: LocalTime): Boolean =
    settings.isNightModeEnabled && isNightTime(now, settings.nightModeStart, settings.nightModeEnd)
