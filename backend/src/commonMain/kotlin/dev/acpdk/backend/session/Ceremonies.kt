package dev.acpdk.backend.session

import dev.acpdk.backend.api.EmailInput
import dev.acpdk.backend.api.Finish
import dev.acpdk.backend.api.LoginFinish
import dev.acpdk.backend.api.RegisterFinish
import dev.acpdk.backend.api.Request
import dev.acpdk.backend.api.ResetInput
import dev.acpdk.backend.api.Signup
import dev.acpdk.backend.api.TokenInput
import dev.acpdk.backend.api.Verify
import dev.acpdk.backend.platform.AppleSignIn
import dev.acpdk.backend.platform.AuthBrowser
import dev.acpdk.backend.platform.Passkeys
import dev.acpdk.core.links.Link
import dev.acpdk.net.Problem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

public class Ceremonies(
    private val account: Account,
    private val store: SessionStore,
    private val passkeys: Passkeys,
    private val browser: AuthBrowser,
    private val linksHost: String,
    public val apple: AppleSignIn? = null,
) {
    private val api get() = account.api
    public val passkeysAvailable: Boolean get() = passkeys.available

    public suspend fun signUp(name: String, email: String, password: String, locale: String) {
        val reply = api.postAuthSignup(Signup(email.trim(), locale, name.trim(), password))
        reply.text(BINDING)?.let { store.saveBinding(SIGNUP, it) }
    }

    public suspend fun requestMagicLink(email: String) {
        val reply = api.postAuthMagicLink(Request(email.trim()))
        reply.text(BINDING)?.let { store.saveBinding(MAGIC, it) }
    }

    public suspend fun forgotPassword(email: String) {
        api.postAuthPasswordForgot(EmailInput(email.trim()))
    }

    public suspend fun resetPassword(token: String, password: String) {
        api.postAuthPasswordReset(ResetInput(password, token))
        account.forget()
        account.notify(Notice.PasswordChanged)
    }

    public fun cancelReset() {
        if (account.state.value is AccountState.ResetPassword) account.set(AccountState.SignedOut)
    }

    public suspend fun signInWithPasskey() {
        val start = api.postAuthPasskeysLoginStart().jsonObject
        val credential = credential(passkeys.get(publicKey(start)))
        account.accept(api.postAuthPasskeysLoginFinish(LoginFinish(start.text(CEREMONY).orEmpty(), credential)))
    }

    public suspend fun registerPasskey(name: String) {
        val start = api.postAuthPasskeysRegisterStart().jsonObject
        val credential = credential(passkeys.create(publicKey(start)))
        api.postAuthPasskeysRegisterFinish(RegisterFinish(start.text(CEREMONY).orEmpty(), credential, name))
    }

    public suspend fun providers(): List<String> {
        val listed = runCatching { api.getAuthProviders().jsonObject[PROVIDERS]?.jsonArray }.getOrNull()
        val names = listed?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
        return if (apple != null && APPLE !in names) emptyList() else names
    }

    public suspend fun signInWith(provider: String) {
        val native = apple?.takeIf { provider == APPLE }
        if (native != null) return signInWithApple(native)
        val reply = api.postAuthOidcByProviderStart(provider)
        val url = reply.required(URL).let { (it as? JsonPrimitive)?.contentOrNull.orEmpty() }
        reply.text(BINDING)?.let { store.saveBinding(OIDC, it) }
        browser.open(url, linksHost, "$CALLBACK$provider")?.let(Link::parse)?.let { finish(it) }
    }

    private suspend fun signInWithApple(apple: AppleSignIn) {
        val reply = api.postAuthOidcByProviderStart(APPLE)
        val url = Link.parse(reply.required(URL).let { (it as? JsonPrimitive)?.contentOrNull.orEmpty() })
        val state = url?.query?.get(STATE)
        val nonce = url?.query?.get(NONCE)
        if (state == null || nonce == null) throw Problem(Problem.MALFORMED, 0, "No state or nonce in the sign-in URL")
        reply.text(BINDING)?.let { store.saveBinding(OIDC, it) }
        val credential = apple.authorize(nonce)
        val finish = Finish(credential.code, credential.name, true, state)
        account.bound(OIDC) { account.accept(api.postAuthOidcByProviderFinish(APPLE, finish)) }
    }

    public fun accepts(link: Link): Boolean =
        link.host == linksHost && (link.path in EMAIL_LINKS && link.fragment[TOKEN] != null || link.path.startsWith(CALLBACK))

    public suspend fun handle(link: Link) {
        val token = link.fragment[TOKEN].orEmpty()
        when (link.path) {
            "/verify-email" -> account.report { confirmEmail(token) }
            "/magic-link" -> account.report { account.bound(MAGIC) { account.accept(api.postAuthMagicLinkVerify(Verify(token))) } }
            "/reset-password" -> account.set(AccountState.ResetPassword(token))
            else -> account.report { finish(link) }
        }
    }

    private suspend fun confirmEmail(token: String) {
        val reply = account.bound(SIGNUP) { api.postAuthVerifyEmail(TokenInput(token)) }
        if (reply.flag(LOGIN_REQUIRED)) account.notify(Notice.EmailConfirmed) else account.accept(reply)
    }

    private suspend fun finish(link: Link) {
        val provider = link.path.removePrefix(CALLBACK)
        val code = link.query["code"]
        val state = link.query["state"]
        if (code == null || state == null) throw Problem(PROVIDER_REFUSED, 0, link.query["error"] ?: "Sign-in was cancelled")
        account.bound(OIDC) { account.accept(api.postAuthOidcByProviderFinish(provider, Finish(code = code, state = state))) }
    }

    private fun publicKey(start: JsonObject): String {
        val options = start.required(OPTIONS).jsonObject
        return (options[PUBLIC_KEY] ?: options).toString()
    }

    private fun credential(json: String): JsonObject = Json.parseToJsonElement(json).jsonObject

    public companion object {
        public const val PROVIDER_REFUSED: String = "/problems/provider-refused"
        internal const val SIGNUP = "signup"
        internal const val MAGIC = "magic"
        internal const val OIDC = "oidc"
        private const val BINDING = "binding"
        private const val LOGIN_REQUIRED = "login_required"
        private const val OPTIONS = "options"
        private const val PUBLIC_KEY = "publicKey"
        private const val CEREMONY = "ceremony_id"
        private const val PROVIDERS = "providers"
        private const val URL = "url"
        private const val TOKEN = "token"
        private const val CALLBACK = "/auth/callback/"
        private const val APPLE = "apple"
        private const val STATE = "state"
        private const val NONCE = "nonce"
        private val EMAIL_LINKS = setOf("/verify-email", "/magic-link", "/reset-password")
    }
}
