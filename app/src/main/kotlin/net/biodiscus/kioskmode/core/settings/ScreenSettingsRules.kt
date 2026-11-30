package net.biodiscus.kioskmode.core.settings

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val TIME_OF_DAY_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
private val BRIGHTNESS_PERCENT_RANGE = 1..100

internal fun isValidBrightnessPercent(percent: Int): Boolean = percent in BRIGHTNESS_PERCENT_RANGE

internal fun parseBrightnessPercent(text: String): Int? =
    text.trim().toIntOrNull()?.takeIf(::isValidBrightnessPercent)

internal fun parseDarkDelaySeconds(text: String): Int? =
    text.trim().toIntOrNull()?.takeIf { seconds -> seconds >= 1 }

internal fun parseTimeOfDay(text: String): LocalTime? =
    try {
        LocalTime.parse(text.trim(), TIME_OF_DAY_FORMAT)
    } catch (_: DateTimeParseException) {
        null
    }

internal fun formatTimeOfDay(time: LocalTime): String = time.format(TIME_OF_DAY_FORMAT)
