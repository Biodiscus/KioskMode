package net.biodiscus.kioskmode.testing

import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

internal class MutableClock(timeOfDay: LocalTime) : Clock() {

    private var currentInstant: Instant = timeOfDay.atDate(EPOCH_DAY).toInstant(ZoneOffset.UTC)

    fun advanceTo(timeOfDay: LocalTime) {
        currentInstant = timeOfDay.atDate(EPOCH_DAY).toInstant(ZoneOffset.UTC)
    }

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    override fun instant(): Instant = currentInstant

    private companion object {
        val EPOCH_DAY = LocalDate.EPOCH
    }
}
