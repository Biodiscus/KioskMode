package net.biodiscus.kioskmode.core.settings

import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class ScreenSettingsRulesTest {

    @Test
    fun `accepts a brightness from 1 to 100 percent`() {
        assertEquals(1, parseBrightnessPercent("1"))
        assertEquals(100, parseBrightnessPercent(" 100 "))
    }

    @Test
    fun `rejects a brightness outside 1 to 100 percent or without a number`() {
        assertNull(parseBrightnessPercent("0"))
        assertNull(parseBrightnessPercent("101"))
        assertNull(parseBrightnessPercent("bright"))
    }

    @Test
    fun `tells whether a brightness is from 1 to 100 percent`() {
        assertTrue(isValidBrightnessPercent(50))
        assertFalse(isValidBrightnessPercent(0))
        assertFalse(isValidBrightnessPercent(101))
    }

    @Test
    fun `accepts a dark delay of at least one second`() {
        assertEquals(5, parseDarkDelaySeconds("5"))
    }

    @Test
    fun `rejects a dark delay of zero seconds or without a number`() {
        assertNull(parseDarkDelaySeconds("0"))
        assertNull(parseDarkDelaySeconds(""))
    }

    @Test
    fun `reads a time of day written as hours and minutes`() {
        assertEquals(LocalTime.of(7, 5), parseTimeOfDay(" 07:05 "))
    }

    @Test
    fun `rejects text that is not a time of day`() {
        assertNull(parseTimeOfDay("7:5"))
        assertNull(parseTimeOfDay("25:00"))
        assertNull(parseTimeOfDay("evening"))
    }

    @Test
    fun `writes a time of day with leading zeros`() {
        assertEquals("07:05", formatTimeOfDay(LocalTime.of(7, 5)))
    }
}
