package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.core.Gate
import dev.acpdk.core.GateState
import kotlinx.coroutines.flow.StateFlow

internal class AccountGate(private val account: Account, private val ceremonies: Ceremonies) : Gate {
    override val state: StateFlow<GateState> = account.gateState

    @Composable
    override fun Closed() {
        val current by account.state.collectAsState()
        when (val shown = current) {
            AccountState.SecondFactor -> CodeForm(account)
            AccountState.Unreachable -> UnreachableNotice(account)
            is AccountState.ResetPassword -> ResetForm(ceremonies, shown.token)
            else -> SignedOutFlow(account, ceremonies)
        }
    }
}
