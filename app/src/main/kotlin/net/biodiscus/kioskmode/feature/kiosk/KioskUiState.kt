package net.biodiscus.kioskmode.feature.kiosk

import net.biodiscus.kioskmode.core.settings.ScreenOrientation

internal sealed interface KioskUiState {
    data object Loading : KioskUiState

    data class Ready(
        val startUrl: String,
        val orientation: ScreenOrientation,
    ) : KioskUiState
}
