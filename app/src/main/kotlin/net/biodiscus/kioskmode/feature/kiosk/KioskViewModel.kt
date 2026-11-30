package net.biodiscus.kioskmode.feature.kiosk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
internal class KioskViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<KioskUiState> = settingsRepository.settings
        .map(::toReadyState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = KioskUiState.Loading,
        )

    private fun toReadyState(settings: KioskSettings): KioskUiState =
        KioskUiState.Ready(startUrl = settings.startUrl, orientation = settings.orientation)
}
