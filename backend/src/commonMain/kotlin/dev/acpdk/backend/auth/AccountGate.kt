package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.core.Gate
import dev.acpdk.core.GateState
import kotlinx.coroutines.flow.StateFlow

internal class AccountGate(private val account: Account) : Gate {
    override val state: StateFlow<GateState> = account.gateState

    @Composable
    override fun Closed() {
        val current by account.state.collectAsState()
        when (current) {
            AccountState.SecondFactor -> CodeForm(account)
            AccountState.Unreachable -> UnreachableNotice(account)
            else -> SignInForm(account)
        }
    }
}
