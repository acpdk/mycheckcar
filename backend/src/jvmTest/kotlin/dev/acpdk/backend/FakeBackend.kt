package dev.acpdk.backend

import dev.acpdk.backend.platform.AuthBrowser
import dev.acpdk.backend.platform.Passkeys
import dev.acpdk.core.storage.Preferences
import dev.acpdk.core.storage.SecretStore
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.nio.file.Files

class MemorySecrets : SecretStore {
    val values = mutableMapOf<String, String>()

    override suspend fun read(name: String) = values[name]

    override suspend fun write(name: String, value: String) {
        values[name] = value
    }

    override suspend fun delete(name: String) {
        values.remove(name)
    }
}

class FakePasskeys : Passkeys {
    var received: String? = null
    override val available = true

    override suspend fun create(options: String): String {
        received = options
        return CREDENTIAL
    }

    override suspend fun get(options: String): String {
        received = options
        return CREDENTIAL
    }
}

class FakeBrowser(private val callback: (String) -> String?) : AuthBrowser {
    var opened: String? = null

    override suspend fun open(url: String, callbackHost: String, callbackPath: String): String? {
        opened = "$url $callbackHost$callbackPath"
        return callback(url)
    }
}

const val CREDENTIAL = """{"id":"c1","rawId":"c1","type":"public-key","response":{}}"""

fun temporaryPreferences(): Preferences = Preferences.at(Files.createTempDirectory("backend").resolve("test.preferences_pb").toString())

class FakeBackend {
    val requests = mutableListOf<HttpRequestData>()
    var handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData = { error("No handler for ${it.url}") }
    val engine =
        MockEngine { request ->
            requests += request
            handler(request)
        }
}

fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK): HttpResponseData =
    respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

fun MockRequestHandleScope.problem(type: String, status: HttpStatusCode): HttpResponseData =
    json("""{"type":"/problems/$type","title":"x","status":${status.value}}""", status)

const val ME =
    """{"id":"u1","email":"ada@example.com","name":"Ada","locale":"en","email_verified":true,"mfa_enabled":false,"created_at":"2026-11-27T10:00:00Z"}"""
