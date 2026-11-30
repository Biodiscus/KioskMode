package net.biodiscus.kioskmode.core.settings

private val API_PORT_RANGE = 1024..65535

internal fun parseApiPort(text: String): Int? =
    text.trim().toIntOrNull()?.takeIf { port -> port in API_PORT_RANGE }
