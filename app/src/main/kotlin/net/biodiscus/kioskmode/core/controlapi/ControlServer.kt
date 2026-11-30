package net.biodiscus.kioskmode.core.controlapi

import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import javax.inject.Inject
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import net.biodiscus.kioskmode.core.settings.ApiTokenRepository
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val SERVER_STOP_GRACE_MILLIS = 0L
private const val SERVER_STOP_TIMEOUT_MILLIS = 1_000L

internal class ControlServer @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: ApiTokenRepository,
    private val control: KioskControl,
) {
    suspend fun run() {
        settingsRepository.settings
            .map(::portToListenOn)
            .distinctUntilChanged()
            .collectLatest { port -> if (port != null) serve(port) }
    }

    private fun portToListenOn(settings: KioskSettings): Int? = if (settings.isApiEnabled) settings.apiPort else null

    private suspend fun serve(port: Int) {
        val server = embeddedServer(CIO, port = port) { controlModule(control, tokenRepository) }
        server.start(wait = false)
        try {
            awaitCancellation()
        } finally {
            server.stop(SERVER_STOP_GRACE_MILLIS, SERVER_STOP_TIMEOUT_MILLIS)
        }
    }
}
