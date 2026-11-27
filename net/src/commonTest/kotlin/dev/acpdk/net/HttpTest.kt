package dev.acpdk.net

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HttpTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun sendsPathQueryHeadersAndBody() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals("https://api.example.com/api/v1/items/a%20b?cursor=next", request.url.toString())
                    assertEquals("Test/1", request.headers[HttpHeaders.UserAgent])
                    assertEquals("yes", request.headers["x-extra"])
                    respond("""{"ok":true,"unknown":1}""", HttpStatusCode.OK, json)
                }
            val http = Http(engine, "https://api.example.com", "Test/1", headers = { mapOf("x-extra" to "yes") })
            val reply =
                http.send(
                    "POST",
                    "/api/v1/items/{id}",
                    mapOf("id" to "a b"),
                    mapOf("cursor" to "next", "limit" to null),
                    JsonObject(mapOf("name" to JsonPrimitive("x"))),
                    JsonObject.serializer(),
                )
            assertEquals("true", reply["ok"]?.jsonPrimitive?.content)
        }

    @Test
    fun emptyBodyReadsAsEmptyObject() =
        runTest {
            val http = Http(MockEngine { respond("", HttpStatusCode.NoContent) }, "https://api.example.com", "Test/1")
            assertEquals(JsonObject(emptyMap()), http.send("DELETE", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer()))
        }

    @Test
    fun problemsCarryTypeDetailRetryAndRequestId() =
        runTest {
            var seen: Problem? = null
            val engine =
                MockEngine {
                    respond(
                        """{"type":"/problems/rate-limited","title":"Too many requests","status":429,"detail":"slow down"}""",
                        HttpStatusCode.TooManyRequests,
                        headersOf(HttpHeaders.RetryAfter to listOf("30"), "x-request-id" to listOf("req-1")),
                    )
                }
            val http = Http(engine, "https://api.example.com", "Test/1", onProblem = { seen = it })
            val problem = assertFailsWith<Problem> { http.send("GET", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer()) }
            assertEquals(true, problem.isType("rate-limited"))
            assertEquals(429, problem.status)
            assertEquals("slow down", problem.detail)
            assertEquals(30L, problem.retryAfterSeconds)
            assertEquals("req-1", problem.requestId)
            assertEquals(problem, seen)
        }

    @Test
    fun responsesThatAreNotProblemsStillFailWithTheStatus() =
        runTest {
            val http = Http(MockEngine { respond("<html>", HttpStatusCode.BadGateway) }, "https://api.example.com", "Test/1")
            val problem = assertFailsWith<Problem> { http.send("GET", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer()) }
            assertEquals(502, problem.status)
            assertEquals("about:blank", problem.type)
        }

    @Test
    fun recoveredProblemsAreRetriedOnce() =
        runTest {
            var calls = 0
            val engine =
                MockEngine {
                    calls++
                    if (calls == 1) {
                        respond("""{"type":"/problems/step-up-required","title":"x","status":403}""", HttpStatusCode.Forbidden)
                    } else {
                        respond("{}", HttpStatusCode.OK)
                    }
                }
            val http = Http(engine, "https://api.example.com", "Test/1", recover = { it.isType("step-up-required") })
            http.send("POST", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer())
            assertEquals(2, calls)
        }

    @Test
    fun problemsAreRetriedAtMostOnce() =
        runTest {
            var calls = 0
            val engine =
                MockEngine {
                    calls++
                    respond("""{"type":"/problems/step-up-required","title":"x","status":403}""", HttpStatusCode.Forbidden)
                }
            val http = Http(engine, "https://api.example.com", "Test/1", recover = { true })
            assertFailsWith<Problem> { http.send("POST", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer()) }
            assertEquals(2, calls)
        }

    @Test
    fun connectionFailuresBecomeNetworkProblems() =
        runTest {
            val http = Http(MockEngine { throw IOException("offline") }, "https://api.example.com", "Test/1")
            val problem = assertFailsWith<Problem> { http.send("GET", "/x", emptyMap(), emptyMap(), null, JsonObject.serializer()) }
            assertEquals(Problem.NETWORK, problem.type)
        }
}
