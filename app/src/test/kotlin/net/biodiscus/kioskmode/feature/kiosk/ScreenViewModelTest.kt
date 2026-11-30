package net.biodiscus.kioskmode.feature.kiosk

import app.cash.turbine.test
import java.time.LocalTime
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MainDispatcherRule
import net.biodiscus.kioskmode.testing.MutableClock
import org.junit.Assert.assertEquals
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

    private fun createViewModel() = ScreenViewModel(settingsRepository, clock)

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
}
