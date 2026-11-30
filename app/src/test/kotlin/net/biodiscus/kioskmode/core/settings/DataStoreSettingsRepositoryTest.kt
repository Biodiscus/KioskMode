package net.biodiscus.kioskmode.core.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
internal class DataStoreSettingsRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun TestScope.createRepository(): DataStoreSettingsRepository {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(temporaryFolder.root, "settings.preferences_pb") },
        )
        return DataStoreSettingsRepository(dataStore)
    }

    @Test
    fun `gives the default settings when nothing was saved`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()

        assertEquals(KioskSettings(), repository.settings.first())
    }

    @Test
    fun `gives back the settings that were saved`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()
        val savedSettings = KioskSettings(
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

        repository.save(savedSettings)

        assertEquals(savedSettings, repository.settings.first())
    }
}
