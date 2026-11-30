package net.biodiscus.kioskmode.core.screen

import java.time.LocalTime
import net.biodiscus.kioskmode.core.settings.KioskSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class NightScheduleTest {

    private val nightStart = LocalTime.of(22, 0)
    private val nightEnd = LocalTime.of(7, 0)

    @Test
    fun `is night late in the evening`() {
        assertTrue(isNightTime(LocalTime.of(23, 30), nightStart, nightEnd))
    }

    @Test
    fun `is night after midnight`() {
        assertTrue(isNightTime(LocalTime.of(3, 0), nightStart, nightEnd))
    }

    @Test
    fun `is night exactly when night mode starts`() {
        assertTrue(isNightTime(nightStart, nightStart, nightEnd))
    }

    @Test
    fun `is day exactly when night mode ends`() {
        assertFalse(isNightTime(nightEnd, nightStart, nightEnd))
    }

    @Test
    fun `is day in the afternoon`() {
        assertFalse(isNightTime(LocalTime.of(15, 0), nightStart, nightEnd))
    }

    @Test
    fun `follows a night period that stays within one day`() {
        val napStart = LocalTime.of(13, 0)
        val napEnd = LocalTime.of(15, 0)

        assertTrue(isNightTime(LocalTime.of(14, 0), napStart, napEnd))
        assertFalse(isNightTime(LocalTime.of(16, 0), napStart, napEnd))
    }

    @Test
    fun `is never night when the period has no length`() {
        assertFalse(isNightTime(LocalTime.of(22, 0), nightStart, nightStart))
    }

    @Test
    fun `night mode is active at night when it is switched on`() {
        val settings = KioskSettings(isNightModeEnabled = true, nightModeStart = nightStart, nightModeEnd = nightEnd)

        assertTrue(isNightModeActive(settings, LocalTime.of(23, 0)))
    }

    @Test
    fun `night mode is not active at night when it is switched off`() {
        val settings = KioskSettings(isNightModeEnabled = false, nightModeStart = nightStart, nightModeEnd = nightEnd)

        assertFalse(isNightModeActive(settings, LocalTime.of(23, 0)))
    }
}
