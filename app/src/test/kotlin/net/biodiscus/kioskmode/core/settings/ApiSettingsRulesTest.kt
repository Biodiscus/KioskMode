package net.biodiscus.kioskmode.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class ApiSettingsRulesTest {

    @Test
    fun `accepts a port from 1024 to 65535`() {
        assertEquals(1024, parseApiPort("1024"))
        assertEquals(65535, parseApiPort(" 65535 "))
    }

    @Test
    fun `rejects a port outside 1024 to 65535 or without a number`() {
        assertNull(parseApiPort("1023"))
        assertNull(parseApiPort("65536"))
        assertNull(parseApiPort("http"))
    }
}
