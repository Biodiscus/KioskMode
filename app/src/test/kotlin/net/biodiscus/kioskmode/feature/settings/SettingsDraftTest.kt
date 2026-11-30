package net.biodiscus.kioskmode.feature.settings

import java.time.LocalTime
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

internal class SettingsDraftTest {

    private val settings = KioskSettings(
        startUrl = "http://dashboard.local",
        orientation = ScreenOrientation.PORTRAIT,
        brightnessPercent = 70,
        darkDelaySeconds = 10,
        isPresenceEnabled = false,
        isNightModeEnabled = false,
        nightModeStart = LocalTime.of(21, 30),
        nightModeEnd = LocalTime.of(6, 45),
        nightBrightnessPercent = 15,
        isApiEnabled = true,
        apiPort = 9090,
    )

    @Test
    fun `turns the settings it was made from back into the same settings`() {
        val draft = SettingsDraft.from(settings)

        assertEquals(settings, draft.toSettingsOrNull())
    }

    @Test
    fun `trims the start url`() {
        val draft = SettingsDraft.from(settings).copy(startUrl = "  http://other.local ")

        assertEquals("http://other.local", draft.toSettingsOrNull()?.startUrl)
    }

    @Test
    fun `gives no settings when the start url is invalid`() {
        val draft = SettingsDraft.from(settings).copy(startUrl = "dashboard.local")

        assertFalse(draft.isStartUrlValid)
        assertNull(draft.toSettingsOrNull())
    }

    @Test
    fun `gives no settings when the brightness is invalid`() {
        val draft = SettingsDraft.from(settings).copy(brightnessPercent = "0")

        assertFalse(draft.isBrightnessPercentValid)
        assertNull(draft.toSettingsOrNull())
    }

    @Test
    fun `gives no settings when the dark delay is invalid`() {
        val draft = SettingsDraft.from(settings).copy(darkDelaySeconds = "soon")

        assertFalse(draft.isDarkDelaySecondsValid)
        assertNull(draft.toSettingsOrNull())
    }

    @Test
    fun `gives no settings when a night mode time is invalid`() {
        val draftWithBadStart = SettingsDraft.from(settings).copy(nightModeStart = "late")
        val draftWithBadEnd = SettingsDraft.from(settings).copy(nightModeEnd = "early")

        assertFalse(draftWithBadStart.isNightModeStartValid)
        assertNull(draftWithBadStart.toSettingsOrNull())
        assertFalse(draftWithBadEnd.isNightModeEndValid)
        assertNull(draftWithBadEnd.toSettingsOrNull())
    }

    @Test
    fun `gives no settings when the api port is invalid`() {
        val draft = SettingsDraft.from(settings).copy(apiPort = "80")

        assertFalse(draft.isApiPortValid)
        assertNull(draft.toSettingsOrNull())
    }

    @Test
    fun `gives no settings when the night brightness is invalid`() {
        val draft = SettingsDraft.from(settings).copy(nightBrightnessPercent = "101")

        assertFalse(draft.isNightBrightnessPercentValid)
        assertNull(draft.toSettingsOrNull())
    }
}
