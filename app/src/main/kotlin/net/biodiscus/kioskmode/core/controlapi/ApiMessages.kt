package net.biodiscus.kioskmode.core.controlapi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal enum class ScreenState {
    @SerialName("on")
    ON,

    @SerialName("dark")
    DARK,
}

@Serializable
internal data class KioskStatus(
    val screen: ScreenState,
    val brightnessPercent: Int,
    val url: String,
    val isOnline: Boolean,
    val isPresenceEnabled: Boolean,
)

@Serializable
internal data class ScreenRequest(val state: ScreenState)

@Serializable
internal data class BrightnessRequest(val percent: Int)

@Serializable
internal data class PresenceRequest(val isEnabled: Boolean)

@Serializable
internal data class UrlRequest(val url: String)
