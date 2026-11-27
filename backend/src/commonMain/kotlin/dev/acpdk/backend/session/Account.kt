package dev.acpdk.backend.session

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.CodeInput
import dev.acpdk.backend.api.Credentials
import dev.acpdk.backend.api.PasswordInput
import dev.acpdk.backend.platform.DeviceAttestation
import dev.acpdk.core.GateState
import dev.acpdk.net.Http
import dev.acpdk.net.Problem
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

public class Account(
    engine: HttpClientEngine,
    origin: String,
    userAgent: String,
    private val store: SessionStore,
    private val attestation: DeviceAttestation? = null,
) {
    private val current = MutableStateFlow<AccountState>(AccountState.Checking)
    private val gate = MutableStateFlow(GateState.Checking)
    private val notices = MutableStateFlow<Notice?>(null)
    private val binding = Mutex()
    private var sendBinding: String? = null
    private var proof: String? = null
    public val state: StateFlow<AccountState> = current.asStateFlow()
    public val gateState: StateFlow<GateState> = gate.asStateFlow()
    public val notice: StateFlow<Notice?> = notices.asStateFlow()
    public val stepUp: StepUp = StepUp()
    public val api: Api = Api(Http(engine, origin, userAgent, headers = ::headers, onProblem = ::onProblem, recover = ::recover))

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

    internal suspend fun report(action: suspend () -> Unit) {
        try {
            action()
        } catch (problem: Problem) {
            notices.value = Notice.Failed(problem)
        }
    }

    internal suspend fun <T> bound(ceremony: String, call: suspend () -> T): T =
        binding.withLock {
            sendBinding = store.binding(ceremony)
            try {
                call().also { store.forgetBinding(ceremony) }
            } finally {
                sendBinding = null
            }
        }

    internal suspend fun accept(reply: JsonObject) {
        val token = reply.text(SESSION_TOKEN) ?: throw Problem(Problem.MALFORMED, 0, "No session token")
        store.saveToken(token)
        if (reply.flag(MFA)) set(AccountState.SecondFactor) else refresh()
    }

    internal suspend fun forget() {
        store.clear()
        set(AccountState.SignedOut)
    }

    internal fun set(value: AccountState) {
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
            sendBinding?.let { put(CLIENT_BINDING, it) }
            proof?.let { put(DEVICE_ATTESTATION, it) }
            proof = null
        }

    private suspend fun onProblem(problem: Problem) {
        if (problem.isType(UNAUTHENTICATED) && current.value is AccountState.SignedIn) forget()
    }

    private suspend fun recover(problem: Problem): Boolean =
        when {
            problem.isType(STEP_UP_REQUIRED) -> reauthenticate()
            problem.isType(CHALLENGE_REQUIRED) -> attest()
            else -> false
        }

    private suspend fun reauthenticate(): Boolean {
        val password = stepUp.ask() ?: return false
        api.postAuthReauthenticate(PasswordInput(password))
        return true
    }

    private suspend fun attest(): Boolean {
        val device = attestation ?: return false
        val challenge = runCatching { api.postAuthDeviceChallenge().jsonObject.text(CHALLENGE) }.getOrNull()
        val answer = challenge?.let { device.prove(it) }
        proof = answer?.let { "${device.platform} $challenge $it" }
        return proof != null
    }

    public fun notify(value: Notice?) {
        notices.value = value
    }

    private companion object {
        private const val TRANSPORT = "x-session-transport"
        private const val BEARER = "bearer"
        private const val AUTHORIZATION = "Authorization"
        private const val CLIENT_BINDING = "x-client-binding"
        private const val SESSION_TOKEN = "session_token"
        private const val MFA = "mfa_required"
        private const val MFA_REQUIRED = "mfa-required"
        private const val UNAUTHENTICATED = "unauthenticated"
        private const val STEP_UP_REQUIRED = "step-up-required"
        private const val CHALLENGE_REQUIRED = "challenge-required"
        private const val DEVICE_ATTESTATION = "x-device-attestation"
        private const val CHALLENGE = "challenge"
        private const val TOTP_LENGTH = 6
    }
}
