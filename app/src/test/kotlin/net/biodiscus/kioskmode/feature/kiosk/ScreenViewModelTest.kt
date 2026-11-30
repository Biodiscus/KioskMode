package net.biodiscus.kioskmode.feature.kiosk

import app.cash.turbine.test
import java.time.LocalTime
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.controlapi.KioskCommandBus
import net.biodiscus.kioskmode.core.controlapi.KioskStatusBoard
import net.biodiscus.kioskmode.core.controlapi.ScreenCommand
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.testing.FakePresenceDetector
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MainDispatcherRule
import net.biodiscus.kioskmode.testing.MutableClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

internal class ScreenViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings = KioskSettings(
        brightnessPercent = 80,
        darkDelaySeconds = 300,
        isNightModeEnabled = true,
        nightModeStart = LocalTime.of(22, 0),
        nightModeEnd = LocalTime.of(7, 0),
        nightBrightnessPercent = 20,
    )
    private val settingsRepository = FakeSettingsRepository(settings)
    private val clock = MutableClock(LocalTime.of(12, 0))
    private val presenceDetector = FakePresenceDetector()
    private val commandBus = KioskCommandBus()
    private val statusBoard = KioskStatusBoard()

    private fun createViewModel(isCameraPermissionGranted: Boolean = true): ScreenViewModel {
        val viewModel = ScreenViewModel(settingsRepository, clock, presenceDetector, commandBus, statusBoard)
        viewModel.onCameraPermissionChanged(isCameraPermissionGranted)
        return viewModel
    }

    @Test
    fun `is awake at the daytime brightness during the day`() = runTest {
        createViewModel().uiState.test {
            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 80), expectMostRecentItem())
        }
    }

    @Test
    fun `uses the night brightness during the night`() = runTest {
        clock.advanceTo(LocalTime.of(23, 0))

        createViewModel().uiState.test {
            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 20), expectMostRecentItem())
        }
    }

    @Test
    fun `keeps the daytime brightness at night when night mode is off`() = runTest {
        clock.advanceTo(LocalTime.of(23, 0))
        settingsRepository.save(settings.copy(isNightModeEnabled = false))

        createViewModel().uiState.test {
            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 80), expectMostRecentItem())
        }
    }

    @Test
    fun `switches to the night brightness when the night starts`() = runTest {
        clock.advanceTo(LocalTime.of(21, 59))
        createViewModel().uiState.test {
            assertEquals(80, expectMostRecentItem().brightnessPercent)

            clock.advanceTo(LocalTime.of(22, 0))
            advanceTimeBy(1.minutes)

            assertEquals(20, awaitItem().brightnessPercent)
        }
    }

    @Test
    fun `goes dark after the dark delay without a touch`() = runTest {
        createViewModel().uiState.test {
            skipItems(1)

            advanceTimeBy(5.minutes)

            assertEquals(ScreenUiState(isDark = true, brightnessPercent = 0), awaitItem())
        }
    }

    @Test
    fun `stays awake before the dark delay has passed`() = runTest {
        createViewModel().uiState.test {
            skipItems(1)

            advanceTimeBy(4.minutes)

            expectNoEvents()
        }
    }

    @Test
    fun `wakes up on a touch`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            advanceTimeBy(5.minutes)
            skipItems(1)

            viewModel.onTouch()

            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 80), awaitItem())
        }
    }

    @Test
    fun `starts counting the dark delay again after a touch`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            advanceTimeBy(4.minutes)

            viewModel.onTouch()
            advanceTimeBy(4.minutes)

            expectNoEvents()
        }
    }

    @Test
    fun `wakes up when a face is seen`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            advanceTimeBy(5.minutes)
            skipItems(1)

            presenceDetector.seeFace()

            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 80), awaitItem())
        }
    }

    @Test
    fun `starts counting the dark delay again after a face is seen`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            advanceTimeBy(4.minutes)

            presenceDetector.seeFace()
            advanceTimeBy(4.minutes)

            expectNoEvents()
        }
    }

    @Test
    fun `turns the camera on when presence is enabled`() = runTest {
        createViewModel()

        assertTrue(presenceDetector.isCameraOn)
    }

    @Test
    fun `keeps the camera off while the camera permission is missing`() = runTest {
        createViewModel(isCameraPermissionGranted = false)

        assertFalse(presenceDetector.isCameraOn)
    }

    @Test
    fun `turns the camera on when the camera permission is granted later`() = runTest {
        val viewModel = createViewModel(isCameraPermissionGranted = false)

        viewModel.onCameraPermissionChanged(isGranted = true)

        assertTrue(presenceDetector.isCameraOn)
    }

    @Test
    fun `keeps the camera off when presence is disabled`() = runTest {
        settingsRepository.save(settings.copy(isPresenceEnabled = false))

        createViewModel()

        assertFalse(presenceDetector.isCameraOn)
    }

    @Test
    fun `turns the camera off when presence is switched off`() = runTest {
        createViewModel()

        settingsRepository.save(settings.copy(isPresenceEnabled = false))

        assertFalse(presenceDetector.isCameraOn)
    }

    @Test
    fun `keeps the camera on when other settings change`() = runTest {
        createViewModel()

        settingsRepository.save(settings.copy(brightnessPercent = 50))

        assertTrue(presenceDetector.isCameraOn)
    }

    @Test
    fun `goes dark when the control api says so`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)

            commandBus.send(ScreenCommand.DARKEN)

            assertEquals(ScreenUiState(isDark = true, brightnessPercent = 0), awaitItem())
        }
    }

    @Test
    fun `wakes up when the control api says so`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            commandBus.send(ScreenCommand.DARKEN)
            skipItems(1)

            commandBus.send(ScreenCommand.WAKE)

            assertEquals(ScreenUiState(isDark = false, brightnessPercent = 80), awaitItem())
        }
    }

    @Test
    fun `stays dark after the control api darkened the screen`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)
            commandBus.send(ScreenCommand.DARKEN)
            skipItems(1)

            advanceTimeBy(10.minutes)

            expectNoEvents()
        }
    }

    @Test
    fun `reports the screen to the status board`() = runTest {
        val viewModel = createViewModel()
        viewModel.uiState.test {
            skipItems(1)

            commandBus.send(ScreenCommand.DARKEN)
            skipItems(1)

            assertTrue(statusBoard.status.value.isScreenDark)
            assertEquals(0, statusBoard.status.value.brightnessPercent)
        }
    }
}
