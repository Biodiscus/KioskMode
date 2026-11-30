package net.biodiscus.kioskmode.testing

import net.biodiscus.kioskmode.core.settings.ApiTokenRepository

internal class FakeApiTokenRepository(private val token: String = "test-token") : ApiTokenRepository {

    override suspend fun getToken(): String = token
}
