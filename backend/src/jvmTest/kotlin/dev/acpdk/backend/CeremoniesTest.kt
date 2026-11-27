package dev.acpdk.backend

import dev.acpdk.backend.platform.AppleSignIn
import dev.acpdk.backend.platform.AppleCredential
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.Notice
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.core.links.Link
import dev.acpdk.net.Problem
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CeremoniesTest {
    private val backend = FakeBackend()
    private val secrets = MemorySecrets()
    private val store = SessionStore(secrets, temporaryPreferences())
    private val passkeys = FakePasskeys()
    private var callback: (String) -> String? = { null }
    private val browser = FakeBrowser { callback(it) }
    private val account = Account(backend.engine, "https://app.example.com", "Notes/1.0 (Test)", store)
    private val ceremonies = Ceremonies(account, store, passkeys, browser, "app.example.com")

    private fun link(uri: String) = requireNotNull(Link.parse(uri))

    private fun body(request: HttpRequestData) = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()

    private fun sessionThenMe(path: String, request: HttpRequestData) =
        when (request.url.encodedPath) {
            path -> """{"mfa_required":false,"session_token":"ss_new"}"""
            "/api/v1/me" -> ME
            else -> error(request.url)
        }

    @Test
    fun signUpKeepsTheBindingAndTheEmailLinkSignsIn() =
        runTest {
            backend.handler = { request ->
                if (request.url.encodedPath == "/api/v1/auth/signup") json("""{"binding":"b-signup"}""", HttpStatusCode.Accepted)
                else json(sessionThenMe("/api/v1/auth/verify-email", request))
            }
            ceremonies.signUp("Ada", "ada@example.com", "secret", "es")
            assertTrue(body(backend.requests.first()).contains(""""locale":"es""""))
            assertEquals("b-signup", secrets.values["binding.signup"])
            val confirm = link("https://app.example.com/verify-email#token=t1")
            assertTrue(ceremonies.accepts(confirm))
            ceremonies.handle(confirm)
            val verify = backend.requests.first { it.url.encodedPath == "/api/v1/auth/verify-email" }
            assertEquals("b-signup", verify.headers["x-client-binding"])
            assertIs<AccountState.SignedIn>(account.state.value)
            assertNull(secrets.values["binding.signup"])
        }

    @Test
    fun emailConfirmedOnAnotherDeviceAsksToSignIn() =
        runTest {
            backend.handler = { json("""{"login_required":true}""") }
            account.start()
            ceremonies.handle(link("https://app.example.com/verify-email#token=t1"))
            assertEquals(Notice.EmailConfirmed, account.notice.value)
            assertEquals(AccountState.SignedOut, account.state.value)
            assertNull(backend.requests.single().headers["x-client-binding"])
        }

    @Test
    fun magicLinkUsesItsOwnBinding() =
        runTest {
            backend.handler = { request ->
                if (request.url.encodedPath == "/api/v1/auth/magic-link") json("""{"binding":"b-magic"}""", HttpStatusCode.Accepted)
                else json(sessionThenMe("/api/v1/auth/magic-link/verify", request))
            }
            ceremonies.requestMagicLink(" ada@example.com ")
            ceremonies.handle(link("https://app.example.com/magic-link#token=t2"))
            assertEquals("b-magic", backend.requests[1].headers["x-client-binding"])
            assertIs<AccountState.SignedIn>(account.state.value)
        }

    @Test
    fun failedLinksBecomeNotices() =
        runTest {
            backend.handler = { problem("unauthenticated", HttpStatusCode.Unauthorized) }
            account.start()
            ceremonies.handle(link("https://app.example.com/magic-link#token=old"))
            val notice = assertIs<Notice.Failed>(account.notice.value)
            assertTrue(notice.problem.isType("unauthenticated"))
            account.notify(null)
            assertNull(account.notice.value)
        }

    @Test
    fun resetLinkAsksForANewPasswordAndSignsOutEverywhere() =
        runTest {
            secrets.values["session"] = "ss_old"
            backend.handler = { request -> if (request.url.encodedPath == "/api/v1/me") json(ME) else json("") }
            account.start()
            ceremonies.handle(link("https://app.example.com/reset-password#token=t3"))
            assertEquals(AccountState.ResetPassword("t3"), account.state.value)
            ceremonies.resetPassword("t3", "a new long password")
            assertEquals(AccountState.SignedOut, account.state.value)
            assertEquals(Notice.PasswordChanged, account.notice.value)
            assertNull(secrets.values["session"])
        }

    @Test
    fun linksForOtherHostsOrPathsAreNotTaken() {
        assertFalse(ceremonies.accepts(link("https://evil.example.com/magic-link#token=x")))
        assertFalse(ceremonies.accepts(link("https://app.example.com/magic-link")))
        assertFalse(ceremonies.accepts(link("https://app.example.com/settings#token=x")))
        assertTrue(ceremonies.accepts(link("https://app.example.com/auth/callback/google?code=c&state=s")))
    }

    @Test
    fun providerSignInFinishesWithTheBindingFromStart() =
        runTest {
            callback = { "https://app.example.com/auth/callback/google?code=c1&state=s1" }
            backend.handler = { request ->
                if (request.url.encodedPath == "/api/v1/auth/oidc/google/start") {
                    json("""{"url":"https://accounts.google.com/o?x=1","binding":"b-oidc"}""")
                } else {
                    json(sessionThenMe("/api/v1/auth/oidc/google/finish", request))
                }
            }
            ceremonies.signInWith("google")
            assertEquals("https://accounts.google.com/o?x=1 app.example.com/auth/callback/google", browser.opened)
            val finish = backend.requests.first { it.url.encodedPath.endsWith("/finish") }
            assertEquals("b-oidc", finish.headers["x-client-binding"])
            assertTrue(body(finish).contains(""""code":"c1""""))
            assertIs<AccountState.SignedIn>(account.state.value)
        }

    @Test
    fun cancelledProviderSignInIsAProblem() =
        runTest {
            account.start()
            backend.handler = { json("") }
            ceremonies.handle(link("https://app.example.com/auth/callback/google?error=access_denied"))
            val notice = assertIs<Notice.Failed>(account.notice.value)
            assertEquals(Ceremonies.PROVIDER_REFUSED, notice.problem.type)
        }

    @Test
    fun passkeySignInPassesThePublicKeyOptions() =
        runTest {
            backend.handler = { request ->
                if (request.url.encodedPath == "/api/v1/auth/passkeys/login/start") {
                    json("""{"ceremony_id":"c-1","options":{"publicKey":{"challenge":"abc","rpId":"app.example.com"}}}""")
                } else {
                    json(sessionThenMe("/api/v1/auth/passkeys/login/finish", request))
                }
            }
            ceremonies.signInWithPasskey()
            assertEquals("""{"challenge":"abc","rpId":"app.example.com"}""", passkeys.received)
            val finish = backend.requests.first { it.url.encodedPath.endsWith("/finish") }
            assertTrue(body(finish).contains(""""ceremony_id":"c-1""""))
            assertIs<AccountState.SignedIn>(account.state.value)
        }

    @Test
    fun stepUpAsksForThePasswordAndRetries() =
        runTest {
            var registered = 0
            backend.handler = { request ->
                when (request.url.encodedPath) {
                    "/api/v1/auth/passkeys/register/start" ->
                        if (registered++ == 0) {
                            problem("step-up-required", HttpStatusCode.Forbidden)
                        } else {
                            json("""{"ceremony_id":"c-2","options":{"publicKey":{"challenge":"x"}}}""")
                        }
                    else -> json("{}")
                }
            }
            val adding = async { ceremonies.registerPasskey("Phone") }
            account.stepUp.pending.first { it }
            account.stepUp.answer("secret")
            adding.await()
            val paths = backend.requests.map { it.url.encodedPath }
            assertEquals(
                listOf(
                    "/api/v1/auth/passkeys/register/start",
                    "/api/v1/auth/reauthenticate",
                    "/api/v1/auth/passkeys/register/start",
                    "/api/v1/auth/passkeys/register/finish",
                ),
                paths,
            )
            assertFalse(account.stepUp.pending.value)
        }

    @Test
    fun cancelledStepUpFailsTheAction() =
        runTest {
            backend.handler = { problem("step-up-required", HttpStatusCode.Forbidden) }
            val adding = async { runCatching { ceremonies.registerPasskey("Phone") } }
            account.stepUp.pending.first { it }
            account.stepUp.answer(null)
            yield()
            assertIs<Problem>(adding.await().exceptionOrNull())
            assertEquals(1, backend.requests.size)
        }

    @Test
    fun unknownCallbackWithoutStartStillReportsTheProblem() =
        runTest {
            backend.handler = { problem("unauthenticated", HttpStatusCode.Unauthorized) }
            ceremonies.handle(link("https://app.example.com/auth/callback/google?code=c&state=s"))
            assertIs<Notice.Failed>(account.notice.value)
            assertFailsWith<Problem> { ceremonies.signInWith("google") }
        }

    private class FakeApple : AppleSignIn {
        var nonce: String? = null

        override suspend fun authorize(nonce: String): AppleCredential {
            this.nonce = nonce
            return AppleCredential("apple-code", "Ada Lovelace")
        }

        @Composable
        override fun Button(onClick: () -> Unit, modifier: Modifier) = Unit
    }

    @Test
    fun onApplePlatformsOtherProvidersNeedAppleNextToThem() =
        runTest {
            val apple = Ceremonies(account, store, passkeys, browser, "app.example.com", FakeApple())
            backend.handler = { json("""{"providers":["google"]}""") }
            assertTrue(apple.providers().isEmpty())
            assertEquals(listOf("google"), ceremonies.providers())
            backend.handler = { json("""{"providers":["google","apple"]}""") }
            assertEquals(listOf("google", "apple"), apple.providers())
        }

    @Test
    fun appleSignsInNativelyWithTheNonceAndStateFromStart() =
        runTest {
            val fake = FakeApple()
            val apple = Ceremonies(account, store, passkeys, browser, "app.example.com", fake)
            backend.handler = { request ->
                if (request.url.encodedPath == "/api/v1/auth/oidc/apple/start") {
                    json("""{"url":"https://appleid.apple.com/auth/authorize?state=s-1&nonce=n-1","binding":"b-apple"}""")
                } else {
                    json(sessionThenMe("/api/v1/auth/oidc/apple/finish", request))
                }
            }
            apple.signInWith("apple")
            assertEquals("n-1", fake.nonce)
            assertNull(browser.opened)
            val finish = backend.requests.first { it.url.encodedPath.endsWith("/finish") }
            assertEquals("b-apple", finish.headers["x-client-binding"])
            assertEquals("""{"code":"apple-code","name":"Ada Lovelace","native":true,"state":"s-1"}""", body(finish))
            assertIs<AccountState.SignedIn>(account.state.value)
        }
}
