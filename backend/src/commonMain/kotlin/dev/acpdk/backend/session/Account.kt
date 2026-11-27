package dev.acpdk.backend.session

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.CodeInput
import dev.acpdk.backend.api.Credentials
import dev.acpdk.core.GateState
import dev.acpdk.net.Http
import dev.acpdk.net.Problem
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

public class Account(
    engine: HttpClientEngine,
    origin: String,
    userAgent: String,
    private val store: SessionStore,
) {
    private val current = MutableStateFlow<AccountState>(AccountState.Checking)
    private val gate = MutableStateFlow(GateState.Checking)
    public val state: StateFlow<AccountState> = current.asStateFlow()
    public val gateState: StateFlow<GateState> = gate.asStateFlow()
    public val api: Api = Api(Http(engine, origin, userAgent, headers = ::headers, onProblem = ::onProblem))

    public suspend fun start() {
        if (store.token() == null) {
            set(AccountState.SignedOut)
            return
        }
        store.snapshot()?.let { set(AccountState.SignedIn(it)) }
        refresh()
    }

    public suspend fun refresh() {
        try {
            val me = api.getMe()
            store.saveSnapshot(me)
            set(AccountState.SignedIn(me))
        } catch (problem: Problem) {
            when {
                problem.isType(MFA_REQUIRED) -> set(AccountState.SecondFactor)
                problem.isType(UNAUTHENTICATED) -> forget()
                current.value !is AccountState.SignedIn -> set(AccountState.Unreachable)
            }
        }
    }

    public suspend fun signIn(email: String, password: String) {
        accept(api.postAuthLogin(Credentials(email.trim(), password)))
    }

    public suspend fun verifyCode(code: String) {
        val normalized = code.filterNot { it.isWhitespace() }
        val input = CodeInput(normalized)
        val totp = normalized.length == TOTP_LENGTH && normalized.all(Char::isDigit)
        accept(if (totp) api.postAuthMfaTotp(input) else api.postAuthMfaRecovery(input))
    }

    public suspend fun signOut() {
        runCatching { api.postAuthLogout() }
        forget()
    }

    private suspend fun accept(reply: JsonObject) {
        val token = (reply[SESSION_TOKEN] as? JsonPrimitive)?.contentOrNull ?: throw Problem(Problem.MALFORMED, 0, "No session token")
        store.saveToken(token)
        if ((reply[MFA] as? JsonPrimitive)?.booleanOrNull == true) {
            set(AccountState.SecondFactor)
        } else {
            refresh()
        }
    }

    private suspend fun forget() {
        store.clear()
        set(AccountState.SignedOut)
    }

    private fun set(value: AccountState) {
        current.value = value
        gate.value =
            when (value) {
                AccountState.Checking -> GateState.Checking
                is AccountState.SignedIn -> GateState.Open
                else -> GateState.Closed
            }
    }

    private suspend fun headers(): Map<String, String> =
        buildMap {
            put(TRANSPORT, BEARER)
            store.token()?.let { put(AUTHORIZATION, "Bearer $it") }
        }

    private suspend fun onProblem(problem: Problem) {
        if (problem.isType(UNAUTHENTICATED) && current.value is AccountState.SignedIn) forget()
    }

    private companion object {
        const val TRANSPORT = "x-session-transport"
        const val BEARER = "bearer"
        const val AUTHORIZATION = "Authorization"
        const val SESSION_TOKEN = "session_token"
        const val MFA = "mfa_required"
        const val MFA_REQUIRED = "mfa-required"
        const val UNAUTHENTICATED = "unauthenticated"
        const val TOTP_LENGTH = 6
    }
}
