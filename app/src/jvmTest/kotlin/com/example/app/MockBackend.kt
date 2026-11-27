package com.example.app

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf

fun mockBackend(): Connection {
    val json = headersOf(HttpHeaders.ContentType, "application/json")
    val engine =
        MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/auth/login" -> respond("""{"mfa_required":false,"session_token":"ss_test"}""", HttpStatusCode.OK, json)
                "/api/v1/auth/logout" -> respond("", HttpStatusCode.NoContent)
                "/api/v1/me" ->
                    if (request.headers["Authorization"] == "Bearer ss_test") {
                        respond(ME, HttpStatusCode.OK, json)
                    } else {
                        respond("""{"type":"/problems/unauthenticated","title":"x","status":401}""", HttpStatusCode.Unauthorized, json)
                    }
                else -> respond("", HttpStatusCode.NotFound)
            }
        }
    return Connection("https://app.example.com", engine, MemorySecrets())
}

private const val ME =
    """{"id":"u1","email":"ada@example.com","name":"Ada Lovelace","locale":"en","email_verified":true,"mfa_enabled":false,"created_at":"2026-11-27T10:00:00Z"}"""
