package net.biodiscus.kioskmode.core.controlapi

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import net.biodiscus.kioskmode.core.settings.KioskSettings
import net.biodiscus.kioskmode.testing.FakeApiTokenRepository
import net.biodiscus.kioskmode.testing.FakePinRepository
import net.biodiscus.kioskmode.testing.FakeSettingsRepository
import net.biodiscus.kioskmode.testing.MutableClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

internal class ControlRoutesTest {

    private val settingsRepository = FakeSettingsRepository(KioskSettings(startUrl = "http://dashboard.local"))
    private val pinRepository = FakePinRepository(initialPin = "1234")
    private val statusBoard = KioskStatusBoard()
    private val control = KioskControl(
        settingsRepository,
        pinRepository,
        KioskCommandBus(),
        statusBoard,
        MutableClock(LocalTime.of(12, 0)),
    )

    private fun runControlApi(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application { controlModule(control, FakeApiTokenRepository("secret-token")) }
        block()
    }

    private suspend fun ApplicationTestBuilder.putJson(path: String, json: String, token: String = "secret-token") =
        client.put(path) {
            header(HttpHeaders.Authorization, "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(json)
        }

    @Test
    fun `refuses a request without a token`() = runControlApi {
        val response = client.get("/status")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `refuses a request with a wrong token`() = runControlApi {
        val response = client.get("/status") { header(HttpHeaders.Authorization, "Bearer wrong") }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun `gives the status as json`() = runControlApi {
        statusBoard.reportPageOnline(true)

        val response = client.get("/status") { header(HttpHeaders.Authorization, "Bearer secret-token") }

        val expectedJson = """{"screen":"on","brightnessPercent":80,"url":"http://dashboard.local",""" +
            """"isOnline":true,"isPresenceEnabled":true}"""
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(expectedJson, response.bodyAsText())
    }

    @Test
    fun `darkens the screen`() = runControlApi {
        val response = putJson("/screen", """{"state":"dark"}""")

        assertEquals(HttpStatusCode.NoContent, response.status)
    }

    @Test
    fun `refuses an unknown screen state`() = runControlApi {
        val response = putJson("/screen", """{"state":"sideways"}""")

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `sets the brightness`() = runControlApi {
        val response = putJson("/brightness", """{"percent":40}""")

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertEquals(40, settingsRepository.settings.first().brightnessPercent)
    }

    @Test
    fun `refuses a brightness outside 1 to 100 percent`() = runControlApi {
        val response = putJson("/brightness", """{"percent":0}""")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals(80, settingsRepository.settings.first().brightnessPercent)
    }

    @Test
    fun `pauses presence`() = runControlApi {
        val response = putJson("/presence", """{"isEnabled":false}""")

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertFalse(settingsRepository.settings.first().isPresenceEnabled)
    }

    @Test
    fun `changes the start url`() = runControlApi {
        val response = putJson("/url", """{"url":"http://other.local"}""")

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertEquals("http://other.local", settingsRepository.settings.first().startUrl)
    }

    @Test
    fun `refuses a start url without http or https`() = runControlApi {
        val response = putJson("/url", """{"url":"other.local"}""")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals("http://dashboard.local", settingsRepository.settings.first().startUrl)
    }

    @Test
    fun `reloads the page`() = runControlApi {
        val response = client.post("/reload") { header(HttpHeaders.Authorization, "Bearer secret-token") }

        assertEquals(HttpStatusCode.NoContent, response.status)
    }

    @Test
    fun `resets the settings and the pin`() = runControlApi {
        val response = client.post("/reset") { header(HttpHeaders.Authorization, "Bearer secret-token") }

        assertEquals(HttpStatusCode.NoContent, response.status)
        assertFalse(pinRepository.isPinSet.first())
    }
}
