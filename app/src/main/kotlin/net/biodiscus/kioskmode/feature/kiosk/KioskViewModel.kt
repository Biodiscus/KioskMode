package net.biodiscus.kioskmode.feature.kiosk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.biodiscus.kioskmode.core.controlapi.KioskCommandBus
import net.biodiscus.kioskmode.core.controlapi.KioskStatusBoard
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
internal class KioskViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    commandBus: KioskCommandBus,
    private val statusBoard: KioskStatusBoard,
) : ViewModel() {

    private val pageState = MutableStateFlow(PageState())

    val uiState: StateFlow<KioskUiState> = combine(settingsRepository.settings, pageState, ::toReadyState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = KioskUiState.Loading,
        )

    init {
        viewModelScope.launch { commandBus.reloadRequests.collect { onRefresh() } }
    }

    fun onRefresh() {
        pageState.update { it.copy(isRefreshing = true, reloadCount = it.reloadCount + 1) }
    }

    fun onPageLoaded() {
        pageState.update { it.copy(isOffline = false, isRefreshing = false) }
        statusBoard.reportPageOnline(true)
    }

    fun onPageLoadFailed() {
        pageState.update { it.copy(isOffline = true, isRefreshing = false) }
        statusBoard.reportPageOnline(false)
    }

    private fun toReadyState(settings: KioskSettings, pageState: PageState): KioskUiState =
        KioskUiState.Ready(
            startUrl = settings.startUrl,
            orientation = settings.orientation,
            isOffline = pageState.isOffline,
            isRefreshing = pageState.isRefreshing,
            reloadCount = pageState.reloadCount,
        )

    private data class PageState(
        val isOffline: Boolean = false,
        val isRefreshing: Boolean = false,
        val reloadCount: Int = 0,
    )
}
