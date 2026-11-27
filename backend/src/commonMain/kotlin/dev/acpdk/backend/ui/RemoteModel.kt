package dev.acpdk.backend.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.acpdk.core.Load
import dev.acpdk.net.Problem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class RemoteModel<T>(private val fetch: suspend () -> T) : ViewModel() {
    private val current = MutableStateFlow<Load<T>>(Load.Loading)
    private val failure = MutableStateFlow<Problem?>(null)
    val state: StateFlow<Load<T>> = current.asStateFlow()
    val error: StateFlow<Problem?> = failure.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            current.value =
                try {
                    Load.Ready(fetch())
                } catch (problem: Problem) {
                    Load.Failed(problem)
                }
        }
    }

    fun act(action: suspend () -> Unit, then: () -> Unit = {}) {
        viewModelScope.launch {
            failure.value = null
            try {
                action()
                then()
                current.value = Load.Ready(fetch())
            } catch (problem: Problem) {
                failure.value = problem
            }
        }
    }
}
