package net.biodiscus.kioskmode.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

internal class FakeSettingsRepository(initialSettings: KioskSettings = KioskSettings()) : SettingsRepository {

    private val storedSettings = MutableStateFlow(initialSettings)

    override val settings: Flow<KioskSettings> = storedSettings

    override suspend fun save(settings: KioskSettings) {
        storedSettings.value = settings
    }
}
