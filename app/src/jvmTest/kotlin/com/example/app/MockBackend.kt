package com.example.app

import dev.acpdk.backend.BackendConnection
import dev.acpdk.backend.platform.AuthBrowser
import dev.acpdk.backend.platform.Passkeys
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

fun mockBackend(secrets: MemorySecrets = MemorySecrets()): BackendConnection {
    val json = headersOf(HttpHeaders.ContentType, "application/json")
    val engine =
        MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/login" -> respond("""{"mfa_required":false,"session_token":"ss_test"}""", HttpStatusCode.OK, json)
                "/api/v1/auth/logout" -> respond("", HttpStatusCode.NoContent)
                "/api/v1/orgs" -> respond(ORGS, HttpStatusCode.OK, json)
                "/api/v1/orgs/o1" -> respond(ORG, HttpStatusCode.OK, json)
                "/api/v1/orgs/o1/members" -> respond(MEMBERS, HttpStatusCode.OK, json)
                "/api/v1/orgs/o1/roles" -> respond(ROLES, HttpStatusCode.OK, json)
                "/api/v1/auth/signup" -> respond("""{"binding":"b-signup"}""", HttpStatusCode.Accepted, json)
                "/api/v1/auth/providers" -> respond("""{"providers":["google"]}""", HttpStatusCode.OK, json)
                "/api/v1/me" ->
                    if (request.headers["Authorization"] == "Bearer ss_test") {
                        respond(ME, HttpStatusCode.OK, json)
                    } else {
                        respond("""{"type":"/problems/unauthenticated","title":"x","status":401}""", HttpStatusCode.Unauthorized, json)
                    }
                else -> respond("", HttpStatusCode.NotFound)
            }
        }
    return BackendConnection("https://app.example.com", "app.example.com", engine, secrets, NoPasskeys, NoBrowser)
}

private const val ME =
    """{"id":"u1","email":"ada@example.com","name":"Ada Lovelace","locale":"en","email_verified":true,"mfa_enabled":false,"created_at":"2026-11-27T10:00:00Z"}"""

private object NoPasskeys : Passkeys {
    override val available = false

    override suspend fun create(options: String) = error("No passkeys in tests")

    override suspend fun get(options: String) = error("No passkeys in tests")
}

private object NoBrowser : AuthBrowser {
    override suspend fun open(url: String, callbackHost: String, callbackPath: String): String? = null
}

private const val ORGS = """[{"id":"o1","name":"Ada's workspace","personal":true,"role":"Owner"}]"""

private const val ORG =
    """{"id":"o1","name":"Ada's workspace","personal":true,"owner":true,"created_at":"2026-11-27T10:00:00Z","require_mfa":false,""" +
        """"require_device_bound_admins":false,"permissions":["org.update","members.read","members.invite","members.manage"]}"""

private const val MEMBERS =
    """[{"user_id":"u1","email":"ada@example.com","name":"Ada Lovelace","role":"Owner","role_id":"r1",""" +
        """"joined_at":"2026-11-27T10:00:00Z"},""" +
        """{"user_id":"u2","email":"grace@example.com","name":"Grace Hopper","role":"Member","role_id":"r3","joined_at":"2026-11-27T11:00:00Z"}]"""

private const val ROLES =
    """[{"id":"r1","name":"Owner","builtin":"owner","permissions":[]},{"id":"r3","name":"Member","builtin":"member","permissions":[]}]"""

