package net.biodiscus.kioskmode.core.controlapi

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import net.biodiscus.kioskmode.core.settings.KioskSettings

internal data class RuntimeStatus(
    val isScreenDark: Boolean = false,
    val brightnessPercent: Int = KioskSettings().brightnessPercent,
    val isPageOnline: Boolean = false,
)

@Singleton
internal class KioskStatusBoard @Inject constructor() {

    private val mutableStatus = MutableStateFlow(RuntimeStatus())

    val status: StateFlow<RuntimeStatus> = mutableStatus

    fun reportScreen(isDark: Boolean, brightnessPercent: Int) {
        mutableStatus.update { it.copy(isScreenDark = isDark, brightnessPercent = brightnessPercent) }
    }

    fun reportPageOnline(isOnline: Boolean) {
        mutableStatus.update { it.copy(isPageOnline = isOnline) }
    }
}
