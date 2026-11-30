package net.biodiscus.kioskmode.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.biodiscus.kioskmode.core.pin.PinRepository
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    private val pinRepository: PinRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val access = MutableStateFlow<Access>(Access.Closed)

    val uiState: StateFlow<SettingsUiState> =
        combine(pinRepository.isPinSet, settingsRepository.settings, access, ::toUiState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = SettingsUiState.Loading,
            )

    fun onPinSetupSubmitted(pin: String) {
        viewModelScope.launch { pinRepository.setPin(pin) }
    }

    fun onSettingsRequested() {
        access.value = Access.AskingForPin(isPinWrong = false)
    }

    fun onPinSubmitted(pin: String) {
        viewModelScope.launch {
            val isPinCorrect = pinRepository.isCorrect(pin)
            access.value = if (isPinCorrect) Access.Granted else Access.AskingForPin(isPinWrong = true)
        }
    }

    fun onSettingsSaved(settings: KioskSettings) {
        viewModelScope.launch {
            settingsRepository.save(settings)
            access.value = Access.Closed
        }
    }

    fun onSettingsClosed() {
        access.value = Access.Closed
    }

    private fun toUiState(isPinSet: Boolean, settings: KioskSettings, access: Access): SettingsUiState {
        if (!isPinSet) return SettingsUiState.PinSetupRequired
        return when (access) {
            Access.Closed -> SettingsUiState.Closed
            is Access.AskingForPin -> SettingsUiState.AskingForPin(access.isPinWrong)
            Access.Granted -> SettingsUiState.Editing(settings)
        }
    }

    private sealed interface Access {
        data object Closed : Access

        data class AskingForPin(val isPinWrong: Boolean) : Access

        data object Granted : Access
    }
}
