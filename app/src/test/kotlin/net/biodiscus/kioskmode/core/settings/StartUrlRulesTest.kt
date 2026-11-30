package net.biodiscus.kioskmode.core.settings

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class StartUrlRulesTest {

    @Test
    fun `accepts http and https urls`() {
        assertTrue(isValidStartUrl("http://dashboard.local:8123"))
        assertTrue(isValidStartUrl("https://home.example.com/lovelace"))
    }

    @Test
    fun `rejects a url without a scheme`() {
        assertFalse(isValidStartUrl("dashboard.local"))
    }

    @Test
    fun `rejects other schemes`() {
        assertFalse(isValidStartUrl("file:///sdcard/page.html"))
    }

    @Test
    fun `rejects a scheme without a host`() {
        assertFalse(isValidStartUrl("https://"))
    }

    @Test
    fun `rejects an empty url`() {
        assertFalse(isValidStartUrl(""))
    }
}
