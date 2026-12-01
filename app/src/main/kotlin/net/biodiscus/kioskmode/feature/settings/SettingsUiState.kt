package net.biodiscus.kioskmode.feature.settings

import net.biodiscus.kioskmode.core.settings.KioskSettings

internal sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data object PinSetupRequired : SettingsUiState

    data object Closed : SettingsUiState

    data class AskingForPin(val isPinWrong: Boolean) : SettingsUiState

    data class Editing(
        val settings: KioskSettings,
        val apiToken: String,
        val ipAddress: String?,
    ) : SettingsUiState
}
