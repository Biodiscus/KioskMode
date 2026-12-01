package net.biodiscus.kioskmode.feature.settings

import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.testing.FakeApiTokenRepository
import net.biodiscus.kioskmode.testing.FakeDeviceAddressProvider
import net.biodiscus.kioskmode.testing.FakePinRepository
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

internal class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository()

    private fun createViewModel(pin: String? = "1234", ipAddress: String? = "192.168.1.77") = SettingsViewModel(
        FakePinRepository(pin),
        settingsRepository,
        FakeApiTokenRepository("secret-token"),
        FakeDeviceAddressProvider(ipAddress),
    )

    @Test
    fun `asks for a new pin on the first run`() = runTest {
        val viewModel = createViewModel(pin = null)

        viewModel.uiState.test {
            assertEquals(SettingsUiState.PinSetupRequired, awaitItem())
        }
    }

    @Test
    fun `stays closed once a pin exists`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(SettingsUiState.Closed, awaitItem())
        }
    }

    @Test
    fun `closes the pin setup once a pin was chosen`() = runTest {
        val viewModel = createViewModel(pin = null)

        viewModel.uiState.test {
            skipItems(1)

            viewModel.onPinSetupSubmitted("1234")

            assertEquals(SettingsUiState.Closed, awaitItem())
        }
    }

    @Test
    fun `asks for the pin when the settings are requested`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)

            viewModel.onSettingsRequested()

            assertEquals(SettingsUiState.AskingForPin(isPinWrong = false), awaitItem())
        }
    }

    @Test
    fun `opens the settings after the correct pin`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onSettingsRequested()
            skipItems(1)

            viewModel.onPinSubmitted("1234")

            assertEquals(SettingsUiState.Editing(KioskSettings(), "secret-token", "192.168.1.77"), awaitItem())
        }
    }

    @Test
    fun `opens the settings without an ip address when the tablet has no network`() = runTest {
        val viewModel = createViewModel(ipAddress = null)

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onSettingsRequested()
            skipItems(1)

            viewModel.onPinSubmitted("1234")

            assertEquals(SettingsUiState.Editing(KioskSettings(), "secret-token", null), awaitItem())
        }
    }

    @Test
    fun `reports a wrong pin and keeps the settings closed`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onSettingsRequested()
            skipItems(1)

            viewModel.onPinSubmitted("0000")

            assertEquals(SettingsUiState.AskingForPin(isPinWrong = true), awaitItem())
        }
    }

    @Test
    fun `closes the pin prompt when cancelled`() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onSettingsRequested()
            skipItems(1)

            viewModel.onSettingsClosed()

            assertEquals(SettingsUiState.Closed, awaitItem())
        }
    }

    @Test
    fun `stores the edited settings and closes`() = runTest {
        val viewModel = createViewModel()
        val editedSettings = KioskSettings(startUrl = "http://other.local")

        viewModel.uiState.test {
            skipItems(1)
            viewModel.onSettingsRequested()
            viewModel.onPinSubmitted("1234")
            skipItems(2)

            viewModel.onSettingsSaved(editedSettings)

            assertEquals(SettingsUiState.Closed, awaitItem())
            assertEquals(editedSettings, settingsRepository.settings.first())
        }
    }
}
