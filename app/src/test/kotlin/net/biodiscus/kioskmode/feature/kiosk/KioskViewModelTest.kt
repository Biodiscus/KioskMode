package net.biodiscus.kioskmode.feature.kiosk

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

internal class KioskViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository(
        KioskSettings(startUrl = "http://dashboard.local", orientation = ScreenOrientation.PORTRAIT),
    )
    private val viewModel = KioskViewModel(settingsRepository)

    @Test
    fun `starts out loading before the settings are known`() = runTest {
        viewModel.uiState.test {
            assertEquals(KioskUiState.Loading, awaitItem())
        }
    }

    @Test
    fun `shows the stored start url and orientation once the settings are loaded`() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            assertEquals(KioskUiState.Ready("http://dashboard.local", ScreenOrientation.PORTRAIT), awaitItem())
        }
    }

    @Test
    fun `follows a changed start url`() = runTest {
        viewModel.uiState.test {
            skipItems(2)

            settingsRepository.save(KioskSettings(startUrl = "http://other.local"))

            assertEquals(KioskUiState.Ready("http://other.local", ScreenOrientation.LANDSCAPE), awaitItem())
        }
    }
}
