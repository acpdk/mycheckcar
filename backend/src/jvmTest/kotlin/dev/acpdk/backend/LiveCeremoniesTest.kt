package dev.acpdk.backend

import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.Notice
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.core.links.Link
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds

class LiveCeremoniesTest {
    private val origin: String? = System.getenv("E2E_BACKEND_ORIGIN")
    private val mailLog: String? = System.getenv("E2E_MAIL_LOG")
    private val password = "quiet violet harbor lamp"

    private fun device(): Pair<Account, Ceremonies> {
        val store = SessionStore(MemorySecrets(), temporaryPreferences())
        val account = Account(OkHttp.create(), requireNotNull(origin), "Notes/0.1.0 (Live)", store)
        return account to Ceremonies(account, store, FakePasskeys(), FakeBrowser { null }, "app.example.com")
    }

    private suspend fun linkAfter(path: String, previous: Int): Link {
        repeat(ATTEMPTS) {
            val log = File(requireNotNull(mailLog)).readText()
            val tokens = Regex("$path#token=([A-Za-z0-9_-]+)").findAll(log).map { it.groupValues[1] }.toList()
            if (tokens.size > previous) return requireNotNull(Link.parse("https://app.example.com$path#token=${tokens.last()}"))
            withContext(Dispatchers.IO) { Thread.sleep(POLL) }
        }
        error("No new $path link in the mail log")
    }

    private fun count(path: String) = Regex("$path#token=").findAll(File(requireNotNull(mailLog)).readText()).count()

    @Test
    fun signUpConfirmFromTheAppThenMagicLinkThenResetThePassword() =
        runTest(timeout = TIMEOUT) {
            if (origin == null || mailLog == null) return@runTest
            val email = "live-${System.currentTimeMillis()}@example.com"
            val (phone, flows) = device()
            phone.start()

            val confirmations = count("/verify-email")
            flows.signUp("Ada", email, password, "en")
            flows.handle(linkAfter("/verify-email", confirmations))
            assertEquals(email, assertIs<AccountState.SignedIn>(phone.state.value).me.email)
            phone.signOut()

            val magic = count("/magic-link")
            flows.requestMagicLink(email)
            flows.handle(linkAfter("/magic-link", magic))
            assertIs<AccountState.SignedIn>(phone.state.value)

            val resets = count("/reset-password")
            flows.forgotPassword(email)
            flows.handle(linkAfter("/reset-password", resets))
            val token = assertIs<AccountState.ResetPassword>(phone.state.value).token
            flows.resetPassword(token, "$password again")
            assertEquals(AccountState.SignedOut, phone.state.value)
            assertEquals(Notice.PasswordChanged, phone.notice.value)
            phone.signIn(email, "$password again")
            assertIs<AccountState.SignedIn>(phone.state.value)
        }

    private companion object {
        val TIMEOUT = 90.seconds
        const val ATTEMPTS = 40
        const val POLL = 250L
    }
}
