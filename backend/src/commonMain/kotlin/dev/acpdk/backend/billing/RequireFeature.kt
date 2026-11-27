package dev.acpdk.backend.billing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.Tone

@Composable
public fun RequireFeature(billing: Billing, feature: String, navigator: Navigator, content: @Composable () -> Unit) {
    val plan by billing.plan.collectAsState()
    val known = plan as? Plan.Known ?: return
    if (feature in known.overview.entitlements.features) {
        content()
    } else {
        val messages = backendMessages()
        Banner(messages.upgradeNeeded, tone = Tone.Warn, action = messages.seePlan) { navigator.open(PlanRoute) }
    }
}
