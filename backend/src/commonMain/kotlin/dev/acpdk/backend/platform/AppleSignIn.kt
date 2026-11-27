package dev.acpdk.backend.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

public class AppleCredential(public val code: String, public val name: String?)

public interface AppleSignIn {
    public suspend fun authorize(nonce: String): AppleCredential

    @Composable
    public fun Button(onClick: () -> Unit, modifier: Modifier)
}
