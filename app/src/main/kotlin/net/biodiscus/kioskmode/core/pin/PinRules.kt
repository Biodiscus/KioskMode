package net.biodiscus.kioskmode.core.pin

internal const val MIN_PIN_LENGTH = 4
internal const val MAX_PIN_LENGTH = 8

internal fun isValidPin(pin: String): Boolean =
    pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { character -> character in '0'..'9' }
