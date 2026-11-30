package net.biodiscus.kioskmode.core.controlapi

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.bearer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.routing
import java.security.MessageDigest
import net.biodiscus.kioskmode.core.settings.ApiTokenRepository
import net.biodiscus.kioskmode.core.settings.isValidBrightnessPercent
import net.biodiscus.kioskmode.core.settings.isValidStartUrl

private const val HOME_ASSISTANT_PRINCIPAL = "home-assistant"

internal fun Application.controlModule(control: KioskControl, tokenRepository: ApiTokenRepository) {
    install(ContentNegotiation) { json() }
    install(Authentication) {
        bearer {
            authenticate { credential ->
                val isTokenCorrect = isSameToken(credential.token, tokenRepository.getToken())
                if (isTokenCorrect) UserIdPrincipal(HOME_ASSISTANT_PRINCIPAL) else null
            }
        }
    }

    routing {
        authenticate {
            get("/status") { call.respond(control.status()) }
            put("/screen") {
                when (call.receive<ScreenRequest>().state) {
                    ScreenState.ON -> control.wakeScreen()
                    ScreenState.DARK -> control.darkenScreen()
                }
                call.respond(HttpStatusCode.NoContent)
            }
            put("/brightness") {
                val percent = call.receive<BrightnessRequest>().percent
                if (!isValidBrightnessPercent(percent)) {
                    call.respondText("Brightness must be 1 to 100 percent", status = HttpStatusCode.BadRequest)
                    return@put
                }
                control.setBrightness(percent)
                call.respond(HttpStatusCode.NoContent)
            }
            put("/presence") {
                control.setPresenceEnabled(call.receive<PresenceRequest>().isEnabled)
                call.respond(HttpStatusCode.NoContent)
            }
            put("/url") {
                val url = call.receive<UrlRequest>().url
                if (!isValidStartUrl(url)) {
                    call.respondText("The URL must start with http:// or https://", status = HttpStatusCode.BadRequest)
                    return@put
                }
                control.setStartUrl(url)
                call.respond(HttpStatusCode.NoContent)
            }
            post("/reload") {
                control.reloadPage()
                call.respond(HttpStatusCode.NoContent)
            }
            post("/reset") {
                control.reset()
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

private fun isSameToken(received: String, expected: String): Boolean =
    MessageDigest.isEqual(received.toByteArray(), expected.toByteArray())
