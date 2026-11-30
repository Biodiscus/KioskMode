package net.biodiscus.kioskmode.core.settings

private val ALLOWED_URL_SCHEMES = listOf("http://", "https://")

internal fun isValidStartUrl(url: String): Boolean =
    ALLOWED_URL_SCHEMES.any { scheme -> url.startsWith(scheme) && url.length > scheme.length }
