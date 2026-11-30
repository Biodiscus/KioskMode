package net.biodiscus.kioskmode.feature.kiosk

import net.biodiscus.kioskmode.core.settings.ScreenOrientation

internal sealed interface KioskUiState {
    data object Loading : KioskUiState

    data class Ready(
        val startUrl: String,
        val orientation: ScreenOrientation,
        val isOffline: Boolean = false,
        val isRefreshing: Boolean = false,
        val reloadCount: Int = 0,
    ) : KioskUiState
}
