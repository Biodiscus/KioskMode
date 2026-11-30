package net.biodiscus.kioskmode.feature.kiosk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.biodiscus.kioskmode.core.controlapi.KioskCommandBus
import net.biodiscus.kioskmode.core.controlapi.KioskStatusBoard
import net.biodiscus.kioskmode.core.controlapi.ScreenCommand
import net.biodiscus.kioskmode.core.presence.PresenceDetector
import net.biodiscus.kioskmode.core.screen.isNightModeActive
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val STOP_TIMEOUT_MILLIS = 5_000L
private const val DARK_BRIGHTNESS_PERCENT = 0
private val CLOCK_CHECK_INTERVAL = 1.minutes

@HiltViewModel
internal class ScreenViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val clock: Clock,
    private val presenceDetector: PresenceDetector,
    private val commandBus: KioskCommandBus,
    private val statusBoard: KioskStatusBoard,
) : ViewModel() {

    private val isDark = MutableStateFlow(false)
    private val isCameraPermissionGranted = MutableStateFlow(false)
    private var idleTimerJob: Job? = null

    val uiState: StateFlow<ScreenUiState> =
        combine(settingsRepository.settings, currentTimeOfDay(), isDark, ::toUiState)
            .onEach(::reportToStatusBoard)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = ScreenUiState(isDark = false, brightnessPercent = KioskSettings().brightnessPercent),
            )

    init {
        restartIdleTimer()
        wakeOnFaceSightings()
        obeyScreenCommands()
    }

    fun onTouch() = wakeUp()

    fun onCameraPermissionChanged(isGranted: Boolean) {
        isCameraPermissionGranted.value = isGranted
    }

    private fun wakeUp() {
        isDark.value = false
        restartIdleTimer()
    }

    private fun goDark() {
        idleTimerJob?.cancel()
        isDark.value = true
    }

    private fun obeyScreenCommands() {
        viewModelScope.launch {
            commandBus.screenCommands.collect { command ->
                when (command) {
                    ScreenCommand.WAKE -> wakeUp()
                    ScreenCommand.DARKEN -> goDark()
                }
            }
        }
    }

    private fun reportToStatusBoard(state: ScreenUiState) =
        statusBoard.reportScreen(state.isDark, state.brightnessPercent)

    private fun wakeOnFaceSightings() {
        viewModelScope.launch {
            isPresenceActive().collectLatest { isActive ->
                if (isActive) presenceDetector.faceSightings().collect { wakeUp() }
            }
        }
    }

    private fun isPresenceActive(): Flow<Boolean> {
        val isPresenceEnabled = settingsRepository.settings.map { settings -> settings.isPresenceEnabled }
        return combine(isPresenceEnabled, isCameraPermissionGranted) { isEnabled, isGranted -> isEnabled && isGranted }
            .distinctUntilChanged()
    }

    private fun restartIdleTimer() {
        idleTimerJob?.cancel()
        idleTimerJob = viewModelScope.launch {
            val darkDelay = settingsRepository.settings.first().darkDelaySeconds.seconds
            delay(darkDelay)
            isDark.value = true
        }
    }

    private fun currentTimeOfDay(): Flow<LocalTime> = flow {
        while (true) {
            emit(LocalTime.now(clock))
            delay(CLOCK_CHECK_INTERVAL)
        }
    }

    private fun toUiState(settings: KioskSettings, timeOfDay: LocalTime, isDark: Boolean): ScreenUiState {
        if (isDark) return ScreenUiState(isDark = true, brightnessPercent = DARK_BRIGHTNESS_PERCENT)

        val isNight = isNightModeActive(settings, timeOfDay)
        val brightnessPercent = if (isNight) settings.nightBrightnessPercent else settings.brightnessPercent
        return ScreenUiState(isDark = false, brightnessPercent = brightnessPercent)
    }
}
