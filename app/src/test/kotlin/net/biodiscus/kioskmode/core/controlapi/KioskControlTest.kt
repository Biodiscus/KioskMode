package net.biodiscus.kioskmode.core.controlapi

import app.cash.turbine.test
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.testing.FakePinRepository
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MutableClock
import org.junit.Assert.assertEquals
import org.junit.Test

internal class KioskControlTest {

    private val settingsRepository = FakeSettingsRepository(
        KioskSettings(
            startUrl = "http://dashboard.local",
            brightnessPercent = 80,
            nightBrightnessPercent = 20,
            isPresenceEnabled = true,
            isNightModeEnabled = true,
            isApiEnabled = true,
            apiPort = 9090,
        ),
    )
    private val pinRepository = FakePinRepository(initialPin = "1234")
    private val commandBus = KioskCommandBus()
    private val statusBoard = KioskStatusBoard()
    private val clock = MutableClock(LocalTime.of(12, 0))
    private val control = KioskControl(settingsRepository, pinRepository, commandBus, statusBoard, clock)

    @Test
    fun `reports the screen, page and settings in the status`() = runTest {
        statusBoard.reportScreen(isDark = true, brightnessPercent = 0)
        statusBoard.reportPageOnline(true)

        val expectedStatus = KioskStatus(
            screen = ScreenState.DARK,
            brightnessPercent = 0,
            url = "http://dashboard.local",
            isOnline = true,
            isPresenceEnabled = true,
        )
        assertEquals(expectedStatus, control.status())
    }

    @Test
    fun `sends the wake command to the screen`() = runTest {
        commandBus.screenCommands.test {
            control.wakeScreen()

            assertEquals(ScreenCommand.WAKE, awaitItem())
        }
    }

    @Test
    fun `sends the darken command to the screen`() = runTest {
        commandBus.screenCommands.test {
            control.darkenScreen()

            assertEquals(ScreenCommand.DARKEN, awaitItem())
        }
    }

    @Test
    fun `asks the page to reload`() = runTest {
        commandBus.reloadRequests.test {
            control.reloadPage()

            awaitItem()
        }
    }

    @Test
    fun `sets the daytime brightness during the day`() = runTest {
        control.setBrightness(50)

        val settings = settingsRepository.settings.first()
        assertEquals(50, settings.brightnessPercent)
        assertEquals(20, settings.nightBrightnessPercent)
    }

    @Test
    fun `sets the night brightness during the night`() = runTest {
        clock.advanceTo(LocalTime.of(23, 0))

        control.setBrightness(5)

        val settings = settingsRepository.settings.first()
        assertEquals(80, settings.brightnessPercent)
        assertEquals(5, settings.nightBrightnessPercent)
    }

    @Test
    fun `switches presence off`() = runTest {
        control.setPresenceEnabled(false)

        assertEquals(false, settingsRepository.settings.first().isPresenceEnabled)
    }

    @Test
    fun `changes the start url`() = runTest {
        control.setStartUrl("http://other.local")

        assertEquals("http://other.local", settingsRepository.settings.first().startUrl)
    }

    @Test
    fun `reset puts the defaults back but keeps the api settings`() = runTest {
        control.setStartUrl("http://other.local")

        control.reset()

        val expectedSettings = KioskSettings(isApiEnabled = true, apiPort = 9090)
        assertEquals(expectedSettings, settingsRepository.settings.first())
    }

    @Test
    fun `reset clears the pin`() = runTest {
        control.reset()

        assertEquals(false, pinRepository.isPinSet.first())
    }
}
