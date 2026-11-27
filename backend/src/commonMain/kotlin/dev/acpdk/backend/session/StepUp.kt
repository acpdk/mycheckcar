package dev.acpdk.backend.session

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

public class StepUp {
    private val asking = Mutex()
    private val current = MutableStateFlow<CompletableDeferred<String?>?>(null)
    public val pending: StateFlow<Boolean> get() = shown.asStateFlow()
    private val shown = MutableStateFlow(false)

    public suspend fun ask(): String? =
        asking.withLock {
            val answer = CompletableDeferred<String?>()
            current.value = answer
            shown.value = true
            try {
                answer.await()
            } finally {
                current.value = null
                shown.value = false
            }
        }

    public fun answer(password: String?) {
        current.value?.complete(password)
    }
}
