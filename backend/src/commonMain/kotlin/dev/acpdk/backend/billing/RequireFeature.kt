package dev.acpdk.backend.billing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.kit.Banner

@Composable
public fun RequireFeature(billing: Billing, feature: String, content: @Composable () -> Unit) {
    val plan by billing.plan.collectAsState()
    val known = plan as? Plan.Known ?: return
    if (feature in known.overview.entitlements.features) content() else Banner(backendMessages().upgradeNeeded)
}
