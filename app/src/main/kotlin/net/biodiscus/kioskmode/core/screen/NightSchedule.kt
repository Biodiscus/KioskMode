package net.biodiscus.kioskmode.core.screen

import java.time.LocalTime

internal fun isNightTime(now: LocalTime, nightStart: LocalTime, nightEnd: LocalTime): Boolean {
    val isPeriodWithinOneDay = nightStart <= nightEnd
    return if (isPeriodWithinOneDay) {
        now >= nightStart && now < nightEnd
    } else {
        now >= nightStart || now < nightEnd
    }
}
