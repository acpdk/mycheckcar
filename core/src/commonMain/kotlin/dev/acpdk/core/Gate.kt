package dev.acpdk.core

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

public interface Gate {
    public val state: StateFlow<GateState>

    @Composable
    public fun Closed()
}
