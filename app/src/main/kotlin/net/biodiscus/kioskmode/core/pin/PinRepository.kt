package net.biodiscus.kioskmode.core.pin

import kotlinx.coroutines.flow.Flow

internal interface PinRepository {
    val isPinSet: Flow<Boolean>

    suspend fun setPin(pin: String)

    suspend fun clearPin()

    suspend fun isCorrect(pin: String): Boolean
}
