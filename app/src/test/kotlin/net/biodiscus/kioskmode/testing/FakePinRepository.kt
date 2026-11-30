package net.biodiscus.kioskmode.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import net.biodiscus.kioskmode.core.pin.PinRepository

internal class FakePinRepository(initialPin: String? = null) : PinRepository {

    private val storedPin = MutableStateFlow(initialPin)

    override val isPinSet: Flow<Boolean> = storedPin.map { pin -> pin != null }

    override suspend fun setPin(pin: String) {
        storedPin.value = pin
    }

    override suspend fun clearPin() {
        storedPin.value = null
    }

    override suspend fun isCorrect(pin: String): Boolean = pin == storedPin.value
}
