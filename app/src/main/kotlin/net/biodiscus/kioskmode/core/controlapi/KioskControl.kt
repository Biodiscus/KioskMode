package net.biodiscus.kioskmode.core.controlapi

import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import net.biodiscus.kioskmode.core.pin.PinRepository
import net.biodiscus.kioskmode.core.screen.isNightModeActive
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

internal class KioskControl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val pinRepository: PinRepository,
    private val commandBus: KioskCommandBus,
    private val statusBoard: KioskStatusBoard,
    private val clock: Clock,
) {
    suspend fun status(): KioskStatus {
        val settings = settingsRepository.settings.first()
        val runtimeStatus = statusBoard.status.value
        return KioskStatus(
            screen = if (runtimeStatus.isScreenDark) ScreenState.DARK else ScreenState.ON,
            brightnessPercent = runtimeStatus.brightnessPercent,
            url = settings.startUrl,
            isOnline = runtimeStatus.isPageOnline,
            isPresenceEnabled = settings.isPresenceEnabled,
        )
    }

    suspend fun wakeScreen() = commandBus.send(ScreenCommand.WAKE)

    suspend fun darkenScreen() = commandBus.send(ScreenCommand.DARKEN)

    suspend fun reloadPage() = commandBus.requestReload()

    suspend fun setBrightness(percent: Int) {
        val settings = settingsRepository.settings.first()
        val isNight = isNightModeActive(settings, LocalTime.now(clock))
        val updatedSettings = if (isNight) {
            settings.copy(nightBrightnessPercent = percent)
        } else {
            settings.copy(brightnessPercent = percent)
        }
        settingsRepository.save(updatedSettings)
    }

    suspend fun setPresenceEnabled(isEnabled: Boolean) {
        val settings = settingsRepository.settings.first()
        settingsRepository.save(settings.copy(isPresenceEnabled = isEnabled))
    }

    suspend fun setStartUrl(url: String) {
        val settings = settingsRepository.settings.first()
        settingsRepository.save(settings.copy(startUrl = url))
    }

    suspend fun reset() {
        val settings = settingsRepository.settings.first()
        settingsRepository.save(KioskSettings(isApiEnabled = settings.isApiEnabled, apiPort = settings.apiPort))
        pinRepository.clearPin()
    }
}
