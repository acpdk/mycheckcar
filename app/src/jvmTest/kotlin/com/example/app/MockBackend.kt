package com.example.app

import dev.acpdk.backend.BackendConnection
import dev.acpdk.core.platform.Sharing
import dev.acpdk.backend.platform.AuthBrowser
import dev.acpdk.backend.platform.Passkeys
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

fun mockBackend(secrets: MemorySecrets = MemorySecrets(), webBilling: Boolean = false): BackendConnection {
    val json = headersOf(HttpHeaders.ContentType, "application/json")
    val erasure = MockErasure()
    val engine =
        MockEngine { request ->
            val path = request.url.encodedPath
            val fixed = REPLIES[path]
            when {
                fixed != null -> respond(fixed.second, fixed.first, json)
                path == ERASURE_PATH -> erasure.reply(request.method).let { (status, body) -> respond(body, status, json) }
                path == "/api/v1/me" && request.headers["Authorization"] == "Bearer ss_test" -> respond(ME, HttpStatusCode.OK, json)
                path == "/api/v1/me" -> respond(problem("unauthenticated", 401), HttpStatusCode.Unauthorized, json)
                else -> respond("", HttpStatusCode.NotFound)
            }
        }
    return BackendConnection(
        "https://app.example.com",
        "app.example.com",
        engine,
        secrets,
        NoPasskeys,
        NoBrowser,
        Shared,
        webBilling = { webBilling },
    )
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

private class MockErasure {
    private var scheduled = false

    fun reply(method: HttpMethod): Pair<HttpStatusCode, String> =
        when {
            method == HttpMethod.Post -> (HttpStatusCode.Accepted to ERASURE).also { scheduled = true }
            method == HttpMethod.Delete -> (HttpStatusCode.OK to "{}").also { scheduled = false }
            scheduled -> HttpStatusCode.OK to ERASURE
            else -> HttpStatusCode.NotFound to problem("not-found", 404)
        }
}

private const val ERASURE_PATH = "/api/v1/privacy/erasure"

private fun problem(type: String, status: Int) = """{"type":"/problems/$type","title":"x","status":$status}"""

private val REPLIES =
    mapOf(
        "/api/v1/privacy/consents" to (HttpStatusCode.OK to CONSENTS),
        "/api/v1/privacy/exports" to (HttpStatusCode.OK to EXPORTS),
        "/api/v1/privacy/exports/e1" to (HttpStatusCode.OK to """{"user":{"id":"u1"}}"""),
        "/api/v1/orgs/o1/billing" to (HttpStatusCode.OK to BILLING),
        "/api/v1/auth/login" to (HttpStatusCode.OK to """{"mfa_required":false,"session_token":"ss_test"}"""),
        "/api/v1/auth/logout" to (HttpStatusCode.NoContent to ""),
        "/api/v1/orgs" to (HttpStatusCode.OK to ORGS),
        "/api/v1/orgs/o1" to (HttpStatusCode.OK to ORG),
        "/api/v1/orgs/o1/members" to (HttpStatusCode.OK to MEMBERS),
        "/api/v1/orgs/o1/roles" to (HttpStatusCode.OK to ROLES),
        "/api/v1/auth/signup" to (HttpStatusCode.Accepted to """{"binding":"b-signup"}"""),
        "/api/v1/auth/providers" to (HttpStatusCode.OK to """{"providers":["google"]}"""),
    )

private const val CONSENTS = """[{"purpose":"product_analytics","granted":true}]"""

private const val EXPORTS = """[{"id":"e1","status":"ready","created_at":"2026-11-27T10:00:00Z"}]"""

private const val ERASURE = """{"id":"x1","due_at":"2026-12-27T10:00:00Z","status":"scheduled"}"""

private const val BILLING =
    """{"checkout":null,"entitlements":{"features":["export"],"limits":{"seats":5},"plans":["pro"]},""" +
        """"subscriptions":[{"id":"s1","price_ids":["p1"],"status":"active","current_period_end":"2026-12-31T00:00:00Z"}]}"""

private const val ORG =
    """{"id":"o1","name":"Ada's workspace","personal":true,"owner":true,"created_at":"2026-11-27T10:00:00Z","require_mfa":false,""" +
        """"require_device_bound_admins":false,"permissions":["org.update","members.read","members.invite","members.manage","billing.read"]}"""

private const val MEMBERS =
    """[{"user_id":"u1","email":"ada@example.com","name":"Ada Lovelace","role":"Owner","role_id":"r1",""" +
        """"joined_at":"2026-11-27T10:00:00Z"},""" +
        """{"user_id":"u2","email":"grace@example.com","name":"Grace Hopper","role":"Member","role_id":"r3","joined_at":"2026-11-27T11:00:00Z"}]"""

private const val ROLES =
    """[{"id":"r1","name":"Owner","builtin":"owner","permissions":[]},{"id":"r3","name":"Member","builtin":"member","permissions":[]}]"""

internal object Shared : Sharing {
    val files = mutableListOf<String>()

    override suspend fun share(fileName: String, mimeType: String, bytes: ByteArray) {
        files += fileName
    }
}
