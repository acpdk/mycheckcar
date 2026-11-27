package dev.acpdk.backend

import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.core.GateState
import dev.acpdk.net.Problem
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountTest {
    private val backend = FakeBackend()
    private val secrets = MemorySecrets()
    private val preferences = temporaryPreferences()
    private val store = SessionStore(secrets, preferences)

    private fun account() =
        Account(backend.engine, "https://app.example.com", "Notes/1.0 (Test)", store)

    @Test
    fun startsSignedOutWithoutAToken() =
        runTest {
            val account = account()
            account.start()
            assertEquals(AccountState.SignedOut, account.state.value)
            assertEquals(GateState.Closed, account.gateState.value)
            assertTrue(backend.requests.isEmpty())
        }

    @Test
    fun signsInWithABearerSession() =
        runTest {
            backend.handler = { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/login" -> json("""{"mfa_required":false,"session_token":"ss_one"}""")
                    "/api/v1/me" -> json(ME)
                    else -> error(request.url)
                }
            }
            val account = account()
            account.start()
            account.signIn(" ada@example.com ", "secret")
            assertIs<AccountState.SignedIn>(account.state.value)
            assertEquals(GateState.Open, account.gateState.value)
            assertEquals("ss_one", secrets.values["session"])
            val login = backend.requests.first()
            assertEquals("bearer", login.headers["x-session-transport"])
            assertNull(login.headers["Authorization"])
            assertEquals("Notes/1.0 (Test)", login.headers["User-Agent"])
            assertEquals("Bearer ss_one", backend.requests.last().headers["Authorization"])
        }

    @Test
    fun secondFactorRotatesTheToken() =
        runTest {
            backend.handler = { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/login" -> json("""{"mfa_required":true,"session_token":"ss_partial"}""")
                    "/api/v1/auth/mfa/totp" -> json("""{"mfa_required":false,"session_token":"ss_full"}""")
                    "/api/v1/auth/mfa/recovery" -> error("recovery used for a TOTP code")
                    "/api/v1/me" -> json(ME)
                    else -> error(request.url)
                }
            }
            val account = account()
            account.signIn("ada@example.com", "secret")
            assertEquals(AccountState.SecondFactor, account.state.value)
            account.verifyCode("123 456")
            assertIs<AccountState.SignedIn>(account.state.value)
            assertEquals("ss_full", secrets.values["session"])
        }

    @Test
    fun recoveryCodesGoToTheRecoveryEndpoint() =
        runTest {
            backend.handler = { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/mfa/recovery" -> json("""{"mfa_required":false,"session_token":"ss_full"}""")
                    "/api/v1/me" -> json(ME)
                    else -> error(request.url)
                }
            }
            account().verifyCode("ABCDE-FGHJK")
            assertEquals("/api/v1/auth/mfa/recovery", backend.requests.first().url.encodedPath)
        }

    @Test
    fun wrongCredentialsKeepTheAccountSignedOut() =
        runTest {
            backend.handler = { problem("unauthenticated", HttpStatusCode.Unauthorized) }
            val account = account()
            account.start()
            val failure = assertFailsWith<Problem> { account.signIn("ada@example.com", "wrong") }
            assertTrue(failure.isType("unauthenticated"))
            assertEquals(AccountState.SignedOut, account.state.value)
            assertNull(secrets.values["session"])
        }

    @Test
    fun savedSessionOpensFromTheSnapshotAndRefreshes() =
        runTest {
            secrets.values["session"] = "ss_saved"
            backend.handler = { json(ME) }
            account().apply { start() }
            backend.handler = { throw IOException("offline") }
            val offline = account()
            offline.start()
            assertIs<AccountState.SignedIn>(offline.state.value)
        }

    @Test
    fun savedSessionWithoutSnapshotAndNoNetworkIsUnreachable() =
        runTest {
            secrets.values["session"] = "ss_saved"
            backend.handler = { throw IOException("offline") }
            val account = account()
            account.start()
            assertEquals(AccountState.Unreachable, account.state.value)
            assertEquals("ss_saved", secrets.values["session"])
        }

    @Test
    fun revokedSessionSignsOutAndForgetsTheToken() =
        runTest {
            secrets.values["session"] = "ss_saved"
            backend.handler = { json(ME) }
            val account = account()
            account.start()
            backend.handler = { problem("unauthenticated", HttpStatusCode.Unauthorized) }
            assertFailsWith<Problem> { account.api.getAuthSessions() }
            assertEquals(AccountState.SignedOut, account.state.value)
            assertNull(secrets.values["session"])
            assertNull(store.snapshot())
        }

    @Test
    fun signOutForgetsTheSessionEvenOffline() =
        runTest {
            secrets.values["session"] = "ss_saved"
            backend.handler = { json(ME) }
            val account = account()
            account.start()
            backend.handler = { throw IOException("offline") }
            account.signOut()
            assertEquals(AccountState.SignedOut, account.state.value)
            assertNull(secrets.values["session"])
        }
}
