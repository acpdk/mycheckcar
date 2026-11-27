package dev.acpdk.backend.billing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.acpdk.backend.i18n.backendMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Group
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.infoRow

@Composable
internal fun PlanPage(billing: Billing, navigator: Navigator) {
    val messages = backendMessages()
    val plan by billing.plan.collectAsState()
    Page(messages.plan, navigator::back) {
        val known = plan as? Plan.Known
        if (known == null) {
            Loading()
            return@Page
        }
        val entitlements = known.overview.entitlements
        val free = messages.free
        Group(messages.plan) {
            entitlements.plans.forEach { name -> infoRow(if (name == FREE) free else name.replaceFirstChar(Char::uppercase)) }
        }
        if (entitlements.features.isNotEmpty()) {
            Group(messages.features) { entitlements.features.sorted().forEach { infoRow(it) } }
        }
        if (entitlements.limits.isNotEmpty()) {
            Group(messages.limits) {
                entitlements.limits.entries.sortedBy { it.key }.forEach { (name, value) -> infoRow(name, small = value.toString()) }
            }
        }
    }
}

private const val FREE = "free"
