package net.biodiscus.kioskmode.core.settings

internal interface ApiTokenRepository {
    suspend fun getToken(): String
}
