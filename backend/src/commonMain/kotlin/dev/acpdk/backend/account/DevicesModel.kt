package dev.acpdk.backend.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.Device
import dev.acpdk.core.Load
import dev.acpdk.net.Problem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class DevicesModel(private val api: Api) : ViewModel() {
    private val current = MutableStateFlow<Load<List<Device>>>(Load.Loading)
    val state: StateFlow<Load<List<Device>>> = current.asStateFlow()

    init {
        load()
    }

    fun load() = run { api.getAuthSessions() }

    fun revoke(id: String) =
        run {
            api.deleteAuthSessionsById(id)
            api.getAuthSessions()
        }

    fun revokeOthers() =
        run {
            api.deleteAuthSessions()
            api.getAuthSessions()
        }

    private fun run(action: suspend () -> List<Device>) {
        viewModelScope.launch {
            current.value =
                try {
                    Load.Ready(action())
                } catch (problem: Problem) {
                    Load.Failed(problem)
                }
        }
    }
}
