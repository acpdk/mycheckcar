package dev.acpdk.backend

import dev.acpdk.backend.api.EmailInput
import dev.acpdk.backend.platform.DeviceAttestation
import dev.acpdk.backend.push.Push
import dev.acpdk.backend.push.PushPlatform
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.net.Problem
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AttestationAndPushTest {
    private val backend = FakeBackend()
    private val store = SessionStore(MemorySecrets(), temporaryPreferences())

    private class FakeAttestation(private val answer: String?) : DeviceAttestation {
        val challenges = mutableListOf<String>()
        override val platform = "google"

        override suspend fun prove(challenge: String): String? {
            challenges += challenge
            return answer
        }
    }

    private class FakePush(var granted: Boolean, private val grantOnAsk: Boolean) : PushPlatform {
        var asked = 0
        override val platform = "fcm"
        override val sandbox = false
        override val refreshed: Flow<String> = emptyFlow()

        override suspend fun allowed() = granted

        override suspend fun ask(): Boolean {
            asked++
            granted = granted || grantOnAsk
            return granted
        }

        override suspend fun token() = "device-token"
    }

    private fun account(attestation: DeviceAttestation?) =
        Account(backend.engine, "https://app.example.com", "Notes/1.0 (Test)", store, attestation)

    private fun forgot(request: HttpRequestData) = request.url.encodedPath == "/api/v1/auth/password/forgot"

    @Test
    fun challengeIsAnsweredWithAttestationAndRetriedOnce() =
        runTest {
            backend.handler = { request ->
                when {
                    request.url.encodedPath == "/api/v1/auth/device-challenge" -> json("""{"challenge":"c-1"}""")
                    forgot(request) && request.headers["x-device-attestation"] == null ->
                        problem("challenge-required", HttpStatusCode.Forbidden)
                    forgot(request) -> json("{}", HttpStatusCode.Accepted)
                    else -> error(request.url)
                }
            }
            val attestation = FakeAttestation("proof")
            account(attestation).api.postAuthPasswordForgot(EmailInput("ada@example.com"))
            assertEquals(listOf("c-1"), attestation.challenges)
            val retried = backend.requests.last()
            assertEquals("google c-1 proof", retried.headers["x-device-attestation"])
            assertEquals(3, backend.requests.size)
        }

    @Test
    fun challengeStaysWhenTheDeviceCannotProveItself() =
        runTest {
            backend.handler = { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/device-challenge" -> json("""{"challenge":"c-1"}""")
                    else -> problem("challenge-required", HttpStatusCode.Forbidden)
                }
            }
            val failure =
                assertFailsWith<Problem> {
                    account(FakeAttestation(null)).api.postAuthPasswordForgot(EmailInput("ada@example.com"))
                }
            assertTrue(failure.isType("challenge-required"))
            assertEquals(2, backend.requests.size)
            assertFailsWith<Problem> {
                account(null).api.postAuthPasswordForgot(EmailInput("ada@example.com"))
            }
            assertNull(backend.requests.last().headers["x-device-attestation"])
        }

    @Test
    fun pushRegistersTheTokenOnlyOncePermitted() =
        runTest {
            backend.handler = { json("{}", HttpStatusCode.NoContent) }
            val platform = FakePush(granted = false, grantOnAsk = true)
            val push = pushFor(platform)
            assertFalse(push.allowed())
            assertTrue(push.enable())
            val registration = backend.requests.single()
            assertEquals(HttpMethod.Put, registration.method)
            assertEquals("/api/v1/push/device", registration.url.encodedPath)
            assertEquals("""{"platform":"fcm","sandbox":false,"token":"device-token"}""", (registration.body as TextContent).text)
        }

    @Test
    fun pushStaysOffWhenPermissionIsRefused() =
        runTest {
            val platform = FakePush(granted = false, grantOnAsk = false)
            assertFalse(pushFor(platform).enable())
            assertEquals(1, platform.asked)
            assertTrue(backend.requests.isEmpty())
        }

    @Test
    fun notificationKindsMapToLinks() {
        assertEquals("https://app.example.com/settings/privacy", Push.link("app.example.com", Push.EXPORT_READY))
        assertNull(Push.link("app.example.com", "unknown"))
    }

    private fun pushFor(platform: PushPlatform): Push = Push(account(null).api, platform)
}
