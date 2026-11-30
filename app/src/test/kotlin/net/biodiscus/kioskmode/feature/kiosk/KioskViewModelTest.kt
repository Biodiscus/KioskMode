package net.biodiscus.kioskmode.feature.kiosk

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import net.biodiscus.kioskmode.core.controlapi.KioskCommandBus
import net.biodiscus.kioskmode.core.controlapi.KioskStatusBoard
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.ScreenOrientation
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

internal class KioskViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository(
        KioskSettings(startUrl = "http://dashboard.local", orientation = ScreenOrientation.PORTRAIT),
    )
    private val commandBus = KioskCommandBus()
    private val statusBoard = KioskStatusBoard()
    private lateinit var viewModel: KioskViewModel

    private val readyState = KioskUiState.Ready("http://dashboard.local", ScreenOrientation.PORTRAIT)

    @Before
    fun createViewModel() {
        viewModel = KioskViewModel(settingsRepository, commandBus, statusBoard)
    }

    @Test
    fun `shows the stored start url and orientation once the settings are loaded`() = runTest {
        viewModel.uiState.test {
            assertEquals(readyState, awaitItem())
        }
    }

    @Test
    fun `follows a changed start url`() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            settingsRepository.save(KioskSettings(startUrl = "http://other.local"))

            assertEquals(KioskUiState.Ready("http://other.local", ScreenOrientation.LANDSCAPE), awaitItem())
        }
    }

    @Test
    fun `shows the offline screen when the page fails to load`() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            viewModel.onPageLoadFailed()

            assertEquals(readyState.copy(isOffline = true), awaitItem())
        }
    }

    @Test
    fun `hides the offline screen once the page has loaded`() = runTest {
        viewModel.uiState.test {
            skipItems(1)
            viewModel.onPageLoadFailed()
            skipItems(1)

            viewModel.onPageLoaded()

            assertEquals(readyState, awaitItem())
        }
    }

    @Test
    fun `reloads the page and shows the refresh indicator when pulled down`() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            viewModel.onRefresh()

            assertEquals(readyState.copy(isRefreshing = true, reloadCount = 1), awaitItem())
        }
    }

    @Test
    fun `hides the refresh indicator once the page has loaded`() = runTest {
        viewModel.uiState.test {
            skipItems(1)
            viewModel.onRefresh()
            skipItems(1)

            viewModel.onPageLoaded()

            assertEquals(readyState.copy(reloadCount = 1), awaitItem())
        }
    }

    @Test
    fun `hides the refresh indicator and stays offline when the reload fails`() = runTest {
        viewModel.uiState.test {
            skipItems(1)
            viewModel.onRefresh()
            skipItems(1)

            viewModel.onPageLoadFailed()

            assertEquals(readyState.copy(isOffline = true, reloadCount = 1), awaitItem())
        }
    }

    @Test
    fun `reloads the page when a reload is requested through the control api`() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            commandBus.requestReload()

            assertEquals(readyState.copy(isRefreshing = true, reloadCount = 1), awaitItem())
        }
    }

    @Test
    fun `reports the page as online once it has loaded`() = runTest {
        viewModel.onPageLoaded()

        assertTrue(statusBoard.status.value.isPageOnline)
    }

    @Test
    fun `reports the page as offline when it fails to load`() = runTest {
        viewModel.onPageLoaded()

        viewModel.onPageLoadFailed()

        assertFalse(statusBoard.status.value.isPageOnline)
    }
}
