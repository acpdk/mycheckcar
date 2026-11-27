package dev.acpdk.backend.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.acpdk.backend.api.PasskeyInfo
import dev.acpdk.backend.api.Api
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.core.Load
import dev.acpdk.net.Problem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class PasskeysModel(private val api: Api, private val ceremonies: Ceremonies) : ViewModel() {
    private val current = MutableStateFlow<Load<List<PasskeyInfo>>>(Load.Loading)
    val state: StateFlow<Load<List<PasskeyInfo>>> = current.asStateFlow()

    init {
        load()
    }

    fun load() = run { api.getAuthPasskeys() }

    fun add(name: String, onAdded: () -> Unit) =
        run {
            ceremonies.registerPasskey(name)
            onAdded()
            api.getAuthPasskeys()
        }

    fun remove(id: String) =
        run {
            api.deleteAuthPasskeysById(id)
            api.getAuthPasskeys()
        }

    private fun run(action: suspend () -> List<PasskeyInfo>) {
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
