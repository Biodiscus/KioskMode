package net.biodiscus.kioskmode.core.pin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class PinRulesTest {

    @Test
    fun `accepts digits from the minimum to the maximum length`() {
        assertTrue(isValidPin("1234"))
        assertTrue(isValidPin("12345678"))
    }

    @Test
    fun `rejects a pin that is too short`() {
        assertFalse(isValidPin("123"))
    }

    @Test
    fun `rejects a pin that is too long`() {
        assertFalse(isValidPin("123456789"))
    }

    @Test
    fun `rejects a pin with other characters than digits`() {
        assertFalse(isValidPin("12a4"))
    }
}
