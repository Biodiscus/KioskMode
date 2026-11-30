package net.biodiscus.kioskmode.core.settings

import kotlinx.coroutines.flow.Flow

internal interface SettingsRepository {
    val settings: Flow<KioskSettings>

    suspend fun save(settings: KioskSettings)
}
