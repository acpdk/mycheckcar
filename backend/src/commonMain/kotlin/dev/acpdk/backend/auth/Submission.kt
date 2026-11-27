package dev.acpdk.backend.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.acpdk.backend.i18n.BackendMessages
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.backend.i18n.describe
import dev.acpdk.net.Problem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
internal class Submission(private val scope: CoroutineScope, private val messages: BackendMessages, private val rejected: String) {
    var busy by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun run(action: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                action()
            } catch (problem: Problem) {
                error = messages.describe(problem, rejected)
            }
            busy = false
        }
    }
}

@Composable
internal fun rememberSubmission(rejected: String): Submission {
    val scope = rememberCoroutineScope()
    val messages = backendMessages()
    return remember(rejected) { Submission(scope, messages, rejected) }
}
