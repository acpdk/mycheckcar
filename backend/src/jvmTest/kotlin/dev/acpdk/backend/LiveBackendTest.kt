package dev.acpdk.backend

import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.SessionStore
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.seconds

class LiveBackendTest {
    private val origin: String? = System.getenv("E2E_BACKEND_ORIGIN")
    private val email = System.getenv("E2E_EMAIL").orEmpty()
    private val password = System.getenv("E2E_PASSWORD").orEmpty()

    private fun device(name: String, secrets: MemorySecrets) =
        Account(
            OkHttp.create(),
            requireNotNull(origin),
            "Notes/0.1.0 ($name)",
            SessionStore(secrets, temporaryPreferences()),
        )

    @Test
    fun signInListDevicesAndLoseTheSessionWhenAnotherDeviceRevokesIt() =
        runTest(timeout = TIMEOUT) {
            if (origin == null) return@runTest
            val phoneSecrets = MemorySecrets()
            val phone = device("Phone", phoneSecrets)
            phone.signIn(email, password)
            val me = assertIs<AccountState.SignedIn>(phone.state.value).me
            assertEquals(email, me.email)
            val phoneSession = phone.api.getAuthSessions().single { it.current }
            assertEquals("Notes/0.1.0 (Phone)", phoneSession.userAgent)

            val tablet = device("Tablet", MemorySecrets())
            tablet.signIn(email, password)
            tablet.api.deleteAuthSessionsById(phoneSession.id)

            phone.refresh()
            assertEquals(AccountState.SignedOut, phone.state.value)
            assertNull(phoneSecrets.values["session"])
            tablet.signOut()
            assertEquals(AccountState.SignedOut, tablet.state.value)
        }

    private companion object {
        val TIMEOUT = 60.seconds
    }
}
