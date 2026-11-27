package dev.acpdk.backend.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Seal

@Composable
internal fun AuthFrame(title: String, intro: String, content: @Composable ColumnScope.() -> Unit) {
    val brand = LocalBrand.current
    Box(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = WIDTH).fillMaxWidth().padding(horizontal = DkSpace.s5, vertical = DkSpace.s8),
            Arrangement.spacedBy(DkSpace.s4),
        ) {
            Seal(brand.letters, color = brand.color, size = SEAL)
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = DkTheme.colors.text)
            Text(intro, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.textMuted)
            content()
        }
    }
}

private val WIDTH = 420.dp
private val SEAL = 40.dp
